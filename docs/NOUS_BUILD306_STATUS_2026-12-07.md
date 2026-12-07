# NOUS Build306 status — December 7, 2026

## Candidate

- Branch: security/build306-agent-dispatch-idempotency-enforcement
- Base: Build305 PR #54 branch security/build305-agent-action-idempotency-contract
- Version: 1.10.293 / versionCode 306
- Planned PR: #55 (draft; create after initial source review)
- Build305 journal foundation is still validating separately on PR #54.

## Implemented in this branch

- Production AgentToolRegistry receives the encrypted DataStore idempotency journal from NousAgentToolRuntime.
- Consequential actions fail closed when no durable journal is available.
- Before a handler runs, the registry checks the latest attempt for the same task/step and rejects mismatched tool/fingerprint, already succeeded, in-flight and unknown outcomes.
- A stale PREPARED record can be safely marked CONFIRMED_NOT_APPLIED because the handler cannot run until DISPATCH_STARTED has been durably written.
- The journal reserve operation now atomically permits only one unresolved action per task/step, even when racing callers use different UUIDs.
- Registry writes PREPARED, then durable DISPATCH_STARTED before invoking the handler.
- Owner session, guest mode, registration, capabilities and paid-use authorization are checked again immediately before handler entry.
- A pre-handler authorization change is recorded as CONFIRMED_NOT_APPLIED.
- Handler cancellation, exception or non-success result is conservatively OUTCOME_UNKNOWN.
- AgentTaskExecutor calls CONFIRMED_SUCCEEDED only after its independent result verifier succeeds.
- Verification timeout, cancellation, task-budget expiration or failed verification leaves the action unknown and blocks replay.
- DataStoreFactory usage migrated to DataStore 1.3.0 DataStore.Builder with application-scoped Dispatchers.IO + SupervisorJob context.
- Added test-only in-memory journal fixture; production runtime always injects encrypted DataStore.

## Tests added/updated

- Distinct UUID concurrent reservation for one task/step: one winner.
- Handler sees DISPATCH_STARTED before invocation.
- Result verifier sees DISPATCH_STARTED and success is persisted only after verification.
- Failed independent verification produces OUTCOME_UNKNOWN and a new approved attempt is blocked.
- Concurrent approved dispatches for one task/step invoke the handler once.
- DataStore journal tests now use DataStore.Builder.

## Explicit limitations

- No server-side idempotency guarantee is created for remote providers that do not support idempotency keys.
- OUTCOME_UNKNOWN remains owner-review-only; no automatic retry or auto-resume.
- The current action journal does not persist outputs or credentials.
- Physical-device owner/guest transition testing remains outstanding.
- No new tool definitions, permissions, background execution, paid-provider authorization, release signing or distribution.

## Validation

- Initial push #1951 and PR #1952 failed at Kotlin test compilation because the concurrency test called async without an explicit coroutineScope. Corrected in commit 4b9ef813a857f82d60941af5f926b86060719c03. Fresh exact-head Full/Lite tests, Android Lint and debug APK assembly are pending; earlier failed runs are not counted as passes.
- Build305 base PR #54 is still under exact-head CI #1938; do not merge this branch before Build305 validation and integration.
- Build306 must remain draft until exact-head CI passes and the full diff is reviewed.

## Research

- DataStore 1.3.0 stable release notes and recommendation to use DataStore.Builder with an application-scoped CoroutineContext containing a Job: https://developer.android.com/jetpack/androidx/releases/datastore
- DataStore.Builder API: https://developer.android.com/reference/androidx/datastore/core/DataStore.Builder
- DataStore updateData atomic and durable semantics: https://developer.android.com/reference/androidx/datastore/core/DataStore
- IETF Idempotency-Key Internet-Draft -09: https://datatracker.ietf.org/doc/html/draft-ietf-httpapi-idempotency-key-header-09
