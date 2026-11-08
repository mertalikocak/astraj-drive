package com.astraj.launcher.ui.main

import android.view.KeyEvent
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.astraj.launcher.domain.model.ActionType
import com.astraj.launcher.domain.model.AppInfo
import com.astraj.launcher.domain.model.CockpitMenuItem
import com.astraj.launcher.domain.model.LauncherSettings
import com.astraj.launcher.domain.repository.AppRepository
import kotlinx.coroutines.Dispatchers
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

    private val _launcherSettings = MutableStateFlow(LauncherSettings())
    val launcherSettings: StateFlow<LauncherSettings> = _launcherSettings.asStateFlow()

    val isPlaying: StateFlow<Boolean> = appRepository.isMediaPlaying
    val currentMediaTitle: StateFlow<String> = appRepository.mediaTrackTitle
    val currentMediaArtist: StateFlow<String> = appRepository.mediaArtist
    val isNotificationAccessGranted: StateFlow<Boolean> = appRepository.isNotificationAccessGranted

    private val _userMessage = MutableSharedFlow<String>()
    val userMessage: SharedFlow<String> = _userMessage.asSharedFlow()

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

    override fun onCleared() {
        super.onCleared()
        appRepository.cleanup()
    }
}
