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
- **Rollback:** if the Retry UI is not accepted, revert only `c5357f3518307247a046eebed21921367a16a383`. Keep `37f804d85616bdc1d39c459d90c6b0135e027f3a`; reverting it restores the out-of-scope `providerKeysReadFailure` reference in `NousApp` and breaks compilation. Keep the write guard and authenticated-recovery boundary intact.


## Supply-chain scan correction — patched Guava and JSON-java

- **Date:** 2026-12-12 UTC
- **Branch:** `security/audit-remediation-p0`
- **Finding:** exact-head Android CI run #2795 completed Full/Lite unit tests, lint, R8, APK assembly, size checks, and CycloneDX SBOM generation, but the OSV SBOM scan returned exit code 1. The retained diagnostic artifact #16635910967 identifies two vulnerable Maven components:
  - `com.google.guava:guava:32.0.1-android` — GHSA-xxph-c9ww-hj94 / CVE-2026-102554, severity 8.2 (High). The issue is unbounded allocation during native deserialization. The publisher's patched Android artifact is `33.7.2-android`.
  - `org.json:json:20240303` — GHSA-ghc9-756g-vrcv / CVE-2026-59171, severity 5.9 (Moderate). The issue is unbounded numeric token processing; the patched release is `20260719`.
- **Dependency paths:** the vulnerable Guava Android artifact is transitive through AndroidX AppFunctions / coroutines integration; JSON-java is explicitly declared in the app's test dependencies. The SBOM contains a separate patched Guava JRE artifact, but that does not remove the vulnerable Android artifact from the inventory.
- **Correction:** add a direct Android Guava dependency at `33.7.2-android` so Gradle conflict resolution selects the patched Android line, and update JSON-java to `20260719`. Do not suppress the OSV findings or remove the scan gate.
- **Verification required:** inspect the next SBOM to confirm no Guava version below 33.7.2 and no JSON-java below 20260719 remain in any shipped/test configuration; require OSV scan success, then rerun exact-head Full/Lite tests, lint, R8, size budgets and artifact checks.
- **Sources:** [Google Guava advisory](https://github.com/google/guava/security/advisories/GHSA-xxph-c9ww-hj94), [Guava 33.7.2 release](https://github.com/google/guava/releases/tag/v33.7.2), [JSON-java advisory](https://github.com/stleary/JSON-java/security/advisories/GHSA-ghc9-756g-vrcv), [JSON-java 20260719 release](https://github.com/stleary/JSON-java/releases/tag/20260719).
- **Device acceptance:** pending; dependency remediation is not a substitute for physical ARM64 testing.


## Follow-up review remediation — authenticated restore boundaries

- **Date:** 2026-12-12 UTC
- **Branch:** `security/audit-remediation-p0`
- **Finding:** a verified restore could merge current UI credentials into an authenticated backup before checking whether the backup itself contained records for an unreadable vault domain. An empty backup could therefore appear non-empty and replace unreadable ciphertext with data not supplied by the backup.
- **Correction:** check provider-key and linked-account record counts directly from the decrypted backup before mutating UI state. A failed domain can be recovered only when its corresponding authenticated backup section contains records. Keep the transaction rollback active if validation fails.
- **Finding:** legacy camelCase linked-account preference aliases could bypass a snake_case-only blocklist when generic settings were restored.
- **Correction:** make preference-key blocking case-insensitive and reject linked-account/provider identity aliases. The generic top-level settings importer now uses the same allow/block policy as workspace preference restore; linked accounts are restored only from the explicit Credentials category's authenticated linked-account section.
- **Recovery UI:** moved the unhealthy-vault warning and Retry action below the Settings header so Save & Exit remains visible. Retry now refreshes the App Factory token draft from the successfully reloaded credential snapshot.
- **Regression coverage:** added tests for snake_case, camelCase, encrypted linked-account aliases, owner-lock key casing, and an allowed ordinary setting.
- **Rollback documentation:** corrected the rollback instruction to retain the callback commit required for compilation.
- **Verification:** fresh exact-head Full/Lite unit tests, lint, R8, APK size checks, SBOM and OSV scan required. Previous run #2808 validates only the prior branch head and does not validate these follow-up changes.
- **Device acceptance:** pending, including vault retry, backup restore with empty credential domains, linked-account category exclusion, and App Factory token preservation.


## Restore rollback read-barrier preservation — 2026-12-12

- **Finding:** the restore transaction restored the UI snapshot after a failure but did not restore the pre-restore provider-key and linked-account read-failure flags. If a verified restore had temporarily cleared those flags and a later transaction step failed, the rollback could restore the old encrypted preferences while leaving the UI believing both domains were readable.
- **Correction:** capture provider-key and linked-account readability before the restore starts. After rollback, restore those prior flags. If rollback cannot verify `aether_settings`, the restore terminal marker, or journal cleanup, mark both credential domains unreadable and keep their write barriers active. A conversation-history-only rollback failure does not unnecessarily invalidate credential stores.
- **Implementation:** `SecureKeyVault.credentialReadFailureStateAfterRestoreRollback` is a pure policy helper; MainActivity applies the result through an explicit callback to the Activity-owned vault failure state.
- **Regression tests:** successful rollback preserves the previous per-domain read state; incomplete settings rollback reactivates both barriers; unrelated conversation rollback preserves a healthy credential state.
- **Dependency verification:** Android CI #2808 passed on prior PR #156 head `9d8af32aace3916721eca29800dd9e8593268ab7`. Its 285-component SBOM includes Guava `33.7.2-android` / `33.7.2-jre` and JSON-java `20260719`; OSV returned zero findings. This proves dependency remediation only for that head.
- **Exact-head verification:** the current PR branch now contains the restore read-barrier correction plus current main. Run Full/Lite unit tests, lint, R8, APK size, SBOM/OSV and process-death/restore checks on the new exact head before merge.
- **Device acceptance:** pending; explicitly test failure after credentials are written but before the restore journal commits, then verify both encrypted credential domains remain protected and Retry reloads the restored state.


## Final P0 merge-gate follow-ups — 2026-12-12

- **Credential save propagation:** the Settings save callback now returns whether both secure credential domains and the noncredential settings commit succeeded. Save & Exit and OpenRouter OAuth no longer report success or close the screen after a rejected credential save. Backup restore treats a failed selected-domain save as a transaction failure.
- **Restore terminal state:** a successful rollback writes the durable `ROLLED_BACK` marker before cleanup. Credential reload first attempts pending recovery and remains blocked while a nonterminal journal exists.
- **Restore verification:** after restore, the complete parsed linked-account map (including labels and metadata) must equal the selected merged backup map. The App Factory token draft is refreshed only after successful verification.
- **Retry preservation:** retry reloads only the credential domain that was unreadable; unsaved edits in an already healthy domain are retained.
- **Legacy migration interruption:** encrypted provider/account replacement and an authoritative-replacement marker are now committed together. If legacy plaintext cleanup is interrupted, loaders ignore stale legacy records rather than resurrecting keys/accounts intentionally omitted from the encrypted replacement.
- **Direct APK update UX:** the Install Upgrade control is disabled unless the latest check reports a newer version and the exact download URL has a valid cached published SHA-256 digest. Editing or clearing the URL clears eligibility. Digestless direct APKs and manifests without a valid digest cannot enable installation; the installer retains its independent pre-download digest check. The UI explains the missing digest and directs the owner to publish a versioned manifest with a valid digest or use a GitHub Release asset.
- **Verification:** PR #166 exact-head Android CI run #2926 / 49036589897 is pending at the time of this update; continuity #25 / 49036589903 and Penpot #126 / 49036589972 are running. Do not merge or deliver an APK until the final exact-head checks complete successfully.


## Retry and selective restore follow-up — 2026-12-12

- **Retry failure handling:** the credential-vault Retry button now catches recovery rejection at the UI boundary, displays the failure, preserves provider/linked-account drafts, and does not clear write barriers. Reloaded state is published only after the callback completes.
- **Settings-only restore:** the settings save callback now accepts an explicit credential-write selection. Restore skips provider-key and linked-account writes when Credentials is unselected, while a selected credential-domain write failure remains fatal to the restore transaction. Ordinary Settings Save and OpenRouter OAuth continue to request credential persistence.
- **Verification:** exact-head Android CI run #2929 / 49039437343 was triggered for the code changes; continuity #27 / 49039437291 passed. Final-head checks remain required after this documentation update. Android 16+ device acceptance and physical ARM64 restore/retry checks remain pending.
- **GUI polish:** chat header now has a restrained gradient/glass edge and a low-amplitude 2.4-second breathing halo behind the existing logo mark. This is decorative only and does not change navigation or task behavior. Reduced-motion preference handling remains a follow-up before treating animation accessibility as complete.

- **Install-control follow-up implemented:** commit `5c86e2dc2e70ff15ca8afb6236631355e046099b` binds the Install Upgrade enabled state to `isUpdateAvailable` plus `requirePublishedHash(downloadUrl)`, and clears eligibility when the URL changes. Exact-head CI must validate this path.

## December 12 final review follow-ups — backup authority, migration and App Factory commit boundary

- **Portable backup authority metadata:** both provider and linked-account replacement-authority markers are now explicitly blocked by the restorable preference-key policy. Workspace preference export now uses the same allowlist helper as import, so device-local migration authority cannot be copied into another device or forged through an authenticated Settings payload.
- **Malformed legacy linked accounts:** migration now has a tolerant merge path that validates each legacy record independently. If an encrypted collection authenticates, malformed or mismatched unshadowed legacy residue is retained untouched and does not take the authenticated collection offline. If no encrypted collection exists, malformed legacy-only data remains fail-closed. Regression tests cover malformed legacy residue while preserving encrypted values and labels.
- **App Factory draft publication:** the imported GitHub Factory token is no longer published to the in-memory draft before the restore transaction commits. The draft updates only after the durable COMMITTED marker and rollback snapshot cleanup, preventing an aborted restore from leaving an uncommitted token active in the current session.
- **GUI refinement:** active chat header has a full rounded 22dp silhouette, a restrained 2.8-second logo halo, two tiny glints and a static treatment when Android system animations are disabled. Composer and assistant response surfaces have softer radii and low-alpha gradient edge highlights; no new dependencies were added.
- **Exact implementation commits:** vault migration ac98232bb9823e6f7a2805482cb5eb1b3b67ddd7 / c73725240fa2ddfb449ba6449517ce30b8c44387; restore commit boundary 5500c0651590b3a600e93e6130ac749bad9d728f; regression tests c43737a3054176459a72b1b5797c871ca551ab59 / f8500ccd6499e285013566941be12ecfc4ec2642; GUI header 00f3bae4ed988b820484efb9ca9e3c7ecac7ca0f; composer/reply surfaces 7c50b0a807f1cf8ebbd7c638aae3d45711d9ecad.
- **Validation:** continuity #42 / 49040254412 passed and Penpot #143 / 49040254437 passed on earlier head 00f3bae4ed988b820484efb9ca9e3c7ecac7ca0f. Android CI #2944 / 49040254670 is still running on that earlier head; it does not include the latest composer/reply surface commit or this documentation. Current PR head must receive fresh exact-head CI before merge.
- **Device acceptance:** pending. Explicitly verify settings-only restore with unreadable credential vaults, selected credential restore read-back, malformed legacy account migration, App Factory token rollback/commit, UI motion disabled, TalkBack and frame stability.


## Delivery and security follow-up — 2026-12-13 UTC

**Current candidate head:** `fbc28518870ec37262830670446c9e6c46c94e53` on PR #171. Main remains `d4e5adbcf14ac20e2be0045ac2134fd35b4acea0`; this is not integrated yet.

### Verified code changes in this update
- Release automation now rejects successful workflow runs unless the source event is a same-repository `push` to `main`. This closes the fork PR named `main` path that could otherwise feed untrusted APKs into a privileged `workflow_run` release job.
- Manual release dispatch is restricted to the `main` ref and resolves a successful Android CI push for that exact SHA. It reuses that run's APKs, committed source archive and supply-chain/SBOM evidence; it no longer provides a reduced validation route that skips R8/SBOM/OSV.
- Existing tag target SHA is checked independently of release existence. A stale/mismatched tag is rejected before assets are uploaded.
- Release assets now include source archive and checksum, build manifest, CycloneDX SBOM, supply-chain build evidence and evidence checksums alongside Full/Lite APKs and APK signature/checksum evidence.
- HTML active-content stripping now validates full tag-name boundaries during token search. Prefix lookalikes such as `<script-widget>` and false closing prefixes such as `</scripture>` no longer corrupt readable text or terminate script removal. Regression tests cover both.

### Exact-head validation
Five workflows were queued on this precise head: Android CI #3010 (49051533439), Agent Continuity #85 (49051533465), Penpot #186 (49051533404), process-death #293 (49051533411), and release validation #20 (49051533427). They were in progress when this handoff was written; do not infer success from earlier Build378 heads.

### Merge gates still open
PR #171 is mergeable at Git level but GitHub reports merge state `blocked`. The older CodeRabbit CHANGES_REQUESTED review is on a superseded SHA; latest comments have been examined and valid HTML/release findings fixed, but a fresh review is required. Do not dismiss old review state until all its findings are dispositioned and owner authorization is clear. Branch protection is not verified: the connected integration returns 403 for protection reads. Do not claim the protection settings were changed. Physical-device acceptance and Dropbox archival of exact merged-main artifacts remain outstanding.


## Further review remediation — 2026-12-13 UTC

The latest exact source before this ledger refresh is `f3a52769aac7fac8978bdf363e8bb096ec757291` (PR #171, 156 commits ahead of main, zero behind). Main remains `d4e5adbcf14ac20e2be0045ac2134fd35b4acea0`.

- AppFunctions availability state now stores the deny flag and generation under one synchronized transition. A new request denies first; a successful enable can clear the deny state only while its generation is current, and the durable commit runs on Dispatchers.IO. Added a concurrent stale-enable-versus-disable regression test.
- Ordinary provider-key and linked-account writes now fail closed while an unresolved restore journal can replay old preferences. The authenticated restore path can write during its own transaction; tests cover both paths and terminal-journal recovery.
- MainActivity credential-read callbacks now report actual vault read failures only; unresolved journal state remains a separate overall health condition. This avoids rejecting a valid authenticated backup merely because a rollback journal is active during the restore itself.
- Android CI path filters no longer rebuild Full/Lite APKs for documentation-only changes. The continuity workflow remains responsible for docs/ledger validation.
- The source verifier now requires the ChatTabContent invocation inside the Chat destination, not just a declaration anywhere in MainActivity. A standalone regression test is run by Android CI.

### Exact-head checks
At the time of this update, Android CI #3014 (49051807623) and process-death #297 (49051807648) were pending; Penpot #190 (49051807664) was in progress; release validation #24 (49051807625) passed. Continuity #89 failed because the state ledger used an unsupported status string; the allowed value `INTEGRATION_CANDIDATE_CHECKS_RUNNING` is now recorded and must be rechecked on the refreshed ledger commit. Do not use stale run results as exact-head evidence.

The PR is still GitHub-blocked. CodeRabbit findings have been checked against current source, but fresh review and owner-admin branch protection verification remain outstanding. No branch deletion, review dismissal, protection bypass or main merge is claimed in this checkpoint.
