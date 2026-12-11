> **Verified Build328 milestone — December 11, 2026:** Draft PR #81 (security/build328-agent-journal-corruption-fail-closed), version 1.10.315 / code328, is stacked on Build321 PR #74. Exact-head push #2324 and PR #2325 both passed on code commit 3c0a26447d084dcac4786d696bf542d04cef73ec: 668 Full tests + 668 Lite tests passed, Android Lint passed, Full/Lite debug APK assembly passed, and all four new corruption tests passed in both variants. Full APK 49,423,084 bytes SHA-256 2d1fd426cbfb812e11ff796caf063a6cef51b9b5dfb2a58767f42c19ca34bab6; Lite APK 26,593,098 bytes SHA-256 06e00364e7f3e5b9d73a7d886cbe70569d6b2d934724c6bbb22ac8e7e5a4a1a1. [Build328 artifacts](https://github.com/rjmjr69/Nous/actions/runs/48719742348). Debug only; no merge, release signing or distribution.
>
> **Build321 host test:** push #53 failed before the app test because API35 Google APIs x86_64 did not boot under TCG. Updated to API31 AOSP x86_64, 320x480, 2GB/two cores. New host push #57 and PR #58 are running; Android PR #2330 is pending. No process-death pass claimed.
>
> **Parallel branch CI:** Build322 PR #75 run #2244 passed; Build323 #76 #2245 passed; Build324 #77 #2268 passed; Build325 #78 #2291 passed; Build326 #79 #2289 passed. Build327 PR #80 corrected the synthetic viewport assertion and exact-head push #2328 / PR #2329 are running.
>
> **Build328 checkpoint — December 11, 2026:** New draft branch `security/build328-agent-journal-corruption-fail-closed`, stacked on Build321 PR #74. Version 1.10.315 / versionCode 328. The encrypted agent-action journal now classifies tampered ciphertext, malformed plaintext, unsupported schema, empty persisted bytes and oversized journal data as `CorruptionException`; transient stream I/O remains `IOException`. DataStore's default rethrow corruption handler is retained; no ReplaceFileCorruptionHandler or empty-journal recovery is configured. Four regression tests cover tampering, byte preservation, malformed payload, unsupported schema and empty input. Exact-head Full/Lite, Lint and APK validation pending. No merge, signing or distribution.

Research: Android documents that DataStore does not automatically recover corrupted files by default; a configured ReplaceFileCorruptionHandler would write a replacement default. The action journal must not use that behavior because it could erase unresolved DISPATCH_STARTED records. Sources: https://developer.android.com/topic/libraries/architecture/datastore and https://developer.android.com/reference/kotlin/androidx/datastore/core/CorruptionHandler.

## Build321 host harness correction — December 11, 2026

### Evidence from failed host run #45
- The Gradle project path correction worked: `gradle -p "$GITHUB_WORKSPACE/AetherAI" installFullDebug` completed with BUILD SUCCESSFUL and installed the Full debug APK.
- The emulator action's `pre-emulator-launch-script` is parsed into individual newline-delimited commands and invokes each as a separate `sh -c`. A multi-line `if/then/fi` block therefore failed with `Syntax error: end of file unexpected (expecting "fi")`. The diagnostic pre-launch block was removed. The action-step environment still supplies `ANDROID_I_WANT_MY_TCG=yes`; the same run log showed it in the action environment and the emulator launched with `-accel off`.
- The host script then reached the first probe but Android rejected `am startservice` with `Error: app is in background uid null`. This is an Android background-service-start restriction, not a Gradle or registry assertion failure.

### Fixes committed
- `7e43a21b38df72d24a0c998044ff2a077431b6b5`: remove the multi-line pre-launch shell block that the action executes line-by-line.
- `c8a72a2c94331be96ad005ffc4b73e38b2047851`: bring `MainActivity` to the foreground with `adb shell am start -W -n "$PKG/.MainActivity"` before each shell-triggered probe service start. The host runner remains external and still force-stops the entire package between first dispatch and replay.
- `9aa46739c033a31e60143fa33af74139f891f7b7`: include `scripts/test-agent-process-death.sh` in both push and pull-request workflow path filters so harness-only fixes trigger validation.

### Fresh validation
- Exact-head host push workflow #53 is running.
- Exact-head host PR workflow #54 is running.
- Exact-head regular Android PR CI #2317 is running.
- No process-death pass is claimed until the host test proves a different process PID after restart, persisted `DISPATCH_STARTED`, `handler_count=1`, and owner-review count remains one.

### Research
- Android background-service execution limits: https://developer.android.com/develop/background-work/services
- Android foreground-service background-start restrictions: https://developer.android.com/develop/background-work/services/fgs/restrictions-bg-start
- Emulator runner `main.ts` parses the pre-launch script and invokes each parsed command separately with `sh -c`: https://github.com/ReactiveCircus/android-emulator-runner/blob/main/src/main.ts
> **Build321 checkpoint — December 10, 2026:** Exact-head Android CI #2220 passed on code head `6f50a468b6ac6e512662668db947bbfeb12c5032`. The separate host emulator workflow #30 failed before test execution: emulator 37.3.10.0 launched with `-accel off` but did not receive `ANDROID_I_WANT_MY_TCG=yes`. Corrected in commit `c940ff8569b184428dfea7f7dc3a4dfa7ed1d2a4` by moving the opt-in to the emulator action's explicit step-level environment and adding a pre-launch assertion. Fresh host push workflow #38 and PR workflow #39 are in progress; Android PR CI #2250 is also in progress. No process-death replay-prevention pass is claimed yet.

