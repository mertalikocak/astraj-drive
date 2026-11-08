package com.astraj.launcher.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.astraj.launcher.domain.model.AppLanguage
import com.astraj.launcher.domain.model.AppStrings
import com.astraj.launcher.ui.theme.OpelCockpitCard
import com.astraj.launcher.ui.theme.OpelMetallicDark
import com.astraj.launcher.ui.theme.OpelMetallicSilver
import com.astraj.launcher.ui.theme.OpelPrimaryRed
import com.astraj.launcher.ui.theme.OpelPureBlack
import com.astraj.launcher.ui.theme.OpelSecondaryRed
import com.astraj.launcher.ui.theme.OpelTextMuted
import com.astraj.launcher.ui.theme.OpelTextPrimary
import com.astraj.launcher.ui.theme.OpelTextSecondary

@Composable
fun BottomControlBar(
    isPlaying: Boolean,
    mediaTitle: String,
    mediaArtist: String,
    onPrevious: () -> Unit,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onOpenApps: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenMusic: () -> Unit = {},
    barHeightDp: Float = 76f,
    appLanguage: AppLanguage = AppLanguage.TURKISH,
    modifier: Modifier = Modifier
) {
    val scale = (barHeightDp / 72f).coerceIn(0.75f, 1.6f)
    val barHeight = barHeightDp.dp
    val badgeHeight = (52 * scale).dp
    val badgeIconBoxSize = (36 * scale).dp
    val badgeInnerIconSize = (20 * scale).dp
    val titleFontSize = (13 * scale).sp
    val artistFontSize = (10 * scale).sp

    val prevNextBtnSize = (50 * scale).dp
    val prevNextIconSize = (26 * scale).dp
    val playBtnSize = (60 * scale).dp
    val playIconSize = (32 * scale).dp

    val utilityBtnSize = (52 * scale).dp
    val utilityIconSize = (28 * scale).dp

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(OpelPureBlack)
    ) {
        // Opel Red Ambient Lightline at top edge of the control bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height((2 * scale).coerceAtLeast(2f).dp)
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            Color.Transparent,
                            OpelSecondaryRed.copy(alpha = 0.5f),
                            OpelPrimaryRed,
                            Color(0xFFFF333D),
                            OpelPrimaryRed,
                            OpelSecondaryRed.copy(alpha = 0.5f),
                            Color.Transparent
                        )
                    )
                )
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(barHeight)
                .padding(horizontal = (18 * scale).dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // LEFT: Dedicated OEM Now Playing / Media Badge (Clickable)
            Row(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .height(badgeHeight)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF0F1014))
                    .border(
                        width = 1.dp,
                        color = if (isPlaying) OpelPrimaryRed.copy(alpha = 0.6f) else OpelMetallicDark.copy(alpha = 0.4f),
                        shape = RoundedCornerShape(10.dp)
                    )
                    .clickable(
                        interactionSource = null,
                        indication = ripple(color = OpelPrimaryRed),
                        onClick = onOpenMusic
                    )
                    .padding(horizontal = (12 * scale).dp, vertical = (6 * scale).dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Music Icon Badge
                Box(
                    modifier = Modifier
                        .size(badgeIconBoxSize)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isPlaying) Color(0xFF260407) else Color(0xFF181A20))
                        .border(
                            width = 1.dp,
                            color = if (isPlaying) OpelPrimaryRed else OpelMetallicDark,
                            shape = RoundedCornerShape(8.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Filled.GraphicEq else Icons.Filled.MusicNote,
                        contentDescription = "Media Player",
                        modifier = Modifier.size(badgeInnerIconSize),
                        tint = if (isPlaying) OpelPrimaryRed else OpelMetallicSilver
                    )
                }

                Spacer(modifier = Modifier.width((10 * scale).dp))

                // Title and Artist
                Column(
                    modifier = Modifier.width((175 * scale).dp),
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = mediaTitle.ifBlank { AppStrings.defaultMediaTitle(appLanguage) },
                        color = OpelTextPrimary,
                        fontSize = titleFontSize,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.SansSerif,
                        letterSpacing = 0.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = when {
                            mediaArtist.isNotBlank() -> mediaArtist
                            isPlaying -> AppStrings.mediaPlaying(appLanguage)
                            else -> AppStrings.mediaPlayerIdle(appLanguage)
                        },
                        color = if (isPlaying) OpelPrimaryRed else OpelTextMuted,
                        fontSize = artistFontSize,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.width((12 * scale).dp))

            // CENTER: Large, Tactile Automotive Media Transport Controls
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy((8 * scale).dp)
            ) {
                // Previous Track Button
                Box(
                    modifier = Modifier
                        .size(prevNextBtnSize)
                        .clip(CircleShape)
                        .background(Color(0xFF141519))
                        .border(1.dp, OpelMetallicDark.copy(alpha = 0.5f), CircleShape)
                        .clickable(
                            indication = ripple(color = OpelPrimaryRed),
                            interactionSource = null,
                            onClick = onPrevious
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.SkipPrevious,
                        contentDescription = "Previous Track",
                        modifier = Modifier.size(prevNextIconSize),
                        tint = OpelMetallicSilver
                    )
                }

                // Play / Pause Prominent Illuminated Center Button
                Box(
                    modifier = Modifier
                        .size(playBtnSize)
                        .shadow(
                            elevation = 12.dp,
                            shape = CircleShape,
                            spotColor = OpelPrimaryRed,
                            ambientColor = OpelPrimaryRed
                        )
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    Color(0xFF3B0005),
                                    Color(0xFF1E0003),
                                    Color(0xFF0C0C0E)
                                )
                            )
                        )
                        .border(
                            width = 2.dp,
                            brush = Brush.sweepGradient(
                                colors = listOf(
                                    OpelPrimaryRed,
                                    Color(0xFFFF4D4D),
                                    OpelSecondaryRed,
                                    OpelPrimaryRed
                                )
                            ),
                            shape = CircleShape
                        )
                        .clickable(
                            indication = ripple(color = Color.White),
                            interactionSource = null,
                            onClick = onPlayPause
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                        contentDescription = if (isPlaying) "Pause" else "Play",
                        modifier = Modifier.size(playIconSize),
                        tint = Color.White
                    )
                }

                // Next Track Button
                Box(
                    modifier = Modifier
                        .size(prevNextBtnSize)
                        .clip(CircleShape)
                        .background(Color(0xFF141519))
                        .border(1.dp, OpelMetallicDark.copy(alpha = 0.5f), CircleShape)
                        .clickable(
                            indication = ripple(color = OpelPrimaryRed),
                            interactionSource = null,
                            onClick = onNext
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.SkipNext,
                        contentDescription = "Next Track",
                        modifier = Modifier.size(prevNextIconSize),
                        tint = OpelMetallicSilver
                    )
                }
            }

            Spacer(modifier = Modifier.width((12 * scale).dp))

            // RIGHT: Large Automotive Utility Buttons (Apps Drawer & Settings)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy((10 * scale).dp)
            ) {
                // Application Drawer Button (Easy to hit while driving)
                Box(
                    modifier = Modifier
                        .size(utilityBtnSize)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFF15161A))
                        .border(1.2.dp, OpelMetallicDark, RoundedCornerShape(10.dp))
                        .clickable(
                            indication = ripple(color = OpelPrimaryRed),
                            interactionSource = null,
                            onClick = onOpenApps
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Apps,
                        contentDescription = "Applications Drawer",
                        modifier = Modifier.size(utilityIconSize),
                        tint = OpelTextPrimary
                    )
                }

                // Settings Button
                Box(
                    modifier = Modifier
                        .size(utilityBtnSize)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFF15161A))
                        .border(1.2.dp, OpelMetallicDark, RoundedCornerShape(10.dp))
                        .clickable(
                            indication = ripple(color = OpelPrimaryRed),
                            interactionSource = null,
                            onClick = onOpenSettings
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Settings,
                        contentDescription = "Theme & Screen Settings",
                        modifier = Modifier.size(utilityIconSize),
                        tint = OpelTextPrimary
                    )
                }
            }
        }
    }
}
