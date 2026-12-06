# NOUS Provider Privacy and Pollinations Image Authentication Research — December 6, 2026

**Purpose:** Record current official API behavior that affects NOUS Free Only routing, strict privacy, and Quest-only image generation. This is implementation guidance, not a claim that provider-side settings have been configured.

## Executive decisions

1. Keep OpenRouter strict privacy as a request-level constraint, but explain that it is not sufficient by itself to exclude Safety Retention endpoints. The owner's OpenRouter account/workspace privacy setting must also be ZDR-only.
2. Keep Free Only as a separate billing rule: only verified zero-priced provider endpoints, zero maximum prices, and provider fallback disabled. Privacy and cost controls must not weaken one another.
3. Continue requiring Pollinations to issue a user-authorized `sk_` secret key and to verify `questPollenOnly=true` from the server's key-inspection endpoint before every generation. A `pk_` App Key is only an OAuth client identifier and must never be used as the generation credential.
4. The current device-flow sign-in remains supported by Pollinations, but Android is a native app and should evaluate Authorization Code + PKCE with the system browser as the preferred future flow. Do not switch until an exact Android redirect URI is registered and callback/state/PKCE tests pass.
5. Scope Pollinations keys to image models only, with a short expiry and a low owner-approved budget; do not request account-administration scopes. If Quest-only status cannot be verified, do not generate.

## OpenRouter: strict privacy

The current NOUS policy adds these request fields under the OpenRouter `provider` object when strict privacy is enabled:

- `zdr: true` — route only to Zero Data Retention endpoints.
- `data_collection: "deny"` — exclude providers that may store data.

The current policy intentionally preserves any existing provider allowlist, price ceiling, sort preference and fallback setting. Free Only independently sets `allow_fallbacks: false` and zero maximum prices.

**Important limitation:** OpenRouter's current routing guide states that `zdr: true` can still use Safety Retention endpoints if the account/workspace privacy setting is not configured as ZDR-only. Those endpoints may retain prompts for abuse screening. NOUS cannot inspect or verify the owner's account-level privacy setting through the chat-completions request. The app must therefore display this caveat and must not call strict privacy a compliance certification or absolute zero-retention guarantee.

Current UI wording should communicate:
- NOUS requests ZDR endpoints and providers that deny data collection.
- Owner must set OpenRouter account/workspace privacy to ZDR-only to exclude Safety Retention.
- NOUS cannot verify that account-level setting.
- If no eligible endpoint remains, the request fails closed instead of relaxing privacy.

### Cost and provider routing

OpenRouter's default router may balance price, latency, throughput and reliability across eligible providers. NOUS must not rely on the default router for Free Only eligibility. It should derive an allowed-provider list from a fresh endpoint catalog and independently verify all required price dimensions before constructing the request.

Free Only requirements:
- Verified zero prompt, completion, request and image prices for each allowed endpoint.
- `max_price` set to zero for each relevant price dimension.
- `allow_fallbacks: false`.
- No automatic model-level fallback to a paid model.
- Actual provider and model attribution captured from the response, not inferred from the requested model.
- Missing, stale, malformed or incomplete catalog data means no eligible route.

References:
- Provider Routing: https://openrouter.ai/docs/guides/routing/provider-selection
- Provider Selection course: https://learn.openrouter.ai/courses/control-routing/provider-selection
- Model routing overview: https://openrouter.ai/blog/insights/model-routing/

## Pollinations: Quest-only image generation

Current official Pollinations documentation distinguishes two credential types:

| Credential | Purpose | NOUS policy |
|---|---|---|
| `pk_` App Key | Public client identifier used as OAuth `client_id` | Never send as image-generation bearer credential |
| `sk_` secret key | User-authorized generation credential | Accept only after server-side inspection and Quest-only verification |

