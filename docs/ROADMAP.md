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

## 2026-12-23 — parent/child integration checkpoint

PR #210 remains the protected Build380 parent integration branch; its current-head Android, process-death, docs and continuity checks passed. The owner-tested Build380 APK signing certificate differs from current CI debug artifacts, so no replacement install is safe. PR #283 GUI and PR #280 Build395 changes remain in exact-head validation; PR #306 parser checks are green with 901 Full + 901 Lite tests and the 8,000-script performance guard; PR #301 cache work remains draft pending owner decision; PR #305 task-cache experiment is closed as inconclusive. See [active handoff](ACTIVE_HANDOFF.md).

---

## 2026-12-23 — shared response scale limited to assistant replies

Final GUI audit found the shared "Response text" preference was also scaling user-authored bubbles. It now applies only to assistant messages; user messages retain normal base scale, while per-message pinch zoom remains independent. Added policy tests. MainActivity wiring commit: `0903215926c631d92e7e65f3940753d290fef701`. Exact-head validation must be rerun after docs sync.

---

## 2026-12-23 — response pinch-scale composition test added

PR #283 now explicitly tests bounded per-message pinch zoom, rejects invalid zoom factors, and verifies composition with the persisted shared response-size preference. Test commit: `89f1ccafad3ab8b3e604a47e8c3a0ddd4c0eadf6`. Prior CI on the previous head is superseded; fresh exact-head Full/Lite and supporting gates are required.

---

## 2026-12-23 — GUI validation ledger repaired

PR #283 product source `fdb2fa11c1cd004b5000f3c8820f384e31b1bf9d` includes the reduced-motion-aware busy mark and persistent response-only text sizing. The first validation mirror attempt failed before Gradle because the process registry omitted required job identifiers and UTC timestamps; docs hygiene and release workflow identity passed. Ledger repair commit: `8e82bc0d46d22ac6063368a814127861503ee06b`. No Android compilation or unit-test result was produced by the failed run. Fresh exact-head validation is required after syncing PR #307. Keep the mirror validation-only and preserve the PR #210 integration gate.

---

## 2026-12-23 — Jarvis GUI busy mark and response sizing

PR #283 now uses the original NOUS identity mark in the actual active-request row, with a reduced-motion-aware pulse and static accessible fallback. The ChatTopBar adds persistent response-only Smaller/Larger/Reset controls using a separate preference from global UI scale. Existing per-message pinch zoom and double-tap reset remain in place and compose with the shared response scale. Policy tests cover reduced-motion behavior and response-scale bounds. No dependency was added. Exact-head Full/Lite, lint, R8/APK, responsive/accessibility, process-death and docs/continuity validation are pending. Preserve Build380 and keep #283 stacked on PR #210.

See [JARVIS_GUI_BUSY_MARK_RESPONSE_SCALE_2026-12-23.md](JARVIS_GUI_BUSY_MARK_RESPONSE_SCALE_2026-12-23.md).

---

## 2026-12-21 — Multi-source capability discovery research

Completed a deeper GitHub scan beyond awesome-free-ai. Added [EXTERNAL_CAPABILITY_SOURCES_RESEARCH_2026-12-21.md](EXTERNAL_CAPABILITY_SOURCES_RESEARCH_2026-12-21.md). Strong complementary feeds: pacocartones/free-llm-api-hub (provider-owned evidence, schema, verification dates and freshness methodology); surendranb/free-inference (cross-domain model/coding/voice/vision discovery); mcpHQ/awesome-mcp-servers plus the official MCP registry (tool discovery, not auto-trust); WebSearchFree/RustXNG/SearXNG (search and extraction); EdgeDroid/PolyEngineInfer/device PoCs (on-device runtime comparisons only).

Decision: adopt a NOUS-owned multi-source, inert discovery pipeline. Phase A is a pinned source manifest, strict structured-feed ingestion, schema/freshness/provenance validation, deduplication with conflicts retained, and tests. No provider activation, account/key setup, endpoint invocation, auto-MCP connection, background polling or changes to existing provider order. Search/extraction is the highest-value new Jarvis capability area; EdgeDroid is benchmark-only because its native runtime adds material APK size and could duplicate the existing LiteRT-LM model vault. SearXNG/RustXNG are AGPL-3.0 and require license review before any code reuse/distribution.

PR #281 remains open/draft and stacked on PR #210; exact-head CI and device/artifact/signing checks remain pending. Preserve Build380 and the independent PR #210 approval gate.

---

## 2026-12-21 — A2A task transport foundation

Implemented encrypted owner-paired Agent Card fingerprint/origin storage plus bounded A2A 1.0 JSON-RPC send/status/cancel transport with per-call data-egress approval, public HTTPS/DNS validation, bounded request/response, no redirects or replay, and explicit unknown-outcome behavior. Tests added. Still required: durable task journal/idempotency, streaming/progress, artifacts, chat/capability bridge integration, independent output verification and physical-device tests. Details: [A2A_TASK_TRANSPORT_MILESTONE_2026-12-21.md](A2A_TASK_TRANSPORT_MILESTONE_2026-12-21.md).

---

## 2026-12-21 — Restore Full/Lite first-run local-model setup

First-run fallback now checks Gemini Nano/AICore availability without starting inference. AICore client initialization/status exceptions are treated as `UNAVAILABLE` (cancellation is rethrown), matching the observed device error instead of leaving the setup prompt hidden. When Nano is unavailable and no local model exists, Full opens its existing verified Qwen3 installer; Lite explains that offline execution requires Full, hides unusable model controls, and opens the public Full APK build-artifact page. Lite local-device failures use the same explanation. Download remains optional, Wi-Fi-first, cancellable, and SHA-256 verified. CI failure on the initial attempt was a transient Gradle plugin-resolution failure (`org.cyclonedx.bom:3.6.1` could not be resolved), not a Kotlin compile/test result; rerun exact-head CI before acceptance. Physical device validation remains required.

---

## 2026-12-21 Jarvis bridge + review-remediation checkpoint

Code head before this documentation sync: `4384e8c9556fa3b4bdac2a5f5e3ad28b34a2eca9` (582 commits ahead, 0 behind main). The active OpenRouter chat dispatcher now routes read-only proposals and the owner-approved encrypted-note workflow through the unified capability bridge. The host narrows resolver input to the exact registry-owned capability ID; fresh descriptor equality, built-in/native/device restrictions, owner/guest checks, validated arguments, trusted intent, caller dispatch authorization, checkpoint recording, approval and independent verification remain enforced.

CodeRabbit review 7927299985 confirmed the bridge wiring and exact-ID catalog safety, then identified four findings now addressed on descendants of its reviewed head: original user intent is bound into note approval; NUL note content is rejected before approval and again at storage; code toolbar labels remain independent of response zoom and controls have a 40dp minimum height; diagnostics accurately label the responding provider separately from actual upstream serving provider. New validation tests cover caller authorization and note-content bounds/NUL characters. A fresh review on the new PR head is still required.

The transcript-wide pinch gesture remains removed. Only assistant response text zooms; user messages are not affected. Fresh exact-head Full/Lite, process-death, docs and continuity workflows are required after the branch update. Merge PR #210 only after those checks, fresh review, diff inspection and approval requirements pass. Build380 remains protected. PR #280 fixes remain separate.

See [JARVIS_CHAT_BRIDGE_INTEGRATION_2026-12-21.md](JARVIS_CHAT_BRIDGE_INTEGRATION_2026-12-21.md).

---

## 2026-12-21 Jarvis chat bridge wiring checkpoint

Code head before the documentation sync: `50096a846018111a40ee2f8977a7be59a3d7bec2` on PR #210's Build380 integration branch (575 commits ahead, 0 behind main; 105 files). The active OpenRouter chat path now delegates provider tool proposals to `NousAgentToolRuntime.executeChatToolCall`, which routes read-only tools and the owner-approved encrypted-note workflow through `executeCapability` and `UnifiedCapabilityExecutionBridge.executeSelected`. The bridge performs fresh catalog resolution narrowed to the exact host-owned registry ID, checks descriptor equality, built-in/native/device execution, owner/guest state, validated arguments and trusted intent, and preserves caller dispatch authorization and checkpoint recording. Read-only source/Android-intent verification and note approval/hash verification remain in place.

The transcript-wide pinch gesture was removed; assistant responses retain their own saved pinch scale and double-tap reset, while user messages remain unscaled. Provider diagnostics now clearly separate configured route from actual serving provider. A bridge test verifies denied caller authorization blocks handler execution.

Validation on code head `50096a846018111a40ee2f8977a7be59a3d7bec2`: Android Full/Lite CI run 50903656096 and process-death/no-replay run 50903656367 were in progress at last poll; docs hygiene 50903656102 and continuity 50903656093 passed. Fresh CodeRabbit review requested at PR #210 comment 7927226842. Merge remains gated on final exact-head CI, review disposition, diff inspection and approval requirements. Build380 remains protected; PR #280 recovery/privacy repairs must be selectively ported only after their independent race findings are resolved.

Implementation detail and acceptance checklist: [JARVIS_CHAT_BRIDGE_INTEGRATION_2026-12-21.md](JARVIS_CHAT_BRIDGE_INTEGRATION_2026-12-21.md).

---

## 2026-12-21 integration checkpoint — preserve Build380, add Jarvis execution, reconcile main

The Build380 branch is now a two-parent integration of the tested Build380 baseline, PR #221's unified capability execution bridge, and current mainline A2A/Android capability/emulator-readiness work. The integration is still a PR candidate, not a mainline release. Build380's original Aether Seed GUI, keyless setup, starter-model download and model lifecycle are preserved. NOCA is not used; only its safety controls are adapted to NOUS's existing Android-native task runtime. Build395 model-acceptance fixes remain a separate porting task from PR #280. Exact-head Full/Lite CI, process-death, docs hygiene and continuity must pass before merge; owner device acceptance and independent approval remain separate gates.

