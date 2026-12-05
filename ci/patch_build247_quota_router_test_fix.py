#!/usr/bin/env python3
"""Build247: repair Build246 router regression fixtures and keep tests inside their class."""
from pathlib import Path
import sys

root = Path(sys.argv[1]).resolve()
gradle = root / "app/build.gradle.kts"
test = root / "app/src/test/java/com/aetherai/app/data/OpenRouterAccountQuotaFallbackTest.kt"
for path in (gradle, test):
    if not path.is_file():
        raise SystemExit(f"Build247 required source missing: {path}")

g = gradle.read_text()
if 'versionCode = 247' in g and 'versionName = "1.10.201"' in g:
    print("Build247 already applied.")
    raise SystemExit(0)
if 'versionCode = 245' not in g or 'versionName = "1.10.199"' not in g:
    raise SystemExit("Build247 requires the verified Build245 baseline.")

s = test.read_text()
if "explicitLimitSourceAccountBlockIsHonoredByRouter" not in s:
    if "import org.json.JSONObject" not in s:
        s = s.replace("import org.junit.Test", "import org.junit.Test\nimport org.json.JSONObject")
    addition = '''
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
    # Insert before the class's final closing brace; never append at file scope.
    closing = s.rfind("}")
    if closing < 0:
        raise SystemExit("Build247 could not locate the test class closing brace.")
    s = s[:closing] + addition + "\n" + s[closing:]

for marker in (
    "explicitLimitSourceAccountBlockIsHonoredByRouter",
    "explicitUpstreamPoolLimitSourceAllowsNextFreeOpenRouterEndpoint",
):
    if s.count(marker) != 1:
        raise SystemExit(f"Build247 expected exactly one {marker} test.")
# The fixture helpers must remain members of the same class as the tests.
if s.rfind("private fun seedFreeModels()") > s.find("explicitLimitSourceAccountBlockIsHonoredByRouter"):
    raise SystemExit("Build247 test placement is not inside the fixture class.")

test.write_text(s)
g = g.replace("versionCode = 245", "versionCode = 247", 1)
g = g.replace('versionName = "1.10.199"', 'versionName = "1.10.201"', 1)
gradle.write_text(g)
print("Build247 router regression tests inserted inside their fixture class; version 1.10.201 / 247.")
