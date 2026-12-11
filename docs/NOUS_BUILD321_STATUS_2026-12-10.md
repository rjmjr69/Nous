# NOUS Build321 status — December 10, 2026

## Candidate
- PR: https://github.com/rjmjr69/Nous/pull/74
- Branch: `security/build321-android-process-death-recovery-test`
- Base: Build320 PR #72 at `9dbfc225bc5033c4ceaa80666420d6cfa6e838ce`.
- Version: 1.10.308 / code321.

## Implemented
- Debug-only `AgentCrashProbeService` in separate `:agent_crash_probe` process, protected by system `android.permission.DUMP`.
- Host-controlled emulator script starts service via adb shell, reads metadata-only result files through run-as, force-stops package externally and verifies process exit.
- Fresh service process reopens same SecureKeyVault/Tink-encrypted DataStore file and attempts the same task/step.
- Replay must be rejected before handler entry; DISPATCH_STARTED remains in owner review; durable side-effect counter remains one.
- Test files are UUID-scoped and cleaned after run. Service and permission are debug-only; no AndroidX instrumentation test APK/dependencies or release component.

## Validation
- Latest exact-head regular PR CI #2210 and emulator PR workflow #27 are in progress on commit `67e1c6e5d05be040b23a7777f97b2ea8d2c46727`.
- Push CI #2209 and emulator push workflow #26 are also in progress.
- Earlier instrumentation attempts were cancelled and are not counted.
- Build319 #70 passed PR CI #2171; Build320 #72 code-bearing head passed #2173.
- Main remains Build305; no merge, signing, distribution or device acceptance.

## Research
- https://developer.android.com/guide/components/activities/process-lifecycle
- https://source.android.com/docs/core/tests/development/instrumentation
- https://developer.android.com/studio/command-line/adb
