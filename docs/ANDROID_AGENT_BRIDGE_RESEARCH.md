# NOUS Universal Intelligence & Android Agent Bridge

**Date:** 2026-12-12 UTC  
**Workstream:** consolidated Build378 candidate PR #171 (`integration/build377-appfunctions-mcp`)  
**Base:** `main` at `d4e5adbcf14ac20e2be0045ac2134fd35b4acea0`  
**Status:** Research and implementation are consolidated into PR #171. Exact-head CI is being rerun after review fixes; Android 16+ device acceptance and Google's Connected Apps preview enrollment remain separate owner/platform gates.

## Objective

Make NOUS interoperable in both directions:

1. **Outbound:** NOUS can use its existing provider router, public web research and approved remote MCP/API connectors to answer questions, compare sources, and perform authorized tasks.
2. **Inbound:** Other assistants and Android system integrations can discover a small, explicit set of NOUS functions and invoke them on-device through Android AppFunctions / Android MCP.
3. **Native Android:** NOUS can use legitimate intents and scoped Android APIs for device tasks, without requesting privileged system-assistant permissions or bypassing Android's permission model.

The goal is capability interoperability, not installing a second autonomous agent inside NOUS.

## Verified existing foundation (main @ d4e5adbcf14ac20e2be0045ac2134fd35b4acea0)

- Android app uses `compileSdk = 37`, `targetSdk = 37`, `minSdk = 26`, AGP 9.1.1, Kotlin 2.4.21, KSP 2.3.15, Gradle 9.3.1, and Java 21 CI.
- App module already declares `androidx.appfunctions:appfunctions:1.0.0`, its KSP compiler and test artifact. This is a compile-time foundation, not proof that a service is registered.
- App module already declares `io.modelcontextprotocol:kotlin-sdk-client:0.16.0` and Ktor OkHttp. Do not add a duplicate MCP client.
- `NousAppFunctionExposurePolicy` and tests already exist. It permits only explicitly allowlisted, executable, free, read-only tools with no capability requirements, permissions or external connections, and requires API 36+, enabled feature, owner-unlocked and non-guest state.
- `AgentToolRegistry` is the app-owned execution authority. It requires registered handlers, current owner session, capability checks, argument validation, paid-use authorization, approvals and final pre-dispatch revalidation.
- `NousAgentToolRuntime` already registers `nous.web_search` and `nous.fetch_source_preview`; search results are bounded and are explicitly not described as independently fact-verified.
- `OwnerAccessController` supplies an expiring owner session ID and active-session check. The runtime uses that identity for tool dispatch.
- `NousApplication` currently reconciles scheduled background lifecycle work; it does not start a resident agent loop.

## Architecture decision

### Reuse, do not duplicate

| Need | Existing / selected foundation | Decision |
|---|---|---|
| Android assistant discovery | Jetpack AppFunctions 1.0.0 + KSP | Use the already-pinned SDK. Add a generated AppFunction service only after runtime gating and test coverage are in place. |
| Remote tool interoperability | Kotlin MCP SDK client 0.16.0 + Ktor | Reuse existing client and endpoint validation. Do not add a second MCP stack. |
| Internal tool execution | AgentToolRegistry + NousAgentToolRuntime | All inbound and outbound tool calls must route through this registry/runtime; no direct handler calls that bypass it. |
| General web answers | Existing `nous.web_search` and source preview | Reuse, preserve HTTPS/private-network/redirect protections, source provenance and output bounds. |
| Multi-agent orchestration | Existing deterministic task planner/executor | Keep host policy authoritative. Evaluate ADK Kotlin 2.0 only as an optional research adapter; do not add it as a runtime dependency until a measured gap justifies its APK, memory and complexity cost. |
| Android device functions | Explicit Android intents and permission-gated APIs | Use platform intents first (alarm, dial, share, open settings). Ask at the point of use for dangerous or sensitive permissions. |
| SmartThings | Official SmartThings REST API with OAuth 2.0 scoped authorization | Separate optional connector; use production OAuth/service integration, never long-lived personal access tokens. |
| Gemini Connected Apps | Android MCP / AppFunctions + Google Connected Apps Platform | Preview enrollment, Play app linking, app metadata, AAB upload and tester enrollment are external owner gates. No availability claim until tested. |
| Samsung Bixby | Official public Samsung developer surface only | Research and document supported public integrations. Do not rely on private Bixby APIs or undocumented intents. |

