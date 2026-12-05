# NOUS / Penpot Status Report — December 5, 2026

## Executive status

The Penpot integration is no longer blocked on GitHub Pages. The standalone bridge can be installed from a commit-pinned public raw-GitHub manifest. Build266 is fully CI-verified and its Full/Lite debug APKs are available. Build267 adds an in-app install-readiness check and is through compilation, unit tests and CodeQL; Android Lint and artifact uploads are the remaining CI steps.

No branches have been merged into `main`. The workstreams remain isolated.

## Workstream A — Build266 connection health

**Branch:** `feature/build266-penpot-connection-health`  
**Workflow:** [#1002](https://github.com/rjmjr69/Nous/actions/runs/47573299904) — success  
**Version:** 1.10.220 / versionCode 266

- 455 Full tests + 455 Lite tests; zero failures and zero skipped.
- CodeQL completed successfully.
- Android Lint: 186 warnings, zero errors; unchanged from the previous baseline.
- Handles MCP `CallToolResult.isError` before parsing results in overview, typed inspection and explicit session verification.
- Classifies plugin protocol mismatch, editor API mismatch, missing/suspended tab, origin rejection, handshake timeout, session replacement and authentication failures into bounded, safe diagnostics.
- Marks only the affected session as reconnect-required/auth-required/degraded; no automatic session fallback.

**APK artifacts**

| Variant | Size | SHA-256 |
|---|---:|---|
| Full debug | 48,872,617 bytes | `322eff9accde9a75ed625102f1252f25661122983b4a56b3ac9892656bb23ae7` |
| Lite debug | 26,058,735 bytes | `74e131f9336c684fb7c6e722a2e59f2cedb0d9d18da45bfbb9fc04f1a863da98` |

Signing certificate SHA-256 fingerprint:
`25:83:B6:C7:50:F6:5D:4F:F7:EE:DE:A0:7C:03:93:CD:B7:86:4E:BF:17:62:3C:26:DD:E8:42:4E:9C:11:3A:33`

The fingerprint is identical across Build265 and Build266 Full/Lite debug APKs. The matching Build266 variant can update a Build265 debug installation without uninstalling. These are development/debug builds, not release-signed APKs.

Artifacts:
- APK bundle: `15954914465`
- Source: `15956100350`
- Diagnostics/test reports: `15955038899`
- Expiry: January 4, 2027

## Workstream B — standalone Penpot Read-Only Bridge

**Branch:** `feature/penpot-bridge-diagnostics`  
**Plugin workflow:** [#19](https://github.com/rjmjr69/Nous/actions/runs/47573237180) — success  
**Artifact:** `15955430541` (22,291 bytes)

- Built from pinned official Penpot source commit `c69e584129e46293f79561cc5190d004e8cfdd36`.
- That commit was also Penpot `develop` HEAD on December 5, 2026 at 15:38 UTC; the local bridge source is not stale relative to the current development branch.
- Plugin build ID is displayed.
- Safe diagnostics expose WebSocket state, completed plugin initialize handshake, session-presence boolean, close code/category, version mismatch and reconnect attempts.
- Diagnostics exclude the MCP key, raw close reason, actual session ID and design contents.
- The manifest requests exactly workspace-scoped `user:read`, `content:read`, and `library:read`; no write, global, project/team management, comment or local-storage permission.

The optional GitHub Pages deployment step was skipped because the Pages site is not configured. This is no longer a blocker.

## Workstream C — Build267 direct-host install readiness

**Branch:** `feature/build267-penpot-install-readiness`  
**Corrected workflow:** [#1012](https://github.com/rjmjr69/Nous/actions/runs/47574505552)  
**Target:** 1.10.221 / versionCode 267

The app copies this immutable manifest URL:

`https://raw.githubusercontent.com/rjmjr69/Nous/b743058ca4bb4d470ac3265687bac614a3337c37/penpot-readonly-plugin/dist/manifest.json`

The checker verifies:
- HTTPS and exact raw-GitHub host/path/commit.
- Exact NOUS bridge identity, manifest version 2 and workspace scope.
- Exact read-only permission set.
- Only relative `plugin.js` and `icon.svg` assets.
- Manifest size capped at 64 KiB and 8-second connect/read timeouts.
- Manifest and both assets return an allowed `Access-Control-Allow-Origin` header for Penpot.
- No OAuth token, MCP key, authorization header, MCP request or design data is used.

It distinguishes `AVAILABLE`, `NOT_PUBLISHED`, `ASSET_MISSING`, `CORS_BLOCKED`, `INVALID_MANIFEST`, and `NETWORK_ERROR`.

**Latest CI:** Build267 patcher/validator, Full/Lite compilation/unit tests and CodeQL passed in workflow #1012. Android Lint is running; APK/source/diagnostic artifact uploads are pending. Do not treat Build267 as downloadable until the workflow completes.

## Why raw GitHub works as the primary hosting route

Penpot's plugin runtime fetches the manifest and parses it as JSON, then fetches the plugin code as text. Version-2 relative asset paths resolve against the manifest URL. Raw GitHub serves immutable files by commit SHA and supports browser CORS for public files. Build267 also checks the live CORS response rather than assuming it.

If raw GitHub ever fails the CORS check, Build267 reports `CORS_BLOCKED`; the fallback is a static host with explicit `Access-Control-Allow-Origin: *` headers (such as Cloudflare Pages or Netlify). No Pages setup or personal access token is required for the current raw-GitHub route.

## Owner acceptance required after Build267 APK is ready

1. Install Build267 using the same variant (Full or Lite) currently installed.
2. Open a Penpot design file at `https://design.penpot.app`.
3. Open Plugin Manager → Load from URL and paste the manifest URL copied from NOUS.
4. Confirm the permission prompt is workspace-scoped and shows only `user:read`, `content:read`, and `library:read`. Cancel if any write/global/manage permission appears.
5. Open the bridge, enter the MCP key only in its password field, click Connect, and keep the Penpot tab/plugin window open.
6. Copy the displayed tab session ID and verify/select that exact session in NOUS. No automatic tab selection or cross-session fallback.

Never paste the MCP key into ChatGPT, GitHub issues, screenshots or diagnostic text.

## No merge / no release actions

- No branch merged into `main`.
- No release keystore, signing secrets or production signing configuration changed.
- No live Penpot tab connection, permission prompt, session verification or on-device Build266/267 acceptance has been claimed yet.