The current implementation:
- Uses the documented device authorization flow to obtain a user-authorized `sk_` key.
- Stores the returned key in the encrypted provider-key vault.
- Inspects `https://gen.pollinations.ai/account/key` before image generation.
- Requires a valid, unexpired secret key, server-attested Quest-only status, a positive remaining budget, and permitted healthy image models.
- Blocks keys that can use paid balance; no image request is sent.
- Reads the live official image model catalog and admits only healthy, non-paid-only models.
- Uses the response `x-model-used` header for actual model attribution.
- Does not silently fall back to Gemini, OpenRouter or another potentially paid image route.

### Authentication flow recommendation

Pollinations documents:
- Authorization Code + PKCE for web applications.
- Device flow for CLI/headless tools; device flow remains supported for legacy and compatible clients.
- A native app receives a scoped user-authorized `sk_` token after user consent.
- Users can restrict the key by model category/model ID, expiry and budget, and can revoke it.

Android is a native public client. RFC 8252 recommends Authorization Code + PKCE, using the system browser rather than an embedded WebView. NOUS currently uses device flow, which Pollinations still supports and which avoids requiring an embedded browser. Treat this as a future hardening opportunity, not a blocker for current Quest-only enforcement.

Before migrating:
1. Owner registers a Pollinations App Key and exact Android redirect URI.
2. Implement system-browser Authorization Code + PKCE with fresh verifier/challenge and cryptographically random state.
3. Validate exact callback URI and state; exchange code with the original verifier and redirect URI.
4. Never log, place in a URL, or persist the PKCE verifier outside its short-lived authorization state.
5. Request only the image model category, no account keys/machines permissions, a short expiry, and a conservative owner-approved budget.
6. Store the resulting `sk_` only in encrypted storage; never store the `pk_` as the generation credential.
7. Inspect the resulting key; require `questPollenOnly=true`, valid expiry and allowed image model scope.
8. Test denial, timeout, callback mismatch, duplicate parameters, expired code, token revocation and Quest-only false.

### Image model catalog

Pollinations now uses canonical `publisher/model` IDs, while aliases may remain valid in generation requests. Catalog clients must match canonical IDs and aliases and must not assume old brand fields. `GET /image/models` supports the `source=official` filter and returns current model capability, health, paid-only and pricing information.

The current NOUS catalog uses:
- `black-forest-labs/flux.1-schnell`
- `tongyi-mai/z-image-turbo`

Both remain present in the current official documentation. Continue using the live catalog as the authority; do not hardcode assumptions about availability or price. If the catalog is unavailable or the selected model is unhealthy/paid-only, fail closed.

References:
- Authentication: https://github.com/pollinations/pollinations/blob/main/gen.pollinations.ai/src/docs/authentication.md
- BYOP / OAuth docs: https://gen.pollinations.ai/docs
- Image generation: https://github.com/pollinations/pollinations/blob/main/gen.pollinations.ai/src/docs/image-generation.md
- API model catalog and schema: https://gen.pollinations.ai/docs?format=json
- OAuth 2.0 for Native Apps (RFC 8252): https://oauth.net/2/native-apps/

## Implementation checklist

- [x] OpenRouter request sets `zdr=true` and `data_collection=deny` when strict privacy is enabled.
- [x] Free Only routing independently pins verified zero-price providers, sets zero price ceilings and disables fallback.
- [x] Pollinations generation requires a server-inspected `sk_` key and Quest-only attestation.
- [x] Image catalog is live, official-source filtered and rejects unhealthy/paid-only models.
- [x] Actual image model attribution reads `x-model-used`.
- [ ] Owner verifies OpenRouter account/workspace privacy is set to ZDR-only.
- [ ] Physical phone test verifies Quest-only key creation, image generation and truthful blocked state when Quest-only is false.
- [ ] Evaluate/register Android redirect URI and migrate Pollinations to Authorization Code + PKCE.
- [ ] Confirm a least-privilege image-only key can be created with no account-management permissions.
- [ ] Capture a successful image artifact and verify no paid fallback or placeholder-only result.

## Non-goals

- Do not make NOUS pay for Pollinations or OpenRouter usage automatically.
- Do not enable a paid fallback when Quest-only or Free Only fails.
- Do not use a developer-owned secret key embedded in the APK.
- Do not claim that request-level ZDR alone is a complete retention guarantee.
