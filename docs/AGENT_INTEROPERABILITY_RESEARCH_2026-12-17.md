# NOUS agent interoperability and free-resource research

**Research date:** 2026-12-17  
**Owner direction:** Make interoperability a core NOUS capability. Keep first-run setup minimal, prefer free/on-device resources, and never hide paid use or require manual API-key installation as the default.

## Executive decision

NOUS should connect to *capabilities and agents*, not try to absorb every vendor's agent framework. Reuse the existing unified catalog, owner policy, AgentToolRegistry, AgentTaskExecutor, MCP client, provider routing, encrypted credential storage and Android intent wrappers. Add small protocol-specific adapters.

There is no universal free cloud compute pool. Agent protocols and directories can discover or delegate to another agent, but the remote operator still controls model availability, quota, billing and access. A public agent directory is not a free inference service. NOUS must show unknown cost as unknown and block unattended delegation unless the owner explicitly approves it.

## Options and feasibility

| Route | What it gives NOUS | Setup / cost | Feasibility and decision |
|---|---|---|---|
| Android intents, App Links, Sharesheet, documented app APIs | Open an installed app or hand a user-approved task/content to it | No AI API key; system app handles its own account | Highest-coverage, low-friction route. Extend host-authored adapters. An intent handoff is not proof the other app completed the task. |
| Android AppFunctions | Structured functions exposed by installed apps to authorized agents | Android 16+; experimental preview; caller needs EXECUTE_APP_FUNCTIONS | NOUS can expose its own app functions. Do not assume an ordinary third-party NOUS install can discover/call arbitrary other apps' functions. Keep the current runtime privilege probe and fail closed. |
| Android default assistant role | User-selected entry point for assistant invocations | User must select NOUS in system settings | Worth supporting as an optional role. It does not itself grant AppFunctions execution or privileged screen automation. |
| Android Computer Control / Automation | Multi-step UI automation in other installed apps | Android framework currently describes OEM-preloaded assistants and privileged ACCESS_COMPUTER_CONTROL, with per-app system consent | Not a permission NOUS can self-grant. Keep as a future OEM/system partnership path; do not use hidden APIs or accessibility as a bypass. |
| MCP servers | Tools, files, APIs and data sources offered by a server | Local server can be free; remote server may need OAuth or account access | Strong fit for tool-level interoperability. Existing Kotlin MCP client already uses Streamable HTTP and has host-authored Context7/Penpot policies. Expand only with reviewed profiles, scoped auth, fingerprints and execution gates. |
| A2A agents | Delegate a bounded task to an independent agent and receive task state/artifacts | Direct Agent Card URL or registry; remote service may be free, paid, quota-limited or private | Strong fit for peer-agent collaboration. A2A 1.0 standardizes Agent Cards, supported interfaces, task lifecycle and artifacts. Implement a small client; do not add a second planner. |
| AGNTCY Directory / catalogs | Discover agents and services across ecosystems | Directory lookup can be free; each discovered agent sets its own access/cost | Candidate for optional discovery after direct A2A URL/QR pairing works. Directory metadata is untrusted; listing does not mean free or trustworthy. |
| Ollama on a home PC/server | Reuse the owner's existing local model and compute over LAN | No token charge; consumes host electricity; local server setup | Excellent zero-key option. Ollama's local API is OpenAI-compatible in parts, but default local access should not be exposed to untrusted LAN clients. Add one-time owner pairing and private-network transport policy. |
| LM Studio on a home PC/server | Reuse a desktop GPU/model as a local inference endpoint | No token charge; host must be running; local network server setting and optional auth | Excellent companion route. It supports OpenAI-compatible APIs and LAN serving; its docs warn that non-localhost binding exposes the server and recommend authentication. Use a paired connection, never silent LAN scanning. |
| OpenAI-compatible local endpoints | One adapter can connect to Ollama, LM Studio and compatible local servers | Usually no API key on local server; model and host dependent | Prefer this over one connector per desktop runtime. Keep model listing and chat/tool support capability-probed; do not assume identical tool-call semantics. |
| On-device LiteRT-LM | Private offline model inference on the phone | No cloud API key; model download consumes storage/network once | Already present in Full; optional Qwen3 0.6B path remains useful. Device benchmark, RAM preflight and thermal/power limits are required. |
| FunctionGemma 270M | Local, specialized tool proposal/routing | Model download; Full runtime | Keep as an optional tool selector only. It cannot execute tools; proposals must go through the trusted registry. PR #211's process-death CI remains a separate validation issue. |
| Gemini Nano / ML Kit Agent API | Android-managed local agent loop and typed Kotlin tools | No user API key, but requires AICore/device eligibility and preview enrollment | Evaluate only when the device actually supports it. Current official Agent API is preview and requires AICore Developer Preview. Do not promise it on Galaxy S23 Ultra without a live runtime probe; keep LiteRT-LM fallback. |
| OpenRouter Free | Hosted free models through one API | Free plan currently lists 25+ free models, 4 free providers and 50 requests/day; an account/API key is required | Optional later route, not keyless. Display the quota and route attribution; Free Only must block paid fallthrough. The free-plan table currently does not include paid budgets/spend controls. |
| Hugging Face Inference Providers | Hosted inference from a large provider catalog | Free users currently receive no included inference credits; paid credits/plan required | Not a dependable free default. Keep out of the keyless/free-first baseline. |
| Existing consumer AI apps (Gemini, ChatGPT, Claude, etc.) | User can open the app, share content to it, or continue a conversation there | Uses the user's app/account and app-specific access | NOUS cannot legitimately read or reuse another app's private session, subscription or internal model without a supported API/OAuth integration. Use visible handoff and return-to-NOUS, not session scraping. |
| Termux / self-hosted local service | Advanced local agent/model runtime on Android | Extra installation and user setup | Possible power-user extension, but not the install-and-use default. Prefer NOUS's in-app runtime first. |

