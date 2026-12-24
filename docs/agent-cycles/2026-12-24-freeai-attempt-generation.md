# FreeAI authorization attempt isolation — 2026-12-24

## Problem
The FreeAI provider settings flow stores its connection job and UI state in Compose state. Cancellation or provider-settings disposal cancels the current job, but its coroutine's finally block previously cleared progress state unconditionally. If attempt A is cancelled and attempt B begins before A unwinds, A can clear B's UI state. A stale attempt must not publish an approval code, error banner, or credential after losing ownership.

## Change
- Add a thread-safe AuthorizationAttemptGeneration token.
- Each new attempt receives a unique current generation.
- Explicit cancellation and provider-settings disposal invalidate the generation before cancelling the coroutine.
- The coroutine checks its captured generation before publishing the approval code, persisting credentials, updating provider state, reporting errors, or clearing progress/job state.
- A stale coroutine cannot clear a newer attempt's UI or job reference.

## Regression coverage
AuthorizationAttemptGenerationTest covers replacement, cancellation, and invalidated generation IDs.

## Validation
- Branch: fix/freeai-auth-attempt-generation-build395-20261224.
- Parent: PR #210 exact head b981df741be7a544c9dcabe3ad1aa1430961b79e.
- Exact-head Android Full/Lite CI, Docs hygiene, Agent Continuity and independent review are pending until observed.
- No merge or device acceptance is claimed.

## Safety
No credentials are logged or added to source. No paid fallback, signing, release, repository settings, main branch, or installed Build380 state is changed.
