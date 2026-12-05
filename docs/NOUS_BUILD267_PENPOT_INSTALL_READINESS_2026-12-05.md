# NOUS Build267 — Penpot bridge install readiness

**Date:** December 5, 2026  
**Branch:** `feature/build267-penpot-install-readiness`  
**Base:** Build266 connection-health workstream  
**Target:** 1.10.221 / versionCode 267

## Purpose

Build267 removes guesswork about whether the standalone Penpot Read-Only Bridge is actually published. The user can explicitly tap **Check plugin install readiness** in the Penpot settings area. NOUS checks the commit-pinned raw GitHub manifest and its two static assets before the user attempts installation.

## What is checked

- Fixed HTTPS URL: `https://raw.githubusercontent.com/rjmjr69/Nous/b743058ca4bb4d470ac3265687bac614a3337c37/penpot-readonly-plugin/dist/manifest.json`.
- Final manifest URL must remain on `raw.githubusercontent.com` and the exact repository/commit/dist path; the commit SHA is immutable.
- Response body capped at 64 KiB; connection and read timeouts are 8 seconds.
- Manifest identity must be exactly `NOUS Penpot Read-Only Bridge`.
- Workspace scope and manifest version 2 required.
- Permission set must exactly equal `user:read`, `content:read`, and `library:read`; extra write/global/manage permissions are rejected.
- Asset paths must be the two approved relative names `plugin.js` and `icon.svg`.
- Both assets are checked with HTTP GET headers and must resolve on the same pinned raw GitHub host. The checker sends the Penpot origin and requires `Access-Control-Allow-Origin: *` or `https://design.penpot.app` for the manifest and both assets.
- Redirects to any other host are rejected.
- The check is owner-invoked, runs on Dispatchers.IO, and uses no Penpot OAuth token, MCP key, or authorization header.

## User-facing outcomes

- `AVAILABLE`: manifest and both assets are published and the permission set is exact. This does not connect a Penpot tab.
- `NOT_PUBLISHED`: the pinned raw GitHub manifest returns 404/403; verify the exact commit and `dist/manifest.json` path in the public repository.
- `ASSET_MISSING`: manifest exists but plugin.js or icon.svg is missing/redirected; rerun the bridge publishing workflow.
- `INVALID_MANIFEST`: identity, scope, permissions or asset paths do not match the pinned read-only policy.
- `CORS_BLOCKED`: the public file is reachable but Penpot's browser origin is not allowed by the response headers.
- `NETWORK_ERROR`: public endpoint could not be reached or returned an unexpected status.

## Security and privacy

The checker accepts no model-provided URL, does not load credentials, never calls Penpot's MCP endpoint, does not select a session, and does not read design data. It validates only fixed, commit-pinned public files on `raw.githubusercontent.com` and confirms browser CORS compatibility. The user must separately install the plugin, paste their own key into the plugin's password field, connect the intended Penpot tab, and explicitly verify/select that session.

## CI

Build267's first run #1003 passed compilation/tests but was superseded by stricter raw-host/CORS validation. Corrected workflow #1012 passed patcher/validator, Full/Lite APK compilation/unit tests and CodeQL. Android Lint is running; artifact upload is pending.

## Next

1. Complete Build266 Android build/test verification.
2. Complete Build267 Android build/test verification.
3. Use the copied raw GitHub manifest URL to install the bridge; use the app's readiness check before installation.
4. Perform live Penpot acceptance: plugin initialization, session verification, overview/layers/tokens/library reads, owner lock cleanup.


## Hosting route: commit-pinned raw GitHub

No GitHub Pages configuration or separate hosting account is required. The app copies a manifest URL pinned to the exact verified bridge commit:

`https://raw.githubusercontent.com/rjmjr69/Nous/b743058ca4bb4d470ac3265687bac614a3337c37/penpot-readonly-plugin/dist/manifest.json`

Penpot's current plugin runtime fetches the manifest with `fetch()`, parses it as JSON, then fetches the plugin code as text; relative code/icon URLs resolve against the manifest's host/base path. Raw GitHub supports browser CORS for public files, so the pinned URL and sibling assets can be read directly. Penpot adds version/cache-busting query parameters; the raw host serves the same immutable commit files.

Build267 explicitly probes the response CORS header. If raw GitHub ever stops returning `Access-Control-Allow-Origin: *`, the checker reports `CORS_BLOCKED`; the fallback is Cloudflare Pages or Netlify with an explicit `Access-Control-Allow-Origin: *` header, as Penpot's deployment guide documents. Do not introduce a proxy or PAT unless this fallback is actually needed.

## Upstream compatibility check — December 5, 2026

The standalone bridge is pinned to Penpot commit `c69e584129e46293f79561cc5190d004e8cfdd36`. GitHub confirms this was also the `develop` branch HEAD on December 5, 2026 at 15:38 UTC, so the local bridge source is not stale relative to Penpot's current development branch. Its plugin package declares `@penpot/plugin-types` 1.7.0. This does **not** prove the hosted `design.penpot.app` deployment is running that same commit; frontend/backend deployment skew remains possible. Penpot issue #13458 was closed on December 3, but its reported symptoms and discussion did not identify one definitive production root cause. This further supports the decision to expose build identity and actual handshake/close diagnostics instead of repeatedly rotating keys.


## CORS and runtime evidence

Penpot's plugin runtime source uses browser `fetch()` for both `manifest.json` and `plugin.js`; the code response is consumed with `response.text()`, so raw GitHub's text/plain MIME for source files is not a blocker. Penpot's deployment guide warns that cross-origin hosting must provide CORS headers. The Build267 checker tests the exact `design.penpot.app` origin against the manifest and asset responses before returning AVAILABLE.

Sources: https://github.com/penpot/penpot/blob/c69e584129e46293f79561cc5190d004e8cfdd36/plugins/libs/plugins-runtime/src/lib/parse-manifest.ts ; https://github.com/penpot/penpot/blob/c69e584129e46293f79561cc5190d004e8cfdd36/frontend/src/app/main/data/plugins.cljs ; https://help.penpot.app/plugins/deployment/ ; https://cors.dev/guides/github-pages-cors


## Owner acceptance steps after Build267 is installed

1. Open a Penpot design file at `https://design.penpot.app`.
2. Open the Plugin Manager from the workspace toolbar/menu and choose **Load from URL** (Penpot's official guide also describes installing by pasting the author's `.json` manifest URL into the Plugin Manager).
3. In NOUS, copy the manifest URL from the Penpot settings screen and paste it into Penpot's Plugin Manager.
4. Review Penpot's permission prompt. It must be workspace-scoped and request only `user:read`, `content:read`, and `library:read`. If any write, global, project/team management, comment, or local-storage permission appears, cancel installation and report the mismatch.
5. Install and open **NOUS Penpot Read-Only Bridge**. Enter the MCP key only in the plugin's password field, click Connect, and keep the plugin window and Penpot tab open.
6. Copy the displayed Penpot tab session ID and paste it into NOUS's owner-only verification flow. NOUS must explicitly verify and select that session; it must not auto-select another tab.

Do not send the MCP key in ChatGPT, GitHub issues, screenshots or diagnostic text. On a phone, use the browser's **Desktop site** option if Penpot hides the Plugin Manager controls.
