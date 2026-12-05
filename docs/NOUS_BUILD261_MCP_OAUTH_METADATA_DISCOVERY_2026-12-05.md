# NOUS Build261 — Bounded MCP OAuth metadata discovery

**Date:** December 5, 2026  
**Branch:** `feature/build261-mcp-oauth-metadata-discovery`  
**Base:** Build260 branch after the Build260 session-registry implementation and documentation  
**Target:** NOUS 1.10.215 / versionCode 261

## Objective

Build261 advances Penpot connectivity from static OAuth primitives to bounded metadata discovery. It does not start browser authorization, exchange tokens, persist credentials, connect a Penpot design tab, invoke tools, or write to a design.

## Research findings

1. Penpot's hosted remote MCP endpoint is `https://design.penpot.app/mcp/stream`. Its official help center documents OAuth sign-in as a supported hosted flow, but approval is separate from opening a file and choosing MCP → Connect.
2. Penpot self-hosted OAuth is deployment-dependent. The administrator must configure `PENPOT_MCP_AUTH_URI`; when unset, the documented path is an MCP key supplied as `userToken`. NOUS must inspect the actual metadata and never infer OAuth availability from a Penpot URL.
3. MCP authorization requires protected-resource metadata and authorization-server metadata discovery, exact resource/issuer binding, and PKCE S256. Native Android clients are public clients; authorization-server metadata must advertise the `none` token endpoint authentication method before NOUS attempts this flow.
4. The current 2026-07-28 MCP specification prefers issuer-bound pre-registration, then Client ID Metadata Documents (CIMD). Dynamic Client Registration is deprecated for new implementations. NOUS now defaults to owner setup when CIMD and pre-registration are unavailable; legacy DCR requires an explicit compatibility flag.
5. Metadata fetches are unauthenticated. The transport API has no credential/header argument, follows no automatic redirects, permits at most one same-origin HTTPS redirect, and caps JSON documents at 64 KiB.

## Build261 implementation

- Adds `McpOAuthMetadataDiscovery` with injectable HTTP transport for deterministic JVM tests.
- Derives protected-resource and authorization-server metadata candidates from the resource/issuer identifiers using the existing OAuth security helpers.
- Binds protected-resource metadata `resource` exactly to the configured MCP resource.
- Binds authorization-server metadata `issuer` exactly to the issuer advertised by the protected-resource metadata.
- Validates HTTPS endpoints, response types, PKCE S256 and public-client `none` token authentication.
- Reads CIMD support only from the authorization-server metadata field `client_id_metadata_document_supported`.
- Refuses cross-origin redirects, oversized bodies, non-JSON responses, unsafe endpoint URLs and mismatched issuer/resource values.
- Changes DCR selection to explicit opt-in; no DCR request is implemented or sent by this build.
- Adds regression coverage for valid discovery, issuer/resource mismatch, missing PKCE, missing public-client support, redirects, size limits and the credential-free transport contract.

## Live Penpot SaaS verification

A fresh unauthenticated MCP `initialize` request was sent to the official hosted endpoint. It returned HTTP 401 with this challenge (no credentials supplied and no tools invoked):

`Bearer resource_metadata="https://design.penpot.app/api/mcp/oauth/resource", scope="mcp"`

The exact challenged resource-metadata URL returned JSON confirming:
- `resource`: `https://design.penpot.app/mcp/stream`
- `authorization_servers`: `https://design.penpot.app/api/mcp/oauth`
- `scopes_supported`: `mcp`
- `bearer_methods_supported`: `header`

The issuer-specific Authorization Server Metadata URL returned JSON confirming:
- issuer: `https://design.penpot.app/api/mcp/oauth`
- authorization endpoint: `https://design.penpot.app/api/mcp/oauth/authorize`
- token endpoint: `https://design.penpot.app/api/mcp/oauth/token`
- authorization-code grant and response type
- PKCE `S256`
- public-client token authentication `none`
- `client_id_metadata_document_supported: true`
- `authorization_response_iss_parameter_supported: true`

This resolves the earlier uncertainty: hosted Penpot exposes a non-well-known protected-resource metadata URL through its live `WWW-Authenticate` challenge, while its authorization-server metadata is available at the issuer-specific RFC 8414 path. The Build261 API accepts that challenged metadata URL and enforces same-origin binding.


## CIMD hosting and native callback research

Penpot's source implementation adds two requirements that materially affect Build262:
- Native-app custom schemes must be reverse-domain (the scheme must contain a dot and the URI must be hierarchical). Existing `aetherai://oauth/callback` is therefore not accepted by Penpot.
- Penpot fetches CIMD documents from the exact HTTPS `client_id` URL, requires an `application/json` response, does not follow redirects for that fetch, caps the body at 65,536 bytes, and verifies that the document's `client_id` exactly matches the requested URL.

