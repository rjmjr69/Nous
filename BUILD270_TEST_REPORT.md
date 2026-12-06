# Build270 test report

**Target:** NOUS 1.10.224 / versionCode 270  
**Branch:** `feature/build270-agent-approval-timeout-recovery`

## Added regression coverage
- Approval callback timeout returns a blocked task.
- External write handler is not called after approval timeout.
- Parent cancellation during approval propagates and emits task-cancelled.
- Approval wait time is deducted from the overall task budget; an otherwise approved action is still blocked if the task budget expired before execution.
- Awaiting approval may transition to partial completion after earlier verified work.

## CI
- Run #1039 (run ID `47592074483`) passed the first Build270 patch and validator stages; it predates the final state-machine correction.
- Run #1040 was superseded/cancelled during refinement.
- Run #1041 (run ID `47592148850`) completed its full patch/build/test pipeline before the final task-budget regression was added; it is not the final verification.
- Run #1044 (run ID `47592323381`) was superseded/cancelled during CI guard refinement; it is not a complete build result.
- Run #1046 (run ID `47592380249`) correctly failed at the Dropbox guard because the guard matched its own literal self-test sample. The sample was changed to be assembled from string fragments so the self-test no longer matches the workflow text.
- Run #1048 (run ID `47592434761`) is the current authoritative run for the final source patch and corrected guard. Record its final conclusion and APK/test results after completion.

## Local validation limitation
A local Gradle test attempt could not download Gradle 9.3.1 because this execution environment cannot resolve `services.gradle.org`. This is not an application test failure; GitHub Actions is the authoritative build/test environment.

## Release status
Debug APK validation only. No release signing, publishing, merge to main, or device installation is authorized by this change.
