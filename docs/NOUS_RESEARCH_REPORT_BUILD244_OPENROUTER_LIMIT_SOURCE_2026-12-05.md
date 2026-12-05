# Build244 Research — OpenRouter Limit-Source-Aware Failover

**Date:** 2026-12-05  
**Target:** NOUS 1.10.198 / Build244  
**Branch:** `feature/build244-openrouter-limit-source-intelligence`

## Question
Can NOUS distinguish OpenRouter account-wide free-tier throttling from an individual upstream provider capacity limit while preserving Free Only?

## Vendor documentation read
OpenRouter's November 11, 2026 rate-limit guide documents `error.metadata.limit_source` and says applications should branch on this field rather than human-readable remedy text. It distinguishes:
- `openrouter_free_tier_per_minute`: account-wide free-model limiter; switching free model IDs does not bypass it.
- `upstream_provider_shared_pool`: upstream provider capacity; another eligible provider may be tried.
- `openrouter_in_flight_budget`, `openrouter_key_limit`, `openrouter_credits`: account/key/budget constraints, not ordinary model-capacity errors.
The guide documents `X-RateLimit-Reset` as Unix milliseconds and warns that failed requests may count against the daily free allowance. It notes 20 RPM is a conservative point where 429s may begin, not a hard deterministic count.

OpenRouter's tool-calling guide confirms tool support is per-model, the app executes model-requested tools, calls can be parallel, and streaming deltas must be fully accumulated before execution.

## NOUS source finding
Build239's `OpenRouterFreeQuotaManager.accountQuotaScope` uses the legacy `provider_code` heuristic and does not prioritize `limit_source`. Tests did not cover the current explicit values. This can misclassify an upstream provider 429 as account-wide when provider metadata is missing, or misclassify an account limiter when a provider code is present.

## Build244 change
The new classifier prioritizes documented `limit_source` values:
- Account scope: free-tier per-minute/daily, in-flight budget, key limit and credits.
- Model/provider scope: upstream shared pool.
- Unknown values: retain the conservative legacy fallback.
Regression tests cover explicit mappings and unknown-value fallback. No paid fallback is introduced. Free Only must continue to block any paid model even when upstream free capacity is unavailable.

## Evidence limits
Vendor-authored operational evidence, not an independent benchmark. No owner API key was used; no live requests or physical-device tests were run. New limit-source values may appear; unknown values retain legacy behavior.

## Sources read
- OpenRouter, “LLM API Rate Limits: How to Fix OpenAI and Claude 429 Errors,” 2026-11-11, full sections on limit_source, reset headers and provider-pool scope: https://openrouter.ai/blog/tutorials/llm-api-rate-limits/
- OpenRouter, “Tool Calling Across Any Model,” updated 2026-09-24, full sections on tool arrays, streaming deltas and model support: https://openrouter.ai/blog/tutorials/tool-calling/
- OpenRouter free model collection and current rate-limit summary: https://openrouter.ai/collections/free-models/
- NOUS source: `ci/build239/OpenRouterFreeQuotaManager.kt`, `ci/build239/OpenRouterFreeQuotaManagerTest.kt`, `ci/patch_build239_quota.py`.

## Confidence and next work
High confidence that explicit limit_source should take precedence over provider_code. Medium confidence for exhaustive enum coverage. Next: full CI, tests with mocked account/upstream metadata, then reconcile the separately CI-verified Build214 tool runtime against Build243 without merging or overwriting either line.
