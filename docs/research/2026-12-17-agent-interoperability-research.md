# NOUS agent interoperability research — 2026-12-17

**Decision:** Make interoperability a first-class NOUS capability, but do not treat every reachable agent as trusted or every free endpoint as permanently free. NOUS remains the owner-controlled execution authority. Remote and local agents are specialist workers whose proposals and artifacts pass through the existing capability catalog, policy, approval, idempotency and verification layers.

## Executive findings

1. **The best general remote-agent standard is A2A.** It provides Agent Cards, skills, supported interfaces, authenticated endpoints, task lifecycle, streaming and artifacts. It does not itself provide a free public agent marketplace, model hosting or payment guarantee. Discovery should start with an owner-added URL/QR code or a curated, reviewed catalog—not indiscriminate internet crawling.
2. **MCP is complementary, not a substitute for A2A.** MCP exposes tools/resources/prompts to a client; A2A delegates a task to another agent. NOUS already has a Kotlin MCP client and capability catalog source. Keep MCP for tool-level integration; add A2A for bounded specialist delegation.
3. **Android AppFunctions are the OS-native on-device interoperability layer.** NOUS can expose selected NOUS functions to eligible system agents. Calling other apps' AppFunctions is constrained by Android's privileged `EXECUTE_APP_FUNCTIONS` permission and platform policy; do not assume an ordinary third-party app can invoke arbitrary installed-app functions. Keep the existing runtime probe and use intents/official APIs where the permission is absent.
4. **Android intents, deep links, Sharesheet and official app APIs are the broadest immediately usable installed-app bridge.** These do not require the other app to implement an AI-agent protocol. Use narrow actions, Android's chooser where appropriate, explicit package allowlists for direct launches, and task-specific confirmation for external writes.
5. **A same-device or same-LAN model/agent host can provide zero-API-key inference.** Ollama, LM Studio, llama.cpp server and compatible endpoints can expose OpenAI-compatible APIs; MCP/A2A agents can run on a PC, NAS or local service. This consumes the owner's hardware and electricity, not a hosted model quota. Android NSD/mDNS can discover opted-in LAN services; the Android 17 local-network picker can grant access to a selected service without broad local-network access.
6. **Termux is a practical advanced bridge to command-line agents on Android.** Its RUN_COMMAND intent can let an explicitly authorized companion app run commands in Termux. It requires `com.termux.permission.RUN_COMMAND` and Termux's `allow-external-apps` policy. Termux explicitly warns that returning command output/transcripts can expose private data. This must be an optional advanced integration, never a silent default.
7. **Google ADK for Kotlin is now a serious candidate runtime, not an automatic replacement.** ADK Kotlin 2.0.0 supports modular agent orchestration and Android backends including LiteRT-LM and ML Kit, with tool calling and workflow support. NOUS already has its own executor, grants, task persistence, routing and MCP client; embedding ADK wholesale risks duplicated authority and APK growth. Evaluate one narrow adapter/POC behind existing NOUS policies before adding dependencies.
8. **Gemini Nano is not a dependable local backend on the owner's Galaxy S23 Ultra.** Current Google ML Kit GenAI Agent documentation identifies Gemini Nano 4 production examples as Pixel 11 and Samsung Z Flip8/Z Fold8; S23 Ultra is not listed. Always query runtime availability and fall back; do not present Gemini Nano as guaranteed.
9. **"Free" must be proven per route.** Local inference can avoid API charges. Public remote agents/free tiers may have quotas, account requirements, rate limits, data retention or later pricing changes. Unknown billing or required credential is not free-ready. No API key should be mandatory at install, and no paid route may be enabled without explicit owner approval.

## Interoperability options and how NOUS should use them