## Platform findings that shape the implementation

### Android app interoperability

- Standard intents and Sharesheet are the broadest available route for an ordinary app. Each action must be narrowly typed and its result phrased as a handoff unless a verifiable callback exists.
- Important version distinction: AndroidX Jetpack AppFunctions library 1.0.0 is stable (released 2026-11-18), but Android's platform AppFunctions overview still labels the platform integration experimental preview and says cross-app callers need EXECUTE_APP_FUNCTIONS. Android 16+ is the platform floor. The 1.1.0-alpha02 release (2026-12-16) adds behavior hints and elicitation APIs; NOUS should stay on stable 1.0.0 until the alpha graduates. NOUS's role/permission probe correctly separates exposing its own functions from invoking other apps' functions.
- Android Computer Control documentation describes automation by OEM-preloaded assistants, a privileged ACCESS_COMPUTER_CONTROL permission, a system consent dialog and bounded target-app sessions. It is not a general permission available to any sideloaded assistant.
- AccessibilityService is not a general-purpose substitute for unavailable Computer Control privileges. Use only for the explicitly declared accessibility purpose and policy-compliant workflows; do not silently automate arbitrary apps.

### A2A and MCP are complementary

- MCP is the tool/resource connection layer: an agent calls a specific tool or data source.
- A2A is the peer-agent layer: an agent discovers another agent, delegates a task, observes task state and receives structured output/artifacts.
- A2A 1.0 publishes a standard Agent Card at `/.well-known/agent-card.json`. Cards declare supported interfaces, protocol versions, skills, capabilities and security requirements. The card is discovery metadata, not a trust grant.
- A2A's own specification says signed cards may be verified and recommends verifying a signature when present. Until NOUS implements JWS/JCS verification, signed-card status must be displayed as unverified rather than trusted.
- MCP/A2A descriptions, examples, returned artifacts and model output remain untrusted data. They never become code or executable registry entries by themselves.

### Local desktop agents

- Ollama and LM Studio let the phone reuse a more powerful computer on the same network. This is the most practical way to gain more model capacity without cloud token costs.
- Use a QR pairing flow from the desktop companion or a manual one-time endpoint entry as the fallback. Discovery is user-triggered, never continuous.
- On Android 17 / target SDK 37, local-network access requires ACCESS_LOCAL_NETWORK for Wi-Fi LAN use. Nearby Connections also needs Bluetooth/Wi-Fi runtime permissions appropriate to the OS version. Request these only when the owner explicitly initiates pairing or local-agent discovery; stop discovery when the flow ends or app backgrounds. Store the paired device identity and endpoint; pin DNS answers per connection; reject rebinding, unexpected redirects and unpaired private addresses.
- Never expose a local model server to the public internet. LM Studio explicitly warns that non-localhost binding exposes the API beyond localhost and recommends authentication. Apply equivalent safeguards to all local endpoints.

## Recommended NOUS architecture

1. **Discovery:** owner chooses "Connect an agent" or "Find local AI". Accept an A2A Agent Card URL, QR pairing, a reviewed MCP profile, or a user-selected local OpenAI-compatible endpoint. Public directory search is optional and later.
2. **Identity and review:** show provider/agent name, endpoint origin, advertised skills, protocol version, authentication scopes, data sent, whether output leaves the phone, cost/quota state and whether signatures were verified.
3. **Connection store:** encrypted per-agent credential/profile storage, scoped OAuth where supported, owner-controlled expiry and one-tap disconnect. Never store secrets in catalog descriptions or logs.
4. **Catalog adapter:** expose remote agents and MCP tools as candidate capabilities with source identity and trust status. They remain non-executable until a host-authored adapter, explicit connection grant and current readiness check exist.
5. **Execution:** delegate through AgentTaskExecutor with bounded timeouts, payloads, task IDs, cancellation, checkpoints and idempotency. No arbitrary tool name or code from the remote card is executed.
6. **Verification:** independently inspect returned task status and artifacts. An agent's self-reported "done" is not sufficient for external side effects.
7. **Cost:** represent cost as FREE_VERIFIED, OWNER_ACCOUNT_QUOTA, PAID, or UNKNOWN. UNKNOWN is never silently routed in Free Only mode.

