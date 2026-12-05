# NOUS Penpot session discovery and explicit selection research

**Date:** December 5, 2026  
**Research branch:** `penpot-cimd-v3`  
**Purpose:** Determine the official session inventory mechanism and safe routing policy for Build263.

## Official facts from Penpot

Sources reviewed at the current Penpot MCP source revision `0d61912b53039397b08cd8535097566d9ae8c51d`:

- MCP usage and multiple-session documentation: https://github.com/penpot/penpot/blob/develop/docs/mcp/index.md
- Task dispatcher: https://github.com/penpot/penpot/blob/0d61912b53039397b08cd8535097566d9ae8c51d/mcp/packages/server/src/dispatch/TaskDispatcher.ts
- Single-instance dispatcher: https://github.com/penpot/penpot/blob/0d61912b53039397b08cd8535097566d9ae8c51d/mcp/packages/server/src/dispatch/SingleInstanceTaskDispatcher.ts
- Multi-instance dispatcher: https://github.com/penpot/penpot/blob/0d61912b53039397b08cd8535097566d9ae8c51d/mcp/packages/server/src/dispatch/MultiInstanceTaskDispatcher.ts
- Session schema: https://github.com/penpot/penpot/blob/0d61912b53039397b08cd8535097566d9ae8c51d/mcp/packages/server/src/PenpotSessionSchema.ts
- Session type: https://github.com/penpot/penpot/blob/0d61912b53039397b08cd8535097566d9ae8c51d/mcp/packages/common/src/types.ts
- Session ID generator: https://github.com/penpot/penpot/blob/0d61912b53039397b08cd8535097566d9ae8c51d/mcp/packages/plugin/src/SessionId.ts
- Execute-code tool: https://github.com/penpot/penpot/blob/0d61912b53039397b08cd8535097566d9ae8c51d/mcp/packages/server/src/tools/ExecuteCodeTool.ts
- Export-shape tool: https://github.com/penpot/penpot/blob/0d61912b53039397b08cd8535097566d9ae8c51d/mcp/packages/server/src/tools/ExportShapeTool.ts
- High-level overview tool: https://github.com/penpot/penpot/blob/0d61912b53039397b08cd8535097566d9ae8c51d/mcp/packages/server/src/tools/HighLevelOverviewTool.ts
- API info tool: https://github.com/penpot/penpot/blob/0d61912b53039397b08cd8535097566d9ae8c51d/mcp/packages/server/src/tools/PenpotApiInfoTool.ts

### Session identity and schema

- The plugin derives the short session ID from `penpot.currentUser.sessionId` using SHA-256 and a 50-bit Base32 encoding. The alphabet is `abcdefghijklmnopqrstuvwxyz234567`; generated IDs are 10 characters.
- The MCP session metadata contains `sessionId`, nullable `fileId`, nullable `fileName`, and optional `workspaceState` (`none`, `loading`, or `ready`).
- A session can exist without an open file (dashboard connection). Its `fileId` and `fileName` are null.
- The session ID stays stable while the tab navigates between dashboard and file workspace. Multiple tabs showing the same file still have different session IDs.

### No dedicated list-sessions MCP tool

The official tools list contains `execute_code`, `high_level_overview`, `penpot_api_info`, `export_shape`, and `import_image` (plus optional feedback). There is no dedicated public `list_sessions` tool.

Session discovery is an internal `TaskDispatcher.discoverSessions(userToken)` operation. The tool dispatcher applies this behavior when a routed tool omits `sessionId`:
- Zero sessions: returns a no-sessions error.
- Exactly one session: silently chooses that session.
- Multiple sessions: returns an error listing each `sessionId` and its file name/ID (or “no active workspace”), asking the caller to have the owner select one and retry with `sessionId`.
- Multi-instance discovery may time out or fail if not every server instance responds; this is a retryable discovery failure, not an empty inventory.

Penpot's own documentation provides the supported owner path: open the tab's MCP menu and choose **Copy session ID** (or use Copy beside the ID in the local plugin window).

### Tool routing distinction

- `high_level_overview` returns static instructions and does not dispatch a task to a design tab.
- `penpot_api_info` returns static API documentation and does not dispatch to a design tab.
- `execute_code` accepts `code` and optional `sessionId`; the server routes it through the dispatcher.
- `export_shape` accepts shape/format/mode and optional `sessionId`; the server routes it through the dispatcher.
- Omitting `sessionId` on routed tools triggers automatic selection when exactly one session exists. NOUS must never do that for design operations.

## Build263 decision

Do not invent a `list_sessions` tool or call a routed tool without an explicit ID just to enumerate sessions. Use the supported manual session-ID copy path:

1. The owner opens the Penpot MCP menu and copies the session ID.
2. NOUS validates the short ID format and sends a fixed, app-authored read-only metadata probe with that exact `sessionId`.
3. The probe returns only workspace metadata: `fileId`, `fileName`, and `workspaceState`. It does not read page content or modify the design.
4. NOUS displays the verified tab and requires a separate owner tap to select it—even when it is the only connected tab.
5. Every subsequent routed tool call must carry the exact selected `sessionId`. No cross-session retry or silent fallback.
6. The raw `execute_code` tool remains blocked from model-generated calls. Only the fixed host-owned metadata probe may use it internally.

This approach avoids automatic single-session selection, avoids trusting a free-form error message as a session inventory API, and uses Penpot's documented session-ID copy mechanism.

## Build260 registry alignment

The Build260 registry currently stores a bounded session ID and label, but Build263 should add the official nullable file metadata and workspace state. The generated IDs are 10 lowercase Base32 characters; update the tests to use real-format examples rather than synthetic `tab_...` IDs. Keep the registry in memory only, with no persistence of session IDs and no raw IDs in diagnostics.

## Safety and ownership

- OAuth approval is not a tab connection.
- A Penpot tab connection is not an owner selection.
- Owner selection is not tool permission.
- Only a ready workspace may be selected for design operations.
- Dashboard sessions (`workspaceState=none`) remain visible but cannot be selected for page/design reads until the owner opens a file and refreshes metadata.
- The app never reads the raw `penpot.currentUser.sessionId`; the user copies the already-derived short MCP session ID.
- The app-authored probe uses the explicit session ID and returns only file metadata; no arbitrary JavaScript from the model is accepted.



## Fixed probe runtime confirmation

Penpot's plugin `ExecuteCodeTaskHandler` confirms that the app-authored probe can use the injected `penpot` and `penpotMgmt` context. The plugin's `currentWorkspace()` helper returns exactly:
- `status` (`none`, `loading`, `ready`)
- `fileId` (nullable)
- `fileName` (nullable)

The fixed probe can therefore be limited to:
```javascript
const workspace = penpotMgmt ? penpotMgmt.workspace : {
  status: penpot.currentFile ? "ready" : "none",
  fileId: penpot.currentFile?.id ?? null,
  fileName: penpot.currentFile?.name ?? null
};
return {
  fileId: workspace.fileId,
  fileName: workspace.fileName,
  workspaceState: workspace.status
};
```

The request supplies the owner-pasted `sessionId` as a normal `execute_code` argument. The server routes to that exact session; the app does not need to derive or expose the raw `penpot.currentUser.sessionId`. The response is wrapped as `{ result, log }`; parse only the three expected fields and reject unexpected types/oversized output.

The handler also temporarily enables Penpot's natural-child-ordering and validation flags, waits for layout updates when available, executes the code in an async function, restores the flags, and waits for pending saves before returning. The fixed probe performs no writes and reads no page/shape data, but the server may wait for pending workspace saves. This is a metadata verification call, not a general code-execution capability.

