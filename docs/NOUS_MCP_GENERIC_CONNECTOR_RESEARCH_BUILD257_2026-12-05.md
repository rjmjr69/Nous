# NOUS Research Report — Generic MCP Client Upgrade and Penpot Reuse

**Date:** 2026-12-05  
**Branch:** `feature/build257-generic-mcp-sdk-client`  
**Target:** NOUS 1.10.211 / versionCode 257  
**Base:** `feature/build255-encrypted-owner-memory-conversations`  
**Status:** Implementation staged; Build257 CI has not yet been dispatched. No APK or device acceptance is claimed.

## Executive decision

Do not add a second Penpot-only MCP client. NOUS already contains a generic connector in `NousSkillPackEngine.kt`. The correct route is to upgrade that connector with the official Kotlin MCP SDK, retain the existing Android Keystore/Tink credential storage and owner-control boundary, and add Penpot as a host-authored profile/skill pack.

Build256's Penpot-specific client remains an isolated compatibility experiment. Its corrected workflow has passed Android compilation/unit tests and CodeQL so far, but Android Lint is still running. It should not be merged as a second permanent MCP implementation.

## 1. Source audit: what NOUS already has

The Build256 CI source artifact was downloaded and inspected directly. The source archive contains:

- `NousSkillPackEngine.kt`: generic connector configuration, connector management, read-only discovery, skill-pack routing, pending owner approval and audit records.
- `ProviderAccountLinker.kt`: existing Android Custom Tabs, OAuth PKCE and callback/state-validation patterns that can be reused for a future Penpot authorization flow.
- `NousSkillPackEngineTest.kt`: pack matching, serialization, HTTPS policy and webhook payload tests, but no MCP lifecycle/transport tests.

### Existing connector behavior

- Connector credentials are stored with Tink AEAD backed by Android Keystore. The connector ID is used as associated data.
- The built-in Context7 connector already points at `https://mcp.context7.com/mcp`, with tool name `resolve-library-id`.
- The current read-only MCP path sends a hand-written JSON-RPC `tools/list` POST and rejects a nonblank tool name. It does not initialize a client session, parse Streamable HTTP responses, or execute the configured read-only Context7 workflow.
- The current mutating MCP path hand-builds `tools/call` with generic `query`, `input`, and `libraryName` arguments. It does not validate those arguments against the server's tool schema or bind the actual serialized arguments to the owner approval preview.
- Therefore the existing connector is a useful security/configuration foundation, but not a complete MCP client. The built-in Context7 tool configuration is not sufficient to perform its documented resolve-then-query workflow.

## 2. Upstream components reused

### Official Kotlin MCP SDK

Use `io.modelcontextprotocol:kotlin-sdk-client:0.16.0` with `StreamableHttpClientTransport`, Ktor's OkHttp engine and the SSE plugin supplied by Ktor client core.

The SDK provides the client lifecycle and typed APIs: `Client.connect`, `listTools`, `callTool`, and `close`. This replaces NOUS's hand-written JSON-RPC transport instead of duplicating it.

**Protocol-version limitation:** the 0.16.0 source declares `LATEST_PROTOCOL_VERSION = "2025-11-25"` and supported versions through 2025-11-25. Experimental newer protocol types are not yet wired into the SDK client. It must not be described as full 2026-07-28 protocol support.

### Penpot server compatibility

The current Penpot server package uses `@modelcontextprotocol/server` 2.4.0 and its `createMcpHandler` Streamable HTTP handler with automatic response mode and a legacy stateless compatibility path. This is a plausible compatibility route for the Kotlin SDK's 2025-era client, but it is not proof of live SaaS compatibility. Test the exact hosted endpoint before enabling the profile.

Penpot's authentication layer accepts a Bearer token and also contains a legacy query-token path. NOUS must use the Bearer header only; never place a token in the endpoint URL, diagnostics or model context.

### Existing design assets

