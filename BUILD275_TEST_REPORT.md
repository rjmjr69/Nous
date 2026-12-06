# Build275 test report

**Target:** NOUS 1.10.228 / versionCode 275  
**Branch:** `feature/build275-approval-ttl-coordination`

## Expected CI gates
- Patch and validator syntax.
- Approval TTL invariant validator.
- Full/Lite Android compilation and unit tests.
- CodeQL and Android Lint.
- APK metadata, Lite JNI exclusion, packaging.

## Tests added
- `delayedOwnerConfirmationClampsGrantToRemainingEnvelopeLifetime`
- `delayedConfirmationWithLessThanOneSecondRemainingIsRejected`

## Acceptance
A green CI run verifies source compilation and JVM tests. Device-level approval UI acceptance is not in scope because this build does not implement or expose consequential actions.

## Verified result — run #1070
- Run ID: `47596668920`
- Full and Lite APK builds and unit tests completed successfully.
- Both Full and Lite `AgentApprovalGrantManagerTest` suites report 6 tests, 0 failures, 0 skipped.
- The new delayed-confirmation clamp and less-than-one-second rejection tests passed in both variants.
- CodeQL, Android Lint, APK metadata and artifact packaging completed; see the run's diagnostics artifact.
- Debug APKs: Full 48,889,001 bytes; Lite 26,075,119 bytes. These are debug outputs, not release download-size measurements.
