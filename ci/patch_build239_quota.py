#!/usr/bin/env python3
from pathlib import Path
import sys

root = Path(sys.argv[1])
asset = Path(__file__).resolve().parent / "build239"
gradle = root / "app/build.gradle.kts"
provider = root / "app/src/main/java/com/aetherai/app/data/OpenAiCompatibleProvider.kt"
activity = root / "app/src/main/java/com/aetherai/app/MainActivity.kt"
manager_target = root / "app/src/main/java/com/aetherai/app/data/OpenRouterFreeQuotaManager.kt"
if not all(p.is_file() for p in (gradle, provider, activity)):
    raise SystemExit("Build239 required source is missing.")
version = gradle.read_text()
if "versionCode = 239" in version and 'versionName = "1.10.193"' in version and manager_target.is_file():
    print("Build239 already applied.")
    raise SystemExit(0)
if "versionCode = 237" not in version or 'versionName = "1.10.191"' not in version:
    raise SystemExit("Expected Build237 baseline (1.10.191 / 237); refusing unknown source.")

def copy(name, target):
    src = asset / name
    if not src.is_file():
        raise SystemExit(f"Missing Build239 asset: {src}")
    target.parent.mkdir(parents=True, exist_ok=True)
    content = src.read_text()
    if target.exists() and target.read_text() != content:
        raise SystemExit(f"Refusing to overwrite unexpected file: {target}")
    target.write_text(content)

copy("OpenRouterFreeQuotaManager.kt", manager_target)
copy("OpenRouterFreeQuotaManagerTest.kt", root / "app/src/test/java/com/aetherai/app/data/OpenRouterFreeQuotaManagerTest.kt")
copy("OpenRouterAccountQuotaFallbackTest.kt", root / "app/src/test/java/com/aetherai/app/data/OpenRouterAccountQuotaFallbackTest.kt")

a = activity.read_text()
def replace_once(source, old, new, label):
    if old not in source:
        raise SystemExit(f"Build239 patch anchor missing: {label}")
    return source.replace(old, new, 1)

if "OpenRouterFreeQuotaManager.restore(prefs)" not in a:
    a = replace_once(a, "        OpenRouterEndpointCatalog.restore(prefs)\n",
        "        OpenRouterEndpointCatalog.restore(prefs)\n        com.aetherai.app.data.OpenRouterFreeQuotaManager.restore(prefs)\n", "startup quota restore")
if "OpenRouterFreeQuotaManager.refreshIfStale(openRouterKey)" not in a:
    a = replace_once(a, '                val openRouterKey = providerKeys["openrouter"].orEmpty()\n',
        '                val openRouterKey = providerKeys["openrouter"].orEmpty()\n                if (openRouterKey.isNotBlank()) {\n                    runCatching { com.aetherai.app.data.OpenRouterFreeQuotaManager.refreshIfStale(openRouterKey) }\n                }\n',
        "request-time quota refresh")
ui = '''            Text("This month: %.4f credits · %d requests · Budget: %.4f credits".format(java.util.Locale.US, spent, ledger.monthToDateRequestCount(), budget),
                color = Muted, fontSize = 11.sp)
'''
if "Free-model daily quota:" not in a:
    a = replace_once(a, ui, ui + '''            val freeQuota = com.aetherai.app.data.OpenRouterFreeQuotaManager.currentSnapshot()
                ?.takeIf { com.aetherai.app.data.OpenRouterFreeQuotaManager.isFresh() }
            Text(
                freeQuota?.let { "Free-model daily quota: ${it.remaining} of ${it.limit} requests remaining (UTC)." }
                    ?: "Free-model quota not verified. Free Only :free models remain blocked until a fresh key-status check succeeds.",
                color = Muted, fontSize = 11.sp
            )
''', "quota status UI")
activity.write_text(a)

p = provider.read_text()
request_anchor = '''        if (id == "openrouter") {
            OpenRouterToolCalling.addToolConfiguration(payload, options)'''
if "OpenRouterFreeQuotaManager.acquire(model, apiKey)" not in p:
    p = replace_once(p, request_anchor, '''        if (id == "openrouter") {
            if (OpenRouterProviderRoutingPolicy.isFreeOnlyEnforced(options) && model.endsWith(":free", ignoreCase = true)) {
                val quotaDecision = OpenRouterFreeQuotaManager.acquire(model, apiKey)
                if (!quotaDecision.allowed) {
                    throw ProviderException(
                        providerId = id, model = model,
                        kind = ProviderFailureKind.QUOTA_OR_RATE_LIMIT,
                        message = quotaDecision.reason,
                        quotaMetric = "free_model_daily_requests",
                        quotaScope = "account",
                        retryDelayMillis = quotaDecision.retryAfterMillis
                    )
                }
            }
            OpenRouterToolCalling.addToolConfiguration(payload, options)''', "free-model request guard")

