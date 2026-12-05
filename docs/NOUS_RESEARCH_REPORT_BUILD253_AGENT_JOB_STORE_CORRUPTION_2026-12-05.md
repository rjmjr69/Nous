# Build253 Research Report — Encrypted Agent Job Store Corruption Guard

**Date:** 2026-12-05  
**Branch:** `feature/build253-agent-job-store-corruption-guard`  
**Base:** Build252 OpenRouter error-body parser branch  
**Target:** NOUS 1.10.207 / versionCode 253  
**CI:** patch/validator integration committed; workflow result pending.

## Research question

If the encrypted durable agent-job store cannot be authenticated or its decrypted payload fails validation, can NOUS safely report the failure without silently resetting, overwriting or losing the original ciphertext?

## Source audit

Build224 introduced an encrypted, bounded `AgentJobStore`; Build225 corrected capacity behavior so active/queued records are not silently evicted. The store reads a single encrypted SharedPreferences value, decrypts it, parses JSON and validates every record. On any failure, exceptions previously escaped directly from `read()`.

Because all store mutations call `read()` before writing, the existing behavior already failed before an enqueue could overwrite unreadable state. However, that safety property was implicit and untested. A decryption/authentication error could also escape from the WorkManager wake worker instead of being translated into a deterministic terminal worker result.

## Research basis

- Android Keystore documentation explains that key material is non-exportable and that key use may fail due to key/system state. The app must not assume every decryption error means the ciphertext can be discarded: https://developer.android.com/privacy-and-security/keystore
- Tink's Android Keystore integration distinguishes invalid ciphertext/authentication failures from potentially transient Keystore/provider failures; its source notes that invalid ciphertext (including a bad authentication tag) is not made valid by retrying: https://github.com/tink-crypto/tink-java/blob/main/src/main/java/com/google/crypto/tink/integration/android/AndroidKeystore.java
- Android's KeyStoreException API exposes retry-policy information for supported platform errors. NOUS currently uses a higher-level cipher interface, so Build253 does not attempt to infer platform retryability from generic exceptions: https://developer.android.com/reference/android/security/KeyStoreException
- Android security guidance recommends authenticated encryption for local sensitive data: https://support.google.com/faqs/answer/9450925

## Build253 implementation

1. Adds a typed `AgentJobStoreReadException` for decrypt, parse, size and record-validation failures.
2. Wraps the read/validation path with an explicit preservation message.
3. Leaves the encrypted SharedPreferences value untouched on failure.
4. Because all mutations read first, enqueue/transition/delete cannot overwrite unreadable data.
5. Makes the WorkManager wake worker return a deterministic failure state when the store is unreadable; it does not reset, delete or retry a non-actionable corrupt record.
6. Adds regression tests for an authentication/decryption failure and malformed decrypted JSON, asserting the exact original ciphertext remains unchanged even after an attempted enqueue.

## Security and recovery boundaries

- The implementation does not attempt to repair ciphertext or generate a new encryption key.
- It does not silently drop records, reset SharedPreferences, or overwrite data with an empty list.
- It does not persist exception messages, raw ciphertext or secrets in the job record.
- A future owner-facing Tasks integration should surface the typed store-unavailable condition with an explicit recovery/export path. Build253 does not modify production GUI.
- Generic exception wrapping deliberately avoids claiming that every KeyStore error is permanently unrecoverable. A future platform-aware retry classifier must use documented exception types/codes and bounded retries, not message-string guesses.

## Evidence classification

- **Verified source fact:** Build224/225 store decrypts a single bounded ciphertext, validates records, and writes only after reading current state.
- **Verified source fact:** prior tests covered encryption round-trip and job capacity but not corrupted ciphertext preservation.
- **Verified platform fact:** authenticated decryption rejects tampered ciphertext; Android Keystore and Tink distinguish some invalid-ciphertext failures from potentially transient provider errors.
- **Inference:** explicit typed failure and a preservation regression test make the no-overwrite guarantee reviewable and reduce risk of future “clear and retry” fixes.
- **Not yet verified:** Build253 patch, validator, Kotlin tests, Full/Lite APK, CodeQL, lint and artifacts.

## Verification gates

1. Build251 and Build252 patch/validator stages remain green.
2. Build253 patch and source validator pass.
3. Corrupt-ciphertext and malformed-payload tests pass and assert original bytes remain.
4. Existing capacity, encryption, recovery and WorkManager tests remain green.
5. Full/Lite APK build/tests, CodeQL, lint and artifact metadata pass.
6. Physical-device acceptance remains separate.

## Repository evidence

- `ci/build225/AgentJobStore.kt`: encrypted job store and wake worker.
- `ci/build225/AgentJobStoreTest.kt`: baseline regression suite.
- `ci/patch_build253_agent_job_store_corruption_guard.py`: generated source patch.
- `ci/validate_build253_agent_job_store_corruption_guard.py`: source validator.
- Build252 quota parsing remains a separate branch/workstream.

## Limits

The unit tests use deterministic fake cipher implementations. They do not simulate hardware-backed Android Keystore invalidation, Tink keyset corruption or process-death timing on a physical device. No user data or production credentials are accessed.
