# Build277 research — Owner Approval Review Surface

**Candidate target:** NOUS 1.10.231 / versionCode 277  
**Prerequisites:** Build275 approval-grant TTL correction must pass full CI; Build276 adaptive shell must pass full CI.  
**Scope proposal:** Reusable, owner-only review UI for a single consequential action. This is not authorization to register or enable external-write, destructive, financial or paid-provider tools.

## Verified current architecture
The Build272 source archive was inspected:
- `AgentApprovalGrantManager` already issues an opaque, process-local, single-use grant bound to task, step, tool, argument hash, risk, envelope hash, intent hash, target, destination, provenance, cost and owner session.
- The manager's default grant lifetime is 120 seconds. The authorization envelope defaults to 180 seconds.
- Build275 is correcting the delayed-confirmation case by clamping grant expiry to the remaining envelope lifetime using one monotonic-clock reading and rejecting less than one second remaining.
- `AgentTaskExecutor` already accepts an `AgentApprovalRequester` suspend interface.
- `NousAgentToolRuntime.executeReadOnlyCall` currently supplies `AgentApprovalRequester { null }` and only allows registered READ_ONLY tools. Consequential tools therefore fail closed.
- The current chat tool runtime must remain read-only. A UI design or grant-manager implementation alone must never be treated as permission to execute an external action.

## Research-backed design direction
Android's Material 3 Compose dependency is already present. A review surface can be implemented using existing `Dialog` / `Surface` / `Column` / `verticalScroll` / `Button` primitives; do not add a separate modal, animation, icon or adaptive-layout SDK.
- Compose Dialog guidance: https://developer.android.com/develop/ui/compose/components/dialog
- Material 3 component guidance: https://developer.android.com/develop/ui/compose/components
- Existing window-size behavior from Build276 can render a centered dialog on expanded windows and a near-full-width sheet on compact windows.

## Required review information
The owner must see, before deciding:
- Plain-language action and tool purpose.
- Exact target and destination/account/recipient.
- Data to be sent or changed, with provenance and sensitivity.
- Risk class and reversibility.
- Estimated cost and provider/service; unpriced or paid use remains blocked unless separately authorized.
- Connection to the original trusted user intent.
- Request expiry and exact-action-only scope.

## Interaction and security contract
- Explicit actions: **Approve this exact action** or **Cancel request**.
- Approve creates one single-use grant; it does not approve a task, tool category or future step.
- Revalidate owner session, guest-mode state, exact arguments/envelope and grant expiry at confirmation and immediately before execution.
- A changed argument, target, destination, provider, cost or provenance invalidates the request.
- Timeout, process death, task cancellation, logout, guest-mode activation or a second click fails closed.
- Never add approve-all, persistent grants, model-issued grants, auto-confirm, or auto-send.
- Do not persist grant nonce, raw arguments, secrets, OAuth credentials or approval payload. Existing task checkpoint storage remains limited to bounded progress metadata.

## Build277 implementation boundary
Recommended implementation:
1. Add a reusable `OwnerApprovalReviewDialog` that accepts an already-validated `AgentApprovalRequest` and explicit approve/cancel callbacks.
2. Keep presentation projection pure and unit-tested: safe labels, expiry, risk, target/destination, provenance and estimated cost.
3. Add a process-local pending-approval coordinator only after Build275 passes; no persistence and no background approval.
4. Keep `NousAgentToolRuntime.executeReadOnlyCall` unchanged and keep registry limited to READ_ONLY tools. Do not register write/destructive/financial tools in Build277.
5. Gate the UI behind an authenticated owner session; guest mode must never see or invoke it.
6. Test duplicate taps, stale callbacks, changed request, expired request, logout, guest transition, process death, grant replay, grant TTL clamp and no persisted sensitive data.

## GUI concept
Editable Figma file key: `hTohsme2uru1kP5M3vDXxP`.
- Frame `10:55`: “Owner Approval Review” preview with modal scrim.
- Frame `10:65`: sample approval card; explicitly labeled “SAMPLE APPROVAL REQUEST · NOT EXECUTING”.
- Frame `10:102`: Build277 safety rules.
The card shows action, destination, data, provenance, risk, cost/provider, expiry and exact-action buttons. Sample values are illustrative only.

## Go/no-go
Build277 may implement the reusable review component after Build275 and Build276 are green. Consequential tool registration, paid use, and execution remain separate decisions requiring explicit owner authorization and additional end-to-end tests.

## Additional source-level gaps found before implementation
The current `AgentApprovalRequest` is intentionally hash-oriented and contains no raw argument map. It includes action/tool name, argument hash, risk, envelope/intent hashes, target, destination, provenance, estimated cost and monotonic creation/expiry times. This is a good basis for binding, but it is not yet enough to render every field required by the UX spec.

Before wiring a real approval card, add an app-owned, in-memory presentation projection with:
- A safe action summary and a field-by-field data preview generated from the registered tool schema, not arbitrary model-authored display text.
- Per-field sensitivity labels and redaction rules. Show exact values only when necessary for the owner's decision; never persist the raw argument map in checkpoints or diagnostics.
- Provider/service identity, model ID and billing tier where a provider call or paid service is involved. Bind these values into the request's exact-action comparison; do not infer them from a generic tool name.
- A reversibility label and an undo/recall explanation supplied by the app-owned tool definition.
- A short, bounded explanation linking the proposal to the trusted original user intent. The current request has an intent hash but not a human-readable summary.

Expiry uses a monotonic clock (the manager defaults to `System.nanoTime() / 1_000_000L`). The countdown must use the same monotonic time basis; never compare the envelope's expiry with wall-clock `System.currentTimeMillis()`, extend it while the sheet is open, or recreate a fresh envelope when the user waits.

The manager's `consume` removes the nonce before validating the stored request and owner session, which is useful for replay prevention. The UI must still re-check guest-mode state and current owner session at confirmation and immediately before the executor runs. The grant is process-local and must not be restored after process death.

