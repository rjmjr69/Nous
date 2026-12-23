# Parent integration repair checkpoint — 2026-12-23 21:25 UTC

**PR #210 latest code head:** `4233461658a662672b6fa2bcbc04ba640910faed`
**Base:** main `40a2357c6f42c8086fbd89515502a6fa19c1250c`; **642 ahead / 0 behind**, 145 changed files.
**Source repair:** restored PromptTemplateLibrary, QuantumCircuitSimulator, GitHubAppBuilder and their existing tests; restored CredentialDraftMergePolicy.includePendingFactoryTokenDraft; added BusyMarkMotionPolicy; replaced the obsolete social-login/WebView dialog with native share-sheet/app handoff matching the current cookie-free SocialHubHelper.
**Prior failed evidence:** Android run `51439940314` on `ea2b6c3a` failed Kotlin compilation because MainActivity referenced deleted source types and obsolete SocialHubHelper APIs. The new code head contains the reconciliation; do not count the prior run as current validation.

## Exact-head checks queued on code head `4233461658a662672b6fa2bcbc04ba640910faed`

- Android Full/Lite CI `51441065673`: pending.
- Process-death/no-replay `51441065703`: pending.
- Docs hygiene `51441065692`: queued.
- Agent continuity `51441065647`: queued.
- Release workflow validation `51441065861`: queued.

## Parallel workstreams

- **PR #280 Build395:** latest head `d0bdf294a97889f8c098d245c48c663edfcd8f9f`; Android `51434404956`, process-death `51434404921`, docs `51434404952`, continuity `51434404940`, release `51434405033` all passed. Full/Lite CI artifact `17707760296` is available. Independent review and selective integration into #210 remain.
- **PR #283 Jarvis GUI/A2A:** latest branch head `ff1149f98aed6f1862c6c984fe228a816d14dab3`. The GUI now includes response-mode quick control/persistence, response-only text scaling, reduced-motion sigil gating, and the branch-specific BuildConfig/release test-variant repairs. It is still divergent from the moving #210 parent; refresh the parent base and reconcile the overlapping source files before merge. Do not use stale #283 CI as evidence for this head.
- **PR #306 parser/attachments:** code/test head `3a02d32ff05f2e99a20a00072511931cf114e2c6`; Android Full/Lite `51426440516`, docs `51426440456`, continuity `51426440291` passed. Three CodeRabbit threads for truncation propagation, handoff checkpoint and workstream registration have been resolved after verifying source/docs. Fresh independent review and integration remain.
- **PR #307:** validation-only mirror; never merge.

**Next action:** finish #210 exact-head CI and process-death, reconcile #283 against the refreshed parent without losing either branch's source changes, and continue independent #306 review/integration planning. Keep #280 validated but separate until selective integration. Do not merge to main until all exact-head gates, independent review and authorized approval pass. Preserve Build380/381 and owner signing.

---

# NOUS Build380 — 1.10.326

**Status:** Integration candidate on PR #210; not merged or released.  
**Base:** main / Build378 / 1.10.324.  
**Purpose:** Carry forward the Build379 reliability baseline while adding the interoperable capability catalog and keyless local AI route.

## Mission and install experience

NOUS is an interoperable Android assistant and task-execution orchestrator. The target first-run experience is install-and-use with visual/permission-based setup, not manual provider-key entry. Deterministic local capabilities and Android-managed inference are preferred. Remote services must disclose data egress and require owner authorization. Free Only remains fail-closed; no hidden paid route or embedded shared provider secret is permitted.

## Included implementation

### Keyless Android-managed inference

- Added Gemini Nano through ML Kit GenAI Prompt API 1.0.0 and Android AICore.
- Provider requires no user Gemini API key and bundles no model weights.
- Runtime status is checked before inference. DOWNLOADABLE and DOWNLOADING states are reported without silently starting a large model download; unsupported devices fail with a clear explanation.
- Streaming uses the existing AiProvider contract; prompt history is bounded, stale tool-protocol transcripts are excluded, system instructions are reserved during truncation, cancellation propagates, unknown runtime statuses fail closed, and the ML Kit client is closed in finally.
- Gemini Nano is local-only and Free Only. Published device support is authoritative; Galaxy S23/S23 Ultra are not on the currently published direct Gemini Nano device list.

### Optional keyless local starter model

- Added an owner-confirmed download for Qwen3 0.6B INT4 NO-THINK from the official LiteRT Community Hugging Face repository. The artifact is 347,251,840 bytes, Apache-2.0, and the SHA-256 is pinned to the published file digest.
- The download uses app-private storage, exact byte-count and digest verification, progress reporting, insufficient-storage checks, cancellation and immediate connection disconnect on cancellation. Partial or mismatched artifacts are discarded.
- The LiteRT-LM engine now respects the model's embedded 1,280-token KV-cache limit rather than applying the generic 2,048-token setting. Cancellation is propagated rather than converted into an inference error.
- The starter is optional, Full-build only for inference, and requires actual model-load/inference acceptance on the target device. A successful download does not prove runtime compatibility.