## Visual identity reset and continuity ingestion — 2026-12-17

The owner reports the GUI remains stale, bland and non-fluid. PR #210 now includes an original animated Aether Sigil and original Canvas navigation glyphs. See GUI_RESEARCH_AND_DIRECTION.md for implementation and screenshot/device acceptance. PROJECT_CHAT_INGESTION_PROTOCOL.md and PROJECT_CHAT_INGESTION_REGISTER.md establish auditable history review; project chat threads are not guaranteed enumerable, so full owner-exported transcripts must be added to the project Library.

## Binding NOUS interoperability decision — 2026-12-17

[Decision 0001 — NOUS Interoperable Agent Orchestrator](decisions/0001-interoperable-agent-orchestrator.md) is ACCEPTED and binding across all branches. NOUS remains the single front-facing assistant and trusted orchestration/execution authority. Local/free-first; no consumer-app UI automation; no embedded secrets; no silent billing or paid fallback; explicit cloud-egress consent; external agents are untrusted proposers; all actions pass AgentToolRegistry/AgentTaskExecutor. Provider order and integration gates are defined in the decision record.

The comparative scan of Knotwork, Mobile Agent, PokeClaw, EdgeCat, PalmClaw, Kiora, Jandal AI, Droy, MagicPhone, Mobilerun and MCP-Phone-Use is documented in [FREE_AI_BACKENDS_AND_CHATBOT_INTEROP_RESEARCH_2026-12-17.md](FREE_AI_BACKENDS_AND_CHATBOT_INTEROP_RESEARCH_2026-12-17.md). Use as architecture/test-pattern research only; no competing agent runtime or new external dependency is approved.

## AI backend interoperability research checkpoint — 2026-12-17

Research report: [Free AI Backends and Chatbot Interoperability](FREE_AI_BACKENDS_AND_CHATBOT_INTEROP_RESEARCH_2026-12-17.md).

**Recommended architecture:** NOUS remains the only user-facing assistant and owns routing, task context, authorization, execution and verification. Model providers are replaceable collaborators. Do not automate consumer Gemini/ChatGPT app UIs or rely on private app endpoints.

**Provider direction:**
1. ML Kit GenAI / Gemini Nano via AICore where the handset runtime reports support (keyless/local; not guaranteed on Galaxy S23 / SM-S911U1).
2. Existing LiteRT-LM open-weight route for offline/private inference (optional user-approved model download; no auto-download; tool calling remains manual and registry-mediated).
3. Firebase AI Logic + Gemini Developer API on Spark as the preferred official cloud Gemini experiment (managed authorization and App Check, no API key embedded in APK; strict no-billing and data-egress gates).
4. Optional OpenRouter free variants / Cloudflare Workers AI only with explicit owner account setup, free-model allowlists, hard quota ceilings and no shared credentials in APK.
5. Optional owner-paired Ollama/LM Studio/llama.cpp host over a separately authorized private-LAN policy.
6. ChatGPT consumer subscription is not a free API; OpenAI API billing is separate. No hidden UI automation.

**Implementation sequence:** runtime-probe AICore; complete current Build380 provider/capability foundation; make an isolated Firebase AI Logic proof of concept behind AiProvider; measure LiteRT-LM on the actual handset; later evaluate paired LAN hosts and ADK Kotlin. Keep AppFunctions directionality clear: Gemini/system assistants may call authorized NOUS functions through Connected Apps; ordinary NOUS apps cannot assume privileged cross-app invocation.

No provider, Firebase project, API key, cloud billing, new permission or backend was enabled by the research. All model tool calls remain proposals routed through AgentToolRegistry and the owner approval gates. Documentation-only commits on PR #210 require fresh exact-head validation.

---

# Approved product roadmap — 2026-12-17

**Owner decision:** The owner approved the complete staged roadmap and authorized parallel development. NOUS must progress across independent lanes rather than stopping when one defect, branch or CI run is pending.



## Agent interoperability research checkpoint — 2026-12-17

The owner asked for deep research into connecting existing agents online and on-device while using free resources. The research is recorded in `docs/research/2026-12-17-agent-interoperability-research.md` and the implementation sequence in `docs/superpowers/plans/2026-12-17-agent-interoperability-implementation-plan.md`.

Key decisions:
- A2A is the remote-agent delegation protocol; MCP remains the tool/resource protocol. Neither guarantees a free hosted agent directory.
- Android AppFunctions, intents/deep links and Sharesheet are the native installed-app interoperability layer; privileged AppFunctions invocation is not assumed.
- Add owner-managed A2A endpoints and local/LAN agent hosts. Use Android NSD's system picker on API 37+; avoid continuous scans and broad local-network access.
- Termux RUN_COMMAND plus ACP is an optional advanced path for local command-line agents; it requires explicit Android and Termux configuration and strict script allowlisting.
- Evaluate Google ADK Kotlin 2.0.0 as a model/agent adapter, not as a replacement for NOUS's existing owner policy and task executor.
- Gemini Nano 4 is not listed for Galaxy S23 Ultra; runtime probe and fallback remain mandatory. Local LiteRT-LM and owner-controlled LAN model hosts are the dependable keyless options.
- Free Only means local/no-fee or an explicitly verified free route; unknown billing, quota, credentials or egress is blocked.

Continue all lanes in parallel: Build380 APK/device acceptance, PR #221 Android bridge, PR #223 permission safety, A2A discovery design, LAN model/agent connector, Termux/ACP evaluation and GUI/product hardening. Do not let one failing CI lane stop unrelated work.

## Product objective

NOUS is an install-and-use Android assistant and task-execution orchestrator. It should understand the owner's goal, identify the best legitimate capability, request only necessary permission/approval, perform the work and verify the result. Prefer on-device and free capabilities; no mandatory API keys, hidden paid routes, or automatic paid use. Keep setup visual and permission-based, minimize idle power and app footprint, and retain one simple conversation-first experience.

## Approved feature sequence

### 1. Unified Capability Execution Bridge — active next feature
Connect the existing unified catalog to the existing trusted execution lifecycle. Re-resolve capabilities at dispatch; require exact IDs and current registry metadata; use host-authored adapters; enforce owner/session, permissions, cost, provenance, approval and idempotency; independently verify results. Initial slice supports only exact registered built-in native device tools. Other protocols remain explicitly unimplemented until dedicated adapters are reviewed.

### 2. Android and installed-app interoperability — active increment

The first host-owned adapters are Maps search (bounded plain text only), dialer (ACTION_DIAL only; no call placed), and Clock (alarm list only; no alarm mutation). They reuse DeviceCapabilities through AndroidIntentCapabilityAdapter, are free/read-only/owner-gated, and add no permissions or dependencies. SMS, contacts, settings writes and arbitrary app launches remain separately scoped future features.

Use supported Android intents, Sharesheet, alarms/reminders, maps/navigation, deep links and official app APIs. Audit every manifest permission against a real feature and request permissions just in time. Do not assume privileged AppFunctions invocation is available to third-party apps.

### 3. Permission and connection intelligence — policy foundation active

A pure AndroidCapabilityReadinessResolver now distinguishes Android runtime permissions, special Settings access, system-bound services, user-selected URI grants, missing manifest declarations and unsupported API levels. It does not request permissions or grant owner authorization. Next add the live host snapshot provider and contextual task-time UI; never use a first-launch permission sweep.

Detect missing access at task time; explain the reason; request minimum scope; support allow/deny per capability and temporary grants; detect revocation; never make first launch a permission dump.

### 4. MCP interoperability
Finish compound Context7 documentation and Penpot read-only inspection workflows. Add a reviewed service adapter only when endpoint, protocol version, tool fingerprint, auth scopes, data egress, cost and host execution behavior are pinned. Remote definitions are untrusted metadata, not executable code.

### 5. A2A agent collaboration
Implement approved agent discovery, Agent Cards, bounded task delegation, asynchronous task state, artifacts, cancellation, owner approval and result verification. Keep endpoint identity, HTTPS, DNS/private-network and payload/time bounds.

### 6. Local intelligence and model routing
Prefer Android-managed on-device inference when runtime-supported; retain optional owner-confirmed LiteRT-LM models; evaluate FunctionGemma as a tool selector rather than an executor; choose routes using device resources, task complexity, privacy, availability and cost. Preserve free-only defaults and fallback. No required API keys or silent model downloads.

### 7. Proactive background intelligence
Use event-driven signals and WorkManager/lifecycle mechanisms for approved work. Keep idle activity minimal, avoid continuous polling and resident model loops, and preserve process-death recovery and no-replay semantics.

### 8. Product completion and release hardening
Maintain minimal adaptive chat UI, progressive disclosure, clear task progress/approval and diagnostics; improve motion and polish; test accessibility, memory, battery, thermal and network use; keep Full/Lite sizes measured; verify signing, 16 KB compatibility, release provenance and owner-device acceptance.

## Agent connection and free-resource implementation detail

The owner-approved interoperability research is recorded in `docs/AGENT_INTEROPERABILITY_RESEARCH_2026-12-17.md`. Implement in this order:

1. A2A 1.0 public Agent Card validation and direct URL/QR pairing; no remote execution until a host-authored adapter, owner connection grant and cost/auth policy are ready.
2. Local Ollama/LM Studio through the existing OpenAI-compatible provider with explicit one-time pairing, authenticated LAN transport and task-scoped Android local-network permission.
3. Expand MCP with reviewed server profiles and scoped OAuth; keep tool fingerprints and owner approvals.
4. Optional AGNTCY directory lookup only after direct connection trust UX is proven.
5. Evaluate ML Kit Agent API only on supported hardware and Android Computer Control only if NOUS obtains the required OEM/system privileges.

