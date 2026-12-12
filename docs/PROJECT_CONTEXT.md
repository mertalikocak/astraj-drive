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
- GitHub Releases workflow (`v1.0.5` published with both release and debug APKs) and in-app GitHub updater implemented and verified.
- Debug builds display `DEBUG` indicators in Settings and sign with the release keystore in CI so debug updates install in-place without signature conflicts.
- Topway MCU screen mode toggle (`0x0102`: Auto ↔ Always Day) added to home screens (`v1.0.4`); `MOD PROBE (GÜNDÜZ BUL)` diagnostic sweep added in `v1.0.5` after head-unit logs showed `write(0x0102, 10, 1)` did not flip mode.

## Session Handoff
- **Completed this session:**
  - Confirmed via head-unit log that `TWUtil.write(0x0102, 10, 1)` reached `twutil2` but returned `what=102 arg1=1 arg2=2` (Night Mode unchanged).
  - Added `probeScreenDisplayModeDay(...)` in `TopwayBrightnessController` and wired `MOD PROBE (GÜNDÜZ BUL)` into `LightDiagnosticRecorder` / `LightDiagnosticActivity`.
  - Bumped version to `1.0.5` (`versionCode = 6`), committed, tagged `v1.0.5`, and pushed to GitHub.
- **Remaining/incomplete work:**
  - Run `MOD PROBE (GÜNDÜZ BUL)` on the car head unit and inspect the captured `twutil2` log to identify the exact Always Day `TWUtil.write` arguments, then update `setScreenDisplayMode(...)`.
- **Current implementation status:** Compiles cleanly and passes unit tests (`TopwayParserTest`: 3/3, `VersionComparatorTest`: 4/4); pushed as `v1.0.5`.
- **Known errors or blockers:** `TWUtil.write(0x0102, 10, 1)` does not switch Topway out of Night Mode; `MOD PROBE` will pinpoint the working argument format.
- **Exact next recommended step:** Update to `v1.0.5` on the head unit, run `KAYDI BAŞLAT` → `MOD PROBE (GÜNDÜZ BUL)` → `KAYDI DURDUR` → `PAYLAŞ / DRIVE`, and update `TopwayBrightnessController.setScreenDisplayMode` from the matching probe response.
- **Important files to inspect when continuing:** `app/src/main/java/com/astraj/launcher/service/TopwayBrightnessController.kt`, `app/src/main/java/com/astraj/launcher/diagnostic/LightDiagnosticRecorder.kt`, `app/src/main/java/com/astraj/launcher/diagnostic/LightDiagnosticActivity.kt`.
- **Tests still to be executed:** On-device `MOD PROBE` test in `LightDiagnosticActivity`.