## Capability roadmap

### Phase A — safe local AppFunctions (initial adapter implemented on feature branch; validation pending)

- Implemented in the consolidated Build378 candidate: generated `AppFunctionService` exposes `listAvailableResearchFunctions`, `searchPublicWeb`, and `previewPublicSource`; the two execution functions call the existing NOUS registry/runtime. Exact-head CI/device validation is pending.
- Register a generated `AppFunctionService` only for API 36+ devices.
- Start with read-only, no-connection, zero-cost functions: public web search and bounded public source preview, plus a minimal capability/status function that reveals no private state.
- Gate exposure and every invocation on: feature enabled, active owner session, no guest session, explicit allowlist, executable registry handler, current availability, zero cost and read-only risk.
- Do not expose notes, chat history, private files, contacts, messages, calls, settings writes, linked accounts or task execution in this first release.
- Implemented on the consolidated Build378 candidate: dedicated owner-facing Connected assistants setting, default OFF. Revocation is durably committed before platform registration is reconciled; a revocable caller authorization callback reaches AgentToolRegistry and is evaluated at the final handler-entry boundary immediately before the read-only handler runs. Consent, owner session and runtime identity are rechecked before any result is returned. Owner lock/expiry and guest mode block execution.
- Implemented on this branch: KSP-generated service metadata and manifest registration protected with `android.permission.BIND_APP_FUNCTION_SERVICE`; no `EXECUTE_APP_FUNCTIONS` request is added. Generated-class/KSP and manifest validation remain CI gates.
- Verify generated schema and registration using `adb shell cmd app_function list-app-functions --package com.aetherai.app` on API 36+; exercise every function with the platform command and Android AppFunctions test agent.

### Phase B — outbound research and AI collaboration

- Provide a single research task contract: query, scope, allowed providers, data sensitivity, deadline, budget, and expected evidence.
- Route through existing free-only provider routing and existing web search; ask before sending private/user-provided content to a cloud provider.
- Add optional second-opinion providers behind existing explicit provider enablement and quota policy. Compare answers with source citations and identify disagreement; do not treat model consensus as proof.
- Support remote MCP servers only through HTTPS, endpoint allowlisting, OAuth/PKCE where applicable, strict redirect/DNS/SSRF protections, bounded tool schemas, provenance and the existing owner approval executor.
- Never let a remote MCP server register its own handlers or change the local capability registry.

### Phase C — native Android and connected services

- Use intents for low-risk handoffs and Android permission-gated APIs for direct actions.
- Add SmartThings as an optional OAuth 2.0 connector with narrowly scoped device capabilities, revocable tokens, no broad scopes by default, and per-action confirmation for physical state changes.
- Explore official Samsung-supported integrations; keep Bixby-specific work blocked until supported public API and device requirements are verified.
- Add mail/calendar/files only through explicit connectors and per-data-category grants. No blanket account access.

### Phase D — optional Gemini / external assistant reach

- Apply for Google Connected Apps Platform developer preview.
- Create Android MCP Connected App and link the Play app only after owner confirms the intended Play developer account and app listing.
- Provide three or more accurate capability descriptions and example prompts; publish privacy/terms URLs before bundle submission.
- Use a draft/internal testing track first; match exact AAB versionCode and connected-app tester list. Do not publish or submit production release automatically.
- Gemini's Android MCP connected app is distinct from Gemini's web Developer Mode remote MCP path.

## Security contract (must be enforced in code and tests)

