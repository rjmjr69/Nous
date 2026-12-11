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


## Live documentation review addendum — December 6, 2026, 5:50 PM EST

This addendum records a fresh review of the current official provider documentation. It supersedes any older wording below where the two differ.

### OpenRouter ZDR: current three-tier model and exceptions

The current OpenRouter ZDR documentation defines three endpoint data-policy tiers:

1. **ZDR:** no routine storage of prompts/responses after processing, subject to the documented CSAM screening and legal-preservation exception.
2. **Safety Retention:** OpenRouter or a provider may retain prompts and responses from any request, whether or not a request was flagged, solely to detect, investigate and prevent abuse; this tier is not used for model training.
3. **Retention and Training:** data may be stored and used for training under the provider's policy.

Important implementation consequences:

- `provider.zdr=true` follows the account and guardrail choice. It can still route through Safety Retention endpoints if the owner allows them.
- Self-serve accounts default to allowing Safety Retention unless the owner explicitly chooses **ZDR only**. Enterprise accounts default to ZDR only.
- Safety Retention controls are separate for Google and All Other model groups. A strict configuration must exclude Safety Retention for both relevant groups, not just set the request flag.
- `data_collection=deny` and `zdr=true` are complementary controls, not synonyms. The former filters data-collection/training policies; the latter applies endpoint retention eligibility. Neither should be described as an account-level setting.
- ZDR applies to provider inference routing. It does not automatically cover plugins, web search, external tools, tool backends or other services that receive user content.
- OpenRouter documents in-flight CSAM screening for ZDR traffic; content flagged as potential CSAM may be retained for human review, reporting and legal preservation. Do not describe ZDR as an absolute no-retention guarantee.

**NOUS product language:** retain the concise `ZDR REQUESTED` indicator. Explain that NOUS sends both `zdr=true` and `data_collection=deny`, but cannot verify the account/guardrail Safety Retention choices. Explicitly distinguish model inference from external tools and avoid a blanket privacy guarantee. If a future policy requires ZDR-only account settings and they cannot be verified, disclose the limitation rather than claiming compliance.

### Pollinations: current app-key and user-key semantics

The current official Pollinations documentation confirms:

- `pk_` is a publishable App Key/client identifier. It is optional for user sign-in and may provide app attribution/name; it is not a generation credential. Sending it as an API request key returns HTTP 401.
- `sk_` is the user-authorized secret key used for generation requests.
- Device authorization remains documented and supported. Authorization Code + PKCE is the current documented flow for web applications; the existing NOUS Android device flow remains supported and should not be replaced until a native redirect URI, state, PKCE and callback validation are fully tested.
- Key restrictions can include model categories or explicit model IDs, expiry and a budget. Pollinations warns that the final charge can exceed the pre-request estimate/budget check. Treat this as an estimate/preflight constraint, not an absolute spend ceiling.
- The Quest-only server attestation remains the critical paid-balance boundary. A healthy model with `paid_only=false` does not, by itself, prove the user's key cannot spend from paid balance.

**NOUS product and security consequences:**

- Continue to accept only a user-authorized `sk_` for image generation; never use `pk_` as a bearer credential.
- Keep `questPollenOnly=true` mandatory before generation and fail closed when it is false, missing, stale or unverifiable.
- Continue restricting the live catalog to healthy, non-paid-only models and matching canonical IDs/aliases.
- Do not claim a configured budget is a guaranteed maximum final charge. The Quest-only attestation and user's balance policy remain separate controls.
- No automatic purchase, top-up, paid-balance fallback or key-policy broadening is permitted.

### Current source-code cross-check

The current Build299 feature line still:
- sends `zdr=true` and `data_collection=deny` through `OpenRouterPrivacyRoutingPolicy`;
- preserves pre-existing provider allowlists, price ceilings, fallback policy and sort preferences;
- parses Pollinations image model IDs from `name` (or `id` fallback), aliases, `paid_only`, health and image pricing;
- requests `https://gen.pollinations.ai/image/models?source=official` without following redirects;
- blocks unknown, unhealthy and paid-only models; and
- requires the server-attested Quest-only key policy before generation.

The model parser does not depend on the legacy `brand` field. If future UI needs a publisher label, parse the current `publisher` field separately; do not use publisher identity as a substitute for the actual inference provider.

### Official references reviewed

- OpenRouter ZDR policy and exceptions: https://openrouter.ai/docs/guides/features/zdr
- OpenRouter provider selection fields: https://openrouter.ai/docs/guides/routing/provider-selection
- OpenRouter ZDR endpoint catalog: https://openrouter.ai/api/v1/endpoints/zdr
- Pollinations API and authentication: https://gen.pollinations.ai/docs
- Pollinations API schema: https://gen.pollinations.ai/docs?format=json
- OAuth 2.0 for Native Apps (RFC 8252): https://oauth.net/2/native-apps/

### Follow-up engineering items

- [ ] Add a concise Work Center disclosure that ZDR is requested, account-level Safety Retention is unverified, and external tools have separate retention policies.
- [ ] Preserve the distinction between request-level ZDR, account/guardrail ZDR-only and data-collection denial in settings and diagnostics.
- [ ] Verify whether the current OpenRouter account has ZDR-only selected for both Google and All Other model groups; this is an owner account setting, not something NOUS can infer.
- [ ] Keep Pollinations Quest-only attestation mandatory and explain that a key budget is an estimate/preflight limit, not a guaranteed final-charge ceiling.
- [ ] Retest device-flow denial, expiry, revocation, redirects and Quest-only false on a physical Android device.


## Build301 source audit — OpenRouter credential redirect policy (December 6, 2026)

A fresh audit of the OpenRouter HTTP clients found that the quota/key metadata client and chat-completion client already disabled both OkHttp redirect modes, but two catalog clients did not:

