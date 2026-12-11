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

- Exact-head Android CI #2220 passed on code head `6f50a468b6ac6e512662668db947bbfeb12c5032`: Full/Lite unit tests, Android Lint, debug APK assembly, source archive, diagnostics and artifacts all completed successfully.
- Full debug APK: `NOUS-v1.10.308-full-debug.apk`, 48 MB, SHA-256 `e5e5ca11296c3fae672fb4c8ca69b8f7c5425f901a2213fa266fc40a8e574b74`.
- Lite debug APK: `NOUS-v1.10.308-lite-debug.apk`, 26 MB, SHA-256 `420932d6e73d5de83631dd94f554c8e2d72bf578f743698fb9072bc19be60438`.
- Artifacts: https://github.com/rjmjr69/Nous/actions/runs/48680125944
- Host-controlled emulator PR workflow #30 failed before the app test started because the GitHub-hosted runner did not expose KVM and the emulator refused software CPU emulation. This is an infrastructure failure, not an application assertion failure. The first attempted fix put `ANDROID_I_WANT_MY_TCG=yes` at job scope, but the emulator action did not receive it. Log evidence: android-emulator-runner selected `-accel off`, and emulator 37.3.10.0 explicitly rejected software CPU emulation because the opt-in was absent from the action process environment. Corrected in `c940ff8569b184428dfea7f7dc3a4dfa7ed1d2a4` by setting the variable directly on the emulator action step and adding a pre-launch assertion. Host push workflow #38 then failed before emulator boot because the pre-launch script was run by /usr/bin/sh but used Bash [[ and pipefail syntax. Corrected in commit 1e5aed54caec38271e9f26a307bafb52467387e8 using POSIX sh syntax. Fresh host push workflow #41 and host PR workflow #42 are in progress; Android PR CI #2280 is queued. Earlier host PR #39 and Android PR #2250 were cancelled after docs-only branch updates. It must prove the first probe PID is alive, force-stop removes it, restart uses a different PID, the encrypted journal blocks replay, and side-effect count remains one. No process-death pass is claimed.
- Build319 PR #70 exact-head PR CI #2171 passed.
- Build320 PR #72 code-bearing head passed exact-head PR CI #2173; later commits were docs-only.
- Main remains Build305 / 1.10.292 / code305. No merge, signing, distribution or physical-device acceptance.

## Research

- Android process lifecycle: https://developer.android.com/guide/components/activities/process-lifecycle
- Android instrumentation runs in the target app process: https://source.android.com/docs/core/tests/development/instrumentation
- Android UiAutomation: https://developer.android.com/reference/android/app/UiAutomation
- Android Test APK/target app separation: https://developer.android.com/studio/test/advanced-test-setup


> **Build321 host-test update — December 10, 2026:** Host push #41 and PR #42 reached the emulator but failed before probe execution because Gradle resolved the repository root instead of `AetherAI/`. Corrected in commit `0ecd1cebd20b982764dfa654984c5c36c578c3d0` using explicit `gradle -p "$GITHUB_WORKSPACE/AetherAI"` and absolute workspace paths. Fresh host CI is pending. Regular Android PR CI #2280 passed, but no actual process-death pass is claimed.

## Build321 host harness correction — December 11, 2026

### Evidence from failed host run #45
- The Gradle project path correction worked: `gradle -p "$GITHUB_WORKSPACE/AetherAI" installFullDebug` completed with BUILD SUCCESSFUL and installed the Full debug APK.
- The emulator action's `pre-emulator-launch-script` is parsed into individual newline-delimited commands and invokes each as a separate `sh -c`. A multi-line `if/then/fi` block therefore failed with `Syntax error: end of file unexpected (expecting "fi")`. The diagnostic pre-launch block was removed. The action-step environment still supplies `ANDROID_I_WANT_MY_TCG=yes`; the same run log showed it in the action environment and the emulator launched with `-accel off`.
- The host script then reached the first probe but Android rejected `am startservice` with `Error: app is in background uid null`. This is an Android background-service-start restriction, not a Gradle or registry assertion failure.

### Fixes committed
- `7e43a21b38df72d24a0c998044ff2a077431b6b5`: remove the multi-line pre-launch shell block that the action executes line-by-line.
- `c8a72a2c94331be96ad005ffc4b73e38b2047851`: bring `MainActivity` to the foreground with `adb shell am start -W -n "$PKG/.MainActivity"` before each shell-triggered probe service start. The host runner remains external and still force-stops the entire package between first dispatch and replay.
- `9aa46739c033a31e60143fa33af74139f891f7b7`: include `scripts/test-agent-process-death.sh` in both push and pull-request workflow path filters so harness-only fixes trigger validation.

### Fresh validation
- Exact-head host push workflow #53 is running.
- Exact-head host PR workflow #54 is running.
- Exact-head regular Android PR CI #2317 is running.
- No process-death pass is claimed until the host test proves a different process PID after restart, persisted `DISPATCH_STARTED`, `handler_count=1`, and owner-review count remains one.

### Research
- Android background-service execution limits: https://developer.android.com/develop/background-work/services
- Android foreground-service background-start restrictions: https://developer.android.com/develop/background-work/services/fgs/restrictions-bg-start
- Emulator runner `main.ts` parses the pre-launch script and invokes each parsed command separately with `sh -c`: https://github.com/ReactiveCircus/android-emulator-runner/blob/main/src/main.ts


## December 11 — API35 x86_64 ARM64 translation attempt

The latest API30 x86 AOSP ATD host run reached `:app:installFullDebug` and failed before the probe because the emulator ABI was x86 while NOUS packages arm64-v8a only. No app-side recovery assertion ran. The host workflow now uses API35 x86_64 Google APIs with the ARM64 ABI translation route reported by the emulator-runner project, while preserving production ABI filters. GitHub ARM64 hosted runners were considered but current hosted ARM64 runner images do not expose nested KVM. Workflow commit `52acfe57d600e354c5f13de1a26c613b8faa9f42`; host push #61 and PR #62 plus regular Android PR CI #2335 are in progress. No process-death pass is claimed.


## December 11 — host run #61 false-positive correction

Run #61's host job concluded success, but the uploaded artifact contains only the initial service-start line. Full logs show `Timed out waiting for ..._first.result`. The script returned nonzero, but the pipeline through `tee` masked the failure. Therefore #61 is not a valid process-death pass. The emulator installed the arm64-v8a APK and reached the service-start command, but no result file was created.

Corrected: script commit `d3fef5ead545f8bdd7ad22e6f0a3c58a7dec5904` adds bounded service/process/no_backup/logcat diagnostics and 120 polls; workflow commit `0d6158839ce78f2b72320c71288910d0632851bf` removes the masking pipeline and propagates failures. Fresh exact-head host push/PR and Android PR validation are pending. No PID-change, durable replay-block or no-second-side-effect result is claimed yet.
