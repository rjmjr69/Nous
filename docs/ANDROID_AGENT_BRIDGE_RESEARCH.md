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

## 2026-12-16 update: zero-key, install-and-use product direction

**Owner decision:** NOUS must be install-and-use with minimal setup. No user should need to create developer accounts, obtain Gemini/OpenAI/OpenRouter keys, paste secrets, choose a model, or configure a provider just to ask ordinary questions. First-run setup should be limited to a short visual introduction and optional, contextual Android permission prompts. Provider discovery, routing, fallback, model lifecycle, and interoperability belong behind the scenes.

### Keyless capability hierarchy

1. **Built-in deterministic capabilities:** work immediately after install and require no AI key. Examples: local notes, app settings, alarms/reminders where allowed, local search/indexing, device status, app navigation and Android intents. Ask for each Android permission only when the owner invokes a capability that needs it.
2. **Preinstalled Android intelligence:** probe Android AICore / Gemini Nano using supported ML Kit APIs. Query actual availability at runtime; do not infer from device brand/model. If available, use on-device inference with no developer API key. If unavailable, fail over without blocking chat. AICore may download/update models and can require network during provisioning; this is not guaranteed offline first-launch.
3. **NOUS-managed local model:** use LiteRT-LM with an optional on-demand model pack. Never bundle hundreds of MB of weights in the base APK. Explain model size/storage and obtain consent before download. The model is optional, not a requirement to install/use NOUS.
4. **Owner-connected remote agent/service:** accept OAuth/account linking, Android system-mediated access, or user-configured MCP/A2A endpoints only when genuinely required. Use least-privilege scopes, encrypted token storage, explicit per-capability consent and clear data-egress labels. Do not ask for raw API keys as default onboarding.
5. **Public no-key remote capability:** allow only legitimate documented public endpoints with known rate limits and data policy. No hidden proxy, shared developer key, credential scraping or assumption of unlimited free inference. Public endpoints are optional and must not receive private owner data by default.

### Google ML Kit GenAI / AICore findings (checked 2026-12-16)

- Official docs expose com.google.mlkit:genai-agent:1.0.0-alpha2, Agent and AgentRunner, with multi-step agentic tool workflows. AgentRunner(agent) obtains the default Generation.getClient(); a configured GenerativeModel can be passed for preview/model selection.
- Documented baseline: Android 14/API 34+ and Kotlin 2.1.20+ for genai-agent; supported device/model availability still applies. Android 17 AppFunctions integration is optional and requires compatible AndroidX AppFunctions (docs show 1.0.0-rc01; release notes say Prompt/Agent APIs integrate with AppFunctions 1.0.0-beta01+).
- Prompt API com.google.mlkit:genai-prompt:1.0.0 is GA for direct on-device generation, while function calling and structured output remain experimental/opt-in in current release notes. Agent API remains alpha; isolate behind an adapter and retain fallback.
- AICore manages model provisioning and hardware execution. Check feature status before invocation; handle AVAILABLE, DOWNLOADABLE, DOWNLOADING and UNAVAILABLE. AICore may be uninitialized immediately after device setup/reset, unsupported on a device or unlocked bootloader, or temporarily unable to resolve/download a model. These conditions must not become generic chat failures.
- Gemini Nano inference is on-device after model provisioning. Provisioning/updates can still require network.
- Do not assume Galaxy S23 eligibility. Device support lists and runtime checkStatus() must decide. Test the owner's exact S23 variant and OS build.
- Recommendation: build optional AndroidAICoreAgentProvider adapter in Full first, guarded by runtime capability probe. No key field or provider setup screen. Keep out of Lite until dependency size/compatibility is measured. Do not add alpha dependency to mainline until isolated compile, APK-size, device availability and chat regression gates pass.

### Kotlin and dependency compatibility

