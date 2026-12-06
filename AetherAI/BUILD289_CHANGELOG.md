# Build289 — First owner-approved local action

## Scope
One app-authored local-only action: create a private NOUS note after explicit owner approval.

## Implementation
- Added OwnerLocalNoteStore with bounded title/body, max 200 records, encrypted JSON only, Android Keystore/Tink-backed purpose-bound cipher, read-back verification and rollback on failed verification.
- Registered one fixed LOCAL_WRITE tool, nous.notes.create. It writes only to the app-private encrypted note store.
- Connected AgentTaskExecutor to Build288's process-local AgentApprovalInboxController. The executor waits for owner approval and passes the single-use grant through AgentToolRegistry.
- Added exact title/body preview to the immutable approval request and review card. Preview values are bounded and bound to the argument hash/action comparison.
- Connected pending approval StateFlow, Approve and Deny to the Tasks UI. Owner logout and guest activation cancel pending approvals.
- Added Tasks UI for requesting a private note; no write occurs until explicit approval.

## Security boundaries
- No network, external connectors, paid APIs, background execution, shell/URI/path inputs, dynamic tool registration, arbitrary filesystem access, or automatic retries.
- Owner session must remain active and guest mode must remain off at approval and dispatch.
- Pending approvals and grants remain in memory and expire; process death discards them.
- Corrupt encrypted note storage fails closed; existing ciphertext is not overwritten.

## Validation
- Full/Lite tests, Android Lint and APK assembly are pending in PR #13.
- Physical-device acceptance remains outstanding.
