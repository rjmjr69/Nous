# Build272 test report

**Target:** NOUS 1.10.226 / versionCode 272  
**Branch:** `feature/build272-owner-task-inbox`

## Source changes
- Runtime APIs expose owner-only job listing, queue, cancel and terminal removal.
- Existing AgentJobStore persists encrypted task goals and status metadata.
- Existing WorkManager worker remains review-only.
- Tasks screen adds queue form, request list, status, cancel/remove and Review in chat.
- MainActivity loads inbox records only for an unlocked owner session and clears them when guest/locked.

## Regression tests
- `queuedInboxItemCanBecomeReadyWithoutStartingExecution`
- `waitingInboxItemCanBecomeReadyWhenOwnerReturns`
- Existing AgentJobStore security/recovery tests retained.

## Required CI gates
- Python patcher syntax and source validator.
- Full and Lite Android builds/unit tests.
- CodeQL and Android Lint.
- APK metadata, hashes, and artifact packaging.
- Inspect the worker body to ensure no model or tool execution path was added.

## Current status
No completed authoritative Build272 run has been confirmed. Do not claim compilation, tests or APK success until the latest run completes.

## Device acceptance still required
- Add a task from the Tasks screen as owner.
- Confirm it appears after leaving/reopening the screen and after app restart.
- Confirm WorkManager wake changes only inbox status, not execution.
- Cancel a queued item; confirm it cannot later become ready.
- Use Review in chat; confirm it only places the text in the composer and does not auto-send.
- Confirm guest/locked state cannot read or mutate inbox entries.

## Release status
Debug validation only. No release signing, publishing, merge to main, or automatic background execution is authorized.
- Added `processRecoveryGuardRunsOnceAndRequiresReview`: stale ready work becomes NEEDS_REVIEW after process restart, and the guard does not reclassify a fresh queue item during the same process.

