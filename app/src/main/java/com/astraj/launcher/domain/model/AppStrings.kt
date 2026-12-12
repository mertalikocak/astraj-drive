package com.astraj.launcher.domain.model

object AppStrings {
    fun radio(lang: AppLanguage): String = if (lang == AppLanguage.TURKISH) "RADYO" else "RADIO"
    fun navigation(lang: AppLanguage): String = if (lang == AppLanguage.TURKISH) "NAVİGASYON" else "NAVIGATION"
    fun music(lang: AppLanguage): String = if (lang == AppLanguage.TURKISH) "MÜZİK" else "MUSIC"
    fun phone(lang: AppLanguage): String = if (lang == AppLanguage.TURKISH) "TELEFON" else "PHONE"
    fun internet(lang: AppLanguage): String = if (lang == AppLanguage.TURKISH) "İNTERNET" else "INTERNET"
    fun files(lang: AppLanguage): String = if (lang == AppLanguage.TURKISH) "DOSYALAR" else "FILES"

    // Default title resolver for default slots
    fun slotTitle(slotId: String, lang: AppLanguage): String = when (slotId) {
        CockpitMenuItem.SLOT_RADIO -> radio(lang)
        CockpitMenuItem.SLOT_NAV -> navigation(lang)
        CockpitMenuItem.SLOT_MUSIC -> music(lang)
        CockpitMenuItem.SLOT_PHONE -> phone(lang)
        CockpitMenuItem.SLOT_INTERNET -> internet(lang)
        CockpitMenuItem.SLOT_FILES -> files(lang)
        else -> slotId
    }

    // Bottom Bar
    fun defaultMediaTitle(lang: AppLanguage): String = if (lang == AppLanguage.TURKISH) "ASTRA MEDYA" else "ASTRA MEDIA"
    fun mediaPlaying(lang: AppLanguage): String = if (lang == AppLanguage.TURKISH) "ÇALIYOR • BLUETOOTH / MEDYA" else "PLAYING • BLUETOOTH / MEDIA"
    fun mediaPlayerIdle(lang: AppLanguage): String = if (lang == AppLanguage.TURKISH) "MEDYA OYNATICI" else "MEDIA PLAYER"

    // Speedometer
    fun speed(lang: AppLanguage): String = if (lang == AppLanguage.TURKISH) "HIZ" else "SPEED"
    fun speedUnit(lang: AppLanguage): String = "KM/H"
    fun permissionRequired(lang: AppLanguage): String = if (lang == AppLanguage.TURKISH) "Konum izni gerekli, dokun" else "Location permission required, tap"
    fun locationOff(lang: AppLanguage): String = if (lang == AppLanguage.TURKISH) "Konum kapalı, dokun" else "Location is off, tap"
    fun searchingGps(lang: AppLanguage): String = if (lang == AppLanguage.TURKISH) "GPS aranıyor..." else "Searching GPS..."

    // Common UI
    fun back(lang: AppLanguage): String = if (lang == AppLanguage.TURKISH) "GERİ" else "BACK"
    fun settings(lang: AppLanguage): String = if (lang == AppLanguage.TURKISH) "AYARLAR" else "SETTINGS"
    fun language(lang: AppLanguage): String = if (lang == AppLanguage.TURKISH) "DİL" else "LANGUAGE"
    fun settingTheme(lang: AppLanguage): String = if (lang == AppLanguage.TURKISH) "TEMA SEÇİMİ" else "THEME"

    // Settings Categories & Cards
    fun catSizeAndFrame(lang: AppLanguage): String = if (lang == AppLanguage.TURKISH) "Boyut ve Çerçeve Ayarları" else "Size & Layout Settings"
    fun catSizeAndFrameDesc(lang: AppLanguage): String = if (lang == AppLanguage.TURKISH) "Logo, menü boyutları, çerçeve boşlukları ve zaman ayarlı kırmızı ambiyans" else "Logo, menu sizing, frame padding and scheduled red ambient"
    fun catSizeAndFrameDescSport(lang: AppLanguage): String = if (lang == AppLanguage.TURKISH) "Araç görseli, saat, müzik kartı, alt menü boyutları ve çerçeve boşlukları" else "Car visual, clock, music card, bottom dock sizing and edge offsets"

