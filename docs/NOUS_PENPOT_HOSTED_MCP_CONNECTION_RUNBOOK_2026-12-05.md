## December 5, 2026 — Build256 CI result and architecture disposition

- **Build256:** NOUS 1.10.210 / versionCode 256. Corrected GitHub Actions run #884 **passed all workflow steps**, including APK build, unit tests, CodeQL, Android Lint and artifact upload.
- Artifacts: Full debug APK 46.50 MiB; Lite debug APK 24.74 MiB. These are debug artifacts, not production-signed releases or physical-device acceptance.
- Original run #882 failed at Gradle dependency resolution because the patcher declared a nonexistent separate `ktor-client-sse:3.5.2` artifact. The dependency was removed; the SSE plugin is supplied through Ktor client core. Run #884 passed.
- **Architecture disposition:** Build256 proved the official Kotlin MCP SDK/Ktor client dependencies compile in the NOUS Android project. Its Penpot-specific `PenpotMcpClient` is now a compatibility experiment, not the permanent architecture.
- A subsequent source audit found NOUS already has a generic MCP connector in `NousSkillPackEngine.kt`. Build257 upgrades that existing connector and is the preferred integration branch. Do not merge Build256 as a second permanent MCP transport.
- Build256 does not prove live Penpot OAuth, file-session connectivity, or write execution. No token was used, no production GUI changed, and no release signing/device acceptance occurred.
- See the Build257 generic MCP research and architecture documents on `feature/build257-generic-mcp-sdk-client`.

---

# NOUS Penpot Hosted MCP Connection Runbook — Updated 2026-12-05

**Branch:** feature/build256-penpot-mcp-client-foundation  
**Purpose:** Use the official hosted Penpot MCP with NOUS without installing or self-hosting Penpot. Keep design work separate from production Android GUI changes.

## Executive finding

The preferred long-term solution is for **NOUS itself to become a Penpot MCP client**. Penpot 2.20.0 (released December 3, 2026) adds OAuth sign-in, dashboard access and multi-file MCP workflows. The hosted endpoint is:

https://design.penpot.app/mcp/stream

No local Penpot MCP server, Docker stack, Node installation or VPS is required for this remote route. NOUS can use the official Kotlin MCP client SDK and its existing Android OAuth/Custom Tabs patterns. See docs/NOUS_PENPOT_MCP_CLIENT_ARCHITECTURE_2026-12-05.md.

## What changed since the original runbook

