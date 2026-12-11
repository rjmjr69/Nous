# NOUS Build321 status — December 10, 2026

## Candidate
- PR: https://github.com/rjmjr69/Nous/pull/74
- Branch: `security/build321-android-process-death-recovery-test`
- Base: Build320 PR #72 / `privacy/build320-openrouter-strict-request-policy-v3`
- Version: 1.10.308 / code321
- Current workflow correction: `c940ff8569b184428dfea7f7dc3a4dfa7ed1d2a4`

## Purpose
Prove that a real Android OS process death after a consequential handler has returned but before independent verification does not replay the side effect when a fresh app process starts.

## Implementation
- Debug-only isolated `:agent_crash_probe` service in a separate app process.
- Exported only in debug manifest and protected by Android system `android.permission.DUMP`.
- Per-test UUID-scoped journal and side-effect counter under `noBackupFilesDir`.
- Uses production DataStore serializer and SecureKeyVault/Tink Android Keystore AEAD.
- Host-controlled adb script starts probe, reads metadata-only result via `run-as`, force-stops the package externally, starts a fresh process and verifies the same task/step is blocked before handler replay.
- Expected state remains `DISPATCH_STARTED` for owner review and durable side-effect count remains one.

## Validation
- Exact-head Android CI #2220 passed Full/Lite tests, Android Lint, debug APK assembly, source archive, diagnostics and artifacts.
- Host emulator workflow #30 failed before app execution. The runner lacked readable/writable `/dev/kvm`, selected `-accel off`, and Android Emulator 37.3.10.0 rejected software CPU emulation because `ANDROID_I_WANT_MY_TCG=yes` was not present in the emulator action process environment.
- Corrected by moving the TCG opt-in to the emulator action step's explicit `env` and adding a pre-launch assertion. Fix commit: `c940ff8569b184428dfea7f7dc3a4dfa7ed1d2a4`.
- Host push workflow #38 is in progress. Host PR workflow #39 and Android PR workflow #2250 were cancelled after subsequent docs-only updates; no process-death pass is claimed.
- If #38 passes, rerun the host PR workflow against the current PR head and verify it exercises the same code-bearing workflow commit.

## Safety
No release service, new app permission, new production tool, network call, automatic retry or resume. Physical-device acceptance remains separate. Draft only; no merge, signing or distribution.
