# Decision 0001 — NOUS is an interoperable agent orchestrator

**Status:** Accepted by the project owner on 2026-12-16. Governing product direction.
**Scope:** Product mission, system architecture, integration policy and development priorities.
**Supersedes:** Any provider-centric description that treats NOUS primarily as a chat client or a fixed list of model providers. It does not supersede owner-only security, Free Only defaults, privacy, least privilege, low-resource operation or release acceptance gates.

## The new mission

> **NOUS is an intelligent, secure, interoperable Android assistant and agent orchestrator. Its purpose is to understand what the owner wants accomplished, discover the best legitimate capabilities available on the device or online, coordinate those capabilities, obtain authorization where required, execute the task, verify the outcome, and deliver the result through one unified assistant.**

The owner should not need to know which model, agent, provider, protocol, application or service is best. NOUS should discover and select the best eligible route, explain important limitations, ask for authorization at the correct boundary, and prove what happened.

## What this means

NOUS is not just a model client. Models are replaceable reasoning engines. Agents are potential collaborators. Tools and applications are capabilities. Android and online services are execution environments. NOUS owns the task context, policy decision, authorization boundary, coordination, result verification and user experience.

NOUS may coordinate:
- On-device models and agents, including optional LiteRT-LM models and supported Android system AI.
- Cloud model providers and hosted agent runtimes.
- Independent remote agents using A2A or other documented agent APIs.
- Remote tools and data services using MCP.
- Android applications through documented intents, deep links, AppFunctions when authorized, and supported APIs.
- Connected services and devices through scoped OAuth integrations.
- Existing installed or connected services when they provide a documented and authorized interface.

## Governing architecture

1. **Intent and task understanding.** Convert the owner's request into an outcome, constraints, acceptance criteria and data-sensitivity classification.
2. **Capability discovery.** Find candidate capabilities from the local catalog, installed Android surfaces, owner-connected integrations, curated MCP servers, configured A2A agents and available model providers.
3. **Capability evaluation.** Check actual availability, declared skill, compatibility, health, cost, privacy/data egress, permissions, owner grants, time limits and reliability. A listing is not proof that a capability is callable.
4. **Policy and authorization.** Apply owner/guest state, Free Only, least privilege, exact-action approval, capability grants, consent, credential audience and revocation. Models and remote agents cannot grant themselves authority.
5. **Coordination and execution.** Delegate bounded subtasks to selected capabilities, keep a single NOUS task record, handle progress/cancellation/timeouts, and prevent unsafe retries or duplicate side effects.
6. **Independent verification.** Check service responses, returned artifacts, state read-back, citations, provenance and task completion. An agent's natural-language claim is not proof.
7. **Unified delivery.** Present one coherent answer in NOUS, with concise attribution when useful and clear disclosure of failures, partial completion, costs and approvals.

## Interoperability contract

| Surface | Primary role | NOUS policy |
|---|---|---|
| Model/provider adapters | Generate, reason, classify and propose tool calls | Models are interchangeable; no model owns authorization. |
| Android AppFunctions | Expose selected NOUS capabilities to authorized Android/system agents | Default-off, minimal, read-only at first; Android privilege boundaries remain authoritative. |
| MCP | Connect agents to tools, data and service capabilities | Reuse the existing Kotlin client; host-authored profiles only; pin reviewed definitions; authorize every execution. |
| A2A | Delegate tasks to independent remote agents | Curated/pinned agents, bounded task lifecycle, authenticated HTTPS, untrusted results. |
| Android intents/deep links | Handoff to applications using public platform contracts | Launch/share only what the receiving app documents; do not infer a result unless it is returned and verified. |
| Official service APIs/OAuth | Use connected accounts, applications and devices | Explicit scoped consent, encrypted tokens, revocation and exact action approval. |
| Local model runtime | Provide private/offline inference and tool proposals | No automatic model download; no automatic tool execution; Full/Lite resource discipline. |

## Non-negotiable invariants

- **Owner remains the authority.** Owner lock, guest mode, revocation and session expiry block owner-only actions.
- **Discovery is not trust.** Package names, Agent Cards, MCP registries, model output, tool descriptions and remote metadata do not confer permission.
- **No self-authorization.** Models, agents, plugins and external services may propose; only NOUS policy and owner approval authorize.
- **Free-first.** Free Only is the default. Paid APIs, models, agent services, usage tiers or overage require explicit owner approval before use.
- **Data minimization.** Send only the context required for the delegated task. Private chat, credentials, files, location and account data are not forwarded by default.
- **Credential isolation.** Never forward a model-provider key or one service's token to another agent. Use endpoint-specific, audience-bound credentials.
- **Least privilege.** Start with read-only capabilities. Writes, messages, purchases, deletion, device state changes and other consequential operations require exact-scope approval and durable idempotency.
- **Fail closed.** Unknown cost, unavailable capability, changed tool definition, invalid auth, unresolved execution state or unverifiable outcome cannot silently escalate to a more powerful route.
- **No false completion.** A successful model response is not proof that an action succeeded. Verify through a trusted result.
- **Lightweight by design.** Discover on demand, cache bounded metadata, avoid resident agent loops, avoid unnecessary polling, and keep model weights optional and user-initiated.
- **One assistant experience.** Specialist agents work behind NOUS; the user should not have to navigate a confusing collection of provider-specific chats.

## Existing implementation foundation

