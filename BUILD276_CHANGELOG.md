# Build276 — Signal Loom adaptive workspace

**Target:** NOUS 1.10.230 / versionCode 276  
**Branch:** `feature/build276-adaptive-signal-loom`  
**Base:** Build272 (1.10.226 / code272)

## Changes
- Added a pure Kotlin adaptive window policy with compact, medium, expanded and large-window behavior.
- Compact/short windows keep bottom navigation.
- Medium windows use an existing Material 3 navigation rail.
- Expanded windows use a permanent 224dp navigation drawer.
- Large windows can show a 288dp context inspector beside Chat.
- Inspector separates last actual serving provider/model from selected primary provider/model.
- Shows routing mode, eligible route count, planned route order, fallback status, Free Only and automatic fallback.
- Adds a read-only task-inbox shortcut and Copy diagnostics action.
- Guest sessions do not receive the owner navigation or context inspector.
- Reuses existing Compose Material 3, Android Configuration, icons and theme. No new runtime dependency or asset.

## Explicit safety boundaries
- Inspector is read-only.
- No approval grant is created by this UI.
- No external-write, destructive, financial or paid-provider tool is enabled.
- No owner, privacy, backup or diagnostics controls are hidden by adaptive reflow.
