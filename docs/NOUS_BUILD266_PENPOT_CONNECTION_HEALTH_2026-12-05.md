# NOUS Build266 — Penpot connection health and compatibility diagnostics

**Date:** December 5, 2026  
**Branch:** `feature/build266-penpot-connection-health`  
**Base:** Build265 `feature/build265-penpot-key-handoff`  
**Target:** 1.10.220 / versionCode 266

## Executive finding

Penpot's MCP problem is not one single OAuth failure. Penpot issue [#13458](https://github.com/penpot/penpot/issues/13458) documents a state where OAuth initialization and `tools/list` can succeed while no browser-tab plugin reaches the server's `ready` state. The resulting user-facing error is `No Penpot sessions are connected`.

The issue describes several distinct causes:
- Cached plugin/server version mismatch. An older plugin does not send the newer server's required connection metadata; the server closes the WebSocket with code 1008 or the 10-second initialization timeout fires.
- Reverse version mismatch. A newer plugin can call `penpot.waitForSave`, which is missing from an older editor build.
- WebSocket host/origin rejection.
- Initialization timeout, potentially including slow multi-instance/Redis session-claim registration.
- A competing/newer connection replacing the current session.
- A possible old-token issuer mismatch after OAuth key rotation; this was explicitly not confirmed as the cause.

The issue's comment says the exact production cause was not confirmed from server logs. NOUS must not pretend that regenerating a key, reloading a tab, or repeating OAuth is a universal fix.

## Build266 implementation

Adds a pure local `PenpotConnectionHealthPolicy` with bounded error-chain inspection and safe user-facing diagnoses:
- `PLUGIN_PROTOCOL_MISMATCH`
- `EDITOR_API_MISMATCH`
- `TAB_NOT_READY`
- `TAB_SUSPENDED`
- `ORIGIN_REJECTED`
- `HANDSHAKE_TIMEOUT`
- `SESSION_REPLACED`
- `AUTHENTICATION`
- `UNKNOWN`

A second critical implementation detail came from the official Kotlin MCP SDK contract: tool-execution failures are normally returned as `CallToolResult(isError = true)`, not thrown as protocol exceptions. A transport-only try/catch would miss the exact Penpot "No Penpot sessions are connected" response and could instead pass the error string into a JSON parser. Build266 checks `isError` before parsing and routes the returned text through the safe classifier. Source: https://kotlin.sdk.modelcontextprotocol.io/kotlin-sdk-core/io.modelcontextprotocol.kotlin.sdk.types/-call-tool-result/index.html.

The policy:
- Performs no network calls.
- Never returns raw server messages, headers, bearer tokens, or arbitrary exception text.
- Maps known selected-tab failures into the existing in-memory session registry so a failed tab is no longer left marked active.
- Clears only the affected session's selected state; unrelated sessions remain selected.
- Wraps Penpot's initial `high_level_overview` handshake and the fixed owner-approved metadata probe with actionable error messages.
- Rethrows coroutine cancellation instead of converting cancellation into a connection error.
- Does not enable writes, model-authored code, auto-selection, cross-session fallback, or additional permissions.

## Recommended recovery matrix

| Observed failure | NOUS diagnosis | Recovery |
|---|---|---|
| `Expected connection metadata`, close 1008 | Plugin protocol too old for server | Update/reinstall the NOUS bridge, reload the Penpot tab, reconnect once |
| Missing `penpot.waitForSave` / Plugin API support | Plugin too new for editor | Reload/update Penpot editor and bridge to compatible releases |
| `No Penpot sessions are connected` | No ready design-tab session; OAuth may still be valid | Open the intended file, launch/connect the bridge, keep tab active, copy and verify a fresh session ID |
| Browser says plugin tab frozen | Browser suspended the tab | Focus the Penpot tab, reopen bridge if needed, reconnect and re-verify |
| Host/origin rejected | WebSocket request guard rejected origin | Keep official endpoint; verify bridge is launched in design.penpot.app; do not bypass origin checks |
| Initialization timeout | Plugin handshake did not complete | Keep tab active and retry once; persistent timeout points to deploy/version/session-claim issue, not automatically a bad key |
| Connection replaced | Competing bridge connection claimed session | Disconnect duplicate bridge instance, reconnect intended tab, copy fresh ID |
| 401/invalid bearer | Credential rejected | Re-authorize through Penpot and repeat owner-approved key handoff |

## Parallel workstreams and blockers