- Owner-only, default-off inbound integration; guest mode, lock, expired owner session, or revoked setting disables discovery/execution.
- A caller identity is not an authorization grant. Do not grant trust based on package name or model-supplied metadata.
- No external caller can execute writes in Phase A. All writes remain behind exact-intent, exact-target, exact-destination owner approval and durable idempotency.
- Never expose secrets, private notes, chat history, credentials, personal files, contacts, messages, notification contents, location or account data in function schemas or outputs by default.
- Any cloud/network egress must be disclosed and bounded. No paid request unless the existing owner-paid-use gate explicitly permits it.
- Enforce argument allowlists, strict maximum lengths, deadlines, cancellation, output bounds, safe errors and independent result verification.
- Preserve redirect denial, DNS/IP destination checks, TLS, SSRF controls and secret redaction for all outbound HTTP/MCP.
- Do not request privileged `EXECUTE_APP_FUNCTIONS` permission; it is intended for authorized system assistants/callers. Do not assume a normal app can invoke other apps' AppFunctions.
- No “hack-proof” claim. Threat-model, test and report concrete residual risks.

## Required tests and acceptance

1. Unit: exposure allowlist, default-off, owner expiry, guest state, registry handler missing, unavailable tool, duplicate registration, paid/unknown cost, permission/connection/capability required, invalid args and output bounds.
2. Runtime: lock or disable while a call is queued; ensure final dispatch is denied. Cancellation must not cause replay.
3. Android API 36+ device: generated service registration, function list, function execution, owner lock, guest session, toggle off, app process death and re-open.
4. Full/Lite: KSP compile, tests, lint, R8, APK/AAB assembly, SBOM/OSV, strict Lite size budget, no new permissions beyond the exact manifest review.
5. Security review: exported service surface, caller access, data minimization, privacy notice, remote server trust, OAuth token storage/refresh/revocation.
6. Owner acceptance: verify in Gemini Connected Apps preview only after enrollment; otherwise use Android's AppFunctions test agent and command-line tests.

## Owner-only gates (not performed by an agent)

- Google Connected Apps Platform developer preview enrollment and acceptance of developer terms.
- Google Play developer account access, app listing/linking, privacy policy and terms URLs, and tester account selection.
- SmartThings OAuth app registration/redirect URI configuration and account authorization.
- Samsung developer portal access if a supported public Bixby integration is found.
- Final device acceptance on the owner's Android 16+ handset. CI cannot substitute for this.

## Official and primary research sources

- Android AppFunctions overview: https://developer.android.com/ai/appfunctions
- Add AppFunctions / API requirements / test commands: https://developer.android.com/ai/appfunctions/add-appfunctions
- Jetpack AppFunctions release notes: https://developer.android.com/jetpack/androidx/releases/appfunctions
- Android AppFunctions sample: https://github.com/android/appfunctions
- Google Connected Apps Platform: https://developers.google.com/connected-apps
- Connected Apps Android MCP registration and tester workflow: https://developer.android.com/ai/appfunctions/create-manage-connected-apps
- ADK Kotlin repository: https://github.com/google/adk-kotlin
- ADK Kotlin 2.0 announcement: https://developers.googleblog.com/announcing-adk-for-kotlin-20-graph-based-workflows-and-production-ready-agents-for-the-jvm/
- SmartThings OAuth authorization and scope guidance: https://developer.smartthings.com/docs/getting-started/authorization-and-permissions
- SmartThings OAuth quickstart: https://developer.smartthings.com/docs/getting-started/quickstart

## Change record

- 2026-12-12: Created this architecture and research contract on `feature/android-agent-bridge-20261212`, based on verified main `d4e5adbcf14ac20e2be0045ac2134fd35b4acea0`. No permissions, manifest entries, services, paid providers or external accounts were changed by this documentation commit.


## Phase A security review remediation — 2026-12-12

CodeRabbit review of the first passing candidate identified three functional issues and four architecture risks. The following changes were committed on this feature branch after verifying each finding against source:

- Cancellation is rethrown from AppFunctions registration instead of being converted into an availability failure.
- The two known-free research tool registrations now declare `estimatedCostMicros = 0L`, satisfying the fail-closed exposure policy; unknown costs remain excluded.
- Connected-assistant revocation is durably saved before Android registration changes. Enabling is persisted only after platform registration succeeds; a failed persistence attempts to disable registrations.
- A revocable authorization callback is carried into `AgentTaskExecutor` and checked immediately before tool dispatch; the service rechecks consent/owner/runtime before returning results.
- AppFunctions research calls no longer write progress checkpoints into the owner's shared recovery history, preventing routine public lookups from evicting owner task-recovery records.
- Added a regression test proving revoked dispatch authorization blocks the handler before invocation.

