#!/usr/bin/env python3
"""Build244: prefer explicit OpenRouter metadata.limit_source classification."""
from pathlib import Path
import sys
root=Path(sys.argv[1]).resolve()
gradle=root/"app/build.gradle.kts"
manager=root/"app/src/main/java/com/aetherai/app/data/OpenRouterFreeQuotaManager.kt"
tests=root/"app/src/test/java/com/aetherai/app/data/OpenRouterFreeQuotaManagerTest.kt"
for p in (gradle,manager,tests):
    if not p.is_file(): raise SystemExit(f"Build244 required source missing: {p}")
v=gradle.read_text()
if 'versionCode = 244' in v and 'versionName = "1.10.198"' in v: raise SystemExit(0)
if 'versionCode = 243' not in v or 'versionName = "1.10.197"' not in v: raise SystemExit("Expected Build243 baseline.")
s=manager.read_text()
start=s.index("    fun accountQuotaScope(httpCode: Int, metadata: JSONObject?): String {")
end=s.index("\n    }",start)+6
replacement='''    fun accountQuotaScope(httpCode: Int, metadata: JSONObject?): String {
        // Explicit OpenRouter limit_source takes precedence over the legacy provider_code heuristic.
        when (metadata?.optString("limit_source").orEmpty()) {
            "openrouter_free_tier_per_minute", "openrouter_free_tier_daily",
            "openrouter_in_flight_budget", "openrouter_key_limit", "openrouter_credits" -> return "account"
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
s=s[:start]+replacement+s[end:]
manager.write_text(s)
t=tests.read_text()
marker='    @Test fun differentApiKeyInvalidatesCachedQuotaBeforeRequest() {'
addition='''    @Test fun explicitLimitSourceOverridesLegacyProviderCode() {
        fun meta(source: String, code: Int? = null): JSONObject {
            val value = JSONObject().put("limit_source", source)
            if (code != null) value.put("provider_code", code)
            return value
        }
        assertEquals("account", OpenRouterFreeQuotaManager.accountQuotaScope(429, meta("openrouter_free_tier_per_minute", 429)))
        assertEquals("account", OpenRouterFreeQuotaManager.accountQuotaScope(429, meta("openrouter_free_tier_daily", 429)))
        assertEquals("model", OpenRouterFreeQuotaManager.accountQuotaScope(429, meta("upstream_provider_shared_pool")))
        assertEquals("account", OpenRouterFreeQuotaManager.accountQuotaScope(402, meta("openrouter_in_flight_budget")))
        assertEquals("account", OpenRouterFreeQuotaManager.accountQuotaScope(402, meta("openrouter_key_limit")))
        assertEquals("account", OpenRouterFreeQuotaManager.accountQuotaScope(402, meta("openrouter_credits")))
    }

    @Test fun unknownLimitSourceUsesLegacyProviderCodeFallback() {
        assertEquals("model", OpenRouterFreeQuotaManager.accountQuotaScope(429, JSONObject("""{"limit_source":"future_unknown","provider_code":429}""")))
        assertEquals("account", OpenRouterFreeQuotaManager.accountQuotaScope(429, JSONObject("""{"limit_source":"future_unknown"}""")))
    }

'''
if "explicitLimitSourceOverridesLegacyProviderCode" not in t:
    if marker not in t: raise SystemExit("Build244 test insertion anchor missing.")
    t=t.replace(marker,addition+marker,1)
tests.write_text(t)
v=v.replace("versionCode = 243","versionCode = 244",1).replace('versionName = "1.10.197"','versionName = "1.10.198"',1)
gradle.write_text(v)
print("Build244 explicit OpenRouter limit_source classifier and tests applied.")
