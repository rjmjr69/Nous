from pathlib import Path
import re
import sys

root = Path(sys.argv[1])
guard_path = root / "app/src/main/java/com/aetherai/app/data/PollinationsBillingGuard.kt"
provider_path = root / "app/src/main/java/com/aetherai/app/data/OpenAiCompatibleProvider.kt"
image_path = root / "app/src/main/java/com/aetherai/app/data/ImageGeneratorService.kt"
catalog_path = root / "app/src/main/java/com/aetherai/app/data/ProviderCatalog.kt"
auth_path = root / "app/src/main/java/com/aetherai/app/data/ProviderAccountLinker.kt"
device_path = root / "app/src/main/java/com/aetherai/app/data/PollinationsDeviceAuth.kt"
activity_path = root / "app/src/main/java/com/aetherai/app/MainActivity.kt"
gradle_path = root / "app/build.gradle.kts"
tests_path = root / "app/src/test/java/com/aetherai/app/data/PollinationsBillingGuardTest.kt"

provider, image, catalog, auth, device, activity, gradle = (
    provider_path.read_text(), image_path.read_text(), catalog_path.read_text(),
    auth_path.read_text(), device_path.read_text(), activity_path.read_text(), gradle_path.read_text()
)

if "versionCode = 270" in gradle and 'versionName = "1.10.224"' in gradle:
    gradle = gradle.replace("versionCode = 270", "versionCode = 273", 1)
    gradle = gradle.replace('versionName = "1.10.224"', 'versionName = "1.10.227"', 1)
elif "versionCode = 273" not in gradle or 'versionName = "1.10.227"' not in gradle:
    raise SystemExit("Unexpected Build273 version stamp; refusing to patch.")

guard_source = """package com.aetherai.app.data

import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.util.concurrent.TimeUnit

/**
 * Pollinations is a prepaid service. In Free Only (or whenever paid use is not explicitly enabled),
 * NOUS requires a server-confirmed Quest Pollen-only key. That key-level restriction prevents
 * Pollinations from falling through to the account's paid balance when Quest credits run out.
 */
object PollinationsBillingGuard {
    private val client = OkHttpClient.Builder()
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(8, TimeUnit.SECONDS)
        .callTimeout(12, TimeUnit.SECONDS)
        .followRedirects(false)
        .followSslRedirects(false)
        .build()

    internal fun requiresQuestOnlyKey(freeOnlyMode: Boolean, allowPaidApi: Boolean): Boolean =
        freeOnlyMode || !allowPaidApi

    internal fun isQuestOnlyKeyInfo(body: String): Boolean = runCatching {
        val json = JSONObject(body)
        json.optBoolean("valid", false) && json.optBoolean("questPollenOnly", false)
    }.getOrDefault(false)

    fun requireAllowed(
        apiKey: String,
        model: String,
        freeOnlyMode: Boolean,
        allowPaidApi: Boolean
    ) {
        if (!requiresQuestOnlyKey(freeOnlyMode, allowPaidApi)) return
        if (apiKey.isBlank()) {
            throw ProviderException(
                providerId = "pollinations", model = model,
                kind = ProviderFailureKind.MISSING_OR_INVALID_KEY,
                message = "Connect Pollinations with a Quest Pollen-only key before using it in Free Only."
            )
        }
        val request = Request.Builder()
            .url("https://gen.pollinations.ai/account/key")
            .header("Authorization", "Bearer $apiKey")
            .get()
            .build()
        val response = try {
            client.newCall(request).execute()
        } catch (error: Exception) {
            throw ProviderException(
                providerId = "pollinations", model = model,
                kind = ProviderFailureKind.MODEL_OR_SERVICE_UNAVAILABLE,
                message = "NOUS could not verify that the Pollinations key is Quest-only. The request was skipped to protect your paid balance.",
                cause = error
            )
        }
        response.use {
            val body = it.body?.string().orEmpty()
            if (!it.isSuccessful || !isQuestOnlyKeyInfo(body)) {
                throw ProviderException(
                    providerId = "pollinations", model = model,
                    kind = ProviderFailureKind.MISSING_OR_INVALID_KEY,
                    message = "Pollinations is a prepaid service. Free Only requires a verified Quest Pollen-only key. NOUS skipped this request; reconnect Pollinations and enable Quest Pollen only, or explicitly enable paid-provider use."
                )
            }
        }
    }
}
"""
if not guard_path.exists():
    guard_path.write_text(guard_source)
elif guard_path.read_text() != guard_source:
    raise SystemExit("PollinationsBillingGuard already exists with different content; refusing to overwrite.")

stream_anchor = """    ): Flow<ProviderStreamChunk> = flow {
        val request = buildRequest(history, apiKey, model, options, stream = true)"""
stream_new = """    ): Flow<ProviderStreamChunk> = flow {
        if (id == "pollinations") {
            PollinationsBillingGuard.requireAllowed(apiKey, model, options.freeOnlyMode, options.allowPaidApi)
        }
        val request = buildRequest(history, apiKey, model, options, stream = true)"""
if stream_anchor in provider:
    provider = provider.replace(stream_anchor, stream_new, 1)
