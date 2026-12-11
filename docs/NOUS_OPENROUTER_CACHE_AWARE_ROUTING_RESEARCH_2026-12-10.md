# OpenRouter cache-aware Fastest routing research — December 10, 2026

## Executive finding
NOUS previously mapped the user's Fastest mode to `provider.sort: "latency"`. Current OpenRouter documentation says an explicit `provider.sort` or `provider.order` bypasses its adaptive provider router. The current default router weighs effective price, throughput, time-to-first-token/latency, reliability, rate limits and tool-call quality. OpenRouter also keeps follow-up requests on the original provider while its prompt cache is warm.

The provider-selection guide documents `preferred_max_latency` as a soft preference. Endpoints meeting the threshold are preferred; endpoints missing it are moved later rather than removed. Therefore, `preferred_max_latency: {"p90": 3}` can bias a Fastest request toward low-latency providers without replacing the adaptive router or creating a hard availability cutoff.

## Implemented experiment in Build325
- Fastest sets `preferred_max_latency.p90 = 3.0` seconds.
- Smart leaves `preferred_max_latency` unset.
- No `sort` or `order` is emitted.
- The hard Free Only `only` provider allowlist remains.
- `allow_fallbacks=true` remains constrained by `only`.
- `max_price` remains zero for prompt, completion, request and image.
- Tool requests still require provider parameter support.
- Owner-controlled strict privacy is applied after route config assembly, preserving `zdr=true` and `data_collection="deny"`.
- Invalid/non-finite latency preferences are ignored rather than emitted.

## Trade-offs and boundaries
- The 3-second p90 value is a soft preference, not an SLA, timeout or provider exclusion.
- A provider outside the preferred latency target remains eligible as a fallback if all preferred providers fail.
- Free Only's hard allowlist and zero-price cap remain the spending controls; latency preference does not authorize paid endpoints.
- Default cache affinity depends on OpenRouter's conversation/session routing behavior. Build325 does not add a persistent session identifier; NOUS avoids introducing a new cross-request tracking value.
- Actual provider choice, prompt-cache hits and cost must be verified from response metadata/usage when available; local tests only verify the emitted request policy.

## Official sources
- Provider selection and `preferred_max_latency`: https://openrouter.ai/docs/guides/routing/provider-selection
- Current routing behavior and cache-aware follow-ups: https://openrouter.ai/blog/announcements/how-we-rebuilt-provider-routing/
- Prompt caching and sticky routing/session_id: https://openrouter.ai/blog/tutorials/prompt-caching-sticky-routing/
- Soft latency preference example: https://openrouter.ai/blog/insights/reliability-failover/

## Validation
Build325 automated CI is pending. Do not claim real cache hits, measured latency improvement, or actual provider affinity until verified against returned metadata and a live multi-turn session.
