# NOUS Penpot safe read-only execution design

**Research date:** December 5, 2026  
**Applies to:** Build260+ Penpot MCP integration  
**Status:** Architecture decision; not yet implemented in runtime

## Finding: the apparent read-only tools are not enough for design inspection

The current Penpot MCP tool reference in the Penpot AI Kit documents four core tools:
- `high_level_overview`: server and Plugin API guidance.
- `penpot_api_info`: API type/member documentation.
- `execute_code`: runs JavaScript in the Penpot Plugin API context; the documented mechanism for reading deep design structure and for every canvas mutation.
- `export_shape`: renders a shape/page/selection for visual validation.

The tool reference explicitly states that all reading and mutation of Penpot design data goes through `execute_code`. It also documents an optional `sessionId` argument on `execute_code`; when several sessions exist, the client must ask the owner rather than pick one.

This changes the integration design: a strict block on raw model-provided `execute_code` is correct, but it must not be confused with a ban on all app-authored Penpot reads. NOUS needs a narrow host-owned adapter that calls `execute_code` with fixed, reviewed JavaScript templates and validated typed arguments. The model must never author or modify the JavaScript string.

## Existing Build257 limitation

Build257 currently:
- Calls `high_level_overview` first for Penpot.
- Lists candidate tool descriptions.
- Blocks direct `execute_code`.
- Does not yet implement typed argument mappings for `penpot_api_info` or `export_shape`; requesting these through the current path fails closed with a clear message.

Therefore Build257/Build260 are connection and policy foundations, not completed design-inspection capabilities. Do not claim NOUS can yet read page trees, components, tokens or layer details through Penpot.

## Approved architecture for a future read-only adapter

### 1. Model-facing operations are a small enum, not raw tool names or code

Initial candidates:
- `GET_CURRENT_FILE_SUMMARY`
- `LIST_CURRENT_FILE_PAGES`
- `GET_CURRENT_PAGE_STRUCTURE` with a fixed maximum depth
- `LIST_CURRENT_PAGE_COMPONENTS`
- `GET_DESIGN_TOKEN_OVERVIEW`
- `GET_API_MEMBER_DOCUMENTATION` with allowlisted type/member identifiers
- `EXPORT_SELECTED_SHAPE_PREVIEW` with an owner-selected shape ID and approved output format

Do not add arbitrary JavaScript, arbitrary method names, arbitrary property paths, dynamic imports, filesystem access, or model-selected globals.

### 2. Host-authored JavaScript templates only

The app selects a reviewed template from the enum. All user/model arguments are validated as data and serialized with a real JSON serializer before insertion into a template. Never concatenate untrusted strings into executable JavaScript. Bound the request depth, result item count, string lengths and total response bytes.

Read templates should use only documented Penpot read APIs and return small structured JSON. They must not call create/update/delete/move/rename/restyle/upload or any save/version/undo operation. API references must be checked against Penpot's current `penpot_api_info` before expanding the allowlist.

### 3. Session binding

Pass the exact owner-selected Penpot tab session through the documented `sessionId` argument to the Penpot `execute_code` tool. Do not confuse this with the MCP Streamable HTTP transport's `Mcp-Session-Id` header: Penpot's design-tab session is an application argument, not the Kotlin SDK transport session identifier.

If the selected session is absent, stale, suspended or rejected:
- Stop the operation.
- Clear the active selection when appropriate.
- Explain how to focus the Penpot tab or reconnect it.
- Never silently fall back to another tab/file.
- Never automatically retry a possibly completed operation.

### 4. Separate model proposal from app dispatch

The model may request a named read operation. The app validates owner session, current permission state, operation enum, argument schema, selected session and result limits immediately before dispatch. The raw `execute_code` tool is never exposed in the model's tool list.

The app records a safe audit event containing operation enum, selected connector ID, bounded outcome and timestamp; it must not record session IDs, bearer tokens, raw JavaScript, file contents or arbitrary tool output in general diagnostics.

### 5. Write operations remain a separate future project

Do not enable design writes in this adapter. A future write system requires:
- App-authored operation-specific code templates.
- An exact preview of target file/session and intended changes.
- A reversible step and rollback plan.
- Exact-scope, one-use owner approval immediately before execution.
- A post-write read/visual verification step.
- Tests for duplicate/replayed approvals, stale sessions, partial execution and cancellation.

The generic `execute_code` capability must remain hidden from model tool discovery permanently. A typed host adapter is the only permitted route.

## Primary sources

- Penpot MCP Help Center: https://help.penpot.app/mcp/
- Penpot MCP tool reference (Penpot AI Kit): https://github.com/penpot/penpot-ai-kit/blob/main/shared/penpot-mcp-tool-reference.md
- Penpot MCP server source: https://github.com/penpot/penpot/tree/develop/mcp
- MCP authorization specification: https://github.com/modelcontextprotocol/modelcontextprotocol/blob/main/docs/specification/2026-07-28/basic/authorization/index.mdx
- Kotlin MCP SDK 0.16.0: https://github.com/modelcontextprotocol/kotlin-sdk/releases/tag/0.16.0
