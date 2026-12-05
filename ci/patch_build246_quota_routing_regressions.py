#!/usr/bin/env python3
"""Build246: verify Build244 limit_source classification at the actual router boundary."""
from pathlib import Path
import sys
root=Path(sys.argv[1]).resolve()
gradle=root/"app/build.gradle.kts"
test=root/"app/src/test/java/com/aetherai/app/data/OpenRouterAccountQuotaFallbackTest.kt"
for p in (gradle,test):
    if not p.is_file(): raise SystemExit(f"Build246 required source missing: {p}")
v=gradle.read_text()
if 'versionCode = 246' in v and 'versionName = "1.10.200"' in v:
    print("Build246 already applied."); raise SystemExit(0)
if 'versionCode = 245' not in v or 'versionName = "1.10.199"' not in v:
    raise SystemExit("Build246 requires Build245 baseline (1.10.199 / 245).")
s=test.read_text()
if "explicitLimitSourceAccountBlockIsHonoredByRouter" not in s:
    if "import org.json.JSONObject" not in s:
        s=s.replace("import org.junit.Test","import org.junit.Test\nimport org.json.JSONObject")
    addition='''

    @Test fun explicitLimitSourceAccountBlockIsHonoredByRouter() = runBlocking {
        seedFreeModels()
        val scope = OpenRouterFreeQuotaManager.accountQuotaScope(
            429, JSONObject().put("limit_source", "openrouter_free_tier_per_minute")
        )
        val attempts = mutableListOf<String>()
        val openRouter = FakeProvider("openrouter") { model ->
            attempts += model
            throw ProviderException(
                providerId = "openrouter", model = model,
                kind = ProviderFailureKind.QUOTA_OR_RATE_LIMIT,
                message = "OpenRouter account-wide free-tier limit.",
                statusCode = 429, quotaScope = scope
            )
        }
        val gemini = FakeProvider("gemini") { "eligible-free-provider" }
        val router = QuotaAwareRouter(
            providers = mapOf("openrouter" to openRouter, "gemini" to gemini),
            apiKeys = mapOf("openrouter" to "test-key", "gemini" to "test-key")
        )
        val result = router.executeWithMetadata(
            routes(), emptyList(), options().copy(freeOnlyMode = true, allowPaidApi = false)
        )
        assertEquals("account", scope)
        assertEquals("gemini", result.providerId)
        assertEquals(listOf("test/model-a:free"), attempts)
        assertEquals("eligible-free-provider", result.text)
    }

    @Test fun explicitUpstreamPoolLimitSourceAllowsNextFreeOpenRouterEndpoint() = runBlocking {
        seedFreeModels()
        val scope = OpenRouterFreeQuotaManager.accountQuotaScope(
            429, JSONObject().put("limit_source", "upstream_provider_shared_pool")
        )
        val attempts = mutableListOf<String>()
        val openRouter = FakeProvider("openrouter") { model ->
            attempts += model
            if (attempts.size == 1) throw ProviderException(
                providerId = "openrouter", model = model,
                kind = ProviderFailureKind.QUOTA_OR_RATE_LIMIT,
                message = "Upstream provider shared pool is at capacity.",
                statusCode = 429, quotaScope = scope
            )
            "second-free-endpoint"
        }
        val gemini = FakeProvider("gemini") { "not-needed" }
        val router = QuotaAwareRouter(
            providers = mapOf("openrouter" to openRouter, "gemini" to gemini),
            apiKeys = mapOf("openrouter" to "test-key", "gemini" to "test-key")
        )
        val result = router.executeWithMetadata(
            routes(), emptyList(), options().copy(freeOnlyMode = true, allowPaidApi = false)
        )
        assertEquals("model", scope)
        assertEquals(listOf("test/model-a:free", "test/model-b:free"), attempts)
        assertEquals("openrouter", result.providerId)
        assertEquals("second-free-endpoint", result.text)
    }
'''
    s += addition
test.write_text(s)
v=v.replace("versionCode = 245","versionCode = 246",1).replace('versionName = "1.10.199"','versionName = "1.10.200"',1)
gradle.write_text(v)
print("Build246 explicit limit_source-to-router regression tests applied.")
