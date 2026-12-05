# NOUS Penpot Hosted MCP Connection Runbook — 2026-12-05

**Original research branch:** `research/penpot-hosted-mcp-bridge`  
**Current follow-through:** `feature/build255-encrypted-owner-memory-conversations`  
**Purpose:** Determine the no-install route to use Penpot with NOUS design exploration while keeping production GUI code untouched.

## Executive finding

Penpot can run as a hosted web editor at https://design.penpot.app; neither the full Penpot source repository nor a local Docker deployment is required for normal design work.

Penpot now documents a hosted remote MCP server with OAuth sign-in. The current endpoint is:

`https://design.penpot.app/mcp/stream`

A compatible MCP client starts the OAuth flow, opens Penpot in a browser, and receives the authorization directly. The user does not need to copy or paste an MCP key when using this flow. After authorization, the owner must still open the target design file and choose **MCP → Connect**. Authorizing the client does not connect a file automatically.

## Current integration facts

### Verified

1. Hosted Penpot editor: `https://design.penpot.app`.
2. Official remote MCP endpoint: `https://design.penpot.app/mcp/stream`.
3. OAuth flow: a compatible client initiates sign-in; the user checks the client/account and selects **Allow access**; Penpot stores the key in the client; no key needs to be pasted into chat.
4. File binding: open the target file and explicitly choose **MCP → Connect** in its toolbar. Each connected tab has its own session. Multiple files require explicit session selection.
5. The Penpot MCP server can read, create and modify design content through the Penpot Plugin API. Start with read-only prompts and request a description of changes before applying writes.
6. Remote MCP does not have privileged access to the user's local filesystem. Local image import and direct local-path export are limited compared with local MCP.
7. Keep the Penpot tab active during long sessions; browser tab suspension/unloading can interrupt the MCP plugin session.
8. The separate `penpot/penpot-mcp` repository is archived and its contents were integrated into the main `penpot/penpot` repository under `/mcp`. Do not base new integration work on the archived standalone repository.

### ChatGPT workspace limitation

The current ChatGPT tool inventory exposes GitHub, Figma, Canva, MagicPath, tldraw and Product Design, but no Penpot connector and no Penpot MCP session registered in this conversation. OpenAI's current Help Center says custom MCP connections are web-only; full MCP (including write actions) is available to Business and Enterprise/Edu, while Pro is limited to read/fetch. Free is not listed as eligible. Therefore this Free-plan Android session cannot connect Penpot MCP directly. Do not recommend a paid ChatGPT upgrade for this project; keep using Penpot's hosted editor plus native export/import and the already available design tools.

No Penpot token has been requested, copied, stored or committed. Do not send the MCP key in chat, source code, issues, screenshots or repository secrets. The OAuth flow is preferred when using a compatible MCP client.

## No-install routes

### Route A — direct remote MCP through another compatible client

1. Open `https://design.penpot.app` and sign in.
2. Use an MCP client that supports remote HTTP MCP plus Penpot OAuth (Penpot documents Codex and Claude.ai custom connectors as examples).
3. Add `https://design.penpot.app/mcp/stream` without a key.
4. Complete the Penpot browser authorization and verify the displayed client/account before selecting **Allow access**.
5. Open the intended Penpot file and choose **MCP → Connect**.
6. Begin with read-only checks: list pages, inspect components, summarize structure, inspect styles/tokens.
7. Only after review, authorize small, reversible write operations.

This route links Penpot to that external MCP client. It does not make Penpot tools appear in this ChatGPT conversation.

### Route B — Penpot export/import bridge for this ChatGPT conversation

This is the practical bridge while this workspace lacks a Penpot connector:

1. Open `https://design.penpot.app` in a phone browser.
2. Open an existing NOUS design file, or create a blank file.
3. Export the file from the dashboard file-card menu or the workspace main menu. Penpot exports the native `.penpot` archive.
4. Attach the exported `.penpot` file to the NOUS ChatGPT conversation.
5. Inspect the archive and its JSON manifest/data before proposing any changes. Do not assume an unverified schema or blindly rewrite a design archive.
6. If a change is needed, prefer a documented importable asset/format or a validated native-file edit. Keep the original export as a rollback copy.
7. Re-import the revised file through Penpot's Projects → Import files flow and inspect the result in the hosted editor.

