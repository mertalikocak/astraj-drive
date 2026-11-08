package com.astraj.launcher.ui.main

import android.widget.Toast
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.astraj.launcher.R
import com.astraj.launcher.domain.model.AppLanguage
import com.astraj.launcher.domain.model.CenterDisplayMode
import com.astraj.launcher.domain.model.CenterWaitWidget
import com.astraj.launcher.domain.model.LauncherFontFamily
import com.astraj.launcher.service.SpeedProvider
import com.astraj.launcher.service.SpeedStatus
import com.astraj.launcher.ui.components.AppDrawerScreen
import com.astraj.launcher.ui.components.BottomControlBar
import com.astraj.launcher.ui.components.CentralOpelLogo
import com.astraj.launcher.ui.components.AnalogClock
import com.astraj.launcher.ui.components.AnalogSpeedometer
import com.astraj.launcher.ui.components.CenterDisplaySelectorSheet
import com.astraj.launcher.ui.components.DigitalSpeedometer
import com.astraj.launcher.ui.components.MinimalTopClock
import com.astraj.launcher.ui.components.MusicRing
import com.astraj.launcher.ui.components.ShortcutAssignSheet
import com.astraj.launcher.ui.components.SideNavMenu
import com.astraj.launcher.ui.components.ThemeSettingsSheet
import com.astraj.launcher.ui.theme.OpelMetallicBorder
import com.astraj.launcher.ui.theme.OpelPrimaryRed
import com.astraj.launcher.ui.theme.OpelPureBlack
import com.astraj.launcher.ui.theme.OpelTextMuted
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest

