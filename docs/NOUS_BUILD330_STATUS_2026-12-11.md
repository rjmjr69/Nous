# NOUS Build330 status — December 11, 2026

## Candidate

- Branch: `feature/build330-penpot-pin-consistency`
- PR: pending creation after source review.
- Base: main at `3a0ebf814a9b633072a39132e47e5adbdfaa4eda` (Build305).
- Version: 1.10.317 / versionCode 330.
- Code correction: app copy-link constant now references `PenpotBridgeManifestChecker.MANIFEST_URL`.
- Added test: `PenpotBridgeManifestCheckerTest.appCopyUrlMatchesTheReadinessCheckerBundlePin`.

## Finding

The native NOUS UI previously copied a standalone plugin manifest URL pinned to commit `b743058ca4bb4d470ac3265687bac614a3337c37`, while the readiness checker and plugin README pinned commit `743f56289283a3e0dadabc788e14465c44936512`.

The manifest JSON and three read-only permissions were identical, but the compiled plugin.js blobs differed. The older copied bundle contained four SHA-256 allowlisted templates; the checker-pinned current bundle contained five. The app exposes five built-in inspection operations (file overview, layer inventory, token inventory, library inventory and hierarchy tree). The old copy URL could therefore deliver a bundle that is not aligned with the current five-operation app policy.

## Implemented

- `PenpotOAuthClientMetadata.PLUGIN_MANIFEST_URL` now aliases `PenpotBridgeManifestChecker.MANIFEST_URL`, eliminating a second independently maintained URL.
- Added a regression test asserting exact URL equality and that the copied URL passes the readiness checker's strict pinned raw-GitHub allowlist.
- Updated the app UI's standalone-plugin guidance: raw-GitHub install is the current route; GitHub Pages is not required when readiness reports AVAILABLE; CORS_BLOCKED requires a reviewed static-host/pin update.
- Updated the Penpot setup guide to distinguish native NOUS OAuth from the optional standalone manual-key plugin.

## Research and safety

Official Penpot remote MCP supports an OAuth sign-in flow: the client opens Penpot, the user reviews and allows access, and Penpot returns the MCP credential to the client without requiring the user to copy the key. A design tab still requires a separate MCP → Connect action. The optional standalone NOUS plugin is a different path: it uses a manually supplied key and requests only `user:read`, `content:read`, and `library:read`.

The current checker accepts only the pinned raw.githubusercontent.com manifest/assets and verifies CORS. It does not accept GitHub Pages, Cloudflare Pages or Netlify URLs. If the raw host fails CORS, the checker and URL allowlist must be changed in a reviewed build; enabling Pages alone does not change the app's accepted host.

## Validation

- Build330 Full/Lite unit tests, Android Lint and Full/Lite debug APK assembly are pending exact-head CI.
- No Build330 green CI or APK is claimed.
- Owner-device OAuth callback, browser return, tab session verification and read-only plugin acceptance remain device gates.
- Draft-only; no merge, release signing or distribution authorization.
