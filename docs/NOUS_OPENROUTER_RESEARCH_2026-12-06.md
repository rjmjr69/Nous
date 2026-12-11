

## December 6, 2026 — official free-tier and privacy recheck

Current OpenRouter documentation confirms:
- Free model variants ending in `:free` are currently limited to 20 requests/minute and 50 requests/day; the daily cap rises to 1,000 only after the account has purchased $10 of credits. Failed attempts count toward the daily cap. This is an external provider limit, not a guarantee of availability.
- Other $0-priced models that do not use the `:free` variant can still require a funded account and may have provider-specific rate limits. Do not equate `$0` with guaranteed eligibility.
- `openrouter/free` selects among currently available free models and filters for requested capabilities such as image input, tool calling and structured outputs; the actual model and context window can vary per request.
- OpenRouter says prompt/response retention is off by default unless users opt into logging/product use or content is flagged for CSAM review. Request metadata such as token counts and latency is retained. Safety-retention endpoints may retain prompts/responses; ZDR-only filtering is the control for excluding those endpoints. Provider-level policies still matter.

NOUS implications:
- Keep Free Only as the default and do not purchase credits or enable paid routes automatically.
- Count failed requests against the free daily quota; use bounded retry/backoff, caching and request deduplication.
- Use current catalog/endpoint metadata, not hard-coded model lists. Check exact feature support and endpoint pricing before routing.
- In strict-privacy mode, require compatible provider endpoint policies and fail closed when none qualify; do not silently drop ZDR or data-collection restrictions.
- Report actual provider/model IDs, endpoint policy and quota failure reason in diagnostics.

