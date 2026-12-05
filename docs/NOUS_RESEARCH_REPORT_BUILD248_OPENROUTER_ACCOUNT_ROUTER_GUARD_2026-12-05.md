# Build248 Research Report — OpenRouter Account-Scoped Router Guard

**Date:** 2026-12-05  
**Branch:** `feature/build248-openrouter-account-quota-router-guard`  
**Base:** Build247 quota-router fixture branch, based on verified Build245  
**Target:** NOUS 1.10.202 / versionCode 248  
**CI:** Run #856 — in progress at report creation

## Question

Do explicit OpenRouter `limit_source` classifications actually control the router's subsequent route selection under Free Only, including non-streaming calls?

## Evidence and diagnosis

### Build247 operational evidence

The Build247 workflow compiled the new test source and assembled the APK. Its Full unit-test suite completed 357 tests, with two failures:

- `explicitLimitSourceAccountBlockIsHonoredByRouter`: expected one OpenRouter attempt, observed zero.
- `explicitUpstreamPoolLimitSourceAllowsNextFreeOpenRouterEndpoint`: expected two OpenRouter attempts, observed zero.

The exact Gradle test reports show both expected route attempts were absent. Source inspection found the tests were using Free Only with `openRouterByokDisabledConfirmed = false` and route fixtures without `openRouterAllowedProviders`. The production eligibility policy deliberately excludes OpenRouter in that state. This was a test-fixture realism defect, not proof that the limit-source parser was wrong.

### Additional production defect found during test-fixture review

In `QuotaAwareRouter.executeWithMetadata`, the router added a provider ID to `providersWithRejectedCredentials` after an account-scoped quota failure, but did not check that set before attempting a later route. The streaming implementation already checked the set and skipped subsequent routes from the rejected provider.

This asymmetry meant non-streaming execution could continue trying other OpenRouter model endpoints after an account-wide 429, even though those endpoints share the same rejected account quota. The intended behavior is:
- account-scoped quota/key failure: skip every later route from that provider for this request;
- model/upstream-pool-scoped 429: allow another eligible endpoint for that provider;
- after OpenRouter account block: continue only to another independently eligible provider;
- never use a paid route when Free Only is enabled or paid use is unauthorized.

## Build248 implementation

1. Add the same provider-rejection skip guard to the non-streaming route loop, before provider lookup.
2. Preserve the existing streaming guard.
3. Make the Free Only test fixtures model the actual host-controlled requirements: synthetic verified endpoint tags and explicit BYOK-disabled confirmation.
4. Keep both new routing tests explicit about `freeOnlyMode = true` and `allowPaidApi = false`.
5. Add source validation for guard parity, route allowlists, confirmation and version identity.

## Research interpretation

- **Verified fact:** Build247's Gradle reports show zero OpenRouter route attempts in both new tests.
- **Verified fact:** the Free Only policy requires an endpoint allowlist and BYOK-disabled confirmation before OpenRouter is eligible.
- **Verified source defect:** non-streaming routing records account-level provider rejection but did not skip the rejected provider on later routes; streaming routing did.
- **Implementation hypothesis to verify:** Build248's guard should make account-scoped and upstream-pool test outcomes diverge as designed.
- **Not yet verified:** Build248 full/lite unit tests, CodeQL, lint and artifact metadata.

## Required verification

- Account-scoped OpenRouter free-tier limit tries one OpenRouter route, skips the rest of OpenRouter, then uses another verified-free provider.
- Upstream shared-pool limit can try the next verified-free OpenRouter endpoint.
- Paid APIs remain disabled in both cases.
- Full and Lite APK builds/tests, CodeQL, lint, test XML, artifact metadata and SHA-256 must be inspected.
- Physical-device acceptance remains separate.

## Sources and repository evidence

- NOUS `OpenAiCompatibleProvider.kt`: `QuotaAwareRouter.filterEligibleRoutes`, `executeWithMetadata`, `streamExecute`.
- NOUS `OpenRouterProviderRoutingPolicy.kt`: `isFreeOnlyEnforced` and `isFreeOnlyRouteEligible`.
- NOUS `OpenRouterAccountQuotaFallbackTest.kt`: Build247's two failed assertions.
- NOUS `QuotaAwareRouterOpenRouterPolicyTest.kt`: explicit verified endpoint allowlist requirement.
- Build247 workflow run #855: https://github.com/rjmjr69/Nous/actions/runs/47465676042
- Build248 workflow run #856: https://github.com/rjmjr69/Nous/actions/runs/47469342752

## Limits

The tests use fake providers and synthetic endpoint tags. They validate host-side routing policy, not live OpenRouter quota behavior or a physical device. No live API calls or paid provider calls are part of this work.
