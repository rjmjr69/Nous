
## Post-CI restore transaction review — Build236 release gate

A source-level review of the verified Build233 source archive found two follow-on integrity issues that are not covered by the current 289-test suite:

1. ResearchWorkspaceStore.restoreFromBackup() writes the new encrypted snapshot through save(), then performs read-back verification. If the post-commit verification fails, it returns false but does not restore the previous encrypted/legacy preference values. Normal successful read-back is tested; failure-after-commit rollback is not.
2. The MainActivity full-backup restore flow applies selected provider keys/settings/conversations before calling restoreWorkspaceData(), where a Research Workspace restore failure can throw. This can leave a partially applied multi-category restore even though the UI reports failure.

These do not invalidate the CI pass, but they are release blockers for claiming an atomic restore. Build236 should:
- preflight/decode/validate every selected category before mutating destination data;
- stage workspace encryption and verify the candidate before committing;
- snapshot prior encrypted/legacy values and restore them if post-commit verification fails;
- stage selected preferences/credentials/conversations or report explicit per-category partial outcomes with safe rollback;
- test a forced post-commit read-back failure and prove the old workspace remains intact;
- test a multi-category restore where the workspace fails and ensure no earlier selected category is silently half-applied;
- display the number of existing destination records and require the explicit replace confirmation already present in Build233.

Keep Build233 as a verified CI artifact, but do not mark device/release acceptance complete until the Build236 transaction/recovery tests and real-device tests pass.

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

# Build233 Status — Portable Encrypted Research Workspace Backup

**Target:** NOUS 1.10.187 / versionCode 233  
**Branch:** `feature/build233-portable-research-workspace-backup`  
**Baseline:** Build228 / 1.10.182 / code 228  
**Date:** 2026-12-04

## Current state
Build233 patcher, validator and regression tests are committed. The patch pipeline now generates the Kotlin source changes; CI has not yet completed successfully.

## Confirmed existing components
- Build212 portable backup: PBKDF2-HMAC-SHA256, 16-byte salt, 310,000 iterations, 256-bit AES key, 12-byte IV, AES-GCM; existing v3 exports require 12-character passphrases.
- Build197/Build212 backup manifest, credential and linked-account round-trip checks.
- Build228 device-bound encrypted Research Workspace using existing Tink/Android Keystore AEAD and `research_workspace_v2` purpose AAD.
- Build233's patcher now embeds the dedicated Build228 workspace snapshot in the encrypted portable backup payload and restores it under the destination device's own Keystore key.

## Implemented integration
Build233 implements in-memory portable snapshot export, destination-device re-encryption and read-back verification. New exports use authenticated v4 with header metadata bound as GCM AAD, bounded 310,000–600,000 PBKDF2 iterations and a 20-character passphrase. Legacy v2/v3 import remains supported. Restore includes a separate Research Workspace checkbox and explicit replacement consent for non-empty destination workspaces.

## Research
See `docs/NOUS_BUILD233_PORTABLE_BACKUP_RESEARCH.md` and `docs/NOUS_BUILD233_PORTABLE_BACKUP_DESIGN.md`. Scite full text read for NIST SP 800-132 and SafetyPin; Firecrawl inspected official Android Keystore, Tink, AndroidX DataStore Tink and Android backup references.

## Implemented in patcher
- Portable `nous_research_workspace_portable_v1` package embedded in the existing encrypted backup payload.
- In-memory export from the Build228 store; source-device ciphertext and Keystore keys are not exported.
- Destination re-encryption and read-back verification using the destination device's own Keystore key.
- Separate restore checkbox and explicit replacement confirmation for non-empty destination workspace.
- Fail-closed handling for corrupt/migration-failed destination state.
- System Backup v4 authenticated header with GCM AAD, bounded KDF metadata and 20-character export passphrase; legacy v2/v3 readers retained.
- Regression tests for portable schema, cross-device re-encryption, corruption, replacement consent, KDF bounds, tampered headers and legacy compatibility.

## Verification / next
- Latest run #737 / ID 47274848859 failed in the Build233 patcher before validation: it looked for `SystemBackupCredentialRoundTripTest.kt` under the agent test package, while the file is in the app package. Corrected the patcher path in commit `9c4bb9f206ed1d1860803514e680900afe6df6d5`; fresh CI is pending. No compile/test/CodeQL/Lint/APK verification is claimed.
- Trigger a fresh CI run and resolve any patcher, compile, unit-test, CodeQL or Android Lint failures.
- Then perform real-device export/import between two devices, including existing-workspace replacement, corrupt destination, interrupted commit and legacy v2/v3 restore.
- No APK is verified or release-signed yet.d, wrong-passphrase, atomicity and read-back tests.
5. Run static validation, unit tests, CodeQL, Android Lint and full APK CI.
6. Device-test export/restore on separate installs and verify key invalidation preserves ciphertext.

## Security gates
Never export Android Keystore or signing keys. Never store/log passphrases. Never restore source-device ciphertext directly. Never mutate local state before full authentication and validation. Never overwrite unreadable destination data. Restore never grants owner approval or restores active session authority.


## Research tool balance snapshot — December 4
Firecrawl 783/1,000 remaining; 250 scrape and 79 search credits used today by endpoint; individual job attribution unavailable. Scite 145/250 used (105 remaining; pay-as-you-go 0). MagicPath 38/50 used (12 remaining). Four Firecrawl feedback submissions were attempted; refunds were not individually confirmed. Use Firecrawl sparingly until the next billing period.


