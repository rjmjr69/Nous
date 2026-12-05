# NOUS Penpot CIMD hosting and native redirect research

**Date:** December 5, 2026  
**Serving branch:** `penpot-cimd-v3`  
**Purpose:** Verify a free HTTPS JSON host for the public NOUS OAuth Client ID Metadata Document and inspect Penpot's actual OAuth implementation.

## Penpot source requirements

Reviewed Penpot's actual MCP OAuth implementation:
- https://github.com/penpot/penpot/blob/0d61912b53039397b08cd8535097566d9ae8c51d/backend/src/app/mcp/oauth_clients.clj
- https://github.com/penpot/penpot/blob/0d61912b53039397b08cd8535097566d9ae8c51d/backend/src/app/http/mcp_oauth.clj
- https://github.com/penpot/penpot/blob/0d61912b53039397b08cd8535097566d9ae8c51d/mcp/packages/server/src/McpAuthentication.ts

Penpot's source confirms:
- CIMD is fetched from the exact HTTPS `client_id` URL; redirects are not followed.
- The response must use `application/json`; body size is capped at 65,536 bytes and fetch time is bounded.
- The JSON `client_id` must exactly match the requested URL.
- Native-app custom schemes must be reverse-domain (contain a dot) and hierarchical.
- The document must advertise the authorization-code grant, code response type, and public-client authentication method `none`; the accepted scope is `mcp`.
- The authorization request must bind the exact redirect URI and resource, use PKCE S256, `response_type=code`, and `scope=mcp`.
- Approval occurs in the Penpot browser session. Token exchange verifies PKCE and returns Penpot's existing MCP user token. OAuth approval does not connect a design file; the owner must still open a file and choose MCP → Connect.

## Hosting tests

| Host | Observed result | Decision |
|---|---|---|
| `raw.githubusercontent.com` | HTTP 200, `text/plain; charset=utf-8` | Rejected by Penpot's MIME check |
| GitHub Pages | HTTP 404; no Pages site currently published | Not available without enabling Pages |
| jsDelivr GitHub CDN | HTTP 200, `application/json; charset=utf-8` | Verified working static JSON host |

## Active public client metadata URL

`https://cdn.jsdelivr.net/gh/rjmjr69/Nous@penpot-cimd-v3/oauth/penpot-client-metadata.json`

The document's `client_id` exactly matches that URL. It contains:
- `client_name`: `NOUS`
- `redirect_uris`: `com.aetherai.app://oauth/callback`
- `grant_types`: `authorization_code`
- `response_types`: `code`
- `token_endpoint_auth_method`: `none`
- `scope`: `mcp`

The document is public application metadata only. It contains no user tokens, client secret, PKCE verifier, personal data or owner credential. Preserve the serving branch and file path: changing the URL changes the OAuth client identifier. If the file changes, purge jsDelivr's CDN cache and re-fetch the exact URL to verify the content and MIME type before use.

## Callback compatibility

The existing OpenRouter callback remains `aetherai://oauth/callback`.

Penpot's native-client validation rejects that scheme because it is not reverse-domain. The separate Penpot callback is:

`com.aetherai.app://oauth/callback`

This matches the reverse-domain hierarchical URI form already exercised by the existing MCP OAuth security tests. Build262 should add a separate Android manifest intent filter and callback dispatcher for this scheme while preserving the OpenRouter callback unchanged.

## Build262 requirements

1. Use the exact CIMD URL above; no DCR registration request is needed.
2. Reuse Android Custom Tabs and Android Keystore/Tink, with separate purpose-bound encrypted storage for pending PKCE and the final Penpot token.
3. Require and validate the `iss` callback parameter because Penpot advertises `authorization_response_iss_parameter_supported=true`.
4. Consume callback state exactly once, reject duplicate query parameters, verify exact redirect URI, resource and issuer, and exchange only after validation.
5. Token exchange is a public-client form POST with `grant_type=authorization_code`, code, exact redirect URI, CIMD client ID, code verifier and resource; no client secret.
6. Never put tokens in URLs, logs, model context, diagnostics, SharedPreferences plaintext or the CIMD document.
7. Require explicit owner action to start browser authorization and separate owner action to connect a Penpot design tab.

## Verification performed

- Live unauthenticated Penpot MCP initialize returned HTTP 401 with `resource_metadata="https://design.penpot.app/api/mcp/oauth/resource"`.
- Live resource metadata binds `https://design.penpot.app/mcp/stream` to issuer `https://design.penpot.app/api/mcp/oauth` and scope `mcp`.
- Live authorization-server metadata advertises authorization code, PKCE S256, public-client `none`, CIMD and RFC9207 `iss`.
- The jsDelivr document was fetched successfully with HTTP 200 and `application/json; charset=utf-8`; its JSON contains the exact self-referential client ID and reverse-domain callback.
- No Penpot account was logged into, no user consent was submitted, no token was requested and no design tool was invoked.