    fun catPermissions(lang: AppLanguage): String = if (lang == AppLanguage.TURKISH) "İzinler" else "Permissions"
    fun catPermissionsDesc(lang: AppLanguage): String = if (lang == AppLanguage.TURKISH) "Varsayılan tema, Konum/GPS hız, Bluetooth medya ve öne gelme izinleri" else "Default theme, Location/GPS speed, Bluetooth media and overlay permissions"

    fun catAndroidSettings(lang: AppLanguage): String = if (lang == AppLanguage.TURKISH) "Android Ayarları" else "Android Settings"
    fun catAndroidSettingsDesc(lang: AppLanguage): String = if (lang == AppLanguage.TURKISH) "Cihazın orijinal sistem ve Android ayarlarını aç" else "Open device system and Android settings"

    fun catResetDefaults(lang: AppLanguage): String = if (lang == AppLanguage.TURKISH) "Varsayılana Dön" else "Reset Defaults"
    fun catResetDefaultsDesc(lang: AppLanguage): String = if (lang == AppLanguage.TURKISH) "Tüm boyut, ölçek ve tema ayarlarını fabrika ayarlarına sıfırla" else "Reset all size, scale and theme settings to factory defaults"

    // Permissions Sub-Page
    fun permDefaultLauncherTitle(lang: AppLanguage): String = if (lang == AppLanguage.TURKISH) "VARSAYILAN TEMA (BAŞLATICI)" else "DEFAULT THEME (LAUNCHER)"
    fun permDefaultLauncherBadgeGranted(lang: AppLanguage): String = if (lang == AppLanguage.TURKISH) "[VARSAYILAN]" else "[DEFAULT]"
    fun permDefaultLauncherBadgeDenied(lang: AppLanguage): String = if (lang == AppLanguage.TURKISH) "[SEÇİLİ DEĞİL]" else "[NOT SELECTED]"
    fun permDefaultLauncherDescGranted(lang: AppLanguage): String = if (lang == AppLanguage.TURKISH) "Astra J Launcher cihazın varsayılan ana ekranı olarak ayarlı." else "Astra J Launcher is set as the system default home app."
    fun permDefaultLauncherDescDenied(lang: AppLanguage): String = if (lang == AppLanguage.TURKISH) "Cihaz açıldığında veya Home tuşuna basıldığında bu temanın gelmesi için varsayılan tema olarak seçin." else "Set as default launcher so the vehicle boots into this theme automatically."
    fun btnOpenSettings(lang: AppLanguage): String = if (lang == AppLanguage.TURKISH) "AYARI AÇ" else "OPEN SETTINGS"
    fun btnSetDefault(lang: AppLanguage): String = if (lang == AppLanguage.TURKISH) "VARSAYILAN YAP" else "SET AS DEFAULT"
    fun btnGrantPermission(lang: AppLanguage): String = if (lang == AppLanguage.TURKISH) "İZİN VER" else "GRANT"

    fun permBluetoothTitle(lang: AppLanguage): String = if (lang == AppLanguage.TURKISH) "BLUETOOTH & MEDYA BİLGİ ERİŞİMİ" else "BLUETOOTH & MEDIA ACCESS"
    fun permBadgeOn(lang: AppLanguage): String = if (lang == AppLanguage.TURKISH) "[AÇIK]" else "[ON]"
    fun permBadgeOff(lang: AppLanguage): String = if (lang == AppLanguage.TURKISH) "[KAPALI]" else "[OFF]"
    fun permBluetoothDescGranted(lang: AppLanguage): String = if (lang == AppLanguage.TURKISH) "Erişim Açık: Bluetooth şarkı ve sanatçı bilgileri alt barda gösteriliyor." else "Access Granted: Bluetooth track and artist metadata are displayed in bottom bar."
    fun permBluetoothDescDenied(lang: AppLanguage): String = if (lang == AppLanguage.TURKISH) "Bluetooth şarkı ve sanatçı adlarının alt barda görünmesi için bildirim erişimi iznini açın." else "Grant notification access to display Bluetooth track and artist names in bottom bar."

    fun permLocationTitle(lang: AppLanguage): String = if (lang == AppLanguage.TURKISH) "KONUM / GPS HIZ ERİŞİMİ" else "LOCATION / GPS SPEED ACCESS"
    fun permLocationDescGranted(lang: AppLanguage): String = if (lang == AppLanguage.TURKISH) "Konum İzni Açık: Dijital ve analog hız göstergeleri GPS üzerinden gerçek araç hızını hesaplayabilir." else "Location Granted: Digital and analog speedometers calculate real vehicle speed via GPS."
    fun permLocationDescDenied(lang: AppLanguage): String = if (lang == AppLanguage.TURKISH) "Hız göstergelerinin çalışabilmesi için hassas konum (GPS) erişim iznini açın." else "Grant precise location (GPS) permission for the speedometers to function."

