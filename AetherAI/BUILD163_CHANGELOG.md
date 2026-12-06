# NOUS v1.10.117 — Build 163

## Summary of Changes
- **Android 17 (API Level 37) SDK Upgrade (`app/build.gradle.kts`):**
  - Upgraded `compileSdk = 37` and `targetSdk = 37` (Android 17).
- **Android Gradle Plugin 9.1.1 & Gradle 9.3.1 Toolchain (`build.gradle.kts`, `gradle-wrapper.properties`, `.github/workflows/build.yml`):**
  - Upgraded AGP to `9.1.1` (full API 37 support), Kotlin / Compose plugins to `2.2.20`, and Gradle wrapper + CI workflow to `9.3.1`.
- **Android 17 Local Network Permission (`AndroidManifest.xml`):**
  - Added `<uses-permission android:name="android.permission.ACCESS_LOCAL_NETWORK" />` so local MCP connectors, Termux bridges, and LAN AI servers work on Android 17+.
- **Version Bump:** Incremented `versionCode = 163` and `versionName = "1.10.117"`.
