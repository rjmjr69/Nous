# Build246 Research — Limit-Source-to-Router Regression Coverage

**Date:** 2026-12-05  
**Branch:** `feature/build246-quota-routing-regression`  
**Target:** NOUS 1.10.200 / Build246

Build244 taught the quota manager to classify OpenRouter's explicit `metadata.limit_source`. Existing router tests separately verified account-scoped and provider-scoped fallback, but supplied those scopes directly. Build246 joins the two layers in regression tests.

## New integration cases
1. `openrouter_free_tier_per_minute` resolves to account scope. With Free Only active, the router attempts only the first OpenRouter free endpoint, skips the remaining OpenRouter free endpoint, and uses another eligible free provider.
2. `upstream_provider_shared_pool` resolves to model/provider scope. With Free Only active, the router can try the next verified-free OpenRouter endpoint and does not need to leave OpenRouter.

## Safety boundary
Both tests explicitly set `freeOnlyMode=true` and `allowPaidApi=false`. No paid route is included or authorized. The change is test-only apart from the version increment; no runtime routing policy is loosened.

## Verification
Source patch and validator must pass first; full Gradle unit tests and both APK flavors must pass before Build246 is called verified.
