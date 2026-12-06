# NOUS v1.10.119 — Build 165

## Summary of Changes
- **Gradle 9.3.1 Wrapper & CI Alignment (`gradle/wrapper/gradle-wrapper.properties`, `.github/workflows/build.yml`):**
  - Confirmed `distributionUrl` uses `gradle-9.3.1-bin.zip` as required by AGP 9.1.1 (`Minimum supported Gradle version is 9.3.1`).
  - Updated CI workflow commands to invoke `./gradlew` so the wrapper distribution is always honored.
- **Version Bump:** Incremented `versionCode = 165` and `versionName = "1.10.119"`.
