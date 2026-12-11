# NOUS Build328 status — December 11, 2026

## Candidate

- Draft PR: https://github.com/rjmjr69/Nous/pull/81
- Branch: security/build328-agent-journal-corruption-fail-closed
- Base branch: security/build321-android-process-death-recovery-test
- Starting base head: 5b399ab8c2d31382e8312171244aebdfdb91344d
- Version: 1.10.315 / versionCode 328

## Implemented

- AgentActionJournalSerializer now classifies empty persisted bytes, encrypted-ciphertext/decryption failure, malformed plaintext, unsupported schema and oversized journal data as CorruptionException.
- Actual stream read errors remain IOException.
- DataStore's default ReThrowCorruptionHandler remains in use; no ReplaceFileCorruptionHandler is configured.
- No automatic recovery to AgentActionJournalSnapshot() is allowed when an existing journal is unreadable.
- Tests cover tampered ciphertext via DataStore, unchanged ciphertext bytes after failed read, malformed plaintext, unsupported schema and empty input.
- New changelog: AetherAI/BUILD328_CHANGELOG.md.

## Why this matters

An unreadable action journal may contain DISPATCH_STARTED or OUTCOME_UNKNOWN records. Replacing it with an empty snapshot could make a consequential operation appear never to have been attempted. Build328 makes the integrity-failure classification explicit and tests that the original bytes are preserved when reading fails.

## Validation

- Exact-head Full/Lite tests, Android Lint and Full/Lite debug APK assembly pending. Workflow push/PR filters now include Build328 and its Build321 PR base.
- Build321 host process-death test remains separate and is not claimed green. Latest host push #53 was running on the earlier code head; host PR #54 and Android PR #2317 were cancelled after documentation-only updates. A fresh Build321 host test is still needed after the MainActivity foreground correction.
- No APK or Build328 green result is claimed yet.

## Safety

No new production tool, provider, permission, network behavior, paid usage, automatic retry, auto-resume, background execution or external-write capability. No merge, release signing or distribution authorization.

## Next steps

1. Run exact-head Full/Lite tests and Lint.
2. Confirm the tamper test sees CorruptionException and the original encrypted bytes remain unchanged.
3. Run Full/Lite debug APK assembly and upload diagnostics/artifacts.
4. Re-run Build321 host force-stop/restart validation after the harness corrections.
5. Keep PR draft; reconcile with parallel Build322–327 branches deliberately rather than merging divergent stacks independently.