Exact remediation commits: `3280ee369e0f91c515039a2da74218a4926a87c5`, `e80fdf8daae4c9dc7aa20c871dd706f432e8e764`, `cd6408dbbf9d5b7325a4deeb4075b7d61ca5c8dd`, `cc69868288d6b1afc3dd6012fcb5a316670fdd49`, `5f89e8ee6beeb17e76e8737f90ae5b8717124fd7`, `2aeea02261eb3dd185334d557dded9f9d3ffcde7`, `a7f2c5a97a16f045f552d3d912cadc65a566a161`, `a65b73a3954b941af8fbf69a775af9359f0649dd`.

The earlier exact-head CI #2847 passed before these changes; it does not validate the remediation. New exact-head CI, generated KSP metadata, Full/Lite tests/lint/R8/size, SBOM/OSV and process-death tests are required. Device-level AppFunctions discovery, disable-during-call behavior and Android assistant interoperability remain unverified.


### Security review follow-up — exact dispatch boundary

The Connected assistants consent callback is evaluated inside `AgentToolRegistry.execute` after the durable dispatch checks and immediately before handler invocation. This closes the gap between an earlier executor-level check and the actual network-handler entry. A second current-consent/owner/runtime check suppresses results if the owner disables the bridge while retrieval is already in flight. Read-only AppFunctions calls disable the shared owner checkpoint recorder; they cannot consume or evict durable owner recovery slots.

Regression coverage: `revokedCallerAuthorizationBlocksAtFinalRegistryDispatchBoundary` proves a revoked callback prevents the handler from running. Exact-head Android CI and process-death run #2872/#222 are pending; no merge or device acceptance is claimed.


### Stale-toggle race remediation — 2026-12-12

- Availability updates are serialized by a coroutine mutex and tagged with monotonically increasing request generations.
- Starting any new request immediately forces in-process authorization closed. An opt-out is synchronously persisted before waiting for platform work; a failed persistence still invalidates older in-flight enables and keeps the current process blocked.
- An enable may persist consent only while its generation remains current and after all three platform registrations succeed. A stale enable cannot restore consent after a newer disable; UI callbacks also ignore stale completions.
- Failed enable attempts clear persisted opt-in and best-effort disable all registrations. The UI reports a failure to persist an opt-out rather than silently claiming durable completion.
- Both search and preview now disable owner checkpoint recording.
- Added tests for the explicit zero-cost exposure contract and for revoked caller authorization at the registry's final handler-entry boundary.

Exact-head CI after these changes is pending; do not infer a pass from prior cancelled runs.


The monotonic request-generation gate is covered by two unit tests: a newer disable invalidates an older enable completion, and a newer enable invalidates an older disable completion. Inline review threads for the zero-cost estimates, return-path wording, preview checkpoint isolation and stale enable-completion race were addressed and resolved on the PR. Fresh exact-head CI and a fresh overall review are still required.

## Process-local owner authorization and consent-epoch hardening — 2026-12-12

A fresh review identified two independent races that persisted beyond durable owner-session storage:

1. Android can cold-start an AppFunctionService without running MainActivity. A previously persisted owner session is not proof that the owner UI has been unlocked in the current process.
2. An in-flight request authorized before a Connected assistants off/on cycle could see consent enabled again and continue with the same owner-session ID.

The bridge now uses two separate, fail-closed gates:

- **Process-local owner UI proof:** AppFunctionOwnerUiSessionGate begins empty in every process. MainActivity grants it only after the owner UI reports an active owner session and the owner is not in guest mode. Lock/guest state clears the proof. authorizedRuntime requires the exact persisted session ID to match this process-local proof; a cold service cannot reconstruct the proof from disk.
- **Consent epoch binding:** every availability transition advances AppFunctionAvailabilityGeneration. Each AppFunction invocation snapshots that generation and supplies it to initial authorization, pre-dispatch authorization and post-result authorization. Disabling and re-enabling therefore cannot revive a request created under an earlier consent epoch. Capability listing also rechecks authorization before returning.