- Reuse the official [Penpot AI Kit](https://github.com/penpot/penpot-ai-kit) for design-system, token, accessibility, consistency and review workflows. Its guidance should be adapted with attribution where required, not reimplemented as a second design methodology.
- Reuse the community [Penpot MCP skill](https://github.com/ar27111994/penpot-mcp) as an implementation reference for small reversible changes and read/plan/write/verify sequencing. Treat it as an example skill, not a substitute for Penpot's official API or authentication documentation.
- The archived standalone `penpot/penpot-mcp` repository is not the maintained implementation; current server code is in the Penpot monorepo under `mcp/`.

## 3. Build257 implementation staged

### Generic transport

- The existing `NousSkillPackEngine` now delegates MCP discovery to the official Kotlin SDK Streamable HTTP client.
- Existing GET/POST connector paths remain separate.
- The built-in Context7 profile is pinned to its official HTTPS endpoint. Its read-only flow performs `resolve-library-id` followed by `query-docs`; use `/docs Ktor [question]` or `/docs Android [question]` so the library name is the first token.
- Unknown generic MCP servers can be discovered, but arbitrary tool calls are not exposed merely because a server advertises a tool.

### Penpot profile policy

- Exact hosted endpoint: `https://design.penpot.app/mcp/stream`.
- The client calls `high_level_overview` before listing any other Penpot tools.
- Only `high_level_overview`, `penpot_api_info` and `export_shape` are listed as candidate read-only capabilities. Typed argument mappings are still required before the latter two can be invoked.
- `execute_code` is never model-visible or callable through this generic read-only path.
- `import_image`, `submit_feedback` and unknown tools are not enabled by this profile.
- MCP write actions are fail-closed in Build257. The old generic JSON-RPC write path is disabled because it did not bind exact schema-validated arguments to the owner's approval preview. No pending write is queued by the new path.
- Connector output is explicitly marked as untrusted external data in the injected model context.

### Scope deliberately not included

- No production GUI changes.
- No Penpot OAuth/DCR/CIMD callback or credential onboarding in Build257. The existing encrypted connector-token store is reused; do not send a token in chat.
- No persistent MCP connection/session manager yet.
- No raw JavaScript execution, no model-authored Penpot scripts and no automatic paid inference.

## 4. Protocol and security findings

1. MCP tool annotations such as `readOnlyHint` are hints, not authority. The client must not grant permission based only on server-supplied annotations.
2. The app remains the reference monitor. Tool descriptions, schemas, resource contents and results are untrusted input.
3. A read-only profile is a host-owned allowlist of endpoint and tool names, not a server claim.
4. Consequential writes require exact typed arguments, a target/session binding, an owner-visible preview, short-lived single-use approval and an audit result.
5. Penpot `execute_code` runs JavaScript in the live design context. It must remain unavailable to the model; future writes must use host-authored, bounded templates.
6. Penpot browser/plugin sessions are tied to active Penpot tabs. Dashboard/file navigation may preserve a session, but tab suspension/unloading can stale it. A later session manager must show available sessions and require owner selection; never silently choose among multiple files.
7. The 2026-07-28 MCP protocol is newer than Kotlin SDK 0.16.0. Use the SDK's legacy compatibility path where the server supports it; do not claim modern stateless support until an official SDK release implements it or a separately reviewed adapter passes protocol conformance tests.

## 5. CI and branch status

- **Build251:** run #863 passed.
- **Build252:** run #864 passed.
- **Build253:** run #865 passed.
- **Build254:** OpenSSF Scorecard is a separate CI/security branch; no default-branch score exists until owner-approved integration and a completed run.
- **Build255:** encrypted owner memory/conversation work is on its own branch. Run #878 is the pending verification gate in the current handoff; do not claim APK success until confirmed.
- **Build256:** original run #882 failed because the patcher declared a nonexistent separate Ktor SSE artifact. The dependency was removed. Corrected run #884 completed successfully: APK build/unit tests, CodeQL, Android Lint and artifact uploads all passed. Full debug APK: 46.50 MiB; Lite debug APK: 24.74 MiB. Debug artifacts only; no production signing or device acceptance.
- **Build257:** branch and patcher/validator are staged. GitHub Actions must be manually dispatched against `feature/build257-generic-mcp-sdk-client`; the default branch's push filter does not yet include this branch. CI result is pending.

## 6. Next work

1. Complete Build256 run #884 and record final lint/artifact result.
2. Verify Build255 run #878 before treating its encrypted-memory source as a reliable base.
3. Dispatch Build257 and repair any SDK/Ktor/API compile or unit-test failures.
4. Run a read-only Context7 end-to-end test using the built-in profile.
5. Test the Penpot 2.20 hosted endpoint with an owner-authorized credential entered only inside NOUS; verify initialize/legacy fallback, overview-first behavior and file-session selection.
6. Build258: reuse `ProviderAccountLinker` PKCE/state/Custom Tabs patterns for Penpot resource metadata, authorization-server metadata, issuer validation, callback and encrypted token lifecycle. Do not add a new OAuth library until the existing flow is audited.
7. Build259: add explicit Penpot session discovery/selection and schema-bound read-only argument mappings.
8. Build260: add a small set of host-authored, reversible Penpot write templates with exact approval binding. Raw `execute_code` remains blocked.
9. Monitor official Kotlin SDK releases for 2026-07-28 protocol support; upgrade rather than forking the protocol implementation.

## Sources for further research

- [Kotlin MCP SDK 0.16.0](https://github.com/modelcontextprotocol/kotlin-sdk/tree/0.16.0)
- [Kotlin SDK protocol-version constants](https://github.com/modelcontextprotocol/kotlin-sdk/blob/0.16.0/kotlin-sdk-core/src/commonMain/kotlin/io/modelcontextprotocol/kotlin/sdk/types/common.kt)
- [Kotlin SDK tool types and annotation security warning](https://github.com/modelcontextprotocol/kotlin-sdk/blob/0.16.0/kotlin-sdk-core/src/commonMain/kotlin/io/modelcontextprotocol/kotlin/sdk/types/tools.kt)
- [Penpot MCP server handler](https://github.com/penpot/penpot/blob/develop/mcp/packages/server/src/PenpotMcpServer.ts)
- [Penpot MCP authentication](https://github.com/penpot/penpot/blob/develop/mcp/packages/server/src/McpAuthentication.ts)
- [Penpot MCP server package dependencies](https://github.com/penpot/penpot/blob/develop/mcp/packages/server/package.json)
- [Penpot AI Kit](https://github.com/penpot/penpot-ai-kit)
- [Community Penpot MCP skill](https://github.com/ar27111994/penpot-mcp)
- [Build256 corrected workflow #884](https://github.com/rjmjr69/Nous/actions/runs/47483597943)
- [Build253 workflow #865](https://github.com/rjmjr69/Nous/actions/runs/47478267810)
