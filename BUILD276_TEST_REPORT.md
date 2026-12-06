# Build276 test report

**Target:** NOUS 1.10.230 / code276  
**Branch:** `feature/build276-adaptive-signal-loom`

## Dedicated validator
Checks the adaptive policy breakpoints, navigation shell wiring, actual-versus-selected provider metadata, route order and Copy diagnostics. It also rejects a new Material3 Adaptive runtime dependency.

## Unit tests added
- Compact width uses bottom navigation.
- Compact-height wide windows fall back to bottom navigation.
- Medium width uses navigation rail at 600–839dp.
- Expanded width uses permanent drawer at 840dp and above.
- Context inspector requires at least 1200dp width and 600dp height.

## Current CI run
Run #1071 (ID `47597434483`) passed the Build276 patcher and validator, and the Full/Lite Android build and unit-test stage. CodeQL is active. Android Lint, APK metadata and artifact packaging are pending. Do not call the complete workflow green until all gates finish.

## Device acceptance still required
Phone portrait, phone landscape, split-screen, medium/tablet width, large width, keyboard open, guest mode, route metadata absent/present, state preservation while resizing, and accessibility touch-target review.

## Latest run #1071 progression
- Build276 patcher and validator: passed.
- Full/Lite Android compilation and unit tests: passed.
- CodeQL: passed.
- Android Lint: active at the latest poll.
- APK metadata and artifact packaging: pending.
