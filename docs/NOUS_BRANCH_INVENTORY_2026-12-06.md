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

# NOUS Branch Inventory — December 12, 2026 (Build364 cleanup)

**Verified main:** `aad1162e81ec0a36c5eed678a0fb1f1043f0b090`  
**Engineering milestone:** Build363 (documentation/integration checkpoint); Android version 1.10.321 / code 334.  
**Branch count:** 252 discovered across three GitHub branch-search pages. This is a live search count, not a permanent repository invariant.

## Current open PRs — December 12, 2026

| PR | Branch | Current head | Ahead / behind main | Exact-head validation | Remaining gate |
|---|---|---|---:|---|---|
| #124 Lifecycle 2.11.1 | deps/build352-lifecycle-2111-isolated | 3b8b13ba09ba796cfe9c3522f95e3b94b7275de6 | +5 / -1 | Android CI #48949505797 passed; process-death #48949505782 failed before app test (ADB exit 224 / Broken pipe) | Re-sync after #144; rerun emulator check; physical ARM64 lifecycle test |
| #125 Compose BOM 2025.06.01 candidate | deps/build353-compose-bom-2026-12-isolated | 0ad9e0a769b3a86be3d046120f6f30ada56f8cac | +7 / -1 | Android CI #48950871845 passed; Lite 28,572,334 B, 787,794 B under cap; process-death #48950871830 running | Re-sync; process-death result; combined integration size and physical GUI test |
| #126 Activity/Core | deps/build354-activity-core-stable-refresh | e006b18ca8c3c741fd9c8258023f737b954cc796 | +4 / -1 | Android CI #48949528720 passed; process-death #48949528757 failed before app test (ADB exit 224 / Broken pipe) | Re-sync; rerun emulator check; physical ARM64 navigation test |
| #127 Ktor 3.6.2 | deps/build355-ktor-362-clean-mainline | 145a5e8f9ca5fa8caf24aeaf8a445221257b0e7b | +4 / -1 | Android CI #48949540806 and process-death #48949540762 passed | Re-sync; physical ARM64 streaming/TLS/offline test |
| #128 Tink/R8 | security/build356-tink-r8-narrowing-clean-mainline | 605a3e8956f12cb571695541e43429eb8de4ca22 | +4 / -1 | Android CI #48949552567 and process-death #48949552585 passed | Re-sync; physical minified Lite AES-GCM/grant persistence test |
| #129 Minimal GUI | ui/build357-minimal-gui-clean-mainline | 64a9412dba45680de998b1e0e403d738cd0a03f0 | +4 / -1 | Android CI #48949567669 and process-death #48949567636 passed | Re-sync; owner phone visual/navigation acceptance |
| #143 DNS hardening | security/build367-custom-endpoint-dns-pinning | Merged | — | Android CI #48950057769 and process-death #48950057751 passed | Public/custom-LAN/localhost device acceptance |
| #144 CI workflow cleanup | chore/build368-ci-trigger-cleanup | 0d1b5ad9a79426fb98ced5f3813e7b8426cca395 | +30 / 0 | Android CI #48951449743 and process-death #48951449802 running; Penpot #48951449742 passed (Pages publish skipped on PR) | Await exact-head Android/process-death checks |

All six feature branches were cleanly based on main at 12cb099a and are one commit behind only because Build367 PR #143 merged afterward. They will be synchronized after Build368 PR #144 merges. Historical CI results on earlier heads are superseded. No feature PR has been merged.

## Branch hygiene decisions
- Preserve `main`, `archive/*`, milestone source snapshots, release evidence, and branches with active/open PRs.
- Treat old Build1xx–Build3xx feature branches as historical until their diffs are compared against main and their work is confirmed merged, superseded, or still unique.
- Do not bulk-merge stacked branches. Several are siblings or carry old ancestry; merge only reviewed clean-mainline ports with exact-head CI and required physical-device evidence.
- PRs #124–#129 all diverged from current main at merge base `e51758d823dd6e4f3eed1e112264d8d67f3e3c2d`; each must be reconciled with current main before acceptance.
- PR #125 and combined PR #117 are blocked by the Lite APK size budget. No exception without a measured, approved budget change.
- GitHub connector has no branch-ref deletion action. Do not simulate deletion by force-moving refs. No branch deletion performed.
- Old PRs may be closed only after confirming their functionality is merged or replaced by a clean current-main port; closing a PR does not delete its branch.