1. Penpot 2.20.0 is now released (December 3, 2026), not just RC.
2. Penpot 2.20 documents OAuth authorization-code with PKCE. The user approves the requesting client inside Penpot; the client receives the user's MCP token through the token endpoint and sends it as a Bearer token. The token is never put in the browser redirect URL. The owner still connects the dashboard or file tab to create a live Penpot session; OAuth approval alone does not connect a file.
3. Penpot 2.20 adds dashboard and multi-file MCP workflows. Each connected browser tab has its own session; it can navigate between dashboard and files, but browser suspension/unloading can stale or drop the session. Keep the relevant Penpot tab active during long operations and reconnect if its session expires.
4. A 2.20 plugin-cache/session bug (#13458) was closed December 3 after plugin asset versioning/cache fixes. Keep a connection probe and surface real errors; do not assume every 2.20 deployment is healthy without testing.
5. The standalone penpot/penpot-mcp repository is archived. The maintained MCP implementation lives in penpot/penpot under /mcp.

## Current routes

### Route A — NOUS as the MCP client (recommended)

Build plan:
- Build256: client transport and read-only handshake/tool discovery.
- Build257: OAuth discovery, DCR/CIMD, PKCE, callback and encrypted token lifecycle.
- Build258: safe NOUS tool gateway with owner approvals. No raw model-supplied JavaScript.

Owner setup after those builds are ready:
1. Open the hosted Penpot editor and sign in.
2. Open the target NOUS design file.
3. Use Penpot's MCP menu to connect the file/dashboard as supported by 2.20.
4. In NOUS, choose Link Penpot and review the Penpot client/account consent page.
5. Approve only the NOUS client and account shown.
6. Start with read-only page/token/component inspection.
7. Review any proposed design changes before authorizing them.

The app will not ask for an MCP key in ChatGPT. OAuth credentials remain inside NOUS encrypted storage.

### Route B — this ChatGPT conversation (current bridge)

OpenAI's current Help Center says custom MCP connections are available to supported Business and Enterprise/Edu workspaces on ChatGPT web; Pro can use read/fetch-only custom servers; Free is not listed. The same Help Center says mobile cannot add custom MCP servers. The user is currently on ChatGPT Free and Android mobile, so a direct Penpot MCP connection in this conversation is not presently supported.

Use the native .penpot export/import bridge:
1. Open Penpot in the phone browser.
2. Export the native .penpot file from the dashboard or workspace menu.
3. Attach the export here.
4. Inspect the archive and version before any changes.
5. Preserve the original; validate any proposed changes in Penpot after re-import.

### Route C — external MCP-capable client

Penpot documents remote OAuth support for compatible MCP clients such as Codex and Claude Code. This is a valid alternative for desktop coding environments, but is not required for the NOUS client route and does not connect this ChatGPT conversation automatically.

## Penpot OAuth protocol facts

- Remote MCP URL: https://design.penpot.app/mcp/stream.
- Client discovers protected-resource and authorization-server metadata from the server's 401 challenge.
- Penpot supports dynamic client registration and client ID metadata documents.
- Authorization-code flow uses PKCE S256 and explicit user approval.
- Callback URI must exactly match the registered URI; Penpot supports reverse-domain native app schemes and loopback redirects.
- Exchange the short-lived, single-use code and PKCE verifier at the discovered token endpoint.
- Returned access token is the user's fixed MCP token; send as Authorization: Bearer.
- No refresh token is issued. Reauthorize if token expires or is revoked.
- Legacy ?userToken= remains supported for older clients, but do not use query-string secrets in NOUS when OAuth/Bearer is available.

Official OAuth PR: https://github.com/penpot/penpot/pull/12480

## Security rules

- Never send the MCP key or OAuth token in ChatGPT, GitHub issues, source, workflow logs, screenshots, analytics or diagnostics.
- Store tokens only in Keystore/Tink-backed NOUS storage.
- Never expose Penpot's raw execute_code MCP tool to the model; it executes JavaScript inside the live design plugin.
- Expose only app-authored, typed, allowlisted design operations.
- Read-only by default. Every write must have an owner approval bound to exact arguments and file/session, with a short expiry and single-use nonce.
- Use scratch/duplicate files for experiments, named save versions before structural edits, and validate/export previews after each operation.
- External design text and tool output are untrusted; they cannot alter NOUS policy or approve actions.
- NOUS Free Only routing remains in force. Penpot MCP does not authorize paid inference.

## Existing reusable work

- Penpot AI Kit: https://github.com/penpot/penpot-ai-kit (CC BY 4.0). It provides agent instructions, router and task skills, workflows, token/accessibility audits, Suggest → Apply-with-review policies and evals. Adapt with attribution; do not recreate these workflows from scratch.
- Official Kotlin MCP SDK 0.16.0: https://github.com/modelcontextprotocol/kotlin-sdk/tree/0.16.0. Client-only artifact supports Streamable HTTP and is built with Kotlin 2.4.21, matching the current NOUS compiler.
- NOUS already has OkHttp 4.12, Custom Tabs, PKCE/state-validation patterns and an LLM tool-call path. No MCP client was found in Build253 source.

## Sources

- https://penpot.app/release-notes/2-20-harder-better-faster-stronger
- https://help.penpot.app/mcp/
- https://github.com/penpot/penpot/pull/12480
- https://github.com/penpot/penpot/issues/13232
- https://github.com/penpot/penpot/issues/13458
- https://github.com/penpot/penpot-ai-kit
- https://github.com/modelcontextprotocol/kotlin-sdk
- https://help.openai.com/en/articles/12584461-connecting-custom-mcp-servers-in-chatgpt

## Status

- **Verified:** upstream Penpot 2.20 OAuth implementation and release, Kotlin SDK fit, existing NOUS OAuth foundations.
- **Branch:** Build256 architecture/research.
- **Not yet verified:** live NOUS-to-Penpot OAuth and MCP calls.
- **No production GUI changes, no token/key collection, no merge to main.**


## Build256 current status

Patch and validator are committed on the isolated branch. The app source is generated by the CI patch chain from the Build253 archive. The branch includes the Kotlin SDK 0.16.0 client, Ktor 3.5.2 OkHttp/SSE transport, Bearer header and a read-only tool allowlist. No OAuth, persisted token, UI or write operation is present yet. No successful CI run is claimed; manually dispatch NOUS Android CI on the Build256 branch to validate compilation/tests and measure the APK delta.
