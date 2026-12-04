#!/usr/bin/env python3
from pathlib import Path
import sys

if len(sys.argv) != 2:
    raise SystemExit("Usage: patch_build239_quota.py <AetherAI project directory>")
root = Path(sys.argv[1])
asset_dir = Path(__file__).resolve().parent / "build239"
gradle = root / "app/build.gradle.kts"
provider = root / "app/src/main/java/com/aetherai/app/data/OpenAiCompatibleProvider.kt"
activity = root / "app/src/main/java/com/aetherai/app/MainActivity.kt"
for path in (gradle, provider, activity):
    if not path.is_file():
        raise SystemExit(f"Required Build239 source is missing: {path}")
version = gradle.read_text()
manager_target = root / "app/src/main/java/com/aetherai/app/data/OpenRouterFreeQuotaManager.kt"
if "versionCode = 239" in version and 'versionName = "1.10.193"' in version and manager_target.is_file():
    print("Build239 quota intelligence is already applied.")
    raise SystemExit(0)
if "versionCode = 237" not in version or 'versionName = "1.10.191"' not in version:
    raise SystemExit("Expected verified Build237 source (1.10.191 / 237); refusing an unknown baseline.")

def copy_source(name: str, target: Path):
    source = asset_dir / name
    if not source.is_file():
        raise SystemExit(f"Build239 source/test input is missing: {source}")
    target.parent.mkdir(parents=True, exist_ok=True)
    content = source.read_text()
    if target.exists() and target.read_text() != content:
        raise SystemExit(f"Refusing to overwrite different existing source: {target}")
    target.write_text(content)

copy_source("OpenRouterFreeQuotaManager.kt", manager_target)
copy_source("OpenRouterFreeQuotaManagerTest.kt", root / "app/src/test/java/com/aetherai/app/data/OpenRouterFreeQuotaManagerTest.kt")

activity_text = activity.read_text()
startup_anchor = "        OpenRouterEndpointCatalog.restore(prefs)\n"
if "OpenRouterFreeQuotaManager.restore(prefs)" not in activity_text:
    if startup_anchor not in activity_text:
        raise SystemExit("Build239 app-start quota restore anchor missing.")
    activity_text = activity_text.replace(startup_anchor, startup_anchor + "        com.aetherai.app.data.OpenRouterFreeQuotaManager.restore(prefs)\n", 1)

request_anchor = '                val openRouterKey = providerKeys["openrouter"].orEmpty()\n'
if "OpenRouterFreeQuotaManager.refreshIfStale(openRouterKey)" not in activity_text:
    if request_anchor not in activity_text:
        raise SystemExit("Build239 request-time quota refresh anchor missing.")
    activity_text = activity_text.replace(
        request_anchor,
        request_anchor + '''                if (openRouterKey.isNotBlank()) {
                    runCatching { com.aetherai.app.data.OpenRouterFreeQuotaManager.refreshIfStale(openRouterKey) }
                }
''',
        1
    )

quota_ui_anchor = '''            Text("This month: %.4f credits · %d requests · Budget: %.4f credits".format(java.util.Locale.US, spent, ledger.monthToDateRequestCount(), budget),
                color = Muted, fontSize = 11.sp)
'''
if "Free-model daily quota:" not in activity_text:
    if quota_ui_anchor not in activity_text:
        raise SystemExit("Build239 OpenRouter quota status UI anchor missing.")
    activity_text = activity_text.replace(
        quota_ui_anchor,
        quota_ui_anchor + '''            val freeQuota = com.aetherai.app.data.OpenRouterFreeQuotaManager.currentSnapshot()
                ?.takeIf { com.aetherai.app.data.OpenRouterFreeQuotaManager.isFresh() }
            Text(
                freeQuota?.let { "Free-model daily quota: ${it.remaining} of ${it.limit} requests remaining (UTC)." }
                    ?: "Free-model quota not verified. Free Only :free models remain blocked until a fresh key-status check succeeds.",
                color = Muted, fontSize = 11.sp
            )
''',
        1
    )
activity.write_text(activity_text)

provider_text = provider.read_text()
request_policy_anchor = '''        if (id == "openrouter") {
            OpenRouterToolCalling.addToolConfiguration(payload, options)'''
