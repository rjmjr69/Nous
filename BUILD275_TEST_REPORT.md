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
