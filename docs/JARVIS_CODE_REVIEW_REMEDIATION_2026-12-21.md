# Jarvis code-review remediation — 2026-12-21

## Context
The combined Connected Agents / Jarvis integration PR #283 passed exact-head Full/Lite Android CI, APK assembly, Docs hygiene, continuity and emulator process-death checks at source head `bee8fe3a27a59a0433e31d84e6456c9111067c29` (Android run #4958; process-death run #2064). Independent review then identified correctness and safety issues that CI had not covered. This document tracks the remediation; all new changes require fresh exact-head validation.

## Findings and code changes

1. **Discovery URL/card mismatch** — disabled editing the Agent Card URL field while discovery is in flight, so a result cannot be installed beneath a different URL.
2. **Reusable send consent** — consume the one-use send disclosure before the first suspension and clear it in `finally`, including when submission or journal reload fails.
3. **Uncertain submission not shown** — refresh the journal after failure and after cancellation (using NonCancellable + IO for the cancellation refresh), preserving the original exception.
4. **Journal entries hidden** — render every retained journal entry (bounded by the journal's 24-entry cap), not only the newest 12.
5. **A2A process recovery unused** — added `A2aRemoteTaskRecoveryGuard`; the runtime invokes it once per process before the first remote-task read or action. It marks interrupted tasks for review and never replays them. Later reads do not interrupt current-process work.
6. **Coordinator disk I/O on UI dispatcher** — pairing checks and journal reads/writes now use `Dispatchers.IO`. Unknown-outcome persistence runs under `NonCancellable + Dispatchers.IO`.
7. **Owner locks during remote operation** — added internal write-only journal finalization for an already-authorized in-flight operation. A returned receipt or unknown-outcome checkpoint can be persisted after the owner UI locks; new reads and new remote operations remain owner-gated. Refresh and cancel use the same finalization path.
8. **Journal capacity never recovers** — expired entries are pruned before appending a new submission, while unexpired entries and fail-closed checkpoint writes remain protected.
9. **Remote task identity mismatch** — GetTask and CancelTask responses must return the exact requested task ID.
10. **HTTP POST replay** — SendMessage now uses a one-shot OkHttp request body so an HTTP retry response cannot automatically replay a consequential task send.
11. **IP literal endpoint SSRF** — public Agent Card and interface URL validation rejects IPv4, IPv6 and numeric IP-literal hosts before request construction.
12. **Work Center main-thread journal read** — remote journal snapshot is now loaded asynchronously on Dispatchers.IO and cleared when owner access closes.
13. **Stacked PR CI trigger** — restored the base integration branch to the build workflow's pull_request branch filter. This resolves the one-commit workflow divergence from PR #210's integration branch.

## Regression coverage added
- Agent Card policy rejects IPv4, IPv6 and numeric host literals.
- Journal prunes expired entries before the capacity check.
- Journal finalizes a previously authorized receipt even after owner lock.
- Recovery guard runs once per process and does not reclassify tasks created later in that process.
- A2A GetTask and CancelTask reject a mismatched returned task ID.
- SendMessage one-shot request is not retried after HTTP 503 / Retry-After: 0.
- Cancellation after the SendMessage request reaches the test server leaves one durable UNKNOWN_OUTCOME journal entry and does not replay.
- Coordinator persists the returned task receipt if the owner locks while the request is in flight.

## Current source and validation
- Active product PR: #283, branch `feature/jarvis-connected-agent-ui-20261221`.
- Current code/docs head is recorded by the branch itself; query live PR head before any validation or merge.
- Exact-head validation of these remediation commits is pending. Previous successful run #4958 does not validate these later changes.
- Draft follow-up PR #286 was closed while the remediation was consolidated directly into #283; no merge from #286 is claimed.
- PR #210 remains the independent integration parent and human approval gate.
- Build380 remains protected. No APK installation recommendation until artifact package/version/signing identity is verified; physical Galaxy S23 acceptance remains an owner action.

## Merge gate
Do not merge #283 until the new exact-head Full/Lite tests, lint, R8, APK assembly, docs hygiene, continuity and process-death/no-replay checks pass; independent review threads are resolved; PR #210's required approval is obtained; and the resulting artifact's signing continuity is verified.

14. **Recovery on the main dispatcher** — runtime's first A2A process-recovery pass is now dispatched to `Dispatchers.IO` before suspend submit/refresh/cancel operations; list calls remain invoked from the UI's existing IO loading effect.

15. **Cancellation test API compatibility** — replaced unsupported MockWebServer `SocketPolicy` with a deterministic two-latch dispatcher. The test now waits until the request is received, cancels the coroutine, then releases the server; it still asserts one durable `UNKNOWN_OUTCOME` journal record.

16. **Busy-state UI consistency** — task text and all pairing/send/status/cancel consent checkboxes are disabled while a remote operation is in progress, preventing mid-flight edits or consent toggles. Status and error feedback now use distinct rounded container surfaces with accessible theme-aware foreground colors.

17. **Stale journal after failed status/cancel requests** — both remote status refresh and cancellation now reload the encrypted journal after exceptions and cancellation (using `NonCancellable + Dispatchers.IO` for cancellation), so the visible task state reflects any durable receipt or unknown outcome.

18. **Seven-day expiry removed the control path for unresolved work** — journal expiry now applies only to terminal history. Unresolved submissions, unknown outcomes, and active remote tasks remain visible and addressable past the original TTL; process recovery renews their retention window and marks interrupted active work for owner review. Successful state receipts and unknown-outcome checkpoints renew the window. The bounded 24-entry journal still fails closed rather than evicting unresolved records. Added an eight-day regression test proving a still-working remote task survives expiry and is converted to review-needed on recovery.

19. **Compose regression coverage for the busy-state GUI** — added `A2aAgentWorkspaceScreenTest` with a deliberately suspended discovery call. It verifies that the endpoint field is disabled while discovery is in flight, preventing the URL/result mismatch that triggered the original review comment.

20. **Retention regression test boundary** — updated the capacity-pruning test to create verified terminal rows and advance beyond their renewed seven-day terminal-history TTL. Active `SUBMITTING` rows are intentionally not treated as disposable, because a send may already have left the device.


21. **Owner-reviewed dismissal for unknown remote outcomes** — an unknown send with no returned remote task ID cannot be queried or canceled by NOUS, so silently expiring it would destroy the only local warning. The Connected Agents workspace now offers a deliberate owner acknowledgement and local-record dismissal only for `UNKNOWN_OUTCOME` / `INTERRUPTED_NEEDS_REVIEW` rows with no remote task ID. The warning explicitly states that dismissal does not cancel or verify remote work. Runtime owner-session and journal owner gates remain enforced, and the storage operation runs on Dispatchers.IO. The journal rejects dismissal for known remote tasks or other states. Added regression coverage proving a full 24-entry unresolved journal blocks new submissions until an owner-reviewed unknown row is dismissed, after which capacity is restored; added tests that known-task deletion is rejected and owner lock blocks dismissal. Compose UI test verifies the action is disabled until the acknowledgement checkbox is selected and invokes the local dismissal callback only after the owner click.

