package com.astraj.launcher.ui.components

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Paint
import android.net.Uri
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.astraj.launcher.domain.model.AppLanguage
import com.astraj.launcher.domain.model.AppStrings
import com.astraj.launcher.service.SpeedProvider
import com.astraj.launcher.service.SpeedStatus
import com.astraj.launcher.ui.theme.OpelMetallicDark
import com.astraj.launcher.ui.theme.OpelMetallicSilver
import com.astraj.launcher.ui.theme.OpelPrimaryRed
import com.astraj.launcher.ui.theme.OpelSecondaryRed
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun AnalogSpeedometer(
    modifier: Modifier = Modifier,
    size: Dp = 190.dp,
    glowIntensity: Float = 0.7f,
    appLanguage: AppLanguage = AppLanguage.TURKISH,
    onLongClick: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val speed by SpeedProvider.currentSpeedKmH.collectAsState()
    val status by SpeedProvider.status.collectAsState()
    val animatedSpeed by animateFloatAsState(targetValue = speed.toFloat(), label = "analogSpeedAnim")

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ ->
        SpeedProvider.refresh(context)
    }

    LaunchedEffect(Unit) {
        val hasPermission = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        if (!hasPermission) {
            permissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        }
    }

    DisposableEffect(context) {
        SpeedProvider.startListening(context)
        onDispose {
            SpeedProvider.stopListening()
        }
    }

    @OptIn(ExperimentalFoundationApi::class)
    Box(
        modifier = modifier
            .size(size)
            .combinedClickable(
                onClick = {},
                onLongClick = {
                    onLongClick?.invoke()
                }
            ),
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

        // 3. Metallic Silver Bezel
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
                            Color(0xFF260205),
                            Color(0xFF140103),
                            Color(0xFF070709)
                        )
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val dialCenter = this.center
                val radius = (this.size.width / 2f) - 6f * density

                // Opel Astra J Speedometer specs:
                // Scale goes from 0 to 260 km/h
                // Angle span: starts at 140 deg, sweeps 260 deg to 40 deg
                val startAngle = 140f
                val totalSweep = 260f
                val maxSpeed = 260f

                val textPaint = Paint().apply {
                    color = android.graphics.Color.WHITE
                    textSize = 8.5f * density
                    textAlign = Paint.Align.CENTER
                    isAntiAlias = true
                    isFakeBoldText = true
                }

                val unitPaint = Paint().apply {
                    color = android.graphics.Color.parseColor("#E10613")
                    textSize = 7.5f * density
                    textAlign = Paint.Align.CENTER
                    isAntiAlias = true
                    isFakeBoldText = true
                }

                // Draw Ticks & Numbers
                for (spd in 0..260 step 10) {
                    val angleDeg = startAngle + (spd / maxSpeed) * totalSweep
                    val angleRad = Math.toRadians(angleDeg.toDouble())

                    val isMajor = spd % 20 == 0
                    val tickLength = if (isMajor) 9f * density else 5f * density
                    val tickWidth = if (isMajor) 1.8f * density else 1f * density
                    val tickColor = if (isMajor) Color.White else Color(0xFF888888)

                    val startX = (dialCenter.x + (radius - tickLength) * cos(angleRad)).toFloat()
                    val startY = (dialCenter.y + (radius - tickLength) * sin(angleRad)).toFloat()
                    val endX = (dialCenter.x + radius * cos(angleRad)).toFloat()
                    val endY = (dialCenter.y + radius * sin(angleRad)).toFloat()

                    drawLine(
                        color = tickColor,
                        start = Offset(startX, startY),
                        end = Offset(endX, endY),
                        strokeWidth = tickWidth,
                        cap = StrokeCap.Round
                    )

                    // Draw Numbers for Major ticks (0, 40, 80, 120, 160, 200, 240)
                    if (spd % 40 == 0) {
                        val textRadius = radius - 14f * density
                        val tx = (dialCenter.x + textRadius * cos(angleRad)).toFloat()
                        val ty = (dialCenter.y + textRadius * sin(angleRad)).toFloat() + 3f * density
                        drawContext.canvas.nativeCanvas.drawText("$spd", tx, ty, textPaint)
                    }
                }

                // KM/H Label
                drawContext.canvas.nativeCanvas.drawText(
                    "KM/H",
                    dialCenter.x,
                    dialCenter.y + radius * 0.42f,
                    unitPaint
                )

                // Digital Speed in lower center
                val digitalSpeedPaint = Paint().apply {
                    color = android.graphics.Color.WHITE
                    textSize = 12f * density
                    textAlign = Paint.Align.CENTER
                    isAntiAlias = true
                    isFakeBoldText = true
                }
                drawContext.canvas.nativeCanvas.drawText(
                    "${animatedSpeed.toInt()}",
                    dialCenter.x,
                    dialCenter.y + radius * 0.22f,
                    digitalSpeedPaint
                )

                // Draw Needle
                val needleAngleDeg = startAngle + (animatedSpeed.coerceIn(0f, 260f) / maxSpeed) * totalSweep
                val needleAngleRad = Math.toRadians(needleAngleDeg.toDouble())
                val needleLength = radius * 0.78f

                val needleTip = Offset(
                    (dialCenter.x + needleLength * cos(needleAngleRad)).toFloat(),
                    (dialCenter.y + needleLength * sin(needleAngleRad)).toFloat()
                )
                val needleTail = Offset(
                    (dialCenter.x - 12f * density * cos(needleAngleRad)).toFloat(),
                    (dialCenter.y - 12f * density * sin(needleAngleRad)).toFloat()
                )

                // Glowing Needle Shadow
                drawLine(
                    color = Color(0x66E10613),
                    start = needleTail,
                    end = needleTip,
                    strokeWidth = 5f * density,
                    cap = StrokeCap.Round
                )

                // Solid Red Astra J Needle
                drawLine(
                    color = OpelPrimaryRed,
                    start = needleTail,
                    end = needleTip,
                    strokeWidth = 2.5f * density,
                    cap = StrokeCap.Round
                )

                // Center Cap Hub
                drawCircle(
                    color = Color(0xFF1A1A1A),
                    radius = 8f * density,
                    center = dialCenter
                )
                drawCircle(
                    color = OpelMetallicSilver,
                    radius = 5f * density,
                    center = dialCenter
                )
                drawCircle(
                    color = OpelPrimaryRed,
                    radius = 2.5f * density,
                    center = dialCenter
                )
            }

            // Status message when not OK
            if (status != SpeedStatus.OK) {
                val statusText = when (status) {
                    SpeedStatus.NO_PERMISSION -> AppStrings.permissionRequired(appLanguage)
                    SpeedStatus.GPS_OFF -> AppStrings.locationOff(appLanguage)
                    SpeedStatus.SEARCHING -> AppStrings.searchingGps(appLanguage)
                    SpeedStatus.OK -> ""
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = 6.dp),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    Box(
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .then(
                                if (status == SpeedStatus.NO_PERMISSION || status == SpeedStatus.GPS_OFF) {
                                    Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable {
                                            try {
                                                if (status == SpeedStatus.NO_PERMISSION) {
                                                    val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                                        data = Uri.fromParts("package", context.packageName, null)
                                                        flags = Intent.FLAG_ACTIVITY_NEW_TASK
                                                    }
                                                    context.startActivity(intent)
                                                } else {
                                                    val intent = Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS).apply {
                                                        flags = Intent.FLAG_ACTIVITY_NEW_TASK
                                                    }
                                                    context.startActivity(intent)
                                                }
                                            } catch (_: Exception) {}
                                        }
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                } else {
                                    Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = statusText,
                            color = if (status == SpeedStatus.SEARCHING) Color(0xFFFFB300) else OpelPrimaryRed,
                            fontSize = SPEEDOMETER_STATUS_TEXT_SIZE,
                            lineHeight = (SPEEDOMETER_STATUS_TEXT_SIZE.value + 3).sp,
                            maxLines = 2,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}
