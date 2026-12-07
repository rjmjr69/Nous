# NOUS Build305 status — December 7, 2026

## Candidate and mainline position

- PR: https://github.com/rjmjr69/Nous/pull/54
- Branch: security/build305-agent-action-idempotency-contract
- Build version: 1.10.292 / versionCode 305
- Mainline now includes merged PR #46 (Build303 integration), #47 (OpenRouter Fastest routing), #49 (actual OpenRouter provider attribution), #50 (credential-safe Pollinations HTTP) and #52 (Build304 owner-session privacy + verified-step checkpoints).
- PR #52 merge commit: 9b8a8a626ed796d7e24759a86007b785734a3099.
- Build305 must be retargeted to main and freshly validated against the integrated tree.

## Implemented

- Metadata-only action idempotency record with canonical host-generated UUID.
- SHA-256 fingerprint binds validated argument digest and complete app-owned authorization-envelope digest.
- Explicit PREPARED, DISPATCH_STARTED, CONFIRMED_SUCCEEDED, CONFIRMED_NOT_APPLIED and OUTCOME_UNKNOWN lifecycle.
- Policy for reservation, one-time dispatch, concurrent duplicate blocking, confirmed-success replay prevention, unknown-outcome owner review, new-key retry after confirmed non-application and key/fingerprint mismatch.
- Encrypted Jetpack DataStore 1.3.0 journal using NOUS SecureKeyVault purpose-scoped Android-Keystore-backed AEAD.
- Atomic durable reserve, compare-and-set transition, lookup by key and latest attempt by task/step.
- Bounded 128-record journal under noBackupFilesDir; unresolved DISPATCH_STARTED and OUTCOME_UNKNOWN records are never silently pruned.
- Ten policy tests and seven journal/storage tests.
- Corrected spec and agent execution design now distinguish the implemented journal from the still-missing dispatch integration.

## Not yet implemented — explicit gate

- AgentToolRegistry / AgentTaskExecutor dispatch integration.
- Durable PREPARED → DISPATCH_STARTED boundary before handler invocation.
- Registry-level duplicate/concurrency tests and process-death crash injection.
- Crash-safe at-most-once side-effect guarantee.
- Automatic retries, automatic resume or new external-write capability.
- Physical-device acceptance.

The journal foundation does not itself guarantee at-most-once external side effects. No consequential handler is allowed to rely on this journal until the dispatch boundary is integrated and tested.

## Validation

- Pre-version-bump code head 5c0c6267c4de1241b7b6d02dc9ce945fd996a40a passed exact-head PR CI #1927: Full/Lite tests, Android Lint, Full/Lite debug APK assembly, metadata, source archive, diagnostics and artifact uploads.
- The Build305 version bump to 1.10.292 / code 305 and documentation reconciliation are newer changes; fresh exact-head push and PR CI are required.
- PR #52 Build304 passed exact-head push #1895 and PR #1896 before merge.
- PR #46, #47, #49 and #50 each passed their exact-head validation before merge.
- No release signing or distribution.

## Next engineering steps

1. Retarget PR #54 to main now that PR #52 is merged; inspect changed-file diff to ensure only Build305 files remain.
2. Run fresh Full/Lite tests, Android Lint and debug APK assembly on versionCode 305.
3. Migrate the DataStore 1.3.0 implementation from DataStoreFactory to the recommended DataStore.Builder API with an application-scoped CoroutineContext containing a Job; add builder-backed persistence tests.
4. Integrate the journal into AgentToolRegistry, persist DISPATCH_STARTED before side effects, recheck fresh owner authorization, and resolve the latest task/step attempt before creating another.
5. Add process-death and concurrent-dispatch tests; classify uncertain outcomes as OUTCOME_UNKNOWN and require owner review.
6. Keep PR draft until all exact-head CI passes; do not authorize release signing or distribution.

## Research

- Android DataStore 1.3.0 stable release notes: https://developer.android.com/jetpack/androidx/releases/datastore
- DataStore updateData ACID and durable atomic semantics: https://developer.android.com/reference/androidx/datastore/core/DataStore
- DataStore.Builder 1.3.0 API: https://developer.android.com/reference/androidx/datastore/core/DataStore.Builder
- IETF Idempotency-Key Internet-Draft -09: https://datatracker.ietf.org/doc/html/draft-ietf-httpapi-idempotency-key-header-09
