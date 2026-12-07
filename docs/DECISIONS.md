# Architectural Decisions

## 2026-12-07 — Zero-Dependency In-App Updater via GitHub Releases API
- **Decision:** Implement update checking and APK downloading with `java.net.HttpURLConnection`, `org.json.JSONObject`, and `androidx.core.content.FileProvider` instead of adding Retrofit/OkHttp/Ktor or an external update library.
- **Reasoning:** Keeps APK size minimal for Android car head units, avoids R8/ProGuard rule complexity, and requires zero new Gradle dependencies.
- **Alternatives considered:** Adding OkHttp + Retrofit or `app-update` libraries; rejected as unnecessary overhead for two HTTP calls.
- **Consequences and trade-offs:** Redirect handling (up to 5 hops) for GitHub Release asset downloads is implemented explicitly in `AppUpdateManager.openWithRedirects`.

## 2026-12-07 — Persistent Release Signing with Local Debug Fallback
- **Decision:** Configure `signingConfigs.release` in `app/build.gradle.kts` from environment variables (`KEYSTORE_PATH`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD`) or `keystore.properties`, falling back to `debug` signing when absent.
- **Reasoning:** Android rejects in-place APK upgrades if the signing certificate changes between versions, so CI releases must use a persistent keystore; at the same time, local developer builds remain frictionless without requiring secrets on every machine.
- **Alternatives considered:** Hardcoding debug signing (breaks upgrades across CI runners/machines) or failing builds when keystore is missing (adds friction to local release test builds).
- **Consequences and trade-offs:** If GitHub Secrets (`KEYSTORE_BASE64`, etc.) are not set, the workflow logs a warning and falls back to debug signing, which should be avoided for production releases.