### Unified capability catalog and orchestration metadata

- Compose local tool registry, provider catalog, Android AppFunctions and owner-reviewed MCP profiles into one deterministic read-only catalog.
- Catalog snapshots detach and freeze mutable metadata; duplicate source IDs and duplicate projected IDs fail closed.
- Capability metadata includes publisher, protocol/version, endpoint origin/fingerprint, execution location, data-egress class, trust, auth scopes, modalities, cost, latency, verification and idempotency context.
- Capability discovery does not grant execution authority. AgentToolRegistry and AgentTaskExecutor remain the local execution authorities.
- Context7 query-docs descriptors bind both query-docs and resolve-library-id definitions, approval, connection state, cost, auth scopes and fingerprints.
- Penpot read-only inspection descriptors bind the fixed host-script execute_code bridge and its approval/fingerprint; the bridge itself is not exposed as a model-callable capability.
- Unknown egress, unapproved endpoints, paid/unknown-cost routes, and unsupported adapters remain fail-closed.

### Routing and privacy hardening

- Eligible ready local/approved routes are preferred before blocked, unreviewed or unknown-egress alternatives are surfaced.
- Local-only diagnostics verify all other constraints before reporting a remote-only match.
- Registered but unimplemented candidates remain visible in diagnostics; constraint mismatches are not mislabeled as missing tags.
- Remote endpoint origins are structurally parsed and reject malformed HTTPS URLs, credentials, paths, queries, fragments and invalid ports (zero/out-of-range). Non-device descriptors default to UNKNOWN egress; known network-backed built-ins explicitly declare OWNER_DATA_ALLOWED, while on-device handlers retain LOCAL_ONLY.
- Built-in web search and source preview correctly declare owner-data egress, including AppFunction exposure.
- Provider readiness is model-specific: the host can supply exact configured model IDs and a per-model readiness callback; unconfigured presets remain NEEDS_MODULE and custom local model IDs are surfaced without marking sibling presets ready. Billing metadata uses the effective security billing classifier; the OpenRouter openrouter/free alias is explicitly recognized as free-tier, while unknown account-level billing remains UNKNOWN.

### Kotlin and platform baseline

- Baseline remains Kotlin Compose 2.4.21, AGP 9.1.1, Gradle 9.3.1, KSP 2.3.15 and JDK 21 CI.
- Kotlin 2.5.0 research is documented. Upgrade remains isolated until KSP/Compose compatibility is independently verified and the current integration is green.
- Process-death CI uses API 30 AOSP ATD x86_64 on the hosted Linux runner; physical ARM64 owner-device acceptance remains separate.

## Keyless model strategy and known limitations

- Android AICore/Gemini Nano is the zero-key local route where the runtime reports AVAILABLE.
- For Snapdragon 8 Gen 2 / SM8550, Google LiteRT-LM documents a Gemma 3 1B NPU variant (~657 MB, 1,280-token context); the generic CPU/GPU model is about 584 MB. Model access is gated by Gemma terms/Hugging Face login, not a Gemini API key.
- The Full flavor has LiteRT-LM and manual model import. It does not currently package the matching Qualcomm QAIRT/QNN runtime and dispatch libraries; NPU acceleration is not claimed. The next local-AI milestone is a low-friction, explicit official model download/import flow and actual-device GPU/CPU validation.
- Google Play AI packs are a future Play Store distribution option, not a direct GitHub APK solution.
- Firebase AI Logic is the candidate hosted cross-device fallback, but it is research-only until an owner-controlled Firebase project, production App Check, quotas, privacy consent and Free Only enforcement are configured.
- No placeholder Firebase config, debug App Check token, provider secret or paid route may be shipped.

## Regression coverage added

- Gemini Nano lifecycle, status, prompt and cancellation handling.
- Provider identity, exact-model readiness and effective billing classification.
- Capability catalog composition, immutable snapshots and duplicate rejection.
- AppFunction and built-in network egress classification.
- MCP Context7/Penpot composite workflow approval and fingerprinting, including invalidation when the Penpot bridge definition changes.
- Exact local model readiness, including custom configured IDs without provider-wide readiness leakage.
- Route preference, locality, risk, modality, latency, endpoint validation and implementation-gap diagnostics.

## Validation and release gates

- Exact-head Full/Lite tests, lint, R8, APK assembly, size budgets, SBOM and OSV.
- Exact-head process-death/no-replay, docs hygiene and continuity.
- Independent review and approval.
- Verify Full/Lite APK version metadata, sizes, SHA-256 and provenance.
- Physical ARM64 install and owner acceptance. User's prior Build379 feedback was that the GUI looked acceptable but ordinary questions still failed; this is not considered passed until Build380 is tested.
- Do not merge or call this a release until every gate passes.

## References

