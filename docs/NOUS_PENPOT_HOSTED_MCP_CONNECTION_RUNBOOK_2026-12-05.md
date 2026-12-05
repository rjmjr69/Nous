# NOUS Penpot Hosted MCP Connection Runbook — 2026-12-05

**Branch:** `research/penpot-hosted-mcp-bridge`  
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

The current ChatGPT tool inventory exposes GitHub, Figma, Canva, MagicPath and other apps, but no Penpot connector and no tool to register an arbitrary remote MCP endpoint from this conversation. The ChatGPT custom-MCP setup documentation states that custom MCP server connections are configured on ChatGPT web, not mobile; availability is controlled by account/workspace plan and permissions. Therefore this mobile conversation cannot directly authorize or invoke Penpot MCP at this time.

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

**Owner assistance required to complete the bridge:** provide either (a) a Penpot file export (`.penpot`) attached to this conversation, or (b) a Penpot file share/export link that is accessible without exposing credentials. Do not provide an MCP key. If direct MCP inside ChatGPT becomes available through account/workspace settings, the OAuth endpoint is sufficient.

## Sources actually reviewed

- Penpot Help Center — Penpot MCP server, full page: https://help.penpot.app/mcp/
- Penpot main repository MCP documentation, full page: https://github.com/penpot/penpot/blob/develop/docs/mcp/index.md
- Penpot main repository: https://github.com/penpot/penpot
- Penpot native file format guide, full page: https://help.penpot.app/user-guide/export-import/penpot-file-format/
- Penpot export/import guide, full page: https://help.penpot.app/user-guide/export-import/export-import-files/
- Archived standalone MCP repo notice: https://github.com/penpot/penpot-mcp
- Model Context Protocol authorization specification (2025-11-25): https://github.com/modelcontextprotocol/modelcontextprotocol/blob/main/docs/specification/2025-11-25/basic/authorization.mdx
- OpenAI Help Center — Connecting custom MCP servers in ChatGPT: https://help.openai.com/en/articles/12584461-connecting-custom-mcp-servers-in-chatgpt

## Evidence classification

- **Verified fact:** official Penpot docs describe remote OAuth MCP, per-file MCP connection, session behavior and native export/import.
- **Verified fact:** the standalone `penpot-mcp` repository is archived; MCP implementation is integrated in the main repository.
- **Verified fact:** current ChatGPT workspace tool inventory and plugin directory search returned no Penpot connector.
- **Verified fact:** OpenAI documentation says custom MCP connections are configured on web, not mobile.
- **Inference:** a Penpot export/import bridge is the most practical no-install path for this mobile ChatGPT conversation.
- **Unknown:** whether the owner's Penpot account already has an existing design file or MCP-enabled workspace.
