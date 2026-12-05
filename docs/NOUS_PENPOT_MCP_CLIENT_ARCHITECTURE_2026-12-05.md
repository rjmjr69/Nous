## December 5, 2026 — Build256 CI result and architecture disposition

- **Build256:** NOUS 1.10.210 / versionCode 256. Corrected GitHub Actions run #884 **passed all workflow steps**, including APK build, unit tests, CodeQL, Android Lint and artifact upload.
- Artifacts: Full debug APK 46.50 MiB; Lite debug APK 24.74 MiB. These are debug artifacts, not production-signed releases or physical-device acceptance.
- Original run #882 failed at Gradle dependency resolution because the patcher declared a nonexistent separate `ktor-client-sse:3.5.2` artifact. The dependency was removed; the SSE plugin is supplied through Ktor client core. Run #884 passed.
- **Architecture disposition:** Build256 proved the official Kotlin MCP SDK/Ktor client dependencies compile in the NOUS Android project. Its Penpot-specific `PenpotMcpClient` is now a compatibility experiment, not the permanent architecture.
- A subsequent source audit found NOUS already has a generic MCP connector in `NousSkillPackEngine.kt`. Build257 upgrades that existing connector and is the preferred integration branch. Do not merge Build256 as a second permanent MCP transport.
- Build256 does not prove live Penpot OAuth, file-session connectivity, or write execution. No token was used, no production GUI changed, and no release signing/device acceptance occurred.
- See the Build257 generic MCP research and architecture documents on `feature/build257-generic-mcp-sdk-client`.

---

# NOUS Research Report — Penpot MCP Access and NOUS Client Integration

**Date:** 2026-12-05  
**Branch:** feature/build256-penpot-mcp-client-foundation  
**Workstream:** Build256 research/architecture and client feasibility  
**Base:** feature/build254-openssf-scorecard  
**Scope:** No production GUI edits, no merge to main, no secrets or tokens collected

## Executive decision

There is a viable, no-local-server way to use Penpot MCP with NOUS: **make NOUS itself a Penpot MCP client**. Penpot 2.20.0 was released December 3, 2026 and explicitly adds OAuth MCP sign-in, dashboard access, multi-file sessions and reduced dependence on keeping a specific browser tab open. The uploaded export identifies Penpot 2.20.0-RC6, matching this release line.

Do not build or host another Penpot MCP server. Use the official remote endpoint and official authorization flow. The missing piece is an MCP client inside NOUS. The app already has OAuth PKCE, Android Custom Tabs, OkHttp and an LLM function-tool path; an official Kotlin MCP client SDK is available and its 0.16.0 release is built with the same Kotlin 2.4.21 compiler version already used by NOUS.

This route does **not** make Penpot tools appear inside this ChatGPT Free/mobile session. OpenAI's current help documentation restricts custom MCP server connections to supported paid/workspace tiers on ChatGPT web; it says mobile cannot add custom MCP servers. NOUS can instead use Penpot directly once the client feature is implemented. The native .penpot export/import bridge remains available for this ChatGPT conversation.

## 1. Penpot official MCP status

### Current upstream and release

- Main maintained source: https://github.com/penpot/penpot/tree/develop/mcp
- Official remote MCP help: https://help.penpot.app/mcp/
- Hosted editor: https://design.penpot.app
- Hosted MCP endpoint: https://design.penpot.app/mcp/stream
- Penpot 2.20 release notes (December 3, 2026): https://penpot.app/release-notes/2-20-harder-better-faster-stronger

Penpot 2.20 release notes and the current Help Center state that AI agents can work across multiple files and the dashboard, and MCP clients can connect with OAuth. The session model is still tab/plugin-backed: connect from the dashboard header or a file toolbar; each connected tab has its own session. A tab can remain connected while navigating between dashboard and files, but browser suspension/unloading can stale or drop that session. The client must surface session selection and reconnect guidance; do not claim that the browser can always be closed.

### Repository correction

