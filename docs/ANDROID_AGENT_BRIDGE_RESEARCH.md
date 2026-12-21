# NOUS Universal Intelligence & Android Agent Bridge

## Android assistant-role capability probe — 2026-12-17

The diagnostics-only AndroidAgentCapabilityProbe is intentionally read-only: it reports the default-assistant role and the two AppFunctions execution permissions separately. Holding the assistant role is not evidence that Android granted EXECUTE_APP_FUNCTIONS; NOUS must never request the role automatically or treat it as permission to call arbitrary app functions.

A current Full/Lite CI lint run found that RoleManager (API 29) was referenced in the general forContext method even though the call was guarded by an SDK check. The runtime lookup is now isolated in a private @RequiresApi(Q) helper, and the API 28 Robolectric regression test verifies the old-platform path does not report assistant-role availability. This keeps minSdk = 26 intact and avoids class/API access on Android 8–9.

Validation is pending on the new PR #212 head. The previous lint failure is confirmed as a concrete NewApi issue, not a Gradle or Kotlin compiler failure. The process-death workflow is a separate emulator-based gate; it must remain independent and must not be declared passed because lint is fixed.

**Date:** 2026-12-17 UTC  
**Workstream:** PR #210 Build380 candidate, PR #211 FunctionGemma POC, PR #212 Android capability probe  
**Main baseline:** `d0370f8b77f3202cee0d4a4c0e71b3b1c6e892ed`  
**Status:** Build380 is branch-only in PR #210. PR #211 FunctionGemma and PR #212 Android capability probe are separate experimental PRs with current exact-head CI running. The accepted interoperable orchestrator mission is recorded in Decision 0001. No branch is merged or device-accepted.

## Latest implementation and research checkpoint — 2026-12-17

**PR #210:** Build380 candidate; source code checkpoint c8b9f1e0b2ad77dc550e220add4346dfcae7e7fa. The docs from accepted Decision 0001 / PR #208 have now been ported into this branch; PR #210's current branch head will advance with these documentation commits. Build378 remains the latest verified mainline APK.

**PR #211 FunctionGemma:** source code checkpoint 8c944d1d497765c7aba55e06dcdd870b167ce42d, documentation checkpoint 921c1976ee760968235d0bf1d90f564072708a52. The router now propagates coroutine cancellation and rejects non-FunctionGemma model filenames. Exact-head Android Full/Lite CI run 49983052062 and process-death run 49983052280 are in progress; docs hygiene 49983051990 and continuity 49983052003 passed. The model remains a gated Gemma-licensed POC, not a general chat provider or default route.

**PR #212 Android capability probe:** current head 18d8a4f5ae7f47aedc8e607bccafeac1c770f453. Docs hygiene 49983124913 and continuity 49983124610 passed; Android Full/Lite run 49983124611 and process-death run 49983124589 are in progress. Earlier source head 26b9c48aac7a21854202145afb556a0e82341952 passed Android Full/Lite, lint, APK assembly, size budgets and SBOM/OSV (run 49980150781). Its process-death failure was caused by repeated emulator ANRs in com.android.phone; a failed-job retry was requested. The probe remains diagnostics-only.

**PR #207:** its head is an ancestor of PR #210 (PR #210 contains the entire PR #207 commit history). Its stale draft can be closed as superseded after final CI review; no code is being discarded.

### Fresh code and toolchain decisions

- Kotlin 2.5.0 is stable. KSP's official quickstart pairs it with KSP 2.3.15, while the overview table still lists KGP through 2.4.x. Treat this as a documentation inconsistency; test the exact AppFunctions/Compose build in an isolated canary after Build380.
- LiteRT-LM upstream 0.20.2 is newer, but the verified Android Maven artifact remains 0.20.1; keep the pin.
- Qwen3 no-think model file: 347,251,840 bytes, SHA-256 2df6821ec12702dafd33915e7a1a1adc7c4b053f3672fd9555dfaf3a114c4139. It is an optional, explicit download; local inference is not yet physically validated on the owner's Galaxy S23 Ultra.
- FunctionGemma is a specialized 270M tool-calling model, not a universal answer model. Google's reported Mobile Actions score rises from 58% baseline to 85% after task-specific fine-tuning; NOUS must create its own held-out evaluation and obtain explicit Gemma terms acknowledgement before a user-facing downloader.
- Android CI now builds minified Full/Lite release APKs with an ephemeral CI-only signing key to measure R8 output. Only debug APKs are uploaded as owner-test artifacts. The release APKs signed by the temporary key are never published.
- The blanket keep-all rule for the data package has been removed as a controlled experiment. Accept only after release R8, regression tests and category-level APK reports pass.
- The existing CI WebP transform is lossless and pixel-identical, with a regression assertion of more than 100 KB total savings from two brand images.

## Objective

Make NOUS interoperable in both directions:

1. **Outbound:** NOUS can use its existing provider router, public web research and approved remote MCP/API connectors to answer questions, compare sources, and perform authorized tasks.
2. **Inbound:** Other assistants and Android system integrations can discover a small, explicit set of NOUS functions and invoke them on-device through Android AppFunctions / Android MCP.
3. **Native Android:** NOUS can use legitimate intents and scoped Android APIs for device tasks, without requesting privileged system-assistant permissions or bypassing Android's permission model.

NOUS itself is the coordinator. It can use local or remote agent runtimes as collaborators, but it must not install a competing autonomous framework unless a measured gap justifies the added complexity.

## Verified existing foundation (main @ d0370f8b77f3202cee0d4a4c0e71b3b1c6e892ed)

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
| Multi-agent orchestration | Existing deterministic task planner/executor | Keep host policy authoritative. Evaluate current ADK Kotlin 2.1.0 and its Android-specific modules as optional adapters; do not add them as runtime dependencies until artifact/version compatibility, registry integration, APK size, memory, startup, security and license are measured in an isolated proof of concept. |
| Android device functions | Explicit Android intents and permission-gated APIs | Use platform intents first (alarm, dial, share, open settings). Ask at the point of use for dangerous or sensitive permissions. |
| SmartThings | Official SmartThings REST API with OAuth 2.0 scoped authorization | Separate optional connector; use production OAuth/service integration, never long-lived personal access tokens. |
| Gemini Connected Apps | Android MCP / AppFunctions + Google Connected Apps Platform | Preview enrollment, Play app linking, app metadata, AAB upload and tester enrollment are external owner gates. No availability claim until tested. |
| Samsung Bixby | Official public Samsung developer surface only | Research and document supported public integrations. Do not rely on private Bixby APIs or undocumented intents. |

## Capability roadmap

### Phase A — safe local AppFunctions (initial adapter implemented on feature branch; validation pending)

- Implemented on main: generated `AppFunctionService` exposes `listAvailableResearchFunctions` (metadata listing), `searchPublicWeb` and `previewPublicSource`; the two execution functions call the existing NOUS registry/runtime. Listing metadata does not grant execution permission. Android 16+ device and Gemini Connected Apps validation remain separate gates.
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
- The two known-free research tool registrations now declare `estimatedCostMicros = 0L`, satisfying the fail-closed AppFunctions exposure policy. Unknown-cost entries remain excluded from this narrow executable AppFunctions allowlist, but the broader unified capability catalog retains unknown-cost descriptors for owner review and the resolver blocks execution until explicit authorization.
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
- FunctionGemma 270M is an experimental local function-router candidate, not a general chat model or production-ready tool executor. Base-model quality is not sufficient evidence for automatic routing. PR #211 is proposal-only and requires a NOUS-specific held-out evaluation before any routing decision.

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


