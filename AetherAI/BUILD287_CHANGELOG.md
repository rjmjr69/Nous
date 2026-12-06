# NOUS Build287 — Response-only pinch zoom

Version: 1.10.259
Version code: 287
Base: Build286 selective security reconciliation branch
Branch: feature/build287-response-only-zoom

## Changes
- Removed pinch and double-tap zoom handlers from the entire LazyColumn chat list.
- Assistant response text now owns its own pinch zoom state, isolated per message.
- User messages, message controls, images, composer, navigation and surrounding app UI are not scaled.
- Double-tap on assistant response text resets that response to 100%.
- Response zoom clamps to 80%–240%; invalid zoom input preserves a safe scale.
- Added unit tests for response zoom clamping and invalid values.

## Validation
Full/Lite tests, Android Lint and debug APK assembly are required on the final branch head. This is not a production release; phone gesture acceptance remains outstanding.


## Inherited OS backup hardening
- Build287 includes explicit Android 12+ data extraction rules and legacy backup rules that exclude all app-private state from cloud backup and device-to-device transfer. NOUS's encrypted export/import remains the supported backup path.

- Pinch detection now consumes only two-finger gestures; one-finger vertical scrolling and text selection remain available inside the response.
