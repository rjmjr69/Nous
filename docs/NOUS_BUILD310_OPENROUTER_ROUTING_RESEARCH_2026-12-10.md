# NOUS Build310 OpenRouter routing research — December 10, 2026

## Finding

PR #47 introduced Fastest mode by sending `provider.sort: "latency"`. That does prioritize the lowest-latency endpoint, but current OpenRouter documentation says any explicit `sort` bypasses the default adaptive router. The default router is now cache-aware: follow-up requests in a conversation stay with the same provider while its prompt cache is warm.

This matters to NOUS because multi-turn assistant conversations and agent tool loops send many requests with a repeated prompt prefix. Losing provider stickiness can reduce prompt-cache reuse, increase cost and make latency less predictable.

## Official documentation

OpenRouter's provider-selection guide states:

- Default routing uses measured effective price, throughput, time to first token, reliability, rate limits and tool-call quality.
- Follow-up requests in a conversation stay with the same provider while its prompt cache is warm.
- Default routing is bypassed by explicit `sort`, `order`, :floor/:nitro shortcuts, or BYOK provider keys.
- `preferred_max_latency` is a soft performance preference. Providers meeting the threshold are preferred; endpoints outside the threshold are deprioritized rather than excluded.
- Percentile latency metrics use a rolling five-minute window; p50 is median, p90 covers 90% of requests.

Official sources:
- Provider selection: https://openrouter.ai/docs/guides/routing/provider-selection
- Routing announcement: https://openrouter.ai/blog/announcements/how-we-rebuilt-provider-routing/

## Build310 policy

Fastest now uses:
```json
{
  "preferred_max_latency": {
    "p50": 2.0,
    "p90": 5.0
  }
}
```

This is a starting preference target, not an SLA or guarantee. The server may still use a slower endpoint if all preferred endpoints are unavailable.

Smart mode omits the preference and uses default adaptive routing.

## Safeguards preserved

- `only` remains a host-generated hard allowlist from the verified free endpoint catalog.
- `max_price` remains zero for prompt, completion, request and image.
- BYOK exclusion confirmation is still required before Free Only routing.
- `allow_fallbacks` remains true only within the `only` list.
- `require_parameters` remains enabled for tool requests.
- No `order`, `sort`, paid endpoint, automatic paid fallback or provider key is introduced.

## Limitations and next measurement

- preferred_max_latency is a soft preference; it cannot promise that every response meets the target.
- Cache stickiness depends on OpenRouter's prompt-cache warm state; NOUS does not persist a provider pin of its own.
- The first implementation uses fixed host-owned p50/p90 thresholds. Future tuning should use sanitized observed latency metadata without storing prompts or user content.
- Validate request JSON and provider attribution against actual OpenRouter responses before calling the optimization complete.
