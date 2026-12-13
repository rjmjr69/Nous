> **Mandatory continuity rule (effective 2026-12-12):** All agents must read root [AGENTS.md](../AGENTS.md), follow [the Agent Continuity and Delivery Protocol](AGENT_CONTINUITY_PROTOCOL.md), and resume from [the machine-readable state ledger](agent-state.json). Live GitHub refs, exact-head checks and artifact provenance outrank stale checkpoint prose. A feature is not delivered until merged into main and verified there; APK and device acceptance are separate gates. Every session must leave an exact executable next action. Do not repeat completed work or claim unverified progress.

# Live Resume Checkpoint — 2026-12-13 UTC

**Authority:** [agent-state.json](agent-state.json) is the machine-readable resume pointer. Re-query live GitHub refs/checks before acting; never reuse stale statuses.

- **Mainline app:** Build376 remains the last integrated app source, SHA `8e55ac3ed4d22be073891e35b7aa8b18297fa292`, version 1.10.322 / versionCode 335. Main head is `d4e5adbcf14ac20e2be0045ac2134fd35b4acea0`.
- **One combined candidate:** PR #171, branch `integration/build377-appfunctions-mcp`, current code head before this ledger commit `e71192b21381f7455efa81a43a7575a074755452`, 135 ahead / 0 behind main. It contains the Build378 GUI, P0 restore/security remediation, Android AppFunctions read-only bridge, MCP owner-reviewed trust registry and delivery-pipeline fixes. Do not merge PR #166, #169 or #170 separately.
- PR #172's 170ms Crossfade is already integrated into PR #171; validate it in the combined candidate and do not merge PR #172 separately.
- **Build378 identity:** versionName 1.10.324 / versionCode 378. Mainline remains Build376 until #171 merges and exact-main CI passes.
- **Current exact-head evidence on `e71192b21381f7455efa81a43a7575a074755452`:** Agent Continuity #75 (run 49045125992) passed; release workflow validation #10 (49045126044) passed; Android CI #3000 (49045126099), Penpot #176 (49045125998) and process-death #283 (49045126048) are in progress.
- Android CI #2998/#2999 failed before Gradle because `ci/verify_committed_source.py` still required the old `"Chat" -> ChatTabContent()` branch. The app now correctly wraps `ChatTabContent()` in a full-size Column inside the full-height Crossfade; verifier updated to test the new layout. Run #3000 is the first fresh build attempt after that fix. Do not repeat the stale verifier diagnosis.
- The release workflow is branch-only and validated syntactically/action-pinned. It publishes a tagged prerelease only after successful mainline Android CI, verifies Full/Lite package/version/signature, and attaches APKs, SHA-256 checksums and provenance. It labels outputs as debug-variant previews unless owner signing identity is configured. No permanent release exists yet.
- CodeRabbit is advisory: `.coderabbit.yaml` sets `request_changes_workflow: false`; unsupported `instructions` was removed. The previous 16-finding review is tied to superseded `e47ddea`; source fixes/tests address the material findings, and a fresh review on the current head remains required.
- Branch protection cannot be read or mutated by the connected GitHub integration (403/no admin mutation action). Owner-admin must verify zero approvals for solo-maintainer flow, required exact-head CI, conversation resolution and admin enforcement. No branch-protection setting is claimed as changed.
- Dropbox's latest verified APK archive remains Build376; Build378 is not yet archived. Physical ARM64 acceptance remains separate.


## Required integration order

1. Wait for exact-head Android CI #3000, Penpot #176 and process-death #283 on PR #171; inspect every job. Agent Continuity #75 and release-workflow validation #10 already passed on the same candidate head.
2. Verify Full/Lite unit tests, lint, R8, APK assembly, size budgets, CycloneDX SBOM, OSV scan, artifact upload, package identity and signature evidence. A prior run failing at source verification before Gradle is not an application compile failure.
3. Obtain fresh CodeRabbit review on the current head. Its status is advisory; independently inspect every material finding. Dismiss the old `e47ddea` review only after the findings are fixed or explicitly dispositioned.
4. Confirm owner-admin branch protection settings. The connected GitHub integration cannot read/change them. Preserve exact-head CI and conversation resolution; the solo-maintainer review-count setting must not create an impossible self-approval gate.
5. If exact-head checks and owner/security gates are satisfied, merge only PR #171. Do not merge PR #166, #169, #170 or #172 separately.
6. Verify the merge SHA is reachable from main and run Android CI on that exact main SHA.
7. Confirm the automated versioned GitHub prerelease appears after successful main CI. Download Full/Lite assets; verify package IDs, versionName/versionCode, signature, sizes, SHA-256, build manifest and source-commit provenance.
8. Archive exact mainline APKs, source, SBOM/checksums and release manifest in Dropbox; re-read uploaded metadata/checksums. Update state, roadmap, README and handoff.
9. Owner installs the exact mainline APK and records device model, Android version, APK SHA and results for active-chat GUI, Chat/Tasks/More, routing, backup/restore, keyboard, landscape, resizing, accessibility and AppFunctions default-off/owner-lock/revocation.
10. Reconcile PRs #159/#161 and dependent #163 against the merged baseline; preserve independent work. Do not delete branches until a dry-run inventory records unique commits and artifacts.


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

This verified checkpoint supersedes older pending-run statements below. Current main is `aad1162e81ec0a36c5eed678a0fb1f1043f0b090`; Build363 remains the latest application/integration milestone, version 1.10.321 / versionCode 334. Build364 is documentation-only.