> **Current NOUS checkpoint — December 10, 2026:** Main remains Build305 / 1.10.292 / code305. Build319 PR #70 passed exact-head PR CI #2171; Build320 PR #72 code-bearing head passed #2173. Build321 PR #74 latest code head `6f50a468b6ac6e512662668db947bbfeb12c5032` passed exact-head Android CI #2220: Full/Lite tests, Lint, debug APK assembly, source archive and diagnostics all succeeded. Full debug APK 48 MB SHA-256 `e5e5ca11296c3fae672fb4c8ca69b8f7c5425f901a2213fa266fc40a8e574b74`; Lite 26 MB SHA-256 `420932d6e73d5de83631dd94f554c8e2d72bf578f743698fb9072bc19be60438`. Host emulator workflow #30 failed before test execution because the hosted runner lacked KVM; the workflow now sets `ANDROID_I_WANT_MY_TCG=yes` to permit TCG fallback in commit `35d0402f4a6f35cf7c23fc8325193eef8fc0a2d6`. Fresh emulator run pending. No process-death pass or physical-device acceptance is claimed.

> **Build320 — OpenRouter strict privacy request wiring — December 10, 2026:** Branch `privacy/build320-openrouter-strict-request-policy-v3`, version 1.10.307 / code320, cleanly stacked on the latest Build319 branch head. The existing owner-controlled strict privacy option now applies `provider.zdr=true` and `provider.data_collection=deny` to actual serialized OpenRouter requests after routing config assembly, preserving Free Only allowlists, zero-price caps and Fastest latency sort. Disabled mode and non-OpenRouter routes remain unchanged. Official OpenRouter docs confirm request-level ZDR may still allow Safety Retention unless account privacy/guardrail is ZDR-only; it does not filter external tools/plugins or establish compliance. Build320 exact-head CI pending; no APK or green result claimed.

> **Build319 — owner provenance acknowledgement port — December 10, 2026:** New branch `security/build319-owner-provenance-acknowledgement` is based on Build318 PR #69's clean-mainline candidate (code head `c1209607d2300983ea8e61a3caefe0301086ca76`), not stale Build315 ancestry. It ports the validated Build315 policy/UI/controller: external, connected-service, tool, model-generated, unknown-origin and personal/sensitive provenance require an exact-envelope-bound owner acknowledgement before the existing single-use grant; UNKNOWN/SECRET remain blocked; USER_DIRECT + PUBLIC remains frictionless. Version 1.10.306 / code319. Build315 predecessor passed #2068; Build318 base passed #2116. Build319 exact-head Full/Lite, Lint and APK validation is pending. No merge, signing, distribution or device acceptance.

> **Build318 integration candidate — December 10, 2026:** `integration/build318-mainline-owner-outcome-review` selectively ports Build308's owner action-outcome review queue on top of Build317/Build316 clean-mainline stack. Version 1.10.305 / code318. It adds a read-only owner review queue for uncertain action outcomes in Tasks and Work Center, without retry, replay or dismissal controls. Original Build308 PR #58 passed #1978/#1979; the cumulative clean-mainline Build318 head passed exact-head PR CI #2116 (Full/Lite tests, Android Lint, Full/Lite APK assembly, source archive and diagnostics). PR creation awaits Build317's current CI and base workflow filter update.

> **Build317 clean-base candidate — December 10, 2026:** `integration/build317-mainline-tasks-workcenter-port-v2` is based on the latest Build316 PR #66 head, including its current documentation and workflow updates. It ports the Tasks → Work Center shortcut from validated Build307. Version 1.10.304 / code317. Exact-head PR CI pending. PR #67's first branch was superseded before validation because Build316's base advanced by documentation-only commits; v2 is the current candidate. No merge, signing, distribution or device acceptance.

> **Build317 stacked candidate — December 10, 2026:** PR #67 `integration/build317-mainline-tasks-workcenter-port` is stacked on validated Build316 PR #66. It ports the Tasks-screen Work Center shortcut from Build307. Exact-head CI for the stacked port is pending; original Build307 #1961/#1962 do not validate this clean-mainline port.

> **Build316 validation milestone — December 10, 2026:** Draft PR #66 code-bearing head passed exact-head PR CI #2075: Full/Lite tests, Android Lint, Full/Lite APK assembly, metadata, source archive and artifacts. Full APK 48 MB SHA-256 `fb20ea919cea0c3ace310086ae5f3b1d6cc31ad43def16e2c88d520dea0e1602`; Lite APK 26 MB SHA-256 `95ce66b0de4e513b23b1925f67876536b89b188ec330044f4ed243dd47f4ab59`. Artifacts: https://github.com/rjmjr69/Nous/actions/runs/48640077775. The Build306 dispatch enforcement is now validated on a clean mainline port; phone acceptance and merge review remain open.

