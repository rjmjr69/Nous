## December 5, 2026 — Penpot 2.20 compatibility incident research

- New primary-source review of Penpot issue #13458 (closed Dec 3, 2026; milestone 2.20.0) found that the Dec 1 hosted 2.20 rollout was rolled back after remote MCP sessions repeatedly disconnected. The report shows `initialize` and `tools/list` could succeed while session-bound operations failed with `No Penpot sessions are connected`.
- The issue's investigation identifies a likely plugin/server version skew: cached 2.19.5 plugin code could be paired with a 2.20 MCP server requiring connection metadata, and the reverse mismatch occurred after rollback. This is documented by the reporter as a likely cause, not conclusively proven by production logs. Do not state the root cause is confirmed merely because the issue is closed.
- Other failure conditions listed include Host/Origin allowlist rejection, missing initialization metadata, a 10-second initialization timeout, invalid connection-init schema, rejected session registration, and a newer connection displacing the previous one. The plugin may stop reconnecting after a policy close (1008).
- Design consequence: Build260 must not equate successful OAuth + MCP `initialize` + `tools/list` with a usable Penpot design session. It needs an explicit owner-selected session record, per-session state/last-seen/connection status, version/compatibility diagnostics where available, and clear recovery guidance. Do not expose `execute_code` as a health check. Keep all Penpot file operations read-only and allowlisted.
- Penpot's current help documentation confirms several tabs can connect independently; when multiple sessions exist, the client should explicitly select a session ID. If a tab is suspended, focus it and wait for reconnect; if unloaded/reloaded, reconnect and use its new session ID. Session IDs stay stable while navigating within a connected tab, but tab reload/unload can invalidate them.
- Build259 CI: runs #913/#914 failed at validator-only Python syntax checks; #915–#918 were superseded/cancelled. The validator syntax and Bearer-parameter cursor defects were corrected. Run #920 is the current attempt after the direct-call test correction; its result is pending and must be checked before claiming a successful Build259 build.
- Sources: https://github.com/penpot/penpot/issues/13458 ; https://help.penpot.app/mcp/ ; https://penpot.app/release-notes/2-20-harder-better-faster-stronger

---

## December 5, 2026 — Build259 parser correction and CI rerun

- Build259's first two CI attempts (#913 and #914) stopped at the source validator due to a Python quoting/syntax defect in the validator itself; they did not reach Kotlin compilation. The validator was repaired and its quote-detection expression now matches the actual Kotlin source syntax.
- During manual source review, found and corrected a separate parser cursor defect: after recognizing a comma-separated Bearer parameter, the parser advanced beyond the next parameter name. It now resumes at the parameter name so `resource_metadata` and `scope` are parsed rather than silently skipped. Existing tests cover quoted commas, multiple parameters, mixed Basic/Bearer challenges and unsafe metadata rejection.
- Runs #915–#918 were cancelled as newer commits superseded earlier attempts. **Run #919** is the current CI attempt, triggered from the corrected parser source. Its final result must be checked before claiming Build259 validation, compilation or APK success.
- No live metadata fetch, OAuth browser, token exchange, vault write, Penpot file operation or model tool dispatch is part of Build259. This build remains a tested-policy-primitives stage only.

---

# NOUS Build259 — MCP OAuth coordinator research and implementation

**Date:** December 5, 2026  
**Branch:** `feature/build259-mcp-oauth-coordinator-foundation`  
**Base:** verified Build258 commit `4083db3ffc1ed9b61049eddd1caffa18b11b9887`  
**Target:** NOUS 1.10.213 / versionCode 259

## Verified baseline

Build258 workflow #909 passed all stages, including Android Full/Lite APK assembly, unit tests, CodeQL and Android Lint. It uploaded Full/Lite debug APKs and source/diagnostic archives. This is CI evidence only; it does not prove live Penpot OAuth or device acceptance.

## Research findings

### Penpot

Penpot 2.20 release notes dated December 3, 2026 describe OAuth connection for remote MCP and multi-file workflows. Official help documentation states:
- Hosted remote endpoint is `https://design.penpot.app/mcp/stream`.
- OAuth approval enables MCP and gives the client the MCP key, but does not automatically connect a design file.
- The owner must open a file/tab and choose MCP → Connect.
- A remote MCP session is tied to a Penpot tab/session and identified by a session ID.
- Remote mode does not provide local filesystem access; `import_image` from local paths is unavailable, and `export_shape` is more limited than local mode.
- Penpot also documents a legacy `?userToken=` URL option. NOUS deliberately does not use this credential-in-URL method; it sends bearer credentials only in the Authorization header.

### MCP authorization

The current 2026-07-28 specification requires Protected Resource Metadata discovery and support for both RFC8414 and OIDC authorization-server metadata. Client registration priority is:
1. Issuer-bound pre-registration.
2. CIMD if authorization-server metadata advertises `client_id_metadata_document_supported`.
3. DCR only for backwards compatibility when supported.
4. Owner-assisted client configuration if none are available.

For authorization responses, compare every present `iss` parameter with the issuer recorded from validated metadata. If metadata advertises `authorization_response_iss_parameter_supported=true`, reject a response that omits `iss`. This validation must happen before the authorization code is sent to a token endpoint.

### Kotlin MCP SDK

Kotlin MCP SDK 0.16.0 is the current release identified in research. Streamable HTTP is preferred and SSE is deprecated. The release notes state that a 404 on the GET event stream is reported through `onError`; the client does not create a new session automatically. NOUS must explicitly handle expired/stale transport sessions.

## Build259 implementation

Added `McpOAuthCoordinatorPrimitives.kt` and JVM unit tests:
- Bounded parsing of up to eight WWW-Authenticate values, each at most 8 KiB.
- Bearer challenge extraction with quoted-comma and escaped-quote handling.
- Duplicate parameter rejection.
- Safe HTTPS validation of `resource_metadata`; an explicitly unsafe metadata URL invalidates the challenge rather than triggering a weaker fallback.
- RFC9207 issuer validation: exact comparison for every present issuer and required issuer when advertised.
- Registration choice: issuer-bound pre-registration, CIMD, legacy DCR, then owner action.
- No network, browser, token exchange, persistence, GUI, or tool invocation.

CI patcher/validator adds the code to the existing Build258 verified baseline and stamps version 1.10.213 / 259.

## Security invariants

- OAuth approval is not MCP tool authorization.
- Metadata URLs are untrusted; fetches must be bounded, HTTPS-only, redirect-revalidated and must not carry bearer credentials.
- Tokens remain in existing Android Keystore/Tink encrypted vault; no logs, diagnostics, URLs or model context.
- Owner approval and exact tool scopes remain independent of OAuth.
- No Penpot `execute_code`, no automatic design writes, no paid provider calls.

## Sources

- Penpot release notes: https://penpot.app/release-notes
- Penpot MCP help: https://help.penpot.app/mcp/
- MCP authorization: https://github.com/modelcontextprotocol/modelcontextprotocol/blob/main/docs/specification/2026-07-28/basic/authorization/index.mdx
- MCP client registration: https://github.com/modelcontextprotocol/modelcontextprotocol/blob/main/docs/specification/2026-07-28/basic/authorization/client-registration.mdx
- Kotlin SDK releases: https://github.com/modelcontextprotocol/kotlin-sdk/releases
