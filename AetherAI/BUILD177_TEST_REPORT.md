# NOUS v1.10.131 — Build 177 Verification Report

## Source baseline
- Input: `NOUS-v1.10.130-Build176.zip`
- Application ID: `com.aetherai.app`
- Version: `1.10.131` / versionCode `177`

## Checks performed
- Input ZIP integrity: PASS (`ZipFile.testzip()` returned no corrupt entry).
- Build 176 changelog and tests reviewed.
- Static review identified and corrected: permissive unknown-model free-tier fallback; custom endpoint acceptance of `.local` over HTTP and embedded URL credentials; broken redaction word-boundary characters; permissive UUID parsing; non-atomic conversation writes; restore counting invalid/no-op imports; Gemini redirect following; Android backup/Tink-keyset restore mismatch; CI's unconditional release-signing requirement.
- Updated both root and nested GitHub Actions workflows.
- Added/expanded regression tests in `Build176HardeningTest.kt`.
- Updated README, changelog, and test report.
- `gradlew` executable bit set.

## Build attempt
- `./gradlew test --no-daemon --stacktrace --console=plain` attempted.
- Initial attempt failed because the ZIP did not preserve the wrapper executable bit; corrected in the output source tree.
- Retry attempted to download Gradle 9.3.1 but failed: `curl: (6) Could not resolve host: services.gradle.org`.
- Android SDK was not configured in this environment.
- Therefore Kotlin compilation, unit-test execution, APK generation, R8 release compilation, and device testing are NOT VERIFIED.

## Important remaining work
1. Run `./gradlew test assembleDebug` in Android Studio or GitHub Actions with Android SDK 37 installed.
2. Resolve any compiler/test failures revealed by a real Gradle run.
3. Test fresh install and in-place upgrade from Build 176.
4. Test Gemini request, custom HTTPS endpoint, local loopback endpoint, and redirect rejection.
5. Test free-only routing with all known free models, known paid models, unknown model IDs, custom endpoints, and fallback scenarios.
6. Verify manual encrypted vault export/import and recovery on a second device. Platform Auto Backup is intentionally disabled pending a safe keyset/data migration design.
7. Test accessibility allowlist, sensitive-app blocking, and emergency disarm on a physical device.
8. Configure release-signing secrets only when official release preparation begins.
