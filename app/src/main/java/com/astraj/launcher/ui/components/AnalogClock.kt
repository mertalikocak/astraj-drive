package com.astraj.launcher.ui.components

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Paint
import android.graphics.RectF
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.astraj.launcher.R
import com.astraj.launcher.ui.theme.OpelMetallicDark
import com.astraj.launcher.ui.theme.OpelMetallicSilver
import com.astraj.launcher.ui.theme.OpelPrimaryRed
import com.astraj.launcher.ui.theme.OpelSecondaryRed
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.util.Calendar
import kotlin.math.cos
import kotlin.math.sin

private var cachedClockLogoBitmap: Bitmap? = null

private data class ClockTime(
    val hours: Int,
    val minutes: Int,
    val seconds: Int,
    val millis: Int
)

@Composable
fun AnalogClock(
    modifier: Modifier = Modifier,
    size: Dp = 190.dp,
    glowIntensity: Float = 0.7f
) {
    val context = LocalContext.current
    val logoBitmap by produceState<Bitmap?>(initialValue = cachedClockLogoBitmap) {
        if (value == null) {
            value = withContext(Dispatchers.IO) {
                try {
                    val bmp = BitmapFactory.decodeResource(context.resources, R.drawable.logo)
                    cachedClockLogoBitmap = bmp
                    bmp
                } catch (e: Exception) {
                    null
                }
            }
        }
    }

    val currentTime by produceState(
        initialValue = {
            val cal = Calendar.getInstance()
            ClockTime(
                cal.get(Calendar.HOUR),
                cal.get(Calendar.MINUTE),
                cal.get(Calendar.SECOND),
                cal.get(Calendar.MILLISECOND)
            )
        }()
    ) {
        while (true) {
            val cal = Calendar.getInstance()
            value = ClockTime(
                cal.get(Calendar.HOUR),
                cal.get(Calendar.MINUTE),
                cal.get(Calendar.SECOND),
                cal.get(Calendar.MILLISECOND)
            )
            delay(500)
        }
    }

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        // 0. Red Cockpit Ambient Halo
        if (glowIntensity > 0.05f) {
            val haloScale = 1.35f + (0.25f * (glowIntensity - 1.0f).coerceAtLeast(0f))
            Box(
                modifier = Modifier
                    .size(size * haloScale)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                OpelPrimaryRed.copy(alpha = (0.85f * glowIntensity).coerceIn(0f, 0.95f)),
                                Color(0xFFFF2A36).copy(alpha = (0.50f * glowIntensity).coerceIn(0f, 0.80f)),
                                Color(0xFFB3000C).copy(alpha = (0.20f * glowIntensity).coerceIn(0f, 0.50f)),
                                Color.Transparent
                            )
                        ),
                        shape = CircleShape
                    )
            )
        }

        // 1. Red Outer Accent Ring
        Box(
            modifier = Modifier
                .fillMaxSize()
                .border(
                    width = 2.5.dp,
                    brush = Brush.sweepGradient(
                        colors = listOf(
                            OpelPrimaryRed,
                            Color(0xFFFF333D),
                            OpelSecondaryRed,
                            Color(0xFFFF5252),
                            OpelPrimaryRed
                        )
                    ),
                    shape = CircleShape
                )
        )

        // 2. Dark Ring Gap
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(5.dp)
                .clip(CircleShape)
                .background(Color(0xFF090304))
                .border(
                    width = 1.dp,
                    color = OpelPrimaryRed.copy(alpha = (0.45f * glowIntensity).coerceIn(0f, 0.85f)),
                    shape = CircleShape
                )
        )

        // 3. Subtle Metallic Silver Ring
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(9.dp)
                .clip(CircleShape)
                .border(
                    width = 1.8.dp,
                    brush = Brush.sweepGradient(
                        colors = listOf(
                            OpelMetallicSilver,
                            OpelMetallicDark,
                            Color.White,
                            OpelMetallicDark,
                            OpelMetallicSilver
                        )
                    ),
                    shape = CircleShape
                )
        )

        // 4. Dial Face
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(13.dp)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF1E0204),
                            Color(0xFF0F0102),
                            Color(0xFF040405)
                        )
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize().padding(10.dp)) {
                val center = Offset(this.size.width / 2f, this.size.height / 2f)
                val radius = this.size.minDimension / 2f

                // Dial logo emblem
                logoBitmap?.let { bmp ->
                    val logoHalfSize = 11f * density
                    val logoCenterY = center.y - radius * 0.35f
                    val dstRect = RectF(
                        center.x - logoHalfSize,
                        logoCenterY - logoHalfSize,
                        center.x + logoHalfSize,
                        logoCenterY + logoHalfSize
                    )
                    val bmpPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
                    drawContext.canvas.nativeCanvas.drawBitmap(bmp, null, dstRect, bmpPaint)
                }

                // Draw Hour & Minute Markers
                for (i in 0 until 60) {
                    val angleDeg = i * 6.0 - 90.0
                    val angleRad = Math.toRadians(angleDeg)
                    val isHour = i % 5 == 0
                    val isCardinal = i % 15 == 0

                    val tickLength = if (isCardinal) 8f * density else if (isHour) 6f * density else 2.5f * density
                    val tickWidth = if (isCardinal) 2.2f else if (isHour) 1.5f else 0.8f
                    val tickColor = if (isCardinal) OpelPrimaryRed else if (isHour) Color.White else Color(0x66AAAAAA)

                    val p1 = Offset(
                        (center.x + (radius - tickLength) * cos(angleRad)).toFloat(),
                        (center.y + (radius - tickLength) * sin(angleRad)).toFloat()
                    )
                    val p2 = Offset(
                        (center.x + radius * cos(angleRad)).toFloat(),
                        (center.y + radius * sin(angleRad)).toFloat()
                    )

                    drawLine(
                        color = tickColor,
                        start = p1,
                        end = p2,
                        strokeWidth = tickWidth,
                        cap = StrokeCap.Round
                    )
                }

                // 12, 3, 6, 9 Numerals
                val numPaint = Paint().apply {
                    color = android.graphics.Color.WHITE
                    textSize = 10f * density
                    textAlign = Paint.Align.CENTER
                    isAntiAlias = true
                    isFakeBoldText = true
                }
                drawContext.canvas.nativeCanvas.drawText("12", center.x, center.y - radius + 18f * density, numPaint)
                drawContext.canvas.nativeCanvas.drawText("6", center.x, center.y + radius - 10f * density, numPaint)
                drawContext.canvas.nativeCanvas.drawText("3", center.x + radius - 12f * density, center.y + 3.5f * density, numPaint)
                drawContext.canvas.nativeCanvas.drawText("9", center.x - radius + 12f * density, center.y + 3.5f * density, numPaint)

                // Hour Hand (takes into account minutes)
                val hourAngleDeg = (currentTime.hours % 12 + currentTime.minutes / 60.0) * 30.0 - 90.0
                val hourAngleRad = Math.toRadians(hourAngleDeg)
                val hourLength = radius * 0.48f

                drawLine(
                    color = Color.White,
                    start = center,
                    end = Offset(
                        (center.x + hourLength * cos(hourAngleRad)).toFloat(),
                        (center.y + hourLength * sin(hourAngleRad)).toFloat()
                    ),
                    strokeWidth = 3.5f * density,
                    cap = StrokeCap.Round
                )

                // Minute Hand (takes into account seconds)
                val minuteAngleDeg = (currentTime.minutes + currentTime.seconds / 60.0) * 6.0 - 90.0
                val minuteAngleRad = Math.toRadians(minuteAngleDeg)
                val minuteLength = radius * 0.72f

                drawLine(
                    color = OpelMetallicSilver,
                    start = center,
                    end = Offset(
                        (center.x + minuteLength * cos(minuteAngleRad)).toFloat(),
                        (center.y + minuteLength * sin(minuteAngleRad)).toFloat()
                    ),
                    strokeWidth = 2.5f * density,
                    cap = StrokeCap.Round
                )

                // Second Hand (Astra J Vibrant Red Needle)
                val secondAngleDeg = currentTime.seconds * 6.0 - 90.0
                val secondAngleRad = Math.toRadians(secondAngleDeg)
                val secondLength = radius * 0.85f

                val secondTip = Offset(
                    (center.x + secondLength * cos(secondAngleRad)).toFloat(),
                    (center.y + secondLength * sin(secondAngleRad)).toFloat()
                )
                val secondTail = Offset(
                    (center.x - 12f * density * cos(secondAngleRad)).toFloat(),
                    (center.y - 12f * density * sin(secondAngleRad)).toFloat()
                )

                drawLine(
                    color = OpelPrimaryRed,
                    start = secondTail,
                    end = secondTip,
                    strokeWidth = 1.2f * density,
                    cap = StrokeCap.Round
                )

                // Center Hub Cap
                drawCircle(
                    color = Color(0xFF1E1E1E),
                    radius = 6f * density,
                    center = center
                )
                drawCircle(
                    color = OpelPrimaryRed,
                    radius = 3f * density,
                    center = center
                )
            }
        }
    }
}
