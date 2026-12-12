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

# CURRENT CHECKPOINT — December 12, 2026 (Build364 GitHub cleanup)

- Current main: `aad1162e81ec0a36c5eed678a0fb1f1043f0b090`.
- Build363 remains the latest app/integration milestone; Android version 1.10.321 / versionCode 334. Build364 is documentation-only; no APK/version bump.
- PRs #124–#129 remain open drafts, 10 commits behind main and diverged from merge base e51758d.
- Exact-head CI results: #124 pass; #125 fail Lite APK budget (29,914,949 B vs 29,360,128 B; 554,821 B over); #126 pass; #127 pass; #128 pass; #129 pass.
- Remaining device acceptance: #124 Lifecycle ARM64; #126 Activity/Core ARM64; #127 Ktor ARM64 networking; #128 minified Lite Tink crypto/grant-store; #129 GUI phone acceptance.
- Branch search returned 248 branches across three pages. No branch ref deletion or force update performed; no branch-delete tool is available through the connected GitHub actions.
- Dropbox artifact freshness remains behind latest engineering milestone; latest previously verified APK archive set was Build280. Do not claim a Build363/364 backup until the exact files are present and size-verified in Dropbox.

---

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

## Build293 exact-head validation — run #1438

- PR #18 (`feature/build293-openrouter-privacy-response-zoom`) passed all workflow jobs on head `1e60cc443d8810b7e5da5b40a57e787ec602ca0f`.
- Full/Lite unit tests, Android Lint, Full/Lite debug APK assembly, APK metadata, committed source archive, diagnostics/reports and artifact uploads all succeeded.
- Build293 combines Build292 OpenRouter strict-privacy routing with assistant-response-only pinch zoom (0.8x–2.4x, double-tap reset per response). This is CI validation only; phone gesture acceptance and a real OpenRouter request remain open.
- PR #18 remains draft/unmerged pending review and device acceptance. Build289/291 encrypted note work remains a sibling branch and is not in this APK.

# NOUS — Current Development Status

> **Canonical checkpoint — December 6, 2026:** Build293 (1.10.280 / versionCode 293) now passes exact-head GitHub Actions run #1438: source verification, Full/Lite unit tests, Android Lint, Full/Lite debug APK assembly, APK metadata, source archive, diagnostics and artifact uploads. Phone acceptance and live OpenRouter request verification remain outstanding. PR #18 is still draft and unmerged. Feature branches remain stacked/sibling dependencies, not one combined APK. See [Build293 status](docs/NOUS_STATUS_2026-12-06_BUILD293.md) and [continuation handoff](docs/NOUS_MASTER_HANDOFF_2026-12-06_BUILD293.md).

