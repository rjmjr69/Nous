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
