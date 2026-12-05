# NOUS Penpot least-privilege plugin bridge research

**Date:** December 5, 2026  
**Branch:** `feature/penpot-readonly-plugin`  
**Base:** verified Build263 commit `7a0a25baecf048c9c4ffcaa9e3686c438b13098a`  
**Purpose:** determine whether NOUS can connect to Penpot's hosted MCP service without the privileged integrated global plugin.

## Finding: integrated plugin is not least-privilege

Penpot constructs the integrated MCP plugin manifest internally in `frontend/src/app/main/data/workspace/mcp.cljs`. It assigns `scope: global` and `preg/mcp-permissions`. The permission set in `frontend/src/app/plugins/register.cljs` includes read and write permissions plus global management:
- read: `user:read`, `content:read`, `library:read`, `comment:read`
- write: `content:write`, `library:write`, `comment:write`
- global: `allow:global`, `manage:projects`, `manage:teams`, `manage:delete`
- local storage: `allow:localstorage`

The hosted plugin uses the `mcp` object injected by Penpot's frontend, which is why changing a manifest hosted outside Penpot does not change the integrated plugin's privileges.

Official source:
- https://github.com/penpot/penpot/blob/develop/frontend/src/app/main/data/workspace/mcp.cljs
- https://github.com/penpot/penpot/blob/develop/frontend/src/app/plugins/register.cljs
- https://github.com/penpot/penpot/blob/develop/mcp/packages/plugin/src/plugin.ts
- https://github.com/penpot/penpot/blob/develop/mcp/packages/plugin/src/main.ts
- https://github.com/penpot/penpot/blob/develop/mcp/packages/server/src/PluginBridge.ts
- https://github.com/penpot/penpot/blob/develop/frontend/src/app/config.cljs

## Promising alternative: standalone read-only plugin

The official MCP plugin source already supports a non-integrated/standalone mode:
- `plugin.ts` sets integrated mode only when the injected `mcp` object exists.
- Without integrated mode, the plugin UI is visible and the WebSocket client connects using the compile-time `PENPOT_MCP_WEBSOCKET_URL`.
- The official frontend config derives the WebSocket URL from the public URI plus `mcp/ws`; on Penpot SaaS this is expected to be `wss://design.penpot.app/mcp/ws`, but must be confirmed live.
- The server's `PluginBridge` reads `userToken` from the WebSocket query and requires it in multi-user mode.
- The official plugin already computes the tab session ID from `penpot.currentUser.sessionId` and sends file metadata during initialization.

A custom standalone plugin can therefore potentially use the hosted server while declaring only:
- `user:read` — obtain the Penpot user/session identity
- `content:read` — inspect pages and shapes
- `library:read` — inspect tokens and library assets

It must omit `scope: global`, `content:write`, `library:write`, `comment:write`, `manage:projects`, `manage:teams`, `manage:delete`, and `allow:localstorage`.

The plugin UI would collect the user's MCP key in a password field, connect over WSS with `?userToken=`, and hold the token only in memory. Disconnect clears the token. It must not persist or log it.

## Proposed implementation

1. Pin the upstream Penpot source to commit `c69e584129e46293f79561cc5190d004e8cfdd36` (MPL-2.0).
2. Build a standalone copy of `mcp/packages/plugin` with the official source and dependencies, preserving the upstream WebSocket/session protocol.
3. Replace the manifest with a non-global read-only permission set.
4. Add a password input to the plugin UI; connect to the fixed official SaaS WebSocket URL using the owner-supplied MCP key; clear the input and in-memory token on disconnect.
5. Make the injected `mcp` object optional safely, and keep the existing fallback workspace metadata path for non-global plugin mode.
6. Remove the official handler's temporary mutation of `penpot.flags` if it is unnecessary for read-only calls; retain only read operations and no rollback persistence.
7. Add tests proving the manifest contains no write/global permissions, the key is never persisted, disconnect clears it, and the plugin rejects unsupported task types.
8. Build and test the plugin in CI; publish the static bundle as a branch artifact and test the manifest URL via jsDelivr or GitHub Pages.
9. Verify the actual WebSocket origin, token type, and Penpot tab session routing with an owner-authorized test before integrating with NOUS.

