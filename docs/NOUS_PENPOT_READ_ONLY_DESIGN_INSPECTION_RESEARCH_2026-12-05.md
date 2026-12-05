# NOUS Penpot read-only design inspection research

**Date:** December 5, 2026  
**Research branch:** `penpot-cimd-v3`  
**Target implementation:** Build264 — typed, bounded, read-only design inspection

## Official Plugin API sources

- File: https://doc.plugins.penpot.app/interfaces/File
- Page: https://doc.plugins.penpot.app/interfaces/Page
- ShapeBase: https://doc.plugins.penpot.app/interfaces/ShapeBase
- Shape union: https://doc.plugins.penpot.app/types/Shape
- Context: https://doc.plugins.penpot.app/interfaces/Context
- LibraryContext: https://doc.plugins.penpot.app/types/LibraryContext
- Library: https://doc.plugins.penpot.app/interfaces/Library
- TokenCatalog: https://doc.plugins.penpot.app/interfaces/TokenCatalog
- TokenSet: https://doc.plugins.penpot.app/interfaces/TokenSet
- TokenTheme: https://doc.plugins.penpot.app/interfaces/TokenTheme
- TokenBase: https://doc.plugins.penpot.app/interfaces/TokenBase
- Token union: https://doc.plugins.penpot.app/types/Token
- LibraryColor: https://doc.plugins.penpot.app/interfaces/LibraryColor
- LibraryTypography: https://doc.plugins.penpot.app/interfaces/LibraryTypography
- LibraryComponent: https://doc.plugins.penpot.app/interfaces/LibraryComponent

## Verified read-only data paths

### File and pages

- `penpot.currentFile` is nullable and exposes file identity/name and its `pages` collection.
- `penpot.currentPage` is nullable.
- A `Page` exposes `id`, `name`, `root`, and `findShapes(criteria?)`.
- `findShapes()` returns all shapes on the page **including the page root**. Exclude the root from ordinary layer results.
- `Page.root` and page content require `content:read`.
- Use page metadata only; do not call page mutation methods.

### Shape/layer metadata

The `ShapeBase` read-only fields include:
- identity/hierarchy: `id`, `name`, `parent`, `parentIndex`, `type`
- geometry: `x`, `y`, `width`, `height`, `bounds`, `rotation`
- presentation: `opacity`, `visible`, `hidden`, `blendMode`
- applied design-token references: `tokens` map (width/height/position, fill/stroke, typography, layout gaps/padding/margins, etc.)

Boards and groups expose `children`, but a flat `findShapes()` result with `parent.id` and `parentIndex` is simpler to bound and avoids recursive object serialization. Shape types are a finite union (board, group, rectangle, ellipse, text, image, path, boolean, svg-raw).

The same ShapeBase interface also exposes many write methods (resize, rotate, remove, applyToken, detach, reorder, etc.). Build264 must never call those methods.

### Design tokens

- `penpot.library` requires `library:read`.
- `penpot.library.tokensSource` identifies the library supplying tokens to the current file.
- `penpot.library.tokensSource.tokens` provides the source token catalog.
- `penpot.library.local.tokens` provides the current file's local token catalog and the active themes/sets used in the current file.
- External token-source catalogs are read-only. Changing `tokensSource` requires `content:write`; Build264 must never assign it.
- `TokenCatalog` exposes `isEditableTokens`, `themes`, and `sets`.
- `TokenSet` exposes `id`, `name`, `active`, and `tokens`.
- `TokenTheme` exposes `id`, `group`, `name`, `active`, and `activeSets`.
- `TokenBase` exposes `id`, `name`, `description`, and `resolvedValueString`; token variants expose `type` and their value types.
- Shape-level `tokens` references show which token names are actually applied to geometry, fills, strokes, typography and layout properties.

Use only the read-only properties above. Do not call `addTheme`, `addSet`, `toggleActive`, `addToken`, `applyToShapes`, `remove`, `duplicate`, or any setter.

### Library assets

A `Library` exposes read-only arrays for `colors`, `typographies`, `components`, `deletedComponents`, and `tokens`.

- `LibraryColor`: `id`, `libraryId`, `name`, `path`, optional `color` and `opacity`; gradient/image fields should be omitted in the first pass.
- `LibraryTypography`: `id`, `libraryId`, `name`, `path`, `fontFamily`, `fontSize`, `fontWeight`, `fontStyle`, `lineHeight`, `letterSpacing`, and `textTransform`.
- `LibraryComponent`: `id`, `libraryId`, `name`, `path`, and nullable `annotation`.

Avoid plugin data, shared plugin data, binary image data, and methods such as `createColor`, `createTypography`, `createComponent`, `instance`, or `applyToText`.

## Build264 recommended typed operations

1. **File/page overview** — file name/ID, current page name/ID, bounded page list.
2. **Page layer inventory** — flat shape list with ID, parent ID/index, name, type, x/y/width/height, rotation, visibility, opacity, and selected applied-token names.
3. **Design-token inventory** — source library name/ID, local active themes/sets, bounded token list with ID/name/type/description/resolved value.
4. **Library inventory** — bounded colors, typography definitions, and components.
5. **Shape export** — use Penpot's documented `export_shape` MCP tool with explicit `shapeId`, `format`, `mode`, and the selected `sessionId`; no remote filesystem path.

## Safety contract

- Every operation requires the already owner-selected session ID from Build263.
- Use only fixed app-authored JavaScript templates selected by an enum; never interpolate model-generated JavaScript.
- Pass dynamic IDs through JSON-serialized, schema-validated arguments—not string concatenation.
- Bound each page to at most 200 shapes, each file to 100 pages, each token catalog to 500 tokens, and each library asset category to 200 items. Mark truncated results explicitly.
- Cap response text at 64 KiB; cap individual labels/descriptions at 256 characters and resolved token values at 512 characters.
- Return flat, whitelisted JSON only. Do not serialize Penpot objects directly.
- Do not read text characters, comments, plugin data, images, or binary assets in the first pass.
- Do not call any write-capable method or change selection, page, viewport, theme, token source, component, or file.
- `execute_code` remains blocked as a model-visible tool. The host invokes it only with a fixed reviewed template and explicit session ID.
- Any missing owner selection, expired token, disconnected tab, unavailable permission, oversized output, or unexpected response shape fails closed; no cross-session fallback.

## Build sequencing

Build263 establishes the encrypted OAuth token, verified session metadata and explicit owner selection. Build264 can now implement the typed read-only operations above without guessing Penpot API fields. Writes remain a separate future milestone requiring preview, exact user approval, reversible actions, audit logging and post-write verification.