Regression coverage added:
- coldServiceCannotReusePersistedOwnerSessionWithoutLiveUiUnlock
- inFlightRequestCannotResumeAfterDisableThenReenable
- Existing generation ordering tests remain in place.

Official Android platform contract: AppFunctionService is system-bound using the signature-level BIND_APP_FUNCTION_SERVICE permission, and Android may wake the app process to execute a function. That platform binding rule is necessary but does not replace NOUS's app-level owner authorization. Sources: https://developer.android.com/reference/android/app/appfunctions/AppFunctionService and https://developer.android.com/reference/android/Manifest.permission#BIND_APP_FUNCTION_SERVICE.

**Validation status:** code and tests are committed to the AppFunctions feature branch. Fresh exact-head Android CI, process-death tests and review are required; no mainline merge or Android 16+ device acceptance is claimed.


## Consolidation note — 2026-12-13 UTC

The AppFunctions runtime, Android manifest registration, exposure policy, owner-session gating and tests from PRs #169/#170 have been carried into the single Build378 integration candidate PR #171. The external Google Connected Apps preview, Play listing linkage, tester enrollment and physical Android 16+ acceptance remain unverified owner/platform gates; implementation of AppFunctions alone does not establish Gemini availability on a device.


## Current implementation and interoperability revalidation — 2026-12-16

**Baseline checked:** main `d0370f8b77f3202cee0d4a4c0e71b3b1c6e892ed`; current app baseline Build378 / versionCode 378. This section supersedes older statements in this document that the AppFunctions service or MCP client are only present on a feature branch.

### Findings from the current main source

- AppFunctions is already implemented on main. `BaseNousAppFunctionService` exposes only bounded public read-only search and HTTPS source preview; `NousAppFunctionExposurePolicy` requires API 36+, explicit allowlisting, an executable registry handler, free/zero-cost status, read-only risk, no capability requirements, no extra permissions/connections, an unlocked owner session, non-guest mode and the default-off owner setting.
- The AppFunctions service routes through `NousAgentToolRuntime` and repeats authorization immediately before dispatch and before returning results. Do not duplicate this service or widen its exposure as part of the next phase.
- The app already depends on the official Kotlin MCP SDK and uses `McpSdkConnectorClient`. Context7 and Penpot have host-authored profiles; generic MCP endpoints are discovery-only. `McpToolApprovalStore` pins reviewed tool definitions, but a pin is not an execution grant and does not create a generic adapter.
- The Full flavor already includes LiteRT-LM and `LocalDeviceProvider`; `LocalEngineHolder` selects NPU/GPU/CPU and streams local inference. The current local conversation path does not yet bridge model-generated tool calls into `AgentToolRegistry`.
- A2A is not currently implemented as an agent-client protocol. Add it as a separate remote-agent adapter; do not conflate A2A task delegation with MCP tool invocation.

### Device-specific local inference: Galaxy S23 / Snapdragon 8 Gen 2

- The owner test device identifier observed in the ChatGPT Android session is Galaxy S23 class (SM-S911U1); its Qualcomm platform is Snapdragon 8 Gen 2 / SM8550.
- Google's LiteRT-LM Qualcomm NPU guide lists a Gemma 3 1B 4-bit model for SM8550 at approximately 657 MB and an optimized 1,280-token context. Use only the matching chipset bundle; model packages are downloaded/imported separately and must never be bundled in the APK.
- The current NOUS model catalog already lists Gemma 3 1B as a 6–8 GB RAM class local model. Full flavor is required; Lite flavor intentionally omits the local inference runtime.
- The current `LocalEngineHolder` tries NPU, then GPU, then CPU for AUTO on Qualcomm, but the exact NPU result depends on compatible QNN/QAIRT runtime libraries and the exact model bundle. Verify actual backend initialization and sustained thermals on the S23; do not label NPU acceleration based only on SoC detection.
- Keep model import owner-initiated, opt-in and storage/RAM-preflighted. Default install remains zero model weights. Do not auto-download a 657 MB model.
- The current FunctionGemma 270M catalog entry says “Fast tool & command execution”. Google's LiteRT-LM model table describes FunctionGemma-270M as a base model requiring fine-tuning; the downloadable TinyGarden-270M is a demo. Correct the catalog description or clearly label this as experimental until the exact model card and tool-call quality are verified.

