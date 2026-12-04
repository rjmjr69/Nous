## Build233 run #747 — FULL CI PASSED

- Android build and all unit tests passed: **56 suites / 289 tests, zero failures, zero errors**.
- CodeQL passed.
- Android Lint completed successfully (findings remain advisory pending baseline review).
- Debug APK: **46,094,322 bytes**.
- APK SHA-256: `2d638efa58576176f035be97eb5dd9fd7c4a5ab173b5d36f43acf5dceccf84e9`.
- APK, patched source and diagnostics uploaded and verified in Dropbox:
  - `/NOUS/Builds/APK/Build233-debug-APK-run747.zip`
  - `/NOUS/Builds/Source/Build233-patched-source-run747.zip`
  - `/NOUS/Builds/Diagnostics/Build233-diagnostics-run747.zip`
- This is a CI-generated debug APK, not release-signed or device-tested. Real-device export/import, wrong-passphrase, replacement-confirmation and Keystore invalidation tests remain outstanding.

---

# Build233 Changelog

## December 4, 2026
- Created a dedicated workstream based on Build228 for portable encrypted Research Workspace backup/restore.
- Documented the existing Build212 passphrase-encrypted backup and Build228 device-bound workspace encryption.
- Added NIST, Google Tink, Android Keystore, AndroidX DataStore and SafetyPin research findings.
- Defined the in-memory export, authenticated portable envelope, destination-device re-encryption and atomic restore sequence.
- No production source, manifest, dependency, UI or APK changes in this initial research/design commit.


## Authenticated backup envelope v4

The Build233 implementation now also upgrades new system backups to `nous_system_backup_v4`. The existing v3 wrapper was inspected and found to use PBKDF2-HMAC-SHA256 (310,000 iterations) and AES-256-GCM without authenticating the wrapper header as AAD. Build233 v4 binds the format, schema, backup type, KDF name/iterations, cipher, purpose, salt and nonce as GCM associated data. New exports require a 20-character passphrase; v1/v2/v3 restore remains supported.

The v4 test suite includes tampered-header rejection, KDF-bound checks, short-export-passphrase rejection and v2/v3 compatibility. See the design and research docs for NIST SP 800-132, NIST SP 800-38D and OWASP sources. CI is still running; no verification claim until all jobs pass.


## Portable restore safety refinement — December 4
- Added a separate Research Workspace restore checkbox, independent of assistant memory/persona settings.
- Added explicit replacement consent: a non-empty destination workspace is never overwritten by default.
- `restoreFromBackup` now fails closed on corrupt/migration-failed local state and verifies destination-key encrypted commit.
- Legacy workspace ciphertext is skipped when the owner deselects Research Workspace or when a portable snapshot is present.
- Validator now checks the selection, replace-consent parameters and regression test.
- CI run #718 was cancelled during rapid branch updates; fresh full CI verification remains pending.


## CI run #740
The test-path correction succeeded: Build228 and Build233 patchers/validators passed. Android build/unit tests are running; full CI result pending.
