package com.astraj.launcher.platform

import android.bluetooth.BluetoothAdapter
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.SharedPreferences
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.content.pm.ResolveInfo
import android.graphics.Bitmap
import android.media.AudioManager
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.net.Uri
import android.os.SystemClock
import android.provider.MediaStore
import android.provider.Settings
import android.util.Log
import android.view.KeyEvent
import com.astraj.launcher.domain.model.ActionType
import com.astraj.launcher.domain.model.AppInfo
import com.astraj.launcher.domain.model.CockpitMenuItem
import com.astraj.launcher.domain.repository.AppRepository
import com.astraj.launcher.service.TopwayBtLogcatWatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext

class AppRepositoryImpl(
    private val context: Context
) : AppRepository {

    private val packageManager: PackageManager = context.packageManager
    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
    private val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
    private val prefs: SharedPreferences = context.getSharedPreferences("astraj_shortcuts_prefs", Context.MODE_PRIVATE)

    private var networkCallback: ConnectivityManager.NetworkCallback? = null
    private var bluetoothReceiver: BroadcastReceiver? = null
    private var mediaReceiver: BroadcastReceiver? = null

    private val _appsState = MutableStateFlow<List<AppInfo>>(emptyList())
    override fun getInstalledApps(): Flow<List<AppInfo>> = _appsState.asStateFlow()

    private val _isWifiConnected = MutableStateFlow(false)
    override val isWifiConnected: StateFlow<Boolean> = _isWifiConnected.asStateFlow()

    private val _isBluetoothEnabled = MutableStateFlow(false)
    override val isBluetoothEnabled: StateFlow<Boolean> = _isBluetoothEnabled.asStateFlow()

    override val mediaTrackTitle: StateFlow<String> = com.astraj.launcher.service.MediaHub.mediaTitle
    override val mediaArtist: StateFlow<String> = com.astraj.launcher.service.MediaHub.mediaArtist
    override val isMediaPlaying: StateFlow<Boolean> = com.astraj.launcher.service.MediaHub.isPlaying
    override val mediaAlbumArt: StateFlow<Bitmap?> = com.astraj.launcher.service.MediaHub.albumArt
    override val mediaDurationMs: StateFlow<Long> = com.astraj.launcher.service.MediaHub.durationMs
    override val mediaPositionMs: StateFlow<Long> = com.astraj.launcher.service.MediaHub.positionMs
    override val mediaPositionUpdateTimeMs: StateFlow<Long> = com.astraj.launcher.service.MediaHub.positionUpdateTimeMs
    override val mediaPlaybackSpeed: StateFlow<Float> = com.astraj.launcher.service.MediaHub.playbackSpeed
    override val isNotificationAccessGranted: StateFlow<Boolean> = com.astraj.launcher.service.MediaHub.isNotificationAccessGranted

    init {
        com.astraj.launcher.service.MediaHub.checkNotificationAccess(context)
        TopwayBtLogcatWatcher.start(context)
        setupConnectivityMonitoring()
        setupBluetoothMonitoring()
        setupMediaReceiver()
    }

    private fun setupConnectivityMonitoring() {
        connectivityManager?.let { cm ->
            try {
                val activeNetwork = cm.activeNetwork
                val caps = cm.getNetworkCapabilities(activeNetwork)
                _isWifiConnected.value = caps?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true

                val request = NetworkRequest.Builder()
                    .addTransportType(NetworkCapabilities.TRANSPORT_WIFI)
                    .build()

                val callback = object : ConnectivityManager.NetworkCallback() {
                    override fun onAvailable(network: Network) {
                        _isWifiConnected.value = true
                    }

                    override fun onLost(network: Network) {
                        _isWifiConnected.value = false
                    }
                }
                networkCallback = callback
                cm.registerNetworkCallback(request, callback)
            } catch (e: Exception) {
                Log.w(TAG, "Network monitoring error", e)
            }
        }
    }

    private fun setupBluetoothMonitoring() {
        try {
            @Suppress("DEPRECATION")
            val btAdapter = BluetoothAdapter.getDefaultAdapter()
            _isBluetoothEnabled.value = btAdapter?.isEnabled == true

            val filter = IntentFilter(BluetoothAdapter.ACTION_STATE_CHANGED)
            val receiver = object : BroadcastReceiver() {
                override fun onReceive(c: Context?, intent: Intent?) {
                    val state = intent?.getIntExtra(BluetoothAdapter.EXTRA_STATE, BluetoothAdapter.ERROR)
                    _isBluetoothEnabled.value = (state == BluetoothAdapter.STATE_ON)
                }
            }
            bluetoothReceiver = receiver
            context.registerReceiver(receiver, filter)
        } catch (e: Exception) {
            Log.w(TAG, "Bluetooth monitoring error", e)
        }
    }

    private fun setupMediaReceiver() {
        val filter = IntentFilter().apply {
            // Standard Android Media Intents
            addAction("com.android.music.metachanged")
            addAction("com.android.music.playstatechanged")
            addAction("com.android.music.playbackcomplete")
            addAction("com.android.music.queuechanged")
            // Popular players (Spotify, etc.)
            addAction("com.spotify.music.metadatachanged")
            addAction("com.spotify.music.playbackstatechanged")
            // Chinese Head Unit / MCU Bluetooth Media Broadcasts (FOR-X, Topway/TS, FYT, Microntek)
            addAction("com.ts.bt.music.title")
            addAction("com.ts.bt.music.artist")
            addAction("com.ts.bt.music.state")
            addAction("syu.ms.bt.music.title")
            addAction("syu.ms.bt.music.artist")
            addAction("syu.ms.bt.music.state")
            addAction("com.microntek.bt.report")
            addAction("com.microntek.music.title")
            addAction("com.microntek.music.artist")
            addAction("com.microntek.btmusic.title")
            addAction("com.microntek.btmusic.artist")
            addAction("com.microntek.btmusic.playstate")
            addAction("com.forx.bt.music.title")
            addAction("com.forx.bt.music.artist")
            addAction("com.forx.bt.music.state")
            addAction("action.ts.music.info")
            addAction("com.car.media.title")
            addAction("com.autochips.bluetooth.music")
            addAction("android.bluetooth.avrcp-controller.profile.action.TRACK_CHANGED")
            addAction("android.bluetooth.a2dp-sink.profile.action.PLAYING_STATE_CHANGED")
            addAction("cn.manstep.phonemirrorbox.METACHANGED")
            addAction("com.zjinnova.zlink.METACHANGED")
        }

        val receiver = object : BroadcastReceiver() {
            override fun onReceive(c: Context?, intent: Intent?) {
                if (intent == null) return
                try {
                    val title = intent.getStringExtra("track")
                        ?: intent.getStringExtra("title")
                        ?: intent.getStringExtra("music_name")
                        ?: intent.getStringExtra("cur_title")
                        ?: intent.getStringExtra("name")
                        ?: intent.getStringExtra("song")
                        ?: intent.getStringExtra("song_name")

                    val artist = intent.getStringExtra("artist")
                        ?: intent.getStringExtra("music_artist")
                        ?: intent.getStringExtra("cur_artist")
                        ?: intent.getStringExtra("singer")

                    val isPlaying = intent.getBooleanExtra("playing", false) ||
                            intent.getIntExtra("playstate", 0) == 1 ||
                            intent.getIntExtra("state", 0) == 1 ||
                            intent.getBooleanExtra("isplaying", false)

                    val hasPlayState = intent.hasExtra("playing") || intent.hasExtra("playstate") ||
                            intent.hasExtra("state") || intent.hasExtra("isplaying")

                    com.astraj.launcher.service.MediaHub.updateMedia(
                        title = title,
                        artist = artist,
                        isPlaying = if (hasPlayState) isPlaying else null
                    )
                } catch (e: Exception) {
                    Log.w(TAG, "Media broadcast parse error", e)
                }
            }
        }
        mediaReceiver = receiver

        try {
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
                context.registerReceiver(receiver, filter, Context.RECEIVER_EXPORTED)
            } else {
                context.registerReceiver(receiver, filter)
            }
        } catch (e: Exception) {
            Log.w(TAG, "Failed to register media receiver", e)
        }
    }

    override suspend fun refreshInstalledApps() = withContext(Dispatchers.IO) {
        val launcherIntent = Intent(Intent.ACTION_MAIN, null).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }

        val resolveInfos: List<ResolveInfo> = try {
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
                packageManager.queryIntentActivities(
                    launcherIntent,
                    PackageManager.ResolveInfoFlags.of(PackageManager.MATCH_ALL.toLong())
                )
            } else {
                @Suppress("DEPRECATION")
                packageManager.queryIntentActivities(launcherIntent, 0)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error querying launcher activities", e)
            emptyList()
        }

        val appList = resolveInfos
            .filter { it.activityInfo.packageName != context.packageName }
            .map { resolveInfo ->
                val label = resolveInfo.loadLabel(packageManager)?.toString()
                    ?: resolveInfo.activityInfo.name
                val isSystem = (resolveInfo.activityInfo.applicationInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0
                val icon = try {
                    resolveInfo.loadIcon(packageManager)
                } catch (e: Exception) {
                    null
                }

                AppInfo(
                    label = label,
                    packageName = resolveInfo.activityInfo.packageName,
                    activityName = resolveInfo.activityInfo.name,
                    icon = icon,
                    isSystemApp = isSystem
                )
            }
            .sortedBy { it.label.lowercase() }

        _appsState.value = appList
    }

    override fun launchApp(appInfo: AppInfo): Boolean {
        return try {
            val intent = Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_LAUNCHER)
                component = ComponentName(appInfo.packageName, appInfo.activityName)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED
            }
            context.startActivity(intent)
            true
        } catch (e: Exception) {
            Log.e(TAG, "Failed to launch app with component: ${appInfo.packageName}/${appInfo.activityName}", e)
            try {
                val launchIntent = packageManager.getLaunchIntentForPackage(appInfo.packageName)?.apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                if (launchIntent != null) {
                    context.startActivity(launchIntent)
                    true
                } else {
                    false
                }
            } catch (e2: Exception) {
                Log.e(TAG, "Failed fallback launch for ${appInfo.packageName}", e2)
                false
            }
        }
    }

    override fun saveCustomShortcut(slotId: String, appInfo: AppInfo?) {
        if (appInfo == null) {
            saveShortcutConfig(slotId, null)
        } else {
            saveShortcutConfig(
                slotId,
                com.astraj.launcher.domain.repository.CustomShortcutConfig(
                    packageName = appInfo.packageName,
                    activityName = appInfo.activityName,
                    label = appInfo.label,
                    iconPackId = null,
                    useOriginalIcon = false
                )
            )
        }
    }

    override fun saveShortcutConfig(slotId: String, config: com.astraj.launcher.domain.repository.CustomShortcutConfig?) {
        if (config == null) {
            prefs.edit()
                .remove("${slotId}_pkg")
                .remove("${slotId}_act")
                .remove("${slotId}_lbl")
                .remove("${slotId}_icon_pack_id")
                .remove("${slotId}_use_original_icon")
                .apply()
        } else {
            prefs.edit()
                .putString("${slotId}_pkg", config.packageName)
                .putString("${slotId}_act", config.activityName)
                .putString("${slotId}_lbl", config.label)
                .putString("${slotId}_icon_pack_id", config.iconPackId)
                .putBoolean("${slotId}_use_original_icon", config.useOriginalIcon)
                .apply()
        }
    }

    override fun getShortcutConfig(slotId: String): com.astraj.launcher.domain.repository.CustomShortcutConfig? {
        val pkg = prefs.getString("${slotId}_pkg", null) ?: return null
        val act = prefs.getString("${slotId}_act", null) ?: return null
        val lbl = prefs.getString("${slotId}_lbl", "") ?: ""
        val iconPackId = prefs.getString("${slotId}_icon_pack_id", null)
        val useOriginalIcon = prefs.getBoolean("${slotId}_use_original_icon", false)
        return com.astraj.launcher.domain.repository.CustomShortcutConfig(
            packageName = pkg,
            activityName = act,
            label = lbl,
            iconPackId = iconPackId,
            useOriginalIcon = useOriginalIcon
        )
    }

    override fun getLauncherSettings(): com.astraj.launcher.domain.model.LauncherSettings {
        val langStr = prefs.getString("setting_language", com.astraj.launcher.domain.model.AppLanguage.TURKISH.name)
        val appLanguage = try {
            com.astraj.launcher.domain.model.AppLanguage.valueOf(langStr ?: "")
        } catch (e: Exception) {
            com.astraj.launcher.domain.model.AppLanguage.TURKISH
        }
        val fontName = prefs.getString("setting_font", com.astraj.launcher.domain.model.LauncherFontFamily.MODERN_SANS.name)
        val fontFamily = try {
            com.astraj.launcher.domain.model.LauncherFontFamily.valueOf(fontName ?: "")
        } catch (e: Exception) {
            com.astraj.launcher.domain.model.LauncherFontFamily.MODERN_SANS
        }
        val logoSize = prefs.getFloat("setting_logo_size", 190f)
        val iconSize = prefs.getFloat("setting_icon_size", 24f)
        val menuTextSize = prefs.getFloat("setting_menu_text_size", 14f)
        val menuItemHeight = prefs.getFloat("setting_menu_item_height", 50f)
        val bottomBarHeight = prefs.getFloat("setting_bottom_bar_height", 76f)
        val redGlowIntensity = prefs.getFloat("setting_red_glow_intensity", 0.7f)
        val uiScale = prefs.getInt("setting_ui_scale", 100)
        val topOffset = prefs.getFloat("setting_top_offset", 0f)
        val bottomOffset = prefs.getFloat("setting_bottom_offset", 0f)
        val leftOffset = prefs.getFloat("setting_left_offset", 0f)
        val rightOffset = prefs.getFloat("setting_right_offset", 0f)
        val scheduleEnabled = prefs.getBoolean("setting_red_ambient_schedule_enabled", false)
        val dayStartHour = prefs.getInt("setting_red_ambient_day_start_hour", 8)
        val dayEndHour = prefs.getInt("setting_red_ambient_day_end_hour", 18)
        val dayIntensity = prefs.getFloat("setting_red_ambient_day_intensity", 2.0f)
        val nightIntensity = prefs.getFloat("setting_red_ambient_night_intensity", 1.0f)
        val displayModeName = prefs.getString("setting_center_display_mode", com.astraj.launcher.domain.model.CenterDisplayMode.APP_LOGO.name)
        val centerDisplayMode = try {
            com.astraj.launcher.domain.model.CenterDisplayMode.valueOf(displayModeName ?: "")
        } catch (e: Exception) {
            com.astraj.launcher.domain.model.CenterDisplayMode.APP_LOGO
        }
        val waitWidgetStr = prefs.getString("center_wait_widget", com.astraj.launcher.domain.model.CenterWaitWidget.LOGO.id)
        val centerWaitWidget = com.astraj.launcher.domain.model.CenterWaitWidget.fromId(waitWidgetStr)
        val musicAnim = prefs.getBoolean("center_music_anim", false)
        val musicAnimIntensityStr = prefs.getString("center_music_anim_intensity", com.astraj.launcher.domain.model.MusicAnimIntensity.HIGH.id)
        val musicAnimIntensity = com.astraj.launcher.domain.model.MusicAnimIntensity.fromId(musicAnimIntensityStr)
        val launcherThemeStr = prefs.getString("launcher_theme", com.astraj.launcher.domain.model.LauncherTheme.SPORT.id)
        val launcherTheme = com.astraj.launcher.domain.model.LauncherTheme.fromId(launcherThemeStr)
        val sportCarScale = prefs.getInt("sport_car_scale_percent", 84)
        val sportClockSize = prefs.getFloat("sport_clock_size_sp", 66f)
        val sportMusicCardWidth = prefs.getFloat("sport_music_card_width_dp", 276f)
        val sportDockHeight = prefs.getFloat("sport_dock_height_dp", 135f)
        val sportDockIconSize = prefs.getFloat("sport_dock_icon_size_dp", 34f)
        return com.astraj.launcher.domain.model.LauncherSettings(
            appLanguage = appLanguage,
            fontFamily = fontFamily,
            centerLogoSize = logoSize,
            menuIconSize = iconSize,
            menuTextSizeSp = menuTextSize,
            menuItemHeightDp = menuItemHeight,
            bottomBarHeightDp = bottomBarHeight,
            redAmbientGlowIntensity = redGlowIntensity,
            uiScalePercent = uiScale,
            topOffsetDp = topOffset,
            bottomOffsetDp = bottomOffset,
            leftOffsetDp = leftOffset,
            rightOffsetDp = rightOffset,
            redAmbientScheduleEnabled = scheduleEnabled,
            redAmbientDayStartHour = dayStartHour,
            redAmbientDayEndHour = dayEndHour,
            redAmbientDayIntensity = dayIntensity,
            redAmbientNightIntensity = nightIntensity,
            centerDisplayMode = centerDisplayMode,
            centerWaitWidget = centerWaitWidget,
            centerMusicAnim = musicAnim,
            centerMusicAnimIntensity = musicAnimIntensity,
            launcherTheme = launcherTheme,
            sportCarScalePercent = sportCarScale,
            sportClockSizeSp = sportClockSize,
            sportMusicCardWidthDp = sportMusicCardWidth,
            sportDockHeightDp = sportDockHeight,
            sportDockIconSizeDp = sportDockIconSize
        )
    }

    override fun saveLauncherSettings(settings: com.astraj.launcher.domain.model.LauncherSettings) {
        prefs.edit()
            .putString("setting_language", settings.appLanguage.name)
            .putString("setting_font", settings.fontFamily.name)
            .putFloat("setting_logo_size", settings.centerLogoSize)
            .putFloat("setting_icon_size", settings.menuIconSize)
            .putFloat("setting_menu_text_size", settings.menuTextSizeSp)
            .putFloat("setting_menu_item_height", settings.menuItemHeightDp)
            .putFloat("setting_bottom_bar_height", settings.bottomBarHeightDp)
            .putFloat("setting_red_glow_intensity", settings.redAmbientGlowIntensity)
            .putInt("setting_ui_scale", settings.uiScalePercent)
            .putFloat("setting_top_offset", settings.topOffsetDp)
            .putFloat("setting_bottom_offset", settings.bottomOffsetDp)
            .putFloat("setting_left_offset", settings.leftOffsetDp)
            .putFloat("setting_right_offset", settings.rightOffsetDp)
            .putBoolean("setting_red_ambient_schedule_enabled", settings.redAmbientScheduleEnabled)
            .putInt("setting_red_ambient_day_start_hour", settings.redAmbientDayStartHour)
            .putInt("setting_red_ambient_day_end_hour", settings.redAmbientDayEndHour)
            .putFloat("setting_red_ambient_day_intensity", settings.redAmbientDayIntensity)
            .putFloat("setting_red_ambient_night_intensity", settings.redAmbientNightIntensity)
            .putString("setting_center_display_mode", settings.centerDisplayMode.name)
            .putString("center_wait_widget", settings.centerWaitWidget.id)
            .putBoolean("center_music_anim", settings.centerMusicAnim)
            .putString("center_music_anim_intensity", settings.centerMusicAnimIntensity.id)
            .putString("launcher_theme", settings.launcherTheme.id)
            .putInt("sport_car_scale_percent", settings.sportCarScalePercent)
            .putFloat("sport_clock_size_sp", settings.sportClockSizeSp)
            .putFloat("sport_music_card_width_dp", settings.sportMusicCardWidthDp)
            .putFloat("sport_dock_height_dp", settings.sportDockHeightDp)
            .putFloat("sport_dock_icon_size_dp", settings.sportDockIconSizeDp)
            .apply()
    }

    override fun openSystemSettings() {
        launchQuickAction(ActionType.SETTINGS)
    }

    override fun getCustomShortcut(slotId: String): Triple<String, String, String>? {
        val pkg = prefs.getString("${slotId}_pkg", null) ?: return null
        val act = prefs.getString("${slotId}_act", null) ?: return null
        val lbl = prefs.getString("${slotId}_lbl", "") ?: ""
        return Triple(pkg, act, lbl)
    }

    override fun getAppIconBitmap(packageName: String): android.graphics.Bitmap? {
        return try {
            val drawable = packageManager.getApplicationIcon(packageName)
            if (drawable is android.graphics.drawable.BitmapDrawable && drawable.bitmap != null) {
                drawable.bitmap
            } else {
                val width = if (drawable.intrinsicWidth > 0) drawable.intrinsicWidth else 96
                val height = if (drawable.intrinsicHeight > 0) drawable.intrinsicHeight else 96
                val bitmap = android.graphics.Bitmap.createBitmap(width, height, android.graphics.Bitmap.Config.ARGB_8888)
                val canvas = android.graphics.Canvas(bitmap)
                drawable.setBounds(0, 0, canvas.width, canvas.height)
                drawable.draw(canvas)
                bitmap
            }
        } catch (e: Exception) {
            null
        }
    }

    override fun launchSlot(item: CockpitMenuItem): Boolean {
        if (!item.customPackageName.isNullOrBlank() && !item.customActivityName.isNullOrBlank()) {
            val customApp = AppInfo(
                label = item.customLabel ?: item.title,
                packageName = item.customPackageName,
                activityName = item.customActivityName
            )
            val success = launchApp(customApp)
            if (success) return true
        }

        // Fallback to default action for that slot
        return launchQuickAction(item.type)
    }

    override fun launchQuickAction(actionType: ActionType): Boolean {
        val apps = _appsState.value

        return when (actionType) {
            ActionType.RADIO -> {
                val radioApp = apps.firstOrNull { app ->
                    val pkg = app.packageName.lowercase()
                    val lbl = app.label.lowercase()
                    pkg.contains("radio") || pkg.contains("fm") || lbl.contains("radio") || lbl.contains("fm")
                }

                if (radioApp != null && launchApp(radioApp)) {
                    true
                } else {
                    launchQuickAction(ActionType.MUSIC)
                }
            }

            ActionType.NAVIGATION -> {
                val navApp = apps.firstOrNull { app ->
                    val pkg = app.packageName.lowercase()
                    pkg.contains("maps") || pkg.contains("navi") || pkg.contains("waze") ||
                            pkg.contains("yandex") || pkg.contains("here") || pkg.contains("sygic")
                }

                if (navApp != null && launchApp(navApp)) {
                    true
                } else {
                    try {
                        val geoIntent = Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=")).apply {
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        }
                        context.startActivity(geoIntent)
                        true
                    } catch (e: Exception) {
                        Log.e(TAG, "Geo intent failed", e)
                        false
                    }
                }
            }

            ActionType.MUSIC -> {
                // Prioritize opening native Topway Bluetooth music screen
                if (TopwayBtLogcatWatcher.launchBtMusicApp(context)) {
                    return true
                }

                val musicApp = apps.firstOrNull { app ->
                    val pkg = app.packageName.lowercase()
                    val lbl = app.label.lowercase()
                    pkg.contains("spotify") || pkg.contains("music") || pkg.contains("audio") ||
                            pkg.contains("media") || lbl.contains("music") || lbl.contains("media")
                }

                if (musicApp != null && launchApp(musicApp)) {
                    true
                } else {
                    try {
                        val mediaIntent = Intent(Intent.ACTION_MAIN).apply {
                            addCategory(Intent.CATEGORY_APP_MUSIC)
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        }
                        context.startActivity(mediaIntent)
                        true
                    } catch (e: Exception) {
                        try {
                            @Suppress("DEPRECATION")
                            val legacyIntent = Intent(MediaStore.INTENT_ACTION_MUSIC_PLAYER).apply {
                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            }
                            context.startActivity(legacyIntent)
                            true
                        } catch (e2: Exception) {
                            Log.e(TAG, "Media intent failed", e2)
                            false
                        }
                    }
                }
            }

            ActionType.PHONE -> {
                val phoneApp = apps.firstOrNull { app ->
                    val pkg = app.packageName.lowercase()
                    pkg.contains("dialer") || pkg.contains("phone") || pkg.contains("telecom")
                }

                if (phoneApp != null && launchApp(phoneApp)) {
                    true
                } else {
                    try {
                        val dialIntent = Intent(Intent.ACTION_DIAL).apply {
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        }
                        context.startActivity(dialIntent)
                        true
                    } catch (e: Exception) {
                        Log.e(TAG, "Dial intent failed", e)
                        false
                    }
                }
            }

            ActionType.INTERNET -> {
                val browserApp = apps.firstOrNull { app ->
                    val pkg = app.packageName.lowercase()
                    val lbl = app.label.lowercase()
                    pkg.contains("chrome") || pkg.contains("browser") || pkg.contains("firefox") ||
                            lbl.contains("browser") || lbl.contains("internet") || lbl.contains("chrome")
                }

                if (browserApp != null && launchApp(browserApp)) {
                    true
                } else {
                    try {
                        val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com")).apply {
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        }
                        context.startActivity(browserIntent)
                        true
                    } catch (e: Exception) {
                        Log.e(TAG, "Browser intent failed", e)
                        false
                    }
                }
            }

            ActionType.FILES -> {
                val filesApp = apps.firstOrNull { app ->
                    val pkg = app.packageName.lowercase()
                    val lbl = app.label.lowercase()
                    pkg.contains("filemanager") || pkg.contains("documentsui") || pkg.contains("files") ||
                            pkg.contains("explorer") || lbl.contains("file") || lbl.contains("explorer")
                }

                if (filesApp != null && launchApp(filesApp)) {
                    true
                } else {
                    try {
                        val fileIntent = Intent(Intent.ACTION_GET_CONTENT).apply {
                            type = "*/*"
                            addCategory(Intent.CATEGORY_OPENABLE)
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        }
                        context.startActivity(fileIntent)
                        true
                    } catch (e: Exception) {
                        Log.e(TAG, "Files intent failed", e)
                        false
                    }
                }
            }

            ActionType.SETTINGS -> {
                val carSettingsApp = apps.firstOrNull { app ->
                    val pkg = app.packageName.lowercase()
                    val lbl = app.label.lowercase()
                    pkg.contains("carsettings") || (pkg.contains("settings") && lbl.contains("car"))
                }

                if (carSettingsApp != null && launchApp(carSettingsApp)) {
                    true
                } else {
                    try {
                        val settingsIntent = Intent(Settings.ACTION_SETTINGS).apply {
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        }
                        context.startActivity(settingsIntent)
                        true
                    } catch (e: Exception) {
                        Log.e(TAG, "Settings intent failed", e)
                        false
                    }
                }
            }

            ActionType.APPLICATIONS -> true
        }
    }

    override fun openNotificationAccessSettings() {
        try {
            val intent = Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to open notification listener settings", e)
        }
    }

    override fun launchBluetoothMusic(): Boolean {
        return TopwayBtLogcatWatcher.launchBtMusicApp(context)
    }

    override fun sendMediaKeyEvent(keyCode: Int) {
        try {
            // 1. Dispatch Topway specific Bluetooth commands & Global AudioManager key event
            TopwayBtLogcatWatcher.sendMediaCommand(context, keyCode, audioManager)

            // 2. Also try active MediaController (Spotify, YouTube Music, TLink5, etc.)
            com.astraj.launcher.service.MediaHub.sendMediaCommand(keyCode)
        } catch (e: Exception) {
            Log.e(TAG, "Error sending media key event $keyCode", e)
        }
    }

    override fun cleanup() {
        networkCallback?.let { callback ->
            try {
                connectivityManager?.unregisterNetworkCallback(callback)
            } catch (e: Exception) {
                Log.w(TAG, "Error unregistering network callback", e)
            }
            networkCallback = null
        }

        bluetoothReceiver?.let { receiver ->
            try {
                context.unregisterReceiver(receiver)
            } catch (e: Exception) {
                Log.w(TAG, "Error unregistering bluetooth receiver", e)
            }
            bluetoothReceiver = null
        }

        mediaReceiver?.let { receiver ->
            try {
                context.unregisterReceiver(receiver)
            } catch (e: Exception) {
                Log.w(TAG, "Error unregistering media receiver", e)
            }
            mediaReceiver = null
        }
    }

    companion object {
        private const val TAG = "AppRepositoryImpl"
    }
}
