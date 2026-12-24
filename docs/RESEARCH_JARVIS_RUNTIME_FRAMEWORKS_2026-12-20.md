# NOUS Jarvis Runtime Framework Research — 2026-12-20

**Status:** Research baseline and evaluation plan; no production framework selected.  
**Priority:** Free-first, Android-native, provider-neutral, preserve the Jarvis product direction.  
**Owner direction:** Research and test established frameworks before building replacements. A new framework is allowed if evidence shows it is needed; it must not displace NOUS's product identity or trusted execution boundary.

## Executive conclusion

NOUS should remain **Jarvis**: the owner-facing assistant, planner, capability broker, policy authority, model router, tool registry, verification layer, memory policy, UI and audit trail.

The research changes the implementation question from “should we write a new agent framework?” to:

> Can NOUS adopt an existing Kotlin-native agent/workflow engine behind a small adapter, while retaining all NOUS authority and provider freedom?

The strongest current candidate is **Google ADK for Kotlin 2.2.0** (Apache-2.0, released 2026-12-18). It is Kotlin-native and designed for JVM/Android. It provides graph workflows, typed nodes, agent delegation modes, retries/timeouts, pause/resume for human input, streaming, tool integration, session APIs and an Android Room-backed session implementation. Its OpenAI-compatible Chat Completions model is available on Android, so it is not limited to Gemini. It is a serious candidate, not yet an approved production dependency.

Recommended architecture is **Jarvis outside, framework inside**:
- Jarvis owns intent, policy, provider routing, permissions, approvals, tool allowlists, verification, memory governance, privacy and user experience.
- ADK may execute deterministic workflow graphs, coordinate subagents, stream events and manage non-authoritative workflow state.
- MCP remains the standard tool/context integration boundary; NOUS already has the official Kotlin MCP client dependency.
- A2A is the remote-agent discovery/delegation boundary. The official A2A Java SDK documents an Android HTTP client for API 24+, including SSE.
- OAuth/OIDC identity should use native-app browser flows (AppAuth/Custom Tabs + PKCE) or a provider's supported native sign-in. Do not use WebView cookies or device fingerprinting as identity.
- NOUS's existing OwnerAccessController, AgentToolRegistry, ExecutionPolicy, AgentJobStore, task checkpoints, SecureKeyVault, provider router and verification remain authoritative.

No framework migration is authorized by this research alone. First run a separate compatibility and behavior spike; compare against the current engine and retain the better option.

## 1. Product invariants: framework must not redefine Jarvis

1. **Jarvis identity:** a universal assistant that finds the best legitimate capability on-device or online, asks for permission when needed, acts, verifies and explains what happened.
2. **Free-first:** no paid model/API/agent route unless the owner explicitly authorizes that exact cost. Free Only is a hard execution policy, not a prompt instruction.
3. **Provider-neutral routing:** NOUS chooses providers/models through its own router and quota/cost/fallback rules. The workflow engine cannot silently pick a paid model or bypass provider policy.
4. **Owner authority:** model output, ADK events, MCP server instructions, A2A agent messages, web pages and browser state are untrusted data. None can create or grant authority.
5. **Android capability resolution:** use installed apps, Android system APIs, AppFunctions, MCP services and online services as appropriate. An LLM is not required for deterministic actions.
6. **Least privilege:** tools are explicit, typed, allowlisted and capability-gated. Do not expose arbitrary shell, broad file I/O, arbitrary intents or unrestricted WebView automation to a model.
7. **Approval integrity:** approvals are app-generated, scoped to the exact task/tool/arguments, single-use, expiring and invalidated by owner lock, changed arguments or process recovery. Framework-level human-in-the-loop is a pause mechanism, not the authority store.
8. **Verification:** a completed node, tool return or agent claim is not proof of a completed real-world action. NOUS verifies independently.
9. **Recovery:** persist minimum necessary state; do not replay side effects after process death. Resume only after revalidating owner, capabilities, connection, provider identity, idempotency and fresh approval where needed.
10. **Full/Lite and device coverage:** no large runtime/model dependency in Lite by default. The Galaxy S23 and lower-capability devices must retain a useful model-independent path.

## 2. Candidate framework and protocol comparison