**Updated:** December 4, 2026, 18:45 EST  
**Active integration branch:** [Build241 — Secure OpenRouter Unified](https://github.com/rjmjr69/Nous/tree/feature/build241-secure-openrouter-unified)  
**Latest CI:** [Run #838](https://github.com/rjmjr69/Nous/actions/runs/47449222005) — pending; final validator corrections are included.

## Verified parallel build matrix

| Build | Focus | CI | Tests | APK evidence |
|---:|---|---|---:|---|
| 236 | Exact-scope permissions + authenticated backup v4 + transactional restore | #804 passed | 313 / 61 suites | 46,143,474 B |
| 237 | OpenRouter universal endpoint routing + BYOK attestation | #808 passed | 306 / 64 suites | 46,127,090 B |
| 238 | Optional local runtime; Full/Lite variants | #816 passed | 307 Full + 307 Lite | 46,127,466 B Full; 22,051,034 B Lite |
| 239 | OpenRouter account quota intelligence | #827 passed | 316 / 66 suites | 46,143,474 B |
| 240 | Attempted Build239-to-Build236 security port | #829–832 failed at integration gates | No APK/test acceptance | Superseded; not a candidate |
| 241 | Build236 security/backup base + Build237/239 OpenRouter | #838 pending | Pending | Pending |

Successful tests have zero failures, errors and skips. All listed APKs are debug builds; CI success does not establish physical-device acceptance or production signing.

### Verified APK SHA-256
- Build236: `60e1b4dcfeba566a03ec8ca0cc045a25a5a38cb5ff073d646819f652d9738a37`
- Build237: `2690d4f5161db95695753cd0ac1d43bb35ae75a26bbe1c4d943207fd081dafad`
- Build238 Full: `4edd9c49862b404709463cfd6b6b4a388b5f90708a519cbe4cdaa31ced7fc098`
- Build238 Lite: `08c0dfa04afdc0f0fae795a3eb4c5ad591f77f7048ea687f4405bb373dcf0771`
- Build239: `8d28a750d5bcfb60ae85e75ccfb29537884c669aec4adfd782915bfc8dc22950`

## Parallel workstream boundaries
- Build236: secure workspace/backup/restore and exact-scope permissions.
- Build237 + Build239: OpenRouter provider routing and quota protection.
- Build238: optional local runtime and Full/Lite packaging.
- Build241: isolated combined candidate.
- Build240: retained failed experiment only. Its Build239 base lacked Build231 encrypted ResearchWorkspace restore APIs; Build241 uses the correct Build236 base.
- No automatic merging or overwriting of feature branches.

## Next actions
1. Complete Build241 CI run #838.
2. Correct only evidence-backed failures and rerun on Build241.
3. Inspect test XML, APK metadata/hash, source ZIP, CodeQL and Android Lint.
4. After Build241 passes, prepare Build242 to port Build238's optional local-runtime Full/Lite distribution onto the secure OpenRouter line.
5. Keep device acceptance, release signing and merge approval as separate owner gates.

---

## Build236 integration plan prepared — awaiting owner direction

A detailed no-code proposal is saved at docs/superpowers/plans/2026-12-04-build236-integrated-security-backup-capability.md. It recommends a new isolated branch based on Build231, then porting Build233 authenticated backup v4 and transactional restore hardening, Build235 capability planning, and Build230 exact-scope owner grants. It preserves existing branches and keeps capability grants, exact-action approvals and paid-use authorization separate. No Build236 branch or source code has been created.

# NOUS Build History and Parallel Branch Matrix

**Last verified:** December 4, 2026  
**Repository:** https://github.com/rjmjr69/Nous

This file records CI evidence and branch isolation. A green CI run means the source patch, Android build/tests, CodeQL, Lint and artifacts passed as stated; it does not prove real-device behavior, release signing or branch integration.

## Recent authoritative candidates

| Build | Branch | CI run | Result | Scope / note |
|---|---|---:|---|---|
| 226 | feature/build226-openrouter-endpoint-routing | #739 | Full CI pass | OpenRouter endpoint routing; Dropbox APK/source/diagnostics verified |
| 227 | feature/build227-action-provenance-envelope | #613 | Full CI pass | Action provenance envelope |
| 228 | feature/build228-encrypted-research-workspace | #623 | Full CI pass | Keystore-encrypted Research Workspace; device migration/Keystore invalidation pending |
| 230 | feature/build230-permission-necessity | #660 | Full CI pass | Exact-scope capability requirements, host grant callback default-deny; no grant UI/durable grant manager yet |
| 231 | feature/build231-encrypted-workspace-backup-portability | #716 | Full CI pass | Build229 + Build228 baseline, portable workspace v3; 58 suites / 290 tests |
| 233 | feature/build233-portable-research-workspace-backup | #747 | Full CI pass | Build228 baseline, authenticated System Backup v4 and portable workspace codec; 56 suites / 289 tests |
| 234 | feature/build234-capability-explorer | #741 | Full CI pass | Build206 catalog integration and owner-only Capability Explorer UI |
| 235 | feature/build235-capability-aware-task-intake | #753 | Full CI pass | Build227 provenance + Build229 trusted intent + capability planning; 59 suites / 288 tests |

## Earlier verified core branches

| Build | Branch | Latest verified CI | Result |
|---|---|---:|---|
| 209 | feature/build209-openrouter-tool-calling | #429 | Success |
| 210 | feature/build210-backup-restore-reliability | #442 | Success; owner phone test found credential restore defect |
| 211 | feature/build211-restore-keys-pin-autounlock | #448 | Success; owner phone acceptance remains partial |
| 212 | feature/build212-credential-restore-roundtrip | #451 | Success; phone restore acceptance pending |
| 213 | feature/build213-trusted-tool-runtime | #457 | Success |
| 214 | feature/build214-openrouter-chat-tool-loop | #467 | Success |
| 215 | feature/build215-tool-loop-coordinator | #568 | Success |
| 216 | feature/build216-free-only-security-hardening | #578 | Success |
| 217 | feature/build217-notification-owner-session-hardening | #575 | Success; original fork |
| 217 integrated | feature/build217-integrated-from-build216 | #579 | Success; retains Build216 IPv6/Free Only hardening |
| 218 | feature/build218-strict-openrouter-tool-batches | #581 | Success |
| 219 | feature/build219-combined-openrouter-notification-hardening | #584 | Success |
| 220 | feature/build220-restore-navigation-ux | #585 | Success |
| 221 | feature/build221-durable-task-checkpoints | #586 | Success |
| 222 | feature/build222-agent-task-runtime-recovery | #591 | Success |
| 223 | feature/build223-agent-task-orchestration | #594 | Success |
| 224 | feature/build224-durable-agent-jobs | #597 | Success |
| 225 | feature/build225-agent-job-store-integrity | #601 | Success |

## Retained parallel experiments / supersession

- Build230 workspace export/import (run #664) passed CI, but the codec is superseded by Build231/Build233. Retain for history; do not merge.
- Build234 capability-aware task intake (run #671) passed CI, but Build235 is the newer candidate: it includes provenance/intent and defaults unpriced tools to UNKNOWN. Do not merge both.
- Build231 capability-aware task intake has no recorded CI run; superseded by Build234/Build235.
- Build230 encrypted workspace export/import has no recorded CI run or verified artifact; experimental only.
- Build230 adaptive expressive GUI is a design/mockup branch, not production code.
- feature/quality-engineering-roadmap has no recorded CI run; documentation track.
- feature/guest-agent-foundation run #422 passed; historical foundation, later task-runtime work supersedes parts of it.

## Artifact archive

All paths below were verified in Dropbox. These are ZIPs of CI artifacts; each contains a debug APK, source archive or diagnostics as named.

- Build226: /NOUS/Builds/APK/Build226-debug-APK-run739.zip; /NOUS/Builds/Source/Build226-patched-source-run739.zip; /NOUS/Builds/Diagnostics/Build226-diagnostics-run739.zip
- Build230 permission: /NOUS/Builds/APK/Build230-Permission-NOUS-1.10.184-run660.zip; /NOUS/Builds/Source-Archives/Build230-Permission-source-run660.zip; /NOUS/Builds/Diagnostics/Build230-Permission-diagnostics-run660.zip
- Build231: /NOUS/Builds/APK/Build231-debug-APK-run716.zip; /NOUS/Builds/Source/Build231-patched-source-run716.zip; /NOUS/Builds/Diagnostics/Build231-diagnostics-run716.zip
- Build233: /NOUS/Builds/APK/Build233-debug-APK-run747.zip; /NOUS/Builds/Source/Build233-patched-source-run747.zip; /NOUS/Builds/Diagnostics/Build233-diagnostics-run747.zip
- Build234: /NOUS/Builds/APK/Build234-debug-APK-run741.zip; /NOUS/Builds/Source/Build234-patched-source-run741.zip; /NOUS/Builds/Diagnostics/Build234-diagnostics-run741.zip
- Build235: /NOUS/Builds/APK/Build235-debug-APK-run753.zip; /NOUS/Builds/Source/Build235-patched-source-run753.zip; /NOUS/Builds/Diagnostics/Build235-diagnostics-run753.zip

## Important integration boundaries

Build231 and Build233 are not successive builds on the same baseline:
- Build231 includes Build229 trusted-intent/action-provenance work and portable workspace v3.
- Build233 is based on Build228 and adds the authenticated v4 backup envelope and portable workspace codec, but lacks Build229's trusted-intent additions.
- Build235 includes Build227/Build229 plus capability planning, but not Build233's v4 backup or Build230's exact-scope capability grant callback.

Proposed Build236 integration (not started): retain Build231's Build228/Build229 security baseline, port Build233's v4 backup with transactional rollback fixes, add Build235 capability planning and Build230 exact-scope grants. Keep capability grant, exact action approval and paid-use authorization as separate host-enforced checks. This requires an isolated branch and owner-approved integration direction; do not merge existing forks.

## Release and device acceptance

All APKs listed here are CI-generated debug APKs. None is release-signed. Device testing remains outstanding for cross-device Research Workspace export/import, wrong-passphrase/corrupt backup rejection, replacement confirmation, Keystore invalidation, credential restore, task recovery and GUI behavior. Do not call a debug artifact released.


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


## Build280 wrapper and restore review update
- Windows and Unix Gradle bootstrap scripts now read the pinned Gradle distribution URL and verify the official SHA-256 before extraction; the Gradle 9.3.1 binary checksum is pinned. See [Build280 review reconciliation](NOUS_BUILD280_REVIEW_RECONCILIATION_2026-12-06.md).
- Run #1411 passed the backup/restore, v4 discovery, loopback network and source-verifier changes on source head a7329afd0fd1059e71beff62f1ed60a508b2cb03. Wrapper/checksum follow-up source head ecf323bb8b48301c12b2ac738371cbb6ca2a1339 is pending exact-head run #1418.


## Additional PR #7 review fixes — December 6
- Attachment previews now default to empty, preventing accidental persistence of full Base64 image payloads when a producer omits the thumbnail.
- Penpot token inventory enumerates only the remaining prefix that fits the 30-token output cap.
- OpenRouter reasoning-detail accumulation tracks encoded size incrementally, preserves exact final-size validation and stops immediately when the reasoning stream becomes incomplete.
- Removed the unused conflicting connector approval helper; the active approved-connector execution path remains unchanged.
- Added regression tests for attachment preview privacy, bounded Penpot token enumeration and OpenRouter reasoning delta aggregation/oversize rejection. Latest exact-head CI run #1420 is pending.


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


## 6 December 2026 — Build294 feature stack and Build285 source-tree port

- Build294 feature stack is consolidated through Build286: PR #20 → #18 → #17 → #14 → #12 merged in dependency order. PR #10 is the remaining parent integration into Build285; exact-head CI #1510 is pending.
- PR #8 Penpot read-only bridge merged to main after PR #15 hardening. Run #43 validated the plugin source and guarded publication; Pages is not enabled.
- PR #7 committed-source migration remains draft. PR #22 ports Build285 compact navigation, OpenRouter capability metadata and Pollinations Quest-only image generation onto that hardened source tree.
- No Android feature line is merged to main yet. Final merge requires PR #7/#22 integration, a clean Full/Lite CI run, and phone acceptance.
- OpenRouter privacy filters are request-level only; account-level Safety Retention must be configured separately by the owner for a zero-retention posture.



## December 6, 2026 — Build295 mainline Work Center and Build299 GUI continuation

- PR #32 merged the stateless Signal Loom Work Center component to `main`. Exact-head run #1618 passed Full and Lite unit tests (590/590 each, 101 suites each), Full/Lite Android Lint, debug APK assembly, metadata, source archive and diagnostics uploads. Physical-device acceptance remains open.
- PR #36 merged a trusted-intent matching positive-control test; it does not change production authorization behavior.
- Mainline app Gradle metadata still reports Build285 (1.10.251 / code 285). Replacement PR #38 targets Build295 metadata (1.10.282 / code 295); exact-head validation is pending. PR #35 is superseded and must not be merged.
- Build297 Pollinations redirect hardening PR #29 passed exact-head push run #1648.
- Build296 selective source-tree integration PR #31: PR run #1651 passed; push run #1650 was in progress at the 5:45 PM EST checkpoint.
- Build298 Work Center navigation PR #34: push run #1656 in progress; GitHub reported `mergeable=false` at checkpoint.
- Build299 Work Center activity polish PR #37: push run #1657 and PR run #1658 in progress on head `39f1e8faa4ed1a0f2bef4239ef1cf9a99f320a0a`.
- Exact current heads, destinations, and remaining gates are maintained in [live status](NOUS_STATUS_2026-12-06_BUILD299.md) and [branch inventory](NOUS_BRANCH_INVENTORY_2026-12-06.md).

## December 6, 2026 — Build300 privacy disclosure and live handoff refresh (approximately 5:55 PM EST)

- Created/verified Build300 PR #39: `feature/build300-openrouter-privacy-disclosure` → Build299; version 1.10.287 / code 300; exact head `e05e319abed12d742508938c01d3a5891750720a`.
- Build300 adds accurate strict/standard OpenRouter privacy copy, test coverage, KDoc clarification, changelog and push CI trigger. It does not change request routing, cost, permissions, network calls, external writes or background behavior.
- Exact-head Build300 PR run #47713044919 and push run #47713039431 were in progress.
- Build299 PR #37 PR run #47713019584 was in progress.
- Build298 PR #34 push run #47712991348 was in progress; latest PR query reported mergeable=true.
- Build296 selective integration PR #31 exact-head PR #47711370504 and push #47711364709 both passed.
- Build295 metadata PR #40 is the latest replacement (v3) based on current main; exact-head PR run #47712827374 was in progress. PRs #38 and #35 are superseded.
- Re-read GitHub README, Start Here, master handoff, project map, universal roadmap, session log, resume order, Build history, provider research and Work Center design/spec. Re-read Dropbox Project Control Center and Dropbox recovery handoff/status. The Dropbox Control Center still contained Build277-era priorities and must be refreshed.
- Updated GitHub entry-point documents and created Build300 status/master handoff. Physical-device acceptance, actual image generation, actual provider attribution, owner account ZDR-only configuration and release signing remain unverified/owner-gated.

## December 6, 2026 — Build298/299 exact-head CI completed; Build301 in progress

- Build298 PR #34 exact-head push run #47712991348 (run #1675) passed source verification, Full/Lite tests, Android Lint, Full/Lite debug APK assembly, metadata, source archive and diagnostics. Diagnostics: Full 590/590 across 100 suites; Lite 590/590 across 100 suites; zero failures/errors. Full APK SHA-256 `2f729e0bffcd7c76e3756188654aba2fb87b68ab0082921188810cbd784eac55`; Lite `8164514501e09f16453c6cbd2198bb42228d2e8685ef1602e2d10adee7ca7d39`. Debug only.
- Build299 PR #37 exact-head PR run #47713019584 (run #1680) passed source verification, Full/Lite tests, Android Lint, Full/Lite debug APK assembly, metadata, source archive and diagnostics. Diagnostics: Full 592/592 across 100 suites; Lite 592/592 across 100 suites; zero failures/errors. Full APK SHA-256 `6c5b367137944061e82068e12f094a9efa49872632f6e1787804eed1fd3cf06a`; Lite `2ce02c00279ad14fd25547f3e1f58f67dcd8ece1c73539ffc020e57ee9473e6c`. Debug only.
- Build300 PR #39 passed exact-head PR #47713044919 and push #47713039431; Full/Lite 594/594 each across 100 suites, zero failures/errors/skips, Lint, APK assembly, source archive, metadata and diagnostics. Full SHA-256 `5b5574598731cd9fd49a990804472f2ce72f41ecec6c239f49bb577e050a9e15`; Lite `f23f5e5393b879f3801a8cdecde60a86e7c56f9313eac327df5504687e90d0a8`.
- Build295 metadata PR #40 exact-head PR #47712827374 passed all workflow steps.
- Build301 PR #41 exact head `ab37d27251fac0909c582eaa6cc35709aa4fe341`; push #47713572635 and PR #47713578141 were still in progress at the 6:05 PM EST checkpoint.
- PR #7 source migration remains 202 ahead / 34 behind main, 325 changed files, diverged and mergeable=false. Do not merge or force-push as-is.
- See [Build301 live status](NOUS_STATUS_2026-12-06_BUILD301.md) for the authoritative current PR matrix and owner gates.


## Build301 PR-event validation milestone — December 6, 2026, approximately 6:15 PM EST

Build301 exact-head pull-request run #47713578141 (run #1688) **passed**:
- Full unit tests: 596/596 across 101 suites; zero failures/errors.
- Lite unit tests: 596/596 across 101 suites; zero failures/errors.
- Full/Lite Android Lint passed.
- Full/Lite debug APK assembly passed.
- APK metadata, source archive, diagnostics, test/lint reports and artifact uploads passed.
- Source verification reports versionName 1.10.288 / versionCode 301 and 138 source files.
- Full debug APK SHA-256: `514b781d0e18cd3515cab4a024e2c238b57558be308328ecd47cb41de9d450aa`.
- Lite debug APK SHA-256: `0db085b72f9855c68f1dfba76fb79ed43c100ef3e8d52de592ac0e6e745af4db`.
- Debug builds only; not release-signed.

Build301 push run #47713572635 was still in progress at this checkpoint. Do not mark the complete Build301 workflow matrix green until that push run also succeeds.


## Build301 complete exact-head CI milestone — December 6, 2026, approximately 6:20 PM EST

Both Build301 workflow events now passed on exact head `ab37d27251fac0909c582eaa6cc35709aa4fe341`:
- PR run #47713578141 (run #1688): success.
- Push run #47713572635 (run #1687): success.
- Each run passed source verification, Full/Lite unit tests, Full/Lite Android Lint, Full/Lite debug APK assembly, APK metadata, source archive, diagnostics/test/lint reports and artifact uploads.
- Each run: Full 596/596 tests across 101 suites; Lite 596/596 across 101 suites; zero failures/errors.
- PR run #1688 Full APK SHA-256 `514b781d0e18cd3515cab4a024e2c238b57558be308328ecd47cb41de9d450aa`; Lite `0db085b72f9855c68f1dfba76fb79ed43c100ef3e8d52de592ac0e6e745af4db`.
- Push run #1687 Full APK SHA-256 `a7e11a651850e92cf9c6fb94445800dfa8c0000a4a3f525338511825b4fb92eb`; Lite `3ae5143066ba5774915269bb4c0e0261b057ea6eabeacd5397db4ec0d57c8507`.
- Both sets are debug APKs, not release-signed. Artifacts are present on GitHub Actions and have not been uploaded to Dropbox in this session.

Official OpenRouter API reference for listing model endpoints explicitly documents Bearer authentication for `GET /api/v1/models/:author/:slug/endpoints`. Therefore the Build301 fix preserves the Authorization header but disables redirect following, rather than removing required authentication. Reference: https://openrouter.ai/docs/api/api-reference/endpoints/list-endpoints.


## December 6, 2026 — Build302 OpenRouter endpoint health intelligence

- Created Build302 PR #42: feature/build302-openrouter-endpoint-health-intelligence → Build301; version 1.10.289 / code 302; current head 4b3f30a7156a48d32413677baee5394ad4064262.
- Added optional OpenRouter provider status, uptime (5m/30m/1d), latency p50/p75/p90/p99 and throughput p50/p75/p90/p99 to endpoint catalog parsing and cache persistence/restore.
- Added defensive metric parsing and tests confirming health metadata does not alter verified-free endpoint eligibility.
- Health is informational only; no route ranking, selection, fallback, price policy, permissions, paid calls, external writes or background behavior changed.
- Exact-head push run #47714720766 pending and PR run #47714725780 queued after correction of Build302 push/PR workflow branch filters.
- Official OpenRouter endpoint-list docs show the health fields and bearer authentication: https://openrouter.ai/docs/api/api-reference/endpoints/list-endpoints.
- Build301 PR #41 fully passed push #47713572635 and PR #47713578141, each 596 Full + 596 Lite tests across 101 suites, Lint, debug APK assembly, source archive and diagnostics. Debug only; artifacts remain on GitHub Actions and are not Dropbox-backed or phone-tested.
- Updated README, Start Here, master handoff, project map, Universal Assistant Roadmap, completion roadmap, provider research, Build302 status/master handoff/branch inventory/resume order, and Dropbox Project Control Center.


## December 6, 2026 — Build303 Model Manager endpoint health UI

- Created Build303 PR #43: feature/build303-openrouter-endpoint-health-ui → Build302; version 1.10.290 / code 303; exact head aa651b8cc60536d56ac2e042e5f936d1f4757d2d.
- Model Manager now displays a provider health snapshot below the OpenRouter catalog summary: raw status code, 30-minute uptime, p50 latency and p50 throughput; up to four endpoint rows; explicit unavailable/stale messaging.
- Added pure presentation helper and tests proving raw status codes are not interpreted and missing metrics are not labeled healthy.
- Health remains informational; no routing order, Free Only, price, tool eligibility, fallback, permissions, network calls, background tasks, paid API use or external writes changed.
- Build303 push #47715066618 and PR #47715079160 in progress.
- Build302 endpoint health data PR #42 push #47714720766 and PR #47714725780 in progress.
- Build301 PR #41 fully passed both exact-head CI events: 596 Full + 596 Lite tests across 101 suites each, Lint, debug APK assembly, source verification, metadata, source archive and diagnostics.
- Updated README, Start Here, master handoff, project map, Universal Assistant Roadmap, completion roadmap, provider research and new Build303 status/master handoff/branch inventory/resume order. Dropbox Project Control Center refreshed through Build302; Build303 update pending next Paper revision.


## Build302 PR-event validation milestone — December 6, 2026, approximately 6:35 PM EST

Build302 exact-head PR run #47714725780 (run #1692) **passed**:
- Full unit tests: 598/598 across 101 suites; zero failures/errors.
- Lite unit tests: 598/598 across 101 suites; zero failures/errors.
- Full/Lite Android Lint passed.
- Full/Lite debug APK assembly passed.
- Source verification, APK metadata, committed source archive, diagnostics, test/lint reports and artifact uploads passed.
- Version metadata: 1.10.289 / code 302.
- Full APK SHA-256: `2a6648620b0f28b3ff1d77d2ead5a378e3b70cbadc7523f47b14a6f3530d3cdf`.
- Lite APK SHA-256: `5239dd9aeb38e2c96329c551620a616fdc0c5bb843c85ebab2793781583b481b`.
- Debug only; not release-signed.

Build302 push run #47714720766 remains in progress.

## Build303 head / CI refresh — December 6, 2026, approximately 6:35 PM EST

After adding Robolectric persistence coverage for health metadata round-trip and legacy cached endpoint records without a health object, Build303 PR #43 advanced to exact head `c7c9f1d28e2f352bf66a0fefd69092410e9936f1`.
- push run #47715399345 (run #1696) in progress;
- PR run #47715405341 (run #1697) in progress.
The prior Build303 runs on the older head were superseded by this exact-head validation. The new persistence tests are part of the current PR diff.


## Build302 complete exact-head CI milestone — December 6, 2026, approximately 6:40 PM EST

Both Build302 workflow events passed on exact head `4b3f30a7156a48d32413677baee5394ad4064262`:
- PR run #47714725780 / #1692: success.
- Push run #47714720766 / #1691: success.
- Each passed source verification, Full/Lite tests, Full/Lite Android Lint, Full/Lite debug APK assembly, APK metadata, source archive, diagnostics/test/lint reports and artifact uploads.
- Each run: Full 598/598 across 101 suites; Lite 598/598 across 101 suites; zero failures/errors.
- PR run #1692 Full APK SHA-256 `2a6648620b0f28b3ff1d77d2ead5a378e3b70cbadc7523f47b14a6f3530d3cdf`; Lite `5239dd9aeb38e2c96329c551620a616fdc0c5bb843c85ebab2793781583b481b`.
- Push run #1691 Full APK SHA-256 `74802b92a66a21cc55e183f0fbf845e8dc8727af969b74919c619b91f8a5566b`; Lite `ee6648c7b8b400dd2ae21892846cd770d8e860266682fea58cd49957aeddd121`.
- Debug APKs only; not release-signed. GitHub Actions artifacts have not been copied to Dropbox or physically installed.

Build303 current head `c7c9f1d28e2f352bf66a0fefd69092410e9936f1` is validating with added Robolectric cache persistence and legacy-cache tests. Push #47715399345 and PR #47715405341 are in progress.


## Mainline integration candidate — PR #44 (December 6, 2026)

A clean branch based on current main was created: `integration/build303-mainline-port-v2`, PR #44. Base `38fcb8d01fdf27aa9b75ff1f44deccf7bbba0678`; head `81fad346e25406e98d1397c1bc9ef406b5ec5ee1`; 24 commits ahead / 0 behind at creation; 24 changed files, 889 additions, 43 deletions; app version 1.10.290 / code 303. GitHub reports mergeable=true. PR run #47716339061 / #1698 is in progress; no push-event run returned at latest query.

This branch selectively ports Build296 Welcome Workspace, Build298 dedicated Work Center navigation, Build299 Work Center activity polish, Build300 privacy disclosure, Build301 authenticated endpoint redirect rejection, Build302 endpoint health/cache support and Build303 Model Manager health UI. It does not merge the divergent historical feature stack wholesale. The current main already had the Work Center component from PR #32 but not MainActivity navigation integration.

See [mainline integration status](NOUS_MAINLINE_INTEGRATION_STATUS_2026-12-06.md) and [integration handoff](NOUS_MAINLINE_INTEGRATION_HANDOFF_2026-12-06.md). Exact-head validation of PR #44 is mandatory; green feature-stack runs do not validate this clean integration result. Keep PR draft/open pending owner review and physical-device acceptance.


## Build303 complete exact-head CI milestone — December 6, 2026, approximately 6:50 PM EST

Both Build303 workflow events passed on exact head `c7c9f1d28e2f352bf66a0fefd69092410e9936f1`:
- PR run #47715405341 / #1697: success.
- Push run #47715399345 / #1696: success.
- Each passed source verification, Full/Lite unit tests, Full/Lite Android Lint, Full/Lite debug APK assembly, APK metadata, source archive, diagnostics/test/lint reports and artifact uploads.
- Each run: Full 602/602 across 103 suites; Lite 602/602 across 103 suites; zero failures/errors.
- Push run #1696 Full APK SHA-256 `bfa0a44471afe19235ead7a95d2bd07a674fe8e74aafd407e95911470b437576`; Lite `2390ecc8e84f80f2b0ffd7b011fb1fc644bc00ddf621dfb1c5cc5b7f62587c5e`.
- PR run #1697 Full APK SHA-256 `dfd1d0204f8adaf2f637653b231525a526b7304fa28adbd77d1089995007fb01`; Lite `36854d91010c313d0a66bb91c34331fb67d5e2df750ac2b76a26b57f9614b1aa`.
- Debug APKs only; not release-signed.

## Mainline integration PR #44 validation

Clean main-based PR #44 is now the integration candidate. Exact head `81fad346e25406e98d1397c1bc9ef406b5ec5ee1`, 24 commits ahead / 0 behind at creation, 24 changed files. PR run #47716339061 / #1698 remains in progress. Feature-stack CI does not validate this integration result.


## December 11, 2026 — Build318–320 merged

- PR #69 / Build318 merged as part of the current mainline integration; exact-head CI #2116 passed.
- PR #85 / Builds319–320 merged to main as `dc98a7a182404c6881b7bb6b65135041c8b17fd0` using a merge commit to preserve feature ancestry.
- Exact-head CI #2403 passed Full/Lite tests, Lint, Full/Lite debug APK assembly, source archive, diagnostics and reports.
- Main backup before first integration: `archive/main-pre-integration-2026-12-11` at `3a0ebf814a9b633072a39132e47e5adbdfaa4eda`.
- Next gates: Build321 actual process-death no-replay test and Build325/326 provider integration PR #86.


## December 11, 2026 — Build335 and Build336 merged; Build337 and Build321 v2 active

- Build336 PR #100 merged as 191e3bed5e4ea8b4322a5f0234522d5dea46d9f7. PR CI #2529 passed Full/Lite tests, lint, APK assembly, CycloneDX SBOM/evidence and uploads. Journal corruption is now fail-closed with DataStore CorruptionException and no empty-snapshot handler.
- Build335 PR #98 merged as 0b9f6026fe0300f50852de99b8063d077eb2c98b. Push #2530 on exact branch head and PR #2531 on merge ref both passed Full/Lite tests, lint, APK assembly and evidence uploads. Main version is 1.10.322 / code335.
- Build337 PR #101 ports the Work Center responsive configuration matrix to current main; PR CI #2536 in progress.
- Build321 PR #102 is a fresh current-main v2 port. Host #100 and Android PR #2541 in progress. Superseded PR #99 host #95 failed before assertions because the debug service required DUMP permission from its own app UID; v2 makes the internal service non-exported and removes that requirement.
- Main CI #2533 running after Build335 merge; earlier #2532 cancelled and is not a pass.