#!/usr/bin/env python3
"""Build 182: harden quota-aware routing and provider fallback."""
from pathlib import Path
import re, sys

root = Path(sys.argv[1])
base = root / "app/src/main/java/com/aetherai/app"
router_path = base / "data/OpenAiCompatibleProvider.kt"
gemini_path = base / "data/GeminiProvider.kt"
main_path = base / "MainActivity.kt"
tests_path = root / "app/src/test/java/com/aetherai/app/RouterAndExportTest.kt"
gradle_path = root / "app/build.gradle.kts"

def read(path):
    if not path.is_file():
        raise SystemExit(f"Required source file missing: {path}")
    return path.read_text(encoding="utf-8")

def replace_once(text, old, new, label):
    count = text.count(old)
    if count != 1:
        if new in text:
            return text
        raise SystemExit(f"Expected one {label} anchor; found {count}")
    return text.replace(old, new, 1)

router = read(router_path)
router = replace_once(router, '''        val eligible = routes.filter { route ->
            if (options.freeOnlyMode && !options.allowPaidApi) {
                route.isFreeTier
            } else {
                true
            }
        }
''', '''        // Paid routes require the explicit Allow Paid Fallback authorization.
        val eligible = routes.filter { route -> route.isFreeTier || options.allowPaidApi }
''', "paid-route filter")
router = router.replace(
    "No eligible free provider route is available, and automatic paid API usage is turned off.",
    "No eligible provider route is available. Paid providers remain blocked until Allow Paid Fallback is explicitly enabled."
)

loop_old = '''        var lastError: Throwable? = null
        for ((index, route) in eligibleRoutes.withIndex()) {
            val provider = providers[route.providerId] ?: continue
'''
loop_new = '''        var lastError: Throwable? = null
        val providersWithRejectedCredentials = mutableSetOf<String>()
        for ((index, route) in eligibleRoutes.withIndex()) {
            if (route.providerId in providersWithRejectedCredentials) continue
            val provider = providers[route.providerId] ?: continue
'''
if router.count(loop_old) == 2:
    router = router.replace(loop_old, loop_new, 2)
elif router.count(loop_new) != 2:
    raise SystemExit("Expected both routing loops for credential-failure tracking")

key_old = '''            val key = apiKeys[route.providerId].orEmpty()
            val perCallOptions = options.copy(
'''
key_new = '''            val key = apiKeys[route.providerId].orEmpty()
            if (ProviderCatalog.byId(route.providerId).requiresApiKey && key.isBlank()) {
                val missingKey = ProviderException(
                    providerId = provider.id,
                    model = route.model,
                    kind = ProviderFailureKind.MISSING_OR_INVALID_KEY,
                    message = "Add your ${provider.displayName} API key in Settings to use this provider."
                )
                lastError = missingKey
                providersWithRejectedCredentials.add(provider.id)
                if (!options.automaticFallback || index == eligibleRoutes.lastIndex) throw missingKey
                continue
            }
            val perCallOptions = options.copy(
'''
if router.count(key_old) == 2:
    router = router.replace(key_old, key_new, 2)
elif router.count(key_new) != 2:
    raise SystemExit("Expected both provider credential checks")

catch_pairs = [
('''            } catch (ex: ProviderException) {
                lastError = ex
                val canFailOver = options.automaticFallback &&
''',
 '''            } catch (ex: ProviderException) {
                lastError = ex
                if (ex.kind == ProviderFailureKind.MISSING_OR_INVALID_KEY) {
                    providersWithRejectedCredentials.add(provider.id)
                }
                val canFailOver = options.automaticFallback &&
'''),
('''            } catch (ex: ProviderException) {
                lastError = ex
                val canFailOver = !emittedAnyChunk &&
''',
 '''            } catch (ex: ProviderException) {
                lastError = ex
                if (ex.kind == ProviderFailureKind.MISSING_OR_INVALID_KEY) {
                    providersWithRejectedCredentials.add(provider.id)
                }
                val canFailOver = !emittedAnyChunk &&
''')
]
for old, new in catch_pairs:
    router = replace_once(router, old, new, "provider exception handler")

