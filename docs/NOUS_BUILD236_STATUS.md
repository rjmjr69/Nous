# Build236 Status — Integrated Security, Capability and Backup Recovery

**Date:** 2026-12-04  
**Branch:** `feature/build236-integrated-security-backup-capability`  
**Base:** `feature/build231-portable-backup` (verified Build231 baseline)  
**Target:** versionName `1.10.190`, versionCode `236`  
**Implementation head tested by run #804:** `d2c767325fe088899b16ff78930a4d83c5ef2a83`  
**Latest CI:** run #804 (`47428809360`) completed successfully on implementation head `d2c767325fe088899b16ff78930a4d83c5ef2a83`.

## Scope

Build236 is an isolated integration of the verified Build231 backup baseline with the Build233 authenticated backup-v4 envelope, Build230 exact-scope capability requirements, and Build235 capability catalog / trusted-intent / cost classification. Existing branches are not overwritten or merged.

## Implemented in the current patch series

### Authorization and capability planning

- Host-owned exact-scope capability requirements; model-generated requirements remain proposals.
- Capability grants, exact-action approval and paid-use authorization remain separate decisions.
- UNKNOWN and PAID capability costs fail closed under Free Only policy.
- Sufficiency-first then tightness review; a transient failure does not authorize a broader tool or paid route.
- Host checks the current owner session and exact capability scope before dispatch.
- No arbitrary model-facing shell or command execution is added.

### Portable backup v4

- Authenticated v4 envelope with AES-GCM authenticated header metadata.
- PBKDF2-HMAC-SHA256 export default increased to 600,000 iterations; imports remain bounded to 310,000–600,000 for compatibility with the prior v4 format.
- Salt, nonce, KDF bounds, passphrase minimum and tamper handling are validated before restore.
- Device-bound Android Keystore/Tink material is not exported as a portable key. The portable backup is re-encrypted on the destination device.

### Multi-category restore transaction

- Captures exact snapshots of app-owned preference files and the pre-restore conversation ID set.
- Encrypts the rollback journal using the device-bound Tink/Keystore AEAD and stores it in `noBackupFilesDir`.
- Persists and fsyncs a temporary journal before atomically renaming it into place.
- Writes a separate durable commit marker only after all selected categories have been applied and verified.
- On startup, an uncommitted journal is decrypted and used to roll back an interrupted restore; a committed marker prevents rollback of a successful restore.
- Restores preference files exactly, including removal of newly introduced keys, without touching the Tink keyset file.
- Deletes only conversations whose IDs did not exist before restore; existing duplicate conversations are not overwritten.
- Verifies trigger rules, pending trigger actions, connector-token writes and settings commits.
- Restores Compose state to its pre-restore values after rollback and refreshes the conversation list.
- If rollback cannot complete, the journal is retained for another recovery attempt and the UI reports that the previous state is not guaranteed.

## Research basis

See `docs/NOUS_RESEARCH_REPORT_BUILD236_LEAST_PRIVILEGE_AND_TRANSACTIONAL_RESTORE_2026-12-04.md`. Key sources include peer-reviewed ToolPrivBench (Findings of EMNLP 2026), AuthBench (arXiv preprint), MobiBound (arXiv preprint), NIST SP 800-38D, NIST SP 800-132, OWASP Password Storage Cheat Sheet, Android Keystore, SharedPreferences and DataStore documentation.

## CI history and corrections

| Run | Outcome | Finding / correction |
|---|---|---|
| #754 | Failed | Robolectric repository mirror check did not account for a trailing slash. Patcher detection was corrected. |
| #755 | Failed | Build236 backup-v4 patch used the wrong MainActivity parent path. Agent source directory was corrected. |
| #757 | Failed | Copied Build233 patch tail still attempted a Build228→Build233 version bump. Build236 now retains 1.10.190 / 236. |
| #766 | Failed | Python syntax typo in the Build236 security patcher (`val markerVault`). Corrected to Python assignment. |
| #771 | Failed at unit-test compilation | Main app compiled; `ResearchWorkspaceStoreTest` lacked an `assertFalse` import. The test patcher now adds it. |
| #783 | Failed at Robolectric initialization | New restore test inherited targetSdk 37 while Robolectric supports through API 35 in this project. The test is now explicitly pinned to API 35 with `@Config(sdk = [35])`. |
| #791 | Passed | 61 suites / 312 tests; later cleanup changes were not yet included. |
| #804 | **FULL CI PASSED** | 61 suites / **313 tests**, zero failures/errors/skips; CodeQL passed; advisory Android Lint completed; APK, patched source and diagnostics artifacts uploaded. APK 46,143,474 bytes; SHA-256 `60e1b4dcfeba566a03ec8ca0cc045a25a5a38cb5ff073d646819f652d9738a37`. Debug build only; not release-signed or device-tested. |

These failures were caught by CI before a build was accepted. They are not represented as passing tests.

## Release gates still required

- Full CI success, including Kotlin compile, unit tests, CodeQL, lint and APK generation.
- Confirm new crash-recovery tests pass under Robolectric.
- Confirm 600,000-iteration PBKDF2 export/import performance on a physical Android device.
- Test backup tampering, wrong passphrase, corrupted journal, interrupted restore, commit-marker recovery and Android Keystore invalidation.
- Test a real multi-category restore and rollback on device.
- Verify the rollback journal is deleted after success and retained after incomplete rollback.
- Debug APK is not release-signed or device-tested unless separately verified.

## Next actions

1. Repair any failures in run #771 and rerun the complete CI.
2. Inspect the actual test reports and build artifacts; record exact counts, SHA-256 and artifact provenance.
3. Verify the durable journal size limits and all preference-file names against the built source.
4. Update the master handoff and roadmap only after the final CI state is known.
5. Keep Build236 isolated until branch-base and patch-order review is complete.


## Run #804 artifact provenance

- Workflow: https://github.com/rjmjr69/Nous/actions/runs/47428809360
- APK artifact ID: `15891998180` (ZIP artifact; raw APK SHA-256 above)
- Patched source artifact ID: `15891587450`
- Diagnostics/test-report artifact ID: `15891577559`
- Test reports: 61 suites / 313 tests / 0 failures / 0 errors / 0 skipped.
- The restore transaction suite contains four passing tests, including committed journal cleanup failure, successful committed restore cleanup, interrupted-restore recovery and exact preference/conversation rollback.
- APK size: 46,143,474 bytes (44.01 MiB); `liblitertlm_jni.so` remains 22,692,856 bytes, supporting the Build238 packaging experiment.
