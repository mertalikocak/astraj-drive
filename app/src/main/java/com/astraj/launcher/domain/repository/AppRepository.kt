package com.astraj.launcher.domain.repository

import android.graphics.Bitmap
import com.astraj.launcher.domain.model.ActionType
import com.astraj.launcher.domain.model.AppInfo
import com.astraj.launcher.domain.model.CockpitMenuItem
import com.astraj.launcher.domain.model.LauncherSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

data class CustomShortcutConfig(
    val packageName: String,
    val activityName: String,
    val label: String,
    val iconPackId: String? = null,
    val useOriginalIcon: Boolean = false
)

interface AppRepository {
    fun getInstalledApps(): Flow<List<AppInfo>>
    suspend fun refreshInstalledApps()
    fun launchApp(appInfo: AppInfo): Boolean
    fun launchQuickAction(actionType: ActionType): Boolean
    fun launchSlot(item: CockpitMenuItem): Boolean
    fun saveCustomShortcut(slotId: String, appInfo: AppInfo?)
    fun getCustomShortcut(slotId: String): Triple<String, String, String>?
    fun saveShortcutConfig(slotId: String, config: CustomShortcutConfig?)
    fun getShortcutConfig(slotId: String): CustomShortcutConfig?
    fun getAppIconBitmap(packageName: String): Bitmap?
    fun sendMediaKeyEvent(keyCode: Int)
    fun launchBluetoothMusic(): Boolean
    fun getLauncherSettings(): LauncherSettings
    fun saveLauncherSettings(settings: LauncherSettings)
    fun openSystemSettings()
    fun openNotificationAccessSettings()
    val isWifiConnected: StateFlow<Boolean>
    val isBluetoothEnabled: StateFlow<Boolean>
    val mediaTrackTitle: StateFlow<String>
    val mediaArtist: StateFlow<String>
    val isMediaPlaying: StateFlow<Boolean>
    val mediaAlbumArt: StateFlow<Bitmap?>
    val mediaDurationMs: StateFlow<Long>
    val mediaPositionMs: StateFlow<Long>
    val mediaPositionUpdateTimeMs: StateFlow<Long>
    val mediaPlaybackSpeed: StateFlow<Float>
    val isNotificationAccessGranted: StateFlow<Boolean>
    fun cleanup()
}
