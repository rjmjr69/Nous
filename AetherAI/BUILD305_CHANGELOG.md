# Build305 — Agent action idempotency journal foundation

**Version:** 1.10.292  
**Version code:** 305  
**Merged:** December 7, 2026

## Engineering changes

- Metadata-only action identity with canonical host-generated UUID.
- SHA-256 fingerprint binds validated argument digest and complete app-owned authorization-envelope digest.
- Explicit PREPARED, DISPATCH_STARTED, CONFIRMED_SUCCEEDED, CONFIRMED_NOT_APPLIED and OUTCOME_UNKNOWN lifecycle.
- Duplicate/in-flight blocking, confirmed-success replay prevention, key/fingerprint mismatch rejection, owner-review handling for unknown outcomes and new-key policy after confirmed non-application.
- Encrypted Jetpack DataStore 1.3.0 journal using NOUS SecureKeyVault purpose-scoped Android-Keystore-backed AEAD.
- Durable atomic reserve, compare-and-set transition, lookup by key and latest attempt by task/step.
- Bounded 128-record journal under noBackupFilesDir; unresolved DISPATCH_STARTED and OUTCOME_UNKNOWN records are never silently pruned.

## Tests and validation

- 10 policy tests and 7 journal/storage tests.
- VersionCode-305 exact-head PR CI #1938 passed Full/Lite tests, Android Lint, Full/Lite debug APK assembly, metadata, source archive, diagnostics and artifact uploads.
- Merged in PR #54 with merge commit 3a0ebf814a9b633072a39132e47e5adbdfaa4eda.

## Security boundary

The journal foundation is now in main. Build305 alone did not wire it into AgentToolRegistry dispatch; Build306 PR #55 adds that enforcement separately. No automatic retry, auto-resume or new external-write capability is enabled. No release signing or distribution is included.
