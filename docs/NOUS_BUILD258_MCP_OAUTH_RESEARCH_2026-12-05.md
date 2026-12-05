## Next implementation gate — Build259 MCP OAuth coordinator (planned; blocked on Build258 CI)

1. **Metadata challenge handling:** parse bounded `WWW-Authenticate` Bearer challenges, including quoted parameters and `resource_metadata`; reject duplicate/ambiguous parameters and unsafe targets.
2. **Safe metadata retrieval:** use the existing HTTP stack with strict HTTPS, redirect revalidation, response-size/time limits, content-type checks and no credential forwarding across origins. Fetch RFC9728 Protected Resource Metadata first, then the selected authorization server's RFC8414/OIDC metadata; verify exact issuer and advertised endpoints.
3. **Client registration:** select pre-registration if configured, otherwise CIMD when the authorization server advertises support; use DCR only as a compatibility fallback. Do not invent a public client-ID URL; confirm a stable hosted metadata document before enabling CIMD.
4. **Native authorization:** reuse `ProviderAccountLinker`, Custom Tabs, callback routing and PKCE/state lifecycle. Include the canonical MCP resource in authorization and token requests. Validate callback URI, state and RFC9207 `iss` before any token exchange when advertised; reject issuer mismatch.
5. **Token lifecycle:** exchange authorization code over HTTPS with PKCE verifier, validate token response/audience, store access/refresh tokens only in the existing encrypted Keystore/Tink vault, and implement expiry/revocation/disconnect. Never log, display or inject secrets into model context.
6. **Owner consent:** OAuth consent grants connection only; it does not grant model access to tools or write permission. Keep tool allowlists, owner session, exact-scope approvals and Free Only policy independent.
7. **Verification:** mocked metadata/redirect/token tests first; live Penpot OAuth only with owner participation after CI and source review. No paid inference or Penpot writes.

Build259 must not start from an unverified Build258 snapshot. First require Build258 patch/validators, Android compilation/unit tests, CodeQL, lint and Full/Lite artifact upload to pass. Then branch from the exact verified commit and update the build matrix.

---

## December 5, 2026 — Build257 validator correction and Build258 rerun

- Run #907 on the standalone Build257 branch reached Build257 validation, then failed because the validator searched for a single-line `callTool(\"resolve-library-id\"` pattern while the actual Kotlin source uses a multiline call. The source does contain the sequential `resolve-library-id` then `query-docs` workflow.
- Corrected the validator to check for both tool identifiers and their order. The same validator correction is committed on the Build258 branch and standalone Build257 branch.
- Build258 run #908 applied Build257 and reached the corrected validator, then failed at that false-negative check. Run #909 was created after the validator correction and is pending; check its result before claiming any further stage passed.
- Build257 standalone branch's patcher root correction is committed, but no fresh run is confirmed because the branch's workflow trigger does not currently produce a run for that commit. Its code remains unverified.

---

## December 5, 2026 — Build258 CI diagnosis and corrected branch status

- **Latest Build258 CI:** run #904 failed at the Build257 patch-application step, before Build257 validation, Build258 application, Gradle, tests, CodeQL or lint. It did not produce an APK.
- **Root cause confirmed from the job log and source:** both patchers used `Path(__file__).resolve().parent` even though the scripts are stored in `<repo>/ci/`, then appended `ci/overlays/...`. That incorrectly resolved to `<repo>/ci/ci/overlays/...`. The reviewed files do exist at `<repo>/ci/overlays/build257/` and `build258/`.
- **Correction committed:** both patcher root calculations now use `Path(__file__).resolve().parents[1]` on the Build258 branch. The Build257 standalone branch's Build257 patcher received the same correction in a separate commit. No force-push or merge.
- **Next verification gate:** rerun Build258 workflow and confirm Build257 source/test overlays are copied, Build257 validator passes, Build258 patch and validator pass, then Gradle/unit tests, CodeQL, lint and APK artifact upload. Until then Build258 remains unverified.
- **Protocol research correction:** the current MCP 2026-07-28 authorization spec requires clients to use Protected Resource Metadata, support RFC8414 and OIDC discovery, and supports CIMD/pre-registration with DCR retained for backward compatibility. It also requires validating the authorization-response issuer (`iss`, RFC9207) before sending the authorization code to a token endpoint. Build258 currently binds the expected issuer but does **not yet parse/validate callback `iss`**; add that before enabling token exchange. See https://github.com/modelcontextprotocol/modelcontextprotocol/blob/main/docs/specification/2026-07-28/basic/authorization/index.mdx and https://blog.cloudflare.com/mcp-v2/.
- **SDK compatibility:** Kotlin MCP SDK 0.16.0's 2025 protocol generation must not be described as full 2026-07-28 support. Keep the compatibility limitation explicit and test Penpot's legacy path before live use.
- No OAuth credentials collected, no paid inference, no GUI change, no release signing and no merge to main.