# Transient network I/O is a retryable availability failure, not a permanent unknown error.
router = router.replace(
    "kind = ProviderFailureKind.NETWORK_OR_OTHER,\n                message = e.message?.takeIf { it.isNotBlank() } ?: \"Network error while contacting $displayName.\",",
    "kind = ProviderFailureKind.MODEL_OR_SERVICE_UNAVAILABLE,\n                message = e.message?.takeIf { it.isNotBlank() } ?: \"Network error while contacting $displayName.\","
)
router_path.write_text(router, encoding="utf-8")

gemini = read(gemini_path)
gemini = gemini.replace(
    "kind = ProviderFailureKind.NETWORK_OR_OTHER,\n                message = e.message?.takeIf { it.isNotBlank() } ?: \"Network error while contacting Gemini.\",",
    "kind = ProviderFailureKind.MODEL_OR_SERVICE_UNAVAILABLE,\n                message = e.message?.takeIf { it.isNotBlank() } ?: \"Network error while contacting Gemini.\","
)
old_classifier = '''    private fun classifyGeminiFailure(code: Int, message: String): ProviderFailureKind {
        val lower = message.lowercase()
        return when {
            code == 429 || "quota" in lower || "rate limit" in lower || "resource_exhausted" in lower ->
                ProviderFailureKind.QUOTA_OR_RATE_LIMIT
            code in listOf(500, 502, 503, 504) || "overloaded" in lower || "unavailable" in lower ->
                ProviderFailureKind.MODEL_OR_SERVICE_UNAVAILABLE
            code in listOf(400, 401, 403) && ("key" in lower || "api_key" in lower || "permission" in lower || code == 401) ->
                ProviderFailureKind.MISSING_OR_INVALID_KEY
            else -> ProviderFailureKind.NETWORK_OR_OTHER
        }
    }
'''
new_classifier = '''    internal fun classifyGeminiFailure(code: Int, message: String): ProviderFailureKind {
        val lower = message.lowercase()
        val modelUnavailable = "model" in lower && (
            "not found" in lower || "not supported" in lower || "unsupported" in lower ||
                "not available" in lower || "does not support" in lower
            )
        return when {
            code == 429 || "quota" in lower || "rate limit" in lower || "resource_exhausted" in lower ->
                ProviderFailureKind.QUOTA_OR_RATE_LIMIT
            code in listOf(408, 425, 500, 502, 503, 504) ||
                (code == 404 && modelUnavailable) || (code == 400 && modelUnavailable) ||
                "overloaded" in lower || "temporarily unavailable" in lower ->
                ProviderFailureKind.MODEL_OR_SERVICE_UNAVAILABLE
            code in listOf(400, 401, 403) && ("key" in lower || "api_key" in lower || "permission" in lower || code == 401) ->
                ProviderFailureKind.MISSING_OR_INVALID_KEY
            else -> ProviderFailureKind.NETWORK_OR_OTHER
        }
    }
'''
gemini = replace_once(gemini, old_classifier, new_classifier, "Gemini error classifier")
gemini_path.write_text(gemini, encoding="utf-8")

main = read(main_path)
main = replace_once(
    main,
    "router.streamExecute(optimizedRoutes, effectiveHistory, options).collect { event ->",
    "router.streamExecute(modeRoutes, effectiveHistory, modeOptions).collect { event ->",
    "active routing-mode invocation"
)
main_path.write_text(main, encoding="utf-8")

