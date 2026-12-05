# NOUS Penpot CIMD hosting and native redirect research

**Date:** December 5, 2026  
**Research branch:** `penpot-cimd-hosting`  
**Purpose:** Find a free HTTPS JSON host for the public NOUS OAuth Client ID Metadata Document and verify Penpot's real implementation requirements.

## Verified Penpot implementation requirements

Source reviewed at the current Penpot MCP OAuth implementation:
- https://github.com/penpot/penpot/blob/0d61912b53039397b08cd8535097566d9ae8c51d/backend/src/app/mcp/oauth_clients.clj
- https://github.com/penpot/penpot/blob/0d61912b53039397b08cd8535097566d9ae8c51d/backend/src/app/http/mcp_oauth.clj
- https://github.com/penpot/penpot/blob/0d61912b53039397b08cd8535097566d9ae8c51d/mcp/packages/server/src/McpAuthentication.ts

The source confirms:
- CIMD metadata is fetched by the Penpot authorization server from the exact HTTPS `client_id` URL.
- The document must respond with `application/json`; Penpot does not follow redirects for this fetch.
- Maximum metadata body is 65,536 bytes and fetch time is bounded.
- The document's `client_id` must exactly equal the URL used in the authorization request.
- `redirect_uris` must contain 1–20 valid callbacks.
- Native applications must use a reverse-domain URI scheme. Penpot's source checks that the custom scheme contains a dot and that the URI is hierarchical.
- CIMD metadata must include the authorization-code grant, code response type and public-client token method `none`; the requested scope is `mcp`.
- Authorization requests require exact registered redirect URI, `response_type=code`, PKCE `S256`, a 43-character challenge, `scope=mcp`, exact resource identifier and bounded state.
- The authorization page is bound to the logged-in Penpot session. Approval creates a one-use code; the token endpoint verifies PKCE and returns Penpot's existing MCP user token.
- OAuth approval does not connect a design file. The owner must still open the file and choose MCP → Connect.

## Hosting experiment

| Host | Observed result | Suitable? |
|---|---|---|
| `raw.githubusercontent.com` | HTTP 200, `text/plain; charset=utf-8` | No — Penpot requires `application/json` |
| GitHub Pages | HTTP 404; no Pages site currently published for the repository | Not yet |
| jsDelivr GitHub CDN | HTTP 200, `application/json; charset=utf-8` | Yes, for a public static CIMD document |

Verified public metadata URL:

`https://cdn.jsdelivr.net/gh/rjmjr69/Nous@penpot-cimd-hosting/oauth/penpot-client-metadata.json`

The file's `client_id` exactly matches that URL and contains:
- `client_name`: `NOUS`
- `redirect_uris`: `com.aetherai.app://oauth/callback`
- `grant_types`: `authorization_code`
- `response_types`: `code`
- `token_endpoint_auth_method`: `none`
- `scope`: `mcp`

The file is public application metadata only. It contains no user token, secret, PKCE verifier, personal data or owner credential. Keep this hosting branch and its metadata path stable; changing the URL changes the CIMD client identifier.

## Callback compatibility correction

Existing NOUS OpenRouter callback: `aetherai://oauth/callback`.

Penpot rejects that custom scheme because it is not reverse-domain. Proposed separate Penpot callback:

`com.aetherai.app://oauth/callback`

Keep the existing OpenRouter redirect unchanged. Build262 should add a second manifest intent filter and a strict callback dispatcher that routes the reverse-domain callback only to a pending Penpot authorization. It must bind state and `iss`, reject duplicate query keys, consume pending authorization exactly once and exchange the code only after validation.

## Build262 architecture requirements

1. Keep OAuth browser authorization separate from MCP transport connection, Penpot tab connection, owner session selection and tool permissions.
2. Use the existing Android Custom Tabs support and Android Keystore/Tink vault; do not reuse OpenRouter's permissive blank-state helper.
3. Store pending PKCE state/verifier in a short-lived, purpose-bound encrypted envelope; persist the resulting access token separately with a different vault purpose.
4. Token exchange is a public-client form POST with `grant_type=authorization_code`, exact redirect URI, CIMD client ID, code verifier and exact resource. No client secret.
5. Verify Penpot's `iss` response parameter because its live metadata advertises `authorization_response_iss_parameter_supported=true`.
6. Never put tokens in URLs, logs, model context, diagnostics, shared preferences or the CIMD document.
7. Require explicit owner action to start authorization and explicit owner confirmation before connecting any Penpot design tab.

## Evidence

- Live Penpot 401 challenge: `Bearer resource_metadata="https://design.penpot.app/api/mcp/oauth/resource", scope="mcp"`.
- Live protected-resource metadata identifies `https://design.penpot.app/mcp/stream` and issuer `https://design.penpot.app/api/mcp/oauth`.
- Live authorization-server metadata advertises PKCE S256, public-client `none`, CIMD, authorization code and RFC9207 `iss`.
- Live jsDelivr fetch verified HTTP 200 and `application/json; charset=utf-8`.

No Penpot account was logged into, no user consent was submitted, no token was requested, and no design tool was invoked during this research.
