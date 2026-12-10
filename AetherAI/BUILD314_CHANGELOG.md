# Build314 — OpenRouter strict privacy request wiring

**Version:** 1.10.301  
**Version code:** 314  
**Branch:** security/build314-openrouter-strict-privacy-request-wiring

## Finding
The Settings screen persisted the owner-controlled Strict provider privacy switch and MainActivity passed it into ChatOptions, but OpenAiCompatibleProvider did not apply OpenRouterPrivacyRoutingPolicy to the actual request payload. The UI/diagnostics could therefore report the switch as enabled without sending its request-level filters.

## Change
- Apply `zdr: true` and `data_collection: "deny"` to OpenRouter request payloads when `ChatOptions.openRouterStrictPrivacy` is enabled.
- Apply after provider routing configuration is assembled so privacy filters merge with existing `only` allowlists, zero-price caps, `allow_fallbacks`, and explicit latency sort rather than replacing them.
- Keep strict privacy opt-in; disabled mode leaves standard provider defaults unchanged.
- Expose request builder as module-internal for focused payload-level tests.
- Add integration tests for Smart/standard strict privacy, Free Only + Fastest merge, and disabled mode.
- Verify a strict OpenRouter privacy preference does not inject provider fields or OpenRouter metadata headers into non-OpenRouter provider requests.
- No account-level ZDR guarantee is inferred. Request-level ZDR can still permit Safety Retention depending on account/workspace settings; data-collection denial is complementary, not equivalent.

## Research
OpenRouter's October 28, 2026 routing update says explicit `provider.sort` overrides its default adaptive router, while `provider.only` narrows candidates for the adaptive router. It also notes warm prompt-cache conversations may remain pinned to their initial provider. NOUS keeps Smart unset, Fastest explicit latency sort, Free Only allowlists and owner-controlled privacy filters.
- https://openrouter.ai/blog/announcements/how-we-rebuilt-provider-routing/
- https://learn.openrouter.ai/courses/control-routing/provider-selection
- https://openrouter.ai/docs/guides/routing/provider-selection

## Validation
Previous runs #2044/#2045/#2049 were cancelled after subsequent source commits. Fresh exact-head Full/Lite tests, Android Lint and Full/Lite debug APK assembly are required; no pass is claimed.


## Provider attribution preservation

The Build311 base also lacked mainline PR #49's OpenRouter metadata opt-in and selected endpoint parsing. Build314 restores the OpenRouter-only `X-OpenRouter-Metadata: enabled` request header and selected endpoint provider/model parsing from `openrouter_metadata.endpoints.available[]`, preferring `selected=true` and falling back to legacy top-level metadata. Tests cover selected provider/model, fallback, unknown provider, streaming metadata merge and actual request header scope.
