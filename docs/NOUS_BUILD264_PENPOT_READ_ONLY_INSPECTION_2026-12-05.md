## Penpot plugin hosting prerequisite — December 5, 2026

- The standalone plugin now uses the official Penpot `workspace` scope, not `file`, and only `user:read`, `content:read`, and `library:read`.
- Its production bundle is committed on `feature/penpot-readonly-plugin` at `d9a4a14240d04978999e14e9dc76f4ead6410f46`; 65 upstream tests and bundle validation passed.
- The first-party install URL is `https://rjmjr69.github.io/Nous/manifest.json`, but the GitHub Pages deployment is currently skipped because Pages is not enabled for the repository.
- **Owner action required:** open the repository Settings → Pages → Build and deployment → Source, select **GitHub Actions**, and save. Then the next build can publish the plugin assets. Do not use the old raw GitHub or jsDelivr URLs for token entry.
- No live Penpot authorization or connection has been performed.

---

## Penpot least-privilege bridge progress — December 5, 2026

A separate branch, `feature/penpot-readonly-plugin`, has produced a standalone Penpot MCP plugin built from pinned upstream Penpot source. Workflow #9 passed: 65 upstream tests, TypeScript/Vite production build, and bundle validation. The manifest is workspace-scoped and grants only `user:read`, `content:read`, and `library:read`; no write, global, project/team management, comment or local-storage permissions.

Pinned manifest URL:
`https://rjmjr69.github.io/Nous/manifest.json`

The bridge requires a user-supplied MCP key in a password field, holds it in memory only, and enforces SHA-256 hashes for the four fixed Build264 read templates. It uses the hosted Penpot WebSocket path. **Live Penpot installation, WebSocket connection, permission enforcement, and NOUS read acceptance are still untested** and require owner action. Keep this branch isolated; do not merge or authorize the official integrated global plugin by default.

---

## Build264 verified — December 5, 2026

