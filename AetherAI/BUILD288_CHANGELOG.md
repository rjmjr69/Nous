# NOUS Build288 — Owner Approval Inbox Foundation

Version: 1.10.263
Version code: 288
Base: Build286 selective security reconciliation
Branch: feature/build288-owner-approval-inbox

## Changes
- Adds AgentApprovalInboxController as a bounded, process-local bridge between AgentTaskExecutor and owner confirmation UI.
- Exposes pending approval requests through StateFlow for a Compose inbox.
- Approve creates a single-use AgentApprovalGrant only after active-owner and guest-session checks.
- Deny, timeout, task cancellation, owner logout, guest activation and process cancellation return no grant.
- Pending requests are never persisted; process death cannot resume or replay a consequential action.
- Bounds the queue to at most eight pending approvals and each wait to at most two minutes.
- Revokes an issued grant if the waiting task has already ended before receiving it.
- Adds tests for approval, denial, no-owner/guest, changed action, duplicates, queue overflow, timeout, cancellation, logout, guest activation and orphaned grant revocation.

## Scope limitation
This branch implements the inbox controller foundation. It does not yet connect a real app action or external connector. Build289 is expected to wire one app-authored LOCAL_WRITE encrypted-note action and Compose approval UI after this foundation passes CI.

- Approval policy is re-evaluated inside the controller before grant issuance; paid actions require a fresh positive budget verification callback, and callback failures fail closed.