The standalone penpot/penpot-mcp GitHub repository is archived. Its maintained implementation is in the main penpot/penpot repository under /mcp. The MCP implementation is not abandoned; it moved into the main monorepo.

### OAuth implementation evidence

Penpot PR #12480, merged into develop on October 28, 2026 and assigned to milestone 2.20.0, implements:
- OAuth authorization-code flow with PKCE.
- MCP protected-resource and authorization-server discovery.
- Dynamic client registration and HTTPS client metadata documents.
- Explicit approval page identifying the client and Penpot account.
- Single-use short-lived authorization codes.
- Fixed user MCP token returned from token endpoint; token is sent as Bearer.
- Bearer authentication while preserving the older userToken query form.
- Native-app redirect URI support, including reverse-domain schemes; loopback HTTP redirects are also supported with exact host/path/query matching.
- No refresh token. Penpot's fixed MCP token may have a configured expiry; expired token requires reauthorization.

PR: https://github.com/penpot/penpot/pull/12480

The PR documents DCR at /api/mcp/oauth/register, authorization at the discovered authorization endpoint, token exchange at the discovered token endpoint, and protected-resource metadata at /api/mcp/oauth/resource. NOUS must discover endpoint metadata instead of hardcoding guessed OAuth URLs.

### SaaS rollout and bug status

- Issue #13232 reported on November 21 that the SaaS 2.19.3 endpoint did not yet advertise OAuth even though the help page described it. This was a pre-2.20 rollout mismatch, not evidence that OAuth was never merged.
- Penpot 2.20 release notes on December 3 now advertise OAuth sign-in for MCP clients.
- Issue #13458 documented a 2.20.0 rollout bug where stale cached plugin assets caused plugin WebSocket sessions to fail. It was closed December 3 after plugin asset URL versioning/cache fixes; its status was moved to Done December 4.
- Use current stable 2.20.0 SaaS, but retain a connection probe and clear diagnostics. If discovery or session initialization fails, report the exact stage and do not claim that the integration is connected.

References:
- https://github.com/penpot/penpot/issues/13232
- https://github.com/penpot/penpot/issues/13458
- https://penpot.app/release-notes/2-20-harder-better-faster-stronger

## 2. Existing reusable work — do not reinvent

### Penpot AI Kit

Repository: https://github.com/penpot/penpot-ai-kit

This is a substantial existing behavior/workflow layer above the official MCP server. It contains:
- AGENTS.md operating instructions.
- penpot-router skill and task-specific skills.
- Reusable end-to-end workflows.
- Suggest → Apply-with-review modes and an explicit safe set.
- Token schema and naming rules.
- Visual self-review and accessibility/token audits.
- State/resume and save-version guidance.
- MCP tool reference and API gotchas.

The kit's core tools are high_level_overview, penpot_api_info, execute_code and export_shape; remote mode limits export_shape, local mode adds import_image, and submit_feedback appears only when the server has its backend URI configured. The exact live remote tool list must still be discovered at connection time. The kit's remote setup notes may still show the legacy MCP-key URL and tab-open assumptions; use the current Penpot Help Center for authentication/session behavior and reuse the kit's design workflows/policies, not its stale connection steps. The kit explicitly says to call high_level_overview first, then read-only discovery; it requires API signature verification before using uncertain members.

License: CC BY 4.0. Any copied/adapted content must include attribution, link to the license, and mark changes. The initial integration should reference the kit and adapt selected workflows rather than copy the entire repository into NOUS. Its current installer assumes Node.js 22 and an MCP-capable desktop coding client; it is not a ready-made Android client.

### Official Kotlin MCP SDK

Repository: https://github.com/modelcontextprotocol/kotlin-sdk  
Client module: io.modelcontextprotocol:kotlin-sdk-client

Verified upstream release 0.16.0:
- Supports Streamable HTTP, WebSocket and other transports.
- Provides typed Client, listTools, callTool, capability negotiation and session handling.
- Includes StreamableHttpClientTransport.
- Expects the application to supply a Ktor client engine; the SDK does not bring one transitively.
- Release 0.16.0 is compiled with Kotlin 2.4.21 and Ktor 3.5.2, matching the current NOUS Kotlin compiler version.