## Critical open questions

- Does the standard Penpot plugin runtime expose `mcp` as an undefined global when the plugin is not the integrated plugin? The source declares the global optional, but a live plugin-runtime test is required.
- Does the hosted server accept a standalone plugin's `Origin` and the same `userToken`? The bridge code suggests yes, but the live request guard must be tested.
- Does `user:read` alone permit `penpot.currentUser.sessionId` in the standalone plugin?
- Does `content:read` + `library:read` support every typed read operation without additional permissions?
- The official MCP `high_level_overview` tool may execute a server-supplied code task. Inspect its implementation before considering any plugin-side code allowlist.
- The hosted server is trusted to dispatch code to the plugin; the custom manifest limits Penpot API write permissions, while NOUS continues to allow only its fixed typed read templates.

## Safety gate

Do not ask the owner to authorize the official integrated global plugin by default. First build and test the standalone read-only plugin. If it cannot connect, report the exact technical limitation and present the official broad permission set for informed owner approval. No design writes are in scope.

## Standalone plugin CI result — December 5, 2026

- Workflow #9 passed: https://github.com/rjmjr69/Nous/actions/runs/47544812730
- 65 upstream plugin tests passed.
- TypeScript compilation and Vite production build passed.
- Bundle validator passed: workspace scope, exact read-only permission set, four fixed code hashes, token password field, memory-only token handling and fixed WebSocket target.
- The generated bundle was committed at `cfb882e5ffb9423f833c6e3c14ffd9ee74c26bad`.
- Static manifest URL (pinned to that commit):
  `https://raw.githubusercontent.com/rjmjr69/Nous/cfb882e5ffb9423f833c6e3c14ffd9ee74c26bad/penpot-readonly-plugin/dist/manifest.json`
- Manifest verified from the exact commit:
  - scope: `file`
  - permissions: `user:read`, `content:read`, `library:read`
  - no write permissions, global scope, project/team management, comments, or local storage
- Workflow artifact: `15942328951`, 21,479 bytes, expires January 4, 2027.

**Not yet verified:** Penpot Plugin Manager installation from the static URL, actual WSS connection with an owner-issued MCP key, the plugin API permission boundary on a real file, and NOUS's first live read. The next step requires the owner to open a Penpot file, install the plugin by manifest URL, and enter the MCP key into the plugin UI. Do not use the official integrated global plugin for this test.


## Corrected workspace scope and static hosting status — December 5, 2026

- Official Penpot plugin documentation confirms the non-global scope is `workspace` (not `file`). The generated manifest now uses `"scope": "workspace"`.
- The only granted permissions remain `user:read`, `content:read`, and `library:read`.
- Workflow #14 passed: https://github.com/rjmjr69/Nous/actions/runs/47545827651
- 65 upstream tests, TypeScript/Vite build, and full bundle validator passed.
- Corrected bundle committed at `d9a4a14240d04978999e14e9dc76f4ead6410f46`.
- GitHub Pages deployment was skipped because the repository Pages site is not enabled yet. The build remains successful; no third-party CDN will be used for the token-bearing plugin UI.
- After the owner sets **Repository Settings → Pages → Build and deployment → Source: GitHub Actions**, the next plugin build will publish `https://rjmjr69.github.io/Nous/manifest.json`.
- The Android app's Build265 key-handoff screen must use this first-party Pages URL; do not use the older raw-GitHub or jsDelivr URLs for live token entry.

**Next owner action:** enable GitHub Pages using the setting above. Then the workflow can deploy and we can verify manifest, HTML, JS, CORS, and asset URLs before asking for a live Penpot key/tab test.


### Token transport note

The standalone plugin uses Penpot's upstream WebSocket protocol, which passes the MCP key as the `userToken` query parameter over `wss://design.penpot.app/mcp/ws`. TLS protects it in transit, but the query may be visible in browser developer/network diagnostics. Do not share browser network logs or screenshots containing request URLs. The plugin does not write the token to local storage or console logs and clears its in-memory token on disconnect/policy rejection.

