# OpenRouter Free Models Router quota guard

**Status:** isolated fix branch; not merged.  
**Branch:** `fix/openrouter-free-router-quota-20261220`  
**Main base:** `40a2357c6f42c8086fbd89515502a6fa19c1250c`.

## Finding

NOUS's pre-dispatch quota guard originally reserved local account quota only for model IDs ending in `:free`. OpenRouter's `openrouter/free` alias automatically chooses a free model and returns the actual selected model ID in the response. That alias therefore needs to share the same local daily and 20-requests-per-minute reservation window, plus the existing account-level 429 block. Otherwise alias requests bypass the local preflight guard even though OpenRouter's upstream quota still applies.

Official sources:
- [OpenRouter Free Models Router](https://openrouter.ai/docs/guides/routing/routers/free-router): alias selects only free models and reports the actual selected model.
- [OpenRouter rate limits](https://openrouter.ai/docs/api_reference/limits): free model variants have a shared daily and per-minute request allowance, with the account's daily counter exposed by `GET /api/v1/key`.
- [OpenRouter free variant guidance](https://openrouter.ai/docs/guides/routing/model-variants/free): paid fallbacks are billable; keeping only free variants or `openrouter/free` avoids paid fallback.

## Change

- Added one canonical `isFreeModelId` policy for `:free` variants and the exact `openrouter/free` alias.
- Applied that policy both at the quota manager and at the OpenRouter request preflight call site.
- Added regression coverage proving the alias shares daily exhaustion and the persisted 20-RPM window with named `:free` models.
- Existing account-level 429 handling remains shared; when a platform limit is recorded, subsequent alias and named free-model requests are blocked by the same `blockedUntil` state.
- Paid models remain outside the free-model quota guard and remain subject to the separate Free Only / paid-spend policy.

## Validation

Exact-head Full/Lite tests, lint, size, SBOM/OSV and process-death checks are pending. No APK, merge or release is claimed.
