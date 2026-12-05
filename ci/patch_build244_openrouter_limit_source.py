#!/usr/bin/env python3
"""Build244: classify OpenRouter errors using metadata.limit_source."""
from pathlib import Path
import sys

root = Path(sys.argv[1]).resolve()
gradle = root / "app/build.gradle.kts"
manager = root / "app/src/main/java/com/aetherai/app/data/OpenRouterFreeQuotaManager.kt"
tests = root / "app/src/test/java/com/aetherai/app/data/OpenRouterFreeQuotaManagerTest.kt"
for p in (gradle, manager, tests):
    if not p.is_file():
        raise SystemExit(f"Build244 required source missing: {p}")

version = gradle.read_text()
if 'versionCode = 244' in version and 'versionName = "1.10.198"' in version:
    print("Build244 already applied.")
    raise SystemExit(0)
if 'versionCode = 243' not in version or 'versionName = "1.10.197"' not in version:
    raise SystemExit("Build244 requires Build243 baseline (1.10.197 / 243).")

source = manager.read_text()
old = '''    fun accountQuotaScope(httpCode: Int, metadata: JSONObject?): String {
        if (httpCode == 402 || httpCode == 403) return "account"
        val isRateLimit = httpCode == 429 || metadata?.optString("error_type") == "rate_limit_exceeded"
        if (isRateLimit) {
            val providerCode = metadata?.opt("provider_code")
            return if (providerCode == null || providerCode == JSONObject.NULL) "account" else "model"
        }
        return "model"
    }'''
new = '''    /**
     * Classify using OpenRouter's explicit metadata.limit_source first.
     * A free-tier limiter is account-wide across free models; upstream shared-pool
     * exhaustion is provider/model scoped and may permit another eligible provider.
     * Unknown metadata falls back to the legacy provider_code heuristic.
     */
    fun accountQuotaScope(httpCode: Int, metadata: JSONObject?): String {
        val limitSource = metadata?.optString("limit_source").orEmpty()
        when (limitSource) {
            "openrouter_free_tier_per_minute",
            "openrouter_free_tier_daily",
            "openrouter_in_flight_budget",
            "openrouter_key_limit",
            "openrouter_credits" -> return "account"
            "upstream_provider_shared_pool" -> return "model"
        }
        if (httpCode == 402 || httpCode == 403) return "account"
        val isRateLimit = httpCode == 429 || metadata?.optString("error_type") == "rate_limit_exceeded"
        if (isRateLimit) {
            val providerCode = metadata?.opt("provider_code")
            return if (providerCode == null || providerCode == JSONObject.NULL) "account" else "model"
        }
        return "model"
    }'''
if old not in source:
    raise SystemExit("Build244 accountQuotaScope source anchor missing; refusing partial patch.")
source = source.replace(old, new, 1)
manager.write_text(source)

test = tests.read_text()
marker = '''    @Test fun differentApiKeyInvalidatesCachedQuotaBeforeRequest() {'''
addition = '''    @Test fun explicitOpenRouterLimitSourceOverridesLegacyProviderCodeHeuristic() {
        fun metadata(source: String, providerCode: Int? = null): JSONObject {
            val value = JSONObject().put("limit_source", source)
            if (providerCode != null) value.put("provider_code", providerCode)
            return value
        }
        assertEquals("account", OpenRouterFreeQuotaManager.accountQuotaScope(
            429, metadata("openrouter_free_tier_per_minute", 429)))
        assertEquals("account", OpenRouterFreeQuotaManager.accountQuotaScope(
            429, metadata("openrouter_free_tier_daily", 429)))
        assertEquals("model", OpenRouterFreeQuotaManager.accountQuotaScope(
            429, metadata("upstream_provider_shared_pool")))
        assertEquals("account", OpenRouterFreeQuotaManager.accountQuotaScope(
            402, metadata("openrouter_in_flight_budget")))
        assertEquals("account", OpenRouterFreeQuotaManager.accountQuotaScope(
            402, metadata("openrouter_key_limit")))
        assertEquals("account", OpenRouterFreeQuotaManager.accountQuotaScope(
            402, metadata("openrouter_credits")))
    }

    @Test fun unknownLimitSourcePreservesLegacyProviderCodeFallback() {
        assertEquals("model", OpenRouterFreeQuotaManager.accountQuotaScope(
            429, JSONObject("""{"limit_source":"future_unknown","provider_code":429}""")))
        assertEquals("account", OpenRouterFreeQuotaManager.accountQuotaScope(
            429, JSONObject("""{"limit_source":"future_unknown"}""")))
    }

'''
if "explicitOpenRouterLimitSourceOverridesLegacyProviderCodeHeuristic" not in test:
    if marker not in test:
        raise SystemExit("Build244 test insertion anchor missing.")
    test = test.replace(marker, addition + marker, 1)
tests.write_text(test)

version = version.replace("versionCode = 243", "versionCode = 244", 1)
version = version.replace('versionName = "1.10.197"', 'versionName = "1.10.198"', 1)
gradle.write_text(version)
print("Build244 explicit OpenRouter limit_source classification and regression tests applied.")
