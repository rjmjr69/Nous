# Build295 — Mainline version alignment

**Version:** 1.10.282  
**Version code:** 295

## Purpose
The Build295 Signal Loom Work Center component is merged into mainline, but the app's Gradle metadata still reported Build285. This metadata-only change aligns the displayed app version and Android version code with the merged Build295 milestone.

## Changes
- versionName: 1.10.282
- versionCode: 295

## Safety
- No runtime behavior, provider routing, permissions, storage, signing configuration or background execution changes.
- No signing secrets or keystore material changed.
- This does not claim that later Build296–Build300 feature branches are integrated.

## Validation
- Exact-head Full/Lite unit tests, Android Lint and debug APK assembly required.
- Verify APK metadata reports versionName 1.10.282 and versionCode 295.
- Physical-device acceptance of the merged Work Center component remains separate.
