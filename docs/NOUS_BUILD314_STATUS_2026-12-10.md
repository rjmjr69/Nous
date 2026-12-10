# NOUS Build314 status — December 10, 2026

## Candidate
- Branch: `security/build314-openrouter-strict-privacy-request-wiring`
- Base: Build311 candidate branch `security/build311-provenance-overflow-latch`
- Version: 1.10.301 / versionCode 314.
- Purpose: ensure the persisted owner-controlled Strict provider privacy switch reaches actual OpenRouter HTTP request payloads.

## Finding
Source inspection confirmed:
- MainActivity reads `OpenRouterPrivacyRoutingPolicy.isEnabled(prefs)` and passes it into `ChatOptions.openRouterStrictPrivacy`.
- Settings screen persists the switch through `OpenRouterPrivacyRoutingPolicy.setEnabled`.
- `OpenRouterPrivacyRoutingPolicy.apply` correctly merges `zdr=true` and `data_collection=deny` into an existing provider object.
- But `OpenAiCompatibleProvider.buildRequest` assembled the OpenRouter payload and did not call the apply helper. Thus the UI and diagnostics could show strict privacy enabled without the request carrying those filters.

## Additional integration finding
The Build311 base is 35 commits behind and 89 ahead of main. Its OpenRouter provider config still used provider.order and disabled fallbacks, while main had already moved to provider.only with adaptive Smart, explicit Fastest latency sort and fallback only inside the verified allowlist. The first Build314 test caught the missing latency sort. Build314 now ports the current mainline routing policy and tests Smart/Fastest behavior.

## Implemented
- Apply the privacy policy to the actual OpenRouter payload after existing routing configuration is assembled.
- Preserve Free Only allowlists, zero-price caps, allowed-provider fallbacks and Fastest latency sort.
- Keep strict privacy opt-in; disabled mode adds no provider privacy object to standard requests.
- Make request builder module-internal for payload-level regression testing.
- Add tests for strict Smart mode, strict Free Only + Fastest mode and disabled mode.
- Add non-OpenRouter regression: enabling the OpenRouter strict-privacy option does not inject OpenRouter provider fields or metadata headers into another provider's request.
- Version 1.10.301 / code 314.
- Add Build314 to push and PR workflow filters.

## Research
OpenRouter's Oct 28, 2026 router update: explicit sort overrides default adaptive routing; `only` restricts candidate providers while allowing adaptive selection; warm-cache conversations may remain pinned to their initial provider. Strict request-level ZDR and data-collection denial remain distinct from account-level privacy configuration.
- https://openrouter.ai/blog/announcements/how-we-rebuilt-provider-routing/
- https://learn.openrouter.ai/courses/control-routing/provider-selection
- https://openrouter.ai/docs/guides/routing/provider-selection

## Validation
- Earlier exact-head runs #2044, #2045 and #2049 were cancelled after subsequent source commits; none validates the latest source.
- A new non-OpenRouter privacy-scope regression was added in commit 6f822766390d74a13dcc2a6a8f60e1b44464ecc5. Fresh exact-head push/PR CI is required; no Build314 APK is claimed until Full/Lite tests, Android Lint and debug assembly pass.
- Build310 push #2014 and PR #2015 passed; Build311 PR #2011 passed.
- Build312 PR #2019 and Build313 PR #2023 status are being tracked separately.
- No merge, release signing, distribution or physical-device acceptance is claimed.

## Safety
This sends the already owner-enabled request flags. It does not enable the switch by default, change account settings, prove ZDR-only, guarantee legal compliance, change paid authorization or expand tools.


## Additional mainline preservation — provider attribution
The Build311 base lacked mainline PR #49's OpenRouter response metadata header and selected-endpoint parser. Build314 restores the OpenRouter-only `X-OpenRouter-Metadata: enabled` header, selected provider/model extraction from `openrouter_metadata.endpoints.available[]`, legacy fallback, and streaming metadata merge. Tests verify selected endpoint precedence and actual request header scope. This is part of the 35-commit mainline drift audit; the branch is still not fully synchronized with main.