Use protocols as transport and discovery, not as permission or trust systems. Remote metadata is untrusted; unknown cost fails closed in Free Only. Never scrape another app's logged-in AI session or silently consume its subscription. Local agent discovery is user-triggered, not continuous.

## Cross-cutting engineering rules

- Extend existing `UnifiedCapabilityCatalog`, `CapabilityGapAnalyzer`, `AgentToolRegistry`, `AgentTaskPlanValidator`, `AgentTaskExecutor`, `NousAgentToolRuntime`, provider adapters, MCP client, AppFunctions policy and encrypted stores.
- Never create a second planner/executor/permission authority without a measured gap and explicit design review.
- Model/agent output is untrusted; it cannot register handlers, grant permissions, approve paid use or self-certify task completion.
- Read-only first; writes, messages, purchases, deletion and device-state changes require exact-scope approval and durable idempotency.
- Unknown cost, endpoint, trust, data egress or outcome fails closed.
- Keep optional model weights and service connections opt-in.
- All code, directives, dependency, security, build-number and workflow changes must be documented.
- Keep the Build380 release lane, execution bridge, Android integration, FunctionGemma evaluation, MCP/A2A research, GUI and local AI work moving in parallel.

## Current next workstream

See `docs/superpowers/specs/2026-12-17-unified-capability-execution-bridge-design.md` and `docs/superpowers/plans/2026-12-17-unified-capability-execution-bridge.md`. New branch: `feature/unified-capability-execution-bridge-20261217`.

---
# Live integration update — 2026-12-17 handset compatibility and APK tiers

See [HANDSET_COMPATIBILITY_AND_APK_TIERS_2026-12-17.md](HANDSET_COMPATIBILITY_AND_APK_TIERS_2026-12-17.md) for the full device matrix, market context and packaging decision.

- **Packaging:** Lite is the default universal baseline; Full is an optional enhanced edition. No large model is bundled in either APK. Full may provide separately downloaded, owner-approved local models; both flavors must retain a useful model-independent path.
- **Galaxy S23:** Google's published ML Kit direct Gemini Nano custom-generation/agent matrix does not list the S23. Galaxy AI marketing features and the Snapdragon 8 Gen 2 Hexagon NPU are not proof of AICore/Gemini Nano API access. Treat S23 as strong Android hardware that may support smaller local models through another runtime, but verify by runtime probe and benchmark.
- **Market sizing:** there is no trustworthy universal public count of active handsets that support third-party local foundation models. Google's list names dozens of models across Nano 2/3/4 generations but includes tablets/Chromebooks and conditional rollouts. Avoid extrapolating model count to installed-base share.
- **Validation:** add S23, one official Nano 4 phone, Pixel 9/Nano 3, a recent upper-midrange phone and a 4–6 GB budget phone to the physical-device matrix. Measure latency, RAM, storage, battery, thermals, offline behavior and crash recovery.
- **Current integration queue:** #204 Full/Lite CI is still running (job 154660559528) on exact head 0e1f7061452a9126ec6a9d4eb2a335448048f88a; #210/#211/#221/#222/#223 historical exact-head checks passed but branches conflict with current main and must be reconciled and revalidated. Do not merge on historical evidence alone.

---

# NOUS Roadmap v2 — Build System That Cannot Drift

## Live Build380 checkpoint — 2026-12-17 15:33 UTC

Main `6c360b88e494770e09a364e6989e048a12eaa951` remains Build378 / 1.10.324 / versionCode 378. PR #210 application source checkpoint `0f3c5a1c2f144cfbca93bcac4fe5c03b483177c8`; exact PR validation head `23e64d5f4c6c70d090de1698338ee76091be160d`. Build380 / 1.10.326 / versionCode 380 remains unverified.

The latest source now has keyless saved-provider normalization, one-time Full-only Qwen3 setup prompt, Lite local-device UI/provider/fallback suppression, and strict Full/Lite runtime gating. Lite Debug budget is 32 MiB, Lite Release 16 MiB, Full Debug 55 MiB and Full Release 32 MiB.

Android run `50089388662` failed before Gradle compilation because the hardened bootstrap's `services.gradle.org` URL returned HTTP 403 three times. Source verification and Python contract suites passed (18 bootstrap tests, 9 Build378 acceptance tests, 3 additional contracts, 4 asset tests). This is an infrastructure download failure, not an application compile/test failure. Docs hygiene `50089388686` and continuity `50089388624` passed. Process-death run `50089388783` was still in progress.

Next fix: use official direct CDN `downloads.gradle.org` for Gradle 9.3.1, keep the same pinned SHA-256 and strict official-host allowlist, update bootstrap tests, then rerun exact-head Full/Lite and process-death. No Build380 APK is verified.

Dropbox mirrors: Master revision 191, Continuation revision 128. All 23 PR #210 inline review threads are resolved; independent human approval and physical ARM64 acceptance remain outstanding.

## Live Build380 repair checkpoint — 2026-12-17 15:02 UTC

Main `6c360b88e494770e09a364e6989e048a12eaa951` remains Build378 / 1.10.324 / versionCode 378. PR #210 is the active Build380 / 1.10.326 candidate. Its prior exact-head Android run `49988088708` failed 3/930 Full tests; diagnostics artifact `17086430675` confirmed (a) Robolectric null `nativeLibraryDir`, (b) streaming router excluded unsupported-capability fallback, and (c) Pollinations test fixtures omitted a credential required by ProviderCatalog. All three have been repaired on the same branch: null-safe native-library path, streaming uses `isFallbackEligible`, and tests supply a fake Pollinations key. These are awaiting exact-head CI and are not yet verified.

The ledger/continuity documentation was also repaired after a validator run exposed invalid candidate status, missing process-registry job IDs/start timestamps and malformed historical SHA. Exact-head continuity must pass before merge. Build378 remains the last verified integrated APK; no Build380 APK is ready.


## Live checkpoint — 2026-12-17 14:47 UTC

Main `6c360b88e494770e09a364e6989e048a12eaa951` remains Build378 / 1.10.324 / versionCode 378. Build380 candidate PR #210 is open on exact head `599af8255e7c2fde94967dd63085d1dfbeb27321` (base main; 376 ahead / 0 behind; unmerged). Exact-head process-death `49988088671`, docs hygiene `49988088744`, and continuity `49988088784` passed. Android CI `49988088708` failed: 930 Full tests completed, 3 failed — one LocalDeviceProvider runtime-availability NPE and two unsupported-on-device fallback ProviderExceptions. Job `154085005764`; diagnostics artifact `17086430675`. No Build380 APK is verified. Next: inspect XML stack traces, repair without weakening tests, then rerun all exact-head gates.

The product direction remains keyless-first install-and-use: Android-managed inference where runtime-supported, optional user-approved local model, deterministic Android capabilities, unified interoperability, transparent remote egress and fail-closed Free Only. Kotlin 2.5.0 remains an isolated canary after Build380 stabilizes.

## 2026-12-17 implementation checkpoint — Build380 candidate

**Active integration work:** PR #210, `feature/unified-capability-catalog-20261216`. The latest source changes include keyless Gemini Nano Prompt API support, a router fix that advances on `UNSUPPORTED_CAPABILITY`, native system instructions and bounded role-tagged history, optional verified Qwen3 0.6B local model download/import, serialized LiteRT-LM engine lifecycle, safe model deletion, and keyless-first onboarding. The broad application data-package R8 keep rule has been removed; release mapping/usage and reflection/JNI validation remain open.

**Validation is not complete.** Exact-head Full/Lite tests, lint/R8, APK assembly, SBOM/OSV and Lite-variant process-death/no-replay must all pass on the final source head. Build380 APKs have not yet been retrieved or verified. Physical ARM64 installation, ordinary-question acceptance, Qwen quality/thermal behavior and 16 KB native alignment remain owner acceptance gates.

**Keyless architecture:** prefer Android-managed Gemini Nano/AICore when runtime-supported; otherwise use the optional local Qwen starter or a configured free route. Gemini Nano is not listed for Galaxy S23 Ultra, so fallback behavior is essential. Firebase AI Logic using `gemini-3.5-flash-lite` is the recommended no-user-key cloud fallback, but it requires one-time owner-side Firebase project registration and App Check; no Firebase project config exists in this repository. Do not enable Blaze billing or paid routes without explicit owner approval.

**Next assigned work:**
1. Finish exact-head Build380 Full/Lite and process-death gates; fix failures without weakening tests.
2. Retrieve Full/Lite APKs and verify application IDs, versionName/versionCode, file size, SHA-256, signing identity, SBOM/OSV and 16 KB native/ZIP alignment; archive exact artifacts.
3. Test the keyless fallback on an ARM64 device, especially the Galaxy S23 Ultra path: unsupported Gemini Nano must fail over to a free provider, and local Qwen must load/run only after owner confirmation.
4. Prepare Firebase AI Logic integration behind a configuration gate; request the owner's one-time Spark project/App Check setup before enabling it.
5. Run an isolated toolchain canary: Kotlin/Compose 2.5.0, KSP 2.3.15, AGP 9.4.1 and Gradle 9.8.1 first; test AGP 9.6.0/Gradle 9.9.3 separately. Do not mix this with the Build380 release gate.
6. Refresh outdated AndroidX dependencies (Compose BOM 2026.12.00, coroutines 1.11.0, Core 1.20.0, Browser 1.10.0) only in the canary and measure Full/Lite release sizes before/after.
7. Continue branch/PR audit; close or delete only work proven superseded or merged, preserving unique unmerged changes.