## GitHub cleanup findings
- 248 branches were discovered across three paginated branch-search results. The repository contains long-lived feature, security, integration, dependency, docs, research, test, archive and release branches. A name alone is not evidence that a branch is safe to delete.
- Six open PRs (#124–#129) remain, all drafts and based on main commit `e51758d823dd6e4f3eed1e112264d8d67f3e3c2d`; each is 10 commits behind current main and diverged. They require selective rebase/clean port and exact-head CI before merge.
- #124 Lifecycle 2.11.1 CI passed; physical ARM64 test remains.
- #125 Compose BOM 2026.12.00 failed the APK-size gate: Lite 29,914,949 bytes vs 29,360,128-byte ceiling. Keep blocked; isolate dependency/DEX growth.
- #126 Activity Compose 1.13.0/Core KTX 1.19.1 CI passed; physical ARM64 startup/navigation/back/launcher test remains.
- #127 Ktor 3.6.2 CI passed; physical ARM64 streaming, SSE, TLS, cancellation and offline test remains.
- #128 Tink R8 keep-rule narrowing CI passed; minified Lite AES-GCM and encrypted capability-grant persistence/restart test remains mandatory.
- #129 minimal conversation-first GUI CI passed; owner phone/ARM64 visual and navigation acceptance remains mandatory.
- No branch refs were deleted or force-moved. The available GitHub connector has no branch-delete operation; preserve historical branches pending a safe inventory-driven cleanup path.

## Safe integration sequence
1. Keep main unchanged while reconciling PRs against current main. Preserve exact source and all unrelated changes.
2. Rebase/port one PR at a time; prefer clean current-main branches for changes that overlap recently merged files.
3. Re-run Full/Lite unit/UI tests, lint, R8, APK-size checks and supply-chain evidence at the exact final head.
4. Obtain physical ARM64 acceptance for GUI, Lifecycle, Activity/Core, Ktor and Tink gates; do not infer device acceptance from CI.
5. Diagnose #125 size failure and reject the combined #117 dependency batch until Lite is within budget.
6. Close only verified duplicate/superseded PRs; archive branch names in the inventory before any future deletion.
7. Synchronize README, roadmap, project map, branch inventory, build history, handoff and Dropbox after every change.

## Dropbox artifact freshness
Dropbox's restored connected integration is available for manual assistant-side uploads, not an unattended GitHub Actions OAuth uploader. Build archives in Dropbox currently lag the latest GitHub milestone; the latest APK artifacts previously verified there were Build280. Do not claim a current Build363 backup until exact artifact files are uploaded and independently listed/verified.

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

## Current implementation checkpoint — 6 December 2026

### Completed on feature branches
- Build294: OpenRouter catalog/provider intelligence, request-level privacy filters, response-only zoom, encrypted owner-private notes, explicit-intent chat note tool, owner approval inbox.
- Penpot: standalone read-only inspection bridge merged to main; Pages deployment is not enabled.
- Build285 port: compact navigation, capability-aware Model Manager and Pollinations Quest-only image generation are being ported onto the hardened source tree in PR #22.

### Immediate sequence
1. Complete PR #10 exact-head CI, then merge into Build285.
2. Complete PR #7 committed-source CI and reconcile security review.
3. Complete PR #22 Full/Lite CI and merge the Build285 port into PR #7.
4. Port Build286–294 features onto the committed-source integration branch; resolve MainActivity/provider/build/workflow overlaps manually.
5. Run Full/Lite tests, Lint, debug APK builds, source archive and diagnostics from the final integration head.
6. Owner phone acceptance; only then prepare a separate release/signing decision.

### Privacy qualification
OpenRouter request-level `zdr=true` and `data_collection=deny` do not override account-level Safety Retention settings. Self-serve accounts may still permit Safety Retention endpoints unless the owner configures ZDR-only / disables Safety Retention at account level or via a guardrail. NOUS cannot verify or change that setting and must not claim zero retention.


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

# NOUS Universal Assistant Roadmap

> **Canonical checkpoint — December 6, 2026:** PR #9 docs synchronization is merged to `main` (squash commit `c66d236`). Build293 passed its original exact-head CI #1438. Build294's exact-head Full/Lite tests, Android Lint, Full/Lite APK assembly and artifact uploads passed in runs #1456 and #1457; PR #20 is now squash-merged into the Build293 feature branch as `5810701`. The updated Build293 branch is running CI #1471 (push) and #1472 (PR). Source-migration PR #7's latest security-fix head is running CI #1469. See [Build294 status](docs/NOUS_STATUS_2026-12-06_BUILD294.md), [continuation handoff](docs/NOUS_MASTER_HANDOFF_2026-12-06_BUILD294.md), and [Build295 Signal Loom Work Center proposal](docs/NOUS_BUILD295_SIGNAL_LOOM_WORK_CENTER_SPEC.md).


**Updated:** December 6, 2026  
**Current phase:** Committed-source migration with parallel security, image, GUI and integration development

## Product north star

NOUS is intended to become a lightweight, local-first, free-first personal assistant that can reason, research and carry out owner-authorized work. It should combine a familiar chat experience with a transparent Work Center, modular provider/integration capabilities, durable tasks and owner-controlled security.

## Current milestone board

| Milestone | Workstream | Status | Acceptance evidence |
|---|---|---|---|
| M0 | Stop main's automatic legacy ZIP failures | Complete | Manual-only coordination workflow; no root ZIP |
| M1 | Preserve Build178 rollback baseline | Complete | `archive/build178-snapshot-2026-12-06` |
| M2 | Commit Android source tree and remove ZIP build dependency | Baseline CI passed; owner review pending | Build280 run #1178; post-sync runs #1190/#1191 pending; draft PR #7 |
| M3 | Stabilize routing, security and accessibility | Build277 CI passed; Build278 hardening continues | Build277 #1176 passed; Build278 #1193 running |
| M4 | Living Interface / Signal Loom GUI | Prototype advanced | Figma dark phone + expanded Work Center; Compose implementation pending |
| M5 | OpenRouter model/route/image/quota intelligence | Continuing | Catalog-grounded eligibility and quota regression tests |
| M5.1 | Pollinations Quest-only image reliability | Implementation in CI | Build281 Quest-only guard, live image catalog and fallback; run #1194 queued |
| M6 | Agent task execution and durable recovery | Continuing | Owner session, action authorization, checkpoints and cancellation tests |
| M7 | Device acceptance and release preparation | Not started | Install, launch, provider, image, backup and signing gates |
| M8 | Release engineering and supply-chain evidence | Planned | SBOM, provenance attestation, reproducible artifact metadata and signing controls |

## M2 — Source-tree consolidation (Build280)

**Branch:** `migration/build280-source-tree-ci`  
**Draft PR:** [#7 — committed Android source and direct-source CI](https://github.com/rjmjr69/Nous/pull/7)

- Build directly from committed `AetherAI/` source.
- Remove the root `NOUS-*.zip` selection/fallback path.
- Pin Gradle 9.3.1 and Java 21 in CI.
- Run Full and Lite unit tests, Android Lint and debug APK assembly.
- Upload diagnostics, test reports, lint reports, APKs and SHA-256 metadata.
- Produce a committed-source ZIP and SHA-256 manifest from `git archive`.
- Keep main as documentation/coordination only until owner-approved integration.
- Preserve Build178 on its archive branch.

**Verified:** Build280 direct-source run #1178 passed Full/Lite tests, Lint and APK assembly. Main was synchronized into the migration branch while preserving the direct-source workflow. The new source-archive workflow is being validated in runs #1190/#1191. PR #7 is a draft; no merge has occurred.

Historical patchers are version-locked. The Build178 Compose patcher targets Build178 → Build179, while the Build244 OpenRouter patcher targets Build243 → Build244. Build277 already contains the Compose extraction and OpenRouter `limit_source` handling; those old patchers must not be replayed against Build277 or the committed-source tree.

**Remaining exit criteria:** post-sync Full/Lite CI, source archive and checksum verification, readable diff review, owner-reviewed PR, and successful device smoke test. Owner approval is required before merge.

## M3 — Routing, security and accessibility

### Build277 feature stabilization

**Branch:** `feature/build277-adaptive-accessibility-router-security`

- Keep model-specific image eligibility grounded in the provider/model catalog.
- Preserve Free Only and explicit paid-use authorization.
- Keep owner-session gating fail-closed.
- Ensure cancellation is propagated while sensitive diagnostics are sanitized.
- Test provider routing, tool advertisement, permission gates and adaptive navigation.
- Do not hide failures by disabling assertions or skipping security tests.

**Verified:** Build277 CI run #1176 passed. Actual Compose rendering and device-level accessibility remain acceptance gates.

### Build278 route/tool security hardening

**Branch:** `security/build278-route-and-tool-registry-hardening`

- Strengthen route eligibility with real credential and model-capability fixtures.
- Preserve account-level and provider-level quota distinctions.
- Keep tool schemas bounded and app-authored.
- Keep owner approval and active-session checks separate from model output.
- Validate the patcher-generated Kotlin tests before Gradle compilation.

A CI failure exposed a literal escaped newline in the generated Kotlin import block. The patcher now emits a real newline and validates the required imports. Run #1193 is testing the correction. The source ZIP/patcher line remains isolated from main and the Build280 committed-source branch.

## M4 — Build279 Living Interface / Signal Loom

**Design branch:** `design/build279-living-interface-prototype`

Figma file: https://www.figma.com/design/hTohsme2uru1kP5M3vDXxP

Current deliverables:
- Dedicated Dark token collection, preserving the existing Light token collections.
- Editable 390×844 dark phone idle-chat screen (node `16:422`).
- Editable 1440×960 dark expanded Work Center (node `16:464`).
- Shared dark shortcut, presence, mobile navigation and rail navigation components.
- Explicit owner-control, Free Only, route-transparency and task-evidence patterns.

Next design work:
1. Add the active-conversation phone state; the idle greeting must disappear after the first message.
2. Keep response text readable and support response-only zoom in the Android implementation.
3. Show actual provider, exact model ID and routing mode only when runtime metadata exists; never invent route values.
4. Add compact, medium and expanded responsive behavior.
5. Convert approved screens into Compose implementation tasks on a source-based feature branch.
6. Preserve owner choice for presentation mood; appearance preferences never change permissions or provider eligibility.

### Penpot read-only bridge

- `feature/penpot-readonly-plugin`: plugin test suite passed in run #14.
- `feature/penpot-bridge-diagnostics`: bridge diagnostics passed in run #19.
- GitHub Pages is not enabled; the raw-GitHub manifest installation route is the current deployment path.
- The plugin uses an owner-issued least-privilege MCP credential held in memory. It does not require a team-level OAuth application or an offline permission.
- Workspace installation and owner connection test remain open.

## M5 — OpenRouter and provider intelligence

- Treat OpenRouter as a first-class modular provider using its OpenAI-compatible endpoint.
- Use live catalog metadata for model IDs, supported input modalities and model-specific image eligibility.
- Distinguish account quota exhaustion from upstream provider capacity using explicit `limit_source` metadata when available.
- Keep cache age, key fingerprint, request budget and provider health visible in diagnostics.
- Prevent repeated retries when account-level quota is exhausted.
- Keep image-generation providers and image-understanding models as separate capabilities.

## M5.1 — Pollinations Quest-only image reliability (Build281)

**Branch:** `feature/build281-pollinations-quest-only-image-fallback`

- Verify `GET /account/key` before image generation.
- Require a valid secret key with `questPollenOnly=true`; reject publishable `pk_` credentials and keys that can spend paid balance.
- Require permitted image-model access and a usable key budget; block account-management permissions not needed for image generation.
- Read the live official image catalog and admit only healthy models marked `paid_only=false`.
- Prefer `black-forest-labs/flux.1-schnell`; use `tongyi-mai/z-image-turbo` as a controlled fallback when healthy and permitted.
- Capture the actual model from `x-model-used`; preserve JPEG/PNG/WebP response MIME.
- Show estimated Quest Pollen usage in the generated-image caption.

Current catalog snapshot: Flux.1 Schnell 0.002 Pollen/image; Z-Image Turbo 0.004 Pollen/image. Prices are read from the live catalog and may change. **Quest-only is not zero-cost:** it consumes Quest Pollen, never paid balance. If Quest balance is insufficient, NOUS stops rather than falling back to paid balance.

Build281 CI run #1194 is queued after the Pollinations metadata test was updated. Physical-device acceptance and the negative paid-enabled-key test remain required.

## M6 — Agent execution

- App-owned tool definitions and trusted handlers only.
- Owner session must be active before read-only tools are advertised or tools execute.
- Sensitive actions require explicit, scoped approval.
- Tool argument schemas are strict and bounded.
- Cancellation must propagate; error text must not expose credentials or private data.
- Durable tasks need checkpoints, idempotency and recoverable state transitions.
- The owner approval review UI has a documentation-only plan on `feature/build277-owner-approval-review-ui`; implement it on a source-based Build282 branch after the Build280 source line is stable. Show action summary, exact requested scope, risk, data affected, expiry and Approve once / Deny controls; the model cannot preselect approval.

## M7 — Device acceptance and release

Required before any production release:
- Install Full and Lite debug APKs on a physical Android device.
- Verify startup, chat, scrolling, attachments, image generation, provider attribution and model ID display.
- Verify Free Only blocks paid providers, including Pollinations keys without Quest-only policy.
- Verify owner approval and permission boundaries.
- Verify backup/restore and keystore invalidation behavior.
- Check battery, storage, network and app startup cost.
- Decide production signing-key reuse/recovery; configure GitHub secrets only with owner authorization.
- Archive source, APK, diagnostics, test results and checksums in Dropbox.
- Do not equate CI success with device acceptance.

## M8 — Release engineering and supply-chain evidence

**Build332 implementation started:** CycloneDX 3.6.1 is applied at the AetherAI root; CI generates an aggregate dependency SBOM with unresolved-dependency failure, a metadata-only checksum evidence package, and immutable action pins. GitHub artifact attestations are deferred until a production release workflow creates signed release artifacts; frequent automated debug/test builds remain unattested. Build332 exact-head validation is pending; this is not a release attestation or signing milestone.

Before production release:
- Generate an SBOM for the Android dependency graph.
- Add signed build provenance/attestation for release artifacts.
- Verify Gradle dependency metadata and lock/verification files.
- Pin third-party GitHub Actions to immutable commit SHAs.
- Record source commit, workflow run, toolchain versions, APK hashes and signing certificate fingerprint.
- Keep debug/test artifacts separate from release-signed artifacts.
- Follow the owner-approved keystore recovery and backup plan; do not generate or replace signing keys without approval.

## Parallel branch rules

- Build280 owns committed-source migration and direct-source CI.
- Build277 owns verified routing/accessibility feature baseline.
- Build278 owns separate route/tool security hardening.
- Build281 owns Pollinations Quest-only image reliability.
- Build279 owns Figma prototype and GUI specification.
- Penpot branches own read-only design-tool integration and diagnostics.
- Dropbox archive branch owns the optional automated uploader; connector-based uploads are independently verified.
- Build178 archive is immutable rollback evidence.
- Main owns documentation and coordination only.
- One writer per branch; no automatic merges; all integration PRs require owner review.

## Research and engineering standards

Use primary specifications and official vendor documentation first, then peer-reviewed research and field-tested release practices. Current references include NIST SSDF (SP 800-218), NIST SP 800-204D, SLSA Build Provenance, OWASP MASVS, Gradle dependency verification, GitHub Actions security hardening, Android app signing, and peer-reviewed software supply-chain research. See `NOUS_RESEARCH_STANDARDS.md` and `NOUS_BUILD280_SOURCE_TREE_MIGRATION.md` for application to NOUS.


## December 6 continuation — 00:12 ET: parallel delivery plan

The seven active workstreams are source migration/PR #7, OpenRouter/provider intelligence, agent execution/security, Build281 image device acceptance, Build279 GUI/Compose, Penpot integration and Dropbox artifact verification. Their detailed current state and receiving-chat instructions are in `NOUS_HANDOFF_2026-12-06_CONTINUATION.md`.

### Corrected milestones
| Milestone | Workstream | Current status | Next proof |
|---|---|---|---|
| M0 | Main legacy ZIP failure containment | Complete | Keep main manual-only |
| M1 | Build178 archive | Complete | Preserve archive branch unchanged |
| M2 | Build280 source migration | Earlier CI #1191 passed; current PR #7 head is newer and mergeability false | Resolve base/head conflict, run exact-head Full/Lite CI, review complete diff; owner approval |
| M3 | Build277/278 routing and security | CI #1176/#1193 passed | Continue behavioral/security review and device checks |
| M4 | Build279 GUI/Compose | Figma prototype advanced; Compose implementation not yet proven | Active chat state, responsive screens, accessible navigation, Compose branch and device UI test |
| M5 | OpenRouter/provider intelligence | Catalog/tool/image metadata foundations exist | Freshness, quota source, paid eligibility, actual model/route diagnostics and fallback tests |
| M5.1 | Build281 Pollinations Quest-only | CI #1195 passed | Real-device positive/negative/exhaustion tests |
| M6 | Agent execution | Runtime/checkpoint/security foundations exist | Approval UX, idempotency, cancellation, task recovery and device validation |
| M7 | Penpot | Plugin #14 and bridge #19 documented passing | Workspace installation and owner connection acceptance |
| M8 | Dropbox archive | Build280 #1178 and Build269–271 present; #1191/#1195 absent from checked listings | Archive, verify exact contents, metadata and SHA-256 |
| M9 | Device acceptance/release | Not complete | Full/Lite device test matrix; owner-controlled signing decision |

### Parallel execution rules
- Do not serialize independent tracks behind PR #7 review.
- One writer per branch; keep feature work isolated.
- Do not port an old patcher unless its target version and source anchors are proven. Build178→179 and Build243→244 patchers are historical/version-locked.
- Do not claim artifact archival based only on a GitHub workflow artifact listing; Dropbox destination listing and content/hash verification are separate gates.
- Quest-only Pollinations consumes Quest Pollen. Insufficient Quest balance must stop without paid fallback.
- CI green is not device acceptance; owner approval remains required for merges, paid usage, signing, release publication and sensitive device permissions.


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


## Current milestone reconciliation — December 6, 2026

The milestone table above is historical where it refers to Build277/Build280/Build281 as the newest state. This section is the current checkpoint.

| Milestone | Current state | Exit evidence still needed |
|---|---|---|
| Source migration / PR #7 | Latest head 6ac6bcd5aff428684a83d7c9c2db93f93b719474; run #1271 passed; draft/open/unmerged | Fresh CodeRabbit review, full diff review, owner approval, post-merge main build |
| Integrated Android candidate | Build285 / 1.10.251; run #1248 passed 1,050 tests, Lint, Full/Lite debug APK assembly | Physical phone install, launch, navigation and regression acceptance |
| OpenRouter intelligence | Integrated through Build283–285 catalog/capability work | Real-key tests across free and paid models; paid-route denial tests; exact route/model attribution; rate-limit and budget-edge validation |
| Signal Loom GUI | Build282 Compose navigation integrated into Build285 | Active-chat, Work Center, adaptive screen and accessibility device acceptance |
| Agent execution/security | Durable job/task, provenance, approval-envelope, bounded execution and recovery foundations present | Human-facing exact-action approval review, denial/expiry/session-revocation tests, UI/device acceptance |
| Pollinations image | Build281 Quest-only policy and live catalog implementation | Actual image bytes, decode/display, fallback, Quest exhaustion and no-paid-spend device tests |
| Penpot bridge | Clean branch PR #8; workflow #35 passed; read-only permissions pinned | Browser CORS, owner workspace install and phone connection acceptance |
| Dropbox backup | Connector path verified; Build269 restored | Upload and verify latest candidate APK/source/diagnostics artifacts |
| Release engineering | Debug builds only | Device acceptance, release keystore decision, secret setup and signed release verification |

## Research update — provider economics and mobile security

- OpenRouter currently documents free :free variants at 20 requests/minute and 50 requests/day for accounts below the qualifying credit threshold; accounts that have purchased at least $10 receive a higher 1,000/day allowance. Failed attempts count. The app must prefer live account/model responses and treat published caps as explanatory defaults, not hard-coded entitlement truth. Sources: [OpenRouter free models](https://openrouter.ai/collections/free-models), [OpenRouter pricing and limits](https://openrouter.ai/pricing).
- OpenRouter's openrouter/free alias can select a free model dynamically. For NOUS diagnostics, retain the actual resolved model/provider rather than reporting only the alias. Use this only if catalog/capability and Free Only policy can prove the selected route is free.
- Android's current security guidance warns that addJavascriptInterface exposes methods to every frame and recommends disabling JavaScript when not required, restricting content/origins and using HTTPS. Prefer AndroidX WebKit origin-allowlisted message listeners for a narrowly scoped bridge when supported. Sources: [Android security checklist](https://developer.android.com/privacy-and-security/security-tips), [Android WebView native bridge risks](https://developer.android.com/privacy-and-security/risks/insecure-webview-native-bridges), [Android JS bridge guidance](https://developer.android.com/develop/ui/views/layout/webapps/native-api-access-jsbridge).
- Use OWASP MASVS as a verification map across storage, cryptography, authentication, network, platform interaction, code, resilience and privacy. MASVS is a control framework, not a claim of certification. Source: [OWASP MASVS](https://mas.owasp.org/MASVS/03-Using_the_MASVS/).

## Next development increment — Build286

**Proposed branch:** feature/build286-owner-approval-review-center, based on verified Build285. Keep PR #7 and PR #8 independent.

Objective: turn the existing app-owned authorization envelope and approval grant foundations into an understandable owner review experience without widening tool permissions.

Acceptance requirements:
1. Show the exact tool/action, target, destination, risk class, estimated cost and provenance summary before approval.
2. Show whether paid use is involved and fail closed when authorization/budget evidence is absent.
3. Distinguish approve, deny, cancel and expired states; no default/implicit approval.
4. Bind approval to the exact task/step/arguments/owner session and short expiry; any changed argument invalidates the grant.
5. No automatic execution after task queueing, app resume or notification wakeup.
6. Add deterministic policy/UI tests for missing destination, unknown provenance, expired request, guest session, revoked owner session, paid action without explicit authorization and changed arguments.
7. Keep the feature modular and reviewable; Full/Lite tests, Lint, debug APKs and diagnostics required.


## Integration architecture correction — Build285 / PR #7 divergence

The source-migration branch is 164 commits ahead of Build285 while Build285 is 42 commits ahead of it. These branches must not be merged wholesale. Build286 is the selective security-parity line: port hardened agent storage/execution, grants, OAuth, OpenRouter budgets/usage/pricing, cookie-free public research and backup/restore transaction controls while preserving Build285's later GUI and modality metadata. CI and artifact evidence must be checked against the final source commit. See docs/NOUS_BUILD286_SECURITY_RECONCILIATION.md in the Build286 branch.


## Active build increments — December 6

- **Build286:** exact-action owner review card and fail-closed review policy; selective port of PR #7 hardening into the Build285 baseline. Latest CI #1313 is in progress. Remaining: exact-head Full/Lite tests, lint, APK artifacts, fresh code review, and real host integration of approval callbacks only when a safe execution path exists.
- **Build287:** response-only pinch zoom with per-message scale and double-tap reset. Latest CI #1315 is pending. Remaining: exact-head Full/Lite tests, lint, APK artifacts and phone gesture acceptance.
- The source-migration branch and Build285 branch are divergent. Security fixes are being ported selectively; do not resolve the divergence with a blind merge.


OpenRouter deep research (December 6, 2026): see [NOUS_OPENROUTER_RESEARCH_2026-12-06.md](docs/NOUS_OPENROUTER_RESEARCH_2026-12-06.md) for live key metadata, free-tier quotas, dynamic alias/provider routing, paid spend guards, model capability metadata and release test requirements.


## Latest validation checkpoint

Build286's run #1313 caught a test-only missing import; it is corrected and run #1319 is in progress. PR #7's Penpot hierarchy review finding has been addressed and its thread resolved; run #1318 is in progress. Build287 response-only zoom run #1315 is pending. Build285 remains the last fully verified integrated candidate.


## OS backup security correction

Build286 now explicitly declares Android 12+ data extraction rules and legacy full-backup rules. Both cloud and device-to-device transfer exclude all app-private data domains, while android:allowBackup remains false. This replaces the previous XML rules that included settings and AetherAI files. NOUS's own encrypted export/import remains the supported backup path. See the Android Auto Backup documentation: https://developer.android.com/identity/data/autobackup


## Proposed Build289 — first owner-approved local action

After Build286 security reconciliation and Build287 response-only zoom pass validation, Build289 should connect the existing AgentTaskExecutor approval callback to an in-memory owner approval inbox and AgentApprovalGrantManager. Start with one app-authored LOCAL_WRITE tool that creates a note in the app's encrypted private workspace. No network, paid API, external connector, arbitrary file access or background execution is enabled. See docs/NOUS_BUILD289_FIRST_OWNER_APPROVED_LOCAL_ACTION_SPEC.md for the execution sequence, security invariants, UI requirements and acceptance tests.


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


## Build280 wrapper and restore review update
- Windows and Unix Gradle bootstrap scripts now read the pinned Gradle distribution URL and verify the official SHA-256 before extraction; the Gradle 9.3.1 binary checksum is pinned. See [Build280 review reconciliation](NOUS_BUILD280_REVIEW_RECONCILIATION_2026-12-06.md).
- Run #1411 passed the backup/restore, v4 discovery, loopback network and source-verifier changes on source head a7329afd0fd1059e71beff62f1ed60a508b2cb03. Wrapper/checksum follow-up source head ecf323bb8b48301c12b2ac738371cbb6ca2a1339 is pending exact-head run #1418.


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


## Build367 — custom endpoint DNS rebinding hardening (December 12, 2026)

- [ ] Complete exact-head CI and Full/Lite size checks for `security/build367-custom-endpoint-dns-pinning`.
- [ ] Confirm DNS hostnames cannot resolve to private, loopback, link-local, reserved or mixed address sets; exact validated answers are used for each connection.
- [ ] Confirm explicitly configured custom IP-literal private LAN endpoints and localhost continue to work without permitting private DNS hostnames.
- [ ] Verify provider redirects remain disabled and system proxy resolution cannot bypass endpoint DNS policy.
- [ ] Expand audit to every network stack: MCP, browser, OAuth, image generation and local endpoints.
- [ ] Audit SecureKeyVault failure-state UX: distinguish empty credentials from unavailable/corrupt secure storage and preserve recoverable ciphertext/legacy data.
- [ ] Add exported-component, OAuth callback state/PKCE, backup/restore, diagnostic-redaction and device-side network tests.
- [ ] Keep Compose Material 3 Adaptive 1.3.0 as a measured isolated experiment only; no dependency addition until Full/Lite APK impact is known.


## December 12, 2026 — Build377 integration and GUI polish checkpoint

**Mainline remains Build376 / 1.10.322 / versionCode 335** at the last verified application-source checkpoint. Build377 is still a PR candidate; do not treat its branch APKs or checks as a mainline release.

### Active integration topology and exact evidence

- **PR #166** `integration/build377-security-p0` targets `main`; before the latest documentation commit it was 87 commits ahead / 0 behind main. It combines the Build377 conversation-first GUI with P0 vault/update security work. Previous exact-head Android CI #2927 (run ID `49036726429`), continuity #26 (`49036726425`) and Penpot #127 (`49036726474`) passed on head `150c9224f68ab963e682a2708e10ec0f668045b1`. These are prior-head checks, not evidence for later changes.
- **PR #169** `feature/android-agent-bridge-20261212` targets `main`; observed 80 commits ahead / 0 behind. Exact-head Android CI #2928 (`49036769284`) and process-death #250 (`49036769192`) passed on `f5c636893071af18cf2962e0e27488339ecb6b0b`. Android 16+ physical-device acceptance remains pending.
- **PR #170** `feature/mcp-tool-trust-registry-20261212` is a dependent PR targeting PR #169's branch. It is 14 commits ahead / 0 behind its parent at `f5c636893071af18cf2962e0e27488339ecb6b0b`. It has no independent exact-head CI run; validate after reconciling it with the latest PR #169 head.

### Latest code and documentation changes on PR #166

- Commit `a4e4babb9e2aecfc1a50d23ec2649b0c64d3ea72`: Retry catches unresolved restore rollback at the Settings UI boundary and preserves in-memory drafts on failure. The callback does not clear credential read barriers when recovery rejects. The Settings save callback now receives an explicit credential-write selection; a Settings-only restore skips provider-key and linked-account writes, while selected credential writes remain mandatory.
- Commit `6f7ce4419b2e5e7a32fcd512f40428d6468a4723`: Chat header receives a restrained gradient/glass edge and a subtle 2.4-second breathing halo behind the existing NOUS logo. Navigation and assistant behavior are unchanged. Reduced-motion preference support and physical-device performance/accessibility review are still pending.
- Commit `477bb90f669c2e0f67d172097adb7d6b0d4bff9c`: remediation documentation corrected to state that digestless direct APK discovery sets `isUpdateAvailable=false`, but the Install Upgrade control may remain enabled; the installer rejects the untrusted/empty URL before download. Binding the control to verified install eligibility remains a UI follow-up.
- Commit `828c3009d71025d917c6a7ad187f4237d1d97089`: machine-readable resume ledger refreshed with current workstream topology, check provenance, pending device gates and next actions.
- Continuity #27 (`49039437291`) passed on code head `a4e4babb9e2aecfc1a50d23ec2649b0c64d3ea72`. Android CI #2929 (`49039437343`) was in progress on that code head when last inspected. Neither run validates the later logo or documentation commits. Require fresh exact-head CI, continuity and Penpot checks for the current branch head before merge.

### Remaining PR #166 review and validation gates

- Four inline findings remained unresolved at the last review inspection: Retry exception handling, settings-only restore credential-write selection, stale machine-readable next actions, and an overstatement about digestless APK install-button behavior. The first two code issues and the latter documentation issue have now been patched; re-read the current review threads and verify against the latest head before resolving them. The ledger next action has also been updated.
- Require exact-current-head Full/Lite unit tests, lint, R8, APK assembly and size budgets, CycloneDX SBOM, OSV scan, restore transaction coverage, process-death checks and artifact provenance/checksums.
- Do not merge PR #166 and PR #169 independently: both modify `MainActivity.kt`. Build one combined integration candidate, preserve all unique changes, and run the full suite on that exact combined head.
- Do not merge PR #170 separately to main while it depends on PR #169. Reconcile it onto the final AppFunctions parent and validate the complete MCP trust registry in the combined candidate.
- Device gates remain separate from CI: verify backup import changes actual provider/account/settings/conversation data and survives process restart; verify ordinary questions after interrupted tool transcripts; verify AppFunctions default-off, owner lock/expiry, revocation during an in-flight request, process death and API 36+ function listing/execution.

### GUI direction

Keep the current conversation-first structure. Improve perceived quality through restrained lighting, gradients, border highlights, softer shapes and consistent pressed/focused/disabled states. Prefer short, low-amplitude transitions and a slow logo breathing effect over constant particle effects or expensive blur. Add reduced-motion handling before release. Avoid changing navigation architecture or adding heavyweight adaptive dependencies just for visual effect.

### Release truth

No new mainline Build377 APK exists until the combined candidate is merged and the resulting `main` SHA passes release CI. The previously archived Build377 PR #155 APKs are branch-preview artifacts, not a release of the current integration candidate. Dropbox is not current for this candidate; archive only exact merged-main artifacts with verified package identity and SHA-256.


### December 12 late update — restore, updater and header corrections

- `a4e4babb9e2aecfc1a50d23ec2649b0c64d3ea72`: Retry now catches unresolved rollback errors at the Settings UI boundary and preserves drafts; settings-only restore skips protected credential writes when Credentials is unselected.
- `6f7ce4419b2e5e7a32fcd512f40428d6468a4723`: animated logo halo and gradient/glass header polish.
- `02dc43457d29f5b6f0b718548394e696093691c9`: corrected the ordinary Settings Save call to pass the explicit credential-save selection.
- `5c86e2dc2e70ff15ca8afb6236631355e046099b`: Install Upgrade now remains disabled unless the latest check reports a newer version and a valid published SHA-256 is available for that exact URL; changing/clearing the URL clears eligibility.
- `cd81860c996ca04515e44c75f50c3e200e688d7f`: remediation notes corrected to describe the install eligibility gate.
- `6ee0b0910999710c928a265c8159561519176b91`: refreshed machine-readable resume evidence and next actions.
- PR #166 now compares 92 commits ahead / 0 behind `main` at the observed compare; latest PR #166 head is `6ee0b0910999710c928a265c8159561519176b91`. Fresh exact-head workflow runs must be observed for this head; earlier #2927, #2929, #2934 and continuity #27 belong to earlier heads and cannot be reused as current validation.
- Review threads still show the original Retry/settings-only restore comments as unresolved. Recheck current code and fresh review state after exact-head CI before resolving; the docs findings should also be re-evaluated.

## December 12 final integration checkpoint — restore, visual polish and exact-head gates

### PR #166 latest implementation
- Backup preference export and import now share the same restorable-key policy. Device-local provider/linked-account replacement-authority markers are excluded from portable backups.
- Linked-account migration tolerates malformed legacy residue only when an encrypted collection authenticates. Valid legacy records may be merged; malformed entries remain preserved and cannot disable the authenticated encrypted collection. Legacy-only malformed data stays fail-closed.
- GitHub App Factory's separate token draft is updated only after the restore COMMITTED marker is durable and rollback snapshot cleanup has run.
- Retry and Settings-only restore corrections remain in place: Retry catches rollback rejection and preserves drafts; settings-only restore does not attempt credential writes when Credentials is unselected.
- GUI now has a rounded 22dp header, 2.8-second breathing halo, subtle glints, reduced system-motion handling, gradient composer edge, and softly elevated rounded assistant reply surfaces. No new UI dependency was added.
- Relevant commits: ac98232bb9823e6f7a2805482cb5eb1b3b67ddd7, c73725240fa2ddfb449ba6449517ce30b8c44387, 5500c0651590b3a600e93e6130ac749bad9d728f, c43737a3054176459a72b1b5797c871ca551ab59, f8500ccd6499e285013566941be12ecfc4ec2642, 00f3bae4ed988b820484efb9ca9e3c7ecac7ca0f, 7c50b0a807f1cf8ebbd7c638aae3d45711d9ecad.
- Latest observed PR #166 code head before the documentation updates was 7c50b0a807f1cf8ebbd7c638aae3d45711d9ecad; compare showed 102 ahead / 0 behind main. Continuity #42 and Penpot #143 passed on earlier head 00f3bae4ed988b820484efb9ca9e3c7ecac7ca0f; Android CI #2944 was still in progress on that earlier head. Do not use these checks as exact-head proof for the later composer, remediation and roadmap commits.
- PR #166 still requires a fresh exact-head Full/Lite build, lint, R8, size, SBOM/OSV, restore tests, artifact metadata and fresh review approval. Physical ARM64 acceptance remains pending.

### PR #169 AppFunctions security
- The AppFunctions bridge now requires a process-local owner UI unlock proof matching the active persisted owner-session ID. A cold service process starts without that proof and cannot resurrect an old persisted session by itself.
- Each AppFunctions request captures the availability generation and must retain it at initial authorization, before handler dispatch and after result generation. A disable/re-enable cycle invalidates every older request; capability listing rechecks before returning.
- Tests cover cold service owner-session isolation and off/on request invalidation. Research and handoff documents were updated on the feature branch.
- Exact-head Android CI, process-death and fresh review must run on the latest PR #169 head. Earlier #2928/#250 validate only the old code head and cannot be reused.

### Integration order
1. Finish PR #166 current-head Full/Lite and security review.
2. Finish PR #169 exact-head Android CI/process-death/security review.
3. Reconcile dependent PR #170's 14 MCP trust-registry commits onto the final PR #169 parent; preserve MCP store/tests/research and validate the combined tree.
4. Combine #166 + #169 + #170 because MainActivity changes overlap. Run one complete exact-head build/security matrix and fresh review.
5. Merge only after green checks and review approval. Verify the new main SHA, then build Full/Lite from main, inspect package/version/signature/hash, and archive exact release artifacts in Dropbox.

## Build378 combined integration candidate — December 12, 2026

- **Candidate branch:** integration/build377-appfunctions-mcp. It is based on the current PR #166 security/GUI integration branch and ports the PR #169 Android AppFunctions bridge plus PR #170 owner-reviewed MCP trust registry into one source tree. This avoids independently merging overlapping MainActivity changes.
- **AppFunctions GUI:** the connected-assistant setting is integrated in Provider Settings, defaults off, requires an active owner session and Android 16+ platform support, and exposes only free read-only public research functions. The runtime is installed in MainActivity; a process-local owner unlock proof and per-request consent generation gate cold service startup, lock/guest transitions and off/on races.
- **Question routing:** the Build378 coordinator filters orphaned tool transcript messages from previous interrupted requests; ordinary questions no longer inherit a stale tool-only routing requirement.
- **MCP trust registry:** the combined tree includes encrypted owner-reviewed tool-definition pins, endpoint/schema/description/annotation fingerprints, owner lock/revocation and corruption fail-closed behavior. Approval remains a review record only; generic remote MCP execution remains disabled.
- **Build identity:** Build378, versionName 1.10.324, versionCode 378. Full/Lite CI artifacts must be built from this combined candidate and then again from the exact merged main SHA. No Build378 APK is yet validated.
- **Integration approach:** PR #166, #169 and #170 are not to be merged independently. This candidate ports the required source/tests and merges the MCP research additions into the current GUI/security baseline. Preserve the original PRs as evidence until the combined PR passes.
- **Validation gates:** continuity ledger; exact-head Full/Lite unit tests; lint; R8; APK size; SBOM/OSV; process-death; restore/rollback; AppFunctions KSP metadata and owner authorization; MCP encrypted-store tests; fresh review; artifact metadata and SHA-256. Owner device acceptance on Android 16+ remains separate.
- **GUI polish:** rounded active-chat header, subtle logo halo/glints with Android system animation respect, gradient composer edge and softly rounded assistant reply surfaces are included. Next pass: short state-change transitions, consistent focus/pressed/disabled states, TalkBack and large-font checks, and frame/battery measurement.
- **Next action:** create/verify the combined PR, obtain exact-head workflows and fresh review, fix any compile/test failures in parallel with GUI refinement, then merge only after all gates pass and verify the resulting main SHA and APK provenance.


## December 12, 2026 — Build378 integration continuation

- Active candidate is PR #171, branch `integration/build377-appfunctions-mcp`; source head before this roadmap update: `7653c410b6e424a88ce6ddeed58373b7a2f3f69a`, 116 commits ahead / 0 behind main `d4e5adbcf14ac20e2be0045ac2134fd35b4acea0`. Main remains Build376 / 1.10.322 / versionCode 335. No Build378 release APK exists yet.
- Exact-head checks observed on that source: Android CI #2965 (`49041805990`) in progress; process-death #264 (`49041806019`) in progress; continuity #56 (`49041805997`) passed; Penpot #157 (`49041806005`) pending. Refresh after this documentation commit; never reuse older run results as current-head evidence.
- PR #166 CI #2956 exposed a test failure in backup preference policy: camelCase device-local vault authority aliases were not normalized. The combined PR #171 now canonicalizes key names before blocklist/sensitive-key checks and retains the regression assertions.
- Credential Retry now publishes each credential domain only after that domain's readability flag is rechecked. If the callback returns empty fallback data while a vault domain is still unreadable, unsaved drafts remain intact.
- PR #172's 170ms destination Crossfade and compatibility-accurate Connected Assistants description were ported into PR #171. The transition collapses to zero duration when Android system animator motion is disabled. Keep motion subtle and validate TalkBack, large fonts, frame stability and battery on hardware.
- PR #166/#169/#170/#172 are source/dependency evidence only; the combined candidate is PR #171. Do not merge those overlapping/dependent PRs separately. PR #171 still requires current-head Full/Lite tests, lint, R8, size, SBOM/OSV, process-death, restore regression, fresh review and owner device acceptance before merge.
- The last run inventory showed multiple queued/running jobs across superseded heads. Preserve useful independent process-death/CI evidence; avoid cancelling running jobs indiscriminately. Record exact head SHA for every result.
- Immediate next: inspect current PR #171 runs and test reports; fix first causal failures; get fresh review; merge PR #171 only after all gates pass; verify resulting main SHA and release Full/Lite artifacts from main. Then archive exact APKs and checksums in Dropbox and update this roadmap/agent-state/handoff again.


## Delivery-path remediation — 2026-12-13 UTC

The single Build378 integration candidate is PR #171, branch `integration/build377-appfunctions-mcp`; do not resurrect PR #166/#169/#170/#172 as parallel merge targets. Live main is `d4e5adbcf14ac20e2be0045ac2134fd35b4acea0` (Build376 / 1.10.322 / code 335). Exact PR head `e47ddea23d6b7c8ec7ef69bddb77751c6ed468b9` passed Android CI #2970 (run 49041911417), Agent Continuity #61 (49041911406), Penpot #162 (49041911387) and process-death #269 (49041911381). Subsequent delivery-pipeline changes are a new head and require fresh validation.

### Implemented on the candidate branch
- `.github/workflows/release.yml` publishes a tagged GitHub prerelease only after successful committed-source CI on main. It takes APKs from that exact successful workflow run, validates Full/Lite package IDs and version metadata, verifies signatures with apksigner, and attaches APKs, SHA-256 checksums, signing-certificate evidence and a provenance manifest. `workflow_dispatch` provides a manual test/build route.
- The release workflow labels outputs as debug-variant previews unless the signing evidence proves a configured owner signing identity; it never claims Play Store production signing. The tag includes version/build and the exact source SHA.
- `.coderabbit.yaml` explicitly sets `reviews.request_changes_workflow: false`; CodeRabbit remains advisory. Review findings must still be independently examined and valid security/data-integrity findings fixed before merge.
- Android CI now includes the release workflow in its path filters and validates its YAML syntax and immutable action pins.

### Current blockers and exact next action
The prior candidate SHA `e47ddea23d6b7c8ec7ef69bddb77751c6ed468b9` has green exact-head checks, but the new commits invalidate those results. The new head must pass Android CI, continuity, Penpot and process-death checks before merge. CodeRabbit's prior review contains 16 inline findings, including backup/vault integrity, owner-session renewal, UI composition, MCP fingerprint persistence and a pre-existing HTML parsing ReDoS exposure; each finding must be checked against current source and either fixed or explicitly dispositioned. Do not dismiss valid security findings as mere bot noise.

Branch protection cannot be changed through the current connected GitHub integration: the protection read endpoint returns 403 and no admin mutation action is available. Owner-admin settings remain a gate; no one should claim that CI is a required merge check until the settings are verified. Do not delete branches as part of this remediation. A dry-run inventory is required first.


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
