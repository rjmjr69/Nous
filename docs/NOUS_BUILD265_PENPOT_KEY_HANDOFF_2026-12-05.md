# NOUS Build265 — Penpot key handoff

**Date:** December 5, 2026  
**Branch:** `feature/build265-penpot-key-handoff`  
**Base:** verified Build264 `feature/build264-penpot-readonly-inspection`  
**Target:** 1.10.219 / versionCode 265

## Implementation

- Adds a **Copy MCP key for read-only plugin** action, visible only when owner access is open and a valid encrypted Penpot token is stored.
- Copy is behind an explicit confirmation dialog. The app never displays the token in the UI or writes it to logs/diagnostics.
- Uses the already encrypted bearer token from `PenpotOAuthEncryptedStore.loadToken()`; no second token store is introduced.
- Copies to Android clipboard with a unique label. On Android 13+, marks the clip sensitive to suppress preview. NOUS attempts to clear it after 60 seconds only if the clipboard still contains the exact same key.
- Owner lock/guest mode clears the labeled Penpot key clipboard item immediately.
- Adds a copy-manifest-URL button for the standalone NOUS Penpot Read-Only Bridge.
- Replaces the old “choose MCP → Connect” instructions with standalone plugin installation and key handoff instructions.
- Displays a warning not to use Penpot's official integrated MCP plugin because its global permission set includes write and project/team management/delete capabilities.
- Adds unit tests for exact-key clipboard cleanup and bounded clipboard lifetime.
- Does not change OAuth protocol, encrypted token storage, release signing, or design-write policy.

## Security details

- Clipboard label: `Penpot MCP key`.
- Timeout: 60 seconds.
- The delayed clear compares both label and exact clipboard text; if the user copies something else, it is not cleared.
- Owner-lock clearing only targets the unique Penpot key label.
- The clipboard helper stores no token in SharedPreferences or files and performs no logging.
- Android 13+ sensitive clip metadata is set when supported; older Android versions still receive the 60-second best-effort clear.
- The copied key is the same encrypted-stored bearer token NOUS uses for the Penpot MCP HTTP client, so it can also authenticate the standalone plugin's WSS connection.

## CI

**Verified success:** [Build265 workflow #989](https://github.com/rjmjr69/Nous/actions/runs/47545974702), commit `f1cd5f537a8f8579c701598f3e2bc07ef2709dbf`. Android Full/Lite APK assembly and unit tests, CodeQL, Android Lint and artifact uploads completed successfully. Full/Lite debug APK bundle artifact `15944180536`, source archive `15943642900`, diagnostics `15943618022`. Artifacts expire January 4, 2027. This verifies CI, not live Penpot connection or device acceptance.

## Owner-assisted acceptance still required

1. Install the standalone plugin from the pinned manifest URL shown in NOUS Settings.
2. Copy the key using the explicit confirmation dialog and paste it into the plugin password field.
3. Connect and copy the plugin's session ID.
4. Verify/add/select that exact session in NOUS.
5. Run a read-only overview, then layers/tokens/library. Confirm write actions remain unavailable and lock mode clears the clipboard key.

Do not use the official integrated global MCP plugin for this test. No live Penpot connection or device acceptance is claimed yet.

## First-party plugin hosting prerequisite

The manifest URL copied by Build265 is `https://rjmjr69.github.io/Nous/manifest.json`. The standalone plugin bundle is workspace-scoped and committed on `feature/penpot-readonly-plugin`. GitHub Pages enablement is not confirmed. The owner must open **Repository Settings → Pages → Build and deployment → Source: GitHub Actions** and save before the workflow can publish the bundle.

The app's key-copy action is ready, but do not attempt live plugin installation until the Pages deployment is successful and the manifest/asset URLs are verified.

