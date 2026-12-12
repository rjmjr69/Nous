# CURRENT CHECKPOINT — December 12, 2026 (Build370 secure vault failure semantics)

**Main:** `df31d810cff13178ae3494082b215d747e786321` (Build368 merged; Build352 Lifecycle and Build355 Ktor updates merged).  
**Latest application build:** Build365, Android 1.10.322 / versionCode 335. Builds367–370 are security/CI maintenance; no new app version or release APK is claimed.  
**Merged:** PR #143 Build367 DNS hardening; PR #144 Build368 workflow cleanup; PR #124 Build352 Lifecycle 2.11.1 + Compose resource lint correction; PR #127 Build355 Ktor 3.6.2.  
**Open:** PR #145 Build369 extends process-death workflow triggers to SecureKeyVault, durable idempotency/job/checkpoint stores and related tests. Exact-head Android CI and emulator process-death checks are running.  
**Dependency follow-ups:** PR #125 Build353 Compose BOM 2025.06.01 and PR #126 Build354 Activity/Core KTX are ready for integration after process-death retry; initial failures were emulator/package-manager infrastructure failures before assertions. PR #128 Tink/R8 and #129 minimal GUI remain device-acceptance gated; #129 has a MainActivity conflict after Build352 and requires a clean selective port.  
**Build370 security finding:** SecureKeyVault previously returned empty/default credential data when Android Keystore initialization or authenticated decryption failed. Build370 changes reads to fail closed, preserve original ciphertext, prevent overwriting unreadable existing ciphertext, and pause launch auto-restore when credential reads fail. Unit regression tests cover authenticated decryption failures and malformed payloads.  
**Device gates:** physical ARM64 verification of DNS-safe custom LAN/localhost endpoints, minified Tink AES-GCM/key recovery, and minimal GUI acceptance. No production signing or release has occurred.

# CURRENT CHECKPOINT — December 12, 2026 (Build368 workflow cleanup; Build367 merged)

