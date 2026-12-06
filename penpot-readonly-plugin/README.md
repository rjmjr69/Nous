# NOUS Penpot Read-Only Bridge

This directory contains the built static plugin bundle generated from the official Penpot MCP plugin source at pinned commit `c69e584129e46293f79561cc5190d004e8cfdd36`.

## Security model

Unlike Penpot's integrated global MCP plugin, this standalone plugin declares only:
- `user:read`
- `content:read`
- `library:read`

It does not request global scope, content/library/comment write permissions, local storage, or project/team management permissions.

The plugin asks for a Penpot MCP key in a password field. The key is sent over WSS, held in JavaScript memory for reconnects, never written to local storage, and cleared on manual disconnect or policy rejection.

The plugin also enforces a SHA-256 allowlist of the four fixed NOUS Build264 read templates. It rejects any other `execute_code` task before execution. If the NOUS templates change, update the hash allowlist in `ci/build_penpot_readonly_plugin.py` and rebuild.

## Build

The `Penpot Read-Only Bridge` GitHub Actions workflow:
1. Clones the pinned official Penpot source.
2. Applies the read-only manifest, in-memory key entry, response cap, and code hash allowlist.
3. Runs the upstream plugin tests and TypeScript/Vite build.
4. Validates the output bundle.
5. Commits `dist/` to this branch and attempts a first-party GitHub Pages deployment. If Pages is not enabled yet, the build still succeeds and deployment is skipped; enable Pages in repository settings and trigger another build.

## Install after CI succeeds

After the repository owner enables GitHub Pages with **Settings → Pages → Build and deployment → Source: GitHub Actions**, the plugin workflow publishes the bundle at:

`https://rjmjr69.github.io/Nous/manifest.json`

In Penpot, open a design file, open the Plugins panel/Plugin Manager, choose the option to add a plugin by URL, and paste the manifest URL above. Penpot's official plugin guide describes this manifest-URL installation flow: https://help.penpot.app/plugins/getting-started/. Then launch the installed NOUS bridge, paste your own Penpot MCP key into its password field, and connect. Do not paste the key into ChatGPT or a public issue.

Copy the session ID shown by the plugin and select that exact session in NOUS. The four NOUS commands are:
- `/penpot-overview`
- `/penpot-layers`
- `/penpot-tokens`
- `/penpot-library`

## Important

The custom bridge build has passed its pinned-upstream plugin tests, TypeScript/Vite build and bundle validator; the generated static bundle is committed at the SHA above. It is not considered operational until its manifest URL loads in Penpot, the WebSocket connection is accepted, the read-only permission boundary is verified, and NOUS completes a real read against the owner-selected tab. The official integrated global plugin remains a separate, broader-permission option and is not the default.


## Connection diagnostics

The diagnostics panel exposes the standalone bridge build ID, pinned upstream commit, WebSocket endpoint (without the key query parameter), UI connection state, WebSocket ready state, whether the plugin initialization handshake completed, whether a design session ID is present, last close code/category, version-mismatch warning state, reconnect attempts, and tab visibility.

The owner can copy this summary manually. It deliberately excludes the MCP key, raw close reason, session ID value, file identity, and design contents. The panel helps distinguish a socket that opened from a plugin session that actually completed the `initialized` handshake. It does not prove that the Penpot server has registered the session as ready; NOUS still verifies the owner-pasted session with a fixed read-only metadata probe.

The build workflow is on the isolated branch `feature/penpot-bridge-diagnostics`. Live Penpot WebSocket, permission and phone acceptance remain unverified until the owner enables GitHub Pages and performs the setup.


## Direct raw-GitHub install URL (preferred)

The Build267 Android integration uses this immutable manifest URL, pinned to the verified bundle commit:

`https://raw.githubusercontent.com/rjmjr69/Nous/d9a4a14240d04978999e14e9dc76f4ead6410f46bb4d470ac3265687bac614a3337c37/penpot-readonly-plugin/dist/manifest.json`

Penpot's plugin runtime fetches the manifest as JSON and the plugin code as text; the manifest's version-2 relative `plugin.js` and `icon.svg` paths resolve from the same raw-GitHub directory. The Build267 app checks the CORS response on the manifest and both assets before telling the owner installation is ready. No GitHub Pages configuration or PAT is required. Pages remains an optional alternative host.
