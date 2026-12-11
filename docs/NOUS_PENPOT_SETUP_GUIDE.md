# NOUS Penpot Read-Only Bridge — Setup Guide

Updated: December 6, 2026

# NOUS Penpot Read-Only Bridge — Setup Guide

Updated: December 11, 2026

## Choose the connection path

NOUS has two separate Penpot connection modes. **The recommended path is the native NOUS app OAuth connection.** The standalone Read-Only Bridge plugin is optional and uses a manually supplied MCP key; its "does not use OAuth" statement applies only to that plugin, not to the native app.

### Native NOUS app connection (recommended)

1. Unlock NOUS owner mode.
2. Open **Tools** or **Explore**, then open **Skill Packs, MCP Connectors & Playbooks**.
3. Tap **Connect Penpot (OAuth)**. NOUS discovers Penpot's OAuth metadata and opens Penpot in a browser tab.
4. Review the NOUS client and the Penpot account shown by Penpot. Approve only if you want to authorize NOUS.
5. Return to NOUS. The app validates the callback, exchanges the authorization code using PKCE, and stores the resulting token in encrypted owner storage. You do not need to copy the key or create a team OAuth application.
6. In Penpot, open a design file and choose **MCP → Connect** in that tab. Account authorization alone does not connect a design tab.
7. Copy that tab's MCP session ID, paste it into NOUS, choose **Verify & add Penpot tab**, then explicitly tap **Select**. NOUS does not auto-select even a single available tab.

The native app uses the five fixed read-only inspection operations. It requires owner mode and explicit tab selection; there is no automatic tab fallback.

### Optional standalone Read-Only Bridge plugin

Use this path only if you specifically want the separate plugin UI inside Penpot. It does not use OAuth: you explicitly copy the saved Penpot MCP key from NOUS and paste it into the plugin's password field. The key remains in plugin memory and is sent over the Penpot WebSocket URL. Do not paste the key into ChatGPT, email, GitHub issues or project documentation.

## What the standalone bridge does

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

   `https://raw.githubusercontent.com/rjmjr69/Nous/743f56289283a3e0dadabc788e14465c44936512/penpot-readonly-plugin/dist/manifest.json`

5. Install and launch **NOUS Penpot Read-Only Bridge**.

If the browser is on a phone, the editor may need the browser's **Desktop site** mode. Penpot plugin UI is not an offline/mobile-native workflow; a full desktop browser may be more reliable. The native NOUS app OAuth path does not require this standalone plugin.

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
- **CORS_BLOCKED:** the pinned raw-GitHub host is not permitting Penpot browser requests. The current app checker accepts only its exact pinned raw-GitHub manifest and asset URLs; it does not accept GitHub Pages, Cloudflare Pages or Netlify URLs. Do not install from an alternate host until the app's URL allowlist, asset resolver, checker and tests have been updated in a reviewed build.
- **NETWORK_ERROR:** check connectivity and retry.
- **INVALID_MANIFEST:** do not install; report the result so the pinned manifest can be reviewed.

## Important distinctions

- This standalone bridge does **not** use OAuth. The native NOUS app uses OAuth; these are separate connection modes.
- It is **not offline**; it requires a live Penpot MCP WebSocket connection.
- GitHub Pages is not required for the current pinned raw-GitHub install route when the readiness checker reports AVAILABLE.
- Never paste the MCP key into ChatGPT, GitHub issues, email, or project documentation.
- Read-only scope is enforced by the manifest and a SHA-256 allowlist of five app-authored read templates. The build validates those templates for write API calls.
