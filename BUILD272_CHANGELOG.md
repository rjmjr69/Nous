# Build272 — Owner-controlled encrypted task inbox

**Target:** NOUS 1.10.226 / versionCode 272  
**Branch:** `feature/build272-owner-task-inbox`  
**State:** Implementation and dedicated CI validator wired; build verification pending.

## User-facing capability
- Adds a task-inbox composer to the existing Tasks screen.
- Saves owner-entered requests in the existing encrypted AgentJobStore.
- Schedules the existing WorkManager wake worker using unique work.
- Shows queue status and safe summary.
- Allows the owner to cancel eligible queued/review items, remove terminal records, or put a selected goal back into chat for review.

## Security and execution boundaries
- Queueing is not approval and does not execute a model or tool.
- WorkManager is only a wake-up mechanism. The worker changes queue status to READY_FOR_OWNER or WAITING_FOR_OWNER and never invokes a model or tool.
- The inbox and its mutations are owner-session-only and unavailable in guest mode.
- Job goals remain encrypted at rest using the existing SecureKeyVault/Tink data cipher.
- Process interruption requires review; no task is automatically resumed.
- No external write, destructive, or financial capability is enabled.
- No new provider permission, paid route, or background foreground-service requirement is introduced.

## Regression coverage
- A queued inbox record can transition to READY_FOR_OWNER without incrementing execution attempts.
- A WAITING_FOR_OWNER record can transition to READY_FOR_OWNER when the owner returns, without execution attempts.
- Existing AgentJobStore encryption, corrupt-store preservation, bounded retention, capacity and process-death tests remain in the suite.

## Validation
See `BUILD272_TEST_REPORT.md` and the latest GitHub Actions run. Physical-device and owner-session acceptance remain required after CI.
- Adds a process-scoped recovery guard for the encrypted job store. On first owner inbox access after process start, stale READY/RUNNING work is converted to NEEDS_REVIEW; recovery is not repeated during the same process.

