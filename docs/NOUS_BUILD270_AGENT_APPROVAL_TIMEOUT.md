# Build270 — Bounded owner approval waits and cancellation-safe task execution

**Branch:** `feature/build270-agent-approval-timeout-recovery`  
**Target:** NOUS 1.10.224 / versionCode 270  
**State:** Verified — GitHub Actions run #1048 passed end-to-end.  
**Base:** Dropbox recovery / permanent backup policy branch.

## Problem found in Build269 source review

The agent executor already bounded total task duration and individual tool execution. However, an owner approval callback was awaited without its own timeout. A provider or approval surface that never completed could leave a task waiting indefinitely. Also, the task-wide remaining-time value was calculated before the approval wait and reused afterward, so approval time was not deducted from the next tool's execution allowance.

Timeout handling also needed to distinguish an internal timeout from cancellation of the parent task. Without checking the parent coroutine's active state, a timeout catch can risk treating a caller cancellation as an ordinary timeout.

## Build270 implementation

- Add a configurable approval wait limit (default 120 seconds; allowed range 100 ms–5 minutes).
- Bound approval wait by both the approval timeout and the task's remaining overall time.
- Recalculate task time remaining after approval before starting the tool.
- On approval timeout, block the step with an explicit no-action-executed reason. Do not invoke the external tool handler.
- On a timeout catch, call `currentCoroutineContext().ensureActive()` so parent cancellation is still propagated rather than swallowed.
- Add regression tests for approval timeout/no external side effect and parent cancellation during approval.
- Preserve the existing exact-call approval grant, owner session, task intent lock, verified-result requirements, and encrypted checkpoint rules.

## Safety properties

- No approval is interpreted as approval.
- No external write executes after an approval timeout.
- Parent cancellation remains cancellation and propagates to the caller.
- Task-wide time budget includes time spent waiting for approval.
- No credentials, approval grants, or tool arguments are added to checkpoints.

## Validation

- Patch script is designed to be idempotent and refuses unexpected source shapes.
- Dedicated validator checks the timeout, cancellation, regression-test, and version-stamp invariants.
- GitHub Actions run #1039 compiles and executes Full/Lite unit tests, CodeQL, packaging, and debug APK generation.
- Local Gradle test attempt could not resolve Gradle distribution because this environment has no external network; GitHub Actions is the authoritative build/test environment.

## Next steps

1. Confirm run #1039 passes all validators and Full/Lite builds/tests.
2. Review diagnostics and test report; address any failures on this branch only.
3. Archive the new build artifacts through the connected Dropbox workflow and independently verify exact paths/sizes.
4. Keep the Dropbox recovery branch and Build270 feature branch isolated; do not merge to main without owner approval.

## Additional review finding — partial progress while awaiting approval
A deeper state-machine review found that an approval wait after one or more verified steps could return a partial result while the state machine did not permit the `AWAITING_APPROVAL → PARTIALLY_COMPLETED` transition. That could prevent the encrypted checkpoint recorder from persisting the correct terminal state. Build270 now permits this exact transition and adds a focused state-machine regression test. No broader transition permissions were added.

## CI run history
- Run #1039 (run ID `47592074483`) passed the first Build270 patch and validator stages, but it predates the final state-machine correction.
- Run #1040 was superseded/cancelled when the patch was refined.
- Run #1041 (latest run ID `47592148850`) validates the final patch and regression test, followed by the full build/test pipeline.

## Kotlin coroutine semantics cross-check
The implementation follows the official kotlinx.coroutines guidance: `withTimeout` cancels its child with `TimeoutCancellationException`, while cancellation is cooperative; `currentCoroutineContext().ensureActive()` rethrows the current parent cancellation cause instead of swallowing it as an ordinary timeout. This was checked against the Kotlin API documentation:
- https://kotlinlang.org/api/kotlinx.coroutines/kotlinx-coroutines-core/kotlinx.coroutines/with-timeout.html
- https://kotlinlang.org/api/kotlinx.coroutines/kotlinx-coroutines-core/kotlinx.coroutines/ensure-active.html
## Final verification — December 6, 2026
- Run #1048 passed all patchers and validators, Full/Lite Android builds and unit tests, CodeQL, advisory Android Lint, and artifact packaging.
- Full: 87 suites / 478 tests; zero failures/errors/skips.
- Lite: 87 suites / 478 tests; zero failures/errors/skips.
- Dropbox independently verified all four Build270 artifact uploads.
- Build270 is a verified debug-build milestone. Physical-device acceptance, release signing and production publishing remain separate.