| Candidate | What it already solves | Fit for NOUS | Main limitations / cautions |
|---|---|---|---|
| **Google ADK Kotlin 2.2.0** | Kotlin/JVM/Android agents, graph workflows, typed function nodes, parallel branches, loops, bounded retries/timeouts, pause/resume, streaming, model abstraction, MCP toolset, Room sessions, AppSearch memory, Android on-device and cloud examples | **Best first Android-native framework to spike.** Kotlin and Android support align with NOUS; Apache-2.0; Android OpenAI-compatible Chat Completions can target compatible providers and local endpoints | New and fast-moving; Google ecosystem influence; do not assume all backends are free; Room session storage is not automatically encrypted; model/tool capabilities differ; exact NOUS dependency compatibility must be validated |
| **Official MCP Kotlin SDK 0.16.0 (already in NOUS)** | Standardized tool/resource/prompt discovery and calls, transports including Streamable HTTP/WebSocket, typed client APIs | Keep as the tool interoperability layer; avoid writing a parallel MCP implementation | MCP is not a full agent planner/workflow engine; remote servers require auth, trust, scope and user-consent controls |
| **A2A Java SDK / Android HTTP client** | Agent Cards, remote task/context IDs, async tasks, SSE progress, agent discovery and cross-framework delegation; Android HTTP client uses HttpURLConnection and is documented for API 24+ | Best protocol boundary for remote-agent delegation without knowing the agent's internals | Remote agent identity/authentication, task retention, billing and service availability remain provider-specific; Android dependency/size/security must be checked at the pinned version |
| **LangGraph** | Mature checkpointing, thread-scoped state, cross-thread stores, recovery and human-in-loop workflows | Strong reference for durable state and orchestration semantics; possible optional remote service | Python/server-centric; not a natural lightweight Android runtime; self-hosting still requires compute and a model |
| **AutoGen** | Agent/team save/load state and multi-agent orchestration | Useful patterns and possible remote specialist runtime | Python-centric, not Android-native; state format and runtime are framework-specific |
| **OpenAI Agents SDK** | Built-in sessions, SQLite persistence, client-managed and server-managed conversation continuity | Useful session contract and persistence patterns; potential optional external service | Python SDK; OpenAI-hosted conversations are provider-specific and not assumed free; do not bind Jarvis memory to it |
| **OpenHands** | Complete coding-agent runtime and persistent developer workflow | Possible external coding-agent service for delegated software work | Requires a host/runtime and model compute; not a lightweight Android in-process framework; self-hosting is free software, not zero-cost compute |
| **AppAuth-Android + Android Credential Manager** | Existing native OAuth/OIDC + PKCE/Custom Tabs; Android credentials/passkeys/federated identity and optional restore credentials | Reuse for identity rather than inventing cookie/fingerprint recognition | Restore Credentials requires a relying-party backend; not necessary for purely local owner unlock |

## 3. ADK Kotlin 2.2.0 — detailed assessment

### Verified capabilities

Official repository and release material establish:
- Apache License 2.0.
- google-adk-kotlin-core is the primary runtime: agents, models, tools, sessions, memory, artifacts and runners.
- Graph workflow DSL composes LLM agents, typed Kotlin functions, tools and nested workflows; supports routes, parallel fan-out/fan-in, joins and loops.
- Per-node timeout/retry policies and requestInput pause/resume for human review.
- AgentMode includes SINGLE_TURN, TASK and CHAT.
- Kotlin coroutines and Flow provide non-blocking event/progress streaming.
- OpenAI-compatible ChatCompletions model implementation is Android/JVM shared and documents streaming, function calling, structured output and compatible endpoints.
- ADK exposes MCP tool integration and an A2A module; however, the checked ADK A2A module source configures JVM only. For Android remote-agent calls, evaluate the official A2A Java Android HTTP client instead.
- Android RoomSessionService persists sessions/events across process death and device reboot.
- Android on-device backends include LiteRT-LM (open models such as Gemma) and ML Kit Gemini Nano; cloud Firebase AI is another backend.
- ADK Kotlin 2.2.0 was published 2026-12-18. Pin the released version; do not use moving main or 2.2.1-SNAPSHOT.

### Free-first assessment

