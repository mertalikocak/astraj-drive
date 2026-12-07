package com.astraj.launcher.domain.model

enum class AppLanguage(val code: String, val displayName: String) {
    TURKISH("tr", "Türkçe"),
    ENGLISH("en", "English")
}

enum class LauncherFontFamily(val label: String) {
    MODERN_SANS("Modern Sans"),
    DIGITAL_TECH("Dijital Tech"),
    CLASSIC_SERIF("Klasik OEM")
}

enum class CenterDisplayMode(
    val labelTr: String,
    val descTr: String,
    val labelEn: String,
    val descEn: String
) {
    APP_LOGO(
        "Uygulama Logosu", "Astra J Drive logosu ve kırmızı ambiyans halkası",
        "App Logo", "Astra J Drive logo with red ambient halo"
    ),
    OPEL_LOGO(
        "Opel Logosu", "Klasik krom Opel logosu ve kırmızı ambiyans halkası",
        "Opel Logo", "Classic chrome Opel logo with red ambient halo"
    ),
    DIGITAL_SPEEDOMETER(
        "Dijital Hız Göstergesi", "Dijital km/s hız göstergesi",
        "Digital Speedometer", "Digital km/h speedometer readout"
    ),
    ANALOG_SPEEDOMETER(
        "Analog Hız Göstergesi", "Astra J kadran tasarımlı analog hız göstergesi",
        "Analog Speedometer", "Astra J gauge styled analog speedometer"
    ),
    ANALOG_CLOCK(
        "Analog Saat", "Kokpit tasarımlı şık analog saat",
        "Analog Clock", "Cockpit-inspired luxury analog clock"
    );

    val label: String get() = labelTr
    val description: String get() = descTr

    fun getLabel(lang: AppLanguage): String = if (lang == AppLanguage.TURKISH) labelTr else labelEn
    fun getDescription(lang: AppLanguage): String = if (lang == AppLanguage.TURKISH) descTr else descEn
}

enum class CenterWaitWidget(
    val id: String,
    val labelTr: String,
    val labelEn: String
) {
    LOGO("logo", "Uygulama Logosu", "App Logo"),
    OPEL_LOGO("opel_logo", "Opel Logosu", "Opel Logo"),
    ANALOG_CLOCK("analog_clock", "Analog Saat", "Analog Clock"),
    NONE("none", "Yok", "None");

    fun getLabel(lang: AppLanguage): String = if (lang == AppLanguage.TURKISH) labelTr else labelEn

    companion object {
        fun fromId(id: String?): CenterWaitWidget = entries.firstOrNull { it.id == id } ?: LOGO
    }
}

enum class MusicAnimIntensity(
    val id: String,
    val scaleFactor: Float,
    val labelTr: String,
    val labelEn: String
) {
    LOW("dusuk", 0.6f, "Düşük", "Low"),
    MEDIUM("orta", 1.0f, "Orta", "Medium"),
    HIGH("yuksek", 1.5f, "Yüksek", "High");

    fun getLabel(lang: AppLanguage): String = if (lang == AppLanguage.TURKISH) labelTr else labelEn

    companion object {
        fun fromId(id: String?): MusicAnimIntensity = entries.firstOrNull { it.id == id } ?: HIGH
    }
}

enum class LauncherTheme(
    val id: String,
    val labelTr: String,
    val labelEn: String
) {
    CLASSIC("classic", "Klasik", "Classic"),
    SPORT("sport", "Sport", "Sport");

    fun getLabel(lang: AppLanguage): String = if (lang == AppLanguage.TURKISH) labelTr else labelEn

    companion object {
        fun fromId(id: String?): LauncherTheme = entries.firstOrNull { it.id == id } ?: SPORT
    }
}

data class LauncherSettings(
    val appLanguage: AppLanguage = AppLanguage.TURKISH,
    val fontFamily: LauncherFontFamily = LauncherFontFamily.MODERN_SANS,
    val centerLogoSize: Float = 190f,          // 140dp to 240dp
    val menuIconSize: Float = 24f,             // 18dp to 32dp
    val menuTextSizeSp: Float = 14f,           // 11sp to 22sp (Yazı boyutu)
    val menuItemHeightDp: Float = 50f,         // 40dp to 75dp (Dikey genişleme / satır boyu)
    val bottomBarHeightDp: Float = 76f,        // 60dp to 110dp (Alt bar ve medya paneli boyutu)
    val redAmbientGlowIntensity: Float = 0.7f, // 0.0f to 2.5f (Kırmızı kokpit parlaması yoğunluğu)
    val uiScalePercent: Int = 100,             // 80% to 120%
    val topOffsetDp: Float = 0f,               // 0dp to 60dp (Üst Boşluk)
    val bottomOffsetDp: Float = 0f,            // 0dp to 80dp (Alt Boşluk)
    val leftOffsetDp: Float = 0f,              // 0dp to 60dp (Sol Boşluk)
    val rightOffsetDp: Float = 0f,             // 0dp to 60dp (Sağ Boşluk)
    // Zaman Ayarlı Kırmızı Ambiyans
    val redAmbientScheduleEnabled: Boolean = false,
    val redAmbientDayStartHour: Int = 8,       // 0..23 (örn. 8 -> 08:00)
    val redAmbientDayEndHour: Int = 18,        // 0..23 (örn. 18 -> 18:00)
    val redAmbientDayIntensity: Float = 2.0f,  // %200
    val redAmbientNightIntensity: Float = 1.0f,// %100
    // Ortadaki Gösterge Modu
    val centerDisplayMode: CenterDisplayMode = CenterDisplayMode.APP_LOGO,
    // GPS Bekleme Ekranı Seçeneği
    val centerWaitWidget: CenterWaitWidget = CenterWaitWidget.LOGO,
    // Müzik Animasyonu
    val centerMusicAnim: Boolean = false,
    val centerMusicAnimIntensity: MusicAnimIntensity = MusicAnimIntensity.HIGH,
    // Aktif Ana Ekran Teması
    val launcherTheme: LauncherTheme = LauncherTheme.SPORT,
    // Sport Teması Boyut Ayarları
    val sportCarScalePercent: Int = 84,
    val sportClockSizeSp: Float = 66f,
    val sportMusicCardWidthDp: Float = 276f,
    val sportDockHeightDp: Float = 135f,
    val sportDockIconSizeDp: Float = 34f
)
