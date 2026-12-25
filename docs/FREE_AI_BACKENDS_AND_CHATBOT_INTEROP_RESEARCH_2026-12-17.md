# NOUS Free AI Backends and Chatbot Interoperability Research

**Research date:** 2026-12-17  
**Repository:** rjmjr69/Nous  
**Target:** Android-first, install-and-use, NOUS remains the only user-facing assistant  
**Decision status:** Research recommendations; no new cloud provider, credential, permission, billing account, or backend is enabled by this document.

## Executive findings

There is no supported way for a third-party Android app to silently use the consumer Gemini or ChatGPT app as an unlimited, free inference API while keeping those apps closed. Consumer app UIs are not provider APIs. UI automation, hidden intents, accessibility scraping, session-cookie reuse, private endpoints, and reverse-engineered app protocols are brittle, privacy-invasive, and may violate service terms. They must not be used as NOUS provider adapters.

There are, however, legitimate ways to achieve most of the desired experience:

1. **Gemini Nano via Android AICore / ML Kit GenAI** — local, no API key, no Gemini app launch, no per-request cloud charge, but device/model/region/runtime availability is controlled by Google and per-app battery/inference quotas apply.
2. **LiteRT-LM with open-weight models** — local, offline, no provider account or API key, and already present in the NOUS architecture. Model weights must remain optional, owner-initiated and separately stored.
3. **Firebase AI Logic with Gemini Developer API** — official cloud Gemini from the Android app through Google's managed proxy, without putting a Gemini API key in the APK or asking the end user to install one. A developer-owned Firebase project and App Check configuration are still required. The Gemini Developer API has a limited no-cost Spark tier; this is not unlimited or guaranteed permanent.
4. **Optional free hosted inference** — OpenRouter free models and Cloudflare Workers AI have published free allowances, but both require account-level setup/authorization, are quota-limited and require a secure service boundary. They should be optional fallbacks, not the default install experience.
5. **Remote local model hosts** — Ollama, llama.cpp, LM Studio and Open WebUI can expose OpenAI-compatible endpoints on a trusted local network. This makes a separate PC/home server a model resource for NOUS without paying a cloud API, but requires that host to be running and securely paired.
6. **Android AppFunctions / Connected Apps** — the supported direction for Gemini/system agents to call selected NOUS capabilities. It does not give an ordinary third-party NOUS app unrestricted access to every other app's functions.
7. **ChatGPT** — a ChatGPT subscription does not include API usage. OpenAI's API is billed separately. There is no supported free endpoint that lets NOUS silently submit prompts to the consumer ChatGPT app/account.

The practical design is a **NOUS-owned provider broker**: choose a local or cloud model through a single interface, retain task context and policy inside NOUS, and route only the minimum necessary prompt to a provider. Providers may propose answers or tool calls; only the existing NOUS registry and owner approval policy can authorize actions.

## Findings by integration path

### A. Gemini Nano / Android AICore — first-choice local adapter when available

**Official surface:** ML Kit GenAI Prompt API and the direct Gemini Nano access documented by Android Developers. Gemini Nano runs inside Android's AICore system service. ML Kit provides text generation, multimodal input on supported combinations, streaming, system instructions and multi-turn conversation management. Input, inference and output stay on device. The system service manages model availability, updates, hardware acceleration and app quotas.

**Advantages**
- No user-created Gemini API key.
- No Gemini app needs to be opened.
- No network required for inference once the system model is available.
- No per-token cloud charge.
- Small NOUS APK impact compared with bundling a full model; the model is managed by AICore.
- Natural fit for private, short requests, classification, summarization and local tool proposals.

**Constraints**
- Not every Android device, region, account, model release or API feature is eligible.
- AICore may report unavailable, downloadable, downloading, unsupported or busy states; NOUS must probe at runtime and explain them.
- AICore applies per-app inference/battery quotas. Respect retryDelay and backoff; do not loop or continuously poll.
- Function calling/tool use depends on the specific Gemini Nano model and feature availability; do not assume a basic Prompt API model can drive tools.
- Different Nano versions can produce different output for the same prompt; use an evaluation set and capability/version telemetry.

**Owner device note:** the project device record identifies the test handset as Galaxy S23 class / SM-S911U1 / Snapdragon 8 Gen 2 (SM8550). The current NOUS research record states the published direct Gemini Nano support list does not include this device. Therefore Gemini Nano must remain optional and capability-probed; do not make it the only working answer route. The current handset's runtime response is authoritative, not the presence of Samsung Galaxy AI features in consumer apps.

