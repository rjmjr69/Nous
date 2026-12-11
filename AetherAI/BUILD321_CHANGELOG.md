# Build321 — Android process-death recovery verification

**Version:** 1.10.308  
**Version code:** 321  
**Base:** Build320 strict-privacy request candidate

## Purpose

Build310's restart tests recreated DataStore and registry objects against the same file, but did not kill a real Android app process. Android explicitly does not guarantee that `onDestroy()` runs when the system kills a process. Build321 adds an emulator-backed instrumentation test that force-stops the app package after a consequential handler returns but before independent verification.

## Implemented

- Host-side emulator orchestration; no AndroidX instrumentation dependencies.
- Debug-only `:agent_crash_probe` service protected by a signature-level permission; absent from release manifests/APKs.
- Isolated test journal file encrypted by the real NOUS SecureKeyVault / Tink Android-Keystore AEAD and DataStore serializer.
- First service process creates an exact owner-approved local-write request, persists DISPATCH_STARTED, executes a fake handler that increments a durable counter, and returns before independent verification.
- A host-side shell script starts the debug service through adb, reads its result with `run-as`, force-stops the app package from the shell UID, confirms the isolated process has exited, and starts a fresh service process.
- A fresh service process reopens the same encrypted DataStore file with a newly initialized Keystore AEAD.
- The second exact-action attempt is rejected before the handler runs; DISPATCH_STARTED remains visible in the owner-review projection; the durable side-effect counter remains exactly one.
- Test cleanup removes only the isolated per-test journal and counter files.

## Safety and scope

- Test harness exists only in the debug source set and debug manifest; release APKs do not contain the service or its signature permission.
- No production service, app permission, tool, provider, network request, paid usage, automatic retry, auto-resume or external-write capability is added.
- This is a deterministic OS force-stop/process-restart test. It is stronger than recreating Kotlin objects, but does not claim to reproduce every low-memory kill timing or OEM-specific lifecycle behavior.
- Physical-device acceptance remains separate from emulator CI.

## Validation

- Regular Full/Lite unit tests, Android Lint and debug APK assembly: pending.
- Emulator-backed Host-controlled emulator workflow: pending; installs FullDebug then runs `scripts/test-agent-process-death.sh`.
- Build320 code-bearing head passed exact-head PR CI #2173; later changes to that branch were documentation-only. Build320 remains draft/unmerged.

## Research

- Android processes and app lifecycle: https://developer.android.com/guide/components/activities/process-lifecycle
- Android activity state changes and process death: https://developer.android.com/guide/components/activities/state-changes
- UiAutomation shell execution: https://developer.android.com/reference/android/app/UiAutomation
- Android Test Orchestrator: https://developer.android.com/training/testing/instrumented-tests/androidx-test-libraries/runner


## Build328 follow-up

Build328 adds explicit DataStore CorruptionException classification for unreadable encrypted action journal data and tests that tampered ciphertext is not replaced with an empty journal. See `docs/NOUS_BUILD328_STATUS_2026-12-11.md`.
