# Build321 — Android process-death recovery harness — December 11, 2026

## Purpose
Build321 must prove durable no-replay behavior across an actual Android OS process death. Recreating DataStore/registry objects in one process is not sufficient. A host-controlled runner must remain alive outside the target app process.

## Production boundary
- The production journal uses encrypted DataStore and SecureKeyVault/Tink AEAD.
- A consequential dispatch durably writes DISPATCH_STARTED before the handler can run.
- A restart finding an unresolved DISPATCH_STARTED record must block the same task/step and route it to owner review.
- The test service is debug-only, isolated in :agent_crash_probe, and protected by Android's system DUMP permission. It must not appear in release manifests.
- The test uses a fake local handler and per-test UUID-scoped files under noBackupFilesDir. It adds no production tool, network call, provider or permission.

## Required pass evidence
1. First process/PID writes DISPATCH_STARTED and increments the fake handler counter to exactly one.
2. Host shell force-stops the whole app package and verifies that process has exited.
3. Host starts a fresh service process and records a different PID.
4. Fresh process reopens the same encrypted journal file.
5. Reattempt of the same task/step is rejected before handler entry.
6. The journal remains DISPATCH_STARTED/owner-review; counter remains exactly one.
7. Host report includes the above evidence and exits nonzero on any missing/failed assertion.

## December 11 investigation
- Android source CI #2220 passed on earlier code head.
- The host test had several environment failures: missing Android Emulator 37 TCG opt-in; shell pre-launch parser mismatch; wrong nested Gradle project path; background service start rejection; emulator boot timeout; API30 x86 vs ARM64-only APK ABI mismatch.
- The workflow was moved to API35 x86_64 with the emulator ARM64 ABI-translation path, leaving production ABI filters unchanged.
- Host #61 looked green at job level but is **not valid**: the first handler result file was missing, PID/replay assertions were not reached, and a tee pipeline masked the child process failure.
- Corrections added diagnostic capture, a longer bounded wait and explicit nonzero propagation. Current PR head: `1a662420f018fdfd12a51fd0dfbfe47dac34f16d`.
- Host push #65 failed before the app test during Full APK installation. The emulator had repeated ADB daemon connection failures, then Android StorageManagerService threw a platform NullPointerException because PackageManagerInternal.freeStorage was null. No probe result, handler count, force-stop, PID change or replay assertion ran. This is an emulator/install failure, not an agent-journal test result.
- Host PR #67 was cancelled when newer host push #72 started. On current head `339fede90280f9656e3ebe61a7b15b6911ac563e`, host push #72 and host PR #73 are in progress, as is regular Android PR CI #2393. Earlier Android PR #2361 passed on the preceding head.
- The workflow now runs a bounded `pm install-create` readiness probe before Gradle installs the APK, parses and immediately abandons the empty session, and fails with captured output/logcat if the install-session path is not ready. This checks the actual PackageInstaller session path rather than merely waiting for the package-manager Binder service.
- Regular Android PR CI #2361 passed Full/Lite tests, Android Lint and APK assembly; this does not replace the process-death proof. No process-death pass is claimed.

## Research
- Android process lifecycle: https://developer.android.com/guide/components/activities/process-lifecycle
- Android instrumentation: https://source.android.com/docs/core/tests/development/instrumentation
- Android emulator acceleration: https://developer.android.com/studio/run/emulator-acceleration
- Emulator runner: https://github.com/ReactiveCircus/android-emulator-runner
- Android background service restrictions: https://developer.android.com/develop/background-work/services/fgs/restrictions-bg-start

## Safety
Never weaken the counter/PID assertions to make CI green. Never claim a pass based only on the workflow conclusion; inspect the uploaded host report and job log. A passing emulator harness remains distinct from OEM/physical-device acceptance.


## Install readiness research — December 11

Android's PackageInstaller creates install sessions before APK bytes are staged; sessions can be explicitly abandoned. The CI preflight exercises this same system path with `pm install-create` and immediately abandons the empty session. This is a stronger readiness check than only waiting for the package-manager Binder to respond, because Android system_server can expose package service before storage/install dependencies are ready.

- Android PackageInstaller API: https://developer.android.com/reference/android/content/pm/PackageInstaller
- Android PackageInstaller.Session lifecycle: https://developer.android.com/reference/android/content/pm/PackageInstaller.Session
- Related CI report describing the same Android emulator storage-service race and `pm install-create` readiness technique: https://gitlab.futo.org/futo-notes/futo-notes/-/blob/android-fs-picker/scripts/ci-android-emulator.sh?ref_type=heads

The preflight is test-harness-only. It does not change production code, production ABI filters or the no-replay assertions.
