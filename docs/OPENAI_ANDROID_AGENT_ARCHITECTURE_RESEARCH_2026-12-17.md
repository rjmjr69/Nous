# OpenAI Agent Architecture Research for NOUS on Android

Research date: 2026-12-17. No OpenAI provider is enabled by this report.

## Executive conclusion
NOUS can adopt useful architectural patterns from OpenAI's current agent stack, but it cannot embed this ChatGPT model or silently borrow the consumer ChatGPT Android app's inference service. The official OpenAI API requires an API credential and API billing is separate from ChatGPT consumer subscriptions. There is no supported free ChatGPT-app backend endpoint for third-party Android clients.

## Responses API
OpenAI recommends Responses for new projects. It represents messages, tool calls and tool outputs as distinct items; supports multi-turn state, multimodal text/image inputs, function calling, web search, file search, code interpreter, computer use and remote MCP. It can run multiple tool calls in an agentic loop.

NOUS mapping:
- Implement only behind the existing provider interface and keep disabled by default.
- Use NOUS conversation storage and task journal as durable source of truth; do not make OpenAI response IDs the only copy of user history.
- Treat model function calls as untrusted proposals. Validate through AgentToolRegistry, exact capability scope, owner unlock, expiry and risk policy.
- Keep authorization and execution in NOUS. The model never grants permission or executes Android actions directly.
- Preserve call IDs/tool-result association and record provider/model/request ID, latency, usage/cost and failure classification.
- Bound streaming/cancellation and partial-output handling. Never auto-replay a tool call after an ambiguous side effect.

## Java SDK and Android boundary
The official OpenAI SDK index includes Java (com.openai:openai-java) and documents Java Responses usage. It does not identify a dedicated Android/Kotlin SDK. Kotlin can interoperate with Java, but Java SDK listing is not proof of Android support, Android lifecycle integration or suitability for a keyless consumer app.

NOUS already has OkHttp infrastructure and a credential-safe HTTP client. A future adapter can use a small tested Responses HTTP transport or evaluate the Java SDK in an isolated canary. Do not introduce a large dependency until minSdk, streaming, TLS, cancellation, R8 and APK-size compatibility are verified.

Never ship a shared OpenAI API key in the APK. A production cloud integration requires a NOUS-owned authenticated backend that issues narrowly scoped short-lived credentials or proxies requests. This creates ongoing provider cost and is not a free-by-default route. No backend, account, key, billing or provider activation is authorized by this research.

## Agents SDK and Agents API
OpenAI's Agents SDK is documented for TypeScript and Python; it provides an agent loop, tool integrations, handoffs and guardrails. The managed Agents API runs a hosted Codex harness and manages sessions, context compaction, multi-agent orchestration, MCP and sandboxing.

NOUS mapping:
- Do not port the Python/TypeScript SDK wholesale into Kotlin.
- Borrow separation of agent definitions, tool contracts, handoffs, guardrails, tracing and evaluation.
- NOUS remains top-level orchestrator because it owns Android permissions, owner identity, encrypted task journal, device state and proof of completion.
- Optional remote specialist agents are subordinate workers returning typed results/proposals to NOUS.

## Realtime API
Realtime supports speech-to-speech, low-latency turn-taking, interruptions and real-time tool use. The documented client flow obtains a short-lived ephemeral secret from an application server, then connects over WebRTC; server connections can use WebSocket.

NOUS mapping:
- Preserve Android native audio capture/playback and permission lifecycle.
- A future Realtime adapter requires server-issued ephemeral credentials; never expose a long-lived secret in the APK.
- Route every tool call through NOUS authorization and task execution.
- Ephemeral-key backend and API use cost money; this is optional and owner-approved only.

## Apps SDK and MCP
OpenAI Apps SDK is built on MCP and lets developers create apps that run inside ChatGPT. It is not a toolkit for embedding ChatGPT UI into NOUS. The transferable part is the MCP contract: explicit tools, resource discovery, typed outputs and permissioned connections.

NOUS mapping:
- Keep existing MCP client/server boundary.
- Consider a scoped NOUS MCP server so ChatGPT or other MCP-capable clients can invoke selected NOUS capabilities with owner permission.
- Do not assume NOUS can call private ChatGPT app functions or consumer app endpoints.

## Adoption sequence
1. Now: adopt Responses-style itemized tool-call transcripts and typed outputs in existing agent bridge with strict proposal validation.
2. Now: standardize traces for task ID, provider/model, request ID, tool proposal, authorization decision, dispatch state, evidence, latency, usage/cost and final verification. Redact secrets and personal content.
3. Now: deterministic evaluation cases for schema mismatch, duplicate calls, parallel proposals, cancellation, timeout, stale context, owner lock, denied permission and ambiguous external outcome.
4. Later: optional OpenAI adapter only after owner approves funded backend and privacy/data-egress policy. Start read-only text and structured outputs; no Android actions initially.
5. Later: optional voice only with ephemeral credentials, audio disclosure and approved backend cost.
6. Never: scrape ChatGPT sessions, automate consumer UI as hidden API, embed provider master key or let remote agent self-authorize.

## Official references
- https://developers.openai.com/api/docs/guides/migrate-to-responses
- https://developers.openai.com/api/docs/libraries?language=java
- https://developers.openai.com/api/docs/guides/agents
- https://developers.openai.com/api/docs/guides/agents/sdk
- https://developers.openai.com/api/docs/guides/realtime
- https://help.openai.com/en/articles/12515353-building-with-the-apps-sdk
- https://help.openai.com/en/articles/9039756-managing-billing-for-chatgpt-and-the-api-platform

## Source limitations
Official API docs describe supported developer interfaces, not internal ChatGPT Android implementation. NOUS should not copy proprietary internals or infer private app behavior. Reuse documented provider-neutral patterns and remain independently operable with local/open/free providers.
