> **NOUS mainline checkpoint — December 7, 2026:** Build303 integration #46, OpenRouter routing #47, provider attribution #49, Pollinations HTTP security #50, Build304 owner privacy #52 and Build305 encrypted action journal #54 are merged. Main version 1.10.292 / code 305. Build306 PR #55 targets main at version 1.10.293 / code 306. Initial CI #1951/#1952 found a scope-less async test compile issue, fixed in commit 4b9ef813a857f82d60941af5f926b86060719c03; fresh push #1953 and PR #1954 are running. PR #48 prior CI #1950 passed; this documentation refresh requires fresh CI. No automatic retry or at-most-once remote guarantee is claimed.

# NOUS Build305 status — December 7, 2026

## Mainline and candidate

- PR #46 Build303 integration merged to main.
- PR #47 OpenRouter Fastest routing merged to main.
- PR #49 OpenRouter selected-provider attribution merged to main.
- PR #50 credential-safe Pollinations HTTP and diagnostics merged to main.
- PR #52 Build304 owner-session Work Center privacy and verified-step checkpoints merged to main.
- Build305 PR #54: https://github.com/rjmjr69/Nous/pull/54
- Branch: security/build305-agent-action-idempotency-contract
- Version: 1.10.292 / versionCode 305
- The PR is retargeted to main. Its 12 changed files are scoped to Build305 source, tests, changelog and documentation; it is 34 commits behind because other feature branches were merged after the Build305 branch was created.

## Implemented

- Metadata-only UUID action identity and SHA-256 fingerprint bound to validated arguments and the complete app-owned authorization envelope.
- PREPARED, DISPATCH_STARTED, CONFIRMED_SUCCEEDED, CONFIRMED_NOT_APPLIED and OUTCOME_UNKNOWN states.
- Duplicate/in-flight blocking, success replay prevention, mismatch rejection, owner-review policy for unknown outcomes and fresh-key rule after confirmed non-application.
- Encrypted Jetpack DataStore 1.3.0 journal using NOUS SecureKeyVault purpose-scoped Android-Keystore-backed AEAD.
- Atomic durable reserve, compare-and-set transition, lookup by key and latest attempt by task/step.
- Bounded 128-record store under noBackupFilesDir; unresolved dispatch-started and unknown-outcome records are never silently pruned.
- Ten policy tests and seven journal/storage tests.

## Not yet implemented

- AgentToolRegistry / AgentTaskExecutor dispatch integration.
- Durable DISPATCH_STARTED before the consequential handler can execute.
- Registry-level duplicate/concurrency tests and process-death crash injection.
- At-most-once side-effect guarantee.
- Automatic retries, auto-resume or new external-write capability.
- Physical-device acceptance.

The policy and journal are a foundation only. No consequential handler should rely on them until the dispatch boundary is integrated and tested. No automatic retry, external-write expansion, release signing or distribution is enabled.

## Validation

- Previous code head 5c0c6267c4de1241b7b6d02dc9ce945fd996a40a passed exact-head PR CI #1927.
- VersionCode 305 branch head 7ee833047f4f18e634abc5f6a3df8446308cfb95 is under exact-head PR CI #1938. Wait for this run before merging.
- Earlier combined Build304 PR #52 exact-head push #1895 and PR #1896 passed before merge.

## Next steps

1. Confirm CI #1938 on versionCode 305.
2. Migrate DataStoreFactory to DataStore.Builder 1.3.0 with application-scoped CoroutineContext/Job.
3. Integrate journal into AgentToolRegistry with durable DISPATCH_STARTED before handler invocation.
4. Recheck owner/guest session and fresh exact-action approval immediately before dispatch.
5. Classify process death, cancellation, timeout or uncertain remote result as OUTCOME_UNKNOWN unless authoritative evidence proves non-application.
6. Add crash-injection and registry-level concurrent duplicate tests.
7. Keep all unresolved outcomes owner-review-only; do not enable auto-retry or resume.

## Research sources

- https://developer.android.com/jetpack/androidx/releases/datastore
- https://developer.android.com/reference/androidx/datastore/core/DataStore
- https://developer.android.com/reference/androidx/datastore/core/DataStore.Builder
- https://datatracker.ietf.org/doc/html/draft-ietf-httpapi-idempotency-key-header-09
