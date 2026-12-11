# NOUS Build321 status — December 10, 2026

## Candidate

- PR: https://github.com/rjmjr69/Nous/pull/74
- Branch: `security/build321-android-process-death-recovery-test`
- Base: Build320 PR #72, head `9dbfc225bc5033c4ceaa80666420d6cfa6e838ce`.
- Version: 1.10.308 / versionCode 321.

## Implemented

- AndroidX instrumentation runner and test dependencies; FullDebug instrumentation configured.
- Debug-only `AgentCrashProbeService` in a separate `:agent_crash_probe` process, protected by a signature-level permission in `src/debug/AndroidManifest.xml`.
- Per-test UUID-scoped encrypted journal and side-effect counter files under `noBackupFilesDir`.
- Journal uses the production DataStore serializer and SecureKeyVault/Tink Android-Keystore AEAD.
- First process creates an exact owner-approved local-write request, persists DISPATCH_STARTED, executes the fake handler once, and returns before independent verification.
- Instrumentation uses UiAutomation to force-stop the app package and waits for the service binder to die.
- Fresh service process reopens the same encrypted DataStore file and attempts the same task/step; registry must reject replay before handler entry.
- Test verifies DISPATCH_STARTED remains in owner review and durable side-effect counter remains one.
- Cleanup cancels the isolated DataStore scope and removes only the per-test files.

## Validation

- Regular exact-head PR CI #2185 is running; push #2184 is running on the earlier code-bearing commit.
- Emulator process-death PR workflow #3 is running; push workflow #2 is running.
- Earlier intermediate runs #2183 and workflow #1 were cancelled after subsequent commits; not counted as passes.
- Build319 PR #70 exact-head PR CI #2171 passed.
- Build320 code-bearing head passed exact-head PR CI #2173; later docs-only commits caused PR run #2175 to be cancelled.
- Main remains Build305 / 1.10.292 / code305. No merge, signing, distribution or device acceptance.

## Research

- Android process lifecycle: https://developer.android.com/guide/components/activities/process-lifecycle
- Android activity state changes: https://developer.android.com/guide/components/activities/state-changes
- UiAutomation shell execution: https://developer.android.com/reference/android/app/UiAutomation
- Android Test Orchestrator: https://developer.android.com/training/testing/instrumented-tests/androidx-test-libraries/runner
