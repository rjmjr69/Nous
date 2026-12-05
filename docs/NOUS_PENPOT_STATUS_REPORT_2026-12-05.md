# NOUS / Penpot Status Report — December 6, 2026

## Current verified executive status
Build269 is complete and CI-verified on isolated branch `feature/build269-penpot-hierarchy-inspection` (workflow #1034, run ID `47581642743`, version 1.10.223 / code269). The bounded hierarchy parser and typed operation integration validators passed; Full/Lite APK build and unit tests, CodeQL, Lint advisory step and artifact packaging completed.

The Penpot work is still source-level / owner-gated for live acceptance. The hierarchy inspection operation is bounded and read-only; it does not expose arbitrary model code, switch pages or write to a Penpot canvas.

**Dropbox caveat:** The Build269 workflow's archive step returned HTTP 400, masked by `continue-on-error`. Fresh folder listings show no Build269 files. See `docs/NOUS_DROPBOX_BUILD_ARCHIVE_STATUS_2026-12-06.md`. A safe diagnostic fix is in progress on `fix/dropbox-oauth-diagnostics`.

## Workstream D — Build269 bounded hierarchy inspection
- Branch: `feature/build269-penpot-hierarchy-inspection`
- Commit: `f97312349e4ef051413aad9ba58fb35f35994be7`
- Version: 1.10.223 / code269
- Workflow: [#1034](https://github.com/rjmjr69/Nous/actions/runs/47581642743) — success
- Validated: bounded hierarchy parser, typed operation integration, owner gates; Full/Lite compilation and unit tests; CodeQL; Lint advisory step; source, diagnostics and APK artifact packaging.
- Artifacts expire January 4, 2027: APK `15958329722`; source `15959141011`; diagnostics `15959610010`.
- Live Penpot tab acceptance and device install remain owner-gated.

## Next actions
1. Inspect Build269 output in a disposable Penpot design when owner-authorized access is available.
2. Keep hierarchy output bounded and metadata-only; do not expose arbitrary `execute_code`, page switching or write operations.
3. Continue the Dropbox repair branch; do not report backups as current until files are listed in all three Dropbox destinations.
4. Keep GUI redesign work in pre-design mode until the owner reviews the three concept directions.

---

# NOUS / Penpot Status Report — Dehember 5, 2026

## Exehutive status

The Penpot integration is no longer blocked on GitHub Pages. The standalone bridge can be installed from a commit-pinned public raw-GitHub manifest. Build266 is fully CI-verified and its Full/Lite debug APKs are available. Build267 adds an in-app install-readiness check and completed Full/Lite compilation, unit tests, CodeQL, Android Lint and artifact uploads in workflow #1012. Artifacts are available through January 4, 2027.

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

**Latest CI:** Build267 workflow #1012 completed successfully, including patcher/validator, Full/Lite compilation and unit tests, CodeQL, Android Lint and artifact uploads. APK bundle artifact `15956246487`; source `15956246477`; diagnostics `15956196787`; source archive `15955951536`. All expire January 4, 2027. These are debug artifacts, not a signed production release.

## Workstream D — Build268 read-only API compatibility hardening

**Branch:** `feature/build268-penpot-readonly-inspection`  
**Target:** 1.10.222 / versionCode 268  
**Status:** Source patch, tests, validator and CI wiring committed; CI result pending.

Build268 corrects the existing typed inspection path against current official Penpot MCP documentation:
- Uses `penpotUtils.findShapes(predicate, root)` rather than undocumented `page.findShapes()`.
- Aligns the layer result producer with the parser's 40-shape cap (previously the producer emitted up to 50).
- Uses documented `penpotUtils.tokenOverview()` instead of assuming `library.tokens`; token results contain names/types/sets only, not fabricated IDs or unverified resolved values.
- Adds regression coverage for helper selection, shape limits, token parsing and the absence of page switching.
- Preserves owner gate, explicit selected tab, fixed app-authored code templates, late-result discard and model-level block on raw `execute_code`.

Penpot issue #10198 documents that non-active page shape trees can appear empty. Build268 intentionally avoids changing the active page as a side effect; layer inspection is current-page only.

Research report: `docs/NOUS_BUILD268_PENPOT_READONLY_API_HARDENING_2026-12-05.md`.

**CI is pending.** No Build268 APK or test result is claimed until the workflow completes.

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


## Workstream E — Build269 bounded hierarchical inspection design

**Branch:** `feature/build269-penpot-hierarchy-inspection`  
**Base source:** Build268 commit `3672db157ffb6bc72be6c9a809e3397e53de708d`  
**Target:** 1.10.223 / versionCode 269  
**Status:** Branch and research/design documentation created; implementation and CI not yet claimed.

Build269 will add a new typed operation for a bounded hierarchy of the active page while preserving the existing flat layer inventory. Primary-source review found that Penpot's `shapeStructure(shape, maxDepth)` helper limits depth but maps all children at each included level; depth alone is not a node or payload limit. The design therefore requires a global node budget, app-authored traversal, metadata allowlists, exact parser schema and independent serialized-byte cap. No page switching, text/image content extraction, raw `execute_code`, or canvas mutation is permitted.

Design/test plan: `docs/NOUS_BUILD269_PENPOT_HIERARCHY_INSPECTION_DESIGN_2026-12-05.md`.

## Build268 latest observed CI state

Workflow #1017 / run ID `47578701382` was still in progress at the last check. Build268 patcher and validator, CodeQL initialization, Java/Gradle setup and compatibility preparation had passed. The Full/Lite APK build and unit tests were running; CodeQL analysis, lint and artifact uploads had not yet completed. Source archive artifact `15956719349` was uploaded, but no APK or completed Build268 test result is claimed. See https://github.com/rjmjr69/Nous/actions/runs/47578701382.


## Build269 implementation foundation — December 5, 2026

Branch `feature/build269-penpot-hierarchy-inspection` now contains:
- `PenpotHierarchyTreePolicy.kt`: strict bounded hierarchy parser (48 KiB, 60 nodes, depth 4, duplicate-ID and unknown-field rejection, bounded layout metadata).
- `PenpotHierarchyTreePolicyTest.kt`: JVM tests for nested structures, duplicate IDs, unknown fields, depth/breadth limits, malformed layout numbers and oversized payloads.
- Independent Build269 patcher and static validator under `ci/`.
- GitHub Actions branch trigger and sequential patcher/validator steps after Build268.

**Important:** This is parser foundation only. The fixed JavaScript tree producer, new operation enum, typed MCP dispatch, slash command and built-in connector are not yet integrated. Build269 CI has not yet been run/verified. Handoff: `docs/NOUS_HANDOFF_NEXT_CHAT_2026-12-05.md`.

Build268 workflow #1017 latest observed state: Android compilation/unit tests completed; CodeQL had progressed; Android Lint was running; APK metadata and artifact uploads were still pending. Recheck the workflow for final conclusion before claiming Build268 completion.


## Build268 CI final result

Build268 workflow #1017 / run ID `47578701382` completed successfully. Full/Lite Android build and unit tests, CodeQL, Android Lint, metadata and artifacts all completed. Artifacts: Full/Lite debug APK bundle `15957513986`; diagnostics `15957409261`; source `15956849988`; source archive `15956719349`. Expiration: January 4, 2027. These are debug builds, not production-signed release APKs.

Build269 parser foundation CI is running/pending on its latest commit; see `docs/NOUS_HANDOFF_NEXT_CHAT_2026-12-05.md` for exact branch head and run.
