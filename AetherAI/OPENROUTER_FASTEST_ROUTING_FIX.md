# OpenRouter Fastest Routing Policy Fix

## Finding
`OpenRouterProviderRoutingPolicy.sortForRoutingMode()` already maps the user's “Fastest” mode to OpenRouter's `sort: "latency"`, but the Free Only request builder did not pass that value into `buildProviderConfig`. The policy helper was therefore dead code and OpenRouter Free Only requests silently used its default endpoint selection instead of the selected Fastest preference.

## Change
- Pass the validated routing-mode sort into the provider request configuration.
- Keep `allow_fallbacks=false`, the verified provider allowlist, zero max-price caps and existing tool-parameter requirement unchanged.
- Smart mode continues to omit the sort field and use OpenRouter's default behavior.

## Tests
- Fastest and case-insensitive fastest map to latency.
- Smart maps to no explicit sort.
- Provider config contains latency only when selected.
- Existing free-only, allowlist, max-price and no-fallback tests remain.

## Safety
No new provider, paid route, fallback, permission, external write or background task is introduced. This is a request-policy fidelity fix only.


## December 10, 2026 — Build310 superseding correction

The original Build47 implementation used `provider.sort: "latency"` for Fastest. OpenRouter's current documentation states that explicit `sort` bypasses its default adaptive router, while default routing pins follow-up conversation requests to the same provider while the prompt cache is warm. Build310 replaces explicit sorting with `preferred_max_latency` percentile preferences (p50 2s, p90 5s). These are soft preferences, not hard limits; endpoints outside the thresholds remain eligible. The verified `only` allowlist and zero-price `max_price` caps remain the hard free-only constraints, and fallback remains limited to that allowlist.

See `docs/NOUS_BUILD310_OPENROUTER_ROUTING_RESEARCH_2026-12-10.md`. This is a refinement of Fastest behavior, not a relaxation of Free Only or privacy controls.