## Implementation order

1. Finish and device-test the current Build380 candidate.
2. Implement pure A2A 1.0 Agent Card parsing/validation and a strict same-origin HTTPS policy (no network call or tool execution yet).
3. Add bounded HTTPS Agent Card retrieval and explicit owner pairing; then add SendMessage/GetTask/CancelTask with no push notifications in the first release.
4. Add local Ollama/LM Studio connection using the existing OpenAI-compatible provider abstraction and a paired local-endpoint policy. Use model-list probing and a "test connection" action; no manual API key if server is configured for trusted LAN pairing.
5. Reuse the MCP SDK for tool servers. Add generic server connection only after OAuth scope, endpoint pinning, tool fingerprint, data egress and per-tool approval are reviewed.
6. Add AGNTCY or other directory search as a discovery source after direct connection trust UX is proven.
7. Evaluate ML Kit Agent API and Android Computer Control only through runtime/privilege probes and supported device enrollment.

## Security acceptance gates

- HTTPS for remote Agent Cards; no credentials in URLs; same-origin interface endpoints in the initial client.
- Redirects disabled or constrained to a reviewed same-origin hop; bounded response size and timeout.
- DNS resolution validated and pinned for each connection; reject private/special-use addresses for remote endpoints. Private LAN addresses require an explicit local pairing record.
- OAuth credentials are audience/scope bound, encrypted at rest, redacted from logs, and never forwarded across agents.
- Agent card and directory fields are untrusted; cap card bytes, skill count, string lengths, tags and artifacts.
- No remote descriptor can directly register or invoke a tool.
- No paid/unknown-cost route in Free Only; provider attribution and quota visible.
- Owner/session expiry, task cancellation and process-death recovery prevent stale or duplicate side effects.
- Device-local network scan happens only after an explicit user action and runtime permission grant.

## Sources (official / primary)

- Android AppFunctions: https://developer.android.com/ai/appfunctions
- Android Computer Control: https://developer.android.com/ai/computer-control
- ML Kit Agent API: https://developers.google.com/ml-kit/genai/agent/android
- ML Kit GenAI overview: https://developers.google.com/ml-kit/genai
- A2A 1.0 specification: https://a2a-protocol.org/v1.0.0/specification/
- A2A discovery guide: https://a2a-protocol.org/latest/topics/agent-discovery/
- MCP specification: https://modelcontextprotocol.io/specification/2026-06-18
- AGNTCY Directory: https://dir.agntcy.org/latest/
- Ollama API: https://github.com/ollama/ollama/blob/main/docs/api/introduction.mdx
- LM Studio local-network server: https://lmstudio.ai/docs/developer/core/server/serve-on-network
- LM Studio authentication: https://lmstudio.ai/docs/developer/core/server/authentication
- OpenRouter pricing: https://openrouter.ai/pricing
- Hugging Face Inference Providers pricing: https://huggingface.co/docs/inference-providers/pricing


### MCP Kotlin SDK compatibility checkpoint

The app currently pins `io.modelcontextprotocol:kotlin-sdk:0.16.0`. The Kotlin SDK's 0.16.0 release notes (2026-10-27) say it adds experimental SEP-2575 discovery types but that the client and server do not use them yet. The MCP 2026-07-28 specification removes the initialize/session handshake, requires per-request metadata and `Mcp-Method` / `Mcp-Name` headers for Streamable HTTP, and introduces stateless request semantics plus Multi Round-Trip Requests. Therefore NOUS must **not claim full 2026-07-28 MCP compatibility** just because it uses Streamable HTTP. First add conformance tests against both 2025-11-25 and 2026-07-28 servers; keep backward-compatible sessions where needed, and upgrade or implement a narrow transport adapter only after proving Kotlin SDK support. The 2026-07-28 revision also requires careful cancellation and response-stream handling.

Sources: [Kotlin MCP SDK 0.16.0 release notes](https://github.com/modelcontextprotocol/kotlin-sdk/releases), [2026-07-28 MCP release notes](https://blog.modelcontextprotocol.io/posts/2026-07-28/), [Streamable HTTP 2026-07-28](https://github.com/modelcontextprotocol/modelcontextprotocol/blob/main/docs/specification/2026-07-28/basic/transports/streamable-http.mdx).

### Reuse existing NOUS network hardening

The current code already has `NousEndpointDnsPolicy` and uses it in the OpenAI-compatible provider. It rejects private/loopback DNS results for ordinary remote provider IDs, disables proxy use and redirects, and has narrowly scoped local/custom exceptions. Reuse this policy for remote A2A Agent Card retrieval with a remote-only provider identity (for example, `a2a`) so every DNS answer is checked and pinned for the request. Do not reuse the custom/private-IP exception for arbitrary remote agents. A local Ollama/LM Studio connection needs a separate explicit owner-paired endpoint policy; a private IP is not trusted merely because it is RFC1918.

