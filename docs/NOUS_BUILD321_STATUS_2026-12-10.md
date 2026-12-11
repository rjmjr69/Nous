# NOUS Build321 status — December 10, 2026

## Candidate

- PR: https://github.com/rjmjr69/Nous/pull/74
- Branch: `security/build321-android-process-death-recovery-test`
- Base: Build320 PR #72, head `9dbfc225bc5033c4ceaa80666420d6cfa6e838ce`.
- Version: 1.10.308 / versionCode 321.

## Implemented

- Debug-only `AgentCrashProbeService` in a separate `:agent_crash_probe` process.
- Service is exported only in the debug manifest and protected by Android's system `android.permission.DUMP`; no release service or new app-defined permission.
- Per-test UUID-scoped journal and side-effect counter files under `noBackupFilesDir`.
- Probe journal uses the production DataStore serializer and SecureKeyVault/Tink Android-Keystore AEAD.
- First service process creates an exact owner-approved local-write request, persists DISPATCH_STARTED, executes a fake handler once, and returns before independent verification.
- Host-side shell script starts the service using adb, reads result files using `run-as`, force-stops the entire app package from outside the app process, and confirms the isolated process exits.
- Host then starts a fresh service process. The new process reopens the same encrypted DataStore file and attempts the same task/step; registry must reject replay before handler entry.
- Test verifies DISPATCH_STARTED remains in owner review and durable side-effect counter remains one.
- Cleanup cancels the isolated DataStore scope and removes only the per-test files.
- The host runner remains alive across app force-stop; this avoids the flaw where Android instrumentation itself runs inside the app process being killed.

## Safety boundary

- Crash-probe service is debug-only and protected by the system DUMP permission; no release APK service, new app-defined permission, production tool or network capability.
- No new production tools, providers, paid use, automatic retry, auto-resume or external-write capability.
- This is a deterministic OS force-stop/restart test, not a complete simulation of all low-memory/OEM kill timing.

## Validation

Latest host-orchestrated exact-head code is pending validation; the emulator workflow will install FullDebug, invoke the debug-only DUMP-protected probe from adb shell, force-stop the app package externally, restart the service, and assert the persisted journal blocks replay.

- Latest exact-head regular and host-controlled emulator workflows are pending after the architecture correction. Earlier in-process instrumentation runs were superseded/cancelled and are not counted as passes.
- Build319 PR #70 exact-head PR CI #2171 passed.
- Build320 PR #72 code-bearing head passed exact-head PR CI #2173; later commits were docs-only.
- Main remains Build305 / 1.10.292 / code305. No merge, signing, distribution or physical-device acceptance.

## Research

- Android process lifecycle: https://developer.android.com/guide/components/activities/process-lifecycle
- Android instrumentation runs in the target app process: https://source.android.com/docs/core/tests/development/instrumentation
- Android UiAutomation: https://developer.android.com/reference/android/app/UiAutomation
- Android Test APK/target app separation: https://developer.android.com/studio/test/advanced-test-setup
