# NOUS Build320 status — December 10, 2026

## Candidate

- Branch: `privacy/build320-openrouter-strict-request-policy`
- Base: Build319 / `security/build319-owner-provenance-acknowledgement`
- Build319 source base head: `64a22d1434fc932960da6d1838c4b702500c41ea`
- Version: 1.10.307 / versionCode 320
- Main remains Build305 / 1.10.292 / code305.

## Implemented

- Makes the existing owner-controlled OpenRouter strict-privacy preference apply to actual serialized requests.
- Applies `zdr=true` and `data_collection=deny` only when provider is OpenRouter and the owner setting is enabled.
- Applies after Free Only routing config assembly, preserving provider.only allowlist, max_price zero caps, require_parameters and Fastest latency sort.
- Disabled setting leaves default request body unchanged.
- Other providers receive no OpenRouter provider object and no OpenRouter metadata header.
- Exposes buildRequest internally for request-body regression tests.
- Retains selected-endpoint provider/model response attribution.

## Research and limitations

Official OpenRouter docs:
- `provider.only` restricts eligible providers; request routing fails if none are eligible.
- `zdr=true` is a per-request inference routing restriction. Safety Retention endpoints may remain eligible depending on account/guardrail settings; use account privacy settings or a guardrail configured as ZDR only to exclude them.
- `data_collection="deny"` excludes providers that may collect data.
- ZDR does not filter third-party tools/plugins.
- These request fields do not change account-wide privacy settings and are not a compliance guarantee.

References:
- https://openrouter.ai/docs/guides/routing/provider-selection
- https://openrouter.ai/docs/guides/features/zdr

## Validation

- Build319 exact-head push CI #2168 is currently the parent-stack validation gate; PR CI #2169 was cancelled and is not counted as a pass.
- Build320 exact-head Full/Lite tests, Android Lint, Full/Lite APK assembly and artifact upload are pending.
- Physical-device and live OpenRouter request acceptance remains outstanding.
- No Build320 APK or green validation is claimed yet.

## Safety

No new provider, paid behavior, credential, permission, tool or external-write capability. Free Only hard caps and allowlists remain in place; fallback is only within the allowlist. Draft only; no merge, signing or distribution.
