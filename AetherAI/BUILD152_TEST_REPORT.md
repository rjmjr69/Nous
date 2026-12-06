# NOUS v1.10.106 — Build 152 Verification Report

- **Target Version:** `1.10.106` (`versionCode = 152`)
- **Package ID:** `com.aetherai.app` (`compileSdk = 35`, `targetSdk = 35`, `minSdk = 26`)
- **Automated Static & Source Verification:**
  - Verified `DocumentExtractor.kt` package declarations, `XmlPullParserFactory` / `ZipInputStream` parsing paths, and bounded context budgets.
  - Verified `WebSearchHelper.kt` citation generation, `site:` domain filtering, and `formatSystemContext()` output structure.
  - Verified `MainActivity.kt` attachment MIME registration, `DocChip` format badge rendering, and provider fallback routing for extracted documents vs. binary PDFs.
  - Note: Full `./gradlew testDebugUnitTest assembleDebug` execution should be run in GitHub Actions or on a workstation with JDK 17 + Android SDK 35 installed.