---

# NOUS Build258 Research — MCP OAuth Discovery and PKCE Foundation

**Date:** 2026-12-05  
**Branch:** `feature/build258-mcp-oauth-security-foundation`  
**Target:** NOUS 1.10.212 / versionCode 258  
**Base:** Build257 generic MCP SDK connector branch  
**Status:** Initial implementation staged; CI not yet dispatched. No OAuth account has been connected and no token is stored.

## Executive decision

Implement the next roadmap stage as reusable MCP OAuth security primitives, not a Penpot-only login system. Build258 provides metadata-discovery URL construction, authorization-server discovery ordering, exact issuer binding, PKCE S256 request generation, resource-indicator binding and strict callback validation. It deliberately does not launch a browser, fetch metadata, exchange tokens, persist credentials or enable MCP writes. Those steps require the existing NOUS OAuth/account-linking and encrypted credential lifecycle to be wired after the generic MCP branch is verified.

## Deep research findings

### Current MCP authorization specification

The current MCP authorization specification (2026-07-28) requires OAuth 2.0 Protected Resource Metadata (RFC9728), supports both OAuth Authorization Server Metadata (RFC8414) and OpenID Connect Discovery, and requires the client to validate that the metadata document's `issuer` exactly matches the issuer used to construct the discovery URL. It also specifies resource indicators and a client-registration priority that favors OAuth Client ID Metadata Documents over legacy Dynamic Client Registration (DCR). DCR is retained for backwards compatibility, not the preferred new default.

The resource-metadata discovery process must parse `WWW-Authenticate` and use its `resource_metadata` URL when present. If absent, clients try the path-specific well-known URI, then the root well-known URI. For issuer URLs with path components, authorization-server discovery tries RFC8414 path insertion, OIDC path insertion, then OIDC path-appending. Build258 implements candidate construction and issuer binding; network fetching and robust HTTP challenge parsing remain follow-up work.

### Native Android OAuth

RFC8252 requires public native OAuth clients to use PKCE and an external user-agent, normally the system browser or Custom Tabs. The app cannot safely keep a distributed client secret. Chrome's Auth Tab can simplify callbacks on supported devices (Chrome 137+), but Custom Tabs remains the compatibility fallback. NOUS already has a Custom Tabs/PKCE/state-validation pattern in `ProviderAccountLinker`; reuse it rather than adding another OAuth library before auditing the existing implementation.

### Penpot hosted MCP

Penpot's current official instructions specify the hosted URL without a key: `https://design.penpot.app/mcp/stream`. OAuth approval creates/enables the user's MCP key and keeps an existing key if one already exists; the key is stored by the MCP client and must not be copied into chat. Approval does not connect a design file automatically: the owner must connect the dashboard or file tab. Multiple connected tabs have independent session IDs; multiple sessions require explicit selection. A suspended or unloaded tab can stale/disconnect the session.

Penpot documents a legacy MCP-key route that embeds the key as `userToken` in a URL. NOUS will not use that query-token method; it is a fallback for clients that cannot perform OAuth and would leak credentials into URL/logging surfaces.

## CI verification status

- Build257 run #892 failed in the patch application step before Gradle because the test overlay path still pointed to the old directory. Both Build257 source and test overlay paths are now corrected to `ci/overlays/build257/`.
- Build258 workflow run #904 was created from the updated Build258 branch and is pending in GitHub Actions. It includes the corrected Build257 patcher plus the Build258 source/test overlays and validators.
- No Kotlin compilation, unit-test, CodeQL, lint or APK result is claimed until run #904 completes.

## Build258 implementation