| Method | What it connects | Cost/setup | NOUS decision |
|---|---|---|---|
| Android intents / deep links | Maps, dialer, clock, browser, app screens and documented app actions | Usually free; no API key; may require destination app | **Use now.** Narrow host-authored adapters, no arbitrary URL or package execution. |
| Sharesheet / ACTION_SEND | User-reviewed transfer of text/files to another app | Free; user chooses target | **Next Android adapter.** Classify as external write/data egress; show exact payload and ask before sharing. |
| Android AppFunctions | Structured functions exposed by apps to Android's agent system | OS/API and privileged caller constraints | **Use bidirectionally only when platform says available.** Expose selected NOUS functions; call foreign functions only when caller privilege is confirmed. |
| MCP | Tools, resources and prompts from local/remote servers | Local self-host can be free; remote auth/cost varies | **Extend existing connector.** Keep endpoint fingerprints, protocol pinning, per-tool approval and egress labels. |
| A2A | Remote or LAN specialist agents and long-running tasks | Self-hosted can be free; hosted services may charge | **Build next remote-agent protocol.** Owner-added endpoints first, Agent Card validation, bounded delegation and artifact verification. |
| OpenAI-compatible local endpoint | Ollama, LM Studio, llama.cpp server, vLLM and similar model hosts | No hosted API fee when local; host consumes resources | **Build LAN/local model connector.** Pair to exact host, list models, test endpoint and keep traffic local. |
| Android NSD / mDNS | User-selected local services on Wi-Fi/LAN | No model fee; discovery only | **Add opt-in discovery.** Use Android's service picker on API 37+ where possible; no background scans. |
| Termux RUN_COMMAND + ACP | Local command-line agents/tools installed in Termux | No separate inference fee only if the selected agent/model/account is free; may use user subscription | **Advanced opt-in bridge.** Require separate Termux permission, allow-external-apps, fixed script IDs/hashes, visible command preview and output minimization. |
| Google ADK Kotlin | In-app agent orchestration, local model backends and cloud adapters | Apache-2.0 SDK; model backend determines cost | **Evaluate, don't wholesale replace.** Keep NOUS as policy/execution owner. |
| ML Kit GenAI Agent | On-device Gemini Nano agent workflows | No Gemini API key, but only on supported devices/runtime | **Optional runtime probe only.** Not a guaranteed S23 Ultra route. |
| Play AI Packs | Google Play model delivery | No additional delivery charge; Play distribution only | **Future Play distribution path.** Not available as a delivery mechanism for the current GitHub sideload APK; packs are app-scoped and not for sharing models with other apps. |
| ACP (Agent Client Protocol) | Host/client ↔ local coding agent process over JSON-RPC/stdio | Local process; depends on agent's own auth/model | **Termux/desktop bridge only.** ACP is not a general mobile agent-to-agent network protocol; use A2A for remote agents. |

## Recommended NOUS architecture

```
Owner request
  -> NOUS intent/task planner
  -> UnifiedCapabilityCatalog
  -> policy: owner session, permission, trust, egress, cost, deadline
  -> select execution adapter
       Android intent / AppFunction / Sharesheet
       local model endpoint / MCP server
       A2A remote or LAN specialist agent
       optional Termux/ACP command agent
  -> AgentTaskExecutor (existing NOUS execution authority)
  -> bounded task status / artifacts / cancellation
  -> independent host-side verification
  -> concise result + evidence in chat
```

External agents never become execution authorities. Their tool descriptions, Agent Cards, generated plans, files, and claims are untrusted input. A delegated agent may return a proposed action or artifact; NOUS must validate it against its own capability registry and require owner authorization again for any side effect.

## Security requirements before connecting any agent

### A2A / remote endpoints
- Accept only HTTPS for remote endpoints; verify normal certificate trust and reject credentials embedded in URLs.
- Resolve and validate DNS/IP at connection time; block loopback, link-local, private and cloud metadata destinations for internet URLs. Permit private/LAN targets only through a user-selected local service grant.
- Revalidate every redirect and resolved address to mitigate SSRF and DNS rebinding. Pin the selected endpoint identity/fingerprint and re-prompt if it changes.
- Parse Agent Cards as untrusted data. Bound card bytes, skill count, field lengths, response bytes, redirects, concurrency, task depth, hop count and deadlines.
- Never put OAuth tokens or API keys in Agent Cards, URLs, diagnostics, task prompts or logs. Obtain credentials through a host-controlled OAuth or secure pairing flow; request only scopes required for the selected skill.
- Treat artifacts as untrusted files: MIME/size limits, safe filenames, content scanning where appropriate, private staging, no auto-open or auto-execute.
- Use task IDs, idempotency keys, cancellation and durable checkpoints. Never replay an uncertain side effect after process death without checking remote task state.
- Require explicit data-egress consent before sending conversation history, contacts, files, location or other owner data. Send only the minimum task context.
- Limit delegation depth to one agent hop initially; no agent-to-agent recursive fan-out until resource, cost and authorization accounting are proven.

### Local network and Termux
- Prefer Android NSD's system service picker and selected-service permission on API 37+ over broad `ACCESS_LOCAL_NETWORK`. Discovery is foreground/on-demand, not continuous polling.
- Require user pairing and endpoint identity verification before sending prompts to a LAN host. Local IP does not automatically mean trusted.
- Termux integration requires both the Android RUN_COMMAND permission and the user's Termux external-app policy. Default to a small allowlist of reviewed scripts; no arbitrary shell strings from the model.
- Display command/script, working directory, data passed and output returned before execution; store script hashes and require re-approval when they change.
- Do not expose full terminal transcripts by default; return only bounded task result fields.

### Android app interoperability
- Prefer documented intents, official SDKs and AppFunctions over Accessibility-based UI scraping.
- Do not infer that a package is installed or query all packages without a task-specific need and Android package-visibility compliance.
- Use ACTION_DIAL rather than ACTION_CALL; open an SMS composer rather than sending directly; use the Sharesheet for external content; require exact-payload confirmation for external writes.
- Keep system role, runtime permission, special access, NOUS owner session and per-action approval as separate gates.