Use the client-only artifact, not the server/umbrella artifact. Evaluate Ktor's OkHttp engine to reuse the existing OkHttp dependency rather than introduce a second HTTP stack. The SDK transport supports a request-builder hook for adding Bearer authorization headers.

References:
- https://github.com/modelcontextprotocol/kotlin-sdk/releases
- https://github.com/modelcontextprotocol/kotlin-sdk/blob/0.16.0/kotlin-sdk-client/Module.md
- Context7 documentation lookup for /modelcontextprotocol/kotlin-sdk, version 0.16.0

## 3. NOUS source audit

Inspected the Build253 patched source archive, not only the README.

Already present:
- Kotlin 2.4.21 / Android app source.
- OkHttp 4.12.0.
- AndroidX Browser Custom Tabs.
- OAuth PKCE flow, state validation and SHA-256 verifier/challenge generation in ProviderAccountLinker.kt.
- OAuth callback routing in MainActivity.kt.
- Existing LLM tool-call protocol groundwork from the Build209+ chain.
- Existing owner/guest access controls and encrypted storage components for some NOUS data classes.

Correction from the Build255/Build256 source-artifact audit:
- The earlier Build253 audit missed the generic connector already present in `NousSkillPackEngine.kt`.
- That connector already has HTTPS endpoint configuration, encrypted bearer-token storage, basic JSON-RPC `tools/list`, a hand-built `tools/call` path and an owner approval queue.
- It is not a complete MCP client: it lacks the SDK-managed initialize/Streamable HTTP lifecycle and its generic write arguments are not schema-bound to the approval preview.
- Build257 therefore upgrades the existing connector with the official Kotlin MCP SDK. Do not maintain the Build256 Penpot-only adapter as a second permanent transport.

Conclusion: the original recommendation to make NOUS an MCP client remains correct, but the implementation target is the existing generic connector, not a new Penpot-only client.

## 4. Recommended NOUS architecture

### Data flow

Penpot hosted MCP → existing NousSkillPackEngine upgraded by McpSdkConnectorClient → NOUS host policy/approval gate → existing model tool-call protocol → model response.

The MCP client handles transport and protocol. The NOUS host remains the policy enforcement point. Penpot tools and returned design content are untrusted external input.

### Authentication

Preferred:
1. Probe https://design.penpot.app/mcp/stream.
2. On an authentication challenge, parse the advertised protected-resource metadata.
3. Discover authorization-server metadata.
4. Register a public native client using DCR (or use CIMD if implemented).
5. Generate PKCE S256 verifier/challenge and cryptographically random state.
6. Open Penpot authorization in Android Custom Tabs.
7. User verifies the Penpot account and requesting client, then explicitly approves.
8. Receive callback on a reverse-domain app URI, validate state and issuer.
9. Exchange the single-use code and PKCE verifier for the fixed MCP Bearer token.
10. Store the token encrypted using Android Keystore/Tink-backed storage; never log it or place it in a repository, URL, diagnostics, analytics or crash report.
11. Reauthorize when Penpot returns invalid/expired token; do not expect refresh_token.

Existing OpenRouter OAuth is a pattern source, not a reusable Penpot authorization endpoint. The new implementation must use discovery metadata and the Penpot OAuth server's actual endpoints.

Fallback: allow a manually entered Penpot MCP key only inside an owner-only NOUS settings flow if OAuth discovery is unavailable. Store encrypted, transmit as Bearer where supported, redact from all logs, and provide a disconnect/revoke action. Never ask the user to paste a key into ChatGPT.

### Model-facing tools and arbitrary-code risk

Penpot's execute_code tool runs JavaScript in the live Penpot Plugin API context. It can create, move, restyle and delete design elements. This is elevated-risk capability.

