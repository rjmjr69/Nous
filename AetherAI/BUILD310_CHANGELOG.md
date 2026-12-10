# Build310 — cache-aware Fastest OpenRouter routing

**Version:** 1.10.297  
**Version code:** 310  
**Base:** main Build305

## Change

- Replaces explicit `provider.sort: "latency"` in Fastest mode with OpenRouter's `preferred_max_latency` preferences.
- Initial thresholds: p50 2 seconds and p90 5 seconds.
- Smart mode leaves performance preferences unset and uses OpenRouter default adaptive routing.
- Fastest remains a preference, not a guarantee or hard latency SLA.

## Why

OpenRouter's current docs state that explicit provider sorting bypasses its default adaptive router. The default router chooses using measured effective price, throughput, time-to-first-token, reliability and quality, and keeps follow-up conversation requests on the same provider while its prompt cache is warm. A preferred latency threshold preserves default routing while prioritizing providers meeting the threshold.

## Preserved safeguards

- Host-verified `only` provider allowlist remains the hard endpoint restriction.
- `max_price` remains zero for prompt, completion, request and image costs.
- BYOK exclusion confirmation remains mandatory for Free Only.
- `allow_fallbacks` remains constrained by the `only` list.
- Tool calls still require parameter-support filtering.
- No provider order, explicit sort or paid fallback is added.

## Validation

- Tests verify Fastest emits preferred_max_latency p50/p90, Smart emits no preference, and neither uses sort/order.
- Full/Lite tests, Android Lint and debug APK assembly pending.
- No provider, key, budget, paid-use or privacy setting is changed.
