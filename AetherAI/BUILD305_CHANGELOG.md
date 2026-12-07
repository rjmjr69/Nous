# Build305 — Agent action idempotency journal foundation

**Version:** 1.10.292  
**Version code:** 305  
**Base:** Build304 mainline integration

## Engineering changes

- Adds metadata-only action identity with a canonical host-generated UUID.
- Binds request identity to the validated argument digest and complete app-owned authorization-envelope digest.
- Defines explicit PREPARED, DISPATCH_STARTED, CONFIRMED_SUCCEEDED, CONFIRMED_NOT_APPLIED and OUTCOME_UNKNOWN states.
- Adds duplicate/in-flight blocking, confirmed-success replay prevention, key/fingerprint mismatch rejection, owner-review handling for unknown outcomes and new-key policy after confirmed non-application.
- Adds an encrypted DataStore 1.3.0 journal using NOUS SecureKeyVault purpose-scoped Android-Keystore-backed AEAD.
- Supports durable atomic reservation, compare-and-set transition, lookup by key and latest task/step attempt.
- Bounds storage to 128 metadata records under noBackupFilesDir; unresolved DISPATCH_STARTED and OUTCOME_UNKNOWN records are never silently pruned.

## Tests and validation

- 10 idempotency policy tests and 7 encrypted journal/storage tests.
- The corrected pre-bump source head passed exact-head PR CI #1927, including Full/Lite tests, Android Lint and Full/Lite debug APK assembly.
- Build305 version metadata and documentation reconciliation are new changes; fresh exact-head CI is required.

## Security boundary

The journal is not yet wired into AgentToolRegistry dispatch. Build305 does not yet guarantee at-most-once side effects. No automatic retry, auto-resume, new external-write capability, release signing or distribution is enabled. Registry integration and process-death tests are the next engineering gate; physical-device acceptance remains outstanding.