elif "PollinationsBillingGuard.requireAllowed(apiKey, model, options.freeOnlyMode, options.allowPaidApi)" not in provider:
    raise SystemExit("Could not find OpenAI-compatible streaming guard anchor.")

reply_anchor = """    ): String = withContext(Dispatchers.IO) {
        if (id == "openrouter" && options.toolDefinitions.isNotEmpty())"""
reply_new = """    ): String = withContext(Dispatchers.IO) {
        if (id == "pollinations") {
            PollinationsBillingGuard.requireAllowed(apiKey, model, options.freeOnlyMode, options.allowPaidApi)
        }
        if (id == "openrouter" && options.toolDefinitions.isNotEmpty())"""
if reply_anchor in provider:
    provider = provider.replace(reply_anchor, reply_new, 1)
elif 'if (id == "pollinations") {\n            PollinationsBillingGuard.requireAllowed' not in provider:
    raise SystemExit("Could not find OpenAI-compatible non-stream guard anchor.")

if "import org.json.JSONObject" not in image:
    image = image.lstrip("\ufeff")
    package_match = re.search(r"(?m)^[ \\t]*package[ \\t]+[A-Za-z0-9_.]+[ \\t]*\\r?$", image)
    if package_match:
        image = image[:package_match.end()] + "\\n\\nimport org.json.JSONObject" + image[package_match.end():]
    else:
        import_match = re.search(r"(?m)^import[ \\t]+", image)
        if not import_match:
            raise SystemExit("Could not locate a Kotlin package or import line in ImageGeneratorService.kt.")
        image = image[:import_match.start()] + "import org.json.JSONObject\\n" + image[import_match.start():]

image = image.replace(
"""        referenceImageBase64: String? = null,
        referenceImageMimeType: String = "image/jpeg"
    ): GeneratedImageOutcome = withContext(Dispatchers.IO) {""",
"""        referenceImageBase64: String? = null,
        referenceImageMimeType: String = "image/jpeg",
        freeOnlyMode: Boolean = true,
        allowPaidApi: Boolean = false
    ): GeneratedImageOutcome = withContext(Dispatchers.IO) {""", 1
)
image = image.replace(
"""        val pollKey = apiKeys["pollinations"].orEmpty().trim()
        if (pollKey.isBlank()) {""",
"""        val pollKey = apiKeys["pollinations"].orEmpty().trim()
        PollinationsBillingGuard.requireAllowed(
            apiKey = pollKey,
            model = "black-forest-labs/flux.1-schnell",
            freeOnlyMode = freeOnlyMode,
            allowPaidApi = allowPaidApi
        )
        if (pollKey.isBlank()) {""", 1
)
image = image.replace(
'val encoded = URLEncoder.encode(styledPrompt, StandardCharsets.UTF_8.name())',
'val encoded = URLEncoder.encode(styledPrompt, StandardCharsets.UTF_8.name()).replace("+", "%20")', 1
)
image = image.replace(
'val url = "https://gen.pollinations.ai/image/$encoded?model=flux&width=$w&height=$h&seed=$seed&nologo=true"',
'val url = "https://gen.pollinations.ai/image/$encoded?model=black-forest-labs/flux.1-schnell&width=$w&height=$h&seed=$seed&nologo=true"', 1
)
image = image.replace(
"""                val detail = response.body?.string()?.take(240).orEmpty()
                val hint = when (response.code) {
                    401, 403 -> "Pollinations authentication failed. Reconnect Pollinations in Settings and try again."
                    429 -> "Pollinations free image-generation quota is temporarily exhausted. Try again later."
                    else -> "Pollinations image generation failed (HTTP ${response.code})."
                }""",
"""                val body = response.body?.string().orEmpty()
                val detail = body.take(240)
                val errorCode = runCatching { JSONObject(body).optJSONObject("error")?.optString("code").orEmpty() }.getOrDefault("")
                val hint = when {
                    response.code == 401 || response.code == 403 -> "Pollinations authentication failed. Reconnect Pollinations in Settings and try again."
                    response.code == 402 && errorCode == "QUEST_POLLEN_ONLY" -> "Pollinations Quest balance is insufficient. The Quest-only key prevented paid-balance use. Earn more Quest credits or explicitly authorize paid use."
                    response.code == 402 -> "Pollinations balance or key budget is insufficient. NOUS did not retry through another paid route."
                    response.code == 429 -> "Pollinations rate limit reached. Try again later."
                    else -> "Pollinations image generation failed (HTTP ${response.code})."
                }""", 1
)

