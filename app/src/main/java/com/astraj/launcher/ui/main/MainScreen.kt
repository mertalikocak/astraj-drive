package com.astraj.launcher.ui.main

import android.graphics.Bitmap
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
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
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.astraj.launcher.R
import com.astraj.launcher.domain.model.ActionType
import com.astraj.launcher.domain.model.CenterDisplayMode
import com.astraj.launcher.domain.model.CenterWaitWidget
import com.astraj.launcher.domain.model.CockpitMenuItem
import com.astraj.launcher.domain.model.LauncherFontFamily
import com.astraj.launcher.domain.model.LauncherSettings
import com.astraj.launcher.domain.model.LauncherTheme
import com.astraj.launcher.service.SpeedProvider
import com.astraj.launcher.service.SpeedStatus
import com.astraj.launcher.ui.components.AnalogClock
import com.astraj.launcher.ui.components.AnalogSpeedometer
import com.astraj.launcher.ui.components.AppDrawerScreen
import com.astraj.launcher.ui.components.BottomControlBar
import com.astraj.launcher.ui.components.CenterDisplaySelectorSheet
import com.astraj.launcher.ui.components.CentralOpelLogo
import com.astraj.launcher.ui.components.DigitalSpeedometer
import com.astraj.launcher.ui.components.MinimalTopClock
import com.astraj.launcher.ui.components.MusicRing
import com.astraj.launcher.ui.components.ScreenModeToggleButton
import com.astraj.launcher.ui.components.ShortcutAssignSheet
import com.astraj.launcher.ui.components.SideNavMenu
import com.astraj.launcher.ui.components.ThemeSettingsSheet
import com.astraj.launcher.ui.components.amg.AmgBottomNavBar
import com.astraj.launcher.ui.components.amg.AmgCarHeroStage
import com.astraj.launcher.ui.components.amg.AmgClockPanel
import com.astraj.launcher.ui.components.amg.AmgMusicPlayerCard
import com.astraj.launcher.ui.components.amg.AmgNavTab
import com.astraj.launcher.ui.theme.OpelPrimaryRed
import com.astraj.launcher.ui.theme.OpelPureBlack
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

    val isPlaying by viewModel.isPlaying.collectAsState()
    val currentMediaTitle by viewModel.currentMediaTitle.collectAsState()
    val currentMediaArtist by viewModel.currentMediaArtist.collectAsState()
    val mediaAlbumArt by viewModel.mediaAlbumArt.collectAsState()
    val mediaDurationMs by viewModel.mediaDurationMs.collectAsState()
    val mediaPositionMs by viewModel.mediaPositionMs.collectAsState()
    val mediaPositionUpdateTimeMs by viewModel.mediaPositionUpdateTimeMs.collectAsState()
    val mediaPlaybackSpeed by viewModel.mediaPlaybackSpeed.collectAsState()
    val isNotificationAccessGranted by viewModel.isNotificationAccessGranted.collectAsState()

    val leftMenuItems by viewModel.leftMenuItems.collectAsState()
    val rightMenuItems by viewModel.rightMenuItems.collectAsState()
    val updateState by viewModel.updateState.collectAsState()
    val isAlwaysDayMode by viewModel.isAlwaysDayMode.collectAsState()

    LaunchedEffect(viewModel.userMessage) {
        viewModel.userMessage.collectLatest { message ->
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
        }
    }

    val activeNavTab: AmgNavTab? = when {
        isAppDrawerVisible -> AmgNavTab.APPS
        isThemeSettingsVisible -> AmgNavTab.SETTINGS
        else -> null
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(OpelPureBlack)
    ) {
        Crossfade(
            targetState = launcherSettings.launcherTheme,
            animationSpec = tween(durationMillis = 250),
            label = "LauncherThemeCrossfade"
        ) { activeTheme ->
            when (activeTheme) {
                LauncherTheme.SPORT -> {
                    SportHomeContent(
                        launcherSettings = launcherSettings,
                        isPlaying = isPlaying,
                        currentMediaTitle = currentMediaTitle,
                        currentMediaArtist = currentMediaArtist,
                        mediaAlbumArt = mediaAlbumArt,
                        mediaDurationMs = mediaDurationMs,
                        mediaPositionMs = mediaPositionMs,
                        mediaPositionUpdateTimeMs = mediaPositionUpdateTimeMs,
                        mediaPlaybackSpeed = mediaPlaybackSpeed,
                        leftMenuItems = leftMenuItems,
                        rightMenuItems = rightMenuItems,
                        activeNavTab = activeNavTab,
                        isAlwaysDayMode = isAlwaysDayMode,
                        onToggleAlwaysDay = { viewModel.toggleAlwaysDayMode(context) },
                        viewModel = viewModel
                    )
                }

                LauncherTheme.CLASSIC -> {
                    ClassicCockpitHomeContent(
                        launcherSettings = launcherSettings,
                        isPlaying = isPlaying,
                        currentMediaTitle = currentMediaTitle,
                        currentMediaArtist = currentMediaArtist,
                        leftMenuItems = leftMenuItems,
                        rightMenuItems = rightMenuItems,
                        isAlwaysDayMode = isAlwaysDayMode,
                        onToggleAlwaysDay = { viewModel.toggleAlwaysDayMode(context) },
                        viewModel = viewModel
                    )
                }
            }
        }

        // 1. Theme and UI Scale Settings Modal Sheet (Animated Full-Screen)
        AnimatedVisibility(
            visible = isThemeSettingsVisible,
            enter = fadeIn(tween(220, easing = LinearOutSlowInEasing)) +
                    scaleIn(initialScale = 0.94f, animationSpec = tween(220, easing = LinearOutSlowInEasing)),
            exit = fadeOut(tween(170, easing = FastOutLinearInEasing)) +
                    scaleOut(targetScale = 0.94f, animationSpec = tween(170, easing = FastOutLinearInEasing))
        ) {
            ThemeSettingsSheet(
                currentSettings = launcherSettings,
                isNotificationAccessGranted = isNotificationAccessGranted,
                currentVersionName = viewModel.currentVersionName,
                isDebugBuild = viewModel.isDebugBuild,
                updateState = updateState,
                onCheckForUpdates = { viewModel.checkForUpdates() },
                onDownloadUpdate = { release -> viewModel.downloadUpdate(context, release) },
                onCancelUpdateDownload = { viewModel.cancelUpdateDownload() },
                onInstallUpdate = { viewModel.installDownloadedUpdate(context) },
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
        AnimatedVisibility(
            visible = editingSlot != null,
            enter = fadeIn(tween(220, easing = LinearOutSlowInEasing)) +
                    scaleIn(initialScale = 0.94f, animationSpec = tween(220, easing = LinearOutSlowInEasing)),
            exit = fadeOut(tween(170, easing = FastOutLinearInEasing)) +
                    scaleOut(targetScale = 0.94f, animationSpec = tween(170, easing = FastOutLinearInEasing))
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
        AnimatedVisibility(
            visible = isAppDrawerVisible,
            enter = fadeIn(tween(220, easing = LinearOutSlowInEasing)) +
                    scaleIn(initialScale = 0.94f, animationSpec = tween(220, easing = LinearOutSlowInEasing)),
            exit = fadeOut(tween(170, easing = FastOutLinearInEasing)) +
                    scaleOut(targetScale = 0.94f, animationSpec = tween(170, easing = FastOutLinearInEasing))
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

        // 4. Center Focal Display Selector Sheet (Classic theme center selector)
        AnimatedVisibility(
            visible = isCenterSelectorVisible,
            enter = fadeIn(tween(220, easing = LinearOutSlowInEasing)) +
                    scaleIn(initialScale = 0.94f, animationSpec = tween(220, easing = LinearOutSlowInEasing)),
            exit = fadeOut(tween(170, easing = FastOutLinearInEasing)) +
                    scaleOut(targetScale = 0.94f, animationSpec = tween(170, easing = FastOutLinearInEasing))
        ) {
            CenterDisplaySelectorSheet(
                currentMode = launcherSettings.centerDisplayMode,
                currentWaitWidget = launcherSettings.centerWaitWidget,
                centerMusicAnim = launcherSettings.centerMusicAnim,
                centerMusicAnimIntensity = launcherSettings.centerMusicAnimIntensity,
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
                onSelectMusicAnimIntensity = { newIntensity ->
                    viewModel.updateLauncherSettings(
                        launcherSettings.copy(centerMusicAnimIntensity = newIntensity)
                    )
                },
                onDismiss = {
                    viewModel.closeCenterSelector()
                }
            )
        }
    }
}

@Composable
private fun SportHomeContent(
    launcherSettings: LauncherSettings,
    isPlaying: Boolean,
    currentMediaTitle: String,
    currentMediaArtist: String,
    mediaAlbumArt: Bitmap?,
    mediaDurationMs: Long,
    mediaPositionMs: Long,
    mediaPositionUpdateTimeMs: Long,
    mediaPlaybackSpeed: Float,
    leftMenuItems: List<CockpitMenuItem>,
    rightMenuItems: List<CockpitMenuItem>,
    activeNavTab: AmgNavTab?,
    isAlwaysDayMode: Boolean,
    onToggleAlwaysDay: () -> Unit,
    viewModel: MainViewModel
) {
    val radioSlot = remember(leftMenuItems) {
        leftMenuItems.firstOrNull { it.slotId == CockpitMenuItem.SLOT_RADIO }
    }
    val navSlot = remember(leftMenuItems) {
        leftMenuItems.firstOrNull { it.slotId == CockpitMenuItem.SLOT_NAV }
    }
    val mediaSlot = remember(leftMenuItems) {
        leftMenuItems.firstOrNull { it.slotId == CockpitMenuItem.SLOT_MUSIC }
    }
    val phoneSlot = remember(rightMenuItems) {
        rightMenuItems.firstOrNull { it.slotId == CockpitMenuItem.SLOT_PHONE }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(
                top = launcherSettings.topOffsetDp.dp,
                bottom = launcherSettings.bottomOffsetDp.dp,
                start = launcherSettings.leftOffsetDp.dp,
                end = launcherSettings.rightOffsetDp.dp
            )
    ) {
        // 1. MAIN AREA (0-465dp on 1024x600): Clock (Left) | Astra J Sport Hero (Center) | Floating Music Player (Right)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clipToBounds()
        ) {
            AmgCarHeroStage(
                carHeightFraction = launcherSettings.sportCarScalePercent / 100f,
                modifier = Modifier.fillMaxSize()
            )

            AmgClockPanel(
                appLanguage = launcherSettings.appLanguage,
                clockFontSizeSp = launcherSettings.sportClockSizeSp,
                modifier = Modifier.align(Alignment.CenterStart)
            )

            AmgMusicPlayerCard(
                isPlaying = isPlaying,
                mediaTitle = currentMediaTitle,
                mediaArtist = currentMediaArtist,
                albumArt = mediaAlbumArt,
                durationMs = mediaDurationMs,
                positionMs = mediaPositionMs,
                positionUpdateTimeMs = mediaPositionUpdateTimeMs,
                playbackSpeed = mediaPlaybackSpeed,
                onPrevious = { viewModel.mediaPrevious() },
                onPlayPause = { viewModel.mediaPlayPause() },
                onNext = { viewModel.mediaNext() },
                onOpenMedia = {
                    if (mediaSlot != null && mediaSlot.isCustomized) {
                        viewModel.onSlotClick(mediaSlot)
                    } else {
                        viewModel.openBluetoothMusic()
                    }
                },
                appLanguage = launcherSettings.appLanguage,
                cardWidthDp = launcherSettings.sportMusicCardWidthDp,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 22.dp)
            )

            ScreenModeToggleButton(
                isAlwaysDay = isAlwaysDayMode,
                appLanguage = launcherSettings.appLanguage,
                onClick = onToggleAlwaysDay,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(top = 14.dp, start = 26.dp)
            )
        }

        // 2. BOTTOM NAVIGATION DOCK (465-600dp): 6 equally spaced touch targets with long-press customization
        AmgBottomNavBar(
            activeTab = activeNavTab,
            appLanguage = launcherSettings.appLanguage,
            radioSlot = radioSlot,
            navSlot = navSlot,
            mediaSlot = mediaSlot,
            phoneSlot = phoneSlot,
            onRadioClick = { viewModel.onActionClick(ActionType.RADIO) },
            onNavigationClick = { viewModel.onActionClick(ActionType.NAVIGATION) },
            onMediaClick = { viewModel.openBluetoothMusic() },
            onPhoneClick = { viewModel.onActionClick(ActionType.PHONE) },
            onAppsClick = { viewModel.openAppDrawer() },
            onSettingsClick = { viewModel.openThemeSettings() },
            onSlotClick = { slot -> viewModel.onSlotClick(slot) },
            onSlotLongClick = { slot -> viewModel.onSlotLongClick(slot) },
            dockHeightDp = launcherSettings.sportDockHeightDp,
            iconSizeDp = launcherSettings.sportDockIconSizeDp
        )
    }
}

@Composable
private fun ClassicCockpitHomeContent(
    launcherSettings: LauncherSettings,
    isPlaying: Boolean,
    currentMediaTitle: String,
    currentMediaArtist: String,
    leftMenuItems: List<CockpitMenuItem>,
    rightMenuItems: List<CockpitMenuItem>,
    isAlwaysDayMode: Boolean,
    onToggleAlwaysDay: () -> Unit,
    viewModel: MainViewModel
) {
    val speedStatus by SpeedProvider.status.collectAsState()

    val isCenterSpeedometer = launcherSettings.centerDisplayMode == CenterDisplayMode.DIGITAL_SPEEDOMETER ||
            launcherSettings.centerDisplayMode == CenterDisplayMode.ANALOG_SPEEDOMETER
    val isWaitWidgetActive = isCenterSpeedometer && launcherSettings.centerWaitWidget != CenterWaitWidget.NONE

    var hasHadInitialFix by remember { mutableStateOf(false) }
    var showStandby by remember { mutableStateOf(false) }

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
        // Opel Red Ambient Cockpit Lighting
        if (redIntensity > 0.05f) {
            val auraRadius = (450f + 160f * redIntensity).coerceAtMost(1100f)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(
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

            val bottomGlowHeight = (130 + launcherSettings.bottomBarHeightDp * 0.4f + 30f * (redIntensity - 1f).coerceAtLeast(0f)).dp
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(bottomGlowHeight)
                    .align(Alignment.BottomCenter)
                    .background(
                        Brush.verticalGradient(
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
                    top = launcherSettings.topOffsetDp.dp,
                    bottom = launcherSettings.bottomOffsetDp.dp,
                    start = launcherSettings.leftOffsetDp.dp,
                    end = launcherSettings.rightOffsetDp.dp
                )
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                MinimalTopClock(
                    fontFamily = currentFontFamily,
                    appLanguage = launcherSettings.appLanguage
                )

                ScreenModeToggleButton(
                    isAlwaysDay = isAlwaysDayMode,
                    appLanguage = launcherSettings.appLanguage,
                    onClick = onToggleAlwaysDay,
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(start = 22.dp)
                )
            }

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

                    Box(
                        modifier = Modifier.size(computedLogoSize),
                        contentAlignment = Alignment.Center
                    ) {
                        if (launcherSettings.centerMusicAnim) {
                            MusicRing(
                                isPlaying = isPlaying,
                                isScreenVisible = isScreenActive,
                                intensity = launcherSettings.centerMusicAnimIntensity,
                                color = OpelPrimaryRed,
                                modifier = Modifier.fillMaxSize()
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
    }
}
