# Build291 — Chat-requested owner-approved private note

## Scope
Expose the first local write to the chat tool loop only when the current user message explicitly asks NOUS to make, save, write down or remember a note. The model may propose the title/body; the owner must approve the exact content and fixed destination before any write.

## Implementation
- Added AgentLocalNoteIntentPolicy with explicit positive patterns and negative-intent rejection. The note tool is not advertised for ordinary queries or negative requests.
- AgentToolSchemaBuilder now advertises only read-only tools plus one exact app-owned local-note tool. Other local/external write tools remain excluded.
- MainActivity supplies the latest user request to the tool-definition gate and routes chat tool calls through executeChatToolCall.
- Chat dispatch accepts only the fixed nous.notes.create tool, validates bounded flat JSON arguments, requires the fixed NOUS encrypted private-notes destination, and binds the original user request into the trusted task intent.
- AgentTaskExecutor pauses on the existing owner approval inbox; the exact title/body preview and destination are shown. A single-use grant is required before storage.
- Guest mode, owner-session changes, invalid arguments and changed destinations fail closed.
- Owner denial/timeout stops the tool loop; no automatic retry or second note action is attempted.
- Saved notes refresh in Tasks/Work Center after successful chat execution.

## Safety
- No network, external connectors, paid APIs, shell commands, arbitrary file paths, dynamic tool registration or background execution.
- The note action is advertised only for explicit user note intent.
- The model cannot approve itself. Owner confirmation remains mandatory.
- Existing Build289 storage encryption, bounded note limits and verification are reused.

## Validation
Run #1372 passed on exact PR head: Full/Lite unit tests, Android Lint, Full/Lite debug APK assembly, source archive and diagnostics all succeeded. Physical-device approval flow remains required.
