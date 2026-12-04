## Build226 run #739 — FULL CI PASSED

- Android compilation and all unit tests passed.
- CodeQL passed.
- Android Lint completed successfully (findings are advisory pending baseline review).
- Debug APK generated: 46,094,322 bytes.
- APK SHA-256: `340e32129d9dbbd9fb6993e0f9eb3c59ef5a43e701fd6ad3f2e66fbebd707b78`.
- Patched source archive, diagnostics and APK ZIP are archived in Dropbox and verified:
  - `/NOUS/Builds/APK/Build226-debug-APK-run739.zip`
  - `/NOUS/Builds/Source/Build226-patched-source-run739.zip`
  - `/NOUS/Builds/Diagnostics/Build226-diagnostics-run739.zip`
- This is a CI-generated debug APK, not a release-signed production APK and not yet device-tested.

---

# Build226 Test Report

**Target:** NOUS 1.10.180 / code 226  
**Baseline:** verified Build225 / code 225  
**Current run:** #666 / 47271689778 — pending

## Added tests

1. Only complete zero-priced endpoint records are eligible.
2. Positive, missing and malformed prices are rejected.
3. Tool-capable endpoints are selected from the verified free subset.
4. Stale endpoint metadata cannot authorize a route.
5. Malformed provider tags are rejected.
6. OpenRouter requests pin only verified providers and disable provider fallback.
7. Tool-bearing requests require provider parameter support.
8. Empty allowlists fail closed.
9. Free Only and paid API authorization remain independent.
10. Model-level FREE status cannot bypass missing endpoint verification.
11. Authenticated model discovery uses the key-scoped endpoint.
12. Public catalog discovery is used without a key.

## Previous recovery diagnosis

The original compressed patch had a valid raw DEFLATE termination but invalid trailer metadata and, more importantly, the recovered diff was syntactically malformed at line 521. It was rejected. No source from that diff was applied. The recovery helper was not relaxed.

## Current verification gates

The new direct patcher must pass Python syntax validation, source transformation, Build226 static validator, Kotlin/Android compilation, all unit tests, CodeQL, Android Lint, APK version/hash verification and artifact creation.

## December 4 CI corrections

- Run #656: gzip integrity, patch application and policy validator passed; Kotlin compilation failed due two identical generated `OpenRouterModelCatalog.kt` `allModels()` declarations, with cascading MainActivity type errors.
- Run #661: failed before source validation because the attempted duplicate-declaration normalizer used an over-escaped regex literal. This was a patcher defect, not an Android compiler issue.
- Corrected in commit `413867d9ed618d290f8d7df2ad3e5ae8cc7f483e`: literal prefix matching and newline-safe normalization. Run #666 is pending.
- No Build226 APK is currently verified. Do not treat diagnostics/source archives from failed attempts as a successful build.


## Run #666 — Android build succeeded, two tests failed

- The duplicate model-catalog declaration was removed; Kotlin/Android compilation and APK packaging passed.
- Two legacy `RouterAndExportTest` cases failed because their OpenRouter routes set `isFreeTier = true` but omitted `openRouterAllowedProviders`. Build226 intentionally fails closed without a verified provider allowlist in Free Only mode.
- The patcher now adds `openRouterAllowedProviders = listOf("free-test")` to the two mock routes; validator checks both. Production policy remains unchanged.
- Latest correction commit: `9c9531f889de4470639bb0ae8be53dd62267b31c` (validator comment update after fixture patch). A new CI run is not yet visible.
- No full CI success is claimed.
\n\n## Final CI verification — run #677 (2026-12-04)\n\n<badge>CI PASSED</badge> [Run #677](https://github.com/rjmjr69/Nous/actions/runs/47272899688), commit `8a89fbe3cbac32d370ab7737aa20508c615925f3`, completed successfully.\n\n- Build226 source validation, Kotlin/Android compilation, all unit tests, CodeQL, Android Lint and artifact uploads passed.\n- JUnit: **281 tests across 59 suites; 0 failures, 0 errors, 0 skipped**.\n- Debug APK: **46,094,322 bytes**; SHA-256: `340e32129d9dbbd9fb6993e0f9eb3c59ef5a43e701fd6ad3f2e66fbebd707b78`.\n- APK artifact: [15812192180](https://github.com/rjmjr69/Nous/actions/runs/47272899688/artifacts/15812192180). Diagnostics: [15812811223](https://github.com/rjmjr69/Nous/actions/runs/47272899688/artifacts/15812811223). Patched source: [15812222153](https://github.com/rjmjr69/Nous/actions/runs/47272899688/artifacts/15812222153). Source archive: [15811848514](https://github.com/rjmjr69/Nous/actions/runs/47272899688/artifacts/15811848514).\n- All four artifacts were uploaded and verified in Dropbox: `/NOUS/Builds/APK/Build226-debug-APK-run677.zip`, `/NOUS/Builds/Diagnostics/Build226-diagnostics-run677.zip`, `/NOUS/Builds/Source-Archives/Build226-patched-source-run677.zip`, and `/NOUS/Builds/Source-Archives/Build226-source-run677.zip`.\n- Device acceptance remains outstanding. This is a CI-verified debug APK, not a release-signed or device-tested release.\n

## CI run #739
The corrected patcher and validator passed. Android build/unit tests are running (run ID `47274907710`). Await CodeQL, Android Lint and artifact results; no full pass claim yet.


## Run #739 — Android build and tests passed
Kotlin/Android compilation and unit tests passed. CodeQL and Android Lint remain pending, as do final APK/source artifact verification and workflow completion. No full CI pass is claimed yet.


## Run #739 security milestone
Android build/unit tests passed; CodeQL completed successfully. Android Lint and artifact verification remain pending. Not yet a full CI pass.


## Run #739 quality gates
Build/unit tests, CodeQL and Android Lint passed. Patched source and diagnostics artifacts uploaded; debug APK upload/final status remain pending. Full CI is not yet complete.
