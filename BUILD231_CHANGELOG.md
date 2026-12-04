# Build231 Changelog — Portable Encrypted Research Workspace Backup

**Version:** 1.10.185 / versionCode 231  
**Branch:** `feature/build231-encrypted-workspace-backup-portability`  
**Baseline:** verified Build229 source (includes Build227 provenance and Build229 trusted intent boundary)  
**Status:** Full CI passed in run #716; debug artifacts archived in Dropbox. Device acceptance pending.

## Changes

- Integrates Build228 Android Keystore-encrypted Research Workspace storage into the Build229 source line.
- Adds an explicit portable JSON snapshot export from the Research Workspace store. This JSON is included only inside the existing passphrase-encrypted System Backup payload (PBKDF2-HMAC-SHA256, AES-256-GCM).
- Does not export or copy the device-bound Android Keystore ciphertext or key.
- Excludes the `nous_research_workspace` SharedPreferences file from generic preference serialization.
- On restore, decrypts the portable snapshot from the outer backup and encrypts it with the destination device's Keystore key.
- Verifies the encrypted destination write by loading it back and comparing normalized records.
- Fails closed on corrupt local data, failed legacy migration, malformed/incomplete snapshot, unsupported schema, oversized payload or record-count overflow.
- Preserves corrupt destination ciphertext and legacy data rather than silently replacing it.
- Legacy backups without a Research Workspace snapshot remain readable; the Research Workspace is simply not restored from those older backups.
- The restore category label now makes clear that Research Workspace is part of Assistant data, and the result summary includes its project/task/evidence record count.

## Patch integrity

- Patch SHA-256: `9383005477e3fd668b667e0cbadc419b8410e468bb4e3e03819207000c9167c5`
- Base64/gzip decode, SHA-256 pin, zero-fuzz dry-run, zero-fuzz application and idempotency passed locally.
- Static Build231 validator passed locally.
- Local Gradle execution could not start because the environment could not resolve `services.gradle.org`; Kotlin/JUnit verification is delegated to GitHub CI and is not claimed yet.

## Remaining acceptance

- Verify CI Kotlin compilation, full unit tests, CodeQL, Android Lint and artifact uploads.
- Perform a real two-device backup/restore round trip.
- Verify destination Keystore encryption after restore and process restart.
- Test wrong passphrase, corrupted outer backup, corrupted destination workspace, and restore of legacy backups without the new field.
- Confirm the owner-visible restore report count on a physical Android device.
\n\n## CI iteration — Robolectric rate-limit mitigation (2026-12-04)\n\n- Run #667 reached APK compilation but the unit-test task reported 13 Robolectric test failures because its runtime SDK artifact fetch from `repo.maven.apache.org` returned HTTP 429. The failures occurred in Robolectric's `MavenArtifactFetcher`, not in the new Research Workspace regression assertions.\n- Added a narrowly scoped test-only Robolectric repository override using the Google Cloud Storage Maven Central mirror. This does not change app runtime repositories or production dependencies.\n- Official Robolectric configuration supports `robolectric.dependency.repo.url` and `robolectric.dependency.repo.id`: https://robolectric.org/configuring/\n- Mirror details and sync cadence: https://storage-download.googleapis.com/maven-central/index.html (the mirror page notes it is not an officially supported Google product).\n- Run #694 is the current CI attempt after the mirror configuration; final compile/test result pending.\n\n\n## Versioned portable format hardening — 2026-12-04\n\n- Added an explicit portable envelope: `format=nous_research_workspace_portable_v1`, envelope schema version 1, export timestamp and nested Research Workspace snapshot schema. This prevents accidental acceptance of unrelated JSON and gives future backup formats an explicit migration boundary.\n- Restore now rejects unknown envelope formats, missing required arrays, unsupported nested schema versions, oversized payloads and record-count overflow before attempting persistence.\n- Added an unknown-format rejection regression case. The separate patch step is idempotent and is checked by the Build231 static validator.\n- Run #716 is the current CI attempt with the versioned envelope and Robolectric mirror; pending.\n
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

