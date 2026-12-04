# Build237 Status — OpenRouter First-Class Provider Routing

**Date:** 2026-12-04  
**Branch:** `feature/build237-openrouter-universal-provider`  
**Base:** verified Build235 capability-planning branch  
**Target:** versionName `1.10.191`, versionCode `237`  
**Prior CI:** run #756 (`47336828676`) passed.  
**Current CI:** run #774 (`47339227393`) in progress after deterministic endpoint-order hardening.

## Implemented

- OpenRouter is a first-class provider through the OpenAI-compatible chat-completions interface.
- Uses OpenRouter's user model catalog when authenticated and the public catalog where appropriate.
- Retrieves per-model endpoint data and evaluates endpoint pricing, provider tag, supported parameters and tool-call support.
- Free endpoint eligibility is fail-closed: all returned pricing values must parse and be zero; missing, malformed, stale or unknown pricing does not qualify.
- Endpoint catalog is bounded and cached for 12 hours; stale data is not trusted for a Free Only decision.
- Free Only requests are constrained with:
  - `provider.order` using the selected free provider slugs in deterministic order.
  - `provider.only` containing only the verified free provider slugs.
  - `provider.allow_fallbacks = false`, preventing fallback to other public providers outside the ordered/allowed list.
  - `provider.max_price` set to zero for prompt, completion, request and image pricing.
- Tool-capable routing requires endpoint support for the request's required parameters; unsupported endpoints are not silently selected.
- Paid authorization remains separate. Free Only remains enforced whenever the Free Only toggle is on or explicit paid-use authorization is absent.
- Provider endpoint list and routing metadata are available for diagnostics; the actual selected endpoint must still be confirmed from the response metadata when available.

## OpenRouter routing semantics verified

Official OpenRouter provider-routing documentation states:
- `order` is a list of provider slugs tried in order.
- With fallbacks disabled and a non-empty order, OpenRouter tries those providers, then eligible private endpoints, and no other public providers.
- `only` is an allowlist.
- `allow_fallbacks` defaults to true, so NOUS explicitly sets false for Free Only routing.

This supports the combined ordered-list + allowlist + no-public-fallback policy. See the research report for direct links.

## CI / artifact history

### Run #756 — passed

- Version 1.10.191 / Build237.
- APK build and unit-test task passed.
- CodeQL passed.
- Android Lint completed successfully; findings remain advisory pending baseline review.
- Debug APK size: 46,127,090 bytes.
- Debug APK SHA-256: `184bd05d185cb1f039d0092ae3c323482c7c5be18359bedaad78a436b623ca56`.
- Debug only; not release-signed or physically device-tested.

Run #756 predates the deterministic `provider.order` test hardening. Its APK is not the final candidate for the current branch head.

### Run #774 — in progress

Adds explicit `provider.order` construction and tests while retaining `only`, zero-price limits and disabled public fallbacks. Do not call the updated candidate complete until the run passes.

## Remaining gates

- Confirm run #774 full CI and unit tests pass.
- Inspect test report counts and exact artifacts/digests.
- Validate real OpenRouter endpoint response metadata with a live key and an explicitly authorized test request.
- Confirm Free Only never reaches a non-zero/unknown-price endpoint.
- Confirm provider outage fails or tries only another verified free endpoint in the configured order.
- Verify actual provider and model IDs in the NOUS diagnostics UI.
- Physical-device test and user acceptance remain pending.
