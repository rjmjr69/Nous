# Build239 — OpenRouter Free Quota Intelligence

**Branch:** `feature/build239-openrouter-quota-intelligence`  
**Base:** current Build237 OpenRouter provider branch (including 15-minute BYOK owner-attestation expiry)  
**Version target:** 1.10.193 / versionCode 239  
**Status: FULL CI PASSED — run #827; 66 suites / 316 tests, zero failures/errors/skips.
**Isolation:** do not merge or overwrite Builds236–238.

## Scope

Build239 adds account-level free-model quota awareness without weakening the Build237 price and BYOK gates:

- Query the documented `GET https://openrouter.ai/api/v1/key` endpoint using the ordinary inference API key (no Management API key).
- Parse only the documented `data.free_model_daily_requests.used/limit/remaining` fields.
- Never infer plan or quota tier from `is_free_tier`; OpenRouter defines it as whether credits have ever been purchased.
- Cache quota status for at most five minutes, bind the cache to a SHA-256 fingerprint of the current API key, and invalidate the cache when the key changes.
- Fail closed for `:free` model variants if quota metadata is missing, malformed, stale, or exhausted.
- Persist a sliding 20-requests-per-minute guard across OpenRouter free variants. The server-side limit is still authoritative, and other applications/keys can consume shared account quota.
- Classify OpenRouter platform 429 responses (no `metadata.provider_code`) and 402/403 account budget errors as account-scoped. Stop trying every remaining OpenRouter model for that request, while allowing other independently eligible providers.
- Treat upstream provider 429 responses carrying `metadata.provider_code` as model/provider-scoped so another verified endpoint may be tried.
- Parse mid-stream SSE `error` events, which can occur after an HTTP 200 response, instead of misreporting them as empty completions.
- Show a simple owner-visible daily free quota status in OpenRouter settings.
- Preserve explicit paid-use authorization, the 15-minute BYOK attestation, strict zero-price endpoint validation, and disabled paid fallback.

## Test plan

- Valid documented quota response parses even when `is_free_tier=false`.
- Missing/malformed quota metadata fails closed.
- Daily exhaustion blocks all `:free` variants but does not incorrectly block a paid model selected under a separately authorized paid mode.
- Stale quota status blocks free-model requests.
- A single persisted 20-RPM window is shared across different `:free` model IDs.
- Platform 429 is account-scoped; upstream provider 429 is model-scoped.
- 402/403 account budget errors block all OpenRouter model rotation.
- API-key change invalidates cached quota and request timestamps.
- Mid-stream SSE error is surfaced with account/model quota scope and never treated as a successful empty response.

## Verification and release gates

- Run full Android build, all unit tests, CodeQL, advisory lint, APK metadata and artifact publication.
- Inspect diagnostics and test reports, not just workflow conclusion.
- Device test quota refresh, stale/offline behavior, model rotation stop after account 429, and Free Only fallback to a different provider.
- No release or merge is authorized by a green CI run.
- Debug APK is not release-signed or device-tested until separately confirmed.

## Final verification — December 4, 2026
- Run #827 completed successfully: Android compilation/tests, CodeQL and Android Lint passed.
- 66 test suites / 316 tests; zero failures, errors or skips.
- Debug APK: 46,143,474 bytes (44.01 MiB).
- APK SHA-256: `8d28a750d5bcfb60ae85e75ccfb29537884c669aec4adfd782915bfc8dc22950`.
- Artifacts: APK `15895317518`; source `15894776443`; diagnostics `15894786436`.
- Debug only; no physical-device acceptance or production signing.