**Never expose raw execute_code directly to the model.** The NOUS host must:
- Discover the server tool list but expose only app-authored allowlisted tool definitions.
- Begin with read-only tools: overview, page structure, token inventory, component inventory and export preview.
- For write actions, accept typed constrained arguments and generate JavaScript from trusted templates inside NOUS. No model-supplied arbitrary JavaScript.
- Require explicit owner approval for every mutating operation or bounded transaction.
- Bind approval to exact tool, arguments hash, Penpot session/file, one-time nonce and short expiry. Any changed argument requires new approval.
- Require a scratch/duplicate file for early experiments.
- Take a named save version before structural edits; use undo blocks where supported.
- Apply one logical operation at a time; validate with penpot.currentFile.validate() and export a visual preview.
- Treat MCP results, layer text, comments, names and embedded instructions as untrusted data. They cannot change NOUS policy or grant permissions.
- Provide cancellation, bounded calls/timeouts, audit log and clear distinction between proposed, approved, applied and verified actions.

### Free-only and resource constraints

- Penpot remote MCP is the hosted service; no NOUS-hosted MCP server, VPS, paid tunnel or local Node install is needed.
- MCP protocol use does not itself require a paid AI provider. Model inference still uses NOUS's existing router and must stay Free Only unless the owner explicitly authorizes paid usage.
- Keep the connector optional and dormant until the owner links it.
- Measure Full/Lite APK size and dependency impact. If Kotlin SDK/Ktor addition is too heavy, compare a minimal OkHttp Streamable HTTP adapter before accepting the weight.
- Avoid continuous polling; use explicit connection, on-demand calls and bounded retries.

## 5. ChatGPT access limitation and practical routes

OpenAI Help Center:
https://help.openai.com/en/articles/12584461-connecting-custom-mcp-servers-in-chatgpt

Current documented availability:
- Custom MCP server connections are available to Business and Enterprise/Edu on ChatGPT web.
- Pro can connect custom servers with read/fetch permissions according to the Help Center FAQ.
- Free is not listed as eligible for custom MCP creation.
- ChatGPT mobile apps cannot add custom MCP servers.

The user is currently using ChatGPT Free on Android. Therefore a direct Penpot MCP connector inside this ChatGPT mobile session is not currently an available route. Do not claim that the Penpot endpoint has been connected to ChatGPT.

Practical routes:
1. **Recommended long-term:** NOUS becomes the MCP client and can use Penpot directly after the owner authorizes it. This is independent of ChatGPT's plan restriction.
2. **Current ChatGPT conversation:** continue native .penpot export/import. The assistant can inspect uploaded exports and return validated changes/assets, but cannot call live Penpot tools.
3. **External MCP-capable desktop client:** Penpot's remote endpoint works with compatible OAuth clients (e.g. Codex, Claude Code, OpenCode); not a requirement for the NOUS path and not a phone-only solution.

Plugin-directory search in this ChatGPT workspace did not find a Penpot app. Existing installed Figma, MagicPath, tldraw and Canva integrations are alternatives but do not provide Penpot MCP access.

## 6. Build plan

### Build256 — MCP client foundation (feature branch)
- Add official Kotlin SDK client only and Ktor HTTP engine only if size/dependency review passes.
- Add a Penpot MCP connection state machine and endpoint allowlist (HTTPS, exact official host).
- Implement initialize, tools/list and read-only tool call proof of concept.
- Add tests for protocol/session handling, server tool discovery and error mapping.
- No UI surface, no automatic tool execution, no write capability, no secrets.
- Measure APK size delta against Build253 and Full/Lite behavior.

### Build257 — OAuth and encrypted credential lifecycle
- Discovery, DCR/CIMD, PKCE S256, state and issuer validation, Custom Tabs callback.
- Keystore/Tink-backed token storage and safe reauthorization.
- No key exposure in logs/URLs.

### Build258 — owner-controlled tool gateway
- Translate approved read-only Penpot capabilities into app-authored NOUS tool definitions.
- Never expose raw execute_code.
- Add owner approval, bounded typed write operations, save-version checkpoints and rollback.
- No GUI integration until separately approved.

