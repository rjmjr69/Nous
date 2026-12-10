# NOUS Build310 status — December 10, 2026

## Candidate

- Branch: `feature/build310-agent-crash-recovery-tests`
- Base: Build309 exact-head source `5c350606484044cdaf8698128b8a95e57e0c7a9b`
- Version: 1.10.297 / versionCode 310.
- Draft PR #60: https://github.com/rjmjr69/Nous/pull/60.

## Implemented in source

- Added cancellation test while a consequential handler is suspended. The test asserts DISPATCH_STARTED before handler entry, OUTCOME_UNKNOWN after cancellation, and no second handler invocation after fresh approval.
- Added cancellation test while independent verification is suspended after handler success. The test asserts DISPATCH_STARTED is retained until verification, cancellation becomes OUTCOME_UNKNOWN, and a fresh approved replay is rejected.
- Added DataStore-backed restart simulation. First registry returns from handler but stops before independent verification/confirmation; a new DataStore instance and registry reopen the same journal and block replay while exposing the unresolved record for owner review.
- Bumped version to 1.10.297 / code 310.
- Added Build310 push and PR base branch filters to committed-source CI.
- Added `AetherAI/BUILD310_CHANGELOG.md`.

## Research conclusion

Android documents that cached application processes can be killed at any time and Activity.onDestroy is not guaranteed. Therefore, recovery cannot depend on cleanup callbacks; DISPATCH_STARTED must be durably written before the external side effect. Android DataStore updateData is an atomic serialized read-modify-write operation that completes after durable persistence.

References:
- https://developer.android.com/guide/components/activities/process-lifecycle
- https://developer.android.com/topic/libraries/architecture/saving-states
- https://developer.android.com/reference/kotlin/androidx/datastore/core/DataStore.html
- https://developer.android.com/jetpack/androidx/releases/datastore

## Validation

- Build309 exact-head push CI #1993 passed all workflow steps.
- Build309 exact-head PR CI #1994 passed all workflow steps.
- Build310 exact-head push CI #1999 and PR CI #2000 are in progress. Earlier push #1998 was cancelled after newer branch commits and is not counted.
- This candidate simulates process recreation through a new DataStore instance and registry; it does not claim an instrumented Android process-kill test.
- No merge, release signing or distribution.