**Recommendation:** keep the existing ML Kit adapter in Build380 as a best-effort local route. Add explicit availability diagnostics and a graceful fallback. Do not add AICore model downloads or request new privileged permissions automatically.

### B. LiteRT-LM + open-weight models — primary guaranteed local fallback

Google's LiteRT-LM Kotlin API supports Android/JVM, streaming generation, CPU/GPU/NPU backends, multimodal support and manual/automatic tool calling. It is compatible with models converted for the LiteRT-LM format. The NOUS project already has a LiteRT-LM dependency, local provider lifecycle and optional model download work.

**Advantages**
- No cloud account, API key or per-request charge.
- Offline operation and data locality.
- Full host control over prompt context, model selection, resource limits and tool schemas.
- Can use the existing NOUS registry with manual tool calling: the model proposes a tool call; NOUS validates and dispatches it.
- Models can be replaced without changing the user-facing chat interface.

**Constraints**
- Model files can be hundreds of megabytes or larger; they must not be bundled in the default APK.
- Performance, RAM, thermals, battery, model compatibility and accelerator availability vary by device.
- Model downloads require explicit owner approval, storage preflight, pinned hashes, license review, cancellation and cleanup.
- Small models may be weak at general reasoning. Specialized FunctionGemma is a tool selector, not a general chat model.
- Automatic tool execution must remain disabled; model proposals are untrusted.

**Recommendation:** make local LiteRT-LM the predictable offline fallback, with a tiny optional model tier and a stronger optional model tier. Keep the current FunctionGemma work proposal-only until it passes a NOUS-specific held-out evaluation. Do not auto-download any model.

### C. Firebase AI Logic + Gemini Developer API — best official keyless cloud integration

Firebase AI Logic provides Android Kotlin/Java client SDKs and a Google-managed proxy between the app and Gemini. Its current security design uses Google-managed service authorization rather than embedding a standard Gemini API key in the distributed APK. Firebase App Check is enforced for AI Logic and helps reject unauthorized or tampered clients.

For the Gemini Developer API, a Firebase project can use the no-cost Spark tier without linking a Cloud Billing account. The free tier has limited model/feature availability and quotas; certain models and features require billing. Firebase AI Logic itself is free, but underlying model usage is governed by the selected provider's pricing/tier. Moving the Firebase project to Blaze changes the Gemini Developer API to pay-as-you-go, so NOUS must not silently upgrade or enable billing.

**What this solves**
- NOUS can call Gemini cloud directly from its own chat UI.
- The end user does not need to install Gemini or paste a Gemini API key.
- No Gemini app launch or UI automation is required.
- The developer can secure the endpoint with App Check and optionally use Remote Config/monitoring.

**What it does not solve**
- It still needs a NOUS-owned Firebase project, app registration, configuration, package/signing fingerprints and App Check setup before shipping.
- Cloud requests send prompt data off device; NOUS must disclose this and gate sensitive context.
- The free tier has quotas, model availability can change, and rate limits/capacity errors still need fallback.
- A publicly distributed app must use production App Check attestation, not a debug token.
- It is not an anonymous unlimited Gemini service.

**Recommendation:** run a small isolated integration spike using the existing AiProvider contract and a Firebase Spark project. Keep it disabled until owner approves the project setup, privacy text, App Check production configuration and quota policy. Add a strict zero-billing policy: never link billing or upgrade to Blaze automatically; reject unknown/paid model routes.

### D. OpenRouter free models — optional cloud pool, not default keyless

OpenRouter documents free model variants ending in `:free`. Its current published allowance for those variants is 20 requests/minute and 50 requests/day, with the higher daily limit applying after a qualifying credit purchase. Free models can change, become unavailable or be provider-rate-limited. One OpenRouter API key can access both free and paid routes, so a leaked key can create billing risk.

**Recommendation:** retain only as an optional owner-authorized provider. Store credentials in the encrypted vault, never in source code or the APK. The router must hard-allowlist free model IDs and reject all paid IDs, including provider fallbacks, unless the owner separately enables paid use. Add daily request/token ceilings and display provider, model, quota and data-egress diagnostics. Do not advertise as anonymous or unlimited.