A free hosting experiment found:
- `raw.githubusercontent.com` returns `text/plain`, so it does not satisfy Penpot's MIME check.
- GitHub Pages is not currently published for this repository (404).
- jsDelivr serves the document as `application/json; charset=utf-8` with HTTP 200.

A dedicated public metadata branch, `penpot-cimd-v3`, now serves this verified document URL:
`https://cdn.jsdelivr.net/gh/rjmjr69/Nous@penpot-cimd-v3/oauth/penpot-client-metadata.json`

The document contains only public client metadata, no secrets or user tokens. It identifies NOUS, advertises the authorization-code grant and public-client method `none`, and registers the proposed reverse-domain callback `com.aetherai.app://oauth/callback`. Keep this branch/path stable; changing the URL changes the OAuth client identifier.

Build262 should add the reverse-domain Penpot callback as a separate Android intent filter and dispatcher route while preserving the existing OpenRouter `aetherai://oauth/callback` flow. The dispatcher must validate one-use state and the issuer parameter before token exchange. Full details and source evidence: `docs/NOUS_PENPOT_CIMD_HOSTING_RESEARCH_2026-12-05.md` on branch `penpot-cimd-v3`.


## Important limits

- Live Penpot OAuth metadata discovery is now independently verified, but the Build261 Android implementation still needs a successful CI run and a real owner-authorized browser/token exchange test.
- No OAuth callback, browser launch, code exchange, token storage, MCP authenticated connection, session inventory request or design inspection is included.
- The metadata discovery call is synchronous and must be invoked from an IO dispatcher.
- No raw server body or credential is written to diagnostics.
- DCR is not automatically attempted, even when a registration endpoint is advertised.

## CI acceptance

The Build261 branch adds the patcher and validator to the Android workflow. Acceptance requires the validator, Full/Lite compilation and unit tests, CodeQL, Lint and APK packaging to finish. Physical-device and live Penpot acceptance remain separate gates.

## Next stages

- **Build262:** issuer-bound OAuth callback, PKCE exchange and purpose-bound encrypted token lifecycle, reusing the existing Custom Tabs and Android Keystore/Tink infrastructure without reusing OpenRouter's permissive callback validation.
- **Build263:** connect live Penpot session inventory, require explicit owner selection, and pass the exact selected session ID through SDK request options.
- **Build264:** host-authored typed read-only Penpot operations. Raw model-authored `execute_code` remains blocked.
- **Later:** design-system extraction and controlled design operations only after preview, exact-scope approval, reversible writes and post-write verification.

## Sources

- Penpot MCP help center: https://help.penpot.app/mcp/
- Penpot MCP configuration / `PENPOT_MCP_AUTH_URI`: https://github.com/penpot/penpot/blob/develop/docs/technical-guide/configuration.md
- MCP authorization specification (2026-07-28): https://github.com/modelcontextprotocol/modelcontextprotocol/blob/main/docs/specification/2026-07-28/basic/authorization/index.mdx
- MCP client registration specification: https://github.com/modelcontextprotocol/modelcontextprotocol/blob/main/docs/specification/2026-07-28/basic/authorization/client-registration.mdx
- OAuth Protected Resource Metadata, RFC 9728: https://www.rfc-editor.org/rfc/rfc9728
- OAuth Authorization Server Metadata, RFC 8414: https://www.rfc-editor.org/rfc/rfc8414


## Build261 CI acceptance — completed

- Workflow: https://github.com/rjmjr69/Nous/actions/runs/47537928310
- Commit: `d297474b6891bcba36f1e965dcf4644f91bcb3f4`
- Full Debug: 414 tests, 0 failures, 0 errors, 0 skipped.
- Lite Debug: 414 tests, 0 failures, 0 errors, 0 skipped.
- The 11 Build261 metadata-discovery tests passed in both variants.
- CodeQL completed successfully.
- Android Lint: 176 advisory warnings, 0 errors; no findings in Build261 metadata discovery or the new Build260 Penpot session-registry files.
- Full Debug APK: 48,807,037 bytes; SHA-256 `b4cc1701461ae111e1f49f82b882dd9dab92142f16fbf119c8c79217818441cf`.
- Lite Debug APK: 25,993,135 bytes; SHA-256 `129c5a805af0963e960f95dd8b315c8e53d04f2009fce9bf3812e30167eddbdd`.
- Artifacts: source `15940935178`, diagnostics `15940731053`, Full/Lite APKs `15940701199`; expiration January 4, 2027.

The artifacts are debug builds, not release-signed distribution packages. Real Penpot owner consent, token exchange and physical-device callback testing remain separate acceptance gates.
