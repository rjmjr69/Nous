# Build270 — Bounded approval waits and cancellation-safe agent execution

**Version:** 1.10.224  
**Version code:** 270  
**Branch:** `feature/build270-agent-approval-timeout-recovery`

## Changes
- Added a configurable 120-second default owner-approval timeout, bounded to 100 ms–5 minutes.
- Approval waiting is now bounded by the remaining task-wide time budget.
- Recomputes the remaining task budget after approval before tool execution.
- Blocks safely when approval times out or the task budget expires; the external handler is never invoked without an active exact-call grant.
- Ensures parent coroutine cancellation is propagated from timeout handlers.
- Fixed the missing `AWAITING_APPROVAL → PARTIALLY_COMPLETED` state transition for tasks with earlier verified steps.
- Added regression tests for approval timeout/no external side effect, parent cancellation during approval, task-wide budget expiry during approval, and partial completion after an approval wait.

## Preserved safeguards
- Host-locked user intent and owner session binding.
- Exact approval grants for external actions.
- App-owned plan validation and trusted tool registry.
- Independent result verification and provenance capture.
- Encrypted checkpoint metadata only; no approval grants, tool arguments, credentials, or outputs persisted.
- Free-first provider and explicit paid-use controls unchanged.

## Validation
See `docs/NOUS_BUILD270_AGENT_APPROVAL_TIMEOUT.md` and `BUILD270_TEST_REPORT.md`.
