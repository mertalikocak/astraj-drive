package com.astraj.launcher.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import com.astraj.launcher.ui.theme.OpelPrimaryRed

private const val BAR_COUNT = 48

@Composable
fun MusicRing(
    isPlaying: Boolean,
    color: Color = OpelPrimaryRed,
    modifier: Modifier = Modifier
) {
    // 1. Alpha sönme animasyonu: müzik durunca yumuşakça söner
    val animatedAlpha by animateFloatAsState(
        targetValue = if (isPlaying) 1f else 0f,
        animationSpec = tween(durationMillis = 350),
        label = "musicRingAlpha"
    )

    // 2. Dönen frekans dalgaları fazı (~1.1 sn periyotlu zengin harmonikler)
    val phase by if (isPlaying) {
        val transition = rememberInfiniteTransition(label = "musicRingPhaseTransition")
        transition.animateFloat(
            initialValue = 0f,
            targetValue = (2f * Math.PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1100, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "musicRingPhase"
        )
    } else {
        remember { mutableFloatStateOf(0f) }
    }

    // 3. Müzik vuruş (beat/pump) ritmi (~130 BPM tempo simülasyonu)
    val beat by if (isPlaying) {
        val transition = rememberInfiniteTransition(label = "musicRingBeatTransition")
        transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 460, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "musicRingBeat"
        )
    } else {
        remember { mutableFloatStateOf(0f) }
    }

    // 4. 48 çubuğun radyal açıları ve trigonometrisi tek seferde önceden hesaplanır
    val cosAngles = remember {
        FloatArray(BAR_COUNT) { i ->
            val rad = (i * 2.0 * Math.PI / BAR_COUNT).toFloat()
            kotlin.math.cos(rad)
        }
    }
    val sinAngles = remember {
        FloatArray(BAR_COUNT) { i ->
            val rad = (i * 2.0 * Math.PI / BAR_COUNT).toFloat()
            kotlin.math.sin(rad)
        }
    }

    // 5. Tek bir Canvas üzerinde yüksek performanslı çizim (0 nesne tahsisi)
    Canvas(modifier = modifier) {
        val currentAlpha = animatedAlpha
        if (currentAlpha <= 0.005f) return@Canvas

        val currentPhase = phase
        val currentBeat = beat
        val centerX = size.width / 2f
        val centerY = size.height / 2f
        val maxRadius = kotlin.math.min(size.width, size.height) / 2f

        // Belirgin ve dinamik çubuk boyu: min ~3.5dp, max ~22dp
        val maxBarLen = (22f * density).coerceAtMost(maxRadius * 0.26f)
        val minBarLen = 3.5f * density
        val innerRadius = (maxRadius - maxBarLen - 1.5f * density).coerceAtLeast(10f)
        val strokeWidth = (2.4f * density).coerceIn(1.8f * density, 3.2f * density)

        for (i in 0 until BAR_COUNT) {
            val angle = (i * 2.0 * Math.PI / BAR_COUNT).toFloat()

            // Zengin harmonik dalgalar (bas, orta, tiz simülasyonu)
            val w1 = kotlin.math.sin(angle * 4f + currentPhase)
            val w2 = kotlin.math.sin(angle * 7f - currentPhase * 1.8f)
            val w3 = kotlin.math.sin(angle * 11f + currentPhase * 2.5f)
            val rawWave = ((w1 * 0.40f + w2 * 0.35f + w3 * 0.25f) + 1f) * 0.5f

            // Ekolayzer keskinliği: tepe noktalarını belirginleştirir
            val sharpWave = rawWave * rawWave

            // Canlı müzik vuruş (beat pump) ile modülasyon
            val beatMultiplier = 0.72f + 0.38f * currentBeat
            val dynamicNorm = (sharpWave * beatMultiplier).coerceIn(0f, 1f)

            val barLen = minBarLen + (maxBarLen - minBarLen) * dynamicNorm
            val cosA = cosAngles[i]
            val sinA = sinAngles[i]

            val startX = centerX + innerRadius * cosA
            val startY = centerY + innerRadius * sinA
            val endX = centerX + (innerRadius + barLen) * cosA
            val endY = centerY + (innerRadius + barLen) * sinA

            // Zirvelerde daha canlı parlama
            val barAlpha = currentAlpha * (0.50f + 0.50f * dynamicNorm)
            val barColor = if (dynamicNorm > 0.65f) {
                Color(0xFFFF333D).copy(alpha = barAlpha)
            } else {
                color.copy(alpha = barAlpha)
            }

            drawLine(
                color = barColor,
                start = Offset(startX, startY),
                end = Offset(endX, endY),
                strokeWidth = strokeWidth,
                cap = StrokeCap.Round
            )
        }
    }
}
