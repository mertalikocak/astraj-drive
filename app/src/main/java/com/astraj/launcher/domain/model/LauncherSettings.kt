package com.astraj.launcher.domain.model

enum class LauncherFontFamily(val label: String) {
    MODERN_SANS("Modern Sans"),
    DIGITAL_TECH("Dijital Tech"),
    CLASSIC_SERIF("Klasik OEM")
}

data class LauncherSettings(
    val fontFamily: LauncherFontFamily = LauncherFontFamily.MODERN_SANS,
    val centerLogoSize: Float = 190f,          // 140dp to 240dp
    val menuIconSize: Float = 24f,             // 18dp to 32dp
    val menuTextSizeSp: Float = 14f,           // 11sp to 22sp (Yazı boyutu)
    val menuItemHeightDp: Float = 50f,         // 40dp to 75dp (Dikey genişleme / satır boyu)
    val bottomBarHeightDp: Float = 76f,        // 60dp to 110dp (Alt bar ve medya paneli boyutu)
    val redAmbientGlowIntensity: Float = 0.7f, // 0.0f to 1.0f (Kırmızı kokpit parlaması yoğunluğu)
    val uiScalePercent: Int = 100,             // 80% to 120%
    val topOffsetDp: Float = 0f,               // 0dp to 60dp (Üst Boşluk)
    val bottomOffsetDp: Float = 0f,            // 0dp to 80dp (Alt Boşluk)
    val leftOffsetDp: Float = 0f,              // 0dp to 60dp (Sol Boşluk)
    val rightOffsetDp: Float = 0f              // 0dp to 60dp (Sağ Boşluk)
)