tests = read(tests_path)
if "paidRoutesStayBlockedWhenFreeOnlyToggleIsOffWithoutExplicitAuthorization" not in tests:
    addition = '''
    @Test
    fun paidRoutesStayBlockedWhenFreeOnlyToggleIsOffWithoutExplicitAuthorization() = runBlocking {
        var paidProviderCalled = false
        val openai = FakeProvider("openai", "OpenAI", supportsImages = true) {
            paidProviderCalled = true
            "Paid reply"
        }
        val router = QuotaAwareRouter(mapOf("openai" to openai), mapOf("openai" to "test-key"))
        var blocked = false
        try {
            router.execute(
                listOf(ProviderRoute("openai", "gpt-6-luna", isFreeTier = false)),
                listOf(ChatMessage(text = "Hello", fromUser = true)),
                ChatOptions(freeOnlyMode = false, automaticFallback = true, allowPaidApi = false)
            )
        } catch (_: IllegalStateException) { blocked = true }
        assertTrue(blocked)
        assertFalse(paidProviderCalled)
    }

    @Test
    fun paidRouteRunsOnlyAfterExplicitAuthorization() = runBlocking {
        val openai = FakeProvider("openai", "OpenAI", supportsImages = true) { "Authorized paid reply" }
        val router = QuotaAwareRouter(mapOf("openai" to openai), mapOf("openai" to "test-key"))
        val result = router.execute(
            listOf(ProviderRoute("openai", "gpt-6-luna", isFreeTier = false)),
            listOf(ChatMessage(text = "Hello", fromUser = true)),
            ChatOptions(freeOnlyMode = false, automaticFallback = true, allowPaidApi = true)
        )
        assertEquals("Authorized paid reply", result)
    }

    @Test
    fun missingCredentialSkipsOtherModelsFromSameProviderAndFallsBack() = runBlocking {
        var geminiCalls = 0
        val gemini = FakeProvider("gemini", "Gemini", supportsImages = true) {
            geminiCalls++
            "Unexpected Gemini call"
        }
        val groq = FakeProvider("groq", "Groq") { "Groq fallback" }
        val router = QuotaAwareRouter(
            mapOf("gemini" to gemini, "groq" to groq),
            mapOf("gemini" to "", "groq" to "groq-key")
        )
        val result = router.executeWithMetadata(
            listOf(
                ProviderRoute("gemini", "gemini-3.8-flash", isFreeTier = true),
                ProviderRoute("gemini", "gemini-3.5-flash-lite", isFreeTier = true),
                ProviderRoute("groq", "llama-3.3-70b-versatile", isFreeTier = true)
            ),
            listOf(ChatMessage(text = "Hello", fromUser = true)),
            ChatOptions(freeOnlyMode = true, automaticFallback = true, allowPaidApi = false)
        )
        assertEquals("Groq fallback", result.text)
        assertEquals(0, geminiCalls)
        assertEquals("groq", result.providerId)
        assertTrue(result.didFailOver)
    }

    @Test
    fun geminiUnknownModelAndQuotaErrorsAreClassifiedForFallback() {
        val gemini = com.aetherai.app.data.GeminiProvider()
        assertEquals(ProviderFailureKind.MODEL_OR_SERVICE_UNAVAILABLE,
            gemini.classifyGeminiFailure(404, "models/gemini-test is not found"))
        assertEquals(ProviderFailureKind.QUOTA_OR_RATE_LIMIT,
            gemini.classifyGeminiFailure(403, "RESOURCE_EXHAUSTED: quota exceeded"))
    }
'''
    tests = replace_once(tests, "    @Test\n    fun exportsConversationInMarkdownAndJson()", addition + "\n    @Test\n    fun exportsConversationInMarkdownAndJson()", "router test insertion point")
tests_path.write_text(tests, encoding="utf-8")

gradle = read(gradle_path)
gradle, n_code = re.subn(r"versionCode\s*=\s*\d+", "versionCode = 182", gradle, count=1)
gradle, n_name = re.subn(r'versionName\s*=\s*"[^"]+"', 'versionName = "1.10.136"', gradle, count=1)
if n_code != 1 or n_name != 1:
    raise SystemExit("Could not safely set Build 182 version metadata")
gradle_path.write_text(gradle, encoding="utf-8")

(root / "BUILD182_CHANGELOG.md").write_text("""# NOUS Build 182 — Intelligent Provider Routing & Gemini Quota Resilience

- Paid routes are blocked unless Allow Paid Fallback is explicitly enabled, even when Free-Tier Only is switched off.
- Skip additional models for a provider after its API credential is rejected.
- Treat transient network I/O errors as retryable availability failures.
- Classify Gemini quota exhaustion and unknown/unavailable models for provider failover.
- Use the selected routing mode's computed routes and options for streaming requests.
- Add regression tests for paid authorization, missing credentials, Gemini error classification, and failover.
- Correct patched-source archive packaging and upload.
- Version 1.10.136 (versionCode 182).
""", encoding="utf-8")

print("Applied NOUS Build 182 routing hardening and version 1.10.136 (182).")