image = image.replace(
"""        referenceImageBase64: String? = null,
        referenceImageMimeType: String = "image/jpeg"
    ): List<GeneratedImageOutcome> {""",
"""        referenceImageBase64: String? = null,
        referenceImageMimeType: String = "image/jpeg",
        freeOnlyMode: Boolean = true,
        allowPaidApi: Boolean = false
    ): List<GeneratedImageOutcome> {""", 1
)
image = image.replace(
"""                    referenceImageBase64 = referenceImageBase64,
                    referenceImageMimeType = referenceImageMimeType
                )""",
"""                    referenceImageBase64 = referenceImageBase64,
                    referenceImageMimeType = referenceImageMimeType,
                    freeOnlyMode = freeOnlyMode,
                    allowPaidApi = allowPaidApi
                )""", 1
)
image = image.replace(
"""                referenceImageBase64 = referenceImageBase64,
                referenceImageMimeType = referenceImageMimeType
            )""",
"""                referenceImageBase64 = referenceImageBase64,
                referenceImageMimeType = referenceImageMimeType,
                freeOnlyMode = freeOnlyMode,
                allowPaidApi = allowPaidApi
            )""", 1
)

catalog = catalog.replace('displayName = "Pollinations (Free Key)"','displayName = "Pollinations (Quest-only in Free Only)"',1)
catalog = catalog.replace("Pollinations General Chat (Free Tier)","Pollinations General Chat (Quest-only in Free Only)",1)
catalog = catalog.replace("Pollinations Fast Chat (Free Tier)","Pollinations Fast Chat (Quest-only in Free Only)",1)
catalog = catalog.replace("Mistral Small via Pollinations (Free Tier)","Mistral Small via Pollinations (Quest-only in Free Only)",1)
catalog = catalog.replace("Qwen Coder via Pollinations (Free Tier)","Qwen Coder via Pollinations (Quest-only in Free Only)",1)

auth = auth.replace(
    """                "Easiest: tap 'Connect Pollinations (sign in)' above, approve NOUS in the browser, and the key is saved for you.",
                "Manual: open enter.pollinations.ai, sign in (it is free), create an API key, and paste it into the API key box." """.rstrip(),
    """                "Tap Connect Pollinations and, on the consent screen, enable 'Quest Pollen only'. NOUS verifies this restriction before each request in Free Only.",
                "If Quest Pollen only is unavailable or unchecked, NOUS blocks Pollinations in Free Only. Paid use requires disabling Free Only and explicitly enabling Allow Paid API." """.rstrip(),
    1
)

device = device.replace(
""" * The key is created for the signed-in user's own account (free allowance) and, per
 * Pollinations' defaults, expires after about 7 days; reconnect when it stops working.""",
""" * The user authorizes a scoped secret key. For NOUS Free Only, the consent screen must enable
 * Quest Pollen only so requests can never fall through to paid balance."""
)

activity = activity.replace(
"""                    styleId = selectedImageStyle,
                    seedOverride = freshSeed
                )""",
"""                    styleId = selectedImageStyle,
                    seedOverride = freshSeed,
                    freeOnlyMode = freeOnlyMode,
                    allowPaidApi = allowPaidApi
                )""", 1
)
activity = activity.replace(
"""                        referenceImageBase64 = refImg?.dataBase64,
                        referenceImageMimeType = refImg?.mimeType ?: "image/jpeg"
                    )""",
"""                        referenceImageBase64 = refImg?.dataBase64,
                        referenceImageMimeType = refImg?.mimeType ?: "image/jpeg",
                        freeOnlyMode = freeOnlyMode,
                        allowPaidApi = allowPaidApi
                    )""", 1
)

provider_path.write_text(provider)
image_path.write_text(image)
catalog_path.write_text(catalog)
auth_path.write_text(auth)
device_path.write_text(device)
activity_path.write_text(activity)
test_source = r'''package com.aetherai.app.data

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PollinationsBillingGuardTest {
    @Test fun freeOnlyAlwaysRequiresQuestOnlyKey() {
        assertTrue(PollinationsBillingGuard.requiresQuestOnlyKey(freeOnlyMode = true, allowPaidApi = false))
        assertTrue(PollinationsBillingGuard.requiresQuestOnlyKey(freeOnlyMode = true, allowPaidApi = true))
        assertTrue(PollinationsBillingGuard.requiresQuestOnlyKey(freeOnlyMode = false, allowPaidApi = false))
        assertFalse(PollinationsBillingGuard.requiresQuestOnlyKey(freeOnlyMode = false, allowPaidApi = true))
    }

    @Test fun keyInfoMustExplicitlyConfirmQuestOnlyRestriction() {
        assertTrue(PollinationsBillingGuard.isQuestOnlyKeyInfo("{\"valid\":true,\"questPollenOnly\":true}"))
        assertFalse(PollinationsBillingGuard.isQuestOnlyKeyInfo("{\"valid\":true,\"questPollenOnly\":false}"))
        assertFalse(PollinationsBillingGuard.isQuestOnlyKeyInfo("{\"valid\":true}"))
        assertFalse(PollinationsBillingGuard.isQuestOnlyKeyInfo("{\"valid\":false,\"questPollenOnly\":true}"))
        assertFalse(PollinationsBillingGuard.isQuestOnlyKeyInfo("not-json"))
    }
}
'''
tests_path.parent.mkdir(parents=True, exist_ok=True)
if tests_path.exists():
    if tests_path.read_text() != test_source:
        raise SystemExit("Pollinations billing tests already exist with different content.")
else:
    tests_path.write_text(test_source)

gradle_path.write_text(gradle)
print("Build273 Pollinations Quest-only billing guard and image cost-policy wiring applied.")
