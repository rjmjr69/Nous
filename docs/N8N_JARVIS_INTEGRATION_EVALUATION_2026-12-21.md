# n8n Evaluation and Jarvis Proof-of-Concept Plan — 2026-12-21

## Decision

**Proceed with a disposable, optional proof of concept; do not add n8n as an Android dependency or a required NOUS service.** n8n is a workflow automation server and capability provider. NOUS remains the authority for user intent, owner authorization, provider/privacy policy, task journal, verification and final reporting.

This is an evaluation, not an adoption or production-integration approval.

## Why it is relevant

n8n provides a visual workflow editor, a large integration/node ecosystem, an HTTP API, CLI and MCP interfaces. It can execute repeatable multi-step processes that would otherwise require NOUS to implement and maintain many service-specific connectors.

Potential Jarvis uses:
- bounded web research and report preparation;
- file transformation and organization;
- notifications and communications after owner confirmation;
- scheduled workflows, only when the owner explicitly enables them;
- data movement between supported services;
- coordination of deterministic workflow steps around external AI agents.

It does not replace Android-native actions, the existing NOUS agent runtime, A2A task transport, provider routing, the existing ResearchSourceIntelligence capture layer, or on-device inference.

## Important MCP finding: choose workflow-scoped exposure

Current n8n documentation distinguishes:

1. **Instance-level MCP:** centralized access to workflows enabled on an instance. It can support searching/running enabled workflows and, on newer versions, building/editing workflows. The same instance-level enabled workflow set is visible to connected clients; it is not a per-client capability boundary. search_workflows may reveal previews of workflows the connected user can view. Do not grant this broad interface to Jarvis.
2. **Workflow-level MCP:** the MCP Server Trigger node exposes tools attached to one specific workflow. It supports Streamable HTTP and SSE, with None, Bearer or Header authentication. This is the preferred isolated MCP experiment. Use Bearer/Header authentication, never unauthenticated exposure.
3. **HTTP/webhook/API:** an alternative for a narrow fixed contract if NOUS does not yet have a generic MCP client. Keep the same endpoint, schema, authentication and approval restrictions.

References:
- MCP setup and access model: https://docs.n8n.io/connect/connect-to-n8n-mcp-server/
- MCP Server Trigger, transports and auth: https://docs.n8n.io/integrations/builtin/core-nodes/n8n-nodes-langchain.mcptrigger/
- n8n API / CLI / MCP interfaces: https://docs.n8n.io/connect/
- Workflow SDK and validation: https://docs.n8n.io/connect/workflow-sdk/
- n8n source repository: https://github.com/n8n-io/n8n

Do not use instance-level MCP workflow-management tools in the NOUS proof of concept. Do not allow a model to create, edit, publish, or delete workflows. Jarvis should only discover and invoke a small, owner-approved, fixed set of workflow tools.

## Licensing and distribution gate

n8n Community Edition is free for self-hosted personal/non-commercial use and certain internal/business use. Its Sustainable Use License is **not OSI-approved open source** and has material restrictions. Current official FAQ says users outside the n8n operator's organization must not be allowed to build or configure workflows through a product UI, API, MCP, or AI agent without a commercial agreement. Hosting n8n as a service, white-labeling it, or creating a competing automation product is also restricted.

Therefore:
- personal disposable evaluation is within the stated permitted category;
- do not bundle n8n, host it for NOUS customers, white-label it, or let NOUS users configure arbitrary workflows under an assumption that Community Edition permits this;
- before any distributed/commercial NOUS feature, send the precise intended architecture and user journey to license@n8n.io and obtain written guidance or a commercial agreement;
- keep the integration adapter protocol-neutral so a permissively licensed alternative can be substituted.

Official license sources:
- https://docs.n8n.io/n8n-community-license/
- https://docs.n8n.io/n8n-community-license/license-faq/
- https://support.n8n.io/article/can-i-use-your-license-for-my-use-case
- https://github.com/n8n-io/n8n/blob/master/LICENSE.md

## Security model for a NOUS adapter

- n8n is an optional remote service; no Android background polling or mandatory account.
- A workflow must be explicitly allowlisted by stable workflow ID and contract version.
- Use one dedicated low-privilege n8n identity/instance and a separate credential per environment.
- Expose only workflow-level MCP tools or a fixed authenticated webhook/API endpoint; never expose instance-level management to Jarvis.
- Use TLS, Bearer/Header authentication, secret rotation, request/response size and deadline limits, and strict typed input/output schemas.
- Credentials stay in n8n's credential store; never send credentials to a model or include them in NOUS logs.
- NOUS owner approval remains mandatory before consequential actions (sending, deletion, purchases, account changes, publishing, or external data transfer).
- Treat workflow output and fetched content as untrusted; it cannot grant tools or alter NOUS authorization.
- Maintain a NOUS-side idempotency key/task ID and execution receipt. Do not blindly retry a non-idempotent workflow after timeout or uncertain outcome.
- Validate outbound network destinations and prevent SSRF in any NOUS-owned bridge; do not trust arbitrary URLs returned by a workflow.
- Keep a global disconnect/disable switch and surface the remote execution trace.
- Never send chat history, attachments, contacts, location, or other unrelated personal data by default.

## Fit with current NOUS architecture