- **ADK code itself:** Apache-2.0, no license fee.
- **LiteRT-LM local inference:** no per-request API fee and no API key after the model is on device. The model file still consumes storage, bandwidth and RAM; model license, quantization, tool-call ability and device performance must be checked individually.
- **ML Kit Gemini Nano:** may require model download/GMS support and is device/feature gated. Function calling is only available on qualifying Gemini Nano versions/features; it must not become the required path or reintroduce the AICore failure on unsupported phones.
- **Firebase AI / hosted APIs:** not assumed free. Firebase AI may require a paid billing plan; route only if an explicit free quota is verified and NOUS Free Only approves it.
- **OpenAI-compatible Chat Completions:** ADK can use a custom endpoint and key provider. This is protocol compatibility, not a guarantee that a provider/model is free or supports reliable tool calling. OpenRouter free models can be evaluated through the existing NOUS router, but only if the selected model supports required function calling and the route remains free.
- **No paid fallback:** a failed free route must return a transparent blocked/unavailable state rather than silently switch to a paid model.

### Compatibility facts to validate against NOUS

Current NOUS main build configuration observed during this research:
- Android minSdk 26, compileSdk 37, Java target 17.
- Android Gradle Plugin 9.1.1; Kotlin Compose plugin 2.4.21; KSP 2.3.15.
- Existing MCP Kotlin client dependency 0.16.0.
- Full-only LiteRT-LM dependency already exists; Lite remains without this runtime.
- Existing OkHttp/Ktor, coroutines, DataStore and Tink dependencies.

ADK Kotlin's source tree currently builds with AGP 9.3.1 and Kotlin 2.3.21, but pins published Kotlin metadata compatibility lower; its Android target uses minSdk 26 and compileSdk 37. This looks plausible, not proven. Exact dependency resolution, compile, D8/R8, Full/Lite APK size, license/SBOM/OSV and runtime tests are mandatory. The ADK Android examples show a Room-backed session and multiple local/cloud models, but they are not proof of compatibility with NOUS's exact dependency graph.

### Critical cautions

1. ADK Android RoomSessionService uses a Room/SQLite database in app-private storage. The reviewed implementation does not itself establish at-rest encryption. Do not store private NOUS prompts, owner facts, tool results or credentials in it unless the database is encrypted and key-managed. Prefer a NOUS SessionService adapter over SecureKeyVault or a separately reviewed encrypted database.
2. ADK EnvironmentToolset includes file I/O and command execution. Do not expose it to production Jarvis without a narrow sandbox and explicit policy; default NOUS tool access must remain allowlisted.
3. ADK requestInput is a workflow pause/resume feature, not a replacement for NOUS's task-scoped, single-use approval grant.
4. ADK agent memory and workflow state must not become a shadow source of truth alongside AgentJobStore and task checkpoints. Define exactly one owner for each state category.
5. ADK may call its configured model directly. If that bypasses the NOUS router, Free Only, quota, fallback, diagnostics or API-key vault, it is not acceptable. First evaluate a NousModel adapter that delegates every generation request to the existing provider router.
6. Model capability mismatch is real: text-only or non-tool models must not be given action tools. Probe capabilities and fail closed before exposing tools.
7. Do not make the ADK dependency part of Lite until size and performance budgets are demonstrated. Test core-only first; add model modules only to Full if necessary.

## 4. Identity and returning-session research

Separate three things:

### A. Local NOUS owner unlock
OwnerAccessController remains the authority on the installed device. An installation-local namespace is only a local storage partition key. It is not a global user identity and must not authorize access by itself.

### B. Optional NOUS account across devices
Android Credential Manager supports passkeys, federated sign-in and Restore Credentials. Restore Credentials can provision a returning app account on a new device, but the documented flow requires a relying-party server. Do not introduce a mandatory NOUS cloud account just to restore local owner state. Keep this optional until a privacy-preserving, free-operated account backend is justified.

### C. External agent provider account
Use provider-supported OAuth/OIDC or official identity endpoints. AppAuth-Android implements OAuth 2.0/OIDC native-app practices, Custom Tabs and PKCE; embedded WebViews are explicitly not supported. Persist AppAuth authorization state only in NOUS's encrypted vault. Validate issuer, audience, subject, expiry, scopes and revocation where supported. Email/display name are labels, not identity keys.

Cookie presence can only be a weak UI hint that a browser may have a prior site session. It is not authentication, account identification or permission. Do not copy cookies out of WebView, inspect Custom Tabs cookie stores, fingerprint devices, or use email/device IDs as a substitute for provider authentication.

