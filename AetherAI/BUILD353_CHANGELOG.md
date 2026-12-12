# Build353 — Compose BOM size-constrained experiment

**Branch:** `deps/build353-compose-bom-2026-12-isolated`  
**Base:** current main; zero commits behind at the Build366 checkpoint  
**Current candidate:** Compose BOM 2025.06.01 in both implementation and test configurations.

## Experiment history

- Initial 2026.12.00 candidate passed Full/Lite tests, Android Lint, R8 and APK assembly, but failed Lite size: 31,344,013 bytes vs 29,360,128 budget (+1,983,885). Compressed DEX grew to 29,238,346 bytes, +3,198,920 vs Build365 baseline.
- Resource API lint fix is independent of this BOM update and passed on the older BOM in PR #124.
- Current candidate rolls the BOM back to 2025.06.01 (Compose 1.8.3 generation) to test whether a more modest update fits the strict Lite budget.

## Current change scope

- Compose BOM 2024.12.01 → 2025.06.01 in app and test dependencies.
- No Activity Compose, Core KTX, Lifecycle, Kotlin, AGP, Ktor, Tink or LiteRT-LM change.
- Compose resource API correction uses `pluralStringResource` / `stringResource`; it is independently validated on PR #124.

## Acceptance

Full/Lite tests and UI tests, Android Lint, R8 release assembly, Lite APK <= 29,360,128 bytes, and physical ARM64 smoke test. Hold merge on any size-budget failure.