Official references: [OpenRouter free models](https://openrouter.ai/collections/free-models), [Free Models Router](https://openrouter.ai/openrouter/free), [OpenRouter data collection](https://openrouter.ai/docs/guides/privacy/data-collection), [OpenRouter pricing](https://openrouter.ai/pricing).
# NOUS OpenRouter Research — December 6, 2026

## Executive conclusion

NOUS should treat OpenRouter as a first-class, model-catalog-driven provider, but never trust a model alias or catalog label alone to establish cost, capability or actual route. Keep the app's own Free Only and paid authorization checks as the primary policy boundary. Use live account metadata before paid requests and report the actual resolved model/provider after every response.

## 1. Current account and quota metadata

OpenRouter's key endpoint is documented at:

- https://openrouter.ai/docs/api/api-reference/api-keys/get-current-key
- https://openrouter.ai/docs/api-reference/limits

Relevant fields include:
- usage_monthly: account key's monthly spend/usage.
- limit_remaining: remaining key-level spend limit; nullable can represent no configured cap.
- effective_budget.remaining_usd: remaining effective budget when a budget is configured.
- free_model_daily_requests: account-specific free-model daily request count/limit metadata.
- Additional day/week/month usage and BYOK information may be present.

Implementation guidance:
1. Normalize only the fields NOUS needs; never persist or log the raw API key response.
2. Treat null as a distinct state, not zero. For example, a null limit may mean unlimited, while a missing or malformed required usage field means unverified.
3. Cache briefly (target 1–5 minutes) and fail closed for paid routing when required metadata is stale or unavailable.
4. Use server-reported free quota when present; do not hard-code one daily limit as an account entitlement.
5. Keep a local sliding request window as an additional conservative guard against bursts and stale account metadata.

## 2. Free model policy

OpenRouter documents free model variants using the :free suffix. Published limits include 20 requests/minute and 50 requests/day for accounts below the qualifying credit threshold; accounts with at least $10 in purchased credits receive a higher documented daily allowance of 1,000 requests. Failed attempts count toward the daily allowance. The catalog and account response are authoritative for current availability; these published values are explanatory defaults, not entitlement constants.

Reference: https://openrouter.ai/collections/free-models

NOUS requirements:
- Free Only means zero-priced route and provider eligibility must be proven, not inferred from a model name alone.
- Keep BYOK disabled for free-only OpenRouter routes unless the owner explicitly configures a supported exception.
- Enforce account daily quota and local RPM limits before dispatch.
- Do not automatically switch to a paid variant after a free model returns 429, 402 or quota exhaustion.
- Do not interpret "no budget configured" as permission to spend.

## 3. Dynamic aliases and actual route attribution

OpenRouter's openrouter/free alias can select a free model dynamically. This is useful for resilient free routing, but NOUS must record the resolved model/provider returned by the API. The alias alone is not a meaningful diagnostic identity.

The OpenRouter provider routing algorithm is dynamic and can consider effective price, throughput, latency, failure/rate-limit state and tool-call quality. A configured provider order can change routing behavior; use explicit provider ordering only when deterministic selection is required and its tradeoffs are understood.

References:
- https://openrouter.ai/docs/guides/routing/provider-selection
- https://openrouter.ai/docs/api-reference/overview
- https://openrouter.ai/docs/guides/routing/provider-routing

Required diagnostics per response:
- requested model ID or alias
- actual resolved model ID
- actual serving provider
- OpenRouter request ID
- selected route policy and allowed provider set
- attempts and fallback reason
- prompt/completion/total tokens
- reported cost and currency/credits
- whether route was Free Only, paid-authorized or local

Never display a requested alias as if it were the model that served the response.

## 4. Paid spend guard

Before paid dispatch:
1. Require explicit owner setting allowing paid use.
2. Reject when Free Only is enabled.
3. Verify model pricing from a fresh catalog record. Unknown/malformed pricing is not free.
4. Fetch current key spend and effective budget metadata.
5. Enforce the app's local monthly budget and OpenRouter key/effective budget.
6. Reject when metadata is stale, malformed, depleted or cannot be checked.
7. After response, record actual cost and request ID with bounded deduplication.

A positive remaining budget is not itself proof that a request is affordable. If NOUS later adds request-cost estimation, compare the estimate with remaining budget before dispatch. The provider remains responsible for enforcing its own account limits.

Reference: https://openrouter.ai/docs/api/api-reference/api-keys/get-current-key

## 5. Catalog and modality policy

Model records should include:
- model ID and display name
- prompt/completion and all additional pricing components
- input/output modalities
- supported_parameters (especially tools)
- context length
- maximum completion tokens
- provider availability/eligibility
- catalog retrieval time and freshness

Treat every price key as potentially billable. If a new price field is added by the provider and NOUS cannot parse it, classify the model as UNKNOWN rather than FREE. Do not let a text-only model inherit image capability from a provider-wide flag when model-specific modality metadata exists.

References:
- https://openrouter.ai/docs/api-reference/models
- https://openrouter.ai/docs/features/multimodal
- https://openrouter.ai/docs/features/tool-calling

## 6. Tests required for every provider release

- Missing, stale and malformed account metadata.
- Null limit_remaining vs explicit zero.
- Effective budget absent, positive and depleted.
- Free model daily quota and local RPM exhaustion.
- Failed requests counting against quota.
- :free model eligibility with BYOK disabled.
- Paid route blocked in Free Only and when paid authorization is false.
- Unknown/new pricing component fails closed.
- Actual resolved model/provider differs from requested alias.
- Model-specific image capability overrides provider-wide support.
- Tool-capable vs non-tool model catalog metadata.
- Request ID deduplication and monthly totals after recent-history trimming.
- No paid fallback after a free route quota error.

## 7. NOUS current implementation status

Build286 selectively ports the OpenRouter paid-spend preflight and persistent monthly usage ledger from PR #7 while retaining Build285 model modalities/context/capability metadata. Build286 also updates catalog pricing classification to inspect every pricing key. Exact-head Full/Lite CI and provider tests remain required before acceptance.

Relevant source areas:
- OpenRouterFreeQuotaManager
- OpenRouterUsageLedger
- OpenRouterModelCatalog
- OpenAiCompatibleProvider
- OpenRouterProviderRoutingPolicy
- QuotaAwareRouter

## Related mobile security references

- Android security tips: https://developer.android.com/privacy-and-security/security-tips
- Android WebView native bridge risks: https://developer.android.com/privacy-and-security/risks/insecure-webview-native-bridges
- OWASP MASVS: https://mas.owasp.org/MASVS/03-Using_the_MASVS/


## 8. Updated provider-routing behavior and privacy controls — December 6

OpenRouter's current adaptive routing behavior matters to NOUS's route design:
- With no explicit provider sort or provider order, OpenRouter uses its adaptive router.
- `provider.only` and `provider.ignore` constrain the eligible set while allowing the router to choose within that set.
- `provider.order` bypasses the adaptive router and tries providers in the specified order.
- `provider.sort` explicitly prioritizes price, throughput or latency and therefore replaces the default adaptive selection behavior.
- For sensitive requests, the request-level provider object supports `zdr: true` and `data_collection: "deny"`; this restricts eligible endpoints according to the provider's published data policies. It does not override account-level settings or independently establish a legal compliance guarantee.

Official references:
- Provider selection and adaptive routing: https://learn.openrouter.ai/courses/control-routing/provider-selection
- OpenRouter routing redesign: https://openrouter.ai/blog/announcements/how-we-rebuilt-provider-routing/
- ZDR and data collection controls: https://openrouter.ai/blog/insights/ai-data-residency/
- Current pricing and Free plan limits: https://openrouter.ai/pricing

NOUS Build290 now preserves OpenRouter's adaptive router in Smart mode and uses `provider.only` (not `provider.order`) to enforce the verified free-endpoint allowlist. Fastest mode explicitly uses `provider.sort: "latency"`; the free allowlist, zero price caps and `allow_fallbacks: false` remain in force.

Build292 adds an owner-controlled, opt-in strict privacy switch that merges `zdr: true` and `data_collection: "deny"` into the request's existing provider object. The switch is off by default. It preserves Free Only, price caps, no-fallback and latency preferences. If no endpoint meets the combined restrictions, NOUS fails closed rather than relax the request. Source head 50aa023de37afdc31b5d9ca0c865d86c234327981b passed Full/Lite CI, Lint and debug APK assembly (run #1380); the follow-up changelog commit is being revalidated in run #1393. This is a provider-routing request, not a claim that NOUS can verify every provider's internal data-handling practices.

## 9. Latest implementation status

- Build289 / PR #13: encrypted owner-private note action; exact-head CI run #1364 passed (574 Full + 574 Lite tests).
- Build290 / PR #14: adaptive OpenRouter provider selection and actual route attribution; exact-head CI run #1356 passed (573 Full + 573 Lite tests).
- Build291 / PR #16: explicit-intent chat access to one owner-approved encrypted note; exact-head CI run #1372 passed.
- Build292 / PR #17: strict privacy request policy passed Full/Lite CI, Android Lint and Full/Lite debug APK assembly on source head 50aa023de37afdc31b5d9ca0c865d86c234327981b (run #1380). A changelog-only follow-up commit is being revalidated in run #1393. Device and real-provider acceptance remain outstanding.


## Additional review work — December 6

- PR #7 source migration: fixed the backup export boundary so the AES-GCM 16-byte authentication tag is included in the ciphertext/Base64 size cap; removed disabled automatic vault-mirroring callers that still eagerly serialized conversation history despite an empty passphrase; launch backup discovery now recognizes v4 and reads candidates through a bounded streaming reader. New boundary/discovery tests were added. Exact-head Full/Lite CI run #1392 is in progress.
- Build292: strict OpenRouter privacy request policy passed run #1380 on source head 50aa023de37afdc31b5d9ca0c865d86c234327981b; a changelog-only follow-up is being validated in run #1393.


### Exact-head revalidation — December 6
- Build290 follow-up current PR head 049655341118ef23446b46e6a07ac6c44d8a3129 passed run #1382 (Full/Lite tests, Lint, debug APKs, source archive and diagnostics).
- Build291 follow-up current PR head 4f60dedc2f48438818e63bc7cb0a84f90f46c60d passed run #1381 (Full/Lite tests, Lint, debug APKs, source archive and diagnostics).


### Build292 exact-head validation complete
- Current PR #17 head 2bb33a7bad1e7e66903874e67beb02eacac2dbba passed run #1393. Full/Lite unit tests, Android Lint, Full/Lite debug APK assembly, source archive and diagnostics succeeded. Real OpenRouter endpoint acceptance and handset UI acceptance remain open.


### Build292 diagnostics refinement — December 6
- Live Context and Copy Diagnostics now include the OpenRouter strict-privacy setting state (ZDR and data-collection denial requested) alongside actual provider/model, routing mode, eligible routes, Free Only and fallback state. This makes the owner-controlled privacy constraint visible in the same diagnostic artifact used to inspect route attribution.
- Exact-head validation of the diagnostics UI and changelog is pending in run #1410; previous Build292 source and docs head passed run #1393.


### Build292 diagnostics validation complete
- Exact PR #17 head 433f3144f2d28b8e38f8496a74e92c6cd5f48d1a passed run #1410. Strict-privacy state is visible in Live Context and Copy Diagnostics beside actual provider/model, route mode, eligible route order, Free Only and fallback state. Full/Lite tests, Lint, APK assembly, source archive and diagnostics passed.


## December 10, 2026 — Build320 strict privacy request wiring

Build320 applies the existing owner-controlled OpenRouter strict privacy option to the actual serialized request body after routing config assembly. When enabled, it sets `provider.zdr=true` and `provider.data_collection=deny` while preserving the `only` allowlist, zero-price `max_price`, `require_parameters` and Fastest `sort=latency`. Disabled mode leaves provider defaults untouched. Other OpenAI-compatible providers receive no OpenRouter privacy fields or metadata header.

Request-level `zdr=true` restricts inference to ZDR endpoints but may still permit Safety Retention endpoints according to account/guardrail settings. To exclude Safety Retention, the account privacy setting or guardrail must be configured as ZDR only. `data_collection=deny` excludes providers that may collect data. ZDR does not filter third-party tools/plugins. These request fields do not alter account-wide settings or provide a compliance guarantee.

Sources: https://openrouter.ai/docs/guides/routing/provider-selection ; https://openrouter.ai/docs/guides/features/zdr ; https://github.com/OpenRouterTeam/docs/blob/main/guides/routing/provider-selection.mdx


## December 10, 2026 — adaptive routing and warm-cache affinity

OpenRouter's updated routing documentation says explicit `provider.sort` or `provider.order` bypasses its adaptive routing. The default router considers effective price, TTFT/latency, throughput, reliability, rate limits and tool-call quality; follow-up requests stay with the original provider while the prompt cache is warm. `provider.only` narrows the candidate set without replacing adaptive routing when multiple providers remain. `preferred_max_latency` is a soft preference: endpoints meeting the percentile threshold are preferred and slower endpoints are deprioritized, not excluded. Build325 uses `preferred_max_latency.p90=3.0` for Fastest while preserving the Free Only hard allowlist and zero-price caps. This is a preference, not an SLA or hard timeout.

Official references:
- https://openrouter.ai/docs/guides/routing/provider-selection
- https://openrouter.ai/blog/announcements/how-we-rebuilt-provider-routing/
- https://openrouter.ai/blog/tutorials/prompt-caching-sticky-routing/
- https://openrouter.ai/blog/insights/reliability-failover/
