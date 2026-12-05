# Build244 Research Report — OpenRouter Limit-Source-Aware Failover

**Date:** 2026-12-05  
**Branch:** `feature/build244-openrouter-limit-source-intelligence`  
**Target:** NOUS 1.10.198 / versionCode 244  
**Research standard:** `docs/NOUS_RESEARCH_STANDARDS.md`

## Question
Can NOUS safely distinguish OpenRouter's account-wide free-tier throttling from an individual upstream provider's capacity limit, without ever bypassing Free Only or using a paid model automatically?

## Direct source findings
OpenRouter's November 11, 2026 rate-limit guide documents `error.metadata.limit_source` and explicitly recommends branching on that field rather than human-readable remedy text. It distinguishes:
- `openrouter_free_tier_per_minute`: OpenRouter's account-wide free-model limiter; changing to another free model does not evade it.
- `upstream_provider_shared_pool`: a provider's shared capacity pool; another eligible provider may serve the same model.
- `openrouter_in_flight_budget`, `openrouter_key_limit`, `openrouter_credits`: account/key/budget constraints that must not be treated as ordinary model capacity.

The same guide documents `X-RateLimit-Reset` as a Unix timestamp in milliseconds and recommends honoring reset timing rather than rapidly retrying. It reports failed requests can count against the free daily allowance, and notes the limiter can admit slightly more than 20 requests/minute before rejecting; 20 RPM is a conservative safety threshold, not an exact deterministic cutoff.

OpenRouter's tool-calling guide confirms:
- The app, not the model, executes tool requests.
- Tool calls are an array; multiple calls can occur in one response.
- Streaming tool calls arrive as deltas and must be fully accumulated before execution.
- Tool support varies per model and should be checked via catalog `supported_parameters`.
These are already represented in the Build214 tool-loop branch, but that branch is separate from the Build242/243 lineage and must be reconciled before any integration.

## Existing NOUS code evidence
Build239's `OpenRouterFreeQuotaManager.accountQuotaScope` uses `provider_code` as a legacy heuristic. It does not first inspect `limit_source`. Build239 tests cover a generic 429 and provider_code fallback, but not the newly documented explicit limit_source values. This leaves avoidable ambiguity in routing decisions.

## Build244 implementation
- Read explicit `limit_source` before the legacy `provider_code` heuristic.
- Treat OpenRouter free-tier per-minute/daily, in-flight budget, key limit and credits as account-scoped.
- Treat upstream shared-pool exhaustion as model/provider-scoped.
- Preserve legacy fallback for unknown/future values.
- Add regression tests for explicit mappings and unknown-source compatibility.
- No paid fallback or automatic account-policy change is introduced.

## Important Free Only rule
An upstream provider-capacity error may be retried only against a different provider/model route that remains eligible under the user's existing settings. A free model must never fall back to a paid model under Free Only. Account-scoped free-tier limits must block all :free models for the reset window; switching model IDs cannot bypass the account limit.

## Evidence limitations
- OpenRouter's rate-limit article is vendor-authored and dated November 11, 2026. Its experiment details are useful operational evidence but are not an independent benchmark.
- No live API call was made using the owner's credentials.
- No production traffic or physical-device retry behavior was tested.
- OpenRouter may add new limit_source values; unknown values intentionally retain conservative legacy behavior.

## Sources read
1. OpenRouter, “LLM API Rate Limits: How to Fix OpenAI and Claude 429 Errors,” 2026-11-11, full page sections on limit_source, reset headers, free-tier account scope and upstream provider pools: https://openrouter.ai/blog/tutorials/llm-api-rate-limits/
2. OpenRouter, “Tool Calling Across Any Model: Write the Loop Once, Swap the Model String,” updated 2026-09-24, sections on tool-call arrays, streaming deltas, unsupported models and app-owned execution: https://openrouter.ai/blog/tutorials/tool-calling/
3. OpenRouter Free Models collection, rate-limit and daily cap details: https://openrouter.ai/collections/free-models/
4. NOUS source: `ci/build239/OpenRouterFreeQuotaManager.kt`, `ci/build239/OpenRouterFreeQuotaManagerTest.kt`, and `ci/patch_build239_quota.py` on the Build243 baseline.

## Confidence and follow-up
- High confidence that explicit `limit_source` should take precedence over `provider_code`, based on current vendor documentation and the existing NOUS classifier.
- Medium confidence on exact future enum coverage; unknown values remain safely mapped through legacy behavior.
- Next: run full CI; test account-wide blocking and upstream-only failover with mocked metadata; then reconcile the separately CI-verified Build214 tool runtime against Build243 without merging or overwriting either branch.
