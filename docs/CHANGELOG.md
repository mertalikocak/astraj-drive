# Changelog

### [2026-12-16] - Max Day Brightness When Switching to Always Day Mode

**Summary:** Updated `MainViewModel.toggleAlwaysDayMode` so switching into Always Day mode (`0x0102`, `arg1 = 1, arg2 = 1`) also waits `150ms` and raises Topway Day backlight brightness (`0x0204`, `isNightMode = false`) to `MAX_LEVEL` (`10`) without altering Night brightness.
**Modified files:**
- `app/src/main/java/com/astraj/launcher/ui/main/MainViewModel.kt`
**Tests:**
- `gradlew.bat --no-daemon --console=plain testDebugUnitTest assembleDebug assembleRelease`: PASSED (`TopwayParserTest`: 3/3, `VersionComparatorTest`: 4/4).

### [2026-12-15] - Release v1.1.0: Icon-Only Display Mode Toggle & Debug-Only Diagnostics

**Summary:** Restricted the `LightDiagnosticActivity` manifest declaration and Settings entry card to `debug` builds only (`BuildConfig.DEBUG` + `app/src/debug/AndroidManifest.xml`), combined with the `40.dp` icon-only `ScreenModeToggleButton`, driver-side top-left placement, and auto-reset-to-Auto on boot/wake for `v1.1.0`.
**Modified files:**
- `app/build.gradle.kts` (`versionCode = 9`, `versionName = "1.1.0"`)
- `app/src/main/java/com/astraj/launcher/ui/components/ThemeSettingsSheet.kt`
- `app/src/main/AndroidManifest.xml`
- `app/src/debug/AndroidManifest.xml` (new)
- `app/src/main/java/com/astraj/launcher/ui/components/ScreenModeToggleButton.kt`
**Tests:**
- `gradlew.bat --no-daemon --console=plain testDebugUnitTest assembleDebug assembleRelease`: PASSED (`TopwayParserTest`: 3/3, `VersionComparatorTest`: 4/4).

### [2026-12-15] - Icon-Only Circular Screen Mode Toggle Button

**Summary:** Simplified `ScreenModeToggleButton` into a compact `40.dp` circular icon-only toggle (`CircleShape`), keeping only the Auto (`BrightnessAuto`) and Always Day (`WbSunny`) icons without the text label while preserving high-contrast state styling and `contentDescription`.
**Modified files:**
- `app/src/main/java/com/astraj/launcher/ui/components/ScreenModeToggleButton.kt`
**Tests:**
- `gradlew.bat --no-daemon --console=plain testDebugUnitTest assembleDebug assembleRelease`: PASSED (`TopwayParserTest`: 3/3, `VersionComparatorTest`: 4/4).

### [2026-12-12] - Driver-Side Top-Left Display Mode Button & Auto-Reset on Boot/Wake

**Summary:** Moved `ScreenModeToggleButton` to the top-left (driver-side) corner on both Sport and Classic themes for easier reach, and added automatic silent resets back to `ScreenDisplayMode.AUTO` on launcher startup, boot completed, and `ACTION_SCREEN_ON` wakeups.
**Modified files:**
- `app/src/main/java/com/astraj/launcher/ui/main/MainScreen.kt`
- `app/src/main/java/com/astraj/launcher/ui/components/ScreenModeToggleButton.kt`
- `app/src/main/java/com/astraj/launcher/ui/main/MainViewModel.kt`
- `app/src/main/java/com/astraj/launcher/MainActivity.kt`
- `app/src/main/java/com/astraj/launcher/service/BootReceiver.kt`
**Tests:**
- `gradlew.bat --no-daemon --console=plain testDebugUnitTest assembleDebug assembleRelease`: PASSED (`TopwayParserTest`: 3/3, `VersionComparatorTest`: 4/4).

### [2026-12-12] - Fix Topway 0x0102 Display Mode Command (`write(0x0102, 1, mode)`)