- Android ML Kit Prompt API: https://developers.google.com/ml-kit/genai/prompt/android
- AICore device support: https://developers.google.com/ml-kit/genai/prompt/android/get-started
- Firebase AI Logic: https://firebase.google.com/docs/ai-logic
- LiteRT-LM Android: https://developers.google.com/edge/litert-lm/android
- Google Play AI packs: https://developer.android.com/google/play/on-device-ai
- Kotlin 2.5.0 compatibility: https://kotlinlang.org/docs/gradle-configure-project.html


## Build identity contract

The repository source-verification contract now requires versionCode 380 and versionName 1.10.326 for the active Build380 candidate. Build379 remains the historical PR #207 artifact; it must not be reused as the candidate build identity.

## Lean core audit — 2026-12-17

Added `docs/LEAN_CORE_AND_FEATURE_TRIM_PLAN_2026-12-17.md` after auditing the Build380 branch. The audit records 130 Kotlin app source files, a 12,222-line / ~692 KB MainActivity, the direct runtime dependency set, provider catalog breadth, manifest permissions/services and specialist feature candidates. No code feature or permission was removed in this documentation-only step. The next phase is exact-SHA Full/Lite APK Analyzer/R8/dependency evidence, followed by safe UI simplification and optional-feature separation. Preserve owner authorization, encrypted restore, capability routing, MCP/AppFunctions, local AI and process-death recovery.

## Lean-core trim 1 — 2026-12-17

Removed the standalone classical quantum-circuit teaching simulator from the Explore surface and source tree, including its dedicated tests and stale imports/prompts. Repository code search confirmed no remaining production references after removal. This removes an unrelated educational demo from the default assistant app; actual APK size impact is unverified pending exact-head Full/Lite artifacts and R8 analysis. No owner/security/task/backup behavior was intentionally changed.

## Lean-core trim 2 — 2026-12-17

Replaced the Explore tool catalogue with a compact Capabilities screen. Removed static prompt tiles for research, writing, coding, image understanding, document analysis and voice, plus the separate GitHub App Factory entry card. These workflows remain accessible through chat/capability discovery; optional Skills, MCP and Playbooks remain available from one entry. This is a UI-surface reduction, not a claim of APK-size savings.

## Lean-core trim 3 — 2026-12-17

Removed the unreachable standalone GitHub App Factory implementation and its test (304 production source lines plus test). The Explore entry was removed in the compact capability UI, and repository-wide code search found no remaining production call sites. This does not remove GitHub interoperability; repository/issue/PR workflows remain separate capabilities. Packaged APK impact is unverified pending exact-head R8 and artifact analysis.

## Lean-core trim 4 — 2026-12-17

Removed the obsolete embedded social login/session browser and cookie/scraping compatibility APIs. Social post drafting remains supported through native app-targeted Android shares or the Sharesheet, with owner review/publishing in the destination app. Removed the stale OpenSocialSession command that referenced a no-longer-existing UI. Updated tests. This reduces session/WebView security surface; APK-size savings remain unverified.

## Lean-core trim 5 — 2026-12-17

Removed the unused PromptTemplateLibrary source file after repository-wide code search found no production references to its template model or catalog formatter. Chat and skill-pack capabilities remain; this deletes redundant static prompt metadata, not the underlying research/image/coding/local-calculation features. APK-size impact is unverified.

## Lean-core source metrics — 2026-12-17

After the five source/UI trims, the app production Kotlin file count is 127 (baseline 130), and MainActivity is 686,715 bytes (baseline 692,335). Deleted production files: QuantumCircuitSimulator.kt, GitHubAppBuilder.kt and PromptTemplateLibrary.kt. SocialHubHelper now provides native text sharing only. Direct runtime dependency declarations remain 16; reviewed dependencies have active call sites. These are source metrics, not APK size savings. Full/Lite APK Analyzer, R8, DEX/native/resource breakdown and exact artifact hashes remain pending.


## 2026-12-17 follow-up hardening and research

- Qwen3 starter downloads now require an unmetered network by default. The confirmation dialog offers a separate, explicit **Use mobile data · 347 MB** action. The downloader enforces this policy itself, so UI state alone cannot bypass the guard. A pure policy regression test covers unmetered, metered-denied and metered-owner-approved cases.
- Cancellation disconnects the active HTTP connection, propagates coroutine cancellation, and deletes partial files. The exact byte count and SHA-256 remain required before the model is accepted.
- Kotlin 2.5.0 is not blocked by a confirmed KSP incompatibility: the official KSP quickstart explicitly uses Kotlin 2.5.0 + KSP 2.3.15, while the KSP overview table still lists 2.4.x as the maximum. After Build380 is green, run an isolated KGP/Compose 2.5.0 + AGP 9.1.1 + Gradle 9.3.1 + KSP 2.3.15 canary, including AppFunctions code generation and all Full/Lite release gates.
- LiteRT-LM 0.20.2 is the latest upstream source release, but the latest Android Maven artifact currently verified is 0.20.1; keep the pinned Android dependency until a 0.20.2 Android artifact is published.
- A deep optimization audit identifies the broad data-package ProGuard keep rule as a likely R8 shrink blocker. It is intentionally not removed until reflection, serialization, backup/restore and native-entry contracts are mapped and regression-tested.
- No Build380 APK size reduction or model inference success is claimed until exact-head APK Analyzer/R8 evidence and physical-device acceptance are available.


