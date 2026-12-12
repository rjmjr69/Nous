# Build352 — isolated Lifecycle 2.11.1 dependency validation

**Branch:** `deps/build352-lifecycle-2111-isolated`
**Base:** main at `e42fa507a889a438902f1f105ff852694cd16be8`
**Purpose:** isolate Lifecycle 2.11.1 from the Compose BOM, Activity and Core KTX updates.

- lifecycle-runtime-ktx: 2.8.7 → 2.11.1
- lifecycle-viewmodel-compose: 2.8.7 → 2.11.1
- Compose BOM, Activity Compose, Core KTX, Kotlin, AGP, Ktor, Tink and LiteRT-LM remain unchanged.
- Ported onto current main. The Compose resource API lint fix uses pluralStringResource/stringResource rather than LocalContext resource lookups.

Acceptance: Full/Lite unit tests, Compose UI tests, lint, debug APK and release/R8 builds; Lite APK must remain below 29,360,128 bytes; physical ARM64 smoke test required.
