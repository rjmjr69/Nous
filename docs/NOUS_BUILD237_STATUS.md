# Build237 Status — OpenRouter First-Class Provider Routing

**Date:** 2026-12-04  
**Branch:** `feature/build237-openrouter-universal-provider`  
**Base:** verified Build235 capability-planning branch  
**Target:** versionName `1.10.191`, versionCode `237`  
**Prior CI:** run #756 (`47336828676`) passed.  
**Current CI:** run #774 (`47339227393`) passed after deterministic endpoint-order hardening. Current branch head is recorded in the repository branch ref; run #774 is the verified artifact build.

## Implemented

- OpenRouter is a first-class provider through the OpenAI-compatible chat-completions interface.
- Uses OpenRouter's user model catalog when authenticated and the public catalog where appropriate.
- Retrieves per-model endpoint data and evaluates endpoint pricing, provider tag, supported parameters and tool-call support.
- Free endpoint eligibility is fail-closed: all returned pricing values must parse and be zero; missing, malformed, stale or unknown pricing does not qualify.
- Endpoint catalog is bounded and cached for 12 hours; stale data is not trusted for a Free Only decision.
- Free Only requests are constrained with:
  - `provider.order` using the selected free provider slugs in deterministic order.
  - `provider.only` containing only the verified free provider slugs.
  - `provider.allow_fallbacks = false`, preventing fallback to other public providers outside the ordered/allowed list.
  - `provider.max_price` set to zero for prompt, completion, request and image pricing.
- Tool-capable routing requires endpoint support for the request's required parameters; unsupported endpoints are not silently selected.
- Paid authorization remains separate. Free Only remains enforced whenever the Free Only toggle is on or explicit paid-use authorization is absent.
- Provider endpoint list and routing metadata are available for diagnostics; the actual selected endpoint must still be confirmed from the response metadata when available.

## OpenRouter routing semantics verified

Official OpenRouter provider-routing documentation states:
- `order` is a list of provider slugs tried in order.
- With fallbacks disabled and a non-empty order, OpenRouter tries those providers, then eligible private endpoints, and no other public providers.
- `only` is an allowlist.
- `allow_fallbacks` defaults to true, so NOUS explicitly sets false for Free Only routing.

This supports the combined ordered-list + allowlist + no-public-fallback policy. See the research report for direct links.

## CI / artifact history

### Run #756 — passed

- Version 1.10.191 / Build237.
- APK build and unit-test task passed.
- CodeQL passed.
- Android Lint completed successfully; findings remain advisory pending baseline review.
- Debug APK size: 46,127,090 bytes.
- Debug APK SHA-256: `184bd05d185cb1f039d0092ae3c323482c7c5be18359bedaad78a436b623ca56`.
- Debug only; not release-signed or physically device-tested.

Run #756 predates the deterministic `provider.order` test hardening. Its APK is not the final candidate for the current branch head.

### Run #774 — passed

- Full CI completed successfully, including the updated deterministic `provider.order` construction, `provider.only`, zero-price limits, disabled public fallbacks, unit tests, CodeQL and lint.
- Unit tests: **301 tests across 63 suites; 0 failures, 0 errors, 0 skipped**.
- Debug APK: 46,127,090 bytes.
- Debug APK SHA-256: `379ebfcf0658c7d2b7a55b62b314859a4bb2efb3e6a4d8f7d78c34f4e6bdf4a8`.
- APK artifact ZIP SHA-256: `0599f7c5a848cea5c36c8bee6d8c5c628f600e7a0fd3e2beeed91824d4095a2f`.
- Source archive ZIP SHA-256: `1ab7c4839d3a0e4b2a07c85e1f602570f40e6e0bd373e1269417ff804a39e1a7`.
- Diagnostics ZIP SHA-256: `5098308910bca036c366d7d7a8462b4d83812dd5df0f66ff6e147966a4f79e5a`.
- Debug only; not release-signed or physically device-tested.

Run #774 is a verified CI milestone, but the newly identified OpenRouter BYOK cost path remains a release blocker for strict Free Only claims. The owner-confirmation gate documented below still must be implemented.

## Remaining gates

- Confirm run #774 full CI and unit tests pass.
- Inspect test report counts and exact artifacts/digests.
- Validate real OpenRouter endpoint response metadata with a live key and an explicitly authorized test request.
- Confirm Free Only never reaches a non-zero/unknown-price endpoint.
- Confirm provider outage fails or tries only another verified free endpoint in the configured order.
- Verify actual provider and model IDs in the NOUS diagnostics UI.
- Physical-device test and user acceptance remain pending.


## Newly identified Free Only release gate — BYOK

Official OpenRouter documentation confirms that provider ordering can try a user's BYOK credential before shared OpenRouter capacity for that provider, and private endpoints may remain eligible even when public fallbacks are disabled. A BYOK call can bill the upstream provider account and may also incur OpenRouter's BYOK fee. Therefore the current ordered allowlist and zero-price request ceiling are not sufficient proof that a user's OpenRouter account has no BYOK cost path.