## 5. Protocol layering

### MCP — tool/context integration
NOUS already includes io.modelcontextprotocol:kotlin-sdk-client:0.16.0. Keep this as the standardized way to connect eligible MCP servers. For HTTP MCP authorization, follow the applicable current MCP authorization profile: OAuth 2.1, PKCE S256, resource/audience binding, strict token audience validation, no token passthrough, HTTPS, per-client consent and narrow scopes. MCP server prompts/instructions/tool descriptions are untrusted inputs; all tools still pass through NOUS policy and verification.

### A2A — remote agent delegation
Use A2A Agent Cards for capability discovery and A2A Task/Message/Artifact/Context semantics for remote delegation. Store provider identity, remote contextId, taskId, agent-card origin and expiry as untrusted locators/metadata, then revalidate on reconnect. A remote A2A contextId is not a credential. Use the official A2A Java SDK Android HTTP client where compatible; its documented version supports API 24+, no extra HTTP dependency, SSE, 15-second connect / 60-second read timeouts and a 10 MB response cap. Recheck these limits on the pinned SDK version. Do not assume an agent card or task reference grants access.

### OAuth/OIDC — identity and authorization
Use AppAuth-Android for native authorization flows with Custom Tabs and PKCE. Tokens are provider credentials and must be audience-scoped, encrypted at rest, redacted from diagnostics and never passed from one MCP/A2A resource to another. If a provider has no supported API, use its official web sign-in UX but do not claim API-level authenticated resume.

## 6. Existing frameworks: what to reuse, what not to port

- **LangGraph:** adopt its separation of thread checkpoints and cross-thread stores, checkpoint retention/pruning and process recovery patterns. Do not embed its Python runtime into Android.
- **AutoGen:** study save_state/load_state semantics and multi-agent orchestration, but keep the Android runtime Kotlin-native.
- **OpenAI Agents SDK:** study the Session interface, atomic batch append, guarded rollback, SQLite persistence and distinction between client-managed session and provider-managed conversation. Do not bind NOUS history to OpenAI-hosted conversation storage.
- **OpenHands:** treat as an optional remote coding agent / specialist service, not the local Jarvis runtime. It requires a host and model compute even though the software is open source.
- **ADK:** strongest candidate for a local Kotlin workflow runtime, subject to a spike.
- **MCP/A2A/AppAuth/Credential Manager:** standards and SDKs should replace custom protocol implementations where they fit.

## 7. Proposed Jarvis architecture if ADK passes the spike

**NOUS / JARVIS PRODUCT LAYER**
- Chat UI, voice, memory policy, capability discovery, explainability.
- OwnerAccessController, FreeOnlyPolicy, ProviderRouter and diagnostics.

**NOUS TRUSTED CONTROL PLANE (authoritative)**
- Intent/plan validation, tool allowlist, permission resolver.
- Task/step IDs, task-scoped ApprovalGrant and idempotency.
- Tool dispatcher, independent result verification and audit.

**WORKFLOW ENGINE ADAPTER (replaceable)**
- ADK Kotlin Runner / Workflow / Agent nodes.
- Event mapping, cancellation and checkpoint bridge; no authority.

**LOCAL + EXTERNAL INTEROPERABILITY**
- Android APIs/AppFunctions and NOUS tools/local models.
- MCP Kotlin SDK for tools/context.
- A2A Java Android client for remote agents.
- AppAuth/OIDC provider adapters.

**NOUS VERIFICATION + RESULT EXPLANATION**
- Trusted evidence, user-visible progress and source/agent trace.

The workflow engine is replaceable. If ADK fails on size, dependency conflicts, performance or provider-neutrality, NOUS can keep the existing Kotlin executor and reuse the same tool, identity, persistence and protocol boundaries.

## 8. Evaluation spike — gates and tests

Create a separate research branch/PR. Do not change main, Build380, Build391, the GUI branch or existing provider routing while evaluating.

### Phase 0 — dependency/compatibility
- Pin released google-adk-kotlin-core:2.2.0; resolve exact transitive versions.
- Resolve the smallest Android dependency surface (core only first). No Firebase, ML Kit, BigQuery, webserver, Anthropic or other optional module by default.
- Compile with NOUS's current AGP/Kotlin/KSP/JDK/minSdk/compileSdk and current MCP 0.16.0.
- Verify Full and Lite; compare APK and DEX size against baseline. Run R8, lint, unit tests, SBOM, OSV and dependency/license checks.
- If dependency conflict requires upgrading Kotlin/AGP/Compose, quantify risk before changing the app.