    fun permOverlayTitle(lang: AppLanguage): String = if (lang == AppLanguage.TURKISH) "AÇILIŞTA OTOMATİK ÖNE GEL" else "AUTO BRING TO FRONT ON BOOT"
    fun permOverlayDesc(lang: AppLanguage): String = if (lang == AppLanguage.TURKISH) "Cihaz veya kontak açıldığında launcher'ın kilitlenmeden veya başka uygulamanın arkasında kalmadan öne gelmesi için 'Diğer uygulamaların üzerinde görüntüleme' iznini açın." else "Enable 'Display over other apps' so the launcher comes to front automatically when ignition turns on."

    // Size & Frame Sub-Page
    fun settingFontFamily(lang: AppLanguage): String = if (lang == AppLanguage.TURKISH) "Yazı Tipi" else "Font Family"
    fun settingUiScale(lang: AppLanguage): String = if (lang == AppLanguage.TURKISH) "Genel Arayüz Ölçeği" else "Overall UI Scale"
    fun settingLogoSize(lang: AppLanguage): String = if (lang == AppLanguage.TURKISH) "Orta Logo / Gösterge Boyutu" else "Center Logo / Gauge Size"
    fun settingMenuIconSize(lang: AppLanguage): String = if (lang == AppLanguage.TURKISH) "Sol / Sağ Menü İkon Boyutu" else "Side Menu Icon Size"
    fun settingMenuTextSize(lang: AppLanguage): String = if (lang == AppLanguage.TURKISH) "Menü Yazı Boyutu" else "Menu Text Size"
    fun settingMenuItemHeight(lang: AppLanguage): String = if (lang == AppLanguage.TURKISH) "Menü Satır Yüksekliği (Aralık)" else "Menu Row Height (Spacing)"
    fun settingBottomBarHeight(lang: AppLanguage): String = if (lang == AppLanguage.TURKISH) "Alt Bar Yüksekliği" else "Bottom Bar Height"
    fun settingRedAmbient(lang: AppLanguage): String = if (lang == AppLanguage.TURKISH) "Kırmızı Kokpit Ambiyansı" else "Red Cockpit Ambient Glow"

    fun settingScheduleTitle(lang: AppLanguage): String = if (lang == AppLanguage.TURKISH) "Zaman Ayarlı Kırmızı Ambiyans (Gündüz / Gece)" else "Scheduled Red Ambient (Day / Night Mode)"
    fun settingScheduleDesc(lang: AppLanguage): String = if (lang == AppLanguage.TURKISH) "Belirlenen saatlerde otomatik olarak gündüz veya gece parlaklığına geçer." else "Automatically switches between day and night brightness based on time."
    fun settingDayStartHour(lang: AppLanguage): String = if (lang == AppLanguage.TURKISH) "Gündüz Başlangıç Saati" else "Day Mode Start Hour"
    fun settingDayEndHour(lang: AppLanguage): String = if (lang == AppLanguage.TURKISH) "Gece Başlangıç Saati" else "Night Mode Start Hour"
    fun settingDayIntensity(lang: AppLanguage): String = if (lang == AppLanguage.TURKISH) "Gündüz Parlaklığı" else "Day Mode Brightness"
    fun settingNightIntensity(lang: AppLanguage): String = if (lang == AppLanguage.TURKISH) "Gece Parlaklığı" else "Night Mode Brightness"

    fun settingPaddingSection(lang: AppLanguage): String = if (lang == AppLanguage.TURKISH) "Ekran Kenar Boşlukları (Padding)" else "Screen Edge Offsets (Padding)"
    fun settingPaddingDesc(lang: AppLanguage): String = if (lang == AppLanguage.TURKISH) "Teybinizin çerçevesine tam oturması için kenarlardan boşluk verin." else "Adjust padding to fit your head unit screen frame perfectly."
    fun settingTopOffset(lang: AppLanguage): String = if (lang == AppLanguage.TURKISH) "Üst Boşluk" else "Top Offset"
    fun settingBottomOffset(lang: AppLanguage): String = if (lang == AppLanguage.TURKISH) "Alt Boşluk" else "Bottom Offset"
    fun settingLeftOffset(lang: AppLanguage): String = if (lang == AppLanguage.TURKISH) "Sol Boşluk" else "Left Offset"
    fun settingRightOffset(lang: AppLanguage): String = if (lang == AppLanguage.TURKISH) "Sağ Boşluk" else "Right Offset"

