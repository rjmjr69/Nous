# Build226 Changelog — Endpoint-Aware OpenRouter Routing

**NOUS 1.10.180 / versionCode 226**

- Replaced the malformed compressed-patch build path with a direct, deterministic source patcher based on verified Build225.
- Added per-model OpenRouter provider endpoint discovery and a bounded 12-hour cache.
- Added strict zero-price verification across prompt, completion, request, image and every other published price field.
- Added separate free endpoint and tool-capable endpoint allowlists.
- Added request-level provider pinning, disabled implicit endpoint fallback and zero max-price ceilings.
- Added independent enforcement for Free Only and paid API authorization.
- Added router-level rejection before provider dispatch when verified free endpoint metadata is unavailable.
- Added regression tests for endpoint pricing, stale data, tool capability, request config and authorization separation.

**Verification:** Run #652 is pending. Do not treat this changelog as evidence of a passed build until CI completes.

## December 4 CI repair update
- Run #656 isolated duplicate identical `allModels()` declarations in generated `OpenRouterModelCatalog.kt` after patch integrity and policy validation passed.
- Added safe normalization: remove only identical duplicate declarations; fail closed if declarations differ; preserve normal newline separators.
- Run #661 exposed an over-escaped regex in the first normalizer attempt. Replaced it with literal prefix matching in commit `413867d9ed618d290f8d7df2ad3e5ae8cc7f483e`.
- Run #666 is pending. No APK or full CI success is claimed.


## December 4 follow-up
- Run #666 confirms Kotlin compilation and APK packaging now pass after duplicate `allModels()` normalization.
- Two fallback tests failed because their fake OpenRouter routes lacked the provider allowlist required by Free Only policy.
- Updated test fixtures and validator to provide an explicit free-provider allowlist; production routing remains fail-closed.
- Await a fresh full CI run.
\n\n## Final CI verification — run #677 (2026-12-04)\n\n<badge>CI PASSED</badge> [Run #677](https://github.com/rjmjr69/Nous/actions/runs/47272899688), commit `8a89fbe3cbac32d370ab7737aa20508c615925f3`, completed successfully.\n\n- Build226 source validation, Kotlin/Android compilation, all unit tests, CodeQL, Android Lint and artifact uploads passed.\n- JUnit: **281 tests across 59 suites; 0 failures, 0 errors, 0 skipped**.\n- Debug APK: **46,094,322 bytes**; SHA-256: `340e32129d9dbbd9fb6993e0f9eb3c59ef5a43e701fd6ad3f2e66fbebd707b78`.\n- APK artifact: [15812192180](https://github.com/rjmjr69/Nous/actions/runs/47272899688/artifacts/15812192180). Diagnostics: [15812811223](https://github.com/rjmjr69/Nous/actions/runs/47272899688/artifacts/15812811223). Patched source: [15812222153](https://github.com/rjmjr69/Nous/actions/runs/47272899688/artifacts/15812222153). Source archive: [15811848514](https://github.com/rjmjr69/Nous/actions/runs/47272899688/artifacts/15811848514).\n- All four artifacts were uploaded and verified in Dropbox: `/NOUS/Builds/APK/Build226-debug-APK-run677.zip`, `/NOUS/Builds/Diagnostics/Build226-diagnostics-run677.zip`, `/NOUS/Builds/Source-Archives/Build226-patched-source-run677.zip`, and `/NOUS/Builds/Source-Archives/Build226-source-run677.zip`.\n- Device acceptance remains outstanding. This is a CI-verified debug APK, not a release-signed or device-tested release.\n