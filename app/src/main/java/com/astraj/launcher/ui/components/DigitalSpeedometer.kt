package com.astraj.launcher.ui.components

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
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
import com.astraj.launcher.ui.theme.OpelTextMuted
import com.astraj.launcher.ui.theme.OpelTextPrimary

// Hız göstergesi alt durum metni boyutu tek bir sabitte toplandı (önceki 8.5sp x 1.8 ≈ 15sp)
val SPEEDOMETER_STATUS_TEXT_SIZE = 15.sp

@Composable
fun DigitalSpeedometer(
    modifier: Modifier = Modifier,
    size: Dp = 190.dp,
    glowIntensity: Float = 0.7f,
    appLanguage: AppLanguage = AppLanguage.TURKISH,
    onLongClick: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val speed by SpeedProvider.currentSpeedKmH.collectAsState()
    val status by SpeedProvider.status.collectAsState()
    val animatedSpeed by animateFloatAsState(targetValue = speed.toFloat(), label = "speedAnim")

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

        // 1. Red Illuminated Outer Accent Ring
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

        // 2. Dark Ring Gap with Red Ambient Glow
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

        // 4. Central Dial Core
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(13.dp)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF2E0206),
                            Color(0xFF140103),
                            Color(0xFF050507)
                        )
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            // Speed Progress Arc
            androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize().padding(8.dp)) {
                val strokeWidth = 3.dp.toPx()
                val sweep = (animatedSpeed / 240f).coerceIn(0f, 1f) * 260f
                // Inactive track
                drawArc(
                    color = Color(0x33444444),
                    startAngle = 140f,
                    sweepAngle = 260f,
                    useCenter = false,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )
                // Active speed track
                if (sweep > 0f) {
                    drawArc(
                        brush = Brush.sweepGradient(
                            colors = listOf(
                                OpelPrimaryRed,
                                Color(0xFFFF5252),
                                OpelPrimaryRed
                            )
                        ),
                        startAngle = 140f,
                        sweepAngle = sweep,
                        useCenter = false,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                }
            }

            // Digital Speed Readout
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "HIZ",
                    color = OpelTextMuted,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp
                )

                Text(
                    text = "${animatedSpeed.toInt()}",
                    color = OpelTextPrimary,
                    fontSize = 44.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.SansSerif,
                    letterSpacing = (-1).sp
                )

                Text(
                    text = "KM/H",
                    color = OpelPrimaryRed,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 2.sp
                )

                if (status != SpeedStatus.OK) {
                    val statusText = when (status) {
                        SpeedStatus.NO_PERMISSION -> AppStrings.permissionRequired(appLanguage)
                        SpeedStatus.GPS_OFF -> AppStrings.locationOff(appLanguage)
                        SpeedStatus.SEARCHING -> AppStrings.searchingGps(appLanguage)
                        SpeedStatus.OK -> ""
                    }

                    Spacer(modifier = Modifier.height(2.dp))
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