**Summary:** Confirmed via `MOD PROBE` head-unit logcat that `TWUtil.write(0x0102, 1, 0)` sets Auto Mode (`IlluminDet 1`), `TWUtil.write(0x0102, 1, 1)` sets Always Day Mode (`Illumin_IO 1`, `IlluminDet 0`, day brightness `0x0a`), and `TWUtil.write(0x0102, 1, 2)` sets Always Night Mode. Updated `TopwayBrightnessController.setScreenDisplayMode` to send `arg1 = 1` instead of seekbar brightness, and removed the temporary `MOD PROBE` diagnostic button/method.
**Modified files:**
- `app/src/main/java/com/astraj/launcher/service/TopwayBrightnessController.kt`
- `app/src/main/java/com/astraj/launcher/diagnostic/LightDiagnosticRecorder.kt`
- `app/src/main/java/com/astraj/launcher/diagnostic/LightDiagnosticActivity.kt`
**Tests:**
- `gradlew.bat --no-daemon --console=plain testDebugUnitTest assembleDebug assembleRelease`: PASSED (`TopwayParserTest`: 3/3, `VersionComparatorTest`: 4/4).

### [2026-12-12] - MOD PROBE Diagnostic for Topway Display Mode (v1.0.5)

**Summary:** Added `TopwayBrightnessController.probeScreenDisplayModeDay(...)` and a `MOD PROBE (GÜNDÜZ BUL)` button in `LightDiagnosticActivity` to sequentially test 8 candidate `TWUtil.write` parameter formats for switching Topway into Always Day (`0x0102` / `0x0204`) and capture the MCU response in logs.
**Modified files:**
- `app/build.gradle.kts` (`versionCode = 6`, `versionName = "1.0.5"`)
- `app/src/main/java/com/astraj/launcher/service/TopwayBrightnessController.kt`
- `app/src/main/java/com/astraj/launcher/diagnostic/LightDiagnosticRecorder.kt`
- `app/src/main/java/com/astraj/launcher/diagnostic/LightDiagnosticActivity.kt`
**Tests:**
- `gradlew.bat --no-daemon --console=plain testDebugUnitTest assembleDebug`: PASSED (`TopwayParserTest`: 3/3, `VersionComparatorTest`: 4/4).

### [2026-12-12] - 1-Tap Screen Display Mode Toggle (Auto / Always Day via TWUtil 0x0102)

**Summary:** Implemented 1-tap switching between Topway `AUTO` (`0`) and `ALWAYS_DAY` (`1`) display modes using the verified `TWUtil` `0x0102` MCU command (`what = 0x0102, arg1 = brightness, arg2 = mode`). Placed a top-right corner toggle pill (`ScreenModeToggleButton`) on both Sport and Classic home screens and added `OTO` / `GÜNDÜZ` / `GECE` verification buttons to `LightDiagnosticActivity`.
**Modified files:**
- `app/src/main/java/com/astraj/launcher/service/TopwayBrightnessController.kt`
- `app/src/main/java/com/astraj/launcher/domain/model/AppStrings.kt`
- `app/src/main/java/com/astraj/launcher/ui/main/MainViewModel.kt`
- `app/src/main/java/com/astraj/launcher/ui/components/ScreenModeToggleButton.kt` (new)
- `app/src/main/java/com/astraj/launcher/ui/main/MainScreen.kt`
- `app/src/main/java/com/astraj/launcher/diagnostic/LightDiagnosticRecorder.kt`
- `app/src/main/java/com/astraj/launcher/diagnostic/LightDiagnosticActivity.kt`
**Technical details:**
- Refactored shared `android.tw.john.TWUtil` reflection invocation (`open`/`start`/`write`/`stop`/`close`) into `writeTwUtil(...)`.
- `setScreenDisplayMode` reads `brightseekbar_progress1` (default `10`) for `AUTO`/`ALWAYS_DAY` and `brightseekbar_progress2` (default `1`) for `ALWAYS_NIGHT`.
**Tests:**
- `gradlew.bat --no-daemon --console=plain testDebugUnitTest`: PASSED (`TopwayParserTest`: 3/3, `VersionComparatorTest`: 4/4).
- `gradlew.bat --no-daemon --console=plain assembleDebug assembleRelease`: PASSED.

