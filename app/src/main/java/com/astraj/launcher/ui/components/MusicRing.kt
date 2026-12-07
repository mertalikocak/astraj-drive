package com.astraj.launcher.ui.components

import android.util.Log
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import com.astraj.launcher.domain.model.MusicAnimIntensity
import com.astraj.launcher.ui.theme.OpelPrimaryRed
import kotlinx.coroutines.isActive

private const val TAG = "MusicRing"
private const val BAR_COUNT_NORMAL = 60
private const val BAR_COUNT_LOW_FPS = 36

// ~1.4 sn periyot için açısal hız (2 * PI / 1.4)
private const val BASE_OMEGA = (2.0 * Math.PI / 1.4).toFloat()

@Composable
fun MusicRing(
    isPlaying: Boolean,
    isScreenVisible: Boolean = true,
    intensity: MusicAnimIntensity = MusicAnimIntensity.HIGH,
    color: Color = OpelPrimaryRed,
    modifier: Modifier = Modifier
) {
    // Sadece Canvas içinde okunan primitive state'ler (Canvas dışında recomposition tetiklemez)
    val timeSecState = remember { mutableFloatStateOf(0f) }
    val fadeState = remember { mutableFloatStateOf(if (isPlaying && isScreenVisible) 1f else 0f) }
    val lowFpsFallbackState = remember { mutableStateOf(false) }

    val currentIntensity by rememberUpdatedState(intensity)

    // 36 çubuk ve 24 çubuk (düşük FPS yedeği) için önceden hesaplanmış açı/trigonometri dizileri
    val angles36 = remember {
        FloatArray(BAR_COUNT_NORMAL) { i -> (i * 2.0 * Math.PI / BAR_COUNT_NORMAL).toFloat() }
    }
    val cosAngles36 = remember {
        FloatArray(BAR_COUNT_NORMAL) { i -> kotlin.math.cos(angles36[i]) }
    }
    val sinAngles36 = remember {
        FloatArray(BAR_COUNT_NORMAL) { i -> kotlin.math.sin(angles36[i]) }
    }

    val angles24 = remember {
        FloatArray(BAR_COUNT_LOW_FPS) { i -> (i * 2.0 * Math.PI / BAR_COUNT_LOW_FPS).toFloat() }
    }
    val cosAngles24 = remember {
        FloatArray(BAR_COUNT_LOW_FPS) { i -> kotlin.math.cos(angles24[i]) }
    }
    val sinAngles24 = remember {
        FloatArray(BAR_COUNT_LOW_FPS) { i -> kotlin.math.sin(angles24[i]) }
    }

    // Normalizasyon için kare başına tahsis yapmayan sabit tampon dizi
    val rawWaveBuffer = remember { FloatArray(BAR_COUNT_NORMAL) }

    // Sistem animasyon ölçeğinden (Animator duration scale) tamamen bağımsız gerçek zaman döngüsü
    LaunchedEffect(isPlaying, isScreenVisible) {
        if (!isScreenVisible) {
            fadeState.floatValue = 0f
            return@LaunchedEffect
        }

        var lastFrameNanos = 0L
        var perfWindowMs = 0f
        var perfFrameCount = 0

        if (isPlaying) {
            while (isActive) {
                withFrameNanos { frameNanos ->
                    if (lastFrameNanos == 0L) {
                        lastFrameNanos = frameNanos
                        return@withFrameNanos
                    }
                    val deltaNanos = frameNanos - lastFrameNanos
                    lastFrameNanos = frameNanos
                    val dtSec = (deltaNanos / 1_000_000_000f).coerceIn(0f, 0.25f)
                    val dtMs = deltaNanos / 1_000_000f

                    // Hareket şiddetine göre zaman hızı ölçeklenir (0.6x / 1.0x / 1.5x)
                    val speedScale = currentIntensity.scaleFactor
                    val nextTime = timeSecState.floatValue + dtSec * speedScale
                    timeSecState.floatValue = if (nextTime > 10000f) nextTime - 10000f else nextTime

                    if (fadeState.floatValue < 1f) {
                        fadeState.floatValue = (fadeState.floatValue + dtSec * 4.0f).coerceAtMost(1f)
                    }

                    // 2 sn boyunca ortalama kare süresi > 40 ms ise otomatik 24 çubuğa düşür
                    if (!lowFpsFallbackState.value && dtMs in 1f..500f) {
                        perfWindowMs += dtMs
                        perfFrameCount++
                        if (perfWindowMs >= 2000f) {
                            val avgFrameMs = perfWindowMs / perfFrameCount
                            if (avgFrameMs > 40f) {
                                lowFpsFallbackState.value = true
                                Log.w(
                                    TAG,
                                    "Düşük kare hızı algılandı (2 sn ort: ${avgFrameMs.toInt()} ms > 40 ms). Çubuk sayısı $BAR_COUNT_LOW_FPS'ya düşürüldü ve dalga hesabı sadeleştirildi."
                                )
                            }
                            perfWindowMs = 0f
                            perfFrameCount = 0
                        }
                    }
                }
            }
        } else {
            // Müzik durduğunda hareket ve görünürlük yumuşakça söner, ardından döngü tamamen durur
            while (isActive && fadeState.floatValue > 0.005f) {
                withFrameNanos { frameNanos ->
                    if (lastFrameNanos == 0L) {
                        lastFrameNanos = frameNanos
                        return@withFrameNanos
                    }
                    val deltaNanos = frameNanos - lastFrameNanos
                    lastFrameNanos = frameNanos
                    val dtSec = (deltaNanos / 1_000_000_000f).coerceIn(0f, 0.25f)

                    val nextTime = timeSecState.floatValue + dtSec * currentIntensity.scaleFactor * 0.5f
                    timeSecState.floatValue = if (nextTime > 10000f) nextTime - 10000f else nextTime

                    fadeState.floatValue = (fadeState.floatValue - dtSec * 3.2f).coerceAtLeast(0f)
                }
            }
            fadeState.floatValue = 0f
        }
    }

    // Tek bir Canvas üzerinde yüksek performanslı çizim (0 nesne tahsisi)
    Canvas(modifier = modifier) {
        val currentFade = fadeState.floatValue
        if (currentFade <= 0.005f) return@Canvas

        val currentTime = timeSecState.floatValue
        val isLowFps = lowFpsFallbackState.value
        val activeIntensity = currentIntensity

        val centerX = size.width / 2f
        val centerY = size.height / 2f
        val radius = kotlin.math.min(size.width, size.height) / 2f
        if (radius <= 1f) return@Canvas

        // Tüm ölçüler merkez bileşenin yarıçapından (%) türetilir:
        // İç yarıçap: merkez bileşenin dış halkasının hemen dışı (%103.5 R)
        val innerRadius = radius * 1.035f
        // Taban uzunluğu: yarıçapın %4'ü (zarif başlangıç çizgisi)
        val baseLen = radius * 0.04f
        // Tepe uzunluğu: yarıçapın %22'si * şiddet çarpanı (en fazla yarıçapın %32'si)
        val peakRatio = (0.22f * activeIntensity.scaleFactor).coerceAtMost(0.32f)
        val peakLen = radius * peakRatio
        val lenRange = (peakLen - baseLen).coerceAtLeast(1f)

        // İnce, keskin ve OEM kadran hissi veren çizgi kalınlığı (en az 1.8 px)
        val strokeWidth = (radius * 0.022f).coerceIn(1.8f, 4.5f)

        val barCount = if (isLowFps) BAR_COUNT_LOW_FPS else BAR_COUNT_NORMAL
        val angles = if (isLowFps) angles24 else angles36
        val cosArr = if (isLowFps) cosAngles24 else cosAngles36
        val sinArr = if (isLowFps) sinAngles24 else sinAngles36

        val phase1 = currentTime * BASE_OMEGA
        val phase2 = currentTime * BASE_OMEGA * 1.38f
        val phase3 = currentTime * BASE_OMEGA * 2.15f

        // 1. Geçiş: Ham dalga değerlerini hesapla ve min/max aralığını bul
        var minRaw = Float.MAX_VALUE
        var maxRaw = -Float.MAX_VALUE

        for (i in 0 until barCount) {
            val theta = angles[i]
            val raw = if (isLowFps) {
                // Düşük FPS modunda sadeleştirilmiş dalga hesabı
                val w1 = kotlin.math.sin(theta * 4f - phase1)
                val w2 = kotlin.math.cos(theta * 3f + phase2)
                w1 * 0.65f + w2 * 0.35f
            } else {
                // Normal modda zamanla kayan ve çubuklar arası faz farkı olan sinüs karışımı
                val w1 = kotlin.math.sin(theta * 4f - phase1)
                val w2 = kotlin.math.sin(theta * 7f + phase2)
                val w3 = kotlin.math.cos(theta * 2f - phase3)
                w1 * 0.48f + w2 * 0.34f + w3 * 0.18f
            }
            rawWaveBuffer[i] = raw
            if (raw < minRaw) minRaw = raw
            if (raw > maxRaw) maxRaw = raw
        }

        val rawSpan = (maxRaw - minRaw).coerceAtLeast(0.001f)

        // 2. Geçiş: 0..1 aralığına tam normalize et ve çubukları çiz
        for (i in 0 until barCount) {
            // Dalga 0..1 aralığını tam olarak kullanır, keskin tepe eğrisiyle daha akıcı görünür
            val normWave = ((rawWaveBuffer[i] - minRaw) / rawSpan).coerceIn(0f, 1f)
            val wave = normWave * (0.40f + 0.60f * normWave)

            // Çubuk yüksekliği = taban + (tepe - taban) * dalga
            val barHeight = baseLen + lenRange * wave * currentFade

            val cosA = cosArr[i]
            val sinA = sinArr[i]

            val startX = centerX + innerRadius * cosA
            val startY = centerY + innerRadius * sinA
            val endX = centerX + (innerRadius + barHeight) * cosA
            val endY = centerY + (innerRadius + barHeight) * sinA

            // Kısa çizgiler daha zarif, zirveler tam parlaklıkta
            val barAlpha = (0.72f + 0.28f * wave) * currentFade

            // Koyu zeminde yüksek kontrast için tepe noktalarında parlak vurgu tonu
            val r = (color.red + (1f - color.red) * wave * 0.45f).coerceIn(0f, 1f)
            val g = (color.green + 0.22f * wave).coerceIn(0f, 1f)
            val b = (color.blue + 0.18f * wave).coerceIn(0f, 1f)

            drawLine(
                color = Color(red = r, green = g, blue = b, alpha = barAlpha),
                start = Offset(startX, startY),
                end = Offset(endX, endY),
                strokeWidth = strokeWidth,
                cap = StrokeCap.Round
            )
        }
    }
}
