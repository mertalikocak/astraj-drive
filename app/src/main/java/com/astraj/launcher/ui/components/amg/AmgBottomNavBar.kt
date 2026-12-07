package com.astraj.launcher.ui.components.amg

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.astraj.launcher.domain.model.AppLanguage
import com.astraj.launcher.domain.model.CockpitMenuItem
import com.astraj.launcher.ui.theme.OpelPrimaryRed
import com.astraj.launcher.ui.theme.OpelTextPrimary

enum class AmgNavTab {
    RADIO,
    NAVIGATION,
    MEDIA,
    PHONE,
    APPS,
    SETTINGS
}

private data class NavTabSpec(
    val tab: AmgNavTab,
    val labelTr: String,
    val labelEn: String,
    val icon: ImageVector
)

private val NAV_TABS = listOf(
    NavTabSpec(AmgNavTab.RADIO, "Radyo", "Radio", Icons.Filled.Radio),
    NavTabSpec(AmgNavTab.NAVIGATION, "Navigasyon", "Navigation", Icons.Filled.Navigation),
    NavTabSpec(AmgNavTab.MEDIA, "Medya", "Media", Icons.Filled.MusicNote),
    NavTabSpec(AmgNavTab.PHONE, "Telefon", "Phone", Icons.Filled.Call),
    NavTabSpec(AmgNavTab.APPS, "Uygulamalar", "Apps", Icons.Filled.GridView),
    NavTabSpec(AmgNavTab.SETTINGS, "Ayarlar", "Settings", Icons.Filled.Settings)
)

/**
 * Bottom navigation dock (465-600dp on 1024x600 screen) with six equally spaced
 * high-contrast touch targets. Radio, Navigation, Media and Phone slots support
 * long-press custom app assignment via ShortcutAssignSheet just like the Classic theme.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AmgBottomNavBar(
    activeTab: AmgNavTab? = null,
    appLanguage: AppLanguage = AppLanguage.TURKISH,
    radioSlot: CockpitMenuItem? = null,
    navSlot: CockpitMenuItem? = null,
    mediaSlot: CockpitMenuItem? = null,
    phoneSlot: CockpitMenuItem? = null,
    onRadioClick: () -> Unit,
    onNavigationClick: () -> Unit,
    onMediaClick: () -> Unit,
    onPhoneClick: () -> Unit,
    onAppsClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onSlotClick: (CockpitMenuItem) -> Unit = {},
    onSlotLongClick: (CockpitMenuItem) -> Unit = {},
    dockHeightDp: Float = 135f,
    iconSizeDp: Float = 34f,
    modifier: Modifier = Modifier
) {
    val clampedIconSize = iconSizeDp.coerceIn(24f, 44f)
    val labelFontSize = (14f * (clampedIconSize / 34f).coerceIn(0.85f, 1.15f)).sp

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(dockHeightDp.coerceIn(90f, 160f).dp)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF17191F),
                        Color(0xFF0C0D11),
                        Color(0xFF050507)
                    )
                )
            )
    ) {
        // Top metallic chrome bevel + red bottom edge highlight
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawLine(
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        Color(0xFF282B33),
                        Color(0xFF565B68),
                        Color(0xFF3E424D),
                        Color(0xFF565B68),
                        Color(0xFF282B33)
                    )
                ),
                start = Offset(0f, 1f),
                end = Offset(size.width, 1f),
                strokeWidth = 1.2.dp.toPx()
            )

            drawLine(
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        Color(0x66880008),
                        OpelPrimaryRed.copy(alpha = 0.85f),
                        Color(0xFFFF333D),
                        OpelPrimaryRed.copy(alpha = 0.85f),
                        Color(0x66880008)
                    )
                ),
                start = Offset(0f, size.height - 1.5.dp.toPx()),
                end = Offset(size.width, size.height - 1.5.dp.toPx()),
                strokeWidth = 1.6.dp.toPx()
            )
        }

        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            NAV_TABS.forEachIndexed { index, spec ->
                val isSelected = spec.tab == activeTab
                val assignedSlot = when (spec.tab) {
                    AmgNavTab.RADIO -> radioSlot
                    AmgNavTab.NAVIGATION -> navSlot
                    AmgNavTab.MEDIA -> mediaSlot
                    AmgNavTab.PHONE -> phoneSlot
                    else -> null
                }

                val defaultLabel = if (appLanguage == AppLanguage.TURKISH) spec.labelTr else spec.labelEn
                val displayLabel = if (assignedSlot != null && assignedSlot.isCustomized) {
                    assignedSlot.customLabel?.takeIf { it.isNotBlank() } ?: defaultLabel
                } else {
                    defaultLabel
                }

                val onClick: () -> Unit = {
                    if (assignedSlot != null && assignedSlot.isCustomized) {
                        onSlotClick(assignedSlot)
                    } else {
                        when (spec.tab) {
                            AmgNavTab.RADIO -> onRadioClick()
                            AmgNavTab.NAVIGATION -> onNavigationClick()
                            AmgNavTab.MEDIA -> onMediaClick()
                            AmgNavTab.PHONE -> onPhoneClick()
                            AmgNavTab.APPS -> onAppsClick()
                            AmgNavTab.SETTINGS -> onSettingsClick()
                        }
                    }
                }

                val onLongClick: (() -> Unit)? = assignedSlot?.let { slot ->
                    { onSlotLongClick(slot) }
                }

                val interactionSource = remember { MutableInteractionSource() }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .combinedClickable(
                            interactionSource = interactionSource,
                            indication = ripple(color = OpelPrimaryRed),
                            onClick = onClick,
                            onLongClick = onLongClick
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (isSelected) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.radialGradient(
                                        colors = listOf(
                                            OpelPrimaryRed.copy(alpha = 0.24f),
                                            OpelPrimaryRed.copy(alpha = 0.06f),
                                            Color.Transparent
                                        ),
                                        radius = 220f
                                    )
                                )
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.55f)
                                .height(2.5.dp)
                                .align(Alignment.BottomCenter)
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(
                                            Color.Transparent,
                                            Color(0xFFFF333D),
                                            Color.Transparent
                                        )
                                    )
                                )
                        )
                    }

                    Column(
                        modifier = Modifier.padding(horizontal = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        if (assignedSlot != null &&
                            assignedSlot.isCustomized &&
                            assignedSlot.useOriginalAppIcon &&
                            assignedSlot.customIcon != null
                        ) {
                            Image(
                                bitmap = assignedSlot.customIcon.asImageBitmap(),
                                contentDescription = displayLabel,
                                modifier = Modifier
                                    .size(clampedIconSize.dp)
                                    .clip(RoundedCornerShape(7.dp))
                            )
                        } else {
                            val iconVector = if (assignedSlot != null && assignedSlot.isCustomized) {
                                assignedSlot.resolvedVectorIcon
                            } else {
                                spec.icon
                            }
                            Icon(
                                imageVector = iconVector,
                                contentDescription = displayLabel,
                                tint = if (isSelected) OpelPrimaryRed else OpelTextPrimary,
                                modifier = Modifier.size(clampedIconSize.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = displayLabel,
                            color = if (isSelected) Color(0xFFFF2B36) else Color(0xFFECEFF4),
                            fontSize = labelFontSize,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                if (index < NAV_TABS.lastIndex) {
                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .fillMaxHeight(0.62f)
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        Color.White.copy(alpha = 0.16f),
                                        Color.Transparent
                                    )
                                )
                            )
                    )
                }
            }
        }
    }
}
