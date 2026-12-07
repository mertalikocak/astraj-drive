package com.astraj.launcher.ui.components.amg

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.DeviceThermostat
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.astraj.launcher.ui.theme.OpelPrimaryRed
import com.astraj.launcher.ui.theme.OpelTextPrimary
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

/**
 * Top bar (0-45dp) matching the AMG Performance cockpit layout:
 * Left: red LED accent bar + "2. AMG Performance"
 * Right: ambient temperature (if hardware sensor exists), Bluetooth, Wi-Fi, system clock
 * Bottom: thin red illuminated separator.
 */
@Composable
fun AmgTopBar(
    isBluetoothEnabled: Boolean,
    isWifiConnected: Boolean,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var ambientTempC by remember { mutableStateOf<Float?>(null) }
    var currentTime by remember { mutableStateOf(Date()) }

    val timeFormat = remember { SimpleDateFormat("HH:mm", Locale.getDefault()) }

    LaunchedEffect(Unit) {
        while (true) {
            currentTime = Date()
            delay(5_000L)
        }
    }

    DisposableEffect(context) {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val tempSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_AMBIENT_TEMPERATURE)
        val listener = if (tempSensor != null) {
            object : SensorEventListener {
                override fun onSensorChanged(event: SensorEvent?) {
                    val value = event?.values?.firstOrNull()
                    if (value != null && !value.isNaN() && value in -50f..80f) {
                        ambientTempC = value
                    }
                }

                override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
            }
        } else null

        if (listener != null && tempSensor != null) {
            sensorManager.registerListener(listener, tempSensor, SensorManager.SENSOR_DELAY_NORMAL)
        }

        onDispose {
            if (listener != null) {
                sensorManager?.unregisterListener(listener)
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(45.dp)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF101116),
                        Color(0xFF07080B),
                        Color(0xFF040406)
                    )
                )
            )
    ) {
        // Subtle diagonal metallic slash accent + red illuminated bottom line
        Canvas(modifier = Modifier.fillMaxSize()) {
            val slashLeftX = size.width * 0.44f
            val slashRightX = size.width * 0.56f
            val slashPath = Path().apply {
                moveTo(slashLeftX, 0f)
                lineTo(slashRightX, 0f)
                lineTo(slashRightX - 36.dp.toPx(), size.height)
                lineTo(slashLeftX - 36.dp.toPx(), size.height)
                close()
            }
            drawPath(
                path = slashPath,
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        Color.Transparent,
                        Color(0x55B8000C),
                        Color(0x33FF1E2D),
                        Color.Transparent
                    ),
                    startX = slashLeftX - 36.dp.toPx(),
                    endX = slashRightX
                )
            )

            // Carbon micro-diagonal texture on top bar
            val step = 6.dp.toPx()
            var x = -size.height
            while (x < size.width) {
                drawLine(
                    color = Color.White.copy(alpha = 0.025f),
                    start = Offset(x, size.height),
                    end = Offset(x + size.height, 0f),
                    strokeWidth = 1f
                )
                x += step
            }

            // Thin red illuminated bottom separator
            drawLine(
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        OpelPrimaryRed.copy(alpha = 0.95f),
                        Color(0xFFFF333D),
                        OpelPrimaryRed.copy(alpha = 0.85f),
                        Color(0xAA880008),
                        OpelPrimaryRed.copy(alpha = 0.90f)
                    )
                ),
                start = Offset(0f, size.height - 1f),
                end = Offset(size.width, size.height - 1f),
                strokeWidth = 1.6.dp.toPx()
            )
        }

        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.End
        ) {
            // Right: Temperature | Bluetooth | Wi-Fi | Clock
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = ambientTempC?.let { "${it.roundToInt()}°C" } ?: "--°C",
                        color = OpelTextPrimary.copy(alpha = 0.92f),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Normal
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Icon(
                        imageVector = Icons.Filled.DeviceThermostat,
                        contentDescription = null,
                        tint = Color(0xFFD0D4DC),
                        modifier = Modifier.size(18.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .fillMaxHeight(0.45f)
                        .background(Color.White.copy(alpha = 0.30f))
                )

                Icon(
                    imageVector = Icons.Filled.Bluetooth,
                    contentDescription = "Bluetooth",
                    tint = if (isBluetoothEnabled) OpelTextPrimary else Color.White.copy(alpha = 0.28f),
                    modifier = Modifier.size(19.dp)
                )

                Icon(
                    imageVector = Icons.Filled.Wifi,
                    contentDescription = "Wi-Fi",
                    tint = if (isWifiConnected) OpelTextPrimary else Color.White.copy(alpha = 0.28f),
                    modifier = Modifier.size(19.dp)
                )

                Text(
                    text = timeFormat.format(currentTime),
                    color = OpelTextPrimary,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 0.5.sp
                )
            }
        }
    }
}
