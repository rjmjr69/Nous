# Build320 — OpenRouter strict privacy request enforcement

**Version:** 1.10.307  
**Version code:** 320  
**Base:** Build319 owner provenance candidate, source head 64a22d1434fc932960da6d1838c4b702500c41ea

## Purpose

Make the existing owner-controlled OpenRouter strict-privacy setting effective on the serialized network request, rather than leaving it only as a preference/UI state.

## Implemented

- Exposes the OpenAI-compatible provider's request builder internally for deterministic serialized-request tests.
- Applies `OpenRouterPrivacyRoutingPolicy` to the actual request body only when provider ID is OpenRouter and the owner-enabled setting is true.
- Applies the privacy object after routing config construction so it preserves existing Free Only provider allowlist, zero-price caps, require_parameters and Fastest latency sort.
- Sends `provider.zdr=true` and `provider.data_collection="deny"` when enabled.
- Disabled strict privacy leaves standard provider defaults untouched.
- Strict privacy does not inject OpenRouter fields or metadata headers into other OpenAI-compatible providers.
- Preserves OpenRouter selected-endpoint response metadata opt-in header and actual provider/model attribution already present in Build318.

## Research and limitations

OpenRouter documents `provider.zdr` as request-level inference routing restriction and `data_collection="deny"` as exclusion of providers that may collect data. Request-level `zdr=true` follows account/guardrail Safety Retention policy: it may still allow Safety Retention endpoints unless the owner's OpenRouter privacy settings or guardrail is set to ZDR only. ZDR applies to inference routing, not third-party tools/plugins. This is not an account-wide configuration, compliance guarantee, or assurance about tools outside the inference request.

Sources:
- https://openrouter.ai/docs/guides/routing/provider-selection
- https://openrouter.ai/docs/guides/features/zdr
- https://github.com/OpenRouterTeam/docs/blob/main/guides/routing/provider-selection.mdx

## Regression tests

- Strict privacy reaches actual serialized Smart-mode request.
- Strict privacy merges with Free Only allowlist, zero-price caps, Fastest latency sort and safe failover.
- Disabled strict privacy leaves provider request defaults untouched.
- OpenRouter metadata header is present only for OpenRouter.
- Strict privacy does not inject OpenRouter provider fields or metadata header into other providers.

## Validation

- Build319 base must pass its own exact-head validation.
- Build320 exact-head Full/Lite tests, Android Lint and Full/Lite APK assembly are pending.
- No Build320 green CI or APK is claimed until exact-head workflow passes.
- Physical-device and live OpenRouter request acceptance remain outstanding.

No new paid behavior, provider, credentials, tool permission, external-write capability or automatic fallback outside the verified allowlist. Draft only; no merge, signing or distribution.