## Device-specific conclusion: Galaxy S23 Ultra
- Keep Gemini Nano availability as a runtime capability, not a build-time assumption. Current official ML Kit GenAI Agent examples do not list S23 Ultra as a Gemini Nano 4 production device.
- The more dependable keyless path is Full flavor + optional owner-approved LiteRT-LM model (Qwen3 starter) with runtime memory/thermal preflight. The current Full build does not claim Qualcomm QNN/NPU acceleration; CPU/GPU behavior must be measured on device.
- For faster/stronger inference without an API key on the phone, connect to an owner-controlled PC/NAS running Ollama/LM Studio/llama.cpp on the same LAN. This moves compute off the phone but requires that host to remain available.
- Lite is the smaller app footprint; Full is the path for local model execution. Model weights remain separate from the APK.

## Implementation sequence

1. Finish current PR #221 Android intent bridge and live permission-readiness validation. Physical device test Maps, dialer and Clock.
2. Finish PR #223 permission-safe SMS/Bluetooth work after fixing its exact-head Kotlin compile failure; do not treat its current CI as passing.
3. Add Sharesheet adapter with exact-content preview, explicit EXTERNAL_WRITE risk, owner confirmation, URI grant lifetime and a truthful "handed to app" result.
4. Add an A2A Agent Card model/parser and pure policy tests (no network execution yet): HTTPS, supported interface, protocol version, skills, security scheme, bounded sizes and identity/fingerprint.
5. Add owner-managed A2A endpoint registry and discovery (direct URL/QR first; curated directory later). No global crawling.
6. Implement bounded A2A task client over existing Ktor transport: task lifecycle, streaming/polling, cancellation, artifact staging, timeout, idempotency and process-death recovery.
7. Add LAN service discovery via NSD picker for explicitly supported MCP/A2A/OpenAI-compatible endpoint types. Pair and verify endpoint before connect.
8. Prototype Termux/ACP as a separate advanced integration with a fixed script allowlist; no shell execution from model output.
9. Benchmark ADK Kotlin 2.0.0 as a possible model/agent adapter against current custom runtime; compare APK delta, memory, cold start, battery, latency, tool correctness and cancellation. Do not add dependency unless it clearly reduces code/maintenance or unlocks required local runtime.
10. Evaluate public/hosted agents individually for real pricing, auth, terms, privacy, reliability and skill verification. Do not label any remote service "free" based only on an advertised free tier.

## Acceptance criteria
- Every agent is an explicitly registered, owner-approved endpoint with a known identity, protocol and capability set.
- Catalog discovery does not grant execution.
- All remote calls have bounded bytes, time, concurrency, delegation depth and cost.
- No owner secrets or broad history leave the device by default.
- Every side effect passes NOUS policy and owner approval.
- A2A task result and artifacts are independently verified; remote agent claims alone do not complete tasks.
- Cancellation, owner lock, permission revocation and process death stop or safely reconcile work without replay.
- Free Only is enforced at the actual effective billing layer; unknown cost is blocked.
- No new always-on service, background scan or resident model loop is introduced.
- Full/Lite APK size, memory, battery and thermal impact are measured before release.

## Primary references

- Android AppFunctions release notes (1.1.0-alpha02, Dec 16 2026): https://developer.android.com/jetpack/androidx/releases/appfunctions
- Android AppFunction access levels: https://developer.android.com/reference/androidx/appfunctions/AppFunctionAccessLevel
- Android intents and intent filters: https://developer.android.com/guide/components/intents-filters
- Android RoleManager: https://developer.android.com/reference/android/app/role/RoleManager
- Android Network Service Discovery: https://developer.android.com/develop/connectivity/wifi/use-nsd
- Android NsdManager and Android 17 local-network service picker: https://developer.android.com/reference/android/net/nsd/NsdManager
- A2A specification and security: https://a2a-protocol.org/latest/specification/
- A2A Agent Card and discovery: https://a2a-protocol.org/latest/specification/agent-card/
- MCP Kotlin SDK: https://github.com/modelcontextprotocol/kotlin-sdk
- ADK Kotlin 2.0.0: https://github.com/google/adk-kotlin
- ADK Kotlin 2.0 announcement (Dec 9 2026): https://developers.googleblog.com/announcing-adk-for-kotlin-20-graph-based-workflows-and-production-ready-agents-for-the-jvm/
- ML Kit GenAI Agent Android requirements: https://developers.google.com/ml-kit/genai/agent/android/get-started
- Termux RUN_COMMAND security and setup: https://github.com/termux/termux-app/wiki/RUN_COMMAND-Intent
- Termux Tasker security: https://github.com/termux/termux-tasker
- Ollama local and OpenAI-compatible API: https://github.com/ollama/ollama/blob/main/docs/api/introduction.mdx
- Play for On-device AI: https://developer.android.com/google/play/on-device-ai

## Research limitations
- This is architecture and official-documentation research, not a claim that any third-party agent endpoint has been connected or that a public free-agent directory exists.
- Free tiers, model support, terms and device availability change. Recheck them at connection time and record source date.
- A2A, MCP, ACP and Android AppFunctions solve different layers; do not collapse them into one protocol or one permission.
