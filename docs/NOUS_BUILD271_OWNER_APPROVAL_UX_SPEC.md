# Build271 design brief — Owner approval surface for consequential agent actions

**State:** Design and acceptance criteria only; no production UI implementation authorized by this document.  
**Prerequisite:** Build270 bounded approval wait and cancellation safety.  
**Current behavior:** Chat runtime remains read-only and fails closed for consequential tools.

## Objective
Provide an explicit, understandable owner decision before any registered external-write, destructive, or financial tool can execute. A model proposal is never an authorization.

## Approval sheet content
Show, in plain language:
- What NOUS is asking to do (action and tool purpose).
- Exact target and destination/account/recipient.
- Data that will be sent or changed, with source/provenance and sensitivity labels.
- Risk classification and whether the action is reversible.
- Estimated cost and provider/service if any; paid or unpriced use remains blocked unless separately authorized.
- Why the action is needed for the user's original request.
- Request expiration and the fact that approval applies to this exact action only.

## Owner controls
- **Approve this exact action** — issues one short-lived, single-use grant bound to the exact authorization envelope, task, step, arguments, and current owner session.
- **Cancel** — denies this request and leaves the task blocked or partially completed.
- No “approve all”, persistent grants, blanket scopes, silent approvals, model-issued grants, or auto-confirm on timeout.
- Revalidate owner session and guest-mode state when the owner confirms and again immediately before execution.
- If the action or arguments change, discard the old request and ask again.

## TTL and cancellation requirements
- The current authorization envelope factory defaults to 180 seconds; the grant manager defaults to 120 seconds and rejects a grant TTL greater than the envelope's remaining lifetime.
- When issuing a grant after confirmation, compute remaining envelope lifetime using the same monotonic clock and set grant TTL to the smaller of the configured grant TTL and remaining envelope lifetime. Reject if less than the manager's 1-second minimum remains.
- Do not extend the envelope or grant merely because the UI remains open.
- The Build270 approval wait timeout and task-wide budget remain independent upper bounds. Parent cancellation must propagate.
- Timeout, process death, owner logout, guest-session activation, or task cancellation must not execute the action. No approval grant is restored after process death.

## Accessibility and interface behavior
- Clear action-first hierarchy; no ambiguous button labels.
- Minimum 48dp touch targets, screen-reader labels, keyboard navigation, high contrast, and reduced-motion support.
- Keep the request visible until the owner decides or it expires; do not auto-dismiss while the owner is reading.
- Preserve task context and allow review of the exact request before approval.

## Acceptance tests
1. Owner approves the exact request; the one-time grant is consumed once and only once.
2. Modified arguments, task ID, step ID, destination, intent, or owner session invalidate the grant.
3. Delayed confirmation clamps grant TTL to remaining envelope lifetime.
4. Confirmation with less than one second remaining is rejected; no action executes.
5. Approval timeout, task budget expiry, parent cancellation, process death, owner logout, and guest-mode activation all fail closed.
6. A second click, replay, or stale UI callback cannot execute the action again.
7. Financial/paid action remains blocked without explicit cost/provider authorization.
8. Tests prove no credentials, grant nonces, or raw sensitive arguments are persisted in task checkpoints.

## Non-goals
- This brief does not add any new connected-service tool.
- It does not enable external writes in chat.
- It does not change Free Only, paid-provider authorization, capability scopes, or owner access rules.
- It does not authorize automatic approval or long-lived permissions.
