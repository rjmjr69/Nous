# NOUS v1.10.99 — Build 145

## Summary of Changes
- **On-Device AI & Security Dependency Refresh (`app/build.gradle.kts`):**
  - Updated Google AI Edge LiteRT-LM (`com.google.ai.edge.litertlm:litertlm-android`) from `0.18.0` to `0.19.1` (Nov 2026 release) for on-device `.litertlm` NPU/GPU/CPU inference.
  - Updated Google Tink Android (`com.google.crypto.tink:tink-android`) from `1.15.0` to `1.24.0` for encrypted API key vault storage.
  - Updated Jetpack WorkManager (`androidx.work:work-runtime-ktx`) from `2.10.0` to `2.12.0` for `NousHeartbeatWorker` background scheduling.
  - Kept Jetpack Browser (`androidx.browser:browser:1.8.0`) so `checkDebugAarMetadata` passes cleanly under `compileSdk = 35` and AGP `8.7.3` (`1.10.0` requires `compileSdk >= 36` and AGP `>= 8.9.1`).
- **Kotlin Regex Escape Fix (`NousDeepControlGuard.kt`):** Replaced single-escaped `\s` sequences inside `sanitizeAuditTarget()` regular string literals with raw triple-quoted `Regex("""...""")` literals to resolve `Unsupported escape sequence` compilation errors at lines 142 and 144.
- **SDK & Upgrade Compatibility Preserved:** Kept `compileSdk = 35`, `targetSdk = 35`, `minSdk = 26`, Kotlin `2.1.20`, Compose BOM `2024.12.01`, and `applicationId = "com.aetherai.app"` so Build 145 compiles cleanly and installs directly over Build 143/144.
- **Version Bump:** Incremented `versionCode = 145` and `versionName = "1.10.99"`.
