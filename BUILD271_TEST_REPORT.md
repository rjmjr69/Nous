# Build271 test report

**Target:** NOUS 1.10.225 / versionCode 271  
**Branch:** `feature/build271-semantic-tool-loop-guard`

## Required checks
- Python patcher syntax check.
- Build271 source validator.
- Full Android debug build and unit tests.
- Lite Android debug build and unit tests.
- CodeQL.
- Android Lint.
- APK metadata, SHA-256, and artifact packaging.

## Regression tests
1. `semanticallyDuplicateCallsInSameBatchAreBlockedBeforeAnyHandlerRuns`
2. `semanticallyDuplicateCallAcrossRoundsIsBlockedBeforeSecondExecution`

Expected: duplicate requests stop before repeated handler execution; no raw arguments are persisted by the detector.

## CI status
A final authoritative run has not yet been confirmed. Do not claim Build271 compiles or passes until the latest run completes and its test XML, CodeQL, lint and artifact outputs are inspected.

## Release status
Debug validation only. No release signing, publishing, merge to main, or device installation is authorized.
