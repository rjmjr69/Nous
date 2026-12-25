# Live NOUS checkpoint — 2026-12-23 22:15 UTC

## PR #280 Build395 — exact-head gates passed
- Head `f83cee1aa13b1cd71317337ec2f036efa30bb9b3`, base main; 519 ahead / 0 behind.
- Android Full/Lite run `51444663711`, job `158970634887`: **SUCCESS**. Full 1,017 tests, Lite 1,008 tests; zero failures.
- Process-death/no-replay run `51444663701`, job `158970634270`: **SUCCESS**.
- Android Lint, R8, Full/Lite APK assembly, size budgets, CycloneDX SBOM (316 components) and OSV scan step passed.
- Build metadata: versionName `1.10.341`, versionCode `395`; debug package IDs `com.aetherai.app.test` and `com.aetherai.app.lite.test`.
- Full APK 31,619,122 bytes, SHA-256 `baa467592175cfaeb2ac3390f2f0c7d10108c61bd945065a76a23cd34a8bcec5`.
- Lite APK 11,020,934 bytes, SHA-256 `a63cc00de36f47704d06f24bc86c1e67a885652eb8dfe33f0bf0769da3cacf21`.
- APK bundle artifact `17710944650`, archive SHA-256 `5c3b9cecfd58fdfe761d433e574c3a7efe5add4a9403a8b249c7f99407994e7e`; diagnostics `17709984755`; supply-chain artifact `17710274201` (316 SBOM components).
- Both APKs are Android Debug signed (certificate SHA-256 `72c920efdbe52b4dc5a0f33046b6532399a78b9357acfef994be943b724a5e08`). Build evidence says `DEBUG_TEST_ONLY`, `releaseSigned=false`, and attestations deferred until release. Not owner-signed releases or Build380 replacements.
- Docs hygiene `51444663681`, continuity `51444663639`, release validation `51444663679` passed. Fresh independent review remains pending.

## Selective integration analysis against parent #210
Parent head is `66d30a9026df3a403ed6bf80ff65070e03e81fbc` (655 ahead / 0 behind main). Build395 and parent diverge substantially; do not merge #280 wholesale.
Verified already present in parent: Full/Lite LocalEngineHolder lifecycle seam, ConversationStore canonical UUID/delete-tombstone changes, FreeAI device-auth hardening, SecureKeyVault behavior, OpenRouter free quota manager, ConversationSwitchCoordinator, and most updater/GeminiNano/provider routing changes. Parent versions of AppUpdateManager, GeminiNanoProvider, AiProvider and OpenRouterChatToolLoopCoordinator are newer than #280 and must be preserved.
Remaining Build395 improvement identified for selective port: iterative bounded scanning for long quoted credential/cookie values in `DiagnosticExportRedactor.kt`, with its regression test. The dynamic debug package-ID process-death harness has now been ported separately into #210 and #283. Port only relevant missing tests/docs after review.

## Other lanes
- **PR #210:** head `66d30a9026df3a403ed6bf80ff65070e03e81fbc`; Full/Lite `51449771225` and process-death `51449771243` are running after harness fix. Docs/continuity/release passed.
- **PR #283:** head `72ab7567284d49b92abeca9f4668f6ac689d54dc`; previous process-death failure on `4ee5460` was caused by hard-coded release package ID. Dynamic debug ID harness is now present; fresh Android `51449924217` and process-death `51449924222` are pending.
- **PR #306:** Full/Lite passed on code/test head `2eb875ff1dd2c64c54dc685b03ab7e4968aad6f9`; final docs head `269a8ebec61ec87aba8c5a65cd280515603eee74`. Independent review pending.
- **PR #307:** validation-only mirror at `72ab7567284d49b92abeca9f4668f6ac689d54dc`; **DO NOT MERGE**.


---

# Build395 exact-head validation complete — 2026-12-23

**PR #280:** `fix/build395-review-findings`
**Latest PR head:** `d0bdf294a97889f8c098d245c48c663edfcd8f9f`
**Latest code/test checkpoint:** `702b9feb2df4570cacf06535841ebd267fc9e2c6` (later commits through `d0bdf294` are documentation/state synchronization).
**Base:** main `40a2357c6f42c8086fbd89515502a6fa19c1250c`; **514 ahead / 0 behind**.

## Exact-head evidence

- Android Full/Lite tests, lint, R8, APK size, SBOM/OSV: run `51434404956`, job `158935342411` — **passed**.
- Process-death/no-replay: run `51434404921`, job `158935341977` — **passed**.
- Docs hygiene: run `51434404952`, job `158935342345` — **passed**.
- Agent continuity: run `51434404940`, job `158935342005` — **passed**.
- Release workflow validation: run `51434405033`, job `158935343647` — **passed**.
- Full/Lite debug APK artifact: `17707760296` (31 MB); diagnostics `17707545663`; source archive `17706652171`; supply-chain evidence `17705279171`.

The APK artifact is CI debug/test output, not owner-signed production output and not physical-device acceptance. Build380/381 remain protected.

## Remaining gates

- Fresh independent review of exact head `d0bdf294`.
- PR #210 remains the integration parent. Do not merge #280 directly to main. Once #210 passes its own exact-head gates and review, selectively reconcile #280 into the approved integration path; do not wholesale merge the divergent histories.

**Next action:** continue #283 GUI and #306 parser work in parallel while PR #210 validation completes; then perform file-level selective Build395 integration into #210. Keep Build380 untouched.

---

# Build395 review follow-up — 2026-12-23

**PR #280** · `fix/build395-review-findings` · code/test checkpoint `6fa9bbee2d3c4110a06a6c65bb073ca67c688049`
**Base:** `main` at `40a2357c6f42c8086fbd89515502a6fa19c1250c` · **ahead/behind:** 505 / 0
**Status:** targeted review fixes committed; exact-head validation is running. PR #280 remains blocked from standalone merge because PR #210 is the required Build380/Jarvis integration parent.

## Review findings and changes

1. **Late model rollback race — fixed.** `rejectModelActivationAndRestorePrevious()` now requires the candidate's pending/rejected marker to still exist. It no longer synthesizes a new rejection marker after startup recovery or acceptance has consumed the marker. Added regressions for late cancellation after recovery and late cancellation after acceptance with backup cleanup interrupted.
2. **Preview updater package mismatch — fixed.** Release preview assets are explicitly named `NOUS-Full-Test-...` / `NOUS-Lite-Test-...`. The updater matches test assets only to installed `.test` packages, and production packages cannot select those preview assets. Before opening Android's installer, the downloaded APK package identity must exactly match the installed application ID; an unreadable or mismatched APK is deleted and rejected.
3. **Conversation resurrection finding — verified already fixed in current source.** `ConversationStore` tombstones deleted IDs for the store lifetime, rejects stale saves for tombstoned IDs, and has a regression that saves, deletes, then attempts a stale save and confirms file/index/load/search remain absent. No duplicate change was made.
4. **CI acceptance contract — corrected.** The source-contract test expected the old updater test method name after the test was renamed for test-variant isolation. Updated it to assert the new updater tests, package-identity check, test-only release asset names, rollback guard and deleted-ID tombstone coverage.

## Commits

- `102e09811f18677b2f8d9c0f3534190ed56f1345` — prevent late rollback from rejecting restored model
- `0dc0a4e78d8b20c221c4da3f6a0447d0c8d02c7d` — late rollback/accepted-model regression tests
- `bdfbf26ea02b049ee7882e0cc7acf4b94f01327b` — updater test-variant and package-identity enforcement
- `98100ac953e9dc8779cb9e574e227b71b88a2efc` — updater regression tests
- `0cb91f897a5f9cc785753e530175280d84b0cf3c` — test-preview release asset naming
- `6fa9bbee2d3c4110a06a6c65bb073ca67c688049` — update CI acceptance contract for the new safeguards

## Exact-head checks on `6fa9bbee2d3c4110a06a6c65bb073ca67c688049`

- Docs hygiene `51425324685`, job `158904082116`: passed.
- Agent continuity `51425324705`, job `158904081921`: passed.
- Release workflow validation `51425324723`, job `158904082186`: running.
- Android Full/Lite `51425324682`, job `158904082496`: running.
- Process-death/no-replay `51425324733`, job `158904132773`: running.

The preceding Android run `51425081604` on `0cb91f8` failed before Gradle compilation because the Python acceptance contract still expected the old test method name. The exact assertion was updated in `6fa9bbee`; that failure is superseded and is not evidence of a Kotlin test or APK failure. Do not carry earlier green checks forward to a different head.

No merge, owner-signed APK, or physical-device acceptance is claimed. Preserve Build380/381 and keep PR #280 separate until PR #210 completes its exact-head validation/review and the approved selective integration route is ready.

---

# Build395 UUID canonicalization follow-up — 2026-12-23

The final privacy review found imported UUIDs were validated after trimming but could retain uppercase or surrounding whitespace when reserved, while index/file checks were case-sensitive. The restore path now canonicalizes imported UUIDs using Locale.ROOT, checks collisions against indexed/allocated/tombstoned IDs case-insensitively, and consults the owner-data gate before reading the index. Added a regression for uppercase/whitespace input and case-insensitive collision. Source/test checkpoint `a7b0f8c894b628b045e935e6482cdff1f28dd64c`. All earlier runs on `1e464fade4223ec260fa0616d83a7ca1c3b3b59b` are superseded; rerun exact-head gates. See [Build395 remediation](BUILD395_REVIEW_REMEDIATION_2026-12-22.md).

---

# Build395 restore fixture follow-up — 2026-12-23

PR #280's first post-restore-fix CI run `51224248657` reached 995 Full tests and failed one assertion because the existing duplicate fixture called `store.save(randomId, ...)` without first reserving that UUID. The production guard correctly rejected it. The new explicit-restore-after-delete regression passed. The fixture now calls `store.newId(duplicateId)` before save (test-only correction commit `094c6aafc198fdcc7a535a5265fc72620e17eba1`). Docs hygiene `51224248823`, continuity `51224248900` and release identity `51224248916` passed; process-death `51224248776` is still in progress. Rerun exact-head Full/Lite and all gates after syncing this fix. See [Build395 remediation](BUILD395_REVIEW_REMEDIATION_2026-12-22.md).

---

# Build395 deletion and backup-restore repair — 2026-12-23

**PR #280 branch:** `fix/build395-review-findings`  
**Code/test checkpoint:** `5375af16859c99f9e963e2f8e85f7899911459db`  
**Changelog checkpoint:** `fb6cc7c7c5820932606a1c841e8fe974549bacf5`  
**Remediation ledger checkpoint:** `2cf7b952552210e0e86c9bb32f8aeacb0bd8d5e1`

The deleted-transcript race repair now blocks stale queued saves and tombstones deleted IDs. The first test run surfaced a backup-restore compatibility issue because explicit restore passed an imported UUID directly to save without allocating it. This is now fixed by `newId(preferredId)`: valid backup IDs are explicitly reserved only when not indexed, allocated, or tombstoned; deleted UUIDs are remapped to a fresh ID. Regression tests cover both stale-save prevention and explicit restore after deletion.

**Next:** refresh the PR head, sync this handoff/ledger, then run exact-head Full/Lite unit tests, lint, R8/APK assembly and size, process-death/no-replay, docs hygiene, continuity and release workflow identity. Do not claim success until all required checks pass. PR #280 remains blocked from standalone merge to main pending PR #210 integration and independent approval. Build380/381 remain untouched.

---

# Current Build395 deleted-conversation integrity checkpoint — 2026-12-23

**PR #280:** `fix/build395-review-findings`, code/test checkpoint `855f0eb4f0259912e4a8bbcd56e0cc8a21c6143a`. A focused repair now makes deletion authoritative for the lifetime of the ConversationStore instance: IDs are writable when already indexed or issued by `newId()`; deleted IDs are tombstoned; save/load/list/search/rename are serialized or filtered; and regression tests cover stale-save resurrection plus fresh-ID creation. Full details: [BUILD395_REVIEW_REMEDIATION_2026-12-22.md](BUILD395_REVIEW_REMEDIATION_2026-12-22.md).

**Validation:** earlier Actions attempts from intermediate repair commits are superseded. Fresh exact-head Full/Lite, lint, R8/APK assembly/size, process-death/no-replay, docs hygiene, continuity and release-workflow identity are required after this documentation checkpoint. Do not claim the fix validated until those runs finish successfully.

**Integration gate:** PR #280 remains blocked from standalone merge to main. Preserve PR #210's Build380/Jarvis integration prerequisite and independent review. Build380/381 are untouched; debug CI APKs are not install recommendations.

---

# Current Build395 activation-marker checkpoint — 2026-12-23

**PR #280:** latest source/test fixes are committed on `fix/build395-review-findings`. The previous validation mirror #304 run `51206683614` reached Full unit tests and reported six failures in `LocalDeviceProviderTest`. Root cause: `android.system.Os.rename` did not replace an existing marker in the Robolectric test environment as expected, leaving the pending marker unchanged. Additionally, `markModelActivationRejected` ignored the writer's Boolean result and could report success without a rejection marker. The correction uses synced temp files plus Java NIO `Files.move(ATOMIC_MOVE, REPLACE_EXISTING)` and propagates marker-write failure. Added regression tests cover unreadable markers and failed publication. Details: [BUILD395_REVIEW_REMEDIATION_2026-12-22.md](BUILD395_REVIEW_REMEDIATION_2026-12-22.md).

**Validation:** PR #304 run `51206683614` is failed on the previous head; six tests failed. Process-death run `51206683653` was still running on that previous head. The corrected code has not yet been validated. Fresh exact-head Full/Lite, lint, R8, APK assembly/size, SBOM/OSV, process-death/model-promotion recovery, docs hygiene and continuity are pending. Prior green run `50868008886` is stale. Fresh CodeRabbit review remains pending; 8 prior inline threads remain unresolved and no approval is recorded.

**Integration prerequisite:** PR #210 current head `db800de067c2780aba269f62aed76cf743331ddf` has exact-head Android CI `50910356511`, process-death `50910356546`, docs `50910362618`, continuity `50910356638` all successful; OSV result empty. Its Build380 artifacts are debug-only, not an install candidate. Independent human approval remains outstanding. PR #280 must not merge directly to main; after PR #210 owner approval, selectively port/rebase Build395 into the integration path and validate combined source.

**Preservation:** keep the owner's working Build380 installation and signing identity intact. Do not install unverified APKs.

**Next action:** refresh validation PR #304 with the latest marker writer and tests, then rerun exact-head validation.

---

# Current Build395 validation checkpoint — 2026-12-23

**PR #280:** `fix/build395-review-findings`; latest source repair commit `e08802b9e785252708f19e73b6f2b5b8392ca61a`. The previous exact-head validation mirror #304 failed before tests: Android CI `51204961810` reported two Kotlin nullable-to-non-null assignment errors in `MainActivity.kt` lines 10595 and 10636. Process-death `51204961734` booted the emulator but hit the same compile error; it is not an emulator/ADB failure. The two assignments now use `.orEmpty()`. Full details are in [BUILD395_REVIEW_REMEDIATION_2026-12-22.md](BUILD395_REVIEW_REMEDIATION_2026-12-22.md).

**Validation:** No unit tests or APK assembly ran on the failed #304 attempt. The previous green PR #280 run `50868008886` targeted old source head `4315703fdd0dd0204d2d52104e506b71086b0861`. The corrected source must receive fresh exact-head Full/Lite, lint, R8, APK assembly/size, SBOM/OSV, process-death/model-promotion recovery, docs hygiene and continuity results. Fresh CodeRabbit review remains requested; previous state was 16/24 inline threads resolved, 8 unresolved, no approval.

**Integration prerequisite:** PR #210 current head `db800de067c2780aba269f62aed76cf743331ddf` has exact-head Android CI `50910356511`, process-death `50910356546`, docs `50910362618`, continuity `50910356638` all successful, and OSV results empty. Build380 artifacts are `DEBUG_TEST_ONLY` and `releaseSigned=false`. Independent human approval remains outstanding. PR #280 must not merge directly to main; after PR #210's owner approval and integration, selectively port/rebase and validate Build395 on that path.

**Preservation:** keep the owner's working Build380 installation and signing identity intact. Do not install any unverified APK.

**Next action:** refresh validation PR #304 to the corrected product source and ledger, rerun exact-head gates, then resolve review findings only after fresh review.

---

# Current Build395 remediation checkpoint — 2026-12-23

**PR #280:** branch `fix/build395-review-findings`; source repairs through `b9704e9ce3d037d85ceefc784020671fb1bc18a4`; documentation checkpoint `574a5a9122ab526d26e49266212954982e0e9e26`. No merge or install approval.

**Review fixes committed:** explicit host-runtime-context provenance for Gemini Nano; atomic model activation markers; correct first-install rollback failure semantics; existing starter reused only when it is already accepted; repeated setup no longer rejects an accepted starter; accurate UI messages when a reused accepted model is retained after a failed recheck; code-export cache-write failure handling; external GUI review input policy excludes screenshots. Regression tests cover retained assistant context and atomic marker replacement/reused model metadata. Full details: [BUILD395_REVIEW_REMEDIATION_2026-12-22.md](BUILD395_REVIEW_REMEDIATION_2026-12-22.md).

**Validation:** prior green Android CI run `50868008886` targeted old head `4315703fdd0dd0204d2d52104e506b71086b0861`. It does not validate these changes. Exact-head Full/Lite, lint, R8, APK assembly/size, SBOM/OSV, process-death/model-promotion recovery, docs hygiene and continuity remain PENDING. Fresh CodeRabbit review was requested; previous review had 8 unresolved inline threads and no approval. Do not resolve them until the fresh review and exact-head checks confirm the fixes.

**Integration prerequisite:** PR #210 current head remains `db800de067c2780aba269f62aed76cf743331ddf`; independent human approval remains outstanding. PR #280 must not merge directly to main as a standalone candidate. Keep Build395 separate until PR #210's Build380/Jarvis integration completes exact-head validation and independent review; then selectively port/rebase and validate the combined integration head.

**Preservation:** keep the owner-tested Build380 installation and signing identity intact. Do not uninstall, overwrite or install an unverified debug artifact.

**Next action:** create a DO NOT MERGE main-targeted validation mirror from the final PR #280 source and documentation checkpoint; inspect all checks and artifact evidence; obtain fresh independent review; then follow the PR #210 integration gate.

---

# Current Build395 review-remediation checkpoint — 2026-12-23 00:01 UTC

**PR #280:** `fix/build395-review-findings`; source fixes committed through `f8a3f9389e68ab95dcf7b1527ea889de2c1b4298`; review-remediation document `472dccc50e364413dffe204747dc864623ed1580`; external-review input policy correction `391beb265079266764d359254c8983c1d9645bbe`. Branch-only; no merge or install approval.

**Review remediation committed:** Gemini Nano now distinguishes host-authored runtime context from retained assistant replies; model activation markers use synced atomic same-directory rename; first-install rollback no longer treats a failed candidate deletion as success; repeated setup records whether the existing accepted starter was reused and avoids rejecting that accepted model; code export catches cache-write failures and cleans partial files; FreeAI GUI-review instructions now prohibit screenshots in accordance with the external data policy. Regression tests cover runtime-context provenance and marker replacement/reused-model state. Full details: [BUILD395_REVIEW_REMEDIATION_2026-12-22.md](BUILD395_REVIEW_REMEDIATION_2026-12-22.md).

**Validation:** Previous PR #280 green run `50868008886` targeted older head `4315703fdd0dd0204d2d52104e506b71086b0861`; it does not validate this repair batch. Exact-head Full/Lite, lint, R8, APK assembly/size, SBOM/OSV, process-death/model-promotion recovery, docs hygiene and continuity remain PENDING. Fresh independent review is required; do not resolve outstanding review threads until a new review confirms the fixes.

**Integration prerequisite:** PR #210 current head is `db800de067c2780aba269f62aed76cf743331ddf`; its prior green checks targeted an older head and independent human approval remains outstanding. PR #280 must not merge directly to main as a standalone candidate. Keep Build395 separate until PR #210's Build380/Jarvis integration completes exact-head validation and independent review; then selectively port/rebase and validate the combined integration head.

**Preservation:** Keep the owner-tested Build380 installation and signing identity intact. Do not uninstall, overwrite, or install an unverified debug artifact.

**Next action:** Trigger exact-head validation for PR #280's final ledger head, inspect all tests and artifact evidence, resolve remaining review threads only after fresh review, and preserve the PR #210 integration prerequisite.

---

## 2026-12-21 — PR #279 crash-safe promotion ported into PR #280

The latest consolidated Build395 source head is d7cf1455e533448eaa304bcf60fb5b73d8971985 (documentation ledger after code checkpoint de377a56a65ec33f7933ebdab66440040acf0e4d). The branch comparison showed PR #279 had a newer model-promotion transaction that PR #280 had not inherited. Its essential state machine has now been ported and adapted:
- Write a pending marker with previous/no-previous state before either rename.
- Retain the prior accepted model until runtime smoke inference succeeds.
- Recover marker-only and backup-file states after process death.
- Never restore a rejected candidate as a known-good model.
- Remove the rejection marker before consuming the backup, so interrupted rollback remains recoverable.
- Require the exact candidate's final activation-rejected marker for the one-time smoke resolver; normal routing still excludes it.
- Added regression tests for interruption before rename, no-previous recovery, retained backup, rejected candidate replacement, and exact candidate resolution.

PR #280 already contains the OpenRouter free-router alias quota guard. PR #279 will remain open until the exact-head candidate validates and is merged. Previous CI is stale for this source head.

---

## 2026-12-21 — Final review-repair source checkpoint

Latest code checkpoint: '0751b1896113d83baccb52974de49814cecf6d1c'.
- Added lifecycle-safe code export: only a temporary cache-file path is saved across Activity recreation, not a potentially large code payload; cancellation or completion removes the temporary file.
- Earlier corrections in this candidate cover exact pending-model smoke inference and rollback, cancellation-safe model promotion, Gemini Nano runtime-context preservation, no automatic cloud failover for unsupported on-device capability, local-model Free Only compatibility, Full/Lite/test Penpot callbacks, FreeAI authorization ownership and intermediate provenance, updater version suffixes, JSON Authorization redaction, tool-trace continuation, and exact inventory matching.
- NOCA remains explicitly excluded. General action-safety lessons are documented for native NOUS implementation only.

Exact-head CI must run on the final documentation/ledger head. No merge, release-signed APK, or Galaxy S23 acceptance is claimed until independently verified.

---

## 2026-12-21 — Build395 review repair checkpoint

Source head: '46fdd6321f3ef8eece45f3cd51cca11ea3b56fe4'. Additional code repairs now include:
- Preserve leading runtime weather/location/document/web/skill/continuation context in a bounded, explicitly untrusted context block for Gemini Nano, while keeping ML Kit conversation contents USER-first.
- Stop automatic cloud failover when Gemini Nano or local-device inference cannot support a capability; retain configured fallback for quota/provider availability errors. Settings now disclose that backups receive conversation/context.
- Treat all local-device model IDs as Free Only eligible because they execute locally; this preserves legacy saved selections such as 'gemma-3-1b-it'.
- Resolve Penpot OAuth callbacks against the installed BuildConfig.APPLICATION_ID for Full, Lite, and debug-test variants.
- Cancel FreeAI device authorization when its settings surface is disposed and verify the coroutine remains active before persisting a returned credential.
- Preserve actual provider/model/request metadata on intermediate SSE text chunks, so interrupted FreeAI streams retain available provenance.
- Normalize updater comparison for '-test' and '-lite-test' packages without changing their isolated package identities.
- Redact quoted JSON Authorization values; avoid duplicate tool traces on continuation; anchor local capability-inventory matching to complete questions.
- Harden pending-model rollback and cancellation recovery; the exact-candidate activation smoke test is still the only path allowed to infer against a pending candidate.

**Validation:** Previous exact-head check results are stale. Re-run Full/Lite, process-death, docs hygiene, continuity, release-workflow and supply-chain checks on the final head. Review findings remain open until a fresh independent review confirms the fixes. No merge or device acceptance is claimed.

---

## 2026-12-21 — Exact-candidate smoke-test correction checkpoint

The exact-candidate activation resolver and owner-access rollback correction are committed at `fb9d76ac6c1b133e5a784766988839705d80a895`; the action-safety and continuity documentation is committed at `cb3eed9f58aa59f5c77060cb5b79baf1c5ee3f68`. The candidate-only resolver is available only to the one-time acceptance smoke provider and does not broaden normal local-model routing. All CI evidence from the earlier `4f26e72` head is stale for these commits. The current branch head must receive a fresh Full/Lite, process-death, docs hygiene, continuity and release-workflow validation before merge. The CodeRabbit review still contains other unresolved findings; do not merge yet.

---

# Current policy override — NOUS action safety and external-agent boundary

**Updated 2026-12-21.** Read this before following older handoff entries. NOUS will not integrate NVIDIA NOCA or adopt another computer-agent framework as a runtime. The only retained lessons are documented in `docs/NOUS_ACTION_SAFETY_PRINCIPLES.md`: deterministic authorization, fresh observation-bound actions, durable reconciliation, exact-action approvals, and evidence-gated completion. Implement these within the existing Android-native architecture.

The consolidated Build395 candidate is PR #280, branch `fix/build395-review-findings`. The candidate passed all five checks at prior head `4f26e72c8742244ad2340ca09e0593d1df1e20cd`; that evidence does not validate later commits. A critical smoke-test path issue was fixed at code commit `fb9d76ac6c1b133e5a784766988839705d80a895`: the acceptance smoke test now has a candidate-only resolver for the exact pending artifact, and owner-access loss attempts rollback before exit. The new head and subsequent documentation commit still require exact-head CI and review. Do not merge until all review blockers are resolved.

Preserve Build380 and the existing owner/Free Only/network-consent/signing boundaries. Do not claim Galaxy S23 acceptance or production signing from CI artifacts.

---

## 2026-12-21 — OpenRouter free-router alias quota guard

A final branch-inventory comparison found PR #260's one-commit quota fix was not yet present in the consolidated candidate. Ported it into PR #280: `OpenRouterFreeQuotaManager.isFreeModelId` now treats both `:free` variants and the exact `openrouter/free` alias as free models; request preflight and quota accounting use the same predicate. Added tests proving the alias shares daily exhaustion and the persisted 20-requests-per-minute window with named free variants. Documented the finding in `docs/OPENROUTER_FREE_ROUTER_QUOTA_FIX.md`. PR #260 is now a predecessor to close only after PR #280 merges and exact-main verification passes.

---

## 2026-12-21 — FreeAI downstream privacy disclosure

The FreeAI connection UI now explicitly warns that FreeAI routes prompts to third-party model providers, that providers may receive prompts/outputs and some may retain or use inputs for training, and that users should not send passwords, private keys, sensitive personal information or confidential material without checking the selected provider's terms. This closes the privacy-UX gap identified in the official FreeAI API documentation. The warning is separate from the Free Only billing restriction; free pricing does not imply private processing.

---

## 2026-12-21 — Final Build395 review-remediation checkpoint

- Fixed the exact-head Kotlin compile failure in `ProviderSettingsSection`: `localFallbackEnabled` is now included in `ProviderSettingsBindings`, delegated in the composable, and passed from the owning state.
- Hardened model replacement so a previously rejected candidate is not treated as the known-good rollback file. The stale rejected bytes and marker are removed before replacement; a new starter candidate is marked pending after the previous accepted file is safely backed up and before the new bytes become the target.
- Added a regression test for replacing a rejected candidate without preserving it as the previous model.
- The preceding exact-head run failed compilation at `MainActivity.kt:1553` because the binding was missing. That run is superseded; final-head Full/Lite, process-death, docs hygiene, continuity and release-workflow checks must be verified after this checkpoint.
- PR #280 is the consolidated main-target candidate; PR #279, #276, #245 and #244 are predecessor branches and must not be merged separately. Preserve Build380 and do not claim device acceptance or production signing.

