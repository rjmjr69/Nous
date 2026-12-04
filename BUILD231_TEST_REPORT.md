# Build231 Test Report — Portable Encrypted Research Workspace Backup

**Target:** NOUS 1.10.185 / code 231  
**Branch:** feature/build231-encrypted-workspace-backup-portability  
**CI:** Full CI passed — run #716

## Local checks passed

- Build231 patch asset decodes from Base64/gzip and matches pinned SHA-256 `9383005477e3fd668b667e0cbadc419b8410e468bb4e3e03819207000c9167c5`.
- Patch applies to the verified Build229 patched source with GNU patch `--fuzz=0`.
- Static validator passes against the resulting source.
- Patcher idempotency check passes on already-patched Build231 source.
- Python syntax checks pass for patcher and validator.
- Source review confirms portable JSON is placed inside the existing passphrase-encrypted backup payload; per-device encrypted workspace ciphertext is excluded from generic preference export and restore.

## Added regression tests

1. Portable export contains workspace JSON but not the fake device-ciphertext prefix.
2. Portable restore re-encrypts with a different destination cipher prefix and reloads projects, tasks and evidence.
3. Restore does not overwrite corrupt device workspace ciphertext.
4. Restore rejects incomplete or oversized portable snapshots.
5. Export fails closed when the local encrypted workspace is unreadable.

## Not yet verified

- Full Gradle/JUnit execution: local wrapper could not download Gradle because network DNS for services.gradle.org was unavailable.
- GitHub Actions result: pending.
- Android Keystore instrumentation / real two-device restore: pending.
- No physical-device or release-signing claim is made.
\n\n## CI attempt #667 — environmental test failure\n\nRun [#667](https://github.com/rjmjr69/Nous/actions/runs/47272220280) compiled the APK but the unit-test task reported 13 failures when Robolectric attempted to fetch its runtime Android SDK artifact from `repo.maven.apache.org`; the response was HTTP 429 (rate limited). The stack traces point to Robolectric's `MavenArtifactFetcher`, before the affected Android-dependent tests could execute. This is not evidence that the Build231 workspace assertions failed.\n\n## Mitigation and current run\n\nThe test-only Robolectric runtime repository is now configured to use `https://maven-central.storage-download.googleapis.com/maven2/` with repository ID `google-maven-central`. The official Robolectric configuration documents these system properties: https://robolectric.org/configuring/. The GCS mirror is a community-accessible Maven Central mirror with periodic synchronization, not an officially supported Google product; it is used only for Robolectric test runtime SDK downloads.\n\nRun [#694](https://github.com/rjmjr69/Nous/actions/runs/47273332062) is currently in progress. Await its actual JUnit results before claiming Build231 CI verified.\n\n\n## Versioned portable format update\n\nA separate idempotent source patch now wraps the snapshot in `nous_research_workspace_portable_v1` with an envelope schema version and export timestamp. The nested snapshot retains its own schema version. Restore rejects unknown formats and validates the nested arrays and record limits before decoding. A regression assertion covers unknown-format rejection. The Build231 validator checks the envelope format marker and the new test.\n\nCurrent CI: [run #716](https://github.com/rjmjr69/Nous/actions/runs/47273831950), in progress.\n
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

