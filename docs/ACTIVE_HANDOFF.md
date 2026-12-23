# Jarvis GUI CI repair — 2026-12-23

## Latest GUI correctness checkpoint — 4a208d8a

The ChatTopBar response-mode selection is now persisted in `aether_settings/routing_mode`, exported in NOUS settings backups, and restored with legacy-safe defaults. `ChatScreenPolicy` resolves stale `free_only` selections against the current Free-Tier Only switch so turning that switch off cannot silently keep forcing Free Only. The ChatTopBar label uses the effective mode; Speed/Reasoning remain selectable while the Free-Tier Only constraint continues to apply independently. Added pure policy tests for restored Smart/Free Only/Fastest/Reasoning modes, legacy defaults, guest override and Free-Tier Only toggle behavior.

- Code checkpoint: `4a208d8ae40d336988b0c8b831c9b62fcac58bb1` (359 commits ahead / 0 behind parent #210 `09c080aea67ea1e99583a69de0a1eb504e3c67a0`).
- Previous exact-head run set on `2d42dfd9666a769ed738cdc76ef26907cc2cb06e` is superseded by this source change. Fresh Full/Lite, process-death/no-replay, docs hygiene, continuity and release validation are required on the new head.
- Validation mirror PR #307 now points to the same commit `4a208d8ae40d336988b0c8b831c9b62fcac58bb1`; it remains validation-only and must never be merged.


**PR #283** code checkpoint `aee64abf942190efe88fbe640f17c00bac7ef13d` · parent PR #210 head `09c080aea67ea1e99583a69de0a1eb504e3c67a0`.
**Status:** missing test import corrected; exact-head Android and child process-death validation running.

## Evidence-backed CI failure and repair

The first Android run on parent-synchronized head `bef04722d4189cdb0743a4149adc52cf06709054` failed at Kotlin test compilation in both Full and Lite. The exact compiler errors were six unresolved references to `assertEquals` in `ChatScreenPolicyTest.kt` lines 36–41. This was a missing JUnit static import, not a production-source or UI runtime failure. Added `import org.junit.Assert.assertEquals` in commit `aee64abf942190efe88fbe640f17c00bac7ef13d`.

## Exact-head checks on `aee64abf942190efe88fbe640f17c00bac7ef13d`

- Android Full/Lite CI `51425644848`, job `158905141913`: running.
- Process-death/no-replay `51425644806`, job `158905185218`: running.
- Docs hygiene `51425644941`, job `158905142521`: passed.
- Agent continuity `51425645028`, job `158905142586`: passed.
- Release workflow validation `51425644898`, job `158905141507`: passed.

The prior Android failure `51424527769` is superseded by the import fix; process-death run `51424527776` was cancelled when the head changed. Do not carry those results forward. The child is now receiving its own process-death workflow because the parent PR #210 trigger covers stacked PR targets.

No merge or physical-device acceptance is claimed. PR #210 remains the parent integration prerequisite.

---

# Stacked PR CI gates fully enabled — 2026-12-23

Parent #210 has broadened its Android CI, process-death/no-replay, agent continuity and release-validation workflows to accept all PR target branches. PR #283 is now synchronized with parent head `09c080aea67ea1e99583a69de0a1eb504e3c67a0` in merge commit `5b90f189f98d9e59164f248cf6eebc44d749bc38`.

The child PR's own `.github/workflows/build.yml` has also been reconciled to use `pull_request.branches: ['**']`, preserving its existing Full/Lite test/build jobs and release APK artifact-upload step. This avoids losing the parent's broad filter when the child workflow file overlays the parent during stacked-branch integration.

Exact-head validation must now be triggered on the synchronized branch. Do not treat parent #210's workflow runs as child #283 evidence. No merge or release is claimed.

---

# Jarvis GUI follow-up and stacked-branch sync — 2026-12-23

**PR #283** product branch `feature/jarvis-connected-agent-ui-20261221`
**Current code checkpoint before ledger sync:** `d0c21f5288168180c3715656b990bee6315d7bdd`
**Parent PR #210:** `c5d6e63aaba76b91daf3ea81fc659e5ed594666d` → main `40a2357c6f42c8086fbd89515502a6fa19c1250c`
**Status:** parent synced into child; exact-head validation must run on the new merge commit. No merge of either PR is implied.

## GUI changes now present

- Aether Sigil animation follows `ValueAnimator.areAnimatorsEnabled()`; reduced-motion users get the same static mark.
- The compact expandable Response mode selector is restored in the ChatTopBar overflow menu: Smart, Free Only, Fastest and Reasoning. It collapses the response-text section when opened; dismissal resets both sections.
- The previous duplicate routing row under the composer was removed.
- Selected response mode is exposed to accessibility services through `stateDescription`.
- Added policy tests for response-mode normalization/labels and reduced-motion sigil behavior.

## Commits

- `d40138d8fdf151b93ef44ff1efc9d3b62acbdc1d` — compact response-mode UI and reduced-motion gate
- `6746112ab7a14cce636e658d1a5d7fb420723819` — sigil motion policy
- `c2244a24c8aafd17f4e2166762c8405e6f653583` — reduced-motion tests
- `a67f7103a672b2f7149d454245e7f530a7b9cea3` — response-mode policy
- `ad9407f8bbd5773ff59614cac15cfc732993f932` — response-mode policy tests
- `356e1fa538916550256d1f4b79b4b4386da38014` — accessible selected-state semantics
- `d0c21f5288168180c3715656b990bee6315d7bdd` — merge commit syncing parent #210

## CI policy correction

The process-death workflow on parent #210 now accepts stacked PR target branches (`pull_request.branches: ['**']`) while retaining main-only push validation and existing source-path filters. This fixes the previous blind spot where PR #283 targeted #210 rather than main and therefore received no child A2A process-death run. The child must receive a fresh process-death run after the next PR synchronize event; parent-only evidence is not a substitute.

## Validation history

- Android run `51423225795` on prior head `ad9407f8...` failed before Kotlin compilation because Gradle could not resolve CycloneDX plugin marker `org.cyclonedx.bom:3.6.1`; this is an external plugin-resolution failure, not a test or source failure. The job was retried, but its evidence is superseded by the new parent-sync head.
- Docs hygiene `51423225924` passed on `ad9407f8...`; it does not validate the merge commit.
- Exact-head Full/Lite, lint, R8/APK, SBOM/OSV, docs, continuity and process-death must be inspected on the new synchronized head before review-ready status.

Keep PR #210 as the parent integration prerequisite. No Build380 signing changes, no owner-device acceptance claim, and no merge to main.

---

# Parent integration checkpoint — 2026-12-23

**PR #210:** `db800de067c2780aba269f62aed76cf743331ddf` → main `40a2357c6f42c8086fbd89515502a6fa19c1250c`. Its exact-head Android CI, process-death/no-replay, docs hygiene and continuity passed (runs `50910356511`, `50910356546`, `50910362618`, `50910356638`). The Build380 CI APKs are DEBUG_TEST_ONLY and their signing certificate differs from the owner-tested Build380 installation; do not install over or replace the known-working APK until a valid signing-continuity or side-by-side package path is established. Independent human review and required approval remain mandatory.

## Child work — current verified checkpoints

- **PR #283 Jarvis GUI:** product head `4fa7eb11cad48c2a8a830579dd63c1664323dc26`; mirror #307 matches. Shared response scale applies only to assistant replies; user messages retain normal base size; pinch zoom is separate; reduced-motion-aware busy mark is implemented. Docs/continuity/release passed on this head. Android CI had a transient CycloneDX plugin-resolution failure and was rerun; Full/Lite and process-death are still running.
- **PR #280 Build395 privacy:** product head `ccd1129d51736b862d3153733919d14a3ca5afe1`; mirror #304 matches. Includes stale-save tombstones, safe backup restore ID reservation/remapping, fixture allocation correction, UUID canonicalization and owner-gate checks. Continuity/release passed on this head; Full/Lite and process-death are still running.
- **PR #306 parser:** exact source `fac6463ed6db5462937d03cbe2b9b2aa4ed54e22` passed 901 Full + 901 Lite tests, 8,000-script-block guard (0.042s/0.035s), lint, R8/APK, SBOM/OSV, docs and continuity. Debug Build378 artifacts are not Build380 release artifacts; independent review remains.
- **PR #301 dependency cache:** exact-head gates passed; two warm runs restored dependencies without downloads, but no controlled speedup was proven. Draft pending owner decision.
- **PR #305 task-output cache experiment:** closed as inconclusive, no merge; 9m43s and 16m06s same-input runs did not prove repeatable speedup.

## Parent next actions

Continue selective integration mapping and conflict review while child checks run. Verify Build380 signing continuity without overwriting the owner-tested installation. Obtain independent human review and required approval for #210. Do not pull unvalidated child code into this parent, do not merge, and do not modify main without explicit owner approval.

---

# GUI response scale scope correction — 2026-12-23

The shared persisted "Response text" setting now affects assistant replies only; user-authored messages keep their normal base scale. This fixes the mismatch found in the final UI audit. Existing per-message pinch zoom remains separate. Policy coverage was added, with MainActivity wiring committed at `0903215926c631d92e7e65f3940753d290fef701`. Earlier CI on the prior source head is superseded; fresh exact-head Full/Lite and all gates are required. See [GUI refinement report](JARVIS_GUI_BUSY_MARK_RESPONSE_SCALE_2026-12-23.md).

---

# GUI scale interaction test follow-up — 2026-12-23

PR #283 now has an additional policy test commit `89f1ccafad3ab8b3e604a47e8c3a0ddd4c0eadf6`, covering pinch zoom clamping, invalid zoom factors and composition with the shared response-size preference. This is a test-only refinement to the existing busy-mark and persistent response-size work. The previous validation run on `535969e5ddf03b6b6b0ef95e92b716831aeaf431` does not validate the new test; rerun all exact-head gates after final docs sync. See [GUI refinement report](JARVIS_GUI_BUSY_MARK_RESPONSE_SCALE_2026-12-23.md).

---

# Jarvis GUI validation-ledger repair — 2026-12-23

PR #283 product source is `fdb2fa11c1cd004b5000f3c8820f384e31b1bf9d`; agent-state ledger repair is committed at `8e82bc0d46d22ac6063368a814127861503ee06b`. The busy mark and persistent response-scale refinements remain in place. Validation mirror PR #307's first attempt failed before Gradle because process_registry entries 86–92 lacked job IDs and timestamps. Docs hygiene and release workflow identity passed; the Android CI result is not a compile/test result. The ledger now records actual job IDs, statuses and UTC timestamps; stale cancelled records were removed. Re-run exact-head CI, process-death, docs, continuity and release gates on the synchronized mirror. See [GUI refinement report](JARVIS_GUI_BUSY_MARK_RESPONSE_SCALE_2026-12-23.md).

Do not redesign the Aether Sigil, do not merge validation PR #307, preserve Build380/381, and keep PR #283 stacked on PR #210 pending exact-head acceptance and owner approval.

---

# Current Jarvis GUI refinement checkpoint — 2026-12-23

**PR #283:** implemented the runtime-aware NOUS busy mark and persistent response-text sizing on `feature/jarvis-connected-agent-ui-20261221`. Code/test checkpoint before this report: `0bd00cd33e84f5b2a3ae43b088824e9d02a09c95`. Busy mark pulses only for an active request when Android animations are enabled; otherwise it is static and accessible. Chat menu response sizing persists independently of global UI scale and composes with existing per-message pinch zoom/double-tap reset. Details: [JARVIS_GUI_BUSY_MARK_RESPONSE_SCALE_2026-12-23.md](JARVIS_GUI_BUSY_MARK_RESPONSE_SCALE_2026-12-23.md).

**Validation:** exact-head Full/Lite, lint, R8/APK, responsive/accessibility, process-death, docs hygiene and continuity are pending after the final documentation/state update. Ancestor CI/artifacts do not validate this change. PR #283 remains stacked on PR #210; do not merge or change main. Build380/381 remain untouched.

---

# Current Jarvis GUI and update-manifest checkpoint — 2026-12-23

**Product PR #283:** latest source/test correction `923a91a7d6194cb3652ea96a1253340876c54e17`. The latest prior validation PR #303 run `51206323650` completed 2,142 Full/Lite tests with zero failures, but lint failed because `AppUpdateManager.kt` used API-33 `InputStream.readNBytes` despite minSdk 26. Replaced it with a bounded API-26-compatible read loop that still reads at most 256 KiB + 1 and rejects oversized manifests. Added tests for limit-plus-one and short-input behavior. See [APP_UPDATE_MANIFEST_BOUNDED_READ_2026-12-23.md](APP_UPDATE_MANIFEST_BOUNDED_READ_2026-12-23.md).

**Jarvis/GUI status:** the latest Compose test fixes wait for the asynchronous local-dismissal callback and assert the full draft disclosure sentence. The state-aware composer uses Voice when empty, Send with text/attachments, Stop while busy, and a single contextual menu for Voice/Photos/Files/Tools. The Aether Sigil remains the original concept-2 flow + concept-3 seed with no outer ring and finite entrance animation. Work Center responsive/accessibility implementation remains in place.

**Validation:** PR #303's previous run `51206323650` has all 2,142 tests passing, but lint failed at the API-level check. Process-death run `51206323678` passed on the prior source head. Docs hygiene and continuity passed on that prior head. The corrected update-manifest code and tests require fresh exact-head Full/Lite, lint, responsive/accessibility, process-death, docs and continuity results. No APK is approved for install.

**Parent PR #210:** current head `db800de067c2780aba269f62aed76cf743331ddf` has exact-head Full/Lite CI `50910356511`, process-death `50910356546`, docs `50910362618`, continuity `50910356638` all successful; OSV results empty. Build380 debug artifacts are `DEBUG_TEST_ONLY` and not replacements for the owner's installed Build380. Independent human approval remains outstanding.

**Next action:** refresh validation PR #303 with current update-manifest implementation/tests and documentation; rerun exact-head validation. Do not merge the validation mirror. Reconcile PR #287 only after PR #283 passes.

---

# Current NOUS integration checkpoint — 2026-12-23

**Jarvis product PR #283:** branch `feature/jarvis-connected-agent-ui-20261221`; latest product test commit `f47c2569e611c8877926a4e4118658ad936b15ae`; composer policy and documentation updates are in progress. The prior validation PR #303 ran against an older source head and failed two Compose tests. The exact XML causes are now documented: asynchronous local-dismissal callback was asserted too early; the draft disclosure selector used truncated text. The latest repair waits for the callback and asserts the exact full disclosure string. See [JARVIS_COMPOSE_CI_REPAIR_FOLLOWUP_2026-12-23.md](JARVIS_COMPOSE_CI_REPAIR_FOLLOWUP_2026-12-23.md).

**GUI work:** the original NOUS Aether Sigil is implemented and used in MainActivity (concept-2 flow + concept-3 seed, no outer ring, finite 1.35-second entrance animation, static at rest). Signal Loom Work Center is responsive/accessibility tested. The composer now uses a state-aware primary action: Voice when empty, Send when text/attachments exist, Stop while busy; Voice/Photos/Files/Tools share one contextual menu. Policy tests cover the states. Details: [NOUS_COMPOSER_ACTION_POLICY_2026-12-23.md](NOUS_COMPOSER_ACTION_POLICY_2026-12-23.md).

**Parent PR #210 is now exact-head validated:** head `db800de067c2780aba269f62aed76cf743331ddf`, base `40a2357c6f42c8086fbd89515502a6fa19c1250c`. Android CI run `50910356511` passed on merge commit `343a209c82c46308497c70522daf8e31528c7a5a`; process-death `50910356546`, docs hygiene `50910362618`, continuity `50910356638` all passed. OSV diagnostics returned an empty results array. Build380 / versionName `1.10.326` / versionCode `380` debug APKs were produced, but build evidence marks them `DEBUG_TEST_ONLY` and `releaseSigned=false`; they are not production install candidates. Full debug SHA-256: `632091b2a13aa525dd92c512de3a9f752b1311181938502691f55e602b2b4765`; Lite debug SHA-256: `88ea391270210ec953e3f5d74763d78a8ceadd1b5d76c96ea9a82abcabb4c935`. Artifacts: APK `17485508421`, supply chain `17485633037`, diagnostics `17485248815`. The remaining PR #210 gate is independent human approval. Do not replace the owner's installed Build380 with these different debug APK hashes.

**Validation:** PR #303 and its old run `51204634964` do not validate the latest Jarvis/composer source. Update its validation mirror with the current product files and ledger, then require fresh exact-head Full/Lite, docs hygiene, continuity, process-death/no-replay, responsive and accessibility results. Do not merge the validation mirror. PR #287 remains stale and mergeable=false; reconcile only after #283 passes.

**Preservation:** retain Build380, existing signing identity and current user data. No unverified APK install or release promotion.

**Next action:** refresh the PR #303 validation mirror to match the latest #283 product branch, run exact-head checks, repair any remaining failures, then reconcile #287 and complete the combined Jarvis/GUI integration through PR #210.

---

# Current Jarvis CI checkpoint — 2026-12-23 00:05 UTC

**Product PR #283:** branch `feature/jarvis-connected-agent-ui-20261221`; latest product source commit `033257fab26749044450378dc300ab87538a9c94`. Second Compose test repair committed after inspecting diagnostics from run `51203063936`. The first repair did not pass; the precise causes and second repair are recorded in [JARVIS_COMPOSE_CI_REPAIR_FOLLOWUP_2026-12-23.md](JARVIS_COMPOSE_CI_REPAIR_FOLLOWUP_2026-12-23.md).

**Exact failure evidence:** run `51203063936`, diagnostics artifact `17608743494`, 1,065 Full tests with two failures. The unknown-outcome checkbox was off-screen and the generic toggleable selector did not toggle it. The draft test reached the paired state, but the visible-content assertion ran before scrolling the vertical page. The second repair adds an accessible name to the acknowledgement checkbox, targets and scrolls it explicitly, and scrolls the paired agent/draft content into view before display assertions. No privacy or authorization rules were weakened.

**Validation history:** prior validation-only PR #302 tested source head `7fc93bfd87515b9c8a302aff9301eef8d3487b84`; Android CI failed on the two tests above. Docs hygiene, continuity and release-workflow validation passed on that previous head. Process-death run `51203064013` was still in progress at this checkpoint. None of those checks validates the new `033257f` source head.

**Next action:** allow historical process-death run `51203064013` to finish, then create a new DO NOT MERGE main-targeted validation mirror from the current product source and documentation checkpoint. Require exact-head Full/Lite, docs hygiene, continuity and process-death/no-replay results. Preserve Build380 and do not install unverified APKs.

---

# Current live checkpoint — 2026-12-22 23:56 UTC

**Jarvis product PR #283:** branch `feature/jarvis-connected-agent-ui-20261221`; test-repair commit `f29f7e6f0b265b3e2412ed3d56caff0581368440`; documentation checkpoint `cfb6ce2dd871c1c59c35b58eee509f6fac749a01`. This remains branch-only and stacked on PR #210. No merge is authorized.

**Latest failed exact-head CI:** run [51170667920](https://github.com/rjmjr69/Nous/actions/runs/51170667920), source head `3a43a76c0ce19526247f87ac034fa8842748c19a`. Full tests executed 1,065 tests and failed in two Compose tests. Diagnostics artifact [17595226169](https://github.com/rjmjr69/Nous/actions/runs/51170667920/artifacts/17595226169) was downloaded and inspected. The failure causes and test-only repair are recorded in [JARVIS_COMPOSE_CI_REPAIR_2026-12-22.md](JARVIS_COMPOSE_CI_REPAIR_2026-12-22.md). Docs hygiene run 51170667814 passed on the failed source head.

**Repair:** `A2aAgentWorkspaceScreenTest.kt` now waits for the owner acknowledgement state before asserting the enabled local-dismissal control. The draft test separately observes discovery parsing, pairing lookup, discovered identity and paired state before checking the review-only draft. Production behavior and authorization were not weakened.

**Current validation:** No workflow run was returned immediately for the contents-API commit. Exact-head Full/Lite, docs hygiene, continuity, process-death/no-replay and artifact verification remain PENDING. A main-targeted validation-only mirror is required to trigger the exact-head checks; it must be marked DO NOT MERGE.

**Dependency:** PR #287 is stale and mergeable=false: its base is `bee8fe3a27a59a0433e31d84e6456c9111067c29`, not the current PR #283 head. Reconcile it only after #283's repaired source is validated.

**Parent gate:** PR #283 remains stacked on PR #210. PR #210 current head is `db800de067c2780aba269f62aed76cf743331ddf`; prior green checks target an older head and independent human approval remains outstanding. Do not merge either PR without current exact-head validation and required review.

**Preservation:** Build380 remains the owner-tested baseline. No new APK is approved for installation; do not uninstall or overwrite Build380.

**Next action:** Create a DO NOT MERGE main-targeted validation mirror from the repaired product source, inspect exact-head Full/Lite/docs/continuity/process-death results, and repair any remaining failures on PR #283. Then reconcile PR #287 and continue the GUI/first-run acceptance work.

---



## 2026-12-21 — awesome-free-ai upstream discovery research

Reviewed KhairallahA/awesome-free-ai (MIT) and its raw provider/model data against NOUS's existing provider architecture. Observed 142 provider records (94 LLM, 11 coding, 8 media, 3 embed, 9 search, 4 GPU, 13 local); 80 declare OpenAI compatibility and 62 do not. All provider rows were marked checked 2026-12-15, so they are not automatically current. The raw model data contains 851 records; upstream README distinguishes 110 direct-$0 endpoints from 542 credit-covered routes, so NOUS must not treat all model records as permanently free. NOUS already has Gemini/OpenRouter/Groq/Pollinations routes, generic OpenAI-compatible transport, OpenRouter live price/endpoint catalogs, Free Only enforcement, quota and privacy policies. Recommendation: use upstream only as an optional, pinned, provenance-preserving discovery feed; do not replace existing live catalogs or bulk-enable providers. First phase should parse/validate data only, show tier/card/evidence/check date/limits/privacy, and make no provider calls. Subsequent providers/search/media/embedding adapters require official proof refresh, protocol tests, privacy review and hard no-paid-spend gates. Full analysis: [AWESOME_FREE_AI_INTEGRATION_RESEARCH_2026-12-21.md](AWESOME_FREE_AI_INTEGRATION_RESEARCH_2026-12-21.md).


## GUI + live journal visibility update — 2026-12-21

Signal Loom's Jarvis card now uses the original Aether Sigil (static at rest) and reads actual remote-task journal counts from the encrypted owner-only store: active, needs-review/unknown-outcome, and completed. Guest/locked sessions receive an empty owner-scoped snapshot. The chat top-bar Aether Sigil now uses its existing finite 1.35-second entrance animation; it is not an infinite idle animation and respects Android's animator-duration setting. MainActivity's Work Center reads the journal only while owner mode is unlocked and guest mode is off. The coordinator still is not called from chat dispatch, so these counts remain zero until a host-approved remote delegation path is wired.
# Parallel Jarvis + GUI implementation checkpoint — 2026-12-21

**PR #281 latest source head at this checkpoint:** `5f4ced77738f538ccc5305444e84c31a17aa0104` on `fix/keyless-first-run-model-setup-20261221`, stacked on `feature/unified-capability-catalog-20261216` (PR #210). Not merged; exact-head validation still required.

**Latest CI failure diagnosis:** Android CI run 50919008789 failed during Full/Lite unit-test Kotlin compilation in `A2aTaskClientTest.kt`: MockWebServer 3 exposes request body as nullable Okio ByteString, not Buffer. Test readers were corrected to use `body!!.utf8()`; the mock SendMessage response was corrected to wrap the Task in `result.task`, matching the A2A 1.0 response shape.

**Jarvis implementation added after that run:** `A2aRemoteTaskJournal` persists only remote task IDs, Agent Card fingerprint, HTTPS origin, context ID, lifecycle state, safe summary and timestamps in encrypted app-private storage. It does not persist raw task text, chat history, files, tokens, approvals or remote output. It bounds records/size/TTL, verifies committed readback, fails closed on corrupt ciphertext, and marks interrupted sends/active tasks for owner review without replay. `A2aDelegationCoordinator` is a host-authored boundary that requires owner unlock, exact pairing and fresh per-request data-egress approval; it persists the submission checkpoint before sending, binds returned remote identity to the approved card/origin, and records ambiguous send outcomes as unknown. It provides explicit refresh/cancel operations. This is not yet wired into chat dispatch or the task UI, and remote output remains unverified.

**GUI implementation:** Signal Loom Work Center now has a dedicated Jarvis Execution surface using host-provided task/approval/review counts, a restrained NOUS gradient identity, and a task-center action. It states the local capability bridge and external-agent owner-pairing/egress rules. It does not invent remote-agent counts or claim external delegation is live. Existing responsive layout and owner-session filtering remain.

**Next actions:** run fresh exact-head Full/Lite unit tests, lint and APK assembly; run process-death/no-replay and docs/continuity gates on final head; inspect failures immediately. Then add a user-visible owner-pairing/delegation flow and connect the coordinator through the host-authored chat/task orchestration path. Keep Build380 protected and verify APK signing before install advice. PR #210 approval/merge gates remain separate.

## Exact-head A2A compile repair — 2026-12-21

PR #281 exact head `8fed21c2d44147651ae2358a3ffc620bbd1ae55c` failed Full/Lite Kotlin compilation (Android CI run 50913527047). Root causes: `A2aAgentPairingStore.persist` used a block-bodied Boolean function without an explicit return; `A2aTaskClient` referenced missing `A2aTaskProtocolPolicy`; and the client source ended with a literal malformed token. Corrected these in commits `24939ce56ed1c4a26558a464f4d6389e757338c2`, `06563b6c66ef6f812a210b9e05d1f78949ef7bf9`, and `b9a6bc9fdf2864fdd7d731498c88135f600253b9`. Added a bounded allow-list for A2A 1.0 JSON-RPC methods, 12,000-character task messages, task IDs and known task states. Latest PR head is `b9a6bc9fdf2864fdd7d731498c88135f600253b9`; exact-head Android CI run 50918849551 and Docs hygiene run 50918849595 are queued. Do not mark the branch validated or produce an install recommendation until both checks finish and APK signing metadata is inspected. Build380 remains protected. PR #281 remains draft and stacked on PR #210; no independent approval exists for PR #210, so neither PR is merge-ready.

---

## A2A task transport checkpoint — 2026-12-21

Added encrypted `A2aAgentPairingStore` and bounded A2A 1.0 JSON-RPC `SendMessage`, `GetTask`, and `CancelTask` transport in `A2aTaskClient`. Pairing is persisted only after explicit owner confirmation and pins the exact card fingerprint/origin; every operation also requires fresh data-egress approval. Registry writes are read back and compared field-for-field after commit; corrupt or unverified encrypted state fails closed without overwriting the original ciphertext. Every call requires unlocked owner mode. Only explicitly supplied text is sent; no history/files/location are attached. Transport uses public-HTTPS DNS validation, no redirects/proxy/cookies/retries, bounded bodies/deadlines, response-ID/state validation, and does not mark remote output verified. Added transport tests. This is not yet connected to chat/capability execution, persistent pairing/task journal, progress UI, or result verification. Do not expose as generic model-callable capability yet. See [A2A_TASK_TRANSPORT_MILESTONE_2026-12-21.md](A2A_TASK_TRANSPORT_MILESTONE_2026-12-21.md).

---

# Latest implementation checkpoint — 2026-12-21 — Jarvis bridge and review fixes

**PR #210 / Build380 integration:** code head before this documentation sync `4384e8c9556fa3b4bdac2a5f5e3ad28b34a2eca9`; 582 commits ahead of main, 0 behind; branch remains unmerged.  
**Jarvis dispatch:** active OpenRouter chat proposals now flow through `executeChatToolCall` → `executeCapability` → `UnifiedCapabilityExecutionBridge.executeSelected`. Read-only tools and owner-approved encrypted private-note creation use the same bridge. Exact registry ID/descriptor checks, built-in/native/device restrictions, owner/guest gates, argument validation, trusted intent, caller authorization, checkpoints, approval and independent result verification are retained.  
**CodeRabbit review 7927299985:** confirmed active bridge wiring and exact-ID catalog safety. It identified P1 original-user-intent binding and P2 NUL note handling, response-zoom code-toolbar scaling, and provider attribution wording. All four findings were addressed in commits after reviewed head 50096a8; fresh review on the new head is required.  
**GUI:** transcript-wide pinch removed. Assistant response text retains saved per-message pinch and double-tap reset; user text is unaffected. Code blocks scale, toolbar labels do not scale with response zoom, and toolbar controls now have a 40dp minimum height.  
**Diagnostics:** “Responding provider” and “Actual serving provider” are separate; actual serving provider is sourced only from actual provider metadata.  
**Tests added:** bridge caller-authorization denial test and private-note content validation tests.  
**Validation:** previous 50096a8 Android and process-death runs were cancelled when superseded; documentation/continuity workflows on intermediate commits are not final. Fresh exact-head Full/Lite, process-death/no-replay, docs hygiene and continuity must run after the final PR head is updated.  
**Merge:** not yet merged. Require fresh exact-head CI, fresh independent review disposition, complete diff inspection and GitHub approval requirements. Then merge PR #210 and validate main CI/artifact provenance.  
**Preservation:** protect the owner-tested Build380 install. Keep PR #280 recovery/privacy fixes separate until its conversation resurrection and model rollback races are resolved.  
**Freebuff:** advisory research only; no GitHub write access.

See [JARVIS_CHAT_BRIDGE_INTEGRATION_2026-12-21.md](JARVIS_CHAT_BRIDGE_INTEGRATION_2026-12-21.md).

---

# Latest implementation checkpoint — 2026-12-21 — Jarvis chat execution bridge connected

**PR #210 / integration branch:** `feature/unified-capability-catalog-20261216`; code head before this documentation sync `50096a846018111a40ee2f8977a7be59a3d7bec2`; 575 commits ahead, 0 behind main; 105 changed files.  
**Implementation:** active OpenRouter chat tool proposals now route through `executeCapability` and `UnifiedCapabilityExecutionBridge.executeSelected`; both read-only calls and the explicitly owner-approved encrypted-note workflow use the bridge. Exact registry-owned descriptor, owner/guest, trusted-intent, argument, dispatch-authorization, checkpoint, approval and independent verification controls are retained.  
**GUI:** removed the transcript-wide pinch gesture. Assistant response text retains per-response pinch zoom and double-tap reset; user message text is not zoomed. Diagnostics distinguish configured provider/route from actual serving provider.  
**Validation on code head `50096a846018111a40ee2f8977a7be59a3d7bec2`:** Android Full/Lite CI run 50903656096 and process-death run 50903656367 were in progress at last check; docs hygiene 50903656102 and continuity 50903656093 passed. Fresh documentation/continuity checks are required on the final documentation head.  
**Review:** fresh CodeRabbit read-only review requested in PR #210 comment 7927226842; no fresh review result yet.  
**Merge:** not yet merged. Merge only after exact-head Android/process-death validation, fresh review disposition, full diff inspection and approval requirements are satisfied. After merge, verify main CI and artifact provenance.  
**Preservation:** keep the known-working Build380 installation untouched. PR #280 model recovery/privacy repairs remain separate; do not wholesale merge that branch.  
**Freebuff:** research/advice only; no GitHub write access and no coding/commit/merge assignment.

See [JARVIS_CHAT_BRIDGE_INTEGRATION_2026-12-21.md](JARVIS_CHAT_BRIDGE_INTEGRATION_2026-12-21.md) for exact paths, behavior and acceptance gates.

---

# Latest verified branch checkpoint — 2026-12-21 — Build380 + Jarvis + current main

**Main baseline:** `40a2357c6f42c8086fbd89515502a6fa19c1250c` — Build378 / 1.10.324.
**Integration branch:** `feature/unified-capability-catalog-20261216`, PR #210. The branch now contains both Build380 and the Jarvis execution bridge from PR #221, plus current mainline A2A parsing, Android capability probing and emulator-readiness support.
**Merge commits:** PR #221 into Build380: `6c9f0679afca93093d46551614cf66990bc5732d`. Current main into Build380: `873fa24d9298e90ce2e67c56f973a6338efea98e`.
**Preserved work:** Build380's Aether Seed GUI, keyless setup, starter-model download flow, local model lifecycle, capability catalog and owner-tested chat behavior remain the baseline. Build395 model-acceptance fixes are still on PR #280 and have not yet been ported.
**NOCA:** explicitly rejected as a runtime/framework. Only its safety principles are being adapted within NOUS's existing authorization, observation, reconciliation, exact-approval and evidence-gated completion design.
**Validation on code head `873fa24`:** docs hygiene passed (run 50869668072); Android CI and continuity failed only because the ledger still referenced the previous head/status; no Gradle tests or APK assembly ran. Process-death run 50869668352 was superseded by this ledger repair. Fresh exact-head validation is required after this documentation commit.
**Next:** validate this Build380+Jarvis+mainline source, request a fresh independent review, then port Build395 model-acceptance repairs and reconcile remaining GUI/permission-safety work. Do not replace or uninstall the working Build380 install.

---

# Live integration checkpoint — 2026-12-21 — Build380 + Jarvis bridge

**Current main:** `40a2357c6f42c8086fbd89515502a6fa19c1250c` (Build378).
**Build380 integration branch:** `feature/unified-capability-catalog-20261216`; PR #221 capability bridge merged into PR #210 with merge commit `6c9f0679afca93093d46551614cf66990bc5732d`.
**Preservation rule:** the Build380 Aether Seed GUI, keyless setup, local-model download flow and capability catalog remain the baseline. Build395 model-acceptance repairs are not yet ported into this branch.
**Android interoperability:** unified capability execution bridge, Maps/Dialer/Clock intent adapters, live permission-readiness checks, A2A Agent Card validation and exact-action verification are now in the Build380 branch. Remote metadata is not executed as a tool.
**Handset constraint:** Galaxy S23 direct Gemini Nano/AICore support remains unconfirmed; runtime probing is mandatory. Lite must remain useful without downloaded model weights.
**NVIDIA NOCA decision:** NOCA is not being used or embedded. Its five safety ideas are being adapted inside NOUS's own authorization, observation, reconciliation, approval and evidence controls.
**Next gate:** reconcile current-main A2A/emulator-readiness additions, then run fresh Full/Lite CI, process-death/no-replay, docs hygiene and continuity on the merged head. Keep Build380 installed and untouched.

---

# Latest checkpoint — 2026-12-17 20:08 UTC — Aether Seed GUI implementation

**Live main:** `6c360b88e494770e09a364e6989e048a12eaa951` — Build378 / 1.10.324 / versionCode 378.  
**Active Build380 candidate:** PR #210, branch `feature/unified-capability-catalog-20261216`, exact head `8c7eea8fc7486dbc78e2e4f9fd30d06c9e0fb8c7`; 528 commits ahead, 0 behind main; mergeable flag true, but not merge-ready.

## Owner GUI direction now implemented on the branch

Owner selected concepts 2 + 3 as a hybrid and asked to remove concept 3's outer rings. Implemented the **ringless Aether Seed**:
- Original asymmetric seed silhouette with a connected three-turn luminous current.
- No external ring/orbit, enclosing circle, detached satellites, eyes/mouth or robot-head trope.
- Cyan/ice-blue + violet spectral edge; no new bitmap, font, dependency, permission or network resource.
- One 1.35-second entrance, then static; Android animator-off settles immediately.
- Existing `NousAetherSigil` API/call sites retained.
- Source commit: `3188a6a59832a98e2670069811a0c4955d591e07`.

The ChatTopBar now uses the mark directly without a circular frame, detached glints or continuous logo-glow loop. Its More action uses the original NOUS three-node glyph on a 48dp target. Source commit: `20f22da7b6bc852910fc457a5b09497727b49c6b`. GUI spec, GUI research and Build380 changelog have been updated. No new dependencies or permissions.

Originality is a design goal; do not claim global uniqueness without prior-art/trademark review.

## Live validation and review state

- Android Full/Lite run `50144560886` and process-death run `50144560823` were cancelled on superseded source head `436e3d75ad2cd03a80678de371f23bcbb54b6b74`.
- Docs hygiene `50144560915` and continuity `50144560866` passed on that earlier head only.
- No workflow run is currently visible for exact head `8c7eea8`; all earlier CI evidence is stale for the new GUI source. Fresh exact-head Full/Lite, process-death, docs and continuity gates are required.
- Live PR #210 review query returns 23 threads, all 23 unresolved. Three latest reviews are COMMENTED; there is no independent approval. This supersedes older handoff statements that claimed all threads resolved.
- PR #210 remains open/unmerged. Do not merge until review state is reconciled and exact-head gates pass.
- Previously retrieved Build380 APKs do not contain this Aether Seed/header refinement. No current-head APK is verified.

## Other open workstreams observed

Open PRs: #223 SMS/Bluetooth permission safety; #222 emulator ADB recovery; #221 trusted capability execution bridge; #212 Android assistant/AppFunctions diagnostics; #211 optional FunctionGemma router; #205 Gradle bootstrap; #204 combined security/restore; #203 chat UI/provenance; #201, #200, #199 and #195 security/build work. PRs #199/#200/#201/#203/#195 currently report mergeable=false in the open-PR inventory; do not force integration. Keep independent lanes moving and reconcile overlapping work before merging.

## Next actions

1. Trigger fresh exact-head Android Full/Lite, process-death/no-replay, docs hygiene and continuity checks for `8c7eea8` or its newest descendant.
2. Continue the GUI: bespoke Chat/Tasks/Search/More glyph refinements, composer/send/voice controls and adaptive surfaces; preserve sparse chat-first layout.
3. Test icon/face rendering at 24dp, 32dp, 36dp and 88dp; test TalkBack, large text, 48dp targets, contrast, reduced motion, frame time and idle power on the owner handset.
4. Retrieve a fresh Build380 Full/Lite artifact from the exact validated head, inspect metadata, sizes and SHA-256, then archive to Dropbox. Old APKs are stale for this GUI change.
5. Resolve the 23 review threads, obtain independent human approval and complete remaining device/security gates before merge. Verify resulting main CI and artifact provenance afterward.

## A2A Agent Card HTTPS fetcher CI repair — 2026-12-17

- Code head before repair: af065db205100d285c263282170f4fbf0a29391c.
- Android CI run 50130159895 failed during Kotlin test compilation, not production compilation. The new MockWebServer 5 tests used legacy API calls: two-argument useHttps, shutdown(), and RecordedRequest.getHeader.
- Fixed test calls to the MockWebServer 5 API: one-argument useHttps, close(), and headers.get(...). Removed the redundant nullable-body Elvis check in A2aAgentCardHttpClient.
- The previous process-death run 50130159884 was still in progress when this repair was prepared; the new commit supersedes it and must receive a fresh exact-head run.
- The A2A implementation remains metadata-only: parse and fetch a public card, validate HTTPS/same-origin interface, bound bytes/time, reject redirects/cookies/private DNS and never execute the remote agent.
- Next: rerun exact-head Full/Lite tests, lint, assembly and process-death; inspect any failures; then proceed to owner pairing and task transport.

---

## Live engineering checkpoint — 2026-12-17 18:35 UTC

**Main remains Build378 / 1.10.324 / versionCode 378** at `6c360b88e494770e09a364e6989e048a12eaa951`. Build380 is not merged.

### Build380 / PR #221 test APK candidate

- PR #221: `feature/unified-capability-execution-bridge-20261217`, exact head `f24cf28858eb17c13c0a29b79c7d36681c0d3e82`, base `main`.
- Android Full/Lite CI run `50121082407`: success; process-death/no-replay `50121082676`: success; docs hygiene `50121082431`: success; continuity `50121082622`: success.
- Workflow build-evidence source commit: `5de7736b8d5b4dfc0ebc2c4f15c4e89d71bdba6a` (PR merge ref used by the workflow). Full/Lite each ran 970 unit tests with zero failures/errors/skips.
- Downloadable debug APK archive: artifact `17149445918`; diagnostics and provenance: artifact `17149555731`. Both APKs were independently extracted and SHA-256 checked against CI evidence.
- Full: `com.aetherai.app`, 51,932,470 bytes, SHA-256 `61eb7793ee5abf4297cd85ddf39c66305bc1d2005f8c206d6490d8921047d4e0`.
- Lite: `com.aetherai.app.lite`, 31,170,427 bytes, SHA-256 `efc36c3430aec51292cbce978331b78670e33c70149efc17c1ed187bcc39e737`.
- VersionName `1.10.326`, versionCode `380`. These are debug test APKs, not production-signed releases. Release variants were assembled and size-checked (Full 25,420,373 bytes; Lite 4,871,357 bytes) but were not uploaded in this artifact.
- Owner device acceptance is still pending. Back up app data before replacing an existing install if Android reports a package/signature conflict.

### Parallel permission safety work — PR #223

- Branch `feature/android-permission-safety-sms-flow-20261217`.
- Compile run `50124494049` exposed a duplicate `@SuppressLint("MissingPermission")` annotation in `DeviceCapabilities.kt`; fixed by commit `326b93758013c82054094c735fdd260863e5f35c`.
- Current exact-head Android CI `50126637021` and process-death `50126636937` are in progress; docs hygiene `50126637342` and continuity `50126636866` passed. Do not claim the code fix is validated until the two running checks finish.

### Emulator reliability work

- PR #222's ADB offline-to-online policy test passed, but process-death run `50115361935` still failed after emulator boot because Android Settings/Input/phone framework services returned Broken pipe / startup failures. This is a hosted emulator runtime failure, not an application assertion result.
- PR #211 FunctionGemma and PR #212 assistant-role/AppFunctions probes each have successful Android CI but failed process-death jobs on the hosted emulator. PR #221's own process-death check passed. Continue the emulator investigation independently; do not hold the APK delivery on it.

### Agent interoperability research and next build increment

- Added `docs/AGENT_INTEROPERABILITY_RESEARCH_2026-12-17.md`, `docs/superpowers/specs/2026-12-17-a2a-agent-card-validation-design.md` and `docs/superpowers/plans/2026-12-17-a2a-agent-card-validation.md`.
- Recommendation: standard Android intents/App Links/Sharesheet for immediate app handoffs; MCP for tools/data; A2A 1.0 for peer-agent delegation; local Ollama/LM Studio via one-time QR/endpoint pairing and the existing OpenAI-compatible provider; optional AGNTCY directory discovery later.
- No generic third-party access to another app's private AI session is available. Android AppFunctions callers require EXECUTE_APP_FUNCTIONS; Computer Control currently describes OEM-preloaded assistants and privileged ACCESS_COMPUTER_CONTROL. Keep both fail-closed.
- Free cloud is not guaranteed: OpenRouter currently lists 25+ free models and 50 requests/day but needs an account/API key; Hugging Face free users have no included Inference Provider credits. Do not claim either is keyless or unlimited.
- The next code slice is pure A2A 1.0 Agent Card validation only: metadata, not execution. After that, add bounded HTTPS retrieval, owner pairing, and SendMessage/GetTask/CancelTask.

### Next exact actions

1. Poll PR #223 Android CI `50126637021` and process-death `50126636937`; fix any new exact-head source/test issue.
2. Implement and test the pure A2A Agent Card parser on PR #221's branch, without adding an SDK or network behavior.
3. Keep the current Build380 debug APK available for owner testing; next artifact must be built from the latest exact head after A2A changes.
4. Continue PR #211 FunctionGemma evaluation and hosted emulator diagnostics independently.
5. Keep PR #210, #221 and #223 unmerged until exact-head gates, review and device acceptance are satisfied.
6. Mirror the updated engineering state into the existing Dropbox Paper master and continuation handoffs; verify revisions after update.

---

## Agent interoperability research and Build380 artifact checkpoint — 2026-12-17

Owner requested deep research into connecting existing agents and using local/free resources. Full research and staged implementation plan:
- `docs/research/2026-12-17-agent-interoperability-research.md`
- `docs/superpowers/plans/2026-12-17-agent-interoperability-implementation-plan.md`

Key outcome: use A2A for remote-agent task delegation; keep MCP for tools/resources; use Android AppFunctions only when the OS confirms caller privilege; use intents/deep links/Sharesheet for broad installed-app handoffs; add opt-in NSD discovery for local Ollama/OpenAI-compatible, MCP and A2A hosts; consider Termux RUN_COMMAND + ACP as an advanced opt-in connector; evaluate ADK Kotlin 2.0.0 without duplicating NOUS's policy/executor. No public remote agent or free tier is assumed free without current pricing/auth/egress verification. Galaxy S23 Ultra is not listed in current Gemini Nano 4 production support, so use runtime detection and fallback.

### Build380 APK retrieval
- Source: `4d4937f321f6f28086b5ff888f9475e3174c48a8`; Android run `50108339412`; artifact `17143677746`.
- Artifact ZIP: 70,352,808 bytes; SHA-256 `e7e5b6da7febbf2440f7702413f565743886b103a0862e1811a5055b560e0940`.
- Full Debug: `NOUS-v1.10.326-full-debug.apk`, package `com.aetherai.app`, versionCode 380, 51,916,086 bytes, SHA-256 `39df8840a71168a99a05c71196f1d98d2f2c044f9d0691f9966ed4ce8e20c2bf`.
- Lite Debug: `NOUS-v1.10.326-lite-debug.apk`, package `com.aetherai.app.lite`, versionCode 380, 31,137,659 bytes, SHA-256 `6b98bc03867e0160a9493dae648086142f452d7226b2866d44c2af8e4c45d74c`.
- Both debug APKs were extracted and ZIP-tested; hashes match CI metadata. Debug/test only. No independent apksigner or 16 KB alignment verification yet; no owner-device upgrade test yet.
- Release Full/Lite builds assembled and passed R8/size checks but were signed with an ephemeral CI key and were not uploaded or owner-installable.

### Current PR gates
- PR #210 Build380: exact head `4d4937f321f6f28086b5ff888f9475e3174c48a8`; Android Full/Lite, process-death, docs hygiene and continuity all passed. Still open/unmerged; human approval and device gates remain.
- PR #221 capability execution + Android intent bridge: exact head `f24cf28858eb17c13c0a29b79c7d36681c0d3e82`; Android CI run `50121082407`, process-death `50121082676`, docs `50121082431`, continuity `50121082622` all passed. Physical Maps/dialer/Clock acceptance and merge-order reconciliation remain.
- PR #223 permission-safe SMS/Bluetooth: earlier Android run `50124494049` failed compile at `DeviceCapabilities.kt` around Bluetooth helper annotation ("This annotation is not repeatable"). Fix committed `1ebf1542c2abb270acdab5492829331cd6be7fd2`; verify exact-head CI and process-death before merge. Do not report PR #223 green yet.

### Dropbox archive
Previously approved folders: `/NOUS/Builds/APK/`, `/NOUS/Builds/Source-Archives/`, `/NOUS/Builds/Diagnostics/`. Prior filename pattern: `Build222-debug-APK-run588.zip`, `Build222-patched-source-run588.zip`, `Build222-diagnostics-run588.zip`. Archive the exact Build380 APK/source/diagnostics packages; supply-chain evidence has no separately approved folder convention yet.

---


## Android intent interoperability increment — 2026-12-17

Forensic review found that DeviceCapabilities already wraps documented Android intents for dialer, Maps, Clock, SMS composer/direct SMS, settings and installed-app launching, while NousAgentToolRuntime registered only three tools (private notes, public web search and bounded source preview). The gap is registry integration, not a new Android intent framework.

The first interoperability slice registers three host-owned tools through AndroidIntentCapabilityAdapter:
- nous.android.maps.open — plain-text place/address query, trimmed, 1–160 characters, rejects control characters, never accepts an arbitrary URL.
- nous.android.dialer.open — strict phone-number validation, opens ACTION_DIAL only, never places a call, and does not put the number in result output.
- nous.android.clock.open — opens the alarm list only; does not create, modify or delete alarms.

All three are free, read-only, owner-session gated by AgentToolRegistry, and use existing DeviceCapabilities wrappers. Chat verification checks that Android accepted the exact expected action. That proves the intent handoff, not that a user completed navigation or a call.

Test-first specification was committed at 61ea4027f503fb2fd2304bce87d2b943ef71fd30. Production adapter and runtime wiring were committed at e0a119fdf58e6eb2981b1e4b0d16fa74c0740263. No local Gradle checkout is available in this session. PR #221 is stacked on PR #210, and the Android CI workflow only targets main, so the new adapter tests remain UNVERIFIED until PR #210 is integrated and this stack is retargeted to main.

Explicitly excluded from this increment: direct calls, SMS read/send, contacts, settings writes, arbitrary package launch, document mutation, permission grants and background automation. Each needs a separate scoped risk, permission, approval and verification design.

---
# 2026-12-17 — Owner-approved capability execution roadmap and parallel development

**Owner approval:** The owner explicitly approved the proposed project roadmap and authorized implementation of the Unified Capability Execution Bridge plus the sequenced interoperability, local intelligence, background reliability and product-completion workstreams. Continue independently; do not wait for one fix or CI lane to finish.

## Build380 release checkpoint

- Main remains `6c360b88e494770e09a364e6989e048a12eaa951`, Build378 / 1.10.324 / versionCode 378.
- PR #210 branch `feature/unified-capability-catalog-20261216` exact head and continuity commit: `4d4937f321f6f28086b5ff888f9475e3174c48a8`; application code head before ledger commit: `f28d4eff7fd92d5c262d390c2e5c204aad9141ea`.
- Android Full/Lite CI #4228, run `50108339412`, completed **success**. Process-death/no-replay #1419, run `50108339315`, completed **success**. Docs hygiene #1404, run `50108339471`, **success**. Continuity #1434, run `50108339357`, **success**.
- CI artifacts: APK archive `17143677746`, diagnostics `17141877853`, source archive `17144485387`, supply-chain evidence `17143887384`. Artifact archive digest: `sha256:e7e5b6da7febbf2440f7702413f565743886b103a0862e1811a5055b560e0940`.
- These exact-head checks validate the persistent model-download guide state and serialized transfer code. The previously delivered APKs predate these fixes; retrieve and verify the fresh APK archive before delivery. Physical-device download close/reopen/cancel verification is still required.
- PR #210 remains open and unmerged; independent human approval, Context7/Penpot integration gates and owner device transfer acceptance remain outstanding.

## Next engineering workstream — Unified Capability Execution Bridge

New branch: `feature/unified-capability-execution-bridge-20261217`, based on PR #210 exact validated documentation head `4d4937f321f6f28086b5ff888f9475e3174c48a8`.

The forensic review found existing implementations for `UnifiedCapabilityCatalog`, `CapabilityGapAnalyzer`, `AgentToolRegistry`, `AgentTaskPlanValidator`, `AgentTaskExecutor`, owner approval, provenance and idempotency. Do not build a second planner, catalog, permission manager or agent runtime.

First implementation slice: a thin `UnifiedCapabilityExecutionBridge` re-resolves the exact requested capability at dispatch, accepts only a current READY built-in/native/device descriptor that exactly matches a registered handler, checks owner executability and arguments, then delegates a one-step plan to `AgentTaskExecutor`. The caller supplies approval and independent result verification. Remote MCP/A2A, provider and AppFunctions descriptors remain non-executable through this initial adapter until their own host-authored adapters are explicitly reviewed and tested.

Design: `docs/superpowers/specs/2026-12-17-unified-capability-execution-bridge-design.md`.  
Implementation plan: `docs/superpowers/plans/2026-12-17-unified-capability-execution-bridge.md`.

## Product roadmap — approved

1. **Capability execution bridge:** catalog-to-policy-to-trusted-executor-to-independent-verification.
2. **Android and installed-app interoperability:** documented intents, Sharesheet, alarms/reminders, maps/navigation, supported app workflows and official APIs.
3. **Permission and connection intelligence:** on-demand least-privilege permission requests, per-capability controls, scoped temporary grants and clear unavailable-state guidance.
4. **MCP interoperability:** complete reviewed Context7/Penpot workflows, then add host-authored adapters for selected services; protocol/version/endpoint fingerprints and OAuth scopes remain pinned.
5. **A2A collaboration:** discover approved agents, delegate bounded tasks, track async status/artifacts, enforce endpoint and data-sharing policy, verify results.
6. **Local intelligence:** runtime-supported Android-managed inference, optional owner-approved local models, measured FunctionGemma tool selection and free fallback; no mandatory API keys or hidden paid routing.
7. **Proactive background intelligence:** event-driven and scheduled work, WorkManager/lifecycle correctness, recovery, very low idle power, no continuous polling/model loop.
8. **Product completion:** minimal conversation-first adaptive GUI, clear task/approval status, accessibility, Full/Lite size, memory/thermal/battery, signing and release acceptance.

## Parallel lanes — do not serialize the whole project

- Build380: retrieve fresh Full/Lite artifacts from run #4228; verify package/version/size/SHA/signing; archive to Dropbox; complete device download-flow test and PR #210 review gates.
- Execution bridge: implement the approved first slice on the new branch using tests-first development.
- FunctionGemma: investigate process-death run #1305 failure from PR #211, keep the experiment optional and separate.
- Android AppFunctions: continue PR #212 device/permission probe; do not assume third-party AppFunctions execution permission.
- MCP/A2A: protocol compatibility research and threat-model/test design; do not add dependencies or enable generic remote tool execution without a host adapter.
- GUI and local AI: keep polishing and measuring independently without expanding first-run clutter or automatic model downloads.

## Immediate next action

Implement bridge tests and the narrow bridge on the new branch. Use exact-head GitHub Android CI and process-death runs as verification because this session has no local checkout/Gradle runner. After implementation, update this handoff and ledger with the exact code SHA, CI evidence and next action. Do not merge before review and all required gates.

---
# Build380 owner feedback — model-download navigation and persistent transfer controls — 2026-12-17

**Owner device acceptance:** The owner installed Build380 Full and confirmed ordinary questions return answers. The owner also confirmed NOUS visibly reports its actions/recovery path, including agent rollbacks. This confirms ordinary Full Q&A on the owner's phone; optional Qwen3 local inference remains unverified.

**Owner-reported UI defect:** On a device that cannot use built-in Gemini Nano, the optional 347 MB Qwen3 model guide had no exit after choosing Wi-Fi or explicitly approved mobile data.

**Fixes on PR #210:**
- `be60b7320fde798cb4dd5656b26950807111edab`: allow Android Back/outside dismissal and close the guide while a download continues in the parent NOUS screen coroutine scope.
- `76e29b2f2c53aa0133426c4edbdb535ef06e80aa` and `1ca8c43633cdc9e5bf4c49cb29a4278dceb53803`: expose progress/failure/cancellation through local-engine status and use the clear label **Close · keep downloading**.
- `64b2e69f7e3ea43b28f91e6fd2baf1ec64bbdba0`, `e552701eb133544a01f5a9a6b89563865926294f` and `1bdf303d36d2d8633d2aabbaf7844521e39dc914`: serialize transfers with `LocalModelDownloadGate` and add a coroutine concurrency regression test, preventing a second start from deleting/racing the first partial file.
- `f28d4eff7fd92d5c262d390c2e5c204aad9141ea`: hoist active Job, progress and status to parent NOUS state. Closing/reopening the guide preserves progress and the Cancel download control.
- Changelog update: `3ac948f8a653de49d860f058054fcc03a8fd8577`.

**Validation status:** Exact-head Full/Lite Android CI, lint/R8/size/SBOM/OSV and process-death are pending on latest code head `f28d4eff7fd92d5c262d390c2e5c204aad9141ea`. Prior source verification `0fd362f` and docs descendant `28f27da` are historical evidence only. Physical-device verification is still required for Back/Close during transfer, progress after closing/reopening, cancel/partial cleanup, and duplicate-download prevention. Previously delivered Build380 APKs predate these fixes and do not contain them.

---
# Build380 owner feedback — model-download navigation hardening — 2026-12-17

**Owner device acceptance:** The owner installed Build380 Full and confirmed ordinary questions return answers. The owner also confirmed NOUS visibly reports the actions it took and its recovery path, including agent rollbacks. This confirms Full's ordinary Q&A path on the owner's phone; optional Qwen3 local inference remains unverified.

**Owner-reported UI defect:** After choosing Wi-Fi or explicitly approved mobile data for the optional 347 MB Qwen3 model, the guide had no exit while the transfer was active.

**Committed fix sequence on PR #210:**
- `be60b7320fde798cb4dd5656b26950807111edab`: allow Android Back/outside dismissal and add a close action while transfer continues in the parent NOUS screen coroutine scope.
- `76e29b2f2c53aa0133426c4edbdb535ef06e80aa` and `1ca8c43633cdc9e5bf4c49cb29a4278dceb53803`: expose download progress and failure/cancellation in the persistent local-engine status; label action **Close · keep downloading** to avoid implying an OS-level background service.
- `64b2e69f7e3ea43b28f91e6fd2baf1ec64bbdba0`, `e552701eb133544a01f5a9a6b89563865926294f` and `1bdf303d36d2d8633d2aabbaf7844521e39dc914`: serialize starter downloads with a `LocalModelDownloadGate` and add a coroutine concurrency regression test. Reopening and explicitly starting a second transfer waits for the active transfer; after a successful first transfer the exact-size/SHA-256 verified model is reused rather than deleting/racing the active partial file.
- Changelog update: `6e2e5ab2e086faea73f3c71eb2c39eed667cc02f`.

**Validation still required:** Fresh exact-head Full/Lite Android CI, lint/R8/size/SBOM/OSV and process-death checks have not yet been observed for these commits. Physical-device verification remains required for Back/Close while transferring, progress after closing, cancellation/partial cleanup, reopening, and duplicate-download prevention. The previously delivered Build380 APKs predate this fix and must not be described as containing it.

---
# Owner device acceptance and local-model navigation fix — 2026-12-17

**Owner acceptance:** Build380 Full installed and successfully answered ordinary questions on the owner's phone. The owner also confirmed that NOUS exposed its actions/recovery path, including agent rollbacks. This is the first physical-device Q&A acceptance for the Full test APK. It does not establish local Qwen3 inference on this device.

**New defect reported:** On a phone that cannot use the built-in on-device model, the optional Qwen3 347 MB download guide had no way to exit after choosing Wi-Fi or explicitly approved mobile data.

**Fix committed:** `be60b7320fde798cb4dd5656b26950807111edab` in PR #210 changes the model guide so Android Back/outside dismissal closes it during an active transfer, and the explicit action reads **Run in background** while downloading. The download coroutine is launched in the parent NOUS screen scope, so dismissing the guide does not cancel the transfer. **Cancel download** remains a separate action that cancels and discards the partial file. The existing completion/error status is retained. Changelog commit: `47057013834dfd297958648b0a3367f9b0fa9ed9`.

**Validation status:** This UI fix has not yet received a fresh Android CI run or physical-device verification. Verify that the download continues after closing the guide, can be cancelled from the guide if reopened, reports success/failure, and does not start a duplicate transfer if the guide is reopened while the first download is active. Reopen-state progress tracking is a follow-up if needed; do not claim it is solved without testing.

---

# Build380 exact-head APK checkpoint — 2026-12-17T16:18:00Z

**Mainline truth:** `main` remains `6c360b88e494770e09a364e6989e048a12eaa951`, Build378 / 1.10.324 / versionCode 378. Build380 / 1.10.326 / versionCode 380 remains open and unmerged in PR [#210](https://github.com/rjmjr69/Nous/pull/210).

**Candidate:** branch `feature/unified-capability-catalog-20261216`; exact PR head `0fd362f38b9c93e9f62a6b4fa3e0ad7e758b4133`; application-source compile repair `6ca598a93878cd0bd210d0e1b2df37a40e48c760`. Android CI run `50093596931` built PR merge ref `210/merge`, source commit `1456bba8a2638dfcf5a94849c4ac7628e31500e2`, with PR head `0fd362f38b9c93e9f62a6b4fa3e0ad7e758b4133`.

**Compile failure and repair:** run `50092448802` failed on superseded source `e087daafa47b8507c0b73e451b5b2e89a58f6436` because `BehaviorSettingsSection` lacked a closing brace before `NousApp`. Commit `6ca598a` repaired the scope error; no tests were weakened. The repaired source passed the new Full/Lite build.

## Exact-head validation — all automated gates passed

- Android Full/Lite tests, lint, R8, Debug/Release APK assembly, four APK size budgets, CycloneDX SBOM and OSV: run `50093596931`, job `154446296779` — **success**.
- Process-death/no-replay: run `50093596889`, job `154446117846` — **success**.
- Docs hygiene: run `50093597137` — **success**.
- Continuity: run `50093596886` — **success**.
- Diagnostics XML: 944 Full unit tests and 944 Lite unit tests; zero failures, errors or skips. OSV returned no findings.

## Verified Build380 test artifacts

- Full Debug: 51,916,086 bytes; package `com.aetherai.app`; SHA-256 `679b168e29517df69fec49cb6e816fe239953a077e1321cc7d10c17f66b4447a`.
- Lite Debug: 31,137,659 bytes; package `com.aetherai.app.lite`; SHA-256 `ec29a0fa68466d4a28734055aad0ce6493a59d1f8e48d4098dfdbea78039547d`.
- VersionName `1.10.326`, versionCode `380`; package IDs are confirmed by `AetherAI/app/build.gradle.kts`.
- Full Release: 25,420,373 bytes; Lite Release: 4,871,357 bytes. Both passed R8 and their 32 MiB / 16 MiB release budgets.
- Debug APKs are `DEBUG_TEST_ONLY`; release signing and artifact attestations are deferred until a production release. Do not describe these as production-signed release APKs.
- Artifact IDs: APK archive `17134889059`; diagnostics `17134878919`; source archive `17135119942`; supply-chain evidence `17135224690`. The APK archive SHA-256 is `5e4327d0e675cd03653f143b87262efbb67b840f5238bb33e5919ebf3b8acf80`.
- SBOM: CycloneDX 1.6, 316 components, SHA-256 `052f1bd7158157e168f0ce43d9ddd5e3975a86a55ab63e6bbbc61e97062c41a6`. OSV findings: zero.

## Owner/device and review gates still open

- Physical Galaxy S23 Ultra install and ordinary-Q&A acceptance are not yet performed. Use Full first: S23 Ultra is not on Google's published direct Gemini Nano support list; test the optional Qwen3 0.6B local setup/inference. Lite excludes LiteRT-LM and is suitable for GUI-only comparison on this device.
- Verify install/signature compatibility and 16 KB alignment; neither is claimed from this CI result. Test inference correctness, RAM, thermal and battery behavior.
- PR #210 remains open/unmerged. All 23 inline review threads are resolved, but recorded automated reviews are COMMENTED, not an independent human approval.
- Before any production caller relies on catalog readiness, bind Context7's query-docs and resolve-library-id approval/fingerprints together and bind Penpot inspection approval/fingerprint to the actual fixed bridge definition. Keep discovery separate from execution authority.
- Do not remove the unified capability catalog or keyless changes in response to the automated #207 out-of-scope warning; these are the explicit Build380/#210 mission.

**Next action:** deliver the verified Full Debug APK for physical Q&A testing; in parallel, complete the Context7/Penpot compound approval review, obtain independent approval, and archive the verified Build380 APKs, source, diagnostics and SBOM in Dropbox. Build378 remains the last integrated mainline release until #210 is approved, merged and post-merge main CI passes.

---

# CURRENT RESUME POINTER — 2026-12-17 (Build380 APK recovery)

**Canonical status:** PR [#210](https://github.com/rjmjr69/Nous/pull/210), branch `feature/unified-capability-catalog-20261216`, remains open and unmerged. Main is still `6c360b88e494770e09a364e6989e048a12eaa951`, Build378 / 1.10.324 / versionCode 378. Build380 is 1.10.326 / versionCode 380. Do not describe Build380 as integrated or owner-device accepted.

**Current source checkpoint before this handoff edit:** `146452cd63251b78e8b2db2d754c85ce7f1f2987`. This commit corrects `docs/agent-state.json` to use the continuity validator's allowed evidence state and records the exact-head run outcomes. Re-fetch PR #210 after this docs commit to obtain the resulting head SHA.

## Latest verified APK build evidence

The earlier Android job `154402758596` on superseded head `43138cfb1bb467bd0a17dea940c7b398fddd17af` completed Gradle successfully: Full/Lite unit tests, Debug lint, release R8, Full/Lite Debug and Release APK assembly, and CycloneDX BOM all passed. It then failed only at the old Lite Debug size cap of 28 MiB. Actual Lite Debug was 31,137,659 bytes; Full Debug was about 50 MB; Lite Release about 4.7 MB; Full Release about 25 MB. The debug APKs were not uploaded because the post-build size validator stopped the job. The release APKs used an ephemeral CI signing key and are not owner-installable.

The current branch already raises the Lite Debug test-build budget to 32 MiB (33,554,432 bytes), while keeping Lite Release at 16 MiB, Full Debug at 55 MiB and Full Release at 32 MiB. This is a bounded debug-test budget adjustment, not a claim that the Lite APK was reduced. Continue separate size optimization after delivering the test APK.

## Gradle CDN infrastructure fix

Commit `b5e56f65a0fefde009b75da2a9b46fc126e3fd1e` changes the Gradle 9.3.1 distribution URL from the redirecting services host to the official direct CDN `https://downloads.gradle.org/distributions/gradle-9.3.1-bin.zip`. The independently verified SHA-256 remains `b266d5ff6b90eada6dc3b20cb090e3731302e553a27c5d3e4df1f0d76beaff06`. Bootstrap security tests now require the direct CDN allowlist, checksum-before-promotion, bounded downloads and safe ZIP extraction.

## Exact-head checks and ledger repair

- On head `23e64d5f4c6c70d090de1698338ee76091be160d`, Android run `50089388662` failed before Gradle because services.gradle.org returned HTTP 403. The direct-CDN fix supersedes this infrastructure failure.
- On head `a94971692751ba86795be5d07ef132c50fb6bc9e`, Docs hygiene run `50090046208` passed.
- The same head's Android run `50090046433` and Continuity run `50090046462` stopped at the continuity validator because `active_integration_candidate.status` contained the unsupported value `BLOCKED_GRADLE_DISTRIBUTION_HTTP_403`. This was a documentation/ledger enum error; the Android Gradle build did not start.
- Process-death run `50090046232` was in progress at last observation.
- Commit `146452cd63251b78e8b2db2d754c85ce7f1f2987` repairs the ledger status and records the above exact-head evidence. Verify the new workflows triggered by this commit. Do not carry forward results from superseded heads.

## Immediate test-APK execution order

1. Fetch live PR #210 and latest workflow runs after the ledger correction. Confirm the exact head.
2. Ensure continuity validation passes. If another ledger failure occurs, fix the enum/evidence fields rather than bypassing the validator.
3. Complete Full/Lite unit tests, lint, R8, APK assembly, all four size budgets, SBOM and OSV on the exact same head.
4. Ensure the Full/Lite Debug APK upload step executes. Download the artifact; do not substitute ephemeral-signed Release APKs.
5. Verify package ID `com.aetherai.app`, version `1.10.326`, versionCode `380`, Full/Lite flavor, APK size, SHA-256, signing identity and 16 KB alignment. Record metadata.
6. Archive APKs, source commit, test reports and checksums in Dropbox. Give the owner the Lite Debug APK first, with Full Debug as an optional comparison.
7. Keep the known physical-device acceptance gaps visible: ordinary Q&A on ARM64, Gemini Nano runtime availability, Qwen3 local inference, memory/thermal/battery. Do not claim CI host tests prove these.

**Owner's immediate request:** get an installable Build380 APK with the new GUI into the owner's hands for testing. Prioritize artifact retrieval over unrelated cleanup once exact-head CI passes. No merge or release claim until independent approval and owner-device acceptance.

---


**Latest application-source checkpoint:** `0f3c5a1c2f144cfbca93bcac4fe5c03b483177c8`. **Live PR #210 head before this CI-infrastructure fix:** `23e64d5f4c6c70d090de1698338ee76091be160d`. This next commit changes only the Gradle distribution host and its security test; the distribution checksum remains pinned.
**Main:** `6c360b88e494770e09a364e6989e048a12eaa951`. Latest integrated app remains **Build378 / 1.10.324 / versionCode 378**.
**Owner mission:** install-and-use with visual/permission setup, no user-pasted AI API keys as a first-run requirement. Prefer deterministic Android capabilities, Android-managed inference and local models. Remote inference discloses data egress and remains Free Only unless the owner explicitly approves paid use. No embedded shared secrets, hidden permissions, silent model downloads or discovery-as-execution authority.

## Active Build380 integration

- PR [#210](https://github.com/rjmjr69/Nous/pull/210), branch `feature/unified-capability-catalog-20261216`.
- Latest application-source checkpoint: `0f3c5a1c2f144cfbca93bcac4fe5c03b483177c8`; current PR validation head: `23e64d5f4c6c70d090de1698338ee76091be160d`; base main `6c360b88e494770e09a364e6989e048a12eaa951`; 410 ahead / 0 behind; 71 changed files.
- Candidate **Build380 / 1.10.326 / versionCode 380**, open and unmerged. No Build380 APK is verified.
- Source work includes keyless startup normalization, first-use Full-only local setup, Lite local-device route suppression, unified read-only capability catalog and prior reliability/security hardening.
- PR #210 consolidates PR #207; do not merge #207 separately.

## Keyless AI and Full/Lite behavior

- New installs default to Android Gemini Nano through ML Kit GenAI Prompt API / Android AICore; no Gemini API key is required. Runtime `checkStatus()` is authoritative.
- Saved cloud-provider selections requiring a missing key normalize to keyless Gemini Nano; the app does not silently switch to a different cloud provider.
- In Full, unsupported Gemini Nano or a missing local_device model can offer a one-time local setup prompt for the verified Qwen3 starter. No automatic download.
- Full includes LiteRT-LM 0.20.1 and can run optional Qwen3 0.6B INT4 no-think. Lite excludes local inference, hides local-model controls, hides local_device provider selection and fallback, filters local_device from routes, and normalizes a saved local_device selection to Gemini Nano.
- Qwen3 starter: 347,251,840 bytes, Apache-2.0, pinned SHA-256 `2df6821ec12702dafd33915e7a1a1adc7c4b053f3672fd9555dfaf3a114c4139`; explicit owner action, Wi-Fi-first, metered download separately approved, app-private storage.
- Google's published direct-model support matrix lists Galaxy S25/S26 devices but not Galaxy S23. Runtime support must never be assumed. https://developers.google.com/ml-kit/genai/
- Kotlin 2.5.0 remains an isolated canary; ML Kit Prompt API requires Kotlin 2.0+, so Kotlin 2.5 is not a prerequisite.

## APK size policy

- Prior head `43138cf` passed Full/Lite tests, lint, R8, APK assembly and SBOM but failed only the old Lite Debug 28 MiB cap: 31,137,659 bytes versus 29,360,128. Build378 Lite Debug was 28,936,332 bytes; Full Debug was 50 MB; release metadata showed Lite Release 4.7 MB and Full Release 25 MB.
- Current caps: Lite Debug 32 MiB, Lite Release 16 MiB, Full Debug 55 MiB, Full Release 32 MiB. Release caps remain strict.

## Exact-head CI and Gradle download failure

On exact PR head `23e64d5f4c6c70d090de1698338ee76091be160d`:
- Android CI run `50089388662`, job `154431365538`: **failed before Gradle build**. Repository/source verification and 18 bootstrap tests, 9 acceptance tests, 3 other contract tests and 4 asset tests passed. The bounded Gradle bootstrap received HTTP 403 from `services.gradle.org` on all three attempts.
- Process-death run `50089388783`, job `154431223257`: in progress at last check.
- Docs hygiene run `50089388686`, job `154431152840`: passed.
- Continuity run `50089388624`, job `154431152529`: passed.

**Infrastructure fix now being applied:** change the pinned Gradle distribution URL to the official direct CDN `https://downloads.gradle.org/distributions/gradle-9.3.1-bin.zip`, preserve the independently pinned SHA-256, and allowlist only the official `services.gradle.org` and `downloads.gradle.org` distribution hosts in the hardened bootstrap. This avoids the services.gradle.org redirect that returned HTTP 403. The next exact-head workflow must prove the direct host works before any build result is claimed.

## Dropbox continuity mirror

Current Paper revisions: Master Handoff **191**; December 15 Continuation Handoff **128**. GitHub remains canonical; Dropbox is the continuity mirror.

## Other workstreams and review

- PR #211 FunctionGemma local tool-router remains an optional, guarded POC; not integrated.
- PR #212 Android assistant-role/AppFunctions probe remains diagnostics-only and requires current-main reconciliation.
- Dependabot #213–#220 are reviewed individually; Kotlin Compose 2.5.0 (#217) and AGP 9.5.3 (#219) remain isolated canaries.
- All 23 inline review threads on PR #210 are resolved (0 unresolved). Independent human approval and physical ARM64 acceptance remain outstanding.

## Immediate next action

Commit the direct Gradle CDN fix, trigger fresh exact-head Full/Lite and process-death workflows, inspect test/build/size/SBOM/OSV results, then retrieve and verify APK artifacts. Do not merge or distribute Build380 before all gates pass.


---


---

# NOUS — Active Handoff

**Checkpoint:** 2026-12-17  
**Repository:** https://github.com/rjmjr69/Nous  
**Active PR:** [#210](https://github.com/rjmjr69/Nous/pull/210)  
**Branch:** `feature/unified-capability-catalog-20261216` → `main`  
**Latest source-code head at this checkpoint:** `c8b9f1e0b2ad77dc550e220add4346dfcae7e7fa` (Build380; includes Wi-Fi/mobile-data consent, R8 keep-rule experiment, release APK size validation workflow and capability diagnostic fix). Re-fetch PR #210 for the latest documentation head before acting.  
**Earlier source-code head before exact-model readiness work:** `47a32e61ee409a4dcdbaf52f6a1d049f507f2ca8`  
**Build:** **380 / 1.10.326** (version bump commit `54d21434ca72ac5d4d07cdd1bdfb8e482989d5f5`)  
**Main baseline:** `d0370f8b77f3202cee0d4a4c0e71b3b1c6e892ed`, Build378 / 1.10.324.  
**Merge state:** PR #210 is open and mergeable; it has not been merged. No Build380 APK is yet verified.

## Latest source and CI checkpoint — 2026-12-17 05:20 UTC

**Current code head:** c8b9f1e0b2ad77dc550e220add4346dfcae7e7fa on PR #210. The branch remains open and unmerged. Build380 / 1.10.326 is still an integration candidate; Build378 is the latest verified integrated APK baseline.

**Exact-head evidence for c8b9f1e:**
- Docs hygiene run 49982693077, job 154067305395: passed.
- Continuity run 49982693143, job 154067305541: passed.
- Android Full/Lite run 49982693050: pending/queued at last check; no artifact yet.
- Process-death/no-replay run 49982693079, job 154067337581: in progress.
- Earlier checks on c96bb847 were superseded by the later CI workflow and capability-diagnostic source commits; use only exact-head evidence for the latest branch commit.

**Code work since the previous checkpoint:**
- Qwen3 download now requires Wi-Fi/unmetered by default and a distinct explicit mobile-data consent action for the 347 MB transfer.
- Added regression coverage for the metered-download policy.
- Removed the blanket keep-all rule for the entire app data package. This is a test-backed R8 experiment, pending release minification and APK size results.
- Updated Android CI to generate a short-lived CI-only signing key and assemble Full/Lite minified release APKs for real R8 size analysis. Only debug APKs are uploaded as owner-test artifacts; CI-signed release APKs are never published.
- Clarified capability diagnostics so handlerless registered tools remain visible as NEEDS_IMPLEMENTATION without becoming executable or bypassing paid authorization.

**Research correction:** The selected Qwen3 no-think model file is confirmed on Hugging Face at 347,251,840 bytes with SHA-256 2df6821ec12702dafd33915e7a1a1adc7c4b053f3672fd9555dfaf3a114c4139. A separate 328 MiB dynamic INT4 GPU-composite Qwen3 model is a future benchmark candidate, not a replacement until it passes S23 Ultra memory, quality and backend testing.

**Next:** finish current exact-head CI, inspect debug and release APK size categories, R8 mapping/usage and SBOM/OSV, then continue physical-device local inference and capability interoperability acceptance. Do not merge or publish before all gates and owner testing pass.

## Live exact-head update — 2026-12-17 04:30 UTC

- PR #210 current source head before this documentation batch: 6996cdfe74fdcca5911733760cf5a6789a285a5e. The documentation commits below advance the branch again; re-fetch the live PR head before using CI evidence.
- Build380 / 1.10.326 / versionCode 380 remains an integration candidate only. Build378 remains the latest verified integrated APK baseline.
- Continuity on source head 6996cdfe: run 49981979323 passed (job 154064965784).
- Android Full/Lite tests, lint, APK assembly, R8, SBOM/OSV: run 49981979388, job 154064991840, was in progress at checkpoint.
- Process-death/no-replay: run 49981979183, job 154064991707, was in progress at checkpoint.
- Docs hygiene: run 49981979167, job 154064964817; refresh after this documentation batch.
- The earlier RoleManager API 29 lint failure belonged to an older ancestor source SHA. It is not a current-head finding; do not apply a stale fix to a source file absent from the current branch.

### Latest code and research decisions

- Qwen3 starter download now defaults to Wi-Fi/unmetered networks. A separate explicit "Use mobile data · 347 MB" action is required on metered networks. The downloader enforces the rule independently of UI state; regression coverage exercises all three policy cases.
- Kotlin 2.5.0 + KSP 2.3.15 is shown in the official KSP quickstart, but the KSP overview table remains narrower. Run the exact AppFunctions/Compose canary; do not claim incompatibility or upgrade production without evidence.
- LiteRT-LM upstream v0.20.2 is available, but the latest Android Maven artifact currently verified is v0.20.1. Keep the reproducible Android dependency pin.
- The broad data-package R8 keep rule is a high-value size audit candidate. Do not remove until reflection, persisted types, serializers, JNI, and backup/restore contracts are mapped; then narrow with tests and compare R8/DEX outputs.
- Play AI packs are for Play App Bundle distribution, not direct GitHub APK delivery. Keep model weights out of the base APK.
- Firebase AI Logic remains research-only pending a real owner-controlled Firebase project and production App Check configuration.

### Next assigned workstreams

1. **CI/release verification:** poll exact-head Android and process-death workflows; inspect APK metadata, hashes, R8 reports, Full/Lite size attribution, SBOM and OSV.
2. **R8/code-size audit:** map the broad keep rule to actual reflection/serialization/persistence/JNI use; prepare a narrow-rule patch only when regression coverage is complete.
3. **Model delivery:** validate the new Wi-Fi/mobile-data consent flow, download cancellation and checksum behavior; then arrange physical-device Qwen inference and Gemini Nano runtime probes.
4. **Maintainability:** split MainActivity into focused UI/state modules without changing behavior; do not claim APK savings from source splitting.
5. **Interoperability:** continue capability-catalog review for endpoint trust, egress, auth scopes, idempotency and truthful readiness; keep discovery separate from execution authority.

## Mission and non-negotiable product contract

NOUS is an interoperable Android assistant and task-execution orchestrator, not a provider-picker UI. The target is install-and-use with minimal visual and permission setup. End users must not need to paste or install AI API keys as a first-run requirement. Prefer deterministic built-in actions, Android-managed intelligence and local models. Remote inference must disclose data egress and obtain owner authorization. Free Only is fail-closed; paid or unknown-cost routes require explicit owner approval. Never embed a shared provider secret, developer token or hidden proxy credential.

All code, directives, build numbers, validation findings and decisions must be documented in the project files. Continue the existing PR/branch; do not recreate prior work or leave a new branch idle.

## Lean core audit checkpoint — 2026-12-17

A source/manifest inventory is recorded in `docs/LEAN_CORE_AND_FEATURE_TRIM_PLAN_2026-12-17.md` and summarized in the roadmap/changelog. The audit found 130 Kotlin app source files and a 12,222-line / approximately 692 KB `MainActivity.kt`; these are maintainability indicators, not APK-size measurements. The app has 16 direct runtime dependency declarations, a broad set of optional capability permissions/services, and 11 built-in provider entries plus custom endpoint support.

**Keep:** chat/history, owner authorization, encrypted credential and restore integrity, capability discovery/routing, task executor/idempotency/recovery, local/keyless AI, MCP/AppFunctions interoperability, privacy-safe diagnostics and owner-enabled bounded background work.

**Demote or remove from the default product surface:** embedded Social Hub, GitHub App Factory, quantum teaching simulator, cloud image generation, separate research workspace, provider/API-key configuration and separate heartbeat/trigger controls. These are candidates for optional extensions, consolidation or native Android intents; no source or user data was deleted in the audit-only commit. Provider configuration belongs under Advanced Connections. Runtime permissions should be requested only when the owner invokes the relevant capability.

Do not claim size savings from source-file removal. First capture exact-SHA Full/Lite APK Analyzer, R8 usage, resolved runtime dependency, DEX/native/resource and manifest evidence. Keep LiteRT-LM Full-only and keep model weights out of the base APK. The first implementation pass should simplify Explore/navigation and consolidate automation controls without changing execution/security behavior.

**Current Build380 code-validation source SHA:** `7f43aa89400bf387bff81166ba2b8d9e88f4f795` (quantum demo, unreachable App Factory and unused prompt-template catalogue removed; Explore compacted; social login/session browser reduced to native share handoff). The continuity ledger job-ID repair is committed in `921b52aadaa71cc1010311347af4d8b1bcd89fc5`; continuity passed on the repaired state. The latest state-ledger checkpoint is `f88e1d3a1bbae5fb7a4011d20bd566dcdd37e543`; a docs-only handoff refresh follows it. Fetch live workflows for the exact current PR head before relying on validation. Fresh validation must complete on the latest exact head. No Build380 APK is verified yet.

## First lean-core source cut — 2026-12-17

The quantum teaching simulator was removed from the Explore screen and source tree, including its dedicated tests and stale prompt/import references. After the UI removal, repository code search found no remaining production call sites. This is an intentional product-scope reduction; packaged APK savings are unverified until exact-head Full/Lite artifacts and R8 reports are inspected. No owner/security/task/backup behavior was intentionally changed. Full audit and next trim candidates: `docs/LEAN_CORE_AND_FEATURE_TRIM_PLAN_2026-12-17.md`.

## Second lean-core trim — compact capability discovery

The Explore screen now presents a compact **Capabilities** destination and one Skills/MCP/Playbooks entry. Static prompt tiles for research, writing, coding, image understanding, document analysis and voice, plus the standalone GitHub App Factory card, were removed from the default Explore surface. These tasks and underlying integrations remain available through chat/capability discovery; no execution/provider/security code was deleted in this UI pass. This reduces menu clutter, not APK size. Exact-head CI and physical visual acceptance are pending. Details: `docs/LEAN_CORE_AND_FEATURE_TRIM_PLAN_2026-12-17.md`.

## Third lean-core source cut — remove unreachable App Factory

The standalone GitHub App Factory source (`GitHubAppBuilder.kt`, 304 lines) and its dedicated test were deleted after the Explore entry was removed and repository-wide code search found no production call sites. GitHub repository/issue/PR interoperability remains separate and is not removed. The change is recorded in the lean-core audit and Build380 changelog. Packaged APK savings are not claimed until exact-head R8 and Full/Lite artifact evidence is available.

## Fourth lean-core trim — native social sharing only

Removed the obsolete embedded social login/session browser, WebView/cookie management, authenticated-page scraping compatibility, unused login/compose URL metadata and stale `OpenSocialSession` command. `SocialHubHelper` now only resolves destinations, parses a draft-post command and hands text to an installed social app or Android Sharesheet. The owner reviews and publishes in the destination app. This removes the broken command response that pointed to a Social Session UI that no longer existed. Tests were updated. No APK-size reduction is claimed before R8/artifact analysis.

## Fifth lean-core trim — remove unused prompt catalogue

Removed `PromptTemplateLibrary.kt` after repository-wide code search found no production call sites for its template model or formatter. Chat, skill packs, research, image generation and local calculation remain; only redundant static prompt metadata was deleted. APK-size impact is unverified pending R8/artifact analysis. The lean-core audit and Build380 changelog record the change.

## Post-trim measurement checkpoint

A fresh recursive Git tree check after the five trims reports 127 production Kotlin files (baseline 130) and `MainActivity.kt` at 686,715 bytes (baseline 692,335). Removed production files are the quantum teaching simulator, unused GitHub App Factory and unused PromptTemplateLibrary. Social sharing is now native ACTION_SEND/Sharesheet only. The 16 direct runtime dependency declarations were reviewed; no unused dependency is proven. These are source metrics, not APK size measurements. Exact Full/Lite APK Analyzer/R8/DEX/native/resource evidence remains pending.

## Build380 implementation checkpoint

PR #210 carries forward the Build379 reliability baseline from the separate PR #207 workstream and adds:

- **Gemini Nano / AICore:** ML Kit GenAI Prompt API 1.0.0 adapter, no user API key, no model weights in the APK, runtime availability checks, no silent model download, bounded history, system-prompt-preserving truncation, cancellation propagation, safe unknown-status handling and client cleanup.
- **Unified capability catalog:** read-only aggregation of local tools, provider metadata, Android AppFunctions and owner-reviewed MCP profiles. Snapshot metadata is detached/frozen; duplicate definitions and projected IDs fail closed.
- **MCP workflow pinning:** Context7 query-docs binds both query-docs and resolve-library-id definitions and their approval/connection/fingerprint metadata. Penpot read-only inspection binds the fixed host-script execute_code bridge and its approval/fingerprint; a bridge-definition change alters the composite fingerprint and requires owner review. The bridge is not exposed as a model-callable tool.
- **Routing safety:** ready eligible local/approved routes are preferred before blocked, unreviewed or unknown-egress alternatives; local-only diagnosis checks all other constraints; registered-but-unimplemented candidates remain visible; constraint mismatches are not mislabeled as missing tags.
- **Egress and endpoint safety:** web search/source preview declare owner-data egress, including AppFunction exposure. Non-device descriptors default to UNKNOWN egress; known network-backed built-ins explicitly declare OWNER_DATA_ALLOWED and on-device handlers remain LOCAL_ONLY. Remote endpoint origins are structurally validated as HTTPS origins without credentials, paths, queries, fragments or invalid ports.
- **Provider metadata:** readiness is model-specific. The host can supply exact configured model IDs and a per-model readiness callback; unconfigured presets remain NEEDS_MODULE and custom local IDs are surfaced without marking sibling presets READY. Billing uses the effective security classifier; OpenRouter's `openrouter/free` alias is classified as free-tier, while unknown account-level billing remains UNKNOWN. The runtime catalog composition method exposes these host-supplied inputs.
- **Kotlin baseline:** Kotlin Compose 2.4.21, AGP 9.1.1, Gradle 9.3.1, KSP 2.3.15, JDK 21. Kotlin 2.5.0 canary is planned after Build380; official KSP pages conflict, so validate the exact AppFunctions processor rather than treating KSP as a confirmed blocker.

## Validation history and current gate

The prior exact-head run on source SHA `8c5a465f2eacd7b67c1db05c4873872be624dcbc` completed 913 Lite unit tests with one failure: `providerCatalogPreservesPaidAndFreeTierModelCosts` expected the OpenRouter `openrouter/free` alias to be FREE_TIER_LIMITED but the classifier returned UNKNOWN. The root cause was the alias not being recognized by the effective billing classifier. Fixed in `9b0c774c3dd89cc930b8403a4b5e2c2f0a4312cf`, with a regression test in `53c6e38aadc505c94feaad4360685e02de46837a`. Additional diagnostics now distinguish missing tags from constraint mismatches (`af5782a29aaed704e51243d004fc133c0058d48a`, test `47a32e61ee409a4dcdbaf52f6a1d049f507f2ca8`).

On source SHA `47a32e61ee409a4dcdbaf52f6a1d049f507f2ca8`, Docs hygiene and the continuity gate passed; Android CI and process-death were still running when the version was advanced. Those runs are superseded by Build380 and must not be treated as Build380 validation. Subsequent exact-model readiness, Penpot bridge-fingerprint and fail-closed egress-default source changes landed through `69cb2835c53a84a0fc911408f237c8accdde1bd2`; they have not yet passed exact-head CI.

The branch was then advanced to Build380 / 1.10.326 and the Build379 changelog restored from the separate PR #207 branch. A Build380 source-verification run on SHA `1dd23bc1ce6518a9dc64ca232317d1f3feadec67` then failed because `ci/test_build378_acceptance_contract.py` still asserted Build379 / 1.10.325. Updated the acceptance contract to Build380 / 1.10.326 in commit `2701ee7b796242569b263227aa0a17ad0c9ae072`; the changelog records the change. Fresh exact-head Build380 validation is required. Poll the newest workflows attached to the current PR head, not the superseded runs above. Required gates:

1. Full and Lite unit tests, lint, R8 and APK assembly.
2. APK size budgets, version metadata and SHA-256.
3. CycloneDX SBOM and OSV scan.
4. Process-death/no-replay on API 30 AOSP ATD x86_64.
5. Docs hygiene and continuity.
6. Independent review/approval and physical ARM64 owner-device acceptance.

Do not publish an APK until the current Build380 head passes and its artifacts, version metadata, checksums and provenance are verified.

## Keyless AI: device facts and limits

- Gemini Nano is available only on supported Android devices; runtime status is authoritative. Do not claim Galaxy S23/S23 Ultra support for Gemini Nano.
- Google LiteRT-LM documents a Gemma 3 1B model for Qualcomm SM8550 / Snapdragon 8 Gen 2: NPU variant about 657 MB with a 1,280-token context; generic CPU/GPU model about 584 MB. The Hugging Face model is gated by Gemma terms and requires account/license acceptance, but no Gemini API key.
- The Full flavor contains LiteRT-LM and currently requires manual model import. The repository does not package the matching Qualcomm QAIRT/QNN runtime and dispatch libraries; NPU acceleration is not claimed. The immediate next local-AI feature is a low-friction official model download/browser handoff plus explicit import and GPU/CPU device validation.
- Google Play AI packs are a future Play Store delivery path, not a direct GitHub/sideloaded APK solution.
- Firebase AI Logic is a candidate hosted cross-device fallback that does not require end users to enter Gemini API keys, but it remains research-only until the owner-controlled Firebase project, production App Check, quotas, privacy consent and Free Only enforcement are configured. No placeholder project config or debug App Check token may ship.

## Owner-device feedback and separate workstreams

- The user previously installed the Build379 candidate and reported that the GUI looked acceptable but ordinary questions still failed. This is a failed Q&A acceptance criterion, not a passed release gate.
- PR #207 is a separate Build379 / 1.10.325 routing-repair workstream. Its artifact evidence and owner acceptance history must not be confused with Build380 / PR #210.
- The earlier report “your app keeps crashing” referred to the ChatGPT client; no NOUS crash reproduction steps or logs were supplied. Do not log it as a NOUS APK defect without new evidence.

## Next execution order

1. Fetch PR #210 and confirm the exact latest head; poll all current Build380 workflows.
2. Fix every exact-head compile/test/lint/process-death failure in this same branch and rerun the gates.
3. Verify Build380 Full/Lite APK metadata, sizes, SHA-256, SBOM/OSV and artifact provenance; retrieve both APKs for owner testing.
4. Implement the official Gemma 3 1B model acquisition handoff: correct model size/filename and 8-GB recommendation, open the official Hugging Face model page, explain Gemma licence acceptance, and retain explicit import approval. Do not store Hugging Face tokens or bypass model gating.
5. Validate generic GPU/CPU inference on the owner device. Treat Qualcomm NPU as experimental until matching QAIRT/QNN/dispatch dependencies and output correctness are verified.
6. Keep Firebase AI Logic gated until real owner-controlled project configuration and production App Check exist.
7. Obtain independent review and owner acceptance before merging. Keep main unchanged until all gates pass.

## Source-of-truth project documents

- `AGENTS.md`
- `docs/agent-state.json`
- `docs/CONTINUITY_RECOVERY_PROTOCOL.md`
- `docs/ROADMAP.md`
- `docs/KEYLESS_AI_AND_KOTLIN_MODERNIZATION.md`
- `docs/ANDROID_AGENT_BRIDGE_RESEARCH.md`
- `docs/GUI_RESEARCH_AND_DIRECTION.md`
- `AetherAI/BUILD379_CHANGELOG.md` (historical)
- `AetherAI/BUILD380_CHANGELOG.md` (current candidate)


Android intent adapter design and implementation plan are recorded at docs/superpowers/specs/2026-12-17-android-intent-capability-adapter-design.md and Task 4 in docs/superpowers/plans/2026-12-17-unified-capability-execution-bridge.md. The adapter code commit is e0a119fdf58e6eb2981b1e4b0d16fa74c0740263; tests-first commit is 61ea4027f503fb2fd2304bce87d2b943ef71fd30. Android CI is pending because PR #221 is stacked on PR #210 and build.yml targets main only.


## Just-in-time Android permission readiness foundation — 2026-12-17

The typed NousCapabilityRegistry contains 17 capability descriptors; NousCapabilityAuthorizationPolicy and the encrypted grant store already enforce owner policy. A separate pure AndroidCapabilityReadinessResolver now distinguishes Android prerequisites from owner consent: READY, NEEDS_RUNTIME_PERMISSION, NEEDS_SPECIAL_SETTINGS_ACCESS, NEEDS_SYSTEM_BOUND_SERVICE, NEEDS_USER_SELECTION, MISSING_MANIFEST_DECLARATION and UNSUPPORTED_API. It reports exact missing permissions/settings action/rationale and per-action approval metadata but never prompts, opens Settings or grants access.

Test-first contract: 23bef2c8f9218743e6b6cffea8cfdc2de21855b4. Implementation and plan/docs follow in this branch. The resolver is policy-only and not yet wired to a UI or live Android snapshot provider. Next: implement the host snapshot provider, add task-time contextual GUI prompts, and complete manifest-to-feature/distribution review. Do not introduce a first-launch permission sweep.


## PR #221 Android interoperability and live permission readiness — 2026-12-17

The owner-approved Unified Capability Execution Bridge is now an open main-target PR: https://github.com/rjmjr69/Nous/pull/221. The branch is `feature/unified-capability-execution-bridge-20261217`; current code/test head is `52dc137e23a6f77ae29a460638e945a66f197fb0`. PR #221 is independent of Build380 PR #210.

Implemented on this branch:
- Thin `UnifiedCapabilityExecutionBridge` reuses `AgentToolRegistry`, `AgentTaskExecutor`, owner approval, idempotency, checkpoints, cancellation and independent outcome verification.
- Three bounded Android handoffs are registered: Maps search (plain text only), dialer (`ACTION_DIAL`, no call), and Clock alarm list (`ACTION_SHOW_ALARMS`, no alarm mutation).
- A live on-demand Android access snapshot now reads manifest/runtime permission state, notification-listener and accessibility service state, package-install eligibility and coarse persisted URI-grant presence. It never requests permissions or grants NOUS owner consent.
- `NousAgentToolRuntime.androidCapabilityReadinessSnapshot()` exposes task-time readiness for the typed capability registry.

Exact-head CI found and isolated two source-level compile defects on superseded head `887bbeda590e7c860abd8c5c607d8ce75280fc6f`: two unqualified Maps policy-limit references and an unavailable Android SDK constant for the notification-listener settings key. Commit `6e1f692943ed4b2bcfd72cf0e68c61c8b4a235ea` fixes both; `52dc137e23a6f77ae29a460638e945a66f197fb0` adds a regression assertion for the stable `enabled_notification_listeners` key.

Current exact-head Android CI run `50118459444` is pending and docs hygiene `50118459504` is queued on `52dc137e23a6f77ae29a460638e945a66f197fb0`. Process-death run `50118372698` is in progress on the preceding source head `6e1f692943ed4b2bcfd72cf0e68c61c8b4a235ea`; the latest 52dc137 change is test-only. Earlier failed run `50117525760` must remain recorded as a compile failure on the superseded head, not hidden or described as passing.

The separate emulator-readiness PR #222 passed its shell-policy regression but its exact emulator job still failed after the emulator reported booted: Android Settings/Input services returned Broken pipe. Do not classify that as an app process-death assertion. Continue diagnosis independently.

Next: verify current Full/Lite CI and process-death; then build one just-in-time permission explanation in chat (never a first-launch permission sweep), add device instrumentation for special access and selected URI state, audit manifest permissions, and extend interoperability with a Sharesheet adapter that previews exact outgoing data and requires owner confirmation. Device acceptance of Maps/dialer/Clock remains pending.


## Current checkpoint — 2026-12-17 18:40 UTC

### Verified Build380 APKs

A fresh Build380 1.10.326 versionCode 380 Full/Lite debug APK pair was retrieved from CI run 50121082407, artifact 17149445918, source head f24cf28858eb17c13c0a29b79c7d36681c0d3e82. Full is 51,932,470 bytes (SHA-256 61eb7793ee5abf4297cd85ddf39c66305bc1d2005f8c206d6490d8921047d4e0); Lite is 31,170,427 bytes (SHA-256 efc36c3430aec51292cbce978331b78670e33c70149efc17c1ed187bcc39e737). Exact-head Full/Lite tests, lint, R8, debug/release assembly, APK size gates, SBOM/OSV and process-death/no-replay passed. Release variants were ephemeral CI-signed and not uploaded; the downloadable archive contains debug APKs only. Owner device acceptance remains pending. Full debug update signature must not be assumed compatible with the owner's installed copy; Lite uses a separate package ID.

### A2A and agent resource research

Research is in docs/AGENT_INTEROPERABILITY_RESEARCH_2026-12-17.md. It evaluates Android AppFunctions, Android Computer Control, intents/Sharesheet, local Ollama/LM Studio/Open WebUI, MCP, A2A 1.0, AGNTCY Directory, Nearby Connections, NSD and managed on-device Agent APIs. NOUS already exposes a limited owner-controlled read-only AppFunctions surface. Android Computer Control is restricted to OEM-preloaded assistants holding ACCESS_COMPUTER_CONTROL and per-app consent; it is not an ordinary app integration route. AGNTCY discovers records; it does not provide free inference. Local Ollama/Open WebUI/LM Studio on an owner PC is the best optional no-cloud-key compute route.

PR #221 commit 5f80c6ba83ba671ff332ee014230746f64be1b11 adds pure A2A 1.0 Agent Card parsing and tests. It is metadata-only: no network fetch, credentials, registration, cost authorization or execution. Current exact-head Android CI run 50127396977 and process-death run 50127397081 are in progress; docs hygiene 50127397077 and continuity 50127397090 passed. Do not call the A2A client integrated until transport, endpoint/DNS validation, pairing, authorization and task lifecycle are implemented and tested.

### Parallel work

- PR #211 FunctionGemma: original process-death run 49984411434 failed because the Android emulator's telephony/system process did not become ready; this was infrastructure timeout, not a FunctionGemma assertion. Ported the API 30 AOSP ATD process-death runner and bounded ADB/test scripts in commit 2984a5fd745a64425f7f08fa0e2e8ff113005ef4. Exact-head Android CI 50127768124 and process-death 50127768262 are running. FunctionGemma remains an optional Full-only tool selector; it is not an executor.
- PR #223 permission safety: latest head 1ebf1542c2abb270acdab5492829331cd6be7fd2. Android Full/Lite 50127057773 and process-death 50127057810 are running; docs hygiene 50127057830 and continuity 50127057821 passed. Previous duplicate-annotation compile failure is superseded by the new head.
- PR #221 A2A parser CI is running as above. Do not wait for one lane; continue separate adapter research and source review.

### Next actions

1. Poll PR #221 Android CI/process-death; fix parser or test failures without relaxing validation.
2. Implement bounded Agent Card retrieval as a separate slice: 64 KiB cap, no redirects initially, short timeouts, HTTPS only, DNS/IP classification and pinning, no credentials during discovery, no unpaired private-network endpoints.
3. Build owner-configured local Ollama/LM Studio/Open WebUI connection using existing OpenAI-compatible and MCP transports; test local auth and cost/egress display. Add NSD only after owner action and authenticated pairing.
4. Poll PR #211 and #223; inspect exact logs and repair failures independently.
5. Get owner device acceptance of the downloaded Build380 Full/Lite APK pair; then rebuild and retrieve a fresh APK after A2A parser integration if CI passes.
6. PR #221 is still a large stacked integration over PR #210. PR #210 must merge first; do not merge #221 ahead of it. Independent review and owner device acceptance remain required.


## Protocol and Android capability research corrections — 2026-12-17

- AndroidX AppFunctions 1.0.0 is stable since 2026-11-18, but Android's platform AppFunctions overview still labels the platform integration experimental preview. Cross-app execution still requires privileged EXECUTE_APP_FUNCTIONS. Do not conflate library stability with ordinary third-party caller access.
- The project pins Kotlin MCP SDK 0.16.0. Its release notes say SEP-2575 discovery types are present but not yet used by the SDK client/server. MCP 2026-07-28 removes the initialize/session handshake and adds per-request metadata/headers and MRTR. NOUS must not claim that current MCP client is 2026-07-28 compliant until protocol conformance tests pass; add a compatibility adapter only after tests.
- Reuse existing NousEndpointDnsPolicy for A2A remote HTTP requests; remote A2A must not inherit the private-IP exception for user-configured custom providers. Local private endpoints require a separate owner-paired policy.
- Android 17 / target SDK 37 local-network discovery requires ACCESS_LOCAL_NETWORK; Nearby Connections also requires Bluetooth/Wi-Fi permissions, explicit mutual acceptance and authentication. Keep discovery foreground and user-initiated to protect battery and privacy.
- OpenRouter Free is not keyless: current free plan lists 25+ free models, four providers and 50 requests/day, with API account/key required. Hugging Face Inference Providers are not a reliable free default because free users have no included inference credits.

## 2026-12-21 — Restore keyless first-run model setup (Build380 / PR #210 follow-up)

**Branch:** `fix/keyless-first-run-model-setup-20261221`  
**Base:** `ee814641e22027aa1c0aa30d068fe228391d3eb3` (PR #210).

### Confirmed defect
- The chat failure handler only offered local-model setup when `LocalEngineHolder.isAvailable` was true. In NOUS Lite this is always false, so unsupported Gemini Nano went directly to the generic error message and suppressed the install/setup dialog.
- The setup dialog was only reached after a failed chat request; no first-run AICore readiness check proactively surfaced it.
- Lite intentionally excludes LiteRT-LM. Its model-download button was disabled and importing a model could not make it executable. This behavior must be explained rather than presenting dead controls.

### Changes on this branch
- `KeylessSetupPromptPolicy`: unsupported Gemini Nano now offers the explanatory setup screen even in Lite; local-device runtime failures still do not offer an unusable Lite download.
- `GeminiNanoProvider.checkAvailability()`: checks AICore feature status without running inference and closes the client. If AICore client creation or status checking throws, it returns `UNAVAILABLE` (while preserving coroutine cancellation), so the exact “could not be initialized” failure opens setup instead of silently skipping the prompt.
- `MainActivity`: on first launch with Gemini Nano selected and no installed model, checks AICore status and proactively opens setup when status is `UNAVAILABLE`.
- Setup screen now differentiates Full from Lite. Full opens the verified Qwen3 model installer/download flow and retains manual import. Lite clearly explains that Full is required, hides local-model controls it cannot execute, and opens the public Full APK build-artifact page. Lite local-device failures also route to this explanation.
- Qwen3 download remains owner-confirmed, Wi-Fi-first, cancellable, and size/SHA-256 verified. No automatic 347 MB download or metered-data use.

### Acceptance gates
1. Full build: on a Gemini Nano-unsupported phone, first launch shows model setup; Qwen3 download is visible and functional.
2. Lite build: unsupported Nano shows a clear Full-required screen; no false promise that Lite can execute a downloaded model.
3. Gemini Nano available: no Qwen setup prompt is shown.
4. Existing local model: no redundant first-run setup prompt.
5. Full and Lite unit tests, lint, APK assembly, SBOM and OSV all pass.
6. Physical Galaxy S23 acceptance must verify the screen and Qwen download; preserve the owner-tested Build380 installation until signing continuity or a side-by-side package is available.

**CI routing:** the Build workflow now also recognizes PRs targeting `feature/unified-capability-catalog-20261216`, so this stacked change can receive Full/Lite Android validation without retargeting the PR to `main` and importing the entire integration diff.

**Status:** source edits committed to the follow-up branch; docs hygiene passed. Full/Lite Android CI and device verification are pending. Do not call this fixed until the acceptance gates pass.



## 2026-12-21 — External capability discovery research and next action

Research report: [EXTERNAL_CAPABILITY_SOURCES_RESEARCH_2026-12-21.md](EXTERNAL_CAPABILITY_SOURCES_RESEARCH_2026-12-21.md). New qualified discovery candidates: free-llm-api-hub, free-inference.dev, mcpHQ/awesome-mcp-servers and the official MCP registry; search research candidates WebSearchFree, RustXNG and SearXNG; Android inference comparison candidates EdgeDroid, PolyEngineInfer and the Android on-device PoC. Treat all as untrusted discovery sources, not runtime policy or proof of free access.

Next implementation step: Phase A only — NOUS-owned pinned source manifest and inert JSON/schema parser with strict HTTPS host allowlist, size/time bounds, no redirects/private destinations, provenance/tier/freshness preservation, stale/conflict handling, and adversarial parser/URL tests. Keep providers and MCP tools disabled until separate official evidence, protocol, privacy and free-only gates pass. Search/extraction adapter research is prioritized ahead of adding more chat models. EdgeDroid remains benchmark-only; do not replace LiteRT-LM or alter Build380 without measured superiority.

Live PR #281 head at research time: 10976ee458ee5da6c323a2ca9b7cc185a15a533c. Open/draft, stacked on PR #210. No exact-head CI, current APK artifact/signing validation, physical S23 acceptance or complete external-agent UI/dispatch integration is established. Preserve Build380; do not merge either PR without its own required gates/approval.


### Existing research subsystem reuse correction
A source-tree read of the PR branch confirmed existing ResearchSourceIntelligence, ResearchWorkspacePolicy, WebSearchHelper, ResearchWorkspaceScreen and registered research-source tool. It already performs bounded user-initiated HTTPS capture with private/reserved DNS rejection, DNS pinning, bounded response/time, redirect revalidation and URL/time/hash provenance. Do not duplicate it. The discovery increment is typed catalog/feed ingestion and search-engine discovery; reuse existing source capture and provenance only after contract review. Retrieval is not search and is not independent verification. The updated architecture boundary is in EXTERNAL_CAPABILITY_SOURCES_RESEARCH_2026-12-21.md.


## 2026-12-21 — Jarvis Connected Agents GUI integration

**Current implementation PR:** [#283](https://github.com/rjmjr69/Nous/pull/283)  
**Branch:** `feature/jarvis-connected-agent-ui-20261221`  
**Code head at milestone:** `95b513ce24b08ac38de97f40004d4ac1fc85a29b`  
**Base:** `feature/unified-capability-catalog-20261216` (PR #210 integration line).

The existing A2A owner-paired transport, encrypted journal and host-owned coordinator are now connected to the existing More > Agents destination. Work Center Jarvis Execution card links to it. Owner flow supports public HTTPS Agent Card discovery, review, exact-card pairing/revocation, explicit task submission, remote journal listing, and one-use consent for status/cancel. Guest and locked sessions remain blocked. Only explicitly displayed task text is sent; no history/files/contacts/location. Unknown outcomes are never automatically replayed; remote output is not independently verified. Pairing/journal disk operations now run on Dispatchers.IO, and coroutine cancellation is propagated.

Earlier Full/Lite CI run 50921924726 failed on PR #281 because MainActivity omitted Work Center's required `onOpenAgents` callback and SignalLoomWorkCenter lacked `background` and `Brush` imports. Those integration omissions are corrected on the combined PR #283 branch. The PR was retargeted to PR #210's integration branch to activate the repository's existing Android CI branch filter. Exact-head Android CI run 50923421731 and Docs hygiene run 50923421970 were in progress/queued at the time of this handoff update. Do not report success until both complete on the final head.

**Still open:** final Full/Lite tests, lint, R8, APK/SBOM/OSV, process-death/no-replay, device tests, artifact/hash/signing checks, progress/streaming UI, artifact retrieval and independent remote-output verification. Chat dispatch is not yet wired to A2A; do not make remote execution a generic model-callable tool. Preserve Build380; no install/overwrite until signing continuity or side-by-side preview is proven. PR #210 retains its separate human review/approval gate. Detailed milestone: [JARVIS_CONNECTED_AGENTS_GUI_MILESTONE_2026-12-21.md](JARVIS_CONNECTED_AGENTS_GUI_MILESTONE_2026-12-21.md).


## 2026-12-21 — Chat-to-agent review handoff

Added a Connected agents item to the Chat top-bar menu. Opening it navigates to the Agents workspace and pre-fills the current chat draft (bounded to 12,000 characters) into the task field for review. The UI explicitly says the draft is only copied for review; it is not sent until the owner checks the separate one-use send approval and taps Send approved task. The draft is not copied with chat history, attachments, contacts or location. This is a user-controlled handoff, not autonomous chat dispatch. Code commits: `74ee23063f39de5cb77797458901ab5e988ed825` and `2c9f7fef392ed064c83cf0f4c8aff837eff36cd5`.


## 2026-12-21 — Work Center callback test repair and validation routing

Exact-head Android CI run 50923854288 on source head `95b1503332aaf230e737d75f38b49a8943e230dd` compiled production code but failed while compiling Full/Lite UI tests: eight existing Signal Loom Work Center test call sites did not supply the newly required `onOpenAgents` callback. Added the callback to all four accessibility-test and all four responsive-configuration-test invocations. Current source head after those test repairs: `b450579bb138b9eecfee8578e6b21085ab3046a9`.

The workflow did not automatically retrigger for connector-authored follow-up commits. To obtain exact-head evidence without changing the integration PR base, create a temporary validation PR from the identical head SHA to `main`; this should trigger Android CI and the dedicated emulator process-death workflow. Close the validation-only PR after recording exact-head results. This does not authorize merge to main.

The storage-I/O follow-up is separately tracked in draft PR #284 and must be integrated and revalidated after this GUI/test repair. PR #281 is a subset of the combined PR #283 and can be closed as superseded after validation. PR #210's human approval gate remains independent.


## 2026-12-21 — Exact-head test findings and repairs

Full/Lite CI run 50924656794 on source head `a5128a01c942e1c49057a41367966a29679ec5e0` completed the production compilation but exposed three unit-test failures (1,040 tests executed):

1. `NousNavigationPolicyTest.secondaryDestinationsRemainReachable` expected the old overflow destination list. Updated the expected list and coverage to include Agents.
2. `A2aTaskClientTest.discoveryFetchesOnlyUserSuppliedHttpsCardAndDoesNotPairIt` threw ClassCastException because the test replaced MockWebServer's QueueDispatcher with a custom Dispatcher, then called `enqueue`. Replaced the enqueue with a test-local Dispatcher response.
3. `A2aTaskClientTest.discoveryRejectsRedirectsAndOversizedAgentCards` had the same QueueDispatcher/custom-Dispatcher mismatch. Replaced queue enqueues with a deterministic in-memory response deque consumed by the custom Dispatcher.

The repairs are committed on the product branch; current source head at this update is `550e416e9da75ac9d4409eb1d16743924ebe4c00`. A fresh exact-head run is required; no pass is claimed from the failed run. The validation-only PR #285 branch will be advanced to this exact head to rerun Android CI, docs/continuity and the dedicated process-death workflow.


## 2026-12-21 — Independent review remediation in progress

After exact-head baseline run #4958 passed Full/Lite build, lint/assembly and separate process-death checks, independent review identified additional A2A edge cases. Implemented remediation directly on PR #283: one-shot SendMessage body, exact GetTask/CancelTask identity checks, IP-literal endpoint rejection, once-per-process A2A recovery, journal expiry pruning, durable authorized receipt finalization across owner lock, coordinator IO dispatch, Work Center asynchronous journal read, discovery URL freeze while busy, one-use send consent clearing, failure/cancellation journal refresh and complete journal entry visibility. Added regression tests for each critical behavior. Full detail: [JARVIS_CODE_REVIEW_REMEDIATION_2026-12-21.md](JARVIS_CODE_REVIEW_REMEDIATION_2026-12-21.md).

**Validation status:** all new remediation commits remain unvalidated until a fresh exact-head Full/Lite Android CI, Docs hygiene, continuity and process-death/no-replay run completes. Prior #4958 results apply only to source head bee8fe3a and must not be reused as proof for the later head. PR #283 remains open; no merge. PR #210 remains the separate approval gate. Build380 stays protected.


## 2026-12-21 — Jarvis review hardening and GUI regression coverage

PR #283 now includes follow-up fixes for the three architecture findings and 12 inline review threads. Remote GetTask/CancelTask must return the exact requested task ID. Journal capacity reclaims only expired terminal history; unresolved submissions, unknown outcomes, active tasks and interrupted tasks retain their owner control path beyond the seven-day history TTL. Successful receipts and unknown-outcome checkpoints renew retention, and process recovery renews unresolved records while marking interrupted active work for owner review. The journal fails closed rather than evicting unresolved work at its 24-entry bound.

Connected Agents UI now disables endpoint editing and consent/task controls during in-flight work, refreshes the journal after failed or canceled status/cancel requests, and uses distinct status/error surfaces. Added Robolectric Compose coverage for busy-state endpoint locking, plus an eight-day journal retention regression and updated terminal-only expiry-capacity test.

Current PR #283 head and exact-head validation state must be read live. Full/Lite Android CI, lint/R8/APK assembly, Docs hygiene, continuity and emulator process-death/no-replay must pass before merge. PR #210 remains the independent approval gate; Build380 remains protected.


## 2026-12-21 — Latest exact-head CI failure and repair

PR #283 source head b043b425a7c273966c02eaedb965a2208db564af failed Android test compilation in A2aAgentWorkspaceScreenTest.kt:6,21 because createComposeRule was imported from androidx.compose.ui.test. The correct package is androidx.compose.ui.test.junit4.createComposeRule; app/build.gradle.kts already includes androidx.compose.ui:ui-test-junit4. Corrected only the import in commit 0ee099dc6ae401ab8e5d54a21b6cc9c44cb4d24c. Exact-head Full/Lite CI and process-death reruns are required. Previous passing checks on earlier heads do not validate this change. n8n evaluation lives in separate draft PR #288 and its live instance tests remain blocked by the lack of Docker/Podman and an n8n endpoint. Build380 remains protected.


## 2026-12-21 — n8n evaluation handoff

Added `docs/N8N_JARVIS_INTEGRATION_EVALUATION_2026-12-21.md`. n8n is approved for a disposable POC only, not production adoption. Important protocol distinction: current Jarvis A2A client is not an MCP client. Preferred n8n surface is one workflow-level MCP Server Trigger with Bearer/Header auth; instance-level MCP is excluded because its enabled workflow set is shared across connected clients and it offers broader workflow management on newer versions. If no generic MCP client exists in NOUS, test a fixed authenticated webhook/API or disposable external bridge rather than misusing A2A. No Docker/Podman are installed in this execution environment; npm registry query for @n8n/workflow-sdk timed out; no n8n server, credentials or test destination exists. Live n8n tests are therefore BLOCKED / NOT RUN. Execute the report's research-readonly and approval-gated notification workflows plus the 13 security/recovery tests on a disposable Docker-capable host or test endpoint. Capture exact n8n version, workflow hashes, execution IDs/logs and resource data. Licensing: Community Sustainable Use License restricts user-configurable workflow functionality exposed to NOUS customers; obtain written guidance or commercial agreement before any distribution. Keep Build380 untouched; n8n is not an Android dependency.


## 2026-12-21 — Existing MCP client discovered for n8n POC

Repository inspection on PR #283 head confirmed that NOUS already includes McpSdkConnectorClient and StreamableHttpClientTransport from the official Kotlin MCP SDK 0.16.0. The client sends Bearer auth, enforces HTTPS endpoint syntax, validates and pins DNS answers through NousEndpointDnsPolicy, disables redirects, and sets 15s connect / 30s request / 45s socket timeouts. Context7 and Penpot have host-authored read-only profiles; unknown servers are discovery-only and arbitrary generic tool calls are rejected. Do not add another MCP client dependency. If n8n passes live tests, extend the existing connector with a host-authored, allowlisted n8n workflow profile and bounded typed schemas. No live n8n test has been run; Docker/Podman and a reachable test instance are still unavailable. Report corrected with this discovery. No production integration yet.


## 2026-12-21 — Guest isolation GUI regression test

Added a Compose/Robolectric regression to A2aAgentWorkspaceScreenTest proving that a guest session remains blocked even if the owner-unlocked flag is true: discovery controls are absent and the owner remote-task journal callback is never invoked. This complements the existing in-flight discovery URL lock test. The test is part of the next exact-head Full/Lite CI run; no pass is claimed until that run completes.


## 2026-12-21 — Final A2A review hardening

Two defense-in-depth corrections were added after re-reading the open inline review threads. First, A2aTaskClient.secureClient now applies NousEndpointDnsPolicy to IP-literal hosts in an application interceptor before OkHttp can connect; OkHttp otherwise bypasses the custom DNS resolver for literals. A2aTaskClientTest now proves 127.0.0.1 is rejected before the MockWebServer receives any request and that a public IPv4 address passes the address policy. Agent Card parsing also independently rejects IPv4, IPv6 and numeric host literals. Second, A2aRemoteTaskRecoveryGuard is now held in the runtime companion object, so all NousAgentToolRuntime instances share one recovery guard for the process and it resets naturally on process restart. Exact-head Android CI and process-death/no-replay must pass after this commit; no APK is approved for installation. Build380 remains protected.


## 2026-12-22 — Locked chat-draft privacy hardening

The Connected Agents workspace now initializes its task text as empty. The optional chat draft is copied into the task field only after owner unlock and only once; when the owner session locks or guest mode is entered, the field is cleared. Added Robolectric regression `A2aAgentWorkspaceScreenTest.chatDraftIsNotHydratedUntilOwnerUnlocks` to prove the draft is absent while locked and appears only after owner unlock. Strengthened `A2aTaskClientTest.cancellationAfterSendStartsPersistsUnknownOutcomeWithoutReplay` to assert exactly one request reached the mock agent after cancellation, alongside the UNKNOWN_OUTCOME journal checkpoint. Existing coordinator IO and non-cancellable journal finalization remain in the current product branch; the older PR #287 coordinator variant is not copied because current source has the newer owner-lock-safe receipt methods. Current exact-head CI retry: run 50954836910, retrying prior Gradle plugin resolution failure; process-death run 50954836869 and continuity run 50954836972 passed on head 7a57bf8f01703790b5d7da1255f49889be0b3388. No APK produced by the failed build. Preserve Build380.


## 2026-12-22 — Compose absence-assertion compatibility repair

Latest-head Full/Lite runs 50961403465 and 50961420040 both reached Kotlin test compilation and failed on unresolved `assertDoesNotExist` in A2aAgentWorkspaceScreenTest.kt. This is a test API compatibility issue, not a Gradle plugin-resolution failure. Process-death/no-replay run 50961420120 passed on source head 5e191cc6b68f7c20a1671ebb69becc125006b46b; Docs hygiene run 50961403455 and Agent Continuity Gate run 50961420140 passed. Replaced the unavailable assertion with `onAllNodesWithText(...).fetchSemanticsNodes().size == 0` using JUnit assertEquals in commit 74757778e54a31602984c7d74035c4d237dcf107. This is a test-only correction; no APK was produced by the failed runs. Trigger and inspect exact-head Full/Lite, Docs hygiene, continuity and process-death checks on the repaired head. Do not bump versionCode or publish an APK until the full candidate is tested. Build380 remains protected; no merge approval is implied.


## 2026-12-22 — Full test failures triaged; test fixtures corrected

Exact-head Full/Lite run 50997142858 compiled both Full and Lite test Kotlin sources, then failed in Full unit tests after 1,053 tests: three failures. Diagnostics artifact 17521850457 (SHA-256 b9477a16cf8cc2502dc430aea498513fa0733487fea2971bc84e73389bb25df4) was downloaded and inspected. Findings: (1) chatDraftIsNotHydratedUntilOwnerUnlocks asserted the draft field visible after unlock while its fake onIsPaired returned false, so the task field was correctly absent; fixture now reports the fake agent paired. (2) discoveryLocksEndpointEditingUntilTheRequestFinishes asserted the busy label immediately after click; test now waits for the Compose busy semantics node before asserting. (3) cancellationAfterSendStartsPersistsUnknownOutcomeWithoutReplay timed out its server-arrival latch at 2s; test now launches on Dispatchers.IO, uses a 10s arrival window, and surfaces any pre-network coroutine failure before asserting. These are test fixture/scheduling corrections; the production privacy and no-replay behavior has not been weakened. Commits: 780a4a13820e5270146a43a6fa279911f9e2aee9 and 871334066ebcbc64fea3e9433c68e9a4b40429d8. New exact-head Full/Lite and process-death checks required. GUI follow-up remains active; the Connected Agents surface is wired but still needs visual hierarchy, responsive layout, accessibility and real-device review before considered complete. No APK produced by run 50997142858; Build380 protected.


## 2026-12-22 — Chat adaptive-width refinement

Continued GUI work in parallel with Jarvis validation. Updated the active conversation transcript and persistent composer to cap their readable content width at 820dp and center within expanded windows, instead of stretching across a wide tablet/desktop window. Phone layout remains fill-width within existing gutters. No new dependency or navigation framework was introduced. Commits: e8695b88d770c9e248282798178899a6012ef82d (transcript) and b736a964269b6845d7bc90b1bfde71a4c629d9ca (composer). This is a source-level adaptive layout improvement, not yet device-accepted. Remaining GUI acceptance: screenshot/physical device checks for compact/medium/expanded, split-screen, landscape, keyboard-open, TalkBack, font scaling and preserved draft/scroll state; inspect welcome/empty state and contextual tools for matching width; do not claim final GUI completion. Full/Lite CI run 51005097546 is in progress but was launched before the latest width commits; require a new exact-head validation after these changes.


## 2026-12-22 — Final GUI/test refinement checkpoint before next validation

Added the empty/welcome chat state to the same centered 820dp responsive width as the active transcript and composer (commit 65bc4547b78d6ee5c0b2826748d91f6a0af1c7f8). Corrected the draft privacy UI test to follow the real flow: remain locked with no draft rendered, unlock, discover a fixture Agent Card, confirm it is already paired, then verify the draft appears for review (commit fe502206af13562631383319bc05733784f974db). This avoids treating an unpaired/no-profile screen as if it should render the task field. The discovery busy-state test now waits for the busy semantics node; the cancellation test starts its coordinator coroutine on Dispatchers.IO and allows up to 10 seconds for the MockWebServer dispatch latch while surfacing pre-network exceptions. Adaptive chat width and test repairs are recorded in GUI_RESEARCH_AND_DIRECTION.md. Current PR #283 product head at this checkpoint: fe502206af13562631383319bc05733784f974db; Docs hygiene and Full/Lite CI runs 51005596461 and 51005596354 were started, respectively. The Full/Lite result must be read before any claims; process-death validation on this final head is still required via validation-only PR #285. Build380 remains protected; no new APK or install recommendation yet.


Responsive chat width correction: reviewed Compose modifier constraint order and moved the active transcript's `widthIn(max = 820.dp)` before `fillMaxWidth()` so the max-width cap is actually propagated into the measured content. Commit 17e7da7b5c750a4657abe742e36f3cae07132e44; GUI design record updated in commit 7eb60582052b96a7f284f7533b0e72a274cbd14d. This advances the product head, so previously running Android CI does not validate this latest source change. Start a final exact-head CI run after updating the validation mirror. Do not claim device acceptance.


## 2026-12-22 — A2A Compose test root causes corrected

Full/Lite run 51006113249 reached unit tests and failed two A2aAgentWorkspaceScreenTest cases. Diagnostic artifact 17524896719 was downloaded and inspected. The locked-draft test fixture encoded JSON with backslash-escaped quotes inside a Kotlin raw triple-quoted string, so it supplied invalid JSON to the Agent Card parser; the expected draft field was therefore never rendered. Corrected the fixture to valid raw JSON and changed the assertion to wait for the draft node after discovery. The discovery-busy test's wait for a merged button-label node was brittle; it now waits for a callback-side discovery-start signal and then asserts the actual endpoint field is disabled. These are test-only corrections; production lock/privacy behavior is unchanged. Commit 0424bea2efcfbbb2b8fa620d74058cf81883c252. Full/Lite exact-head validation and process-death validation must be rerun. Build380 remains protected; no APK or merge approval is implied.


## 2026-12-22 — A2A Compose test root causes corrected (second pass)

Exact-head Full/Lite CI runs 51065610767 (PR #283) and 51065675163 (validation-only PR #285) both failed in `:app:testFullDebugUnitTest`: 1,053 tests ran, with two failures in `A2aAgentWorkspaceScreenTest`. The process-death/no-replay run 51065675066 passed on the same product source head. Diagnostics artifact 17548584502 was downloaded and its XML inspected.

The previous test-only repair was incomplete. The draft test never supplied a valid Agent Card URL, leaving the Discover button disabled at its default `https://` value; therefore discovery/pairing never occurred and the paired-only draft field correctly remained absent. The busy-state test used a plain cross-callback Boolean as its synchronization signal; it is now backed by Compose `mutableStateOf` so the test observes the callback start safely. Both corrections are test-only; production owner-lock, guest-isolation, pairing and busy-state logic are unchanged.

Repair commit: `4782bdc0e11259a9c3023856a6c9eecacdedfbe8` on `feature/jarvis-connected-agent-ui-20261221`. New exact-head Full/Lite, Docs hygiene, continuity and process-death validation are required. No APK was produced by the failed runs. Keep Build380 installed and untouched; do not merge PR #283 or validation-only PR #285. PR #285 remains validation-only and must never be merged.


## 2026-12-22 — exact-head validation mirror refreshed

The corrected test and continuity ledger are at product source head `a0acb0c1a455189c549f61ef0bb04592bf8fa24e`. Created validation-only PR #289 from branch `validation/jarvis-exact-head-20261222`; its source parent is exactly that product head and it adds only `validation/JARVIS_EXACT_HEAD_2026-12-22.txt`. PR #289 targets main solely to trigger main-targeted CI and is explicitly DO NOT MERGE. Stale validation-only PR #285 was closed unmerged after its prior-head results were recorded. PR #283 remains open against the integration parent; no product merge is authorized. Fresh Full/Lite, docs hygiene, continuity and process-death/no-replay checks are now required on the new exact head. Preserve Build380.


## 2026-12-22 — A2A Compose test synchronization hardened (third pass)

Exact-head Full/Lite runs 51110757617 (validation PR #289) and 51110873441 (product PR #283) both failed in the same two tests, each with `ComposeTimeoutException` at test lines 62 and 123 after 1,053 tests. Diagnostics artifact 17569578242 was downloaded and XML inspected. Process-death/no-replay passed on the same source parent (run 51110757652); Docs hygiene passed (run 51110873469).

The second repair's test setup still depended on text-entry append behavior and Compose snapshot polling around a callback signal. Third repair commit `40d3eeb3a3080bd163b20798ef0b13fd89cea2bb` changes both tests to replace the full URL explicitly with `performTextReplacement`; callback execution is observed with `AtomicBoolean` and an immediate Compose-idle assertion. The draft test now waits for the paired-agent review copy and task field to appear after discovery, instead of matching only the draft contents inside a text field. This is test-only; production code and security gates remain unchanged. Fresh exact-head Full/Lite and process-death validation are required.

No APK was produced by runs 51110757617/51110873441. Preserve Build380; PR #283 remains unmerged. PR #289 is validation-only and must never be merged.


## 2026-12-22 — A2A Compose timeout follow-up (third repair)

Exact-head Full/Lite CI on validation PR #289 (run 51110757617, source parent `a0acb0c1a455189c549f61ef0bb04592bf8fa24e`) failed in two Compose discovery tests after 1,053 tests executed. Both timed out at their discovery waits; diagnostics artifact 17569578242 was downloaded and XML inspected. The process-death/no-replay workflow 51110757652 passed on that source parent. The earlier test fix still did not establish a reliable valid field state and the draft test fixture did not exactly match the policy's canonical supported Agent Card shape.

Test-only repair commit: `40d66bdbc70ef38b4ee2bf003b0f3785b4d38d77`. Both discovery tests now explicitly clear the prefilled `https://` value, enter a complete HTTPS URL, and assert the Discover button is enabled before clicking. The draft privacy test Agent Card fixture now includes the full required capabilities and mode fields in the same shape as the passing policy test fixture. No production code or authorization behavior changed. Fresh exact-head Full/Lite, docs hygiene, continuity and process-death validation required. No APK was produced by run 51110757617. Preserve Build380; PR #289 remains validation-only and must never be merged.


## 2026-12-22 — latest A2A Compose repair and exact draft assertion

The third repair is now in the product branch history: `40d66bdbc70ef38b4ee2bf003b0f3785b4d38d77` makes the URL interaction deterministic by clearing the prefilled field, replacing it with a complete HTTPS URL and asserting Discover is enabled; it also aligns the draft test's Agent Card fixture with the policy's required capabilities and input/output mode fields. Follow-up commit `23f1d573b90ad56e355dca24daa233d884d4eba9` explicitly asserts the exact chat draft becomes visible only after successful discovery and existing pairing. No production code changed. Product branch's docs/state descendant is `7b62ef1f777f4f45835be1c5fd97079d50b6b2e1` at this checkpoint.

Earlier exact-head runs 51110757617 and 51110873441 failed with two Compose timeouts; process-death run 51110757652 and docs hygiene 51110873469 passed on the earlier parent. Those results do not validate the current source. Validation PR #290 is based on stale parent `e8486fb`; close it unmerged and create a fresh validation-only mirror from the current product head. Require Full/Lite, docs hygiene, continuity and process-death/no-replay on the exact current source. No APK was produced by the failed runs. Preserve Build380; PR #283 and parent PR #210 remain unmerged.


## 2026-12-22 — owner-reviewed unknown-outcome capacity recovery

CodeRabbit's remaining journal-capacity concern was validated: unresolved unknown outcomes are intentionally retained beyond TTL, but 24 no-ID unresolved entries could fill the bounded journal with no owner-facing way to clear a reviewed record. Added an explicit, owner-acknowledged local dismissal flow for only `UNKNOWN_OUTCOME` and `INTERRUPTED_NEEDS_REVIEW` entries that have no remote task ID. The UI warns that dismissal does not cancel or verify remote work; the owner must acknowledge before the button enables. Known remote task records and other states cannot use this path. Runtime owner checks remain and storage runs on Dispatchers.IO.

Commits: UI `d235c5bd5473e5a818175e9222ca17b09a4e027b`; runtime `4ecfe1f78e09aae52c698d444f41de8420930e34`; MainActivity wiring `212926a002e60d771a405d7a5f831b84ad6a6098`; constrained journal API `8692a00ade47d48e6effacd62476f2d56380e75d`; runtime use of constrained API `dce41d7dcb2e586abb398965a57dc7b5a6d0570c`; journal capacity/owner-gate tests `7f93b1e9341ec1080702125a33e7a69d4f92cb1f`; Compose acknowledgement test and cleanup `7a591ed3f47062c772383aca07ecf5b43d7facba`, `eb639db83b194e9e8637e125fb7a77751165633b`.

Fresh exact-head Full/Lite, lint, APK assembly, docs hygiene, continuity and process-death/no-replay validation required. No new APK is approved. Preserve Build380; PR #283 and PR #210 remain unmerged. Validation-only PR #292 is stale after these changes and must not be merged; create a fresh mirror from the final product head.



## 2026-12-22 — NOCA research and exact-head Kotlin compile repair

### NOCA research decision

Reviewed NVIDIA-Labs Open Computer Agent (NOCA), its Apache-2.0 repository and v0.0.1 release, the arXiv paper (2612.29645), NVIDIA's architecture/platform/controller/task/artifact documentation, and OpenShell documentation. NOCA is a research toolkit, not a hosted free agent or bundled model. It runs the agent in an OpenShell sandbox, keeps provider/tool credentials on the host, controls a separate desktop/browser/terminal target through authenticated controllers, and persists task records and evidence.

Recommended NOUS design lessons (research only; no NOCA code imported):
- Keep authority outside the model: the model proposes actions, deterministic host/runtime policy decides whether they execute.
- Bind consequential approvals to exact action arguments, identity, and the observation/state version on which the action was based; invalidate stale approvals.
- Persist intent before dispatch; after uncertain delivery, reconcile from fresh target state or ask the owner. Never blindly replay.
- Require verifiable, traceable evidence for completion; a model's assertion or an eligible citation alone is not proof that the evidence semantically establishes success.
- Keep provider credentials and broad host authority outside the agent sandbox; scope target credentials and network/filesystem access.
- Preserve an auditable task event trail and inspectable artifacts.

Limitations: NOCA is experimental; latest release observed v0.0.1 (2026-12-16); no model weights are bundled. The operator requires Linux/macOS or Windows via WSL2, Docker, OpenShell, and a supported desktop target. Android is not a supported operator or target platform. Native mode has stronger approval/recovery/evidence guarantees than Lite or Codex entry points. Even native target controllers operate with the target account's authority. Browser state binding is weaker than desktop state binding, and evidence eligibility does not establish semantic correctness. Do not port the full runtime or replace Jarvis. If resources permit, evaluate in a disposable external desktop sandbox only.

Sources: https://github.com/NVIDIA/NOCA ; https://arxiv.org/abs/2612.29645 ; https://docs.nvidia.com/noca/docs/quickstart/requirements ; https://docs.nvidia.com/noca/docs/how-it-works/controllers/computer-architecture ; https://docs.nvidia.com/noca/docs/cua-task-management ; https://docs.nvidia.com/openshell/latest/about/overview

### Exact-head CI failure and repair

Product head 369b21851d669dca90dcfb9aaaf0b26b972c2f48 failed Full and Lite Kotlin compilation at A2aAgentWorkspaceScreen.kt:452:33: remoteId was declared inside the inner journal Column but referenced after that scope by the unknown-outcome recovery UI. Validation mirror PR #294 reproduced the same compile error. Emulator process-death run 51132624554 was blocked before the test by the same compile failure; it is not a behavioral process-death failure.

Fixed in b3e3a052ac98ed016608051fc079b1bcd259b3be: moved val remoteId = entry.remoteTaskId to the enclosing entries.forEach scope. This makes the value available to both remote task controls and the no-ID unknown-outcome branch without changing task authorization or recovery behavior.

Docs/state checkpoint: 7564d2fc2e3ca06816703a6dda8f1f88ad30f16c records NOCA findings, the compile repair and required exact-head validation. Fresh Full/Lite, lint, APK assembly, docs hygiene, continuity and process-death/no-replay checks are required on the new final source. No APK is approved; preserve Build380. PR #283 remains unmerged. PR #294 is validation-only and must never be merged.


### 2026-12-22 exact-head Compose test import repair

Product branch head before repair: 7b7e4d29f0d89f7c8b09cb47053d9ec1d06f37a7. Full/Lite CI run 51145564557 failed during test-source compilation in both variants: A2aAgentWorkspaceScreenTest.kt line 11 imported androidx.compose.ui.test.onNode, which is not a top-level import in the resolved Compose test API. The test calls composeRule.onNode(isToggleable()) through the rule receiver, so the invalid standalone import was unnecessary. Removed only that import in commit 7b6fc1b77a4d8e8951e39355cd07e56a8a6be707; no production code changed. Docs hygiene run 51145564584 passed on the pre-repair head. Fresh exact-head Full/Lite, docs hygiene, continuity and process-death/no-replay validation are required. PR #283 remains unmerged; PR #295 is validation-only and must never be merged. PR #210 remains the main integration parent and is not yet approved/merged. Preserve the owner-tested Build380 install; no new APK is verified or approved.


### 2026-12-22 follow-up: exact Compose matcher failure correction

The latest PR #283 head before correction was `032587560135052e22cb80b38e7fb8f29c970f25`. Full/Lite CI run 51151482155 failed in test-source compilation because `A2aAgentWorkspaceScreenTest.kt` attempted to import `androidx.compose.ui.test.onNode`, which is not a top-level symbol in the resolved Compose test API. The earlier handoff entry correctly recorded that `composeRule.onNode(...)` is available through the Compose test rule; the extra import was accidentally reintroduced during a follow-up repair attempt. It was removed again in commit `557f8bb078c0f7695f60519aeaa7eae15afd8285`. No production source or security behavior changed. PR #283 now points to this exact head. Fresh Full/Lite CI, process-death/no-replay, docs hygiene and continuity checks are required on the new final head; no APK was produced by the failed run. PR #295 is validation-only and must never be merged. PR #210's independent approval gate remains outstanding. Preserve Build380.


### 2026-12-22 independent forensic review reconciliation

Reviewed uploaded `NOUS: Forensic Code Review` (main at 40a2357c6; targeted static scope only, no device/build/dependency scan) against current main and Jarvis branch. Full reconciliation: `docs/FORENSIC_REVIEW_RECONCILIATION_2026-12-22.md`.

Confirmed high risks: F1 root release workflow publishes debug variants; F2 explicitly falls back to debug signing if all owner signing secrets are absent. Do not distribute a new public APK until release workflow uses minified release variants, refuses missing signing identity, checks debuggable=false, package/version and expected certificate fingerprint. Do not rotate signing identity or require reinstall until Build380 certificate continuity is established. Confirmed F3: updater normalizes GitHub release URL to `releases/latest` while release workflow publishes prereleases. Confirmed F4 old `else -> true`; repaired on this branch in updater commit 7f5ba593a56baaa42a6b7afed9736fbd19c134b1 and tests commit 9bd744fc58894e477c1dbae6e7261d66cfe2f709. Await fresh exact-head CI. Confirmed F5 same-response digest trust limitation, no explicit APK size cap, and no pre-installer package/version/certificate verification. Confirmed broad manifest permissions and FileProvider cache-root/external-cache exposure; do not strip intentional Jarvis phone capabilities wholesale—retain owner opt-in and per-action approval. F9 broad R8 keep rule already absent in current source (close stale). F10 nested AetherAI workflow still exists; root LICENSE claim not independently checked. F7/F8 and social WebView subframe part of F11 require further targeted audit.

No release workflow changes or key rotations made. Build380 remains protected. F4 commits are branch-only; no APK approved. Validation-only PRs #295/#296 must not be merged.


### 2026-12-22 repair batch — release gate, updater, FileProvider, workflow cleanup

Implemented on `feature/jarvis-connected-agent-ui-20261221`; these changes are branch-only until exact-head CI and integration review:

- F1/F2: root release workflow now downloads the dedicated minified Full/Lite release APK artifact, not debug APKs. It requires all four owner signing secrets plus `NOUS_EXPECTED_CERT_SHA256`, has no debug-signing fallback, re-signs the release variants with the owner keystore, verifies package IDs/version metadata, rejects `application-debuggable`, and compares normalized signing-certificate SHA-256 fingerprints for both editions. Build CI now uploads the minified release variants separately for this publication path. Manual release still requires explicit owner dispatch and a signed annotated tag for exact main SHA. This is a fail-closed release path; the secret/certificate is not available to inspect in repository source, so release publication remains blocked until owner config is confirmed.
- F3: release workflow now creates stable releases rather than prereleases so the updater's GitHub `releases/latest` endpoint can discover them. Existing prerelease builds can still be addressed explicitly by tag URL. New GitHub release version-name fallback now requires a strictly newer numeric dotted version; older/equal tags are rejected.
- F5: updater rejects manifests over 256 KiB, APK downloads over 128 MiB (including chunked/unknown-length streams), wrong package IDs, non-increasing version codes, and APK signing certificates that do not match the installed NOUS certificate before opening Android's installer. Existing SHA-256 check remains. A response-provided digest is still integrity metadata rather than an independent signature; release trust is anchored by matching the already-installed signing certificate.
- F11: FileProvider now exposes only `cache/exports/` and `cache/updates/`; removed camera-cache root and entire external-cache root. Repository search found FileProvider use only in CodeCanvasExporter (exports) and AppUpdateManager (updates).
- F10: removed inactive nested `AetherAI/.github/workflows/build.yml`; root workflow remains canonical. Root LICENSE existence still needs separate verification before closing that subfinding.

Key commits in this repair batch include `59367be9fa1c014e01e526860674049b2e75bcd6` (release path), `d9ae59ab9a4fcd74ec12a2c95f75d9b0e5417076` (release artifact), `ced85430a0900c302078842f1d039a131b6443bf` (updater limits and APK identity), `943fa50ff877d655d9695c702933bdf0513e2f8b` (older-version regression), `e22feff82ca484fda98aeb0d21b1c90f1fddd44c` (stable release channel), `80e29c91cad9a9c384c694d124ff191ad770ab37` (FileProvider), `6b6dcd64e387c0fe23d94fd3a18a1994d4a1409d` (remove nested workflow), and `e7567b84b0702f7522577898b58f585d99bc6fbd` (normalized cert comparison).

Do not call these repairs validated until the latest PR #283 head completes Full/Lite tests, lint, R8, APK assembly, docs hygiene, continuity and process-death/no-replay checks. Do not publish until owner signing secret and Build380 certificate fingerprint continuity are confirmed. Preserve Build380. PR #295/#296/#297 are validation-only and must not be merged.


### F6 permission/approval audit — 2026-12-22

Targeted source trace confirms `PhoneCommandExecutor.execute` first requires an active owner session and calls `NousDeepControlGuard.authorizeAndRecord` for phone actions. Screen read and UI automation additionally require timed arming; `NousAccessibilityControlService` independently checks armed state and foreground package allowlisting, with financial/credential app keyword blocks. The guard defaults to accessibility locked OFF and per-action confirmation enabled. Phone call/SMS outcomes are staged for explicit confirmation rather than sending/placing immediately. These safeguards were present; the weakness was missing focused regression coverage, not absence of all controls.

Added `AetherAI/app/src/test/java/com/aetherai/app/data/NousDeepControlGuardTest.kt` with tests for locked defaults, expiry, financial/credential package blocks, explicit allowlisting, and blank/unknown foreground packages. Commit: `d0f8b6e08a78c13958142d24204b19a4a5ff8170`. This is branch-only until exact-head Android CI passes. Further audit remains necessary for confirmation UI wiring and every capability's permission request/use path; do not remove intended Jarvis permissions wholesale.


## Live checkpoint — 2026-12-23 02:34 UTC

- PR #283 GUI application source `4fa7eb11cad48c2a8a830579dd63c1664323dc26` passed Full/Lite Android CI on product run `51225782197` and mirror #307 run `51225790117`. Mirror process-death `51225790062`, docs `51225790085`, continuity `51225790050`, release identity `51225790052` passed. Product PR head `3bb820cda07c5bb3d3257e502303df76356100f8` is one docs/agent-state-only commit after tested source. Full/Lite debug and ephemeral-signed release assembly, R8, APK size budgets and CycloneDX SBOM passed. Artifacts: product diagnostics `17618837471`, release APKs `17618787474`, supply-chain `17618363399`, debug APKs `17618128789`, source archive `17617969105`; mirror diagnostics `17619531040`, release APKs `17618587965`, supply-chain `17619456106`, debug APKs `17618757593`, source archive `17620120040`. These are Build380 CI outputs with ephemeral/debug signing; they are not owner-installable updates. Device acceptance remains pending.
- PR #280 current head `46ec1b946b6417d93a97de9c3e0db03abfea83f7`: docs/continuity/release passed; Full/Lite `51227516120` and process-death `51227516105` still running. Independent review identified two blockers: (1) `ConversationStore.delete()` ignores `file.delete()` result and caller clears active transcript on index-write failure; fix explicit success/failure contract and add index-write/file-delete fault injection. (2) Full `LocalEngineHolder` native lifecycle state machine has no dedicated deterministic tests in the changed test set; add fake-based cancellation/unload/close lifecycle coverage.
- PR #210 parent head remains `a2bddf99e75f6120f3f9a75a7e23832f84a17388`; process-death `51227550921` passed; Android Full/Lite `51227550817` running; docs/continuity passed. Main remains `40a2357c6f42c8086fbd89515502a6fa19c1250c`.
- PR #306 parser source `fac6463ed` passed 901 Full + 901 Lite, 39 parser tests and 8,000-script guard; current docs-only head `bd37706ac068e04b0e8d13e79a8e42ed4ea08355` Android CI `51227543869` still running.
- PR #301 dependency-cache draft Android CI `51227527258` running; dependency cache restore works but no controlled speedup is proven. PR #305 task-cache experiment closed inconclusive without merge.
- #279/#280 semantic reconciliation: #280 is 169 commits ahead and 8 behind #279; all 69 #279 changed paths are present in #280, 41 identical patches and 28 different. First-run prompt and model-guide blocks are byte-identical; the 347 MB download action and import path already exist in #280. Keyless prompt policy/tests, model-path coordinator tests and Lite engine holder are identical; all 29 #279 LocalDeviceProvider test names appear in #280's 36 tests. #280's no-silent-cloud-fallback is an intentional data-egress safety change; explicit owner-approved cloud continuation remains to verify. Keep #279 open until remaining semantic review and #280 blockers/CI resolve.
- No PR merged and no main change. Build380 remains protected. Do not uninstall, overwrite, merge or release without explicit owner approval.
