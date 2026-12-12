# Build376 — minimal conversation-first GUI on current main

**Branch:** `ui/build376-minimal-conversation-current-main`  
**Base:** main `8175f20c092e2967199da545df99a7dbee99cccc`  
**Source reference:** selective visual/navigation port from Build357 PR #129, reapplied to current main rather than merging its stale branch.  
**Scope:** Android UI only; no agent permissions, provider routing, owner authorization, credential storage, network policy or dependency changes.

## Changes

- Replaced the busy idle welcome grid with a quiet NOUS mark, one short greeting and the existing composer. The action cards and their helper were removed.
- Applied the same four-primary-destination navigation policy to adaptive rail and drawer layouts: Chat, Tasks, Research and Tools remain primary; Explore, History and Work Center remain available behind More.
- Narrowed the adaptive drawer and reduced spacing/labels to reduce visual noise while preserving Settings access.
- Removed the obsolete seven-tab navigation constant. Existing navigation policy remains the source of truth.
- Preserved the current main branch's later security, lifecycle, provider and agent code; no wholesale cherry-pick from the older Build357 branch.

## Existing regression coverage

`NousNavigationPolicyTest` already verifies the four primary destinations, secondary destination reachability, overflow selection and rejection of unknown destinations. The current CI run must revalidate Full/Lite unit tests, UI tests, lint, R8, APK assembly and size budgets.

## CI evidence — December 12, 2026

- Exact-head GitHub Actions run #2709 (`49003831431`) passed Full/Lite unit tests, Android Lint, R8, APK assembly, size budgets, source archive, CycloneDX SBOM and artifact uploads.
- Full/Lite APK artifact ID: `16630075676` (67,877,581 bytes).
- Combined Full/Lite ZIP SHA-256: `54f5665ea0126c7db490405c7239055e56a8037c684e0b40b537d9cf77df3006`.
- Full APK SHA-256: `5750d7fa954cf2916ee7ab259c2ab024bd75079c00c0a371571cd2667b4d7b81`.
- Lite APK SHA-256: `e9a5c63e874e872522ac95f14bf1ebad4c234f011440aa49d405cb3b986f7647`.
- Debug/test artifacts only; not production release-signed and not uploaded to Dropbox (Dropbox archive remains Build280 run1178).
- CodeRabbit approved the current PR head. Physical ARM64 phone/tablet acceptance remains open.

## Acceptance gates

- Exact-head Full/Lite CI.
- Physical ARM64 owner inspection for compact phone, keyboard-open, landscape/tablet rail and drawer behavior.
- Confirm composer, attachment, voice and tool entry points remain available in the normal chat UI; only idle welcome cards are removed.
- Confirm secondary destinations remain reachable through More.

No app version, versionCode or release APK claim is made until exact-head CI and owner device acceptance are complete.