## Governing mission update — 2026-12-16

This research now implements [Decision 0001 — NOUS is an interoperable agent orchestrator](decisions/0001-interoperable-agent-orchestrator.md). The mission is not merely to expose a few functions or connect a list of providers. NOUS must discover and coordinate legitimate capabilities across device and cloud boundaries while retaining one policy, authorization, task and verification plane.

### Current source-level findings

- The app currently targets compileSdk/targetSdk 37, minSdk 26, Java bytecode target 17; the Full flavor has LiteRT-LM 0.20.1, while Lite intentionally omits it.
- LocalEngineHolder creates a ConversationConfig with system instruction and sampler configuration, then streams sendMessageAsync; it currently does not add tool declarations or inspect structured tool-call messages.
- AgentToolSchemaBuilder already derives provider-neutral schemas from AgentToolSpec; AgentToolRegistry validates arguments and owns trusted handlers; AgentTaskExecutor applies plan validation, owner approvals, timeouts and result verification.
- This is a direct implementation gap: local inference exists, and the trusted executor exists, but the local inference path is not yet wired to submit model-proposed tool calls through the registry.
- The local adapter must use LiteRT-LM's documented manual tool-call mode (ConversationConfig.automaticToolCalling = false). Parse the returned Message.toolCalls, validate tool name and JSON arguments, dispatch through the existing registry/executor, send tool responses back to the model, and bound the number of tool rounds. Never allow LiteRT-LM to execute handlers automatically.
- The existing MCP SDK dependency is io.modelcontextprotocol:kotlin-sdk-client:0.16.0, the current latest release observed in the official Kotlin SDK release page. It is already used with Streamable HTTP by McpSdkConnectorClient; do not add another MCP client or upgrade without protocol conformance and regression tests.
- Existing MCP trust pins in McpToolApprovalStore bind approval to the complete tool definition fingerprint. A pin is not a grant to execute arbitrary tool calls.
- AppFunctions is implemented as an outbound-to-NOUS exposure surface, not a general-purpose cross-app discovery API. It is experimental, Android 16+ and the Connected Apps Gemini integration requires Google's developer preview. Ordinary apps cannot assume the privileged EXECUTE_APP_FUNCTIONS permission.
- A2A has not yet been implemented in NOUS as a remote-agent client. Keep it separate from MCP: A2A delegates a goal/task to an independent agent; MCP connects to a tool/data server.

### New framework research: Google ADK for Kotlin 2.1.0

**Finding:** Google ADK Kotlin is now a serious candidate for an isolated architecture proof of concept, not an automatic dependency adoption.

- The official google/adk-kotlin repository reports version 2.1.0 (released 2026-12-14), with composable agents, runners, sessions, memory, tools, Kotlin/Java interoperability, a shared JVM/Android MCP toolset, and an A2A module.
- Its documented Android backends include LiteRT-LM (local, tool calling), ML Kit Gemini Nano (local, currently beta and model/device dependent) and Firebase AI (cloud). The Android examples include Room-persisted sessions, ML Kit, LiteRT-LM and Firebase AI.
- The repository changelog for 2.1.0 records the shared JVM/Android MCP toolset and A2A work. This makes ADK a potential adapter for agent runtime and remote-agent interoperability.
- **Version-coordinate discrepancy:** the Android Developers ADK page still shows google-adk-kotlin-core-android:0.1.0, while the current Kotlin repository README shows google-adk-kotlin-core:2.1.0 and does not list the Android core artifact in its current module table. Do not copy the older Android dependency snippet into NOUS. Resolve the published Maven artifact, variant, Kotlin/KSP compatibility and Android sample version before any dependency is added.
- The ADK Kotlin README notes that the GenAI SDK-based Gemini model cannot use API-key or GoogleCredentials authentication on Android and directs Android cloud users toward Firebase AI. That does not automatically meet NOUS's existing user-owned Gemini API-key and Free Only routing policy.
- ADK's A2A and MCP modules may overlap with the current NOUS Kotlin MCP SDK, existing task planner/executor, and proposed A2A adapter. Any prototype must bridge tools into AgentToolRegistry; it must not become a parallel authorization authority or bypass NOUS's encrypted credential handling.
- **Decision:** do not replace AgentTaskExecutor or add ADK to the production app yet. Build an isolated POC that compares direct LiteRT-LM manual tool calls against ADK Kotlin for a small read-only task, then measure dependency size, cold start, memory, session persistence, testability and policy integration. Adopt only the smallest useful module if it wins.

### Protocol and vendor findings

| Technology | What it actually provides | NOUS decision |
|---|---|---|
| Android AppFunctions / Android MCP | On-device app-to-system-agent tool exposure; Android 16+; experimental preview and privileged callers | Preserve the existing default-off read-only bridge; complete actual registration and Gemini Connected Apps testing. Do not assume it lets NOUS invoke every other app. |
| MCP 2026-07-28 | Standardized tool/resource/prompt access; current spec adds stateless core, multi-round-trip requests, header routing, caching and strengthened authorization | Reuse Kotlin SDK 0.16.0; audit its protocol coverage and security defaults before upgrading. Prefer Streamable HTTP; SSE is deprecated. |
| A2A 1.0.0 | Agent Cards, task/message/artifact model, task lifecycle, streaming and long-running work | Add a separate curated client after capability registry and trust policy exist. |
| LiteRT-LM | Android/JVM local inference, GPU/NPU acceleration, structured function calls and manual tool execution | First local-agent implementation target; Full flavor only initially, owner-imported model only. |
| Google ADK Kotlin 2.1.0 | Multi-agent runtime, tools, sessions, MCP toolset and A2A module; local/cloud Android examples | Isolated POC only; verify Android artifacts and avoid duplicate execution authority. |
| ML Kit GenAI AgentRunner | Gemini Nano local agent APIs and typed tools | Optional runtime capability only when the device/API reports support; published device list currently excludes the S23. |
| OpenAI Agents SDK | Mature Python/TypeScript agent runtime with MCP, handoffs, guardrails, tracing and managed/server-side options | Treat as a remote service/agent integration through documented MCP/A2A/API contracts, not an Android-native SDK. |
| LangGraph, CrewAI, Pydantic AI, Microsoft Agent Framework/Semantic Kernel | Backend/server frameworks for building specialized agents | Do not embed Python/.NET orchestration frameworks into the Android APK. Integrate their deployed agents through A2A/MCP or documented APIs. |
| SmartThings API Access Apps | OAuth 2.0 service integration for device discovery, state, commands and webhooks | Optional future connector with granular scopes; device-changing commands require exact owner approval. |
| Samsung Bixby / Automation Studio | Bixby capsules and remote endpoints can invoke externally hosted workflows; SmartThings node integration | Can expose approved NOUS actions to Bixby, but is not a general API for NOUS to invoke Galaxy AI reasoning. |

### Community, issue-tracker and engineering reports

- Android's official android/appfunctions sample repository contains both a sample application and a testing agent. Its issue tracker records real-world concerns including Gemini exposure, test-agent hangs on Android 17, nullable numeric parameter conversion, KMP support and documentation around production invocation. These issues make device-level interoperability testing mandatory; a successful KSP build is not sufficient.
- InfoQ's 2026-12-09 engineering report on AppFunctions describes service registration mistakes, semantic input validation gaps, generated tool-name mismatches and cases where an apparently valid function was not invoked successfully. It recommends thin domain-layer wrappers, meaningful KDoc, input validation and testing actual agent behavior.
- Google provides an official AppFunctions Android skill that can inspect a codebase, identify user-facing workflows, generate service/metadata code, refine KDoc and produce ADB test commands. Use it as an audit/reference tool, not as an authority to expose every workflow. Only safe, existing user-facing capabilities should be exposed.
- The Linux Foundation reported more than 150 A2A-supporting organizations in April 2026, including AWS, Cisco, Google, IBM, Microsoft, Salesforce, SAP and ServiceNow, with production use in several enterprise verticals. This establishes meaningful ecosystem support, not universal interoperability or a guarantee that a particular vendor endpoint is open to consumers.
- The official MCP Registry is a discovery catalog and API, not a trust certification. A listing, publisher namespace or active status does not prove code safety, ownership, privacy or tool correctness. Registry results must be screened, source/version pinned where possible, and activated only after owner review.

