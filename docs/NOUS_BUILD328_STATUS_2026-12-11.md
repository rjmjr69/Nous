# NOUS Build328 status — December 11, 2026

## Candidate

- PR: https://github.com/rjmjr69/Nous/pull/81
- Branch: security/build328-agent-journal-corruption-fail-closed
- Base: security/build321-android-process-death-recovery-test / PR #74
- Code-bearing commit validated: 3c0a26447d084dcac4786d696bf542d04cef73ec
- Version: 1.10.315 / versionCode 328
- PR remains draft/open; no merge, signing or release authorization.

## Implemented

- Empty persisted journal bytes, ciphertext/decryption failure, malformed decrypted payload, unsupported schema and oversized journal bytes classify as CorruptionException.
- Ordinary stream read failures remain IOException.
- DataStore's default ReThrowCorruptionHandler remains; no ReplaceFileCorruptionHandler or replacement with an empty journal.
- Four regression tests cover tampered ciphertext through DataStore with byte preservation, malformed payload, unsupported schema and empty input.
- The reason is safety-critical: an unreadable journal may contain DISPATCH_STARTED or OUTCOME_UNKNOWN; replacing it with an empty snapshot could make an attempted external action appear never attempted.

## Exact-head validation — PASSED

- Push workflow #2324: passed.
- PR workflow #2325: passed.
- Full unit tests: 668 passed, 0 failed.
- Lite unit tests: 668 passed, 0 failed.
- Android Lint: passed.
- Full and Lite debug APK assembly: passed.
- All four new corruption tests passed in both variants.
- Artifacts and reports: https://github.com/rjmjr69/Nous/actions/runs/48719742348

### Debug APK metadata

- Full: 49,423,084 bytes; SHA-256 2d1fd426cbfb812e11ff796caf063a6cef51b9b5dfb2a58767f42c19ca34bab6
- Lite: 26,593,098 bytes; SHA-256 06e00364e7f3e5b9d73a7d886cbe70569d6b2d934724c6bbb22ac8e7e5a4a1a1

These are debug artifacts, not release-signed APKs.

## Other active validation

- Build321 host push #53 failed before test execution because API35 Google APIs x86_64 never booted under TCG. Workflow now uses API31 AOSP x86_64, 320x480, 2GB and two virtual cores. New host push #57 and host PR #58 are running; regular Android PR #2330 is pending. No actual process-death pass is claimed.
- Build322 PR #75 run #2244 passed.
- Build323 PR #76 run #2245 passed.
- Build324 PR #77 run #2268 passed.
- Build325 PR #78 run #2291 passed.
- Build326 PR #79 run #2289 passed.
- Build327 PR #80 corrected the synthetic viewport assertion; exact-head push #2328 and PR #2329 are running.

## Safety

No new production tools, providers, permissions, network behavior, paid usage, automatic retry, auto-resume, background execution or external-write capability. No merge, release signing or distribution.

## Research

- DataStore corruption handling: https://developer.android.com/topic/libraries/architecture/datastore
- CorruptionHandler: https://developer.android.com/reference/kotlin/androidx/datastore/core/CorruptionHandler
- CorruptionException: https://developer.android.com/reference/androidx/datastore/core/CorruptionException
