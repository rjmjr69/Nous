# NOUS Build263 — Penpot session verification and explicit owner selection

**Date:** December 5, 2026  
**Branch:** `feature/build263-penpot-session-selection`  
**Base:** Build262 Penpot OAuth PKCE/vault branch  
**Target:** NOUS 1.10.217 / versionCode 263

## Objective

Use the encrypted Penpot OAuth token to verify a specific Penpot design tab, require explicit owner selection, and ensure every future design operation is bound to that selected tab. Do not infer a session, auto-select a sole session, or fall back to another tab.

## Research-driven behavior

Penpot exposes no public `list_sessions` MCP tool. Its internal dispatcher discovers connected sessions, automatically chooses one if exactly one exists, and returns a selection error when multiple sessions exist. A no-ID routed tool call is therefore not an acceptable inventory shortcut for NOUS.

The official owner path is to open the Penpot tab's MCP menu and copy its session ID. Penpot's current generator produces 10-character lowercase Base32 IDs. The session metadata schema includes nullable `fileId`, nullable `fileName`, and workspace state `none`, `loading`, or `ready`.

Research source: `docs/NOUS_PENPOT_SESSION_DISCOVERY_RESEARCH_2026-12-05.md` on branch `penpot-cimd-v3`.

## Build263 implementation

- Aligns the in-memory registry with the official Penpot session ID format and metadata fields.
- Keeps a bounded maximum of eight sessions; no silent eviction.
- Adds `PenpotWorkspaceMetadataParser`, which accepts only a bounded `{result, log}` envelope and extracts `fileId`, `fileName`, and `workspaceState`.
- Adds an internal `McpSdkConnectorClient.verifyPenpotSession` operation. It authenticates using the Build262 encrypted token and sends a fixed app-authored read-only metadata probe with the exact owner-pasted `sessionId`.
- The probe reads workspace metadata only; it does not inspect page/shape contents or mutate the design. The model cannot supply or alter its JavaScript.
- Requires a separate owner tap to select the verified tab, even when only one is available.
- Dashboard sessions (`none`) and loading sessions remain visible but cannot be selected for design reads. If a verified tab changes from one `fileId` to another, NOUS clears the previous selection and requires the owner to select again.
- Routes the hosted Penpot connector through the encrypted OAuth token, never the generic connector credential store or generic GET path. The same `OwnerDataAccessGate` is checked in the UI, session-verification method, MCP query client and skill-pack execution path; guest/locked mode cannot reach the token or session. When owner access closes, the in-memory session registry and local UI list are cleared. The coroutine rechecks owner access before token read and before registering verified metadata; the MCP client rechecks immediately before the fixed probe and routed tool call.
- Passes the owner-selected session ID into the MCP client. `export_shape` is gated on the selected ID. Typed shape arguments remain disabled until Build264.
- Leaves `execute_code` blocked from model-generated calls. Only the fixed internal metadata probe can use it.
- Session IDs and selections remain in memory only; app restart requires re-verification and owner selection.

## No automatic fallback

- Missing selection: reject the design operation.
- Selected tab suspended/disconnected: mark it reconnect-required and clear selection.
- Authentication failure: require owner reauthorization.
- No cross-session retry.
- No auto-select when there is exactly one ready tab.
- No arbitrary JavaScript or write operation.

## CI and acceptance

Build263 adds patcher/validator steps after Build262. Workflow #950 has passed the Build263 patcher and validator; the Full/Lite Gradle build and unit tests are running. CodeQL, Lint and APK packaging remain pending. Workflow #949 failed only because the validator inspected a Path object instead of its contents; that validator bug was corrected and #950 passed.

Physical-device acceptance still requires the owner to authorize Penpot in Custom Tabs, copy the tab's session ID from the MCP menu, paste it into NOUS, verify the read-only metadata, and explicitly select the tab. That test must confirm the owner/guest gate and OpenRouter flow remain intact.

## Next milestone

**Build264:** add typed, app-authored read-only mappings for supported Penpot inspection operations. Start with the smallest useful page/shape metadata and export flows, with explicit session ID on every routed call, bounded output, no raw model JavaScript, no writes, and clear audit/owner approval boundaries.
