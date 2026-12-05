# NOUS Build261 preparation — existing OAuth and vault reuse audit

**Audit date:** December 5, 2026  
**Source examined:** Build259 patched source artifact from successful CI run #920  
**Status:** Research only; no OAuth runtime integration in Build260

## Confirmed reusable implementation

### Browser and redirect handling
- `ProviderAccountLinker.kt` already uses AndroidX Browser Custom Tabs.
- `ProviderAccountLinker.REDIRECT_URI` is `aetherai://oauth/callback`.
- `AndroidManifest.xml` already registers the exported MainActivity VIEW/BROWSABLE intent filter for scheme `aetherai`, host `oauth`, path prefix `/callback`.
- `MainActivity.onCreate` and `onNewIntent` already capture matching OAuth callback URIs into app state.

### PKCE and existing provider-specific OAuth
- `ProviderAccountLinker` already implements PKCE verifier generation and S256 challenge calculation.
- It contains OpenRouter-specific authorization URL construction and token exchange. Those methods are not generic MCP OAuth and must not be reused as if Penpot used the OpenRouter protocol.
- The existing `validateOAuthState` has a permissive behavior when the expected state is blank. MCP OAuth must use the strict Build258 single-use pending authorization flow and reject missing/mismatched state; do not reuse the permissive OpenRouter helper for Penpot.
- The existing callback handler in `MainActivity` is OpenRouter-specific. A separate provider/issuer-aware callback dispatcher is required; do not route Penpot authorization codes into the OpenRouter token endpoint.

### Encrypted credential storage
- `SecureKeyVault.encryptLocalData(context, purpose, plaintext)` and `decryptLocalData` use the existing Tink AEAD backed by Android Keystore.
- The purpose string is validated and included in associated data, preventing ciphertext from being decrypted under another purpose.
- Default payload bounds are 128 KiB plaintext / 200 KiB ciphertext; adequate for a bounded OAuth token record.
- `LinkedProviderAccount` and `saveLinkedAccountsJson` also encrypt linked-account data, but that model is oriented to social/provider account UI and stores account identity metadata. Prefer a dedicated purpose-bound envelope such as `mcp_oauth_tokens_v1` for MCP access/refresh token material so it does not appear in the linked social-account UI.
- Do not persist Penpot tab session IDs as OAuth credentials. They are ephemeral routing identifiers and Build260 keeps them in memory.

## Build261 implementation guardrails

1. Implement a generic MCP OAuth callback record using Build258's strict `PendingAuthorizationStore`; associate state, verifier, exact redirect, resource and validated issuer.
2. Use the existing Custom Tabs launcher and exact registered callback scheme. Check callback path, duplicate parameters, error/code exclusivity, state and RFC9207 issuer before any token request.
3. Do not assume Penpot supports CIMD or DCR. Discover the real hosted authorization metadata and only select a registration mechanism actually advertised. Penpot's hosted live metadata has not yet been independently fetched/verified by this audit.
4. Token exchange must use the validated token endpoint, HTTPS only, bounded body/timeouts, no cross-origin redirect forwarding, no logging of raw body or tokens, and resource binding per MCP authorization spec.
5. Persist tokens only in a purpose-bound SecureKeyVault envelope after successful response validation and immediate read-back verification. Clear/revoke on disconnect or failed integrity check.
6. Keep OAuth approval separate from connector activation, file-tab connection, selected Penpot session and tool authorization.
7. No paid service, paid API, additional dependency or release signing is authorized.

## Evidence
- Build259 source archive artifact: `NOUS-v1.10.213-Build259-source-run-920` (run #920; retained through 2027-01-04).
- Penpot remote OAuth and session documentation: https://help.penpot.app/mcp/
- MCP authorization spec: https://github.com/modelcontextprotocol/modelcontextprotocol/blob/main/docs/specification/2026-07-28/basic/authorization/index.mdx
