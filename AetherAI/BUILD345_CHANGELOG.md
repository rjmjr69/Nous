# Build345 — Compose and AndroidX stable dependency modernization

**Date:** December 11, 2026  
**Branch:** deps/build345-compose-androidx-modernization  
**Base:** Build342 main  
**Status:** Isolated dependency upgrade; CI and device validation pending.

## Changes
- Compose BOM 2024.12.01 → 2026.12.00.
- Activity Compose 1.10.0 → 1.13.0.
- Core KTX 1.15.0 → 1.19.1 (stable; not 1.20.0-rc01).
- Lifecycle runtime and ViewModel Compose 2.8.7 → 2.11.1 (stable; not 2.12 alpha).

## Rationale
Official AndroidX release/setup documentation lists the new stable versions. The project already uses Kotlin Compose plugin 2.4.21, AGP 9.1.1, Gradle 9.3.1 and compileSdk 37. Lifecycle 2.11.1 requires modern Compose APIs; the selected BOM supplies Compose 1.13.1.

## Validation gate
Run Full/Lite unit tests, Compose UI tests, Android Lint, debug APK assembly and release/R8 assembly. Compare dependency graph and APK sizes; run physical ARM64 smoke tests for chat, settings, navigation, Work Center, owner permission UI and assistant-role entry. Do not combine this upgrade with Ktor, LiteRT-LM or Kotlin compiler changes.
