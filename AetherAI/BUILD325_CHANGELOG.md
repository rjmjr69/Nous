# Build325 — OpenRouter cache-aware Fastest routing

Version: 1.10.312 / versionCode 325

## Changes
- Replaces explicit provider.sort=latency in the Free Only Fastest route with OpenRouter's soft preferred_max_latency p90 preference (3 seconds).
- Leaves provider.sort and provider.order unset so OpenRouter's adaptive routing algorithm remains active.
- Preserves the host-verified provider.only allowlist, allow_fallbacks within that allowlist, max_price prompt/completion/request/image caps of zero, and require_parameters for tool calls.
- Strict privacy remains applied after provider configuration, so zdr and data_collection constraints are not replaced by the new preference.
- Adds tests for Fastest/Smart differences, adaptive-routing preservation, hard free-only caps and invalid/non-finite preference rejection.

## Why
OpenRouter's current routing documentation says explicit sort/order bypasses its adaptive routing. Default routing weighs effective price, latency, throughput, reliability and tool-call quality, and keeps follow-up requests on a provider while its prompt cache is warm. preferred_max_latency is a soft preference: endpoints outside the threshold are deprioritized, not excluded.

## Scope
No new provider, paid route, model, credential, permission, network endpoint, session identifier or fallback authorization. The 3-second p90 value is a soft preference, not a hard timeout or latency guarantee.

## Validation
Pending exact-head Full/Lite tests, Android Lint, APK assembly, source archive and PR CI. No release or device acceptance claimed.