## R8 and model manifest follow-up — 2026-12-17

- Removed the blanket ProGuard keep rule for every class/member in com.aetherai.app.data (commit f08fdef17bc9103b6b48247bd8966af2db21ab86). This is an experiment pending Full/Lite release R8, regression tests and APK size reports; no byte savings are claimed yet.
- The current Qwen3 no-think model file is verified against the upstream manifest: 347,251,840 bytes, Apache 2.0, SHA-256 2df6821ec12702dafd33915e7a1a1adc7c4b053f3672fd9555dfaf3a114c4139.
- CI already performs a deterministic, pixel-identical lossless WebP conversion for the two largest brand PNGs and checks for more than 100 KB combined savings.
- The CI APK analyzer attributes compressed/uncompressed sizes by DEX, native libraries, resources, assets and other entries; Build380 results remain pending.


## Import safety follow-up — 2026-12-17

- Manual model import now checks available internal storage before copying, preserves a 512 MB free-space reserve during the transfer, enforces a 6 GB maximum, and checks coroutine cancellation between 64 KB read chunks. Partial files are deleted on failure/cancellation; successful imports are still atomically moved into the private model vault.
- The 6 GB cap is deliberately above the largest currently listed catalog model (~3.65 GB). It is a safety ceiling, not a claim that every device can load a model of that size; RAM/accelerator preflight and physical-device validation remain necessary.
- Added regression coverage that the import ceiling accommodates the catalog's largest model and retains the storage reserve.

## New Android AI research — 2026-12-17

- Documented ML Kit GenAI Decisions API Alpha as a future structured intent/capability router only. It is supported on Gemini Nano 4 devices, has no SLA, and cannot grant permissions or execute tasks. No Alpha dependency is added to production.
- Documented Google Play services LiteRT runtime for compact CPU/GPU models; it may save up to ~8 MB of runtime/accelerator payload, but it is not a replacement for LiteRT-LM's LLM runtime or standalone NPU path.
- Play for On-device AI packs are now the preferred model-weight delivery option for a future Play App Bundle release. The explicit verified download/import route remains necessary for GitHub APK/sideload installs.
- Kotlin/KSP research was corrected: KSP 2.3.15 is version-decoupled and the official quickstart explicitly shows Kotlin 2.5.0 + KSP 2.3.15, while the KSP overview compatibility table still lists 2.4.x as its maximum. This is a documentation inconsistency, not a confirmed blocker; test the full project and processors in an isolated canary before production upgrade. AGP 9.6.0 is newest stable but requires Gradle 9.9.3; AGP 9.4.0 + Gradle 9.6.0 is the safer first Kotlin 2.5 canary because it fits the published KGP matrix.


## LiteRT-LM lifecycle and model-vault hardening — 2026-12-17

- LiteRT-LM Engine initialization, Conversation creation/streaming and Engine.close now run on one dedicated single-thread executor for the lifetime of the loaded model, matching the upstream Kotlin API's thread-confined lifecycle guidance.
- A session operation gate serializes generation against unload/model replacement. Unload waits for an active conversation to finish; new work is rejected after close begins; the executor is shut down after engine close.
- Engine initialization cancellation now propagates immediately instead of being swallowed as a backend failure and falling through to another accelerator.
- Deleting a selected model first clears the selected path, then waits for the engine to unload before deleting the file from the private vault. This prevents the UI from starting another generation against a file being deleted.
- Added a regression test for the session gate: close waits for active generation, then rejects late work. The gate is shared source so Full and Lite unit-test compilation can both exercise it.
- Engine initialization uses the app cache directory for LiteRT-LM compiled/cache data; model weights remain in app-private files storage and outside the APK.


## Gemini Nano request quality and bounded context — 2026-12-17

- Updated the keyless Prompt API provider to use native USER/MODEL conversation turns and GA SystemInstruction rather than concatenating owner instructions into ordinary user prompt text.
- Provider protocol/tool-call transcripts are filtered from the local conversation history. History is bounded to 10 messages / 8,000 characters, individual turns to 1,800 characters, and output to 1,024 tokens to stay within the typical AICore context budget.
- Owner preferences are separated from user content and capped; the system instruction explicitly states that model output cannot authorize or execute tools. NOUS's own capability/approval runtime remains authoritative.
- Added unit tests for role mapping, tool transcript exclusion, history trimming, instruction bounds and request output limits.
- This is a Prompt API GA feature; experimental function calling, structured output, session caching and AgentRunner remain out of the production dependency path.


## Model-vault and accelerator safety follow-up — 2026-12-17

