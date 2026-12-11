# Build328 — Encrypted agent journal corruption fail-closed

**Version:** 1.10.315  
**Version code:** 328  
**Base:** Build321 Android process-death recovery branch

## Security finding

The encrypted journal serializer already failed closed on decryption and parse errors, but reported these as generic IOException. DataStore distinguishes format corruption through CorruptionException and its default ReThrowCorruptionHandler. A future recovery configuration must never replace an unreadable action journal with an empty snapshot: doing so could erase an unresolved DISPATCH_STARTED record and make an external side effect eligible for replay.

## Implemented

- Classifies empty persisted journal data, ciphertext/decryption failure, malformed decrypted payload, unsupported schema and oversized journal bytes as CorruptionException.
- Leaves ordinary stream I/O failures as IOException rather than misclassifying transient read errors.
- Preserves fail-closed behavior: no ReplaceFileCorruptionHandler, automatic reset, retry, replay or journal deletion.
- Adds four regression tests: tampered ciphertext through DataStore with original-byte preservation, malformed payload, unsupported schema and empty existing stream. Tests require CorruptionException in the failure chain.
- Keeps the journal metadata-only and encrypted with existing SecureKeyVault/Tink AEAD.

## Validation

- Fresh exact-head Full/Lite unit tests, Android Lint and Full/Lite debug APK assembly pending.
- No Build328 green result or APK is claimed until exact-head CI completes.
- Build321 host process-death validation remains a separate gate; it must prove a different process PID after force-stop/restart and a side-effect counter of exactly one.

## Safety boundary

No new tool, provider, permission, network access, paid behavior, background execution, automatic retry, auto-resume or external-write capability. Corrupt or unreadable journal state remains blocked for owner review; it is never replaced with an empty journal automatically.

## Research

- Android DataStore corruption handling: https://developer.android.com/topic/libraries/architecture/datastore
- CorruptionHandler default rethrow behavior: https://developer.android.com/reference/kotlin/androidx/datastore/core/CorruptionHandler
- CorruptionException API: https://developer.android.com/reference/androidx/datastore/core/CorruptionException
- DataStore Serializer source contract: https://android.googlesource.com/platform/frameworks/support/+/41416c01637437db951686423b8ceac0a462b82e/datastore/datastore-core/src/main/java/androidx/datastore/core/Serializer.kt