The current PR #283 work has an owner-paired A2A client and encrypted remote-task journal. A2A and MCP are different protocols; the A2A client must not be misrepresented as an MCP client. Current repository research retrieval (ResearchSourceIntelligence) already provides bounded HTTPS capture and provenance; do not create a duplicate general-purpose fetcher.

### Existing NOUS MCP foundation verified

The current PR #283 source already includes:
- Official Kotlin MCP SDK client 0.16.0 and Streamable HTTP transport dependency.
- McpSdkConnectorClient, which connects using StreamableHttpClientTransport and Bearer authorization.
- HTTPS-only endpoint validation, DNS answer validation through NousEndpointDnsPolicy, DNS address pinning through the OkHttp DNS resolver, redirects disabled, and bounded connect/request/socket deadlines (15s/30s/45s).
- Host-authored read-only profiles for Context7 and Penpot. Unknown generic MCP servers can be discovered/listed, but generic tool invocation is deliberately rejected with discovery-only mode.
- Existing owner-data checks for Penpot. The generic connector path is not a model-callable arbitrary tool executor.

This changes the recommended implementation: **do not add another MCP SDK/client.** If n8n proves compatible, add a narrowly scoped, host-authored n8n workflow profile to the existing connector boundary. It should allowlist one or two stable workflow tool names, validate exact input/output schemas, bind workflow IDs and endpoint identity, preserve owner approval and the existing NOUS task journal, and enforce strict output byte/character bounds. No arbitrary tool-name or argument forwarding from model text.

The current generic MCP client does not yet establish n8n compatibility, and the existing discovery-only branch cannot execute n8n workflow tools. A live n8n Streamable HTTP handshake and invocation are still required before implementing that profile. A fixed authenticated webhook/API is a fallback only if the workflow-level MCP trigger is incompatible or the transport contract cannot be safely bounded. Do not add a second task journal or authorization system.

## Test plan and acceptance criteria

### POC workflow A — read-only research summary
Input: a short topic string and bounded result count.
Steps: call an approved search/retrieval source, normalize a small set of results, return source URLs, timestamps and a concise summary.
Expected: no writes, no account credentials, deterministic schema, bounded payload and explicit provenance.

### POC workflow B — approval-gated notification
Input: pre-approved message body and destination identifier from a test account.
Steps: validate schema and destination, pause at a human/owner approval gate, then send only after approval; return an execution ID and final state.
Expected: without approval no message is sent; duplicate request IDs do not duplicate sends; uncertain outcomes are marked for review, not replayed.

### Required tests
1. Auth missing/invalid/rotated; unauthenticated access denied.
2. Unknown workflow ID and disabled workflow denied.
3. Unknown fields, oversized input, malformed JSON, wrong types and invalid IDs rejected.
4. Workflow output schema mismatch and oversized output rejected.
5. Prompt injection in source text cannot trigger additional tools or bypass owner approval.
6. Approval absent, expired, replayed or bound to another task cannot authorize execution.
7. Duplicate idempotency key cannot repeat a consequential side effect.
8. Timeout after dispatch produces UNKNOWN_OUTCOME and manual review; no blind retry.
9. Cancellation and process death preserve a durable receipt/uncertain state.
10. Credential redaction and log redaction; secrets never enter prompts, diagnostics or task text.
11. SSRF tests: localhost, private/reserved IPv4/IPv6, redirects to private destinations, DNS rebinding, userinfo, unusual ports and non-HTTPS schemes are rejected by the NOUS bridge.
12. Kill switch immediately blocks new workflow invocations.
13. Resource and latency measurements on the host; Android idle usage must remain zero when disconnected.

### Pass/fail gates

- Pass only if both workflows execute on a pinned, self-hosted n8n test instance and every security test above passes.
- Workflow A must be read-only and contain no secrets.
- Workflow B must demonstrate the approval barrier and duplicate/timeout protection with a disposable test destination.
- No unrestricted instance-level MCP; no arbitrary workflow authoring; no silent paid service use.
- Record exact n8n version, deployment method, workflow JSON hash, test logs, and host resource measurements.
- A successful POC does not approve shipping n8n or the adapter.

## Test execution status — 2026-12-21

**Live n8n instance tests: BLOCKED / NOT RUN.** This execution environment has Node.js v22.16.0 and npm 10.9.2, but Docker and Podman are not installed. The attempt to query the npm registry for the official @n8n/workflow-sdk package timed out. No n8n instance, credentials, or disposable external test destination is connected. It would be inaccurate to claim workflow execution, MCP handshake, or n8n integration tests passed.

Completed during this evaluation:
- reviewed current official MCP setup documentation and the MCP Server Trigger contract;
- checked the official current license FAQ and repository LICENSE;
- identified the critical difference between instance-level and workflow-level MCP exposure;
- verified the host cannot currently launch the recommended Docker deployment (no Docker/Podman);
- attempted npm registry access; it timed out.

Next runnable test environment: a disposable Docker-capable host or a user-provided self-hosted n8n test endpoint with a test-only credential. Do not request production credentials. Once available, execute the test matrix above and attach exact version/workflow hashes/logs.

## Adoption recommendation

**Keep n8n as an optional external workflow provider under evaluation.** First prove a restricted read-only workflow and a separate approval-gated side-effect workflow. For NOUS distribution, licensing is a blocking question, not a footnote. No production code or routing changes are authorized by this research note.