    // Sport Theme Sizing
    fun sportCarSize(lang: AppLanguage): String = if (lang == AppLanguage.TURKISH) "Araç Görseli Boyutu" else "Car Visual Size"
    fun sportClockSize(lang: AppLanguage): String = if (lang == AppLanguage.TURKISH) "Saat ve Sport Yazı Boyutu" else "Clock & Sport Label Size"
    fun sportMusicCardWidth(lang: AppLanguage): String = if (lang == AppLanguage.TURKISH) "Müzik Kartı Genişliği" else "Music Card Width"
    fun sportDockHeight(lang: AppLanguage): String = if (lang == AppLanguage.TURKISH) "Alt Menü Yüksekliği" else "Bottom Dock Height"
    fun sportDockIconSize(lang: AppLanguage): String = if (lang == AppLanguage.TURKISH) "Alt Menü İkon Boyutu" else "Bottom Dock Icon Size"

    // Center Display Selector
    fun centerSelectorTitle(lang: AppLanguage): String = if (lang == AppLanguage.TURKISH) "ORTA GÖSTERGE SEÇİMİ" else "CENTER DISPLAY SELECTION"
    fun settingCenterMode(lang: AppLanguage): String = if (lang == AppLanguage.TURKISH) "Merkez Gösterge Modu" else "Center Display Mode"
    fun settingGpsWaitWidget(lang: AppLanguage): String = if (lang == AppLanguage.TURKISH) "GPS Bekleme Ekranı" else "GPS Standby Screen"
    fun settingGpsWaitWidgetDesc(lang: AppLanguage): String = if (lang == AppLanguage.TURKISH) "Hız göstergesi GPS sinyali ararken seçili bekleme ekranını gösterir." else "Displays the selected screen while speedometer is searching for GPS."
    fun searchingGpsStandby(lang: AppLanguage, satellites: String): String {
        val base = if (lang == AppLanguage.TURKISH) "GPS aranıyor" else "Searching GPS"
        return if (satellites.isNotBlank()) "$base ($satellites)" else base
    }
    fun musicAnimTitle(lang: AppLanguage): String = if (lang == AppLanguage.TURKISH) "MÜZİK ANİMASYONU" else "MUSIC ANIMATION"
    fun musicAnim(lang: AppLanguage): String = if (lang == AppLanguage.TURKISH) "Müzik Animasyonu" else "Music Animation"
    fun musicAnimDesc(lang: AppLanguage): String = if (lang == AppLanguage.TURKISH) "Müzik çalarken merkez bileşenin etrafında radyal halka animasyonu gösterir." else "Displays a radial ring animation around the center widget when music plays."
    fun musicAnimIntensity(lang: AppLanguage): String = if (lang == AppLanguage.TURKISH) "Hareket şiddeti" else "Movement intensity"
    fun gpsInfoTitle(lang: AppLanguage): String = if (lang == AppLanguage.TURKISH) "GPS BİLGİSİ" else "GPS INFORMATION"

    // App Drawer
    fun appsTitle(lang: AppLanguage): String = if (lang == AppLanguage.TURKISH) "UYGULAMALAR" else "APPLICATIONS"
    fun searchApps(lang: AppLanguage): String = if (lang == AppLanguage.TURKISH) "Uygulama ara..." else "Search apps..."
    fun noAppsFound(lang: AppLanguage): String = if (lang == AppLanguage.TURKISH) "Uygulama bulunamadı" else "No applications found"

    // Shortcut Assign Sheet
    fun customizeShortcut(lang: AppLanguage): String = if (lang == AppLanguage.TURKISH) "BUTON ÖZELLEŞTİR" else "CUSTOMIZE SHORTCUT"
    fun selectApp(lang: AppLanguage): String = if (lang == AppLanguage.TURKISH) "Uygulama Seçin" else "Select Application"
    fun selectIcon(lang: AppLanguage): String = if (lang == AppLanguage.TURKISH) "İkon Seçin" else "Select Icon"
    fun resetToDefault(lang: AppLanguage): String = if (lang == AppLanguage.TURKISH) "VARSAYILANA DÖN" else "RESET DEFAULT"
    fun save(lang: AppLanguage): String = if (lang == AppLanguage.TURKISH) "KAYDET" else "SAVE"

