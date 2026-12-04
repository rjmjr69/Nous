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
