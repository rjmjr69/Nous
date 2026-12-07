# NOUS Build305 status — December 6, 2026

## Current candidate

- PR: https://github.com/rjmjr69/Nous/pull/54
- Branch: security/build305-agent-action-idempotency-contract
- Base: PR #52 combined Build304 candidate, initial base head 6f99fbe6f4f51a60aec7228a58025d062ca3a9a0
- Latest source correction commit: 4e502a1170a826da3f848ea535a0f57cc285bab3
- Version/build metadata remains inherited from Build304; no Build305 APK is claimed until exact-head CI completes.

## Implemented

- Metadata-only action idempotency record with canonical UUID.
- SHA-256 fingerprint binds validated argument digest and complete authorization-envelope digest.
- Explicit PREPARED, DISPATCH_STARTED, CONFIRMED_SUCCEEDED, CONFIRMED_NOT_APPLIED and OUTCOME_UNKNOWN states.
- Policy for reservation, one-time dispatch, concurrent duplicate blocking, confirmed-success replay prevention, unknown-outcome owner review, new-key retry after confirmed non-application and key/fingerprint mismatch.
- Jetpack DataStore 1.3.0 encrypted transactional journal adapter using NOUS SecureKeyVault purpose-scoped Android-Keystore-backed AEAD.
- Atomic durable reserve, compare-and-set transition, lookup by key and latest attempt by task/step.
- Bounded 128-record journal, noBackupFilesDir placement, bounded retention for PREPARED/terminal records; unresolved DISPATCH_STARTED and OUTCOME_UNKNOWN records are never silently pruned.
- 10 policy tests and 7 journal/storage tests cover state decisions, fingerprint binding, concurrent reservation, durable reopen after DISPATCH_STARTED, terminal transition rejection, fail-closed behavior and latest-attempt lookup.
- Research/spec: NOUS_AGENT_ACTION_IDEMPOTENCY_SPEC_2026-12-06.md.

## Not yet implemented

- AgentToolRegistry / AgentTaskExecutor dispatch integration.
- Durable PREPARED → DISPATCH_STARTED boundary before handler invocation.
- Crash-point instrumentation proving cancellation/process death after dispatch-started becomes OUTCOME_UNKNOWN.
- At-most-once side-effect guarantee; do not claim this yet.
- Automatic retries, automatic resume or new external-write capability.
- Physical-device acceptance.

## Validation

- Initial push run #1915: 624 tests, one failure. The failing test found that an invalid terminal-state transition threw IllegalArgumentException rather than returning false. Corrected in 4e502a1170a826da3f848ea535a0f57cc285bab3.
- PR run #1916 was cancelled after later source commits; not counted as a pass.
- Fresh exact-head push run #1921 is in progress; Full/Lite tests, Lint and APK assembly pending. PR run #1922 was cancelled after later branch updates and is not counted as a pass.
- Combined Build304 PR #52 passed exact-head push #1861 and PR #1862.
- PR #50 latest diagnostics/security head passed PR #1874.
- Main remains Build285. All candidate PRs remain draft/unmerged; no release signing or distribution.

## Next engineering steps

1. Confirm exact-head Full/Lite CI on commit 4e502a1170a826da3f848ea535a0f57cc285bab3.
2. Integrate the journal into AgentToolRegistry with host-generated action keys bound to task and step identity.
3. Consult latest task/step attempt before creating a new record; only permit a new key after authoritative CONFIRMED_NOT_APPLIED and fresh owner approval.
4. Require successful atomic reservation and persisted DISPATCH_STARTED before invoking any consequential handler.
5. Treat timeouts, cancellation and process death after dispatch-started as OUTCOME_UNKNOWN unless an authoritative lookup proves the action did not apply.
6. Recheck owner/guest session and fresh exact-action approval immediately before dispatch; grants are never reused for a new attempt.
7. Add process-death tests at each transition and a concurrent duplicate-dispatch test at the registry boundary.
8. Keep all unresolved outcomes owner-review-only; no automatic retry or resume.

## Research

- DataStore 1.3.0 release notes: https://developer.android.com/jetpack/androidx/releases/datastore
- DataStore atomic updateData: https://developer.android.com/reference/androidx/datastore/core/DataStore
- SharedPreferences limitations: https://developer.android.com/reference/android/content/SharedPreferences
- IETF Idempotency-Key Internet-Draft -09: https://datatracker.ietf.org/doc/html/draft-ietf-httpapi-idempotency-key-header-09