Source inspection on 2026-12-16 confirms NOUS already contains CapabilityManager.kt (CapabilityDescriptor, CapabilityRequirement, CapabilityResolution, CapabilityGapAnalyzer and CapabilityProposal), AgentToolRegistry.capabilityCatalog() for registered tools, and NousCapabilityRegistry.kt for Android permission/access policy. These are separate but complementary registries. The new mission requires extending and composing them, not creating duplicate catalog, resolver or permission types. The current gap is that provider routes, local model/agent capabilities, AppFunctions, MCP servers, A2A agents and connected-service adapters are not yet represented together in one current availability view.

## Implementation policy

- Extend existing NOUS components before adding frameworks: AgentToolRegistry, AgentTaskExecutor, NousAgentToolRuntime, provider adapters, McpSdkConnectorClient, McpToolApprovalStore, AppFunctions exposure policy, owner-session gates and encrypted credential stores.
- Keep adapters thin. Protocol libraries transport data; the NOUS registry remains the only authority for local actions.
- Evaluate external frameworks such as Google ADK Kotlin as optional adapters or isolated prototypes. Do not replace the existing planner/executor or add a dependency until a measured capability gap, compatibility, security and APK/runtime cost are demonstrated.
- Start with a Full-only local manual-tool-call adapter using LiteRT-LM and the existing registry. Do not enable LiteRT-LM automatic tool execution.
- Add remote A2A support only after the capability descriptor, trust, consent, task lifecycle and artifact validation contracts are defined.
- Preserve the existing AppFunctions surface and complete actual device/Gemini Connected Apps acceptance; do not assume AppFunctions grants ordinary apps cross-package agent access.
- Implement app/service integrations one at a time using official interfaces and owner-controlled OAuth scopes.

## Definition of success

A request such as “research this, compare the options, and prepare the result” can be decomposed and routed to suitable local, online or remote capabilities; the owner sees the plan and any required approvals; each delegate receives only necessary context; NOUS collects and independently verifies the outputs; and the user receives one coherent result.

A request requiring an action can only be completed when the appropriate capability is genuinely available, authorized and independently verified. If no legitimate route exists, NOUS explains the specific gap and offers the safest available handoff rather than pretending it executed the task.

## Decision history

- 2026-12-16 — Owner explicitly approved this mission and directed that the project documents and implementation plan be updated. This decision governs future product and architecture work.

## Implementation status — 2026-12-17

PR #209 begins the first code implementation as a draft dependent on Build379 PR #207. It extends the existing capability descriptor/resolver, introduces a read-only unified catalog and provider/tool source adapters, and adds unit tests. The PR has not yet received exact-head CI because its base is the parent feature branch. No production runtime behavior or dependencies change in this first increment. Further stages are AppFunctions/MCP catalog sources, a FunctionGemma local tool-router POC, and a bounded A2A client.


### Additional source adapters — PR #209

The draft implementation now composes the existing AgentToolRegistry, ProviderCatalog, AppFunctions exposure policy and cached MCP definitions. AppFunctions remain owner-session gated and explicitly allowlisted. MCP definition approval is not execution permission: only host-authored Context7/Penpot read-only adapters are eligible, while unknown tools remain NEEDS_IMPLEMENTATION. Exact PR #209 head is `90a9aeaf0d18f283298af54b820cd24101d9be3a`; automated checks are pending on the dependent branch.


## Implementation update — 2026-12-17

The first consolidated code candidate is PR #210, which contains Build379 reliability changes and the unified capability catalog with provider, local-tool, AppFunctions and MCP sources. Its first CI run found a nullable fingerprint assertion in a new test; that assertion was corrected on head `c2ab9d1b96265b20fb6b04e65bfd89a3bccea40f`, and exact-head Full/Lite and process-death workflows are rerunning.

A separate Full-only FunctionGemma local tool-router POC is underway in PR #211. It reuses the existing FunctionGemma 270M catalog entry and LiteRT-LM 0.20.1, uses CPU/manual tool calling, never executes tools itself, and requires the trusted NOUS runtime to validate/execute proposals. It is not yet wired into MainActivity and has no download or settings UI. Exact-head CI is running.


## Android and remote-agent constraints — 2026-12-17

AppFunctions must be treated directionally: NOUS can expose its owner-gated functions to Gemini/authorized assistants, but NOUS cannot assume it may invoke every other app's AppFunctions. The current AOSP permission reference indicates system/trusted-assistant restrictions; a device-level permission/role probe is required before implementation. A2A Java SDK now has a dedicated Android HTTP/SSE client worth evaluating for dependency/DEX impact before selecting a custom Ktor client. Bixby has no general reverse-control API identified; SmartThings is a possible optional OAuth integration but requires a public HTTPS service endpoint and paid Developer/Business plan for production. These constraints preserve the free-first, least-privilege mission.


## A2A transport and AppFunctions direction decision — 2026-12-17

NOUS will initially implement A2A 1.0 JSON-RPC/SSE over the existing Ktor transport, not add the official A2A Java SDK dependency. The official SDK Android transport is useful protocol reference but does not expose a public custom DNS resolver and delegates authentication/TLS/SecurityScheme enforcement to the host; its Android redirect regression was fixed in 1.3.2.Final. The custom adapter must add strict URL/origin parsing, DNS/IP destination validation (reject loopback, private, link-local and reserved addresses), redirect rejection or revalidation after every hop, TLS validation, bounded payloads, task deadlines and cancellation; Ktor timeouts and redirect defaults alone are not a complete SSRF defense. AppFunctions remains a supported inbound Gemini-to-NOUS integration; outbound cross-app invocation requires a runtime-confirmed privileged permission. PR #212 adds a diagnostics-only probe and never requests the role or permission.
