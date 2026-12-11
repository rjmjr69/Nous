# Build330 Penpot research — December 11, 2026

## Official connection modes

Penpot's current official MCP guide documents two remote connection paths:

1. OAuth sign-in: add the remote MCP URL without a key, start sign-in, review the client and account in Penpot, and allow access. Penpot sends the MCP key to the client; the user does not need to copy it. After account authorization, each design tab still has to be opened and explicitly connected from Penpot's MCP menu.
2. Manual MCP key: use the URL with the `userToken` parameter for clients that cannot perform OAuth or for instances without sign-in support. The key is sensitive and shown only once in Penpot.

NOUS's native Android app implements the first path with OAuth metadata discovery, CIMD, PKCE S256, state/issuer validation, a reverse-domain callback, token exchange, encrypted token storage and explicit owner-selected Penpot tab verification. The optional NOUS Read-Only Bridge plugin implements the second path and requires a manually copied key. These are separate modes; the standalone plugin's statement "does not use OAuth" must not be confused with the native app's OAuth support.

Official references:
- Penpot remote MCP in 3 steps: https://help.penpot.app/mcp/
- Penpot OAuth MCP configuration: https://help.penpot.app/technical-guide/configuration/
- Penpot MCP server configuration: https://github.com/penpot/penpot/blob/develop/docs/technical-guide/configuration.md
- MCP authorization specification / client registration: https://modelcontextprotocol.io/specification/2025-11-25/basic/authorization

## Pinned plugin mismatch

Current app source exposed two pins:
- Copy button URL: commit `b743058ca4bb4d470ac3265687bac614a3337c37`.
- Readiness checker and standalone plugin README: commit `743f56289283a3e0dadabc788e14465c44936512`.

The two manifest files contain the same plugin name, workspace scope, version 2 and exact permissions `user:read`, `content:read`, `library:read`. Their compiled `plugin.js` files differ (Git blob SHA `57946a66b5e28e8a86d7bfb1c40ec93cb9208b3d` versus `919f4d1d710771afb45b0b3af7f458f4af13d0f7`). The older copied bundle has four SHA-256 execution-template hashes; the checker-pinned bundle has five. The app's fixed policy exposes five inspection operations, including hierarchy. This is a pin drift, not a permissions drift.

Build330 removes the duplicate URL source by setting `PenpotOAuthClientMetadata.PLUGIN_MANIFEST_URL = PenpotBridgeManifestChecker.MANIFEST_URL`. A regression test asserts equality and strict URL allowlist acceptance.

## CORS / static-host correction

The app's readiness checker currently accepts only the pinned `raw.githubusercontent.com` manifest and asset paths. It checks `Access-Control-Allow-Origin` for either `*` or `https://design.penpot.app`. It does not accept a GitHub Pages, Cloudflare Pages or Netlify URL.

The prior app UI text incorrectly stated that GitHub Pages must be enabled for first-time setup. The current raw-GitHub route is sufficient when the readiness checker reports AVAILABLE. If it reports CORS_BLOCKED, changing to another host requires a reviewed app update to the URL allowlist, asset resolver, checker and tests. Enabling GitHub Pages alone cannot make the current checker accept a Pages URL.

## Least-privilege boundary

The standalone bridge manifest is workspace-scoped and requests only `user:read`, `content:read`, and `library:read`. It rejects any manifest with extra permissions. The app uses the native OAuth token directly for the five fixed read-only inspection operations and requires explicit owner-selected session IDs; no automatic tab selection or fallback is allowed.

The official Penpot Plugin API documents global permissions such as `manage:projects`, `manage:teams` and `manage:delete`; NOUS's standalone bridge deliberately does not request them:
- https://help.penpot.app/plugins/create-a-plugin/
- https://help.penpot.app/plugins/getting-started/

## Limitations

The source and tests can verify pin parity, callback policy, encrypted storage, session selection and the read-only operation boundary. They cannot prove the user's Penpot account approval, browser callback handoff, actual design-tab connection or plugin CORS behavior on the user's device. Those remain owner-device acceptance checks.