### Safe local-agent adapter

1. Use the existing Full-flavor LiteRT-LM engine and a model validated for tool calling (first candidate: the SM8550 Gemma 3 1B bundle).
2. Register only a bounded set of tool schemas derived from the existing `AgentToolRegistry`; never let a model create/register handlers.
3. Set LiteRT-LM `ConversationConfig.automaticToolCalling = false`. Parse returned tool calls in NOUS, validate tool name and JSON arguments, then dispatch only through `AgentToolRegistry` / `AgentTaskExecutor`.
4. Apply owner-session, guest, capability, permission, cost, provenance and approval checks at final handler entry. Read-only tools can be available within the normal policy; local writes and external communication require exact-action owner approval.
5. Bound tool rounds, input/output bytes, tokens, time and memory. Reject malformed/unknown calls and return a safe tool error to the model. Never execute a model-proposed Android intent directly.
6. Test with airplane mode on, cold start, model unload/reload, low RAM, app backgrounding, owner lock, guest mode, malformed arguments, repeated calls and cancellation.

### AICore / Gemini Nano agent API

- ML Kit GenAI AgentRunner provides a separate on-device agent loop powered by Gemini Nano, with typed tools, session management and bounded turns. It is a preview API and Google requires the device/account to meet the current AICore eligibility requirements.
- The current published direct model/agent support list does not include the Galaxy S23 / SM8550. Do not make it a required runtime or advertise it as available on this device. Add only a capability-probed optional adapter if Samsung/Google later add explicit support.
- Galaxy AI availability in Samsung's consumer UI is not evidence that third-party applications can call a general Galaxy AI model API.

### Android cross-app capabilities

- AppFunctions is primarily a provider surface: NOUS can expose its own approved functions to an authorized system agent. It does not grant an ordinary third-party NOUS process blanket permission to discover/execute every other app's functions.
- Cross-package discovery/execution requires the platform's AppFunctions permission and package visibility/runtime allowlisting. A manifest permission declaration alone is not proof of access. Do not bypass Android's system-assistant trust model.
- For app-specific operations without an AppFunctions grant, use documented Android intents, deep links, shortcuts or vendor APIs. Use the system chooser/confirmation for consequential actions. Accessibility automation is not a substitute for a supported app API and must remain a separately consented, narrow capability.

### Remote agents: A2A and MCP are complementary

- Use **A2A** when delegating a goal to an independent agent. Discover a user-approved HTTPS Agent Card (well-known `/.well-known/agent-card.json` or a pinned URL), inspect its skills and authentication requirements, submit a task, then consume task state, streaming updates and artifacts. Authentication remains transport-level OAuth/API-key policy; the Agent Card is discovery metadata, not proof of trust.
- Use **MCP** when an agent/model needs a specific tool or data source. Continue the existing Kotlin SDK client and host-authored connector profiles. Generic discovery must not become arbitrary execution. Require HTTPS, OAuth 2.1/PKCE S256 and resource-bound tokens where supported, strict endpoint/DNS/redirect policy, tool-definition fingerprint pins, argument validation, provenance and execution-time owner authorization.
- Do not forward Gemini/OpenRouter/API keys to a remote agent. Each agent/server gets its own audience-bound credential, held in the encrypted vault and sent only to its registered endpoint.
- A2A task outputs are untrusted proposals/evidence. They cannot grant permissions, change routing policy, register tools, or directly invoke phone actions. NOUS verifies artifacts and sources and asks the owner before consequential local actions.
- Start with a curated, owner-configured agent list rather than an open public agent marketplace. Unknown agents are inspect-only until reviewed.

### Samsung-specific integration