### E. Cerebras Inference — useful one-time developer trial, not a free ongoing provider

Cerebras offers OpenAI-compatible inference endpoints and currently advertises a $5 free trial credit after account creation. The Developer tier is self-serve pay-per-token after the trial; higher limits/priority require adding funds. This is useful for testing a fast hosted open-weight model, but it is not a recurring free quota and requires a Cerebras account/API key.

**Recommendation:** classify Cerebras as `TRIAL_CREDIT`, not `FREE_QUOTA`. Keep it disabled unless the owner explicitly chooses to create an account and authorize a bounded test. Never bundle the key. Do not route to it after the trial balance reaches zero.

### E. Cloudflare Workers AI — potential hosted free-tier fallback

Cloudflare currently documents 10,000 Neurons/day on Workers Free, with model-specific restrictions and paid usage beyond the free allocation. Some larger models have been moved behind Workers Paid. A Cloudflare Worker can act as a controlled broker for model inference and avoid exposing a provider token to the Android APK.

**Recommendation:** keep this as a later experiment, not a first release dependency. It requires a Cloudflare account, a deployed Worker, secrets, rate limiting, abuse controls, model allowlisting and data-retention/privacy review. A shared NOUS-operated public proxy would create abuse and cost exposure; a user-hosted Worker requires additional setup and therefore conflicts with the minimal-setup target.

### F. Hugging Face Inference Providers — not currently a free-user default

The current Hugging Face pricing documentation says Free users receive no included monthly Inference Provider credits; PRO and Team/Enterprise plans receive credits. Older pages and cached material mention a small free credit, so the current pricing page should be treated as authoritative. Do not build a free-tier assumption around it.

### G. ChatGPT / OpenAI

OpenAI's official billing documentation explicitly separates ChatGPT subscription billing from API billing. ChatGPT Free/Plus/Pro access does not provide a free OpenAI API quota for a third-party app. To call OpenAI models programmatically, NOUS would need an API organization/project and separately authorized API billing or applicable promotional credits.

There is no supported general Android API for submitting a prompt to the user's consumer ChatGPT app while it remains closed and reading the private conversation response. Do not scrape the app, reuse browser cookies, call private endpoints, or automate its UI in the background.

**Possible legitimate future paths**
- Optional OpenAI API adapter only after explicit owner approval and a spending cap.
- A user-triggered share/open handoff to ChatGPT when NOUS cannot perform a task; this is a foreground handoff and does not provide an invisible answer callback.
- A remote MCP integration can expose NOUS tools to compatible external clients, but it does not convert a ChatGPT subscription into an API backend.

**Recommendation:** do not promise free ChatGPT inference inside NOUS. Keep the adapter architecture provider-neutral so an OpenAI API route can be added later without changing chat UX, but default it OFF and paid-use blocked.

### H. Local network AI hosts: Ollama, llama.cpp, LM Studio and Open WebUI

Ollama and llama.cpp provide local model serving; LM Studio offers a desktop local server with an OpenAI-compatible API; Open WebUI can aggregate local and cloud model endpoints and agents. Open WebUI supports Ollama, OpenAI-compatible endpoints, Open Responses and agent connections. It can connect to an LM Studio server such as its local `/v1` endpoint.

**Use case:** a home PC or trusted server runs a larger model than the phone can handle. NOUS remains the Android front end and calls the paired host over the local network. This is not free compute magically supplied by the phone: the PC must be on and have sufficient RAM/GPU.

**Security requirements**
- Pair explicitly from NOUS; do not scan arbitrary LAN devices automatically.
- Require owner confirmation of the exact host and endpoint.
- Prefer TLS and per-device authentication; never expose an unauthenticated Ollama/LM Studio port to the public internet.
- Validate endpoint IP/range and revalidate after network changes; local-network endpoints need a separate explicit LAN policy rather than weakening public remote SSRF protections.
- Send only the minimum prompt context. Keep local host credentials separate from cloud-provider credentials.
- Health-check on demand, not continuously; disconnect on owner lock or revocation.

**Recommendation:** add a later optional “Paired local AI host” capability using the existing provider abstraction and strict private-LAN policy. Do not bundle Open WebUI, Ollama or a desktop runtime into the Android APK.

### I. Google ADK Kotlin — useful optional agent adapter, not a replacement architecture

