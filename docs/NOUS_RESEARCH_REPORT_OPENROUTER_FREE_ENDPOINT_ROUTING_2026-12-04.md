# Research Report — OpenRouter Free Endpoint Routing for NOUS

**Date:** 2026-12-04  
**Build:** 237 (1.10.191 / 237)  
**Research scope:** OpenRouter model and endpoint discovery, pricing classification, provider ordering, failover controls and Free Only enforcement.

## Executive findings

1. OpenRouter exposes a model catalog and a per-model endpoint catalog. NOUS must inspect the endpoint-level price and supported-parameter data, not rely only on a model-level price label.
2. OpenRouter's `provider.order` can explicitly order provider slugs. `provider.only` is an allowlist. `allow_fallbacks` defaults to true; NOUS explicitly disables public fallbacks for Free Only requests.
3. A zero-price decision must be fail-closed. Unknown, missing, malformed, stale or non-zero endpoint pricing must not be treated as free.
4. Tool-capable routing must verify that the selected endpoint supports the request's tool-call parameters; otherwise the router must not assume tool compatibility.
5. Paid API authorization remains separate from Free Only. A user may configure a paid key without authorizing automatic paid use.

## Official OpenRouter API evidence

### 1. Model catalog

**OpenRouter, “List all models and their properties.”**  
https://openrouter.ai/docs/api/api-reference/models/get-models

The model catalog returns model identifiers, architecture/modality data, pricing and supported parameters. The `/api/v1/models` endpoint is suitable for discovery, but its model-level pricing is not enough to choose a specific provider endpoint.

### 2. Endpoint catalog

**OpenRouter, “List endpoints for a model.”**  
https://openrouter.ai/docs/api/api-reference/models/get-endpoints

The endpoint catalog provides provider-specific endpoint information, including pricing and supported parameters. NOUS uses this endpoint-level data to build a bounded allowlist.

### 3. Provider routing controls

**OpenRouter, “Provider Routing / Provider Selection.”**  
https://openrouter.ai/docs/guides/routing/provider-selection

The official guide documents:
- `order`: ordered list of provider slugs to try.
- `only`: list of provider slugs allowed for the request.
- `allow_fallbacks`: whether backup providers may be used; default is true.
- `max_price`: per-request maximum price constraints.

The guide also states that with a non-empty `order` and fallbacks disabled, OpenRouter tries the ordered providers, then eligible private endpoints, and no other public providers. This is the desired behavior for NOUS Free Only routing.

### 4. Pricing semantics

**OpenRouter, model pricing documentation.**  
https://openrouter.ai/docs/guides/overview/models

The pricing object includes prompt, completion, request, image and other modality/feature charges. A value of `"0"` indicates that feature is free. Some endpoints may also provide conditional pricing overrides; consumers must inspect the current endpoint record and not assume a free model label means every endpoint or feature is free.

**NOUS consequence:** a free endpoint must have parseable zero pricing for every returned pricing field. Missing or malformed pricing is UNKNOWN, not free. If a feature has a non-zero price, the endpoint is not free for that request.

## Build237 implementation

- Retrieves the user model catalog and per-model endpoint records.
- Parses endpoint pricing with decimal-safe handling.
- Requires all returned prices to be zero before a provider tag is considered free.
- Uses a bounded endpoint catalog and a 12-hour cache; stale cache entries do not authorize Free Only routes.
- Builds a deterministic ordered list of eligible free providers.
- Sends `provider.order`, `provider.only`, `provider.allow_fallbacks=false`, and zero `provider.max_price` constraints.
- Requires tool-support compatibility before using tool-capable endpoints.
- Keeps paid-use authorization separate from provider configuration and Free Only selection.
- Rejects UNKNOWN and PAID endpoints under Free Only policy.

## Newly identified BYOK cost boundary — release blocker

**OpenRouter, “BYOK — Bring Your Own Keys to OpenRouter.”**  
https://openrouter.ai/docs/guides/overview/auth/byok

The current official BYOK guide clarifies that:
- A BYOK key is an upstream provider credential and can incur charges on the user's provider account; OpenRouter also describes a 5% BYOK fee against the equivalent OpenRouter price.
- When `provider.order` names a provider for which the account has a BYOK key, OpenRouter tries that BYOK endpoint before OpenRouter shared capacity for that provider.
- With fallbacks disabled and a non-empty `order`, OpenRouter still keeps private endpoints eligible; only other public providers are excluded.
- BYOK keys can be filtered by OpenRouter API-key hash through the BYOK management API, but that management API is a separate privileged interface.

**Security consequence:** `provider.order`, `provider.only`, `allow_fallbacks=false` and zero `max_price` are not, by themselves, sufficient proof that no BYOK credential will be used. NOUS cannot assume an ordinary inference API key can inspect the account's BYOK configuration.

**Required Build237 follow-up:** add an owner-controlled, default-off confirmation bound to the current OpenRouter API key hash. Under Free Only, OpenRouter is not an eligible route until the owner confirms that no BYOK keys can apply to that key (or that BYOK keys are restricted to exclude it). Changing the OpenRouter API key invalidates the confirmation. The UI must explain that adding/changing BYOK settings later requires clearing and re-confirming. Paid-use authorization remains a separate control. If the confirmation is absent, NOUS must skip OpenRouter under Free Only and use another verified free provider or fail closed.

This confirmation is an owner attestation, not machine verification. A stronger future integration could use the OpenRouter BYOK management API with a separately protected management credential, but NOUS must not request or store such a credential merely to enable ordinary inference.

## Important routing nuance

Setting `allow_fallbacks=false` without a provider order would be too restrictive for the desired free failover behavior. The combined configuration is intentional:
- `order` chooses the order of verified free providers.
- `only` restricts the allowed public provider set.
- `allow_fallbacks=false` prevents fallback to other public providers outside that set.
- zero `max_price` adds an additional request-level cost ceiling.

The current Build237 hardening adds `order` and corresponding tests while preserving the allowlist and no-public-fallback guard.

## Risks and unresolved items

- Pricing is dynamic and provider endpoint availability can change. The 12-hour cache is a bounded performance optimization, not an authorization source after expiry.
- A provider may report a zero base price but expose modality-specific or conditional charges. The parser must treat every returned pricing field and applicable override as relevant.
- Private endpoints/BYOK may remain eligible under OpenRouter semantics. NOUS must not claim that public provider restrictions govern the user's private endpoints; user-configured private endpoints are a separate trust boundary and must be explicitly identified.
- OpenRouter API changes may alter catalog fields or routing semantics. Keep schema tests and current-doc checks in the research protocol.
- Live endpoint behavior cannot be fully verified without an OpenRouter key and an explicitly authorized request. CI validates request construction and policy logic, not real billing behavior.
- Do not claim actual selected provider based only on request order. Prefer response metadata such as the provider/model fields returned by OpenRouter.

## Reproducibility

- OpenRouter model catalog: https://openrouter.ai/api/v1/models
- OpenRouter endpoint catalog: https://openrouter.ai/api/v1/models/{author}/{slug}/endpoints
- OpenRouter model catalog docs: https://openrouter.ai/docs/api/api-reference/models/get-models
- OpenRouter endpoint docs: https://openrouter.ai/docs/api/api-reference/models/get-endpoints
- Provider routing docs: https://openrouter.ai/docs/guides/routing/provider-selection
- Pricing object: https://openrouter.ai/docs/guides/overview/models
