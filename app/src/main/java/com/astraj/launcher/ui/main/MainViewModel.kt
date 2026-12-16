package com.astraj.launcher.ui.main

import android.content.Context
import android.graphics.Bitmap
import android.view.KeyEvent
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.astraj.launcher.BuildConfig
import com.astraj.launcher.domain.model.ActionType
import com.astraj.launcher.domain.model.AppInfo
import com.astraj.launcher.domain.model.AppStrings
import com.astraj.launcher.domain.model.CockpitMenuItem
import com.astraj.launcher.domain.model.LauncherSettings
import com.astraj.launcher.domain.repository.AppRepository
import com.astraj.launcher.service.ScreenDisplayMode
import com.astraj.launcher.service.TopwayBrightnessController
import com.astraj.launcher.update.AppUpdateManager
import com.astraj.launcher.update.ReleaseInfo
import com.astraj.launcher.update.UpdateError
import com.astraj.launcher.update.UpdateState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel(
    private val appRepository: AppRepository
) : ViewModel() {

    val installedApps: StateFlow<List<AppInfo>> = appRepository.getInstalledApps()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val isWifiConnected: StateFlow<Boolean> = appRepository.isWifiConnected
    val isBluetoothEnabled: StateFlow<Boolean> = appRepository.isBluetoothEnabled

    private val _leftMenuItems = MutableStateFlow(CockpitMenuItem.defaultLeftMenuItems())
    val leftMenuItems: StateFlow<List<CockpitMenuItem>> = _leftMenuItems.asStateFlow()

    private val _rightMenuItems = MutableStateFlow(CockpitMenuItem.defaultRightMenuItems())
    val rightMenuItems: StateFlow<List<CockpitMenuItem>> = _rightMenuItems.asStateFlow()

    // Slot currently being edited via long press
    private val _editingSlot = MutableStateFlow<CockpitMenuItem?>(null)
    val editingSlot: StateFlow<CockpitMenuItem?> = _editingSlot.asStateFlow()

    private val _isAppDrawerVisible = MutableStateFlow(false)
    val isAppDrawerVisible: StateFlow<Boolean> = _isAppDrawerVisible.asStateFlow()

    private val _isThemeSettingsVisible = MutableStateFlow(false)
    val isThemeSettingsVisible: StateFlow<Boolean> = _isThemeSettingsVisible.asStateFlow()

    private val _isCenterSelectorVisible = MutableStateFlow(false)
    val isCenterSelectorVisible: StateFlow<Boolean> = _isCenterSelectorVisible.asStateFlow()

    private val _isAlwaysDayMode = MutableStateFlow(false)
    val isAlwaysDayMode: StateFlow<Boolean> = _isAlwaysDayMode.asStateFlow()

    private var hasResetDisplayModeOnLaunch = false

    private val _launcherSettings = MutableStateFlow(LauncherSettings())
    val launcherSettings: StateFlow<LauncherSettings> = _launcherSettings.asStateFlow()

    val isPlaying: StateFlow<Boolean> = appRepository.isMediaPlaying
    val currentMediaTitle: StateFlow<String> = appRepository.mediaTrackTitle
    val currentMediaArtist: StateFlow<String> = appRepository.mediaArtist
    val mediaAlbumArt: StateFlow<Bitmap?> = appRepository.mediaAlbumArt
    val mediaDurationMs: StateFlow<Long> = appRepository.mediaDurationMs
    val mediaPositionMs: StateFlow<Long> = appRepository.mediaPositionMs
    val mediaPositionUpdateTimeMs: StateFlow<Long> = appRepository.mediaPositionUpdateTimeMs
    val mediaPlaybackSpeed: StateFlow<Float> = appRepository.mediaPlaybackSpeed
    val isNotificationAccessGranted: StateFlow<Boolean> = appRepository.isNotificationAccessGranted

    private val _userMessage = MutableSharedFlow<String>()
    val userMessage: SharedFlow<String> = _userMessage.asSharedFlow()

    val currentVersionName: String = BuildConfig.VERSION_NAME
    val isDebugBuild: Boolean = BuildConfig.DEBUG

    private val _updateState = MutableStateFlow<UpdateState>(UpdateState.Idle)
    val updateState: StateFlow<UpdateState> = _updateState.asStateFlow()

    private var updateJob: Job? = null

    init {
        viewModelScope.launch(Dispatchers.IO) {
            val settings = appRepository.getLauncherSettings()
            _launcherSettings.value = settings
        }
        loadCustomShortcuts()
        refreshApps()
    }

    private fun loadCustomShortcuts() {
        viewModelScope.launch(Dispatchers.IO) {
            val leftConfigs = _leftMenuItems.value.map { item ->
                item to appRepository.getShortcutConfig(item.slotId)
            }
            _leftMenuItems.value = leftConfigs.map { (item, config) ->
                if (config != null) {
                    item.copy(
                        customPackageName = config.packageName,
                        customActivityName = config.activityName,
                        customLabel = config.label,
                        customIcon = null,
                        customIconPackId = config.iconPackId,
                        useOriginalAppIcon = config.useOriginalIcon
                    )
                } else {
                    item.copy(
                        customPackageName = null,
                        customActivityName = null,
                        customLabel = null,
                        customIcon = null,
                        customIconPackId = null,
                        useOriginalAppIcon = false
                    )
                }
            }

            val rightConfigs = _rightMenuItems.value.map { item ->
                item to appRepository.getShortcutConfig(item.slotId)
            }
            _rightMenuItems.value = rightConfigs.map { (item, config) ->
                if (config != null) {
                    item.copy(
                        customPackageName = config.packageName,
                        customActivityName = config.activityName,
                        customLabel = config.label,
                        customIcon = null,
                        customIconPackId = config.iconPackId,
                        useOriginalAppIcon = config.useOriginalIcon
                    )
                } else {
                    item.copy(
                        customPackageName = null,
                        customActivityName = null,
                        customLabel = null,
                        customIcon = null,
                        customIconPackId = null,
                        useOriginalAppIcon = false
                    )
                }
            }

            val leftWithIcons = leftConfigs.map { (item, config) ->
                val iconBitmap = if (config?.useOriginalIcon == true) {
                    appRepository.getAppIconBitmap(config.packageName)
                } else null
                if (config != null) {
                    item.copy(
                        customPackageName = config.packageName,
                        customActivityName = config.activityName,
                        customLabel = config.label,
                        customIcon = iconBitmap,
                        customIconPackId = config.iconPackId,
                        useOriginalAppIcon = config.useOriginalIcon
                    )
                } else {
                    item.copy(
                        customPackageName = null,
                        customActivityName = null,
                        customLabel = null,
                        customIcon = null,
                        customIconPackId = null,
                        useOriginalAppIcon = false
                    )
                }
            }
            _leftMenuItems.value = leftWithIcons

            val rightWithIcons = rightConfigs.map { (item, config) ->
                val iconBitmap = if (config?.useOriginalIcon == true) {
                    appRepository.getAppIconBitmap(config.packageName)
                } else null
                if (config != null) {
                    item.copy(
                        customPackageName = config.packageName,
                        customActivityName = config.activityName,
                        customLabel = config.label,
                        customIcon = iconBitmap,
                        customIconPackId = config.iconPackId,
                        useOriginalAppIcon = config.useOriginalIcon
                    )
                } else {
                    item.copy(
                        customPackageName = null,
                        customActivityName = null,
                        customLabel = null,
                        customIcon = null,
                        customIconPackId = null,
                        useOriginalAppIcon = false
                    )
                }
            }
            _rightMenuItems.value = rightWithIcons
        }
    }

    fun refreshApps() {
        viewModelScope.launch {
            appRepository.refreshInstalledApps()
        }
    }

    fun openAppDrawer() {
        _isAppDrawerVisible.value = true
    }

    fun closeAppDrawer() {
        _isAppDrawerVisible.value = false
    }

    fun openThemeSettings() {
        _isThemeSettingsVisible.value = true
    }

    fun closeThemeSettings() {
        _isThemeSettingsVisible.value = false
    }

    fun openCenterSelector() {
        _isCenterSelectorVisible.value = true
    }

    fun closeCenterSelector() {
        _isCenterSelectorVisible.value = false
    }

    fun returnToHome() {
        _editingSlot.value = null
        _isThemeSettingsVisible.value = false
        _isAppDrawerVisible.value = false
        _isCenterSelectorVisible.value = false
    }

    fun toggleAlwaysDayMode(context: Context) {
        val targetAlwaysDay = !_isAlwaysDayMode.value
        val targetMode = if (targetAlwaysDay) ScreenDisplayMode.ALWAYS_DAY else ScreenDisplayMode.AUTO
        val appContext = context.applicationContext
        val lang = _launcherSettings.value.appLanguage

        viewModelScope.launch(Dispatchers.IO) {
            val result = TopwayBrightnessController.setScreenDisplayMode(appContext, targetMode)
            if (result.isSuccess) {
                _isAlwaysDayMode.value = targetAlwaysDay
                _userMessage.emit(
                    if (targetAlwaysDay) AppStrings.screenModeSwitchedToDay(lang)
                    else AppStrings.screenModeSwitchedToAuto(lang)
                )
                if (targetAlwaysDay) {
                    delay(150L)
                    TopwayBrightnessController.setBrightnessLevel(
                        context = appContext,
                        level = TopwayBrightnessController.MAX_LEVEL,
                        isNightMode = false
                    )
                }
            } else {
                _userMessage.emit(AppStrings.screenModeFailed(lang))
            }
        }
    }

    fun resetDisplayModeToAutoOnLaunch(context: Context) {
        if (hasResetDisplayModeOnLaunch) return
        hasResetDisplayModeOnLaunch = true
        resetDisplayModeToAuto(context)
    }

    fun resetDisplayModeToAuto(context: Context) {
        _isAlwaysDayMode.value = false
        val appContext = context.applicationContext
        viewModelScope.launch(Dispatchers.IO) {
            TopwayBrightnessController.setScreenDisplayMode(appContext, ScreenDisplayMode.AUTO)
        }
    }

    fun updateLauncherSettings(settings: LauncherSettings) {
        _launcherSettings.value = settings
        appRepository.saveLauncherSettings(settings)
    }

    fun openSystemSettings() {
        appRepository.openSystemSettings()
    }

    fun openNotificationAccessSettings() {
        appRepository.openNotificationAccessSettings()
    }

    fun onSlotClick(item: CockpitMenuItem) {
        val success = appRepository.launchSlot(item)
        if (!success) {
            viewModelScope.launch {
                _userMessage.emit("Unable to open ${item.displayTitle}. No app found.")
            }
        }
    }

    fun onSlotLongClick(item: CockpitMenuItem) {
        _editingSlot.value = item
    }

    fun closeSlotEditor() {
        _editingSlot.value = null
    }

    fun assignSlotApp(slot: CockpitMenuItem, app: AppInfo) {
        assignSlotCustomConfig(
            slot,
            com.astraj.launcher.domain.repository.CustomShortcutConfig(
                packageName = app.packageName,
                activityName = app.activityName,
                label = app.label,
                iconPackId = null,
                useOriginalIcon = false
            )
        )
    }

    fun assignSlotCustomConfig(
        slot: CockpitMenuItem,
        config: com.astraj.launcher.domain.repository.CustomShortcutConfig
    ) {
        appRepository.saveShortcutConfig(slot.slotId, config)
        loadCustomShortcuts()
        _editingSlot.value = null
        viewModelScope.launch {
            _userMessage.emit("${config.label.uppercase()} kaydedildi")
        }
    }

    fun resetSlotToDefault(slot: CockpitMenuItem) {
        appRepository.saveShortcutConfig(slot.slotId, null)
        _leftMenuItems.value = CockpitMenuItem.defaultLeftMenuItems()
        _rightMenuItems.value = CockpitMenuItem.defaultRightMenuItems()
        loadCustomShortcuts()
        _editingSlot.value = null
        viewModelScope.launch {
            _userMessage.emit("${slot.title} varsayılana döndürüldü")
        }
    }

    fun onActionClick(actionType: ActionType) {
        if (actionType == ActionType.APPLICATIONS) {
            openAppDrawer()
            return
        }

        val success = appRepository.launchQuickAction(actionType)
        if (!success) {
            viewModelScope.launch {
                _userMessage.emit("Unable to open ${actionType.name.lowercase().replaceFirstChar { it.uppercase() }}. No app found.")
            }
        }
    }

    fun onAppClick(app: AppInfo) {
        val success = appRepository.launchApp(app)
        if (!success) {
            viewModelScope.launch {
                _userMessage.emit("Could not launch ${app.label}.")
            }
        }
    }

    fun openBluetoothMusic() {
        val success = appRepository.launchBluetoothMusic()
        if (!success) {
            onActionClick(ActionType.MUSIC)
        }
    }

    fun mediaPrevious() {
        com.astraj.launcher.service.TwMediaKeys.prev()
    }

    fun mediaPlayPause() {
        appRepository.sendMediaKeyEvent(KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE)
    }

    fun mediaNext() {
        com.astraj.launcher.service.TwMediaKeys.next()
    }

    fun checkForUpdates() {
        if (_updateState.value is UpdateState.Checking || _updateState.value is UpdateState.Downloading) {
            return
        }
        updateJob?.cancel()
        updateJob = viewModelScope.launch {
            _updateState.value = UpdateState.Checking
            _updateState.value = AppUpdateManager.checkLatestRelease(
                currentVersion = currentVersionName,
                preferDebug = isDebugBuild
            )
        }
    }

    fun downloadUpdate(context: Context, release: ReleaseInfo) {
        if (_updateState.value is UpdateState.Downloading) return
        val appContext = context.applicationContext
        updateJob?.cancel()
        updateJob = viewModelScope.launch {
            _updateState.value = UpdateState.Downloading(
                release = release,
                progressPercent = 0,
                downloadedBytes = 0L,
                totalBytes = release.apkSizeBytes
            )
            try {
                val apkFile = AppUpdateManager.downloadApk(
                    context = appContext,
                    release = release,
                    onProgress = { percent, downloaded, total ->
                        _updateState.value = UpdateState.Downloading(
                            release = release,
                            progressPercent = percent,
                            downloadedBytes = downloaded,
                            totalBytes = total
                        )
                    }
                )
                _updateState.value = UpdateState.ReadyToInstall(release = release, apkFile = apkFile)
                AppUpdateManager.launchApkInstaller(appContext, apkFile)
            } catch (_: CancellationException) {
                _updateState.value = UpdateState.UpdateAvailable(
                    currentVersion = currentVersionName,
                    release = release
                )
            } catch (e: Exception) {
                _updateState.value = UpdateState.Error(UpdateError.DOWNLOAD_FAILED, e.message)
            }
        }
    }

    fun cancelUpdateDownload() {
        updateJob?.cancel()
        updateJob = null
    }

    fun installDownloadedUpdate(context: Context): Boolean {
        val state = _updateState.value as? UpdateState.ReadyToInstall ?: return false
        return try {
            AppUpdateManager.launchApkInstaller(context.applicationContext, state.apkFile)
        } catch (e: Exception) {
            _updateState.value = UpdateState.Error(UpdateError.INSTALL_FAILED, e.message)
            false
        }
    }

    override fun onCleared() {
        super.onCleared()
        appRepository.cleanup()
    }
}
