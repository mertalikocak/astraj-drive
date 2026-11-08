package com.astraj.launcher.domain.model

import android.graphics.Bitmap
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.CarRepair
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Equalizer
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SmartDisplay
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Usb
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.dp

enum class ActionType {
    RADIO,
    NAVIGATION,
    MUSIC,
    PHONE,
    INTERNET,
    FILES,
    APPLICATIONS,
    SETTINGS
}

data class PackIcon(
    val id: String,
    val label: String,
    val icon: ImageVector
)

object AutomotiveIconPack {
    private fun vectorFromPath(name: String, pathData: String): ImageVector {
        return ImageVector.Builder(
            name = name,
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).addPath(
            pathData = PathParser().parsePathString(pathData).toNodes(),
            fill = SolidColor(Color.White)
        ).build()
    }

    // Custom automotive vectors
    val CarPlayAutoIcon: ImageVector by lazy {
        vectorFromPath(
            name = "CarPlayAuto",
            pathData = "M4 4h16c1.1 0 2 .9 2 2v10c0 1.1-.9 2-2 2H4c-1.1 0-2-.9-2-2V6c0-1.1.9-2 2-2zm0 2v10h16V6H4zm3 14h10v2H7v-2zm5-11l3.5 3.5h-2.2V15h-2.6v-3.5H8.5L12 9z"
        )
    }

    val AppleCarPlayIcon: ImageVector by lazy {
        vectorFromPath(
            name = "AppleCarPlay",
            pathData = "M3 6c0-1.1.9-2 2-2h14c1.1 0 2 .9 2 2v9c0 1.1-.9 2-2 2H5c-1.1 0-2-.9-2-2V6zm2 .5v8h10v-8H5zm12.5 4a1.2 1.2 0 1 1 0-2.4 1.2 1.2 0 0 1 0 2.4zM8 19h8v2H8v-2z"
        )
    }

    val AndroidAutoIcon: ImageVector by lazy {
        vectorFromPath(
            name = "AndroidAuto",
            pathData = "M12 2L4 18l4-2 4 4 4-4 4 2L12 2zm0 5l4.5 9-4.5-3.5L7.5 16 12 7z"
        )
    }

    val SpotifyIcon: ImageVector by lazy {
        vectorFromPath(
            name = "Spotify",
            pathData = "M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm4.58 14.42c-.18.3-.54.4-.84.22-2.3-1.4-5.2-1.72-8.62-.94-.34.08-.68-.14-.76-.48-.08-.34.14-.68.48-.76 3.76-.86 6.98-.5 9.52 1.06.3.18.4.54.22.84zm1.22-2.72c-.22.36-.7.48-1.06.26-2.64-1.62-6.66-2.1-9.78-1.14-.4.12-.84-.1-.96-.5-.12-.4.1-.84.5-.96 3.56-1.08 8.02-.56 11.04 1.28.36.22.48.7.26 1.06zm.1-2.84c-3.16-1.88-8.38-2.06-11.4-1.14-.48.14-1-.12-1.14-.6-.14-.48.12-1 .6-1.14 3.48-1.06 9.24-.84 12.88 1.32.44.26.58.84.32 1.28-.26.44-.84.58-1.28.28z"
        )
    }

    val WazeIcon: ImageVector by lazy {
        vectorFromPath(
            name = "Waze",
            pathData = "M12 2C6.48 2 2 6.48 2 12c0 2.21.72 4.25 1.94 5.91L3.06 21.2a1 1 0 0 0 1.26 1.26l3.29-.88A9.95 9.95 0 0 0 12 22c5.52 0 10-4.48 10-10S17.52 2 12 2zm-3 8.5c.83 0 1.5.67 1.5 1.5s-.67 1.5-1.5 1.5-1.5-.67-1.5-1.5.67-1.5 1.5-1.5zm6 0c.83 0 1.5.67 1.5 1.5s-.67 1.5-1.5 1.5-1.5-.67-1.5-1.5.67-1.5 1.5-1.5zm-5.7 5.5c.67.8 1.66 1.3 2.7 1.3s2.03-.5 2.7-1.3c.27-.33.22-.81-.11-1.08-.33-.27-.81-.22-1.08.11-.38.45-.94.77-1.51.77s-1.13-.32-1.51-.77c-.27-.33-.75-.38-1.08-.11-.33.27-.38.75-.11 1.08z"
        )
    }