Penpot's native `.penpot` format is a ZIP archive containing a manifest, JSON design data, and binary assets. Current exports use the v3 ZIP+JSON format. The native file can be inspected, but its internal data model is versioned; a valid ZIP alone does not guarantee that a hand-authored file will import.

### Route C — exported SVG assets

Penpot supports SVG export/import workflows for individual shapes and assets. SVG is a useful interchange format for a bounded vector asset, but it is not a replacement for an editable native Penpot file with reusable components, tokens, and page structure. Use only when a concrete asset is requested.

## Existing Penpot plugins and assets — reuse before building

The old `penpot/penpot-plugins` repository is archived (January 7, 2026); Penpot states its plugin runtime, libraries and examples were integrated into the main `penpot/penpot` repository. Do not create a parallel plugin runtime or depend on the archived repository.

The current main-repository plugin examples include:
- Contrast checker.
- Feather icon insertion.
- Lorem Ipsum text generator.
- Color palette creator.
- Table creation/import.
- Bulk layer renaming.
- Colors-to-design-tokens JSON export.
- A token API proof-of-concept.

These are documented source examples, not proof that every sample is currently one-click published in Penpot Hub. Penpot Hub is the supported discovery/install path. The official plugin guide warns that plugins may be third-party and can request access to design files; review the publisher and permissions before installation.

**Reuse decision:** first use Penpot's built-in design tokens, components and libraries, then evaluate the official plugin examples/Hub plugins. Do not write a NOUS-specific token exporter, contrast checker, icon importer or layer-renaming plugin unless a concrete gap remains after testing existing capabilities.

Penpot's token API already models colors, dimensions, spacing, typography, shadows and other token types. The official MCP can create tokens, variants, organize components, audit style consistency, extract layout metadata and export design assets. This removes several reasons to build custom GUI tooling.

## ChatGPT Plugin Directory check — December 5, 2026

A live Plugin Directory search for “Penpot” returned no plugins. Searches for design/prototyping and diagramming returned the already enabled tools: Product Design, Figma, tldraw, Canva and MagicPath. No additional installation is needed for the current GUI research workflow.

The directory also surfaced Webflow, Wix and WordPress, but those are website/CMS builders, not a missing Penpot or native Android GUI editor; they are not recommended for NOUS. Canva's listing states that design/image generation consumes Canva AI credits and Bulk Create requires eligible Enterprise access. Do not make Canva the default free-first workflow. No new plugin was installed or suggested.

## Existing NOUS design work — do not duplicate

The project already has GUI exploration material in:
- tldraw board: https://www.tldraw.com/f/iuJ0h96lWgEJYv-dF1_t3 — “NOUS GUI Exploration — Concept Mockups (No Code Changes)”.
- tldraw board: https://www.tldraw.com/f/3h8AfQxBj6ObXgt_H0FIl — “NOUS — GUI Design & UX Workspace”.
- MagicPath concepts: Quiet Core, Context Appears, Quiet Signal, Adaptive Presence States and Owner-Led Adaptation.

These are research/design assets, not production Compose code. Reuse and reconcile them before inventing new concepts. No production GUI edits are authorized by this runbook.

## ChatGPT plan compatibility — verified against current OpenAI Help Center

- Custom MCP connections are **web-only**; ChatGPT mobile cannot create them.
- Full MCP support, including write/modify tools, is documented for Business and Enterprise/Edu workspaces.
- Pro users can connect custom MCP servers with read/fetch permissions only; that is not enough for Penpot design edits.
- Free is not listed as eligible for custom MCP connections.
- This project should not require a paid ChatGPT plan. Keep Penpot editing in the hosted Penpot web app and use native .penpot export/import as the no-cost bridge. Continue using the already-installed ChatGPT design integrations for research and concept work.

OpenAI source: https://help.openai.com/en/articles/12584461-connecting-custom-mcp-servers-in-chatgpt

## NOUS pre-existing MCP connector audit — reuse, do not duplicate

