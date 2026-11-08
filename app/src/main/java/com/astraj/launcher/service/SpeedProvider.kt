package com.astraj.launcher.service

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.GnssStatus
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.util.Log
import androidx.core.content.ContextCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

enum class SpeedStatus {
    NO_PERMISSION,
    GPS_OFF,
    SEARCHING,
    OK
}

object SpeedProvider {
    private const val TAG = "SpeedProvider"

    private val _currentSpeedKmH = MutableStateFlow(0)
    val currentSpeedKmH: StateFlow<Int> = _currentSpeedKmH.asStateFlow()

    private val _status = MutableStateFlow(SpeedStatus.SEARCHING)
    val status: StateFlow<SpeedStatus> = _status.asStateFlow()

    private val _satellites = MutableStateFlow("")
    val satellites: StateFlow<String> = _satellites.asStateFlow()

    private val _debugInfo = MutableStateFlow("Başlatılmadı")
    val debugInfo: StateFlow<String> = _debugInfo.asStateFlow()

    private var appContext: Context? = null
    private var locationManager: LocationManager? = null
    private var isRegistered = false
    private var isGnssRegistered = false
    private var refCount = 0
    private var warmUpRetained = false

    private var lastValidLocation: Location? = null
    private var lastValidLocationTimeMs: Long = 0L
    private var smoothedSpeedMs: Float = 0f

    private var totalLocationsReceived: Int = 0
    private var totalDroppedLocations: Int = 0
    private var lastDropReason: String = "Yok"
    private var firstFixTimeMs: Long? = null
    private var lastSource: String = "yok"

    private val scope = CoroutineScope(Dispatchers.Main.immediate + Job())
    private var timeoutJob: Job? = null

    private val gnssCallback = object : GnssStatus.Callback() {
        override fun onFirstFix(ttffMillis: Int) {
            firstFixTimeMs = ttffMillis.toLong()
            updateDebugInfo()
        }

        override fun onSatelliteStatusChanged(status: GnssStatus) {
            val total = status.satelliteCount
            var used = 0
            for (i in 0 until total) {
                if (status.usedInFix(i)) {
                    used++
                }
            }
            _satellites.value = if (total > 0) "uydu $used/$total" else ""
            updateDebugInfo()
        }
    }

    private val locationListener = object : LocationListener {
        override fun onLocationChanged(location: Location) {
            handleNewLocation(location)
        }

        @Deprecated("Deprecated in Java")
        override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}

        override fun onProviderEnabled(provider: String) {
            if (provider == LocationManager.GPS_PROVIDER) {
                if (_status.value == SpeedStatus.GPS_OFF) {
                    _status.value = SpeedStatus.SEARCHING
                    _debugInfo.value = "GPS açıldı, aranıyor..."
                }
            }
        }