- Model path resolution and deletion now require a canonical direct child of NOUS's private `filesDir/models` directory. Stale preferences, traversal paths, symlink escapes and unrelated files outside the vault are rejected. Regression tests cover outside-path resolution and deletion.
- Model import is bounded by available-storage checks and a 6 GB maximum, writes to a temporary file, cleans up on failure/cancellation and promotes only a completed import into the private vault.
- Qualcomm NPU routing now requires all three conditions: a Qualcomm SoC, the packaged QNN/HTP runtime and a model artifact explicitly matched to that SoC. AUTO falls back to GPU then CPU otherwise. This prevents generic Qwen/Gemma models from being incorrectly advertised as NPU-ready.
- Added regression coverage for exact SoC model matching, packaged QNN/HTP library presence, and non-Qualcomm fallback. Actual NPU execution remains a device acceptance item.
- These safeguards are included in the Build380 candidate; exact-head Full/Lite CI and physical-device validation remain required.


## Process-death CI emulator reliability — 2026-12-17

The Android process-death test now installs the Lite debug variant instead of Full. The probe exercises the shared agent/process-lifecycle code and does not need LiteRT-LM; installing Full pulled in large x86_64 LiteRT native libraries and repeatedly stalled PackageManager on the API 30 AOSP test emulator before the probe could run. Lite keeps the same debug-only agent crash-probe service/activity but removes the unrelated local-inference native payload. The install preflight now has a bounded 45-second window and up to three attempts; APK install is bounded at 120 seconds. The test package ID is com.aetherai.app.lite while component class names remain in the com.aetherai.app namespace. This is an infrastructure correction, not a skipped or weakened process-death assertion.


## Question-routing and keyless onboarding repair — 2026-12-17

- Provider failure policy now distinguishes retry/failover eligibility from quota/availability classification. `UNSUPPORTED_CAPABILITY` advances to the next eligible provider when automatic fallback is enabled; this fixes the Gemini Nano-unavailable-on-device case that previously stopped before Pollinations could answer.
- Added regression tests for both one-shot and streaming routes: Gemini Nano returns unsupported capability, then the free Pollinations route succeeds before any partial answer is emitted.
- First-run onboarding now presents keyless mode as the default. Provider credentials are explicitly optional advanced configuration; no paid route is enabled without owner approval.
- Gemini Nano Prompt API requests use bounded typed USER/MODEL turns, a separate SystemInstruction, a maximum 10-turn/8,000-character history, and a 1,024-token output ceiling. Tool/protocol transcripts are excluded.
- Local LiteRT-LM prompt history now uses the same safety limits and excludes tool/protocol transcripts. The system instruction is passed separately through ConversationConfig rather than mixed into ordinary user content.
- The unsupported-device fallback is a code-level fix; it is not considered accepted until exact-head tests pass and a real device returns an answer.


## Exact-head compile repair and validation checkpoint — 2026-12-17

- Android CI on Build380 source checkpoint `400aa9c` identified two Kotlin compile errors before tests ran: the ML Kit opt-in annotation was imported from the Prompt package instead of `com.google.mlkit.genai.common`, and the local model delete action wrote to an out-of-scope UI error state.
- Corrected the annotation import in `c428c081`; model deletion failure now updates the model-status display in `d953f5d`. No test was weakened.
- Current source head: `d953f5dd690e30b2a4b241b427d2a0023d623874`. Exact-head Docs Hygiene `49987602074` and Continuity `49987602097` passed; Android Full/Lite `49987602120` and Lite process-death/no-replay `49987602045` are in progress.
- No Build380 APK is verified yet. The previous failed run skipped APK metadata, APK upload, SBOM and OSV; only diagnostics were uploaded. Do not distribute it as a test build.


## Build380 MainActivity compile repair — 2026-12-17T15:50:49Z

- Exact-head Android CI run `50092448802` on source `e087daafa47b8507c0b73e451b5b2e89a58f6436` exposed a missing closing brace at the end of `BehaviorSettingsSection`. This caused `NousApp` and subsequent composables to be parsed as local declarations, producing a cascade of unresolved-reference and callback-inference errors.
- Added the single missing closing brace before the top-level `NousApp` composable in `MainActivity.kt`. Source commit: `6ca598a93878cd0bd210d0e1b2df37a40e48c760`.
- No tests or compiler checks were weakened. Fresh exact-head Full/Lite compilation, unit tests, lint, R8, APK size budgets, SBOM/OSV and process-death validation are required; no Build380 APK is claimed from this repair commit yet.

## Owner device feedback — local model download navigation — 2026-12-17

- Owner confirmed Build380 Full answers ordinary questions and reports its agent actions/recovery activity, including rollbacks.
- Fixed the optional 347 MB Qwen3 model guide becoming non-dismissible after choosing Wi-Fi or explicitly approved mobile data. Back/outside dismissal and the explicit **Run in background** action now close the guide even while downloading; the download coroutine remains owned by the parent NOUS screen scope. **Cancel download** remains a separate explicit action and still cancels/discards the partial file.
- On success, the existing local-engine status is updated; on failure, the existing error status is surfaced. Physical-device verification of closing/reopening the guide during an active transfer remains required.