if "OpenRouterFreeQuotaManager.acquire(model)" not in provider_text:
    if request_policy_anchor not in provider_text:
        raise SystemExit("Build239 OpenRouter request quota anchor missing.")
    provider_text = provider_text.replace(
        request_policy_anchor,
        '''        if (id == "openrouter") {
            if (OpenRouterProviderRoutingPolicy.isFreeOnlyEnforced(options) && model.endsWith(":free", ignoreCase = true)) {
                val quotaDecision = OpenRouterFreeQuotaManager.acquire(model)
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
            OpenRouterToolCalling.addToolConfiguration(payload, options)''',
        1
    )

helper_anchor = "    private fun classifyFailure(code: Int, message: String): ProviderFailureKind {"
if "private fun openRouterQuotaScope(" not in provider_text:
    if helper_anchor not in provider_text:
        raise SystemExit("Build239 quota classification helper anchor missing.")
    provider_text = provider_text.replace(
        helper_anchor,
        '''    private fun openRouterQuotaScope(code: Int, body: String): String {
        if (id != "openrouter") return "model"
        val metadata = runCatching { JSONObject(body).optJSONObject("error")?.optJSONObject("metadata") }.getOrNull()
        return OpenRouterFreeQuotaManager.accountQuotaScope(code, metadata)
    }

    private fun recordOpenRouterPlatformLimit(response: okhttp3.Response) {
        if (id == "openrouter") {
            OpenRouterFreeQuotaManager.recordPlatformRateLimit(response.header("X-RateLimit-Reset")?.toLongOrNull())
        }
    }

''' + helper_anchor,
        1
    )

stream_http_old = '''                    val detail = runCatching { JSONObject(body).optJSONObject("error")?.optString("message") }
                        .getOrNull()?.takeIf { it.isNotBlank() }
                    val message = detail ?: "$displayName request failed (${response.code}). Check your key and model."
                    throw ProviderException(providerId=id, model=model, kind=classifyFailure(response.code, message), message=message, statusCode=response.code)'''
stream_http_new = '''                    val errorObject = runCatching { JSONObject(body).optJSONObject("error") }.getOrNull()
                    val detail = errorObject?.optString("message")?.takeIf { it.isNotBlank() }
                    val message = detail ?: "$displayName request failed (${response.code}). Check your key and model."
                    val quotaScope = openRouterQuotaScope(response.code, body)
                    if (quotaScope == "account" && response.code == 429) recordOpenRouterPlatformLimit(response)
                    throw ProviderException(
                        providerId = id, model = model,
                        kind = if (quotaScope == "account") ProviderFailureKind.QUOTA_OR_RATE_LIMIT else classifyFailure(response.code, message),
                        message = message, statusCode = response.code, quotaScope = quotaScope
                    )'''
if stream_http_old not in provider_text:
    raise SystemExit("Build239 streaming HTTP error block not found.")
provider_text = provider_text.replace(stream_http_old, stream_http_new, 1)

sse_anchor = '''                    val obj = parsedObject
                    if (id == "openrouter") metadata = mergeOpenRouterMetadata(metadata, parseOpenRouterResponseMetadata(obj, model))'''
sse_replacement = '''                    val obj = parsedObject
                    if (id == "openrouter") {
                        val streamError = obj.optJSONObject("error")
                        if (streamError != null) {
                            val errorCode = streamError.optInt("code", 0)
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
if sse_anchor not in provider_text:
    raise SystemExit("Build239 streaming SSE error anchor missing.")
provider_text = provider_text.replace(sse_anchor, sse_replacement, 1)

generate_http_old = '''                    val detail = runCatching {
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
generate_http_new = '''                    val errorObject = runCatching { JSONObject(body).optJSONObject("error") }.getOrNull()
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
if generate_http_old not in provider_text:
    raise SystemExit("Build239 non-streaming HTTP error block not found.")
provider_text = provider_text.replace(generate_http_old, generate_http_new, 1)

catch_anchor = '''                if (ex.kind == ProviderFailureKind.MISSING_OR_INVALID_KEY) {
                    providersWithRejectedCredentials.add(provider.id)
                }'''
if provider_text.count(catch_anchor) < 2:
    raise SystemExit("Build239 router catch anchors missing.")
provider_text = provider_text.replace(
    catch_anchor,
    catch_anchor + '''
                if (ex.quotaScope == "account") {
                    providersWithRejectedCredentials.add(provider.id)
                }''',
    2
)
provider.write_text(provider_text)

version = gradle.read_text().replace("versionCode = 237", "versionCode = 239", 1)
version = version.replace('versionName = "1.10.191"', 'versionName = "1.10.193"', 1)
gradle.write_text(version)
print("Build239 account-wide free quota, local RPM guard, account-scoped 429 handling and diagnostics applied.")
