# Build270 test report

**Target:** NOUS 1.10.224 / versionCode 270  
**Branch:** `feature/build270-agent-approval-timeout-recovery`

## Added regression coverage
- Approval callback timeout returns a blocked task.
- External write handler is not called after approval timeout.
- Parent cancellation during approval propagates and emits task-cancelled.
- Awaiting approval may transition to partial completion after earlier verified work.

## CI
- Run #1039 (run ID `47592074483`) passed the first Build270 patch and validator stages; it predates the final state-machine correction.
- Run #1040 was superseded/cancelled during refinement.
- Run #1041 (run ID `47592148850`) is the authoritative validation run for the final source patch. Its final conclusion and APK/test results must be recorded after completion.

## Local validation limitation
A local Gradle test attempt could not download Gradle 9.3.1 because this execution environment cannot resolve `services.gradle.org`. This is not an application test failure; GitHub Actions is the authoritative build/test environment.

## Release status
Debug APK validation only. No release signing, publishing, merge to main, or device installation is authorized by this change.