        override fun onProviderDisabled(provider: String) {
            if (provider == LocationManager.GPS_PROVIDER) {
                _status.value = SpeedStatus.GPS_OFF
                _currentSpeedKmH.value = 0
                smoothedSpeedMs = 0f
                _satellites.value = ""
                _debugInfo.value = "GPS kapalı"
            }
        }
    }

    fun checkInitialStatus(context: Context): SpeedStatus {
        val hasPermission = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        if (!hasPermission) return SpeedStatus.NO_PERMISSION

        val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
        val isGpsEnabled = try {
            lm?.isProviderEnabled(LocationManager.GPS_PROVIDER) ?: false
        } catch (_: Exception) {
            false
        }
        return if (isGpsEnabled) SpeedStatus.SEARCHING else SpeedStatus.GPS_OFF
    }

    @Synchronized
    fun init(context: Context) {
        val app = context.applicationContext
        appContext = app
        if (_status.value != SpeedStatus.OK) {
            _status.value = checkInitialStatus(app)
        }
    }

    @Synchronized
    fun startListening(context: Context) {
        val app = context.applicationContext
        appContext = app
        if (_status.value != SpeedStatus.OK) {
            _status.value = checkInitialStatus(app)
        }
        refCount++
        if (refCount == 1) {
            registerListenerIfNeeded(app)
            startTimeoutWatchdog()
        }
    }

    @Synchronized
    fun stopListening() {
        refCount = (refCount - 1).coerceAtLeast(0)
        if (refCount == 0) {
            unregisterListener()
            stopTimeoutWatchdog()
            lastValidLocation = null
            lastValidLocationTimeMs = 0L
            smoothedSpeedMs = 0f
            _currentSpeedKmH.value = 0
            _satellites.value = ""
            _debugInfo.value = "Durduruldu"
        }
    }

    @Synchronized
    fun refresh(context: Context) {
        val app = context.applicationContext
        appContext = app
        val hasPermission = ContextCompat.checkSelfPermission(
            app,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (!hasPermission) {
            _status.value = SpeedStatus.NO_PERMISSION
            _debugInfo.value = "Konum izni yok"
            if (isRegistered) {
                unregisterListener()
            }
            return
        }

        // İzin sonradan verildiyse süreci sıcak tutmak için taban sayaç al
        if (!warmUpRetained) {
            warmUpRetained = true
            refCount++
        }

        if (_status.value != SpeedStatus.OK) {
            _status.value = checkInitialStatus(app)
        }

        registerListenerIfNeeded(app)
        startTimeoutWatchdog()
    }

    private fun registerListenerIfNeeded(app: Context) {
        val hasPermission = ContextCompat.checkSelfPermission(
            app,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (!hasPermission) {
            _status.value = SpeedStatus.NO_PERMISSION
            _debugInfo.value = "Konum izni yok"
            if (isRegistered) {
                unregisterListener()
            }
            return
        }

        val lm = locationManager ?: (app.getSystemService(Context.LOCATION_SERVICE) as? LocationManager).also {
            locationManager = it
        }

        if (lm == null) {
            _status.value = SpeedStatus.GPS_OFF
            _debugInfo.value = "LocationManager yok"
            return
        }

        val isGpsEnabled = try {
            lm.isProviderEnabled(LocationManager.GPS_PROVIDER)
        } catch (e: Exception) {
            false
        }

        if (!isGpsEnabled) {
            _status.value = SpeedStatus.GPS_OFF
        } else if (_status.value != SpeedStatus.OK) {
            _status.value = SpeedStatus.SEARCHING
        }

        if (!isRegistered) {
            try {
                lm.requestLocationUpdates(
                    LocationManager.GPS_PROVIDER,
                    1000L,
                    0f,
                    locationListener,
                    Looper.getMainLooper()
                )
                isRegistered = true
                _debugInfo.value = if (isGpsEnabled) "GPS dinleniyor, sinyal aranıyor..." else "GPS kapalı (kayıtlı)"
            } catch (e: IllegalArgumentException) {
                Log.w(TAG, "GPS_PROVIDER mevcut değil: ${e.message}")
                _status.value = SpeedStatus.GPS_OFF
                _debugInfo.value = "GPS provider mevcut değil"
            } catch (e: SecurityException) {
                Log.w(TAG, "Güvenlik hatası: ${e.message}")
                _status.value = SpeedStatus.NO_PERMISSION
                _debugInfo.value = "İzin güvenlik hatası"
            } catch (e: Exception) {
                Log.w(TAG, "Konum kaydı hatası: ${e.message}")
                _status.value = SpeedStatus.GPS_OFF
                _debugInfo.value = "Hata: ${e.message}"
            }
        }

        // GNSS Status Callback kaydı
        if (!isGnssRegistered) {
            try {
                lm.registerGnssStatusCallback(gnssCallback, Handler(Looper.getMainLooper()))
                isGnssRegistered = true
            } catch (e: SecurityException) {
                Log.w(TAG, "GNSS callback güvenlik hatası: ${e.message}")
            } catch (e: Exception) {
                Log.w(TAG, "GNSS callback kayıt hatası: ${e.message}")
            }
        }
    }

    private fun unregisterListener() {
        if (isRegistered) {
            try {
                locationManager?.removeUpdates(locationListener)
            } catch (e: Exception) {
                Log.w(TAG, "removeUpdates hatası: ${e.message}")
            }
            isRegistered = false
        }

        if (isGnssRegistered) {
            try {
                locationManager?.unregisterGnssStatusCallback(gnssCallback)
            } catch (e: Exception) {
                Log.w(TAG, "unregisterGnssStatusCallback hatası: ${e.message}")
            }
            isGnssRegistered = false
        }
    }

    private fun handleNewLocation(location: Location) {
        totalLocationsReceived++

        val rawSpeedMs: Float
        val source: String

        // A1: location.hasSpeed() true ise konum accuracy'sine BAKMA;
        // hasSpeedAccuracy() true ve speedAccuracyMetersPerSecond > 5 ise atla, değilse speed'i kullan.
        if (location.hasSpeed()) {
            if (location.hasSpeedAccuracy() && location.speedAccuracyMetersPerSecond > 5f) {
                totalDroppedLocations++
                lastDropReason = "Hız sapması yüksek (${location.speedAccuracyMetersPerSecond.toInt()}m/s > 5m/s)"
                updateDebugInfo()
                return
            }
            rawSpeedMs = location.speed
            source = "speed"
        } else {
            // hasSpeed() false ise (konumlardan hesaplanan hız) accuracy > 60 m olanları atla.
            if (location.hasAccuracy() && location.accuracy > 60f) {
                totalDroppedLocations++
                lastDropReason = "Doğruluk düşük (${location.accuracy.toInt()}m > 60m)"
                updateDebugInfo()
                return
            }

            val prev = lastValidLocation
            if (prev != null) {
                val dtNanos = location.elapsedRealtimeNanos - prev.elapsedRealtimeNanos
                val dtSec = dtNanos / 1_000_000_000.0
                if (dtSec in 0.5..5.0) {
                    val dist = prev.distanceTo(location)
                    rawSpeedMs = (dist / dtSec).toFloat()
                    source = "hesap"
                } else {
                    rawSpeedMs = 0f
                    source = "dt_aralik_disi"
                }
            } else {
                rawSpeedMs = 0f
                source = "ilk_konum"
            }
        }

        // v < 0.8 m/s ise 0 kabul et ve doğrudan 0 yaz. Aksi halde üstel yumuşatma (alpha 0.5)
        if (rawSpeedMs < 0.8f) {
            smoothedSpeedMs = 0f
            _currentSpeedKmH.value = 0
        } else {
            smoothedSpeedMs = if (smoothedSpeedMs == 0f) {
                rawSpeedMs
            } else {
                0.5f * rawSpeedMs + 0.5f * smoothedSpeedMs
            }
            val kmh = (smoothedSpeedMs * 3.6f).roundToInt().coerceAtLeast(0)
            _currentSpeedKmH.value = kmh
        }

        lastValidLocation = location
        lastValidLocationTimeMs = SystemClock.elapsedRealtime()
        lastSource = source

        // A5: İlk geçerli konum alındığında durum hız 0 olsa bile OK olur
        _status.value = SpeedStatus.OK
        updateDebugInfo()
    }

    private fun updateDebugInfo() {
        val ttffStr = firstFixTimeMs?.let { "${it}ms" } ?: "N/A"
        val satStr = _satellites.value.ifBlank { "N/A" }
        val accStr = lastValidLocation?.let { if (it.hasAccuracy()) "${it.accuracy.toInt()}m" else "N/A" } ?: "N/A"
        _debugInfo.value = "K: $lastSource | Hız: ${_currentSpeedKmH.value} km/s | Toplam: $totalLocationsReceived | Atılan: $totalDroppedLocations ($lastDropReason) | Fix: $ttffStr | $satStr | Acc: $accStr"
    }

    private fun startTimeoutWatchdog() {
        timeoutJob?.cancel()
        timeoutJob = scope.launch {
            while (isActive) {
                delay(1000L)
                if (isRegistered && _status.value == SpeedStatus.OK) {
                    val elapsed = SystemClock.elapsedRealtime() - lastValidLocationTimeMs
                    if (elapsed >= 4000L) {
                        _currentSpeedKmH.value = 0
                        smoothedSpeedMs = 0f
                        _status.value = SpeedStatus.SEARCHING
                        _debugInfo.value = "4 sn veri gelmedi, GPS aranıyor..."
                    }
                }
            }
        }
    }

    private fun stopTimeoutWatchdog() {
        timeoutJob?.cancel()
        timeoutJob = null
    }
}
