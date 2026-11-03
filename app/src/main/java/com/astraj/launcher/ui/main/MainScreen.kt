package com.astraj.launcher.ui.main

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.astraj.launcher.domain.model.ActionType
import com.astraj.launcher.domain.model.LauncherFontFamily
import com.astraj.launcher.ui.components.AppDrawerScreen
import com.astraj.launcher.ui.components.BottomControlBar
import com.astraj.launcher.ui.components.CentralOpelLogo
import com.astraj.launcher.ui.components.MinimalTopClock
import com.astraj.launcher.ui.components.ShortcutAssignSheet
import com.astraj.launcher.ui.components.SideNavMenu
import com.astraj.launcher.ui.components.ThemeSettingsSheet
import com.astraj.launcher.ui.theme.OpelPureBlack
import kotlinx.coroutines.flow.collectLatest

@Composable
fun MainScreen(
    viewModel: MainViewModel
) {
    val context = LocalContext.current
    val installedApps by viewModel.installedApps.collectAsState()
    val isAppDrawerVisible by viewModel.isAppDrawerVisible.collectAsState()
    val isThemeSettingsVisible by viewModel.isThemeSettingsVisible.collectAsState()
    val editingSlot by viewModel.editingSlot.collectAsState()
    val launcherSettings by viewModel.launcherSettings.collectAsState()

    val isWifiConnected by viewModel.isWifiConnected.collectAsState()
    val isBluetoothEnabled by viewModel.isBluetoothEnabled.collectAsState()
    val isPlaying by viewModel.isPlaying.collectAsState()
    val currentMediaTitle by viewModel.currentMediaTitle.collectAsState()
    val currentMediaArtist by viewModel.currentMediaArtist.collectAsState()
    val isNotificationAccessGranted by viewModel.isNotificationAccessGranted.collectAsState()

    val leftMenuItems by viewModel.leftMenuItems.collectAsState()
    val rightMenuItems by viewModel.rightMenuItems.collectAsState()

    val currentFontFamily = remember(launcherSettings.fontFamily) {
        when (launcherSettings.fontFamily) {
            LauncherFontFamily.MODERN_SANS -> FontFamily.SansSerif
            LauncherFontFamily.DIGITAL_TECH -> FontFamily.Monospace
            LauncherFontFamily.CLASSIC_SERIF -> FontFamily.Serif
        }
    }

    val scaleFactor = launcherSettings.uiScalePercent / 100f
    val computedLogoSize = (launcherSettings.centerLogoSize * scaleFactor).dp
    val computedIconSize = (launcherSettings.menuIconSize * scaleFactor).dp
    val computedTextSize = (launcherSettings.menuTextSizeSp * scaleFactor).sp
    val computedItemHeight = (launcherSettings.menuItemHeightDp * scaleFactor).dp
    val computedPadding = (24 * scaleFactor).dp
    val bottomOffset = launcherSettings.bottomOffsetDp.dp
    val topOffset = launcherSettings.topOffsetDp.dp
    val leftOffset = launcherSettings.leftOffsetDp.dp
    val rightOffset = launcherSettings.rightOffsetDp.dp

    LaunchedEffect(viewModel.userMessage) {
        viewModel.userMessage.collectLatest { message ->
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
        }
    }

    val redIntensity = launcherSettings.redAmbientGlowIntensity

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(OpelPureBlack)
    ) {
        // Opel Red Ambient Cockpit Lighting (Rich & Distinct on Car LCDs)
        if (redIntensity > 0.05f) {
            // 1. Center Red Cockpit Aura behind Central Cluster
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        androidx.compose.ui.graphics.Brush.radialGradient(
                            colors = listOf(
                                Color(0xFFE10613).copy(alpha = 0.55f * redIntensity),
                                Color(0xFF99000C).copy(alpha = 0.32f * redIntensity),
                                Color(0xFF400005).copy(alpha = 0.12f * redIntensity),
                                Color.Transparent
                            ),
                            radius = 500f
                        )
                    )
            )

            // 2. Bottom Console Red Horizon Ambient Glow
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height((130 + launcherSettings.bottomBarHeightDp * 0.4f).dp)
                    .align(Alignment.BottomCenter)
                    .background(
                        androidx.compose.ui.graphics.Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color(0xFFB3000C).copy(alpha = 0.30f * redIntensity),
                                Color(0xFFE10613).copy(alpha = 0.48f * redIntensity)
                            )
                        )
                    )
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    top = topOffset,
                    bottom = bottomOffset,
                    start = leftOffset,
                    end = rightOffset
                )
        ) {
            // 1. TOP AREA: Minimalist Digital Clock + Date & Day
            MinimalTopClock(
                fontFamily = currentFontFamily
            )

            // 2. CENTER AREA: Left Menu | Central Opel Logo | Right Menu
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = computedPadding),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // LEFT NAVIGATION MENU
                    SideNavMenu(
                        items = leftMenuItems,
                        fontFamily = currentFontFamily,
                        iconSize = computedIconSize,
                        textSize = computedTextSize,
                        itemHeight = computedItemHeight,
                        onItemClick = { item -> viewModel.onSlotClick(item) },
                        onItemLongClick = { item -> viewModel.onSlotLongClick(item) },
                        modifier = Modifier.weight(1f),
                        isRightAligned = false
                    )

                    Spacer(modifier = Modifier.width(16.dp))

                    // CENTER FOCAL POINT: OPEL EMBLEM WITH CONFIGURABLE SIZE
                    CentralOpelLogo(
                        size = computedLogoSize,
                        glowIntensity = redIntensity
                    )

                    Spacer(modifier = Modifier.width(16.dp))

                    // RIGHT NAVIGATION MENU
                    SideNavMenu(
                        items = rightMenuItems,
                        fontFamily = currentFontFamily,
                        iconSize = computedIconSize,
                        textSize = computedTextSize,
                        itemHeight = computedItemHeight,
                        onItemClick = { item -> viewModel.onSlotClick(item) },
                        onItemLongClick = { item -> viewModel.onSlotLongClick(item) },
                        modifier = Modifier.weight(1f),
                        isRightAligned = true
                    )
                }
            }

            // 3. BOTTOM CONTROL BAR: Full-width controls
            BottomControlBar(
                isPlaying = isPlaying,
                mediaTitle = currentMediaTitle,
                mediaArtist = currentMediaArtist,
                onPrevious = { viewModel.mediaPrevious() },
                onPlayPause = { viewModel.mediaPlayPause() },
                onNext = { viewModel.mediaNext() },
                onOpenApps = { viewModel.openAppDrawer() },
                onOpenSettings = { viewModel.openThemeSettings() },
                onOpenMusic = { viewModel.openBluetoothMusic() },
                barHeightDp = launcherSettings.bottomBarHeightDp
            )
        }

        // Theme and UI Scale Settings Modal Sheet
        if (isThemeSettingsVisible) {
            ThemeSettingsSheet(
                currentSettings = launcherSettings,
                isNotificationAccessGranted = isNotificationAccessGranted,
                onSaveSettings = { newSettings ->
                    viewModel.updateLauncherSettings(newSettings)
                },
                onOpenSystemSettings = {
                    viewModel.closeThemeSettings()
                    viewModel.openSystemSettings()
                },
                onOpenNotificationSettings = {
                    viewModel.openNotificationAccessSettings()
                },
                onDismiss = {
                    viewModel.closeThemeSettings()
                }
            )
        }

        // Shortcut Assignment Modal (triggered on long press of any menu shortcut)
        editingSlot?.let { slot ->
            ShortcutAssignSheet(
                slot = slot,
                apps = installedApps,
                onSaveCustomShortcut = { config ->
                    viewModel.assignSlotCustomConfig(slot, config)
                },
                onResetToDefault = {
                    viewModel.resetSlotToDefault(slot)
                },
                onDismiss = {
                    viewModel.closeSlotEditor()
                }
            )
        }

        // Dedicated Full-Screen Applications Window (5x2 horizontal scrolling pager)
        if (isAppDrawerVisible) {
            AppDrawerScreen(
                apps = installedApps,
                onAppClick = { app ->
                    viewModel.onAppClick(app)
                },
                onDismiss = {
                    viewModel.closeAppDrawer()
                }
            )
        }
    }
}
