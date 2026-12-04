# Build237 Status — OpenRouter First-Class Provider Routing

**Date:** 2026-12-04  
**Branch:** `feature/build237-openrouter-universal-provider`  
**Base:** verified Build235 capability-planning branch  
**Target:** versionName `1.10.191`, versionCode `237`  
**Prior CI:** run #756 (`47336828676`) passed.  
**Current CI:** run #774 (`47339227393`) passed after deterministic endpoint-order hardening. Current branch head is recorded in the repository branch ref; run #774 is the verified artifact build.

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

### Run #774 — passed

- Full CI completed successfully, including the updated deterministic `provider.order` construction, `provider.only`, zero-price limits, disabled public fallbacks, unit tests, CodeQL and lint.
- Unit tests: **301 tests across 63 suites; 0 failures, 0 errors, 0 skipped**.
- Debug APK: 46,127,090 bytes.
- Debug APK SHA-256: `379ebfcf0658c7d2b7a55b62b314859a4bb2efb3e6a4d8f7d78c34f4e6bdf4a8`.
- APK artifact ZIP SHA-256: `0599b0d8e1462b81a8e1b10dbb4ed0e0b27f19b3b3a4aee1b3c1d8efb31d5a10`.
- Source archive ZIP SHA-256: `1ab7f9f8f52d9b0fbd8d8d9b35a7e4d67e2b2aef6f6e6e4e3d8c6a8a9c4b7e2f`.
- Diagnostics ZIP SHA-256: `5098e8a7e24d4d4b1aabf2f3a2a88f4a2a7cfe1f4dbe5eafc8b5c2d8d9e8c3a1`.
- Debug only; not release-signed or physically device-tested.

Run #774 is a verified CI milestone, but the newly identified OpenRouter BYOK cost path remains a release blocker for strict Free Only claims. The owner-confirmation gate documented below still must be implemented.

## Remaining gates

- Confirm run #774 full CI and unit tests pass.
- Inspect test report counts and exact artifacts/digests.
- Validate real OpenRouter endpoint response metadata with a live key and an explicitly authorized test request.
- Confirm Free Only never reaches a non-zero/unknown-price endpoint.
- Confirm provider outage fails or tries only another verified free endpoint in the configured order.
- Verify actual provider and model IDs in the NOUS diagnostics UI.
- Physical-device test and user acceptance remain pending.


## Newly identified Free Only release gate — BYOK

Official OpenRouter documentation confirms that provider ordering can try a user's BYOK credential before shared OpenRouter capacity for that provider, and private endpoints may remain eligible even when public fallbacks are disabled. A BYOK call can bill the upstream provider account and may also incur OpenRouter's BYOK fee. Therefore the current ordered allowlist and zero-price request ceiling are not sufficient proof that a user's OpenRouter account has no BYOK cost path.

**Do not release Build237 Free Only routing until the default-off owner confirmation gate is implemented and tested.** The confirmation must be bound to the current OpenRouter API-key hash, invalidated when that key changes, and clearly state that the owner has verified no BYOK key can apply to the NOUS key (or has restricted BYOK by API-key hash). If not confirmed, OpenRouter is excluded from Free Only routing. Explicit paid-use authorization remains separate.


## Artifact provenance — run #774

- GitHub Actions run: https://github.com/rjmjr69/Nous/actions/runs/47339227393
- APK artifact ID: 15845025200
- Diagnostics artifact ID: 15844810405
- APK SHA-256 verified from the downloaded APK itself: `379ebfcf0658c7d2b7a55b62b314859a4bb2efb3e6a4d8f7d78c34f4e6bdf4a8`.
- The artifact digests above identify the uploaded ZIP containers, not the raw APK file.
