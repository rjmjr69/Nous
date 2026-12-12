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
**Build364:** documentation-only branch inventory and cleanup. **Build365:** merged test-only DataStore lock-release synchronization fix (PR #140). **Build366:** clean-main ancestry reconstruction and exact-head validation for six active feature branches; no app version bump.

## Verified engineering state
- PR #140 merged as `6f545988e451230bb294f8149698a59f92ccbb56`. Its Full/Lite unit tests, Android Lint, Full/Lite APK assembly, source archive/manifest, CycloneDX SBOM, supply-chain evidence and diagnostics all passed. Host-controlled process-death recovery also passed.
- Six active feature branches were rebuilt with current main as an actual parent, preserving each feature head and applying only its reviewed patch. All six compare against main as `ahead`, `behind=0`, merge base `6f545988e451230bb294f8149698a59f92ccbb56`.
- #124 Lifecycle head `26fa2be4b1a9f75235750a2ebcd855fbdbe89658`; CI #48949240618; process-death #48949240631.
- #125 Compose BOM head `2f7c4f0127f6fedbb247f999cb3ad379f9c62eb4`; CI #48949265425; process-death #48949265361.
- #126 Activity/Core head `7d1ad1da7abe500902d0aaba7ff70d46d614143b`; CI #48949275710; process-death #48949275713.
- #127 Ktor head `da7e2d809f69a34b5b756cd560496821a48bb15d`; CI #48949304052; process-death #48949303995.
- #128 Tink/R8 head `2d6f3ade175707dd8d569a11cdeb08160ff40321`; CI #48949318558; process-death #48949318588.
- #129 Minimal GUI head `519d872cad235074a391bf4f0aa96ed6ae5eba33`; CI #48949337009; process-death #48949336972.
- All twelve exact-head workflows were observed in progress at the checkpoint. Old-head outcomes are superseded. No feature PR merged.
- #125 historical prior head exceeded the Lite APK ceiling by 554,821 bytes; current-head CI must provide a fresh size measurement before acceptance.
- Physical ARM64 acceptance remains required for Lifecycle, Activity/Core, Ktor, Tink and GUI. Do not infer device acceptance from CI.
- 253 branches remain preserved; no branch deletion. Latest verified Dropbox APK archive before this new Build365 CI artifact remains Build280 Full/Lite run1178; verify and separately archive new artifacts before claiming backup.

# CURRENT CHECKPOINT — December 12, 2026 (Build365 test-fix sync)

> Verified current main: `2082fb4883b15a2755dec09c387f301c658ae086`. Build363 remains the latest application milestone; Android 1.10.321 / versionCode 334. Build364 was documentation-only. Build365 is a test-only DataStore file-lock synchronization fix; no APK or app version bump.
>
> Fresh GitHub branch inventory: **253 branches**. Prefix counts: feature 125, security 38, integration 22, docs 18, ui 8, deps 7, test 7, unprefixed 5, fix 4, privacy 3, release 3, research 3, archive 2, chore 2, agent 1, design 1, migration 1.
>
> Six open feature PRs (#124–#129) were selectively rebuilt on main commit `e42fa507a889a438902f1f105ff852694cd16be8`. They are 1 commit behind current main solely because docs PR #139 merged afterward; no application code conflict is reported. #124/#125 are 3 commits ahead; #126–#129 are 2 ahead. These branches must be updated after the Build365 test fix merges.
>
> Current exact-head workflows: #124 CI #2631 failed one DataStore journal restart test (missing scope Job join before reopening file); process-death #138 still running. #125 CI #2632 and process-death #139 running. #126 CI #2629/process #136 running. #127 CI #2628/process #135 running. #128 CI #2630/process #137 running. #129 CI #2633/process #140 running.
>
> Test-only PR #140, branch `test/build365-datastore-file-lock-release`, head `73ec9567d90623a586d2a6cfd10b42d5ca83211f`, adds `firstScope.coroutineContext[Job]?.join()` after cancellation in the restart test, matching the existing process-restart test. Its CI #2634 and process-death #141 are running.
>
> Earlier PR #125 head exceeded the Lite APK size ceiling by 554,821 bytes. The current clean-port run must remeasure. Physical ARM64 acceptance remains outstanding for Lifecycle, Activity/Core, Ktor, Tink and the minimal GUI.
>
> Documentation PRs #137–#139 are merged; no feature PR has been merged. Dropbox's latest verified APK archive remains Build280 Full/Lite run1178. No Build363/364/365 APK backup is claimed. No branch refs were deleted; the GitHub connector exposes no branch-delete operation.

# CURRENT CHECKPOINT — December 12, 2026 (Build364 clean-port sync)

> Verified current main: `e42fa507a889a438902f1f105ff852694cd16be8`. Build363 remains the latest application milestone; Android 1.10.321 / versionCode 334. Build364 is documentation and branch-reconciliation work only.
>
> Fresh paginated GitHub branch inventory: **248 branches**. Prefix counts: feature 125, security 38, integration 22, docs 17, ui 8, deps 7, test 6, unprefixed 5, fix 4, privacy 3, release 3, research 3, archive 2, chore 2, agent 1, design 1, migration 1.
>
> All six open feature PRs (#124–#129) have been selectively rebuilt on current main. Each is **0 commits behind**; #124/#125 are 3 commits ahead and #126–#129 are 2 commits ahead. Exact-head Android CI and process-death workflows are currently running: #124 runs 48929523582/48929523420; #125 48929571063/48929571081; #126 48929460009/48929459995; #127 48929441536/48929441625; #128 48929477840/48929477877; #129 48929612416/48929612466.
>
> Current branch heads: #124 `dac4868cbe23035b8a76dc0bf1fc519f7fdae905`; #125 `de0a0018192c73ae07693835d06d573857df2305`; #126 `c264d0da826bfbad40a3cde354c4a1528c9549d3`; #127 `fd17244e4ff95ff6f8cb621ee7b7e3b2fa6d845c`; #128 `6de1620cb36e052e8ad5b2194150fd48d762c0e2`; #129 `ddfca387ef30d9e8dab8a0feb18fd72f8d3a0fdf`.
>
> Earlier CI outcomes belong to superseded heads and must not be treated as current validation. In particular, #125 previously exceeded the Lite size limit by 554,821 bytes; the current clean-port run must remeasure it. Physical ARM64 acceptance remains outstanding for Lifecycle, Activity/Core, Ktor, Tink and the minimal GUI.
>
> Documentation-only PRs #137 and #138 are merged. No feature PR has been merged. Dropbox's latest verified APK archive remains Build280 Full/Lite run1178; no Build363/364 APK backup is claimed. No branch refs were deleted.

# CURRENT CHECKPOINT — December 12, 2026 (Build364 GitHub cleanup)

> Verified live main HEAD: `aad1162e81ec0a36c5eed678a0fb1f1043f0b090`. Build363 integration remains the latest app/engineering milestone; Android version remains 1.10.321 / versionCode 334. Build364 is documentation and GitHub hygiene only; no APK/version bump.
>
> The repository currently has 252 discovered branches across three search pages. Six open feature PRs remain (#124–#129); all are drafts and target main. Documentation PR #137 was merged as `aad1162e81ec0a36c5eed678a0fb1f1043f0b090`. Their common base is the older `e51758d823dd6e4f3eed1e112264d8d67f3e3c2d`, making them 10 commits behind current main and divergent. Do not merge them until selectively rebased/ported, exact-head CI rerun and device gates complete.
>
> Current open PR gates: #124 Lifecycle 2.11.1 — CI pass, ARM64 smoke test; #125 Compose BOM 2026.12.00 — CI fail, Lite APK 29,914,949 bytes (554,821 over 29,360,128 limit), hold; #126 Activity Compose/Core KTX — CI pass, ARM64 startup/navigation/back/launcher test; #127 Ktor 3.6.2 — CI pass, ARM64 streaming/SSE/TLS/cancellation/offline tests; #128 Tink R8 narrowing — CI pass, minified Lite AES-GCM and encrypted-grant persistence test; #129 minimal GUI — CI pass, owner phone/ARM64 UI acceptance. Full branch-by-branch inventory and cleanup decisions are in [GitHub cleanup report](docs/NOUS_GITHUB_CLEANUP_2026-12-12.md).
>
> No bulk merges, forced resets, branch deletion, release signing or distribution. Preserve main and all historical/build milestone branches. Reconcile active PR branches by selective clean ports; close only verified superseded PRs. GitHub connector does not expose a branch-delete operation, so no branch refs were deleted.

# CURRENT CHECKPOINT — December 11, 2026

> **Build363 integration checkpoint.** Seven validated feature PRs have been merged into main. Feature integration head: `6a141677bc83dc10b810ab6c2d8fe91e23384bdf`. Documentation-only PR #134 then merged as `a4cdaf5c66979e3bad7f026a2ef003c6d7f52d42`; documentation-only PR #135 synchronized the README, branch inventory and Build363 ledger as `60a8ce3515db38eace5230c4ce39b2320cd0b557`. The Android app remains version 1.10.321 / versionCode 334; Build363 is an engineering/documentation milestone, not an APK version bump.

## Verified integration

- PR #132 Build360 process-death recovery proof — squash merge `47421ada5f613ebb5c80354211fd6ea16f4e8c77`; exact-head Android CI #48877454869 and dedicated process-death run #48877454855 passed.
- PR #133 Build361 owner-session gate before private background-job decryption — `24b130480cec22e2844c82e4dbb57d06ea67b0cc`; exact-head CI #48878055542 passed.
- PR #123 Build351 explicit owner-request priority — `371a5be33c637becdbd62de6c1ad4d8211ffe4bd`; exact-head CI #48875569481 passed.
- PR #130 Build358 fail-closed invalid OpenRouter spend state — `a2cd5ba503ee9acf79af8af53791bd0f332624c5`; exact-head CI #48876643958 passed.
- PR #121 Build349 compact-height owner-review priority — `1812803705aa451dc58ce9a449e490bbb1b5f6fe`; exact-head CI #48875296602 passed.
- PR #131 Build359 AppFunctions/KSP compile and toolchain proof — `9d86f6ab7dff7149fc07b2f463762315360b1780`; exact-head CI #48877051146 passed.
- PR #122 Build350 fail-closed AppFunctions exposure policy — `6a141677bc83dc10b810ab6c2d8fe91e23384bdf`; exact-head CI #48877674273 passed.
- PR #134 Build362 permanent documentation completeness directive and security research — `a4cdaf5c66979e3bad7f026a2ef003c6d7f52d42`; documentation-only.

## Remaining active gates

| PR | Work | Latest evidence | Remaining acceptance |
|---|---|---|---|
| #129 / Build357 | Minimal conversation-first GUI | Exact-head CI #48876506675 passed | Owner phone/ARM64 UI acceptance |
| #124 / Build352 | Lifecycle 2.11.1 | Exact-head CI #48876899763 passed | Physical ARM64 smoke tests |
| #126 / Build354 | Activity Compose 1.13.0 + Core KTX 1.19.1 | Exact-head CI #48876090263 passed | Physical ARM64 startup/navigation/back/launcher tests |
| #127 / Build355 | Ktor 3.6.2 | Exact-head CI #48876228217 passed | ARM64 streaming, SSE, TLS, cancellation and offline tests |
| #128 / Build356 | Tink R8 keep-rule narrowing | Exact-head CI #48876251240 passed | Minified Lite AES-GCM and encrypted-grant persistence/restart test |
| #125 / Build353 | Compose BOM 2026.12.00 | Exact-head CI #48877233999 failed | Diagnose APK metadata/size failure; no merge |
| #117 / Build345 | Combined Compose/AndroidX update | Lite APK 29,947,729 bytes vs 29,360,128-byte budget | Superseded by isolated experiments; do not merge |

Older PRs #102/#112 (process-death), #115 (Tink), #118 (Ktor), and #120 (GUI) are superseded by current-main replacements or merged proof. Do not merge stale stacks independently.

## Security and product constraints

- Free Only remains the default. Paid providers, models, APIs and fallbacks require explicit owner approval.
- Guest/locked sessions cannot read private owner job payloads or invoke owner-authorized tools.
- AppFunctions policy exposes only explicitly allowlisted, executable, free, read-only tools; AgentToolRegistry remains the execution authority.
- Consequential actions retain exact-action owner approval, bounded capability grants, durable idempotency and independent result verification. Ambiguous outcomes remain owner-review-only; never auto-replay.
- GUI remains minimal, conversation-first and adaptive to available app-window width and height. Keep specialist destinations behind More and reveal details contextually.
- No production signing, distribution, paid-provider activation, permission expansion or approval bypass occurred. No new APK was produced by these merges.
- No software is claimed to be “hack-proof”; use defense-in-depth and MASVS-mapped evidence.

## Documentation and rollback

Build362 established the permanent documentation directive. Every code/configuration/dependency/UI/security/workflow/agent-policy change must record UTC timestamp, build, branch, commit SHA, requester/author, rationale, affected files, verification evidence, status, security implications and rollback. Synchronize README, roadmap, project map/branch inventory, build history and handoff. Roll back an individual change by reverting its corresponding squash commit after confirming no later dependency relies on it; never reset or overwrite main.


## Build294 integration merge — PR #20

- PR #20 passed both exact-head runs #1456 and #1457 and was squash-merged into `feature/build293-openrouter-privacy-response-zoom` as commit `5810701d0489b672f3732744f770b34e733ee64d`.
- The merged Build293 branch now contains the Build294 encrypted owner-note and chat-approved local-write integration.
- Updated branch CI runs #1471 (push) and #1472 (PR) are in progress; do not merge PR #18 into Build292 until these complete successfully.
- PR #7 latest source/security head `fc42e1fb4e84e4c5c0275c8c50cd8c2cde65aedd` is under run #1469 after a second compile issue in the owner approval callback was corrected.


## Build294 integration checkpoint

- PR #20 is the deliberate conflict-resolved integration of Build289/291 owner-approved private notes with Build293 OpenRouter strict privacy and response-only zoom.
- Exact-head push run #1456 passed committed-source verification, Full/Lite unit tests, Android Lint, debug APK assembly, APK metadata, source archive, diagnostics and artifact uploads. PR run #1457 remains pending.
- Build294's chat path preserves the original explicit user request in the trusted approval intent. The Tasks-screen local-note action uses a separate owner-initiated intent. Owner approval remains mandatory; guest sessions cannot create notes.
- PR #7 has added owner-lock restore exclusion, durable owner credential rotation, guest-hidden approval queue, connector redirect protection and Penpot selection rechecks. Its latest exact-head run #1467 is in progress; merge remains blocked on successful CI and remaining review reconciliation.
- PR #9 is merged. No feature PR has been merged to main in this checkpoint.


## Build293 exact-head validation — run #1438

- PR #18 (`feature/build293-openrouter-privacy-response-zoom`) passed all workflow jobs on head `1e60cc443d8810b7e5da5b40a57e787ec602ca0f`.
- Full/Lite unit tests, Android Lint, Full/Lite debug APK assembly, APK metadata, committed source archive, diagnostics/reports and artifact uploads all succeeded.
- Build293 combines Build292 OpenRouter strict-privacy routing with assistant-response-only pinch zoom (0.8x–2.4x, double-tap reset per response). This is CI validation only; phone gesture acceptance and a real OpenRouter request remain open.
- PR #18 remains draft/unmerged pending review and device acceptance. Build289/291 encrypted note work remains a sibling branch and is not in this APK.

# NOUS — Project Status

> **Canonical checkpoint — December 6, 2026:** PR #9 docs synchronization is merged to `main` (squash commit `c66d236`). Build293 passed its original exact-head CI #1438. Build294's exact-head Full/Lite tests, Android Lint, Full/Lite APK assembly and artifact uploads passed in runs #1456 and #1457; PR #20 is now squash-merged into the Build293 feature branch as `5810701`. The updated Build293 branch is running CI #1471 (push) and #1472 (PR). Source-migration PR #7's latest security-fix head is running CI #1469. See [Build294 status](docs/NOUS_STATUS_2026-12-06_BUILD294.md), [continuation handoff](docs/NOUS_MASTER_HANDOFF_2026-12-06_BUILD294.md), and [Build295 Signal Loom Work Center proposal](docs/NOUS_BUILD295_SIGNAL_LOOM_WORK_CENTER_SPEC.md).


**Updated:** December 6, 2026  
**Project direction:** Universal, owner-controlled assistant for Android  
**Repository:** https://github.com/rjmjr69/Nous

> **Current truth:** `main` is the documentation and coordination branch. Android source builds run from isolated source/feature branches. No feature branch is merged automatically.

## Current workstreams

| Workstream | Branch | Status |
|---|---|---|
| Committed Android source migration | `migration/build280-source-tree-ci` | Baseline CI #1178 passed; main synchronized; post-sync CI #1190/#1191 pending |
| Adaptive routing and accessibility | `feature/build277-adaptive-accessibility-router-security` | CI #1176 passed; device rendering acceptance pending |
| Route/tool security hardening | `security/build278-route-and-tool-registry-hardening` | Test-import defect corrected; CI #1193 running |
| Owner approval review UI plan | `feature/build277-owner-approval-review-ui` | Design/implementation plan only; source-based Build282 implementation not started |
| Pollinations image reliability | `feature/build281-pollinations-quest-only-image-fallback` | Quest-only key guard, live model catalog and fallback implemented; CI #1194 queued |
| Living interface prototype | `design/build279-living-interface-prototype` | Figma prototype expanded; Compose implementation and owner review pending |
| Penpot read-only plugin | `feature/penpot-readonly-plugin` | Plugin tests passed (#14); workspace installation/owner connection test pending |
| Penpot bridge diagnostics | `feature/penpot-bridge-diagnostics` | CI #19 passed; deployment remains optional |
| Dropbox build archive automation | `feature/dropbox-build-archive` | CI #1022 passed; connector-based archive path is verified separately |
| Build178 rollback snapshot | `archive/build178-snapshot-2026-12-06` | Preserved |

### Source migration — Build280

The Build280 migration branch contains the recovered `AetherAI/` Gradle project as normal, reviewable files. Its direct-source workflow builds Full and Lite, runs unit tests and Android Lint, and no longer selects a root ZIP or replays historical patchers.

- [Build280 migration branch](https://github.com/rjmjr69/Nous/tree/migration/build280-source-tree-ci)
- [Build280 CI runs](https://github.com/rjmjr69/Nous/actions?query=branch%3Amigration%2Fbuild280-source-tree-ci)
- [Build280 migration record](docs/NOUS_BUILD280_SOURCE_TREE_MIGRATION.md)
- [Draft integration PR #7](https://github.com/rjmjr69/Nous/pull/7)

Run #1178 passed the direct-source Full/Lite tests, Lint and APK assembly. Main was synchronized into the migration branch while preserving its direct-source workflow. The latest post-sync run is pending. PR #7 is a draft and is not merged; owner review is required. Older PR #6 uses the superseded `chore/github-ci-foundation` head and must not be merged.

Main's legacy workflow is manual-only. The Build178 ZIP was removed from main and preserved on the archive branch.

### Build277 and Build278 — routing, accessibility and security

Build277's latest source tests passed in run #1176. Its production owner-session gate remains fail-closed; pure policy tests replace Robolectric/Espresso UI-rule tests where the Android input-manager bridge is unavailable.

Build278 continues separately on the legacy patcher line. Its latest failure exposed a patcher-generated literal newline in Kotlin test imports. The patcher was corrected to emit actual newlines and validate its required imports; run #1193 is testing that correction.

- [Build277 branch](https://github.com/rjmjr69/Nous/tree/feature/build277-adaptive-accessibility-router-security)
- [Build278 branch](https://github.com/rjmjr69/Nous/tree/security/build278-route-and-tool-registry-hardening)

### Build281 — Pollinations image reliability

The Build281 feature branch adds server-attested Pollinations key-policy checks before image generation. It requires a valid secret key with `questPollenOnly=true`, permitted image-model access and a usable key budget. Keys that can spend paid balance are blocked before the image request.

The app reads the live official image catalog, selects only healthy models marked `paid_only=false`, uses a controlled fallback, records the actual model from `x-model-used`, and preserves JPEG/PNG/WebP MIME types. Captions include the actual model and estimated Quest Pollen cost.

Quest-only is not zero-cost per request: it consumes Quest Pollen, never paid balance. If Quest balance is insufficient, generation stops.

- [Build281 branch](https://github.com/rjmjr69/Nous/tree/feature/build281-pollinations-quest-only-image-fallback)
- [Build281 implementation and research record](https://github.com/rjmjr69/Nous/blob/feature/build281-pollinations-quest-only-image-fallback/docs/NOUS_BUILD281_POLLINATIONS_QUEST_ONLY_IMAGE_ROUTING_2026-12-06.md)

### GUI progress

The Build279 Figma file includes a dedicated dark Signal Loom token collection and two editable screens:
- Dark compact phone chat / idle state — node `16:422`
- Dark expanded Work Center — node `16:464`

[Open the NOUS Figma prototype](https://www.figma.com/design/hTohsme2uru1kP5M3vDXxP)

These are design prototypes, not production Android UI. Existing Light-mode frames remain intact. Next GUI gate: define the active-conversation phone state and translate approved tokens/components into Compose.

### Penpot integration

The read-only plugin and bridge diagnostics have passing CI runs. The plugin uses an owner-supplied, least-privilege MCP key held in memory; it does not require a team-level OAuth application or an offline permission. GitHub Pages is not enabled, so the documented raw-GitHub manifest installation route remains the deployment path. Actual installation and connection in the owner's Penpot workspace remain acceptance gates.

## Main branch build policy

- Main contains no Android source tree and no root-level `NOUS-*.zip`.
- Main's workflow is manual-only and verifies that the coordination branch stays free of legacy build inputs.
- Do not run an Android APK build from main.
- Build APKs from the migration/feature source branches.
- The Build280 direct-source workflow produces Full/Lite APKs, diagnostics and a committed-source ZIP with SHA-256 metadata.

## Non-negotiable product and security rules

- Free Only is the default.
- Paid providers must never be selected automatically; explicit owner authorization is required.
- Pollinations image generation requires a server-verified Quest-only key; paid balance is never an automatic fallback.
- Model output is an untrusted proposal, never execution authority.
- Sensitive tool actions require app-owned permission and approval checks.
- Device access and signing secrets remain owner-controlled.
- CI debug APKs are not production-signed or device-accepted.
- Never merge or overwrite a feature branch without explicit owner review.

## Project documents

- [Project map](docs/NOUS_PROJECT_MAP.md)
- [Universal Assistant roadmap](docs/NOUS_UNIVERSAL_ASSISTANT_ROADMAP.md)
- [Master handoff](docs/NOUS_MASTER_HANDOFF.md)
- [Start here](docs/NOUS_START_HERE.md)
- [Build history](docs/NOUS_BUILD_HISTORY.md)
- [Build280 migration](docs/NOUS_BUILD280_SOURCE_TREE_MIGRATION.md)
- [Research standards](docs/NOUS_RESEARCH_STANDARDS.md)
- [Branch inventory](docs/NOUS_BRANCH_INVENTORY_2026-12-06.md)
- [Current status report](docs/NOUS_STATUS_2026-12-06_BUILD281.md)

## Immediate next gates

1. Complete post-sync Build280 CI and verify the new source archive, APK and diagnostics artifacts.
2. Get Build278's corrected patcher/import tests green.
3. Get Build281's Quest-only policy and image tests green, then perform owner-controlled device acceptance.
4. Continue Build279's active-conversation GUI and Compose implementation plan.
5. Verify Penpot plugin installation/connection and Dropbox artifact archiving.
6. Complete phone install/launch, real-provider and backup/restore acceptance before release preparation.
7. Keep production signing deferred until the owner approves keystore reuse/recovery, GitHub secrets and secure backup.


## Current verified status — December 6, 2026 (supersedes older status notes)

- **Integrated Android candidate:** Build285, version 1.10.251 / versionCode 285, branch feature/build285-integrated-navigation-model-manager, commit cb3e5e91cf02b35d91bea0a067af2f13474baa7f.
- **Build285 CI:** run #1248 passed Full 525 + Lite 525 tests (1,050 total), Lint and Full/Lite debug APK assembly. This is CI evidence, not device acceptance or a signed release.
- **Source migration:** PR #7 remains draft/open/unmerged. Current head 6ac6bcd5aff428684a83d7c9c2db93f93b719474; latest-head run #1271 passed. Fresh review, full diff review and owner approval remain required.
- **Penpot:** clean branch feature/penpot-readonly-bridge-clean, draft PR #8; workflow #35 passed. Browser CORS and phone installation remain unverified.
- **Dropbox:** connected account works; Build269 archive is verified. Build284/285 latest artifacts still need connector upload and fresh destination verification.
- **Release:** debug artifacts only. Physical-device acceptance and production signing remain outstanding; signing stays owner-controlled.

See [canonical current status](docs/NOUS_STATUS_2026-12-06_BUILD285.md), [project map](docs/NOUS_PROJECT_MAP.md), [roadmap](docs/NOUS_UNIVERSAL_ASSISTANT_ROADMAP.md), and [master handoff](docs/NOUS_MASTER_HANDOFF.md).


## Active development branches — December 6, 2026

- **Build286:** draft PR #10, owner approval review surface plus selective security reconciliation from PR #7. Latest CI run #1313 is in progress.
- **Build287:** draft PR #11, assistant-response-only pinch zoom, independent scale per response. Latest CI run #1315 is pending.
- Build285 remains the last integrated candidate with a fully verified successful CI run. Do not treat Build286/287 as passed until their latest-head CI completes.
- See the canonical status and master handoff for the branch ancestry warning and integration controls.


OpenRouter deep research (December 6, 2026): see [NOUS_OPENROUTER_RESEARCH_2026-12-06.md](docs/NOUS_OPENROUTER_RESEARCH_2026-12-06.md) for live key metadata, free-tier quotas, dynamic alias/provider routing, paid spend guards, model capability metadata and release test requirements.


## Next development increment — Build288

Proposed next increment after Build286/Build287 validation: connect AgentTaskExecutor to an in-memory owner approval inbox and AgentApprovalGrantManager, then execute one app-authored LOCAL_WRITE action that creates a note in the encrypted private workspace. No external connector, network action, paid API or background execution is enabled. Full execution sequence and security acceptance tests: docs/NOUS_BUILD289_FIRST_OWNER_APPROVED_LOCAL_ACTION_SPEC.md.


## Build288 development — December 6

- Branch: feature/build288-owner-approval-inbox; draft PR #12 based on Build286.
- Adds a bounded, process-local AgentApprovalInboxController exposing pending exact-action requests through StateFlow.
- Explicit Approve creates a single-use grant through AgentApprovalGrantManager; Deny, timeout, task cancellation, owner logout, guest activation, process cancellation and owner/guest state callback errors fail closed.
- Pending approvals are not persisted; process death cannot resume an action. Queue maximum is eight; wait maximum is two minutes.
- This is the approval-inbox foundation only. It does not yet connect a real action, external connector or paid API. The next increment wires one app-authored LOCAL_WRITE encrypted-note action and Compose UI.
- Latest CI run #1337 is pending against commit 5c395de96819db911c0b6f0310347a1a5e7fa1da.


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


## Build280 wrapper and restore review update
- Windows and Unix Gradle bootstrap scripts now read the pinned Gradle distribution URL and verify the official SHA-256 before extraction; the Gradle 9.3.1 binary checksum is pinned. See [Build280 review reconciliation](NOUS_BUILD280_REVIEW_RECONCILIATION_2026-12-06.md).
- Run #1411 passed the backup/restore, v4 discovery, loopback network and source-verifier changes on source head a7329afd0fd1059e71beff62f1ed60a508b2cb03. Wrapper/checksum follow-up source head ecf323bb8b48301c12b2ac738371cbb6ca2a1339 is pending exact-head run #1418.


## Additional PR #7 review fixes — December 6
- Attachment previews now default to empty, preventing accidental persistence of full Base64 image payloads when a producer omits the thumbnail.
- Penpot token inventory enumerates only the remaining prefix that fits the 30-token output cap.
- OpenRouter reasoning-detail accumulation tracks encoded size incrementally, preserves exact final-size validation and stops immediately when the reasoning stream becomes incomplete.
- Removed the unused conflicting connector approval helper; the active approved-connector execution path remains unchanged.
- Added regression tests for attachment preview privacy, bounded Penpot token enumeration and OpenRouter reasoning delta aggregation/oversize rejection. Latest exact-head CI run #1420 is pending.


## Branch integration guidance
The verified Build286–Build292 dependency graph and safe integration sequence are in [NOUS_PROJECT_MAP.md](docs/NOUS_PROJECT_MAP.md) and [NOUS_BRANCH_INVENTORY_2026-12-06.md](docs/NOUS_BRANCH_INVENTORY_2026-12-06.md). Build289/290 and Build291/292 are sibling branches; they must be reconciled before a combined release rather than merged as one linear stack.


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


## Latest verified integration checkpoint — December 11, 2026 (11:53 AM ET)

**Main:** Build335 · version 1.10.322 · versionCode 335 · commit `0b9f6026fe0300f50852de99b8063d077eb2c98b`.

### Merged
- Build332 PR #90, Build333 PR #93 and Build334 PR #97 are merged.
- Build336 PR #100 merged as `191e3bed5e4ea8b4322a5f0234522d5dea46d9f7`; exact PR CI #2529 passed Full/Lite tests, Android Lint, Full/Lite APK assembly, SBOM/evidence and artifact uploads.
- Build335 PR #98 merged as `0b9f6026fe0300f50852de99b8063d077eb2c98b`; exact branch-head push #2530 and PR merge-ref #2531 both passed Full/Lite tests, lint, APK assembly and evidence uploads. Owner provenance acknowledgement remains mandatory.

### Active
- Build337 PR #101: clean current-main Work Center responsive test matrix (320–1,200dp widths; 1.0x–2.0x font scales; compact landscape windows). PR CI #2536 running.
- Build321 PR #102: fresh latest-main process-death/no-replay harness. Current head `41f8d9618e7e275471a4d752fea30b1e0be110a9`. Host run #100 and Android PR CI #2541 running.
- Host run #95 on superseded PR #99 v1 failed before assertions: x86_64 APK installed, but internal service required signature permission DUMP and remained pending. V2 makes the internal service private (`exported=false`) while keeping the adb launcher DUMP-protected. No no-replay pass is claimed.
- Main CI #2533 is running after Build335 merge; earlier #2532 was cancelled and is not a pass.

### Next
- Finish Build321 v2 host proof and Build337 responsive CI independently.
- Build338: evaluate Pollinations native BYOP Authorization Code + PKCE while retaining the current device flow and mandatory Quest-only key attestation.
- Preserve Free Only, zero-price caps, strict privacy, no paid fallback, owner-only authorization and debug-only signing boundaries.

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
