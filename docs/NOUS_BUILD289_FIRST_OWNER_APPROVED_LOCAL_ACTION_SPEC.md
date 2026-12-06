# Build289 — First Owner-Approved Local Action Specification

**Status:** Implemented in draft PR #13; exact-head run #1364 passed. Build291 extends the approved note action into chat only for explicit note intent.  
**Scope:** One app-owned, local-only action. No network, paid provider, external app or account connector.

## Objective

Connect the existing AgentTaskExecutor → AgentApprovalRequester → owner review UI → AgentApprovalGrantManager → AgentToolRegistry pipeline so that NOUS can perform one harmless but meaningful local action only after explicit owner confirmation.

Build286 supplies the review policy/card and the security reconciliation. Build288 implements the bounded in-memory approval inbox controller. The actual executor/runtime wiring, Compose inbox connection and local note handler are now scoped to Build289, without enabling broad agent permissions.

## First action candidate

Create a local note in the app's private workspace.

- Tool name and schema are app-authored and registered in AgentToolRegistry.
- Risk is LOCAL_WRITE and requires owner approval.
- Title is capped at 120 characters; body is capped at 700 characters so the entire content can be displayed in the approval preview.
- No model-generated file path, URI, JavaScript, shell command or dynamic tool registration is accepted.
- The destination is the fixed label `NOUS encrypted private notes`, backed by the app-private encrypted notes store; no arbitrary storage target is accepted.
- The action returns a note ID and bounded summary; the result verifier checks that the note exists and matches the approved content hash.

This is a capability proof, not a general file manager.

## Required execution path

1. Owner enters a title and body in the Tasks/Work Center Private Notes panel and selects Request note creation. This is the initial host-authored request surface; chat/planner intent integration is deliberately deferred.
2. The runtime creates a bounded app-authored plan; AgentTaskPlanValidator checks exact registered tool, schema, risk and step bounds.
3. AgentTaskExecutor requests an approval for the exact immutable action envelope.
4. AgentApprovalInboxController publishes a pending request to an in-memory StateFlow and suspends the executor on a bounded CompletableDeferred.
5. Tasks/Work Center displays AgentApprovalReviewCard with the complete title/body preview (body capped at 700 characters), fixed destination label, cost, provenance, expiry and argument fingerprint.
6. Approve callback verifies the same authenticated owner session and no active guest session, then asks AgentApprovalGrantManager to issue a single-use grant.
7. Deny, timeout, cancellation, owner logout, guest activation or process death returns no grant and causes no write.
8. AgentTaskExecutor passes the grant to AgentToolRegistry. The registry revalidates owner session, guest state, exact argument hash, envelope, tool, destination and grant before dispatch.
9. Result verification confirms the exact local note was persisted. Checkpoint and audit records capture outcome and provenance.
10. The grant is consumed once; retries require a new plan and new owner approval.

## Security invariants

- No approval is inferred from model output, chat history, notification taps or a queued task.
- Approval is not persisted and cannot survive process death.
- No automatic retry or resume of a consequential action.
- The owner session must still be active at grant issuance and consumption.
- Guest sessions are blocked.
- Any argument, target, destination, risk, provenance or paid-use change invalidates the approval.
- Paid API calls remain separate and disabled unless the owner explicitly authorizes paid use and fresh account budget checks pass.
- No network, OAuth, Gmail, SMS, calls, contacts, accessibility automation or third-party app action is included in this first milestone.

## UI requirements

- Pending approval appears in Tasks/Work Center. The first milestone starts from the Private Notes panel; originating-chat entry is a later increment.
- Show one approval request at a time for the first increment; bounded queue maximum 8.
- Display exact tool, complete title/body preview, fixed local destination, risk, provenance, created/expiry time and fingerprint.
- Approve and Deny are explicit controls. No default selection.
- If owner state or budget evidence is missing/stale, Approve remains disabled with a clear reason.
- Denial and expiry are visible in task history, but never auto-retried.

## Regression and acceptance tests

- No handler call when no approval callback is available.
- No handler call on deny, timeout, task cancellation, parent cancellation or process recovery.
- Valid owner approval creates exactly one local note.
- Replayed grant is rejected.
- Changed arguments, changed title/body, changed destination or changed provenance are rejected.
- Expired and future-dated requests are rejected.
- Owner logout/revocation before approval or before consumption is rejected.
- Guest session is rejected.
- Duplicate pending request and queue overflow fail closed.
- A process restart discards pending approvals and does not execute them.
- Result verification failure does not mark the task completed.
- Full and Lite variants run the same tests.
- Physical-device acceptance confirms the approval card is readable, explicit and reachable from chat.

## Out of scope until later owner-approved milestones

External writes, email sending, calendar changes, SMS, phone calls, social posts, accessibility automation, arbitrary file access, browser automation, OAuth account linking and any paid API use.

## Dependencies

- Build286 owner review policy and request model.
- AgentApprovalGrantManager exact-action, single-use grant.
- AgentTaskExecutor approval timeout and cancellation behavior.
- AgentToolRegistry owner/guest/capability checks.
- SecureKeyVault and encrypted workspace storage.
- Build287 response-only pinch zoom and adaptive navigation.
