# Build354 — isolated Activity Compose and Core KTX refresh

**Branch:** `deps/build354-activity-core-stable-refresh`
**Base:** main at `e42fa507a889a438902f1f105ff852694cd16be8`
**Scope:** Activity Compose and Core KTX only; Compose BOM and Lifecycle remain unchanged.

- androidx.activity:activity-compose 1.10.0 → 1.13.0
- androidx.core:core-ktx 1.15.0 → 1.19.1
- Selectively ported onto current main; no older ancestry retained.

Acceptance: Full/Lite tests, UI tests, lint, R8 and APK assembly; Lite APK <= 29,360,128 bytes; physical ARM64 startup, activity-result, back handling, settings and navigation smoke tests.
