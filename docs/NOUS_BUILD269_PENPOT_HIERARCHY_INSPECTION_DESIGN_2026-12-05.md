# NOUS Build269 — bounded hierarchical Penpot layer inspection

**Date:** December 5, 2026  
**Branch:** `feature/build269-penpot-hierarchy-inspection`  
**Base:** Build268 source head `3672db157ffb6bc72be6c9a809e3397e53de708d`  
**Target:** 1.10.223 / versionCode 269  
**Status:** Implemented on this isolated branch; workflow #1034 completed successfully (Build269 Full/Lite build, unit tests, CodeQL and artifact packaging passed). Live Penpot acceptance remains owner-gated.

## Objective

Add a typed, read-only operation that returns a useful hierarchy of the active Penpot page: boards, groups, nested shapes, and bounded layout/component metadata. Keep the existing flat layer inventory stable for compatibility. The new operation must be useful to later GUI/design analysis without exposing text contents, image payloads, plugin code execution, or write operations.

## Primary-source findings

- Penpot's current helper source documents `penpotUtils.shapeStructure(shape, maxDepth?)`. It returns each shape's id, name and type, optional flex/grid layout metadata, optional component-instance metadata, and recursively mapped children. The helper's depth argument limits recursion depth, but its implementation maps every child at each included level; it does **not** enforce a global node count or serialized-byte limit.
- Penpot also documents `penpotUtils.findShapes(predicate, root?)`, but it returns all matching descendants. It likewise has no built-in result-count bound.
- The Plugin API exposes hierarchical shape trees through each page root. NOUS must remain scoped to the already-active page; do not switch pages as a read side effect.
- The remote MCP tool surface includes `execute_code`; it is powerful enough to mutate designs. Therefore NOUS must continue to hide raw `execute_code` from the model and invoke only fixed, app-authored scripts through typed operations.

Sources:
- https://github.com/penpot/penpot/blob/develop/mcp/packages/plugin/src/PenpotUtils.ts
- https://doc.plugins.penpot.app/modules
- https://help.penpot.dev/mcp/
- https://github.com/penpot/penpot-ai-kit/blob/main/shared/penpot-mcp-tool-reference.md

## Safe traversal design

Do not call `shapeStructure(page.root, depth)` and assume the depth cap is sufficient. Its breadth is unbounded. Instead:

1. Traverse `page.root.children` with a fixed app-authored iterative/recursive walker.
2. Enforce a global node budget (initial target: 60 nodes) and maximum depth (initial target: 4) before visiting each child.
3. For each visited shape, call the documented `penpotUtils.shapeStructure(shape, 0)` to obtain the documented metadata without recursively materializing descendants.
4. Copy only an explicit allowlist: bounded id/name/type; layout type/direction and finite bounded gaps; component-instance ID/name only if present and bounded. Do not copy arbitrary properties.
5. Build the children array in NOUS's own bounded walker. Stop immediately at the global node cap and set `truncated=true` when nodes/depth are omitted.
6. Bound final serialized output to 48 KiB (or less); if the final JSON would exceed the cap, remove trailing subtrees deterministically and mark truncation. Parser independently enforces the same node/depth/string/byte limits.
7. Do not read text shape content, image bytes/URLs, comments, plugin data, user data, or token resolved values.

The operation should return the active page identity, a bounded root/tree, visited-node count, and truncation state. It must never switch pages or mutate the canvas.

## Required implementation and tests

- Add a closed enum operation and a stable NOUS tool name; no free-form code or dynamic JavaScript inputs.
- Add a bounded JavaScript tree producer and strict Kotlin parser with exact allowed fields at every level.
- Align producer/parser constants for maximum depth, node count, string lengths and response bytes.
- Reject unknown fields, duplicate IDs, malformed child arrays, excessive depth, more than the node cap, invalid numeric layout values, and overlong strings.
- Regression tests: empty page, simple nesting, deeply nested input, excessive breadth, duplicate IDs, unknown fields, malformed layout/component metadata, producer truncation, oversized payload, and proof that the fixed script has no page-switch/write/text-content operations.
- Extend the patcher, static validator, CI branch trigger, and Full/Lite unit-test pipeline.
- Keep the existing flat layer inventory unchanged until the new operation is proven against a live Penpot tab.

## Security and acceptance gates

- Owner mode and exact owner-selected, verified Penpot tab session remain mandatory.
- No auto-selection, cross-tab fallback, page switching, model-supplied JavaScript, write operations, or model-visible raw `execute_code`.
- Do not add credentials, MCP keys, raw session IDs, or design contents to diagnostics.
- CI must pass patcher, validator, Full/Lite compilation and tests, CodeQL, lint and artifact uploads before calling Build269 complete.
- Live acceptance remains an owner action: install the matching debug APK, verify the selected tab, and inspect a small disposable design with known nesting. Do not use a production design for first acceptance.

## Current dependency

Build268 workflow #1017 (commit `3672db157ffb6bc72be6c9a809e3397e53de708d`) is still running at the time this design was recorded. Build269 is on a separate branch and does not modify Build268. Do not treat Build268 as verified until its full CI and artifacts complete.


## Verified Build269 implementation and CI result (December 6, 2026)

- Branch head: `f97312349e4ef051413aad9ba58fb35f35994be7`.
- Workflow #1034 / run ID `47581642743`: completed successfully.
- Bounded hierarchy parser validation and typed integration/owner-gate validation passed.
- Full/Lite Android build and unit tests passed; CodeQL analysis completed; Android Lint advisory step completed.
- Artifacts: APK bundle `15958329722`, source `15959141011`, diagnostics `15959610010`; all expire January 4, 2027.
- The Dropbox archive step did not upload files. Its `continue-on-error` setting masked an HTTP 400 failure. See `docs/NOUS_DROPBOX_BUILD_ARCHIVE_STATUS_2026-12-06.md`.
- Live Penpot tab acceptance and device installation remain outstanding and require owner participation.
