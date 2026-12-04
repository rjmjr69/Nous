# Build231 Status — Portable Encrypted Research Workspace Backup

**Version:** 1.10.185 / versionCode 231  
**Branch:** feature/build231-encrypted-workspace-backup-portability  
**Baseline:** Build229 verified source; Build228 encryption is applied as part of this build.  
**Status:** Full CI passed in run #716; debug artifacts verified in Dropbox. Device acceptance pending.

## Implemented

- Portable workspace JSON is exported from the encrypted Research Workspace store.
- The portable snapshot is nested inside the existing passphrase-protected System Backup envelope.
- Device-bound ciphertext and Keystore keys are never exported.
- The raw SharedPreferences file containing the encrypted workspace snapshot is excluded from generic backup preferences.
- Restore ignores that device-specific preference file in older backups and imports only the explicit portable snapshot.
- Destination store re-encrypts the snapshot using its own Keystore key and verifies read-back.
- Corrupt local/destination data and failed migration block backup/restore rather than overwriting recoverable content.
- Legacy backups without the portable snapshot remain compatible.

## Verification

- Patch SHA-256: 9383005477e3fd668b667e0cbadc419b8410e468bb4e3e03819207000c9167c5.
- Base64/gzip integrity, zero-fuzz patch dry-run/application, static validator and idempotency passed locally.
- Full Kotlin/JUnit CI is pending. Local Gradle bootstrap was unavailable because services.gradle.org DNS resolution failed.
- Device tests remain pending.
\n\n## CI iteration update — 2026-12-04\n\nRun #667 failed its unit-test task because 13 Robolectric tests could not download the runtime Android SDK artifact from Maven Central (HTTP 429 in Robolectric `MavenArtifactFetcher`). This was an external artifact-fetch failure, not a Build231 test assertion result. A test-only override now uses the GCS Maven Central mirror via Robolectric's documented `robolectric.dependency.repo.url` and `repo.id` properties. Run #694 is current and pending.\n\n\n## Portable format hardening\n\nThe export now uses an explicit versioned envelope (`nous_research_workspace_portable_v1`) with an export timestamp and nested snapshot schema. Restore rejects unknown formats and validates required arrays, schema versions and collection bounds before decoding. An unknown-format regression test is included. CI run #716 is in progress.\n
## Build231 run #716 — FULL CI PASSED

- Workflow run: `47273831950` / run #716.
- Build229 trusted-intent baseline, Build228 encryption and Build231 portability patchers/validators passed.
- Android APK compilation and all unit tests passed: **58 suites / 290 tests, zero failures and zero errors**.
- CodeQL passed.
- Android Lint completed successfully.
- Debug APK: **46,110,706 bytes**.
- APK SHA-256: `8f08d99e90ffb3d1a66038b47e07031ca323412f4077a9305d0c6a4ec8e2879f`.
- APK, patched source and diagnostics are uploaded and verified in Dropbox:
  - `/NOUS/Builds/APK/Build231-debug-APK-run716.zip`
  - `/NOUS/Builds/Source/Build231-patched-source-run716.zip`
  - `/NOUS/Builds/Diagnostics/Build231-diagnostics-run716.zip`
- Debug build only; not release-signed or device-tested. Real two-device restore and Keystore invalidation tests remain required.

---