**Current main:** `0a02749827022ac1c217cc0121b3a3da07168f72`  
**Latest app build:** Build365; Android 1.10.322 / versionCode 335.  
**Build365 validation:** Full/Lite tests, Android Lint, R8, APK assembly, SBOM, supply-chain evidence and process-death recovery passed. Lite APK 28,054,882 bytes (SHA-256 `330ffc5fd6d6fc0d7342cc2a0a82041fa3570460a9877a0e7187ed4d208d70b2`), 1,305,246 bytes below the 29,360,128-byte budget. Full APK 50,884,868 bytes (SHA-256 `31ed04877975a32510c1e8ee3a1362186758b5278b6c064e7b121602d83ff134`), below 57,671,680 bytes. GitHub APK artifact ID 16598446868; source 16597543776; diagnostics 16597309174; supply-chain 16596949653 (run #48929901822).

## Current GitHub state
- Fresh branch inventory: **253 branches**. Prefix counts: feature 125, security 39, integration 22, docs 19, ui 8, deps 7, test 7, unprefixed 5, fix 4, privacy 3, release 3, research 3, chore 3, archive 2, agent 1, design 1, migration 1.
- Documentation PRs #137–#142 are merged; Build365 test-only PR #140 merged; Build367 security PR #143 merged as `0a02749827022ac1c217cc0121b3a3da07168f72`. No feature PR merged.
- Build367 adds connection-time DNS answer validation to OpenAI-compatible provider requests. Hostnames resolving to private/reserved/mixed address sets are rejected; explicit custom private IP literals and narrow localhost/loopback use remain available; proxy-side DNS bypass is disabled; redirects remain disabled. Regression tests and process-death tests passed.
- Build367 exact-head Android CI #48950057769 and process-death #48950057751 passed. Lite APK 28,054,882 bytes (SHA-256 `1d42c9e52deca10e056cfe3b8086499d197c111c0d202e066d1eb272cde08f13`); Full APK 50,884,868 bytes (SHA-256 `20fb286ed78768629c8c3048189b9be9e0ef56553995f61b1a33f388333d66fa`). No app version bump or new permissions.
- Six feature PRs #124–#129 remain open drafts. Their branches were zero-behind after Build366; Build367 merged afterward, so they are now one commit behind until final resynchronization after Build368.
- #124 Lifecycle: Android CI #48949505797 passed; process-death #48949505782 failed before test script due ADB exit 224 / settings Broken pipe. #126 Activity/Core: Android CI #48949528720 passed; process-death #48949528757 had the same emulator setup failure. These are infrastructure failures, not app test failures; Build368 narrows emulator triggers and failed checks should be rerun after the queue clears.
- #125 Compose BOM 2026.12.00 failed Lite size at 31,344,013 bytes (+1,983,885); DEX grew 3,198,920 bytes. Current candidate is BOM 2025.06.01; CI #48950871845 and process-death #48950871830 are running. Do not merge unless Lite <= 29,360,128 bytes.
- #127 Ktor CI/process-death passed (#48949540806/#48949540762). #128 Tink CI/process-death passed (#48949552567/#48949552585). #129 minimal GUI CI/process-death passed (#48949567669/#48949567636). Physical ARM64 acceptance remains for all relevant feature areas.
- Build368 PR #144 simplifies Android CI triggers, pins process-death/Penpot actions, narrows emulator checks to agent/grant recovery paths and restricts Penpot Pages publishing to main pushes. Latest final-head checks: Android CI #48951127377, process-death #48951127432, Penpot #48951127353 running.

## Dropbox artifact state
- Dropbox Paper roadmap, master handoff, build history and project map have Build366/367/368 updates.
- Latest verified Dropbox APK archive remains Build280 Full/Lite run1178. Build365/367 artifacts are verified on GitHub Actions but not yet verified in Dropbox; do not claim otherwise.

# CURRENT CHECKPOINT — December 12, 2026 (Build368 workflow cleanup)

**Current main:** `12cb099a903089acd71c57bee85b041938cf406b`  
**Latest app build:** Build365; Android 1.10.322 / versionCode 335.  
**Build365 validation:** Full/Lite tests, Android Lint, R8, APK assembly, SBOM, supply-chain evidence and process-death recovery passed. Lite APK 28,054,882 bytes (SHA-256 `330ffc5fd6d6fc0d7342cc2a0a82041fa3570460a9877a0e7187ed4d208d70b2`), 1,305,246 bytes below the 29,360,128-byte budget. Full APK 50,884,868 bytes (SHA-256 `31ed04877975a32510c1e8ee3a1362186758b5278b6c064e7b121602d83ff134`), below 57,671,680 bytes. GitHub APK artifact ID 16598446868; source 16597543776; diagnostics 16597309174; supply-chain 16596949653 (run #48929901822).

## Current GitHub state
- Fresh branch inventory: **253 branches**. Prefix counts: feature 125, security 39, integration 22, docs 19, ui 8, deps 7, test 7, unprefixed 5, fix 4, privacy 3, release 3, research 3, chore 3, archive 2, agent 1, design 1, migration 1.
- Documentation PRs #137–#142 are merged; Build365 test-only PR #140 merged. No feature PR merged.
- Six feature PRs #124–#129 remain open drafts, each has current main as an actual ancestor and was 0 commits behind before this documentation PR. Current branch heads: #124 `3b8b13ba09ba796cfe9c3522f95e3b94b7275de6`; #125 `08f2a566c87971b8f5cb03909ad6a4858339d16b`; #126 `e006b18ca8c3c741fd9c8258023f737b954cc796`; #127 `145a5e8f9ca5fa8caf24aeaf8a445221257b0e7b`; #128 `605a3e8956f12cb571695541e43429eb8de4ca22`; #129 `64a9412dba45680de998b1e0e403d738cd0a03f0`.
- Their latest exact-head CI runs #48949505797, #48949520033, #48949528720, #48949540806, #48949552567, #48949567669 and process-death runs #48949505782, #48949520050, #48949528757, #48949540762, #48949552585, #48949567636 were still running at the latest poll. These are source-identical commits; docs-only sync commits followed. Recheck final status before merge.
- Build367 PR #143 adds custom endpoint DNS rebinding/SSRF hardening; current head `c323f9a51819cea75742dd1937484d665fef03c0`; Android CI #48950057769 and process-death #48950057751 are running. No merge until exact-head tests pass.
- Build368 PR in preparation: simplify CI triggers to main/main-targeting PRs, pin process-death workflow actions, and ensure Penpot Pages publishing is main-push-only.
- Physical ARM64 acceptance remains required for Lifecycle, Activity/Core, Ktor, Tink and minimal GUI. No release APK or physical-device acceptance claim.

## Dropbox artifact state
- Dropbox Paper roadmap, master handoff, build history and project map have Build366/Build367 updates.
- Latest verified Dropbox APK archive remains Build280 Full/Lite run1178. Build365 artifacts are verified on GitHub Actions but not yet verified in Dropbox; do not claim otherwise.

# CURRENT CHECKPOINT — December 12, 2026 (Build366 clean-branch validation)

**Current main:** `6f545988e451230bb294f8149698a59f92ccbb56`  
**Latest app milestone:** Build363; Android 1.10.321 / versionCode 334.  
**Build364:** documentation-only. **Build365:** merged test-only DataStore lock-release fix PR #140. **Build366:** reconstructed six feature branches with current main as a true parent and started fresh exact-head CI; no app version bump.

## Verified state
- PR #140 merged as `6f545988e451230bb294f8149698a59f92ccbb56`. Full/Lite unit tests, Android Lint, APK assembly, source archive/manifest, CycloneDX SBOM, supply-chain evidence and diagnostics passed; process-death recovery passed.
- Six active feature branches now compare `ahead` with `behind=0`; merge base is current main `6f545988e451230bb294f8149698a59f92ccbb56`.
- #124 Lifecycle: `26fa2be4b1a9f75235750a2ebcd855fbdbe89658`; CI #48949240618; process #48949240631.
- #125 Compose BOM: `2f7c4f0127f6fedbb247f999cb3ad379f9c62eb4`; CI #48949265425; process #48949265361.
- #126 Activity/Core: `7d1ad1da7abe500902d0aaba7ff70d46d614143b`; CI #48949275710; process #48949275713.
- #127 Ktor: `da7e2d809f69a34b5b756cd560496821a48bb15d`; CI #48949304052; process #48949303995.
- #128 Tink/R8: `2d6f3ade175707dd8d569a11cdeb08160ff40321`; CI #48949318558; process #48949318588.
- #129 Minimal GUI: `519d872cad235074a391bf4f0aa96ed6ae5eba33`; CI #48949337009; process #48949336972.
- All twelve exact-head workflows were in progress at checkpoint. Previous CI on old heads is superseded; no feature PR merged.
- #125 old-head Lite APK exceeded the cap by 554,821 bytes; current run must remeasure.
- Physical ARM64 acceptance remains for Lifecycle, Activity/Core, Ktor, Tink and GUI. No branch deleted. Branch inventory: 250.
- Dropbox's latest previously verified APK archive remains Build280 Full/Lite run1178. Build365 CI produced artifacts, but Dropbox backup must be separately verified.

# CURRENT CHECKPOINT — December 12, 2026 (Build365 test-fix sync)

**Main:** 2082fb4883b15a2755dec09c387f301c658ae086  
**Application milestone:** Build363; Android 1.10.321 / versionCode 334.  
**Build364:** documentation-only. **Build365:** test-only DataStore file-lock synchronization fix; no APK or app version bump.

## Verified GitHub state
- 253 branches across three paginated searches. Prefix counts: feature 125, security 38, integration 22, docs 18, ui 8, deps 7, test 7, unprefixed 5, fix 4, privacy 3, release 3, research 3, archive 2, chore 2, agent 1, design 1, migration 1.
- Documentation-only PRs #137–#139 merged; no feature PR merged.
- Six open feature PRs #124–#129 are clean ports based on main e42fa507, now 1 commit behind current main solely because documentation PR #139 merged afterward. Rebase after PR #140 merges.
- #124 exact-head CI #2631 failed one DataStore journal restart test. The failure is the test canceling its first DataStore scope and reopening the same file before its file lock is released.
- Test-only PR #140, head 73ec9567d90623a586d2a6cfd10b42d5ca83211f, adds a Job join after cancellation, matching the already-correct process-restart test. CI #2634 and process-death #141 are running.
- Other feature workflows remain running: #125 #2632/process #139; #126 #2629/process #136; #127 #2628/process #135; #128 #2630/process #137; #129 #2633/process #140.
- #125 prior head exceeded Lite APK size by 554,821 bytes; current head must remeasure.
- Physical ARM64 acceptance remains for Lifecycle, Activity/Core, Ktor, Tink and GUI.
- No branch refs deleted or force-moved. GitHub connector has no branch-delete operation.

## Dropbox
Latest verified APK archive remains Build280 Full/Lite run1178. No Build363/364/365 APK backup is claimed. Connected Dropbox uploads are assistant-side; no unattended GitHub Actions uploader has been verified.

---

# CURRENT CHECKPOINT — December 12, 2026 (Build364 clean-port sync)

**Main:** `e42fa507a889a438902f1f105ff852694cd16be8`  
**Application milestone:** Build363; Android 1.10.321 / versionCode 334.  
**Build364:** documentation and branch reconciliation; no app version bump or APK generated.

## Verified GitHub state
- 248 branches across three paginated searches. Prefix counts: feature 125, security 38, integration 22, docs 17, ui 8, deps 7, test 6, unprefixed 5, fix 4, privacy 3, release 3, research 3, archive 2, chore 2, agent 1, design 1, migration 1.
- Documentation-only PRs #137 and #138 merged. No feature PR merged.
- Six open feature PRs #124–#129 were selectively rebuilt on current main; all are 0 commits behind. #124/#125 are 3 ahead; #126–#129 are 2 ahead.
- Current exact-head CI and process-death workflows are running: #124 48929523582/48929523420; #125 48929571063/48929571081; #126 48929460009/48929459995; #127 48929441536/48929441625; #128 48929477840/48929477877; #129 48929612416/48929612466.
- Previous CI results on old heads are no longer current. #125's previous Lite size failure was 554,821 bytes over the cap; the new run must remeasure.
- Physical device validation remains for Lifecycle, Activity/Core, Ktor, Tink and the minimal GUI.
- No branch refs were deleted or force-moved. Historical, archive and unique feature branches remain preserved.

## Current clean-port heads
- #124: `dac4868cbe23035b8a76dc0bf1fc519f7fdae905`
- #125: `de0a0018192c73ae07693835d06d573857df2305`
- #126: `c264d0da826bfbad40a3cde354c4a1528c9549d3`
- #127: `fd17244e4ff95ff6f8cb621ee7b7e3b2fa6d845c`
- #128: `6de1620cb36e052e8ad5b2194150fd48d762c0e2`
- #129: `ddfca387ef30d9e8dab8a0feb18fd72f8d3a0fdf`

## Dropbox artifact state
Latest verified APK archive in `/NOUS/Builds/APK` is Build280 Full/Lite run1178. No Build363/364 APK backup is claimed. Connected Dropbox uploads are assistant-side; no unattended GitHub Actions uploader has been verified.

---

# NOUS GitHub Cleanup Report — December 12, 2026

## Scope and verified baseline

- Repository: rjmjr69/Nous
- Current main commit: aad1162e81ec0a36c5eed678a0fb1f1043f0b090
- Current application milestone: Build363
- Android version: 1.10.321 / versionCode 334
- Build364 is documentation-only. It does not change Android source, app version, permissions, signing, provider behavior or release artifacts.
- GitHub branch search returned 248 branches over three pages. The count is a point-in-time observation.

## Open pull requests — current state

Six feature PRs #124–#129 remain drafts. Their branches are 1 commit behind main only because Build367 PR #143 merged after the last feature-branch synchronization. Re-sync them after Build368 PR #144 merges. Current heads and validation:

| PR | Current head | Ahead / behind | Current validation |
|---|---|---:|---|
| #124 Lifecycle | 3b8b13ba09ba796cfe9c3522f95e3b94b7275de6 | +5 / -1 | Android CI #48949505797 passed; process-death #48949505782 failed before app test (ADB exit 224 / Broken pipe) |
| #125 Compose BOM 2025.06.01 | 0ad9e0a769b3a86be3d046120f6f30ada56f8cac | +7 / -1 | Android CI #48950871845 passed; Lite 28,572,334 B (787,794 B under cap); process-death #48950871830 running |
| #126 Activity/Core | e006b18ca8c3c741fd9c8258023f737b954cc796 | +4 / -1 | Android CI #48949528720 passed; process-death #48949528757 failed before app test (ADB exit 224 / Broken pipe) |
| #127 Ktor | 145a5e8f9ca5fa8caf24aeaf8a445221257b0e7b | +4 / -1 | Android CI #48949540806 and process-death #48949540762 passed |
| #128 Tink/R8 | 605a3e8956f12cb571695541e43429eb8de4ca22 | +4 / -1 | Android CI #48949552567 and process-death #48949552585 passed |
| #129 Minimal GUI | 64a9412dba45680de998b1e0e403d738cd0a03f0 | +4 / -1 | Android CI #48949567669 and process-death #48949567636 passed |

### Build367 security hardening — merged
PR #143 merged as 0a02749827022ac1c217cc0121b3a3da07168f72. Connection-time DNS policy and regression tests passed Android CI #48950057769 and process-death #48950057751. Lite 28,054,882 B, Full 50,884,868 B; both under budget.

### Build368 workflow cleanup — pending
PR #144 narrows stale branch triggers, pins workflow actions, scopes process-death emulation to agent/grant recovery sources, and restricts Penpot Pages publishing to main pushes. Android CI #48951449743 and process-death #48951449802 are running; Penpot validation #48951449742 passed and its publish job was correctly skipped on the PR.

## Integration and branch strategy

1. Treat current main as the only authoritative integration base.
2. Reconcile each open PR independently. Do not wholesale merge old ancestry or stack siblings.
3. Preserve exact behavior while selectively porting only the intended change onto current main.
4. Run Full/Lite unit tests, Compose UI tests, lint, R8, APK size checks and supply-chain evidence on the exact final head.
5. Require physical ARM64 validation for the five device-gated PRs.
6. Keep #125 blocked until the Lite APK is within the existing hard budget; inspect DEX and dependency contribution rather than raising the budget to hide regression.
7. Close only PRs proven to be duplicates or superseded. Record their replacement and retained branch before closure.

## Historical branch classification

The branch namespace contains multiple generations:
- archive/* — immutable rollback/build snapshots; preserve.
- docs/* — documentation, roadmap and handoff work; retain current records and close only superseded drafts after confirming their contents are captured.
- deps/* — isolated dependency experiments; preserve until their measured outcome is recorded.
- security/* — security fixes, proofs and experiments; never delete solely because a newer branch exists. Verify whether tests and production changes were merged.
- feature/* — capability and product work; classify as merged, superseded, active or unique/unmerged by comparing commits and file changes.
- integration/* and migration/* — clean ports and source-tree migration. Preserve the active source-of-truth and evidence until replacement CI passes.
- ui/* and design/* — retain current GUI implementation and prototypes until physical acceptance and owner review.
- research/* and test/* — retain research and reproducibility evidence until it is linked from canonical documentation.

A branch name, age, or apparent ancestry is not sufficient evidence for deletion. Branch refs were not deleted or force-moved. The connected GitHub action set exposes no branch-delete operation. Do not emulate deletion by force-moving a ref.

## Mainline integrations already documented

Build363 includes feature integrations #132, #133, #123, #130, #121, #131 and #122, followed by documentation PR #134 and README/inventory/ledger synchronization PR #135. The app version remains 1.10.321 / code 334. No production signing or distribution occurred.

## Dropbox artifact status

The connected Dropbox account remains usable through the assistant-side integration. This is not the same as an unattended GitHub Actions OAuth uploader. Dropbox's existing build archive was previously verified through Build280 APK artifacts; do not call a current Build363 backup complete until the exact APK/source/diagnostic files are uploaded and independently listed with matching sizes.

## Security and release guardrails

- Do not describe NOUS as hack-proof. Maintain defense-in-depth and evidence mapped to OWASP MASVS.
- Free Only remains the default; paid providers and paid fallbacks require explicit owner authorization.
- Guest/locked sessions cannot access private owner job payloads or owner-authorized tools.
- Consequential actions retain exact-action approval, bounded grants, durable idempotency and independent result verification.
- Do not expand Android permissions, release signing, distribution or production credentials as part of branch cleanup.

## Change record

- Date: 2026-12-12 UTC
- Engineering milestone: Build364 (documentation-only)
- Branch: docs/build364-github-cleanup-20261212
- Base: main at aad1162e81ec0a36c5eed678a0fb1f1043f0b090
- Requester: repository owner
- Author: ChatGPT-assisted repository maintenance
- Rationale: replace stale checkpoint claims with verified current branch/PR/CI/device-gate status and establish a safe cleanup procedure.
- Files: README.md; docs/NOUS_BRANCH_INVENTORY_2026-12-06.md; docs/NOUS_UNIVERSAL_ASSISTANT_ROADMAP.md; docs/NOUS_MASTER_HANDOFF.md; docs/NOUS_BUILD_HISTORY.md; this report.
- Verification: live repository branch search; open-PR search; PR metadata; main-vs-head comparisons; exact-head workflow-run results; Dropbox roadmap/handoff/build-history reads.
- Status: merged to main through PR #137; follow-up correction branch documents the resulting main commit.
- Security impact: documentation only; no executable behavior changed.
- Rollback: revert documentation merge commit `aad1162e81ec0a36c5eed678a0fb1f1043f0b090` after checking dependent documentation; no application code is involved.

**Build370 final migration-ordering correction:** encrypted provider keys and linked-account JSON are now written while legacy recovery values remain intact, authenticated and compared by direct read-back, and only then are legacy plaintext keys removed in a separate commit. This closes the failure window in the initial draft. Latest code head before this documentation update: `1b320035b49c3133e82aa6a166ce1d2d336acaa1`. Exact-head CI rerun is mandatory.


## Build373 — December 12, 2026: credential recovery integrity hardening

- Branch: security/build373-vault-recovery-integrity; based on Build370 PR #146 head 0ad296480c549809bf7fabd6f30381140ac9ee0e.
- PR #149 opened against main; current source head will be revalidated by Full/Lite Android CI.
- Ordinary Settings writes now skip only credential domains that failed startup reads. Unrelated settings remain saveable.
- Full System Backup now obtains fresh authenticated vault snapshots, compares them with the visible credential state, and validates linked-account records before a backup can be marked verified.
- Linked-account records must be JSON objects with a nonblank providerId matching the record key; optional fields are type-checked. Regression tests cover missing and mismatched provider IDs.
- Owner-selected, passphrase-authenticated System Backup restore uses a dedicated callback. Only credential domains whose startup read failed use the unreadable-existing-ciphertext replacement path; healthy domains use the ordinary verified save path. The restore transaction journal remains responsible for rollback.
- No permission, dependency, provider, signing or app-version change. No release APK is claimed until exact-head CI produces and validates Full/Lite artifacts.
- Independent CodeRabbit review for Build370 identified additional concerns around damaged-domain recovery and incomplete backup state; physical ARM64 tests remain a mandatory gate. Build373 is not merge-approved until CI and independent review pass.