### [2026-12-11] - Home Button Always Returns to Home Screen

**Summary:** Overrode `MainActivity.onNewIntent` and added `MainViewModel.returnToHome()` so pressing the system Home button closes any open overlay (Settings, App Drawer, Shortcut Editor, Center Display Selector) and returns to the launcher home screen. Also added `isCenterSelectorVisible` handling to hardware Back.
**Modified files:**
- `app/src/main/java/com/astraj/launcher/ui/main/MainViewModel.kt`
- `app/src/main/java/com/astraj/launcher/MainActivity.kt`
**Tests:**
- `gradlew.bat testDebugUnitTest`: PASSED (`TopwayParserTest`: 3/3, `VersionComparatorTest`: 4/4).
- `gradlew.bat assembleDebug`: PASSED.

### [2026-12-10] - Diagnostic Phase 1: Day/Night Capture, TWUtil Dump & 0..10 Scale

**Summary:** Updated `TopwayBrightnessController` to use the confirmed `0..10` Topway brightness scale (`arg1 = 0` day / `1` night) and added `dumpTwUtilApi()`. Upgraded `LightDiagnosticRecorder` and `LightDiagnosticActivity` with Settings diffing (`SYS DIFF`/`GLOBAL DIFF`), `Settings.Secure` observer, expanded logcat match keywords, and a `ARAÇ AYARLARI AÇ` shortcut to capture Day/Night/Auto mode toggles.
**Modified files:**
- `app/src/main/java/com/astraj/launcher/service/TopwayBrightnessController.kt`
- `app/src/main/java/com/astraj/launcher/diagnostic/LightDiagnosticRecorder.kt`
- `app/src/main/java/com/astraj/launcher/diagnostic/LightDiagnosticActivity.kt`
**Tests:**
- `gradlew.bat testDebugUnitTest`: PASSED (`TopwayParserTest`: 3/3, `VersionComparatorTest`: 4/4).
- `gradlew.bat assembleDebug assembleRelease`: PASSED.

### [2026-12-08] - Topway Hardware Brightness Control (TWUtil 0x0204)

**Summary:** Implemented `TopwayBrightnessController` using `android.tw.john.TWUtil` (`what = 0x0204, arg1 = 1, arg2 = 0..7`) discovered from head unit diagnostic logs, and wired it into `LightDiagnosticRecorder` and `LightDiagnosticActivity`.
**Modified files:**
- `app/src/main/java/com/astraj/launcher/service/TopwayBrightnessController.kt` (new)
- `app/src/main/java/com/astraj/launcher/diagnostic/LightDiagnosticRecorder.kt`
- `app/src/main/java/com/astraj/launcher/diagnostic/LightDiagnosticActivity.kt`
**Tests:**
- `gradlew.bat testDebugUnitTest`: PASSED (`TopwayParserTest`: 3/3, `VersionComparatorTest`: 4/4).
- `gradlew.bat assembleDebug assembleRelease`: PASSED.

### [2026-12-08] - Diagnostic Log Share / Drive Export

**Summary:** Added a `PAYLAŞ / DRIVE` share button to `LightDiagnosticActivity` so recorded headlight/brightness logs can be shared directly to Google Drive or other apps via `FileProvider`.
**Modified files:**
- `app/src/main/res/xml/file_paths.xml`
- `app/src/main/java/com/astraj/launcher/diagnostic/LightDiagnosticRecorder.kt`
- `app/src/main/java/com/astraj/launcher/diagnostic/LightDiagnosticActivity.kt`
**Tests:**
- `gradlew.bat testDebugUnitTest`: PASSED (`TopwayParserTest`: 3/3, `VersionComparatorTest`: 4/4).
- `gradlew.bat assembleDebug assembleRelease`: PASSED.

### [2026-12-07] - Debug Build Indicator & Persistent CI Debug Signing