1. **Android Build266:** local connection diagnosis and session-state invalidation. This work can compile/test without live Penpot credentials.
2. **Standalone bridge branch:** `feature/penpot-readonly-plugin`. Its pinned-upstream tests, TypeScript/Vite build and bundle validator passed. It remains a separate branch; no live WSS or Penpot permission acceptance is claimed.
3. **Owner setup gate:** repository GitHub Pages must be enabled with Settings → Pages → Build and deployment → Source: GitHub Actions before the documented first-party manifest URL can be used. This is a one-time owner action, not a coding task. Do not ask the user to share the MCP key in chat.
4. **Live acceptance:** after Pages deploys, test manifest loading, WebSocket handshake, read-only permission set, explicit session verification, all four inspection commands, and owner-lock cleanup.

## Security boundaries

- Do not approve Penpot's official integrated global MCP plugin as read-only. Its documented integrated permission set includes content/library/comment write, global scope, and project/team/delete management.
- The standalone bridge manifest is workspace-scoped and requests only `user:read`, `content:read`, and `library:read`.
- The bridge key is entered by the owner in the plugin password field and held in memory only.
- The plugin's `execute_code` bridge accepts only exact, pre-reviewed Build264 read-template hashes. The Android model-facing tool surface still blocks raw `execute_code`.
- No key, session ID, raw design data, or raw exception text is placed in diagnostics.
- OAuth authorization, an MCP HTTP session, a ready plugin tab, and selected design session remain separate states.

## CI

Build266 Android CI is triggered by the new branch and its new patcher/validator steps. Do not claim Build266 compilation, tests, APKs, CodeQL or lint completion until its workflow reaches success and artifacts are inspected.

## Sources

- Penpot MCP Help Center: https://help.penpot.app/mcp/
- Penpot MCP current help: https://help.penpot.dev/mcp/
- Penpot issue #13458: https://github.com/penpot/penpot/issues/13458
- Penpot multi-file session design: https://github.com/penpot/penpot/issues/11759
- Penpot plugin permissions: https://help.penpot.app/plugins/getting-started/
- Penpot MCP server source: https://github.com/penpot/penpot/tree/develop/mcp

## Next build priorities

- Build267: make the standalone bridge's deployed manifest URL and asset URLs verifiable, publish a deployment/health report, and expose bridge build identity so version mismatch can be proven rather than guessed.
- Build268: add explicit connection-stage telemetry (OAuth authorized, MCP transport initialized, plugin tab ready, owner-selected session, operation accepted) with bounded enums only; no tokens or raw errors.
- Continue independent roadmap work on capability planning and agent task reliability rather than waiting for live Penpot access.


## Additional parallel bridge work — December 5, 2026

- The Kotlin MCP SDK's official `CallToolResult` contract confirms that tool-level errors are returned as `isError = true` results rather than necessarily thrown exceptions. Build266 now checks this flag before parsing the result in the overview, typed inspection, and explicit session-verification paths. This closes the exact error-handling blind spot that could otherwise turn Penpot's no-session response into a JSON parse failure.
- Build266 workflow #1001 reached the new patcher and failed only the custom validator because explicit session verification still lacked the result-boundary check. That gap is fixed; #1002 is the rerun. No Build266 compile/test/APK claim yet.
- Standalone bridge diagnostics branch `feature/penpot-bridge-diagnostics` has completed CI plugin workflow #19 successfully. Artifact `15955430541` (22,291 bytes). It displays the pinned build identity and safe socket/initialize/session-presence/close-code/version-warning state. No key, session ID value, raw close reason or design content is included.
- GitHub Pages deployment is still not enabled. Workflow #1004 built and validated the bundle but skipped Pages upload/deploy after GitHub returned 404 for the repository Pages site. Owner action remains Settings → Pages → Build and deployment → Source: GitHub Actions.


## Upstream compatibility check — December 5, 2026

The standalone bridge is pinned to Penpot commit `c69e584129e46293f79561cc5190d004e8cfdd36`. GitHub confirms this was also the `develop` branch HEAD on December 5, 2026 at 15:38 UTC, so the local bridge source is not stale relative to Penpot's current development branch. Its plugin package declares `@penpot/plugin-types` 1.7.0. This does **not** prove the hosted `design.penpot.app` deployment is running that same commit; frontend/backend deployment skew remains possible. Penpot issue #13458 was closed on December 3, but its reported symptoms and discussion did not identify one definitive production root cause. This further supports the decision to expose build identity and actual handshake/close diagnostics instead of repeatedly rotating keys.
