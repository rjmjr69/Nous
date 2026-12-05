# NOUS Build267 — Penpot bridge install readiness

**Date:** December 5, 2026  
**Branch:** `feature/build267-penpot-install-readiness`  
**Base:** Build266 connection-health workstream  
**Target:** 1.10.221 / versionCode 267

## Purpose

Build267 removes guesswork about whether the standalone Penpot Read-Only Bridge is actually published. The user can explicitly tap **Check plugin install readiness** in the Penpot settings area. NOUS checks the public GitHub Pages manifest and its two static assets before the user attempts installation.

## What is checked

- Fixed HTTPS URL: `https://rjmjr69.github.io/Nous/manifest.json`.
- Final manifest URL must remain on `rjmjr69.github.io` and the exact `/Nous/manifest.json` path.
- Response body capped at 64 KiB; connection and read timeouts are 8 seconds.
- Manifest identity must be exactly `NOUS Penpot Read-Only Bridge`.
- Workspace scope and manifest version 2 required.
- Permission set must exactly equal `user:read`, `content:read`, and `library:read`; extra write/global/manage permissions are rejected.
- Asset paths must be the two approved relative names `plugin.js` and `icon.svg`.
- Both assets are checked with HTTP HEAD and must resolve on the same pinned GitHub Pages host.
- Redirects to any other host are rejected.
- The check is owner-invoked, runs on Dispatchers.IO, and uses no Penpot OAuth token, MCP key, or authorization header.

## User-facing outcomes

- `AVAILABLE`: manifest and both assets are published and the permission set is exact. This does not connect a Penpot tab.
- `NOT_PUBLISHED`: Pages returns 404/403; enable repository Pages with Settings → Pages → Source: GitHub Actions and rerun the bridge workflow.
- `ASSET_MISSING`: manifest exists but plugin.js or icon.svg is missing/redirected; rerun the bridge publishing workflow.
- `INVALID_MANIFEST`: identity, scope, permissions or asset paths do not match the pinned read-only policy.
- `NETWORK_ERROR`: public endpoint could not be reached or returned an unexpected status.

## Security and privacy

The checker accepts no model-provided URL, does not load credentials, never calls Penpot's MCP endpoint, does not select a session, and does not read design data. It validates only a fixed public static site. The user must separately install the plugin, paste their own key into the plugin's password field, connect the intended Penpot tab, and explicitly verify/select that session.

## CI

Build267's patcher and custom validator passed in workflow #1003; CodeQL initialization and Gradle setup succeeded, and the Android APK/test phase is in progress. Do not claim final build/test/APK success until the workflow completes.

## Next

1. Complete Build266 Android build/test verification.
2. Complete Build267 Android build/test verification.
3. Owner enables GitHub Pages; rerun plugin workflow and use the app's readiness check.
4. Perform live Penpot acceptance: plugin initialization, session verification, overview/layers/tokens/library reads, owner lock cleanup.


## Owner setup: GitHub Pages

GitHub's official instructions require a repository admin/maintainer to open **Settings → Pages → Build and deployment → Source**, select **GitHub Actions**, and save. GitHub does not automatically enable Pages merely because a workflow uses the Pages actions. See https://docs.github.com/en/pages/getting-started-with-github-pages/configuring-a-publishing-source-for-your-github-pages-site.

On a phone, open the repository in a browser, use the browser menu's **Desktop site** option if the Settings/Pages controls are hidden, then select **GitHub Actions** as the source. The bridge site is public; the published bundle contains only the static plugin, manifest and icon. Never put a Penpot key, OAuth token, design file, or private project data in the Pages bundle.


### Why the workflow cannot self-enable Pages safely

The official `actions/configure-pages@v5` action has an `enablement: true` option, but its own action metadata says this requires a token other than `GITHUB_TOKEN`: a PAT with `repo`/Pages write access or a GitHub App with `administration:write` and `pages:write`. The workflow's existing `pages: write` and `id-token: write` permissions are sufficient for deployment after Pages exists, but they do not grant permission to create the Pages site itself. We will not ask the owner to create or store a broad PAT just to toggle this one repository setting. Use the one-time Settings → Pages UI instead.


## Upstream compatibility check — December 5, 2026

The standalone bridge is pinned to Penpot commit `c69e584129e46293f79561cc5190d004e8cfdd36`. GitHub confirms this was also the `develop` branch HEAD on December 5, 2026 at 15:38 UTC, so the local bridge source is not stale relative to Penpot's current development branch. Its plugin package declares `@penpot/plugin-types` 1.7.0. This does **not** prove the hosted `design.penpot.app` deployment is running that same commit; frontend/backend deployment skew remains possible. Penpot issue #13458 was closed on December 3, but its reported symptoms and discussion did not identify one definitive production root cause. This further supports the decision to expose build identity and actual handshake/close diagnostics instead of repeatedly rotating keys.