---

## 2026-12-21 — Build395 review remediation stack (PR #280)

**Status:** Source fixes committed; PR #280 is the consolidated main-target candidate, ready for review.  
**Superseded predecessor:** https://github.com/rjmjr69/Nous/pull/279  
**Consolidated main-target PR:** https://github.com/rjmjr69/Nous/pull/280  
**Branch:** `fix/build395-review-findings`  
**Code checkpoint:** `e59c099fd66fbb3dd18b8fe172aac5256210a5c3`  
**Docs checkpoint before ledger commit:** `bc7df83ee06d1f56ae20bf8041a1b23d796db720`

- Addressed verified CodeRabbit findings from the Build394/395 review: quoted JSON Cookie/Set-Cookie redaction, conversation copy truncation, New Chat during active reply, tool trace loss, Lite test package updater detection, release preview package/signing mismatch, Penpot callback variant mismatch, and Freebuff repository-write policy contradiction.
- Also repaired local model recovery ordering, active-model deletion fallback state, starter initialization lease, HTTP cancellation disconnect timing, immediate unload status and a weak conversation persistence test.
- FreeAI Auto JSON/SSE responses now retain the actual served model, provider when supplied, request ID and token usage; the connection UI already surfaces the external-provider privacy warning.
- Starter Qwen3 no-think download is pinned to immutable Hugging Face revision `677c3daa175e7950962460ef052355a7f92e3049`; live redirect/size/SHA metadata matched and the final CDN host is allowlisted. Device runtime smoke acceptance remains pending.
- Penpot metadata branch `penpot-cimd-v3` now advertises four app-variant callbacks (commit `653b0e3fba8057fafa6232756687eace157d9b8b`).
- Added `docs/BUILD395_REVIEW_REMEDIATION.md` with scope, validation state and rollback/acceptance boundaries.
- No external Freebuff repository access was granted; no external coding agent execution is claimed.
- Build380 and `main` remain untouched.

**Parent PR #279 exact-head evidence (SHA `031135d1b861a0047c302d3a08722579df66afeb`):**
- Process-death/no-replay: passed, run `50814393498`.
- Agent continuity: passed, run `50814393564`.
- Docs hygiene: passed, run `50814393464`.
- Full/Lite tests, lint, R8, APK assembly, SBOM/OSV: passed, run `50814393510` (969 tests per variant; zero failures/errors).
- CodeRabbit review on the predecessor was incomplete/skipped; Copilot review requested, no completed independent response yet.

**Next action:** Inspect the rerun Full/Lite and process-death checks on the latest PR #280 head; confirm continuity and docs checks pass; resolve any new code/test failures; obtain independent review; merge only after all gates pass. PR #279 remains superseded.

---

## 2026-12-21 — Owner-authorized Build395 model acceptance repair (PR #279)

