# NOUS Build226 — OpenRouter Endpoint-Aware Routing

**Target:** NOUS 1.10.180 / versionCode 226  
**Branch:** feature/build226-openrouter-endpoint-routing  
**Baseline:** CI-verified Build225, 1.10.179 / versionCode 225

## Current state — December 4, 2026

The original compressed patch asset was malformed: the recovered unified diff failed at line 521 and could not be safely applied. The gzip recovery path was not weakened. The compressed patch is now retired from the build path.

A new direct source patcher, `ci/patch_build226.py`, reconstructs Build226 from the verified Build225 source archive. It creates the endpoint catalog and routing policy, modifies provider request construction and route eligibility, attaches verified provider allowlists to each route, refreshes endpoint metadata, and installs focused regression tests.

**Latest completed verification run:** #666, ID 47271689778.  
**Status:** Android compilation passed; two legacy router fallback unit tests failed because their OpenRouter fixtures lacked the explicit free-provider allowlist now required by Free Only routing. APK artifact was produced, but full CI failed.  
[Open Build226 CI](https://github.com/rjmjr69/Nous/actions/runs/47271689778)

## Failure diagnosis and repair history

- Run #656 (`47270541970`) passed compressed patch integrity, direct source application and endpoint policy validation, then failed Kotlin compilation. The generated `OpenRouterModelCatalog.kt` had two identical `allModels()` declarations. The downstream `MainActivity.kt` generic inference and `catalog.size` diagnostics cascaded from that overload ambiguity.
- Run #661 (`47271296316`) failed in the new patcher normalization step because its regular-expression literal was over-escaped and invalid. No Kotlin compilation was reached.
- Corrected the normalizer to use literal `line.lstrip().startswith("fun allModels(")` matching and actual newline joins. Current patcher commit: `413867d9ed618d290f8d7df2ad3e5ae8cc7f483e`.
- Run #666 is the first full CI attempt against that correction. Keep gzip CRC/ISIZE verification and zero-fuzz patch application unchanged.

## Implementation now staged

- `OpenRouterEndpointCatalog`: bounded per-model cache, 12-hour freshness, provider tag validation, strict pricing parse, tool-support metadata.
- Free endpoint proof requires prompt, completion, request and image prices to exist and parse as decimal zero. Every additional price field must also be zero.
- Stale, malformed, missing, positive or unknown prices are not eligible.
- Tool-capable endpoint allowlist is a strict subset of free endpoints.
- Authenticated model discovery uses `/api/v1/models/user?output_modalities=all`; public discovery is the fallback when no key exists.
- `ProviderRoute` carries host-derived general and tool-capable endpoint allowlists.
- `QuotaAwareRouter` rejects OpenRouter routes with no verified endpoint allowlist whenever Free Only is on or paid API authorization is off.
- OpenRouter request construction pins provider tags, sets `allow_fallbacks=false`, sets zero price ceilings and requires parameters only for tool-bearing requests.
- Paid API authorization remains independent from the Free Only preference. Turning Free Only off does not grant paid API authority.

## Regression coverage staged

- Complete zero-price endpoint eligibility.
- Missing, malformed and positive pricing rejection.
- Tool-capable free endpoint subset.
- Endpoint freshness and stale-cache rejection.
- Invalid provider tag rejection.
- Request provider pinning, fallback disabled and zero max-price ceilings.
- Free Only and paid authorization treated as separate controls.
- Router rejection of a model-level FREE route without verified endpoint tags.
- Authenticated versus public model catalog URL selection.

## Verification gates

Run #652 must pass patch application, Build226 validator, Kotlin/Android compilation, full unit tests, CodeQL, Android Lint and artifact verification. Only then will Build226 be marked CI-verified. Physical-device acceptance remains separate.

## Research protocol

All research and implementation must follow [NOUS_RESEARCH_STANDARDS.md](NOUS_RESEARCH_STANDARDS.md). The protocol requires primary API documentation, original source code, peer-reviewed and preprint research, contradictory evidence, reproducible checks and explicit confidence labels. Do not rely on model-level pricing as proof of endpoint pricing.


## Router test fixture correction

- Run #666 confirms the duplicate `allModels()` normalization worked: the Android app compiled and APK packaging completed.
- Two legacy tests failed in `RouterAndExportTest.kt` because they constructed OpenRouter routes with only `isFreeTier = true`. Build226 intentionally requires a verified `openRouterAllowedProviders` allowlist; a model `:free` label alone is not sufficient evidence for Free Only routing.
- The patcher now adds an explicit `free-test` allowlist to the two fake-provider fixtures, and the validator requires both fixtures to retain it. This changes test setup only; it does not weaken production routing policy.
- A fresh CI run for this correction has not yet been observed. Build226 is still not full-CI verified.
