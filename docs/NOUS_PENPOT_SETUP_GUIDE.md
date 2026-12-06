# NOUS Penpot Read-Only Bridge — Setup Guide

Updated: December 6, 2026

## What this bridge does

The standalone NOUS plugin exposes a narrow, read-only Penpot connection for inspecting:
- File and workspace overview
- Layer inventory
- Design token inventory
- Library inventory
- Hierarchy tree

It does not create, edit, delete, move, rename or publish Penpot objects. The plugin manifest requests only `user:read`, `content:read`, and `library:read`.

## Install the pinned plugin

1. Open the Penpot web editor and open a design file.
2. Open the Plugins panel or Plugin Manager.
3. Choose **Add plugin by URL**.
4. Paste this pinned manifest URL:

   `https://raw.githubusercontent.com/rjmjr69/Nous/b3427385b1ac37bc61bc12049e3fa7c988482953/penpot-readonly-plugin/dist/manifest.json`

5. Install and launch **NOUS Penpot Read-Only Bridge**.

If the browser is on a phone, the editor may need the browser's **Desktop site** mode. Penpot plugin UI is not an offline/mobile-native workflow; a full desktop browser may be more reliable.

## Connect the bridge

1. Create or select a dedicated least-privilege Penpot MCP key in Penpot.
2. Paste it into the plugin's password field and connect.
3. Copy the session ID shown by the plugin.
4. In NOUS, select that exact Penpot session before invoking inspection tools.

The plugin holds the key in JavaScript memory and clears it on disconnect. The Penpot WebSocket protocol sends the key in the connection URL over TLS; infrastructure logs may record query strings. Use a dedicated key, avoid sharing it, and revoke it after testing if exposure is a concern.

## Verify availability in NOUS

Run the Penpot bridge manifest check. A successful result confirms:
- The pinned manifest is reachable
- The manifest has the exact read-only permissions
- `plugin.js` and `icon.svg` exist
- The static host permits browser CORS access

An AVAILABLE result verifies installation assets only; it does not prove that a Penpot tab is connected or that design data was read.

## If the check fails

- **NOT_PUBLISHED / ASSET_MISSING:** verify the pinned commit and bundle files.
- **CORS_BLOCKED:** the raw host is not permitting Penpot browser requests. GitHub Pages is prepared in the workflow but is not enabled in repository settings. Enable Pages using GitHub Settings → Pages → Build and deployment → GitHub Actions, then rerun the publishing workflow; alternatively use a trusted static host that supplies `Access-Control-Allow-Origin: *`.
- **NETWORK_ERROR:** check connectivity and retry.
- **INVALID_MANIFEST:** do not install; report the result so the pinned manifest can be reviewed.

## Important distinctions

- This bridge does **not** use OAuth.
- It is **not offline**; it requires a live Penpot MCP WebSocket connection.
- Never paste the MCP key into ChatGPT, GitHub issues, email, or project documentation.
- Read-only scope is enforced by the manifest and a SHA-256 allowlist of five app-authored read templates. The build validates those templates for write API calls.