Google's ADK Kotlin project documents a common agent API with backends for LiteRT-LM (local open models), ML Kit (Gemini Nano) and Firebase AI (cloud Gemini). The repository describes on-device backends with no API key/network at inference time and tool support; the Firebase backend provides cloud Gemini. Some ML Kit tool/function calling depends on Gemini Nano 4 and the relevant feature being available, and the project is still beta/pre-release.

**Recommendation:** evaluate ADK Kotlin in a throwaway/isolated POC, comparing its dependency graph, DEX size, API compatibility, tool-call reliability, cancellation and memory against the existing NOUS planner/executor. Do not adopt a second agent runtime merely to call models. If used, adapt its model backends behind NOUS's AiProvider interface and send every tool proposal through AgentToolRegistry. NOUS remains the authorization authority.

### J. Android AppFunctions, default assistant role and Samsung

**AppFunctions:** Android 16+ lets apps expose typed functions to authorized system assistants such as Gemini. Google Connected Apps preview enrollment and app submission/tester linking are required for Gemini to access a published connected app. Conversely, an ordinary app cannot assume it can call functions from other apps: cross-package execution requires the privileged `EXECUTE_APP_FUNCTIONS` permission granted to authorized system assistants. NOUS must not request hidden/system privileges or infer access from merely holding the assistant role.

**Default assistant role:** Android exposes `ROLE_ASSISTANT` and `VoiceInteractionService` / `ACTION_ASSIST` contracts. NOUS could eventually become the user's selected system assistant, making NOUS the front-facing assistant from system entry points. This is a user-selected OS role, not a way to access Gemini's internal model. It carries sensitive role implications and should be an optional owner-controlled feature only after a dedicated privacy/permission review. It does not grant NOUS privileged AppFunctions access.

**Samsung:** Galaxy AI/Bixby consumer features do not establish a public third-party API for arbitrary prompts to Samsung's internal assistant model. SmartThings is a documented service API for device capabilities, but it is a separate integration with OAuth/service setup and should remain optional. Do not reverse-engineer Bixby/Galaxy AI private interfaces.

## Recommended NOUS routing architecture

### One interface, multiple providers

Keep the current `AiProvider` abstraction and extend its provider capability metadata rather than introducing another chat framework.

Proposed route preference:
1. A supported, available Gemini Nano/AICore route for short private local tasks.
2. An explicitly installed/approved LiteRT-LM local model for offline/private work or when AICore is unavailable.
3. Firebase AI Logic Gemini cloud on the Spark no-cost tier, only after developer setup and owner consent to cloud egress.
4. Owner-enabled OpenRouter free models, with a strict free-model allowlist and hard quota.
5. Owner-paired local-network host (Ollama/LM Studio/llama.cpp) when explicitly selected or preferred.
6. Optional future paid API route only after a separate explicit owner approval; never as silent fallback.

This ordering is policy-sensitive, not a claim that every route is always present. Provider selection must first evaluate sensitivity, network state, actual runtime availability, quota, user preference and required quality. A local model may be preferred over a cloud model even if it scores lower.

### Provider capability descriptor additions

Each provider should report:
- `availability`: available / unsupported / downloading / offline / quota-exhausted / needs-owner-setup / needs-owner-consent / unhealthy.
- `execution_location`: on-device / paired-LAN / cloud.
- `credential_mode`: none / app-attested-managed / owner-vault / paired-host.
- `cost_class`: zero-local / free-quota / paid / unknown.
- `data_egress`: none / local-network / provider-cloud.
- `supports_streaming`, `supports_multimodal`, `supports_tools`, `supports_multi_turn`.
- `model_identity`, `model_version`, `runtime_version`, `quota_window`, `last_health_check`.
- `max_context`, `max_output`, `timeout`, `concurrency_limit`, and cancellation behavior.

Unknown values must fail closed for cost, data egress and tool execution. Provider health must be checked on demand or after a failure; do not poll every provider in the background.

### Prompt/data policy

- Classify each request as public, ordinary personal, sensitive or secret.
- Default to local inference for sensitive/secret prompts.
- Do not forward private conversation history, files, credentials, contacts, messages, location or account data to cloud providers unless the owner explicitly approves the specific data transfer.
- Send only the bounded context required for the task; provider-specific context adapters must not share another provider's tokens.
- Make the provider/model and data-egress destination visible in diagnostics and optionally as a compact attribution under the answer.
- Never tell the user an answer came from Gemini/ChatGPT unless the selected provider and returned metadata prove it.

