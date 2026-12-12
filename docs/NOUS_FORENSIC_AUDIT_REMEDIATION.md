# NOUS Forensic Audit — Remediation Register

**Source:** User-uploaded *NOUS Forensic Code and GitHub Audit.md* (audit of main commit `8e55ac3ed4d22be073891e35b7aa8b18297fa292`, dated 2026-12-12).
**Remediation branch:** `security/audit-remediation-p0`
**Current main:** unchanged by this branch.
**Rule:** This register distinguishes code committed on a PR branch from verified tests, merged changes, repository settings, and owner/device actions.

## P0 remediation status

| Audit ID | Required action | Current disposition |
|---|---|---|
| S1 | Fail closed on unreadable credentials | Implemented on this branch: Keystore setup throws; encrypted provider/linked-account blobs are authenticated/decoded or raise `SecureVaultReadException`; no silent empty fallback when a record exists; save refuses to overwrite unreadable existing ciphertext; legacy cleanup follows verified encrypted write. MainActivity pauses automatic restore after a vault read failure. Regression tests added. Awaiting exact-head CI and call-site review. |
| CI1 | CI must use the repository Gradle bootstrap | Implemented on this branch: build workflow now calls `bash ./gradlew`; external Gradle setup action removed. Bootstrap requires HTTPS Gradle distribution URL, a 64-hex SHA-256, verifies the archive, and rejects traversal/symlink/oversized ZIP members. Awaiting CI. |
| G1 | Reduce token/secrets blast radius | Workflow-level contents permissions are read-only in Android build; Penpot auto-publish write job removed. Repository default token permissions, allowed-actions policy, secret deletion, and release environment protection require repository Settings/API capabilities not exposed by the connected GitHub actions in this session. These are NOT marked complete. |
| G1 / auto-commit | Stop workflow committing generated plugin output to main | Implemented on this branch: removed Penpot `publish` job; validated plugin remains an uploaded artifact. Awaiting workflow CI. |
| CI2 | Require checks, dismiss stale reviews, require conversation resolution | Not changeable with available GitHub repository-settings action. Must be configured in repository Settings; main remains unprotected/unverified until confirmed. |
| CI2 | Stop merging before checks complete | Policy and PR template added; technical enforcement awaits branch-protection settings. |
| CI4 | Scan generated SBOM and dependencies | Dependabot Gradle and GitHub Actions update configuration added. OSV/SBOM scan workflow remains pending; current SBOM generation alone is not a vulnerability scan. |
| G2 | Governance files | Added SECURITY.md, CONTRIBUTING.md, CODEOWNERS, PR template, bug/security issue templates, and Dependabot. Licence intentionally pending owner choice. |
| S5 | Require SHA-256 before update installation | Implemented on this branch: download path requires a valid published digest and rejects digest absence/mismatch before installer launch. Tests added for missing digest and valid digest. Awaiting CI. |
| S6 | Consolidate competing vault PRs | New current-main remediation branch created to port the minimum fail-closed behavior without importing stale/conflicting ancestry. PR #146/#149/#150 remain open pending comparison of their distinct recovery features and review findings; do not merge them blindly. |

## P1 / P2 remediation status

| Audit ID | Required action | Current disposition |
|---|---|---|
| C1 | Split 11k-line MainActivity and 1.4k-line SecureKeyVault | Not yet started. Must follow the credential state-machine fix and be split into independently tested extractions. |
| S2 | Resolve Play Store vs sideload distribution | Decision required. Current permissions enable explicit phone/SMS, accessibility and install/update capabilities. Removing them would materially change NOUS. No capability removed in this remediation. |
| S3 | Test PhoneCommandExecutor and accessibility automation | Pending. Vault regression coverage added; characterization tests for SMS/call confirmation, accessibility allowlist and denial paths still required. |
| S4 | Consolidate owner gate authority | Pending. OwnerDataAccessGate, MainActivity state and OwnerAccessController require a separate state-machine refactor and regression plan. |
| CI3 | Replace literal source-text gates with behavior-oriented checks | Pending. Existing verifier tripwires still need review and replacement. |
| CI4 | SBOM scan / dependency review / CodeQL | Dependabot added. Scanner and CodeQL workflows still pending exact action pinning and CI. |
| G2 | Add licence | Pending explicit owner selection (MIT, Apache-2.0, GPL-3.0 or another licence). |
| G3 | Branch/PR sprawl | Inventory and comparison required. No branch deletion action is exposed; preserve branches until merged, referenced, or explicitly approved for deletion. |
| P1 | Consolidate OkHttp/Ktor and add dependency verification/catalog | Pending; inspect MCP SDK transport requirements before removing a stack. |
| P2 | Narrow R8 keep rules, optimize images, reconsider largeHeap | Pending; require minified APK and physical ARM64 regression evidence. |
| P2 | Add releases/tags with APK and SBOM evidence | Pending. No tag/release should be fabricated from the Build376 APK; package metadata and exact source must first be corrected by a reviewed release PR. |

