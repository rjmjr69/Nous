# Build372 — Activity Compose and AndroidX Core stable refresh

**Branch:** `deps/build372-activity-core-stable-refresh`  
**Base:** `df31d810cff13178ae3494082b215d747e786321`  
**Scope:** two direct AndroidX dependency coordinates only. No app code, permission, app version, provider or signing change.

## Changes

- `androidx.activity:activity-compose` 1.10.0 → 1.13.0.
- `androidx.core:core-ktx` 1.15.0 → `androidx.core:core` 1.19.1.

## Why these versions

- AndroidX Activity 1.13.0 is listed as a stable release (March 11, 2026). It includes ComponentActivity picture-in-picture UI state provider support and edge-to-edge reapplication after configuration changes. This app uses Activity Compose, back handling, activity results and edge-to-edge, so validate those flows on device.
- AndroidX Core 1.19.1 is the latest stable Core release identified in the official stable channel (September 23, 2026). Core 1.20.0-rc01 is newer but is a release candidate, so it is deliberately not selected.
- Android's KTX guidance states that `core-ktx` is empty starting in Core 1.19.0 and its extensions are included in `core`; switching to the base artifact avoids retaining a compatibility coordinate with no standalone extension payload.

## Validation

- Full/Lite unit tests, lint, R8, Full/Lite APK assembly and size budgets.
- Inspect dependency graph for duplicate Core coordinates.
- Physical ARM64 smoke tests: startup, back dispatch, activity-result launch/return, configuration change, edge-to-edge and PiP-related lifecycle callbacks where supported.
- Hold merge if Full/Lite APK sizes exceed the established caps or if the dependency graph pulls a newer/unstable Lifecycle unexpectedly.

## Research sources

- AndroidX stable release channel: https://developer.android.com/jetpack/androidx/versions/stable-channel
- Activity release notes: https://developer.android.com/jetpack/androidx/releases/activity
- Core release notes: https://developer.android.com/jetpack/androidx/releases/core
- Android KTX artifact guidance: https://developer.android.com/kotlin/ktx
