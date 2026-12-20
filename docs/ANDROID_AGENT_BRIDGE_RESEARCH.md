# NOUS Universal Intelligence & Android Agent Bridge

**Date:** 2026-12-12 UTC  
**Workstream:** consolidated Build378 candidate PR #171 (`integration/build377-appfunctions-mcp`)  
**Base:** `main` at `d4e5adbcf14ac20e2be0045ac2134fd35b4acea0`  
**Status:** Research and implementation are consolidated into PR #171. Exact-head CI is being rerun after review fixes; Android 16+ device acceptance and Google's Connected Apps preview enrollment remain separate owner/platform gates.


## Android assistant-role capability probe — 2026-12-17

The diagnostics-only AndroidAgentCapabilityProbe is intentionally read-only: it reports the default-assistant role and the two AppFunctions execution permissions separately. Holding the assistant role is not evidence that Android granted EXECUTE_APP_FUNCTIONS; NOUS must never request the role automatically or treat it as permission to call arbitrary app functions.

A current Full/Lite CI lint run found that RoleManager (API 29) was referenced in the general forContext method even though the call was guarded by an SDK check. The runtime lookup is now isolated in a private @RequiresApi(Q) helper, and the API 28 Robolectric regression test verifies the old-platform path does not report assistant-role availability. This keeps minSdk = 26 intact and avoids class/API access on Android 8–9.

Validation is pending on the new PR #212 head. The previous lint failure is confirmed as a concrete NewApi issue, not a Gradle or Kotlin compiler failure. The process-death workflow is a separate emulator-based gate; it must remain independent and must not be declared passed because lint is fixed.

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

## A2A Agent Card parser — merged to main 2026-12-17

The bounded A2A Agent Card metadata parser and its unit tests were merged in commit `4826a13fee72ac86221b42ac6c851c64f49a6ac3` (PR #231). It accepts only normalized HTTPS URL shapes, constrains the advertised agent endpoint to the same origin, bounds the card and metadata sizes, rejects unsupported protocol versions and duplicate skill IDs, and fingerprints the raw card metadata.

**Security boundary:** the parser does not perform DNS resolution, fetch remote cards, or invoke remote agents. Its hostname check is syntax validation only; it is not proof that a hostname resolves to a public IP. Any future discovery HTTP client must independently resolve and reject private, loopback, link-local, multicast and reserved addresses; defend against DNS rebinding; revalidate every redirect and connection target; enforce response-size/time limits; and preserve same-origin policy. Agent-card descriptions, examples, tags and advertised security schemes remain untrusted metadata, never execution authority or permission grants.

The parser is a foundation only. Remote agent invocation, credential handling, background polling and automatic execution are not implemented by this merge.


## 2026-12-20 interoperability and framework research addendum

Jarvis remains the NOUS product and policy authority. Do not build a parallel protocol when an established standard or Android SDK already covers the requirement.

- MCP Kotlin client 0.16.0 is already present in NOUS; use MCP for external tool/resource/prompt interoperability subject to NOUS's allowlist, auth and approval gates.
- A2A is the remote-agent protocol; evaluate the official A2A Java SDK Android HTTP client rather than inventing task/context semantics.
- AppAuth-Android + Custom Tabs + PKCE is the preferred native OAuth/OIDC path; WebView cookie presence is never identity or authorization.
- Google ADK Kotlin 2.2.0 is the leading workflow-engine candidate for a separate spike. It must remain behind a replaceable adapter and cannot own provider routing, Free Only, owner permissions, approval grants or verification.
- Keep external model costs at zero by default. On-device LiteRT-LM is optional and must pass Full/Lite size, device and battery tests; Gemini Nano is feature-gated; hosted Firebase/cloud models are not assumed free.

Detailed research and the test plan: [Jarvis runtime framework research (2026-12-20)](RESEARCH_JARVIS_RUNTIME_FRAMEWORKS_2026-12-20.md)



## 2026-12-20 research update — frameworks, existing auth and free-first safeguards

The full comparison and source audit are in docs/RESEARCH_JARVIS_RUNTIME_FRAMEWORKS_2026-12-20.md. The leading Android-native framework candidates are Google ADK Kotlin 2.2.0 (PR #247) and JetBrains Koog 1.4.0 (PR #248); Kiora is an architecture reference only because it has no stable release; LangGraph4j is JVM-only; Spring AI Agent is experimental/server-centric. No production framework is selected. Compare both spikes against the current NOUS runtime and choose only if they deliver a measurable net benefit.

Source audit confirms NOUS already has SecureKeyVault (Tink AES-256-GCM / Android Keystore), encrypted LinkedProviderAccount storage, ProviderAccountLinker PKCE, AgentJobStore, AgentTaskCheckpointStore and MCP Kotlin client 0.16.0. Do not add a second credential vault or task-recovery authority. PR #246's session registry remains provisional until reconciled with these existing stores.

OpenRouter identity/security findings are tracked in issue #249: preserve the returned user_id as a privacy-preserving account identity hash; correct the misleading Google badge; use exact constant-time OAuth-state comparison; verify the custom callback scheme; preserve existing Free Only/BYOK/zero-price safeguards; confirm free-router alias quota accounting. AppAuth is for standard OIDC providers, not a blind replacement for OpenRouter's provider-specific PKCE key-minting flow.

NOUS remains Jarvis and Free Only remains mandatory. A framework is only a replaceable workflow engine; NOUS retains owner authority, provider routing, Android permissions, allowlisted tools, task-scoped approvals, encrypted persistence, verification and no-replay recovery. No paid model fallback or automatic credit purchase.