## Current branch implementation commits

- Fail-closed vault: `0df29a1bba32a9e4dc7da96e993d765c60448641`
- Vault regression tests: `9cce1db4f7852e1c7f41eb4d01dc726663d140c8`
- MainActivity restore pause: `964441d1a3b65e024c5caa5e5c1a17dbdddaa560`
- Repository Gradle bootstrap in CI: `067e1cab96b075d74803ea926cbd61c5eb3f7c04`
- Penpot auto-publish removal: `6c0effc7592ca8aef01fabe81e48df944f3c20bd`
- Gradle ZIP extraction hardening: `9faf75a26af5135008f1ac5d7d16e9a18ab7df05`
- Update digest enforcement: `22b5caac6a407a4c8d73856f786fe573d12be237`
- Update digest tests: `0d4fb1958cb45ef49a392002164eacf34f1dd938`
- Governance files added: SECURITY.md, CONTRIBUTING.md, CODEOWNERS, PR template, issue templates, Dependabot.

## Required verification before merge

1. Exact-head Full/Lite unit tests, lint, R8, APK assembly and size checks.
2. Test encrypted provider keys and linked accounts: no record returns empty only when truly absent; unreadable ciphertext and Keystore initialization failure throw; old ciphertext remains unchanged; migration only removes legacy values after verified write.
3. Test MainActivity startup with corrupt vault: no automatic backup restore, no credential overwrite, visible owner-facing error.
4. Test update manifest with valid, missing, malformed and mismatching SHA-256; confirm installer is never launched without a matching digest.
5. Test repository Gradle bootstrap against the pinned distribution and malicious ZIP fixtures (path traversal, symlink, excessive members/size).
6. Verify Penpot workflow no longer has contents:write or git push.
7. Resolve all review threads, inspect full diff, rebase/compare with current main, and rerun CI on final head.
8. Configure repository branch protection, default token permissions, action allowlist, secret scopes, and release environment in GitHub Settings; verify with repository API/UI. This branch cannot complete those settings itself.
9. Do not merge until all gates above pass. Do not claim hack-proof security.

## Known limitations of the source audit

The uploaded audit explicitly states it did not run builds/tests/emulator, inspect APK binaries, scan CVEs, or review all ~250 unmerged branch diffs. Those remain separate verification tasks; this remediation register does not retroactively claim those checks were performed.

## Follow-up review correction — update digest cache and preflight

- **Date:** 2026-12-12 UTC
- **Branch/commit:** `security/audit-remediation-p0` / `416a7f2d303d8e7a073f6dde28142f1c8113906d` (tests: `4f5ff06c5debb3f5d476c7e9c070b8226fa7b75d`)
- **Finding:** a later manifest without a valid digest could leave a previously cached digest for the same URL; whitespace-padded manifest URLs could use a different cache key than the trimmed download URL; and a missing digest was rejected only after the APK had been downloaded.
- **Change:** digest-cache keys are trimmed, invalid/missing digests revoke a cached entry, parsed APK URLs are normalized, and the required digest is resolved before progress reporting, disk writes or network I/O.
- **Regression coverage:** a valid digest followed by a no-digest manifest for the same URL must fail lookup; a padded URL must resolve under the normalized key.
- **Verification:** exact-head Full/Lite CI is pending for the resulting head; no install/device acceptance is claimed.
- **Rollback:** revert the two code/test commits together.

## Follow-up review correction — keep failed vault reads non-writable

- **Date:** 2026-12-12 UTC
- **Branch/commit:** `security/audit-remediation-p0` / `0dac22663f13e9a7e72e129c4ce8c8ecaea32b40` (vault API: `6de1d5550165df4d2729f8b438505c3e71553a18`; tests: `b46d4c690213882bf9722ef3183ddc2ba3b34933`)
- **Finding:** a failed provider-key or linked-account startup read could be represented in the UI as an empty map. Ordinary Settings or App Factory writes could then replace authenticated or legacy data; automatic restore also must not run after a failed read.
- **Change:** provider-key and linked-account read failures are tracked independently. Ordinary writes pass a startup-failure guard and are refused for the affected domain. App Factory writes use the same guard. Automatic launch restore is gated on both domains loading successfully.
- **Recovery exception:** only the authenticated, owner-selected System Backup restore path may replace an unreadable domain. Before it does so, the authenticated backup must contain at least one record for each unreadable credential domain. The restore-specific writer bypasses authentication of the old unreadable ciphertext only for that explicit recovery path; normal saves continue to authenticate existing ciphertext and preserve intentional deletion after a successful read.
- **Regression coverage:** ordinary writes rejected after startup read failure; verified restore exception allowed; empty backup cannot replace unreadable credential domains; each failed domain must have corresponding backup data.
- **Verification:** exact-head Full/Lite CI and independent review are required; physical ARM64/Keystore validation remains outstanding.
- **Rollback:** revert the MainActivity, SecureKeyVault and test commits together. Do not revert the original fail-closed read changes independently.

