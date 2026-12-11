# Build341 — R8 and Lite APK size audit

**Date:** December 11, 2026  
**Branch:** security/build341-r8-and-apk-size-audit  
**Status:** CI size guard and R8 diagnostic output added; exact-head validation pending.

## Measured baseline
The Build335 Lite debug APK is 26,593,002 bytes (25.4 MiB). Its compressed ZIP entries show approximately 24.6 MB of DEX, 1.86 MB of resources, 20 KB of native libraries, and 49 KB of assets. This is a debug build and is not a minified release measurement.

## Included
- Standard-library APK analyzer reports compressed and uncompressed sizes by DEX, resources, native libraries, assets and other.
- Unit tests cover categorization, ZIP compression accounting, and budget enforcement.
- CI enforces a 28 MiB Lite debug APK budget and 55 MiB Full debug budget.
- R8 diagnostic rules emit usage and seed reports.
- CI runs Full/Lite release R8 minification tasks without signing or packaging a release APK, then uploads mapping/usage/seed evidence.

## Important
The broad existing keep rules for all NOUS data classes and all Tink classes are not removed in this PR. We first collect R8 evidence; rule narrowing requires reflection/serialization audit and minified runtime tests. No release signing keys are needed for the R8 minification tasks.
