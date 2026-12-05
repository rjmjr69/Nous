# NOUS Build260 — Penpot session inventory and owner selection

**Date:** December 5, 2026  
**Branch:** `feature/build260-penpot-session-registry`  
**Base:** verified Build259 CI head `8cb7c369ace7c483db74c3daba8ebc6ae9c4ef3c`  
**Target:** NOUS 1.10.214 / versionCode 260

## Research-driven correction

The current Penpot help center states that each connected browser tab has its own MCP session ID. Multiple tabs can connect independently, even when they show the same file. If exactly one session exists, Penpot's server can select it automatically; when multiple exist, the server lists them and requires the agent/user to choose. A tab may be suspended, unloaded or reloaded; a reloaded tab requires a new connection and new session ID. OAuth approval alone does not connect a file.

NOUS deliberately uses a stricter local policy: every design session must be explicitly selected by the owner, even when only one is available. This avoids accidental work against the wrong open design. OAuth success, MCP initialize and tools/list are not evidence that a live file session exists.

## Build260 implementation

Adds `PenpotSessionRegistry` and JVM tests:
- Bounded inventory of eight sessions; no silent eviction.
- Session ID validation and bounded display labels.
- Explicit owner selection; no implicit target when one or multiple sessions exist.
- Distinct states for active, degraded, reconnect required and authentication required.
- Known missing/suspended session failures clear the current selection and require reconnection.
- Successful observed request can restore an active session and refresh last-seen time.
- Disconnect removes only the specified session.
- Stores only bounded status categories; never raw server text, tokens, design content or arbitrary diagnostics.
- In-memory only; no persistence, logging, network requests, tool calls, UI or design writes.

This build is a testable lifecycle policy foundation, not a live Penpot integration. It does not claim to discover sessions from the hosted server. A later transport integration must use only session IDs explicitly returned by Penpot's documented session inventory or copied by the owner, and must pass the selected session ID to each session-bound request using the SDK's supported request metadata.

## Security invariants

- OAuth authentication is not design-file connection or tool authorization.
- Every file target is owner-selected and session-scoped.
- Session IDs are routing identifiers, not credentials; do not log or put them in model-visible diagnostics unnecessarily.
- No automatic retry to another session after a missing/stale session.
- No raw `execute_code`; read-only tools remain the only permitted Penpot capability.
- No credential in URL; bearer token only in Authorization header.
- No paid provider or hosted service activation.

## Verified upstream facts

Penpot's official MCP help documentation:
- Session IDs are tab-specific; multiple tabs can connect independently.
- A connected tab retains its session ID while navigating; reload/unload can invalidate it.
- With multiple sessions, client must select one; Penpot also exposes Copy session ID.
- Tab suspension causes heartbeat/session failures; wake the tab or reconnect.
- OAuth approval does not connect a file; owner must choose MCP → Connect.

Sources:
- https://help.penpot.app/mcp/ (sections Basic concepts, Working with multiple files, Keep the Penpot tab active)
- https://github.com/modelcontextprotocol/modelcontextprotocol/blob/main/docs/specification/2026-07-28/basic/authorization/index.mdx
- https://github.com/modelcontextprotocol/kotlin-sdk/releases

## Next stages

1. Build261: bounded metadata HTTP fetch and redirect/issuer validation, no bearer credentials on metadata fetches.
2. Build262: OAuth browser callback, token exchange and encrypted vault lifecycle, only after checking existing ProviderAccountLinker and Android App Link behavior.
3. Build263: connect actual Penpot session inventory and pass explicit session ID through typed SDK request options; test with a real owner-authorized session.
4. Later: typed read-only API info/export argument mappings. No writes until a separate preview/approval design is reviewed.

## CI acceptance

Build260 must pass patcher idempotency, source validator, Gradle compile, all JVM tests, CodeQL and Full/Lite APK packaging. Physical-device acceptance and a live Penpot session test remain separate owner-side gates.

## Additional Penpot tool-surface finding

The Penpot AI Kit's current tool reference confirms that `execute_code` is the only documented mechanism for deep design-structure reads as well as canvas mutations. It accepts an optional `sessionId` argument. Therefore, blocking direct model-provided `execute_code` is necessary but does not complete read-only design access. NOUS must later implement a host-authored typed adapter that selects fixed read-only JavaScript templates, serializes validated arguments as data, passes the exact owner-selected Penpot session ID, and bounds structured results. The model must never author executable JavaScript. The current Build257 client does not yet implement deep design reads or typed mappings for API info/export; do not claim it does.

Architecture decision: `docs/NOUS_PENPOT_SAFE_READ_ONLY_EXECUTION_DESIGN_2026-12-05.md`.

Primary source: https://github.com/penpot/penpot-ai-kit/blob/main/shared/penpot-mcp-tool-reference.md

## Existing Android OAuth/vault reuse audit

The successful Build259 source artifact was inspected to avoid duplicating existing code. The app already has Custom Tabs, an `aetherai://oauth/callback` deep-link intent filter, PKCE helpers and purpose-bound Tink/Android Keystore storage. The existing OAuth callback path is OpenRouter-specific and has a permissive blank-state behavior, so it must not be reused as a generic Penpot callback without a strict issuer-aware dispatcher. See `docs/NOUS_BUILD261_EXISTING_OAUTH_VAULT_REUSE_AUDIT_2026-12-05.md`.