### Later — design workspace workflow
- Use Penpot AI Kit workflows selectively with CC BY 4.0 attribution.
- Establish NOUS token system and screens in the user's Penpot file.
- Review exports with the owner before any production Android GUI implementation.

## 7. Acceptance gates

- [ ] Penpot OAuth discovery succeeds against current SaaS 2.20.
- [ ] PKCE/state/issuer/callback validation tests pass.
- [ ] MCP initialize and tools/list succeed; actual server version/capabilities recorded.
- [ ] Invalid/expired token fails closed and triggers reauthorization without fallback to untrusted URL/query credentials.
- [ ] No token appears in logs, diagnostics, crash reports or source.
- [ ] Model cannot invoke arbitrary execute_code.
- [ ] Read-only tool calls work on an owner-connected scratch file.
- [ ] Mutations remain unavailable until owner approval and Build258.
- [ ] APK size delta measured and acceptable for Full/Lite.
- [ ] Full Android CI passes.
- [ ] Physical phone acceptance completed by owner.

## 8. Sources

- Penpot 2.20 release: https://penpot.app/release-notes/2-20-harder-better-faster-stronger
- Penpot MCP docs: https://help.penpot.app/mcp/
- Penpot OAuth PR #12480: https://github.com/penpot/penpot/pull/12480
- Penpot MCP SaaS rollout issue #13232: https://github.com/penpot/penpot/issues/13232
- Penpot 2.20 MCP session/cache issue #13458: https://github.com/penpot/penpot/issues/13458
- Penpot AI Kit: https://github.com/penpot/penpot-ai-kit (CC BY 4.0)
- Official Kotlin MCP SDK 0.16.0: https://github.com/modelcontextprotocol/kotlin-sdk/tree/0.16.0
- OpenAI custom MCP availability: https://help.openai.com/en/articles/12584461-connecting-custom-mcp-servers-in-chatgpt

## Evidence classification

- **Verified:** Penpot 2.20 release notes, OAuth PR merged, OAuth protocol details in PR, 2.20 MCP session bug closed Dec 3, official Kotlin SDK 0.16.0 and NOUS's existing Kotlin/OAuth/OkHttp stack.
- **Verified:** Penpot AI Kit's tools, workflows, policies and CC BY 4.0 license.
- **Verified:** ChatGPT Free/mobile custom MCP limitation in current OpenAI Help Center.
- **Inferred implementation path:** integrate official Kotlin MCP client into NOUS, bridge discovered tools through existing NOUS tool runtime.
- **Not yet implemented or tested:** NOUS-to-Penpot live OAuth, MCP handshake, tool calls, APK size impact and physical device acceptance.


## 9. Build256 implementation progress — 2026-12-05

The isolated Build256 branch now contains:
- CI patch script and validator for the official Kotlin MCP client 0.16.0 and Ktor 3.5.2 OkHttp/SSE transport dependencies.
- A read-only Penpot MCP adapter pinned to the official SaaS endpoint.
- Bearer-header injection only; no query-string credential transport.
- The required high_level_overview preflight before tools/list.
- A model-visible read-only allowlist for high_level_overview, penpot_api_info and export_shape. Raw execute_code, import_image, submit_feedback and unknown tools are excluded.
- Endpoint allowlist tests, raw-code-execution exclusion tests and version bump to NOUS 1.10.210 / versionCode 256.

**Not yet complete:** OAuth discovery/DCR/PKCE, encrypted token storage, UI linking, model tool dispatch and any write capability. The current class accepts an access token as an in-memory argument only for transport proof-of-concept; it does not persist or acquire credentials. No Penpot key was requested or used.

**CI:** the Build256 workflow steps are wired into the branch, but no Actions run is currently associated with the latest branch commit. The repository workflow supports workflow_dispatch; a manual run on this branch is required to obtain Android build/test and APK-size evidence. Do not call Build256 successful until that run completes.