    val icons: List<PackIcon> = listOf(
        // High-demand smartphone integration icons (CarPlay / Auto / TLink)
        PackIcon("carplay_auto", "CarPlay / Auto", CarPlayAutoIcon),
        PackIcon("apple_carplay", "Apple CarPlay", AppleCarPlayIcon),
        PackIcon("android_auto", "Android Auto", AndroidAutoIcon),

        // Navigation & Maps
        PackIcon("nav", "Navigasyon", Icons.Filled.Navigation),
        PackIcon("map", "Harita", Icons.Filled.Map),
        PackIcon("waze", "Waze / Radar", WazeIcon),

        // Audio & Entertainment
        PackIcon("music", "Müzik", Icons.Filled.MusicNote),
        PackIcon("spotify", "Spotify", SpotifyIcon),
        PackIcon("radio", "Radyo", Icons.Filled.Radio),
        PackIcon("headphones", "Kulaklık", Icons.Filled.Headphones),
        PackIcon("equalizer", "Ekolayzer / DSP", Icons.Filled.Equalizer),
        PackIcon("tune", "Ses Ayarları", Icons.Filled.Tune),
        PackIcon("usb", "USB Bellek", Icons.Filled.Usb),

        // Communication & Network
        PackIcon("phone", "Telefon", Icons.Filled.Phone),
        PackIcon("bluetooth", "Bluetooth", Icons.Filled.Bluetooth),
        PackIcon("globe", "İnternet", Icons.Filled.Language),

        // Vehicle & Media
        PackIcon("car", "Araç Bilgisi", Icons.Filled.DirectionsCar),
        PackIcon("speed", "Kadran / Hız", Icons.Filled.Speed),
        PackIcon("climate", "Klima / AC", Icons.Filled.AcUnit),
        PackIcon("obd", "Motor / Servis", Icons.Filled.CarRepair),
        PackIcon("battery", "Akü / Şarj", Icons.Filled.BatteryChargingFull),
        PackIcon("camera", "Geri Görüş / DVR", Icons.Filled.Videocam),
        PackIcon("video", "Video / Klip", Icons.Filled.PlayCircle),
        PackIcon("youtube", "YouTube", Icons.Filled.SmartDisplay),

        // Utilities
        PackIcon("folder", "Dosyalar", Icons.Filled.Folder),
        PackIcon("mic", "Asistan / Ses", Icons.Filled.Mic),
        PackIcon("apps", "Uygulamalar", Icons.Filled.Apps),
        PackIcon("settings", "Ayarlar", Icons.Filled.Settings),
        PackIcon("star", "Favori", Icons.Filled.Star)
    )

    fun getIconById(id: String?): ImageVector? {
        if (id.isNullOrBlank()) return null
        return icons.firstOrNull { it.id == id }?.icon
    }
}

data class CockpitMenuItem(
    val slotId: String,
    val type: ActionType,
    val title: String,
    val icon: ImageVector,
    val customPackageName: String? = null,
    val customActivityName: String? = null,
    val customLabel: String? = null,
    val customIcon: Bitmap? = null,
    val customIconPackId: String? = null,
    val useOriginalAppIcon: Boolean = false
) {
    val displayTitle: String
        get() = customLabel?.uppercase() ?: title

    fun getDisplayTitle(lang: AppLanguage): String {
        return customLabel?.uppercase() ?: AppStrings.slotTitle(slotId, lang)
    }

    val isCustomized: Boolean
        get() = !customPackageName.isNullOrBlank()

    val resolvedVectorIcon: ImageVector
        get() = AutomotiveIconPack.getIconById(customIconPackId) ?: icon

    companion object {
        const val SLOT_RADIO = "slot_radio"
        const val SLOT_NAV = "slot_nav"
        const val SLOT_MUSIC = "slot_music"
        const val SLOT_PHONE = "slot_phone"
        const val SLOT_INTERNET = "slot_internet"
        const val SLOT_FILES = "slot_files"

        fun defaultLeftMenuItems(): List<CockpitMenuItem> = listOf(
            CockpitMenuItem(
                slotId = SLOT_RADIO,
                type = ActionType.RADIO,
                title = "RADIO",
                icon = Icons.Filled.Radio
            ),
            CockpitMenuItem(
                slotId = SLOT_NAV,
                type = ActionType.NAVIGATION,
                title = "NAVIGATION",
                icon = Icons.Filled.Navigation
            ),
            CockpitMenuItem(
                slotId = SLOT_MUSIC,
                type = ActionType.MUSIC,
                title = "MUSIC",
                icon = Icons.Filled.MusicNote
            )
        )

        fun defaultRightMenuItems(): List<CockpitMenuItem> = listOf(
            CockpitMenuItem(
                slotId = SLOT_PHONE,
                type = ActionType.PHONE,
                title = "PHONE",
                icon = Icons.Filled.Phone
            ),
            CockpitMenuItem(
                slotId = SLOT_INTERNET,
                type = ActionType.INTERNET,
                title = "INTERNET",
                icon = Icons.Filled.Language
            ),
            CockpitMenuItem(
                slotId = SLOT_FILES,
                type = ActionType.FILES,
                title = "FILES",
                icon = Icons.Filled.Folder
            )
        )
    }
}
