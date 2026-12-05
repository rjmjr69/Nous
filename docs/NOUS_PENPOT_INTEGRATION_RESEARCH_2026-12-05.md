# NOUS Penpot Integration Research — GitHub, MCP and Android Design Handoff

**Date:** 2026-12-05  
**Status:** Research finding; no Penpot instance or design file connected in this workspace.

## Owner direction
The owner authorizes using Penpot for NOUS GUI mockups and research, without requiring a local installation. GUI work remains concept-only: do not commit generated screen/theme/navigation implementation into production Android source without explicit approval.

## What “Penpot is on GitHub” means
Penpot's source code and official documentation are hosted at https://github.com/penpot/penpot and https://github.com/penpot/penpot-docs. GitHub hosting makes the project source, docs, issues and plugins inspectable; it does not itself provide a running Penpot design editor, a Penpot account, a design workspace, or a file to edit.

The official project offers:
- Hosted SaaS editor at https://design.penpot.app/
- Self-hosted deployment (Docker or other documented methods)
- Open API with access tokens
- Webhooks
- Plugin system
- An official hosted or self-hosted MCP server for AI-assisted design/code workflows; Penpot describes the server as open/free with no Penpot AI credits for MCP calls
- Standard export formats including .penpot and ZIP with SVG/JSON content

Official sources:
- Penpot repository: https://github.com/penpot/penpot
- Penpot docs repository: https://github.com/penpot/penpot-docs
- Integration API: https://penpot.app/integrations-api
- Official MCP server: https://penpot.app/ai/mcp-server
- Self-hosting guide: https://github.com/penpot/penpot-docs/blob/main/technical-guide/getting-started.md
- Plugin creation guide: https://github.com/penpot/penpot-docs/blob/main/plugins/create-a-plugin.md
- Import/export guide: https://github.com/penpot/penpot-docs/blob/main/user-guide/import-export/index.njk
- Token export tool: https://github.com/penpot/penpot-export

## Workspace capability check
The current ChatGPT connected-tool catalog has GitHub, Figma, Canva, MagicPath and tldraw integrations but no Penpot-specific connector/MCP tool. Penpot's own hosted MCP service is real and supports compatible MCP clients, but this ChatGPT session does not expose a generic remote-MCP connection control or a Penpot MCP tool. The current NOUS GitHub repository tree also contains no Penpot design archive or Penpot file. Therefore this agent can inspect Penpot source/docs and prepare compatible SVG/JSON/design-token assets, but cannot directly open or edit a hosted Penpot canvas from this session yet.

No Penpot service was installed, deployed, or started. No owner token was requested or stored.

## Best no-local-install route
1. Use the hosted Penpot editor in a browser if the owner has an account/workspace.
2. If an existing NOUS Penpot file exists, provide its share URL or file export (.penpot or standard ZIP). The design file can then be inspected and used as a source.
3. For direct automated editing, use Penpot's official hosted MCP endpoint with a compatible MCP client, or deploy its server in a controlled environment. Penpot says its MCP server is open/free and MCP calls do not consume Penpot AI credits. The current ChatGPT session lacks a Penpot MCP connector, so this requires a supported external MCP client/bridge or a future connector enablement. API access requires an owner-controlled token; never place the token in GitHub, a chat message or source code.
4. If direct connector setup is not available, export/import SVG and design tokens between Penpot and the existing Figma/tldraw workflows. Penpot's standard ZIP export contains SVG and JSON and is more interoperable than the binary .penpot package.

## Recommended design-system handoff
- Define semantic tokens: surface/background/elevated surface, text hierarchy, borders, accent, success/warning/error, focus, disabled.
- Define typography scale, spacing scale, radii, elevation, icon and motion tokens.
- Define compact/medium/expanded layout variants rather than device-model-specific designs.
- Define component states: idle, working, waiting for owner, approval required, paused, retrying, complete, failed.
- Map design tokens to Compose theme only after owner approval. Keep mockup assets separate from production source.

## Android implementation research
Android's current guidance uses dynamic window size classes rather than a fixed “phone/tablet” device test. Width classes: compact <600dp, medium 600–<840dp, expanded 840–<1200dp, large 1200–<1600dp, extra-large ≥1600dp. Height is classified separately. Window classes can change while the app is running due to fold/unfold, rotation, split-screen or window resizing. NOUS should adapt to available window bounds, not device labels.

For NOUS:
- Compact: one primary pane; chat-first bottom navigation and contextual actions near composer.
- Medium: preserve chat as anchor; use navigation rail or compact side surface where it helps.
- Expanded+: persistent navigation plus chat/task/research multi-pane layouts.
- Compact height: avoid multi-pane expansion; prioritize composer and current task.
- Preserve scroll, message, composer and task state across size changes.
- Use previews/tests at all breakpoints and dynamic resize transitions.

## Research classification
- Verified fact: Penpot is an open-source design platform with public source, API, webhooks, plugins, MCP and self-hosting documentation.
- Verified fact: no Penpot-specific connector is currently exposed in this ChatGPT tool catalog; no Penpot files are present in the current NOUS repository tree.
- Inference: hosted Penpot plus a supported MCP/API bridge is the best route to avoid local installation.
- Unknown: whether the owner already has a Penpot account or existing NOUS workspace/file; whether the hosted MCP server can be connected to this ChatGPT account through an approved route.

## Security
Treat design files as untrusted input. Do not execute plugin scripts or imported code. Review SVGs for external references and scripts before importing into build assets. Do not commit access tokens, private design links or owner identity data. No GUI production code is authorized by this research.