## Authenticated backup envelope v4

The Build233 implementation now also upgrades new system backups to `nous_system_backup_v4`. The existing v3 wrapper was inspected and found to use PBKDF2-HMAC-SHA256 (310,000 iterations) and AES-256-GCM without authenticating the wrapper header as AAD. Build233 v4 binds the format, schema, backup type, KDF name/iterations, cipher, purpose, salt and nonce as GCM associated data. New exports require a 20-character passphrase; v1/v2/v3 restore remains supported.

The v4 test suite includes tampered-header rejection, KDF-bound checks, short-export-passphrase rejection and v2/v3 compatibility. See the design and research docs for NIST SP 800-132, NIST SP 800-38D and OWASP sources. CI run #718 was cancelled during rapid branch updates; a fresh run is pending. No verification claim until all jobs pass.


## Research tool balance snapshot — December 4
Firecrawl 783/1,000 remaining (250 scrape + 79 search credits used today by endpoint; per-job attribution unavailable; four feedback submissions attempted, refunds not individually confirmed). Scite 145/250 used (105 remaining; pay-as-you-go 0). MagicPath 38/50 used (12 remaining).


## CI run #740 — in progress
The corrected patcher and Build233 validator both passed. The workflow has advanced through Gradle setup and is now running Android build/unit tests. Run ID `47275021254`. No final compile/test/CodeQL/Lint/APK result yet.


## CI run #740 — Kotlin compile failure and correction
- Build228 and Build233 patchers/validators passed; Android compilation reached `SecureKeyVault.kt`.
- Kotlin reported `Unsupported escape sequence` at the generated `passChars.fill('\\u0000')`: the patcher emitted two backslashes in the Kotlin char literal.
- Corrected the Python patcher escape so generated Kotlin contains the single `\u0000` escape in commit `62f66d4582a4093768cd581ce9e67760562f013a`.
- Run #742 (`47275754880`) is now running against the correction. Run #740 is failed; no APK/build verification is claimed.


## CI run #742 — unit-test source failure and correction
- Kotlin production APK compilation succeeded; the unit-test Kotlin compilation failed in `ResearchWorkspaceStoreTest.kt`.
- Two patcher defects: the inserted tests used `assertFalse` without importing it, and the new replacement test referenced a nonexistent `sampleSnapshot()` helper.
- Corrected the patcher to add the `assertFalse` import and construct the existing snapshot inline. The validator now checks both and rejects the stale helper reference.
- Fix commits: patcher `df01310da21e4361202fe0e3258e9bac09ede338` / newline correction `8e6ac03b3b10b8ccec2d9555e277e8b820f6e638`; validator `47c78da522ba11d81b9b35b4e326314d4ba36e05`.
- Run #745 (`47276479032`) is pending against the fixes. Run #742 failed unit-test compilation; CodeQL/Lint were skipped. No full CI pass is claimed.


## CI run #745 — patcher and validator passed
The corrected Build233 patcher and validator have both passed. Run `47276479032` is advancing to the Android build/unit-test stage. No compile/test result yet.


## Run #745 diagnosis and correction — December 4

The diagnostic ZIP and JUnit XML were inspected directly. The APK compiled, but two restore tests failed at the successful-restore assertions. Root cause: `ResearchWorkspacePortableBackup.encode()` embeds a fresh `exportedAt` timestamp on every serialization. `restoreFromBackup()` compared two independently encoded JSON envelopes byte-for-byte, so a correct restored workspace always appeared different. The same defect caused both the fresh-destination restore and explicit-replacement test to fail.

Correction committed:
- Patcher commit `5f60ae68378ce01d935f5b3813774e5ca054884a`: compare normalized `ResearchWorkspaceSnapshot` records after read-back, not timestamped transport JSON.
- Validator commit `8de1ba5c13d40a0baf550bf7b5d3ee5dc6f4b9c6`: require normalized-record read-back verification.
- This preserves the actual integrity check over projects/tasks/evidence while correctly ignoring the transport envelope's changing export timestamp.

Run #745 remains failed (289 tests; 2 restore tests failed on retries). The new commits should trigger the next CI run. No passing Build233 APK is claimed until the new run completes.


## CI run #747 — corrected restore verification under test

- Patcher and validator passed after correcting a deterministic read-back bug.
- The cause in run #745 was confirmed from JUnit XML: portable JSON embeds a new exportedAt timestamp, so comparing two serialized envelopes made a valid restored snapshot fail equality.
- The fix compares normalized ResearchWorkspaceSnapshot records after read-back, preserving the projects/tasks/evidence integrity check while excluding transport timestamps.
- Run #747 (47295491725) has passed all Build220–228 patchers, Build233 patcher/validator, CodeQL initialization, Java/Gradle setup and source capture. Android build/unit tests are currently running.
- No Build233 full CI pass or verified APK yet. Await unit tests, CodeQL, Android Lint and artifact verification.


## Run #747 — Android build and unit tests passed

The corrected portable-workspace restore implementation now passes Android compilation and the full unit-test task. The workflow has advanced to CodeQL; Android Lint and final APK/source/diagnostics artifact verification are still pending. This is not yet a full CI pass.
