# Build353 — isolated Compose BOM 2026.12.00 validation

**Branch:** `deps/build353-compose-bom-2026-12-isolated`
**Base:** main at `e42fa507a889a438902f1f105ff852694cd16be8`
**Scope:** Compose BOM only, updated consistently in implementation and test configurations.

- Compose BOM 2024.12.01 → 2026.12.00 in app and test dependencies.
- No Activity Compose, Core KTX, Lifecycle, Kotlin, AGP, Ktor, Tink or LiteRT-LM change.
- Ported onto current main; Compose resource API lint correction uses pluralStringResource/stringResource.

Acceptance: Full/Lite tests and UI tests, Android Lint, R8 release assembly, Lite APK <= 29,360,128 bytes, and physical ARM64 smoke test. Hold merge on any size-budget failure.