The Build253 source archive was searched directly. NOUS already has a generic connector framework in `NousSkillPackEngine.kt` and its settings/approval flow in `MainActivity.kt`:

- Built-in Context7 Hosted Docs MCP connector already exists.
- Custom connectors support `MCP_JSONRPC`, HTTPS GET and HTTPS POST.
- Connector bearer tokens are encrypted with the existing Android Keystore/Tink AEAD and bound to connector ID.
- Read-only MCP mode is deliberately restricted to `tools/list`; it cannot execute `tools/call`.
- Mutating connector actions are queued for explicit owner approval, show an exact preview, and write an audit record before dispatch.
- Skill Packs and bounded UI Playbooks already exist; do not create a second add-on registry or approval queue.

**Compatibility gap:** this is a limited one-shot JSON-RPC connector, not a complete MCP transport. It posts legacy `tools/list` or `tools/call` directly, uses a fixed generic argument shape, and stores a static bearer token. The current MCP specification (2026-07-28) is stateless and uses `server/discover` plus per-request metadata; the previous 2025-11-25 era uses `initialize` / `notifications/initialized` and may use session IDs. NOUS's current connector implements neither full version path, does not process Streamable HTTP event responses, does not use dynamic tool schemas/arguments, and has no browser OAuth/PKCE authorization. Penpot's hosted remote server uses Streamable HTTP and supports OAuth sign-in. Therefore do not claim that adding the Penpot URL to the existing connector will work.

**Correct engineering decision:** upgrade the existing generic MCP connector/client once, with protocol conformance tests and owner-controlled auth, then configure Penpot as a connector profile plus a Penpot Skill Pack. Do not create a separate Penpot-only transport/client. Keep all connectors read-only by default; write tools require exact owner approval and auditable execution. Penpot's `execute_code` tool can run JavaScript in the design-file plugin context and must be treated as a high-risk write capability.

## Existing official Kotlin MCP SDK — reuse instead of hand-writing protocol

The official `modelcontextprotocol/kotlin-sdk` is an existing Apache-2.0 Kotlin Multiplatform SDK maintained with JetBrains. Current published version found in its repository is 0.16.0. Its client module includes typed `Client`, `listTools`, `callTool`, capability enforcement, and Streamable HTTP transport. Its current source includes tests for the 2026-07-28 stateless protocol discovery path and older handshake-era compatibility. It also supports SSE (deprecated), WebSocket and STDIO transports.

This is especially relevant because the NOUS project uses Kotlin 2.4.21, which matches the SDK repository's Kotlin version. The SDK's version catalog currently uses Ktor 3.6.1. NOUS currently uses OkHttp 4.12.0 and does not use Ktor. A dependency spike should test `kotlin-sdk-client:0.16.0` with a Ktor Android/JVM engine (prefer checking the Ktor OkHttp engine to reuse the existing networking stack) before adding it to the app. Verify minSdk 26, APK size, R8, and CI dependency resolution.

The Kotlin SDK handles MCP protocol and transport, but repository search did not reveal a ready-made Android OAuth authorization UI/provider. Penpot OAuth/PKCE token acquisition therefore remains a separate integration task. Reuse NOUS's existing encrypted connector-token store after secure authorization rather than inventing another credential vault. The SDK's Apache-2.0 license is compatible with the project's free/open-source preference; retain license notices.

**Build direction:** first run a dependency-only compatibility spike on a separate branch. Then replace the legacy transport inside `NousSkillPackEngine` with the official SDK behind the existing connector model and owner-approval boundary. Do not introduce a parallel MCP registry, token store or Penpot-only client.

## Reusable Penpot agent skill (community, MIT)

The community repository `ar27111994/penpot-mcp` is an existing MIT-licensed agent skill, not a server or a new connector. It includes current remote/local setup guidance, Penpot API patterns, design-system/token workflows, prototypes, and safety guidance such as READ → PLAN → WRITE → VERIFY, small write batches (about ten operations), and separating page navigation from writes. It is compatible with MCP-capable clients, but not a direct ChatGPT Free plugin and not a replacement for NOUS's transport/auth implementation.

