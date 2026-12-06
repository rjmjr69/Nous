# NOUS Penpot Read-Only Bridge

This directory contains the built static plugin bundle generated from the official Penpot MCP plugin source at pinned commit `c69e584129e46293f79561cc5190d004e8cfdd36`.

## Security model

Unlike Penpot's integrated global MCP plugin, this standalone plugin declares only:
- `user:read`
- `content:read`
- `library:read`

It does not request global scope, content/library/comment write permissions, local storage, or project/team management permissions.

The plugin asks for a Penpot MCP key in a password field. The key is sent over WSS, held in JavaScript memory for reconnects, never written to local storage, and cleared on manual disconnect or policy rejection.

The plugin also enforces a SHA-256 allowlist of the five fixed NOUS Build280 read templates, including the hierarchy tree. It rejects any other `execute_code` task before execution. The build derives all five hashes from the pinned `ci/fixtures/PenpotReadOnlyInspectionPolicy.kt` source fixture and rejects Penpot write API calls in those templates. Build280 changed three of the four Build264 scripts, so the plugin bundle must be paired with the matching Build280 app source. If the app-authored templates change, refresh the fixture from the reviewed app source and rebuild.

## Build

The `Penpot Read-Only Bridge` GitHub Actions workflow:
1. Clones the pinned official Penpot source.
2. Applies the read-only manifest, in-memory key entry, response cap, and code hash allowlist.
3. Runs the upstream plugin tests and TypeScript/Vite build.
4. Validates the output bundle.
5. Commits `dist/` to this branch and attempts a first-party GitHub Pages deployment. If Pages is not enabled yet, the build still succeeds and deployment is skipped; enable Pages in repository settings and trigger another build.

## Install now — raw GitHub manifest (Pages not required)

The tested standalone bundle is pinned to commit `b3427385b1ac37bc61bc12049e3fa7c988482953`. Its manifest, `plugin.js` and `icon.svg` are present at that commit.

Manifest URL:

`https://raw.githubusercontent.com/rjmjr69/Nous/b3427385b1ac37bc61bc12049e3fa7c988482953/penpot-readonly-plugin/dist/manifest.json`

In Penpot, open a design file, open the Plugins panel/Plugin Manager, choose **Add plugin by URL**, and paste the manifest URL. Penpot's official plugin guide describes the manifest-URL installation flow: https://help.penpot.app/plugins/getting-started/.

GitHub Pages is optional. It is not enabled in this repository, but the pinned raw-GitHub manifest route is available without enabling it.

## Connection model — no OAuth or offline permission

- This standalone bridge does **not** use an OAuth client or team-level OAuth application.
- It is **not an offline plugin**; it connects to the Penpot-hosted MCP WebSocket endpoint and requires network access.
- Launch the installed plugin, paste your own least-privilege Penpot MCP key into its password field, and connect.
- The key is held in JavaScript memory and cleared on disconnect; do not paste it into ChatGPT, GitHub issues or project documentation.
- Penpot's WebSocket API requires the key in the connection URL query string. TLS protects it in transit, but query strings can be recorded by infrastructure logs. Use a dedicated read-only key, inspect access/logging controls, and revoke the key after testing if exposure is a concern.

Copy the session ID shown by the plugin and select that exact session in NOUS. The five NOUS MCP tool names are:
- `nous_penpot_file_overview`
- `nous_penpot_layer_inventory`
- `nous_penpot_token_inventory`
- `nous_penpot_library_inventory`
- `nous_penpot_hierarchy_tree`

## Important

The custom bridge build has passed its pinned-upstream plugin tests, TypeScript/Vite build and bundle validator; the generated static bundle is committed at the SHA above. It is not considered operational until its manifest URL loads in Penpot, the WebSocket connection is accepted, the read-only permission boundary is verified, and NOUS completes a real read against the owner-selected tab. The official integrated global plugin remains a separate, broader-permission option and is not the default.



## December 6 verification note

- The Android `PenpotBridgeManifestChecker` pins the same tested bundle at commit `b3427385b1ac37bc61bc12049e3fa7c988482953`. The previous README pin `d9a4a14240d04978999e14e9dc76f4ead6410f46` resolved to identical manifest, plugin.js and icon.svg Git blobs, but the documentation now uses the exact pin enforced by the app.
- Workflow #14 passed the pinned upstream build, least-privilege validator, bundle upload and generated static-bundle commit. GitHub Pages configuration step completed, but Pages upload/deploy were skipped because Pages is not enabled. Use the pinned raw-GitHub manifest URL below; do not claim Pages hosting is live.
- Operational acceptance is still pending: install the manifest in Penpot, paste the owner's dedicated read-only MCP key directly into the plugin, connect, copy the exact session ID into NOUS, and run an owner-approved read-only inspection. Never place the MCP key in ChatGPT, GitHub, Dropbox or project documents.