- Follow-up hardening for the owner-reported navigation issue: dismissing the model guide leaves the transfer running in the parent screen scope, progress/failure/cancellation is mirrored into the persistent local-engine status, and the explicit action is labelled **Close · keep downloading** (not an OS-level background guarantee).
- Starter-model downloads are serialized with a mutex. Reopening the guide and starting again while a transfer is active waits for the active transfer and reuses the verified model if it succeeds; it cannot delete or race the active partial file. Cancellation remains explicit and deletes the incomplete file.

- Final download-navigation hardening: the dialog action is explicitly **Close · keep downloading**; download byte progress and failure/cancellation outcomes are also mirrored to the persistent local-engine status after the guide is dismissed.
- A `LocalModelDownloadGate` serializes starter-model transfers. A second explicit start waits for the active transfer and then reuses the exact-size/SHA-256 verified file rather than deleting/racing the in-flight `.download` partial. A coroutine concurrency regression test covers the gate.
- The active starter-download Job, progress bytes and status are now hoisted to the parent NOUS screen state. Closing and reopening the guide preserves the live progress and Cancel download control; a second transfer remains serialized behind the first.


## Owner-reported download panel exit defect — 2026-12-17

- Owner confirmed the Full APK works for ordinary Q&A, but the optional local-model download panel still remained on screen with no usable exit in the physical-device test. The earlier “Close · keep downloading” implementation is therefore **not accepted as fixed**.
- Follow-up UI correction in MainActivity commit `c2e407f6a1ab7137e16eb1fd5d791261539f1a63`: add a prominent top-right **CLOSE** control, prioritize the model-guide dialog in the app-level Android BackHandler, retain a separate Cancel download control, and explain that closing the panel leaves the transfer running while NOUS remains open.
- This is a source change only. Exact-head Full/Lite CI, process-death recovery, docs/continuity checks and a new installable APK are required. Owner must retest the actual screen; no device acceptance is claimed until confirmed.


## 2026-12-17 — Adaptive Flow visual polish
- Retained the original vector Aether Sigil and replaced continuous idle orbit, breathing and ribbon-flow loops with a finite one-shot entrance animation (approximately 1.45 seconds).
- Honors Android's animator-duration setting; the sigil is immediately settled when system animations are disabled.
- Reduced the welcome identity mark from 132dp to 88dp and tightened spacing to return visual priority to the conversation and composer.
- No new dependencies, permissions, network calls, providers or persistent data formats.
- Full/Lite exact-head validation and physical ARM64 owner visual acceptance remain pending.


## GUI identity — owner-selected Aether Seed hybrid (2026-12-17)

Owner selected a hybrid of concepts 2 and 3, with concept 3's outer rings removed. The existing `NousAetherSigil` implementation is now a ringless, asymmetric seed silhouette with a connected three-turn luminous current. It deliberately avoids eyes/mouth, robot-head tropes, outer orbit rings and detached satellites. The existing API and call sites are retained.

- Implementation commit: `3188a6a59832a98e2670069811a0c4955d591e07`.
- One-shot 1.35s entrance; static at rest; Android animator-off path settles immediately.
- Existing cyan/ice-blue + violet language; no dependency, permission or image asset added.
- This source change is not yet compile-verified or present in a new APK. Exact-head Full/Lite, lint, R8, size, process-death and docs/continuity checks are required.


## Header refinement — 2026-12-17

ChatTopBar now presents the ringless Aether Seed without an enclosing circular frame or detached glints, removes the continuous idle logo-glow loop, and uses the original NOUS More glyph with a 48dp target. Existing menu actions are preserved. Exact-head validation and physical-device visual/accessibility acceptance are pending.


## 2026-12-17 — fresh validation restart after continuity-ledger correction

- The first current Build380 Android CI attempt reached source verification and was stopped by an invalid `docs/agent-state.json` evidence schema; no Gradle compile/test result was produced by that attempt.
- Corrected the ledger to use validator-approved statuses and exact candidate-head references. The continuity gate subsequently passed; docs hygiene also passed.
- A later PR-head update superseded/cancelled the in-flight Android and process-death jobs before APK assembly and emulator completion. No APK artifact was produced by that attempt.
- This changelog commit deliberately restarts exact-head Android validation after the GUI and continuity changes. Do not treat earlier Build380 APK artifacts as containing the Aether Seed header refinement.
- Release remains blocked on Full/Lite unit tests, lint, R8, APK size/metadata, process-death/no-replay, review resolution and physical-device acceptance.

## Owner-approved next product milestone — 2026-12-17

The owner approved the staged NOUS roadmap and parallel work. The next engineering feature is the Unified Capability Execution Bridge, on branch `feature/unified-capability-execution-bridge-20261217`.