Reuse candidate: review its SKILL.md and references for selected workflow guidance after the generic MCP client is upgraded. If code/text is copied, preserve the MIT copyright and license notice. Do not install it into the Android app as a second MCP runtime.

Remote Penpot currently documents four tools: `execute_code`, `high_level_overview`, `penpot_api_info`, and `export_shape`. `import_image` is local-only and cannot use local filesystem paths through remote MCP. The remote server has no privileged access to the phone's local filesystem. Keep the Penpot tab active while a remote MCP session is running.

## Free-use assessment

- Penpot is open source; Penpot describes its MCP server as free and open with no MCP paywall. Hosted remote MCP avoids a local server and local installation.
- A compatible external AI client/model may still impose its own subscription, usage or API costs. NOUS Free Only must remain in force; do not authorize paid inference merely to operate Penpot.
- Figma, MagicPath, tldraw, Product Design and Canva are already available in the current ChatGPT tool inventory. Their presence does not prove unlimited free use. Canva explicitly uses AI credits for design/image generation and requires an eligible Enterprise plan for Bulk Create; it should not be the default free-first workflow.
- No new ChatGPT plugin installation is needed for the existing design-tool set. Penpot is the only missing direct connector in this session.

## Uploaded Penpot starter file — inspected

The owner supplied `New File 1.penpot.zip`. The archive is a valid Penpot native ZIP export with a manifest, one page named `Page 1`, and one empty frame named `Board` measuring 19 × 448 pixels. It contains no NOUS screens, reusable components or token library. It is a starter file, not an existing design to overwrite.

Keep this export unchanged as the baseline. When a compatible Penpot MCP client is available, open this file, connect its session, inspect the page/components/tokens read-only, then propose a layout before making any writes.

## NOUS-specific design guardrails

- Penpot is a design/mocking tool, not a reason to change production Compose UI.
- Keep mockups, tokens and design research on a design/research branch or in a Penpot workspace.
- No production GUI changes, app-source UI code or merges without explicit owner selection and approval.
- Preserve the owner-approved dark, polished, futuristic direction while comparing alternatives.
- Keep the familiar chat-first interaction, response-only pinch zoom, empty-state greeting behavior and readable persistent tips.
- Adaptive presentation must never create permissions, approve actions, enable paid providers or weaken Free Only.
- Design activity states must correspond to real NOUS runtime events; no fake progress or simulated task execution.

## Decision and blocker

**Decision:** use hosted Penpot; do not self-host or install locally. Prefer OAuth remote MCP when a compatible client is available. Until this ChatGPT workspace can register/use that MCP server, use the native `.penpot` export/import bridge.

**Owner action received:** the Penpot export has been attached and inspected. No further file upload is required for the initial workspace review. If the owner later chooses a compatible external MCP client, authorize it through Penpot's OAuth browser flow and explicitly connect the file; do not provide an MCP key in chat.

## Sources actually reviewed

- Penpot Help Center — Penpot MCP server, full page: https://help.penpot.app/mcp/
- Penpot main repository MCP documentation, full page: https://github.com/penpot/penpot/blob/develop/docs/mcp/index.md
- Penpot main repository plugin examples and integration note: https://github.com/penpot/penpot/blob/develop/plugins/README.md
- Penpot Plugins & Integrations guide: https://help.penpot.app/user-guide/plugins-integrations/
- Penpot main repository: https://github.com/penpot/penpot
- Penpot native file format guide, full page: https://help.penpot.app/user-guide/export-import/penpot-file-format/
- Penpot export/import guide, full page: https://help.penpot.app/user-guide/export-import/export-import-files/
- Archived standalone MCP repo notice: https://github.com/penpot/penpot-mcp
- Model Context Protocol authorization specification (2025-11-25): https://github.com/modelcontextprotocol/modelcontextprotocol/blob/main/docs/specification/2025-11-25/basic/authorization.mdx
- OpenAI Help Center — Connecting custom MCP servers in ChatGPT: https://help.openai.com/en/articles/12584461-connecting-custom-mcp-servers-in-chatgpt

## Evidence classification

