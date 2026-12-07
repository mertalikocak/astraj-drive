package com.astraj.launcher.ui.components.amg

import android.graphics.Bitmap
import android.os.SystemClock
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.astraj.launcher.domain.model.AppLanguage
import com.astraj.launcher.domain.model.AppStrings
import com.astraj.launcher.ui.theme.OpelPrimaryRed
import com.astraj.launcher.ui.theme.OpelTextPrimary
import kotlinx.coroutines.delay

/**
 * Compact floating glossy black music card with thin red illuminated border,
 * album artwork, track/artist metadata, progress bar, and transport controls.
 */
@Composable
fun AmgMusicPlayerCard(
    isPlaying: Boolean,
    mediaTitle: String,
    mediaArtist: String,
    albumArt: Bitmap?,
    durationMs: Long,
    positionMs: Long,
    positionUpdateTimeMs: Long,
    playbackSpeed: Float,
    onPrevious: () -> Unit,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onOpenMedia: () -> Unit,
    appLanguage: AppLanguage = AppLanguage.TURKISH,
    cardWidthDp: Float = 276f,
    modifier: Modifier = Modifier
) {
    var effectivePositionMs by remember(positionMs, positionUpdateTimeMs, durationMs) {
        mutableLongStateOf(positionMs.coerceAtLeast(0L))
    }

    LaunchedEffect(isPlaying, positionMs, positionUpdateTimeMs, durationMs, playbackSpeed) {
        if (durationMs <= 0L) {
            effectivePositionMs = 0L
            return@LaunchedEffect
        }

        val computeNow = {
            if (isPlaying && positionUpdateTimeMs > 0L) {
                val delta = ((SystemClock.elapsedRealtime() - positionUpdateTimeMs) * playbackSpeed).toLong()
                (positionMs + delta.coerceAtLeast(0L)).coerceIn(0L, durationMs)
            } else {
                positionMs.coerceIn(0L, durationMs)
            }
        }

        effectivePositionMs = computeNow()
        while (isPlaying) {
            delay(500L)
            effectivePositionMs = computeNow()
        }
    }

    val progress = if (durationMs > 0L) {
        (effectivePositionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }

    val timeLabel = remember(effectivePositionMs, durationMs) {
        if (durationMs > 0L) {
            "${formatDurationMs(effectivePositionMs)} / ${formatDurationMs(durationMs)}"
        } else {
            "--:-- / --:--"
        }
    }

    val displayTitle = mediaTitle.ifBlank { AppStrings.defaultMediaTitle(appLanguage) }
    val displayArtist = mediaArtist.ifBlank { AppStrings.mediaPlayerIdle(appLanguage) }

    val cardShape = RoundedCornerShape(16.dp)
    val redBorderBrush = remember {
        Brush.linearGradient(
            colors = listOf(
                OpelPrimaryRed.copy(alpha = 0.85f),
                Color(0xFFFF404B).copy(alpha = 0.95f),
                Color(0xAA4D0006),
                OpelPrimaryRed.copy(alpha = 0.85f)
            )
        )
    }

    Box(
        modifier = modifier
            .width(cardWidthDp.coerceIn(220f, 320f).dp)
            .clip(cardShape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xE014151B),
                        Color(0xE60A0B0F),
                        Color(0xEC050608)
                    )
                )
            )
            .border(width = 1.25.dp, brush = redBorderBrush, shape = cardShape)
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            // Top: Album artwork + Track & Artist
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { onOpenMedia() },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(66.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    Color(0xFF280B0E),
                                    Color(0xFF14151B)
                                )
                            )
                        )
                        .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    if (albumArt != null) {
                        Image(
                            bitmap = albumArt.asImageBitmap(),
                            contentDescription = displayTitle,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Filled.MusicNote,
                            contentDescription = null,
                            tint = OpelPrimaryRed,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = displayTitle,
                        color = OpelTextPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = displayArtist,
                        color = Color(0xFFB5BAC4),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Normal,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Middle: Sleek illuminated red progress bar
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(12.dp)
            ) {
                val trackHeight = 3.2.dp.toPx()
                val cy = size.height / 2f
                val corner = CornerRadius(trackHeight / 2f, trackHeight / 2f)

                drawRoundRect(
                    color = Color(0xFF2E3038),
                    topLeft = Offset(0f, cy - trackHeight / 2f),
                    size = Size(size.width, trackHeight),
                    cornerRadius = corner
                )

                val fillWidth = (size.width * progress).coerceIn(0f, size.width)
                if (fillWidth > 1f) {
                    drawRoundRect(
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                Color(0xFF99000A),
                                OpelPrimaryRed,
                                Color(0xFFFF525C)
                            )
                        ),
                        topLeft = Offset(0f, cy - trackHeight / 2f),
                        size = Size(fillWidth, trackHeight),
                        cornerRadius = corner
                    )

                    // Bright illuminated head glow
                    drawCircle(
                        color = OpelPrimaryRed.copy(alpha = 0.45f),
                        radius = 6.dp.toPx(),
                        center = Offset(fillWidth, cy)
                    )
                    drawCircle(
                        color = Color.White,
                        radius = 3.dp.toPx(),
                        center = Offset(fillWidth, cy)
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = timeLabel,
                color = Color(0xFFC8CDD6),
                fontSize = 12.sp,
                fontWeight = FontWeight.Normal,
                textAlign = TextAlign.End,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Bottom: Previous, Play/Pause, Next controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .clickable { onPrevious() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.SkipPrevious,
                        contentDescription = "Previous",
                        tint = OpelTextPrimary,
                        modifier = Modifier.size(30.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .clickable { onPlayPause() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                        contentDescription = if (isPlaying) "Pause" else "Play",
                        tint = OpelTextPrimary,
                        modifier = Modifier.size(34.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .clickable { onNext() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.SkipNext,
                        contentDescription = "Next",
                        tint = OpelTextPrimary,
                        modifier = Modifier.size(30.dp)
                    )
                }
            }
        }
    }
}

private fun formatDurationMs(ms: Long): String {
    val totalSec = (ms / 1000L).coerceAtLeast(0L)
    val mins = totalSec / 60L
    val secs = totalSec % 60L
    return String.format("%02d:%02d", mins, secs)
}