**Status:** canonical roadmap; it supersedes the archived `NOUS_UNIVERSAL_ASSISTANT_ROADMAP.md` checkpoint stack and coordinates with `README.md`
**Last synchronized against main:** `6c360b88e494770e09a364e6989e048a12eaa951` (2026-12-17)
**Owner:** repository owner
**Rule of this document:** a rule that has no enforcement mechanism is deleted, not written down.

## Current Build380 code checkpoint — 2026-12-17 06:45 UTC

PR #210 source head: `243402cbcf1f0b67d9cc2d0163d89aefc34928a6`; current main is `6c360b88e494770e09a364e6989e048a12eaa951`. The feature branch is reconciled with main (0 behind), 360 commits ahead and 65 changed files. Candidate Build380 / 1.10.326 remains unmerged; Build378 / 1.10.324 is the latest integrated app.

Exact-head CI: Android Full/Lite `49986292334` in progress; process-death/no-replay `49986292304` pending; Docs hygiene `49986292300` pending; Continuity `49986292303` passed. No Build380 APK artifact is verified.

Current implementation includes keyless first-run onboarding; native USER/MODEL Gemini Nano conversation turns with separate system instruction and bounded context; optional verified Qwen3 INT4 starter; explicit unmetered-by-default downloads and bounded import; canonical private model-vault path containment; serialized LiteRT-LM Engine/Conversation lifecycle and cancellation; Qualcomm NPU routing gated by packaged QNN/HTP runtime plus exact SoC model matching; unified read-only capability catalog; R8 keep-rule narrowing and minified Full/Lite release-size measurement.

Kotlin 2.5.0 + KSP 2.3.15 is an officially documented combination; after Build380 stabilizes, test Kotlin/Compose plugin 2.5.0 as an isolated canary on current AGP 9.1.1 / Gradle 9.3.1. Compose BOM remains a separate upgrade. Firebase AI Logic still requires owner App Check setup. Verify 16 KB native alignment before release.


## Live Build380 continuation checkpoint — 2026-12-17

**Active capability PR:** #210, feature/unified-capability-catalog-20261216 → main. Current source checkpoint before this documentation refresh: 6996cdfe74fdcca5911733760cf5a6789a285a5e. Base/main: d0370f8b77f3202cee0d4a4c0e71b3b1c6e892ed. PR is open, GitHub reports mergeable, and no merge is claimed.

**Build candidate:** Build380 / 1.10.326 / versionCode 380. Build378 remains the last verified integrated Full/Lite APK release. Build380 APKs are not yet verified.

**Exact-head workflows on source checkpoint 6996cdfe:**
- Continuity run 49981979323: passed.
- Android Full/Lite tests, lint, R8/assembly and SBOM/OSV run 49981979388, job 154064991840: in progress.
- Process-death/no-replay run 49981979183, job 154064991707: in progress.
- Docs hygiene run 49981979167, job 154064964817: pending/completed state must be refreshed after documentation writes.
- Earlier RoleManager API 29 lint failure was from an older ancestor SHA and is not evidence about the current 6996cdfe source. The current exact-head Android run must decide lint status.

**Latest code changes:** Build380 includes the unified read-only capability catalog, Gemini Nano/AICore keyless provider, optional Qwen3 0.6B INT4 model download, safe feature trims, and a Wi-Fi/unmetered-by-default download guard with explicit mobile-data consent. The model download remains optional and Full-flavor inference requires physical-device validation.

**Research decisions:**
- Kotlin 2.5.0 is stable. KSP quickstart explicitly pairs KGP 2.5.0 with KSP 2.3.15, while the overview table still lists 2.4.x. This is a documentation inconsistency, not a confirmed blocker; test the exact AppFunctions/Compose combination in a disposable canary after Build380.
- LiteRT-LM upstream v0.20.2 is newer, but the latest Android Maven artifact currently verified is 0.20.1. Keep the pinned dependency.
- AGP 9.1.1 already enables optimized resource shrinking and default R8 class repackaging. The broad data-package ProGuard keep rule is a priority audit candidate; narrow only after reflection, persistence and backup/restore contracts are mapped.
- Play AI packs are a future Play App Bundle distribution path, not a direct GitHub APK solution. Keep model weights outside the base APK.
- Firebase AI Logic remains blocked on owner-controlled Firebase project configuration, production App Check, quotas, privacy consent and Free Only enforcement.

**Next:** finish current exact-head Full/Lite checks and process-death; inspect APK Analyzer/R8/dependency/SBOM evidence; then continue a test-backed keep-rule audit and MainActivity modularization. Do not merge or publish on stale checks.

## Live integration order — 2026-12-16 (verified current checkpoint)

**Verified release baseline:** Build378 / 1.10.324 / versionCode 378 / app source b3f969c62f8faea92257b52856cb43a7dbda673f. Full/Lite APK hashes and sizes are recorded in agent-state.json. No Build379 mainline artifact or physical ARM64 acceptance is verified.

**Current main before this roadmap commit:** ace2447c657174fc4161f5a4b795c34554a43a63. Main docs hygiene 49685054763 and recovery snapshot 49685054826 passed on parent d0e58d96ee2be1083b27fd0335f76904f5f92b32. The continuity gate must be verified on the resulting documentation commit; never infer success from a previous SHA.

**Immediate priority — PR #207, ordinary-chat recovery.** Exact head `8930e2eeb996e18abf9214b600d1ce54d58791d3`; 8 commits ahead / 0 behind main. Fixes stale assistant protocol markers and corrects empty-route diagnostics without allowing paid routes. Docs hygiene 49842220887 and continuity 49842220979 passed. Android Full/Lite tests, lint and APK assembly 49842220886 are in progress. No new APK, merge, or physical-device acceptance is claimed until exact-head validation completes.

1. **PR #204 — combined security/restore candidate.** Exact head 440d28c0885295b76febd6d562bcd5cfdceb038f; 54 ahead / 24 behind main. Docs hygiene 49699092307 and continuity 49699092247 passed; Android Full/Lite 49699092316 is running; process-death/no-replay 49699092336 passed. A test expectation defect was fixed: the restore policy uses Kotlin require() and therefore throws IllegalArgumentException, not IllegalStateException. PR #195 and #200 are superseded and must not be merged separately. Reconcile current-main commits and rerun all exact-head gates before merge.
2. **PR #205 — Gradle bootstrap and recovery infrastructure.** Exact head 8ff45d450813f8ed5fdfab4d5f593e10eb2a9275; 55 ahead / 20 behind main. Exact-head Linux bootstrap 49698971323, Windows bootstrap 49698971199, docs hygiene 49698971238 and continuity 49698971270 passed. POSIX installer lock now records the real PID; Windows response-body reads enforce a single deadline through per-read timeouts; verified-cache backup cleanup is outside the rollback block. Android run 49698971281 is on attempt 2 after attempt 1 could not resolve the external CycloneDX Gradle plugin marker; process-death run 49698971277 is queued. Earlier process-death attempt on older head failed due emulator Android system-service startup/foreground probe instability, not a proven NOUS assertion. Three current review threads were resolved after fixes; fresh independent review and exact-head Android/process-death evidence remain required. PR #201 is superseded.
3. **PR #199 — parser/research integrity.** Head 6a01e1395d7212dcb689efd45cfadd7b53f606e3; 121 ahead / 102 behind. No exact-head CI evidence. Preserve HTML/CDATA, malformed-input safe-prefix and bounded archive extraction changes, but port/reconcile the smallest scope against current main; do not merge the historical branch wholesale.
4. **PR #203 — GUI progressive disclosure and provider provenance.** Head 373a990a3425af20c983a007b5bbfe6810eeb308; 72 ahead / 102 behind; GitHub reports mergeable=false / dirty; all 9 review threads are resolved, but the latest provider-label sink fix has no exact-head CI. Port only minimal chat-first UI and truthful upstream-provider attribution changes onto current MainActivity. Preserve uncluttered navigation; require accessibility and physical ARM64 visual acceptance.
5. **Superseded workstreams.** PR #195/#200 remain Draft/superseded by #204; PR #201 remains Draft/superseded by #205. Keep them closed out only after their replacement candidate has passed, merged and been validated on main.

**Merge gate:** exact-head Full/Lite tests, lint, R8/APK evidence, process-death/no-replay, docs hygiene, continuity, fresh independent review and current-main reconciliation are mandatory. Resolved inline comments are not approvals. Branch-protection read returned GitHub API 403; confirm approval requirements through authorized repository settings. Do not claim branch protection was verified or changed.

**Parallel-work rule:** keep #204/#205 CI moving while independently reviewing #199/#203, research compatibility warnings, and maintain the handoff/ledger. Never wait idle for one workflow and never create a branch that is left unvalidated.

## 1. Why the previous process failed

Five root causes. Each one is a design error in the process, not a lapse in effort.

| # | Root cause | Evidence | What it produced |
|---|---|---|---|
| R1 | Rules were obligations in prose, not gates in machines | Branch protection has no required checks; PRs #139/#141/#142 each merged 6–8 s after opening | "Verified" claims that nothing verified |
| R2 | `main` was declared documentation-only, so code lived on branches | Old roadmap: "Main owns documentation and coordination only"; 264 branches besides main, 22 with zero commits ahead | 253–265 branch inventories, rebase/port cycle, no releasable trunk |
| R3 | Status was hand-written per build | 99 of last 300 commits are `docs:`; README wrong in 4 measurable ways within hours | Documentation churn that consumed the time it was meant to protect |
| R4 | No immutable artifacts | No tags, no releases; artifacts expire in 30–90 days; `versionCode` fixed at 335 while labels reached Build377 | Build numbers that resolve to nothing; evidence that evaporates |
| R5 | One file held the whole app | `MainActivity.kt` 11,441 lines; every open security PR edits it | Guaranteed conflicts, untestable logic, three competing vault fixes |

