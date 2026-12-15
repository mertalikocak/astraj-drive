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
- GitHub Releases workflow (`v1.1.0` published with both release and debug APKs) and in-app GitHub updater implemented and verified.
- Debug builds display `DEBUG` indicators and `LightDiagnosticActivity` in Settings, and sign with the release keystore in CI; release builds omit the diagnostic UI card and activity manifest entry.
- Topway MCU screen mode toggle (`0x0102`, `arg1 = 1`, `arg2 = 0/1/2` for Auto/Always Day/Always Night) verified via `MOD PROBE` logs, rendered as a driver-side top-left icon-only circular button (`ScreenModeToggleButton`), and configured to auto-reset to `AUTO` on launch/boot/screen wake.

## Session Handoff
- **Completed this session:**
  - Simplified `ScreenModeToggleButton` to a `40.dp` `CircleShape` icon-only toggle (`BrightnessAuto` ↔ `WbSunny`) without text labels.
  - Scoped `LightDiagnosticActivity` and its Settings card to debug builds only (`app/src/debug/AndroidManifest.xml` and `BuildConfig.DEBUG`).
  - Bumped version to `1.1.0` (`versionCode = 9`), verified `testDebugUnitTest assembleDebug assembleRelease`, committed, tagged `v1.1.0`, and pushed to GitHub.
- **Remaining/incomplete work:**
  - None in code; verify `v1.1.0` release/debug APKs on the car head unit.
- **Current implementation status:** Compiles cleanly, passes unit tests (`TopwayParserTest`: 3/3, `VersionComparatorTest`: 4/4), and pushed as `v1.1.0`.
- **Known errors or blockers:** None.
- **Exact next recommended step:** Install/update `v1.1.0` (release or debug) via in-app updater on the head unit.
- **Important files to inspect when continuing:** `app/src/main/java/com/astraj/launcher/ui/components/ScreenModeToggleButton.kt`, `app/src/main/java/com/astraj/launcher/ui/components/ThemeSettingsSheet.kt`, `app/src/debug/AndroidManifest.xml`, `app/src/main/java/com/astraj/launcher/service/TopwayBrightnessController.kt`.
- **Tests still to be executed:** On-device verification of `v1.1.0` on the car head unit.
