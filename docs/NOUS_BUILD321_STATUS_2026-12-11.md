# NOUS Build321 — current-main process-death recovery proof

**Date:** December 11, 2026  
**Branch:** `security/build321-current-main-clean`  
**Base:** current main  
**Status:** Clean source port committed; fresh host proof pending.

## Why the previous run failed

Host run #91 booted the lean AOSP API 35 emulator and reached `:app:installFullDebug`, but Gradle skipped the device because the emulator is x86_64 while the production app's only configured ABI is arm64-v8a. This is an ABI packaging mismatch, not a recovery-logic failure. The earlier Google APIs image was unnecessarily heavy and had startup ANRs; the lean AOSP image is retained.

## Correction

A host-test-only Gradle property `nousHostEmulator=true` adds x86_64 to the debug install task's ABI filters. The host script passes this property explicitly. Normal Full/Lite debug builds and release builds retain the existing ARM64-only ABI filter. No production ABI or APK distribution policy changes.

## Test behavior

- Starts a real debug-only isolated process via an adb-launched foreground activity.
- Executes an approved local-write tool handler once and records encrypted journal state plus a side-effect counter.
- Host force-stops the complete package and verifies the old process is gone.
- Starts a fresh process and replays the same task/step against the same encrypted journal.
- Requires `UNAVAILABLE`, `replay=true`, handler count one, review count one, and a distinct second process PID.
- Cleans only the unique per-run journal/counter.

## Security boundary

The launcher/service are in the debug source set and debug manifest only. The probe uses an isolated package process and unique per-run files. It does not add production tools, permissions, release components, or release signing. No success is claimed until the fresh CI run proves the entire sequence.