The old roadmap also carried good ideas — Free Only, owner authorization, evidence over assertion, device acceptance separate from CI. Those survive below. What does not survive is the checkpoint-preparation habit, the branch-per-build model, and documentation as the source of truth.

---

## 2. Operating model

Four decisions replace the old process. Everything in Section 3 follows from them.

**M1 — Trunk-based, always releasable.** `main` is the only long-lived branch and it must always build, test and ship. Work happens on short-lived branches (target: under 3 days, one PR, one concern). No branch is named after a build number. No branch is a documentation channel. If a change cannot merge within a few days, it is split, not parked.

**M2 — Releases are the source of truth.** Every shipped state is a signed tag `vX.Y.Z` with `versionCode` bumped, plus a release carrying the APK, its SHA-256, the SBOM and the source archive. Anything not in a release is not claimed. Prose never describes a build that has no tag.

**M3 — Status is generated, not written.** CI publishes: latest green commit on `main`, current `versionCode`, open PR queue, check status, branch count. Nobody hand-writes current state. Hand-written status files are deleted.

**M4 — Decisions are recorded once, in one place.** Durable trade-offs go to `docs/decisions/NNNN-slug.md`. Change notes go in release bodies. The repo keeps a small number of documents and keeps them true.

Corollary: **the documentation rule ("every change updates six documents") is repealed.** It is replaced by: every merge updates code and tests; every release updates the release body and, if a trade-off was decided, one decision record.

---

## 3. Rules and what enforces them

### 3.1 Repository and CI

| Rule | Enforced by | Current state |
|---|---|---|
| `main` requires the `build` and `process-death` checks, up to date, no bypass for routine merges | Branch protection / ruleset | Missing — add |
| Reviews are dismissed on new pushes; conversations must resolve | Branch protection | Missing — add |
| CI runs the repo's own entry point (`./gradlew`), not ambient `gradle` | `build.yml` uses `./gradlew`; commit `gradle-wrapper.jar` or document the bootstrap | Missing — fix |
| No workflow may push to `main` | Remove `publish` job's `git push` in `penpot-readonly-plugin.yml`; review any workflow with `contents: write` | Violated |
| Default workflow token is read-only and cannot approve PRs | Org/repo Actions settings | Violated (`write`, approve allowed) |
| Actions must be SHA-pinned and restricted to an allowlist | `sha_pinning_required: true`, `allowed_actions` reduced | Unenforced |
| Every push to `main` produces a green build or is reverted | Branch protection + a revert-by-default habit | Not enforced |
| No check may assert on literal source text | Ban patterns like `ci/verify_committed_source.py`'s composable-name and AGP-version greps; assertions test behaviour | Violated |

### 3.2 Security

| Rule | Enforced by | Current state |
|---|---|---|
| Fail closed on unreadable credential, journal or backup state | A test per store: init failure, decrypt failure, truncation, wrong AAD — each must throw, never return empty | Violated (`loadProviderKeys`) |
| Every security invariant names its test | `docs/decisions/` invariant list links test path; PR template requires it | Missing |
| Signing material and third-party tokens are environment-scoped, never repo-scoped | Actions environments with required reviewers; delete unused secrets | Violated (7 repo secrets, 3 orphaned Dropbox) |
| A secret with no consumer is deleted within one week | Monthly secret inventory check; CI job lists secret names and fails on allowlist mismatch | Missing |
| Credential-bearing HTTP has one policy object | Single client factory; no second HTTP stack without the same redirect/credential policy | Two stacks (OkHttp + Ktor) |
| Update installs require a published digest | `AppUpdateManager` rejects no-digest unless owner explicitly overrides | Not required |
| Untrusted content is data, never instruction | Tool calls authorized by app policy, not model text; injection trajectory tests for web/screen content | Partially designed, untested |
| High-consequence modules have tests before feature work resumes | `PhoneCommandExecutor`, `NousAccessibilityControlService`, install path | Zero tests today |

### 3.3 Code shape

| Rule | Enforced by | Current state |
|---|---|---|
| No source file over 2,000 lines; no new file over 800 | `ci/check_source_limits.py` in CI with a shrinking allowlist for existing offenders | Violated, unenforced |
| UI composables do not hold credentials or authorization state | Review checklist + the gate lives in a non-UI module with its own tests | Violated (`MainActivity`) |
| Owner/authorization state has exactly one owner object | One controller; UI reads it, never mirrors booleans | Three copies |
| Risky logic is unit-testable without an Activity | New code in plain Kotlin objects; Robolectric only at the Compose boundary | Not the norm |
| Dependencies change through a version catalog, one upgrade per PR | Catalog + Dependabot grouping; size budget gate stays | No catalog, no Dependabot |
| R8 keep rules are justified per line | Keep-rule diff requires a `-printusage` reference in the PR | Broad keeps |

### 3.4 Documentation

| Rule | Enforced by | Current state |
|---|---|---|
| No dated status documents; no per-build handoffs | Delete the families listed in Section 8; a `docs` CI check rejects `*_STATUS_*`, `*_HANDOFF_*BUILD*`, `*_BRANCH_INVENTORY_*`, `RESUME_READ_ORDER*` | ~100 files in `docs/` |
| At most one roadmap, one README, one project map, one security checklist | Same check: fail on a second file matching those roles | Duplicated |
| Release body is the only changelog | Release workflow template | No releases |
| Decision records are append-only | `docs/decisions/` numbering check | None exist |

---

## 4. Phases

Each phase has a hard entry condition and measurable exit criteria. Do not start the next phase early; the failure mode being fixed is exactly "start everything in parallel".

### Phase 0 — Stop the bleeding (week 1)

Goal: `main` becomes trustworthy and nothing unverified ships.