**Do not release Build237 Free Only routing until the default-off owner confirmation gate passes CI and device review.** The code patch now adds a confirmation bound to the current OpenRouter API-key SHA-256 fingerprint, invalidates it when that key changes, and displays an owner attestation that no BYOK key can apply to the NOUS key (or that BYOK is restricted by API-key hash). If not confirmed, OpenRouter is excluded from Free Only routing. Explicit paid-use authorization remains separate. The updated patcher, validator and regression tests are committed; a fresh full CI run is pending.


## Artifact provenance — run #774

- GitHub Actions run: https://github.com/rjmjr69/Nous/actions/runs/47339227393
- APK artifact ID: 15845025200
- Source archive artifact ID: 15844840411.
- Diagnostics artifact ID: 15844810405
- APK SHA-256 verified from the downloaded APK itself: `379ebfcf0658c7d2b7a55b62b314859a4bb2efb3e6a4d8f7d78c34f4e6bdf4a8`.
- The artifact digests above identify the uploaded ZIP containers, not the raw APK file.


## Additional current research findings — December 4, 2026

- Current OpenRouter BYOK docs confirm BYOK credentials can be attempted inside a provider slot even when provider ordering is specified. `provider.only` and `allow_fallbacks=false` do not disable BYOK for an allowed provider.
- The stronger server-side control is restricting every BYOK credential with `allowed_api_key_hashes` so the NOUS inference-key hash is excluded. Read-back requires a Management API key; NOUS cannot verify all BYOK configuration using only the ordinary inference key. The local confirmation is an owner attestation, not remote proof, and can become stale after workspace changes.
- Do not use `/api/v1/key` `is_free_tier` to infer Free-plan or BYOK status: official docs define it as whether the user has ever paid for credits. The endpoint exposes free-model daily `used`, `limit`, and `remaining`; the per-minute cap is not exposed. Free variants are documented at 20 RPM and 50 RPD below the credit threshold, rising to 1,000 RPD after the threshold; failed attempts count.
- A new quota-aware work item is required: account-level daily quota tracking and conservative local RPM throttling. Account-level 429 must not be bypassed by rotating models or using paid fallback.
- Official references: https://github.com/OpenRouterTeam/docs/blob/main/guides/overview/auth/byok.mdx ; https://openrouter.ai/docs/api/api-reference/limits ; https://openrouter.ai/pricing.


## Run #800 — full CI passed, BYOK gate code included

- Workflow: https://github.com/rjmjr69/Nous/actions/runs/47428557597
- Tested implementation commit: `67152f8a223080da7f5f31559061988e9984f9d3`.
- Android build and unit tests passed: **64 suites / 304 tests / zero failures / zero errors / zero skipped**.
- CodeQL passed; advisory Android Lint completed.
- Debug APK: **46,127,090 bytes**; SHA-256 `07f49afdeaf70e3c7ce3128d5c1755fc7d52c06faf8fa2149fac3e6f7e5c9246`.
- Artifact IDs: APK `15893441807`; patched source `15893426852`; diagnostics/test reports `15893536709`.
- Debug only; not release-signed or physically device-tested.

**Important remaining security limitation:** the BYOK confirmation is bound to the NOUS API-key fingerprint, but it does not expire and cannot remotely inspect the OpenRouter workspace's current BYOK configuration. It is an owner attestation, not proof. The current official BYOK docs show `allowed_api_key_hashes` can exclude the NOUS key server-side. Keep strict Free Only release gated until the confirmation staleness problem is addressed and the owner has restricted all BYOK credentials appropriately.


## Run #808 — 15-minute BYOK attestation expiry verified

- Workflow: https://github.com/rjmjr69/Nous/actions/runs/47430732402
- Tested implementation commit: `91f38bb9fdd36eb2cfbbb71324b0fa951b6c15f9`.
- Full Android build and unit tests passed: **64 suites / 306 tests / zero failures / zero errors / zero skipped**.
- CodeQL passed; advisory Android Lint completed; debug APK/source/diagnostics uploaded.
- APK: 46,127,090 bytes; SHA-256 `2690d4f5161db95695753cd0ac1d43bb35ae75a26bbe1c4d943207fd081dafad`.
- Artifacts: APK `15892328971`; source `15892519058`; diagnostics `15893388590`.
- New tests verify the 15-minute confirmation expiry, clock rollback invalidation, exact API-key fingerprint binding and revocation.

The remaining limitation is unchanged: the local confirmation is an owner attestation and cannot remotely inspect every workspace BYOK credential. Server-side `allowed_api_key_hashes` restrictions remain the recommended control; a future Management API integration would require a separate privileged credential and is not included.