- `OpenRouterModelCatalog` attaches the user's Bearer key to `/api/v1/models/user`.
- `OpenRouterEndpointCatalog` attaches the user's Bearer key to per-model `/endpoints` requests.

Both clients previously used OkHttp's default redirect-following behavior. Build301 (PR #41) now sets `followRedirects(false)` and `followSslRedirects(false)` on both clients while preserving existing timeouts and request URLs. The existing unsuccessful-response path rejects unexpected 3xx responses. Regression tests inspect both actual clients and assert both flags are disabled.

**Security invariant:** every NOUS HTTP client that sends an OpenRouter Bearer key must reject redirects. Do not re-enable redirects for convenience. If an endpoint legitimately changes host, implement an explicit allowlisted destination and a deliberate credential-forwarding decision; never forward the owner key to an arbitrary Location.

Build301 CI was in progress at the 6:05 PM EST checkpoint. See [Build301 live status](NOUS_STATUS_2026-12-06_BUILD301.md) and [PR #41](https://github.com/rjmjr69/Nous/pull/41).


## Build301 complete exact-head CI milestone — December 6, 2026, approximately 6:20 PM EST

Both Build301 workflow events now passed on exact head `ab37d27251fac0909c582eaa6cc35709aa4fe341`:
- PR run #47713578141 (run #1688): success.
- Push run #47713572635 (run #1687): success.
- Each run passed source verification, Full/Lite unit tests, Full/Lite Android Lint, Full/Lite debug APK assembly, APK metadata, source archive, diagnostics/test/lint reports and artifact uploads.
- Each run: Full 596/596 tests across 101 suites; Lite 596/596 across 101 suites; zero failures/errors.
- PR run #1688 Full APK SHA-256 `514b781d0e18cd3515cab4a024e2c238b57558be308328ecd47cb41de9d450aa`; Lite `0db085b72f9855c68f1dfba76fb79ed43c100ef3e8d52de592ac0e6e745af4db`.
- Push run #1687 Full APK SHA-256 `a7e11a651850e92cf9c6fb94445800dfa8c0000a4a3f525338511825b4fb92eb`; Lite `3ae5143066ba5774915269bb4c0e0261b057ea6eabeacd5397db4ec0d57c8507`.
- Both sets are debug APKs, not release-signed. Artifacts are present on GitHub Actions and have not been uploaded to Dropbox in this session.

Official OpenRouter API reference for listing model endpoints explicitly documents Bearer authentication for `GET /api/v1/models/:author/:slug/endpoints`. Therefore the Build301 fix preserves the Authorization header but disables redirect following, rather than removing required authentication. Reference: https://openrouter.ai/docs/api/api-reference/endpoints/list-endpoints.


## Build302 — OpenRouter endpoint health telemetry research (December 6, 2026)

The official OpenRouter model endpoint-list API response documents provider-level fields including:
- provider status;
- uptime windows (5 minutes, 30 minutes and 1 day);
- latency percentiles (p50/p75/p90/p99) for a recent window;
- throughput percentiles (p50/p75/p90/p99) for a recent window;
- provider name, pricing, supported parameters, context and completion limits.

Build302 parses and persists those optional fields in OpenRouterEndpointCatalog. It validates uptime as 0–100 and latency/throughput as finite, non-negative values within a defensive upper bound. Old persisted endpoint entries without a health object restore with an empty health snapshot.

**Important:** OpenRouter's sample response documents numeric status codes but does not define their enum semantics in the endpoint reference. NOUS retains the raw code and does not label it as healthy/degraded/offline. Health telemetry is informational only in Build302; it does not affect route order, eligibility, Free Only, price verification, tool support or fallback. Any future ranking policy requires a separate evidence-based design, calibration and tests.

Official reference: https://openrouter.ai/docs/api/api-reference/endpoints/list-endpoints  
Build302 implementation: PR #42, branch feature/build302-openrouter-endpoint-health-intelligence. Exact-head push #47714720766 pending and PR #47714725780 queued at the 6:25 PM EST checkpoint.


## Build303 — Model Manager endpoint health display (December 6, 2026)

Build303 surfaces the Build302 endpoint health snapshot below the live OpenRouter catalog summary in Model Manager. It displays provider name, raw status code, 30-minute uptime, p50 latency and p50 throughput when available; it caps the visible list at four endpoints for compact layouts. Missing/stale snapshots are explicitly reported as unavailable.

The presentation helper deliberately renders status as a numeric code rather than inferring healthy/degraded/offline. It does not manufacture missing metrics. This is read-only UI; health remains informational and does not alter provider route order, Free Only, price verification, tool eligibility or fallback.

PR #43: https://github.com/rjmjr69/Nous/pull/43  
Exact head: aa651b8cc60536d56ac2e042e5f936d1f4757d2d  
Push #47715066618 and PR #47715079160 were in progress at the 6:30 PM EST checkpoint.


## December 11, 2026 — Pollinations native OAuth research update

See NOUS_BUILD338_POLLINATIONS_NATIVE_OAUTH_DESIGN_2026-12-11.md. Official discovery advertises authorization-code and device-code grants, PKCE S256 and no token-endpoint client secret. Pollinations recommends Authorization Code + PKCE for new web integrations and device flow for CLI/headless clients. For Android, RFC 8252 supports the system-browser + PKCE pattern, but native redirect URI support must be verified before implementation.

Critical unresolved contract: current NOUS Build281 policy expects questPollenOnly from GET /account/key; the current public Account docs describe validity/type/permissions but do not document that field. Verify it with the provider before relying on it. If absent or unverifiable, fail closed. A user budget is not a hard cap because the provider docs state the final charge can exceed the budget. Do not substitute budget, paid_only=false or consent UI for Quest-only attestation.
