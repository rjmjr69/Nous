# Build252 Research Report — OpenRouter HTTP Error-Body limit_source Parsing

**Date:** 2026-12-05  
**Branch:** `feature/build252-openrouter-error-body-parser`  
**Base:** Build251 provider diagnostic redaction branch  
**Target:** NOUS 1.10.206 / versionCode 252  
**CI:** patch/validator integration committed; workflow result pending.

## Research question

Does the OpenRouter non-streaming HTTP error path extract `error.metadata.limit_source` from the raw response body using the same conservative classifier that is covered by direct unit tests?

## Existing implementation evidence

Build239 introduced a private `openRouterQuotaScope(code, body)` helper in `OpenAiCompatibleProvider.kt`. It parsed `error.metadata` from a JSON response body, then called `OpenRouterFreeQuotaManager.accountQuotaScope(code, metadata)`.

Build244 made `accountQuotaScope` prioritize explicit OpenRouter `limit_source` values over legacy `provider_code` heuristics:
- OpenRouter account-level free-tier, daily, in-flight, key and credits limits map to account scope.
- `upstream_provider_shared_pool` maps to model/provider scope.
- Unknown values fall back conservatively to the legacy classifier.

Build246 added tests at the router boundary to connect the scope classification to route behavior. Build248 corrected those tests so OpenRouter routes meet the verified Free Only endpoint allowlist and BYOK-disabled confirmation. Build248 CI run #859 passed.

## Identified coverage gap

The classifier unit tests supplied an already-created `JSONObject`, while the router tests supplied an already-classified `quotaScope` on a fake `ProviderException`. Neither layer directly tested the production HTTP-body extraction helper. A regression in JSON nesting/path extraction could therefore bypass otherwise-green classifier and router tests.

## Build252 implementation

- Adds `OpenRouterFreeQuotaManager.accountQuotaScopeFromErrorBody(httpCode, body)`.
- Extracts `error.metadata` defensively from raw JSON.
- Delegates to the established `accountQuotaScope` classifier; it does not duplicate or weaken policy.
- Changes the production non-streaming HTTP helper to use the centralized parser.
- Adds tests for account-level `limit_source`, upstream shared-pool `limit_source`, malformed JSON, missing metadata and legacy fallback behavior.
- Leaves SSE parsing, Free Only eligibility, provider selection, paid-provider controls and tool execution unchanged.

## Evidence classification

- **Verified source fact:** Build239's production HTTP helper parses nested error metadata and calls the classifier.
- **Verified source fact:** Build244 classifies documented explicit `limit_source` values with legacy fallback for unknown values.
- **Verified source fact:** Build248 router-level Free Only regression tests passed.
- **Coverage gap:** raw HTTP error-body extraction was not directly covered by the classifier/router tests described above.
- **Implementation:** Build252 centralizes and tests the raw-body extraction seam.
- **Not yet verified:** Build252 patch, validator, Full/Lite Gradle tests, CodeQL, lint and artifacts.

## Verification gates

1. Build251 redaction patch and tests remain green.
2. Build252 parser patch and validator pass.
3. Account and upstream-pool JSON-body tests pass.
4. Malformed/missing metadata uses the conservative established fallback.
5. Full/Lite APK and tests, CodeQL, lint, diagnostics and artifact metadata pass.
6. Physical-device acceptance remains separate.

## Sources and repository evidence

- `ci/patch_build239_quota.py`: production HTTP and SSE quota classification wiring.
- `ci/patch_build244_openrouter_limit_source.py`: explicit `limit_source` classifier.
- Build246 router-boundary regression patch: `feature/build246-quota-routing-regression`.
- Build248 fixture correction and successful run #859: https://github.com/rjmjr69/Nous/actions/runs/47469571088
- OpenRouter API documentation: https://openrouter.ai/docs/api-reference/errors

## Limits

The tests use synthetic HTTP error-body JSON and unit-level classification; they do not make live OpenRouter requests or prove provider-side quota reporting accuracy. No paid API is called.