The current source already contains the unified capability catalog, deterministic resolver, AgentToolRegistry, AgentTaskPlanValidator, AgentTaskExecutor, owner approval, provenance and durable idempotency. The bridge must reuse these authorities. Its first adapter is deliberately limited to exact current READY built-in/native/device registry tools; provider inference remains on the existing provider path, and MCP/A2A/AppFunctions/connected-service descriptors require their own reviewed host-authored adapters. Dispatch must re-resolve and compare exact IDs/registry metadata, check owner executability, validate arguments, use the task executor and require independent result verification.

Design: `docs/superpowers/specs/2026-12-17-unified-capability-execution-bridge-design.md`. Plan: `docs/superpowers/plans/2026-12-17-unified-capability-execution-bridge.md`. Owner approval includes Android/installed-app interoperability, permission intelligence, MCP, A2A, local intelligence, low-power background operation and final GUI/release polish as sequenced roadmap workstreams.


## Android intent interoperability increment — 2026-12-17

Forensic review found that DeviceCapabilities already wraps documented Android intents for dialer, Maps, Clock, SMS composer/direct SMS, settings and installed-app launching, while NousAgentToolRuntime registered only three tools (private notes, public web search and bounded source preview). The gap is registry integration, not a new Android intent framework.

The first interoperability slice registers three host-owned tools through AndroidIntentCapabilityAdapter:
- nous.android.maps.open — plain-text place/address query, trimmed, 1–160 characters, rejects control characters, never accepts an arbitrary URL.
- nous.android.dialer.open — strict phone-number validation, opens ACTION_DIAL only, never places a call, and does not put the number in result output.
- nous.android.clock.open — opens the alarm list only; does not create, modify or delete alarms.

All three are free, read-only, owner-session gated by AgentToolRegistry, and use existing DeviceCapabilities wrappers. Chat verification checks that Android accepted the exact expected action. That proves the intent handoff, not that a user completed navigation or a call.

Test-first specification was committed at 61ea4027f503fb2fd2304bce87d2b943ef71fd30. Production adapter and runtime wiring were committed at e0a119fdf58e6eb2981b1e4b0d16fa74c0740263. No local Gradle checkout is available in this session. PR #221 is stacked on PR #210, and the Android CI workflow only targets main, so the new adapter tests remain UNVERIFIED until PR #210 is integrated and this stack is retargeted to main.

Explicitly excluded from this increment: direct calls, SMS read/send, contacts, settings writes, arbitrary package launch, document mutation, permission grants and background automation. Each needs a separate scoped risk, permission, approval and verification design.


## Just-in-time Android permission readiness foundation — 2026-12-17

The typed NousCapabilityRegistry contains 17 capability descriptors; NousCapabilityAuthorizationPolicy and the encrypted grant store already enforce owner policy. A separate pure AndroidCapabilityReadinessResolver now distinguishes Android prerequisites from owner consent: READY, NEEDS_RUNTIME_PERMISSION, NEEDS_SPECIAL_SETTINGS_ACCESS, NEEDS_SYSTEM_BOUND_SERVICE, NEEDS_USER_SELECTION, MISSING_MANIFEST_DECLARATION and UNSUPPORTED_API. It reports exact missing permissions/settings action/rationale and per-action approval metadata but never prompts, opens Settings or grants access.

Test-first contract: 23bef2c8f9218743e6b6cffea8cfdc2de21855b4. Implementation and plan/docs follow in this branch. The resolver is policy-only and not yet wired to a UI or live Android snapshot provider. Next: implement the host snapshot provider, add task-time contextual GUI prompts, and complete manifest-to-feature/distribution review. Do not introduce a first-launch permission sweep.


## Android interop and live permission readiness compile repair — 2026-12-17

The first exact-head PR #221 build found three Kotlin unresolved-reference diagnostics: two uses of the Maps query maximum lacked the policy object qualifier, and the Android compile SDK did not expose `Settings.Secure.ENABLED_NOTIFICATION_LISTENERS` as a constant. Fixed in `6e1f692943ed4b2bcfd72cf0e68c61c8b4a235ea` by qualifying the policy constant and using the stable Android secure-setting key string `enabled_notification_listeners`. Added a regression assertion in `52dc137e23a6f77ae29a460638e945a66f197fb0`. Exact-head Full/Lite CI is pending; the previous failure is not treated as a pass.

The live permission snapshot provider is now called by `NousAgentToolRuntime.androidCapabilityReadinessSnapshot()`. It reads current prerequisites only and never requests permissions or creates owner grants. The task-time permission explanation UI and device instrumentation remain future work.


## Agent interoperability research — 2026-12-17

Research and implementation plan added:
- `docs/research/2026-12-17-agent-interoperability-research.md`
- `docs/superpowers/plans/2026-12-17-agent-interoperability-implementation-plan.md`