### Tool calling and task authority

- All model-generated tool calls remain proposals.
- Keep LiteRT-LM automatic tool execution disabled.
- Validate the exact tool name, schema, arguments, risk, capability availability, owner session and consent at the final dispatch boundary.
- Route approved execution through `AgentToolRegistry` / `AgentTaskExecutor`; never let ADK, MCP, A2A, Firebase or a model call Android handlers directly.
- Bound agent turns, tool rounds, tokens, bytes, time, memory and retries. Cancellation must prevent replay and duplicate side effects.
- Verify results independently before NOUS reports task completion.

## Implementation plan

### Stage 0 — no-new-dependency audit (now)
- Preserve current Gemini Nano, LiteRT-LM, ProviderCatalog and unified capability catalog work in PR #210.
- Confirm the actual handset AICore availability via ML Kit runtime diagnostics; do not assume the consumer Gemini app implies Gemini Nano availability.
- Keep FunctionGemma (#211) as proposal-only.
- Keep Android AppFunctions probe (#212) diagnostics-only; no privileged permission request.
- Add a provider capability matrix and explicit cloud-egress display to diagnostics.

### Stage 1 — Firebase AI Logic proof of concept (recommended next cloud task)
- Create/identify a developer-owned Firebase project on Spark, select Gemini Developer API and register the exact Android application.
- Configure production App Check and app-signing fingerprints; never ship debug tokens.
- Add the Firebase AI Logic Android SDK behind a new optional provider module and existing AiProvider contract.
- Add hard guardrails preventing Blaze/billing activation and rejecting paid models/unknown costs.
- Test quotas, rate-limit errors, outage, cancellation, streaming, prompt minimization, app attestation failure and offline fallback.
- Do not merge or enable by default until owner approves the Firebase project, privacy wording, exact free-tier limits and data-egress behavior.

### Stage 2 — local host pairing POC
- Implement owner-triggered QR/manual pairing for one trusted Ollama or LM Studio endpoint.
- Add a separate local-network endpoint policy with explicit IP/port allowlisting, TLS/auth support and no public-internet exposure.
- Test host offline, IP change, router guest network, owner lock, credential revocation and oversized responses.
- Keep disabled by default until device acceptance.

### Stage 3 — optional cloud free pool
- Prototype OpenRouter free and Cloudflare Workers AI separately; no combined “free” abstraction that obscures provider terms/limits.
- Store all owner credentials in encrypted vault; no API key in APK/source.
- Enforce free model allowlist, daily ceilings, cost=zero verification and fail-closed fallback. Unknown or changed model price blocks route.
- Prefer a user-owned key/worker over a shared NOUS proxy unless NOUS has an abuse-resistant, privacy-reviewed and cost-bounded hosted service.

### Stage 4 — assistant role and inbound/outbound Android interoperability
- Finish the current AppFunctions/Connected Apps preview work for Gemini → NOUS.
- Keep a separate diagnostics test for whether the owner device grants any cross-app AppFunctions permission; do not request privileged permissions.
- Evaluate optional `ROLE_ASSISTANT` / VoiceInteractionService implementation as a user-selected front-door experience, not as a Gemini API bridge.
- Use documented intents/deep links for foreground handoff when a target app offers no supported backend interface.

### Stage 5 — ADK Kotlin evaluation
- Compare ADK Kotlin against the current provider and planner architecture using a separate benchmark app/module.
- Test LiteRT-LM, ML Kit and Firebase backends independently; record dependency/DEX/R8 size, startup, cold/warm latency, memory, battery, tool-call accuracy, cancellation and security.
- Adopt only a thin adapter if it materially improves a capability without duplicating the existing task executor.

## Explicit non-goals

- No hidden automation of Gemini or ChatGPT app UIs.
- No accessibility scraping, private endpoint reverse engineering, cookie/session reuse or account impersonation.
- No embedded shared API keys, provider tokens or global credentials in APK/source.
- No silent paid route, automatic billing upgrade, hidden overage or unlimited-free claims.
- No background polling/resident agent swarm.
- No model- or agent-controlled permissions, tool registration, provider policy or owner approval.
- No requirement that Gemini Nano work on every Android handset.

## Research sources (official/primary)

- Android Gemini Nano: https://developer.android.com/ai/gemini-nano
- ML Kit GenAI overview, capabilities, quotas and streaming: https://developers.google.com/ml-kit/genai/
- Firebase AI Logic overview: https://firebase.google.com/docs/ai-logic
- Firebase AI Logic Android setup: https://firebase.google.com/docs/ai-logic/get-started
- Firebase AI Logic pricing and Spark/Blaze rules: https://firebase.google.com/docs/ai-logic/pricing
- Firebase AI Logic security / managed authorization and App Check: https://firebase.google.com/docs/ai-logic/faq-and-troubleshooting
- Firebase App Check: https://firebase.google.com/docs/ai-logic/app-check
- Firebase hybrid Android on-device/cloud setup: https://firebase.google.com/docs/ai-logic/hybrid/android/get-started
- LiteRT-LM Android Kotlin API: https://developers.google.com/edge/litert-lm/android
- LiteRT-LM Kotlin tool calling: https://github.com/google-ai-edge/LiteRT-LM/blob/main/docs/api/kotlin/getting_started.md
- Google ADK Kotlin: https://github.com/google/adk-kotlin
- Android AppFunctions: https://developer.android.com/ai/appfunctions
- Android AppFunctionManager permissions: https://developer.android.com/reference/android/app/appfunctions/AppFunctionManager
- Android assistant role: https://developer.android.com/reference/android/app/role/RoleManager
- Android VoiceInteractionService: https://developer.android.com/reference/android/service/voice/VoiceInteractionService
- OpenAI ChatGPT/API billing separation: https://help.openai.com/en/articles/9039756-managing-billing-for-chatgpt-and-the-api-platform
- OpenAI API pricing: https://openai.com/api/pricing/
- OpenRouter free models and limits: https://openrouter.ai/collections/free-models/
- Cerebras Inference pricing and trial credit: https://www.cerebras.ai/pricing
- Cloudflare Workers AI pricing: https://developers.cloudflare.com/workers-ai/platform/pricing/
- Hugging Face Inference Providers pricing: https://huggingface.co/docs/inference-providers/main/pricing
- Open WebUI provider connections: https://docs.openwebui.com/getting-started/quick-start/connect-a-provider/
- Open WebUI + LM Studio: https://docs.openwebui.com/alternatives/lm-studio/
- Open WebUI + Ollama: https://docs.openwebui.com/alternatives/ollama/

## Change and validation record

- 2026-12-17: Research authored on the Build380 integration branch. Documentation only. No runtime provider, Firebase project, API key, account, paid billing, permission, background service or network endpoint was enabled. Exact-head CI must rerun because repository documentation changed.


---

## Comparative project scan — current open-source Android agent work (2026-12-17)

These are research inputs, not approved dependencies.

### PalmClaw — https://github.com/ModalityDance/PalmClaw
Native Kotlin/Compose Android agent with on-device sessions, memory, skills, typed tools, channels, schedules and MCP. Its architecture document (https://github.com/ModalityDance/PalmClaw/blob/main/docs/engineering/architecture.md) clearly separates composition, UI, runtime, agent and tool layers. Valuable patterns: one event/runtime loop, typed device tools, explicit execution boundaries, confirmations and traces. Normal setup requires a user-configured provider API key; no free hosted inference is bundled. License is AGPL-3.0 with a commercial alternative. Study architecture/tests; do not import code without a license decision.

### Kiora — https://github.com/qhvssonic/kiora
Experimental Kotlin/JVM agent core with LiteRT-LM/MNN adapters, local tools, persistent sessions and Agent2Agent collaboration. Its useful ideas are modular platform adapters, A2A Agent Cards, argument validation, authorization, cancellation, bounded execution and effect verification. It describes itself as experimental and uses local Maven publishing for SDK snapshots. Evaluate A2A patterns against NOUS MCP/catalog abstractions; no dependency yet.

### Jandal AI — https://github.com/NickMonrad/kernel-ai-assistant
Local-first Android assistant using Gemma through LiteRT/LiteRT-LM, deterministic quick-intent routing, Room and vector/semantic memory, and native Kotlin skills. Useful patterns: deterministic fast paths and local semantic retrieval. Compare with existing NOUS providers/storage before adding any second vector database.

### Droy — https://github.com/moonoops/Droy
Phone-resident Android assistant separating companion chat from task execution, with selectable model services. Useful task UX and continuity ideas; preserve NOUS's simpler single-chat/progressive-disclosure interface rather than adopting multiple companion personas.

### MagicPhone — https://github.com/fazakis/magicphone
Android accessibility-based app control with user-selected application scopes, approvals, deterministic practice mode and optional MCP. Useful ideas: deterministic test mode, typed scripts, scoped approvals and action audit. Accessibility UI automation is brittle/high privilege; NOUS must prefer native intents, AppFunctions and scoped Android APIs, and never copy a blanket Allow All model.

### Mobile Agent — https://mobile-agent.vercel.app/docs/getting-started/introduction
Documentation describes local SQLite sessions/memory/skills, LiteRT-LM, optional cloud providers, MCP servers, workspace tools and scheduled work. Treat as a capability checklist only until source repository, license, build reproducibility, security and release maturity are verified.

### Mobilerun (formerly DroidRun) — https://github.com/droidrun/mobilerun
MIT-licensed Python framework for Android/iOS local/cloud phone control through MCP, with recordings, deterministic macros, credential references and reusable skills. Useful patterns: before/after evidence, record/replay and secrets-by-reference. Hosted cloud phones use credits/prepaid usage; it is not a free default and is primarily an external automation harness.

### Cross-project conclusions
- Strong convergence: local-first sessions/memory, provider adapters, typed tool schemas, explicit execution boundaries, MCP, durable task state, cancellation and result traces.
- NOUS already owns the critical trust boundary through its capability catalog and AgentToolRegistry/AgentTaskExecutor. Preserve that differentiator instead of importing a competing agent loop.
- Next targeted evaluations: A2A Agent Cards as a complement to MCP; deterministic macros for repeatable device acceptance; richer model capability/availability metadata; local semantic retrieval only if current search/storage shows a measurable gap.
- No third-party runtime dependency is approved by this scan. Check license, maintenance, security, artifact provenance, device performance and overlap before adoption.


## Priority additional projects discovered — 2026-12-17

### Knotwork — closest architecture benchmark for NOUS
- Repository: https://github.com/alexeyw/knotwork
- F-Droid: https://f-droid.org/en/packages/app.knotwork.android/
- Apache-2.0; version 0.15.0 is published in F-Droid (November 2026). Android 14+, about 2 GB free RAM for inference.
- Local-first LiteRT-LM, optional user-configured cloud providers, MCP tools, typed editable pipeline graph (14 node types), tool risk levels, execution-side allowlists and explicit confirmation for sensitive/destructive actions—including when triggered in background. Supports triggers, share target, Quick Settings and Tasker/MacroDroid entry points, with the external automation contract opt-in and pipeline-scoped.
- Why it matters: this validates an internal typed execution graph, local/cloud routing, MCP, persistent memory, event triggers and consent-first approvals as a cohesive Android design. It also reinforces that AppFunctions exposure is possible while outbound AppFunctions privileges remain restricted for ordinary apps.
- NOUS action: benchmark its graph schema, execution-time allowlist enforcement, background approval notification, run trace and FOSS/Full flavor split. Keep NOUS's simpler chat as the front end; do not replace it with a drag-and-drop builder or copy its entire pipeline engine.

### PokeClaw / PocketClaw — keyless local phone-agent proof
- Repository: https://github.com/agents-io/PokeClaw
- Apache-2.0; current repository describes a local-first Android prototype using Gemma 4 E2B and LiteRT-LM native tool calling. Local mode needs no account or API key; cloud mode is optional and uses provider credentials.
- Uses generic screen/gesture/app tools plus reusable skill recipes. Its README reports local CPU/GPU testing on Pixel 8 Pro; short quick-task cold starts average roughly 2.5 minutes, demonstrating real local capability but also the latency and hardware trade-offs of small phone models.
- Risk/limit: phone operation relies on accessibility/UI control and includes potentially persistent auto-reply/monitoring workflows. These are not automatically safe or appropriate for NOUS; no broad accessibility scope or background monitoring is approved.
- NOUS action: study the local model bootstrap, generic tool + skill approach, explicit model mode and device QA evidence. Benchmark its Gemma 4 E2B on target hardware only if model/license/runtime compatibility and thermal limits are verified; keep NOUS's native APIs/AppFunctions ahead of screen automation.

### EdgeCat — planner/executor/evaluator around LiteRT-LM
- Repository: https://github.com/blayer/EdgeCat
- Apache-2.0, built on Google AI Edge Gallery. Its documented status is dated 2026-05-01, so current maintenance/activity must be checked before adoption.
- Offline Android/iOS agent using a planner that emits typed DAG execution plans, native tools, WebView JS skills and LLM-only skills. It defers long skill descriptions until needed, routes simple chat through deterministic fast paths, batches independent actions in parallel, serializes model conversations, and verifies outcomes with a self-evaluator that requires quoted evidence.
- NOUS action: high-value pattern review for compact tool catalogs, DAG execution, parallel independent read-only actions, deterministic chat fast paths and evidence-based completion. Reuse existing NOUS task executor; do not create a second planner/executor.

### MCP-Phone-Use — external phone-control bridge
- Repository: https://github.com/nic01asFr/MCP-Phone-Use
- Self-hosted MCP relay with a ready-to-install Android client. Exposes UI tree, screenshot and tap/swipe/type/launch actions to an external assistant.
- Requires a separately hosted public HTTPS relay and uses Accessibility. This adds a network trust boundary and high-privilege UI access; it is not a no-setup, on-device inference solution.
- NOUS action: optional lab/test harness only. If evaluated, isolate on a trusted endpoint, authenticate, use TLS, disclose screen/data egress, restrict allowed actions and require owner approval. Native NOUS APIs remain preferred.

### Mobile Agent — precise model-download/catalog patterns
- Source: https://github.com/TecnicalBot/mobile-agent
- Documentation: https://mobile-agent.vercel.app/docs/getting-started/introduction
- MIT-licensed local-first Android agent. Local runtime, memory, skills, tools, workspace and SQLite store live in-app; on-device LiteRT-LM models are catalogued with exact SHA-256, size and minimum RAM metadata, downloaded with WorkManager and verified before loading. It also exposes a remote MCP-server catalog with a bundled offline fallback and 30-minute cache. Cloud providers remain optional BYOK; no proxy is used.
- NOUS action: adopt the model-catalog integrity pattern (immutable version, URL, byte size, SHA-256, min RAM, license, runtime compatibility), download through WorkManager, verify before activation, preserve cancellation/resume state and bundled offline fallback. Do not adopt its BYOK cloud model as the NOUS default.

### Revised project ranking for NOUS research
1. **Knotwork** — closest end-to-end architecture reference for local-first Android + MCP + typed pipeline + confirmation.
2. **Mobile Agent** — strongest model catalog/download integrity and local workspace/skills reference.
3. **PokeClaw** — practical proof that a keyless on-device model can perform phone tasks; measure latency and accessibility risk.
4. **EdgeCat** — strong planner/evaluator and skill-budgeting patterns, but verify maintenance because its status note is older.
5. **PalmClaw / Kiora** — native runtime and A2A collaboration patterns; both add valuable architectural evidence but carry AGPL / experimental maturity considerations respectively.
6. **Mobilerun / MCP-Phone-Use / MagicPhone** — external automation harnesses, not core NOUS runtime dependencies.
7. **Droy** — useful product/task UX study, but AGPL-3.0, API-key setup and broad UI automation make it a lower-priority code reference.

No code import or third-party runtime dependency is approved by this scan. Any adoption must pass license review, source/maintenance verification, security review, Android permission review, Full/Lite APK-size impact, device performance and exact-head CI.


## OpenAI agent architecture research — December 17, 2026

Added OPENAI_ANDROID_AGENT_ARCHITECTURE_RESEARCH_2026-12-17.md. Official OpenAI developer docs recommend Responses for new agent integrations and document multi-turn context, typed function calls, remote MCP and multimodal input. The Java SDK exists, but the official SDK index does not list a dedicated Android/Kotlin SDK; do not assume Java SDK equals Android support. Agents SDK is documented for TypeScript/Python. Realtime client sessions use short-lived server-issued ephemeral credentials. Apps SDK apps run inside ChatGPT and are not an embeddable consumer ChatGPT engine for NOUS. API access requires separate API credentials/billing; no keyless/free consumer-app passthrough exists.

Adopt provider-neutral patterns only: typed tool-call items/results, explicit handoffs, server-side guardrails, durable trace/evaluation and owner authorization. NOUS remains the execution authority.