### Existing capability foundation and unified resolver extension

NOUS already has an app-owned foundation that must be extended rather than replaced:

- CapabilityManager.kt defines CapabilityDescriptor, CapabilityRequirement, CapabilityResolution, CapabilityGapAnalyzer and reviewable CapabilityProposal. The resolver is deterministic and side-effect-free; it cannot install code, execute tools or authorize permissions.
- AgentToolRegistry.capabilityCatalog() already projects registered tool specifications into CapabilityDescriptor entries with state, risk, cost, required connections and required permissions. Its current catalog covers registered agent tools, not every provider, local model, remote agent or Android app.
- NousCapabilityRegistry.kt is a separate typed registry of Android platform capabilities and permission/access classes (location, camera, microphone, contacts, calls, SMS, Bluetooth, notification listener, accessibility, user-selected files, package install, alarms). It is a permission-policy catalog, not a registry of executable agents.
- CapabilityGapAnalyzer currently ranks by tag overlap and state priority and blocks paid/unknown-cost routes without authorization. This is a good deterministic baseline but does not yet model endpoint trust, data-egress class, protocol version, health, latency, modality or owner-approved agent identity.

The next implementation should build a unified read-only catalog projection from these existing sources. Extend the current descriptor with backward-compatible optional metadata (source type, publisher, protocol/version, endpoint origin/fingerprint, execution location, data-egress classification, health/last-verified time and capability-specific auth scopes). Extend CapabilityRequirement and the deterministic resolver with offline/local-only constraints, sensitivity ceiling, modality, latency budget and explicit user-authorized cost. Do not create a second CapabilityDescriptor or a parallel resolver.

Every discovered capability should normalize into the existing host-owned descriptor with at least:

- Stable capability ID and adapter type (provider, local agent, A2A agent, MCP tool, AppFunction, Android intent, service API).
- Publisher/owner identity, endpoint/package, protocol and supported version.
- Human-readable purpose, typed input/output schema, skill tags and supported modalities.
- Availability state (available, requires setup, requires auth, requires permission, unsupported, offline, unhealthy, revoked).
- Execution location (device, local network, remote) and data-egress classification.
- Cost state (free verified, paid, unknown) and quota/budget information.
- Required owner grants, Android permissions, OAuth scopes and risk level.
- Health/latency estimate, timeouts, cancellation behavior and idempotency properties.
- Trust state (built-in, owner-approved, review-required, blocked) and fingerprint/version pin.

The unified catalog remains metadata only. It cannot hold arbitrary executable lambdas supplied by a model, server, package or registry. Only compiled host adapters can bind descriptors to trusted handlers. The existing AgentToolRegistry remains the local action authority; NousCapabilityRegistry remains the Android permission policy authority.

### Capability lifecycle

1. Discover from built-in adapters, explicit user connections, Android-supported metadata, curated registries or owner-entered endpoints.
2. Normalize and validate descriptor fields; reject malformed schemas, unsupported versions and untrusted endpoint changes. Retain unknown-cost descriptors for owner review, but return NEEDS_OWNER_ACTION and block routing until the owner explicitly authorizes the cost.
3. Show the owner what capability, publisher, data access, cost and location are involved before connecting.
4. Authenticate through the vendor's official OAuth/API flow; store endpoint-specific tokens in the encrypted vault.
5. Grant only the smallest necessary capability and data scope.
6. Re-check availability, owner session, consent, cost, data sensitivity and authorization immediately before dispatch.
7. Execute through the existing registry/executor or a narrow remote adapter; enforce time, size, recursion, tool-round and concurrency bounds.
8. Verify results independently, retain provenance and present partial/failed status honestly.
9. Support immediate disable, token revocation, tool-definition invalidation and cache clearing.

### Detailed step-by-step implementation plan