**Status:** Implemented on an isolated branch; exact-head CI and independent review pending.  
**PR:** https://github.com/rjmjr69/Nous/pull/279  
**Branch:** `fix/build395-model-acceptance-retry`  
**Code repair checkpoint:** `680a2928f5fe2ffa6d99635a32b51435574d0c37`  
**Base:** `main` at `40a2357c6f42c8086fbd89515502a6fa19c1250c` (PR #279 is now the consolidated main-target candidate, including the previous PR #276 ancestry).

- Owner explicitly authorized repairs and branch consolidation on 2026-12-21.
- Fixed the first-run setup lifecycle: choosing Download or launching the import picker no longer sets the persistent handled flag; successful activation or explicit owner dismissal/provider choice does.
- Pending/failed model candidates are marked and excluded from model inventory, configured-path resolution and automatic discovery.
- The starter download retains the previous model backup until runtime smoke inference passes. Failure, activation cancellation and owner-access loss close the engine before rollback; previous accepted model is restored when present. With no prior model, the candidate remains excluded.
- Startup recovery restores the previous model when a pending/rejected marker and backup are present.
- Added regression tests for failed-candidate exclusion, retry acceptance, immediate rollback and process-recovery rollback.
- Preserved Qwen3 URL/size/SHA pin, HTTPS/network/metered consent, owner gate, Free Only behavior, credentials, permissions, signing, secrets, Build380 and main.

**Documentation:** `docs/BUILD395_MODEL_ACCEPTANCE_RETRY.md` records scope, tests, verification gates and rollback.

**Validation:** No exact-head CI, artifact, independent review or Galaxy S23 acceptance is claimed yet. Any earlier Build395 CI is invalid for this changed head.

**Next exact action:** Freeze PR #279 after this documentation checkpoint; inspect the exact-head Full/Lite, process-death, docs hygiene and continuity runs; fix failures; request independent review on the final SHA. Once PR #279 is green/reviewed, merge it into `integration/build394-validation`, rerun PR #276 validation on its new exact head, then consolidate the stack toward main without merging duplicate historical PRs independently. Preserve Build380; never install over it.

---

## 2026-12-21 — FreeAI external-assistance policy (supersedes prior delegation brief)

- FreeAI may be used only for advisory review of a small, manually supplied, sanitized source excerpt or written question.
- Do not connect GitHub, provide repository credentials, clone NOUS, authorize a write-enabled agent, create branches, open PRs, or let an external service execute repository commands.
- The in-app FreeAI device authorization is a model-provider connection only; it does not grant repository access.
- The replacement instructions are in `docs/FREEAI_DEVELOPMENT_AGENT.md` and `docs/FREEAI_NOUS_GUI_BUILDER_AGENT.md`. Both are advisory-only and supersede all earlier launch/branch instructions.
- No external agent is connected or claimed. Preserve Build380 and all security/signing/permission/provider policies.
## 2026-12-21 — Build395 FreeAI metadata test correction

- Exact-head Android CI at `e29ccf25f047451d80af70b6ebc1ba1a48ce7c6b` failed in `ProviderAccountLinkerTest.allBuiltInProvidersHaveAuthMetadata`: the legacy catch-all test branch assumed every non-keyless/non-OAuth provider used WEB_SSO_CONSOLE, but FreeAI is correctly DEVICE_CODE.
- Corrected the test to assert FreeAI's DEVICE_CODE mode, HTTPS approval URL, blank API-key portal, and device-authorization summary.
- Test-only correction committed as `f39fa941610314697e29c0bec3645ed98447a842` on `integration/build394-validation`; new exact-head CI is required. Do not treat Build395 as build-passing or merge-ready until Full/Lite tests, lint, APK assembly and supply-chain checks pass.
- Process-death recovery CI and Docs hygiene passed at `e29ccf25f047451d80af70b6ebc1ba1a48ce7c6b`; Android Full/Lite CI failed on the single metadata assertion. Build380 remains untouched; no signing or secret changes.

## FreeAI Build395 validation update — 2026-12-21

- Official FreeAI connect-agent instructions were inspected directly. They confirm the device authorization endpoints already implemented in Build395, the 10-minute approval window, user-code comparison, token secrecy requirements, and the required test completion before reporting success.
- Exact-head Android CI run `50699583684` failed only when compiling the new FreeAI test source because `assertTrue` and `assertFalse` imports were missing. Production Full/Lite Kotlin compilation had completed; no APKs were produced.
- Corrected the missing imports in commit `3cfe962679fa04ccebb69e9a497ad4295ecdaf22`.
- Added the Build395 changelog and expanded the integration validation record. The next exact-head CI run must confirm the fix and produce inspected Full/Lite artifacts.
- External FreeAI repository access is explicitly prohibited. Use only the advisory-only sanitized packet workflow in the current FreeAI docs; do not connect GitHub or authorize a repository agent.
- In-app FreeAI device authorization remains separate and only enables the model provider after owner approval and a successful test.
- Build380, signing configuration, keystores, credentials, and Actions secrets remain untouched.

## New isolated provider/agent pilot — 2026-12-21

**Build:** 395  
**Version:** 1.10.341  
**Branch:** `feature/freeai-provider-build395`  
**Base:** `integration/build394-validation` at `2a63838ed0eec8928a2a447cfa6fa230566e8b5e`  
**Status:** In progress; not merged; exact-head CI pending.

### FreeAI app-provider implementation
- Added FreeAI OpenAI-compatible Chat Completions endpoint to `ProviderCatalog`.
- Added three exact free Auto model IDs and a fail-closed Free Only allowlist.
- Added the documented device authorization flow: begin device request, display verification URL/user code, poll with pending/slow-down/denial/expiry handling, test a short response, then return the credential to the existing encrypted provider vault.
- Approval URLs are restricted to HTTPS on FreeAI's exact hostnames; untrusted URLs are rejected. The verified token is persisted immediately, and the existing Pollinations account-tagging controls remain unchanged.
- Added a Connect FreeAI action in Settings; the API key text field is hidden for this provider. The owner must approve the matching code in their browser.
- Added unit tests for device authorization state parsing and Free Only model classification.
- No credentials have been issued or stored in this development session. No live FreeAI account connection or model response is claimed.

### External review boundary

- External FreeAI assistance is advisory-only. Supply a minimal sanitized excerpt manually and request findings/test suggestions only.
- Do not connect GitHub, provide repository credentials, create a branch/PR, or grant an external agent repository access.
- Treat any external suggestions as untrusted and independently verify them in the current NOUS branch/CI workflow.
### Safety boundaries
- No changes to Build380, signing configuration, keystores, passwords, GitHub Actions secrets, or release credentials.
- FreeAI is optional and does not replace Gemini, OpenRouter, Pollinations, or local providers.
- FreeAI function/tool calling is not enabled in NOUS yet. It must be separately tested before NOUS exposes tool execution through this route.
- Full/Lite tests, lint, R8, APK assembly, supply-chain checks and exact-head artifact inspection are still required.

---

## Latest exact-head validation and independent review — 2026-12-20

**PR #245:** https://github.com/rjmjr69/Nous/pull/245  
**Branch:** `fix/build391-model-download-safety`  
**Exact head:** `44c2adfc12e6483dceb665c9ee8c9a65878d472a`  
**Base:** `main` at `40a2357c6f42c8086fbd89515502a6fa19c1250c`  
**State:** Draft / unmerged. Build380 remains protected.

### Exact-head CI on `44c2adfc12e6483dceb665c9ee8c9a65878d472a`
- Android Full/Lite build, unit tests, lint, R8, APK assembly/size, SBOM and OSV: [run 50667761173](https://github.com/rjmjr69/Nous/actions/runs/50667761173) — SUCCESS.
- Process-death/no-replay: [run 50667761300](https://github.com/rjmjr69/Nous/actions/runs/50667761300) — SUCCESS.
- Docs hygiene: [run 50667761159](https://github.com/rjmjr69/Nous/actions/runs/50667761159) — SUCCESS.
- Agent continuity: [run 50667761206](https://github.com/rjmjr69/Nous/actions/runs/50667761206) — SUCCESS.
- Artifacts: APK archive [17382933368](https://github.com/rjmjr69/Nous/actions/runs/50667761173/artifacts/17382933368), diagnostics [17383193168](https://github.com/rjmjr69/Nous/actions/runs/50667761173/artifacts/17383193168), source [17382609174](https://github.com/rjmjr69/Nous/actions/runs/50667761173/artifacts/17382609174), supply-chain [17382569229](https://github.com/rjmjr69/Nous/actions/runs/50667761173/artifacts/17382569229). Artifact listing shows all available and not expired.
- Android job log reports BUILD SUCCESSFUL, Full/Lite debug APKs assembled, CycloneDX SBOM created and OSV scan executed. Current run artifacts have not yet had their APK hashes/signing metadata independently inspected; do not reuse prior artifact hashes as if they belonged to this run.

### CodeRabbit full review on exact head `44c2adfc12e6483dceb665c9ee8c9a65878d472a`
- CodeRabbit completed a fresh review; overall merge risk **Moderate (3/5)** and security architecture risk **High**, with partial architecture coverage.
- Four major findings to resolve before merge:
  1. MainActivity's `free_only`, `speed` and `reasoning` routing modes set `automaticFallback=true`, potentially overriding the owner's saved fallback-off choice and sending chat/context to an eligible cloud successor after Nano fails. Free Only is a cost policy, not data-egress consent.
  2. Penpot's fixed `com.aetherai.app://oauth/callback` does not match the `.test` debug and `.lite` package callback filters. Align client metadata, request URI, validator and manifest, or disable the affected OAuth flow.
  3. Gemini Nano's request policy drops leading MODEL-role context; MainActivity prepends document/web/device/skill/resume context as non-user messages. Preserve bounded context in the actual request while retaining a valid leading USER turn and tool-transcript exclusions.
  4. Deleting the active local model can clear its path but leave local fallback enabled, allowing an unaccepted retained starter artifact to be treated as ready. Clear fallback when no accepted model remains and track artifact acceptance separately.
- Additional correctness/reliability findings: blocking downloader cancellation may wait for the 45-second timeout; model-file recovery races missing-path cleanup; New Chat can interrupt then fail to switch; tool execution traces can be lost on cancellation/early exits; transcript-size fallback retains empty provenance keys; a cancellation test does not prove persistence completed; unload status can be stale; OpenRouter OAuth callback delivery may not reach the initiating side-by-side package; verified starter bytes enter the ordinary model vault before runtime acceptance; Copy Chat may claim context was sent when Nano dropped it.
- Conditional CI security finding: if a persistent development signing key is configured, the ordinary PR build workflow must not expose that key to PR-controlled Gradle execution. Current artifacts use ephemeral debug signing; no persistent key exposure is claimed for this run.
- These are advisory review findings. Verify each fix against exact source, add regression tests, and rerun exact-head CI. Do not merge based only on green tests.

### Outstanding acceptance
- Issue #263 remains open for hands-free AICore-unavailable recovery and existing-model upgrade recovery.
- Galaxy S23 acceptance of the exact candidate remains required for first-run download, local smoke inference, ordinary Q&A, multi-turn response, and AICore failure recovery.
- Do not install over Build380, uninstall Build380, merge PR #245, or claim release readiness.

---

## Live verified checkpoint — 2026-12-20 (Build391 / PR #245)

**Branch:** `fix/build391-model-download-safety`  
**Source head validated:** `302e27e1f31669f29a208098f4f8ed4fa05a8757`  
**Base:** `main` at `40a2357c6f42c8086fbd89515502a6fa19c1250c`  
**Status:** Draft, unmerged. Build380 remains protected.

### Exact-head validation
- Android Full/Lite CI [50664890572](https://github.com/rjmjr69/Nous/actions/runs/50664890572): SUCCESS. Full: 953 tests; Lite: 953 tests; zero failures, errors or skips in either flavor. Android lint, R8 release minification, APK assembly, APK-size gates and CycloneDX SBOM generation passed.
- Process-death/no-replay [50664890533](https://github.com/rjmjr69/Nous/actions/runs/50664890533): SUCCESS.
- Docs hygiene [50664890615](https://github.com/rjmjr69/Nous/actions/runs/50664890615): SUCCESS.
- Agent continuity [50664890543](https://github.com/rjmjr69/Nous/actions/runs/50664890543): SUCCESS.
- SBOM: 316 components. OSV scan: `results: []`.

### Artifact inspection
- APK archive [artifact 17381982979](https://github.com/rjmjr69/Nous/actions/runs/50664890572/artifacts/17381982979); diagnostics [artifact 17382241909](https://github.com/rjmjr69/Nous/actions/runs/50664890572/artifacts/17382241909); supply-chain evidence [artifact 17382840087](https://github.com/rjmjr69/Nous/actions/runs/50664890572/artifacts/17382840087).
- Full debug APK: 31,586,346 bytes; SHA-256 `e768bcdfa5b0756ac4ac7cf7c59257d9bfa670ff8ca72f4ce6a69f47bfa873cc`.
- Lite debug APK: 11,004,546 bytes; SHA-256 `1beb273b7f582d14551f7a9f679a2854fb13ba4dff89215bf5115b0674852faf`.
- Both artifacts are `DEBUG_TEST_ONLY`, not release-signed. Actual signer certificate SHA-256: `85b4fa8ae1a72ae4cece039415d9bd70ffe88e8b982a9e6d30a4272dc372d239`. This differs from the protected Build380 signer recorded as `9e394e5918c9445a42e797c55dd066ae3923b278b709fc255a17660e7c634f33`.
- Gradle debug configuration applies the `.test` suffix and Lite additionally applies `.lite`; this is intended to isolate test installations. The APK manifest package IDs have not been independently decoded in this artifact inspection. The ephemeral debug signer is not guaranteed repeatable across CI runners.
- Do not install over Build380, uninstall Build380, or treat this artifact as a release.

### Verified Build391 behavior in source
- The first-run Full setup prompt exposes a direct **Download Starter Model · 347 MB** action, with the existing explicit Wi-Fi/mobile-data confirmation.
- Qwen3 0.6B INT4 is the pinned in-app starter. After exact byte-count/SHA verification, Full initializes LiteRT-LM and runs a local-only smoke inference. Only a non-empty result enables the existing local fallback; failed initialization leaves the file inactive.
- Other model choices are browser-download/import paths, not NOUS-managed verified downloads. The current Hugging Face Qwen2.5 1.5B Q8 file page confirms a 1.6 GB LiteRT-LM artifact and SHA-256 `c4a9b7289365ab80fe599b844b77ad253eb3c53fb0e5d963d699146a6f01255e` (Apache-2.0). The Gemma 3 1B INT4 `.litertlm` page lists approximately 700 MB and requires Gemma license acceptance. These are not claimed as Galaxy S23 runtime-tested.
- Existing `QuotaAwareRouter` and `ProviderRouteOptimizer` are reused. No new provider/router framework or development-time agent has been added to the Android app.

### Remaining gates
- Owner Galaxy S23 acceptance of this new exact-head candidate: first-run flow, Qwen3 download/cancel, local smoke inference, ordinary Q&A, multi-turn response and recovery when AICore is unavailable. The previously tested Build391 candidate produced the reported AICore initialization error; this newer candidate has not yet been accepted on-device.
- Independent review remains pending. CodeRabbit's current PR comment says Draft PRs are skipped by default; this branch's config now enables draft auto-review, but no new CodeRabbit review result is claimed until it appears.
- GitHub Copilot was not successfully assigned to issue #263; no Copilot execution or returned work is claimed.
- Keep PR #245 Draft/unmerged until independent review and owner device acceptance are complete. Preserve Build380.

### Next executable action
Poll the new exact-head CI triggered by this documentation synchronization, confirm the CodeRabbit review result if one arrives, then prepare the isolated Galaxy S23 acceptance evidence. Do not merge or release.

---

## Live repair checkpoint — 2026-12-20

**Owner-reported Build391 regression:** Galaxy S23 downloaded the pinned Qwen3 starter successfully but normal Q&A returned `Android AICore could not be initialized on this device.` Other model entries appeared selectable despite having no implemented verified download.

**Repair candidate:** PR #245 branch `fix/build391-model-download-safety`. Latest implementation checkpoint: `bbc0505588b9d3c164409f34159d8e261dd0a3ac`; test correction: `2330a0c3118ad8b1d8f8d28ff20ee1e34fff7e29`. PR #245 remains Draft/unmerged; Build380 remains protected.

### Confirmed source diagnosis and implementation
- Existing `QuotaAwareRouter` already advances after eligible `ProviderException.isFallbackEligible` failures and refuses streaming replay after any chunk. Do not replace it.
- Build391's separate `.test` package does not inherit Build380 credentials/settings. If AICore fails and no cloud route is configured, the only possible immediate answer route is a successfully initialized local model.
- Before this repair, Qwen download success refreshed the file list but deliberately left the file unselected and local fallback disabled. It told the owner to visit Settings and tap **Use**.
- The repair now initializes the existing Full LiteRT-LM engine after the verified download and runs one short local-only smoke prompt. Only a non-empty inference response persists the model path and enables the existing local fallback route. If initialization or inference fails, it leaves the model inactive, reports the actual failure and unloads the Engine in non-cancellable cleanup.
- Exact-head Android run `50655814528` caught two compiler defects in the first patch; they were corrected at `fb74b5c`.
- The next Full/Lite run compiled successfully but Full unit tests found two stale assertions expecting the removed `gemma-4-e2b-it` preset to be free/selectable. Both tests now require `auto-local` and reject that removed ID. The visible model guide also removes all non-downloadable model rows. Fresh validation is pending; do not reuse either failed build.
- The selectable local model picker no longer lists unimplemented Gemma/Qwen IDs. The model guide now states that Qwen3 0.6B INT4 is the sole verified direct download; all other guide entries are import-only reference information. The Qwen row's name, exact filename and size now match the pinned 347 MB artifact.
- Added a regression test for the local model picker.

### Gates and next action
- **Not yet validated on the corrected implementation head:** exact-head Full/Lite tests, lint/R8, APK size, SBOM/OSV, process-death/no-replay, docs hygiene and continuity.
- No APK is available or claimed from this repair yet. Do not install it until exact-head artifacts are produced and inspected.
- After CI passes, verify the candidate APK package/version/hash/signature, then perform a simple ordinary Q&A test on the Galaxy S23 without opening Settings or manually activating a model.
- If runtime initialization fails on-device, preserve the file and report the actual backend failure; do not mark the model ready or silently use paid routes.
- Preserve Free Only, saved provider preferences, owner authorization and streaming no-replay. Keep Build380 installed. Do not merge without owner approval and all gates.

---

## Live checkpoint — 2026-12-20 07:34 UTC

**PR #245 / Build391:** branch `fix/build391-model-download-safety`; exact code head `d3eb90eba5a390bd3f32c8c3710dd16e635d3872`; base main `40a2357c6f42c8086fbd89515502a6fa19c1250c` (131 ahead, 0 behind). Draft, unmerged, and still blocked on independent review and owner acceptance.

### Exact-head gates — all passed
- Android CI [50591666953](https://github.com/rjmjr69/Nous/actions/runs/50591666953): SUCCESS. Full and Lite each ran 951 unit tests with zero failures, errors or skips; lint, R8 release minification, APK assembly, APK-size gates and SBOM/OSV validation passed.
- Process-death/no-replay [50591666940](https://github.com/rjmjr69/Nous/actions/runs/50591666940): SUCCESS.
- Docs hygiene [50591666888](https://github.com/rjmjr69/Nous/actions/runs/50591666888): SUCCESS.
- Agent continuity [50591666933](https://github.com/rjmjr69/Nous/actions/runs/50591666933): SUCCESS.

### Verified APK pair and signing
- Build/version: versionCode 391, versionName 1.10.337.
- Full: 31,586,346 bytes; SHA-256 `23c67889a99684b993f76d080e5d2212c5cb626ac4b4feb183e934a65549c48f`; debug package ID `com.aetherai.app.test`.
- Lite: 10,988,162 bytes; SHA-256 `bd4c49ca8c2ea71c5d21f0c35d9804c3d31ab11f7457249b35328fac8eef272a`; debug package ID `com.aetherai.app.lite.test`.
- Exact-head artifact: [run 50591666953 APK archive](https://github.com/rjmjr69/Nous/actions/runs/50591666953).
- Both APKs are V2-signed with the default Android Debug certificate SHA-256 `553bd994d1065dea2c82ce3beb3bfe2e75bdab13ed4166a6ed0962171200e25e`. The optional owner-controlled development key was not configured for this run. They are separate test package IDs and can coexist with Build380, but repeatable in-place updates across future CI runners are not guaranteed.

### Source and safety state
- First-run Download Starter Model action and persistent progress/cancel behavior are committed; explicit owner confirmation, metered-data consent, pinned size/hash and explicit activation remain.
- Model lifecycle is serialized; shared model-use/mutation lease, staged promotion/recovery, exact HTTPS redirect allowlist and byte/hash checks remain in the candidate.
- Build380 is protected. No merge, release, or install-over-baseline action has been taken.
- Remaining acceptance: independent completed security review; Galaxy S23 first-run download/cancel/activation/runtime test; stable test signing if repeatable update installs are required; selective GUI PR #230 review/integration.

### Parallel framework and external-agent work
- PR #247 ADK 2.2.0 test-only spike exact head `de4155a5fc19ab61da9eb28298200eeca1ca0ba6`: Android CI [50592752323](https://github.com/rjmjr69/Nous/actions/runs/50592752323) SUCCESS. Draft and not merged.
- PR #248 Koog 1.4.0 remains Draft. A real tool-call test exposed missing Kotlin serialization compiler-plugin setup; commit `3b92196` applies the plugin. Android CI [50596728930](https://github.com/rjmjr69/Nous/actions/runs/50596728930) is in progress. Official Maven metadata confirms an Android JVM variant for stable core; MCP/A2A are beta modules despite Android variants. Research notes and source links are in `docs/AGENT_FRAMEWORK_SPIKE_RESULTS.md` on the Koog branch.
- PR #246 external-agent session continuity CI is being retried after an earlier transient CycloneDX plugin-resolution failure; process-death, docs and continuity had already passed on its current head.
- Firecrawl currently reports 41 credits remaining. A Spark-2 broad review hit its configured cap and is incomplete; targeted official-source scraping is the workaround currently being used. No incomplete agent result is represented as a completed audit.

### Next action
Continue exact-head checks on the parallel branches, finish the independent review, and prepare the owner-device acceptance step. Do not merge or release Build391 until those gates are satisfied.

---

## Live checkpoint — 2026-12-20 04:52 UTC

**PR #245:** branch `fix/build391-model-download-safety`; source head before this documentation commit `2c04b2223437bbe372884f4e05a79118bf61d1ca`; base main `40a2357c6f42c8086fbd89515502a6fa19c1250c` (126 ahead, 0 behind). Draft; not merged.

### Material code milestones
- `4211efb`: fixed Kotlin `val` reassignment in `LocalDeviceProvider.kt`.
- `839dd0c`: made reply-finally-before-save tests deterministic with `CoroutineStart.UNDISPATCHED`; production coordinator unchanged.
- `08c8692`: hoisted starter download job/progress/status/cancel state to Activity scope. Closing the guide during a download now leaves a persistent progress/cancel dialog; reopening restores the state.
- `2c04b22`: added direct first-run **Download Starter Model · 347 MB**, opening the existing explicit confirmation. First-run now prioritizes download and import with the device guide secondary. Activation still requires the explicit **Use** action.

### Latest exact-head validation for `2c04b22`
- Android CI [50582748277](https://github.com/rjmjr69/Nous/actions/runs/50582748277): IN PROGRESS at last check, Full/Lite tests, lint and APK assembly.
- Process-death [50582748292](https://github.com/rjmjr69/Nous/actions/runs/50582748292): IN PROGRESS at last check, emulator test stage.
- Docs hygiene [50582748275](https://github.com/rjmjr69/Nous/actions/runs/50582748275): SUCCESS.
- Agent continuity [50582748276](https://github.com/rjmjr69/Nous/actions/runs/50582748276): SUCCESS.
- Earlier 08c8692 Android/process-death runs were cancelled when the branch advanced. No current-head APK is verified. The documentation checkpoint will trigger fresh exact-head gates.

### Independent and parallel work
- Firecrawl Spark-2 forensic review stopped at its credit limit and remains incomplete. Its stale-head/test-path observations are not accepted as a completed audit. Manual review confirmed `LocalModelPathCoordinatorTest.kt` exists at `AetherAI/app/src/test/java/com/aetherai/app/LocalModelPathCoordinatorTest.kt`.
- PR #230 GUI branch head `d6f4447277fe909b122c049ecd0437afb94d9c1e` has exact-head Android CI, process-death, docs and continuity SUCCESS. It remains Draft and separate; its 63-file diff overlaps #245 and requires selective integration.
- PR #245 has no submitted reviews. Stable development signing remains unresolved in issue #256. The `.test` package IDs avoid package collision with Build380, but repeatable in-place test APK updates are not established.

### Source-review notes
- Full engine operations are serialized on its owner dispatcher; failed native cancellation/close poisons the session and makes unload fail closed.
- A process-wide model-use/mutation lease protects inference against model promotion/deletion. Download bytes are staged outside that lease, then promoted only after byte-count, pinned SHA-256, network identity and metering checks.
- Redirects are manual, maximum five hops, HTTPS-only and exact-host/443 allowlisted. Every hop uses the Android Network approved before transfer.
- Remaining acceptance: current exact-head tests and artifact verification, a completed independent review, stable test signing, and Galaxy S23 download/cancel/explicit-activation/runtime checks.

### Protected baseline and next actions
Build380 remains untouched. Do not uninstall, overwrite, release or merge. After this documentation commit, rerun all four exact-head workflows, inspect Full/Lite totals and process-death report, then verify APK package IDs, hashes and signing metadata before any owner-device testing.

---

## Live checkpoint — 2026-12-20 04:47:39 UTC

**PR #245:** branch `fix/build391-model-download-safety`; code candidate SHA before this ledger commit `f17a8092b8aa40fdcf304dd079b1792ba69f4d67`; base `main` at `40a2357c6f42c8086fbd89515502a6fa19c1250c` (123 ahead, 0 behind). Draft; not merged.

### Exact-head workflow observations for f17a809
- Android CI [50582544546](https://github.com/rjmjr69/Nous/actions/runs/50582544546): IN PROGRESS.
- Process-death/no-replay [50582544574](https://github.com/rjmjr69/Nous/actions/runs/50582544574): IN PROGRESS.
- Docs hygiene [50582544558](https://github.com/rjmjr69/Nous/actions/runs/50582544558): SUCCESS.
- Continuity [50582544588](https://github.com/rjmjr69/Nous/actions/runs/50582544588): FAILED because the prior state checkpoint had a candidate/check SHA alignment error and used `passed` instead of the validator's allowed `success` status. This is a ledger schema error. This checkpoint aligns candidate/check SHA to `f17a809` and uses allowed status tokens; a fresh continuity run must validate it.

### Code evidence
- `4211efb` fixed the compiler error in `LocalDeviceProvider.kt`.
- `839dd0c` changed only the two conversation-switch test launch modes to `CoroutineStart.UNDISPATCHED`; production `ConversationSwitchCoordinator` is unchanged.
- Process-death passed on `4211efb`; latest process-death on `f17a809` is still running.
- No current-head APK is verified.

### Manual source-review findings
- Full engine serializes native operations on its owner dispatcher; failed cancellation/close leaves the session poisoned and causes `unloadAndWait` to fail closed rather than deleting a model still in use.
- A process-wide model-use/mutation mutex spans inference and model-file promotion/deletion. Downloads are staged separately; only the verified promotion phase takes the model mutation lease, so an existing model can continue serving while bytes download.
- Starter download disables automatic redirects, manually caps redirects at five, enforces HTTPS and an exact host/port allowlist, pins expected byte count and SHA-256, captures the Android Network used for the transfer, and rechecks network identity/metering before promotion.
- Remaining manual checks: import/delete/recovery call-site coverage, first-run direct-download UX and persistent cancel/progress behavior, signing/package compatibility, and Galaxy S23 runtime acceptance.

### GUI branch #230
Current head `d6f4447277fe909b122c049ecd0437afb94d9c1e` is Draft and has exact-head green Android CI [50418837431], process-death [50418837555], docs [50418837427], and continuity [50418837489]. This is branch-level evidence only; its 63-file change set overlaps PR #245 and requires selective integration. Its phone capability registry labels SMS inbox access as high sensitivity and requires Android default Assistant role plus READ_SMS; SMS sending uses system composer/notification reply rather than direct SEND_SMS. Review of the manifest and phone action guard remains required before integration.

### External forensic review
Firecrawl Spark-2 returned an incomplete review and stopped at its credit limit. It did not complete exact-head reconciliation. One reported missing test was a path-resolution mistake: `LocalModelPathCoordinatorTest.kt` exists at `AetherAI/app/src/test/java/com/aetherai/app/LocalModelPathCoordinatorTest.kt`. Treat that agent output as incomplete and continue manual review.

### Next actions
1. Verify continuity on this corrected ledger head and inspect the still-running Android/process-death jobs.
2. If tests pass, verify APK metadata, hashes, signing and supply-chain artifacts from the exact current source SHA.
3. Continue manual source review and selective #230 GUI integration; preserve Build380 and do not merge while any gate or owner acceptance is outstanding.

---

## Live checkpoint — 2026-12-20 04:46:56 UTC

**Active candidate:** PR #245, branch `fix/build391-model-download-safety`, current code/docs head `da65639d13be72228c2596f8f5927d10bd0fb47d`, base main `40a2357c6f42c8086fbd89515502a6fa19c1250c` (122 ahead, 0 behind). Draft, not merged.

### New exact-head CI update
- Docs hygiene [50582483962](https://github.com/rjmjr69/Nous/actions/runs/50582483962): PASS.
- Process-death [50582484071](https://github.com/rjmjr69/Nous/actions/runs/50582484071): IN PROGRESS at last check.
- Android CI [50582484017](https://github.com/rjmjr69/Nous/actions/runs/50582484017): QUEUED at last check.
- Continuity [50582483984](https://github.com/rjmjr69/Nous/actions/runs/50582483984): FAILED before code tests due to ledger schema validation: missing `active_integration_candidate.code_head_before_ledger_commit`, unsupported status value, and missing ahead/behind counts. This is a documentation/state-ledger failure, not an app-code failure. The ledger is being corrected below and must be revalidated on the resulting head.

### Code/test status
- Commit `839dd0c292f5380ffdc69206d9ea0a02e51896ee` adds deterministic coroutine startup to the two conversation-switch ordering tests. The previous head `4211efb` had 2 failures out of 943 Full unit tests; production coordinator was not changed.
- Process-death passed on `4211efb`; the newer `da65639` process-death run is still in progress. No current candidate APK is verified.
- Firecrawl's Spark-2 forensic review remains incomplete due credit limit; manual source review continues.

### Next action
1. Correct the continuity ledger schema and rerun the four gates on the final docs head.
2. Inspect current-head Android and process-death outcomes; if tests pass, verify artifact package IDs, hashes and signing metadata.
3. Continue source review and selective GUI reconciliation. Preserve Build380 and do not merge while any required gate or owner acceptance is outstanding.

---

## Live checkpoint — 2026-12-20 04:15:46 UTC

**Active candidate:** PR [#245](https://github.com/rjmjr69/Nous/pull/245), branch `fix/build391-model-download-safety`. Current code/test head before this documentation checkpoint: `839dd0c292f5380ffdc69206d9ea0a02e51896ee`; base main `40a2357c6f42c8086fbd89515502a6fa19c1250c`. Draft; not merged.

### Latest exact-head findings
- Candidate head `4211efbef4b85b3e330995e3a82b6b21dff7987a`: compiler fix changed the local import result from `val` to `var`; Full/Lite compilation advanced into tests.
- Android CI run [50579446833](https://github.com/rjmjr69/Nous/actions/runs/50579446833) failed: Full unit tests completed 943 tests with 2 failures in `ConversationSwitchCoordinatorTest`: `replyFinallyCompletesBeforeConversationSaveStarts` and `failedSaveIsReturnedAfterReplyHasBeenJoined`. These tests launched a cancellation-only child with default scheduled start, then assumed its `finally` block had begun. This is a test setup race, not evidence that the production coordinator is wrong.
- Process-death/no-replay run [50579446808](https://github.com/rjmjr69/Nous/actions/runs/50579446808): PASS on `4211efb`. Docs hygiene [50579446774](https://github.com/rjmjr69/Nous/actions/runs/50579446774): PASS. Continuity [50579446771](https://github.com/rjmjr69/Nous/actions/runs/50579446771): PASS.
- Corrective test-only commit `839dd0c292f5380ffdc69206d9ea0a02e51896ee`: the two affected tests now use `CoroutineStart.UNDISPATCHED`, ensuring the reply coroutine reaches `awaitCancellation()` before cancellation. Production coordinator and behavior are unchanged.
- Fresh exact-head workflows for `839dd0c`: Android CI [50582433014], continuity [50582433009], docs hygiene [50582433006], and process-death [50582433082] were queued at last observation. No current-head pass or APK is established yet.
- No APK artifact from the current candidate is verified. Older Build391 artifacts/hashes belong to different SHAs and must not be reused.

### Forensic review status
The independent Firecrawl Spark-2 review stopped at its credit limit and returned an incomplete partial result. It did not complete live-head reconciliation or a line-level review. Its note that `LocalModelPathCoordinatorTest.kt` was missing was a path-resolution error: the actual test exists at `AetherAI/app/src/test/java/com/aetherai/app/LocalModelPathCoordinatorTest.kt` on `839dd0c`. Do not treat the external partial as a completed audit or as an authoritative failure report. Continue manual exact-source review and obtain a completed independent review if a usable free allocation is available.

### Protected baseline and blockers
- Build380 remains the owner's protected working installation. No uninstall, overwrite, release or production migration.
- PR #245 remains Draft and must not merge until exact-current-head Full/Lite tests, lint, APK assembly/size/SBOM, process-death and docs/continuity gates pass; review and owner/device acceptance remain separate.
- Existing risks under review: LiteRT-LM engine/session teardown serialization, shared model-use/file-mutation lease, bounded HTTPS redirect allowlist, interrupted promotion recovery, stale engine cache invalidation, first-run starter download affordance, explicit owner activation, and signing compatibility with Build380.
- PR #230 GUI work remains a separate integration lane. Its 37-path overlap with #245 requires selective reconciliation, not wholesale merge. No current-head GUI acceptance is claimed.
- ADK/Koog remain isolated experiments; no framework migration.

### Next executable actions
1. Inspect exact-current-head workflows for `839dd0c`; read failure logs if any.
2. If the two deterministic tests pass, inspect Full/Lite totals, lint, assembly, SBOM/OSV, artifacts, package IDs and signing metadata.
3. Continue manual line-level audit of #245 and selective #230 integration; the verified Qwen3 starter now activates its local fallback only after a successful local smoke inference, with no manual Settings → Use step.
4. Update this handoff and `docs/agent-state.json` on every material milestone; no merge until all gates and owner acceptance are satisfied.

---

# Build381 recovery checkpoint — 2026-12-18

## Current live checkpoint — 2026-12-20 03:48 UTC

**Active candidate:** PR #245, branch `fix/build391-model-download-safety`, code head `f376e4396afd1cbd7c12a0b88b87f2a352b431a1`, base main `40a2357c6f42c8086fbd89515502a6fa19c1250c` (105 commits ahead, 0 behind). Draft; GitHub reports mergeable, but no approval or merge authorization. Mainline remains Build378 / 1.10.324 / versionCode 378.

### Build391 exact-head validation — PASS
- Android run `50576057132`: Full 927 tests, Lite 927 tests; zero failures/errors/skips. Full/Lite lint, R8, APK assembly, size gates and SBOM generation passed.
- Process-death run `50576057108`: passed. Report artifact `17345503017`; the Lite debug package was derived from AGP metadata as `com.aetherai.app.lite.test`. After force-stop/restart, the duplicate attempt was marked replay/unavailable and handler_count remained 1.
- Docs hygiene `50576057163`: passed. Agent Continuity `50576057180`: passed.
- Full APK: 31,553,578 bytes, SHA-256 `c7338e37232fc9c7f23770003d4ae2810408254caaad409f7e618c6083f0369e`, package `com.aetherai.app.test`.
- Lite APK: 10,955,394 bytes, SHA-256 `c9b3521dc4c37c1be763d029109009e39136d556d481189187f771000eabf9de`, package `com.aetherai.app.lite.test`.
- Both APKs are DEBUG_TEST_ONLY, signed by the CI-generated Android Debug certificate SHA-256 `E8:AC:3E:5F:B4:56:B8:DC:63:07:DF:1F:7E:7D:9A:17:89:DE:F2:08:AA:95:3D:99:C9:03:0F:09:0F:67:DA:EF`; not release signed or production attested. The `.test` package IDs permit side-by-side installation, not in-place update.
- CycloneDX 1.6 SBOM: 316 components; OSV findings: 0. Source archive SHA-256 `043cc6d0b486da3dd0dd75750f6e4429a4e949fb322a6c5af63841c1f29fa2b0`. Artifacts: APK `17346062359`, diagnostics `17346376645`, supply chain `17346042752`, source `17346595365`. Merge-source commit `287b163961ed23d39b780862e7b9ae66714c89b2`.

### Parallel workstream
PR #246 exact head `da36d20ab62211c2590f675a839aff577137f881`: Full 886 tests and Lite 886 tests, zero failures/errors/skips; process-death/no-replay passed; SBOM 296 components; OSV findings empty. Its session registry is still Draft because it must be reconciled with NOUS's existing SecureKeyVault, LinkedProviderAccount, AgentJobStore and AgentTaskCheckpointStore.

### Hard blockers — do not merge
1. **Conversation attempt race (#253):** current PR245 patch prevents late writes after switching conversations, but a cancelled old request in the same conversation can still race the new request's `finally`/error path. Add a unique request-attempt ID and guard stream, progress, tool trace, result, cancellation, exception and cleanup callbacks. Add regression tests and rerun exact-head CI.
2. **Model path/session lifecycle (#250):** preserve PR #238's dedicated dispatcher, active Conversation close tracking and `unloadAndWait()`; add one shared `LocalModelPathCoordinator` lease across initialization, the entire stream, import, download promotion/rollback, deletion and unload. Upstream LiteRT-LM `Engine.close()` throws while sessions remain open; swallowing that exception after clearing cache is unsafe.
3. Restore bounded manual HTTPS redirects (max five) with exact Hugging Face host/port allowlist. Stage imports, recover orphaned `.previous` backups after process death, and invalidate cached engines before same-path replacement.
4. **First-run setup:** add a direct “Download starter · 347 MB” action to the first-run prompt, opening the existing explicit Wi-Fi/mobile confirmation. Hoist progress/job/cancel state so closing and reopening the guide does not lose cancellation access. Download must remain non-activating until the owner explicitly selects Use.
5. Independent review and Galaxy S23 owner acceptance remain pending. Firecrawl's source audit was partial due credit limit; CodeRabbit current-head review is requested but has not returned.

### Protected baseline and framework research
- Build380 Full (versionCode 380) is the owner's working installation. Never instruct uninstall or overwrite. Build391 `.test` debug packages are side-by-side test artifacts only; do not treat them as a safe local-model candidate until blockers above are fixed.
- ADK PR #247 remains isolated after duplicate `META-INF/INDEX.LIST` packaging failure. Koog PR #248 remains isolated after Lite exceeded its size budget by 3,665,310 bytes. No production framework migration is authorized.
- No merge or release has occurred. Preserve all existing work and port the proven PR #238 lifecycle into the Build391 candidate rather than discarding it.

### Next actions
1. Implement per-attempt conversation guards and tests.
2. Port the PR #238 Full engine lifecycle and shared model-path lease; restore redirect policy and crash recovery; add production-path tests.
3. Add direct first-run download entry and persistent progress/cancel state.
4. Rerun Full/Lite, process-death, docs and continuity on the new exact head; obtain independent review.
5. Verify fresh artifacts and offer side-by-side handset testing only after the local-model safety gates pass.



**Governing mission:** [NOUS Android JARVIS Mission Directive](NOUS_ANDROID_JARVIS_MISSION_DIRECTIVE.md) is now synced to this recovery branch and supersedes the earlier broad JARVIS scope. Android-first, free-first, local/resource-aware and owner-controlled. Development-time free model assistance follows [FREE_AI_DEVELOPMENT_ASSISTANCE.md](FREE_AI_DEVELOPMENT_ASSISTANCE.md); use sanitized packets only, no secrets, no external model write/merge authority, and no paid fallback.

**PR:** [#238](https://github.com/rjmjr69/Nous/pull/238), Draft, branch `build381/recovery-candidate-20261218`. Code/docs head before this handoff checkpoint: `588d20e6396e089e631c613c41af77436f421037`; base reported by PR: `40a2357c6f42c8086fbd89515502a6fa19c1250c`. Compare currently shows the branch ahead of main and not behind; this does not waive validation or owner gates.

**Build381 candidate:** version `1.10.327`, versionCode `381`. Previous exact code head `e6e103d57269208c096a69fbe68724b54523fc70` produced debug-only Full/Lite artifacts in run [50402592669](https://github.com/rjmjr69/Nous/actions/runs/50402592669). Verified artifact IDs: APK archive `17273739654`, diagnostics `17274411891`, supply-chain `17273719845`, source archive `17274856110`. Full: 31,520,794 bytes, SHA-256 `4d55c7784e79f99ee21d2e767584dff05c87b2c4226ebc6499d860604229328e`. Lite: 10,938,998 bytes, SHA-256 `1ffb52512622a87b22b6da8ad9fa5dab7dd4461faa29dbe4c0c851c454e1599d`. SBOM: 316 components; OSV: zero findings.

**BLOCKED — signing mismatch:** Do not install Build381 over Build380. Build381 debug APKs use the default Android Debug certificate, while the owner-tested Build380 APK uses the NOUS CI Validation certificate. SHA-256 certificate fingerprints differ: Build380 `9e394e5918c9445a42e797c55dd066ae3923b278b709fc255a17660e7c634f33`; Build381 `798502d52b036d512d5cdaeffefb238c4870adcd5c4296c3417812cd6866ef0d`. Android will reject an in-place update. The original Build380 ephemeral CI private key has not been found in the repository or Dropbox search. Preserve Build380; recover the owner-controlled signing key if possible, otherwise obtain explicit owner approval for a verified backup/reinstall/data migration.

**Last validation on the pre-documentation head:** Android CI run [50407912828](https://github.com/rjmjr69/Nous/actions/runs/50407912828) and continuity [50407912798](https://github.com/rjmjr69/Nous/actions/runs/50407912798) failed at agent-state validation, not yet evidence of Gradle/test failure. Process-death run [50407912839](https://github.com/rjmjr69/Nous/actions/runs/50407912839) passed; docs hygiene [50407912760](https://github.com/rjmjr69/Nous/actions/runs/50407912760) passed. The ledger schema and mandatory pointers were repaired; fresh exact-head checks are required. No new APK is claimed for the documentation-updated head.

**Next actions:** (1) verify latest exact-head continuity/docs/Android CI; (2) search owner-controlled GitHub secrets/backups for the original Build380 signing key without exposing secret values; (3) do not replace Build380 unless signing compatibility is restored or the owner explicitly approves a safe migration; (4) continue other Android-first workstreams in parallel.

---

# Live checkpoint — Build381 CI passed; signing compatibility BLOCKED (2026-12-18)

## State-ledger synchronization — 2026-12-18 23:10 UTC

The signing incompatibility is now recorded in the Build381 changelog, recovery record, PR #238 description and machine-readable state ledger. Latest state-ledger commit: `f060e6cc47f13fe03e5d1a3ec2ae5241dfd99ca4`. The latest branch head before this handoff refresh is that commit. Fresh docs hygiene and continuity checks are required for the new documentation tip; the Build381 application code was not changed after its successful Android run.

The exact Build381 APK metadata and signing comparison are in the sections above. **Do not install Build381 over Build380.** No owner device action is authorized or requested at this stage.

---


**PR:** [#238](https://github.com/rjmjr69/Nous/pull/238) — Draft, not merged.  
**Branch head before this checkpoint refresh:** `9d59889b5ea20aec84251c7766b9d963de30063d`.  
**Application code head:** `e6e103d57269208c096a69fbe68724b54523fc70`; PR head at the last validation checkpoint: `7f7777daac9d3a2ec97877dfda1f9cfcfba7559b`.  
**Merge-ref source commit:** `511c0ee458ac320b5cca0e6724e8be53a8fb6de6`.  
**Build identity:** 1.10.327 / versionCode 381.

## Verified Build381 results

- Android Full/Lite CI #4556 / run `50402592669`, job `155508641308`: passed unit tests, lint, R8, Full/Lite debug APK assembly, size checks and SBOM/OSV.
- Process-death/no-replay #1751 / run `50402592666`, job `155508617427`: passed.
- Docs hygiene #1788 / run `50402592748`, job `155508590509`: passed on pre-audit docs tip.
- Continuity #1792 / run `50402592677`, job `155508590093`: passed on pre-audit docs tip.
- Full APK: 31,520,794 bytes; SHA-256 `4d55c7784e79f99ee21d2e767584dff05c87b2c4226ebc6499d860604229328e`.
- Lite APK: 10,938,998 bytes; SHA-256 `1ffb52512622a87b22b6da8ad9fa5dab7dd4461faa29dbe4c0c851c454e1599d`.
- APK artifact `17273739654`; diagnostics `17274411891`; supply-chain evidence `17273719845`; source archive `17274856110`. APK ZIP SHA-256: `f26dfef359eac5f42886473863a8117b3fde1c50d09f69563bf57a418e696d8f`.
- Build evidence marks these as DEBUG_TEST_ONLY, not production-signed. SBOM: 316 components; OSV findings: none.

## Critical signing incompatibility

APK v2 signing certificates were extracted independently from both Build380 and Build381 Full/Lite APKs:
- Build380 installed baseline: `9e394e5918c9445a42e797c55dd066ae3923b278b709fc255a17660e7c634f33` (NOUS CI Validation).
- Build381 candidate: `798502d52b036d512d5cdaeffefb238c4870adcd5c4296c3417812cd6866ef0d` (Android Debug).

**Build381 cannot update the installed Build380 package in place.** The Build380 CI signing keystore was generated ephemerally and its private key was not found in the APK artifacts, repository, or Dropbox filename search. The public certificate embedded in an APK cannot recreate the private key.

**Disposition:** keep Build380 installed and protected. Do not distribute Build381 as a replacement and do not ask the owner to uninstall Build380. A new stable owner-controlled key can sign future releases but will not match the existing Build380 install unless its original private key is recovered. Any uninstall/reinstall and data-migration plan requires explicit owner approval and a verified backup/restore path.

## Next actions

1. Check owner-controlled GitHub secrets/backups for the original Build380 private keystore; do not expose secret values.
2. If it cannot be recovered, prepare a clear owner decision about retaining Build380 versus a planned reinstall/migration. No device action without approval.
3. Continue the existing Android-first trusted execution bridge work from PR #221 as an independent stream; do not duplicate it or merge its 27-behind/468-ahead branch wholesale.
4. After this documentation update, rerun docs hygiene and continuity on the new exact branch head. Android source validation remains valid for code head `e6e103d`, but must not be represented as a check on subsequent documentation commits.
5. Keep PR #238 Draft; independent review, owner acceptance and signing compatibility are not satisfied.

---

# NOUS — active checkpoint 2026-12-18: Build381 recovery candidate

**Main baseline:** `40a2357c6f42c8086fbd89515502a6fa19c1250c` — Build378 / versionCode 378.
**Candidate branch:** `build381/recovery-candidate-20261218`.
**Candidate source SHA:** `16062dd423e967d0f77db86947772937a092d2d7`.
**Target identity:** Build381 / `1.10.327` / versionCode `381` (designed to upgrade Build380; not yet APK-verified).
**Scope:** Build381 GUI and provenance, Gemini Nano keyless-first startup, configured-provider selection when no provider preference exists, owner-controlled first-run setup prompt, unsupported-capability fallback for unary and pre-first-chunk streaming, and corrected vertical model-guide actions.
**Current validation:** Android Full/Lite, lint, R8 and APK assembly/size are pending; process-death/no-replay and continuity are running; docs hygiene is queued. Evidence is tied to code head `16062dd423e967d0f77db86947772937a092d2d7`. Historical branch checks are not evidence for this reconstructed candidate.
**Next:** open a PR against main, let exact-head workflows complete, inspect failures and diagnostics, correct and rerun; then retrieve and verify both APKs before owner device testing. Do not merge until independent review and all merge gates are satisfied.

See [BUILD381_RECOVERY_CANDIDATE_2026-12-18.md](BUILD381_RECOVERY_CANDIDATE_2026-12-18.md) for the scoped recovery record.

---

# Live checkpoint — 2026-12-17 handset research and APK direction

**Main at research start:** `69684f4ec729465f2bf2d26651dd1b39f794cf97`.
**Handset research:** [HANDSET_COMPATIBILITY_AND_APK_TIERS_2026-12-17.md](HANDSET_COMPATIBILITY_AND_APK_TIERS_2026-12-17.md).
**Owner device:** Galaxy S23 is the reference Android handset. Google's current ML Kit direct Gemini Nano/agent matrix does not list S23; Samsung Galaxy AI feature availability is not proof of third-party AICore model access. Treat S23 as a strong Android/local-runtime candidate, but direct AICore agent availability as unconfirmed; probe actual firmware/runtime.
**Packaging decision:** Lite remains the default, lean, model-independent app. Full is the optional local-inference/power-user edition. Do not bundle large foundation models in either APK; Full may offer explicit, separately downloaded models after device/runtime/memory/storage checks. Lite must still answer via supported keyless/free routes when local models are absent.
**Market finding:** public sources do not provide a reliable universal count of globally active third-party on-device GenAI-capable phones. Google's ML Kit matrix names dozens of model families across multiple Nano generations, but includes tablets/Chromebooks and conditional rollout; do not translate it into a global installed-base percentage. Omdia/IDC 2026 market forecasts and Counterpoint spec research reinforce the need to support broad midrange/budget Android through Lite.
**CI / PR state:** PR #204 Android Full/Lite job 154660559528 remains in progress on head 0e1f7061452a9126ec6a9d4eb2a335448048f88a; docs hygiene, continuity and process-death checks passed on that head. Do not merge until Android job completes, current-main reconciliation is verified, and required independent review/approval is satisfied. #210, #211, #221, #222, #223 have historical exact-head passing checks but conflict with newer main; rebase/port and rerun exact-head gates. Current main after this checkpoint's research commit will trigger fresh documentation/recovery validation.
**Test build:** owner is testing the verified Build378 Full/Lite debug APKs. Physical device installation/acceptance is pending owner feedback; do not call it passed.
**Next actions:** (1) finish #204 exact-head Android CI and inspect its results; (2) reconcile #210 keyless router/catalog, #221 trusted executor, #223 permission-safe SMS/Bluetooth and #222 emulator reliability against main without overwriting useful work; (3) continue #211 local FunctionGemma as optional Full-only research, not a blocker; (4) keep #199 parser and #203 chat/provenance plus dependency updates moving after conflict resolution; (5) produce a new mainline Full/Lite artifact only after merges and exact-main CI, then verify APK metadata, sizes and hashes.

---

# Live checkpoint — 2026-12-17 20:50 UTC

**Main:** `b2b552d6a85a550773e19326586fdac8844154d2` (PR #212 merged).
**Current test artifact:** Build378 / 1.10.324 / versionCode 378, Full and Lite debug APKs built from this exact main SHA. This is an interim testable mainline build, not Build380.
- Full: 49,988,742 bytes; SHA-256 `5db46d5a00f8a5544be230ad28142444070d5f8520c9f7ceeb765512293b47a4`.
- Lite: 28,952,716 bytes; SHA-256 `34b00ae059b25db4beabb14deb169692ce8cd6d1e2a374f01b3633dd2f57b5e1`.
- Artifact ZIP: 66,914,255 bytes; SHA-256 `a9668d2d805a693f5b174b302f98c21b56bdafb23577c09b7d6b0465c977b717`.
- Source Android CI run `50150690547`: Full/Lite unit tests, lint and APK assembly **passed**. Process-death/no-replay run `50150691065`: **passed**. Recovery snapshot run `50150690518`: **passed**. Docs hygiene and continuity also **passed** on this main commit.
- The APK artifact was downloaded and ZIP contents / per-APK byte sizes / SHA-256 values verified. Physical-device installation and acceptance have not yet been performed.

## Integration queue after PR #212
- #212 merged as `b2b552d6a85a550773e19326586fdac8844154d2`; assistant-role/AppFunctions probe is now on main.
- #204 combined security/restore/credential candidate is mergeable against main; its cancelled Android Full/Lite job was re-run as job `154660559528` and is currently in progress. Do not merge until exact-head Android CI and all required gates pass.
- #210 Build380, #211 FunctionGemma, #221 trusted execution, #222 emulator recovery and #223 SMS/Bluetooth safety have passing historical exact-head CI records but now conflict with main after #212. Reconcile/port changes and rerun exact-head gates; do not force merge.
- #205 Gradle bootstrap, #203 chat/provenance, #201/#200/#199/#195 older security work remain to be reconciled. #201 is superseded by #205; #195/#200 are consolidated in #204. Preserve useful changes, avoid duplicate merges.
- Current open PR count after #212 merge: 12. No other PR is merged by this checkpoint.

## Research update
See [ANDROID_AGENT_RUNTIME_RESEARCH_2026-12-17.md](ANDROID_AGENT_RUNTIME_RESEARCH_2026-12-17.md). Key findings: AICore/Gemini Nano is a device-dependent keyless local route; Gemini Nano 4 function calling is experimental and only proposes tools; ML Kit Agent API is preview and requires eligible Android 14+ devices; LiteRT-LM is a broader optional local runtime with larger model/storage costs; A2A and MCP require explicit trust, authentication and egress controls. Keep NOUS's trusted executor as the only authority for Android actions.

---

# Active NOUS Agent Handoff

**Live checkpoint:** 2026-12-16 02:28 UTC, verified against live GitHub refs, Actions and build artifacts.
**Current main before this timezone-import repair commit:** 7d06a77497857bd26da3e9e8b5d0810e89c4528c. Main docs hygiene and recovery snapshot passed; Android source verification and continuity failed with a missing timezone import in ci/check_agent_state.py. The import is corrected in this commit; rerun all gates on the new SHA.
**Dropbox:** Paper revisions 117/289/216/213 are synced to parent 4426258. Build378 archive remains verified; refresh the Paper checkpoint after main validator repair passes.
**Owner direction:** keep independent workstreams moving; do not wait idle for CI; do not merge without exact-head evidence, current-main reconciliation, independent review and owner authorization.

## Current live integration status

### Mainline baseline
- Latest integrated application remains **Build378**, version **1.10.324**, versionCode **378**, app source b3f969c62f8faea92257b52856cb43a7dbda673f.
- Full APK: 49,988,742 bytes; SHA-256 afbd0068f312bb5ee1882f7971ea5aa7f9a7d21e688f1b367323d7357a7aa770.
- Lite APK: 28,936,332 bytes; SHA-256 9f1fba0b2ecd89991b1de9c6985fa1d5de84f75c4b660b7efa425a6282f8e0a8.
- The new process-registry timestamp validator is being repaired after a missing timezone import caused both source verification and continuity validation to fail before tests ran.

### PR #204 — security, restore and credential durability
- Branch integration/pr195-combined-mainline-20261215; exact head 440d28c0885295b76febd6d562bcd5cfdceb038f; 54 ahead / 24 behind.
- Docs hygiene 49699092307 and continuity 49699092247 passed; process-death/no-replay 49699092336 passed.
- Android Full/Lite 49699092316 remains in progress.
- Restore-policy test expectation corrected to IllegalArgumentException, matching Kotlin require() in production.

### PR #205 — bounded Gradle bootstrap hardening
- Branch integration/pr201-gradle-bootstrap-mainline-20261215; exact head 9fd37711a034d828fb7f42f7761f1ac2c8579e41; 55 ahead / 20 behind.
- Android Full/Lite 49699616243, Linux bootstrap 49699616218, Windows bootstrap 49699616260, docs 49699616382 and continuity 49699616310 passed. Process-death/no-replay 49699616290 remains active.
- Android CI produced a PR merge-ref build from source commit e49138fcd9c923a18cf43f834628e50dfbb5f4f1 (parents: main 4426258 and PR head 9fd3771). Full/Lite are debug-only, versionName 1.10.324 / versionCode 378; they are not Build379 or a new GUI release.
- Full APK: 49,988,742 bytes, SHA-256 f47a51a1c9aeb155fb9e1acb1108f95cfd7c2b14d8c09d8994b5c11f7f9c30f3. Lite APK: 28,936,332 bytes, SHA-256 ccfc0c2b45fd0a74bdcde6b8a6a8c9e50b3d2b9a7e24c3a6a6e1c8b2b9a1d7a5.
- All APK ZIP entry payloads match Build378; whole-file hashes differ due signing/ZIP metadata. SBOM contains 296 components; OSV scan returned no findings.
- Gradle diagnostics contain 557 warning lines, primarily AGP/plugin deprecations. Track the upstream toolchain warnings before Gradle 10/11; do not misclassify them as app-source defects.
- Three CodeRabbit inline findings are resolved; independent review/approval remains required.

### Remaining workstreams
- PR #199 parser/archive security: head 6a01e1395d7212dcb689efd45cfadd7b53f606e3; 121 ahead / 102 behind; GitHub mergeable=false / dirty; 17/17 inline review threads resolved; no exact-head CI. Port only minimal coherent parser/archive changes.
- PR #203 chat-first GUI/provider provenance: head 66cbd34c8d130046fe346b9f03823615fd488fc4; 72 ahead / 102 behind; GitHub mergeable=false / dirty; 9/9 inline review threads resolved; latest provider-label sink fix lacks exact-head CI. Port only minimal UI/provenance changes.
- PR #195/#200 are superseded by #204; PR #201 is superseded by #205.
- Branch-protection read remains unavailable (GitHub API 403); do not claim settings were verified or changed.

## Immediate next actions
1. Verify the timezone-import repair with main docs hygiene, continuity and Android source verification.
2. Monitor PR204 Android 49699092316; process-death passed.
3. Monitor PR205 process-death 49699616290; Android, Linux/Windows bootstrap, docs, continuity, SBOM and OSV passed.
4. Reconcile #204 (24 behind) and #205 (20 behind) with current main without overwriting candidate code; rerun exact-head gates after reconciliation.
5. Obtain fresh independent review and authorized approval; resolved inline comments are not approval.
6. Refresh Dropbox Paper after main validator repair passes; keep Build378 as the last verified integrated release until a new mainline Full/Lite build is verified.

---

## Current verified release baseline

- Latest integrated application remains **Build378**, version **1.10.324**, versionCode **378**, app source `b3f969c62f8faea92257b52856cb43a7dbda673f`.
- Full APK: 49,988,742 bytes; SHA-256 `afbd0068f312bb5ee1882f7971ea5aa7f9a7d21e688f1b367323d7357a7aa770`; package `com.aetherai.app`.
- Lite APK: 28,936,332 bytes; SHA-256 `9f1fba0b2ecd89991b1de9c6985fa1d5de84f75c4b660b7efa425a6282f8e0a8`; package `com.aetherai.app.lite`.
- Build378 exact-main Android CI run `49412900410`; these are the latest verified integrated APKs. No Build379 mainline APK or physical ARM64 acceptance is verified.

## Live mainline checks and continuity repair

Main is currently `4ca8293bb351e2e453e3ef00e3e088be2d470b08`.
- Docs hygiene run `49682219201`: **passed**.
- Recovery snapshot run `49682219141`: **passed**.
- Continuity run `49682219116`, job `153034261917`: **failed** before regression tests because the machine ledger has invalid UTC timestamp formatting, missing candidate fields/invalid status, one unsupported check status, and five GitHub Actions records without job IDs.
- This is a confirmed documentation/ledger defect, not an application failure. The exact validator output is recorded in this checkpoint; repair the ledger and rerun the continuity gate on the resulting main SHA.

## Live integration queue — exact current heads

| PR | Workstream | Exact head | Ahead / behind main | Exact-head validation | State |
|---|---|---|---:|---|---|
| #204 | Combined scheduler/restore/owner-action + credential durability | `5e96edca41d18608c6bd2e4c105258979c13e975` | 53 / 19 | Android run `49672683674` in progress; process-death `49672683600`, docs `49672683601`, continuity `49672683651` passed | Candidate; reconcile 19 main commits, finish Android CI, fresh review/approval |
| #205 | Gradle 9.9.4 bounded POSIX/Windows bootstrap | `c24403cd01cfee14b2476228faeff6af33fe267a` | 41 / 15 | Android `49680568060` passed; Linux `49680568039`, Windows `49680568222`, docs `49680568107`, continuity `49680568003` passed; process-death retry in progress | Candidate; emulator retry, Gradle/Kotlin compatibility disposition, fresh review, mainline reconciliation |
| #199 | HTML/CDATA parser and bounded document extraction | `6a01e1395d7212dcb689efd45cfadd7b53f606e3` | 121 / 97 | No exact-head workflow runs | Blocked; preserve unique parser/archive fixes, reconcile carefully, validate |
| #203 | Minimal chat/progressive route disclosure and provider attribution | `373a990a3425af20c983a007b5bbfe6810eeb308` | 70 / 97 | No exact-head workflow runs; PR currently non-mergeable | Blocked; reconcile UI/provenance scope, validate accessibility and exact head |

Historical PRs #195 and #200 are Draft/superseded by combined candidate #204; do not merge independently. Historical PR #201 is Draft/superseded by #205; do not merge independently.

## Exact-head forensic findings

- PR #204: process-death/no-replay, docs hygiene and continuity all passed on exact head `5e96edc`; Android Full/Lite run `49672683674` remains in progress. No artifacts yet.
- PR #205: Android Full/Lite run `49680568060` passed on exact head and produced branch artifacts: APK archive `16945802979`, diagnostics `16946352483`, supply-chain evidence `16945952884`, source archive `16945623449`. Artifact metadata exists, but APK package/version/size/SHA verification is still pending. These are branch artifacts, not mainline release assets.
- PR #205 process-death initial attempt failed because the emulator lost Android system services (including `settings` and `activity`) and the foreground probe timed out; logs show emulator/ADB instability, not a confirmed NOUS replay assertion. Failed job was rerun; current retry job `153043000529` is in progress on the same exact source head.
- Gradle 9.9.4 remains a compatibility exception with Kotlin 2.4.21; the fully supported Gradle range documented by the project ends at 9.7.0. Require an explicit compatibility disposition and warning review before merge.
- PR #199 and #203 are substantially diverged from main; do not merge wholesale or treat ancestor CI as current evidence.

## Merge and release gates

1. Repair `docs/agent-state.json` and rerun continuity on the resulting main SHA.
2. Continue #204 Android CI and #205 process-death retry; inspect completed logs and artifacts without restarting active jobs.
3. Verify PR #205 APK package/versionCode/variant/size/SHA from its exact-head artifact before calling its branch artifacts verified.
4. Reconcile #204 and #205 with current main's documentation-only commits, then rerun all affected exact-head gates.
5. Obtain fresh independent review; verify required review and status-check protection. Main reports protection enabled but no required status-check contexts were present in the branch metadata.
6. Continue independent #199 parser and #203 UI/provenance reviews while builds run. Do not claim any of these workstreams merged.
7. After an approved merge, verify resulting main SHA, post-merge CI, artifact provenance and hashes. Physical ARM64 acceptance remains separate.

## Next exact action

Repair the machine ledger schema defects listed above, record the live main SHA and exact run/job IDs, then rerun the continuity gate. In parallel, continue monitoring #204 Android CI and #205 process-death retry; do not idle or merge on stale evidence.

---

**Live checkpoint:** refreshed December 15, 2026 against live GitHub refs.  
**Observed main immediately before this documentation refresh:** `bbda83e36e18bd5df429111a09dc4a013f0952fa`; re-fetch main after this checkpoint commit.  
**Owner direction:** continue forensic review, repair confirmed defects, keep independent workstreams moving, and finish validated work into main. Do not wait idle for CI, do not leave new branches parked, and do not claim branch-only work integrated.  
**Authority:** live GitHub refs, current source, exact-SHA workflow evidence and owner instructions. Dropbox is an archive/mirror layer; the current source/documentation mirror is not yet verified against the live main SHA.

## Current verified release baseline

- Latest integrated app: **Build378**, version **1.10.324**, versionCode **378**, app source `b3f969c62f8faea92257b52856cb43a7dbda673f`.
- Full APK: **49,988,742 bytes**, SHA-256 `afbd0068f312bb5ee1882f7971ea5aa7f9a7d21e688f1b367323d7357a7aa770`, package `com.aetherai.app`.
- Lite APK: **28,936,332 bytes**, SHA-256 `9f1fba0b2ecd89991b1de9c6985fa1d5de84f75c4b660b7efa425a6282f8e0a8`, package `com.aetherai.app.lite`.
- Build378 Full/Lite Android CI: run `49412900410`; APK sizes and hashes were independently verified. **No Build379 APK is verified.**
- Latest successful process-death/no-replay evidence remains run `49373621544` on older source `cb82bdb343488f97c329a5cf49917a461e891f6c`, not Build378 or current main.
- On main `27f67fe9cda5bda80f819c47f03185b89676bc6b`, Docs hygiene run `49650001823`, Continuity Gate run `49650001652`, and Recovery Snapshot run `49650001722` all passed. Snapshot artifact `16930973342`, SHA-256 `c5f942a1bc8e12acb7411849f55ac886f3b9471bf3bbdaac75b02fef2ad80ab5`, expires 2027-01-14.
- The preceding docs checkpoint `49b36ec9867ed29958ef9ddcb404deb343889aa0` passed Docs hygiene but initially failed Continuity because process_registry entries lacked job IDs. The ledger was repaired; Continuity and Docs hygiene both passed on `27f67fe9cda5bda80f819c47f03185b89676bc6b`. This failure is closed with exact passing evidence.
- Physical ARM64 owner-device acceptance remains pending.

## Live integration queue — observed 2026-12-15 21:20 UTC

| PR | Workstream | Exact head | Ahead / behind main | Review threads resolved / open | Exact-head CI | State |
|---|---|---|---:|---:|---|---|
| #195 | Scheduler, restore and owner actions | `94cb221992057d8f8699b9e807ea92f78c979cfd` | 575 / 67 | 87 / 0 | Not found | Blocked; must inherit #200 credential fence |
| #199 | HTML/CDATA parser security | `ba8c9f0dfc4c348ffefd1f0f7ad43a4ea731e6a9` | 114 / 68 | 17 / 0 | Not found | Blocked pending validation/reconciliation |
| #200 | Credential durability | `5c42af63696be24648852a03895c764683cd58c3` | 147 / 68 | 19 / 0 | Not found | First security integration candidate |
| #201 | Gradle/recovery infrastructure | `7f99e3686626e800427afc4924feca4878f18e9f` | 92 / 68 | 26 / 0 | Not found | Blocked pending validation/reconciliation |
| #203 | Minimal chat/progressive route details | `e7384b85502169d70acc36fd4b76e1e164d31f96` | 55 / 68 | 9 / 0 | Not found | Blocked pending validation/reconciliation |

All five PRs remain open, diverged from main and reported non-mergeable. All **158/158** inline review threads are resolved. Latest review submissions are COMMENTED, with zero approvals on the current heads. Branch-protection settings could not be read through this integration (403); verify the approval requirement in GitHub before merging. PR #202 remains closed/superseded.

## New forensic repairs committed

### PR #200 — credential durability

Current branch head: `5c42af63696be24648852a03895c764683cd58c3`.

- The shared preference writer fence covers credential save/read-back/cleanup and backup/restore snapshot publication.
- Added a fail-closed recovery gate for the case where both the primary credential commit and compensating rollback fail. Both credential domains and the shared vault state are marked unverified; ordinary writes are blocked until restart/re-read, and authenticated owner-selected backup restore remains the recovery override.
- Added regression coverage for confirmed versus unconfirmed rollback and unrelated exceptions.
- Code commits: `6dd997b3d40c3fa35586c2131fa09d7b88e85046`, `172a73de34bf148371d92ad0baad1a231321ba9c`, `16b4d2336350065b9d21c4c0bd8bfe7622f04c99`. Workstream repair documentation and PR description were synchronized.
- Exact-head Full/Lite, process-death/no-replay, docs hygiene, continuity and fresh independent review are still required.

### PR #201 — bounded Gradle bootstrap

Current branch head: `7f99e3686626e800427afc4924feca4878f18e9f`.

- The production downloader now rejects NaN/infinite environment timeout and retry values, non-finite explicit deadlines, and negative/non-finite explicit retry delays. Zero retry delay remains supported for deterministic tests.
- Added regression coverage for NaN, positive/negative infinity and invalid retry delays.
- Code commits: `95b454105ee568a1482277cc24f8ac954003331f`, `ab7f8c7b98c1920d7beb7df3476ac083c890e015`, `873ac3989f13c6f2be9545258c28d8c7f1af4424`. Workstream hardening documentation and PR description were synchronized.
- Exact-head Full/Lite, process-death/no-replay, docs hygiene, continuity, Windows runtime and fresh independent review are still required.

### Independent source reviews

- #199 parser implementation and regression tests were inspected. The parser uses bounded input, safe-prefix behavior, explicit CDATA segments, raw-text handling and monotonic scanning; no additional confirmed defect was established in this pass. Exact-head CI remains absent.
- #203 GUI source was inspected. Fallback reason remains visible, verbose route order/attempt trace is collapsed behind progressive disclosure, and actual serving-provider attribution is not inferred from the configured provider. Physical accessibility/device acceptance and exact-head CI remain pending.
- Historical #201 process-death run `49463681995` failed at the foreground probe launcher timeout after emulator boot/system instability. It did not report a NOUS replay assertion failure; it remains a failed infrastructure-sensitive gate, not a pass.

## Integration order and execution rules

1. Validate #200 on its exact current head, obtain fresh independent review, then reconcile it against live main.
2. Integrate the complete #200 credential fence before reconciling #195. Preserve scheduler/restore behavior and the restore-lock ordering; never accept either overlapping file wholesale.
3. Continue #199 parser review and #203 GUI validation independently while #200/#201 checks run.
4. Continue #201 Linux/Windows bootstrap and recovery-snapshot validation independently; keep #202 closed.
5. Reconcile each PR against the latest main SHA. No merge until exact-head gates, review, conflicts and branch-protection requirements pass.
6. After every merge, verify the resulting main SHA and run applicable mainline checks. Build and verify a new Full/Lite release only from validated main.
7. Reconcile Dropbox source/docs and archive artifacts by exact SHA/hash. Physical ARM64 acceptance remains a separate gate.

## Exact next actions

- Start or request fresh exact-head Full/Lite, process-death/no-replay, docs hygiene and continuity validation for #200 and #201; inspect logs and distinguish app assertions from emulator/system failures.
- Continue forensic review and targeted repairs on #195, #199 and #203 without waiting on those workflows.
- Reconcile the current branch heads with live main and request fresh review on updated code.
- Keep the Build378 artifact baseline intact until a later mainline build is verified. Do not claim Build379 or Dropbox-current status prematurely.
- Update this handoff and `docs/agent-state.json` after each meaningful milestone.

---

## Historical checkpoint (superseded; historical record only) — 2026-12-15 03:55 UTC (authoritative; re-fetch live refs before acting) (superseded; not authoritative)

- Main checkpoint observed before this handoff update: `3f0d164df1299e37ae9ae1a48386959dd849da61`. The ledger and this handoff update create newer documentation commits; always fetch the live main ref at the start of the next session.
- Cross-chat recovery protocol: `docs/CONTINUITY_RECOVERY_PROTOCOL.md`.
- Automated recovery monitor: `.github/workflows/agent-recovery-snapshot.yml`, scheduled every 15 minutes and manually dispatchable. It is read-only and uploads a JSON snapshot artifact for 30 days.
- First automated snapshot succeeded: run `49444960865`, artifact `16835535156`, SHA-256 `93b8f56212abe695c4775b5634a3703aa034ea07f3ad15292384fa549dfe5e89`. It captured six open PRs and eleven active jobs; snapshot main SHA was `4b04668ae2f5f2b70535350beec3c5b045b827f8`. Prefer any newer scheduled snapshot when available.
- Collector/tests: `ci/snapshot_agent_processes.py`, `ci/test_snapshot_agent_processes.py`. The monitor cannot preserve uncommitted local workspace changes or resurrect a lost interactive session.

### Active PRs and exact current heads

| PR | Workstream | Exact head | Current exact-head checks |
|---|---|---|---|
| #200 | Credential rollback integrity and shared settings writer lock | `36e3ccd7501147b8e3105d5a5546822370ed8bbb` | Full/Lite `49446926183` and API 30 process-death `49446926152` in progress; docs `49446926252` and continuity `49446926154` passed. Earlier `847f82` runs were cancelled after the branch advanced; do not attribute them to this head. |
| #195 | Scheduler, owner actions, SMS, restore, updater and durable policy | `5b751316f2e50a4f0fbae9e6455554e50a8d4b7c` | Full/Lite `49446399921` and process-death `49446399906` in progress; docs `49446399893` and continuity `49446399898` passed. Race tests assert only the first startup read, preserve the async supersession test and surface worker exceptions. |
| #199 | Linear HTML/CDATA parser | `3fc9a9c2479ad65fce8686ec0ac03f46c7532674` | Full/Lite `49446921166` and process-death `49446921257` in progress; docs `49446921237` and continuity `49446921098` passed. |
| #201 | Gradle wrapper-only security update | `32b1e9944aa6225fce714f95f8865b5401a774b7` | Full/Lite `49447080554` and process-death `49447080549` in progress; docs `49447080653` and continuity `49447080648` passed. Includes interruptible urllib child transfer, slow-trickle deadline regression and `--warning-mode=all` warning summary. |
| #202 | Isolated Gradle/AGP/Kotlin toolchain trial | `d1b42a7da3f08d7f070ef700fb3c50fc13bdffad` | Full/Lite `49447170073` and process-death `49447169996` in progress; docs `49447170010` and continuity `49447170133` passed. The child-process urllib fallback and slow-trickle regression are now ported here too. Keep isolated; do not merge alongside #201. |
| #203 | Build379 progressive route-details GUI | `b104692e605aa9ce3859f5530db2781c7b087cac` | Full/Lite `49446935287` and process-death `49446935259` in progress; docs `49446935266` and continuity `49446935286` passed. Includes provider-agnostic execution provenance, 11sp route metadata legibility and regression coverage. |

### Integration and review state

- All six PRs reported mergeable=true at the last live inspection. Re-fetch current PR heads and mergeability before merging because main and branch heads continue to advance.
- PR #200 remains first integration target. The quota manager routes quota commits through `AetherSettingsPreferenceWriteLock.commit`; `restoreWorkspaceData` and `rollbackSystemRestore` use `backupPreferenceFile(context, fileName)` so credential-bearing `aether_settings` restore writes share the same commit fence. The acceptance contract verifies both restore call sites.
- #200 CodeRabbit comments on stale handoff/ledger and old run attribution were resolved. The most recent CodeRabbit review is still on older commit `2b86602`; a fresh review was requested on the current PR but has not yet been returned.
- PR #195 follows #200 because the branches overlap in vault, MainActivity and process-death infrastructure. The scheduler test's failure came from asserting the startup-disabled state on a later legitimate async read; the hook now asserts only the first callback. Preserve both scheduler race tests.
- #199 parser and #203 GUI continue independently. GUI remains a priority: minimal, polished, adaptive and fluid; readable metadata; accessible controls; reduced-motion support; no always-running expensive effects.
- #201 and #202 are mutually exclusive toolchain paths. Keep #202 isolated; compare actual warning output, KSP compatibility, Full/Lite sizes and process-death results before choosing either.

### Deferred work — retain in active queue

- **PR #159 Phase 0 plan refresh:** refresh all five original plans against current Build378/main architecture, owner settings and authorization boundaries; remove stale API/library references; preserve owner-only settings gates. Record destination and verification for each plan.
- **PR #163 OpenRouter OAuth atomicity port:** after credential-vault integration (#200/#195), port the bounded AtomicFile OAuth transaction journal, PKCE account validation, read-back verification and rollback/recovery tests onto the current vault. Do not merge the obsolete branch wholesale.
- These remain deferred until a successor PR or verified completion is recorded in `docs/agent-state.json`.

### Current release baseline

- Build378 remains the latest verified mainline APK baseline: version 1.10.324, versionCode 378, source `b3f969c62f8faea92257b52856cb43a7dbda673f`.
- Full APK: 49,988,742 bytes; SHA-256 `afbd0068f312bb5ee1882f7971ea5aa7f9a7d21e688f1b367323d7357a7aa770`.
- Lite APK: 28,936,332 bytes; SHA-256 `9f1fba0b2ecd89991b1de9c6985fa1d5de84f75c4b660b7efa425a6282f8e0a8`. Four Build378 archives remain verified in Dropbox.
- Build379 remains a PR #203 candidate. No Build379 APK is yet claimed as a current-head verified mainline artifact. Physical ARM64 owner-device acceptance remains pending.

### Immediate continuation

1. Poll the 12 exact-head Full/Lite and process-death jobs in `docs/agent-state.json`; inspect failed test XML and emulator diagnostics, not just summary conclusions.
2. PR #200 first: wait for exact-head Full/Lite and process-death, then fresh independent review; merge only if all gates pass.
3. Diagnose PR #195 with the first-callback-only startup hook and preserved async supersession test; reconcile it after #200.
4. Keep #199 parser and #203 GUI moving while builds run; validate #201 slow-trickle fallback and compare #202 only as an alternative.
5. After validated merges, build a new Full/Lite APK from exact main, verify package/version/size/signer/SHA-256, and archive APKs, source, diagnostics and SBOM in Dropbox.


## Historical checkpoint — 2026-12-15 02:08 UTC (authoritative; read this first) (superseded; not authoritative)

### Continuity recovery is now implemented

- New protocol: `docs/CONTINUITY_RECOVERY_PROTOCOL.md`, committed as `0e99e618c84590c15c9493e429effafd74c9368c`.
- Live process registry: `docs/agent-state.json`, updated at commit `afe421024c688a12a6f02f9c3b04cbe134da08fa`. It records nine recovered GitHub Actions run IDs, exact PR heads, job IDs, statuses and next actions.
- Current main SHA at this checkpoint: `afe421024c688a12a6f02f9c3b04cbe134da08fa`. The Build378 application source and APKs are unchanged; this is documentation-only continuity work.
- Recovery rule: query actual GitHub/connected task state before restarting. A new chat cannot inherit arbitrary in-flight tool execution or uncommitted local workspace state, but GitHub Actions jobs continue independently and can be recovered by run/job ID.

### Mainline and release baseline

- Build378 / 1.10.324 / versionCode 378 source: `b3f969c62f8faea92257b52856cb43a7dbda673f`.
- Exact-main CI `49412900410` passed Full/Lite tests, lint, R8, APK assembly, size budgets and SBOM. Verified APK sizes and SHA-256 hashes remain in `docs/agent-state.json`.
- Full APK: 49,988,742 bytes; SHA-256 `afbd0068f312bb5ee1882f7971ea5aa7f9a7d21e688f1b367323d7357a7aa770`.
- Lite APK: 28,936,332 bytes; SHA-256 `9f1fba0b2ecd89991b1de9c6985fa1d5de84f75c4b660b7efa425a6282f8e0a8`; 423,796 bytes under the 29,360,128-byte ceiling.
- Four Build378 archives are in Dropbox; Dropbox content_hash is not SHA-256. Physical ARM64 owner-device validation remains pending.

### Active PRs and exact current heads

| PR | Workstream | Exact head | Recovered CI state |
|---|---|---|---|
| #200 | Credential rollback integrity and process-wide aether_settings writer lock | `75453ccd5531d2d3ed852b085b2ab6ac08b24b8f` | Full/Lite run `49441884289` and API 30 process-death run `49441884123` are in progress; docs and continuity passed on this head. Merge before #195 only after exact gates and review pass. |
| #195 | Scheduler, owner actions, SMS, restore, updater and durable policy | `e8dd33266952a8a450ba7beb82c60e592538f154` | Full/Lite `49441892785` and process-death `49441892576` are in progress; docs and continuity passed. Review threads currently all resolved. A lock-order helper and source-contract test centralize restore → policy → reconciliation preference ordering. The callback's generation-only read intentionally uses the policy lock without restore because it does not inspect restore-owned state. |
| #199 | Linear HTML/CDATA parser | `d0b0cda854d46d42b9d8cd731157aa45a6b3a331` | Full/Lite `49442516183` and process-death `49442516260` are in progress; docs and continuity passed. |
| #203 | Build379 progressive route-details GUI | `2180fa092a525985c38888cdde22fff838d48109` | Full/Lite `49442382537` and process-death `49442382278` are in progress; docs and continuity passed. Existing Build379 artifacts were built on an earlier application-code head; latest-head artifact must be regenerated after final merge. |
| #201 | Gradle 9.9.4 wrapper-only security option | `10d49aad7ba5c6bbde974caf66407c30441320ce` | Full/Lite passed run `49440246959`; process-death `49440247435` remains in progress. Alternative only; compare against #202 and do not merge both. |
| #202 | Isolated Gradle 9.9.4 / AGP 9.4.1 / Kotlin 2.5.0 trial | `e69c702e8db2ec1f3490c48c5a5124798b0e7a6d` | Current exact-head checks not yet observed. Keep isolated until warning-mode output, KSP compatibility, Lite size and process-death are verified. |

### Merge blockers and next integration order

- Main has advanced five documentation commits beyond the common code base `6392472dad5014054ba5ae73e6e095a764819c96`. Current comparisons show the PR branches are behind main; GitHub currently reports mergeable=false on the inspected snapshots. Do not interpret that as code conflicts until the actual conflict files are inspected. Sync the new continuity protocol, handoff and ledger to each active PR branch, then rerun exact-head gates.
- #200 remains the first integration candidate because #195 overlaps its credential, MainActivity and process-death changes. Merge #200 only after exact-head Full/Lite, API 30 AOSP ATD no-replay and fresh independent review pass.
- Reconcile #195 with the merged #200 code, preserving scheduler, SMS, backup/restore, updater and all owner authorization behavior; rerun all exact-head checks before merge.
- Continue #199 parser and #203 GUI independently. The GUI remains an explicit ongoing priority: keep refining the minimal, polished, fluid chat interface while preserving accessibility, low idle power and Full/Lite size.
- Keep #201/#202 as mutually exclusive toolchain candidates pending compatibility research; no production toolchain change until warning and regression evidence is complete.
- No new Build380 APK is claimed yet. Build379 branch artifacts do not include #200 credential durability changes. After integration, build a higher versionCode from exact main, verify both APKs and archive source, diagnostics and SBOM.

### Scheduler lock-order audit note

The inspected scheduler policy path already acquires the system restore monitor before the policy serialization monitor and reconciliation preference monitor. The coordinator now uses one explicit `withPolicyStateLock` boundary for reconciliation reads/enqueues/completion checks, and CI source-contract coverage checks this order. The callback's generation-only read is intentionally limited to policy serialization because it does not read restore-owned state. Treat this as a lock-order consistency hardening, not as a proven deadlock defect. WorkManager waits must remain outside the restore and policy locks.


### Deferred work preserved from superseded PRs

- **PR #159 — Phase 0 plan refresh:** closed unmerged; five plans remain to be refreshed against the current Build378/mainline architecture, owner settings, provider policy and permission model. Keep this deferred until #195/#200 security integration is complete. Do not treat the closed PR as completed.
- **PR #163 — OpenRouter OAuth atomicity:** closed unmerged and based on a superseded credential vault. Port the bounded AtomicFile OAuth transaction journal, PKCE/account validation and durable read-back/rollback tests onto the integrated credential-vault implementation after #200. Do not merge the old branch wholesale.

### Immediate continuation actions

1. Poll the nine run/job records in `docs/agent-state.json`; inspect logs on failure and distinguish emulator infrastructure failures from NOUS assertions.
2. Synchronize the continuity protocol, latest handoff and ledger into #200/#195/#199/#201/#202/#203 branches. Each new head invalidates old exact-head checks.
3. Refresh PR descriptions and request fresh review for #200 and #195 after synchronization.
4. Inspect merge conflicts and unique diffs; integrate #200 first only when green, then rebase/reconcile #195.
5. Keep #203 GUI and #199 parser moving while CI runs; evaluate #201/#202 separately.
6. Produce and verify the next mainline Full/Lite APK set after merges; archive all release evidence in Dropbox.

## Historical checkpoint — 2026-12-15 01:48 UTC (authoritative; supersedes historical sections below) (superseded; not authoritative)

### Mainline and verified artifacts

- Application source checkpoint: Build378 / versionName `1.10.324` / versionCode `378`, source SHA `b3f969c62f8faea92257b52856cb43a7dbda673f`. The live main documentation checkpoint before this handoff refresh was `550da4a062b489a2c3459b602a8e4786ed370a20`; it does not change the Build378 application source.
- Exact-main Android CI run `49412900410` passed Full/Lite tests, lint, release minification, APK assembly, size checks and SBOM generation.
- Full debug APK: 49,988,742 bytes; SHA-256 `afbd0068f312bb5ee1882f7971ea5aa7f9a7d21e688f1b367323d7357a7aa770`; package `com.aetherai.app`.
- Lite debug APK: 28,936,332 bytes; SHA-256 `9f1fba0b2ecd89991b1de9c6985fa1d5de84f75c4b660b7efa425a6282f8e0a8`; package `com.aetherai.app.lite`. Lite is 423,796 bytes below the 29,360,128-byte ceiling.
- Build378 installer, source, diagnostics and supply-chain archives are uploaded to canonical Dropbox folders. File IDs, sizes and Dropbox content_hash values are recorded in `docs/agent-state.json`; Dropbox content_hash is not SHA-256. The independent APK and GitHub archive SHA-256 values remain recorded separately.
- Process-death/no-replay last passed on `cb82bdb343488f97c329a5cf49917a461e891f6c`; no new pass is claimed for current main. Physical ARM64 owner-device acceptance remains pending.

### Active workstreams and current gates

| PR | Workstream | Current code head | Current state |
|---|---|---|---|
| #200 | Credential durability, SharedPreferences writer lock and process-death CI profile | `cf07a63ec357e57208afcabe0797e3544666e22e` | Full/Lite and API 30 AOSP ATD process-death running; docs and continuity passed on prior exact head. All previous review threads resolved; fresh review requested. A ledger-only sync to current main is committed as `39653338cafdf49d482199568d98d7ed6a48e63f`; exact-head checks must complete on the latest branch head. |
| #195 | Scheduler durability, owner actions, SMS, restore and updater security | `73d1df96f2058becf2c8cfbb8e2527a6ba8cc6f9` | Full/Lite and process-death running; docs and continuity passed. All 45 prior review threads resolved. Overlaps #200 in SecureKeyVault, MainActivity and the process-death script; reconcile rather than merge independently. |
| #199 | Linear/context-aware HTML and CDATA parsing | `6961e66577cb2f7af5bbb77e379195eff5863e2f` | Full/Lite and process-death running; docs and continuity passed. All prior review threads resolved. |
| #201 | Gradle 9.9.4 wrapper-only security alternative | `10d49aad7ba5c6bbde974caf66407c30441320ce` | Full/Lite and process-death running; docs and continuity passed. Portable bounded downloader and bootstrap tests were ported into #202. Keep as an alternative; do not merge both toolchain candidates. |
| #202 | Isolated Gradle 9.9.4 / AGP 9.4.1 / Kotlin 2.5.0 trial | `5deac26d6513e2023f717ca11b0bf20ad2a63c7c` | Full/Lite queued, process-death and docs checks running, continuity passed. Parser, checksum, duplicate-property and portable bootstrap hardening committed. Treat as a compatibility trial; inspect `--warning-mode all`, KSP behavior and Lite budget before any production promotion. |
| #203 | Progressive route-detail disclosure and Build379 GUI polish | `83438d6746986813cc4fde0f46491f37a3a38461` | Build379 / 1.10.325 / versionCode 379. Full/Lite and process-death running; docs and continuity passed. Route details are collapsed by default, expand with a short fade/size transition, and expose diagnostics copy as a button. |

### Integration order and operating rules

1. Finish #200 exact-head Full/Lite and AOSP ATD process-death. If both pass and fresh review is clean, integrate #200 first.
2. Reconcile #195 against #200's stronger credential rollback and shared-writer lock before merging scheduler/SMS/restore changes. Preserve all unique functionality and rerun exact-head tests.
3. Finish #199 parser validation and review; do not let a stale continuity ledger block source verification.
4. Finish #203 Build379 GUI Full/Lite, size, process-death and physical-device visual acceptance.
5. Keep #201/#202 isolated until the compatibility and warning evidence is conclusive. Never merge both toolchain alternatives.
6. Continue parallel research, coding and documentation while CI runs. A failed emulator startup is a failed acceptance gate, not proof of an application assertion failure and not a pass.

## Historical checkpoint — 2026-12-14 22:28 UTC (authoritative; supersedes historical sections below) (superseded; not authoritative)

### Mainline and release evidence

- Current main SHA: `159e88e92e689749839cbd2ec81bae9de85f53fe`.
- Last verified integrated app: Build378 / `1.10.324` / versionCode `378`. Full debug APK 49,972,358 bytes (SHA-256 `1a5736f32da00911e9b3805e9aa1303bc0691df77d132d1cdc412d62c60687b1`); Lite 28,936,332 bytes (SHA-256 `0d5021ab2bd437adea511a68e94f00f592f8cb48df69194e1ff9440eaca13896`). Lite has 423,796 bytes headroom under 28 MiB.
- Build378 app checkpoint `cb82bdb343488f97c329a5cf49917a461e891f6c` passed Full/Lite and process-death/no-replay. Main's later process-death host harness now waits up to 90 seconds for launcher startup and uses `am start -W`; run `49400529060` is in progress. Docs hygiene `49400529200` and continuity `49400529111` passed on current main.
- These are debug/test APKs, not production-signed releases. No Dropbox archive or physical ARM64 owner-device acceptance is confirmed.

### Active pull requests

- **PR #195** — `feature/background-scheduler-reconciliation-current-mainline`, head `70b0bd90fd2a0c88710dfb51924affd3236a7755`. Mainline sync commit `fe6ba1287c3b4dcc10c7aca411cfff926a42228a` puts current main as first parent; compare 301 ahead / 0 behind and GitHub reports mergeable=true. Full/Lite `49402955546` and process-death `49402955667` were running on the immediately preceding code head; docs hygiene `49402955527` and continuity `49402955703` passed there. The current handoff-only commit needs its own docs/continuity checks. Fresh CodeRabbit review requested. Do not merge until all exact-head gates pass.
- **PR #199** — `security/html-cdata-linear-parser-20261214`, head `67cb38426e287e92a5ed47b6d8b195dd0af41a6a`. Full/Lite `49401287535` and process-death `49401287762` running; docs hygiene `49401287435` and continuity `49401287421` passed. Current scanner bounds CDATA searches to each candidate close token and preserves literal CDATA inside title/textarea. Fresh review requested.
- **PR #200** — `security/credential-commit-durability-20261214`, head `e1ee4ab1ec9a35002a1d2021c7f138f9753787e0`. Full/Lite passed on code head `7a808272fb1aad31440c975584fcce1e6e9bd61f` (`49397558593`). Process-death failed on that old head before the NOUS probe launched because emulator `com.android.phone` repeatedly ANR'd; the slow-emulator harness update is on `e1ee...`, but a fresh process-death run is still required. Docs/continuity passed on the old code head. Fresh review requested.
- **PR #202** — `deps/gradle-9-9-4-isolated-toolchain-trial`, head `3572fd6c5ada729e1271b0069199d3ce460712e0`. Full/Lite `49401236465` and process-death `49401236419` running; docs/continuity passed. Earlier Full/Lite passed with Lite 28,985,516 bytes and 374,612 bytes headroom. Require exact current-head validation and review.
- **PR #194** is a broad mixed branch superseded by isolated toolchain PR #202; preserve unique dependency/migration work separately. **PR #197** restore finality/cache-refresh work is ported into #195; backup/research tests are already present there and credential rollback coverage is more comprehensive in #200. Do not merge either branch wholesale.

### Nonblocking operating rule and next actions

Do not wait idle for any workflow, review or artifact operation. Keep independent research, code review, fixes, tests and documentation moving, then revisit in-flight results. Current order: (1) finish PR #195 exact-head Full/Lite and process-death; (2) finish PR #199 parser validation/review; (3) rerun PR #200 process-death on the updated harness; (4) finish PR #202 exact-head Full/Lite/process-death/review; (5) merge only after every gate passes. After merge, verify main SHA, APK metadata, size, signer and SHA-256; archive exact artifacts to Dropbox and obtain physical ARM64 acceptance.

## Mainline checkpoint

- Latest observed main before PR #193: `eef80769a724874aa17d090d006a8c51e9b85cc9`.
- Integrated app: Build378, versionName `1.10.324`, versionCode `378`.
- Build378 integration PR #171 merged at `186d407fd4a24458b1f9cadb58fdb7493cd984c2`.
- Exact merge-SHA Android CI passed in run [49183136360](https://github.com/rjmjr69/Nous/actions/runs/49183136360), and process-death recovery passed in [49183136384](https://github.com/rjmjr69/Nous/actions/runs/49183136384).
- Exact merge-SHA Build378 debug APKs are recorded below. They are not signed production releases or physical-device acceptance.
- Main Android CI on `1c2f4ea8b4971a42bc05365c1d4ffac7952d078b` passed in run [49187546429](https://github.com/rjmjr69/Nous/actions/runs/49187546429), before the dependency maintenance batch. A fresh combined current-mainline build is required after the dependency merges; PR #193's Full/Lite build supplies that validation.
- Mainline docs hygiene and continuity on `eef80769...` passed. Mainline process-death run [49190573768](https://github.com/rjmjr69/Nous/actions/runs/49190573768) was pending at last observation.
- No GitHub Release is published. No Dropbox sync or owner-device acceptance is claimed.

## Dependency maintenance merged

These nine PRs were individually validated on their submitted heads and squash-merged:

| PR | Change | Merge SHA |
|---|---|---|
| #176 | actions/setup-node 7.2.0 | `4845d77f31bc7b9a2312625324ee04b12ef43f88` |
| #177 | org.json 20260814 | `9f09b22e561702637019bef7c05625d005eefc90` |
| #178 | actions/setup-python 7.1.0 | `0fa94c67a69077358e1b8b8ce0896867bab616f0` |
| #179 | actions/checkout 7.0.1 | `bd27cfb01f6059933c2c27a09dc9723678420e50` |
| #180 | actions/download-artifact 8.0.2 | `52083af2c5e34a23064b862b87eb98da621bc10b` |
| #181 | gradle/actions/setup-gradle 6.4.1 | `eef80769a724874aa17d090d006a8c51e9b85cc9` |
| #183 | Guava 33.8.0-android | `de32da4f2668ab154a012d3e7483ac7963e66cce` |
| #184 | OkHttp 5.5.1 | `ff2dcef586bccb40d0de7dace117df1cadf99036` |
| #185 | LiteRT-LM 0.20.1 | `553f31733923c71e8be8c25c79f910dff106fe45` |

PR #182 was superseded by open PR #194 (Gradle wrapper 9.9.4). PR #194's earlier Full/Lite CI passed; process-death was still in progress. The branch now calls the committed `AetherAI/gradlew` from the host script and runs emulator readiness/test inside the emulator action script. Fresh Full/Lite and process-death checks are pending on the updated head; CodeRabbit's Gradle-wrapper and emulator-ordering findings need fresh review. Do not merge until exact-head Full/Lite, process-death and review all pass.

## Active PR #193 — Build378 post-merge correctness

- PR: [#193](https://github.com/rjmjr69/Nous/pull/193)
- Branch: `mainline/build378-postmerge-hardening-current`
- Base: `eef80769a724874aa17d090d006a8c51e9b85cc9`.
- Latest app/test code head before continuity-ledger/handoff refresh: `e16d2f44593e3ba1a798f0c7a0b64c3cb3abcfad` (22 commits ahead of main, 0 behind at that checkpoint).
- Ledger refresh commit: `3203c09a69b39457ee839345b1ae93a8333312d2`; the following handoff refresh is documentation-only. Re-query the live PR head before treating checks as exact-head evidence.
- Scope: persist pending GitHub App Factory token drafts on Settings Save & Exit; bind updater SHA-256 to the accepted response; harden quote-aware HTML comment and active-content parsing; fix Kotlin newline escapes; add regression tests; require `docs/ACTIVE_HANDOFF.md` in the continuity gate.
- The earlier PR #191 head failed Full/Lite compilation because the new helper was not imported and the newline character literal was malformed. Those defects were fixed in #193.
- A later Full/Lite run failed one HTML regression: the `<script-widget>` element was misclassified as raw-text `<script>`. The scanner now parses full custom-element names including hyphens and colons.
- Additional reviewed cases are covered: CSS `<a` text before script removal, CDATA apostrophes and literal tag text, textarea literal markup-like content, and preservation of unsaved provider/linked-account/Factory-token drafts during vault read-back.
- The process-death workflow now performs emulator readiness and test execution inside the emulator action's script, before the action tears down the emulator.
- Fresh exact-head Android CI, process-death, docs hygiene and continuity checks were triggered after these fixes; results were pending at handoff. CodeRabbit must re-review the updated head.
- Do not merge until exact-head Full/Lite, process-death/no-replay, docs hygiene, continuity and fresh review pass.

## Closed or held workstreams — do not treat as merged

| PR | Verified state | Required next step |
|---|---|---|
| #187 background scheduler/lifecycle | Closed unmerged. Later head `1e549269...` failed Android CI; process-death was cancelled and continuity failed. Earlier head `12cf19d8...` passed Android CI but process-death remained in progress. | Preserve branch. After #193, port only unique async WorkManager reconciliation, durable policy generation, trigger persistence and UI confirmation onto latest main; add fresh tests and validate. |
| #151 original lifecycle branch | Closed, superseded; stale. | Do not merge wholesale. |
| #159 Phase 0 plans | Closed unmerged. Five plans still need refresh against current Build378/mainline and owner settings. | Refresh all five plans and stale-reference checks; preserve owner-only settings gates. |
| #163 OpenRouter OAuth atomicity | Closed unmerged; based on superseded vault. | Port bounded AtomicFile OAuth transaction journal, PKCE account validation and read-back/rollback tests onto current vault after #193. |
| #182 Gradle wrapper | Open, held by explicit 9.3.1 guard failure. | Update policy/guard deliberately, then test current main. |
| #191 and #192 post-merge hardening | Closed as superseded by #193. | Retain refs for traceability; do not merge. |

PRs #168 (docs cleanup) and #175 (process-death path coverage) are merged. PR #171 includes Build378 GUI, restore/security, AppFunctions and MCP trust integration. Do not reopen superseded branches or delete branch refs that still contain unique work.

## Build378 exact-mainline debug APK evidence

From exact merge-SHA CI run [49183136360](https://github.com/rjmjr69/Nous/actions/runs/49183136360), source SHA `186d407fd4a24458b1f9cadb58fdb7493cd984c2`, artifact ID `16705501427`:

| Edition | Size | SHA-256 |
|---|---:|---|
| Full | 51,749,938 bytes | `205d32f91f1e48b29f36a400d0f6e815ed2105583bd7e830c5ea380fe1d852e3` |
| Lite | 28,919,948 bytes (27.58 MiB) | `825fcaa138dddc2225ca6e3d2a4de2bb971f8cf9ac51b940585e439cef693b7e` |

Lite is 440,180 bytes below the 28 MiB budget (29,360,128 bytes). Package IDs: Full `com.aetherai.app`, Lite `com.aetherai.app.lite`. Artifact ZIP SHA-256: `e0db576a86b64c703b98cb2a0d0878e65115b9158981396c009e4a51e571ac57`. These are debug/test APKs, not production-signed releases.

## Security and product invariants

- Free-first/local-first; paid APIs/providers require explicit owner approval.
- Owner-only access; connected assistants default off; per-request consent and revocation; generic remote MCP execution remains disabled.
- Credential/restore state fails closed; unreadable data is not an empty store; do not overwrite recoverable credentials.
- Portable backups exclude device-local vault authority. Updates require exact accepted SHA-256 and Android signer checks.
- Lite APK size limit remains 28 MiB; do not raise it to conceal an overage.
- GUI remains conversation-first, adaptive and reduced-motion-aware. CI is not owner-device acceptance.

## Immediate resume order

1. Poll #193 exact-head Full/Lite, process-death, docs hygiene and continuity after the current source/ledger/handoff refresh; inspect logs and fix any root cause.
2. Obtain fresh CodeRabbit review on the current #193 head, resolve actionable findings and merge only after every required check passes.
3. Poll #194 exact-head Full/Lite and process-death after the committed-wrapper and emulator-script fixes; obtain fresh review and merge only when green.
4. Verify resulting main SHA and its own Android CI, process-death, docs and continuity results. Rebuild/re-hash APKs if app source changed.
5. Port unique scheduler/lifecycle behavior from closed #187/#151 onto fresh main and validate independently.
6. Refresh the five #159 Phase 0 plans and port #163 OAuth atomicity as separate focused workstreams.

## Owner gates

- Physical ARM64 owner-device acceptance is pending; test ordinary Q&A, backup restore, AppFunctions, GUI, keyboard/landscape/resizing and accessibility.
- Owner-admin GitHub branch protection/ruleset settings require owner review; integration cannot read the full protection configuration.
- Google Connected Apps/AppFunctions enrollment and Android 16+ support remain separate owner/platform gates.
- Dropbox authorization/archive is not verified current; upload only exact merged-main artifacts and independently verify hashes.


## Forensic audit — 2026-12-14 16:xx UTC

- Audited live main at 01e5643a1ad16ba9c427e3dec5a8567e7f749bb8, open PRs #194, #195 and #197, the committed-source build workflow, process-death workflow/scripts, and targeted application source.
- Confirmed latest main app checkpoint remains Build378 / 1.10.324 / versionCode 378; this is not evidence that later open-PR work is integrated.
- Confirmed a concrete CI reliability defect from the latest process-death run: the host script killed and restarted the ADB server after the emulator action had booted the device. Logs showed repeated ADB disconnects, Android system service startup failures and a replay-result timeout. Removed the ADB server reset and raised emulator allocation from 2 GB/2 cores to 4 GB/4 cores to reduce system-service starvation.
- Corrected two Kotlin nullable-value compiler warnings in AppFunctions citation serialization and OpenAI-compatible provider cost metadata; nullable values now use safe conversion with empty-string fallback.
- Changes are isolated on fix/forensic-emulator-and-nullability-hardening; they are not merged or claimed verified until exact-head CI and process-death tests pass.
- Remaining forensic gates: validate the backup restore refresh work in PR #197 with its tests and owner-visible state; inspect the scheduler durability/recovery behavior in PR #195; validate Gradle 9.9.4 wrapper bootstrap and policy alignment in PR #194; run combined Full/Lite, lint, R8, SBOM/OSV and device process-death checks on exact resulting main; complete runtime Q&A and backup restore checks on an owner device.


## Forensic repair follow-up — 2026-12-14 16:27 UTC

- Current main is `01e5643a1ad16ba9c427e3dec5a8567e7f749bb8`; the previous dependency checkpoint `eef80769a724874aa17d090d006a8c51e9b85cc9` is two commits behind (UI depth/highlights and Build378 updater/credential/web parsing hardening). Build378 / 1.10.324 / versionCode 378 remains the integrated app version.
- PR #198 branch `fix/forensic-emulator-and-nullability-hardening` now has exact head `6cd193a9f496908660b5df74f30954062c8da360`, based directly on current main, seven commits ahead and zero behind. It retains the 4 GB/4-core emulator allocation, removes the destructive ADB server reset, and bounds host ADB commands (including unlock and install) with explicit timeouts. It also contains the two nullable metadata conversion fixes.
- Prior exact-head Full/Lite CI on PR #198 head `148458fe6ebb176a75a2e7be8762d92fc36fb757` passed. New exact-head Full/Lite, process-death, docs and continuity checks were triggered on `6cd193a9...`; they are pending. The earlier process-death run had not completed and is not counted as a pass.
- The agent-state ledger has been synchronized to current main and records PRs #194, #195 and #197 as open workstreams requiring rebase/reconciliation. Those branches still target the older `eef80769...` checkpoint and must not be merged on stale checks.
- Next: inspect current exact-head CI results, address any process-death failure, and then reconcile the Gradle/toolchain, scheduler and backup-restore branches one at a time against `01e5643a...`. No merge, release, Dropbox archive or owner-device acceptance is claimed.

- Ledger reconciliation commit now records the current PR #198 source/checkpoint head `8f22de5a29375e119d1d9124faf4a2a71989a8e7`; code changes were made through `6cd193a9f496908660b5df74f30954062c8da360`, with subsequent commits limited to state/handoff synchronization. Exact-head Full/Lite and process-death runs on `8f22de5a...` are still running; docs hygiene and continuity passed.


## Emulator runner CPU alignment — 2026-12-14 16:57 UTC

- PR #198 Full/Lite CI passed on the preceding source checkpoint, but the process-death test failed during emulator boot. ActivityManager reported the NOUS process and Android system processes failing startup under high CPU pressure. The runner log exposed the mismatch: emulator-options requested -cores 4 while the emulator action input remained at its default Cores: 2.
- PR #198 now explicitly sets the action input cores: 4, matching -cores 4 and 4096 MB RAM. The ADB daemon reset remains removed and all host ADB operations remain bounded.
- Current source checkpoint bbcad604e20597612c00f20a905adee49b7a7aab is 13 commits ahead and 0 behind main 01e5643a1ad16ba9c427e3dec5a8567e7f749bb8. Full/Lite must be rerun on the final head and process-death/no-replay must pass; the prior success/failure pair is not final validation.


## Startup scheduler race repair — 2026-12-14 17:34 UTC

- Addressed the major review finding in PR #198: startup reconciliation previously captured a policy snapshot on a background thread and could apply that stale snapshot after an owner policy change had already enqueued heartbeat work.
- `NousBackgroundLifecycleCoordinator` now serializes policy persistence plus WorkManager reconciliation with startup read-and-reconcile under one shared lock. Startup reads the latest persisted policy only after acquiring that lock. Policy persistence uses synchronous `commit()` and checks the result before scheduling.
- Added `NousBackgroundLifecycleCoordinatorRaceTest`, which pauses startup after reading the disabled policy, attempts a concurrent enable/save, verifies the save blocks until startup finishes, and confirms the final scheduled policy is enabled. Test seams are internal and null in production.
- This is a branch-only repair. Exact-head Full/Lite, process-death/no-replay, docs, continuity and fresh review must pass before merge. No merge or release is claimed.


## Owner operating directive and live checkpoint — 2026-12-14 20:05 UTC

This section supersedes older live-status text above where it conflicts. Recheck live GitHub refs and runs before each integration action.

### Mandatory execution behavior

The owner explicitly directed that agents must never idle while waiting for a build, test, workflow, review, artifact, download or other operation. Launch a long-running task, then immediately advance other independent work: inspect/repair another PR, research upstream release notes and advisories, compare current dependencies, improve tests, review security/performance/power, or update the implementation/docs. Return to pending operations after meaningful independent progress; inspect logs, fix failures and restart only the affected gate. Do not repeatedly poll or report progress without doing work. Keep multiple safe workstreams active, avoid concurrent edits to shared high-conflict files, and stop only the affected action for a genuine owner-only blocker. The detailed mandatory procedure is in `docs/AGENT_CONTINUITY_PROTOCOL.md`, section 11.

### Live GitHub facts at 20:05 UTC

- Main is `cb82bdb343488f97c329a5cf49917a461e891f6c`.
- Build378 / versionName `1.10.324` / versionCode `378` remains the last verified integrated app build. Newer build is not claimed.
- Exact-main Full/Lite CI run [49373621541](https://github.com/rjmjr69/Nous/actions/runs/49373621541) completed successfully. Exact-main process-death/no-replay [49373621544](https://github.com/rjmjr69/Nous/actions/runs/49373621544), docs hygiene [49373621566](https://github.com/rjmjr69/Nous/actions/runs/49373621566) and Agent Continuity [49373621522](https://github.com/rjmjr69/Nous/actions/runs/49373621522) also passed.
- PR #195 current branch `feature/background-scheduler-reconciliation-current-mainline`, head `2896b682e23b1f455dcde9b1f2a65a2dd5e348e9`, targets main but is reported dirty and is 1 commit behind main. Its code fixes remain branch-only; rebase/reconciliation and fresh exact-head checks are required.
- PR #194 head `e7767bd78d5dd6ee50a53938e2eb6fa3f03a0deb` and PR #197 head `c21f191057f656d887c28186223699b7271199b4` are also dirty against the prior base. Inspect unique commits and reconcile them; do not wait on #195 to inspect independent #197 backup/restore behavior.
- PR #199 head `b55c09079138db90ca91acecf403bf9a5b0a19e9` and PR #200 head `b5dd6ddb4875f20e6674430e1a808249c4b663c9` are based on current main and GitHub reports them mergeable but blocked by review/required gates. Their current exact-head Full/Lite and (for #200) process-death runs were still in progress at last observation. Continue independent review and inspect their exact run logs when ready; do not idle waiting.
- Dropbox artifact archive and physical ARM64 device acceptance remain unverified. Build378 debug APKs are not production-signed.
- Important forensic follow-up: capability-grant store/registry policy is not yet confirmed wired end-to-end into PhoneCommandExecutor and owner controls. Do not claim per-capability allow/deny enforcement until this is wired and tested. Audit runtime permission flows, including microphone/local-network and Bluetooth as applicable, before claiming broad device control is complete.
- Lite size headroom is narrow (423,796 bytes below the 28 MiB budget on Build378); any new dependency/asset needs measured Full/Lite impact and a justified replacement/benefit.

### Next parallel work queue

1. Reconcile PR #195 with the current main scheduler serialization commit, inspect unique commits/conflicts, and run fresh exact-head Full/Lite, process-death/no-replay, docs/continuity and security review. Do not merge while dirty or unvalidated.
2. Independently inspect PR #197's backup-restore active-state refresh and process-death behavior; identify whether its changes are already present or conflict with #195, then prepare a safe port/rebase.
3. Review PR #194's Gradle/Kotlin/AGP compatibility and unique changes; compare declared versions with official release notes and compatibility matrices before deciding whether to retain, split or reject the toolchain changes.
4. Inspect current exact-head CI and process-death results for #199/#200; review their code and tests while the runs execute. Merge only after all exact-head checks and review gates are satisfied.
5. Audit the capability-grant execution path and declared Android permissions; wire missing enforcement with tests if safe and within existing owner-approved scope.
6. Research current Android/Jetpack/Kotlin/Gradle security and release notes; only implement upgrades that are compatible, materially beneficial, and measured against APK size, startup, battery and maintenance constraints.
7. Keep Build378 as the artifact baseline until a new integrated main build is produced, inspected and archived. Update Dropbox only with exact source SHA, workflow/artifact ID and verified checksums.

Do not ask the owner to repeat this operating directive. It is persistent project governance.


## Nonblocking repair continuation — 2026-12-14 21:15 UTC

- Owner operating rule is now explicit in root `AGENTS.md` item 14 and remains detailed in Section 11 of `docs/AGENT_CONTINUITY_PROTOCOL.md`: launch long-running checks, move immediately to independent safe work, revisit completed/failed runs after meaningful progress, and never treat a status report as a stop point. The root instruction commit is `18e0f7e3490a40c3fd962e8f2881aab7e9da9d24`; Docs hygiene `49393852976` and Agent Continuity `49393852886` passed on that docs-only commit.
- Latest integrated app remains Build378 / `1.10.324` / versionCode 378. The app-code checkpoint `cb82bdb343488f97c329a5cf49917a461e891f6c` passed Full/Lite `49373621541`, process-death `49373621544`, docs `49373621566`, continuity `49373621522`. No later APK artifact has been verified or archived.
- PR #195 branch head is `ca90ecc225234861c1bafda77e7e9202c22c0e59`; compare against current main `18e0f7e3490a40c3fd962e8f2881aab7e9da9d24` is 225 ahead / 5 behind. It now contains the shared scheduler policy lock, owner policy persistence serialization, generation-safe asynchronous reconciliation and a concurrency regression test. It remains divergent/dirty relative to current main; no exact-head validation is recorded. Preserve PR #195's unique SMS/phone authorization, trigger persistence, updater atomic promotion and camera FileProvider work while resolving its 5-commit mainline divergence. Do not merge yet.
- PR #199 parser head `c13242a4ab5d12925c803bc348796e1e2d68c5ac`: exact-head Full/Lite passed (`49385302420`), docs hygiene passed (`49385302318`), continuity passed (`49385302140`). Process-death attempt `49385302376` failed during emulator APK installation/Android PackageManager and system-service instability, not a NOUS assertion. The failed job was rerun; its result is pending. Parser changes keep CDATA as literal segments and decode ordinary HTML entities only outside CDATA; alternate result-link scans now remain bounded by the input limit.
- PR #200 credential head `6ee704d0a87d904ad5c43501251f4e2bd8133068`: a test compile error was corrected by calling the authenticated `saveProviderKeysFromVerifiedRestore` API for malformed-marker repair. Fresh Full/Lite (`49393789505`) and process-death (`49393789502`) checks are running on this exact head; docs hygiene (`49393789447`) and continuity (`49393789536`) passed. Earlier process-death failure was emulator PackageManager instability during install; do not treat it as an app assertion or as a pass.
- The state ledger was updated with these exact heads, run IDs, statuses and next actions. Dropbox archive remains NOT CURRENT. Physical ARM64 owner-device acceptance remains separate.
- **Next action:** inspect the latest PR #199 rerun and PR #200 exact-head runs, then continue PR #195 reconciliation and the PR #194/#197 independent audits without waiting idle.


## Parallel repair and toolchain trial update — 2026-12-14 21:34 UTC

- **Operating rule:** Root `AGENTS.md` now requires nonblocking parallel work. The durable procedure is in `docs/AGENT_CONTINUITY_PROTOCOL.md` Section 11: start long operations, advance independent work, revisit results after meaningful progress, and do not end work after a status report.
- **PR #195:** latest head recorded as `094afb56908af2be8df4976b89e1909fca466de8`, 249 ahead / 10 behind main `4f96492e83de500df8b286feeeda3a4bee1e0d06`; GitHub reports dirty. It now carries scheduler lock/generation serialization, restore COMMITTED-marker finality and secure cleanup retry, post-restore cache refresh, updater unique staging + atomic APK promotion, narrow camera FileProvider cache, trigger durability, approval-banner refresh and Unicode decimal-digit canonicalization for SMS recipients. No fresh exact-head CI is recorded; older CI failures are stale. Do not merge until reconciled and fully validated.
- **PR #199:** exact head `1a32fd9ff4fb58522015cc34a229072cb5d6f7c0`. Parser now caches the next CDATA opener while scanning raw-text closing tokens, avoiding repeated suffix scans when attacker-controlled HTML contains many close-like tokens before a CDATA section. Added a large near-match regression. Full/Lite and process-death are running (`49396566676`, `49396566660`); docs and continuity passed (`49396566796`, `49396566737`).
- **PR #200:** exact head `7a808272fb1aad31440c975584fcce1e6e9bd61f`. The previous test failure was a test expectation defect: preserving a malformed authority marker must also preserve fail-closed reads, not make the old credential readable. The regression now checks the original blob and marker type are restored and that reads throw `SecureVaultReadException` until authenticated recovery. Fresh Full/Lite and process-death are running (`49397558593`, `49397558724`); docs and continuity passed (`49397558496`, `49397558549`).
- **PR #202:** created an isolated toolchain trial from main; only Gradle 9.9.4, AGP 9.4.1, Kotlin Compose 2.5.0, an exact toolchain allowlist/test and compatibility documentation are changed. It intentionally excludes app dependency/Compose BOM changes so APK size impact is attributable. Initial Full/Lite run failed resolving CycloneDX plugin 3.6.1; the job was rerun to determine whether this is transient. Process-death is running and docs/continuity are pending/passed on the current head (`49397282721`, `49397282745`, `49397282756`). Keep the 28 MiB Lite limit and >=100 KB headroom.
- **PR #194:** broad mixed branch is superseded for toolchain validation by PR #202. Its unique dependency/credential migration changes still need review; do not merge the branch wholesale. The prior Lite over-budget and emulator failures are not current-head evidence.
- **PR #197:** closed as superseded after file-by-file verification. Restore transaction finality/cache-reload protections are in PR #195; CredentialDraftMergePolicy and ResearchSourceIntelligence tests plus continuity-validator hardening are already in main; newer parser work is tracked in PR #199. Do not reopen or merge the stale branch wholesale.
- Latest verified integrated app remains Build378 / `1.10.324` / versionCode 378. No newer APK is verified or archived in Dropbox. Physical ARM64 acceptance and artifact archive remain separate gates.


## Gradle bootstrap network and integrity hardening — 2026-12-14 23:25 UTC

- Replaced unbounded direct Gradle distribution downloads with bounded curl/wget/Python fallbacks, unique `mktemp` staging, SHA-256 verification against the repository pin, and atomic promotion only after verification. The previous good canonical archive is no longer deleted on a failed checksum.
- Preserved the ZIP extraction safety limits and added `sh -n AetherAI/gradlew` plus `ci/test_gradle_bootstrap.py` to build CI.
- Research and pinned checksum evidence are recorded in `docs/GRADLE_BOOTSTRAP_HARDENING.md`; this is bootstrap/build reliability hardening, not an application runtime dependency change.
- Mainline CI must validate the new bootstrap before this change is considered complete.


## Build378 mainline APK verification — 2026-12-15 00:19 UTC

- Main SHA: `b3f969c62f8faea92257b52856cb43a7dbda673f`; exact-main Android CI run `49412900410` passed committed-source verification, Full/Lite tests, lint, release minification, APK assembly, size checks and SBOM generation.
- Downloaded the Full/Lite archive artifact `16819738839` (`nous-source-build-full-lite-apks-run-3554`) and independently extracted and hashed both APKs.
- Full: `NOUS-v1.10.324-full-debug.apk`, 49,988,742 bytes, SHA-256 `afbd0068f312bb5ee1882f7971ea5aa7f9a7d21e688f1b367323d7357a7aa770`, package `com.aetherai.app`.
- Lite: `NOUS-v1.10.324-lite-debug.apk`, 28,936,332 bytes, SHA-256 `9f1fba0b2ecd89991b1de9c6985fa1d5de84f75c4b660b7efa425a6282f8e0a8`, package `com.aetherai.app.lite`. Lite remains 423,796 bytes under the 29,360,128-byte (28 MiB) limit, comfortably above the required 100 KB headroom.
- ZIP archive: 66,905,180 bytes, SHA-256 `421e342a6f679d4de07c01747c031b640b5cad6e78c84feffdd02d20c172feb4`.
- The latest successful process-death/no-replay result remains run `49373621544` on `cb82bdb`; subsequent main commits changed only the Gradle bootstrap regression test. Do not claim a new process-death pass on `b3f969c`.
- Dropbox `/NOUS/Builds/APK/` currently has Build376 but not Build378. The new Build378 artifact has been retrieved and verified locally; Dropbox transfer is still pending, so do not claim it is archived.


## PR #194 broad branch retired — 2026-12-15 00:21 UTC

- Closed PR #194 without merging its mixed branch. Its changes were split across focused candidates: scheduler/restore/updater/SMS in PR #195; HTML parser in PR #199; credential durability in PR #200; isolated Gradle/AGP/Kotlin toolchain trial in PR #202.
- Ported the remaining unique `SecureKeyVaultMigrationValidationTest` cases from #194 to PR #200, including failed SharedPreferences cache rollback and restore-journal write-boundary tests.
- Confirmed the app build configuration and process-death runner from #194 are already present in current main. Do not merge the broad branch wholesale; exact-head validation remains required on the focused PRs.


## Build378 Dropbox archive completed — 2026-12-15 00:30 UTC

- Uploaded and confirmed the installer bundle at `/NOUS/Builds/APK/NOUS-Build378-Installers-and-Verification.zip` (66,198,688 bytes; includes Full and Lite APKs plus verification report).
- Uploaded exact CI source archive at `/NOUS/Builds/Source-Archives/NOUS-Build378-source-archive-run3554.zip` (2,809,612 bytes).
- Uploaded build diagnostics at `/NOUS/Builds/Diagnostics/NOUS-Build378-diagnostics-run3554.zip` (86,297,085 bytes).
- Uploaded supply-chain evidence at `/NOUS/Builds/Diagnostics/NOUS-Build378-supply-chain-evidence-run3554.zip` (67,012,076 bytes).
- All four Dropbox uploads returned `completed`; the existing archive folders were used, and no new folder structure was created.


## Credential-writer integration dependency (#200 before #195)

A direct branch-to-branch source comparison confirms that PR #195 does **not** contain the shared `AetherSettingsPreferenceWriteLock` introduced by PR #200. In #195, both MainActivity preference handles are created directly with `getSharedPreferences("aether_settings", MODE_PRIVATE)`; the #200 branch wraps those handles and routes the AppFunctions consent writer through the same reentrant lock. The lock serializes credential reads/snapshots, commit/apply and compensating rollback so a failed credential write cannot be flushed by an unrelated concurrent preference writer.

Therefore #195 must not be merged independently of #200. Integrate and validate #200 first, then rebase/reconcile #195 on top of the integrated writer fence, preserving the scheduler/restore lock order and all restore-specific changes. Both PRs modify SecureKeyVault.kt and MainActivity.kt extensively, so resolve the overlap by behavior/tests rather than accepting either file wholesale. If #200 cannot pass exact-head gates, port the complete tested writer fence into #195 with the same concurrency regression coverage before either branch is considered safe to integrate.


## Live refresh — December 15, 2026 (current connector observation)

- Live main immediately before this refresh: `8bc6ec6b08f0dad3405125bb55b3da2191d568a5`. Docs hygiene run `49650300113`, Continuity Gate run `49650300147`, and Recovery Snapshot run `49650300133` all completed successfully on that exact main SHA. Snapshot artifact `16932615007` (`nous-agent-recovery-snapshot-55`) is available and not expired.
- Current PR heads and comparisons against `8bc6ec6b08f0dad3405125bb55b3da2191d568a5`: #195 `10ed80503cac72faef9af32ddafbbec31d06a131` (473 ahead / 47 behind); #199 `ba8c9f0dfc4c348ffefd1f0f7ad43a4ea731e6a9` (114 / 54); #200 `5c42af63696be24648852a03895c764683cd58c3` (147 / 54); #201 `7f99e3686626e800427afc4924feca4878f18e9f` (92 / 54); #203 `e7384b85502169d70acc36fd4b76e1e164d31f96` (55 / 54). All five remain diverged; do not merge wholesale.
- Live review-thread query confirms all 158/158 inline threads resolved (87, 17, 19, 26 and 9 respectively). Latest recorded review submissions are COMMENTED, not approvals. Branch-protection settings remain inaccessible to this integration (403).
- Exact-head workflow-run lookup returned no runs for the five current PR heads. Ancestor-head runs remain historical only. Build378 is still the latest verified integrated Full/Lite release; no Build379 APK or current-head process-death pass is claimed.
- Integration order remains #200 credential fence before #195 scheduler/restore. #199 parser, #201 build bootstrap and #203 GUI can be reviewed independently while integration conflicts are reconciled.


## Additional PR #195 restore finding — branch-only

The current #195 source was inspected specifically against the reported “backup restore finished but visible app state did not change” symptom. The encrypted restore path now stages restored provider/model, endpoint, prompt/persona, routing, appearance and other settings into Compose state with rollback snapshots; it reads back restored conversations before COMMITTED; and its post-commit callback reloads conversation, trigger, pending-action, heartbeat, credential, memory and assistant-persona caches. A scheduler handoff failure after durable commit is reported separately and does not suppress publication of other restored panels. This was documented in branch commit `c289493229d0a9749bec01a4d8cf6eb755dba1bc` in `docs/PR195_SCHEDULER_SERIALIZATION_REPAIR.md`.

This is not yet integrated or validated on the updated PR head. A focused Compose-level test that asserts restored settings are visible in the running screen remains desirable. Current PR #195 comparison against main `c98064f00aad0914a3072f69c12bf989e41fe497` is 524 ahead / 49 behind; exact-head CI and fresh review remain required.


## Mainline documentation validation refresh — December 15, 2026

- Live main immediately before this refresh: `1af5e8fa692a097c7e3c405210d8179c7fb74917`. Docs hygiene run `49652156662` and Continuity Gate run `49652156689` both passed on that exact SHA. Recovery Snapshot run `49652156790` completed successfully; artifact `16932028384` (`nous-agent-recovery-snapshot-59`) is available.
- Recomputed PR comparisons against this main SHA: #195 524/51, #199 114/58, #200 147/58, #201 92/58, #203 55/58 (ahead/behind). All remain diverged.
- PR #195 current head is `c289493229d0a9749bec01a4d8cf6eb755dba1bc`; its PR description and repair document now record the backup-restore UI publication audit. Exact-head Android/process-death CI and fresh independent review are still absent.
- No Build379 APK is verified. Build378 Full/Lite remains the latest verified release baseline; physical ARM64 acceptance and current Dropbox source mirror remain outstanding.


## Gemini Free-Only routing repair — December 15, 2026 (PR #195 branch-only)

- Forensic trace found the production route builder set Gemini `isFreeTier` using an account-tier classifier that intentionally returned UNKNOWN. Free-Only removed that route. Existing optimizer tests used hand-built Gemini routes marked free, so they missed the production path. This explains a concrete class of question failures when Gemini is the only configured route and no other verified free route is available.
- PR #195 now includes a key-bound owner attestation in Settings > Behavior, default-off and not included in portable NOUS settings backups. It stores only a SHA-256 fingerprint of the current Gemini key, is invalidated by key changes, and is never honored in guest sessions. Only Gemini 3.8 Flash, 3.6 Flash and 3.5 Flash-Lite can pass after confirmation. Paid routes remain blocked unless the separate existing Allow Paid Fallback permission is explicitly enabled.
- Retired/superseded Gemini model IDs are normalized on both provider-model map load and legacy `gemini_model` preference load. Free-Only now produces a specific diagnostic when a configured Gemini key is blocked because its account Free Tier has not been confirmed.
- Tests added for the allowlist, model migrations, unverified/verified routing and diagnostics. Current PR #195 head `103aafaaa16245d5c4819b5dc5817ab8fa151b42`; comparison against main `41c81bcf3a5a80784b70894afff0a8425f3773ca` is 545 ahead / 53 behind. Exact-head CI was not found; no merge or build is claimed.
- Official Google sources: Gemini API pricing `https://ai.google.dev/gemini-api/docs/pricing`; deprecations `https://ai.google.dev/gemini-api/docs/deprecations`. Verified model lifecycle: 2.5 Flash routes to 3.5 Flash-Lite; 3.5 Flash routes to 3.6 Flash; 3.7 Flash routes to 3.8 Flash.

## Mainline validation refresh — December 15, 2026

- Main `41c81bcf3a5a80784b70894afff0a8425f3773ca`: Docs hygiene `49652470784`, Continuity Gate `49652470762`, Recovery Snapshot `49652470812` all passed on the exact SHA. Snapshot artifact `16932498416` (`nous-agent-recovery-snapshot-61`) is available and not expired.
- Recomputed comparisons: #195 545/53, #199 114/60, #200 147/60, #201 92/60, #203 55/60 (ahead/behind). All remain divergent and not merge-ready.


## Gemini route UI consistency follow-up — December 15, 2026

- PR #195 head advanced to `bc9b52cba34536e0f98cb35d0ac973112c37fb60`. The Provider settings model-eligibility label now reads the same key-bound owner attestation as the route builder. Legacy `gemini_model` preference loading is normalized, in addition to the provider-model JSON map.
- Comparison against main `772076264dc879604fb216760964e30a002e2872`: #195 547/55, #199 114/62, #200 147/62, #201 92/62, #203 55/62 (ahead/behind). All five remain diverged; no exact-head Android CI found for PR #195.
- Main `772076264dc879604fb216760964e30a002e2872` passed Docs hygiene `49653887816`, Continuity Gate `49653887753`, and Recovery Snapshot `49653887817`; artifact `16931713627` (`nous-agent-recovery-snapshot-64`) is available.


## Dropbox documentation and Build378 archive sync — December 15, 2026

- Dropbox Paper continuation handoff is now titled `NOUS CONTINUATION HANDOFF — December 15, 2026`, revision 104. The Project Control Center is revision 277, the Universal Assistant Roadmap is revision 204, and the Build/Integration History is revision 205. Each includes a current checkpoint based on GitHub main `c4bc62519d1bfead5692e2de2412ed40089e5665` and the current PR queue.
- Build378 Dropbox files were located and metadata-verified: installer bundle `/NOUS/Builds/APK/NOUS-Build378-Installers-and-Verification.zip` (66,198,688 bytes); source archive `/NOUS/Builds/Source-Archives/NOUS-Build378-source-archive-run3554.zip` (2,809,612 bytes); diagnostics `/NOUS/Builds/Diagnostics/NOUS-Build378-diagnostics-run3554.zip` (86,297,085 bytes); supply-chain evidence `/NOUS/Builds/Diagnostics/NOUS-Build378-supply-chain-evidence-run3554.zip` (67,012,076 bytes).
- These are Build378 artifacts. The latest PR #195 branch source archive has not been uploaded; do not claim Dropbox contains the current branch source. No Build379 artifact is available.
- Main `c4bc62519d1bfead5692e2de2412ed40089e5665` passed Docs hygiene `49654140145`, Continuity Gate `49654140194`, and Recovery Snapshot `49654140072`; recovery artifact `16931604586` is available.


## PR #195 final branch review — December 15, 2026

- PR #195 current head: `7faab865d9f26de0ada3f9d2e405ab8ca82b5af5`. It now includes: restore UI state publication/rollback handling; a key-bound, owner-only Gemini Free Tier attestation defaulting off; guest/locked-owner exclusion; current Gemini model catalog and legacy model migration; actionable Free-Only diagnostics; synchronized provider eligibility UI; tests for attestation allowlist, session ownership, model migration and route filtering.
- The API-key-specific diagnostic is emitted only when a Gemini API key is configured. Linked-account-only Gemini sessions remain blocked by Free-Only and are not directed to an API-key confirmation control they cannot use.
- Comparison against main `0fffd52635639bd27f6bbe10a459f2f6cb616dbe`: #195 555/59, #199 114/66, #200 147/66, #201 92/66, #203 55/66 (ahead/behind). All remain diverged. No exact-head Android CI/status checks were found for current PR heads.
- Mainline docs/continuity/recovery last passed on `c4bc62519d1bfead5692e2de2412ed40089e5665`; subsequent main commits were documentation-only. No Build379 APK is verified.


## Dropbox sync and exact-main validation — December 15, 2026 (22:30 UTC)

- Dropbox Paper continuation handoff revision 105, Project Control Center revision 278, Universal Assistant Roadmap revision 205, and Build/Integration History revision 205 now carry the December 15 live status. Build378 installer/source/diagnostics/supply-chain archive metadata remains verified; current PR #195 source archive is not uploaded.
- Current main before this refresh: `2a0c4259feba7c9d14fe3f0b1c41c38ce816b611`. Docs hygiene run `49655300814`, Continuity Gate `49655302396`, and Recovery Snapshot `49655300829` all passed on that exact SHA. Recovery artifact `16934256463` (`nous-agent-recovery-snapshot-70`) is available and not expired.
- Current PR heads against this main: #195 `7faab865d9f26de0ada3f9d2e405ab8ca82b5af5` (555/61); #199 `ba8c9f0dfc4c348ffefd1f0f7ad43a4ea731e6a9` (114/68); #200 `5c42af63696be24648852a03895c764683cd58c3` (147/68); #201 `7f99e3686626e800427afc4924feca4878f18e9f` (92/68); #203 `e7384b85502169d70acc36fd4b76e1e164d31f96` (55/68). All remain diverged; no exact-head Android CI/status checks found.


## Backup restore persistence correction — December 15, 2026

- A further audit found the generic preference restore could overwrite the normalized provider-model map with the raw legacy backup string after `onSaveSettings` had already persisted the normalized Compose state. The live UI and persisted preference could therefore disagree after import, and a legacy-only `gemini_model` backup could fail to replace the current selection.
- PR #195 now uses `ProviderCatalog.normalizeRestoredProviderModelSettings` to merge current and restored provider selections, normalize superseded Gemini IDs, prefer a modern Gemini entry, fall back to legacy `gemini_model` when the modern map omits Gemini, and preserve other provider selections. The same normalized settings map is used for Compose state and final read-back-verified persistence. Malformed JSON fails closed and rolls back.
- Tests cover modern/legacy precedence, legacy-only override, other-provider preservation, malformed JSON, and Robolectric persistence/read-back. This is branch-only and not yet exact-head CI/device validated.
- PR #195 current head `27c8853841f7630be4a50726b20335660b4867e8`; comparison against main `239ffbb8bcb7782a8157063c0ae8e25ad61e13e1`: 563 ahead / 63 behind. Other PR comparisons: #199 114/70, #200 147/70, #201 92/70, #203 55/70. All remain diverged.


## Dropbox restore-persistence sync — December 15, 2026 (22:45 UTC)

- Dropbox continuation handoff revision 106, Project Control Center revision 279 and Roadmap revision 206 now include the PR #195 provider-model restore persistence correction. Build/Integration History remains revision 205 because no new integrated build exists.
- PR #195 current head is `27c8853841f7630be4a50726b20335660b4867e8`; the restore path now normalizes and merges modern/legacy provider model preferences before both Compose state publication and final preference read-back. Added unit and Robolectric tests cover legacy-only override, modern map precedence, other-provider preservation, malformed JSON and persistence.
- Current main before this handoff update: `239ffbb8bcb7782a8157063c0ae8e25ad61e13e1`; PR comparisons: #195 563/63, #199 114/70, #200 147/70, #201 92/70, #203 55/70. No exact-head CI is available; do not merge or claim Build379.


## Credential durability overlap integrated into PR #195 — December 15, 2026

- PR #195 current head `94cb221992057d8f8699b9e807ea92f78c979cfd` now contains a source-level port of PR #200's credential durability changes while preserving the restore journal and UI publication work.
- Ported `AetherSettingsPreferenceWriteLock`, locked MainActivity preference handles, durable encrypted-blob commit and exact-type rollback, malformed authority-marker fail-closed reads, nondurable-commit failure gating, OpenRouter free-quota and AppFunctions consent write fencing, and consistent lock use for backup export/system-restore snapshots and restore/rollback writes.
- Ported 15 SecureKeyVault read/concurrency regression tests and the shared preference lock test suite. The four non-overlapping PR #200 source/test files now match PR #200's hardened versions; SecureKeyVault's four core load/save functions also match. MainActivity retains PR #195's restore and Gemini fixes plus PR #200's save-failure handling.
- PR #200 remains open but should not be merged independently while this combined branch is validated; a comment was added to #200 explaining the port. This is not a merge. Exact-head Full/Lite, lint/R8/size, credential concurrency, process-death/no-replay and device restore validation remain required.
- Main `bbda83e36e18bd5df429111a09dc4a013f0952fa`: Docs hygiene `49656214068`, Continuity Gate `49656214029`, Recovery Snapshot `49656214174` all passed on the exact SHA; artifact `16934590117` is available. PR comparisons against this main: #195 575/67, #199 114/74, #200 147/74, #201 92/74, #203 55/74. No exact-head PR Android CI/status checks found.


## Final checkpoint before continuation — December 15, 2026 (22:55 UTC)

- Current main before this handoff update: `666155b2f7415416c6f0c8b708a122403f006115`; commits after validated parent `bbda83e36e18bd5df429111a09dc4a013f0952fa` are documentation-only. Docs hygiene `49656214068`, Continuity Gate `49656214029`, and Recovery Snapshot `49656214174` passed on bbda83e; artifact `16934590117` is available.
- Dropbox Paper continuation handoff/control-center/roadmap/build-history revisions are now 108/281/208/205. Build378 archives remain metadata-verified; PR #195 current source archive is not uploaded.
- PR #195 current head `94cb221992057d8f8699b9e807ea92f78c979cfd` includes restore persistence fixes, Gemini Free-Only owner attestation and the source-level credential durability port from PR #200. Current comparison against main 666155b: #195 575/69, #199 114/76, #200 147/76, #201 92/76, #203 55/76 (ahead/behind). All remain diverged; exact-head Android CI/status checks are absent.
- PR #200 must not be merged independently while its credential durability changes are already ported into #195. Combined branch still needs exact-head Full/Lite, lint/R8/size, concurrency, process-death/no-replay, Compose restore and owner-device validation.


## Clean combined integration candidate — PR #204 — December 15, 2026

- Created draft PR #204 `integration: validate PR195 combined security and restore work against current main`, head branch `integration/pr195-combined-mainline-20261215`, base `main`. Current exact head: `e5a290ea7fd474922f8ea920ee66f73d6cb94a93`; comparison against main `7dcc9e4723778e83f788c0bb5c9bdb039b80d64d`: 40 ahead / 0 behind. It is a clean main-based candidate and remains draft/non-merge-ready.
- Scope consolidates scheduler/restore/SMS/deep-control changes from PR #195 with credential durability and shared preference-write serialization from PR #200. Do not merge PR #200 separately if PR #204 is accepted. Original PR #195/#200 remain open and divergent; no supersession/closure has been done.
- Exact-head workflow runs and commit statuses are currently absent for #204. GitHub workflow definitions include PR triggers for the changed Android/workflow paths, but no execution has appeared. No local build/test was run in this environment. Treat all new tests as unexecuted until CI evidence is obtained.
- Added `verifiedGeminiFreeTierPassesFinalRouterWhileUnverifiedTierIsBlocked` to `RouterAndExportTest.kt`: it checks that an unverified Gemini route is blocked without provider invocation and that the same model is admitted only when the attestation-derived route flag is true.
- Rechecked the final router boundary: non-OpenRouter routes are filtered by `route.isFreeTier`; MainActivity builds the Gemini route flag from `ProviderCatalog.isModelFreeTier(..., geminiFreeTierVerifiedForSession)`. The generic billing classifier is used in the OpenRouter-specific branch; the suspected direct Gemini classifier bypass is not present. This corrects the preliminary concern raised during investigation.
- Required before merge: exact-head Full/Lite tests, lint, R8, APK assembly, Lite size budget, SBOM, process-death/no-replay, docs hygiene, continuity, independent review, and physical ARM64 owner-device restore/authorization acceptance. Build378 remains the latest verified integrated release; no Build379 APK is claimed.


## Parallel clean integration candidates — December 15, 2026 (23:17 UTC)

**Main checkpoint:** `003e51e85ed2f023142f7dd61e184f33506d21a7`. Main Docs hygiene `49668502839`, Continuity `49668502798`, and Recovery Snapshot `49668502762` passed; artifact `16937869817` is available. Build378 remains latest verified Full/Lite release; no Build379 APK.

### PR #204 — combined scheduler/restore + credential durability
- Branch `integration/pr195-combined-mainline-20261215`, head `2baec372158259fce337fc498a435bd45fc3d80b`, 52 ahead / 4 behind main. It consolidates PR #195 scheduler/restore/SMS/deep-control with PR #200 credential durability and shared preference-write serialization. Keep original #195/#200 open; do not merge #200 separately if #204 is selected.
- Latest exact-head Docs hygiene `49671793441` passed; Continuity `49671793144` passed. Full/Lite `49671793219` and process-death/no-replay `49671793240` are in progress.
- The previous exact-head Full run completed 919 tests with two failures. The test report was downloaded and inspected. One exposed a production race: restore snapshot capture released the credential preference lock before durable journal publication. The current head now holds the preference-write monitor before the restore journal monitor across snapshot capture, pending recovery and rollback. The second was a test timing defect: the scheduler is intentionally asynchronous; the race test now waits for the owner-enabled schedule callback. These fixes are not validated until the current run passes.
- The Gemini final-router test passed in the previous 919-test run: unverified Gemini is blocked without provider invocation; the attestation-derived free route is admitted.

### PR #205 — isolated Gradle bootstrap security
- Branch `integration/pr201-gradle-bootstrap-mainline-20261215`, head `3fd71347e0c0c692d26a5a769a065ecc60928295`, 24 ahead / 0 behind main. Isolated from the divergent historical PR #201.
- Exact-head Windows bootstrap `49670807819`, Docs hygiene `49670808003`, and Continuity `49670807805` passed. Android Full/Lite `49670807812` and process-death/no-replay `49670807878` remain in progress.
- Includes a 256 MiB POSIX streaming download ceiling, Windows PowerShell SHA-256 via .NET, quote-safe Windows Gradle project path, safe staged extraction/cache promotion, retry/deadline tests, Gradle warning capture, and SHA-pinned Node 24-compatible checkout/setup-java/setup-python actions.
- Compatibility caveat: Kotlin 2.4.21's fully supported Gradle range ends at 9.7.0; Gradle 9.9.4 is a security-first compatibility exception and warning output must be reviewed. Do not claim a fully supported matrix solely because CI compiles.

### Legacy divergent branches
- #195 `c46f55e85e415367597187ac4a76dcedd5a6f5df`: 578 / 75 ahead/behind.
- #199 `4a9864b145fe123b495cd588eeafb31f610d899f`: 117 / 82.
- #200 `5c42af63696be24648852a03895c764683cd58c3`: 147 / 82.
- #201 `7f99e3686626e800427afc4924feca4878f18e9f`: 92 / 82.
- #203 `e465e2a9f891b7c57738e41dd5f8bcef9773afa2`: 63 / 82.
- All legacy branches remain divergent. #204/#205 are the clean current-main candidates for the first two workstreams. No feature merge is claimed.

**Next:** finish current-head Full/Lite and process-death jobs for #204/#205, inspect any failure artifacts, obtain fresh independent reviews, reconcile documentation-only main commits, then merge sequentially only after exact-head gates and physical ARM64 owner-device acceptance. Dropbox Paper handoff/control-center/roadmap/build-history are synchronized at revisions 111/284/211/208.


## Live integration and cleanup checkpoint — December 15, 2026 (23:55 UTC)

### Mainline and continuity
- Current observed main before this handoff update: `6fc279542d2dea094ad9f6932063e5cb8c657052`.
- Exact-main Docs hygiene `49672253465`, Continuity Gate `49672253320`, and Recovery Snapshot `49672253400` all passed. Recovery artifact `16942002399` (`nous-agent-recovery-snapshot-86`) is available and not expired.
- Build378 (`1.10.324`, versionCode 378) remains the latest verified integrated Full/Lite release. Build379 has not been produced or verified.

### Current integration candidates
- **PR #204**: `integration/pr195-combined-mainline-20261215`, current head `5e96edca41d18608c6bd2e4c105258979c13e975`, 53 ahead / 6 behind main. Exact-head Android Full/Lite run `49672683674` is still in progress; bootstrap and committed-source verification passed, with Full/Lite tests/lint/APK assembly running. Exact-head process-death/no-replay `49672683600` passed. Docs hygiene `49672683601` and Continuity Gate `49672683651` passed. Gemini owner-confirmation final-router regression is included but has not yet been executed by Android CI. Six mainline commits are missing from this candidate; reconcile before merge and rerun affected gates.
- **PR #205**: `integration/pr201-gradle-bootstrap-mainline-20261215`, latest head after this handoff's companion Gradle doc checkpoint `c24403cd01cfee14b2476228faeff6af33fe267a`, 41 ahead / 2 behind main. No exact-head workflow run or commit status was found. Earlier head `3fd71347e0c0c692d26a5a769a065ecc60928295` passed Windows bootstrap, Android Full/Lite, docs hygiene and continuity; its process-death/no-replay run was cancelled. Gradle 9.9.4 remains a compatibility exception because Kotlin 2.4.21's supported Gradle range ends at 9.7.0. Keep explicit compatibility review as a gate.
- **Legacy PRs #195/#199/#200/#201/#203** remain open and divergent: #195 578/77, #199 117/84, #200 147/84, #201 92/84, #203 63/84 ahead/behind main. PR #200 credential durability is included in #204; do not merge it separately if #204 is accepted. PR #201 Gradle work is represented by #205; do not merge both.
- All 158 historical inline review threads across legacy PRs are resolved, but current approvals are zero; resolved threads are not approval of the latest heads. Branch-protection read remains unavailable to the GitHub integration (403).

### Cleanup / merge discipline
- Only seven PRs are currently open: #195, #199, #200, #201, #203, #204 and #205. #204 and #205 are isolated current-main integration candidates; #199 and #203 still need independent reconciliation.
- Do not close legacy PRs or delete source branches until their replacement candidates have passed exact-head CI, independent review and merge. Once #204/#205 are accepted, close only the superseded PRs explicitly and preserve their history.
- Do not publish Build379 until candidate branches are reconciled with main, exact-head Android Full/Lite and process-death/no-replay pass, security/supply-chain review is complete, independent approval is recorded, and the resulting main SHA is validated.
- Dropbox Build378 archive metadata remains verified. PR #204/#205 source archives are not yet archived.

### Immediate next actions
1. Finish run `49672683674` on PR #204; inspect all test failures, lint/R8/size/SBOM output and artifact metadata.
2. Reconcile the six missing mainline commits on #204 and two on #205 without rewriting or dropping candidate work; rerun exact-head workflows.
3. Get current-head CI for #205 (including POSIX and Windows bootstrap, Android Full/Lite and process-death/no-replay); review Gradle compatibility warnings.
4. Reconcile PR #199 parser hardening and PR #203 UI/provenance work as separate current-main candidates; avoid creating more abandoned branches.
5. Update this handoff and `docs/agent-state.json` after every material change. Keep Dropbox Paper in sync only after GitHub source-of-truth records are current.


## Validation update — December 15, 2026 (19:15 EST)

- Main observed before this update: `3ed7e94d3a47099a19e39064d6a8f73329429dd7`.
- PR #204 remains at `5e96edca41d18608c6bd2e4c105258979c13e975`, now 53 ahead / 9 behind main. Exact-head process-death, docs hygiene and continuity passed; Android Full/Lite run `49672683674` remains in progress, with no APK artifacts yet.
- PR #205 latest head is `c24403cd01cfee14b2476228faeff6af33fe267a`, 41 ahead / 5 behind main. Exact-head Linux/POSIX bootstrap `49680568039`, Windows bootstrap `49680568222`, docs hygiene `49680568107` and continuity `49680568003` passed. Android Full/Lite `49680568060` and process-death/no-replay `49680568023` are in progress.
- PR #199 parser branch received a validation checkpoint commit `4065be4036ae92c3e5b4952b950fb0442bd42d91`; PR #203 GUI branch received checkpoint commit `72ea67a4157d8f2d3842282ee0f5cdbd1a0fadfe`. Neither has an exact-head workflow run discovered yet. Their divergence remains high (118/87 and 64/87 ahead/behind respectively).
- PR #205's current Gradle compatibility exception and PR #204's missing mainline commits remain blockers. No branch has been merged and no Build379 is claimed.


## Superseded-PR safety and UI hardening — December 15, 2026 (19:20 EST)

- Legacy PRs #195, #200 and #201 are now Draft with explicit notices identifying their replacement candidates (#204 for #195/#200; #205 for #201). Their branches remain preserved; no source deletion or PR closure was performed.
- PR #203 now includes ProviderAttributionFormatter hardening: provider-supplied labels are whitespace-normalized, non-whitespace ISO control characters removed, and bounded to 80 characters. Regression tests cover missing attribution, actual provider preservation, newline/control injection and output bounds. Current head 8514c51c25c6d18e7a68b3dd3c2b1eb1fd9be2ef plus test and normalization commits ending bf95998a98b98da0155d843280c2e1079f404f4a; no exact-head CI found, so this remains unvalidated.
- PR #199 current checkpoint head 4065be4036ae92c3e5b4952b950fb0442bd42d91; no exact-head CI found. Its scope spans parser, document extraction, research workspace, lifecycle tests and workflows; reconcile minimally against main.
- PR #204/205 validation status remains as above: #204 Android Full/Lite running with process-death/docs/continuity passed; #205 Android and process-death running with Linux/Windows/docs/continuity passed. No APK artifacts available yet.
- Keep all legacy PRs open as Draft until replacements pass and merge. Do not delete branches or publish Build379 prematurely.


## Forensic security and branch-state delta — December 15, 2026 (19:25 EST)

- Current main before this handoff update: `45658ea3c9213c3199c43823fc1714cd412142a8`.
- PR #199 source repair now bounds DOCX/XLSX ZIP expansion (8 MiB per XML entry, 64 MiB total expanded data, 256 entries) and fails closed with an explicit warning. Added an oversized-DOCX regression. Source head `4170e28d5dcbaa0de09f1d51ce48b076627863fe`, followed by docs checkpoint `6a01e1395d7212dcb689efd45cfadd7b53f606e3`. Not compiled or executed. Current compare 121 ahead / 91 behind.
- PR #203 provider attribution now sanitizes untrusted upstream labels (whitespace normalization, control-character removal, 80-character cap). Test now uses an actual newline and NUL. Current head `bd17cba095d62d6c6ef41cc24d40ecb02c0bf3cf`. Not compiled or executed. Current compare 68 ahead / 91 behind.
- PR #204 remains at 53 ahead / 13 behind; exact-head process-death/docs/continuity passed; Full/Lite CI still running.
- PR #205 remains at 41 ahead / 9 behind; exact-head Linux/Windows/docs/continuity passed; Full/Lite and process-death still running.
- Legacy #195/#200/#201 are Draft with supersession notices; their branches remain preserved. #199/#203 remain separate workstreams, not merge-ready.
- Dropbox Paper current revisions before this delta: handoff 113, control center 286, roadmap 213, build history 210. Refresh after the canonical GitHub ledger is updated.


## Provider-attribution sink closure — December 15, 2026 (19:30 EST)

A final display-sink audit found two raw provider-name outputs remaining after the initial formatter integration: the Live Context snapshot and copied route-diagnostics text. Both now call ProviderAttributionFormatter, matching the transcript path. Persisted ChatMessage metadata is deliberately unchanged to preserve raw upstream evidence; only presentation sinks are sanitized.

- PR #203 current branch head after this code and documentation update: `373a990a3425af20c983a007b5bbfe6810eeb308`, 70 ahead / 94 behind main `3aa613eac8ff860325424f322cea64040fb0d34b`.
- Provider label formatter normalizes whitespace/newlines, removes non-whitespace ISO control characters and caps output at 80 characters. Tests include actual newline and NUL input.
- No exact-head CI or process-death result found for this PR; all sanitizer changes remain unvalidated.
- PR #199 latest head remains `6a01e1395d7212dcb689efd45cfadd7b53f606e3`, 121 ahead / 94 behind; bounded archive extraction repair is unvalidated.
- PR #204/#205 exact-head workflows remain in progress. Do not close the draft legacy PRs or publish Build379.


## 2026-12-17 AppFunctions privilege probe correction

Commits `0ca66165f2e3d21c8a40882e0731cabe19990adb` and `e59cea9474ba76c61533a14e022b8702a765fca4` correct the diagnostic so a held assistant role plus `EXECUTE_APP_FUNCTIONS_SYSTEM` is not falsely reported as lacking cross-app invocation privilege. Runtime availability is based on `AppFunctionManager.getInstance(appContext)` rather than AndroidX class presence alone; system privilege still does not bypass NOUS host-adapter or owner-authorization gates. Exact-head Android and process-death checks are pending; Docs and continuity passed.

Follow-up regression coverage: the pre-API-36 fail-closed test now sets both AppFunctions execution permission facts to granted and still asserts cross-app/system invocation remains unavailable when the platform API/runtime is unsupported.

## Live integration checkpoint — 2026-12-17 (22:10 UTC)

**Verified main:** `7cefca9e03a797d2144b97d18b7510fdf09941b3`. Build378 (`1.10.324`, versionCode 378) remains the last verified integrated Full/Lite APK pair. Do not describe Build381 as a mainline release or claim a downloadable APK until its exact-head CI artifacts are retrieved and checked.

### Completed integration

- PR #231 merged to main as `4826a13fee72ac86221b42ac6c851c64f49a6ac3`: bounded A2A Agent Card metadata parser and unit tests (2 new files, 303 additions). The parser performs no network access or remote execution. A follow-up main commit clarified that hostname syntax checks do not constitute DNS resolution or SSRF protection.
- Main documentation now records the A2A parser's scope and the security requirements for any future HTTP discovery client.

### Active exact-head work

- PR #230 — Build381 GUI / Copy Chat provenance. Branch `feature/gui-redesign-20261217`; head `62fc60e52711e415a04f3f2e191c984cc2fd5d6a`; base main `7cefca9e03a797d2144b97d18b7510fdf09941b3`. Version `1.10.327`, code 381. Docs and continuity pass; Full/Lite Android CI and process-death are running. The diagnostic redactor now covers generic tokens/secrets, private keys, session IDs and X-API-Key in addition to bearer credentials, passwords, cookies, JWTs and common provider tokens. The feature remains owner-initiated; source and tool provenance are not shown in ordinary chat.
- PR #232 — optional Full-only FunctionGemma local tool router. Head `34b9ace0230bc8736b8afbabd03b896875eaf1aa`; base current main. Docs and continuity pass; Full/Lite Android CI and process-death are running. It remains a non-default, owner-imported model POC that proposes at most one registered read-only tool; it is not a chat provider or executor.
- PR #233 — current-main emulator ADB readiness recovery. Head `f278a6e185995f1d4564923284b6644ffd35e75c`; base current main. Docs and continuity pass; process-death is running. It adds bounded offline-transport reconnect, host-side success/failure tests and workflow integration. The local host-side test passed.

### Preserved work awaiting clean integration

- PR #221 unified capability execution: now Draft. Its old branch is 9 commits behind and carries a broad 468-commit divergent history plus MainActivity changes that overlap Build381. Do not merge it directly; selectively port the runtime and tests after Build381 is integrated.
- PR #223 Android permission-safe SMS/Bluetooth: now Draft. Keep its source and tests; port onto the validated Build381 MainActivity after #230 merges, then run exact-head Full/Lite and process-death checks.
- PR #222 emulator recovery: closed as superseded by #233. Its original branch remains preserved.

### Next sequence

1. Finish #230 exact-head Full/Lite tests, lint, APK assembly and process-death/no-replay. Retrieve both APKs and verify package IDs, version metadata, sizes, SHA-256 and artifact provenance.
2. Merge #230 only after those checks pass; verify resulting main CI and retrieve the mainline Build381 APK pair.
3. Rebase/merge #232 and #233 onto the resulting main commit, rerun exact-head checks, and merge only after their gates pass.
4. Port #223 permission-safe messaging and Bluetooth work onto the new mainline GUI; then selectively recover #221 unified capability execution.
5. Update this handoff and agent-state after each merge. Build378 remains the release checkpoint until the above evidence is complete.


## NOUS recovery checkpoint — 2026-12-18 18:40 UTC

- PR #238 Build381 recovery candidate: current source fixes are committed on `build381/recovery-candidate-20261218`. Initial Android CI run `50361638730` failed at `ProviderAccountLinkerTest.allBuiltInProvidersHaveAuthMetadata` (ComparisonFailure at line 25; 918 tests, 1 failure). Root cause: adding the built-in `gemini_nano` provider without a matching `ProviderAccountLinker.catalog` entry caused `metadataFor` to return the custom-provider fallback. Added explicit KEYLESS_FREE metadata and a regression assertion in commits `7f8e945bdae7e55faa9f3072427c6cdb45c6116c` and `0ba17f546ae49544db9e80f4d2bb228cf739ce96`. The new exact-head Android, process-death, docs and continuity runs must validate the final docs-synchronized head. No Build381 APK exists yet.
- PR #238 earlier checks: Docs hygiene `50361638800` and continuity `50361638789` passed on prior head `a9c34474b794a13ca6198193e52e67c2a8650235`; process-death `50361639063` remains in progress on that prior head and cannot validate the subsequent source commits.
- PR #236: current head `61f0d0c732449f34569201a8db21e315bdbc04bf`, based on main, 5 commits ahead / 0 behind, 3 files. Android CI `50343376984` and docs hygiene `50343376962` passed. Full/Lite debug artifact `17249223144` is available (66,934,273 bytes; Build378 / versionCode 378). APK hashes were previously recorded, but signing-certificate compatibility was not verified. Process-death/no-replay, continuity, independent review and owner acceptance remain open; keep Draft.
- PR #235: current head `3ed61f5254db1be15b8c3769ba8883a9a4b8900e`, based on main, 23 commits ahead / 0 behind, 9 files. Docs hygiene `50343466067` and continuity `50343465772` passed. No review submissions or threads. Independent approval and owner confirmation of repository protection settings remain required.
- PR #237: head `67894710a4bcae5f51ca5c62f41e5b4ce47900c6` is stacked on `feature/gui-redesign-20261217`; comparison to main shows 267 commits ahead / 0 behind. Only docs hygiene `50351734172` passed; no current-head Android build or process-death result. Do not merge or retarget this stack independently; recover its focused setup behavior only after the parent GUI integration is resolved.
- No PR was merged, no branch protection was changed, and no Build380 data or installation was touched.


## NOUS recovery checkpoint — 2026-12-18 19:10 UTC

- PR #238 Build381 candidate exact head `a2df122fdf9379cb1050a33c927d74e377052683`. Android CI run `50363082689` completed **failure** at the explicit Lite APK size-budget gate, not compilation or unit-test execution. Full/Lite unit tests, lint, R8 and both APK assemblies completed. Lite APK `NOUS-v1.10.327-lite-debug.apk` measured `31,203,195` bytes against `29,360,128` bytes (over by `1,843,067` bytes). Full APK `NOUS-v1.10.327-full-debug.apk` measured approximately 50 MiB and is below its 57,671,680-byte gate. SHA-256 values from the build log: Full `ded36117478268c5c0bc73b2acb878144dd9cd6b99c632d1fb5ec28c11acc2fa`; Lite `6260b51d1146c61af9342011d1f545678af4dabe37440f18c7237d7e8c5d9524`. The Lite size failure prevented the Full/Lite APK artifact upload; diagnostics artifact `17257776531` (21,706,522 bytes) is available.
- Process-death/no-replay run `50363082632` completed **success** on the same exact head; host-test artifact `17256469656` is available (610 bytes). Docs hygiene `50363083441` and Agent Continuity `50363082744` passed.
- APK metadata/signing verification is **not complete**. Build output provides filenames, byte sizes and SHA-256 only; package IDs, manifest metadata and signing certificate fingerprint have not been independently checked. Do not install over Build380 or claim update compatibility.
- Next action: diagnose the Lite DEX size increase (DEX accounts for `29,012,430` compressed bytes) and make a narrowly scoped size reduction without weakening the budget or removing required functionality; rerun exact-head Full/Lite tests, lint, assembly, size analysis and process-death. Then retrieve and inspect both APKs and compare the Build381 certificate with Build380.
- PRs #235–#237 remain unchanged: #235 docs/continuity pass but independent review and owner confirmation of protection settings are outstanding; #236 Android/docs pass with Build378 APK artifact available, but process-death/continuity/review/owner acceptance remain outstanding; #237 remains stacked on the broad #230 GUI branch with only docs hygiene passed on its current head. No reviews or inline threads exist on #235–#238. No PR merged and no protection settings or Build380 installation/data changed.


## Build381 Lite size-gate diagnosis — 2026-12-18 21:20 UTC

- PR #238 current code head: `e6e103d57269208c096a69fbe68724b54523fc70`; latest validation: Android `50366229980` failed only at the post-build Lite debug APK size gate. Full/Lite tests, lint, R8 release minification, debug APK assembly and SBOM generation completed. Process-death `50366230053`, Docs `50366229999`, and Continuity `50366230058` passed.
- The CI workflow runs R8 for release variants but gates and uploads debug APKs. Lite debug is 31,203,195 bytes against 29,360,128 bytes (1,843,067 over); DEX contributes 29,012,430 compressed bytes across 12 DEX files. Do not describe this as an R8 failure.
- Candidate dependency `com.google.mlkit:genai-prompt:1.0.0` is new relative to Build378 and is required for keyless Gemini Nano. Lite release R8 usage output shows GenAI implementation classes removed from release; debug is unminified. This is a plausible contributor to debug DEX growth, not yet a measured byte attribution. Do not remove keyless Lite Nano or move it to Full-only without an evidence-backed replacement.
- Diagnostics artifact `17258429053` is available; it includes APK size breakdown and R8 mapping/usage files. No Full/Lite APK artifact was uploaded because the gate failed. No Build381 signature or Build380 update-compatibility claim is made.
- Next: attribute Lite debug DEX size by dependency/package, then make a measured reduction while preserving functionality and the 28 MiB gate. Build380 remains protected and installed.


## Build381 debug APK size experiment — 2026-12-18

- PR #238 received commit `2b438a52a2dd5e356349f6fb2c55d770be114d9b`, enabling R8 minification and resource shrinking for debug Full/Lite builds using the existing optimized ProGuard rules. Debug remains debuggable by default.
- This directly targets the measured Lite debug overage (31,203,195 vs 29,360,128 bytes). It is an experiment, not a confirmed fix. Verify debug mapping outputs, Full/Lite tests, lint, size gate, process-death, docs hygiene and continuity on the exact final head.
- PR #239 is based on PR #238; its Android CI did not trigger because the Android workflow only runs for PRs targeting main. The experiment was ported to PR #238, which targets main, so normal Android validation can run.
- No Build381 APK pair, signature match, or owner device acceptance is claimed. Keep Build380 protected.


# Build391 integration checkpoint — 2026-12-19

**PR:** [#244](https://github.com/rjmjr69/Nous/pull/244)  
**Branch:** `integration/build391-starter-download-20261219`  
**Base:** Build381 PR #238, head `33230aed408427a42796a25dbb22d4704dc19b78`  
**Candidate:** Build391 / 1.10.337 / versionCode 391.

## Port scope
- Ported PR #237's `LocalDeviceProvider.kt` starter-download implementation and its focused transfer tests; all three provider hunks and both test hunks applied cleanly against the Build381 source.
- Ported only the local-model guide composable into Build381 MainActivity, adding explicit Download Starter confirmation and preserving existing import/benefits actions. Did not copy PR #230's full GUI stack or PR #237's entire MainActivity.
- Build381 already contained the v3 first-run prompt key and owner-action prompt policy; those existing recovery changes were preserved.
- Added Build391 version metadata and `AetherAI/BUILD391_CHANGELOG.md`.

## Validation and release status
- PR opened Draft; latest source head at checkpoint: `4926cdf13fa6a8c3f174747d1050449bfead9b38`.
- GitHub reported the PR mergeable against PR #238's current base when opened. Exact-head checks had not yet appeared at checkpoint.
- Android Full/Lite tests, lint, APK assembly, process-death/no-replay, docs hygiene and continuity are **NOT YET VERIFIED** for PR #244.
- The external independent security review of PR #237/#243 is still processing. Resolve any findings before promotion.
- No APK has been verified or device-tested from Build391. Build380 remains the owner-confirmed fallback; Build381 is the validated Q&A recovery candidate but does not include the downloader.

## Required acceptance
1. Verify PR #244 exact-head Full/Lite tests, lint, APK assembly and artifact generation.
2. Verify process-death/no-replay, docs hygiene and continuity on the exact final SHA.
3. Inspect download URL/redirect host validation, byte count, SHA-256, cancellation, partial-file cleanup, storage reserve, transfer serialization, metered consent and lifecycle behavior. Review specialist security findings.
4. Download exact workflow artifact; verify package IDs, versionName/versionCode, APK size, signature/certificate and SHA-256.
5. Owner device test on Galaxy S23: ordinary Q&A before and after model download, first-run offer, Wi-Fi download, explicit mobile-data consent path, cancellation, import existing model and narrow-screen layout.
6. Do not merge/promote or replace Build380 until all gates and owner acceptance pass.


## PR #244 targeting correction — 2026-12-19

PR #244 now targets `main` directly so the repository's main-targeted Android Full/Lite and process-death workflows can validate the combined source. Its head contains the Build381 recovery candidate from PR #238 plus the focused Build391 starter-download port. PR #238 remains an independent fallback reference; do not merge #238 separately if #244 passes and is selected for promotion. The base retarget itself did not trigger all path-filtered workflows, so this documentation commit intentionally creates a new pull_request synchronize event. Exact-head validation must use the resulting new SHA, not the pre-retarget SHA.


## Build391 downloader hardening continuation — 2026-12-19

- Active repair branch: `fix/build391-model-download-safety`, based on PR #244 source `e7ec884ca8463d950c4010b65c27d4e0ef31abdd`.
- Commits: `994ac1e050230527d1adbaf0c0a0e1d429f5ffbe` and `948b2e1a587ecaf26a327b61f96a0b02d1be0fc6`.
- Source changes: preserve existing model until replacement passes exact byte/hash verification; stage/restore old model around promotion; revalidate active network identity/internet/metered status before promotion; always clean partial files in `finally`.
- Validation status: **NOT YET VERIFIED** on this branch. Trigger and inspect exact-head Android Full/Lite CI, process-death/no-replay, docs hygiene and continuity before any install recommendation.
- Remaining review gates: bind the transfer to the approved Android Network or use a callback that cancels on network changes (the current identity recheck is defense-in-depth, not full socket binding); prove provider activation is not automatic on download completion; add targeted regression coverage for preserving an existing model and cancellation cleanup.
- Keep Build380 installed. Build381/391 debug signing incompatibility remains a separate blocker; do not suggest in-place installation.
- Next action: run exact-head CI on this repair branch, inspect compile/test output, then address any failures and the remaining network/provider lifecycle gates.

- Follow-up source correction: Build391's successful starter download no longer changes the active provider, enables local fallback or writes `provider=local_device`. It refreshes the model list and requires the owner's existing **Use** action. Runtime initialization still needs to be verified when the owner activates it.

- Network binding follow-up: the download socket now uses `downloadNetwork.openConnection(URL(...))` on the exact Android `Network` whose capabilities were approved. Post-transfer identity/capability checks remain. This is stronger than checking the default network only before and after transfer.

- Validation milestone at prior head `fe8f8252fa44628cb4f1d22917b1100030a84897`: all four workflows passed (Android Full/Lite build/tests/lint/assembly, process-death/no-replay, docs hygiene, agent continuity); APK and supply-chain artifacts were produced. Newer network-binding and documentation commits are not covered by those runs and must be revalidated at the latest head.
- Targeted downloader regression tests for existing-model preservation and cancellation cleanup remain outstanding; existing unit coverage only exercises metered policy and download-gate serialization.


## Build391 exact-head validation milestone — 2026-12-19

- PR #245, branch `fix/build391-model-download-safety`, exact source head `35c5980c8c344203ecf5a8f7e8dbce77fac3a797`, remains open, Draft, unmerged and targets `main` at `40a2357c6f42c8086fbd89515502a6fa19c1250c`.
- All four exact-head workflows passed: Android Full/Lite run `50533457254`; process-death/no-replay `50533457240`; docs hygiene `50533457352`; agent continuity `50533457317`. Android workflow built synthetic PR merge commit `165aae12edd6fc3246c8a059f99116f2f993370c`, whose parents are the current main base and exact PR head `35c5980c8c344203ecf5a8f7e8dbce77fac3a797`.
- Full and Lite test XML reports each contain 920 tests, zero failures, zero errors and zero skips. LocalDeviceProviderTest contains 9 passing cases; these cover provider catalog/runtime, tier selection, prompt formatting, supported extensions, metered consent and serialized transfer gate. They do not yet directly test preservation of the previous model after failed replacement or cancellation cleanup.
- APK artifact `17327579915`; supply-chain artifact `17328870947`; diagnostics artifact `17328242998`. Full APK: 31,553,562 bytes, SHA-256 `a4d94f0ec46517be9ab83953b4b515bbc94968a749a6725f2b0f3989cc213fd2`. Lite APK: 10,955,382 bytes, SHA-256 `c9d2c8ea4fae487864c43c6f1f21f597edb8d490d3a2bce239e5c677767d4c84`. Both hashes independently match the supply-chain manifest and the APK archive bytes.
- Build metadata: version `1.10.337`, versionCode `391`, AGP `9.1.1`, Gradle `9.3.1`, Java 21. CycloneDX SBOM contains 316 components. OSV scan result list is empty. Both APKs are classified `DEBUG_TEST_ONLY`; release signing is false and attestation is deferred until release.
- Independent external specialist review was started against the actual PR files and exact head. It is still processing; no review findings or approval are claimed yet. A prior attempt on PR #237/#243 stopped before obtaining implementation source and is not a completed review.
- Keep Build380 installed. No Build380 certificate comparison, Build391 in-place update compatibility or owner device acceptance is established.
- Next actions: receive and triage the independent review; add focused tests for prior-model preservation and cancellation cleanup; rerun exact-head workflows after any source changes; then complete owner device testing of download, cancellation, explicit activation and runtime initialization.


## External agent review delegation — 2026-12-19

- Requested CodeRabbit manual review on PR #245 after its automated draft-PR notice. CodeRabbit acknowledged and is processing current head `9615fd23a7bdc4a31f649dec40254d38e6bbba35` (review run `2da9cf6a-2da9-4d75-9171-e5676b1be49e`). Scope: downloader safety, lifecycle, network binding, activation, tests and whole-PR regressions. The request explicitly prohibits autofix/push; findings are for maintainer review.
- Also requested a separate CodeRabbit review on PR #236 for unsupported-capability fallback, user selection, Free Only/no-paid routing and regression coverage. Review request comment `7874694928`; completion not yet observed.
- The independent Firecrawl reviewer could not retrieve the actual implementation diff and stopped at its credit limit with an incomplete result. It returned no confirmed defects and no approval. Do not cite it as a completed review.
- Notion Custom Agent discovery was unavailable because the connected workspace requires Business-plan access. No Notion agent was launched.
- These external agents are advisory reviewers only. They have no repository write/merge authority; no auto-fix was requested or authorized.


## Documentation-head revalidation and review-capacity update — 2026-12-19

- Documentation and ledger commits advanced PR #245's current head to `836a3506bf9fab2b210c0e35a694ac5a1ba68cb5`; application source remains unchanged from validated code commit `35c5980c8c344203ecf5a8f7e8dbce77fac3a797`.
- On documentation head `836a3506...`, docs hygiene run `50539658392` and agent continuity run `50539658393` passed. Android Full/Lite CI `50539658441` and process-death/no-replay `50539658352` are still running. The earlier code-head APK hashes remain valid for the unchanged source commit; do not attribute those artifacts to the docs-only head as a separately assembled artifact.
- CodeRabbit is actively processing PR #245's full 35-file review. It reports the review snapshot from source/doc head `9615fd23...`; subsequent changes were documentation-only and do not alter application source. Wait for findings before changing code.
- The separate CodeRabbit request on PR #236 hit the free OSS review rate limit; no review ran. The bot reported the next included review availability after its cooldown. No paid review or billing change was authorized.
- Firecrawl's independent reviewer stopped with an incomplete result because it could not retrieve the implementation diff; it reported no confirmed defects. This is not a completed review.


## Build391 latest-head validation and source-audit checkpoint — 2026-12-19 21:15 UTC

- Current PR #245 branch head at checkpoint: `7ddfed35918b003f248eaba0eb69897d3afc5b9d`; PR remains open, Draft, unmerged, targeting main. The application source remains unchanged at validated code commit `35c5980c8c344203ecf5a8f7e8dbce77fac3a797`; commits after that source are documentation-only.
- Exact latest-head workflows on `7ddfed35918b003f248eaba0eb69897d3afc5b9d` all completed successfully: Android Full/Lite CI `50539762455`; process-death/no-replay `50539762535`; docs hygiene `50539762402`; agent continuity `50539762450`. This supersedes the earlier pending status on docs head `836a3506...`.
- CodeRabbit's automated comment explicitly says the Draft PR was not automatically reviewed. A manual `@coderabbitai review` request exists (comment `7874688262`), but no submitted review or inline review threads are present as of this checkpoint. Do not describe this as an active review or approval until a review submission appears. PR #236's review remains rate-limited; no review was performed.
- Source-level maintainer audit identified a concrete rollback-reporting gap in `LocalDeviceProvider.kt`: when promotion of the verified partial model fails, the code calls `backup.renameTo(target)` without checking its Boolean result, then reports that the previous model was preserved. If restoration also fails, the original model remains under the `.previous` name and the returned error is misleading. Fix by checking restoration success and reporting the backup path/recovery state accurately; add deterministic regression coverage for both successful and failed restoration.
- Existing `LocalDeviceProviderTest.kt` has 9 cases. It still lacks direct tests for prior-model preservation after failed replacement and partial-file cleanup on cancellation. Add these alongside the rollback restoration test before promotion review.
- Build391 APKs remain DEBUG_TEST_ONLY, not release-signed; no Build380 signing compatibility or owner-device acceptance is established. Keep Build380 installed and protected; do not recommend in-place installation.
- Next actions: implement and test rollback restoration reporting plus cancellation cleanup; rerun all exact-head workflows; request/obtain a genuine CodeRabbit review (manual trigger must result in an actual review submission); then perform Galaxy S23 acceptance and Build380 signing-compatibility analysis.


## Build391 rollback hardening and regression coverage — 2026-12-19

- Source fix committed as `481eb0df03a0c8df9eae13bfc4a18cceff17e090`: failed promotion now checks whether the previous model backup was actually restored. If restoration fails, the returned error explicitly identifies the retained `.previous` recovery path rather than falsely claiming the old model was preserved.
- Test commit `6d148b45d6b203f619bd881b11ca97b88e41aafe` adds three focused tests: successful restoration of a known-good prior model, explicit reporting of failed restoration when the backup is unavailable, and idempotent cleanup of a partial model file.
- These tests exercise the rollback/cleanup helpers directly; they do not yet simulate a real HTTP transfer cancellation end-to-end. Owner-device cancellation testing remains required.
- The previous latest-head four-workflow success was on `7ddfed35918b003f248eaba0eb69897d3afc5b9d`. The new source/test commits have not yet been validated by CI at this checkpoint. Query exact-head workflow runs for `6d148b45d6b203f619bd881b11ca97b88e41aafe` and the final docs-synchronized head before treating this repair as validated.
- CodeRabbit review status remains unconfirmed: its bot comment said the draft PR was not automatically reviewed; the manual review request exists but no review submission/inline threads were observed. No external approval is claimed.
- Build380 remains protected and installed. No Build391 release signature match, in-place update compatibility or Galaxy S23 acceptance is established.


- CI scheduling note: the first PR workflow attempt associated with test commit `6d148b45d6b203f619bd881b11ca97b88e41aafe` started Android run `50543319544` and process-death run `50543319536`, but both jobs were cancelled before build/test steps as subsequent documentation synchronization advanced the branch. Docs hygiene `50543319554` and continuity `50543319535` passed on that intermediate head. Re-run/verify Android and process-death on the final documentation-synchronized branch head before treating the new rollback tests as validated.


## Build391 compile failure triage and test correction — 2026-12-19

- Android CI run `50543380982` on PR head `5dbc18b22bd17224530f717f8718b602f8cfcd34` failed during Full/Lite unit-test Kotlin compilation. The exact compiler diagnostic was that `createTempDir(...)` is deprecated and treated as an error by this project's Kotlin compiler. This was introduced by the newly added regression tests, not by production Kotlin source.
- Corrected the three test fixtures to use `kotlin.io.path.createTempDirectory(...).toFile()` in commit `bd241747f1524ea0eafd4384757ea6f7f0f717c2`. This removes the compiler-blocking deprecated calls. The correction is not yet validated by CI at this checkpoint.
- Docs hygiene run `50543381047` and continuity run `50543380990` passed on the intermediate docs-synchronized head. Process-death run `50543381020` was still running at last poll. Recheck before final reporting.
- Latest CodeRabbit status: draft PR is not automatically reviewed; manual request comment `7874688262` exists but reviews and inline threads remain empty. No external review/approval.
- Next: synchronize this compile fix into both continuity documents, then inspect exact-head Android Full/Lite and process-death runs; triage any further compiler/test failure before proceeding.


## Build391 latest exact-head validation and artifact checkpoint — 2026-12-19 22:05 UTC

- PR #245 remains open, Draft and unmerged. Current branch head: `1bb7a688052d2cb14a1bbdfbd69bd7ef0759264d`; target main SHA: `40a2357c6f42c8086fbd89515502a6fa19c1250c`. Android CI built merge commit `c2a1a16e83b652779c3dd2df6de386ec00589d6a` with the PR head as its source parent.
- Exact-head Android Full/Lite CI run `50543885818` passed: Full/Lite unit tests, Android lint, release R8 minification, debug APK assembly, APK size gates, CycloneDX SBOM generation and OSV scan. SBOM contains 316 components; OSV scanner exited 0. Exact-head process-death/no-replay run `50543885844` passed. Docs hygiene `50543885816` and agent continuity `50543885878` also passed.
- APK artifact `17333180590` is available from run `50543885818` (30,851,753-byte archive; expires 2027-01-18). Full APK: `NOUS-v1.10.337-full-debug.apk`, 31,553,570 bytes, SHA-256 `dd34a1a447bf355203fb726faaac5299991bc519c3734aed9ec88743a780a1f7`. Lite APK: `NOUS-v1.10.337-lite-debug.apk`, 10,955,394 bytes, SHA-256 `4e958827c7224c5f573eb3c1b212a47216315fcef1784ac67b2ee675aa913a3b`. Package base `com.aetherai.app`; version `1.10.337`, versionCode 391. Full and Lite are distinct flavors; Lite package suffix is `.lite`.
- Size gates passed: Full budget 57,671,680 bytes; Lite budget 29,360,128 bytes. Full is approximately 31.55 MB and Lite approximately 10.96 MB. These are debug/test APKs, not release-signed artifacts.
- The APK CI run checked build outputs and supply-chain evidence; it did not establish Build380 certificate compatibility or owner-device acceptance. Keep Build380 installed. Do not recommend installing either debug APK over it.
- CodeRabbit latest independent review request remains unfulfilled: PR #245 reviews endpoint is empty; PR #236's manual review was rate-limited. No independent approval is claimed. Firecrawl's earlier attempt was incomplete and returned no implementation diff.
- Next actions: verify artifact contents/signature metadata and compare with protected Build380 signing identity without exposing signing secrets; obtain a genuine independent review; test download, cancellation, explicit Use and local runtime initialization on the Galaxy S23; then revalidate the integration candidate against current main. No merge is authorized by this checkpoint.


## Build391 exact-head green and cleanup-test linkage — 2026-12-19 22:55 UTC

- Current PR #245 head before this checkpoint: `268b43fa6c2e4b75ac4347e18352f2bad9c79d6a`. Exact-head Android Full/Lite run `50545887939`, process-death/no-replay `50545888121`, docs hygiene `50545888079`, and agent continuity `50545888071` all completed successfully on that SHA.
- Android run `50545887939` uploaded current-head Full/Lite debug APK artifact `17334205556` (30,851,752-byte archive; expires 2027-01-18), supply-chain evidence `17333462548`, source archive `17333547219`, and diagnostics `17333378572`. Artifact metadata is available, but this checkpoint does not claim newly recomputed inner APK SHA-256 values or Build380 signature compatibility. Existing Build391 hashes in the preceding checkpoint refer to the earlier source head and must not be copied forward as hashes for this new artifact.
- Source audit identified that `cleanupPartialModelDownload(partial)` had a unit test but production cleanup still called `File.delete()` directly. Updated production stale-partial, cancellation, failure and finally cleanup paths to call the tested helper. Stale partial cleanup now fails closed if deletion fails; cancellation remains the thrown result and cleanup is best-effort in cancellation/failure/finally paths.
- Source commit: `d3df4a1f7d846724b57e464b58f39b779651d9c9`. This change invalidates the prior exact-head CI evidence; trigger and verify fresh Android Full/Lite, process-death, docs hygiene and continuity checks on the new head.
- PR #245 remains Draft and unmerged. Reviews endpoint and inline review threads were empty at the last check; no independent approval is claimed. Firecrawl's earlier review attempt returned no code diff. Build380 remains protected and installed; no in-place update is authorized.
- Next action: synchronize this source change in the state ledger, run all exact-head workflows, and then request/review a real independent review. Device download/cancellation/explicit Use/runtime acceptance and signing comparison remain open.

## Owner request — larger local-model download choices — 2026-12-20

- Added browser download links to the model guide for Gemma 3 1B INT4 (~584 MB; Gemma terms/Hugging Face acceptance may apply) and Qwen2.5 1.5B Q8 (~1.6 GB; Apache-2.0, 4096-token context).
- Qwen2.5 1.5B is now the recommended larger model for 8 GB RAM devices. Gemma 4 E2B is marked 12 GB+ rather than recommended for an 8 GB phone.
- Links open Hugging Face in the browser. After downloading the `.litertlm` file, the owner returns to NOUS and uses Import. The download itself does not imply that the model will initialize; the Galaxy S23 runtime, memory, speed and multi-turn tests remain outstanding.
- Source files changed: `LocalDeviceProvider.kt`, `MainActivity.kt`, and `LocalDeviceProviderTest.kt`. Regression coverage checks the source links and RAM tier recommendation.
- Current code checkpoint: `f9242e0b205ff7ed9a516fb6636392374ec6c239`. Fresh exact-head Full/Lite, process-death, docs hygiene and continuity checks are required after the documentation/state updates. PR #245 remains Draft/unmerged; Build380 is untouched.

## Default-model preference confirmation — 2026-12-20

Owner confirmed: retain the smaller Qwen3 0.6B INT4 (347 MB) as the default starter; larger models are optional downloads only. Updated `recommendedTierForDevice` to keep Qwen3 0.6B as the recommended default on 5.5 GB+ phones, including the 8 GB Galaxy S23 and 12 GB devices. Qwen2.5 1.5B Q8 (~1.6 GB) and Gemma 3 1B INT4 (~584 MB) remain optional browser downloads; the Qwen option is explicitly labelled as a larger option. The Gemma label now accurately says INT4. Regression tests assert the small default remains selected for 8 GB and 12 GB devices. The starter's automatic initialization and smoke-test path is unchanged. Fresh exact-head CI is required before APK delivery; no APK is ready yet and Build380 remains protected.

## Download size verification correction — 2026-12-20

Verified the exact linked Gemma artifact is `gemma3-1b-it-int4.litertlm`, listed by Hugging Face at 700 MB. The previously shown 584 MB figure belongs to a separate `.task` file, so the catalog was corrected to ~700 MB / 700 MiB estimate. Qwen3 0.6B remains the default; larger options are opt-in. App Full dependency is LiteRT-LM 0.20.1, satisfying the Qwen2.5 1.5B model card's stated minimum 0.18.0; actual Galaxy S23 inference remains untested.


## Exact-head CI and APK artifact checkpoint — 2026-12-20

- Candidate PR #245 branch head: `8c8300fc358ba6ea3732e935adc4d3ba515249b1`; base main remains `40a2357c6f42c8086fbd89515502a6fa19c1250c`.
- Exact-head Android Full/Lite workflow run `50662236957` passed unit tests, Android lint, release R8 minification, Full/Lite debug APK assembly, APK size budgets and CycloneDX SBOM generation. Process-death/no-replay run `50662236939`, docs hygiene `50662236961`, and agent continuity `50662236947` also passed on the same head.
- APK artifact archive: [run 50662236957 / artifact 17380783982](https://github.com/rjmjr69/Nous/actions/runs/50662236957/artifacts/17380783982), 30,927,152 bytes; archive SHA-256 `798bc6741a4d29a3186eca3ace061ee938c96e7945ff7edc85982c151b77f609`.
- Full debug APK `NOUS-v1.10.337-full-debug.apk`: 31,586,346 bytes; SHA-256 `d9553d28fa85cdb9a3fb1418b90c8b59ee64d4aac2c892595d21c1d6a9b8e9ef`; package `com.aetherai.app.test`.
- Lite debug APK `NOUS-v1.10.337-lite-debug.apk`: 11,004,546 bytes; SHA-256 `165c5b1b9b1f7ba44b4bc2df74f6e69817e905801d2415fb647b17d1a0eb1044`; package `com.aetherai.app.lite.test`.
- Version metadata: versionCode 391, versionName 1.10.337. Both APKs passed their configured size budgets (Full 55 MiB; Lite 28 MiB). SBOM contained 316 packages; OSV scanner exited 0.
- Signing mode was `EPHEMERAL_ANDROID_DEBUG` because no owner-controlled test keystore was configured. The certificate digest is not recorded in this checkpoint; repeatable signing and comparison with Build380 remain unresolved. Do not assume update compatibility or install over Build380.
- Qwen3 0.6B INT4 (347 MB) remains the default starter; Qwen2.5 1.5B Q8 and Gemma 3 1B INT4 (~700 MB) remain optional. This checkpoint validates compilation/tests and artifact production, not real-device model inference.
- Remaining gates: independent source/security review; owner Galaxy S23 download, activation, local inference and multi-turn acceptance; inspect the APK signer certificate from the artifact; establish repeatable owner-controlled test signing. PR #245 remains Draft/unmerged. Build380 remains protected.


## Continuity-ledger validation correction — 2026-12-20

- Documentation synchronization commit `d833a07589633502a91a5e12b039b4261cf94ada` recorded the previous exact-head artifact correctly but set `active_integration_candidate.status` to a descriptive string outside the validator's allowed evidence-state enum.
- Docs hygiene passed on that head (`50664712271`). Agent continuity rejected the status label (`50664712299`). Android CI stopped at its source-verification gate before Gradle/tests/APK assembly (`50664712459`); do not describe this as an Android source/test failure. Process-death run `50664712342` was still running at last poll.
- Corrected the status to `INTEGRATION_CANDIDATE_CHECKS_RUNNING` and marked the fresh exact-head gates pending/running. The prior successful APK archive and hashes remain evidence for code head `8c8300fc...` only, not for the docs-only head.
- Fresh Full/Lite, process-death, docs hygiene and continuity checks are required after this correction. Build380 remains protected; no install-over or merge is authorized.


## 2026-12-23 — independent delete-path remediation checkpoint

Source commits added on `fix/build395-review-findings`:
- `3d1c65d823c1ef54057ee9729ed78acb700b5ada` — `ConversationStore.delete()` now returns a success result, verifies actual transcript-file removal, restores the prior index when file deletion fails, removes the in-memory tombstone when index persistence fails before commit, and retains the tombstone if rollback itself fails.
- `33f4f0c1882806b23df34a243289cf471357a359` — added deterministic tests for transcript file-delete failure and index-write failure.
- `a7b20b494289bd322a70f28fff9bafbf85e7c66f` — MainActivity clears/switches the active conversation only when store deletion returns true; failures preserve the active transcript and surface an error.

The change is now the exact PR #280 head. Fresh exact-head workflows: Android Full/Lite `51230047289`, process-death/no-replay `51230047120`, docs hygiene `51230047334`, continuity `51230047118`, release validation `51230047141` — all queued/pending at checkpoint. Previous run `51227516120` and process-death `51227516105` are superseded by this source head.

Still required before PR #280 acceptance: deterministic Full native-engine lifecycle tests for unload/cancel/close ordering and failure poisoning; verify all new deletion tests in Full/Lite; review rollback failure behavior and exact-head CI. No merge.


# Build395 follow-up — FreeAI and ConversationStore identity hardening (2026-12-23)

PR #280 (`fix/build395-review-findings`) now includes focused source/test commits for two previously reported review blockers.

- FreeAI device authorization now fails closed on unknown OAuth errors even when a token is present; polling intervals and deadlines are bounded; device/poll/token-test response bodies are capped at 64 KiB; device/user codes and verification URLs are length-limited; trusted verification URLs reject alternate HTTPS ports.
- ConversationStore canonicalizes UUID identity at load/save/rename/delete boundaries; index parsing normalizes and deduplicates case variants; safe resolution supports legacy uppercase filenames; load requires an indexed or newly allocated ID; preferred ID allocation avoids orphaned legacy files.
- Tests added for unknown OAuth error plus token, polling bounds/deadline, oversized response bodies, device field limits, alternate ports, and uppercase legacy index/file read/rename/delete plus stale alternate-case operations.
- Source commits are recorded in [Build395 remediation](BUILD395_REVIEW_REMEDIATION_2026-12-22.md).

**Remaining blocker:** deterministic fake-based Full `LocalEngineHolder` lifecycle tests have not yet been added. Exact-head Android Full/Lite and supporting validation are pending after these changes; do not reuse earlier CI. PR #280 remains branch-only and must not merge directly to main. Preserve Build380/381 and owner signing identity.