The next NOUS evolution is interoperable specialist execution rather than adding a disconnected collection of agents. A2A will handle remote agent delegation; MCP remains the tool/resource bridge; Android AppFunctions/intents/Sharesheet cover on-device app handoffs; Android NSD can discover explicitly selected LAN model/agent hosts; Termux/ACP remains advanced opt-in; ADK Kotlin 2.0.0 is a POC candidate only. Every remote/local agent remains subordinate to NOUS owner policy, approval, cost/egress limits, task persistence and independent verification. Free tiers are not assumed permanent or free without validation. See the research doc for security, S23 Ultra limitations, implementation gates and references.


## PR #221 integrated test candidate — 2026-12-17

The Build380 versionCode 380 Full/Lite debug test APKs were built from the PR #221 merge ref. This is a test candidate, not a mainline release. Android Full/Lite CI and process-death/no-replay passed on PR head `f24cf28858eb17c13c0a29b79c7d36681c0d3e82`; docs hygiene and continuity passed as well. Each flavor ran 970 unit tests with zero failures/errors/skips.

- Full debug: 51,932,470 bytes; SHA-256 `61eb7793ee5abf4297cd85ddf39c66305bc1d2005f8c206d6490d8921047d4e0`.
- Lite debug: 31,170,427 bytes; SHA-256 `efc36c3430aec51292cbce978331b78670e33c70149efc17c1ed187bcc39e737`.
- Artifact `17149445918`; diagnostics/provenance `17149555731`; workflow run `50121082407`.
- VersionName `1.10.326`, versionCode `380`. Debug builds are not production-signed; release variants were size-checked but not delivered in this archive.

Owner-device acceptance remains pending. The A2A/agent interoperability research is documented separately; this candidate does not yet contain a working A2A network client or local Ollama/LM Studio pairing.


## Fresh Build380 artifact — exact-head evidence

The uploaded artifact 17149445918 from run 50121082407 contains Full/Lite debug APKs built from PR #221 head f24cf28858eb17c13c0a29b79c7d36681c0d3e82. VersionName 1.10.326, versionCode 380. Full: 51,932,470 bytes, SHA-256 61eb7793ee5abf4297cd85ddf39c66305bc1d2005f8c206d6490d8921047d4e0. Lite: 31,170,427 bytes, SHA-256 efc36c3430aec51292cbce978331b78670e33c70149efc17c1ed187bcc39e737. Archive SHA-256 a8477d30e747ae69a52c7422ce0bd1743b4c5d5231a4a5ef0d2000ebba5e7998. Full/Lite unit tests, lint, R8, debug/release assembly, size gates, SBOM/OSV and process-death/no-replay passed. Release outputs were signed with an ephemeral CI key and are not uploaded; only debug APKs are owner-testable from this artifact. Device acceptance remains pending.

## A2A Agent Card validation increment — 2026-12-17

Commit 5f80c6ba83ba671ff332ee014230746f64be1b11 adds a pure Kotlin A2A 1.0 public Agent Card parser and adversarial unit tests. It validates bounded JSON, HTTPS/same-origin interface URLs, JSONRPC 1.0, bounded skill metadata and declared security scheme references. Signature presence is explicitly unverified; cost is not proven free; execution is not authorized. No network or credential flow is included. Exact-head Android CI 50127396977 and process-death 50127397081 are in progress; docs hygiene and continuity passed. Next slice must separately implement bounded HTTPS retrieval and DNS/SSRF protections before pairing or execution.


## A2A Agent Card HTTPS fetcher CI repair — 2026-12-17

Added metadata-only A2A 1.0 Agent Card validation and bounded HTTPS retrieval. The fetcher reuses OkHttp and the existing DNS policy; disables redirects, cookies, system proxy and automatic retries; limits time and response bytes; rejects private/mixed DNS answers; and does not send credentials or execute remote tasks.

The first exact-head CI attempt caught MockWebServer 5 API mismatches in the new tests. The tests now use the current MockWebServer 5 API (one-argument useHttps, close, and request headers). The non-null OkHttp response-body warning was also removed. Exact-head Full/Lite and process-death checks must pass before this increment is accepted.

## Build380 + Jarvis bridge + current-main reconciliation — 2026-12-21

- PR #221's unified execution bridge is merged into the Build380 branch through merge commit `6c9f0679afca93093d46551614cf66990bc5732d`.
- The bridge adds bounded Maps/Dialer/Clock Android intent adapters, exact selected-capability re-resolution, owner/argument checks, task-executor delegation, result-verification requirements, live Android permission-readiness snapshots and A2A Agent Card validation.
- Current mainline was merged into the Build380 branch through `873fa24d9298e90ce2e67c56f973a6338efea98e`, adding the diagnostics-only Android capability probe, A2A Agent Card parser, and emulator ADB-readiness recovery tests/scripts.
- Build380 remains the baseline; no Build395 code has been ported in this checkpoint. Full/Lite CI, process-death/no-replay, docs hygiene, continuity, independent review and physical-device acceptance remain release gates.
- NOCA is not integrated. Its safety ideas are implemented only as NOUS-native design constraints; no external computer-use runtime or dependency is added.