### Phase 1 — deterministic workflow
- Build a no-network workflow with typed Kotlin nodes, bounded retries, cancellation, event streaming, branch/join and explicit user-input pause.
- Verify a model cannot skip deterministic nodes, inject arbitrary tools or turn a paused task into an approved task.
- Test invalid routes, timeouts, repeated tool calls and cancellation at each boundary.

### Phase 2 — tool adapter
- Adapt one harmless read-only NOUS tool through an ADK FunctionTool / Toolset.
- Confirm every call still passes through NOUS TrustedToolDispatcher and current owner/capability checks.
- Add a malicious MCP server/tool-description fixture; prove instructions do not expand permissions.
- No EnvironmentToolset, shell or unrestricted filesystem.

### Phase 3 — free model routing
- Implement a NousModel adapter that routes through existing NOUS provider selection and Free Only checks.
- Use a deterministic fake model in CI. Then optionally test a verified free OpenRouter Chat Completions model with function calling; no paid fallback and no owner secrets in request logs.
- Test 429, timeout, malformed tool calls, unsupported tool-call model and provider fallback without crossing into paid routes.
- Compare token usage, latency, streaming, memory and battery/network behavior.

### Phase 4 — persistence and process recovery
- Use a SecureKeyVault-backed SessionService adapter or reviewed encrypted DB; do not assume ADK Room DB is encrypted.
- Keep AgentJobStore as the source of truth for real-world actions and approval grants.
- Force-stop at planning, awaiting approval, before dispatch, during dispatch and after side effect/before verification.
- Prove no duplicate send/write/delete, no approval restoration, and correct recovery to NEEDS_USER_INPUT / owner review.
- Measure database growth and implement retention/pruning.

### Phase 5 — external agent and identity
- Connect a test A2A agent using the official Android HTTP client; validate Agent Card, auth scheme, task state, contextId/taskId, artifacts, SSE and cancellation.
- Add one provider OAuth adapter with AppAuth and PKCE; persist authorization state encrypted.
- Verify disconnect/revoke, expired token, wrong account, wrong audience, expired remote task and unavailable provider.
- Keep external agent spend at zero unless the owner explicitly approves a cost.

### Acceptance gates

ADK can be promoted only if:
- exact-head Full/Lite CI passes;
- no regression to Build380/Build391 behavior or existing tools;
- no paid model/provider path can be invoked under Free Only;
- all side effects remain behind NOUS task-scoped approvals and verification;
- process-death recovery never replays non-idempotent actions;
- S23 and at least one lower-capability Android target retain the model-independent path;
- Full/Lite APK size, cold start, memory, idle battery and network overhead remain within documented budgets;
- encrypted persistence and provider identity pass security review;
- owner approves runtime acceptance after seeing a testable APK.

## 9. Sources and primary references

