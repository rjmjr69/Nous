# FORENSIC AUDIT REMEDIATION — December 12, 2026

**Authoritative source:** owner-uploaded `NOUS Forensic Code and GitHub Audit.md`, audited main commit `8e55ac3ed4d22be073891e35b7aa8b18297fa292`. Full finding-by-finding disposition is in `docs/NOUS_FORENSIC_AUDIT_REMEDIATION.md`; durable decisions are in `docs/DECISIONS.md`. Do not repeat the forensic investigation without new contrary evidence.

## Root causes that must remain visible
- The vault previously converted Keystore initialization and encrypted credential decryption failures into empty maps/objects. This could make existing secrets appear absent and permit unsafe overwrite. Empty is valid only when no encrypted or legacy record exists.
- CI used ambient Gradle instead of the repository checksum-pinned bootstrap; the custom ZIP extraction lacked path/symlink safety checks.
- Penpot workflow contained a contents:write job that committed generated output directly to main.
- Update installation accepted APKs without a published digest; Android signing continuity alone was the fallback.
- Process-death evidence was not green. Run #187 exposed app startup ANR due synchronous WorkManager reconciliation; Build369 moved reconciliation to a daemon executor. Run #191 was a workflow configuration error (missing required emulator action `script` input; test never ran). The fix is on PR #151; run #192 is the new validation attempt. Do not report pass until its host test actually executes and passes.
- Repository-level token defaults, secret scopes, required checks, stale-review dismissal and admin bypass are settings outside the current GitHub connector's available actions; they remain open until verified in GitHub settings.

## Current remediation checkpoint
- Draft PR #156 `security/audit-remediation-p0` ports fail-closed provider and linked-account reads, preserves encrypted records on read errors, pauses automatic restore after vault read failure, requires SHA-256 before APK installation, uses the checksum-pinned Gradle bootstrap, hardens ZIP extraction, removes Penpot auto-push, adds Dependabot/governance templates, and records all 16 audit findings. Exact-head build CI has not yet been recorded for PR #156; it is not merge-ready.
- PR #151 now contains emulator retry handling and runs the host process-death test in a separate step. Current validation run #192 (ID `49013380587`) is in progress; related Android CI #2773 (ID `49013380464`) is pending. PR #151 is still one commit behind current main and must be reconciled after test evidence.
- PR #155 GUI exact-head CI #2764 (ID `49012023721`) is in progress. PR #154 documentation exact-head CI #2766 (ID `49012064262`) is in progress.
- Main remains unchanged. No feature branch has been merged or deleted as part of this checkpoint.

## Merge and release gates
Never merge on branch labels or PR number. Require current-main ancestry, exact-head Full/Lite tests, lint, R8, APK size checks, relevant security/process-death tests, resolved review threads, final diff review, and mainline CI. APK evidence must bind build label, versionName/versionCode, source SHA, workflow run, artifact ID, SHA-256, signing type and owner-device acceptance. CI does not prove physical ARM64 device acceptance.

---

- Further Build377 GUI refinement on current head 0996ee544d233b1597d80741b334d498ee2df6a6 replaces four always-visible routing chips with one compact dropdown and defaults chat tips off while retaining the existing setting to enable them. Android package identity remains versionCode 377 / versionName 1.10.323. Exact-head CI #2763 (49011991763) is pending; no APK from an earlier/superseded head is valid for delivery.
# CANONICAL DIAGNOSIS & PREVENTION — December 12, 2026 (Build376 delivery failure / Build377 correction)

This section is authoritative and must be carried forward into every future roadmap, master handoff, branch inventory, build ledger, cleanup report, and release checklist. Do not repeat the investigations below unless new evidence contradicts them.