- **Verified fact:** official Penpot docs describe remote OAuth MCP, per-file MCP connection, session behavior and native export/import.
- **Verified fact:** the standalone `penpot-mcp` repository is archived; MCP implementation is integrated in the main repository.
- **Verified fact:** current ChatGPT tool inventory and plugin-directory search returned no Penpot connector; custom MCP setup is configured on ChatGPT web, not mobile.
- **Verified fact:** the archived penpot/penpot-plugins repository says its runtime, libraries and examples were integrated into the main Penpot repository.
- **Verified fact:** Penpot's current plugin documentation describes Penpot Hub installation and warns that third-party plugins may access design files.
- **Verified fact:** the uploaded Penpot archive contains one empty Page 1 and one empty Board frame measuring 19 × 448 pixels.
- **Inference:** a Penpot export/import bridge is the most practical no-install path for this mobile ChatGPT conversation.
- **Unknown:** whether the owner's Penpot account already has an existing design file or MCP-enabled workspace.


## Build257 update — 2026-12-05

The source-level follow-through found that NOUS already contains a generic MCP connector in `NousSkillPackEngine.kt`. The correct next step is to upgrade that connector with the official Kotlin MCP SDK, not to maintain a separate Penpot-specific transport.

- Build256 is now treated as a compatibility experiment only. Its dedicated `PenpotMcpClient` is not the intended permanent architecture.
- Build257 adds the official Kotlin SDK Streamable HTTP client to the existing connector and reuses the existing encrypted connector-token store.
- Context7 receives a host-authored resolve-library → query-docs read-only workflow.
- Penpot receives an overview-first read-only profile. The raw `execute_code` tool is never exposed, and all MCP writes remain disabled until exact schema arguments can be bound to owner approval.
- The SDK 0.16.0 client supports protocol versions through 2025-11-25. Penpot's current server has a legacy compatibility path, but the exact hosted endpoint still needs live verification.
- OAuth discovery, PKCE callback and token lifecycle are deferred to a later build; no token should be pasted into chat.
- See `docs/NOUS_MCP_GENERIC_CONNECTOR_RESEARCH_BUILD257_2026-12-05.md`.



## December 5, 2026 — current Penpot failure diagnosis

Penpot issue [#13458](https://github.com/penpot/penpot/issues/13458) documents that MCP OAuth initialization and `tools/list` may succeed while the browser plugin tab never reaches server-side `ready`. In that state, calls fail with `No Penpot sessions are connected`. The issue describes several possible causes, not one confirmed root cause:

- Cached plugin/server version mismatch: old plugin does not send required connection metadata; server closes with code 1008 or initialization times out.
- Reverse mismatch: new plugin calls `penpot.waitForSave` while an older editor build lacks that API.
- WebSocket host/origin rejection.
- Ten-second initialization timeout, potentially including multi-instance/Redis session-claim delays.
- A newer connection replaces the active tab connection.
- A possible old token issuer mismatch after OAuth key replacement; not confirmed as the production cause.

Do not repeatedly regenerate the key or reload the editor as a generic fix. NOUS Build266 classifies the known failure families and reports a specific recovery action without exposing raw server exception text. The separate Read-Only Bridge requests only `user:read`, `content:read`, and `library:read`; its live WSS handshake and read-only enforcement still require owner-assisted acceptance.

Build265 Android CI is verified: workflow #989, https://github.com/rjmjr69/Nous/actions/runs/47545974702. Build266 health diagnostics are under development on `feature/build266-penpot-connection-health`.



## December 5, 2026 — direct raw GitHub hosting

The standalone bridge no longer depends on GitHub Pages. Penpot's current plugin runtime fetches the manifest and code through browser `fetch()`, parses the manifest as JSON and loads the plugin code as text; relative `plugin.js` and `icon.svg` paths resolve from the manifest base. The pinned raw GitHub URL is `https://raw.githubusercontent.com/rjmjr69/Nous/b743058ca4bb4d470ac3265687bac614a3337c37/penpot-readonly-plugin/dist/manifest.json`. Build267 updates the app's copied URL to this immutable commit and checks that manifest and both assets return `Access-Control-Allow-Origin: *` or the exact Penpot origin. If that check fails, the supported fallback is a static host with explicit CORS headers (Cloudflare Pages or Netlify), not another OAuth key rotation.