    // Toasts
    fun defaultsReset(lang: AppLanguage): String = if (lang == AppLanguage.TURKISH) "Ayarlar varsayılana sıfırlandı" else "Settings reset to defaults"

    // Screen Display Mode Toggle
    fun screenModeAutoShort(lang: AppLanguage): String =
        if (lang == AppLanguage.TURKISH) "OTO" else "AUTO"
    fun screenModeDayShort(lang: AppLanguage): String =
        if (lang == AppLanguage.TURKISH) "GÜNDÜZ" else "DAY"
    fun screenModeSwitchedToDay(lang: AppLanguage): String =
        if (lang == AppLanguage.TURKISH) "Ekran modu: Hep Gündüz" else "Display mode: Always Day"
    fun screenModeSwitchedToAuto(lang: AppLanguage): String =
        if (lang == AppLanguage.TURKISH) "Ekran modu: Otomatik" else "Display mode: Auto"
    fun screenModeFailed(lang: AppLanguage): String =
        if (lang == AppLanguage.TURKISH) "Ekran modu değiştirilemedi (Topway MCU bulunamadı)"
        else "Failed to change display mode (Topway MCU unavailable)"

    // App Updates
    fun debugBadge(lang: AppLanguage): String = "DEBUG"
    fun debugBuildLabel(lang: AppLanguage): String =
        if (lang == AppLanguage.TURKISH) "DEBUG SÜRÜMÜ" else "DEBUG BUILD"
    fun catUpdates(lang: AppLanguage): String = if (lang == AppLanguage.TURKISH) "Uygulama Güncelleme" else "App Updates"
    fun catUpdatesDesc(lang: AppLanguage, currentVersion: String): String =
        if (lang == AppLanguage.TURKISH) "Mevcut sürüm: v$currentVersion • GitHub üzerinden güncelleme kontrolü"
        else "Current version: v$currentVersion • Check for updates via GitHub"
    fun catUpdatesDescDebug(lang: AppLanguage, currentVersion: String): String =
        if (lang == AppLanguage.TURKISH) "DEBUG v$currentVersion • GitHub üzerinden Debug APK güncelleme kontrolü"
        else "DEBUG v$currentVersion • Check for Debug APK updates via GitHub"
    fun updateDebugChannelHint(lang: AppLanguage): String =
        if (lang == AppLanguage.TURKISH) "Debug kanalı aktif: yalnızca '-debug.apk' güncellemeleri indirilir."
        else "Debug channel active: updates pull '-debug.apk' builds."
    fun catUpdatesAvailableBadge(lang: AppLanguage, newVersion: String): String =
        if (lang == AppLanguage.TURKISH) "Yeni sürüm mevcut: v$newVersion"
        else "New version available: v$newVersion"
    fun updateCurrentVersion(lang: AppLanguage): String =
        if (lang == AppLanguage.TURKISH) "MEVCUT SÜRÜM" else "CURRENT VERSION"
    fun updateLatestVersion(lang: AppLanguage): String =
        if (lang == AppLanguage.TURKISH) "YENİ SÜRÜM" else "NEW VERSION"
    fun updateReleaseNotes(lang: AppLanguage): String =
        if (lang == AppLanguage.TURKISH) "SÜRÜM NOTLARI" else "RELEASE NOTES"
    fun updateNoReleaseNotes(lang: AppLanguage): String =
        if (lang == AppLanguage.TURKISH) "Bu sürüm için not eklenmemiş." else "No release notes provided for this version."
    fun btnCheckUpdates(lang: AppLanguage): String =
        if (lang == AppLanguage.TURKISH) "KONTROL ET" else "CHECK UPDATES"
    fun btnDownloadAndInstall(lang: AppLanguage): String =
        if (lang == AppLanguage.TURKISH) "İNDİR VE YÜKLE" else "DOWNLOAD & INSTALL"
    fun btnInstallNow(lang: AppLanguage): String =
        if (lang == AppLanguage.TURKISH) "YÜKLE" else "INSTALL"
    fun btnCancelDownload(lang: AppLanguage): String =
        if (lang == AppLanguage.TURKISH) "İPTAL" else "CANCEL"
    fun btnRetry(lang: AppLanguage): String =
        if (lang == AppLanguage.TURKISH) "TEKRAR DENE" else "RETRY"
    fun updateIdleHint(lang: AppLanguage): String =
        if (lang == AppLanguage.TURKISH) "GitHub Releases üzerinden en güncel APK sürümünü kontrol etmek için 'Kontrol Et' butonuna dokunun."
        else "Tap 'Check Updates' to check GitHub Releases for the latest APK."
    fun updateChecking(lang: AppLanguage): String =
        if (lang == AppLanguage.TURKISH) "GitHub üzerinden yeni sürüm kontrol ediliyor..." else "Checking GitHub for new releases..."
    fun updateUpToDate(lang: AppLanguage, version: String): String =
        if (lang == AppLanguage.TURKISH) "Uygulama güncel (v$version). Daha yeni bir sürüm yayınlanmamış."
        else "App is up to date (v$version). No newer release found."
    fun updateAvailableTitle(lang: AppLanguage): String =
        if (lang == AppLanguage.TURKISH) "YENİ GÜNCELLEME HAZIR" else "NEW UPDATE AVAILABLE"
    fun updateDownloading(lang: AppLanguage): String =
        if (lang == AppLanguage.TURKISH) "APK İNDİRİLİYOR..." else "DOWNLOADING APK..."
    fun updateReadyToInstallTitle(lang: AppLanguage): String =
        if (lang == AppLanguage.TURKISH) "KURULUMA HAZIR" else "READY TO INSTALL"
    fun updateReadyToInstallDesc(lang: AppLanguage): String =
        if (lang == AppLanguage.TURKISH) "APK indirildi. Kurulumu başlatmak için 'Yükle' butonuna dokunun."
        else "APK downloaded. Tap 'Install' to launch the Android installer."
    fun updateUnknownSourcesHint(lang: AppLanguage): String =
        if (lang == AppLanguage.TURKISH) "Bilinmeyen kaynaklardan uygulama yükleme iznini açıp tekrar 'Yükle' butonuna dokunun."
        else "Please allow 'Install unknown apps' permission, then tap 'Install' again."
    fun updateErrorTitle(lang: AppLanguage): String =
        if (lang == AppLanguage.TURKISH) "GÜNCELLEME HATASI" else "UPDATE ERROR"
    fun updateErrorMessage(lang: AppLanguage, error: com.astraj.launcher.update.UpdateError): String = when (error) {
        com.astraj.launcher.update.UpdateError.NO_INTERNET ->
            if (lang == AppLanguage.TURKISH) "İnternet bağlantısı yok veya GitHub sunucusuna ulaşılamadı." else "No internet connection or unable to reach GitHub."
        com.astraj.launcher.update.UpdateError.NO_RELEASE_YET ->
            if (lang == AppLanguage.TURKISH) "GitHub deposunda henüz yayınlanmış bir sürüm (Release) bulunamadı." else "No published release found on GitHub yet."
        com.astraj.launcher.update.UpdateError.NO_APK_ASSET ->
            if (lang == AppLanguage.TURKISH) "Son sürümde indirilebilir bir APK dosyası bulunamadı." else "No downloadable APK asset found in the latest release."
        com.astraj.launcher.update.UpdateError.RATE_LIMITED ->
            if (lang == AppLanguage.TURKISH) "GitHub API istek limiti aşıldı. Lütfen biraz sonra tekrar deneyin." else "GitHub API rate limit exceeded. Please try again later."
        com.astraj.launcher.update.UpdateError.DOWNLOAD_FAILED ->
            if (lang == AppLanguage.TURKISH) "APK dosyası indirilemedi. Bağlantınızı kontrol edip tekrar deneyin." else "Failed to download APK. Check connection and retry."
        com.astraj.launcher.update.UpdateError.INSTALL_FAILED ->
            if (lang == AppLanguage.TURKISH) "Kurulum başlatılamadı." else "Could not launch the APK installer."
        com.astraj.launcher.update.UpdateError.UNKNOWN ->
            if (lang == AppLanguage.TURKISH) "Güncelleme kontrolü sırasında beklenmeyen bir hata oluştu." else "An unexpected error occurred while checking for updates."
    }
}

