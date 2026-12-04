# Research Report — OpenRouter Free-Model Quota and Rate-Limit Safety

**Date:** December 4, 2026  
**Workstream:** Build239  
**Evidence classification:** OpenRouter's official API specification is vendor primary documentation. Context7 was used for the project's resolved OkHttp API usage; no additional dependency is introduced.

## 1. Official API contract

OpenRouter's current Limits documentation specifies three distinct enforcement families:

- Credit limits return HTTP 402 and can be inspected through `GET /api/v1/key` and `limit_remaining`; error metadata includes `limit_source`.
- Workspace/key budget limits return HTTP 403 and expose `budgets`, `effective_budget`, and metadata identifying the limit source.
- Request-rate limits return HTTP 429. Free-model and key-management errors carry `X-RateLimit-Limit`, `X-RateLimit-Remaining`, and `X-RateLimit-Reset` headers.

The key metadata response includes `data.free_model_daily_requests` with `used`, `limit`, and `remaining`. It also includes `is_free_tier`, but the API schema defines that field as whether the user has paid for credits before—not as a direct Free-plan or BYOK eligibility flag. The daily free-model ceiling is selected by all-time credits purchased independently of `is_free_tier`.

Official source: https://openrouter.ai/docs/api/api-reference/limits  
Current source file: https://github.com/OpenRouterTeam/docs/blob/main/api_reference/limits.mdx

## 2. Documented free-model limits

For model variants whose model ID ends in `:free`, the current documentation states:

| All-time credits purchased | Requests per minute | Requests per UTC day |
|---|---:|---:|
| Below 10 credits | 20 | 50 |
| At least 10 credits | 20 | 1,000 |

The documentation further notes that the higher daily ceiling is currently granted from 9 credits to absorb rounding/top-up fees. The `free_model_daily_requests` field is the source of the daily counter and ceiling. It does not expose the per-minute counter. Some accounts/endpoints and BYOK requests are exempt; NOUS must not assume exemption from a model label alone.

Additional API keys do not increase the platform rate limit; OpenRouter governs capacity globally and has model-specific limits. Other applications or keys can consume shared capacity that NOUS cannot see locally. Therefore the local 20-RPM guard is a conservative client-side supplement, not a replacement for the server's account counter.

## 3. Distinguishing platform limits from upstream provider limits

OpenRouter documents two sources of HTTP 429:

1. OpenRouter platform limits: free-model per-minute/day caps, key-management caps, per-IP burst limits, or DDoS protection. The error metadata typically contains `error_type=rate_limit_exceeded`; the response carries `X-RateLimit-*` headers.
2. Upstream provider limits/capacity: the error metadata carries `provider_code` when available. OpenRouter may automatically try other providers for the same model before returning the error.

The distinction is operationally important. Rotating through additional models after an account-level 429 does not solve the platform limit and wastes requests. Conversely, a provider-specific capacity 429 may justify trying another independently verified zero-priced endpoint. Build239 assigns account scope when a 429 has no upstream `provider_code`, and model scope when it does. If the platform response supplies a reset time, NOUS honors it; otherwise the local block is conservative.

The documentation also describes mid-stream errors: an upstream/platform error may arrive as an SSE `error` object with `finish_reason=error` after the HTTP response has already started with status 200. Build239 explicitly parses these events so a mid-stream 429 cannot be mistaken for a successful empty response.

## 4. Design consequences

- Query the documented key metadata endpoint with the ordinary inference key; do not request or store an OpenRouter Management API key for quota monitoring.
- Bind the local quota cache to a SHA-256 fingerprint of the current inference key; never persist the raw key in the quota manager.
- Refresh the server daily counter no more than once per five minutes; preserve the more restrictive of server and locally reserved remaining counts within a UTC day.
- Enforce one persisted 20-RPM sliding window across all `:free` model variants. A wall-clock rollback or unknown/stale snapshot fails closed.
- If the daily remaining count is zero, do not try a different OpenRouter free model. If an account-level 429/402/403 occurs, block all further OpenRouter model routes for that request and allow only other independently eligible providers.
- A provider-scoped 429 can still try another verified zero-price endpoint, subject to the same account-level request budget.
- Do not use `is_free_tier` as a quota-tier or BYOK inference.
- Keep the price allowlist, BYOK attestation and paid-use authorization independent from quota status. A quota allowance is not cost authorization.

## 5. Implementation API check

The resolved project dependency graph in Build237 diagnostics identifies OkHttp **4.12.0**. Context7's OkHttp documentation was consulted for `Request.Builder`, synchronous `newCall(...).execute()`, `Response.use`, `response.header(...)`, and bounded response-body reading. The implementation uses the existing client dependency and adds no new library.

Context7 library: `/websites/square_github_io_okhttp`  
Project dependency evidence: Build237 run #800 diagnostics, resolved `com.squareup.okhttp3:okhttp:4.12.0`.

## 6. Sources

1. OpenRouter, **Limits** — https://openrouter.ai/docs/api/api-reference/limits (primary API documentation; current response fields, 402/403/429 distinctions, free-model quotas, and streaming errors).
2. OpenRouter, **API Key Metadata** — documented within the Limits API reference above; `GET /api/v1/key` is the supported source for the daily free-model counter and credit/budget metadata.
3. OpenRouter, **Provider Selection / Routing** — https://learn.openrouter.ai/courses/control-routing/provider-selection (provider routing controls; does not replace account quota handling).
4. OkHttp documentation — https://square.github.io/okhttp/ (existing client API reference; version-specific use cross-checked through Context7).

## 7. Known limitations

- The server's 20-RPM counter is not exposed by `GET /api/v1/key`; local timestamps only cover NOUS's own requests on this device. Other apps/keys may consume shared capacity. The server remains authoritative.
- A successful key metadata check is a snapshot, not a reservation. Another application can consume remaining requests between refresh and send. A server 429 is therefore still possible and must be handled.
- OpenRouter's key metadata API does not reveal every workspace BYOK credential. The separate Build237 short-lived owner attestation and server-side `allowed_api_key_hashes` configuration remain required.
- No quota feature can establish that a $0 price endpoint will remain available; endpoint pricing is revalidated separately by Build237.
