# Build248 Research Report — OpenRouter Free Only Quota Test Fixtures

**Date:** 2026-12-05  
**Branch:** `feature/build248-openrouter-account-quota-router-guard`  
**Base:** Build247 quota-router fixture branch, based on verified Build245  
**Target:** NOUS 1.10.202 / versionCode 248  
**CI:** Run #856 failed during an overly strict patch anchor; corrected patcher/validator now trigger a fresh workflow run.

## Question

Do explicit OpenRouter `limit_source` classifications control router behavior under Free Only, including account-wide rejection and upstream-pool failover?

## Evidence and diagnosis

### Build247 operational evidence

Build247 compiled the new test source and assembled the APK. Its Full unit-test suite completed 357 tests, with two failures:

- `explicitLimitSourceAccountBlockIsHonoredByRouter`: expected one OpenRouter attempt, observed zero.
- `explicitUpstreamPoolLimitSourceAllowsNextFreeOpenRouterEndpoint`: expected two OpenRouter attempts, observed zero.

The exact Gradle test reports show both expected route attempts were absent. Inspection of the test fixtures and `OpenRouterProviderRoutingPolicy.kt` found that the new tests set `freeOnlyMode = true` and `allowPaidApi = false`, but their OpenRouter routes lacked the required verified endpoint allowlist and their options did not confirm BYOK disabled. The production policy correctly filtered the OpenRouter routes before execution.

### Correction to an earlier hypothesis

A direct read of the actual source in `OpenAiCompatibleProvider.kt` confirms that both `executeWithMetadata` and `streamExecute` already check `providersWithRejectedCredentials` before attempting subsequent routes. The non-streaming provider-rejection guard is present; no duplicate production logic is needed. The earlier hypothesis that this guard was missing was incorrect and has been withdrawn.

## Build248 implementation

1. Add synthetic verified-free endpoint tags to the two OpenRouter test routes.
2. Set `openRouterByokDisabledConfirmed = true` in both explicit Free Only test option sets.
3. Keep `freeOnlyMode = true` and `allowPaidApi = false` in both cases.
4. Add validation that the existing account/provider rejection guard remains present in both streaming and non-streaming route loops.
5. Do not alter production router behavior.

## Expected test outcomes

- Account-scoped OpenRouter free-tier limit: one OpenRouter attempt, then skip the remaining OpenRouter endpoint(s) and use another independently eligible free provider.
- Upstream shared-pool limit: try the next verified-free OpenRouter endpoint.
- No paid model/provider fallback under Free Only.

## Evidence classification

- **Verified fact:** Build247's Gradle reports show zero OpenRouter route attempts in both new tests.
- **Verified fact:** the Free Only policy requires a verified endpoint allowlist and BYOK-disabled confirmation before OpenRouter is eligible.
- **Verified fact:** source contains provider-rejection guards in both streaming and non-streaming loops.
- **Inference:** the Build247 test failures are caused by incomplete test fixtures, not a missing production guard.
- **Not yet verified:** Build248 Full/Lite tests, CodeQL, lint and artifact metadata.

## Required verification

- Both limit-source tests pass after fixture correction.
- Existing streaming and non-streaming provider rejection guards remain present.
- Full and Lite APK builds/tests, CodeQL, lint, test XML, artifact metadata and SHA-256 are inspected.
- Physical-device acceptance remains separate.

## Sources and repository evidence

- `OpenAiCompatibleProvider.kt`: `QuotaAwareRouter.executeWithMetadata` and `streamExecute`.
- `OpenRouterProviderRoutingPolicy.kt`: Free Only eligibility and endpoint allowlist gate.
- `OpenRouterAccountQuotaFallbackTest.kt`: Build247 failed assertions and Build248 fixture changes.
- `QuotaAwareRouterOpenRouterPolicyTest.kt`: explicit verified endpoint allowlist policy test.
- Build247 workflow run #855: https://github.com/rjmjr69/Nous/actions/runs/47465676042
- Build248 initial run #856: https://github.com/rjmjr69/Nous/actions/runs/47469342752

## Limits

The tests use fake providers and synthetic endpoint tags. They validate host-side routing policy, not live OpenRouter quota behavior or a physical device. No live API calls or paid provider calls are part of this work.
