# NOUS Build262 — Penpot OAuth PKCE and encrypted token lifecycle

**Date:** December 5, 2026  
**Branch:** `feature/build262-penpot-oauth-pkce-vault`  
**Base:** Build261 source commit `d297474b6891bcba36f1e965dcf4644f91bcb3f4`  
**Target:** NOUS 1.10.216 / versionCode 262

## Objective

Complete the native OAuth authorization-code exchange for the verified Penpot hosted MCP service without changing the existing OpenRouter callback. Keep owner authorization, MCP transport authentication, Penpot design-tab connection and tool permission as separate states.

## Verified implementation inputs

- Protected resource: `https://design.penpot.app/mcp/stream`
- Challenge metadata URL: `https://design.penpot.app/api/mcp/oauth/resource`
- Issuer: `https://design.penpot.app/api/mcp/oauth`
- Authorization endpoint: `https://design.penpot.app/api/mcp/oauth/authorize`
- Token endpoint: `https://design.penpot.app/api/mcp/oauth/token`
- Client ID (public CIMD URL): `https://cdn.jsdelivr.net/gh/rjmjr69/Nous@penpot-cimd-v3/oauth/penpot-client-metadata.json`
- Reverse-domain Android callback: `com.aetherai.app://oauth/callback`
- Scope: `mcp`
- PKCE: `S256`; RFC 9207 `iss` parameter required.

The public CIMD file contains only application metadata. It contains no secret or user credential. Penpot resolves the CIMD document again during token exchange, so the URL and document must remain stable across the whole authorization. Do not move, rename or edit the serving branch/path without treating it as a new client identifier and purging/revalidating the CDN cache.

## Build262 implementation

- Adds a flow builder that accepts only verified metadata for the configured Penpot hosted resource and issuer, requires CIMD and RFC 9207 issuer protection, intersects supported scopes and creates an authorization-code PKCE request.
- Adds a separate reverse-domain Android callback intent filter and dispatch route. The existing `aetherai://oauth/callback` OpenRouter route remains in place.
- Adds a strict callback validator that checks exact Android-matchable reverse-domain redirect URI, one-use state, exact issuer, code and pending-flow lifetime; duplicate query parameters are rejected. Authorization and token endpoints are constrained to the verified issuer origin.
- Persists pending PKCE data in an Android Keystore/Tink encrypted envelope using purpose `mcp_oauth_pending_v1`. The ciphertext is consumed before callback validation to prevent replay.
- Exchanges authorization codes as a public client: grant type, code, redirect URI, CIMD client ID, verifier and resource. No client secret or bearer Authorization header is sent.
- Bounds the token response, requires Bearer token type and `mcp` scope, and validates optional token lifetime. Penpot's current response omits `expires_in` and refresh tokens; NOUS therefore treats token validity as server-managed and requires a new owner authorization if the server later rejects it.
- Stores the resulting Penpot access token in a separate purpose-bound encrypted envelope `mcp_oauth_tokens_v1`, with read-back verification. SharedPreferences contains ciphertext only.
- Adds an explicit owner-mode “Connect Penpot (OAuth)” action and “Disconnect Penpot account” control. Guest/locked mode cannot start or complete the flow.
- Clearly tells the owner that OAuth approval does not connect a design file; the owner must open a Penpot file and choose MCP → Connect.

## Security boundaries

- Never reuse OpenRouter's permissive blank-state validation for Penpot.
- No token is written to provider-key maps, plain SharedPreferences, URLs, logs, diagnostics, model context or the CIMD document.
- A pending authorization expires after ten minutes and can be consumed once. Penpot's issued authorization code has a separate two-minute lifetime, so the app exchanges it immediately after the validated callback.
- The Penpot callback requires the `iss` value because live server metadata advertises `authorization_response_iss_parameter_supported=true`.
- The user must review and approve the browser consent page. No background account authorization.
- Disconnect removes the stored token; it does not revoke a Penpot account token on the server.
- The token is not yet wired into live MCP tool calls or session inventory; that is the next integration milestone.

## CI and acceptance

Build262 adds patcher and validator steps after Build261 in the ordered CI workflow. Acceptance requires:
- Build261 baseline CI fully successful.
- Build262 source patcher and validator successful.
- Full and Lite compilation and JVM unit tests successful.
- CodeQL, Android Lint and APK packaging complete.
- Physical-device test of Custom Tabs → Penpot approval → reverse-domain callback → one-time code exchange → encrypted token read-back.
- Confirm OpenRouter OAuth still works unchanged.
- Confirm locked and guest sessions cannot start/complete Penpot authorization.

A green CI run does not prove a real owner-authorized Penpot browser flow; that requires the owner to complete the browser approval on the device.

## Next milestone

**Build263:** use the encrypted Penpot token to authenticate the MCP Streamable HTTP connection and implement explicit session selection. Penpot has no public `list_sessions` MCP tool; the owner copies the session ID from the Penpot MCP menu, pastes it into NOUS, and the app verifies it with a fixed host-authored read-only workspace-metadata probe using that exact ID. The owner must then explicitly select the verified tab—even if it is the only one. No no-ID routed calls, silent single-session selection, or cross-session fallback. Typed read-only design operations remain a later milestone. Research: `docs/NOUS_PENPOT_SESSION_DISCOVERY_RESEARCH_2026-12-05.md` on branch `penpot-cimd-v3`.
