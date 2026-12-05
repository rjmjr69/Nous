#!/usr/bin/env python3
"""Build252: test and centralize OpenRouter HTTP error-body limit_source extraction."""
from pathlib import Path
import sys

root = Path(sys.argv[1]).resolve()
gradle = root / "app/build.gradle.kts"
manager = root / "app/src/main/java/com/aetherai/app/data/OpenRouterFreeQuotaManager.kt"
provider = root / "app/src/main/java/com/aetherai/app/data/OpenAiCompatibleProvider.kt"
tests = root / "app/src/test/java/com/aetherai/app/data/OpenRouterFreeQuotaManagerTest.kt"
for path in (gradle, manager, provider, tests):
    if not path.is_file():
        raise SystemExit("Build252 required source missing: " + str(path))

g = gradle.read_text()
if 'versionCode = 252' in g and 'versionName = "1.10.206"' in g:
    print("Build252 already applied.")
    raise SystemExit(0)
if 'versionCode = 251' not in g or 'versionName = "1.10.205"' not in g:
    raise SystemExit("Build252 requires Build251 baseline (1.10.205 / 251).")

m = manager.read_text()
marker = "    fun accountQuotaScope(httpCode: Int, metadata: JSONObject?): String {"
addition = """    /**
     * Extracts OpenRouter's documented error.metadata.limit_source from an HTTP error body.
     * Malformed/missing metadata deliberately falls back to the established conservative
     * classifier instead of assuming an upstream pool limit.
     */
    fun accountQuotaScopeFromErrorBody(httpCode: Int, body: String): String {
        val metadata = runCatching {
            JSONObject(body).optJSONObject("error")?.optJSONObject("metadata")
        }.getOrNull()
        return accountQuotaScope(httpCode, metadata)
    }

"""
if "fun accountQuotaScopeFromErrorBody(" not in m:
    if marker not in m:
        raise SystemExit("Build252 quota manager insertion anchor missing.")
    m = m.replace(marker, addition + marker, 1)
manager.write_text(m)

p = provider.read_text()
old = """    private fun openRouterQuotaScope(code: Int, body: String): String {
        if (id != "openrouter") return "model"
        val metadata = runCatching { JSONObject(body).optJSONObject("error")?.optJSONObject("metadata") }.getOrNull()
        return OpenRouterFreeQuotaManager.accountQuotaScope(code, metadata)
    }"""
new = """    private fun openRouterQuotaScope(code: Int, body: String): String {
        if (id != "openrouter") return "model"
        return OpenRouterFreeQuotaManager.accountQuotaScopeFromErrorBody(code, body)
    }"""
if old in p:
    p = p.replace(old, new, 1)
elif new not in p:
    raise SystemExit("Build252 could not locate the exact HTTP error-body classifier.")
provider.write_text(p)

t = tests.read_text()
if "httpErrorBodyLimitSourceIsExtractedBeforeClassification" not in t:
    test = r'''
    @Test fun httpErrorBodyLimitSourceIsExtractedBeforeClassification() {
        val accountBody = """{"error":{"message":"free tier exhausted","metadata":{"limit_source":"openrouter_free_tier_daily","provider_code":429}}}"""
        val upstreamBody = """{"error":{"message":"shared pool full","metadata":{"limit_source":"upstream_provider_shared_pool"}}}"""
        assertEquals("account", OpenRouterFreeQuotaManager.accountQuotaScopeFromErrorBody(429, accountBody))
        assertEquals("model", OpenRouterFreeQuotaManager.accountQuotaScopeFromErrorBody(429, upstreamBody))
    }

    @Test fun malformedOrMissingHttpErrorMetadataUsesConservativeFallback() {
        assertEquals("account", OpenRouterFreeQuotaManager.accountQuotaScopeFromErrorBody(429, "not-json"))
        assertEquals("account", OpenRouterFreeQuotaManager.accountQuotaScopeFromErrorBody(
            429, """{"error":{"message":"rate limit"}}"""
        ))
        assertEquals("model", OpenRouterFreeQuotaManager.accountQuotaScopeFromErrorBody(
            429, """{"error":{"metadata":{"provider_code":429}}}"""
        ))
    }
'''
    anchor = "    @Test fun explicitLimitSourceOverridesLegacyProviderCode() {"
    if anchor not in t:
        raise SystemExit("Build252 OpenRouter quota test insertion anchor missing.")
    t = t.replace(anchor, test + "\n" + anchor, 1)
tests.write_text(t)

g = g.replace("versionCode = 251", "versionCode = 252", 1)
g = g.replace('versionName = "1.10.205"', 'versionName = "1.10.206"', 1)
gradle.write_text(g)
print("Build252 centralizes HTTP error-body limit_source extraction and adds malformed-body regression tests.")
