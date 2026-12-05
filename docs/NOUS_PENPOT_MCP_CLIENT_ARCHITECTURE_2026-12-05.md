# NOUS Penpot MCP Client Architecture — Superseding Update

**Date:** 2026-12-05  
**Branch:** `feature/build257-generic-mcp-sdk-client`  
**Status:** Build257 implementation staged; CI pending.

## Decision

Use the existing NOUS generic MCP connector in `NousSkillPackEngine.kt`. Do not maintain a second Penpot-only client.

The earlier Build256 architecture experiment was based on a Build253 audit that missed the generic connector already present in the source archive. The Build255 source audit and the downloaded Build256 source artifact confirm that NOUS already has:
- connector definitions and skill-pack routing;
- Tink AEAD encryption backed by Android Keystore for bearer credentials;
- HTTPS enforcement;
- read-only connector discovery;
- owner approval queue and audit records for mutating actions.

The existing connector is incomplete: it hand-builds JSON-RPC requests and does not perform the full MCP initialization/Streamable HTTP lifecycle. Build257 replaces that protocol layer with the official Kotlin MCP SDK.

## Layered design

1. **Generic transport:** official Kotlin SDK `Client` and `StreamableHttpClientTransport`, Ktor OkHttp engine and SSE plugin. Existing GET/POST connectors remain separate.
2. **Credential boundary:** existing encrypted connector-token storage. Send credentials only as `Authorization: Bearer`; reject URL query credentials and never log tokens.
3. **Host-authored profiles:** Context7 resolve/query and Penpot overview-first discovery. Unknown MCP servers can be listed, but arbitrary model-directed calls are not enabled.
4. **Untrusted content boundary:** tool descriptions, schemas, resource text and results are data only. Injected connector results carry an explicit untrusted-data warning.
5. **Owner authority:** MCP writes are disabled until NOUS can display and bind the exact schema-validated arguments, target and session to a short-lived single-use approval. No generic `execute_code` path exists.

## Penpot-specific policy

- Endpoint: `https://design.penpot.app/mcp/stream`.
- Call `high_level_overview` before listing any other Penpot tools.
- Candidate read-only tools: `high_level_overview`, `penpot_api_info`, `export_shape`.
- `penpot_api_info` and `export_shape` need typed argument mappings before invocation.
- `execute_code` is permanently excluded from model-visible tools; `import_image`, `submit_feedback` and unknown tools are not enabled.
- The browser/plugin session is tied to a Penpot tab. Tab suspension/unloading can stale the session. Multiple connected files require explicit session selection.

## Protocol compatibility

Kotlin MCP SDK 0.16.0 advertises `2025-11-25` as its latest supported protocol version. It does not yet implement the newer `2026-07-28` stateless request model in its client transport. Penpot's current server uses the modern TypeScript MCP server with an automatic legacy compatibility path. Treat compatibility as a hypothesis until the hosted endpoint is tested with a real owner-authorized session.

Do not hand-roll a second full MCP protocol stack. Monitor the official Kotlin SDK release for modern protocol support and upgrade when available.

## Deferred stages

- OAuth resource metadata, authorization-server discovery, PKCE and callback validation, reusing `ProviderAccountLinker`.
- Explicit Penpot session discovery/selection and reconnect handling.
- Typed read-only argument mappings for API info and export.
- Host-authored reversible design operations with exact owner approval.
- Device acceptance and release integration.

## Evidence and related documents

- `docs/NOUS_MCP_GENERIC_CONNECTOR_RESEARCH_BUILD257_2026-12-05.md`
- `docs/NOUS_PENPOT_HOSTED_MCP_CONNECTION_RUNBOOK_2026-12-05.md`
- `docs/NOUS_RESEARCH_REPORT_BUILD255_ENCRYPTED_OWNER_MEMORY_CONVERSATIONS_2026-12-05.md`
- [Official Kotlin MCP SDK 0.16.0](https://github.com/modelcontextprotocol/kotlin-sdk/tree/0.16.0)
- [Penpot MCP server implementation](https://github.com/penpot/penpot/tree/develop/mcp)

## December 5, 2026 — Verified Build259 and Build260 design correction

- Build257 generic MCP SDK client, Build258 OAuth discovery/PKCE primitives and Build259 OAuth challenge/issuer/registration policy are now present in the verified Build259 CI sequence. Run #920 passed.
- Build260 adds a bounded in-memory Penpot session registry with explicit owner selection and reconnect/auth-required states. Run #921 has passed the Build260 patcher and source validator; Android build/test/security/artifact gates remain in progress at the time of this update.
- Penpot's current tool reference documents that `execute_code` is the only core tool for deep design-structure reads and all canvas mutations. It accepts a `sessionId` argument. This is not the MCP transport's `Mcp-Session-Id` header. A strict raw-code block remains mandatory, but future read access requires an app-authored typed adapter that emits only fixed, reviewed JavaScript templates with validated JSON arguments and an explicit owner-selected Penpot session.
- The existing Build257 client currently performs overview/discovery only; typed argument mappings for `penpot_api_info`/ `export_shape` and deep page/component/token reads are not yet implemented. Do not claim otherwise.
- See `docs/NOUS_PENPOT_SAFE_READ_ONLY_EXECUTION_DESIGN_2026-12-05.md` and `docs/NOUS_BUILD260_PENPOT_SESSION_REGISTRY_2026-12-05.md`.

