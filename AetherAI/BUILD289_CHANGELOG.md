# Build289 — First owner-approved local action

## Current status
Draft PR #13. Latest exact-head Android CI run #1364 is in progress.

## Implementation
- Added OwnerLocalNoteStore with app-private SharedPreferences, purpose-bound Android Keystore/Tink encryption, ciphertext-only persistence, read-back verification, rollback on failed commit/read-back, fail-closed corrupt-store behavior and bounds of 100 notes / 128 KiB encrypted plaintext.
- Note title is limited to 120 characters and body to 700 characters. The full title and body fit inside the owner approval preview.
- Added one app-authored LOCAL_WRITE tool, nous.notes.create, with a fixed destination label: NOUS encrypted private notes.
- Connected AgentTaskExecutor to Build288's process-local AgentApprovalInboxController. Execution waits for explicit approval and passes a single-use grant to AgentToolRegistry.
- Approval envelope and request bind a bounded exact title/body preview. The fixed destination is included in the action envelope; changed preview or destination invalidates action matching.
- Tasks/Work Center now includes Private Notes request UI, pending approval cards, saved encrypted note listing, and Approve/Deny controls. Owner logout and guest activation cancel pending approvals.
- Saved note list refreshes only after the executor verifies the exact persisted title/body hash.

## Safety boundaries
- No model-supplied paths, commands, URIs, external destinations or dynamic tool registration.
- No network, external connectors, paid APIs, background execution or automatic retries.
- Owner session must remain active and guest mode must remain off at approval and dispatch.
- Pending approvals and grants are in memory and expire; process death discards them.
- Corrupt encrypted note storage fails closed; previous ciphertext is preserved on failed write verification.

## Validation
- Run #1354 exposed missing test helper imports; corrected.
- Run #1357 exposed a test-class brace placement issue; corrected.
- Latest exact-head run #1364 is in progress. Full/Lite tests, Android Lint and APK assembly remain to be confirmed.
- Physical-device acceptance remains outstanding.

## Deliberately deferred
The initial request surface is the Tasks/Work Center Private Notes panel. Chat/planner intent integration, note deletion/editing, external writes and broader agent permissions remain separate owner-approved increments.