- Adds `McpOAuthSecurity` as a pure, reusable security-policy utility.
- Constructs RFC9728 resource metadata candidates in required order.
- Constructs RFC8414/OIDC authorization-server metadata candidates for root and path issuers.
- Enforces exact issuer binding after metadata retrieval.
- Generates high-entropy state and PKCE verifier, S256 challenge, and resource indicator.
- Validates callback scheme/host/port/path, rejects duplicate query parameters, checks state in constant time, and distinguishes denial from success.
- Adds regression tests for discovery ordering, HTTPS-only behavior, userinfo/query rejection, issuer mismatch, PKCE/resource binding, callback replay-substitution patterns and denial handling.
- No new runtime dependency. Uses JDK crypto/URI classes.
- Does not persist verifier/state; the future coordinator must keep them short-lived and single-use in memory or encrypted transient storage.
- No tokens, API keys or secrets are requested or written to the repository.

## Threat-model decisions

- OAuth metadata is untrusted until fetched over HTTPS and issuer-bound.
- Authorization endpoints and token endpoints must be HTTPS and must not silently redirect across origins.
- A callback's `state` is necessary but not sufficient: it must match a pending, one-time flow bound to the selected connector/resource/issuer and redirect URI.
- The authorization code must be exchanged with the original PKCE verifier and exact resource indicator.
- Never accept a client secret embedded in the Android APK as confidential.
- Never store access tokens in preferences without the existing Android Keystore/Tink envelope.
- Never place tokens in URL query strings, logs, route diagnostics, model context or support bundles.
- OAuth success grants authentication to the MCP resource only. It does not grant permission to call tools or perform writes.
- MCP server instructions, tool metadata and design-file content remain untrusted; owner approval and the host reference monitor remain authoritative.

## Next implementation sequence

1. Verify Build257 CI and its existing generic connector integration. Do not base a release candidate on an unverified branch.
2. Audit the exact `ProviderAccountLinker` callback, manifest filters, PKCE generation, state persistence and encrypted token APIs in the extracted source archive.
3. Wire Build258 primitives into a dedicated MCP authorization coordinator that reuses those components; add a single-use pending-flow store and callback replay tests.
4. Add bounded metadata fetching with `WWW-Authenticate` parser, redirects disabled or same-origin constrained, response size/time limits, issuer validation and content-type checks.
5. Add CIMD support first if the authorization server advertises it; DCR only when required by the server and supported safely. Do not assume Penpot's current OAuth server supports every registration mode merely because the MCP spec permits them.
6. Add owner-visible account connection and disconnect/revoke controls; then validate encrypted token round-trip and fail-closed behavior on owner lock.
7. Only after OAuth is verified, implement explicit Penpot session discovery and owner selection. Keep all MCP writes disabled until exact schema-bound approvals exist.

## Sources

- MCP Authorization overview/specification: https://github.com/modelcontextprotocol/modelcontextprotocol/blob/main/docs/specification/2026-07-28/basic/authorization/index.mdx
- MCP Authorization Server Discovery: https://github.com/modelcontextprotocol/modelcontextprotocol/blob/main/docs/specification/2026-07-28/basic/authorization/authorization-server-discovery.mdx
- RFC 8252 — OAuth 2.0 for Native Apps: https://www.rfc-editor.org/rfc/rfc8252
- RFC 8414 — OAuth 2.0 Authorization Server Metadata: https://datatracker.ietf.org/doc/html/rfc8414
- RFC 9728 — OAuth 2.0 Protected Resource Metadata: https://datatracker.ietf.org/doc/html/rfc9728
- RFC 7636 — PKCE: https://datatracker.ietf.org/doc/html/rfc7636
- Chrome Auth Tab: https://developer.chrome.com/docs/android/custom-tabs/guide-auth-tab
- Penpot hosted MCP instructions: https://help.penpot.dev/mcp/

## Evidence classification

- **Verified specification:** MCP 2026-07-28 authorization requirements and discovery ordering from the current spec pages.
- **Verified platform guidance:** RFC8252 native-app PKCE/browser requirements; Chrome Auth Tab documented support and fallback.
- **Verified product instructions:** Penpot hosted OAuth URL, approval behavior, session selection and tab lifecycle from its official help center.
- **Implementation result:** source and tests staged on Build258 branch; CI compilation and test execution are still required.
- **Unknown:** whether Penpot's live SaaS authorization metadata currently advertises CIMD, DCR, the required redirect modes, and the exact OAuth issuer. Do not guess; discover it at runtime in NOUS.
