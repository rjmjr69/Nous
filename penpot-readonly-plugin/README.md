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
5. Commits `dist/` to this branch so it can be served as static assets.

## Install after CI succeeds

Use the exact commit SHA created by the generated-bundle commit. The manifest URL format is:

`https://raw.githubusercontent.com/rjmjr69/Nous/cfb882e5ffb9423f833c6e3c14ffd9ee74c26bad/penpot-readonly-plugin/dist/manifest.json`

In Penpot, open a design file, open the Plugins panel/Plugin Manager, choose the option to add a plugin by URL, and paste the manifest URL above. Penpot's official plugin guide describes this manifest-URL installation flow: https://help.penpot.app/plugins/getting-started/. Then launch the installed NOUS bridge, paste your own Penpot MCP key into its password field, and connect. Do not paste the key into ChatGPT or a public issue.

Copy the session ID shown by the plugin and select that exact session in NOUS. The four NOUS commands are:
- `/penpot-overview`
- `/penpot-layers`
- `/penpot-tokens`
- `/penpot-library`

## Important

The custom bridge build has passed its pinned-upstream plugin tests, TypeScript/Vite build and bundle validator; the generated static bundle is committed at the SHA above. It is not considered operational until its manifest URL loads in Penpot, the WebSocket connection is accepted, the read-only permission boundary is verified, and NOUS completes a real read against the owner-selected tab. The official integrated global plugin remains a separate, broader-permission option and is not the default.
