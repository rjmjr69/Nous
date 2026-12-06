# NOUS Build293 — OpenRouter privacy + response-only zoom

Version: 1.10.280  
Version code: 293  
Base: Build292 strict-privacy routing  
Branch: feature/build293-openrouter-privacy-response-zoom

## Changes
- Ports Build287's assistant-response-only pinch zoom into the Build292 OpenRouter strict-privacy baseline.
- Keeps zoom state independent per assistant message and saveable across recomposition.
- Clamps response zoom to 80%–240%; double-tap resets that response to 100%.
- Leaves user messages, composer, navigation and application chrome unaffected by pinch zoom.
- Preserves the existing app appearance text scale as a baseline multiplier rather than replacing it.
- Preserves the existing image-preview gesture handler.
- Adds regression tests for bounds, invalid values and safe defaults.

## Integration boundary
Build289/291 encrypted private-note behavior remains on its own branch and is not included in this candidate.

## Safety
No provider routing, paid authorization, owner approval, backup or credential behavior is relaxed. Build292's Free Only and strict-privacy policies remain unchanged.

## Validation
CI is required on the exact Build293 head: Full/Lite unit tests, Android Lint, Full/Lite debug APK assembly, source archive and diagnostics. Physical-device acceptance is still required for pinch gestures, text selection and one-finger scrolling.