- There is no verified generic third-party API in the reviewed Samsung documentation for NOUS to invoke the Galaxy AI model itself on an S23.
- Bixby supports capsules and remote HTTP endpoints; this is a way to expose selected NOUS capabilities *to Bixby*, not a general API for NOUS to commandeer Bixby's reasoning. Treat as a later optional integration requiring a Samsung capsule and hosted endpoint.
- SmartThings offers a documented cloud API with OAuth 2.0 and granular scopes for locations/devices/commands. It is the supported route for Samsung smart-home device control; use narrow read scopes first and ask for explicit owner approval before command scopes. The service-integration app registration requires developer-console setup and a publicly reachable HTTPS callback; confirm current program/account eligibility before committing to it.
- For native phone functions, prefer Android platform intents and explicitly permissioned APIs over screen scraping.

### Recommended implementation order

1. Preserve Build379 chat recovery and verify it on the owner's S23; do not combine that release repair with new agent protocol code.
2. Add a Full-only local LiteRT-LM manual-tool-call adapter backed by `AgentToolRegistry`; import the matching SM8550 Gemma 3 1B bundle only after explicit owner consent. This is the first practical offline agent path.
3. Complete the existing AppFunctions device test on Android 16+ and test Gemini Connected Apps preview enrollment; keep the exposed functions read-only and default-off.
4. Extend the existing MCP client with one additional host-authored read-only profile only when there is a concrete service/use case and a documented auth path.
5. Add a minimal A2A client for pinned Agent Cards, one task at a time, polling first and streaming second. Keep remote delegation read-only and bounded initially.
6. Evaluate SmartThings OAuth and Bixby capsule integration as separate optional workstreams after the core routing and local agent pass acceptance.

### Acceptance gates

- Offline chat returns a real answer with Wi-Fi/mobile data disabled.
- Local model calls a registered read-only tool; NOUS manually validates and dispatches it through the registry; unknown tools and malformed arguments are rejected.
- Owner lock, guest mode, revocation, and cancellation stop calls at final handler entry.
- No credentials appear in model context, logs, diagnostics, or A2A/MCP payloads except the endpoint-specific token in the HTTPS authorization header.
- S23 telemetry records actual backend (NPU/GPU/CPU), model file fingerprint, cold-start time, first-token latency, tokens/sec, peak memory and thermal behavior.
- Remote A2A tests cover Agent Card spoofing, endpoint changes, TLS failure, auth-required state, timeout, cancellation, duplicate/replayed task, oversized artifacts and malicious instructions in returned content.
- Full/Lite builds, unit tests, lint, SBOM/OSV, exact-head CI and owner-device acceptance pass before release claims.


### Official references checked — 2026-12-16

- Android AppFunctions implementation, API level and Jetpack service registration: https://developer.android.com/ai/appfunctions/add-appfunctions
- AppFunctionManager cross-package execution permissions: https://developer.android.com/reference/android/app/appfunctions/AppFunctionManager
- Android AppFunctions platform permission and system role source: https://android.googlesource.com/platform/frameworks/base/+/master/core/res/AndroidManifest.xml
- ML Kit GenAI API device support: https://developers.google.com/ml-kit/genai/
- ML Kit AgentRunner / Gemini Nano agent API: https://developers.google.com/ml-kit/genai/agent/android
- LiteRT-LM Android Kotlin API and manual tool calling: https://developers.google.com/edge/litert-lm/android
- LiteRT-LM Kotlin API reference: https://github.com/google-ai-edge/LiteRT-LM/blob/main/docs/api/kotlin/getting_started.md
- Qualcomm NPU model/SoC compatibility table: https://developers.google.com/edge/litert/next/litert_lm_npu
- A2A v1.0 specification and Agent Cards: https://a2a-protocol.org/v1.0.0/specification/
- MCP HTTP authorization, OAuth 2.1, PKCE and resource indicators: https://modelcontextprotocol.io/specification/2025-11-25/basic/authorization
- SmartThings API app setup and OAuth scopes: https://developer.smartthings.com/docs/service-integrations/app-setup
- SmartThings OAuth authorization flow: https://developer.smartthings.com/docs/service-integrations/oauth
- Bixby remote endpoint documentation: https://bixbydevelopers.com/dev/docs/dev-guide/developers/modeling.actions.configuring-endpoints
