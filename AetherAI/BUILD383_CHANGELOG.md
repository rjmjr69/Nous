# NOUS Build383 — Gemini Nano account metadata alignment

- Version: `1.10.329`
- Version code: `383`
- Branch: `feature/gui-redesign-20261217`
- Parent candidate: Build382 / `1.10.328`

## Fix
- Added explicit `gemini_nano` account-link metadata with `KEYLESS_FREE` support, no console URL and no API-key portal.
- Added a regression assertion that the Android-managed Gemini Nano route is keyless and does not send owners to a cloud key-creation page.
- This resolves the exact-head Full unit-test failure in `ProviderAccountLinkerTest.allBuiltInProvidersHaveAuthMetadata` (Build382 had 914/915 Full tests passing).
- Preserves Build382 startup routing, bounded Gemini Nano request policy, first-run setup prompt, Full/Lite separation and Free Only fail-closed behavior.

## Validation
- Build382 Android CI failed at the provider-auth metadata test; APK assembly was not reached.
- Build382 process-death/no-replay passed.
- Build383 requires fresh exact-head Full/Lite tests, lint, APK assembly, process-death/no-replay, docs hygiene and continuity checks.
- Physical-device AICore availability and live question answering remain unverified until owner handset testing.
