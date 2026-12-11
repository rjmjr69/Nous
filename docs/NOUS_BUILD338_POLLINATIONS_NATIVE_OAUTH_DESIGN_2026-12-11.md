# Build338 — Pollinations native OAuth / BYOP design research

**Date:** December 11, 2026  
**Branch:** docs/build338-pollinations-native-oauth-research  
**Base:** current main after Build335/336 and documentation PR #103  
**Status:** Research/design only; no runtime code changed.

## Goal

Replace manual long-lived Pollinations secret-key entry with a native Android authorization flow that gives the owner a scoped, short-lived user-authorized generation token. Keep the current device flow working until the native flow is implemented, validated and accepted on an owner device.

## Verified official protocol facts

Pollinations OAuth discovery at https://enter.pollinations.ai/.well-known/oauth-authorization-server currently advertises:

- Authorization endpoint: https://enter.pollinations.ai/authorize.
- Token endpoint: https://enter.pollinations.ai/api/oauth/token.
- Device authorization endpoint: https://enter.pollinations.ai/api/device/code.
- Authorization-code and device-code grants.
- PKCE S256; token endpoint client authentication method none.
- A pk_ App Key is an optional publishable OAuth client identifier, not an API generation credential. The resulting user-authorized sk_ access token is the generation credential.

The Pollinations Pay documentation says:

- Authorization Code + PKCE is the recommended new web integration flow; device flow is documented for CLI/headless apps.
- With an App Key, the redirect URI must exactly match a registered URI, including query string. Without an App Key, sign-in can still work and the consent page displays the redirect hostname.
- The authorization code is single-use and expires after 10 minutes.
- The token response contains an access token and expiry; there are no refresh tokens. Default user-key lifetime is seven days; users can revoke access from their dashboard and revocation is immediate.
- models=image can constrain model categories. The user may edit the consented permissions/model list.
- budget defaults to $5; users can change it or clear it for unlimited. The final charge can exceed the budget. Therefore this budget is not a hard spending ceiling and cannot replace NOUS's Quest-only policy.
- The keys scope is offered only in device flow and localhost redirects. machines is an account-management scope that the user must explicitly select. Generation itself requires no account-admin scope.
- App Key developer earnings are opt-in; enabling them adds a 25% user markup. NOUS must not enable developer earnings or create any developer-owned spending path.

## Proposed Android flow

1. Keep the current Pollinations device flow available as a compatibility fallback until the new native flow passes all gates.
2. Use an external system browser / Custom Tab, not an embedded WebView, for owner authorization.
3. Generate a fresh high-entropy PKCE verifier and S256 challenge for every attempt; generate independent cryptographically random state.
4. Use Authorization Code + PKCE with the exact callback URI and code_challenge_method=S256.
5. Verify callback scheme, host, path and query exactly; compare state in constant time; reject duplicate code, state or error parameters; reject denial and malformed/oversized values.
6. Exchange the one-time code at the documented token endpoint using form encoding, the same client ID and redirect URI, and the original verifier. Never put the sk_ token in a URL.
7. Store the returned sk_ only in the encrypted provider vault. Never log it, include it in diagnostics, clipboard, analytics, crash reports or exception messages.
8. Inspect GET /account/key before any generation. Require valid secret key, allowed image model access, non-expired token, acceptable permissions and a server-attested questPollenOnly=true. If any field is absent, false or unverifiable, fail closed and do not send the image request.
9. Request no account:keys or account:machines scope. Add account:usage only if an independently justified read-only feature needs it; it is not required for generation or key self-inspection according to the account docs.
10. Keep no paid-balance fallback, top-up, developer earnings, unlimited budget, or automatic spending. A consent-screen budget is not treated as a hard cap; the Quest-only attestation is mandatory.
11. Handle expiration by requiring fresh owner authorization; do not invent refresh-token support. Support owner disconnect/revocation and clear the encrypted local token.

## Redirect URI decision — unresolved provider compatibility gate

The Pollinations docs require exact redirect URI matching when a client_id is used, but do not clearly document Android private-use URI schemes or verified Android App Links. Before coding, confirm one supported native redirect option:

- Prefer a verified HTTPS Android App Link on a domain NOUS controls, if Pollinations allows registering it.
- Otherwise verify Pollinations accepts a private-use URI scheme registered for the app.
- Do not use an embedded WebView or assume localhost redirect behavior is suitable for Android.
- An App Key is optional; if used, it must be publishable only and have developer earnings disabled. The owner must authorize any app registration/account action.

## Quest-only contract verification gate

Current NOUS Build281 code and tests expect GET /account/key to expose questPollenOnly. The current public Account docs describe the endpoint as returning key validity, type and permissions, but do not list questPollenOnly in the response schema. The field is present in NOUS historical research and mock fixtures, but its current public schema contract needs re-verification with Pollinations before implementation. Never replace this requirement with paid_only=false, a zero budget, model metadata or UI text. If the live endpoint no longer exposes a reliable Quest-only attestation, block the integration and ask for a provider-supported contract; do not guess.

## Security and regression matrix

- Successful owner authorization with exact redirect, state and PKCE verifier.
- User denies consent; no token is stored.
- Wrong scheme/host/path, missing state, mismatched state, duplicate query parameters and oversized callback rejected.
- Invalid/expired/replayed authorization code rejected; code exchange happens once.
- Token missing, expired, revoked or wrong type rejected.
- Missing/false/unverifiable questPollenOnly rejected before generation.
- Paid-enabled key, account-admin scope, unsupported image model or exhausted Quest budget rejected before generation.
- No token in logs, diagnostics, URLs, clipboard, crash reports or test snapshots.
- Disconnect clears local encrypted token; server revocation is owner-controlled in the Pollinations dashboard unless a supported least-privilege revoke contract is documented.
- Existing device flow remains functional until owner-device acceptance of the new flow.

## Implementation decision

Do not begin production code until redirect support and the questPollenOnly response contract are verified. Then compare AppAuth-Android with a minimal Custom Tabs + PKCE implementation; choose the smallest option that still provides correct external-user-agent, state, verifier and callback handling. Keep the implementation isolated behind the existing provider-auth interface and feature flag. No provider activation or paid behavior changes are included in this research PR.

## Official references

- Pollinations OAuth discovery: https://enter.pollinations.ai/.well-known/oauth-authorization-server
- Pollinations Pay / OAuth Code Flow / Device Flow: https://gen.pollinations.ai/docs/tag/pollinations-pay
- Pollinations Account / GET /account/key: https://gen.pollinations.ai/docs/tag/account
- OAuth 2.0 for Native Apps (RFC 8252): https://oauth.net/2/native-apps/
- PKCE (RFC 7636): https://www.rfc-editor.org/rfc/rfc7636
