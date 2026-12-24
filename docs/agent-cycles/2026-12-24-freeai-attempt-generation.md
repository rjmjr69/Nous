# FreeAI authorization attempt isolation — 2026-12-24

## Problem

The FreeAI provider settings flow holds its connection job and UI state in Compose state. Cancellation or provider-settings disposal cancels the current job, but the coroutine's `finally` block previously cleared `freeAiConnecting` and `freeAiUserCode` unconditionally. A user can cancel attempt A and begin attempt B before A has fully unwound; A's late completion can then clear B's progress state. The same stale coroutine must never publish an approval code, error banner, or credential after it has lost ownership.

## Change

- Added `AuthorizationAttemptGeneration`, a small thread-safe generation token.
- Each new authorization receives a unique current generation.
- Explicit cancellation and provider-settings disposal invalidate the current generation before cancelling the coroutine.
- The coroutine checks that its captured generation is still current before publishing the approval code, saving the credential, mutating provider state, reporting an error, or clearing UI/job state.
- A stale coroutine cannot clear a newer attempt's UI or job reference.

## Regression coverage

`AuthorizationAttemptGenerationTest` covers:
- starting attempt B invalidates attempt A;
- cancellation invalidates the current attempt;
- invalidated attempt IDs never become current again.

## Validation status

- Source and test changes committed on `fix/freeai-auth-attempt-generation-20261224`.
- Stacked on PR #280 at parent SHA `27ba37f497d421c52cd449508c1f90abc75b8c4f`.
- Exact-head Android Full/Lite CI, Docs hygiene, Agent Continuity and independent review: pending; do not claim tests passed until workflow results are observed.
- This change is a selective provider-reliability repair; it does not authorize merging the broader PR #280 or merging directly to main.

## Safety

No credentials are logged or added to source. No paid provider fallback, signing, release, repository settings, main branch, or installed Build380 state is changed.