helper_anchor = "    private fun classifyFailure(code: Int, message: String): ProviderFailureKind {"
if "private fun openRouterQuotaScope(" not in p:
    p = replace_once(p, helper_anchor, '''    private fun openRouterQuotaScope(code: Int, body: String): String {
        if (id != "openrouter") return "model"
        val metadata = runCatching { JSONObject(body).optJSONObject("error")?.optJSONObject("metadata") }.getOrNull()
        return OpenRouterFreeQuotaManager.accountQuotaScope(code, metadata)
    }

    private fun recordOpenRouterPlatformLimit(response: okhttp3.Response) {
        if (id == "openrouter") OpenRouterFreeQuotaManager.recordPlatformRateLimit(
            response.header("X-RateLimit-Reset")?.toLongOrNull()
        )
    }

''' + helper_anchor, "account error classifier")

old_stream = '''                    val detail = runCatching { JSONObject(body).optJSONObject("error")?.optString("message") }
                        .getOrNull()?.takeIf { it.isNotBlank() }
                    val message = detail ?: "$displayName request failed (${response.code}). Check your key and model."
                    throw ProviderException(providerId=id, model=model, kind=classifyFailure(response.code, message), message=message, statusCode=response.code)'''
new_stream = '''                    val errorObject = runCatching { JSONObject(body).optJSONObject("error") }.getOrNull()
                    val detail = errorObject?.optString("message")?.takeIf { it.isNotBlank() }
                    val message = detail ?: "$displayName request failed (${response.code}). Check your key and model."
                    val quotaScope = openRouterQuotaScope(response.code, body)
                    if (quotaScope == "account" && response.code == 429) recordOpenRouterPlatformLimit(response)
                    throw ProviderException(
                        providerId = id, model = model,
                        kind = if (quotaScope == "account") ProviderFailureKind.QUOTA_OR_RATE_LIMIT else classifyFailure(response.code, message),
                        message = message, statusCode = response.code, quotaScope = quotaScope
                    )'''
p = replace_once(p, old_stream, new_stream, "stream HTTP error classification")

sse_anchor = '''                    val obj = parsedObject
                    if (id == "openrouter") metadata = mergeOpenRouterMetadata(metadata, parseOpenRouterResponseMetadata(obj, model))'''
sse_new = '''                    val obj = parsedObject
                    if (id == "openrouter") {
                        val streamError = obj.optJSONObject("error")
                        if (streamError != null) {
                            val errorCode = streamError.opt("code")?.toString()?.toIntOrNull() ?: 0
                            val errorMessage = streamError.optString("message", "OpenRouter streamed an error.")
                            val quotaScope = OpenRouterFreeQuotaManager.accountQuotaScope(errorCode, streamError.optJSONObject("metadata"))
                            if (quotaScope == "account" && errorCode == 429) recordOpenRouterPlatformLimit(response)
                            throw ProviderException(
                                providerId = id, model = model,
                                kind = if (quotaScope == "account") ProviderFailureKind.QUOTA_OR_RATE_LIMIT else classifyFailure(errorCode, errorMessage),
                                message = errorMessage, statusCode = errorCode, quotaScope = quotaScope
                            )
                        }
                        metadata = mergeOpenRouterMetadata(metadata, parseOpenRouterResponseMetadata(obj, model))
                    }'''
p = replace_once(p, sse_anchor, sse_new, "mid-stream SSE error handling")

old_generate = '''                    val detail = runCatching {
                        JSONObject(body).optJSONObject("error")?.optString("message")
                    }.getOrNull()?.takeIf { it.isNotBlank() }

                    val message = detail ?: "$displayName request failed (${response.code}). Check your key and model."
                    throw ProviderException(
                        providerId = id,
                        model = model,
                        kind = classifyFailure(response.code, message),
                        message = message,
                        statusCode = response.code
                    )'''
new_generate = '''                    val errorObject = runCatching { JSONObject(body).optJSONObject("error") }.getOrNull()
                    val detail = errorObject?.optString("message")?.takeIf { it.isNotBlank() }
                    val message = detail ?: "$displayName request failed (${response.code}). Check your key and model."
                    val quotaScope = openRouterQuotaScope(response.code, body)
                    if (quotaScope == "account" && response.code == 429) recordOpenRouterPlatformLimit(response)
                    throw ProviderException(
                        providerId = id,
                        model = model,
                        kind = if (quotaScope == "account") ProviderFailureKind.QUOTA_OR_RATE_LIMIT else classifyFailure(response.code, message),
                        message = message,
                        statusCode = response.code,
                        quotaScope = quotaScope
                    )'''
p = replace_once(p, old_generate, new_generate, "non-streaming HTTP error classification")

catch_anchor = '''                if (ex.kind == ProviderFailureKind.MISSING_OR_INVALID_KEY) {
                    providersWithRejectedCredentials.add(provider.id)
                }'''
if p.count(catch_anchor) < 2:
    raise SystemExit("Build239 account-scope router catch anchors missing.")
p = p.replace(catch_anchor, catch_anchor + '''
                if (ex.quotaScope == "account") {
                    providersWithRejectedCredentials.add(provider.id)
                }''', 2)
provider.write_text(p)

version = gradle.read_text().replace("versionCode = 237", "versionCode = 239", 1)
version = version.replace('versionName = "1.10.191"', 'versionName = "1.10.193"', 1)
gradle.write_text(version)
print("Build239 account quota, persisted 20 RPM guard, account-scoped errors and status UI applied.")