## Explicit vault retry and exact-head CI correction

- **Date:** 2026-12-12 UTC
- **Commit:** `c5357f3518307247a046eebed21921367a16a383`
- **Review follow-up:** Settings now exposes a Retry action. It independently re-reads provider keys and linked accounts, refreshes the in-memory snapshots, and clears each write barrier only when that domain authenticates and parses successfully. If either domain remains unreadable, its ordinary write barrier remains active. The authenticated backup recovery route remains the separate recovery path.
- **CI diagnosis:** exact-head run `49015650370` failed during Kotlin compilation because the App Factory save callback referenced the Activity-local `providerKeysReadFailure` from inside `NousApp`, where it was out of scope. This was a compile-time scope error, not a vault test failure.
- **Correction:** commit `37f804d85616bdc1d39c459d90c6b0135e027f3a` passes an explicit `isProviderKeysVaultReadable` callback into `NousApp`. The explicit Retry UI was then added in `c5357f3518307247a046eebed21921367a16a383`.
- **Verification:** a fresh exact-head Android CI run is required for the current head; no APK from the failed run is valid.
- **Rollback:** revert the explicit Retry and callback commits together if the UI behavior is not accepted; keep the write guard and authenticated-recovery boundary intact.

## Follow-up security stream — atomic OpenRouter OAuth and recoverable snapshots

- **Date:** 2026-12-12 UTC
- **Branch:** `security/openrouter-oauth-atomic-persistence` (stacked on `security/audit-remediation-p0`; PR #156 must merge first)
- **Source reconciliation:** the unique recovery/atomicity work from PR #150 was ported selectively. PR #150 itself is not to be merged independently because its base predates Build376 and its MainActivity contains older UI state.
- **Vault implementation:** `SecureKeyVault.kt` now uses an encrypted `AtomicFile` journal for OpenRouter OAuth credentials. It writes a PREPARED record containing the previous and new encrypted key/account blobs before the shared-preferences transaction, commits both encrypted domains together, reads both back and authenticates them, then marks the journal COMMITTED. On interruption or failed verification, startup recovery restores the previous pair; if rollback cannot be verified, the journal remains and credential reads/writes stay blocked.
- **OAuth UI:** the minted OpenRouter key and PKCE completion record are not published to Compose state until the atomic credential-pair save succeeds. A failed save leaves the prior in-memory pair active and reports that the new session was not activated.
- **Migration recovery:** startup and explicit Retry now use provider-key and linked-account snapshots. If legacy migration fails after authenticated encrypted data was read, the readable values remain available in memory while the affected write barrier remains active. This closes the residual Plan 001 behavior without weakening fail-closed handling.
- **Backup safety:** encrypted backup export is refused while credential-vault recovery or the OAuth transaction journal is incomplete.
- **Regression coverage:** valid key + authenticated PKCE pair required; failed OAuth commit restores the previous pair; incomplete rollback retains the journal and blocks snapshot publication until startup recovery succeeds; malformed legacy migration preserves authenticated encrypted keys; backup export is blocked while recovery is incomplete.
- **Key commits:** vault journal/snapshot implementation `54a35cba9094e3c6a4cf6fd1568ee6f672976108`; regression suite `cc10d6f0a837d0da7e32b3bd4aa5f48b426ff4ad`; MainActivity atomic activation and backup gate `5b97e4c69d54ba8ab0b30d9df50ab3b0571cbd96`; Retry barrier refresh `09fe7303a47d680545696376536f51d85745753f`.
- **Verification:** exact-head Full/Lite CI and independent review are required. No physical ARM64/Keystore acceptance is claimed.
- **Rollback:** revert the follow-up branch's Activity, vault, test and documentation commits together. Do not remove the transaction journal while a PREPARED record may exist.

### OAuth journal input bound

The encrypted OAuth transaction journal is capped at 512 KiB on both write and recovery. Recovery checks the base, `.bak` and `.new` candidates before calling `AtomicFile.readFully()`; an oversized, empty or incomplete journal fails closed and leaves credential loading blocked. Regression coverage creates an oversized journal and verifies rejection before decryption.

### System-restore rollback health gate

The follow-up also consumes `SystemRestoreRecoveryResult` instead of discarding the old nullable notice. An incomplete or unreadable restore rollback journal now blocks legacy migration and conversation-list loading, Settings/App Factory credential writes, OAuth activation, backup export and starting another restore. The owner can use Settings → Retry to attempt recovery; successful recovery refreshes credential snapshots, while an incomplete rollback keeps the write barrier and hides potentially inconsistent conversation state. The rollback-failure path is recorded separately from ordinary credential-read failures.

### Integration sequencing

PR #163 is a draft stacked on the exact PR #156 source head. Its temporary base is `main` solely to force combined exact-head Android validation while #156 is still open; it must not be merged before #156. After #156 is merged and main contains the P0 write barrier/update-integrity fixes, re-evaluate the diff, update the base to main if needed, and require a fresh exact-head run.
