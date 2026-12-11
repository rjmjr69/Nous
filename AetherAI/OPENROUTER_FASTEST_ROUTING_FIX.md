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


## December 10, 2026 follow-up — cache-aware Fastest

The original fix correctly wired the explicit `sort: latency` field into Fastest. OpenRouter's routing engine has since evolved: current official docs say explicit `sort` bypasses adaptive routing, while the default router balances effective price, latency, throughput, reliability and tool-call quality and keeps follow-up requests on the original provider while its prompt cache is warm. Build325 supersedes the original Fastest implementation with a soft `preferred_max_latency.p90=3.0` preference. This keeps the verified Free Only `only` allowlist, zero-price caps, allowlisted fallback and strict privacy filters while avoiding explicit `sort` and `order`. See `docs/NOUS_OPENROUTER_CACHE_AWARE_ROUTING_RESEARCH_2026-12-10.md`.