@Composable
fun MainScreen(
    viewModel: MainViewModel
) {
    val context = LocalContext.current
    val installedApps by viewModel.installedApps.collectAsState()
    val isAppDrawerVisible by viewModel.isAppDrawerVisible.collectAsState()
    val isThemeSettingsVisible by viewModel.isThemeSettingsVisible.collectAsState()
    val isCenterSelectorVisible by viewModel.isCenterSelectorVisible.collectAsState()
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

    val speedStatus by SpeedProvider.status.collectAsState()
    val satellites by SpeedProvider.satellites.collectAsState()

    val isCenterSpeedometer = launcherSettings.centerDisplayMode == CenterDisplayMode.DIGITAL_SPEEDOMETER ||
            launcherSettings.centerDisplayMode == CenterDisplayMode.ANALOG_SPEEDOMETER
    val isWaitWidgetActive = isCenterSpeedometer && launcherSettings.centerWaitWidget != CenterWaitWidget.NONE

    var hasHadInitialFix by remember { mutableStateOf(false) }
    var showStandby by remember { mutableStateOf(false) }

    // B3: Ana ekran görünür (lifecycle STARTED) durumunu izleme
    val lifecycleOwner = LocalLifecycleOwner.current
    var isScreenActive by remember {
        mutableStateOf(lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED))
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            isScreenActive = event.targetState.isAtLeast(Lifecycle.State.STARTED)
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    LaunchedEffect(speedStatus, isWaitWidgetActive) {
        if (!isWaitWidgetActive) {
            showStandby = false
            return@LaunchedEffect
        }

        when (speedStatus) {
            SpeedStatus.NO_PERMISSION, SpeedStatus.GPS_OFF -> {
                showStandby = false
            }
            SpeedStatus.OK -> {
                hasHadInitialFix = true
                showStandby = false
            }
            SpeedStatus.SEARCHING -> {
                if (!hasHadInitialFix) {
                    showStandby = true
                } else {
                    // Kesintisiz 30 sn SEARCHING sürerse bekleme ekranına dön
                    delay(30_000L)
                    showStandby = true
                }
            }
        }
    }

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

    val currentMinuteTick by produceState(initialValue = 0) {
        while (true) {
            delay(15_000)
            val cal = java.util.Calendar.getInstance()
            value = cal.get(java.util.Calendar.HOUR_OF_DAY) * 60 + cal.get(java.util.Calendar.MINUTE)
        }
    }

    val redIntensity = remember(launcherSettings, currentMinuteTick) {
        if (!launcherSettings.redAmbientScheduleEnabled) {
            launcherSettings.redAmbientGlowIntensity
        } else {
            val cal = java.util.Calendar.getInstance()
            val currentHour = cal.get(java.util.Calendar.HOUR_OF_DAY)
            val start = launcherSettings.redAmbientDayStartHour
            val end = launcherSettings.redAmbientDayEndHour
            val isDaytime = if (start <= end) {
                currentHour in start until end
            } else {
                currentHour >= start || currentHour < end
            }
            if (isDaytime) launcherSettings.redAmbientDayIntensity else launcherSettings.redAmbientNightIntensity
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(OpelPureBlack)
    ) {
        // Opel Red Ambient Cockpit Lighting (Rich & Distinct on Car LCDs)
        if (redIntensity > 0.05f) {
            // 1. Center Red Cockpit Aura behind Central Cluster
            val auraRadius = (450f + 160f * redIntensity).coerceAtMost(1100f)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        androidx.compose.ui.graphics.Brush.radialGradient(
                            colors = listOf(
                                Color(0xFFE10613).copy(alpha = (0.55f * redIntensity).coerceIn(0f, 0.95f)),
                                Color(0xFF99000C).copy(alpha = (0.32f * redIntensity).coerceIn(0f, 0.85f)),
                                Color(0xFF400005).copy(alpha = (0.12f * redIntensity).coerceIn(0f, 0.60f)),
                                Color.Transparent
                            ),
                            radius = auraRadius
                        )
                    )
            )

            // 2. Bottom Console Red Horizon Ambient Glow
            val bottomGlowHeight = (130 + launcherSettings.bottomBarHeightDp * 0.4f + 30f * (redIntensity - 1f).coerceAtLeast(0f)).dp
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(bottomGlowHeight)
                    .align(Alignment.BottomCenter)
                    .background(
                        androidx.compose.ui.graphics.Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color(0xFFB3000C).copy(alpha = (0.30f * redIntensity).coerceIn(0f, 0.85f)),
                                Color(0xFFE10613).copy(alpha = (0.48f * redIntensity).coerceIn(0f, 0.95f))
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
                fontFamily = currentFontFamily,
                appLanguage = launcherSettings.appLanguage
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
                        isRightAligned = false,
                        appLanguage = launcherSettings.appLanguage
                    )

                    Spacer(modifier = Modifier.width(16.dp))

                    // CENTER FOCAL POINT WITH LONG-PRESS CUSTOMIZATION, GPS STANDBY & MUSIC RING
                    Box(
                        modifier = Modifier.size(computedLogoSize),
                        contentAlignment = Alignment.Center
                    ) {
                        // B2, B3: Müzik animasyonu merkez bileşenin ARKASINDA yer alır
                        if (launcherSettings.centerMusicAnim) {
                            MusicRing(
                                isPlaying = isPlaying && isScreenActive,
                                color = OpelPrimaryRed,
                                modifier = Modifier
                                    .wrapContentSize(align = Alignment.Center, unbounded = true)
                                    .size(computedLogoSize + (46.dp * scaleFactor.coerceAtMost(1f)))
                            )
                        }

                        Crossfade(
                            targetState = showStandby,
                            animationSpec = tween(durationMillis = 400),
                            label = "CenterDisplayCrossfade"
                        ) { isStandby ->
                            if (isStandby) {
                                Box(
                                    modifier = Modifier
                                        .size(computedLogoSize)
                                        .pointerInput(Unit) {
                                            detectTapGestures(
                                                onLongPress = { viewModel.openCenterSelector() }
                                            )
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    when (launcherSettings.centerWaitWidget) {
                                        CenterWaitWidget.LOGO -> {
                                            CentralOpelLogo(
                                                size = computedLogoSize,
                                                glowIntensity = redIntensity,
                                                logoResId = R.drawable.logo
                                            )
                                        }
                                        CenterWaitWidget.OPEL_LOGO -> {
                                            CentralOpelLogo(
                                                size = computedLogoSize,
                                                glowIntensity = redIntensity,
                                                logoResId = R.drawable.opel_logo
                                            )
                                        }
                                        CenterWaitWidget.ANALOG_CLOCK -> {
                                            AnalogClock(
                                                size = computedLogoSize,
                                                glowIntensity = redIntensity
                                            )
                                        }
                                        CenterWaitWidget.NONE -> {}
                                    }
                                }
                            } else {
                                Box(
                                    modifier = Modifier
                                        .size(computedLogoSize)
                                        .then(
                                            if (launcherSettings.centerDisplayMode == CenterDisplayMode.APP_LOGO ||
                                                launcherSettings.centerDisplayMode == CenterDisplayMode.OPEL_LOGO ||
                                                launcherSettings.centerDisplayMode == CenterDisplayMode.ANALOG_CLOCK
                                            ) {
                                                Modifier.pointerInput(Unit) {
                                                    detectTapGestures(
                                                        onLongPress = { viewModel.openCenterSelector() }
                                                    )
                                                }
                                            } else Modifier
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    when (launcherSettings.centerDisplayMode) {
                                        CenterDisplayMode.APP_LOGO -> {
                                            CentralOpelLogo(
                                                size = computedLogoSize,
                                                glowIntensity = redIntensity,
                                                logoResId = R.drawable.logo
                                            )
                                        }
                                        CenterDisplayMode.OPEL_LOGO -> {
                                            CentralOpelLogo(
                                                size = computedLogoSize,
                                                glowIntensity = redIntensity,
                                                logoResId = R.drawable.opel_logo
                                            )
                                        }
                                        CenterDisplayMode.DIGITAL_SPEEDOMETER -> {
                                            DigitalSpeedometer(
                                                size = computedLogoSize,
                                                glowIntensity = redIntensity,
                                                appLanguage = launcherSettings.appLanguage,
                                                onLongClick = { viewModel.openCenterSelector() }
                                            )
                                        }
                                        CenterDisplayMode.ANALOG_SPEEDOMETER -> {
                                            AnalogSpeedometer(
                                                size = computedLogoSize,
                                                glowIntensity = redIntensity,
                                                appLanguage = launcherSettings.appLanguage,
                                                onLongClick = { viewModel.openCenterSelector() }
                                            )
                                        }
                                        CenterDisplayMode.ANALOG_CLOCK -> {
                                            AnalogClock(
                                                size = computedLogoSize,
                                                glowIntensity = redIntensity
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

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
                        isRightAligned = true,
                        appLanguage = launcherSettings.appLanguage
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
                barHeightDp = launcherSettings.bottomBarHeightDp,
                appLanguage = launcherSettings.appLanguage
            )
        }

        // Theme and UI Scale Settings Modal Sheet
        // 1. Theme and UI Scale Settings Modal Sheet (Animated Full-Screen)
        androidx.compose.animation.AnimatedVisibility(
            visible = isThemeSettingsVisible,
            enter = androidx.compose.animation.fadeIn(androidx.compose.animation.core.tween(220, easing = androidx.compose.animation.core.LinearOutSlowInEasing)) +
                    androidx.compose.animation.scaleIn(initialScale = 0.94f, animationSpec = androidx.compose.animation.core.tween(220, easing = androidx.compose.animation.core.LinearOutSlowInEasing)),
            exit = androidx.compose.animation.fadeOut(androidx.compose.animation.core.tween(170, easing = androidx.compose.animation.core.FastOutLinearInEasing)) +
                    androidx.compose.animation.scaleOut(targetScale = 0.94f, animationSpec = androidx.compose.animation.core.tween(170, easing = androidx.compose.animation.core.FastOutLinearInEasing))
        ) {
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

        // 2. Shortcut Assignment Modal (Animated Full-Screen)
        androidx.compose.animation.AnimatedVisibility(
            visible = editingSlot != null,
            enter = androidx.compose.animation.fadeIn(androidx.compose.animation.core.tween(220, easing = androidx.compose.animation.core.LinearOutSlowInEasing)) +
                    androidx.compose.animation.scaleIn(initialScale = 0.94f, animationSpec = androidx.compose.animation.core.tween(220, easing = androidx.compose.animation.core.LinearOutSlowInEasing)),
            exit = androidx.compose.animation.fadeOut(androidx.compose.animation.core.tween(170, easing = androidx.compose.animation.core.FastOutLinearInEasing)) +
                    androidx.compose.animation.scaleOut(targetScale = 0.94f, animationSpec = androidx.compose.animation.core.tween(170, easing = androidx.compose.animation.core.FastOutLinearInEasing))
        ) {
            editingSlot?.let { slot ->
                ShortcutAssignSheet(
                    slot = slot,
                    apps = installedApps,
                    appLanguage = launcherSettings.appLanguage,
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
        }

        // 3. Dedicated Full-Screen Applications Window (Animated App Drawer)
        androidx.compose.animation.AnimatedVisibility(
            visible = isAppDrawerVisible,
            enter = androidx.compose.animation.fadeIn(androidx.compose.animation.core.tween(220, easing = androidx.compose.animation.core.LinearOutSlowInEasing)) +
                    androidx.compose.animation.scaleIn(initialScale = 0.94f, animationSpec = androidx.compose.animation.core.tween(220, easing = androidx.compose.animation.core.LinearOutSlowInEasing)),
            exit = androidx.compose.animation.fadeOut(androidx.compose.animation.core.tween(170, easing = androidx.compose.animation.core.FastOutLinearInEasing)) +
                    androidx.compose.animation.scaleOut(targetScale = 0.94f, animationSpec = androidx.compose.animation.core.tween(170, easing = androidx.compose.animation.core.FastOutLinearInEasing))
        ) {
            AppDrawerScreen(
                apps = installedApps,
                appLanguage = launcherSettings.appLanguage,
                onAppClick = { app ->
                    viewModel.onAppClick(app)
                },
                onDismiss = {
                    viewModel.closeAppDrawer()
                }
            )
        }

        // 4. Center Focal Display Selector Sheet (Animated Full-Screen)
        androidx.compose.animation.AnimatedVisibility(
            visible = isCenterSelectorVisible,
            enter = androidx.compose.animation.fadeIn(androidx.compose.animation.core.tween(220, easing = androidx.compose.animation.core.LinearOutSlowInEasing)) +
                    androidx.compose.animation.scaleIn(initialScale = 0.94f, animationSpec = androidx.compose.animation.core.tween(220, easing = androidx.compose.animation.core.LinearOutSlowInEasing)),
            exit = androidx.compose.animation.fadeOut(androidx.compose.animation.core.tween(170, easing = androidx.compose.animation.core.FastOutLinearInEasing)) +
                    androidx.compose.animation.scaleOut(targetScale = 0.94f, animationSpec = androidx.compose.animation.core.tween(170, easing = androidx.compose.animation.core.FastOutLinearInEasing))
        ) {
            CenterDisplaySelectorSheet(
                currentMode = launcherSettings.centerDisplayMode,
                currentWaitWidget = launcherSettings.centerWaitWidget,
                centerMusicAnim = launcherSettings.centerMusicAnim,
                appLanguage = launcherSettings.appLanguage,
                onSelectMode = { newMode ->
                    viewModel.updateLauncherSettings(
                        launcherSettings.copy(centerDisplayMode = newMode)
                    )
                    viewModel.closeCenterSelector()
                },
                onSelectWaitWidget = { newWaitWidget ->
                    viewModel.updateLauncherSettings(
                        launcherSettings.copy(centerWaitWidget = newWaitWidget)
                    )
                },
                onToggleMusicAnim = { enabled ->
                    viewModel.updateLauncherSettings(
                        launcherSettings.copy(centerMusicAnim = enabled)
                    )
                },
                onDismiss = {
                    viewModel.closeCenterSelector()
                }
            )
        }
    }
}
