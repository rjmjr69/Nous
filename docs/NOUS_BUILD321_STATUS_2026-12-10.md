# NOUS Build321 status — December 10, 2026

## Candidate

- Branch: `security/build321-android-process-death-recovery-test`
- Base: Build320 PR #72 / `privacy/build320-openrouter-strict-request-policy-v3` at `9dbfc225bc5033c4ceaa80666420d6cfa6e838ce`.
- Build320 code-bearing head `46c679d91c72721f31a9bae97a6daf6532476ec5` passed exact-head PR CI #2173; the two later commits to Build320 are documentation-only. Latest PR run #2175 was cancelled and is not counted as a pass.
- Version: 1.10.308 / versionCode 321.
- PR: to be opened after initial source review and CI trigger.

## Implemented

- AndroidX Test runner, rules and JUnit dependencies; FullDebug instrumentation runner configured.
- Debug-only `AgentCrashProbeService` in isolated `:agent_crash_probe` process.
- Signature-level binding permission, declared only in `src/debug/AndroidManifest.xml`.
- Per-test UUID-scoped journal and side-effect counter files under `noBackupFilesDir`.
- Journal uses the production `AgentActionJournalSerializer`, `SecureAgentActionJournalCipher`, `SecureKeyVault` Tink Android-Keystore AEAD and DataStore storage implementation.
- First process creates exact local-write approval, durably persists DISPATCH_STARTED, invokes a fake handler once, then returns without independent verification.
- Instrumentation calls `UiAutomation.executeShellCommand("am force-stop <package>")` and waits for the isolated app service binder to die.
- Second service process reopens the same encrypted journal file with a fresh process-local DataStore/Keystore initialization, attempts the same task/step, and must be rejected before handler invocation.
- Test asserts DISPATCH_STARTED remains in the owner-review projection and the durable side-effect counter remains exactly one.
- Cleanup cancels the isolated DataStore scope and deletes only the per-test journal/counter.

## Safety boundary

- Crash-probe service and signature permission exist only in debug source/manifest; no release APK service or new app permission is added.
- No new production tools, providers, paid use, network access, automatic retry, auto-resume or external-write capability.
- A force-stop/restart test proves an actual OS process boundary, but is not a complete simulation of all low-memory/OEM process-kill timing.

## Validation

- Latest exact-head validation on commit `9fc6bbd82702a204f2ec5dfa295bd68c7f16b14e`: regular push CI #2189 is queued and PR CI #2190 is queued; emulator process-death push workflow #4 and PR workflow #5 are in progress. Earlier head 5d0d64ad13c8a1b36ebee318fb15c930aa2242fa has PR CI #2185 and push #2184 still running, but those are superseded and do not validate the latest test manifest. Earlier emulator runs #2/#3 were cancelled after the manifest update. No Build321 green result or APK claimed.
- Build319 PR #70 exact-head PR CI #2171 passed.
- Build320 PR #72 code-bearing head exact-head PR CI #2173 passed; later docs-only changes made PR run #2175 cancel. No Build320 merge.
- Main remains Build305 / 1.10.292 / code305. No merge, signing, distribution or physical-device acceptance.

## Research

- Android process lifecycle: https://developer.android.com/guide/components/activities/process-lifecycle
- Android activity state changes: https://developer.android.com/guide/components/activities/state-changes
- UiAutomation shell execution: https://developer.android.com/reference/android/app/UiAutomation
- Android Test Orchestrator: https://developer.android.com/training/testing/instrumented-tests/androidx-test-libraries/runner
