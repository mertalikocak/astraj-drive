package com.astraj.launcher.diagnostic

import android.content.ContentValues
import android.content.Context
import android.content.pm.PackageManager
import android.database.ContentObserver
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.os.Handler
import android.os.Looper
import android.provider.MediaStore
import android.provider.Settings
import android.util.Log
import com.astraj.launcher.service.ScreenDisplayMode
import com.astraj.launcher.service.TopwayBrightnessController
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.BufferedReader
import java.io.File
import java.io.FileWriter
import java.io.InputStreamReader
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger
import java.util.regex.Pattern

/**
 * Diagnostic recorder for Astra J headlight rotary switch (AUTO/Manual) & screen brightness
 * on Topway / FOR-X Android headunits.
 */
object LightDiagnosticRecorder {
    private const val TAG = "LightDiag"
    private const val FILE_NAME = "light_diag_log.txt"
    private const val MAX_UI_LINES = 800

    private val timeFormat = SimpleDateFormat("HH:mm:ss.SSS", Locale.US)
    private val exportDateFormat = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US)
    private val lock = Any()
    private val fileExecutor = Executors.newSingleThreadExecutor()
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    private val _logs = MutableStateFlow<List<String>>(emptyList())
    val logs: StateFlow<List<String>> = _logs.asStateFlow()

    private val _isRecording = MutableStateFlow(false)
    val isRecording: StateFlow<Boolean> = _isRecording.asStateFlow()
    private val recordingFlag = AtomicBoolean(false)

    private val markerCounter = AtomicInteger(0)
    private val matchedCount = AtomicInteger(0)
    private val rawCount = AtomicInteger(0)

    private var logcatJob: Job? = null
    private var backlightJob: Job? = null
    private var logcatProcess: Process? = null
    private var systemObserver: ContentObserver? = null
    private var globalObserver: ContentObserver? = null
    private var secureObserver: ContentObserver? = null
    private var initialProps: Map<String, String> = emptyMap()
    private var initialSystemSettings: Map<String, String> = emptyMap()
    private var initialGlobalSettings: Map<String, String> = emptyMap()

    private val ignorePattern = Pattern.compile(
        "(LightDiag|TopwayBtWatcher|OpenGLRenderer|SurfaceFlinger|libEGL|BufferQueue|BLASTBufferQueue|ViewRootImpl|InsetsController|InputMethodManager|Choreographer|ImeTracker)"
    )

    private val matchPattern = Pattern.compile(
        "(?i)(can|mcu|ill|light|lamp|bright|back|dim|twutil|twservice|carinf|carservice|com\\.tw|serial|uart|powermanager|displaypower|night|day|headlight|gmlan|opel|0x[0-9a-f]{2,}|broadcast|keyevent|backlight|dofun|illumin|mode|theme|auto|setting|brightseekbar|carsetting)"
    )

    private fun getLogFile(context: Context): File {
        val dir = context.getExternalFilesDir(null) ?: context.filesDir
        if (!dir.exists()) dir.mkdirs()
        return File(dir, FILE_NAME)
    }

    private fun logLine(context: Context, line: String, showInUi: Boolean = true) {
        val ts = synchronized(timeFormat) { timeFormat.format(Date()) }
        val formatted = "[$ts] $line"

        if (showInUi) {
            Log.d(TAG, line)
            synchronized(lock) {
                val updated = _logs.value.toMutableList()
                updated.add(formatted)
                if (updated.size > MAX_UI_LINES) {
                    updated.removeAt(0)
                }
                _logs.value = updated
            }
        }

        val appContext = context.applicationContext
        fileExecutor.execute {
            try {
                FileWriter(getLogFile(appContext), true).use { writer ->
                    writer.appendLine(formatted)
                }
            } catch (e: Exception) {
                Log.e(TAG, "Failed writing diagnostic line", e)
            }
        }
    }

    fun startRecording(context: Context) {
        if (recordingFlag.getAndSet(true)) {
            logLine(context, "[INFO] Kayit zaten aktif.")
            return
        }
        _isRecording.value = true

        val appContext = context.applicationContext
        markerCounter.set(0)
        matchedCount.set(0)
        rawCount.set(0)

        logLine(appContext, "==================================================")
        logLine(appContext, "[KAYIT BASLADI] Far anahtarini sirayla cevirin (AUTO kapat -> ac -> 1 -> 2 -> 0)")
        logLine(appContext, "[SNAPSHOT] ${readBrightnessSnapshot(appContext)}")
        logLine(appContext, "[SNAPSHOT] ${readBacklightSnapshot()}")

        registerSettingsObservers(appContext)
        startBacklightPolling(appContext)

        logcatJob = scope.launch {
            initialProps = readPropsMap()
            initialSystemSettings = readSettingsMap(appContext, Settings.System.CONTENT_URI)
            initialGlobalSettings = readSettingsMap(appContext, Settings.Global.CONTENT_URI)
            logLine(
                appContext,
                "[SNAPSHOT] getprop=${initialProps.size}, sys=${initialSystemSettings.size}, global=${initialGlobalSettings.size}"
            )

            try {
                Runtime.getRuntime().exec(arrayOf("logcat", "-c")).waitFor()
            } catch (_: Exception) {
            }

            try {
                val process = ProcessBuilder("logcat", "-v", "threadtime", "-T", "1")
                    .redirectErrorStream(true)
                    .start()
                logcatProcess = process
                val reader = BufferedReader(InputStreamReader(process.inputStream))

                while (isActive && _isRecording.value) {
                    val line = reader.readLine() ?: break
                    if (line.isBlank()) continue
                    if (ignorePattern.matcher(line).find()) continue

                    if (matchPattern.matcher(line).find()) {
                        matchedCount.incrementAndGet()
                        logLine(appContext, "[MATCH] $line", showInUi = true)
                    } else {
                        rawCount.incrementAndGet()
                        logLine(appContext, "[RAW] $line", showInUi = false)
                    }
                }
            } catch (t: Throwable) {
                if (_isRecording.value) {
                    logLine(appContext, "[HATA] Logcat okuma hatasi: ${t.javaClass.simpleName}: ${t.message}")
                }
            }
        }
    }

    fun stopRecording(context: Context) {
        val appContext = context.applicationContext
        val wasRecording = recordingFlag.getAndSet(false)
        _isRecording.value = false

        try {
            logcatProcess?.destroy()
        } catch (_: Exception) {
        }
        logcatProcess = null

        logcatJob?.cancel()
        logcatJob = null

        backlightJob?.cancel()
        backlightJob = null

        unregisterSettingsObservers(appContext)

        if (!wasRecording) return

        scope.launch {
            val endProps = readPropsMap()
            var diffCount = 0
            for ((k, newVal) in endProps) {
                val oldVal = initialProps[k]
                if (oldVal != newVal) {
                    diffCount++
                    logLine(appContext, "[PROP DIFF] $k: ${oldVal ?: "<yok>"} -> $newVal")
                }
            }
            for ((k, oldVal) in initialProps) {
                if (!endProps.containsKey(k)) {
                    diffCount++
                    logLine(appContext, "[PROP DIFF] $k: $oldVal -> <silindi>")
                }
            }
            if (diffCount == 0) {
                logLine(appContext, "[PROP DIFF] Degisen system property bulunamadi.")
            }

            val endSystem = readSettingsMap(appContext, Settings.System.CONTENT_URI)
            logSettingsDiff(appContext, "SYS DIFF", initialSystemSettings, endSystem)

            val endGlobal = readSettingsMap(appContext, Settings.Global.CONTENT_URI)
            logSettingsDiff(appContext, "GLOBAL DIFF", initialGlobalSettings, endGlobal)

            logLine(appContext, "[SON DURUM] ${readBrightnessSnapshot(appContext)}")
            logLine(appContext, "[SON DURUM] ${readBacklightSnapshot()}")
            logLine(
                appContext,
                "[KAYIT DURDU] Eslesen: ${matchedCount.get()} satir | Ham (dosyada): ${rawCount.get()} satir"
            )
            logLine(appContext, "==================================================")
        }
    }

    fun addMarker(context: Context, note: String = "") {
        val appContext = context.applicationContext
        val idx = markerCounter.incrementAndGet()
        val notePart = if (note.isNotBlank()) " $note |" else ""
        val sysBright = try {
            Settings.System.getInt(appContext.contentResolver, Settings.System.SCREEN_BRIGHTNESS)
        } catch (_: Exception) {
            -1
        }
        val bl = readBacklightCompact()
        logLine(appContext, "=== [MARKER #$idx]$notePart sysBright=$sysBright | bl=$bl ===")
    }

    fun runSystemScan(context: Context) {
        val appContext = context.applicationContext
        scope.launch {
            logLine(appContext, "--- [SISTEM TARAMASI BASLADI] ---")

            // 1. Installed packages matching automotive/Topway keywords
            try {
                val pm = appContext.packageManager
                @Suppress("DEPRECATION")
                val packages = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    pm.getInstalledPackages(PackageManager.PackageInfoFlags.of(0))
                } else {
                    pm.getInstalledPackages(0)
                }
                val keywords = listOf("tw", "can", "car", "mcu", "syu", "topway", "opel", "gm", "backlight", "light")
                val matchedPkgs = packages
                    .map { it.packageName }
                    .filter { pkg -> keywords.any { kw -> pkg.contains(kw, ignoreCase = true) } }
                    .sorted()
                logLine(appContext, "[SCAN PKG] Eslesen paket (${matchedPkgs.size}): ${matchedPkgs.joinToString(", ")}")
            } catch (e: Exception) {
                logLine(appContext, "[SCAN PKG HATA] ${e.message}")
            }

            // 2. /sys/class/backlight inspection
            logLine(appContext, "[SCAN BACKLIGHT] ${readBacklightSnapshot()}")

            // 3. Settings.System & Settings.Global matching keys
            val settingKeywords = listOf("bright", "ill", "light", "tw", "back", "night", "day", "car", "can", "mcu", "dim")
            scanSettingsUri(appContext, Settings.System.CONTENT_URI, "System", settingKeywords)
            scanSettingsUri(appContext, Settings.Global.CONTENT_URI, "Global", settingKeywords)

            // 4. getprop filtered
            val propPattern = Pattern.compile("(?i)(tw|topway|can|mcu|ill|bright|back|car|forx|ts10|ts18)")
            val props = readPropsMap()
            var propHits = 0
            for ((k, v) in props) {
                if (propPattern.matcher(k).find() || propPattern.matcher(v).find()) {
                    propHits++
                    logLine(appContext, "[SCAN PROP] $k = $v")
                }
            }
            if (propHits == 0) {
                logLine(appContext, "[SCAN PROP] Eslesen property yok.")
            }

            // 5. TWUtil reflection dump
            val twUtilLines = TopwayBrightnessController.dumpTwUtilApi()
            for (twLine in twUtilLines) {
                logLine(appContext, "[SCAN TWUTIL] $twLine")
            }

            logLine(appContext, "--- [SISTEM TARAMASI BITTI] ---")
        }
    }

    fun testSetBrightness(
        context: Context,
        targetLevel: Int,
        isNightMode: Boolean = true
    ): Boolean {
        val appContext = context.applicationContext
        val clamped = targetLevel.coerceIn(
            TopwayBrightnessController.MIN_LEVEL,
            TopwayBrightnessController.MAX_LEVEL
        )
        val arg1 = if (isNightMode) 1 else 0

        scope.launch {
            val beforeSys = readBrightnessSnapshot(appContext)
            val beforeTw = TopwayBrightnessController.readBrightnessLevelsSnapshot(appContext)
            logLine(appContext, "[TEST] TWUtil parlaklik -> $clamped (night=$isNightMode) ONCE: $beforeTw | $beforeSys")

            val res = TopwayBrightnessController.setBrightnessLevel(appContext, clamped, isNightMode)
            res.fold(
                onSuccess = { lvl ->
                    logLine(appContext, "[TEST] TWUtil write(0x0204, $arg1, $lvl) OK")
                },
                onFailure = { err ->
                    logLine(appContext, "[TEST HATA] TWUtil parlaklik basarisiz: ${err.message}")
                }
            )

            delay(350)
            val afterSys = readBrightnessSnapshot(appContext)
            val afterTw = TopwayBrightnessController.readBrightnessLevelsSnapshot(appContext)
            logLine(appContext, "[TEST] TWUtil parlaklik -> $clamped SONRA: $afterTw | $afterSys")
        }
        return true
    }

    fun testSetScreenDisplayMode(
        context: Context,
        mode: ScreenDisplayMode
    ) {
        val appContext = context.applicationContext
        scope.launch {
            val res = TopwayBrightnessController.setScreenDisplayMode(appContext, mode)
            res.fold(
                onSuccess = { (brightArg, appliedMode) ->
                    logLine(
                        appContext,
                        "[TEST] TWUtil write(0x0102, $brightArg, ${appliedMode.code}) -> ${appliedMode.name} OK"
                    )
                },
                onFailure = { err ->
                    logLine(
                        appContext,
                        "[TEST HATA] TWUtil ekran modu (${mode.name}) basarisiz: ${err.message}"
                    )
                }
            )
        }
    }

    fun testProbeScreenMode(context: Context) {
        val appContext = context.applicationContext
        scope.launch {
            logLine(appContext, "--- [MOD PROBE BASLADI] ---")
            val res = TopwayBrightnessController.probeScreenDisplayModeDay { msg ->
                logLine(appContext, msg)
            }
            res.onFailure { err ->
                logLine(appContext, "[PROBE HATA] ${err.message}")
            }
            logLine(appContext, "--- [MOD PROBE BITTI] ---")
        }
    }

    fun exportToDownloads(context: Context): Result<String> {
        val appContext = context.applicationContext
        return try {
            val srcFile = getLogFile(appContext)
            if (!srcFile.exists() || srcFile.length() == 0L) {
                return Result.failure(IllegalStateException("Kaydedilecek log henüz yok."))
            }

            val timestamp = synchronized(exportDateFormat) { exportDateFormat.format(Date()) }
            val fileName = "astraj_light_diag_$timestamp.txt"

            // Ensure queued writes flush by waiting on fileExecutor
            fileExecutor.submit {}.get()

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                try {
                    val values = ContentValues().apply {
                        put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                        put(MediaStore.Downloads.MIME_TYPE, "text/plain")
                        put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
                    }
                    val resolver = appContext.contentResolver
                    val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                    if (uri != null) {
                        resolver.openOutputStream(uri)?.use { out ->
                            srcFile.inputStream().use { input ->
                                input.copyTo(out)
                            }
                        } ?: throw IllegalStateException("OutputStream acilamadi")
                        val destLabel = "Download/$fileName"
                        logLine(appContext, "[EXPORT] Log kaydedildi: $destLabel")
                        return Result.success(destLabel)
                    }
                } catch (e: Exception) {
                    Log.w(TAG, "MediaStore export failed, falling back to app external dir", e)
                }
            }

            val fallbackDir = appContext.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS) ?: appContext.filesDir
            if (!fallbackDir.exists()) fallbackDir.mkdirs()
            val outFile = File(fallbackDir, fileName)
            srcFile.copyTo(outFile, overwrite = true)
            logLine(appContext, "[EXPORT] Log kaydedildi: ${outFile.absolutePath}")
            Result.success(outFile.absolutePath)
        } catch (t: Throwable) {
            Result.failure(t)
        }
    }

    fun prepareShareFile(context: Context): Result<File> {
        val appContext = context.applicationContext
        return try {
            val srcFile = getLogFile(appContext)
            fileExecutor.submit {}.get()
            if (!srcFile.exists() || srcFile.length() == 0L) {
                return Result.failure(IllegalStateException("Paylaşılacak log henüz yok."))
            }

            val shareDir = File(appContext.cacheDir, "diag_exports").apply {
                if (!exists()) mkdirs()
            }
            shareDir.listFiles()?.forEach { oldFile ->
                if (oldFile.isFile && oldFile.name.endsWith(".txt")) {
                    oldFile.delete()
                }
            }

            val timestamp = synchronized(exportDateFormat) { exportDateFormat.format(Date()) }
            val outFile = File(shareDir, "astraj_light_diag_$timestamp.txt")
            srcFile.copyTo(outFile, overwrite = true)
            Result.success(outFile)
        } catch (t: Throwable) {
            Result.failure(t)
        }
    }

    fun clear(context: Context) {
        val appContext = context.applicationContext
        synchronized(lock) {
            _logs.value = emptyList()
        }
        fileExecutor.execute {
            try {
                val file = getLogFile(appContext)
                if (file.exists()) file.delete()
                file.createNewFile()
            } catch (e: Exception) {
                Log.e(TAG, "Failed clearing diagnostic log file", e)
            }
        }
        logLine(appContext, "--- Log temizlendi ---")
    }

    private fun registerSettingsObservers(appContext: Context) {
        unregisterSettingsObservers(appContext)
        val mainHandler = Handler(Looper.getMainLooper())

        val sysObs = object : ContentObserver(mainHandler) {
            override fun onChange(selfChange: Boolean, uri: Uri?) {
                val key = uri?.lastPathSegment ?: return
                val value = try {
                    Settings.System.getString(appContext.contentResolver, key)
                } catch (_: Exception) {
                    "?"
                }
                logLine(appContext, "[SETTING] System $key = $value")
            }
        }

        val globObs = object : ContentObserver(mainHandler) {
            override fun onChange(selfChange: Boolean, uri: Uri?) {
                val key = uri?.lastPathSegment ?: return
                val value = try {
                    Settings.Global.getString(appContext.contentResolver, key)
                } catch (_: Exception) {
                    "?"
                }
                logLine(appContext, "[SETTING] Global $key = $value")
            }
        }

        val secObs = object : ContentObserver(mainHandler) {
            override fun onChange(selfChange: Boolean, uri: Uri?) {
                val key = uri?.lastPathSegment ?: return
                val value = try {
                    Settings.Secure.getString(appContext.contentResolver, key)
                } catch (_: Exception) {
                    "?"
                }
                logLine(appContext, "[SETTING] Secure $key = $value")
            }
        }

        try {
            appContext.contentResolver.registerContentObserver(Settings.System.CONTENT_URI, true, sysObs)
            appContext.contentResolver.registerContentObserver(Settings.Global.CONTENT_URI, true, globObs)
            appContext.contentResolver.registerContentObserver(Settings.Secure.CONTENT_URI, true, secObs)
            systemObserver = sysObs
            globalObserver = globObs
            secureObserver = secObs
        } catch (e: Exception) {
            logLine(appContext, "[HATA] Settings observer kaydi basarisiz: ${e.message}")
        }
    }

    private fun unregisterSettingsObservers(appContext: Context) {
        systemObserver?.let {
            try {
                appContext.contentResolver.unregisterContentObserver(it)
            } catch (_: Exception) {
            }
        }
        systemObserver = null

        globalObserver?.let {
            try {
                appContext.contentResolver.unregisterContentObserver(it)
            } catch (_: Exception) {
            }
        }
        globalObserver = null

        secureObserver?.let {
            try {
                appContext.contentResolver.unregisterContentObserver(it)
            } catch (_: Exception) {
            }
        }
        secureObserver = null
    }

    private fun readSettingsMap(appContext: Context, uri: Uri): Map<String, String> {
        val map = linkedMapOf<String, String>()
        try {
            appContext.contentResolver.query(uri, arrayOf("name", "value"), null, null, null)?.use { cursor ->
                val nameIdx = cursor.getColumnIndex("name")
                val valIdx = cursor.getColumnIndex("value")
                while (cursor.moveToNext()) {
                    val name = if (nameIdx >= 0) cursor.getString(nameIdx) else null
                    if (!name.isNullOrBlank()) {
                        val value = if (valIdx >= 0) cursor.getString(valIdx) ?: "null" else "null"
                        map[name] = value
                    }
                }
            }
        } catch (e: Exception) {
            logLine(appContext, "[HATA] Settings okuma ($uri): ${e.message}")
        }
        return map
    }

    private fun logSettingsDiff(
        appContext: Context,
        tag: String,
        before: Map<String, String>,
        after: Map<String, String>
    ) {
        var diffs = 0
        for ((k, newVal) in after) {
            val oldVal = before[k]
            if (oldVal != newVal) {
                diffs++
                logLine(appContext, "[$tag] $k: ${oldVal ?: "<yok>"} -> $newVal")
            }
        }
        for ((k, oldVal) in before) {
            if (!after.containsKey(k)) {
                diffs++
                logLine(appContext, "[$tag] $k: $oldVal -> <silindi>")
            }
        }
        if (diffs == 0) {
            logLine(appContext, "[$tag] Degisen ayar bulunamadi.")
        }
    }

    private fun startBacklightPolling(appContext: Context) {
        backlightJob?.cancel()
        backlightJob = scope.launch {
            val lastValues = mutableMapOf<String, String>()
            while (isActive && _isRecording.value) {
                val current = readBacklightValuesMap()
                for ((path, valStr) in current) {
                    val prev = lastValues[path]
                    if (prev != null && prev != valStr) {
                        logLine(appContext, "[BACKLIGHT] $path = $valStr (onceki: $prev)")
                    }
                    lastValues[path] = valStr
                }
                delay(300)
            }
        }
    }

    private fun scanSettingsUri(
        appContext: Context,
        uri: Uri,
        label: String,
        keywords: List<String>
    ) {
        try {
            appContext.contentResolver.query(uri, arrayOf("name", "value"), null, null, null)?.use { cursor ->
                val nameIdx = cursor.getColumnIndex("name")
                val valIdx = cursor.getColumnIndex("value")
                var hits = 0
                while (cursor.moveToNext()) {
                    val name = if (nameIdx >= 0) cursor.getString(nameIdx) ?: "" else ""
                    if (keywords.any { kw -> name.contains(kw, ignoreCase = true) }) {
                        val value = if (valIdx >= 0) cursor.getString(valIdx) ?: "null" else "null"
                        hits++
                        logLine(appContext, "[SCAN $label] $name = $value")
                    }
                }
                if (hits == 0) {
                    logLine(appContext, "[SCAN $label] Eslesen ayar yok.")
                }
            }
        } catch (e: Exception) {
            logLine(appContext, "[SCAN $label HATA] ${e.message}")
        }
    }

    private fun readBrightnessSnapshot(appContext: Context): String {
        val bright = try {
            Settings.System.getInt(appContext.contentResolver, Settings.System.SCREEN_BRIGHTNESS).toString()
        } catch (_: Exception) {
            "?"
        }
        val mode = try {
            Settings.System.getInt(appContext.contentResolver, Settings.System.SCREEN_BRIGHTNESS_MODE).toString()
        } catch (_: Exception) {
            "?"
        }
        return "SCREEN_BRIGHTNESS=$bright, MODE=$mode"
    }

    private fun readBacklightValuesMap(): Map<String, String> {
        val result = linkedMapOf<String, String>()
        val root = File("/sys/class/backlight")
        val dirs = root.listFiles() ?: return result
        val targetFiles = listOf("brightness", "actual_brightness", "max_brightness")
        for (dir in dirs) {
            for (fname in targetFiles) {
                val f = File(dir, fname)
                if (f.exists()) {
                    val value = try {
                        f.readText().trim()
                    } catch (e: Exception) {
                        "err:${e.javaClass.simpleName}"
                    }
                    result["${dir.name}/$fname"] = value
                }
            }
        }
        return result
    }

    private fun readBacklightSnapshot(): String {
        val map = readBacklightValuesMap()
        if (map.isEmpty()) return "/sys/class/backlight bos veya erisilemiyor"
        return map.entries.joinToString(", ") { "${it.key}=${it.value}" }
    }

    private fun readBacklightCompact(): String {
        val map = readBacklightValuesMap()
        if (map.isEmpty()) return "yok"
        return map.entries
            .filter { it.key.endsWith("/brightness") || it.key.endsWith("/actual_brightness") }
            .joinToString(",") { "${it.key}=${it.value}" }
            .ifEmpty { "okunamadi" }
    }

    private fun readPropsMap(): Map<String, String> {
        val map = linkedMapOf<String, String>()
        try {
            val process = ProcessBuilder("getprop").redirectErrorStream(true).start()
            BufferedReader(InputStreamReader(process.inputStream)).use { reader ->
                var line: String?
                while (reader.readLine().also { line = it } != null) {
                    val raw = line ?: continue
                    val sep = raw.indexOf("]: [")
                    if (raw.startsWith("[") && sep > 1 && raw.endsWith("]")) {
                        val key = raw.substring(1, sep)
                        val value = raw.substring(sep + 4, raw.length - 1)
                        map[key] = value
                    }
                }
            }
            process.waitFor()
        } catch (_: Exception) {
        }
        return map
    }
}