### Google ADK Kotlin
- [ADK Kotlin repository (Apache-2.0)](https://github.com/google/adk-kotlin)
- [ADK Kotlin 2.2.0 release](https://github.com/google/adk-kotlin/releases/tag/v2.2.0)
- [ADK Kotlin 2.0 announcement and Android architecture](https://developers.googleblog.com/announcing-adk-for-kotlin-20-graph-based-workflows-and-production-ready-agents-for-the-jvm/)
- [ADK Kotlin Android examples](https://github.com/google/adk-kotlin/tree/main/examples/android)
- [ADK Kotlin ChatCompletions source](https://github.com/google/adk-kotlin/blob/v2.2.0/integrations/openai/src/commonJvmAndroidMain/kotlin/com/google/adk/kt/models/openai/ChatCompletions.kt)
- [ADK Kotlin RoomSessionService source](https://github.com/google/adk-kotlin/blob/v2.2.0/core/src/androidMain/kotlin/com/google/adk/kt/sessions/room/RoomSessionService.kt)

### Protocols and identity
- [MCP Kotlin SDK](https://github.com/modelcontextprotocol/kotlin-sdk)
- [MCP authorization specification](https://modelcontextprotocol.org/specification/2026-07-28/basic/authorization/)
- [MCP authorization security considerations](https://modelcontextprotocol.org/specification/2026-07-28/basic/authorization/security-considerations)
- [A2A specification 1.0](https://github.com/a2aproject/A2A/blob/main/docs/specification.md)
- [A2A Java SDK Android HTTP client](https://a2aproject.github.io/a2a-java/1_3_0_Final/extra/http-clients/)
- [AppAuth-Android](https://github.com/openid/AppAuth-Android)
- [Android Credential Manager](https://developer.android.com/identity/credential-manager)
- [Android Restore Credentials](https://developer.android.com/identity/sign-in/restore-credentials)

### Persistence and framework patterns
- [LangGraph persistence](https://docs.langchain.com/oss/python/langgraph/persistence)
- [AutoGen state save/load](https://microsoft.github.io/autogen/stable/user-guide/agentchat-user-guide/tutorial/state.html)
- [OpenAI Agents SDK sessions](https://github.com/openai/openai-agents-python/blob/main/docs/sessions/index.md)
- [OpenAI Agents SDK session persistence contract](https://github.com/openai/openai-agents-python/blob/main/.agents/references/session-persistence.md)

## 10. Current decision

**Proceed with an isolated ADK Kotlin 2.2.0 compatibility spike. Do not migrate Jarvis or merge framework dependencies yet.** Keep NOUS's current engine, Free Only policy, owner authority, tools, task store and app UI intact until the spike proves measurable benefit without regressions.

The earlier PR #246 external-agent identity registry remains a provisional branch candidate. Reconcile it against this layered design before merging or wiring it into the runtime. Prefer AppAuth/Custom Tabs for OAuth identity and the official A2A/MCP SDKs for agent/tool interoperability. The WebView cookie-presence helper must never be used as authentication and should be removed or demoted to a non-authoritative UX hint during follow-up review.



## 11. Broader candidate scan — do not stop at ADK

### JetBrains Koog 1.4.0

Koog is a serious comparison candidate, not dismissed. It is a Kotlin Multiplatform agent framework with an Android source target, graph strategies, model-provider abstractions, persistence features, MCP and A2A integrations. The 1.4.0 release is stable for its core surface, but some interoperability modules/features are marked beta and its future feature roadmap for Android/non-Spring use cases is uncertain. PR #248 tests only the published stable core and a no-model graph construction against the exact NOUS build. If it passes, compare dependency/DEX/APK size, Android target support, runtime behavior and maintenance guarantees against ADK.

### Kiora 0.3.0-SNAPSHOT

Kiora is an unusually relevant Android-first Kotlin research project. Its core separates ModelPort, AgentTool, ToolAuthorizer, ModelRequestPolicy, SessionStore and ToolEffectVerifier; it includes session-tree/branch concepts, task queues, interrupted-action handling and an A2A connector. These patterns overlap with capabilities NOUS is building and are worth learning from. However, the current repository has no stable release or established Maven Central artifact, a very small maintainer/community footprint, and a JSONL session store that is not suitable for private NOUS data without encryption. Study the code and tests; do not add a snapshot dependency to production.

### LangGraph4j 1.9.14

LangGraph4j is a mature MIT-licensed Java 17 graph runtime with checkpoint/saver abstractions and async execution. It may be technically embeddable in a JVM Android app, but it does not provide an Android target and its transitive/runtime footprint must be measured. Keep it as a fallback benchmark if ADK/Koog dependency compatibility or maintenance is poor; do not assume server/JVM compatibility implies Android support.

### Spring AI Agent

Spring AI Agent is an experimental Spring-centric graph/agent project. It may be useful for a remote NOUS worker service but is not the first choice for an in-process Android runtime. Keep server-side frameworks separate from the local Jarvis runtime.

### AgentFlow and similar native experiments

Early C++20/JNI agent runtimes can be interesting for local inference and constrained devices, but the candidate found in this scan has no stable release and a very small project footprint. Native code, ABI coverage, build toolchain, memory and APK-size costs make it a research-only option at present.

### Existing NOUS engine remains a candidate

NOUS already has a Kotlin tool runtime, allowlisted tool registry, provider router, task/job store, checkpoints, approvals, idempotency and verification. A new framework is justified only if it reduces maintenance or adds useful durable graph/subagent capability without duplicating these systems. The baseline to beat is the current NOUS runtime, not an empty application.

## 12. Source audit: reuse existing NOUS identity and persistence

A source-level audit of current main found these existing components:
- SecureKeyVault uses Tink AES-256-GCM and Android Keystore-backed key management.
- LinkedProviderAccount data is already encrypted by the vault.
- ProviderAccountLinker already contains a provider-specific OpenRouter PKCE flow.
- AgentJobStore and AgentTaskCheckpointStore already provide durable owner task/job state and recovery.
- MCP Kotlin client 0.16.0 is already in the app.

Therefore, do not create a second credential vault or second task-recovery authority. Before adopting the new ExternalAgentSessionStore, determine whether provider account identity belongs in the existing encrypted LinkedProviderAccount record and whether remote A2A contextId/taskId belongs in AgentJobRecord/checkpoints. Keep a separate session registry only if a concrete cross-task account/session mapping cannot be represented safely in those existing stores.

### OpenRouter identity findings

OpenRouter's official OAuth PKCE exchange response includes an API key and a user_id. Current NOUS code currently extracts the key but discards user_id, and the MainActivity flow labels the linked OpenRouter account with the Google identity badge. That is not a reliable account-identity record. Preserve the user_id as a privacy-preserving issuer+subject hash; never use the API key itself as identity. Keep the API key encrypted in the existing vault.

The current validateOAuthState implementation trims values and uses ordinary string equality. Replace this with exact constant-time byte comparison and tests for whitespace/case/normalization changes before relying on the flow. The app uses an aetherai:// callback; the current OpenRouter PKCE guide documents HTTPS or localhost callback patterns, so custom-scheme support must be verified with the provider and on Android rather than assumed.

AppAuth-Android is appropriate for standard OAuth/OIDC providers using native-app browser authorization and PKCE. It should not blindly replace OpenRouter's provider-specific PKCE flow, which mints an OpenRouter API key and returns provider-specific data. Keep provider adapters distinct.

Follow-up: [issue #249 — OpenRouter PKCE identity and Free Only hardening](https://github.com/rjmjr69/Nous/issues/249).

## 13. Free-only routing: preserve existing safeguards

NOUS already has meaningful OpenRouter Free Only safeguards: model billing-tier checks, zero-priced provider allowlists, BYOK-disabled confirmation, paid-spend checks and a quota manager for :free model IDs. Preserve these; do not replace them with a framework's model selection defaults.

OpenRouter's live Models API includes the openrouter/free router alias with zero prompt/completion pricing. The official router selects from currently available free models and filters for requested features such as tool calling and structured outputs. Its selected model must be recorded in diagnostics. Specific :free model variants have a 20 RPM / 50 requests per day cap without a credit purchase; the 1,000/day tier requires buying credits, which NOUS must never require or recommend. Failed attempts count toward the cap. Other zero-priced models may have different account/provider limits.

The current NOUS quota reservation path explicitly covers model IDs ending in :free; the openrouter/free router alias is separately classified as zero-priced and relies on provider-side account-rate-limit handling. Confirm the alias's exact daily quota semantics and extend local quota handling if it consumes the same daily allowance. Never rotate to paid models when a free route is unavailable.

## 14. Live implementation status

- PR #246 — encrypted external-agent session metadata foundation, Draft. Process-death/no-replay, docs hygiene and continuity passed on its latest validated head; Full/Lite Android build remains pending. Independent review and owner-device acceptance are not present.
- PR #247 — ADK Kotlin 2.2.0 core-only spike, Draft. Initial test-only import error was corrected; exact-head Full/Lite CI is running. No production migration.
- PR #248 — Koog 1.4.0 stable-core comparison spike, Draft. Docs hygiene passed; exact-head Full/Lite CI is running.
- Issue #249 — OpenRouter PKCE identity and Free Only hardening follow-up.
- Build380 remains protected and installed. No framework PR is merged, and no new APK is being offered as an owner upgrade.

## 15. Updated decision

Continue side-by-side evaluation of ADK and Koog against the current NOUS runtime. Treat Kiora as a high-value architecture reference, LangGraph4j as a JVM fallback benchmark, and Spring AI Agent/OpenHands as remote-service options rather than default Android dependencies. No framework is selected until exact-head CI, dependency and APK/DEX measurements, security review, Free Only tests, process-death tests and device acceptance demonstrate a net benefit.
