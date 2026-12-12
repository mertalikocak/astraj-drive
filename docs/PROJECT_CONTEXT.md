# Astra J Drive — Project Context

## Project Overview
Astra J Drive (`com.astraj.launcher`) is an Android automotive home launcher built for Opel Astra J Android head units (e.g., FOR-X XA-467, Topway platform). It provides Classic and Sport cockpit themes, customizable shortcuts, GPS speed display, Bluetooth/media metadata integration, and in-app self-updates via GitHub Releases.

## Technology Stack
- **Language / UI:** Kotlin 2.0.21, Jetpack Compose (BOM `2024.10.01`), Material 3
- **Build System:** Gradle (AGP `8.7.2`), Java 21, `compileSdk = 35`, `minSdk = 26`, `targetSdk = 33`
- **Networking / Updates:** `java.net.HttpURLConnection` + `org.json.JSONObject` + `androidx.core.content.FileProvider` (no third-party HTTP/JSON dependencies)
- **Testing:** JUnit 4 (`junit:junit:4.13.2`)
- **Repository / CI:** GitHub (`mertalikocak/astraj-drive`), GitHub Actions (`.github/workflows/release.yml`)

## Architecture Overview
- `domain/model/` — Settings, theme, language (`AppLanguage`), localized strings (`AppStrings`), menu slots
- `domain/repository/` & `platform/` — Launcher preferences, installed app discovery, system actions
- `service/` — `AstraMediaNotificationListenerService`, `TopwayBtLogcatService`, `SpeedProvider`, `BootReceiver`
- `update/` — `VersionComparator`, `parseLatestReleaseJson`, `AppUpdateManager`, `UpdateState`
- `ui/main/` — `MainActivity`, `MainViewModel`, `MainScreen`
- `ui/components/` — `ThemeSettingsSheet` (root settings + Size & Frame, Permissions, and Updates sub-pages), `AppDrawerScreen`, `ShortcutAssignSheet`, `CenterDisplaySelectorSheet`, `amg/` Sport theme components

## Environment & Configuration Requirements
- **Release Signing:** Configured in `app/build.gradle.kts` via environment variables (`KEYSTORE_PATH`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD`) or local `keystore.properties` (gitignored). Falls back to debug signing when release keystore credentials are absent.
- **GitHub Actions Secrets (for CI Releases):** `KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD`.

## Build, Test and Deployment Commands
- Unit tests (Windows CMD): `set JAVA_HOME=C:\Program Files\Android\Android Studio\jbr&& gradlew.bat testDebugUnitTest`
- Build APKs (Windows CMD): `set JAVA_HOME=C:\Program Files\Android\Android Studio\jbr&& gradlew.bat assembleDebug assembleRelease`
- CI Release: Push a Git tag matching `v*` (e.g., `v1.0.0`) or run `workflow_dispatch` on GitHub Actions.

## Current Development Status
- GitHub Releases workflow (`v1.0.6` published with both release and debug APKs) and in-app GitHub updater implemented and verified.
- Debug builds display `DEBUG` indicators in Settings and sign with the release keystore in CI so debug updates install in-place without signature conflicts.
- Topway MCU screen mode toggle (`0x0102`, `arg1 = 1`, `arg2 = 0/1/2` for Auto/Always Day/Always Night) verified via `MOD PROBE` logs and fixed in `TopwayBrightnessController`.

## Session Handoff
- **Completed this session:**
  - Verified from `MOD PROBE` logcat that `PROBE 2/8` (`write(0x0102, 1, 0)`) selects Auto Mode and `PROBE 4/8` (`write(0x0102, 1, 1)`) switches the head unit to Always Day (`Illumin_IO 1`, `__Video_IlluminDet 0`, `arg1=a arg2=1`).
  - Fixed `TopwayBrightnessController.setScreenDisplayMode` to send `write(0x0102, 1, mode.code)`.
  - Removed temporary `probeScreenDisplayModeDay` / `testProbeScreenMode` / `MOD PROBE` button and verified `testDebugUnitTest assembleDebug assembleRelease`.
  - Bumped version to `1.0.6` (`versionCode = 7`), committed, tagged `v1.0.6`, and pushed to GitHub.
- **Remaining/incomplete work:**
  - None in code; verify the 1-tap `OTO ↔ GÜNDÜZ` toggle directly on the car head unit with `v1.0.6`.
- **Current implementation status:** Compiles cleanly, passes unit tests (`TopwayParserTest`: 3/3, `VersionComparatorTest`: 4/4), and pushed as `v1.0.6`.
- **Known errors or blockers:** None.
- **Exact next recommended step:** Update to `v1.0.6` via in-app updater on the head unit and verify 1-tap `OTO ↔ GÜNDÜZ` toggling.
- **Important files to inspect when continuing:** `app/src/main/java/com/astraj/launcher/service/TopwayBrightnessController.kt`, `app/src/main/java/com/astraj/launcher/ui/components/ScreenModeToggleButton.kt`, `app/src/main/java/com/astraj/launcher/ui/main/MainScreen.kt`, `app/src/main/java/com/astraj/launcher/ui/main/MainViewModel.kt`.
- **Tests still to be executed:** On-device test of the fixed 1-tap `OTO ↔ GÜNDÜZ` button in `v1.0.6`.
