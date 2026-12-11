# Build340 — Android default assistant role integration

**Date:** December 11, 2026  
**Branch:** feature/build340-android-assistant-role  
**Status:** Role controller and assist-intent routing implemented; exact-head CI pending.

## Included
- Uses Android RoleManager to detect whether the ASSISTANT role is available and whether NOUS currently holds it.
- Provides the system-owned role request intent so the owner explicitly confirms setting NOUS as the default digital assistant.
- Reuses the existing ACTION_ASSIST intent filter on MainActivity.
- Handles Android assist invocation by preparing a draft prompt with the invoking app package name when the OS provides it; it does not read screenshots, screen text, or accessibility content automatically.
- Adds unit tests for unsupported API, unavailable role, not-selected state and selected state.

## Power and privacy decision
This is the lightweight assistant-role path. It does not add a VoiceInteractionService, hotword detector, always-on microphone, or resident voice process. Android documents that a selected VoiceInteractionService is kept running by the system for hotword/voice-session support and should remain extremely lightweight. That continuous voice path is a separate opt-in feature with a different battery/privacy cost.

## Next
- Test role request and power/corner gesture on the target Samsung device.
- Verify Android 17 per-app Automation controls and AppFunctions behavior.
- If hotword activation is ever added, make it a separate explicit mode with visible controls, microphone indicator, battery budget and instant off switch.
