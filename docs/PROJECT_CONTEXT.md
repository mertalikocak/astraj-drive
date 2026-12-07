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
- GitHub Releases workflow and in-app GitHub updater implemented and verified with `testDebugUnitTest` and `assembleDebug assembleRelease`.
- Pre-existing uncommitted feature work in the workspace (diagnostic screen, AMG components, drawables, settings/string updates) remains untouched in the working tree.

## Session Handoff
- **Completed this session:**
  - Configured persistent release signing support in `app/build.gradle.kts` (with debug fallback) and `.gitignore`.
  - Created `.github/workflows/release.yml` to build, test, and publish `AstraJDrive-<tag>.apk` on `v*` tags or manual `workflow_dispatch`.
  - Added `INTERNET`, `REQUEST_INSTALL_PACKAGES`, `FileProvider`, and `res/xml/file_paths.xml`.
  - Implemented `VersionComparator.kt` and `AppUpdateManager.kt` under `app/src/main/java/com/astraj/launcher/update/`.
  - Wired `MainViewModel`, `MainScreen`, `AppStrings`, and `ThemeSettingsSheet` with the new **Uygulama Güncelleme / App Updates** settings sub-page.
  - Added `VersionComparatorTest.kt` and verified `testDebugUnitTest` (7/7 passing) and `assembleDebug assembleRelease` (both successful).
  - Updated `.github/workflows/release.yml` and updater variant matching (`BuildConfig.DEBUG`) so both `AstraJDrive-<tag>.apk` and `AstraJDrive-<tag>-debug.apk` are published on GitHub Releases.
- **Remaining/incomplete work:**
  - User needs to generate/configure a persistent release keystore in GitHub Secrets (`KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD`) so future in-app updates share the same signing certificate.
  - Commit and push changes + tag `v1.0.0` (kept local per git push rule).
- **Current implementation status:** Compiles and passes all unit tests; release APK builds with R8 enabled.
- **Known errors or blockers:** None in code; first GitHub Release will exist once user pushes a `v*` tag to `mertalikocak/astraj-drive`.
- **Exact next recommended step:** Generate release keystore, add GitHub repository secrets, commit changes, push to `origin main`, and push tag `v1.0.0`.
- **Important files to inspect when continuing:** `.github/workflows/release.yml`, `app/build.gradle.kts`, `app/src/main/java/com/astraj/launcher/update/AppUpdateManager.kt`, `app/src/main/java/com/astraj/launcher/ui/components/ThemeSettingsSheet.kt`.
- **Tests still to be executed:** Manual on-device test on the car head unit after publishing `v1.0.0` and `v1.0.1` releases.