## Mainline integration ledger
- Build363 feature integrations: PRs #132, #133, #123, #130, #121, #131, #122; documentation PR #134; README/inventory/ledger sync PR #135.
- Current main head at this checkpoint: `aad1162e81ec0a36c5eed678a0fb1f1043f0b090` (Build364 documentation cleanup PR #137).

---

# NOUS Branch Inventory — December 6, 2026, 5:45 PM EST

**Live status:** [NOUS_STATUS_2026-12-06_BUILD299.md](NOUS_STATUS_2026-12-06_BUILD299.md)

## Mainline merges

| PR | Branch / scope | Destination | Evidence / remaining gate |
|---|---|---|---|
| #32 | Build295 Signal Loom Work Center component | `main` | Merged; run #1618 passed 590/590 Full and Lite tests, 101 suites each, Lint, debug APKs and artifacts; phone acceptance remains |
| #36 | Trusted-intent matching positive-control test | `main` | Merged; test-only, production authorization unchanged |

## Active / current PRs

| PR | Branch | Base | Build / role | State |
|---|---|---|---|---|
| #38 | `release/build295-version-alignment-v2` | `main` | Build295 app version metadata 1.10.282 / code 295 | Draft/open; no exact-head run returned at inspection |
| #37 | `feature/build299-work-center-activity-polish` | `feature/build298-work-center-navigation` | Build299 status labels, icons, attention states, timestamps | Draft/open; push #1657 and PR #1658 in progress |
| #34 | `feature/build298-work-center-navigation` | `feature/build297-pollinations-redirect-hardening` | Build298 Work Center navigation and host-state wiring | Draft/open; push #1656 in progress; GitHub reports mergeable=false |
| #31 | `feature/build296-work-center-and-welcome-mainline` | `integration/build294-onto-build285-source-tree` | Selective Build296 Welcome Workspace + Work Center integration | Draft/open; PR #1651 success; push #1650 in progress |
| #29 | `feature/build297-pollinations-redirect-hardening` | `feature/build296-welcome-workspace-dashboard` | Build297 fail-closed Pollinations redirects | Draft/open; exact-head run #1648 success; phone image test remains |
| #28 | `feature/build296-welcome-workspace-dashboard` | `feature/openrouter-provider-intelligence` | Initial Build296 Welcome Workspace | Draft/open; older alternative; do not merge as-is due whole-chat zoom conflict |
| #35 | `release/build295-version-alignment` | stale `main` SHA | Superseded Build295 metadata alignment | Leave open until #38 validates; do not merge |

## Branch dependency sketch

```text
main
  ├── PR #32 merged: Build295 Work Center component
  ├── PR #36 merged: trusted-intent positive-control test
  └── PR #38: Build295 version metadata alignment (pending)

Source-tree integration alternative:
integration/build294-onto-build285-source-tree
  └── PR #31: Build296 selective Work Center + Welcome Workspace port

GUI feature chain:
feature/openrouter-provider-intelligence
  └── PR #28: Build296 Welcome Workspace (older whole-chat-zoom variant)
       └── PR #29: Build297 Pollinations redirect hardening
            └── PR #34: Build298 Work Center navigation (mergeable=false)
                 └── PR #37: Build299 Work Center activity polish
```

## Archived / independent workstreams

Preserve the Build178 archive branch unchanged. Continue independent provider intelligence, agent/security, backup/restore, Penpot/MCP and GUI work where dependencies permit. See live status and project map for current heads; do not infer that every historical branch is active or integrated.


## Live branch inventory — December 11, 2026 (11:53 AM ET)

| PR | Feature | Branch | Status |
|---|---|---|---|
| #101 | Build337 Work Center responsive test matrix | test/build337-workcenter-responsive-mainline | PR CI #2536 running |
| #102 | Build321 process-death/no-replay proof, latest-main v2 | security/build321-current-main-clean-v2 | Host #100 and Android PR #2541 running |
| #98 | Build335 adaptive GUI/provider safeguards | integration/build335-current-main-clean | Merged as 0b9f6026fe0300f50852de99b8063d077eb2c98b; push #2530 + PR #2531 passed |
| #100 | Build336 encrypted journal corruption fail-closed | security/build336-journal-integrity-clean-main | Merged as 191e3bed5e4ea8b4322a5f0234522d5dea46d9f7; PR #2529 passed |

Superseded and closed: PR #74, #81, #83, #84, #89, #92, #96, #99 v1. Do not merge stale branches with old ancestry. Main is Build335 / 1.10.322 / code335.
**Build370 final migration-ordering correction:** encrypted provider keys and linked-account JSON are now written while legacy recovery values remain intact, authenticated and compared by direct read-back, and only then are legacy plaintext keys removed in a separate commit. This closes the failure window in the initial draft. Latest code head before this documentation update: `1b320035b49c3133e82aa6a166ce1d2d336acaa1`. Exact-head CI rerun is mandatory.