**Stage 0 — Mission and inventory (documentation in PR #208)**
- Ratify Decision 0001 and update README, AGENTS, ChatGPT project instructions, roadmap, architecture map, research, active handoff and agent-state.
- Inventory every existing provider, local runtime, task planner, registry, MCP connector, AppFunctions endpoint, Android intent and external OAuth integration.
- Mark each as implemented, partial, prototype, research-only, unsupported or owner-gated. Do not infer capability from a dependency alone.

**Stage 1 — Reliability and Build379 acceptance**
- Keep the stale-tool-transcript repair isolated from new interoperability code.
- Obtain independent review and physical S23 install/ordinary-question acceptance.
- Verify the current main release and APK provenance; no interoperability dependency is allowed to destabilize the immediate chat fix.

**Stage 2 — Capability catalog/resolver**
- Define typed CapabilityDescriptor, CapabilityAvailability, CapabilityTrust, CapabilityCost, DataEgressClass and adapter contracts.
- Build a read-only projection from existing AgentToolRegistry, provider catalog, local model state, AppFunctions, MCP connector profiles and owner-linked services.
- Unit-test stale/unknown/unavailable descriptors, changed fingerprints, cost unknown, revoked grants, owner lock, guest mode, unsupported protocol versions and offline state.
- No new executable capability or permission is introduced in this stage.

**Stage 3 — Local agent on the S23**
- Use the existing Full-only LiteRT-LM engine and a verified compatible model bundle; no model weights in the APK.
- Add a structured local conversation result that can represent text and tool calls.
- Provide only registry-derived tool declarations; set automaticToolCalling=false.
- Manually validate every tool call and dispatch through AgentToolRegistry/AgentTaskExecutor; feed a bounded tool response back to the model.
- Start with read-only web/source tools and offline-safe local utilities. Keep local writes and external actions approval-gated.
- Compare direct LiteRT-LM integration with ADK Kotlin 2.1.0 in a separate POC. Do not adopt ADK unless it preserves all authorization boundaries and meets APK/memory/startup budgets.
- Model import remains explicit, owner-initiated, checksum-verified, storage/RAM-preflighted and revocable.

**Stage 4 — AppFunctions and Gemini Connected Apps**
- Audit existing KSP-generated service IDs, app metadata, output schemas, consent generation and owner-session invalidation.
- Run the official Android AppFunctions testing agent and ADB registration/list/invoke commands on API 36+ hardware.
- Apply for the Connected Apps Platform preview; owner must approve Google terms, Play app linkage, public metadata, privacy/terms URLs and tester list.
- Test actual Gemini invocation of each submitted function and verify return values against NOUS source data.
- Keep default-off and read-only; no private chat, credentials, notes or arbitrary task execution.

**Stage 5 — Curated MCP services**
- Reuse McpSdkConnectorClient, McpToolApprovalStore, existing OAuth/PKCE and endpoint validation.
- Audit Kotlin SDK 0.16.0 against MCP 2026-07-28 changes and official conformance tests.
- Integrate one concrete read-only service at a time using a host-authored adapter, pinned HTTPS endpoint and complete tool-definition fingerprint.
- Use OAuth resource/audience binding, short-lived tokens and separate credentials per endpoint. Never forward Gemini/OpenRouter credentials.
- Treat MCP Registry results as leads, not verified providers. Require source/license/version/security review before enabling any new server.

**Stage 6 — Remote A2A agents**
- Add a minimal client for A2A v1.0.0 with user-approved HTTPS Agent Cards or pinned endpoints.
- Validate Agent Card URL, TLS, origin, identity, advertised skills, supported protocol/bindings, auth requirements and endpoint-change policy.
- Start with one bounded task, synchronous response and status polling. Add streaming only after cancellation/reconnect semantics are tested.
- Support task IDs, contexts, status transitions, cancellation, structured artifacts and user-input-required states.
- Apply endpoint-specific auth, task budget, output size limits, file-type checks, malware scanning where applicable and prompt-injection isolation.
- Returned content remains untrusted. It cannot change NOUS policy, register tools, authorize actions or trigger local device changes.

**Stage 7 — App and service adapters**
- Add documented Android intents/deep links for supported handoffs, clearly distinguishing launch from completed execution.
- Prioritize one real owner-approved service at a time (e.g., SmartThings OAuth device status before commands).
- Use narrow OAuth scopes, durable consent, encrypted refresh tokens, endpoint-bound access, revocation and exact action previews.
- Bixby work is an optional outbound integration: expose selected NOUS workflows through a Samsung-supported capsule/remote endpoint only if owner interest and account eligibility are confirmed.

**Stage 8 — Multi-agent coordination**
- Let NOUS split complex tasks into bounded specialist subtasks only when it improves the result.
- Use explicit task dependencies, budgets, context scopes, timeouts and provenance for each delegate.
- Run parallel agents only for independent, non-conflicting research tasks; serialize state-changing actions.
- Detect contradictory outputs and ask for more evidence rather than deciding by majority vote.
- One NOUS task ID owns the lifecycle and final user response.

**Stage 9 — Product acceptance**
- Verify offline/local, cloud, MCP and A2A paths independently.
- Verify permission, cost, privacy, owner lock, guest, revocation, cancellation, process death and retry behavior.
- Record APK size, method count, memory, cold start, model storage, battery/network use and Full/Lite differences.
- Complete Full/Lite CI, SBOM/OSV, source provenance, exact-main CI and owner-device acceptance before release.

### External owner gates

- Google Connected Apps developer-preview enrollment, Google Play developer account access, intended app listing, privacy/terms URLs and tester selection.
- Optional SmartThings developer registration, OAuth app, redirect URI and account consent.
- Optional Samsung developer account and Bixby capsule program eligibility.
- Explicit consent before downloading/importing local model weights or connecting any new agent/service.
- Physical Galaxy S23 testing for local LiteRT-LM accelerator/backend and Android AppFunctions. Emulator and chipset identification are not device acceptance.

### Additional research sources checked — 2026-12-16

**Google ADK Kotlin**
- https://github.com/google/adk-kotlin
- https://github.com/google/adk-kotlin/blob/main/CHANGELOG.md
- https://github.com/google/adk-kotlin/tree/main/examples/android
- https://github.com/google/adk-kotlin/tree/main/a2a
- https://developers.googleblog.com/announcing-adk-for-kotlin-10-building-production-ready-ai-agents-in-kotlin-android-and-beyond/
- https://developer.android.com/ai/adk

**LiteRT-LM**
- https://developers.google.com/edge/litert-lm/android
- https://github.com/google-ai-edge/LiteRT-LM/blob/main/docs/api/kotlin/getting_started.md
- https://github.com/google-ai-edge/LiteRT-LM/blob/main/kotlin/java/com/google/ai/edge/litertlm/Conversation.kt

**Android AppFunctions**
- https://developer.android.com/ai/appfunctions
- https://developer.android.com/ai/appfunctions/create-manage-connected-apps
- https://github.com/android/appfunctions
- https://developer.android.com/agents/skills/device-ai/appfunctions/skill
- https://github.com/android/appfunctions/issues
- https://www.infoq.com/articles/android-appfunctions-agent-interface/

**Protocols and security**
- https://github.com/a2aproject/A2A/blob/main/docs/specification.md
- https://a2a-protocol.org/v1.0.0/specification/
- https://github.com/modelcontextprotocol/modelcontextprotocol
- https://blog.modelcontextprotocol.io/posts/2026-07-28/
- https://github.com/modelcontextprotocol/kotlin-sdk/releases
- https://registry.modelcontextprotocol.io/
- https://github.com/OWASP/MCP-Security-Testing-Guide

**Agent ecosystems and companies**
- https://developers.openai.com/api/docs/guides/agents
- https://openai.github.io/openai-agents-python/mcp/
- https://adk.dev/community/
- https://www.linuxfoundation.org/press/a2a-protocol-surpasses-150-organizations-lands-in-major-cloud-platforms-and-sees-enterprise-production-use-in-first-year
- https://developer.smartthings.com/docs/getting-started/what-you-can-build
- https://developer.samsung.com/automation/index.html

**Research caveats:** vendor documentation and issue trackers change rapidly. Protocol support does not guarantee a public endpoint, free usage, consumer availability, or Android compatibility. Re-check versions, licensing, API terms, pricing and platform eligibility before every dependency or service integration.


## High-value local-agent discovery: FunctionGemma 270M

**Finding:** FunctionGemma is a purpose-built local function-calling model and is a better first on-device agent-router candidate than a general chat model. It is not a general dialogue model; Google positions it as a small model that translates natural language into API actions and can route common commands locally while larger models handle complex work.

- Google documents FunctionGemma as a specialized Gemma 3 270M function-calling model. Its base Mobile Actions evaluation is 58%; fine-tuning on the Mobile Actions dataset reaches 85%. Google explicitly recommends fine-tuning for a defined task-specific API surface and says it is not intended as a direct dialogue model.
- The LiteRT-LM model catalog lists FunctionGemma at approximately 289 MB. The Soniqo Android project publishes a 283 MB LiteRT-LM bundle and an Apache-2.0 Kotlin wrapper with a runtime adapter, canonical prompt formatter, parser and tests.
- Soniqo's public July 18 2026 field report demonstrates FunctionGemma on a Galaxy S23 Ultra using CPU-only LiteRT-LM: mean tool-call latency 294 ms, full voice loop 908 ms, and whole-app resident memory 1,116 MB PSS. Their implementation uses a 9.5 MB LoRA adapter fine-tuned on its own compact Android action schema. This is a useful feasibility signal, not proof for the base S23; exact-device NOUS acceptance is still required.
- The wrapper architecture is especially relevant: a tiny runtime interface exposes only generate/cancel, so the SDK does not pull LiteRT-LM into a transitive dependency. NOUS can implement an equivalent small adapter using its already-pinned LiteRT-LM 0.20.1.
- Their empirical implementation uses greedy decoding (topK=1, topP=1.0, temperature=0.0), a strict token budget, canonical FunctionGemma prompt serialization, and single-call selection. The repository notes that sampled decoding degraded the 270M model's call syntax. Treat these as POC defaults to evaluate, not universal model guarantees.
- Their device-control demo dynamically removes invalid tools (e.g. no stop-music tool when music is not playing), then routes the model proposal through a separately implemented action layer. NOUS should apply the same principle using live AgentToolRegistry availability and owner policy.
- The Soniqo source code is Apache-2.0; FunctionGemma weights are governed by Google's Gemma terms, not the source-code license. Do not bundle model weights in the APK or assume the model license is Apache. Download only after explicit owner action and preserve the license/notice alongside the model.
- The public mobile-actions LoRA is specialized for that project's actions and is not a NOUS adapter. Do not load it for NOUS tool names and assume it will generalize. First test the base model against a held-out NOUS tool-routing suite; if accuracy is insufficient, create a NOUS-specific fine-tuning dataset and LoRA, then evaluate on held-out prompts.
- **Recommended NOUS role:** a local capability selector/tool-call router for short, bounded, low-risk actions. It can choose a tool and structured arguments; NOUS independently validates the call through AgentToolRegistry and AgentTaskExecutor. A larger local/cloud model or deterministic template produces the user-facing explanation. It must never be allowed to authorize a write, grant a permission or claim that an action succeeded.
- **POC decision:** build a Full-only optional FunctionGemma adapter that uses a user-imported/downloaded 270M model and a host-authored list of currently eligible tool declarations. Start with read-only public research and safe local queries. Require one well-formed call, known tool name, schema-valid scalar arguments, current owner session, non-guest state, bounded output and independent verification. Abstain on ambiguity or malformed output. No model download, LoRA download or write-capable tool is automatic.

### FunctionGemma acceptance/evaluation plan

- Create a held-out dataset from the actual NOUS capability registry: natural-language paraphrases, ambiguous requests, unsupported requests, adversarial arguments, unavailable capabilities, stale state, guest mode, owner-locked mode and attempts to request unadvertised tools.
- Measure tool-selection precision/recall, exact argument accuracy, abstention accuracy, invalid-call rate, duplicate-call rate, latency p50/p95, model-load time, peak PSS/RSS, storage and battery/network cost.
- The first acceptance gate is zero unsafe dispatches in the adversarial/unauthorized set, not just high average tool accuracy. Every valid action still passes the existing runtime policy.
- Do not treat 85% task-routing accuracy as sufficient for autonomous consequential actions. For any write or external side effect, preserve explicit owner confirmation and read-back verification.
- Test on the owner's Galaxy S23 (not just S23 Ultra), using CPU first. NPU/GPU acceleration is an optional measured optimization, not a dependency.

### Existing agent framework decision refined

Google ADK Kotlin 2.1.0 remains valuable for server-side agents and research, but the current dependency matrix is not a safe drop-in for the NOUS Android APK:

- ADK Kotlin 2.1.0's version catalog pins LiteRT-LM 0.16.1 and MCP Kotlin SDK 0.15.0, while NOUS currently uses LiteRT-LM 0.20.1 and MCP Kotlin SDK 0.16.0. The ADK issue tracker contains a runtime NoSuchMethodError caused by a LiteRT-LM version mismatch (issue #738); this is concrete evidence to avoid untested dependency mediation.
- The ADK A2A module currently declares a JVM target only. An issue asking for A2A server support (#1174) received a maintainer response that server support was client-first and planned later; the Android variant and auth story need verification. NOUS needs an A2A client, not a server, but should not add a JVM-only module to the Android app.
- The ADK remote MCP Android work was raised in issue #363 and addressed by the shared JVM/Android MCP toolset in the 2.1.0 release line. However, NOUS already has a Kotlin MCP client at 0.16.0 and an approval/fingerprint system; ADK's 0.15.0 dependency would duplicate or downgrade the existing transport.
- **Decision:** do not embed ADK's LiteRT-LM, MCP or A2A modules in the Android app at this stage. Use ADK as an optional server-side agent builder or isolated JVM POC. For NOUS on-device function routing, prefer the small FunctionGemma adapter over a second agent framework. For Android A2A, evaluate a minimal Ktor JSON-RPC client that keeps the app's current HTTP/TLS stack and host policy.

### Plugin and integration-platform ecosystem review

These services are useful potential remote integration sources, but none is a mandatory dependency and none is automatically free for every user:

| Platform | Existing capability | NOUS assessment |
|---|---|---|
| Zapier MCP | Hosted MCP server exposing actions across a very large app catalog (vendor claims 10,000+ apps / 40,000+ actions) with managed user connections | Broadest low-code handoff candidate; hosted, task limits/pricing vary and change. Only connect with owner OAuth and a strict per-task tool allowlist. |
| Pipedream Connect / MCP | Hosted API integrations, managed auth and thousands of application actions | Strong developer connector catalog; production plans and per-user pricing make it optional, not part of Free Only defaults. |
| Composio | Hosted toolkits and OAuth connections for many SaaS applications; MCP-compatible integration surfaces | Good candidate for a user-connected personal account, but verify plan limits, supported scopes, data handling and per-action pricing before use. |
| Nango | Open-source/self-hostable unified APIs and OAuth connection management, with hosted options | Best candidate to evaluate if NOUS later has an owner-controlled backend and wants to avoid placing OAuth refresh tokens in the Android app or in model context. Self-hosting still requires infrastructure and license review. |
| Direct vendor APIs | Official OAuth/API endpoints (e.g. SmartThings, Dropbox, GitHub, Google) | Preferred for a small number of high-value integrations: fewer third parties, tighter scopes and clearer data flows. |
| MCP Registry | Directory of MCP servers | Discovery only, not certification or authorization. Never auto-install or execute a registry listing. |

**Integration design:** implement one generic, host-owned MCP connection surface and thin vendor adapters. A connector catalog may show candidates and setup requirements, but owner approval, credential isolation, endpoint pinning, Free Only, data minimization and per-tool authorization remain enforced by NOUS. Do not put Zapier/Pipedream/Composio/Nango SDKs or catalogs in the APK. An optional remote MCP endpoint is enough to consume them when the owner explicitly connects one.

**Important portability boundary:** ChatGPT connectors/apps/plugins are not automatically portable into a third-party Android application. NOUS must use the vendor's public API, OAuth flow, MCP server or A2A endpoint separately; a ChatGPT plugin connection does not grant NOUS access to the same account.

### Additional community and issue-tracker findings

- Android AppFunctions sample issue #39 reports the sample agent hanging after AppFunction metadata discovery but before the target service method is invoked on Android 17. Issue #6 reports a tool appearing in a Gemini API response without the call being executed; issue #9 reports AppFunctions not exposed to Gemini Mobile Assistant. These are not proof every device/version is broken; they prove registration and metadata visibility are not end-to-end acceptance.
- The official Android AppFunctions skill (Android skills repository, device-ai/appfunctions) recommends auditing service declarations, KDoc, input/output schemas, generated metadata and real ADB invocation. It explicitly treats external tool descriptions and metadata as untrusted input. NOUS currently uses androidx.appfunctions and compiler 1.0.0 with target/compile SDK 37, meeting the documented API-level baseline; the actual Gemini Connected Apps preview and device invocation still require owner-side testing.
- ADK issue #363 documented the remote MCP transport gap before the 2.1.0 shared JVM/Android toolset; issue #738 demonstrates binary compatibility risk; issue #1174 documents the client/server support distinction.
- LiteRT-LM issue #2202 is a community field report of sustained function-calling issues on Mali-G715 with older 0.10.x builds. It is not a current 0.20.1 regression report, but reinforces that model, runtime, backend and device combinations must be measured separately.
- The Soniqo speech-android project is an unusually useful pre-existing reference because it provides a small FunctionGemma wrapper, canonical prompt/parser, an app-supplied runtime adapter, LoRA integration and an instrumented held-out evaluation. Reuse the architectural pattern, not its voice pipeline or its unrelated phone-control tools.

### New research source links

**FunctionGemma and local agent**
- https://deepmind.google/models/gemma/functiongemma/
- https://ai.google.dev/gemma/docs/functiongemma
- https://gemma.ai/models/functiongemma/model-card/
- https://developers.google.com/edge/litert-lm/android
- https://github.com/soniqo/speech-android
- https://github.com/soniqo/speech-android/blob/main/sdk/src/main/kotlin/audio/soniqo/speech/llm/FunctionGemma.kt
- https://github.com/soniqo/speech-android/blob/main/sdk/src/main/kotlin/audio/soniqo/speech/llm/FunctionGemmaPrompt.kt
- https://github.com/soniqo/speech-android/blob/main/sdk/src/main/kotlin/audio/soniqo/speech/llm/FunctionGemmaParser.kt
- https://github.com/soniqo/speech-android/blob/main/control-demo/src/main/kotlin/audio/soniqo/speech/control/LiteRtLmRuntime.kt
- https://github.com/google-ai-edge/LiteRT/discussions/8786
- https://huggingface.co/litert-community/functiongemma-270m-ft-mobile-actions

**Plugin/integration platforms**
- https://docs.composio.dev/
- https://pipedream.com/docs/connect/
- https://docs.nango.dev/
- https://docs.zapier.com/mcp/quickstart

**Issue trackers**
- https://github.com/android/appfunctions/issues/39
- https://github.com/android/appfunctions/issues/6
- https://github.com/android/appfunctions/issues/9
- https://github.com/google/adk-kotlin/issues/363
- https://github.com/google/adk-kotlin/issues/738
- https://github.com/google/adk-kotlin/issues/1174
- https://github.com/google-ai-edge/LiteRT-LM/issues/2202


## Current implementation and validation status — 2026-12-17

- PR #210 is the active consolidated Build380 candidate. It includes the capability metadata model, deterministic resolver, unified read-only catalog, provider/AppFunctions/MCP adapters, Gemini Nano keyless local provider, Qwen3 optional starter-model download, and cleanup of the obsolete App Factory/social WebView callsites. Its exact head, version, CI and review status are maintained in `docs/agent-state.json`.
- The catalog is a metadata projection only. It does not grant tool execution, permission, owner approval, payment authority or credential access.
- Unknown-cost candidates should remain visible for owner review but must not be selected for execution until cost authorization is explicit. Unknown remote data egress remains ineligible.
- PR #210 Build380 uses versionName 1.10.326 / versionCode 380; main remains Build378 / 1.10.324 / versionCode 378 until the candidate is merged and post-merge validated.
- Gemini Nano via ML Kit Prompt API is keyless, on-device and runtime/device-dependent. It is not guaranteed on Galaxy S23/S23 Ultra. The AICore device status is authoritative.
- Qwen3 0.6B INT4 is an optional 347 MB local starter model. Download requires explicit owner confirmation and a pinned SHA-256 check. A successful download is not proof that LiteRT-LM can load or execute that model; physical-device load/inference remains a gate.
- PR #211 FunctionGemma POC Android Full/Lite CI passed; its process-death run failed due to emulator/ADB foreground-probe startup instability. It remains proposal-only, not wired as automatic routing.
- PR #212 adds a diagnostics-only Android role/AppFunctions probe. Its prior lint failure on RoleManager API 29 was fixed with a direct API-level guard; rerun exact-head CI before acceptance.
- PR #207's chat reliability work is consolidated in PR #210. Do not merge #207 separately. PR #209 is closed as superseded.

### PR #209 adapter coverage expanded — 2026-12-17

The draft capability-catalog implementation now has four host-owned source adapters:

1. `AgentToolRegistryCapabilitySource` — projects the existing trusted local tool registry.
2. `ProviderCatalogCapabilitySource` — projects model/provider presets with conservative default state, trust and data-egress values; configured credentials and health are supplied by the host, never inferred from a static provider list.
3. `AppFunctionCapabilityCatalogSource` — projects only the explicit NOUS AppFunctions allowlist after a current exposure authorization callback, and repeats the read-only/free/no-permission/no-connection filters.
4. `McpCapabilityCatalogSource` — projects cached MCP definition snapshots after the host has checked negotiated protocol version, endpoint policy and encrypted owner approval. It exposes only the host-authored Context7 documentation workflow and Penpot read-only inspection operations as executable; the internal Penpot `execute_code` bridge is omitted, and all other MCP tools remain `NEEDS_IMPLEMENTATION` even if their definitions are approved.

The MCP source uses the complete definition fingerprint (server ID, endpoint, name, description, input/output schema and annotations) as an endpoint/tool identity pin. It does not connect to servers, invoke tools, or turn a trust approval into execution permission.

The test suite covers AppFunctions exposure filtering, Context7's compound workflow, Penpot read-only allowlisting, blocked internal code execution, and the rule that an unknown but owner-reviewed MCP tool is still not executable without a host adapter. Keep unknown-cost capability descriptors in the catalog so the owner can inspect them; the resolver must return NEEDS_OWNER_ACTION before authorization and must not execute the route until authorization is granted.

**Current consolidated PR:** #210. The latest exact head and check outcomes are maintained in `docs/agent-state.json`; this document is a technical design record, not a live CI status source.


## FunctionGemma local-router implementation — PR #211

The repository already had a FunctionGemma 270M entry in LocalDeviceProvider's recommended local-model catalog. Do not add a duplicate model entry or treat this model as a general chat provider.

A separate POC has been started in PR #211:

- Main-source `FunctionGemmaToolRouter` accepts a model path provider, current owner-session callback, current registered tool definitions, and risk lookup.
- It only considers currently available read-only tools, caps the tool list at four, accepts exactly one known proposal, validates JSON size/shape and rechecks that the owner session did not change during inference.
- Model files must be app-private under `filesDir/models`, use the `.litertlm` extension and fall within a bounded size.
- Full-only `LiteRtFunctionGemmaInference` uses the already bundled LiteRT-LM 0.20.1 dependency, CPU backend, deterministic sampling, manual tool calling and an on-demand Engine that closes after one proposal.
- `automaticToolCalling=false`; the OpenApiTool.execute method throws if invoked. The local model can propose only. NOUS must still pass the proposal through `NousAgentToolRuntime.executeReadOnlyCall`.
- A Full-only factory wires the router to the existing runtime. No new dependencies, model weights, download behavior, permissions, settings UI or MainActivity integration are added in this POC.
- PR #211 Android Full/Lite CI passed on `cd7a0a71732897ccc4a7e8bd2f6b58305484208a`; process-death run failed because ADB/emulator system-process startup and the foreground probe timed out. This is not a product assertion pass. Fix runner instability and rerun before claiming process-death validation.

### LiteRT-LM API verification

Context7 resolved the official `/google-ai-edge/litert-lm` documentation. Version 0.20.1 is not indexed; v0.20.0 was served as the closest version. The official Kotlin API documents:

- `Engine(EngineConfig(modelPath, backend = Backend.CPU(), cacheDir, maxNumTokens))` and background initialization.
- `ConversationConfig(tools = ..., automaticToolCalling = false, samplerConfig = ...)`.
- `Message.toolCalls` and manual host-side execution.
- `OpenApiTool.execute` is not called when automatic tool calling is disabled.

The POC uses these documented APIs but still needs exact Full/Lite CI and physical-device verification.

### Evaluation and device gates before enabling automatic routing

- Build a NOUS-specific 300–500 example dataset from the actual read-only tool registry; split by task family into train/validation/held-out test, with no personal data.
- Include paraphrases, no-tool/abstention examples, ambiguous/missing-argument requests, invalid values, prompt injection and tool-name spoofing.
- Measure exact function accuracy, exact argument accuracy, abstention precision/recall, unknown-tool rate and unsafe proposal rate. The host executor must reject every invalid proposal regardless of model score.
- The public FunctionGemma base result is only 58% on Google's Mobile Actions benchmark; the task-fine-tuned result is 85%. A Mobile Actions LoRA is not a NOUS tool adapter and must not be reused blindly.
- Soniqo's Apache-2.0 speech-android project demonstrates a CPU FunctionGemma/LiteRT-LM path on Galaxy S23 Ultra, with reported ~294 ms mean tool-call latency and ~1.1 GB PSS. This is a reference result, not a guarantee for the base Galaxy S23 or the NOUS build.
- Benchmark cold-load, warm inference, peak PSS/RSS, thermal behavior, battery per batch and coexistence with the selected chat provider on the actual S23.
- Model weights are optional and governed by Gemma terms. No automatic download. Initially unload after each proposal to preserve idle RAM; only consider a short foreground cache if measurements justify it.
- Add a dedicated model-path preference/import UI in a later increment; do not reuse the general chat model path because FunctionGemma is a function selector, not a conversational model.


## Additional Android and A2A integration constraints — 2026-12-17

### AppFunctions is primarily an inbound integration for NOUS

A critical distinction has emerged between exposing NOUS AppFunctions to an external assistant and NOUS invoking AppFunctions published by other apps.

- NOUS's existing AppFunctionService and Connected Apps path can expose a small, owner-gated NOUS capability surface for Gemini or another authorized assistant to invoke.
- Invoking another app's AppFunctions requires `EXECUTE_APP_FUNCTIONS` / trusted-assistant access. Android documentation and AOSP manifest references are not perfectly aligned on protection level; current AOSP source describes the permission as internal/role and restricted to preinstalled/system assistants. A third-party app must not assume that requesting `ROLE_ASSISTANT` grants this permission.
- Before implementing outbound AppFunctions discovery, add a runtime diagnostic probe on the actual Android build: API level, `RoleManager.isRoleHeld(ROLE_ASSISTANT)`, `checkSelfPermission(EXECUTE_APP_FUNCTIONS)`, and AppFunctionManager availability. Do not request hidden/system permissions or treat a role request as sufficient.
- Until the device proves otherwise, use AppFunctions for the supported inbound direction (Gemini → NOUS), and use MCP/A2A/official APIs/intents for NOUS → other apps.
- Android App Actions are a different mechanism: Assistant invokes an app's declared built-in intent/deep link. They are not a general API for NOUS to query or control another assistant.
- `ROLE_ASSISTANT` can be requested by an app that implements VoiceInteractionService or handles ACTION_ASSIST, but it is optional and has sensitive role implications. Do not request it automatically; first implement a diagnostics-only capability probe and explain the user-facing effects.

### A2A Java SDK: a concrete Android client candidate

Further research found an official Java SDK with a dedicated Android HTTP client module.

- The A2A Java SDK documentation describes an Android-specific HTTP client backed by `HttpURLConnection`, with SSE support, redirects disabled, 15-second connect timeout, 60-second read timeout and a 10 MB response limit. This SDK evaluation was considered, but the later Decision 0001 selected a minimal host-owned A2A 1.0 JSON-RPC/SSE adapter over the existing Ktor stack to avoid dependency/DEX duplication and retain NOUS transport control.
- The Android HTTP client module's POM depends on the SDK HTTP-client abstraction and A2A spec module, and does not declare external runtime dependencies itself. The core client/JSON-RPC modules still need a full transitive dependency and DEX-size review.
- The SDK is Java 17+ and Apache-2.0. The current docs surfaced v1.5.0; Maven Central reports v1.5.1.Final. Verify exact artifact coordinates and API before adding.
- This earlier SDK-first recommendation is superseded by Decision 0001: implement the minimal A2A 1.0 JSON-RPC/SSE subset over NOUS's existing Ktor stack. Keep the SDK as protocol reference and reconsider it only if the custom adapter proves incomplete or unsafe.
- Required NOUS constraints remain: owner-approved HTTPS Agent Cards, pinned card/endpoint identity, auth scopes, strict URL parsing, DNS/IP destination policy to block loopback/private/link-local/reserved targets, redirect rejection or revalidation at every hop, TLS validation, bounded message/task payloads, task deadline and cancellation, no implicit agent chaining, artifact MIME/size validation, and no remote tool execution without a separate host adapter. Existing Ktor timeout/redirect configuration alone does not provide DNS destination protection.

### Samsung and SmartThings

- No generally available API was found for NOUS to submit arbitrary prompts to Bixby and capture a conversational response. Bixby capsules/remote endpoints are a way for Bixby to invoke a developer's service, not a general reverse-control API.
- Samsung Automation Studio (beta) can combine Bixby, SmartThings and third-party APIs, but is not a stable embedded Bixby agent API for NOUS.
- SmartThings provides a documented REST API with OAuth 2.0 scopes for device discovery, status, commands, scenes and routines. Production Service Integrations require an API Access App, a publicly reachable HTTPS OAuth callback/server, and a paid Developer or Business plan. Personal Access Tokens are for short-term testing and normally expire after 24 hours.
- Recommendation: keep SmartThings as an optional, later integration. Do not add a backend or paid developer plan to the default/free-first build. Start with user-triggered Android intents/deep links where sufficient.

### Updated direction

NOUS should treat Android AppFunctions as a valuable way to be called by other assistants, not as a guaranteed way to call every other app. Outbound interoperability is based on MCP, A2A, official app APIs/OAuth, and supported Android intents. Every route must be capability-probed on the actual device and fail closed when platform privileges are unavailable.


## Deeper source audit: AppFunctions and A2A SDK — 2026-12-17

### Existing NOUS AppFunctions implementation is more complete than a simple service stub

Source audit confirms:

- AndroidX AppFunctions dependency is already `androidx.appfunctions:appfunctions:1.0.0` with KSP/compiler integration; no library upgrade is needed for this mission step.
- `BaseNousAppFunctionService` uses current `@AppFunctionServiceEntryPoint` and `@AppFunctionDeclaration` annotations.
- The three declared methods are `listAvailableResearchFunctions`, `searchPublicWeb` and `previewPublicSource`; only the latter two execute public read-only research. The list function is discovery metadata.
- All three declarations are disabled by default. `NousAppFunctionRuntimeBridge.applyFunctionAvailability` uses `AppFunctionManager.setAppFunctionEnabled` to enable/disable the functions only after an explicit owner setting. A durable disable marker, generation gate, active owner UI session and guest-mode checks fail closed.
- Search and preview calls are executed through `NousAgentToolRuntime.executeReadOnlyCall`, with bounded input/output, safe public HTTPS URL validation and owner rechecks.
- The internal registry tool names `nous.web_search` and `nous.fetch_source_preview` match the AppFunction adapter allowlist.
- `AppFunctionCapabilityCatalogSource` is a metadata projection, not the actual enable/disable authority. Its caller must combine the live owner/session gate, persisted consent and current Android AppFunctionManager enablement before returning any eligible entries.

### Android platform permission boundary

The current official AppFunctions guidance states that an app can call functions declared in its own package; discovering/calling other apps' functions requires the privileged `EXECUTE_APP_FUNCTIONS` permission, which Android grants to authorized system assistants. A third-party app must not infer that permission from being installed, having AppFunctions, or holding `ROLE_ASSISTANT`.

PR #212 adds a diagnostics-only probe for:
- AppFunctions API availability and NOUS service declaration.
- Assistant role available/held.
- `EXECUTE_APP_FUNCTIONS` and `EXECUTE_APP_FUNCTIONS_SYSTEM` runtime grant state.
- Separate booleans for exposing NOUS's own functions versus invoking other/system functions.

No permission is requested and no other app is queried or invoked. The actual Samsung Android build must be probed before any outbound AppFunctions adapter is considered.

### Official A2A Java SDK security and Android audit

The official `a2a-java` project has an Android-specific `AndroidA2AHttpClient` in `extras/http-client-android`.

Verified from source:
- Uses `HttpURLConnection` and supports JSON-RPC HTTP and SSE.
- Default connect timeout 15 seconds; read timeout 60 seconds.
- Default response-body limit 10 MB.
- Redirects are disabled by default; explicitly enabled redirects are limited to one same-origin hop.
- The public client constructor accepts SSE parser and redirect-header policy configuration. A package-private constructor accepts a custom proxy and SSLSocketFactory; a third-party host app cannot directly inject a custom DNS resolver through the public API.
- The Android transport module's runtime POM dependencies are the A2A HTTP-client abstraction and A2A spec; its additional dependencies are test-scoped. The core client/JSON-RPC modules still require transitive dependency, DEX and R8/ServiceLoader review.
- The SDK's own SECURITY.md says it does not enforce inbound/outbound authentication, TLS policy or declared AgentCard SecuritySchemes; these remain the host application's responsibility.
- Security advisory GHSA-4fpj-g9jf-9rgg documents an Android synchronous POST redirect-following regression in 1.3.0.Final, corrected in 1.3.2.Final. Any SDK experiment must use at least 1.3.2.Final; prefer the latest verified release and run the security suite.

**Architecture decision:** Do not add the A2A SDK dependency yet. The existing Ktor client provides bounded timeouts, HTTPS and redirect controls, but the current DNS destination policy is attached to a separate OkHttp client and is not automatically applied to Ktor. Implement a minimal A2A 1.0 JSON-RPC/SSE adapter over Ktor only after adding explicit DNS/IP destination validation, redirect rejection or revalidation, strict origin parsing and TLS checks. Use the official SDK and TCK as protocol references. Revisit the SDK only if it can preserve NOUS endpoint/DNS policy without unacceptable dependency or DEX cost.

### A2A client requirements before any remote agent can be used

- Discover Agent Cards only from owner-added HTTPS origins; reject userinfo, fragments, unexpected ports, IP literals and private/local destinations.
- Pin the canonical Agent Card and endpoint identity; require explicit owner approval and authentication scopes.
- Parse and validate protocol version, capabilities, skills and input/output modes; never treat a skill description as executable code or policy.
- Support bounded `message/send`, `message/stream`, `tasks/get` and `tasks/cancel`; use strict connect/read/overall deadlines and cancellation.
- Parse SSE with bounded line/event/total-byte limits; do not buffer unbounded event streams.
- Limit message, artifact and JSON payload sizes; validate MIME types, URLs, file names and hashes; do not automatically open or execute artifacts.
- Remote agent output remains untrusted. No agent-to-agent chaining, external writes, purchases or account actions without a separate NOUS host adapter and owner approval.
- Store credentials in encrypted app-private storage, never in Agent Cards or ordinary logs; redact Authorization headers and sensitive task data from diagnostics.

### Ecosystem and community findings

- Google Android documentation and AOSP permission metadata support the AppFunctions directionality limitation; Connected Apps is the supported path for Gemini to call NOUS.
- A2A Java SDK's public security advisory history is material: the Android redirect bug was fixed in 1.3.2.Final. This is why protocol conformance alone is not sufficient; transport security must be audited.
- LiteRT-LM GitHub issues/discussions include reports of GPU/NPU backend instability and requests for richer constrained-decoding APIs. The FunctionGemma POC therefore uses CPU and manual tool proposals, not GPU/NPU or automatic execution.
- Soniqo's Apache-2.0 speech-android repository is a concrete third-party FunctionGemma/LiteRT-LM Android reference; its S23 Ultra metrics are not guaranteed on the base S23.


## Free AI backend and consumer-chatbot integration research — 2026-12-17

A dedicated current-source research report has been added: [Free AI Backends and Chatbot Interoperability](FREE_AI_BACKENDS_AND_CHATBOT_INTEROP_RESEARCH_2026-12-17.md).

Key conclusions:
- The consumer Gemini and ChatGPT apps do not expose a supported, unlimited free background inference API to third-party apps. Do not automate private app UIs, scrape sessions or reverse-engineer endpoints.
- Gemini Nano via ML Kit/AICore is the preferred keyless local path only when the device runtime reports support. The owner test handset is Galaxy S23 class / SM-S911U1; do not assume Nano support based on Galaxy AI app features.
- LiteRT-LM remains the dependable offline/open-weight fallback, with optional owner-approved model downloads and manual tool proposals only.
- Firebase AI Logic with Gemini Developer API on Spark is the best official cloud Gemini candidate that avoids putting a Gemini API key in the APK. It still requires a NOUS-owned Firebase project, production App Check, cloud-egress consent and strict no-billing guardrails.
- OpenRouter free variants and Cloudflare Workers AI have limited free allowances but require account/service setup and quota enforcement. Hugging Face currently documents no included inference credits for Free users.
- ChatGPT subscription and OpenAI API billing are separate; no free ChatGPT API route is included.
- ADK Kotlin is a candidate for an isolated adapter evaluation, not a replacement for NOUS's registry, executor or provider abstractions.
- Android AppFunctions supports the inbound Gemini/system-assistant → NOUS direction when Connected Apps requirements are met. Cross-app invocation by ordinary NOUS processes remains privilege-restricted.

No provider, cloud account, key, billing, permission or background service was enabled by this research. Follow the new report's staged implementation plan and preserve the owner approval gates.


## Comparative agent-framework scan — 2026-12-17

Reviewed PalmClaw, Kiora, Jandal AI, Droy, MagicPhone, Mobile Agent and Mobilerun. Useful patterns, source links and maturity/license constraints are in the comparative appendix of [FREE_AI_BACKENDS_AND_CHATBOT_INTEROP_RESEARCH_2026-12-17.md](FREE_AI_BACKENDS_AND_CHATBOT_INTEROP_RESEARCH_2026-12-17.md) and binding [Decision 0001](decisions/0001-interoperable-agent-orchestrator.md).

**Disposition:** research/adapt patterns only. NOUS already owns its provider router, capability catalog, MCP client and AgentToolRegistry/AgentTaskExecutor execution boundary. Do not import a second agent runtime. Evaluate A2A Agent Cards and deterministic macro replay as targeted interoperability/testing improvements. No external dependency adoption is approved.


## Priority additional projects — December 17, 2026

Knotwork (Apache-2.0) is the closest architecture benchmark: local LiteRT-LM, typed graph pipelines, MCP, execution-side approvals, scoped external triggers and FOSS/Full split. Mobile Agent (MIT) has the strongest model catalog/download integrity pattern: SHA-256 + size + min-RAM metadata, WorkManager downloads, verified activation and cached MCP catalog with offline fallback. PokeClaw (Apache-2.0) demonstrates keyless Gemma 4 E2B local phone automation but depends on Accessibility and reports multi-minute cold-starts on Pixel 8 Pro. EdgeCat (Apache-2.0) offers planner → typed DAG → executor → evaluator, deferred skill context and parallel independent steps; its status note is dated May 2026. MCP-Phone-Use is an externally hosted Accessibility/MCP relay and should remain test-harness-only.

Full source links, limits and adoption dispositions are in [FREE_AI_BACKENDS_AND_CHATBOT_INTEROP_RESEARCH_2026-12-17.md](FREE_AI_BACKENDS_AND_CHATBOT_INTEROP_RESEARCH_2026-12-17.md). No external code/dependency is approved; reuse patterns through NOUS-owned interfaces.