- Current repository build: AGP 9.1.1, Kotlin Compose plugin 2.4.21, KSP 2.3.15 and Gradle 9.3.1.
- Kotlin 2.5.0 was released 2026-12-02. Kotlin's compatibility matrix reports KGP 2.5.0 compatible with Gradle 8.14–9.8.1 and AGP 8.8.2–9.4.1. Project AGP 9.1.1 is within that range, but KSP, Compose compiler plugin, Room/KSP processors, AndroidX AppFunctions and LiteRT-LM must be verified together.
- LiteRT-LM Kotlin API docs warn that versions 0.17.0–0.18.1 carry Kotlin metadata 2.4.0 and require Kotlin 2.3+; 0.16.1 requires Kotlin 2.2+. NOUS uses LiteRT-LM 0.20.1, so verify its published metadata before changing Kotlin.
- Decision: retain Kotlin 2.4.21 for production; create an isolated Kotlin 2.5.0 compatibility experiment with Full/Lite compile, KSP, Compose, unit, lint, R8, SBOM and APK-size gates. Do not combine compiler upgrade with AICore alpha integration.

### Remove API-key onboarding

- Remove API-key setup as a required first-run or chat prerequisite. Preserve backward compatibility for existing users; do not delete or transmit existing secrets.
- Replace provider-first setup with hidden capability resolution. Default path: built-in/local, then eligible preinstalled Android intelligence, then explicitly connected remote capabilities.
- Keep provider diagnostics in an advanced diagnostics surface, not ordinary home.
- Never prompt for an API key when a no-key local route can fulfill the task. If no route exists, explain the specific gap and offer a permission, system capability, optional model download or account connection only when necessary.
- Do not use a shared NOUS cloud key/proxy as a workaround; that creates undisclosed service cost, central secret, privacy risk and operational dependency.
- Free Only remains: no paid inference or metered service unless owner explicitly approves the specific cost.

### Acceptance criteria

1. Fresh install with no provider secrets can open chat and complete supported deterministic tasks.
2. On AICore-supported devices, NOUS detects model availability and answers locally without a developer key.
3. On unsupported devices, chat remains usable through configured local model or truthful capability-gap response; no crash, spinner hang or misleading success.
4. No automatic key, account or provider setup prompt during onboarding.
5. Every remote route discloses destination, data class, account/cost requirements and requires owner approval before owner data leaves device.
6. Revoking permission/disconnecting account removes route from live catalog immediately.
7. Full and Lite remain installable; Lite must not acquire heavy optional AI dependencies or weights.
8. Model download is user-initiated, resumable, storage-aware and removable without losing chat history.
9. No background model initialization or repeated discovery while idle; cache state and refresh on demand, app resume or bounded connectivity events.

### Source links
- https://developer.android.com/ai/gemini-nano
- https://developer.android.com/ai
- https://developers.google.com/ml-kit/genai/agent/android/get-started
- https://developers.google.com/ml-kit/genai/prompt/android/get-started
- https://developers.google.com/ml-kit/release-notes
- https://developer.android.com/ai/appfunctions
- https://kotlinlang.org/docs/gradle-configure-project.html
- https://kotlinlang.org/releases.html
- https://github.com/google-ai-edge/LiteRT-LM/blob/main/docs/api/kotlin/getting_started.md


## Keyless on-device generative AI update — December 16, 2026

The ML Kit GenAI Prompt API 1.0.0 is now Generally Available for direct Gemini Nano model access. It supports custom text generation and streaming through Android AICore without an owner-provided Gemini API key. AICore manages model distribution outside the app, which avoids bundling weights in NOUS. Device support is selective, status must be checked at runtime, inference quotas apply, and interactive GenAI APIs must remain foreground-only. The Galaxy S23 Ultra is absent from the current official direct-model-access support list, so it must not be treated as an available keyless route on that device.

Implementation candidate: `GeminiNanoProvider.kt` on PR #210. See `docs/KEYLESS_AI_AND_KOTLIN_MODERNIZATION.md` for the staged design and Kotlin 2.5.0 compatibility analysis.