Work:
1. Merge one vault fix (#146), close #149/#150, carry their extra assertions forward as issues. Add the four fail-closed tests.
2. Add required checks, stale-review dismissal, conversation resolution.
3. Read-only default token, approve-reviews off, SHA pinning required, allowed-actions reduced.
4. Delete the three Dropbox secrets; move signing secrets to a `release` environment.
5. Remove the workflow push to `main`; switch CI to `./gradlew`.
6. Tag the current known-good commit and publish the release with APK hashes and SBOM.

Exit criteria:
- A red or missing check blocks merge without an explicit bypass.
- `loadProviderKeys` has no path returning empty on failure, proven by tests.
- No workflow holds `contents: write` on `main`.
- One release exists with a verifiable asset.

### Phase 1 — Trust floor (weeks 2–3)

Goal: the security claims become executable.

Work:
1. Characterization tests for `PhoneCommandExecutor` (confirm-vs-act paths) and `NousAccessibilityControlService` (allowlist denials, audit records).
2. Consolidate owner/authorization state into one controller; delete mirrored booleans.
3. Require update digests on the non-interactive install path.
4. Single HTTP policy object; wrap or remove the second stack.
5. Prompt-injection trajectory tests: web page text and screen text that attempts tool use must not authorize anything.
6. `docs/decisions/0001-security-invariants.md` listing each invariant and its test path.

Exit criteria:
- Every invariant in the decision record maps to a passing test.
- No high-consequence module has zero test references.
- No duplicated authorization state.

### Phase 2 — Architecture extraction (weeks 3–6)

Goal: the app stops being one file.

Order matters; the vault and authorization work must land first or conflicts compound.

1. Extract session/credential state out of `MainActivity` into the existing controller (no behaviour change).
2. Extract TTS/audio host.
3. Split per-destination composables; introduce a screen-level state holder per destination.
4. Introduce `ci/check_source_limits.py` with an allowlist that only shrinks; no new violations.
5. Narrow R8 keeps using existing `-printusage` output; re-measure APK budgets.

Exit criteria:
- No file over 2,000 lines.
- `MainActivity` under 1,500 lines and contains no storage or crypto calls.
- Source-limit check fails the build on a new 900-line file.
- Lite APK within budget after keep-rule narrowing or a documented decision to keep the budget.

### Phase 3 — Distribution decision gate (week 6, blocking)

Goal: decide what this product is allowed to do, before building more of it.

Two viable answers, pick one and record it as a decision:

- **Sideload-first.** Keep SMS, call, install-packages and accessibility. Then the requirements are: signed-update story with digests, public threat model, explicit "installing an APK grant is a root-equivalent trust decision" warning, no store listing claims.
- **Play-first.** Drop `READ_SMS`, `SEND_SMS`, `RECEIVE_SMS`, `REQUEST_INSTALL_PACKAGES`, and reduce accessibility to declared accessibility use. Then the assistant loses phone automation and the roadmap must say what replaces it.

Exit criteria: `docs/decisions/000X-distribution.md` exists; `AndroidManifest.xml` matches it; README states distribution honestly.

Do not resume feature expansion before this gate.

### Phase 4 — Capability work (post-gate)

The product direction from the previous roadmap is preserved, re-sequenced against the gate:

1. **Provider intelligence** — Free Only enforcement, catalog-grounded eligibility, quota-source distinctions. Already largely built; needs the test and decision record trail.
2. **Agent execution** — durable tasks, idempotency, checkpoints, owner approval. Keep the app-owned tool registry and exact-action approval; add injection trajectory coverage.
3. **Interface** — minimal conversation-first, Work Center behind disclosure. Now extracted, so it can change without touching security code.
4. **Local inference** — Lite/Full split, size budgets, energy and startup measurement.
5. **Release engineering** — provenance attestation, dependency verification, reproducible artifacts. Moves earlier if Phase 0 review shows a supply-chain gap that matters more than features.

---

## 5. Product direction (retained)

NOUS is a local-first, free-first personal assistant that reasons, researches and carries out owner-authorized work, with a transparent Work Center and owner-controlled security. Free Only is the default; paid services need explicit owner approval. No "hack-proof" claims; defense in depth with evidence.

What changes is the claim discipline: a capability is "in the product" when a release contains it and a test proves its boundary. Not when a status file says so.

---

## 6. Additions worth making now

These were not in the previous roadmap and matter given what the app is.

1. **Prompt injection is the primary agent risk.** The app reads web pages, documents and screen text, then acts. App-owned tools plus approval is the right shape, but the boundary must be tested with adversarial content, and tool authorization must never be derivable from model output. Add a decision record and trajectory tests in Phase 1.
2. **Licence.** A public repo with no `LICENSE` is all-rights-reserved; "all free" is not legally true. Choose a licence in Phase 0, or make the repo private. This also determines whether contributions are possible.
3. **Vulnerability disclosure.** Add `SECURITY.md` with a private reporting route. An app with SMS and accessibility access will receive reports; without a route they go public.
4. **Diagnosability without leakage.** The codebase logs almost nothing (`android.util.Log` appears once), which makes device acceptance and field bugs hard to triage. Add a redacted structured logger with an explicit "never log credentials, message bodies or screen text" rule and a test for the redactor.
5. **Backup format versioning.** The v4 envelope accepts a KDF iteration range. Record the compatibility policy and a forward path (v5) before a second format exists, so restores never become guesswork.
6. **Secret inventory and rotation dates.** The audit found live credentials with no consumer. Add rotation dates to the secret policy; an unrotated signing key with no recorded owner is an incident waiting for a trigger.
7. **Metrics over narrative.** Leading indicators catch drift before it becomes another audit: PR age, check bypass count, branch count, files over limit, docs files added, secrets without consumer, tests per high-risk module.

---

## 7. Metrics and thresholds

Collected by CI into one generated status page. Breach is a review trigger, not a crisis.

| Metric | Healthy | Act when |
|---|---|---|
| PRs merged with a red/missing required check | 0 | Any — revert or fix forward same day |
| PR open age (p75) | under 3 days | over 7 days — split or close |
| Remote branches | under 15 | over 30 — prune zero-ahead and stale |
| Files over 2,000 lines | decreasing | any increase — block |
| High-risk modules with zero test references | 0 | any — block feature work |
| Secrets without a consumer | 0 | any — delete within a week |
| Docs files added per month | 0–2 | over 5 — something is being narrated instead of tested |
| Time from tag to release asset | under 1 day | over 3 days — release path is broken |
| Checks cancelled/failing on `main` | 0 | any on `main` — stop merging |

---

## 8. Documentation system

**Keep** (four roles, one file each):
- `README.md` — what it is, how to build and test, where decisions live, distribution status. Under 150 lines.
- `docs/ROADMAP.md` — this document.
- `docs/PROJECT_MAP.md` — module boundaries and ownership. Regenerated when structure changes.
- `docs/SECURITY.md` and `docs/decisions/` — invariants, threat model, one file per trade-off.

**Delete or archive to a single `docs/archive/` folder, then stop referencing:**
- `NOUS_BUILD*_STATUS*.md`, `NOUS_STATUS_*`, `NOUS_BUILD239/240/241_STATUS.md`
- `NOUS_MASTER_HANDOFF*.md` and every `*_HANDOFF_*BUILD*` / `*_HANDOFF_2026-*` variant
- `NOUS_BRANCH_INVENTORY_*` (all dated copies) and `NOUS_GITHUB_CLEANUP*`
- `NOUS_RESUME_READ_ORDER_*`, `NOUS_SESSION_LOG_*`, `NOUS_ARTIFACT_VERIFICATION_*`
- `NOUS_README_HISTORICAL_CHECKPOINTS_*` and the checkpoint stack at the top of the old roadmap
- `NOUS_DOCUMENTATION_COMPLETENESS_DIRECTIVE_*` (superseded by Section 3.4)

**Convert** design/research docs worth keeping into decision records or delete them; a research note that changed no decision is not a durable artifact.

**Rule:** if deleting a document would lose information someone needs, that information belonged in a test, a decision record or a release body.

---

## 9. One-time migration checklist

Ordered; each step is independently verifiable.

1. Land Phase 0 items 1–5 as five small PRs, each with green required checks (the first merges will need a temporary owner bypass — record them).
2. Create the release tag and publish the first release.
3. Move surviving documents into the four roles; archive the rest in one commit; add the `docs` filename check.
4. Add `LICENSE`, `SECURITY.md`, `CODEOWNERS`, PR template, issue templates.
5. Add Dependabot, CodeQL, dependency-review, SBOM scan.
6. Prune branches: zero commits ahead of `main`, no open PR, older than 14 days. Do it from the CLI; keep `archive/build178-*` and any branch with unmerged unique commits until ported or explicitly abandoned.
7. Close the PRs superseded by Phase 0 work, with a one-line reason (they are preserved by branch, not by prose).
8. Publish the generated status page and remove status updates from PR bodies.

---

## 10. Open risks

| Risk | Why it matters | Where handled |
|---|---|---|
| Accessibility + SMS + install permissions | Root-equivalent surface; store-incompatible | Phase 3 gate |
| Untrusted web/screen content driving tools | Injection, exfiltration | Phase 1 trajectory tests |
| Signing key in repo-scoped secret | Any workflow can read it | Phase 0 item 4 |
| Vault silent-empty on main today | Credential loss, overwrite of recoverable state | Phase 0 item 1 |
| God file blocking every security fix | Conflicts, no tests | Phase 2 |
| Distribution undecided | Roadmap and permissions contradict | Phase 3 |
| No licence | "Free" unenforceable, contributions unclear | Phase 0/section 6 |

---

## Appendix A — PR template

```
## What and why
(one paragraph, link the issue)

## Scope
- Files in scope:
- Explicitly out of scope:

## Security invariants touched
- Invariant:
- Test that proves it:

## Verification
- [ ] Full + Lite unit tests
- [ ] Lint
- [ ] R8 minify
- [ ] Lite APK within 29,360,128 bytes
- [ ] Process-death (if durable state touched)
- [ ] Device check (if UI or permissions touched) — device, Android version, result

## Rollback
(revert commit / feature flag / no data migration)
```

## Appendix B — Release checklist

- [ ] `versionCode` and `versionName` bumped in one commit
- [ ] Required checks green on the tagged commit
- [ ] Tag `vX.Y.Z` signed, pushed
- [ ] Release assets: Full APK, Lite APK, `SHA256SUMS`, SBOM, source archive
- [ ] Release body: user-visible changes, security changes, known issues, upgrade notes
- [ ] Decision records referenced from the release body, if any were added
- [ ] Device acceptance recorded (device, OS, result)

## Appendix C — Decision record template

```
# NNNN — Title
Status: proposed | accepted | superseded by NNNN
Date:
Context: (what forced a decision)
Decision: (what we will do)
Alternatives rejected: (and why)
Consequences: (what becomes harder, what becomes possible)
Enforced by: (test path, CI check, or setting)
```

## Appendix D — CI jobs the repo should have

1. `build` — tests, lint, R8, APKs, size budgets, SBOM (exists).
2. `process-death` — durable state recovery (exists, currently red; repair or drop its claims).
3. `supply-chain` — SBOM scan, dependency verification, secret-name allowlist.
4. `source-limits` — file size and banned patterns.
5. `docs-hygiene` — banned filename families, single-role documents, link check.
6. `release` — tag-triggered, produces signed artifacts with checksums and attestation.

## Build379 candidate — ordinary chat recovery and progressive disclosure

Build379 (versionCode 379, versionName 1.10.325) is the next installable candidate, not yet an integrated release. Its scope combines the validated stale-tool-transcript routing repair with the existing PR #203 progressive route-detail disclosure and truthful provider-attribution work. The transcript keeps route mode, responding provider, requested/actual model, actual serving provider when reported, fallback reason, and reported token/cost data visible; verbose planned order and per-attempt traces start collapsed behind an accessible per-message Show/Hide control. Provider labels are sanitized at display boundaries without changing stored metadata.

The candidate also carries the bounded ADB result-read fix and the child-shell ADB timeout-wrapper export needed by process-death/no-replay CI, plus the API 30 AOSP ATD low-noise test profile (x86_64 system image for the x86_64 Linux runner). These are test-harness changes, not a claim of Android API 30 compatibility coverage.

Release gates: exact-head Full/Lite unit tests, lint, R8, APK assembly and size budgets (Lite ceiling 29,360,128 bytes), SBOM/OSV, docs hygiene, continuity, process-death/no-replay, fresh independent review, and physical ARM64 owner acceptance. No production signing or device acceptance is implied by CI artifact creation. Free Only and paid-route restrictions remain unchanged.


## Build379 validation repair — 2026-12-16

The first combined Build379 CI run exposed a duplicated Compose provider badge and an extra closing brace in `MessageBubble`; both have been removed while preserving the original badge and the remaining message content inside its `Column`. The badge uses 11sp. Provider attribution now says `Responding provider` because the stored `providerName` identifies the adapter that returned the response, not necessarily the configured primary provider.

The process-death emulator failed before test execution because an arm64-v8a AOSP ATD image cannot boot under QEMU on the x86_64 GitHub-hosted runner. The CI image is changed to x86_64 API 30 AOSP ATD. Physical ARM64 installation remains a separate owner gate.


## Zero-key install-and-use direction — 2026-12-16

Owner-approved product direction: NOUS must not require users to obtain or paste Gemini/OpenAI/OpenRouter developer API keys to use ordinary chat or core capabilities. First-run setup should be visual and permission-focused. Default execution order: deterministic built-in/device capabilities -> eligible preinstalled Android AICore/Gemini Nano -> optional user-approved LiteRT-LM model -> owner-connected remote services. No hidden shared API key/proxy, no paid route without explicit authorization, and no automatic upload of private owner data. See Android Agent Bridge Research for exact Kotlin/ML Kit versions, risks and acceptance gates.

Implementation sequence: (1) finish unified read-only capability catalog and resolver constraints, reusing CapabilityDescriptor, CapabilityGapAnalyzer, AgentToolRegistry and NousCapabilityRegistry; (2) add runtime AICore probe behind Full-only adapter; (3) remove mandatory provider/API-key onboarding while preserving existing saved settings; (4) add optional model-pack acquisition with consent/storage checks/removal; (5) test Kotlin 2.5.0 separately; (6) validate zero-key fresh install, Full/Lite size, offline behavior, permission revocation, privacy and physical Galaxy S23.


## Keyless AI bootstrap — December 16, 2026

- Start with Android-managed Gemini Nano through ML Kit GenAI Prompt API 1.0.0 as an optional keyless local inference route.
- Preserve system/runtime availability checks and avoid bundling model weights or silently downloading system models.
- Treat Galaxy S23 Ultra support as unverified/unsupported by the current published direct-model-access list; query AICore at runtime.
- Research a privacy-preserving hosted inference relay for devices without local AI, without embedding provider secrets in the APK.
- Test Kotlin 2.5.0 separately after the active capability-catalog implementation is green; current Kotlin 2.4.21 / AGP 9.1.1 / Gradle 9.3.1 matrix can be upgraded but KSP compatibility and size/performance must be measured.


## Keyless AI cross-device fallback — Firebase AI Logic research (2026-12-16)

Gemini Nano/AICore remains the preferred inference route where the device runtime reports AVAILABLE. For devices outside that support envelope, Firebase AI Logic is the leading candidate for a hosted Gemini fallback that does not ask end users to provision Gemini API keys. This is not enabled yet: the repository has no Firebase project configuration or App Check setup.

Required owner/developer setup before implementation can be validated: register the Android app in an owner-controlled Firebase project, enable Firebase AI Logic, add the real project configuration, configure production App Check (Play Integrity or another supported attestation), and verify Spark/free-tier quotas and billing state. Debug App Check tokens must never ship. Firebase's managed proxy does not remove the need for privacy disclosure, abuse protection, quotas, and explicit cost controls.

Routing target: deterministic local capabilities -> runtime-available AICore/Gemini Nano -> Firebase AI Logic only with explicit remote-data consent and Free Only/quota enforcement -> owner-connected optional providers. Never embed a shared provider key or silently switch to a billable plan. See docs/KEYLESS_AI_AND_KOTLIN_MODERNIZATION.md for the architecture and acceptance gates.


## Local model delivery without manual file import

The Full flavor already has LiteRT-LM but currently requires the owner to import a .litertlm file manually. For the eventual Google Play release, evaluate Play for On-device AI (beta) AI packs with on-demand delivery and device/RAM targeting. This keeps model weights out of the base APK, supports managed updates and shows download state; model packs may be hundreds of MB, so expose exact size, storage/RAM preflight and explicit cellular consent. AI packs are Play App Bundle delivery only and do not solve direct GitHub APK sideloading. Keep manual import for now; add a separate verified SHA-256/license manifest download path only after its hosting, authenticity and consent design are ready. Gemini Nano/AICore remains the first local route when runtime AVAILABLE. No Galaxy S23 Ultra compatibility claim without on-device testing.


## Build380 immediate keyless-device milestone

For Qualcomm SM8550 / Snapdragon 8 Gen 2 devices, Google LiteRT-LM documents a Gemma 3 1B NPU model (~657 MB, 1,280-token context) and a generic CPU/GPU model (~584 MB). The official Hugging Face model is gated by Gemma terms/account acceptance, not by a Gemini API key. Current NOUS does not package matching QAIRT/QNN/Qualcomm dispatch libraries, so NPU execution is not yet supported/claimed. Prioritize a browser handoff to the official model page and explicit model import, then validate generic GPU/CPU inference on the owner device.

Correct the local model catalog before recommending it: replace the stale Gemma 3 1B size estimate with the official generic model file/size; recommend the 1B model for 6–9 GB devices, Gemma 4 E2B only for higher-memory devices, and E4B only for very high-memory devices. Show licence requirement, exact file size, storage/RAM preflight and explicit import consent. Keep model weights outside the base APK. The current manual import path remains until the new flow is implemented and tested.

Build380 / 1.10.326 is the active PR #210 candidate. Build379 / 1.10.325 remains the separate PR #207 routing-repair artifact. Do not reuse Build379 version metadata for Build380.

## Lean core and feature reduction — 2026-12-17

A repository audit found 130 app Kotlin source files and a 12,222-line / approximately 692 KB MainActivity. Direct runtime dependencies, manifest permissions, provider entries, background services and specialist features are catalogued in `docs/LEAN_CORE_AND_FEATURE_TRIM_PLAN_2026-12-17.md`.

Product direction: preserve the Android capability broker, task execution, owner authorization, encrypted storage/restore, local and keyless AI, MCP/AppFunctions interoperability, and process recovery. Reduce first-run setup to chat and contextual permission prompts. Move provider/API-key management under Advanced Connections. Treat Social Hub, GitHub App Factory, quantum teaching simulator, image generation and separate research workspace as optional or removable surface features. Consolidate trigger/heartbeat settings into one opt-in Automations capability.

Do not delete implementation or data until call-site, test, backup/restore and migration impact is proven. Do not claim APK-size reduction from source cleanup alone. Capture exact-SHA Full/Lite APK Analyzer, R8, dependency, DEX/native/resource and manifest evidence before and after each change. LiteRT-LM remains Full-only; model weights remain outside the base APK. See the audit for the phased execution plan and guardrails.

### First completed source-surface cut — quantum teaching demo (2026-12-17)

The standalone classical quantum-circuit teaching simulator was removed from Explore, along with its implementation and dedicated tests. It had no remaining production call sites after the UI removal. This is a scope/clutter reduction, not a proven APK-size reduction; exact-head Full/Lite artifacts and R8 analysis are still required. See `docs/LEAN_CORE_AND_FEATURE_TRIM_PLAN_2026-12-17.md`.

### Compact capability discovery UI — 2026-12-17

Explore now presents one Capabilities entry and one Skills/MCP/Playbooks destination instead of duplicate task prompt tiles and a standalone App Factory card. Research, writing, coding, images, documents and voice remain available directly from chat. Underlying optional integrations are preserved; this is a UI decluttering change and does not claim APK-size reduction. Exact-head CI and device visual acceptance remain required.

### Remove unreachable standalone App Factory — 2026-12-17

Removed the dead standalone GitHub App Factory implementation and test after the Explore entry was removed and repository-wide code search found no production call sites. This does not remove GitHub repository/issue/PR interoperability. Actual APK savings remain unverified pending R8 and Full/Lite artifact analysis.

### Social integration simplified to native Android sharing — 2026-12-17

Removed the embedded login/session browser, WebView cookies, authenticated scraping compatibility and stale OpenSocialSession command. Keep only text-draft handoff to an installed social app or Android Sharesheet; the owner reviews and publishes in the destination app. This aligns NOUS with Android-native interoperability and reduces credential/session handling. Actual APK size savings require R8/artifact evidence.

### Remove unused prompt-template catalogue — 2026-12-17

Removed `PromptTemplateLibrary.kt` after confirming its symbols had no production call sites. The static template catalogue duplicated the chat-first dynamic capability-discovery model. Underlying workflows remain. Actual APK savings require R8 and artifact evidence.

### Lean-core measurement checkpoint — 2026-12-17

After the first five trims, production Kotlin files decreased from 130 to 127 and MainActivity decreased from 692,335 to 686,715 bytes. Removed files: quantum simulator, unused GitHub App Factory and unused PromptTemplateLibrary. Social integrations now use native sharing only. No direct runtime dependency was proven unused in the first pass. These figures measure source only; do not claim APK-size savings until Full/Lite R8 and artifact breakdowns are captured.


## Phase 2 execution update — Android interoperability and permission intelligence (2026-12-17)

PR #221 now carries the first implementation slice of the Unified Capability Execution Bridge. It reuses the existing task executor and registry rather than creating a parallel execution system. The initial registered Android handoffs are Maps plain-text search, dialer ACTION_DIAL and Clock SHOW_ALARMS; no call, alarm mutation, arbitrary package launch or data write is performed.

The permission readiness foundation now includes a live Android snapshot provider and a task-time runtime API. The snapshot is descriptive only: it does not request runtime permissions, open Settings or create owner grants. The pure resolver continues to distinguish Android prerequisites from NOUS owner authorization. First-run permission sweeps remain prohibited.

The first exact-head CI attempt exposed two compile defects; both were corrected, and a regression test was added for the notification-listener settings key. Current exact-head Full/Lite CI is pending on `52dc137e23a6f77ae29a460638e945a66f197fb0`. The earlier compile failure and separate emulator system-service failure are retained in the handoff; neither is misreported as a passing check.

Next parallel work: contextual permission explanation UI, instrumentation for special Settings access and URI grants, manifest permission audit, Sharesheet adapter design/tests, plus continued Build380 artifact/device acceptance and FunctionGemma evaluation.


## Agent resource discovery and A2A validation — 2026-12-17

The full interoperability research matrix is recorded in [docs/AGENT_INTEROPERABILITY_RESEARCH_2026-12-17.md](AGENT_INTEROPERABILITY_RESEARCH_2026-12-17.md). It adds Android Computer Control, AppFunctions, AGNTCY Directory, local Ollama/LM Studio/Open WebUI, MCP, A2A, Nearby Connections, local NSD discovery and managed on-device agent APIs to the roadmap. The key platform constraint is that Android Computer Control is a preview for OEM-preloaded assistants with privileged ACCESS_COMPUTER_CONTROL and explicit per-app system consent; NOUS must not treat it as available to a normal Play-installed app. AGNTCY is a federated discovery registry, not a free compute pool; a local Directory setup requires a separate host/runtime and its own taxonomy model.

PR #221 has added a pure A2A 1.0 Agent Card parser and adversarial unit tests in commit 5f80c6ba83ba671ff332ee014230746f64be1b11. It accepts only bounded metadata, a supported JSONRPC 1.0 interface, HTTPS and same-origin endpoint URLs; it reports authentication and signature presence but does not verify signatures, prove cost is free, obtain credentials, register tools or execute agents. Exact-head Android Full/Lite and process-death checks are running; docs hygiene and continuity have passed. No network retrieval is included yet.

The Build380 Full/Lite debug APK pair from source head f24cf28 remains available for device testing; it predates the A2A parser. A fresh APK from the A2A parser head must be retrieved after its exact-head CI succeeds.


## Jarvis A2A transport compile repair — 2026-12-21

PR #281 exact-head Android CI run 50913527047 exposed a missing return in encrypted pairing persistence, a missing bounded A2A task protocol policy, and a malformed trailing token in the transport source. All three were repaired; exact-head Android CI run 50918849551 and Docs hygiene run 50918849595 are queued for head `b9a6bc9fdf2864fdd7d731498c88135f600253b9`. Continue with durable encrypted remote-task journaling and host-authored chat orchestration only after exact-head validation. Do not expose the A2A client as a generic model-callable capability. PR #281 remains stacked on PR #210; merge requires independent review and approval. Preserve Build380 signing/install state.


## 2026-12-21 — Parallel Jarvis remote-task lifecycle and Work Center UI

Added encrypted `A2aRemoteTaskJournal` and host-authored `A2aDelegationCoordinator` on PR #281. The journal stores bounded remote task identity/status metadata only, not task text or credentials; interrupted submissions become review-only and are never replayed. Coordinator requires owner unlock, exact card pairing and fresh data-egress approval, persists before send, and supports explicit status refresh/cancel. Added journal recovery/unknown-outcome/owner-lock/corruption tests and coordinator flow test. Signal Loom Work Center now includes a Jarvis execution card showing only host-supplied task/approval/review counts and opening the existing task center. The remote coordinator is not yet wired into chat dispatch or user-visible pairing UI; remote outputs still require independent verification. See [ACTIVE_HANDOFF.md](ACTIVE_HANDOFF.md) and [A2A_TASK_TRANSPORT_MILESTONE_2026-12-21.md](A2A_TASK_TRANSPORT_MILESTONE_2026-12-21.md).


## 2026-12-21 — Jarvis Work Center visibility

The Signal Loom Jarvis card now reads active, owner-review/unknown-outcome, and completed remote-task counts from the encrypted journal. The Work Center host supplies those counts only when owner mode is unlocked and guest mode is off. The card uses the original Aether Sigil and a restrained gradient; the chat top-bar mark now has a finite entrance animation that respects Android animator settings and does not animate continuously at idle. This is visibility for the journal foundation, not proof of an active remote delegation path; chat dispatch remains to be connected.


## 2026-12-21 — awesome-free-ai upstream discovery research

Reviewed KhairallahA/awesome-free-ai (MIT) and its raw provider/model data against NOUS's existing provider architecture. Observed 142 provider records (94 LLM, 11 coding, 8 media, 3 embed, 9 search, 4 GPU, 13 local); 80 declare OpenAI compatibility and 62 do not. All provider rows were marked checked 2026-12-15, so they are not automatically current. The raw model data contains 851 records; upstream README distinguishes 110 direct-$0 endpoints from 542 credit-covered routes, so NOUS must not treat all model records as permanently free. NOUS already has Gemini/OpenRouter/Groq/Pollinations routes, generic OpenAI-compatible transport, OpenRouter live price/endpoint catalogs, Free Only enforcement, quota and privacy policies. Recommendation: use upstream only as an optional, pinned, provenance-preserving discovery feed; do not replace existing live catalogs or bulk-enable providers. First phase should parse/validate data only, show tier/card/evidence/check date/limits/privacy, and make no provider calls. Subsequent providers/search/media/embedding adapters require official proof refresh, protocol tests, privacy review and hard no-paid-spend gates. Full analysis: [AWESOME_FREE_AI_INTEGRATION_RESEARCH_2026-12-21.md](AWESOME_FREE_AI_INTEGRATION_RESEARCH_2026-12-21.md).


## 2026-12-21 — Reuse existing Research Source Intelligence

Source-tree verification found existing ResearchSourceIntelligence, ResearchWorkspacePolicy, WebSearchHelper, ResearchWorkspaceScreen and registered research-source tooling. Do not build a duplicate page-fetch subsystem. Phase A should add typed feed/catalog ingestion and source discovery, then reuse existing provenance and user-initiated source-capture controls after contract review. Research capture is not a search index and is not independent verification of provider claims. See EXTERNAL_CAPABILITY_SOURCES_RESEARCH_2026-12-21.md.


## 2026-12-21 — Jarvis Connected Agents GUI wired

The A2A transport/journal/coordinator now have an owner-facing Compose workspace wired into the existing More > Agents navigation destination. Work Center Jarvis card opens Agents. UI covers public Agent Card discovery, identity review, exact-card pairing/revocation, explicit task text submission, remote journal review, and one-use approval for status/cancel. Guest and locked sessions are blocked; task text disclosure remains limited to the visible text, and unknown outcomes are never replayed. Encrypted pairing/journal I/O is dispatched off the UI thread. PR #283 is the combined follow-up targeting the PR #210 integration branch. Exact-head Android Full/Lite CI run 50923421731 and docs hygiene 50923421970 were in progress/queued at milestone capture. Earlier run 50921924726 exposed missing Work Center callback and Compose gradient imports; the current combined head includes those fixes. Device acceptance, final CI, APK signing inspection, streaming/progress, artifact retrieval, remote output verification and chat-dispatch integration remain open. Preserve Build380 and PR #210's independent approval gate. See [JARVIS_CONNECTED_AGENTS_GUI_MILESTONE_2026-12-21.md](JARVIS_CONNECTED_AGENTS_GUI_MILESTONE_2026-12-21.md).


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


## 2026-12-21 — Jarvis Compose regression test compile repair

Exact-head Android CI run 50953053451 on PR #283 head b043b425 failed because A2aAgentWorkspaceScreenTest imported createComposeRule from androidx.compose.ui.test instead of androidx.compose.ui.test.junit4. The required ui-test-junit4 dependency was already declared; this was an incorrect package import, not a missing dependency. Corrected the import in commit 0ee099dc6ae401ab8e5d54a21b6cc9c44cb4d24c. Fresh Full/Lite CI and process-death validation are required on the new exact head; no pass is inferred from the earlier head. n8n docs-only PR #288 is separate and does not change product code.


## 2026-12-21 — n8n optional Jarvis workflow-provider evaluation

Added [N8N_JARVIS_INTEGRATION_EVALUATION_2026-12-21.md](N8N_JARVIS_INTEGRATION_EVALUATION_2026-12-21.md). Decision: evaluate n8n only as an optional externally hosted workflow provider; NOUS retains intent, authorization, task journal, verification and reporting. Prefer workflow-level MCP Server Trigger with Bearer/Header auth, or a fixed authenticated webhook if a generic MCP client is not available. Do not expose instance-level MCP management, arbitrary workflow authoring, or auto-exposed workflows. A2A and MCP are distinct protocols. n8n Sustainable Use License is a blocking distribution/commercial question; obtain written guidance before any customer-configurable workflow feature. Live instance tests are blocked in this environment (no Docker/Podman; npm registry timed out); no n8n runtime/MCP pass is claimed. POC test matrix and pass gates are documented. Preserve Build380 and keep n8n outside the Android dependency graph.


## 2026-12-21 — Existing MCP client inventory correction

Verified that PR #283 already contains the official Kotlin MCP SDK 0.16.0, McpSdkConnectorClient and StreamableHttpClientTransport. The existing client supports Bearer auth, HTTPS validation, DNS address validation/pinning, redirects disabled and bounded transport timeouts. Context7/Penpot have host-authored read-only profiles; generic MCP servers are discovery-only and arbitrary tool invocation is explicitly rejected. Therefore n8n must not add another MCP client library. If a live n8n workflow-level MCP endpoint passes testing, add a host-authored n8n profile to the existing connector boundary with fixed tool/workflow allowlists, typed bounded schemas and the existing NOUS owner-approval/journal controls. Live n8n compatibility remains untested due to the unavailable runtime environment.


## 2026-12-23 — GUI and Build395 review update

- Jarvis GUI automated Full/Lite build passed on source `4fa7eb11cad48c2a8a830579dd63c1664323dc26` (PR #283 `51225782197`; mirror #307 `51225790117`); mirror process-death/docs/continuity/release gates passed. Device acceptance/signing continuity remain pending.
- Build395 #280 remains in validation; new delete-failure semantics and native engine lifecycle tests are required before acceptance.
- Parent #210 process-death passed; Full/Lite remains running. Parser #306 source acceptance remains green; docs-only head validation is running.
- Preserve Build380; no merge, main change or replacement install without explicit owner approval.
