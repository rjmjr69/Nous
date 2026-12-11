# NOUS Build321 — current-main process-death recovery proof

**Date:** December 11, 2026  
**Branch:** `security/build321-process-death-current-main-port`  
**Base:** current main after Build335 and Build336 merges  
**Status:** Clean source port committed; fresh host proof pending.

## Why the previous run failed

Host run #91 booted the lean AOSP API 35 emulator and reached `:app:installFullDebug`, but Gradle skipped the device because the emulator is x86_64 while the production app's only configured ABI is arm64-v8a. This is an ABI packaging mismatch, not a recovery-logic failure. The earlier Google APIs image was unnecessarily heavy and had startup ANRs; the lean AOSP image is retained.

## Correction

A host-test-only Gradle property `nousHostEmulator=true` adds x86_64 to the debug install task's ABI filters. The host script passes this property explicitly. Normal Full/Lite debug builds and release builds retain the existing ARM64-only ABI filter. No production ABI or APK distribution policy changes.

## Test behavior

- Starts a real debug-only app process via an adb-launched foreground activity.
- Executes an approved local-write tool handler once and records encrypted journal state plus a side-effect counter.
- Host force-stops the complete package and verifies the old process is gone.
- Starts a fresh process and replays the same task/step against the same encrypted journal.
- Requires `UNAVAILABLE`, `replay=true`, handler count one, review count one, and a distinct second process PID.
- Cleans only the unique per-run journal/counter.

## Security boundary

The launcher/service are in the debug source set and debug manifest only. The probe runs in the app's main process and uses unique per-run files. The host force-stop kills the package; a subsequent launch must use a different PID. It does not add production tools, permissions, release components, or release signing. No success is claimed until the fresh CI run proves the entire sequence.


## Integration refresh — December 11, 2026

The first clean PR #99 branch was created from Build334 main. After Build335 and Build336 merged, GitHub reports that branch as 39 commits behind current main. To avoid stale ancestry, this v2 branch is a fresh port based on the latest main commit and contains only the debug probe, host scripts, workflow, and host-only ABI override. The original host run #95 remains on v1; its result must not be used as validation for v2. Fresh Android and host process-death CI are required on PR #102.


## Host run #95 diagnosis and correction — December 11, 2026

Host run #95 proved the ABI override works: Gradle built and installed the x86_64-compatible Full debug APK successfully. The first probe then timed out before writing its first result. `dumpsys activity services` showed the debug service declared with `android:permission=android.permission.DUMP`; the exported launcher is entered by the adb shell (which holds DUMP), but the app's own UID does not hold that signature permission when it starts its own service. The service remained pending and `onStartCommand` never ran. Corrected the debug manifest: retain the exported launcher gated by DUMP, but make the probe service `android:exported=false` and remove the DUMP permission requirement from that internal service. This is a stricter package-private boundary and does not add a production component or permission. Fresh v2 host run must prove the service starts and complete all replay assertions.