**Summary:** Added visible `DEBUG` badges and channel hints in Settings (`ThemeSettingsSheet`) and configured CI debug builds to use the persistent release keystore when available so debug builds can self-update cleanly across releases.
**Modified files:**
- `app/build.gradle.kts`
- `app/src/main/java/com/astraj/launcher/domain/model/AppStrings.kt`
- `app/src/main/java/com/astraj/launcher/ui/main/MainViewModel.kt`
- `app/src/main/java/com/astraj/launcher/ui/main/MainScreen.kt`
- `app/src/main/java/com/astraj/launcher/ui/components/ThemeSettingsSheet.kt`
**Tests:**
- `gradlew.bat testDebugUnitTest`: PASSED (`TopwayParserTest`: 3/3, `VersionComparatorTest`: 4/4).
- `gradlew.bat assembleDebug assembleRelease`: PASSED.

### [2026-12-07] - Publish Debug APK Alongside Release APK

**Summary:** Updated GitHub Actions release workflow to also build and attach `AstraJDrive-<tag>-debug.apk` alongside the release APK, and updated the in-app updater to select the matching variant (`BuildConfig.DEBUG`) from release assets.
**Modified files:**
- `.github/workflows/release.yml`
- `app/src/main/java/com/astraj/launcher/update/VersionComparator.kt`
- `app/src/main/java/com/astraj/launcher/update/AppUpdateManager.kt`
- `app/src/main/java/com/astraj/launcher/ui/main/MainViewModel.kt`
- `app/src/test/java/com/astraj/launcher/update/VersionComparatorTest.kt`
**Technical details:**
- Added `selectApkAsset(candidates, preferDebug)` so release builds ignore `-debug.apk` assets (which sort alphabetically before the release `.apk`) and debug builds prefer `-debug.apk`.
**Tests:**
- `gradlew.bat testDebugUnitTest`: PASSED (`TopwayParserTest`: 3/3 passed, `VersionComparatorTest`: 4/4 passed).
- `gradlew.bat assembleDebug assembleRelease`: PASSED.

### [2026-12-07] - GitHub Releases CI & In-App APK Updater

**Summary:** Added automated GitHub Releases APK publishing via GitHub Actions and an in-app update checker/downloader/installer in the Settings screen.
**Modified files:**
- `.gitignore`
- `app/build.gradle.kts`
- `.github/workflows/release.yml` (new)
- `app/src/main/AndroidManifest.xml`
- `app/src/main/res/xml/file_paths.xml` (new)
- `app/src/main/java/com/astraj/launcher/update/VersionComparator.kt` (new)
- `app/src/main/java/com/astraj/launcher/update/AppUpdateManager.kt` (new)
- `app/src/main/java/com/astraj/launcher/domain/model/AppStrings.kt`
- `app/src/main/java/com/astraj/launcher/ui/main/MainViewModel.kt`
- `app/src/main/java/com/astraj/launcher/ui/main/MainScreen.kt`
- `app/src/main/java/com/astraj/launcher/ui/components/ThemeSettingsSheet.kt`
- `app/src/test/java/com/astraj/launcher/update/VersionComparatorTest.kt` (new)
**Technical details:**
- Enabled `buildConfig = true` in `app/build.gradle.kts` and added `signingConfigs.release` reading env vars or `keystore.properties`, falling back to `debug` signing when unconfigured.
- Implemented `AppUpdateManager` using `HttpURLConnection` against `https://api.github.com/repos/mertalikocak/astraj-drive/releases/latest`, redirect-aware APK streaming to `cacheDir/updates/`, and `FileProvider` (`${applicationId}.fileprovider`) + unknown-sources permission check before launching `ACTION_VIEW` installer intent.
- Added `UPDATES` category card and `UpdatesSettingsView` in `ThemeSettingsSheet.kt` with bilingual (TR/EN) UI.
**Database changes:** None.
**Tests:**
- `gradlew.bat testDebugUnitTest`: PASSED (`TopwayParserTest`: 3/3 passed, `VersionComparatorTest`: 3/3 passed).
- `gradlew.bat assembleDebug assembleRelease`: PASSED (R8 minify + resource shrinking + lintVitalRelease).
**Known issues:** Requires `KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, and `KEY_PASSWORD` secrets on GitHub for consistent release signing across versions.