## Root-cause diagnoses
1. **Build376 did not satisfy the GUI acceptance requirement.** Its visible changes were limited to the idle welcome state and navigation simplification; the active chat header remained unchanged. The owner reported that the installed app looked identical. This is an acceptance failure even though the exact main commit CI passed.
2. **Build376 package identity was stale.** The app Gradle configuration still reported versionCode 335 / versionName 1.10.322 although the delivery was called Build376. Build labels, Android package metadata, source commit and APK artifact must be treated as separate fields and cross-checked before delivery.
3. **PR-only features are not shipped.** A feature in an open branch/PR is absent from the mainline APK unless its code is merged into main and a new exact-main build includes it. Build numbers in branch names and passing branch CI do not change that.
4. **Security work is a dependent series, not independent merge candidates.** Builds370/373/374 overlap in SecureKeyVault, restore/recovery and MainActivity. The newest PR (#150) is 89 commits ahead and 2 behind main, and review findings remain unresolved. Do not merge #146/#149/#150 independently or by PR-number order.
5. **Process-death and background-lifecycle changes are a separate integration stream.** PR #151 is 16 commits ahead and 1 behind main, changes the process-death workflow and lifecycle/trigger code, and needs fresh exact-head Android CI plus process-death validation and review.
6. **Build377 GUI has a concrete review finding.** More-selection state did not include Research and Tools even though both are now accessed through More. This has been corrected in the navigation policy and regression test; exact-head CI must validate the correction before merge.
7. **Do not infer physical-device acceptance from CI.** GitHub Actions validates compilation/tests/artifacts; it does not prove the owner’s handset displays the intended layout or that hardware-backed Keystore behavior works on ARM64.

## Mandatory prevention / delivery gates
- Every APK record must state: build label, versionName, versionCode, exact source SHA, workflow run ID and conclusion, artifact ID, APK filename/variant, byte size, SHA-256, signing type, and device-test status.
- Before sending a GUI APK, inspect the actual changed source paths and diff, prove the relevant composable is on the active chat path, verify the package metadata, download the exact-head artifact, and compare the APK metadata/checksum. Ask the owner to visually accept the installed UI; do not claim that step for them.
- For a branch to merge: compare exact head against current main, resolve every review finding, ensure no unrelated commits are lost, run exact-head Full/Lite tests, lint, R8, APK size budgets and relevant process-death/security workflows, then inspect the final merge diff. Re-run mainline CI after merge.
- For security branches, additionally require independent review of recovery/rollback failure paths, durable persistence, credential snapshot publication, authenticated backup contribution validation, Keystore behavior and physical ARM64 tests. Never describe the app as “hack proof”; report concrete controls and residual risks.
- No stale CI run, superseded commit, green sibling branch, or artifact from another SHA may be used as evidence for the current branch head.
- Keep main unchanged until these gates pass. Preserve historical branches and artifacts; no force-moving or deleting refs as a shortcut.

## Current correction checkpoint
- Build376 main source: 8e55ac3ed4d22be073891e35b7aa8b18297fa292; CI #2742 passed; APK metadata remained 1.10.322 / code 335. Owner reported no meaningful visible GUI change.
- Build377 GUI PR #155 base is current main 8e55ac3ed4d22be073891e35b7aa8b18297fa292; original head 01151cd5dceabfe718aba4750342b19013f233cf; original CI #2757 was in progress at checkpoint.
- CodeRabbit finding: Research and Tools did not select More in the overflow state. Corrected NousNavigationPolicy.isOverflowSelected and added Research/Tools/unknown-destination regression assertions in follow-up commits 2d117aa90a6ad522716d4dcfc9f7449540231967 and 0996ee544d233b1597d80741b334d498ee2df6a6. The current exact-head CI run #2763 (49011991763) is pending; do not use superseded runs #2757/#2758.
- PR #150 security recovery stream: 89 ahead / 2 behind; unresolved review issues remain. PR #151 lifecycle/process-death stream: 16 ahead / 1 behind. PR #148 dependency refresh: 6 ahead / 2 behind and merge-conflicted. PR #149/#146 are older security layers and must be reconciled into the reviewed #150 sequence, not merged separately.
- PR #154 is the documentation synchronization branch; these diagnoses are being recorded here so future work starts from evidence rather than repeating the investigation.

---

# CURRENT CHECKPOINT — December 12, 2026 (Build376 GUI merged; Build377 documentation sync)

**Main:** `8e55ac3ed4d22be073891e35b7aa8b18297fa292` — Build376 minimal conversation-first GUI is merged through PR #153.
**Mainline CI:** run #2742 (`49006859064`) completed successfully on this exact main commit. Full/Lite unit tests, Android Lint, APK assembly, source archive, CycloneDX/SBOM supply-chain evidence, diagnostics and artifact uploads succeeded.
**Application version:** still Build365 — Android 1.10.322 / versionCode 335. Build376 is a UI-only change; no app version bump or production release is claimed.
**GUI:** idle welcome is now a quiet NOUS mark, short greeting and existing composer. Four primary destinations are Chat, Tasks, Research and Tools; Explore, History and Work Center are behind More. Settings remains available. All destinations are preserved. Physical ARM64 phone/tablet acceptance remains pending.
**Current Full/Lite APK artifact:** GitHub Actions artifact #16630853316 from run #2742, ZIP SHA-256 `39e4f2706220d637f7403829d5e453ca0ad0bc96a2ebcbd52cfe9c4468c5e702`. Full APK: 51,972,640 bytes, SHA-256 `bbeae144af8a96945055de65abd2e0293d5540b5725347a5c2f0af30d08932e4`. Lite APK: 29,142,650 bytes, SHA-256 `9c3dd071f3d11661d61fe43e4f90bb37747808d5bfce301cf2fc3365ea2d9979`. Both are debug/test builds, not production-signed.
**Open PRs (8):** #128, #129, #146, #148, #149, #150, #151 and #152. #145 was closed as superseded by #151; its branch remains preserved. #125 and #126 are closed with branches retained. #147 and #153 are merged.
**Security gates:** PR #150 Build374 exact-head Android CI #2743 passed, but CodeRabbit requested changes with unresolved credential-recovery/persistence findings; do not merge. PR #151 Build369 current-mainline sync passed Android CI #2741 and process-death test #187, but its latest CodeRabbit review still requests changes and automatic reviews are paused; obtain fresh review and resolve findings before merge. PR #149 Build373 CI #2694 passed, but its follow-up chain remains under review. No security PR is release-ready solely because CI is green.
**GitHub cleanup:** 262 branch refs across feature 125, security 44, integration 22, docs 21, ui 9, deps 8, test 7, unprefixed 5, fix 4, chore 3, privacy 3, release 3, research 3, archive 2, agent 1, design 1 and migration 1. No branch refs deleted. Four merged/unprotected zero-ahead branches remain candidates only after tag, device-evidence and external-reference checks. GitHub connector exposes no delete-ref operation; never simulate deletion by force-moving a branch.
**Dropbox:** existing Build376 archive through exact-head PR CI run #2724 is present at `/NOUS/Builds/APK/NOUS-Build376-Full-Lite-APKs-run2724.zip`, with supply-chain evidence and build diagnostics also present. Newer mainline run #2742 artifacts are on GitHub and the APKs have been extracted for the owner, but run #2742 has not yet been independently archived in Dropbox. Do not call Dropbox current through #2742 until upload and metadata verification complete.
**Owner acceptance needed:** install the Lite APK and inspect the compact phone layout, keyboard-open composer, landscape/tablet navigation rail and drawer; confirm all secondary destinations remain reachable through More. Record observations before another GUI polish pass.

---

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

# CURRENT CHECKPOINT — December 12, 2026 (Build364 cleanup handoff)

**Main:** `aad1162e81ec0a36c5eed678a0fb1f1043f0b090`  
**Engineering milestone:** Build363; **Android app:** 1.10.321 / versionCode 334.  
**Build364:** documentation-only GitHub cleanup and reconciliation work; no APK generated.

## What is true now
- GitHub and Dropbox connectors are accessible.
- 248 repository branches were found across three search pages. Six open draft PRs remain: #124–#129. All six diverged from current main at e51758d and are 10 commits behind.
- Exact-head CI: #124 pass, #125 fail (Lite APK 554,821 bytes over cap), #126 pass, #127 pass, #128 pass, #129 pass.
- Device gates remain for #124, #126, #127, #128 and #129. #125 remains blocked on APK size.
- PR #137 documentation-only cleanup was merged as `aad1162e81ec0a36c5eed678a0fb1f1043f0b090`; no feature PRs were merged. No main branch reset/force-push, branch deletion, signing or release distribution occurred.
- Dropbox's connected integration works, but current artifact freshness is behind the latest main milestone; Build280 is the latest APK artifact set previously verified. CI artifact downloads and assistant-side Dropbox upload/verification are separate operations.

## Immediate continuation
1. Reconcile #124–#129 individually against current main; do not wholesale merge stale ancestry.
2. Re-run exact-head CI after every rebase/port.
3. Keep #125 blocked until Lite APK size returns below 29,360,128 bytes.
4. Request owner physical-device validation only where it is the remaining acceptance gate.
5. Continue branch inventory classification; preserve archives and any branch with unique unmerged work.
6. Update all canonical documents and Dropbox records with UTC time, build, branch, SHA, rationale, files, evidence, status, security impact and rollback.

# CURRENT CHECKPOINT — December 11, 2026

> This checkpoint supersedes older status claims in this document. Recheck exact PR heads and workflow runs before making merge decisions.

- **Mainline:** Build334, version 1.10.321 / versionCode 334. Build332 PR #90, Build333 PR #93 and Build334 PR #97 are merged. Latest main merge commit: `534470ebc6f253c9699d3583b7a9c34a3493cb03`.
- **Build332 supply-chain evidence:** exact-head PR CI #2474 passed; CycloneDX 1.6 contained 232 components. Full/Lite debug APK checksums verified; evidence scan found no obvious secrets or runner-local paths. Debug APKs remain unsigned and unattested.
- **Build333 Penpot/backup identity:** exact-head PR CI #2485 passed Full/Lite tests, Lint, Full/Lite APK assembly, source archive, SBOM/evidence and artifact uploads. Merged.
- **Build334 backup preflight:** clean current-main PR #97 exact-head CI #2503 passed on head `7d6388bc852e4cd1ec86ec6d36b845428367ff5d`; Full/Lite tests, Lint, APK assembly, source archive, SBOM/evidence and artifacts passed. SBOM 232 components; checksums verified; no obvious secrets/runner paths. Merged to main.
- **Build335 GUI/provider integration:** clean current-main PR #98, branch `integration/build335-current-main-clean`, latest source head `8104d2c4ee2cb2c62a5cc6c5d5dbd3a2346ddbb9`. Exact-head PR CI #2515 is pending. It includes adaptive Work Center, bounded Tasks history, owner provenance Checkbox, OpenRouter Fastest cache-aware routing and Pollinations secret/error redaction.
- **Build335 test history:** old PR #89 was 55 commits behind and closed; #2470/#2475 failed the acknowledgement test. Earlier clean stack #96 was closed; #2496/#2499 failed the acknowledgement UI test, and #2508 failed compilation because a testTag import was missing. Current clean-main branch includes the import and an explicit click-action assertion; do not claim success until #2515 passes.
- **Build321 process-death proof:** host run #89 failed because the Google APIs emulator had GMS/Settings ANRs under hosted CPU pressure before the probe service received its start command. Switched to a lean AOSP API 35 x86_64 image and Pixel 2 profile. Host push #91 and PR #92 are running; no force-stop/restart/no-replay pass is claimed.
- **Superseded branches:** PR #91, #94, #95, #96 and #89 were closed as superseded. PR #92 remains historical validation only; its preflight is now merged through #97.
- **Owner direction:** continue independent research, coding and documentation when one workstream is blocked. The user authorizes merging completed, validated branches in dependency order. Preserve exact-head CI and security gates. No release signing/distribution, paid-provider activation, permission expansion or owner-approval bypass.

## Current canonical handoff — 6 December 2026

Use [NOUS_MASTER_HANDOFF_2026-12-06_BUILD294.md](NOUS_MASTER_HANDOFF_2026-12-06_BUILD294.md) as the current operational handoff and [NOUS_STATUS_2026-12-06_BUILD294.md](NOUS_STATUS_2026-12-06_BUILD294.md) as the current status source. Earlier handoffs remain historical.

Current branch sequence: PR #20 → #18 → #17 → #14 → #12 merged through Build286; PR #10 awaits CI #1510. PR #7 source migration and PR #22 Build285 port remain draft and must be integrated before Android features are merged to main.

OpenRouter request-level privacy filters are not a zero-retention guarantee unless account-level Safety Retention is also disabled by the owner.

# NOUS Master Handoff

> **Current canonical snapshot — December 6, 2026:** Build292 (1.10.279) is the latest documented completed milestone. Build293 (1.10.280) is now in development on draft PR #18; CI run #1438 is in progress, not yet passed. Build286–292 feature PRs are separate dependency branches, not one combined APK. See [current status](docs/NOUS_STATUS_2026-12-06_BUILD292.md) and [master handoff](docs/NOUS_MASTER_HANDOFF_2026-12-06_BUILD292.md).


**Updated:** December 6, 2026  
**Repository:** https://github.com/rjmjr69/Nous  
**Main branch role:** documentation and coordination only

## Current branch map

| Branch | Purpose | Latest known state |
|---|---|---|
| `main` | Docs/coordination | Manual-only workflow; no Android source or root ZIP |
| `migration/build280-source-tree-ci` | Option 3 source-tree migration | Build280 #1178 passed; post-sync/source-archive runs #1190/#1191 pending; draft PR #7 |
| `feature/build277-adaptive-accessibility-router-security` | Routing, security, adaptive navigation | CI #1176 passed; device acceptance remains |
| `security/build278-route-and-tool-registry-hardening` | Route/tool security | Patcher import newline corrected; CI #1193 running |
| `feature/build281-pollinations-quest-only-image-fallback` | Image generation reliability | Quest-only policy/model fallback implemented; CI #1194 queued |
| `design/build279-living-interface-prototype` | GUI/Figma | Dark Signal Loom phone and Work Center prototypes |
| `feature/penpot-readonly-plugin` | Penpot plugin | CI #14 passed; workspace install test pending |
| `feature/penpot-bridge-diagnostics` | Penpot bridge | CI #19 passed |
| `feature/dropbox-build-archive` | Dropbox automation | CI #1022 passed; connector uploads verified separately |
| `archive/build178-snapshot-2026-12-06` | Historical rollback | Preserve unchanged |

### Important integration warning

PR #7 is the current Build280 committed-source integration review: [Draft PR #7](https://github.com/rjmjr69/Nous/pull/7). Main was synchronized into the migration branch, preserving the direct-source workflow; GitHub now reports the branch mergeable. The PR remains a draft and is not merged. Post-sync CI and owner review are still required.

PR #6 points to the older `chore/github-ci-foundation` head and is superseded for current source migration. It remains open and unmerged, with earlier review findings. Do not merge PR #6. Do not merge PR #7 until the owner has reviewed the complete diff and explicitly approved.

## Completed in this work session

1. Verified main is manual-only and has no root-level `NOUS-*.zip` or Android source tree.
2. Verified Build178 is preserved on `archive/build178-snapshot-2026-12-06`.
3. Created and validated the Build280 committed `AetherAI/` source-tree branch.
4. Replaced ZIP selection/fallback with source verification and direct Gradle 9.3.1/Java 21 build.
5. Build280 run #1178 passed Full/Lite unit tests, Android Lint and APK assembly.
6. Synchronized current main into the Build280 migration branch while preserving the direct-source workflow; PR #7 is now mergeable and remains draft.
7. Added a committed-source ZIP artifact and SHA-256 manifest to the Build280/Build281 direct-source workflows.
8. Uploaded Build280 run #1178 Full/Lite APK artifact and diagnostics artifact to Dropbox; source archive is being added to the next run.
9. Build277 run #1176 passed after correcting the owner-session fixture and replacing unsupported Robolectric/Espresso UI-rule tests with pure policy tests.
10. Corrected Build278's generated Kotlin import block after CI exposed a literal escaped newline; run #1193 is validating the fix.
11. Started Build281 Pollinations reliability work: server-attested Quest-only key verification, live model catalog, healthy/non-paid model filtering, fallback, actual model attribution, MIME preservation and Quest Pollen cost estimate.
12. Updated Pollinations device-flow metadata and tests to reflect the new Quest-only authorization mode.
13. Updated the Dropbox Project Control Center with current CI, source migration, image and email-routing milestones.
14. Updated the private Dropbox Project Control Center with the latest milestones, CI results and handoff actions.
15. Reviewed Penpot plugin and bridge branches: tests passed (#14 and #19); workspace installation and connection remain owner acceptance gates.

## Current CI pointers

- [Build280 migration runs](https://github.com/rjmjr69/Nous/actions?query=branch%3Amigration%2Fbuild280-source-tree-ci)
- [Build277 feature runs](https://github.com/rjmjr69/Nous/actions?query=branch%3Afeature%2Fbuild277-adaptive-accessibility-router-security)
- [Build278 security runs](https://github.com/rjmjr69/Nous/actions?query=branch%3Asecurity%2Fbuild278-route-and-tool-registry-hardening)
- [Build281 Pollinations runs](https://github.com/rjmjr69/Nous/actions?query=branch%3Afeature%2Fbuild281-pollinations-quest-only-image-fallback)
- [Penpot plugin runs](https://github.com/rjmjr69/Nous/actions?query=branch%3Afeature%2Fpenpot-readonly-plugin)
- [Penpot bridge diagnostics runs](https://github.com/rjmjr69/Nous/actions?query=branch%3Afeature%2Fpenpot-bridge-diagnostics)
- [Build280 migration record](NOUS_BUILD280_SOURCE_TREE_MIGRATION.md)
- [Build281 Pollinations implementation](https://github.com/rjmjr69/Nous/blob/feature/build281-pollinations-quest-only-image-fallback/docs/NOUS_BUILD281_POLLINATIONS_QUEST_ONLY_IMAGE_ROUTING_2026-12-06.md)

## Source-tree migration decisions

- The Build178 ZIP is a rollback artifact, not the current source of truth.
- Build280 builds `AetherAI/` directly.
- Main is manual-only; documentation pushes do not run the known-bad Build178 build.
- The legacy custom `gradlew` script lacks a standard wrapper JAR. CI installs exactly Gradle 9.3.1 through the Gradle setup action and invokes `gradle -p AetherAI`.
- The historical Build178 Compose patcher expects versionCode 178/versionName 1.10.132 and produces Build179. The Build244 patcher expects Build243/versionName 1.10.197. Build277 already contains `ColumnScope.ChatTabContent()` and explicit OpenRouter `limit_source` handling. Do not replay these patchers against newer source.
- Version-locked patchers are not replayed against a newer committed source tree. The committed verifier rejects root ZIPs and legacy patcher workflow logic.

## Build281 Pollinations policy

- `GET /account/key` must attest `valid=true`, `type=secret`, and `questPollenOnly=true` before image generation.
- Publishable `pk_` keys are rejected; request credentials must be user-authorized `sk_` keys.
- The live official image catalog is filtered for healthy models with `paid_only=false`.
- Current catalog snapshot: Flux.1 Schnell 0.002 Pollen/image; Z-Image Turbo fallback 0.004 Pollen/image. The app reads pricing dynamically.
- Quest-only consumes Quest Pollen but never paid balance. Insufficient Quest balance must fail closed.
- Actual model comes from `x-model-used`; supported response MIME is preserved.
- No owner secret key has been used in CI. Physical-device positive/negative tests remain required.

## GUI handoff

Figma file: https://www.figma.com/design/hTohsme2uru1kP5M3vDXxP

- Node `16:422`: dark phone idle chat.
- Node `16:464`: dark expanded Work Center.
- Dark tokens live in `NOUS Signal Loom Dark Tokens`; existing Light collections/frames were preserved.
- Next: active conversation phone screen, response-only zoom behavior and Compose implementation tasks.
- The idle greeting belongs only to the empty state. The active conversation state must not show it.
- Actual provider/model metadata must come from runtime; placeholder values must be visibly marked as not reported.
- Penpot read-only plugin and diagnostics are separate optional design-tool tracks. The plugin does not require team-level OAuth or an offline permission; it uses an owner-issued least-privilege MCP key.

## Dropbox continuity

Existing Build269, Build270 and Build271 APK/source/diagnostic backups were verified. Build280 run #1178 Full/Lite APK and diagnostics artifacts have now been uploaded to:
- `/NOUS/Builds/APK/NOUS-Build280-Full-Lite-APKs-run1178.zip`
- `/NOUS/Builds/Diagnostics/NOUS-Build280-diagnostics-run1178.zip`

The next direct-source run adds a source ZIP and SHA-256 manifest. After it passes:
1. Download GitHub artifacts.
2. Upload APK, source and diagnostics to the corresponding `/NOUS/Builds/` subfolders.
3. List destination folders again.
4. Verify filenames, byte sizes and SHA-256.
5. Update the Dropbox Project Control Center and build history.

## Product/security invariants

- Free Only is default.
- Paid providers require explicit owner authorization.
- Pollinations image generation requires server-verified Quest-only policy; paid balance is never an automatic fallback.
- Never let model output authorize a tool.
- Owner-session and exact-scope permission gates remain fail-closed.
- Keep credentials out of logs and diagnostics.
- Debug APKs are not production-signed.
- Device acceptance is separate from CI.
- Do not change signing secrets or merge branches without explicit owner approval.

## Immediate next actions

1. Complete Build280 post-sync CI #1190/#1191; verify source archive, APK and diagnostics artifacts.
2. Complete Build278 run #1193 after the patcher import correction.
3. Complete Build281 run #1194 and resolve any remaining test failures.
4. Continue Build279 GUI development and create a source-based Compose implementation track.
5. Verify Penpot plugin installation/connection in the owner's workspace.
6. Upload the next verified Build280/281 artifacts to Dropbox and confirm SHA-256.
7. Complete device acceptance and backup/restore tests before release preparation.
8. Keep production signing deferred until the owner approves keystore reuse/recovery, secrets and secure backup.


## December 6 continuation checkpoint — 00:12 ET

**Receiving-chat directive:** Continue seven independent workstreams. Do not restart the Build178 investigation or repeat completed research. The dedicated continuation document is `docs/NOUS_HANDOFF_2026-12-06_CONTINUATION.md`.

### Corrected live state
- PR #7 remains open, draft and unmerged. Current reported head is `5563f998427b998fb23bb196674589c75a3cbc0e`; GitHub reports 327 files, 42,758 additions, 20 deletions, 81 commits and `mergeable=false`. No formal reviews/review threads were returned. Investigate mergeability and run CI against this exact head; Build280 #1191 validated earlier head `0a91da05fc82713f584e7f300a48f300a17e436e`, not the current head.
- PR #6 remains open/unmerged and is superseded for current migration. Do not merge PR #6 or #7 without explicit owner approval.
- Build277 #1176, Build278 #1193, Build280 #1191 and Build281 #1195 are documented successful CI runs. Build280 source archive #1190 also passed.
- Build281 #1195 GitHub artifacts: Full/Lite ZIP 61,960,095 bytes (artifact digest `dc4f918643ce081611cb92e3610f4d061c899a89098beaa52aa3e237cd8d7870`); diagnostics 509,520 bytes (digest `0669cf3e244554531028f427e700d5e67a4d001435c037a534d4e2a3cdacc9f`); source archive 2,038,773 bytes (digest `bfec09318d7103abf8d1bd948f6d00186b0d35d464ee790aa3fa4af4962caef9`). GitHub artifacts expire 2027-01-05.
- Build280 #1191 GitHub artifacts: APK ZIP 61,926,061 bytes (digest `b0ee8b7bf39feaebf07e17b1c861d894c89a498e0305d7b02792c5527c1c38a3`); diagnostics 500,311 bytes (digest `82097849aaa230b47fca99dd964b0ca4f17b59c9cbbc16a5bd5cfc4eb744a950`); source archive 2,010,201 bytes (digest `be0c92111fa464ecef44a62ccf964ab1f6284a6a0affb9410b03ca8cb4b33bdb`). These artifacts are also tied to earlier head `0a91da05fc`.
- Dropbox currently contains Build280 #1178 APK (61,926,059 bytes) and diagnostics (500,044 bytes), plus Build269–271 artifacts. Current folder listings did not show #1191 or #1195 uploads. Verify/upload those exact builds before marking archived.

### Parallel workstream ownership
1. Source migration: PR #7 review, mergeability repair, exact-head CI and owner review.
2. OpenRouter/provider intelligence: live catalog, capability, pricing, quota, route and model attribution.
3. Agent execution/security: durable tasks, scoped approvals, owner-session, bounded tools, cancellation and recovery.
4. Build281: physical-device Quest-only image acceptance; Quest Pollen is metered, no paid fallback.
5. Build279: Signal Loom GUI and source-based Compose implementation; do not wait for Penpot.
6. Penpot: read-only plugin/bridge, workspace install and owner connection test.
7. Dropbox: verify exact archive contents, APK metadata, file sizes and SHA-256; update Project Control Center.

### Email notification follow-up
The existing Gmail label and daily sorter are a scheduled workaround, not a real-time Gmail filter. Recheck their current state; do not change GitHub notification preferences without owner direction.

Keep Free Only, owner authorization, least privilege, secret redaction, no automatic merges/releases and device acceptance gates unchanged.


## Engineering continuation update — 00:18 ET

### New agent-security work
- Created isolated branch `security/agent-cancellation-propagation` from Build281 commit `fc24e6a42710eb71e918492b2b613fe09fdb45c0`.
- Found a concrete cancellation-propagation defect in `AgentTaskExecutor`: the result-verifier call caught all `Exception` values, which also swallowed coroutine `CancellationException`. This could report a failed verification instead of a cancelled task when cancellation occurred during verification.
- Fixed the catch order to rethrow `CancellationException` before handling ordinary verifier exceptions; added regression test `cancellationDuringResultVerificationIsReportedAndPropagated`.
- Commits: `c3741d68e66fc0fa8d5bec60bb44a3b06da9e974` (fix), `847ebcce17e2d69b8b5f4cf0142e2e195fbd4c8c` (test). CI is not yet verified; the source workflow's push filter does not include this branch. Do not call this fix CI-passed until a supported test run executes.

### PR #7 source review findings
- Comparing current `main` with `migration/build280-source-tree-ci` reports `diverged`: 81 commits ahead, 22 behind. The merge base is `3cf81bc155aa570d5de3836735cea2fcf8af5e9e`; current main is `99561806a78ac1cab57edef93f23f406db49bf8a`. This explains the current `mergeable=false` state; it is not evidence of a Build178 regression.
- Root `.github/workflows/build.yml` is the intended direct-source workflow: Java 21, Gradle 9.3.1, source verifier, Full/Lite tests, Lint, debug APKs, source archive and diagnostics. It does not select a ZIP or run patchers.
- Review identified a second workflow at `AetherAI/.github/workflows/build.yml`. GitHub does not activate workflows from this nested path, so it is currently inert. It is stale/confusing: Java 17, Gradle setup action v5, `actions: write`, push-to-main trigger, and optional signed release using signing secrets. Decide whether to remove it or clearly document it as inert before final PR approval; do not copy it to the repository root.
- PR #7 latest head remains `5563f998427b998fb23bb196674589c75a3cbc0e`; run #1191 validated earlier head `0a91da05fc`, not the current head. No PR review or review-thread records were returned. Keep draft/unmerged.

### GUI/Compose source inspection
- Build280 source already contains `ColumnScope.ChatTabContent()` extraction and the empty-state `ChatScreenPolicy.shouldShowWelcome(messages.size,busy)` gate; the welcome greeting is already conditional on empty/idle state.
- Existing Compose code has six functional navigation destinations (Chat, Research, Explore, History, Tasks, Tools), a bottom NavigationBar and an adaptive NavigationRail. Figma compact design notes specify four primary items (Talk, Work, Research, Tools) with a 72dp bar and 48dp minimum hit areas. Compose work must preserve access to Explore and History rather than silently dropping destinations.
- Keep response-only text zoom and actual runtime provider/model attribution as explicit acceptance criteria. No Figma node was changed in this continuation.

### Current Dropbox verification remains unchanged
- Dropbox has Build280 #1178 APK and diagnostics plus earlier Build269–271 backups. The checked destination listings did not show Build280 #1191 or Build281 #1195 uploads. Preserve the GitHub artifacts before 2027-01-05 and verify actual Dropbox contents before claiming archive completion.


## 00:22 ET status delta

- Agent cancellation branch now has latest commit `dea185f5feb94cd5551e2ad58c5bc127d00a86cc`. Earlier commits: executor fix `c3741d68`, regression test `847ebcce`, CI branch filter `8233a3bd`, change note `dea185f5`. The branch's root workflow now includes the branch in its push filter, but GitHub returned no workflow run for the latest commit; CI remains pending/unverified.
- Dropbox source-archive folder inspection confirms Build269–271 source backups and older archives, but no Build280 #1191 or Build281 #1195 source archives. The source folder likewise has no #1191/#1195 entries.
- Build279 Compose work remains a design-to-source task, not a completed implementation. Existing code already gates the idle welcome state and has a six-destination nav; the four-primary-item design must preserve Explore/History access.


## 00:26 ET — OpenRouter OAuth and migration security review

- Created isolated branch `security/openrouter-oauth-state-fail-closed` from Build281 source commit `fc24e6a42710eb71e918492b2b613fe09fdb45c0`.
- Found a fail-open edge case in `ProviderAccountLinker.validateOAuthState`: a blank expected state returned true. The normal PKCE start method generates a state token, but a blank/corrupt/legacy pending session could bypass callback state validation.
- Changed validation to reject missing or blank expected/returned state and compare the exact opaque UTF-8 values with `MessageDigest.isEqual`; no trimming/normalization. Added tests for blank expected state and exact opaque comparison.
- Commits: `62decd496b18742598bc6804e07b6c76a4369540` (fix), `b022d6ce8cc240e78cbbbbe293cbf21d3dbdee9c` (tests), `abc977466f25568cc1a564fedef22b297501f822` (change note). CI has not run; do not mark tested/verified.
- Android manifest review: FileProvider and notification/accessibility services are non-exported; MainActivity is exported for launcher/ASSIST/OAuth/share intents. Manifest declares high-impact optional permissions (SMS, phone, contacts, camera, microphone, location, local network) and `REQUEST_INSTALL_PACKAGES`; preserve explicit runtime owner consent and verify each capability's need before release. `largeHeap=true` also deserves measurement against the lightweight/storage/battery requirement; do not remove without profiling.
- Agent registry review shows owner-session checks before execution, guest-session blocking, exact approval grant consumption, live permission/paid-use rechecks before dispatch, and generic handler error redaction. Keep these as security invariants.


## 00:30 ET — downloaded artifact verification completed

- Created canonical evidence report: `docs/NOUS_ARTIFACT_VERIFICATION_2026-12-06.md`.
- Downloaded all six Build280 #1191 / Build281 #1195 GitHub artifact ZIPs and recomputed SHA-256. All six ZIP hashes exactly match GitHub artifact digests.
- Parsed JUnit XML from diagnostics: Build280 Full 1,006 + Lite 503 = 1,509 tests, zero failures/errors/skips; Build281 Full 1,032 + Lite 516 = 1,548 tests, zero failures/errors/skips. Both runs report Full/Lite tests, Lint and APK assembly passed.
- Verified inner APK hashes against each diagnostics `apk-metadata.txt`; all four match. Verified inner source ZIP SHA-256 against the included .sha256 file for both builds.
- Build280 source manifest: Build 277 / 1.10.231, source commit in run manifest `9598810221d55beecf29a34cefcbd7f8a737e599`, PR head at run `0a91da05fc`; it is not validation of today's later PR #7 head.
- Build281 source manifest: Build 281 / 1.10.235, commit `fc24e6a42710eb71e918492b2b613fe09fdb45c0`.
- Extracted Build281 debug APKs for physical-device testing: Full 48,955,468 bytes, SHA-256 `abf9337cee2d1c079bd3ebd68b33000565608cf0b8d48691ffebf9afb7f44b67`; Lite 26,141,582 bytes, SHA-256 `acfb86916adde439c4472e50b3cd54e4426cf281f882b0de1b678f05cb82f85b`.
- Dropbox verification is still pending for these six artifacts: current listings did not show #1191/#1195 in APK, diagnostics or source folders. GitHub artifacts expire 2027-01-05. APKs are debug builds, not production-signed; device acceptance remains outstanding.


## Development continuation — December 6, 2026 (current session)

### Parallel engineering progress

**Agent execution/security — CI verified**
- Branch: `security/agent-cancellation-propagation`, latest tested commit `dea185f5feb94cd5551e2ad58c5bc127d00a86cc`.
- Fixed the broad `Exception` catch around the suspending result verifier so coroutine `CancellationException` propagates to the task-cancelled path. Added regression coverage that asserts `TASK_CANCELLED` and no `TASK_FAILED` event.
- Direct-source workflow run #1197 passed all steps, including Full/Lite unit tests, Lint, APK assembly and all artifact uploads. JUnit XML independently parsed: Full 517 tests, Lite 517 tests; zero failures/errors/skips in both.
- Build281 debug APKs are available from run #1197: Full SHA-256 `b48521511df797134ecf715a3dc770434239e30a89f5414820bbc54d468cc108`; Lite SHA-256 `d7f455b2769bebb9b7772ac263c9d1c10d784f92d62d374f924f3763c6e11253`. These remain debug APKs and require owner device acceptance.

**Build282 — Compose Signal Loom navigation**
- Branch: `feature/build282-signal-loom-compose`, target versionCode 282 / versionName `1.10.239`; latest CI run #1198 is in progress.
- Replaced the six-item compact bottom bar with four primary destinations (Chat, Tasks, Research, Tools) plus a clearly labeled More overflow menu for Explore and History. All six destinations remain available in adaptive rail/drawer layouts; no feature was removed.
- Added `NousNavigationPolicy` and unit tests for primary destinations, secondary reachability, overflow selection and unknown destinations.
- Files: `AetherAI/app/src/main/java/com/aetherai/app/MainActivity.kt`, `AetherAI/app/src/main/java/com/aetherai/app/data/NousNavigationPolicy.kt`, `AetherAI/app/src/test/java/com/aetherai/app/NousNavigationPolicyTest.kt`.
- MainActivity change commit `1933f533`; test commit `e89b609f`; version commit `111c5481`; workflow commit `c11b90b2`.

**Build283 — OpenRouter capability intelligence**
- Branch: `feature/build283-openrouter-capability-intelligence`, target versionCode 283 / versionName `1.10.243`; latest CI run #1200 is in progress.
- Extended the fresh model catalog to preserve verified input/output modalities, context length, maximum completion tokens and whether the model ID is a `:free` variant, alongside pricing, image and tool capability. Added stale-catalog fail-closed accessors and tests for multimodal metadata/context limits.
- This supports model selection based on actual capabilities rather than model-name heuristics. It does not relax the no-paid-without-owner-authorization rule.
- Main implementation commit `18b291eb`; test commit `07c2dbf1`; version commit `ee899007`; workflow commit `270d756a`.

**OpenRouter OAuth hardening — CI running**
- Branch: `security/openrouter-oauth-state-fail-closed`; latest commit `f245fdf52351ec0cd702ff4c98d78360f98bf203`; run #1199 in progress.
- Blank or missing expected OAuth state now fails closed. Comparison uses exact opaque UTF-8 bytes with `MessageDigest.isEqual`; no trimming or normalization. Added blank-state and exact-match regression tests.
- Fix commit `62decd49`; test commit `b022d6ce`; CI branch-filter commit `f245fdf5`. CI result remains pending.

### Research and Penpot correction
- OpenRouter official Models API documents `architecture.input_modalities`, `architecture.output_modalities`, `context_length`, `top_provider.max_completion_tokens` and `supported_parameters`; Build283 now parses and retains those fields. Reference: https://openrouter.ai/docs/api/api-reference/models/get-models
- OpenRouter documents that the standard free tier's `:free` variants are limited to 20 requests/minute and 50/day; failures count toward the daily cap. Other zero-dollar models may still require a funded account. Keep the account-scoped quota guard on `:free` model IDs and never substitute a paid model when free quota is exhausted. Reference: https://openrouter.ai/collections/free-models
- Penpot official docs require independently hosted plugin assets and suitable CORS headers. Workflow #14 on `feature/penpot-readonly-plugin` passed build, upstream plugin tests, read-only bundle validation, artifact upload and generated static bundle commit. GitHub Pages setup succeeded but Pages upload/deploy were skipped because Pages is not enabled. The raw-GitHub manifest route remains the install path.
- Fixed a documentation pin mismatch: `penpot-readonly-plugin/README.md` now uses the exact commit `b743058ca4bb4d470ac3265687bac614a3337c37` enforced by `PenpotBridgeManifestChecker`. The former pin `d9a4a14240d04978999e14e9dc76f4ead6410f46` resolved to identical manifest/plugin/icon Git blobs, but the app's enforced pin is now consistently documented. README correction commit `dbd90e43`.
- Penpot install URL: https://raw.githubusercontent.com/rjmjr69/Nous/b743058ca4bb4d470ac3265687bac614a3337c37/penpot-readonly-plugin/dist/manifest.json
- Still requires owner installation, direct entry of a dedicated read-only Penpot MCP key into the plugin (never into ChatGPT/GitHub/Dropbox), explicit session-ID selection in NOUS and a real read-only inspection test. Do not claim end-to-end Penpot operation yet.

### Source migration and Dropbox
- PR #7 remains draft/open/unmerged. Latest head remains `5563f998427b998fb23bb196674589c75a3cbc0e`; comparison against main is diverged (81 ahead / 39 behind). The additional behind count includes the documentation continuity commits; resolve deliberately and run CI against the exact current head. No merge authorization.
- Build281 run #1197 source archive, diagnostics and APK artifacts are uploaded to GitHub Actions and expire 2027-01-05. Build280/281 previous artifact evidence remains in `docs/NOUS_ARTIFACT_VERIFICATION_2026-12-06.md`.
- Dropbox folder checks have not yet found the new Build281 #1197 APK/diagnostics/source archive. Dropbox archival is still outstanding. Do not report it as complete.
- Build281 device testing remains owner-dependent; Full/Lite APKs were extracted and their SHA-256 values match the run diagnostics. They are debug APKs, not production-signed packages.


## CI completion update — December 6, 2026 (05:45 UTC)

The parallel engineering builds have now completed successfully. Independent JUnit XML parsing was performed from each uploaded diagnostics artifact, not inferred from the green workflow badge alone.

| Workstream | Run | Version | Full tests | Lite tests | Result |
|---|---:|---|---:|---:|---|
| Agent cancellation propagation | [#1197](https://github.com/rjmjr69/Nous/actions/runs/47612689756) | Build281 / 1.10.235 | 517 | 517 | Passed |
| Build282 compact Compose navigation | [#1203](https://github.com/rjmjr69/Nous/actions/runs/47613718422) | Build282 / 1.10.239 | 520 | 520 | Passed |
| OpenRouter capability intelligence | [#1200](https://github.com/rjmjr69/Nous/actions/runs/47613573840) | Build283 / 1.10.243 | 518 | 518 | Passed |
| OpenRouter OAuth state hardening | [#1199](https://github.com/rjmjr69/Nous/actions/runs/47613504311) | Build281 / 1.10.235 | 518 | 518 | Passed |

All four runs: zero JUnit failures, zero errors, zero skipped; direct-source verifier, Full/Lite unit tests, Android Lint, Full/Lite debug APK assembly and artifact uploads succeeded. Build282 initially failed because its More `NavigationBarItem` was outside Compose `RowScope`; moved the dropdown into the item's icon slot, then run #1203 passed. The failed earlier attempts remain historical CI failures, not the current branch state.

### APK identities (debug only; not release signed)
- Build282 Full: `NOUS-v1.10.239-full-debug.apk`, 48,971,852 bytes, SHA-256 `50810ee46ba18928f32ec635ebbe0732674dcffca468cf69a9546577269979ff`.
- Build282 Lite: `NOUS-v1.10.239-lite-debug.apk`, 26,157,962 bytes, SHA-256 `f493ca2c5a9d823344c8d6a4a67f70751b7d188ccc3902a87c0350d2f2b91ee1`.
- Build283 Full: `NOUS-v1.10.243-full-debug.apk`, 48,955,468 bytes, SHA-256 `63cda6a2ce52c7d8e5a9f3231a9b46cee344cfa664d206c2289a6e7077cdabc1`.
- Build283 Lite: `NOUS-v1.10.243-lite-debug.apk`, 26,157,966 bytes, SHA-256 `11abb82018c78009d1f09a37587db73d2c377791092e5cfd4da665b6cdb1002b`.
- Agent cancellation Build281 Full: `NOUS-v1.10.235-full-debug.apk`, SHA-256 `b48521511df797134ecf715a3dc770434239e30a89f5414820bbc54d468cc108`; Lite SHA-256 `d7f455b2769bebb9b7772ac263c9d1c10d784f92d62d374f924f3763c6e11253`.
- OAuth state hardening Build281 Full SHA-256 `2ac651da18dcd9eb97589a0b3cb7ac27d357289602ea1b8b91c7bad14a2b630c`; Lite SHA-256 `786fc57f4972afec4ab102d10dcf4609f6fc22b88c7efe1b52f1341f9f78528c`.
- GitHub artifact IDs: Build282 APK 15972453343, diagnostics 15972328862, source 15972239220; Build283 APK 15972263712, diagnostics 15972397989, source 15972258714; OAuth Build281 APK 15972223835, diagnostics 15972891466, source 15972273692; Agent Build281 APK 15972257502, diagnostics 15972591115, source 15972441820. Expiry: 2027-01-05.

### PR #7 review update
- Triggered CodeRabbit's full review manually; CodeRabbit acknowledged that the full review was triggered and reported it is processing the current PR diff. No completed findings have been returned yet.
- PR #7 remains draft/open/unmerged, head `5563f998427b998fb23bb196674589c75a3cbc0e`. Latest compare with main is diverged, 81 ahead / 43 behind (merge base `3cf81bc155aa570d5de3836735cea2fcf8af5e9e`). The behind count has grown as main documentation commits continue; reconcile only after review. No merge authorization.

### Email notification housekeeping
- Found 14 existing GitHub failed-run notification threads and filed them under Gmail label `NOUS/GitHub Actions/Failed Runs`, removed Inbox and Unread labels (archived and marked read).
- The connected Gmail actions expose label/archive/read operations but no create-filter operation. Thus existing notices are filed; a future-notification auto-filter has not been created. User can create a Gmail filter using sender `notifications@github.com` plus repository/workflow subject criteria, with action Skip Inbox, Mark as read, and Apply label `NOUS/GitHub Actions/Failed Runs`.

### Remaining acceptance gates
- Install/test the debug APK on the owner's Android phone; exercise Build282 navigation (Chat/Tasks/Research/Tools/More -> Explore/History), orientation, keyboard and TalkBack; verify Build283 catalog data on a live OpenRouter account without permitting paid use.
- Penpot install, key entry and real read-only selected-session check still require owner action.
- Dropbox archival of Build280/281/282/283 artifacts remains outstanding; GitHub artifacts are present but not copied to Dropbox.


## PR #7 CodeRabbit remediation — December 6, 2026 (CI pending)

A full CodeRabbit review was completed for PR #7. It reported one critical finding and a large backlog of major/minor findings. The critical finding was a non-exhaustive `when` over the Penpot inspection operation enum; this was fixed with an explicit `HIERARCHY_TREE` branch. The initial review also found release signing checks blocking unsigned tests/lint; those checks now run only at release APK packaging, and local `setup_and_build.sh` runs tests/lint/debug APKs without a keystore, adding signed release assembly only when all signing inputs and the keystore file are present.

Additional verified security/correctness remediations on the same source-migration branch:
- **OpenRouter pricing classification:** all fields in the model pricing object are examined. Any nonzero additional component (including reasoning or future pricing fields) classifies the model as paid; malformed/negative fields classify unknown. Tests cover reasoning and future surcharge fields.
- **OpenRouter free-model quota:** quota acquisition now runs for every model ID ending `:free`, even when paid routes are separately authorized. The account free-model daily and 20-RPM controls cannot be bypassed by disabling Free Only mode.
- **OpenRouter paid spend guard:** paid-model dispatch now refreshes `GET /api/v1/key` immediately before each paid request and fails closed if current monthly usage, key remaining limit or effective budget cannot be verified; checks local configured monthly budget against the greater of local recorded spend and authoritative OpenRouter monthly usage. Explicit paid authorization remains required; free-priced models are not incorrectly treated as paid by the guard.
- **Model-level image support:** router dispatch now prefers the selected route/model's explicit `supportsImages` value over provider-wide capability flags in both streaming and non-streaming paths.
- **Public research isolation / SSRF:** public page retrieval now delegates to Research Workspace's DNS-pinned, redirect-by-redirect public URL validator. Public research no longer attaches authenticated social WebView cookies; the legacy social scrape entry point delegates to cookie-free public retrieval.
- **Agent execution deadlines:** result verification is now bounded by both the step timeout and remaining task-wide budget. Timeout and parent cancellation are distinguished; parent cancellation propagates. Added regression test.
- **Backup restore boundary:** imported preference filenames are restricted to the current exporter-owned allowlist and secret/token/password/credential keys are rejected. Conversation history read errors now abort backup/restore/rollback instead of being treated as empty data. Successful rollback writes a durable `ROLLED_BACK` terminal marker before journal cleanup so interrupted cleanup cannot replay an already completed rollback over later legitimate writes. Added tests for preference allowlisting, set-valued preference restoration, real import outcome counts, and terminal-marker recovery.
- **Usage ledger:** monthly spend and request totals are now persisted independently of the capped 1,000-entry recent history, preventing history trimming from understating monthly spend and allowing budget checks to remain correct. Request IDs are separately deduplicated with a bounded per-month set.

### Current validation status
- Latest PR #7 source branch head: `270208c6a1b8f67c548af09b22cdaf5c95101dd4` at the last status check; the latest test commit is expected to supersede it as additional fixes land. The exact current branch head and latest CI run must be rechecked before merge decisions.
- Root workflow now includes Full/Lite debug and release unit tests, Full/Lite debug and release Lint, and Full/Lite debug APK assembly. No signing secrets are required for tests or lint; release APK signing is guarded only at package tasks.
- Latest workflow run after the initial security patches was #1233 and was pending; later commits may have superseded it. Do not claim these new PR #7 remediations pass until the latest-head run completes.
- PR #7 remains draft/open/unmerged. No merge authorization. CodeRabbit should be asked for a fresh review after current-head CI passes.

### OpenRouter source research
- OpenRouter's current `GET /api/v1/key` response exposes `usage_monthly`, nullable `limit_remaining`, `budgets`, and `effective_budget.remaining_usd`; the app now uses these authoritative fields before paid requests. Reference: https://openrouter.ai/docs/api/api-reference/api-keys/get-current-key and https://github.com/OpenRouterTeam/docs/blob/main/api_reference/limits.mdx
- OpenRouter documents `:free` model rate caps as 20 requests/minute and 50/day for accounts below the paid-credit threshold, with higher daily allowance after qualifying purchases; failed attempts count toward the daily cap. The app uses the account-specific `free_model_daily_requests` response instead of hardcoding the daily count. Reference: https://openrouter.ai/collections/free-models


### Follow-up corrections — December 6, 2026
- PR #7 exact latest branch head is `c9864e8b89bc5c65493f64f6a866c348255d5316`. Run #1233/#1234 exposed a workflow task-name issue: this Android project does not create `testFullReleaseUnitTest` / `testLiteReleaseUnitTest` tasks (its unit-test build type is Debug). Those unavailable tasks were removed. Release Lint variants remain in CI to verify release configuration does not require signing secrets. Latest-head run #1237 is queued; do not treat it as passed.
- Gmail housekeeping count corrected to **15** existing GitHub failed-run threads, all filed under `NOUS/GitHub Actions/Failed Runs`, archived and marked read (0 unread). Gmail connector does not expose filter creation, so future auto-filing still requires a manual Gmail filter.


### PR #7 divergence reconciliation plan
- Latest comparison after the December 6 documentation commits: PR branch is 115 commits ahead / 55 behind main, merge base `3cf81bc155aa570d5de3836735cea2fcf8af5e9e`. The 55 main-only commits affect README and 11 documentation files; the PR-only 300-file diff has **no filename overlap** with those 12 main-only files. After exact-head CI and fresh CodeRabbit review, the safe next step is a two-parent merge commit that preserves the PR source tree and adds the 12 non-overlapping main documentation files. This will resolve graph divergence without rebasing or force-pushing source history. Do not merge PR #7 itself without explicit owner approval.


## Build284 and Build285 artifact verification — December 6, 2026

Both integrated feature builds completed Full/Lite tests, Lint and debug APK assembly. Artifact ZIPs were downloaded independently; outer ZIP sizes/SHA-256 digests match GitHub artifact metadata. APK SHA-256 values match the diagnostics manifest. Inner source archive SHA-256 values match their embedded `.sha256` files.

### Build284 — Model Manager capability cards
- Branch: `feature/build284-model-manager-capability-cards`; commit: `ae1be2f83663a44844ebeb93151fc549c567de44`; versionCode 284 / versionName `1.10.247`.
- Run: https://github.com/rjmjr69/Nous/actions/runs/47616583612
- Tests: Full 521, Lite 521; total 1,042; failures/errors/skips 0. Lint and APK assembly passed.
- Source manifest: 130 source files. Inner source ZIP: 2,153,118 bytes; SHA-256 `6ce7454b9ec2fc07768ac48321584c3e276f77caeb47545ff234cab81ec4b231`.
- APKs: Full 48,971,852 bytes, SHA-256 `e84927e73d1ed7cad5324b5c2b6bf702e847f2e30ba3efa0b278719adf56cfe3`; Lite 26,157,966 bytes, SHA-256 `7f58fed4599b706ee45082b980a5bdf95300fb667a275eedf4062da3e21c4f8e`.
- Outer artifact ZIPs: diagnostics 514,552 bytes / `3b9183333634a12679e342b27da9e1b5f980a01a5e4555f646979d4a3b9022be`; APKs 61,981,563 bytes / `838070a43ea687bf0a11a5f2be738ad9737dd01864e1a6bf43428ed37318bf0a`; source 2,042,676 bytes / `bd68ac35a458b2623efe82c9bd2bd7994f928a7bb9ce3100ab724922739f789d`.

### Build285 — integrated Signal Loom + Model Manager
- Branch: `feature/build285-integrated-navigation-model-manager`; commit: `cb3e5e91cf02b35d91bea0a067af2f13474baa7f`; versionCode 285 / versionName `1.10.251`.
- Run: https://github.com/rjmjr69/Nous/actions/runs/47616896054
- Tests: Full 525, Lite 525; total 1,050; failures/errors/skips 0. Lint and APK assembly passed.
- Integrated Build282 compact navigation with Build283 model catalog intelligence and Build284 capability cards. Explore and History remain available in More and adaptive rail/drawer navigation.
- Source manifest: 131 source files. Inner source ZIP: 2,154,477 bytes; SHA-256 `3e7a433a0950298eb71d8ecccc0b6049b2babf06089f43964de356f5d9463f9c`.
- APKs: Full 48,971,852 bytes, SHA-256 `2a580920543e3fd5c19023f5be83a788f0af7dfc4c7ed70860fb9f51fd5e7de9`; Lite 26,157,966 bytes, SHA-256 `a38142900827295a7a6632830dd805cfa8f7928af3f90de624f65753882e900b`.
- Outer artifact ZIPs: diagnostics 518,259 bytes / `11ab28b74b49ede52f00ec1b7d7d52b2b13698f616e82b54100e2c415f9d7a5d`; APKs 61,995,423 bytes / `197030948ef2329ba3fd35b39dd2b7d02fb752a84cb41275b9a98f8fc9f6813f`; source 2,043,622 bytes / `d8688601a32eff9506985ff740d9580cd13f2609d471e3581bd473ed3397c084`.

**Release status:** These are debug APKs, not production-signed release APKs. Physical-device acceptance is still outstanding. Build284 and Build285 are separate branches; Build285 is the integrated build. Dropbox archival of these newly verified artifact ZIPs is still outstanding.


## Penpot read-only bridge — Build280 hierarchy compatibility update
- Penpot bridge workflow #27 passed: https://github.com/rjmjr69/Nous/actions/runs/47617598762. It rebuilt the standalone static plugin against five pinned Build280 read-only scripts, including hierarchy-tree inspection; the validator checks the exact five script hashes and rejects Penpot write API calls in the allowlisted scripts.
- Generated bundle commit: `b3427385b1ac37bc61bc12049e3fa7c988482953`. Plugin artifact: 21,533 bytes; SHA-256 `3d51d5f5688f28369e8be713b113e3dad66d2c53576ee588b8035750961aa8cc`. Manifest permissions remain exactly `user:read`, `content:read`, `library:read`.
- Updated the app's `PenpotBridgeManifestChecker` and its tests to pin that exact commit; updated plugin README install URL. GitHub Pages deployment is still skipped because Pages is not enabled in repository settings. Raw GitHub manifest is the current installation route, but actual Penpot browser CORS and phone installation must still be confirmed by the checker/device test.
- This standalone bridge uses a user-supplied Penpot MCP key held in JavaScript memory; it does not use OAuth and is not offline. The key is sent to Penpot's WebSocket endpoint over TLS; use a dedicated least-privilege key and revoke after testing if needed.


### Penpot bridge clean-branch correction — December 6
- The original `feature/penpot-readonly-plugin` branch is historically divergent (1,290 ahead / 157 behind main) and is **not** the merge candidate. A clean branch from main was created instead: `feature/penpot-readonly-bridge-clean`, with draft PR #8: https://github.com/rjmjr69/Nous/pull/8.
- Clean-branch Penpot workflows #34 and #35 passed; #35: https://github.com/rjmjr69/Nous/actions/runs/47618281505. Artifact size 21,533 bytes; SHA-256 `b81ede8ca6f199befaeb5961d3dd116f1f9d7398649f3818794954ae1336230f`. Manifest, plugin.js, icon.svg and built web assets were verified in the ZIP. The manifest carries only `user:read`, `content:read`, `library:read`.
- Current clean-branch generated bundle commit and manifest pin: `743f56289283a3e0dadabc788e14465c44936512`. The app checker and setup guide now pin this commit. PR #8 is draft, up to date with main, and not merged. Actual browser CORS/device acceptance remains outstanding; GitHub Pages is still disabled.


## PR #7 source-migration and security validation — December 6
- Exact reviewed branch head: `816849febfe31b101183c41a4ddd16f933448c15`; PR #7 remains draft/unmerged. CI run #1270 passed: https://github.com/rjmjr69/Nous/actions/runs/47618199969.
- Full tests: 523 passed; Lite tests: 523 passed; total 1,046; failures/errors/skips 0. Android Lint and Full/Lite debug APK assembly passed.
- Artifact ZIPs independently downloaded and verified against GitHub digests: diagnostics 576,728 bytes / SHA-256 `24308cd352887625e2add6405a939416e1164ee9efe87e420358d39da59b874d`; APKs 61,956,895 bytes / `0cf8de0ba382b53d2cd999ce3c2026bc3178a47ecc2d894d5b911acb3fdcd699`; source 2,024,840 bytes / `35cac11e65bd3241e0127f5157e30fa18212d3690f71615ce9fecd58a3a58f94`.
- Full APK `NOUS-v1.10.231-full-debug.apk`: 48,955,468 bytes, SHA-256 `8f49dfbac84527420a4f5440d4acb6b20cfdf043e7e04095f0843c84e9bddc5c`; Lite: 26,141,582 bytes, SHA-256 `9ba861b29e370327a5fcfc6c708466c4f5290b07917cd2a10da4cb0a29069767`. Inner source archive 2,133,995 bytes; SHA-256 `7a27e8242cfa75160da47987351eff8e0032f28ce0cb04d61f0fd437ac915443`, matching its embedded checksum. This migrated source manifest is Build277 / versionName `1.10.231`.
- Additional review fixes in this validated head: process-wide AgentJobStore transaction locking with concurrent-instance regression; checkpoint retention now preserves the submitted checkpoint and evicts history to fit the UTF-8 payload limit; task deadline is enforced before result verification; approval grant expiry is capped at its authorization envelope; declared action targets/destinations must be valid strings; blocked tools cannot resolve through ready siblings; read-only tools cannot declare approval-gated destinations; scheduler failures preserve saved inbox requests and do not block cancellation; public source preview requires HTTPS.
- Next: reconcile main's documentation commits into PR #7, obtain a fresh CodeRabbit review on the exact merged head, run CI again, inspect remaining findings. PR #7 is not merged.


## December 6 canonical continuation — Build285 and latest PR state

Use docs/NOUS_STATUS_2026-12-06_BUILD285.md as the single current engineering snapshot. This section supersedes older pending-run notes above; retain them as historical chronology.

- Integrated candidate: Build285 / 1.10.251, versionCode 285, branch feature/build285-integrated-navigation-model-manager, commit cb3e5e91cf02b35d91bea0a067af2f13474baa7f.
- CI run #1248 passed 525 Full + 525 Lite tests, Android Lint and Full/Lite debug APK assembly. No device acceptance or production signing is claimed.
- PR #7 latest head 6ac6bcd5aff428684a83d7c9c2db93f93b719474, run #1271 passed; draft/open/unmerged. Fresh review and owner approval required.
- PR #8 clean Penpot bridge head 9a3072622d90a4f2804995fd5a96c8975cd4641a; workflow #35 passed; draft/open. Actual browser/device acceptance remains open.
- Dropbox connected integration works; Build269 archive is verified. Latest integrated candidate artifacts still require connector upload and independent destination verification.

## Immediate execution queue

1. Keep PR #7 review and source migration moving; never merge without owner approval.
2. Start Build286 from Build285 as an isolated owner approval review-center increment; do not base it on the divergent legacy patcher line.
3. Continue OpenRouter model intelligence and free/paid policy tests independently of UI work.
4. Continue Signal Loom active-chat and Work Center Compose work independently of approval logic.
5. Validate Pollinations end-to-end and Penpot on-device rather than declaring either fixed from CI alone.
6. Archive the verified Full/Lite APK, source and diagnostics ZIPs to Dropbox; verify each destination after upload.
7. Keep physical-device acceptance and production signing as explicit gates.

## Research references

- OpenRouter limits and current free-model catalog: https://openrouter.ai/pricing and https://openrouter.ai/collections/free-models.
- Android security guidance: https://developer.android.com/privacy-and-security/security-tips and https://developer.android.com/privacy-and-security/risks/insecure-webview-native-bridges.
- OWASP mobile verification controls: https://mas.owasp.org/MASVS/03-Using_the_MASVS/.


## Build286 / Build287 parallel development — December 6

- Build286 branch: feature/build286-owner-approval-review-center; draft PR #10 against Build285. It selectively ports security hardening from PR #7 into the Build285 feature baseline and adds an owner approval review surface.
- Branch ancestry is divergent: Build285 is 42 commits ahead and PR #7 is 164 commits ahead from common merge base 6e0ad68f2647e3b845000881bbd83a118b26b7c6. Do not blind-merge.
- Build286 run #1300 failed on integration contract mismatches. The request model now carries paidUseAuthorized, OpenRouterFreeQuotaManager paid budget status is ported, and restore-read errors are checked. Latest Build286 run #1313 is in progress against commit caefb40ce6a9c9ce142abdf5baaab71cec3a5fd1.
- Build287 branch: feature/build287-response-only-zoom; draft PR #11 based on Build286. It removes global LazyColumn zoom and confines pinch/double-tap zoom to individual assistant response text. Run #1315 is pending.
- Both branches are debug-only work. No merge, release signing or device acceptance is authorized or claimed.


OpenRouter deep research (December 6, 2026): see [NOUS_OPENROUTER_RESEARCH_2026-12-06.md](docs/NOUS_OPENROUTER_RESEARCH_2026-12-06.md) for live key metadata, free-tier quotas, dynamic alias/provider routing, paid spend guards, model capability metadata and release test requirements.


## Latest CI and review update — December 6

- Build286 run #1313 failed only at unit-test compilation on a missing assertFalse import in the new route-capability test. Import corrected; run #1319 is now validating source commit 09f8930469af34a2e73edf9a2ccf07a243f12fe2.
- PR #7's explicit Penpot hierarchy dispatch review finding has been addressed and the thread resolved; run #1318 is validating the updated PR branch.
- Build287 response-only zoom CI run #1315 is pending.
- Preserve the rule: no candidate is called green until its exact source head completes Full/Lite tests, Lint and APK assembly.


## Dropbox archive inventory

Fresh listing confirms Build280 is the newest integrated artifact set currently in Dropbox. Build269/270/271 also remain present. Build284/285/286/287 are not archived in the inspected APK/source/diagnostics folders. Do not report backup complete until the connected integration uploads each artifact class and a fresh listing confirms exact filename and size.


## OS backup security correction

Build286 now explicitly declares Android 12+ data extraction rules and legacy full-backup rules. Both cloud and device-to-device transfer exclude all app-private data domains, while android:allowBackup remains false. This replaces the previous XML rules that included settings and AetherAI files. NOUS's own encrypted export/import remains the supported backup path. See the Android Auto Backup documentation: https://developer.android.com/identity/data/autobackup


## Next development increment — Build288

Proposed next increment after Build286/Build287 validation: connect AgentTaskExecutor to an in-memory owner approval inbox and AgentApprovalGrantManager, then execute one app-authored LOCAL_WRITE action that creates a note in the encrypted private workspace. No external connector, network action, paid API or background execution is enabled. Full execution sequence and security acceptance tests: docs/NOUS_BUILD289_FIRST_OWNER_APPROVED_LOCAL_ACTION_SPEC.md.


## Build288 development — December 6

- Branch: feature/build288-owner-approval-inbox; draft PR #12 based on Build286.
- Adds a bounded, process-local AgentApprovalInboxController exposing pending exact-action requests through StateFlow.
- Explicit Approve creates a single-use grant through AgentApprovalGrantManager; Deny, timeout, task cancellation, owner logout, guest activation, process cancellation and owner/guest state callback errors fail closed.
- Pending approvals are not persisted; process death cannot resume an action. Queue maximum is eight; wait maximum is two minutes.
- This is the approval-inbox foundation only. It does not yet connect a real action, external connector or paid API. The next increment wires one app-authored LOCAL_WRITE encrypted-note action and Compose UI.
- Latest CI run #1337 is pending against commit 5c395de96819db911c0b6f0310347a1a5e7fa1da.


## Build286 latest validation — run #1333

Build286 run #1333 passed against source commit 9623680f79401301fedd50101fd04468cffa28ed:
- Full: 559 tests passed, 0 failures/errors/skips.
- Lite: 559 tests passed, 0 failures/errors/skips.
- Full/Lite Android Lint passed with 181 non-blocking warnings per variant.
- Full/Lite debug APKs, source archive and diagnostics were produced.
- The previous DataExtractionRules warning is gone after explicit Android 12+ cloud/device-transfer exclusions and legacy backup exclusions.
- APK SHA-256: Full 40eb31c0409d94d68dc6f63dfa9fd5456a1a51909997038a91dea53e3e4e25cf; Lite fd5f4641af0ddc3d0cd19979d5aacceb54548174d58c9728b8eab44e287b7048.
- These remain debug APKs; phone installation and production signing are outstanding.

Build287 run #1338 reached unit tests and failed only because the test expected a NaN current scale combined with a valid zoom factor to remain at 100%; the correct safe behavior is to default the current scale to 100% and apply the valid zoom. The test now uses both invalid inputs for the reset case. Latest run #1343 is queued. The test now uses both invalid inputs for the reset case. Latest run #1343 is queued.


## Latest Build287/Build288 checkpoint — December 6

- Build287: the stale global zoom reference and test imports are corrected. Run #1338 found one incorrect test expectation for NaN current scale combined with valid zoom; the test now verifies the both-invalid fallback. Run #1347 is in progress.
- Build288: the owner approval inbox now re-evaluates AgentApprovalReviewPolicy at grant issuance, requires a fresh positive paid-budget verification callback for paid actions, and fails closed if owner/guest state checks throw. Run #1349 is in progress.
- Build288 remains an inbox foundation only. Build289 will wire the encrypted private-note action and Compose approval UI.


## Paid-action approval hardening — December 6

AgentApprovalReviewPolicy now treats explicit paid authorization as a paid action even when estimated cost is zero/unknown. Paid actions with unknown cost are blocked; paid actions with a known positive cost require both explicit owner authorization and a fresh positive budget-verification result. This policy is re-evaluated inside AgentApprovalInboxController at grant issuance, not only in the Compose card.

Exact-head CI after this change:
- Build286 run #1345 in progress.
- Build287 run #1347 in progress.
- Build288 run #1349 queued.


## Build287 gesture refinement

Response zoom now consumes only two-finger pinch gestures. One-finger scrolling and text selection remain available inside assistant responses. Double-tap resets the response to 100%; the zoom state remains independent per assistant message. Latest exact-head validation run #1351 is pending.


## Build288 validation — run #1349

Build288 owner approval inbox foundation passed against source commit bec1923414743e01403042a5a0663f003ef293aa:
- Full: 570 tests passed, zero failures/errors/skips.
- Lite: 570 tests passed, zero failures/errors/skips.
- Full/Lite Android Lint passed with 181 non-blocking warnings per variant.
- Full/Lite debug APKs, source archive and diagnostics were produced.
- Full APK SHA-256: 5b66b7b547f2a27fad4445d3f66a90b9e1248e939f7a311607f004037469f7e0.
- Lite APK SHA-256: 69fc9abddb67caac9a0b332f834429b67b1c65b00965a574100f911062ae6b26.
- This is the approval-inbox foundation only; no actual local or external action is wired. Build289 owns the first encrypted local-note action and Compose connection.


## Build287 CI correction

Run #1351 failed at Kotlin compilation because the detectTransformGestures import was removed while the separate image-preview zoom still uses it. The import has been restored; assistant response zoom continues to use the dedicated two-finger-only gesture handler. Latest exact-head run #1352 is queued.

## December 6 — parallel development checkpoint

### Validated feature branches
- Build286 / 1.10.255 — PR #10. Run #1345 passed; Full/Lite tests, lint and debug APK artifacts completed. This line contains the selective security reconciliation and owner approval review.
- Build287 — PR #11. Run #1352 passed after restoring the image-preview transform import. Assistant-response pinch zoom is per-message; only two-finger pinch is consumed, preserving one-finger scroll and selection.
- Build288 — PR #12. Run #1353 passed after removing duplicate approval cards. The process-local inbox remains bounded to eight requests/two minutes, revalidates the exact request at grant issuance, and fails closed on owner/guest errors. This is an inbox foundation, not an action executor.

### Active build branches
- Build289 / 1.10.267 — PR #13, branch `feature/build289-owner-approved-local-note`. Run #1364 is validating the first end-to-end owner-approved local action: one fixed LOCAL_WRITE tool creates a private note in app-private encrypted storage. The exact title, body and fixed destination are shown before approval; body is capped at 700 characters so the full content fits the approval preview. The Tasks Work Center displays saved notes after verified write. No network, external connector, paid API, shell, arbitrary path or background execution.
- Build290 / 1.10.271 — PR #14, branch `feature/openrouter-provider-intelligence`. Run #1356 is validating OpenRouter routing changes: free-only uses `provider.only` without forced `provider.order`, preserving adaptive provider selection inside the verified free allowlist; Smart leaves OpenRouter's adaptive router alone; Fastest explicitly requests latency sorting. `X-OpenRouter-Metadata: enabled` is parsed to attribute the selected provider/model when top-level metadata omits it.

### Penpot bridge security follow-up
- PR #8 remains the original read-only bridge draft with outstanding review findings.
- PR #15 stacks a hardening branch on PR #8: unconditional 48 KiB task-response cap, per-connection response binding to prevent stale task replies crossing reconnects, library deduplication before the eight-library cap, real SHA-256 tamper tests, read-only build job separated from privileged publication, and source-freshness gating before Pages deployment. Latest workflow run #43 is pending; prior runs #36–#41 exposed and corrected build-script issues.

### Source migration and coordination
- PR #7 remains draft. Run #1332 passed, and current source includes the exhaustive Penpot hierarchy branch, release-signing checks at signed package execution rather than Gradle configuration, preference restore allowlists, conversation read-error checks, and durable restore terminal markers. Code review state still needs a fresh review/owner disposition; do not merge solely on the green run.
- PR #9 remains documentation-only and keeps all feature branches isolated. PR #10–#15 remain draft and require review/explicit owner approval before merge.
- Dropbox's inspected build-artifact folders still lag GitHub: Build280 was the newest archived artifact set in the folders inspected; newer build outputs are available as GitHub Actions artifacts and have not yet been mirrored there.

### Safety and release
- All Android CI runs above produce debug artifacts only. No production signing, keystore rotation, release publication or merge was performed.
- Paid providers remain owner-authorized only; Build289's local note action is free/local and has no external side effects.

### Research references
- OpenRouter provider selection: https://openrouter.ai/docs/guides/routing/provider-selection
- OpenRouter adaptive-routing design update: https://openrouter.ai/blog/announcements/how-we-rebuilt-provider-routing/
- OpenRouter Chat Completions routing metadata header and response schema: https://openrouter.ai/docs/api/api-reference/chat/send-chat-completion-request

## Build289/Build290 validation results

- Build289 / 1.10.267 — PR #13, branch feature/build289-owner-approved-local-note. Run #1364 PASSED: Full 574/574 and Lite 574/574, zero failures/errors/skips; Android Lint and Full/Lite debug APK assembly passed. The first owner-approved encrypted local note is wired into Tasks/Work Center with exact title/body preview, fixed destination and saved-note listing. Lite APK SHA-256 290985700f3d99acfecdeae1b8f1adcea2ddf2662e5b0ea0b8aeaf5f1d2281c7; Full APK SHA-256 d639309ebf3fe372fdd94e40fc904459da2fbc7bbf6a3cd7c43b2aad1ae0256d.
- Build290 / 1.10.271 — PR #14, branch feature/openrouter-provider-intelligence. Run #1356 PASSED: Full 573/573 and Lite 573/573, zero failures/errors/skips; Android Lint and Full/Lite debug APK assembly passed. Free Only now preserves OpenRouter adaptive selection within the verified allowlist; Smart uses the default router; Fastest requests latency sorting; selected endpoint metadata populates provider attribution. Lite APK SHA-256 27e89e24fdd52bb6fb29db4b9b488e3630ae9008b0b48f8feed399ad05e6f601; Full APK SHA-256 a1e9e18476ab1c4eb40558631909f2a33b17e5b9ebe0e83705d8e076e3818835.


## Build291 — chat-requested private note (December 6)

- Draft PR #16, branch `feature/build291-chat-approved-local-note`, version 1.10.275 / code 291, stacked on Build289.
- Chat advertises the local-note tool only for an explicit note request; negative or unrelated messages do not receive the tool schema. The runtime independently checks the same intent gate.
- The model can propose title/body, but the full content and fixed NOUS encrypted private-notes destination must be approved by the owner. Build289's encrypted store and exact-action single-use grant remain the only write path.
- Owner denial/timeout/session change stops the current tool loop without retry. At most one note is created per user request. All other write-capable tools remain excluded.
- Full/Lite CI is pending on the latest exact head. Physical-device acceptance remains required.
- Specification: [NOUS_BUILD291_CHAT_NOTE_TOOL_SPEC.md](NOUS_BUILD291_CHAT_NOTE_TOOL_SPEC.md).


## December 6 — latest parallel development checkpoint

- **Build289 / PR #13:** encrypted private-note action passed exact-head run #1364. Full/Lite: 574 tests each, zero failures/errors/skips; Lint and debug APK assembly passed. This is a draft feature branch, not merged or device-accepted.
- **Build290 / PR #14:** OpenRouter adaptive provider routing and actual provider/model attribution passed run #1356. Full/Lite: 573 tests each; Lint and debug APK assembly passed. Free Only retains verified zero-price endpoint allowlisting, no fallback and BYOK owner attestation.
- **Build291 / PR #16:** explicit-intent chat integration for one owner-approved encrypted note passed exact-head run #1372. Full/Lite CI, Lint, debug APKs and artifacts succeeded. Other write tools remain excluded; denial/timeout stops the tool loop.
- **Penpot / PR #15:** security-hardening workflow run #43 passed pinned upstream build, plugin tests, bundle validation and guarded publication job. Pages deployment was skipped because Pages is not enabled.
- **Build292 / PR #17:** in progress on `feature/build292-openrouter-privacy-routing`. Adds an explicit owner-controlled OpenRouter privacy option requesting `zdr: true` and `data_collection: "deny"`, while preserving Free Only allowlists, zero-price caps, no-fallback and Fastest sorting. It is opt-in and fails closed if no eligible endpoint exists. Latest CI run #1380 is pending.

### Current gates
1. Complete Build292 Full/Lite CI and inspect exact-head diagnostics.
2. Perform owner-controlled phone acceptance for Build287 response zoom and Build289/291 private-note approval; verify real OpenRouter provider/model attribution.
3. Validate the current PR #15 head after its workflow-generated bundle commit; keep Pages deployment unclaimed until repository Pages is enabled.
4. Keep PRs #7–#17 separate; no merge, production signing or paid-provider authorization without owner approval.


## Additional review work — December 6

- PR #7 source migration: fixed the backup export boundary so the AES-GCM 16-byte authentication tag is included in the ciphertext/Base64 size cap; removed disabled automatic vault-mirroring callers that still eagerly serialized conversation history despite an empty passphrase; launch backup discovery now recognizes v4 and reads candidates through a bounded streaming reader. New boundary/discovery tests were added. Exact-head Full/Lite CI run #1392 is in progress.
- Build292: strict OpenRouter privacy request policy passed run #1380 on source head 50aa023de37afdc31b5d9ca0c865d86c234327981b; a changelog-only follow-up is being validated in run #1393.


### Exact-head revalidation — December 6
- Build290 follow-up current PR head 049655341118ef23446b46e6a07ac6c44d8a3129 passed run #1382 (Full/Lite tests, Lint, debug APKs, source archive and diagnostics).
- Build291 follow-up current PR head 4f60dedc2f48438818e63bc7cb0a84f90f46c60d passed run #1381 (Full/Lite tests, Lint, debug APKs, source archive and diagnostics).


## PR #7 source-migration review follow-up — current scope

- Added an explicit Android Network Security Configuration: cleartext is denied by default and permitted only for localhost/loopback hosts; external HTTP remains blocked.
- Updated Android Studio minimum guidance to Panda 3 (2025.3.3 Patch 1) or newer for the API 37 / AGP 9.1.1 baseline.
- Source verifier now rejects root-level NOUS ZIP inputs and legacy ZIP/patcher workflow references.
- Restore rollback now journals each imported conversation ID before its file write and deletes only those IDs. A concurrent owner chat created during restore is not inferred as an import and is preserved.
- The same transaction-aware import callback is used for both encrypted system backups and legacy workspace bundles. Added regression coverage for concurrent chats and interrupted restore recovery.
- Exact-head Full/Lite CI run #1408 is in progress; the Windows Gradle bootstrap and remaining review findings are still open.


### Build292 exact-head validation complete
- Current PR #17 head 2bb33a7bad1e7e66903874e67beb02eacac2dbba passed run #1393. Full/Lite unit tests, Android Lint, Full/Lite debug APK assembly, source archive and diagnostics succeeded. Real OpenRouter endpoint acceptance and handset UI acceptance remain open.


### Build292 diagnostics refinement — December 6
- Live Context and Copy Diagnostics now include the OpenRouter strict-privacy setting state (ZDR and data-collection denial requested) alongside actual provider/model, routing mode, eligible routes, Free Only and fallback state. This makes the owner-controlled privacy constraint visible in the same diagnostic artifact used to inspect route attribution.
- Exact-head validation of the diagnostics UI and changelog is pending in run #1410; previous Build292 source and docs head passed run #1393.


### Build292 diagnostics validation complete
- Exact PR #17 head 433f3144f2d28b8e38f8496a74e92c6cd5f48d1a passed run #1410. Strict-privacy state is visible in Live Context and Copy Diagnostics beside actual provider/model, route mode, eligible route order, Free Only and fallback state. Full/Lite tests, Lint, APK assembly, source archive and diagnostics passed.


## Build280 source-migration review reconciliation
See [NOUS_BUILD280_REVIEW_RECONCILIATION_2026-12-06.md](NOUS_BUILD280_REVIEW_RECONCILIATION_2026-12-06.md) for the fixes now implemented, the remaining CodeRabbit findings, current CI heads and explicit merge gate.


## Additional PR #7 review fixes — December 6
- Attachment previews now default to empty, preventing accidental persistence of full Base64 image payloads when a producer omits the thumbnail.
- Penpot token inventory enumerates only the remaining prefix that fits the 30-token output cap.
- OpenRouter reasoning-detail accumulation tracks encoded size incrementally, preserves exact final-size validation and stops immediately when the reasoning stream becomes incomplete.
- Removed the unused conflicting connector approval helper; the active approved-connector execution path remains unchanged.
- Added regression tests for attachment preview privacy, bounded Penpot token enumeration and OpenRouter reasoning delta aggregation/oversize rejection. Latest exact-head CI run #1420 is pending.


## Feature branch dependency map — verified December 6

| PR | Build | Base branch | Integration note |
|---|---|---|---|
| #10 | 286 | Build285 integrated navigation/model-manager branch | Security/approval review base |
| #11 | 287 | Build286 | Response-only zoom; sibling of Build288 |
| #12 | 288 | Build286 | Owner approval inbox foundation |
| #13 | 289 | Build288 | Encrypted private-note storage/action |
| #14 | 290 | Build288 | OpenRouter provider intelligence; sibling of Build289 |
| #16 | 291 | Build289 | Chat request → one owner-approved private note |
| #17 | 292 | Build290 | Strict OpenRouter privacy routing |

**Integration rule:** keep sibling branches separate while they are under review. Build289 and Build290 both descend from Build288; Build291 descends from Build289; Build292 descends from Build290. To produce a combined release, first integrate/rebase Build289 and Build290 onto one reviewed baseline, then rebase Build291 and Build292 onto that combined baseline and run full Full/Lite CI. Do not merge Build291 and Build292 as if they were a single linear stack. Build287 is an independent UI child of Build286. PR #15 is a follow-up to Penpot bridge PR #8. PR #7 remains a source-migration path to main, with its own review reconciliation.


> **CANONICAL STATUS OVERRIDE — December 6, 2026 (Build292)**
>
> This section supersedes older build numbers and pending-run statements elsewhere in this document. The latest documented engineering milestone is Build292 (version 1.10.279), not Build281. Feature PRs remain separate drafts; a higher build number does not imply that sibling branches have been combined into one APK.
>
> **Verified exact-head CI:** Build289 PR #13 run #1364 (574 Full + 574 Lite tests); Build290 PR #14 run #1382; Build291 PR #16 run #1381; Build292 PR #17 run #1410. Build290–292 validation includes Full/Lite tests, Android Lint, Full/Lite debug APK assembly, source archive and diagnostics. Build292 run #1410 also covers strict-privacy state in Live Context and Copy Diagnostics.
>
> **Other verified work:** Penpot hardening PR #15 run #43 passed plugin build/tests, bundle validation and guarded publication; Pages deployment was skipped because Pages is not enabled. PR #7 source-migration follow-ups passed run #1411; later attachment-preview, Penpot token-cap, OpenRouter reasoning accumulator and connector-helper fixes are reported in exact-head runs #1428/#1429, whose final status must be checked before claiming completion.
>
> **Open owner/device gates:** Build287 response zoom and Build289/291 private-note flows need phone acceptance; OpenRouter provider/model attribution and strict-privacy routing need a real request; PR #7 still needs remaining CodeRabbit reconciliation and exact-head confirmation; PR #15 current head needs confirmation after its generated bundle commit. No merge, release signing or paid-provider authorization has occurred.
>
> **Integration topology:** Build289 and Build290 are siblings off Build288; Build291 continues Build289; Build292 continues Build290. Build287 continues Build286. A combined release baseline must explicitly reconcile these branches and pass a fresh full CI run. Do not equate independent PR success with a combined application.
>
> **Current owner safeguards:** Free Only remains default; paid routes require explicit owner authorization and budget preflight; strict OpenRouter privacy is opt-in and is not a legal compliance guarantee; no automatic paid fallback; model output never grants execution authority; consequential local writes require exact owner approval; no production signing or merge without explicit owner approval.


## Build293 active development — PR #18

**Branch:** feature/build293-openrouter-privacy-response-zoom  
**Base:** feature/build292-openrouter-privacy-routing  
**Version:** 1.10.280 / versionCode 293  
**CI:** Run #1438 is currently in progress; no passing result is claimed.

Build293 carries Build292's OpenRouter strict-privacy routing into a candidate that also includes Build287's assistant-response-only pinch zoom. The implementation uses independent saveable state per assistant response, clamps zoom to 80%–240%, and double-tap resets the selected response. User-message size, composer, app chrome, one-finger scrolling, text selection and image-preview gestures are intended to remain unaffected. Regression tests cover zoom bounds and invalid inputs.

Build289/291 encrypted private-note functionality is not included in Build293 and remains on its own branch. This PR is draft only; no merge, release signing or paid-provider authorization has occurred. Physical-device acceptance remains required.
