# Build231 Status — Portable Encrypted Research Workspace Backup

**Version:** 1.10.185 / versionCode 231  
**Branch:** feature/build231-encrypted-workspace-backup-portability  
**Baseline:** Build229 verified source; Build228 encryption is applied as part of this build.  
**Status:** Static patch/validator pass; CI pending.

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