> **Build316 CI checkpoint — December 10, 2026:** Draft PR #66 exact-head PR CI #2075 is running. Checkout, Java 21, Gradle 9.3.1 and committed-source verification passed; Full/Lite tests, Android Lint and Full/Lite APK assembly are in progress. The original Build306 #1958/#1959 passes do not validate this clean-mainline port.

> **Build316 integration candidate — December 10, 2026:** Created `integration/build316-mainline-agent-dispatch-port` directly from current main / Build305. Selectively ported Build306's durable action dispatch enforcement, owner/guest revalidation, pre-handler DISPATCH_STARTED boundary, OUTCOME_UNKNOWN handling and independent-verification success gate. Build306's source branch passed #1958/#1959, but this clean-mainline port requires its own exact-head CI. Build316 is version 1.10.303 / code316. PR remains to be opened after source review; no merge, signing, distribution or device acceptance.

> **Current NOUS mainline checkpoint — December 7, 2026:** PR #46 (Build303 integration), #47 (OpenRouter Fastest routing), #49 (OpenRouter serving-provider attribution), #50 (credential-safe Pollinations HTTP), and #52 (Build304 Work Center owner privacy + verified-step checkpoints) are merged to main. Build305 PR #54 is being retargeted to main and now bumps version to 1.10.292 / versionCode 305. It contains the metadata-only action idempotency policy and encrypted DataStore journal, but is not wired into AgentToolRegistry dispatch; no at-most-once side-effect guarantee or automatic retry is claimed. Previous code head passed PR CI #1927; version bump and documentation reconciliation require fresh exact-head validation. No release signing, distribution or physical-device acceptance is claimed.

> **Authoritative continuation checkpoint — December 6, 2026:** Build294 is the latest feature integration candidate, and Build295 GUI work is now underway. Mainline delivery chain: PR #7 (committed-source CI), #22 (Build285 Signal Loom/Model Manager/Quest image route), #24 (Build294 owner approvals/private notes/privacy/response zoom). New GUI PR #25 adds the adaptive Signal Loom Work Center foundation; it is not yet wired into MainActivity. Current exact-head CI runs: #1531/#1533/#1534 and #1519; check their final conclusions before claiming success. Read [provider privacy and Pollinations authentication research](docs/NOUS_PROVIDER_PRIVACY_AND_POLLINATIONS_AUTH_RESEARCH_2026-12-06.md), [resume order](docs/NOUS_RESUME_READ_ORDER_2026-12-06.md), [master handoff](docs/NOUS_MASTER_HANDOFF_2026-12-06_BUILD294.md), [completion roadmap](docs/NOUS_ROADMAP_TO_COMPLETION_2026-12-06.md), [current status](docs/NOUS_STATUS_2026-12-06_BUILD294.md), [Build295 GUI design](docs/NOUS_BUILD295_SIGNAL_LOOM_WORK_CENTER_DESIGN.md), and [branch inventory](docs/NOUS_BRANCH_INVENTORY_2026-12-06.md).


> **Authoritative continuation checkpoint — December 6, 2026, 3:49 PM EST:** Build294 is the latest feature integration candidate (1.10.281 / versionCode 294), but the source-tree delivery chain is still in progress. Active PRs: #7 source-tree CI (fix commit e2b3212 under run #1517), #22 Build285 Signal Loom/Model Manager/Quest image port, and #24 Build294 owner approvals/private notes/privacy/response zoom. Do not confuse feature-branch merges with mainline release. Read [resume order](docs/NOUS_RESUME_READ_ORDER_2026-12-06.md), [master handoff](docs/NOUS_MASTER_HANDOFF_2026-12-06_BUILD294.md), [completion roadmap](docs/NOUS_ROADMAP_TO_COMPLETION_2026-12-06.md), [current status](docs/NOUS_STATUS_2026-12-06_BUILD294.md), and [branch inventory](docs/NOUS_BRANCH_INVENTORY_2026-12-06.md). Latest CI failure root cause and fix are documented in those files; run #1517 is not yet verified green.

> **Current checkpoint — 6 December 2026:** Penpot read-only bridge is merged to main. The Build294 Android feature stack is merged down through Build286; PR #10 is awaiting exact-head CI. PR #7 (committed-source migration) and PR #22 (Build285 feature port onto that source tree) remain draft integration gates. No Android feature stack is merged to main yet. See [Build294 status](docs/NOUS_STATUS_2026-12-06_BUILD294.md) and [master handoff](docs/NOUS_MASTER_HANDOFF_2026-12-06_BUILD294.md).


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


> **Build321 host-test update — December 10, 2026:** Host push #41 and PR #42 reached the emulator but failed before probe execution because Gradle resolved the repository root instead of `AetherAI/`. Corrected in commit `0ecd1cebd20b982764dfa654984c5c36c578c3d0` using explicit `gradle -p "$GITHUB_WORKSPACE/AetherAI"` and absolute workspace paths. Fresh host CI is pending. Regular Android PR CI #2280 passed, but no actual process-death pass is claimed.
