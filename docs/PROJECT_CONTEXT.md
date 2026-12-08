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
- GitHub Releases workflow (`v1.0.0` published with both release and debug APKs) and in-app GitHub updater implemented and verified.
- Debug builds display `DEBUG` indicators in Settings and sign with the release keystore in CI so debug updates install in-place without signature conflicts.

## Session Handoff
- **Completed this session:**
  - Implemented `TopwayBrightnessController` (`TWUtil.write(0x0204, 1, 0..7)`) and wired the diagnostic screen's brightness test buttons (`%100 (7)` and `%20 (1)`).
  - Bumped version to `1.0.2` (`versionCode = 3`) and published tag `v1.0.2`.
- **Remaining/incomplete work:**
  - User will update to `v1.0.2` in the car, verify hardware brightness buttons (`0x0204`), and capture AUTO-off headlight transition if needed so auto-brightness restore can be hooked up.
- **Current implementation status:** Compiles and passes unit tests; both release and debug APKs build cleanly.
- **Known errors or blockers:** None.
- **Exact next recommended step:** Commit and push when ready, then bump `versionCode`/`versionName` and tag `v1.0.1` to test the in-app debug/release update flow.
- **Important files to inspect when continuing:** `.github/workflows/release.yml`, `app/build.gradle.kts`, `app/src/main/java/com/astraj/launcher/update/AppUpdateManager.kt`, `app/src/main/java/com/astraj/launcher/ui/components/ThemeSettingsSheet.kt`.
- **Tests still to be executed:** Manual on-device test on the car head unit across a version bump.
