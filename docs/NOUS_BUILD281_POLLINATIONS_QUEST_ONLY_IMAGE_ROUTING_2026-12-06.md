# Build281 — Pollinations Quest-Only Image Reliability

**Branch:** feature/build281-pollinations-quest-only-image-fallback  
**Base:** migration/build280-source-tree-ci (committed AetherAI source tree)  
**Status:** Implementation in progress; CI and physical-device acceptance pending  
**Purpose:** Restore reliable Pollinations image generation while preserving NOUS Free Only and owner-controlled spending rules.

## Why this work exists

The earlier Pollinations integration could obtain a user key but did not verify the key's server-side spending policy before image generation. It also selected a legacy model alias, had no controlled model fallback, did not report the actual model selected by Pollinations, and labeled every returned image as JPEG regardless of the response MIME type.

These are independent reliability and policy gaps. This build addresses them without assuming that a successful sign-in proves that image generation is authorized or safe.

## Evidence from official Pollinations documentation

Sources reviewed on December 6, 2026:

- API OpenAPI: https://gen.pollinations.ai/openapi.json
- API key status endpoint: GET /account/key
- Official image catalog: https://gen.pollinations.ai/image/models?source=official
- Pollinations account/key portal: https://enter.pollinations.ai/keys
- Device authorization: https://enter.pollinations.ai/device

The official key-status response includes:
- valid and type (secret or publishable)
- expiresAt and expiresIn
- permissions.models and permissions.account
- pollenBudget
- questPollenOnly

The key-status endpoint is usable without requesting account:usage or account:keys. NOUS does not need key-management permissions to verify a key.

**Critical policy:** questPollenOnly=true means the key can spend only the Quest balance, never the paid balance. If Quest balance cannot cover the request, the request must fail. The model's paid_only=false field alone does not guarantee that paid balance cannot be used; the server-attested key flag is required.

## Live official model catalog snapshot

The official image catalog was fetched and inspected. At the time of this review:

| Canonical model ID | paid_only | Health | Catalog price |
|---|---:|---|---:|
| black-forest-labs/flux.1-schnell | false | healthy | 0.002 Pollen/image |
| tongyi-mai/z-image-turbo | false | healthy | 0.004 Pollen/image |

These prices are a dated catalog snapshot, not constants. The application reads the live catalog and only selects known healthy image models marked paid_only=false. The first model is preferred; the second is a controlled fallback. The Pollinations API supports a comma-separated model list, tries models in order on retryable upstream failures, and reports the actual model in the x-model-used response header.

**Pollen is a balance unit, not USD. Quest-only is not zero-cost per request:** these models consume Quest Pollen when available. NOUS will not spend paid balance. If Quest balance is insufficient, generation stops with a clear message.

## Implementation

1. Pollinations device flow accepts only user-authorized secret keys beginning with sk_. Publishable App Keys (pk_) are rejected.
2. Before image generation, NOUS calls GET /account/key and verifies:
   - valid=true
   - type=secret
   - questPollenOnly=true
   - the key has permission for the selected image model(s)
   - the key is not expired and its remaining key budget is not zero
   - the key does not carry account-management permissions for keys or machines
3. The live image catalog is cached for six hours. Unknown, paid-only or unhealthy models are excluded.
4. The image request uses canonical model IDs, ordered by preferred model then fallback.
5. NOUS reads x-model-used and records the actual model ID in the chat message.
6. The actual response MIME type is preserved for image/jpeg, image/png and image/webp. Unsupported vector/HTML responses fail clearly rather than being mislabeled as JPEG.
7. Image captions include the actual model and the catalog's estimated Quest Pollen cost.
8. Settings verifies a key before saving it and adds a separate Verify Free Only / Quest-only access action for existing keys.
9. The app explains that broad model permissions are less desirable and recommends image-only or exact-model permissions.

## Tests added

- Pollinations key policy: secret vs publishable, valid/expired, Quest-only, zero budget, model allowlist, account-management permissions and least-privilege notices.
- Pollinations image catalog: canonical IDs, aliases, paid-only exclusion, health exclusion, fail-closed missing billing metadata and Pollen price parsing.
- Pollinations device flow: reject pk_ and arbitrary tokens.
- Image MIME handling: preserve JPEG/PNG/WebP and reject unsupported formats.

No production security assertion was weakened to obtain a green build.

## Remaining acceptance gates

- Direct-source CI: Full/Lite unit tests, Lint and APK assembly.
- Physical Android test: connect an existing or newly authorized Quest-only key; verify key status; generate one image; verify actual model ID, MIME type and preview.
- Negative test: use a key with questPollenOnly=false and confirm NOUS blocks before sending an image request.
- Exhausted Quest balance: confirm the API error is shown and no paid balance is used.
- Verify Dropbox archive and SHA-256 after a passing build.

## Owner authorization boundary

If an existing Pollinations key reports questPollenOnly=false, NOUS will not use it for image generation. Reconnect or edit the key in Pollinations and enable Quest-only balance. Prefer image-only or exact-model permissions and no account-management scopes. Never paste the secret key into chat or project documentation.

## Research limitation

The live model catalog and OpenAPI were reviewed. No image request was made using the owner's secret key; CI validates the local policy and parsing logic, while final provider acceptance requires the owner-controlled Android device test.


## Official API contract refresh — 6 December 2026

The current Pollinations OpenAPI contract is published at [gen.pollinations.ai/openapi.json](https://gen.pollinations.ai/openapi.json) and the [API documentation](https://gen.pollinations.ai/docs).

- Device authorization uses `POST https://enter.pollinations.ai/api/device/code` and `POST https://enter.pollinations.ai/api/device/token`. The device flow returns a user-authorized `sk_` secret key. An optional `pk_` app key is only the OAuth client identifier / attribution; it is not an API bearer credential and is not required for the flow.
- `GET https://gen.pollinations.ai/account/key` returns key validity, permissions, allowed models, `pollenBudget` and `questPollenOnly`. NOUS requires server-attested `questPollenOnly=true`, a usable key budget and an allowed non-paid image model before generation.
- The image model catalog is live; NOUS filters unhealthy and `paid_only` models, uses canonical model IDs/aliases, and records the `x-model-used` response header where present.
- The image endpoint returns image bytes (JPEG/PNG/SVG depending on model). NOUS accepts supported raster formats and rejects unsupported SVG rather than mislabeling it.
- Structured errors include `QUEST_POLLEN_RESTRICTED`, `QUEST_POLLEN_ONLY`, `KEY_BUDGET_EXHAUSTED` and `INSUFFICIENT_BALANCE`. A Quest-only key prevents paid-balance fallback; NOUS must not buy credits or change key policy automatically.
- Pollinations documents that a `pk_` is an app identifier, while the `sk_` is the user's secret key. Never place the secret key in a URL or forward it through redirects.