**Build264 CI success** [Workflow #985](https://github.com/rjmjr69/Nous/actions/runs/47543479196) completed successfully on `feature/build264-penpot-readonly-inspection`.

- Version: **1.10.218**, versionCode **264**.
- Unit tests: **444 Full + 444 Lite**, zero failures, zero errors, zero skipped.
- CodeQL analysis: completed successfully. This is not a claim of zero alerts; review code-scanning findings separately.
- Android Lint: completed successfully; findings remain advisory pending baseline review.
- Full debug APK: **48,856,233 bytes**; SHA-256 `27dffc26bb91c0d1400beb6a951bcef46e2e74ea2408f5c149ce79d2f6eb4787`.
- Lite debug APK: **26,042,351 bytes**; SHA-256 `bc95e2d61574f0d418f4e8b6e5bc7b423bb01dbecd7b1ae63ec6b5c180062f0f`.
- Lite is **22,813,882 bytes smaller** than Full.
- Build263 and Build264 Full/Lite APKs have the same verified development signing certificate SHA-256: `2583b6c750f65d4ff7eedea07c0393cdb7864ebf17623c26dde8424e9c113a33`. Signature continuity is verified for debug updates; these are not release-signed.
- Artifacts: source `15943096699`, diagnostics `15942916903`, APK bundle `15942857079`. GitHub Actions artifacts expire **January 4, 2027**.

**Build264 feature set:** fixed typed Penpot file/page, layer, token and library reads; bounded 64 KiB parsing; explicit owner-selected session; owner-lock and selection rechecks; no raw model-authored `execute_code`; four slash commands (`/penpot-overview`, `/penpot-layers`, `/penpot-tokens`, `/penpot-library`); built-in pinned read-only connectors.

**Still not device-accepted:** no live Penpot tab or phone test has been performed. The official integrated Penpot plugin has broad write/global permissions; the separate least-privilege standalone plugin branch is still being built and tested. Do not authorize the official global plugin as read-only.

---

## Build264 CI progress — December 5, 2026

- Current Android workflow #985: https://github.com/rjmjr69/Nous/actions/runs/47543479196
- Build264 patchers and validators passed, including the four slash-command routes and pinned read-only connector definitions.
- Full/Lite Android APK build and unit-test step passed.
- CodeQL analysis completed successfully.
- Android Lint is still running; APK metadata, source archive, diagnostics and APK artifact uploads are pending.
- Do not call Build264 complete or claim downloadable APKs until the workflow reaches success and artifacts are verified.

---

# NOUS Build264 — Typed read-only Penpot design inspection

**Date:** December 5, 2026  
**Branch:** `feature/build264-penpot-readonly-inspection`  
**Base:** Build263 session-selection commit `7a0a25baecf048c9c4ffcaa9e3686c438b13098a`  
**Target:** NOUS 1.10.218 / versionCode 264 (confirm against the Build263 artifact before patching)

## Objective

Move Penpot from workspace-presence verification to useful, typed, bounded design inspection. Every read must use the owner-selected, verified Penpot tab. The model chooses among app-authored read operations; it never supplies JavaScript or raw MCP arguments.

## Research basis

Official Penpot plugin API documentation:
- File: https://doc.plugins.penpot.app/interfaces/File
- Page: https://doc.plugins.penpot.app/interfaces/Page
- ShapeBase: https://doc.plugins.penpot.app/interfaces/ShapeBase
- Shape union: https://doc.plugins.penpot.app/types/Shape
- Context: https://doc.plugins.penpot.app/interfaces/Context
- Library context: https://doc.plugins.penpot.app/types/LibraryContext
- Library: https://doc.plugins.penpot.app/interfaces/Library
- Token catalog/set/theme/base: https://doc.plugins.penpot.app/interfaces/TokenCatalog ; https://doc.plugins.penpot.app/interfaces/TokenSet ; https://doc.plugins.penpot.app/interfaces/TokenTheme ; https://doc.plugins.penpot.app/interfaces/TokenBase
- Library colors/typography/components: https://doc.plugins.penpot.app/interfaces/LibraryColor ; https://doc.plugins.penpot.app/interfaces/LibraryTypography ; https://doc.plugins.penpot.app/interfaces/LibraryComponent

MCP transport/tool reference: https://github.com/penpot/penpot-ai-kit/blob/main/shared/penpot-mcp-tool-reference.md  
Hosted MCP endpoint and session lifecycle: https://help.penpot.app/mcp/

## Proposed typed operations

1. **File and page overview** — nullable current file/page, file identity/name, bounded page list.
2. **Page layer inventory** — flat shape records from `Page.findShapes()`; omit the page root; return shape ID, parent ID, parent index, name, type, x/y/width/height, rotation, visibility and opacity. No text content or plugin data in this first pass.
3. **Design token inventory** — source library and local active themes/sets; bounded token ID/name/type/description/resolved value. Keep local and external source identity distinct; never assign/change token source.
4. **Library inventory** — colors (name/path/color/opacity only), typography (family/size/weight/style/line-height/letter-spacing/text transform), and components (name/path/annotation). Omit gradients, images and binary content initially.
5. **Shape export** — use documented `export_shape` MCP tool with explicit shape ID, supported format/mode, and the exact selected session ID. No remote filesystem paths and no import.

## Security and data limits

- Require owner-unlocked mode and an already owner-selected session that is still verified and ready.
- Before each network operation, recheck owner access and selected-session identity. If lock/guest mode activates, cancel pending work where possible, clear the in-memory session registry/UI, and discard results received afterward.
- Never expose raw `execute_code` to the model. Internal dispatch may use it only with fixed, reviewed, app-authored templates selected by a closed operation enum.
- Encode dynamic identifiers as JSON data; validate every value against a strict schema. Never concatenate user/model text into executable source.
- Use flat serialization and explicit field allowlists; never serialize Penpot runtime objects directly.
- Initial caps: 100 pages/file, 200 shapes/page, 500 tokens/catalog, 200 assets/category; labels/descriptions <=256 chars, token values <=512 chars, total response <=64 KiB. Return explicit `truncated` metadata.
- Exclude comments, text characters, plugin data, image/binary payloads and hidden internal objects from the first release unless separately reviewed.
- No writes, page switching, selection/viewport changes, token-source changes, component edits, or file mutations.
- Missing session, stale session, missing scope, unexpected result schema, owner lock, oversized output or uncertain execution must fail closed. Never silently switch tabs or retry against another session.

## Implementation plan

A. Inspect the completed Build263 source artifact and actual Kotlin/MCP SDK signatures before writing Kotlin. The current CI workflow applies Python source overlays to a project ZIP; Build264 must be another idempotent overlay and validator, not a speculative source rewrite.  
B. Add typed operation models, closed dispatch enum, bounded JSON result parsers and app-authored read templates.  
C. Add tests for each schema, cap, malformed response, missing permission/session, guest/locked mode, cross-session rejection, truncation, and no-write/no-raw-code policy.  
D. Add CI patch/validator steps after Build263; run Full/Lite assembly and unit tests, CodeQL, Android Lint, APK metadata and artifact uploads.  
E. Keep live Penpot OAuth/tab connection and physical-device acceptance as a separate owner-assisted gate.

## Implementation committed — December 5, 2026

- Added `PenpotReadOnlyInspectionPolicy` as a closed enum of four NOUS operations: file overview, layer inventory, token inventory and library inventory. The model cannot pass arbitrary code or raw Penpot arguments.
- Added fixed JavaScript templates using documented `penpot.currentFile`, `penpot.currentPage.findShapes()`, `penpot.library.local/connected`, token catalog `sets/themes`, and library colors/typographies/components.
- Added a strict response parser for the MCP `result` envelope, operation kind, string lengths, finite geometry, array sizes and response size.
- Added owner-gate and selected-session checks before and after `execute_code`; if access closes or the selection changes while the call runs, the result is discarded.
- Added five JVM tests covering fixed-operation allowlisting, file/page parsing, layer parsing, malformed/oversized output, invalid geometry and oversized token values.
- Added idempotent patcher and source validator, plus Build264 steps in Android CI. The workflow also includes the new isolated branch in its push trigger.
- **Mobile-oriented caps:** 64 KiB response; 100 pages; 50 shapes; 50 tokens; 50 colors, 50 typography entries and 50 components across up to 8 libraries; 8 applied-token names per shape. Long names, descriptions and values are truncated in the fixed templates and validated again on-device.
- **Latest CI:** workflow #974, commit `50295618cb82cc02d31af43261e1e1903acd2199`, is in progress. Build264 patcher/validator passed in the initial run #971 before later payload-cap refinements; #971 was superseded/cancelled before Gradle build. Wait for #974 to verify the final source. No Build264 APK is claimed yet.

## Explicitly deferred

- Any Penpot design write or batch mutation.
- Arbitrary model-authored JavaScript or raw `execute_code` tool exposure.
- Automatic session discovery/selection or cross-tab fallback.
- Local-file import, remote filesystem access, or image/binary extraction.
- Persisting Penpot session IDs or raw tokens in diagnostics.

## Acceptance criteria

- All typed reads route only through the selected verified session ID.
- Every result is bounded, typed, schema-validated and marked when truncated.
- Owner lock/guest mode blocks reads and prevents late results from being surfaced.
- Unit tests cover all operation types and failure boundaries.
- Full and Lite builds/tests pass; CodeQL and Lint results are recorded separately.
- No claim of live Penpot connectivity until the owner completes browser consent, tab connection and device test.

## API verification update — December 5, 2026

The live official documentation was checked again before implementation:
- `File.pages`, `File.id/name/revn`, `Page.id/name/root/findShapes`, and `ShapeBase` fields are documented. ShapeBase explicitly documents `visible`, `opacity`, `rotation`, `parent`, `parentIndex`, and a read-only `tokens` name map. The first layer inventory can therefore stay flat and avoid recursive traversal.
- The current documented library shape is `penpot.library.local` plus `penpot.library.connected`; each Library exposes `colors`, `typographies`, `components`, and `tokens`. Do not assume an undocumented `tokensSource` property.
- Token catalogs expose `themes` and `sets`; sets expose `tokens` and `active`; themes expose `activeSets`; token base exposes `id`, `name`, `description`, and `resolvedValueString`. Use these documented read-only fields only.
- Library colors may include gradients and image data; Build264 must explicitly omit those properties and serialize only solid color/opacity/name/path.
- Library typography includes font family, size, weight, style, line height, letter spacing and text transform. Library components expose identity/name/path; do not call `instance()`, `mainInstance()`, or any mutation methods.
- MCP Kotlin SDK 0.16.0 documents Streamable HTTP and typed `callTool`; its `close()` tears down transport and cancels in-flight requests. Build264 will use the existing client lifecycle and no new transport dependency.
- The MCP tool reference says `execute_code` is the only way to read deep design structure and accepts optional `sessionId`; `high_level_overview` must be called first. Keep execute_code internal, fixed-template only, and model-inaccessible.

Important permission boundary: OAuth currently requests the Penpot MCP `mcp` scope. Plugin API documentation separately describes `content:read` and `library:read` permissions. Do not assume that the OAuth scope guarantees every library/content read; server errors or permission failures must be surfaced as bounded fail-closed results. The live owner-authorized tab test remains required.

Verified references:
- https://doc.plugins.penpot.app/interfaces/File
- https://doc.plugins.penpot.app/interfaces/Page
- https://doc.plugins.penpot.app/interfaces/ShapeBase
- https://doc.plugins.penpot.app/interfaces/Library
- https://doc.plugins.penpot.app/types/LibraryContext
- https://doc.plugins.penpot.app/interfaces/TokenCatalog
- https://doc.plugins.penpot.app/interfaces/TokenSet
- https://doc.plugins.penpot.app/interfaces/TokenTheme
- https://doc.plugins.penpot.app/interfaces/TokenBase
- https://doc.plugins.penpot.app/interfaces/LibraryColor
- https://doc.plugins.penpot.app/interfaces/LibraryTypography
- https://doc.plugins.penpot.app/interfaces/LibraryComponent
- https://github.com/penpot/penpot-ai-kit/blob/main/shared/penpot-mcp-tool-reference.md
- https://kotlin.sdk.modelcontextprotocol.io/kotlin-sdk-client/index.html


### Owner-invoked commands

Build264 also registers four built-in skill-pack commands and pinned read-only connectors:
- `/penpot-overview`
- `/penpot-layers`
- `/penpot-tokens`
- `/penpot-library`

The built-in connectors use the fixed official Penpot MCP endpoint. Their endpoint cannot be changed by persisted connector overrides; the owner may enable/disable them. Slash-command invocation is explicit, and actual access still requires owner mode, stored OAuth authorization, a verified Penpot tab and explicit tab selection. This avoids requiring the owner to manually create four custom connectors.

**Latest CI:** workflow #985, commit `2db32f990b08234184fad5345279139440fe1ec0`, is the current end-to-end verification run: https://github.com/rjmjr69/Nous/actions/runs/47543479196 . The new slash-command patcher, source tests and validator are included. Compilation, unit tests, CodeQL, Lint and APK packaging are not yet confirmed.


## Additional security finding — official Penpot plugin permissions

**Do not describe the hosted Penpot MCP authorization as least-privilege/read-only.** The official Penpot MCP plugin manifest currently declares global scope and requests:
- `content:read` and `content:write`
- `library:read` and `library:write`
- `comment:read` and `comment:write`
- `user:read` and `allow:localstorage`

Source: https://github.com/penpot/penpot/blob/develop/mcp/packages/plugin/public/manifest.json

NOUS restricts its own model-facing connector surface to four fixed read templates, blocks direct `execute_code`, and never exposes write tools. That is an application-level boundary, not a restriction on the Penpot grant itself or on what the hosted plugin could do if compromised or accessed outside NOUS.

Before owner OAuth approval/device acceptance:
1. Keep the permission warning visible in the app and explain the write permissions plainly.
2. Investigate whether a custom-hosted version of the official plugin can retain the integrated remote MCP handshake while declaring only `content:read` and `library:read`. This is not yet proven; the official plugin relies on Penpot's injected `mcp` object for hosted integration.
3. If custom read-only hosting cannot be proven, require informed owner approval for the broader official Penpot permission grant and continue to enforce NOUS's internal write-deny policy.
4. Do not enable write operations in NOUS, regardless of the broader external grant.


### Confirmed Penpot integrated permission set and safer path

The frontend source confirms the integrated plugin manifest is constructed internally, not loaded from a user-controlled manifest. `frontend/src/app/main/data/workspace/mcp.cljs` uses the built-in `default-manifest` with `scope: global` and `preg/mcp-permissions`. In `frontend/src/app/plugins/register.cljs`, that permission set currently includes:
- `user:read`, `content:read`, `library:read`, `comment:read`
- **`content:write`, `library:write`, `comment:write`**
- **`allow:global`, `manage:projects`, `manage:teams`, `manage:delete`**
- `allow:localstorage`

This is a critical distinction: the broad permission set is assigned by Penpot's own frontend code, not merely declared by a hosted manifest that NOUS can replace. Official sources:
- https://github.com/penpot/penpot/blob/develop/frontend/src/app/main/data/workspace/mcp.cljs
- https://github.com/penpot/penpot/blob/develop/frontend/src/app/plugins/register.cljs

A viable alternative is now under investigation: build a **standalone custom Penpot plugin** from the official MCP plugin source, with a manifest limited to `user:read`, `content:read`, and `library:read` (no global scope, no write permissions, no project/team management). The official frontend config defines the WebSocket URL as the public URI joined with `mcp/ws`; the MCP plugin connects with `?userToken=`, and the server's `PluginBridge` extracts that token and routes it to the matching user. This may allow the custom plugin to connect to the hosted MCP server without the privileged integrated plugin object. It is not yet proven and requires a browser-origin and live tab test.

- WebSocket URL pattern: `wss://design.penpot.app/mcp/ws` (derived from the official public-URI + `mcp/ws` config; verify against the live instance before use).
- The custom plugin would collect the user's MCP key in a password field, keep it in memory only, and connect directly to the official WebSocket endpoint.
- The custom plugin's read-only Penpot permissions would constrain the plugin API even if the MCP server sent a mutating script. NOUS would still independently block raw code and expose only fixed read operations.
- No OAuth approval should be requested until this least-privilege route is built and tested. If it fails, report the exact failure and require informed approval for the official broad grant.

