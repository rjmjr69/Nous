# NOUS Build305 status — December 6, 2026

## Current candidate

- PR: https://github.com/rjmjr69/Nous/pull/54
- Branch: security/build305-agent-action-idempotency-contract
- Base: PR #52 combined Build304 candidate, head 6f99fbe6f4f51a60aec7228a58025d062ca3a9a0
- Initial branch head: 47d5b53a9f0d1ea1d45fa29db775c2506335cbc4
- Version/build metadata remains inherited from Build304; no Build305 APK is claimed until CI completes.

## Implemented

- Metadata-only action idempotency record with canonical UUID.
- SHA-256 fingerprint binds arguments digest and full authorization-envelope digest.
- Explicit lifecycle: PREPARED, DISPATCH_STARTED, CONFIRMED_SUCCEEDED, CONFIRMED_NOT_APPLIED, OUTCOME_UNKNOWN.
- Policy decisions for new reservation, one-time dispatch, concurrent duplicate blocking, confirmed-success replay prevention, uncertain outcome review, new-key retry and key/fingerprint mismatch.
- Terminal-state transition restrictions.
- Journal interface requiring atomic durable compare-and-set.
- Unit tests for each decision and fingerprint binding.
- Detailed spec: NOUS_AGENT_ACTION_IDEMPOTENCY_SPEC_2026-12-06.md.

## Not yet implemented

- No production journal storage adapter.
- No integration into AgentToolRegistry or AgentTaskExecutor dispatch.
- No crash-safe at-most-once guarantee yet.
- No automatic retry/resume or external-write expansion.
- No physical-device acceptance.

## Validation

- PR #54 exact-head CI: pending/not yet observed at the last check.
- Combined Build304 PR #52 exact head passed push run #1861 and PR run #1862.
- PR #50 latest head passed exact-head PR run #1874.
- Main remains Build285. All candidate PRs remain draft/unmerged; no release signing or distribution.

## Next engineering steps

1. Select encrypted transactional journal storage: evaluate DataStore for small whole-state updates versus Room for indexed records and transactional compare-and-set.
2. Implement atomic reserve, mark-dispatch-started, complete and lookup.
3. Add concurrency tests proving only one reservation wins.
4. Add process-death tests at each state boundary; any crash after dispatch-started becomes OUTCOME_UNKNOWN.
5. Integrate with registry so every consequential dispatch reserves and persists DISPATCH_STARTED before handler invocation.
6. Ensure timeouts/cancellation after dispatch do not become safe-to-retry failures.
7. Keep owner approval single-use and fresh; never reuse a previous grant for a new attempt.
8. Run Full/Lite tests, Lint and both debug APK builds; keep PR draft pending owner review.

## Research

- Android DataStore: https://developer.android.com/reference/androidx/datastore/core/DataStore
- Android SharedPreferences: https://developer.android.com/reference/android/content/SharedPreferences
- IETF Idempotency-Key Internet-Draft -09: https://datatracker.ietf.org/doc/html/draft-ietf-httpapi-idempotency-key-header-09
