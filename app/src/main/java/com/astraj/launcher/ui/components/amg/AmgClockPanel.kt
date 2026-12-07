package com.astraj.launcher.ui.components.amg

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.astraj.launcher.domain.model.AppLanguage
import com.astraj.launcher.ui.theme.OpelTextPrimary
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Left section clock/date/day panel with bottom AMG-inspired emblem.
 */
@Composable
fun AmgClockPanel(
    appLanguage: AppLanguage = AppLanguage.TURKISH,
    clockFontSizeSp: Float = 66f,
    modifier: Modifier = Modifier
) {
    var now by remember { mutableStateOf(Date()) }
    val clampedClockSp = clockFontSizeSp.coerceIn(44f, 84f)
    val ratio = (clampedClockSp / 66f).coerceIn(0.65f, 1.30f)

    LaunchedEffect(Unit) {
        while (true) {
            now = Date()
            delay(1_000L)
        }
    }

    val locale = remember(appLanguage) {
        if (appLanguage == AppLanguage.TURKISH) Locale("tr", "TR") else Locale.ENGLISH
    }
    val timeFormat = remember { SimpleDateFormat("HH:mm", Locale.getDefault()) }
    val dateFormat = remember { SimpleDateFormat("dd.MM.yyyy", Locale.getDefault()) }
    val dayFormat = remember(locale) { SimpleDateFormat("EEEE", locale) }

    val dayText = remember(now, dayFormat, locale) {
        dayFormat.format(now).replaceFirstChar { ch ->
            if (ch.isLowerCase()) ch.titlecase(locale) else ch.toString()
        }
    }

    val dropShadow = remember {
        Shadow(
            color = Color.Black.copy(alpha = 0.85f),
            offset = Offset(0f, 3f),
            blurRadius = 12f
        )
    }

    Column(
        modifier = modifier.padding(start = 26.dp, end = 12.dp),
        horizontalAlignment = Alignment.Start,
        verticalArrangement = Arrangement.Center
    ) {
        // Large digital clock
        Text(
            text = timeFormat.format(now),
            style = TextStyle(
                color = OpelTextPrimary,
                fontSize = clampedClockSp.sp,
                fontWeight = FontWeight.Bold,
                fontStyle = FontStyle.Italic,
                letterSpacing = 1.sp,
                shadow = dropShadow
            ),
            maxLines = 1
        )

        Spacer(modifier = Modifier.height((6f * ratio).dp))

        // Date & day centered under clock block
        Column(
            modifier = Modifier.padding(start = (26f * ratio).dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = dateFormat.format(now),
                style = TextStyle(
                    color = OpelTextPrimary,
                    fontSize = (21f * ratio).sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 0.6.sp,
                    shadow = dropShadow
                ),
                maxLines = 1
            )

            Spacer(modifier = Modifier.height((4f * ratio).dp))

            Text(
                text = dayText,
                style = TextStyle(
                    color = Color(0xFFD5D9E2),
                    fontSize = (18f * ratio).sp,
                    fontWeight = FontWeight.Normal,
                    shadow = dropShadow
                ),
                maxLines = 1
            )
        }

        Spacer(modifier = Modifier.height((22f * ratio).dp))

        // Sport slanted stripes + crisp metallic emblem
        AmgEmblemBadge(scaleRatio = ratio)
    }
}

@Composable
private fun AmgEmblemBadge(
    scaleRatio: Float = 1f,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Canvas(modifier = Modifier.size(width = (76f * scaleRatio).dp, height = (22f * scaleRatio).dp)) {
            val h = size.height
            val slant = h * 0.48f
            // 5 progressively weighted slanted bars
            val bars = listOf(
                (0.00f * scaleRatio) to (3.2f * scaleRatio).dp.toPx(),
                (9.5f * scaleRatio) to (3.8f * scaleRatio).dp.toPx(),
                (20.0f * scaleRatio) to (4.6f * scaleRatio).dp.toPx(),
                (31.5f * scaleRatio) to (5.5f * scaleRatio).dp.toPx(),
                (44.0f * scaleRatio) to (7.2f * scaleRatio).dp.toPx()
            )
            val metallicBrush = Brush.verticalGradient(
                colors = listOf(
                    Color(0xFFFFFFFF),
                    Color(0xFFD6DAE2),
                    Color(0xFF9EA5B2)
                )
            )
            bars.forEach { (startDp, widthPx) ->
                val x0 = startDp.dp.toPx()
                val path = Path().apply {
                    moveTo(x0 + slant, 2.dp.toPx())
                    lineTo(x0 + slant + widthPx, 2.dp.toPx())
                    lineTo(x0 + widthPx, h - 2.dp.toPx())
                    lineTo(x0, h - 2.dp.toPx())
                    close()
                }
                drawPath(path = path, brush = metallicBrush)
            }
        }

        Spacer(modifier = Modifier.width((6f * scaleRatio).dp))

        Text(
            text = "Sport",
            style = TextStyle(
                color = Color(0xFFF2F4F8),
                fontSize = (27f * scaleRatio).sp,
                fontWeight = FontWeight.Black,
                fontStyle = FontStyle.Italic,
                letterSpacing = 1.6.sp,
                shadow = Shadow(
                    color = Color.Black.copy(alpha = 0.85f),
                    offset = Offset(0f, 2f),
                    blurRadius = 8f
                )
            ),
            maxLines = 1
        )
    }
}
