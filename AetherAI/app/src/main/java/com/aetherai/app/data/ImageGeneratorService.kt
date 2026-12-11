package com.aetherai.app.data

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.Request
import java.io.ByteArrayOutputStream
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import java.util.concurrent.TimeUnit

enum class ImageAspectPreset(
    val id: String,
    val label: String,
    val width: Int,
    val height: Int,
    val openAiSize: String,
    val imagenAspectRatio: String
) {
    SQUARE("1:1", "Square (1:1)", 1024, 1024, "1024x1024", "1:1"),
    PORTRAIT("9:16", "Portrait (9:16)", 768, 1344, "1024x1792", "9:16"),
    LANDSCAPE("16:9", "Landscape (16:9)", 1344, 768, "1792x1024", "16:9");

    companion object {
        fun fromId(id: String): ImageAspectPreset =
            entries.firstOrNull { it.id.equals(id.trim(), ignoreCase = true) } ?: SQUARE
    }
}

enum class ImageStylePreset(
    val id: String,
    val label: String,
    val promptSuffix: String
) {
    NATURAL("natural", "Natural", ""),
    PHOTOREAL("photoreal", "Photoreal", ", photorealistic, crisp natural lighting, 8k detail"),
    DIGITAL_ART("digital_art", "Digital Art", ", vibrant digital illustration, clean composition, high detail"),
    CINEMATIC("cinematic", "Cinematic", ", cinematic lighting, dramatic depth of field, film still"),
    LOGO_ICON("logo", "Logo / Emblem", ", clean vector-style graphic emblem, crisp edges, centered composition");

    companion object {
        fun fromId(id: String): ImageStylePreset =
            entries.firstOrNull { it.id.equals(id.trim(), ignoreCase = true) } ?: NATURAL
    }
}

data class ParsedImageRequest(
    val subject: String,
    val aspect: ImageAspectPreset = ImageAspectPreset.SQUARE,
    val style: ImageStylePreset = ImageStylePreset.NATURAL
)

data class GeneratedImageOutcome(
    val attachment: ImageAttachment,
    val engineLabel: String,
    val caption: String,
    val resolvedPrompt: String = "",
    val modelId: String = "",
    val questOnly: Boolean = true,
    val requestId: String = "",
    val estimatedQuestPollen: Double? = null
)

object ImageGeneratorService {
    private val client = CredentialSafeHttpClient.build {
        connectTimeout(25, TimeUnit.SECONDS)
        readTimeout(90, TimeUnit.SECONDS)
    }

    private val strictPrefixes = listOf(
        "/imagine ",
        "/image ",
        "/draw ",
        "image of ",
        "picture of ",
        "photo of ",
        "illustration of ",
        "wallpaper of "
    )

    private val politeLeadInRegex = Regex(
        """^(?:hey\s+nous[,!\s]*|nous[,!\s]*|please\s+|can\s+you\s+|could\s+you\s+|would\s+you\s+|i\s+want\s+you\s+to\s+|i\s+want\s+|i['’]d\s+like\s+you\s+to\s+|i['’]d\s+like\s+)+""",
        RegexOption.IGNORE_CASE
    )

    private val naturalImageIntentRegex = Regex(
        """^(?:generate|create|make|draw|paint|render|illustrate|sketch|design|show|find|get|pull\s+up|look\s+up)(?:\s+me|\s+us|\s+for\s+me)?\s+(?:(?:a|an|some|the)\s+)?(?:(?:whimsical|realistic|photorealistic|cinematic|cute|cool|detailed|3d|2d|anime|cartoon|watercolor|digital|storybook|minimalist|vintage|modern)\s+)*(?:image|picture|pic|photo|photograph|illustration|drawing|painting|artwork|art|wallpaper|poster|logo|icon|emblem|avatar|sketch|render)(?:\s+(?:of|showing|depicting|with|about|for))?\s+(.+)$""",
        RegexOption.IGNORE_CASE
    )

    private val directDrawRegex = Regex(
        """^(?:draw|paint|sketch|illustrate)(?:\s+me)?\s+(.+)$""",
        RegexOption.IGNORE_CASE
    )

    // Natural-language image requests need not contain the words image or picture.
    private val bareSubjectImageIntentRegex = Regex(
        """^(?:generate|create)(?:\s+me|\s+us|\s+for\s+me)?\s+(?:(?:a|an|the)\s+)?(.+)$""",
        RegexOption.IGNORE_CASE
    )
    private val nonImageArtifactStarts = setOf(
        "list", "table", "plan", "schedule", "summary", "report", "email", "letter",
        "document", "code", "function", "app", "application", "website", "recipe",
        "poem", "story", "outline", "checklist", "spreadsheet", "presentation"
    )

    fun extractImagePrompt(userText: String): String? {
        val trimmed = userText.trim()
        if (trimmed.length < 4) return null
        val lower = trimmed.lowercase()

        for (prefix in strictPrefixes) {
            if (lower.startsWith(prefix)) {
                val subject = cleanExtractedSubject(trimmed.substring(prefix.length))
                if (subject.length >= 2) return subject
            }
        }

        val withoutLeadIn = trimmed.replace(politeLeadInRegex, "").trim()
        naturalImageIntentRegex.find(withoutLeadIn)?.let { match ->
            val subject = cleanExtractedSubject(match.groupValues[1])
            if (subject.length >= 2) return subject
        }

        directDrawRegex.find(withoutLeadIn)?.let { match ->
            val subject = cleanExtractedSubject(match.groupValues[1])
            val blocked = setOf("conclusion", "conclusions", "attention", "comparison", "comparisons", "line", "the line")
            if (subject.length >= 2 && subject.lowercase() !in blocked) return subject
        }

        bareSubjectImageIntentRegex.find(withoutLeadIn)?.let { match ->
            val subject = cleanExtractedSubject(match.groupValues[1])
            val firstWord = subject.substringBefore(' ').lowercase().trim(',', ':', ';')
            if (subject.length >= 2 && firstWord !in nonImageArtifactStarts) return subject
        }

        return null
    }

    private fun cleanExtractedSubject(raw: String): String =
        raw.trim()
            .removePrefix("of ")
            .removePrefix("Of ")
            .replace(Regex("""\s+(?:online|on\s+the\s+web|from\s+online|for\s+me|please)[.!?]*$""", RegexOption.IGNORE_CASE), "")
            .trim()
            .trimEnd('.', '!', '?')
            .trim()

    private val wordNumbers = mapOf(
        "one" to 1, "two" to 2, "three" to 3, "four" to 4, "five" to 5,
        "six" to 6, "seven" to 7, "eight" to 8, "nine" to 9, "ten" to 10
    )

    fun extractImageCount(userText: String): Int {
        val cleaned = userText.trim().replace(politeLeadInRegex, "").trim()
        val m = Regex(
            """^(?:generate|create|make|draw|paint|render|illustrate|sketch|design|show|find|get|pull\s+up|look\s+up)(?:\s+me|\s+us|\s+for\s+me)?\s+(?:(\d+)|(one|two|three|four|five|six|seven|eight|nine|ten))\s+(?:[a-z0-9-]+\s+){0,3}(?:images?|pictures?|pics?|photos?|photographs?|illustrations?|drawings?|paintings?|artworks?|art|wallpapers?|posters?|logos?|icons?|emblems?|avatars?|sketches?|renders?)\b""",
            RegexOption.IGNORE_CASE
        ).find(cleaned)
        if (m != null) {
            val num = m.groupValues[1].toIntOrNull()
                ?: wordNumbers[m.groupValues[2].lowercase()]
                ?: 1
            return num.coerceIn(1, 10)
        }
        return 1
    }

    fun parseImageRequest(
        rawSubject: String,
        defaultAspect: ImageAspectPreset = ImageAspectPreset.SQUARE,
        defaultStyle: ImageStylePreset = ImageStylePreset.NATURAL
    ): ParsedImageRequest {
        var working = rawSubject.trim()
        var aspect = defaultAspect
        var style = defaultStyle

        when {
            Regex("""(--ar\s*16:9|16:9|landscape|widescreen)""", RegexOption.IGNORE_CASE).containsMatchIn(working) -> {
                aspect = ImageAspectPreset.LANDSCAPE
                working = working.replace(Regex("""(--ar\s*16:9|16:9|landscape|widescreen)""", RegexOption.IGNORE_CASE), " ")
            }
            Regex("""(--ar\s*9:16|9:16|portrait|vertical)""", RegexOption.IGNORE_CASE).containsMatchIn(working) -> {
                aspect = ImageAspectPreset.PORTRAIT
                working = working.replace(Regex("""(--ar\s*9:16|9:16|portrait|vertical)""", RegexOption.IGNORE_CASE), " ")
            }
            Regex("""(--ar\s*1:1|1:1|square)""", RegexOption.IGNORE_CASE).containsMatchIn(working) -> {
                aspect = ImageAspectPreset.SQUARE
                working = working.replace(Regex("""(--ar\s*1:1|1:1|square)""", RegexOption.IGNORE_CASE), " ")
            }
        }

        when {
            Regex("""(--style\s*photoreal|photorealistic|photoreal)""", RegexOption.IGNORE_CASE).containsMatchIn(working) -> {
                style = ImageStylePreset.PHOTOREAL
                working = working.replace(Regex("""--style\s*photoreal""", RegexOption.IGNORE_CASE), " ")
            }
            Regex("""(--style\s*cinematic|cinematic)""", RegexOption.IGNORE_CASE).containsMatchIn(working) -> {
                style = ImageStylePreset.CINEMATIC
                working = working.replace(Regex("""--style\s*cinematic""", RegexOption.IGNORE_CASE), " ")
            }
            Regex("""(--style\s*art|digital\s+art|illustration)""", RegexOption.IGNORE_CASE).containsMatchIn(working) -> {
                style = ImageStylePreset.DIGITAL_ART
                working = working.replace(Regex("""--style\s*art""", RegexOption.IGNORE_CASE), " ")
            }
            Regex("""(--style\s*logo|logo|emblem)""", RegexOption.IGNORE_CASE).containsMatchIn(working) -> {
                style = ImageStylePreset.LOGO_ICON
                working = working.replace(Regex("""--style\s*logo""", RegexOption.IGNORE_CASE), " ")
            }
        }

        val cleanSubject = working.replace(Regex("""\s{2,}"""), " ").trim().ifBlank { rawSubject.trim() }
        return ParsedImageRequest(subject = cleanSubject, aspect = aspect, style = style)
    }

    fun applyStylePrompt(subject: String, style: ImageStylePreset): String {
        val clean = subject.trim()
        if (style.promptSuffix.isBlank()) return clean
        return "$clean${style.promptSuffix}"
    }

    internal fun encodeImagePromptPathSegment(prompt: String): String =
        URLEncoder.encode(prompt, StandardCharsets.UTF_8.name()).replace("+", "%20")

    internal fun normalizedImageMimeType(contentType: String): String? {
        val mime = contentType.substringBefore(';').trim().lowercase()
        return when (mime) {
            "image/jpeg", "image/png", "image/webp" -> mime
            "image/jpg", "image/pjpeg" -> "image/jpeg"
            else -> null
        }
    }

    private fun bytesToAttachment(rawBytes: ByteArray, label: String, mimeType: String): ImageAttachment {
        val bitmap = BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size)
            ?: throw IllegalStateException("The image service returned invalid image bytes.")
        val maxPreview = 480
        val scale = minOf(1f, maxPreview.toFloat() / maxOf(bitmap.width, bitmap.height).toFloat())
        val previewBmp = if (scale < 1f) {
            Bitmap.createScaledBitmap(
                bitmap,
                (bitmap.width * scale).toInt().coerceAtLeast(1),
                (bitmap.height * scale).toInt().coerceAtLeast(1),
                true
            )
        } else bitmap
        val previewOut = ByteArrayOutputStream()
        previewBmp.compress(Bitmap.CompressFormat.JPEG, 82, previewOut)
        if (previewBmp !== bitmap) previewBmp.recycle()
        bitmap.recycle()

        return ImageAttachment(
            dataBase64 = Base64.encodeToString(rawBytes, Base64.NO_WRAP),
            mimeType = mimeType,
            previewBase64 = Base64.encodeToString(previewOut.toByteArray(), Base64.NO_WRAP),
            label = label
        )
    }

    internal fun imageHttpErrorMessage(
        statusCode: Int,
        requestId: String?,
        modelUsed: String?,
        body: String
    ): String {
        val detail = ProviderDiagnosticRedactor.sanitize(body, maxChars = 480)
        val safeRequestId = requestId?.let { ProviderDiagnosticRedactor.sanitize(it, maxChars = 128) }
        val safeModelUsed = modelUsed?.let { ProviderDiagnosticRedactor.sanitize(it, maxChars = 128) }
        val hint = pollinationsErrorHint(statusCode, detail)
        return listOf(
            hint,
            "HTTP $statusCode",
            detail,
            safeRequestId?.trim()?.takeIf { it.isNotEmpty() }?.let { "Request ID: $it" },
            safeModelUsed?.trim()?.takeIf { it.isNotEmpty() }?.let { "Model: $it" }
        ).filterNotNull().filter { it.isNotBlank() }.joinToString(" ")
    }

    private fun pollinationsErrorHint(httpCode: Int, body: String): String {
        val code = runCatching {
            org.json.JSONObject(body).optJSONObject("error")?.optString("code").orEmpty()
        }.getOrDefault("")
        return when {
            code == "QUEST_POLLEN_ONLY" || code == "QUEST_POLLEN_RESTRICTED" ->
                "Pollinations Quest-only balance is unavailable or insufficient. NOUS did not use paid balance."
            code == "KEY_BUDGET_EXHAUSTED" ->
                "Pollinations key budget is exhausted. No paid balance was used."
            code == "INSUFFICIENT_BALANCE" ->
                "Pollinations Quest balance is insufficient. NOUS did not use paid balance."
            code == "FORBIDDEN" ->
                "Pollinations key is not permitted to use the selected image model."
            code == "UNAUTHORIZED" || httpCode == 401 ->
                "Pollinations secret key is invalid or expired. Reconnect Pollinations in Settings."
            httpCode == 403 ->
                "Pollinations denied access to the selected image model. Check the key's model permissions."
            httpCode == 429 ->
                "Pollinations rate limit reached. Wait before trying again."
            else -> "Pollinations image generation failed (HTTP $httpCode)."
        }
    }

    suspend fun generateImage(
        prompt: String,
        preferredProviderId: String,
        apiKeys: Map<String, String>,
        aspectRatioId: String = ImageAspectPreset.SQUARE.id,
        styleId: String = ImageStylePreset.NATURAL.id,
        seedOverride: Int? = null,
        referenceImageBase64: String? = null,
        referenceImageMimeType: String = "image/jpeg"
    ): GeneratedImageOutcome = withContext(Dispatchers.IO) {
        val parsed = parseImageRequest(
            rawSubject = prompt,
            defaultAspect = ImageAspectPreset.fromId(aspectRatioId),
            defaultStyle = ImageStylePreset.fromId(styleId)
        )
        val styledPrompt = applyStylePrompt(parsed.subject, parsed.style)
        val pollKey = apiKeys["pollinations"].orEmpty().trim()
        if (pollKey.isBlank()) {
            throw IllegalStateException(
                "Pollinations is not connected. Open Settings and tap Connect Pollinations (sign in) to enable image generation."
            )
        }

        val keyPolicy = PollinationsKeyPolicyClient.inspect(pollKey)
        keyPolicy.freeOnlyBlockReason(emptyList())?.let { throw IllegalStateException(it) }
        val modelChain = PollinationsImageModelCatalog.eligibleModelChain(keyPolicy)
        if (modelChain.isEmpty()) {
            throw IllegalStateException(
                "No healthy Quest-eligible Pollinations image model is allowed by this key. No generation request was sent."
            )
        }
        keyPolicy.freeOnlyBlockReason(modelChain)?.let { throw IllegalStateException(it) }

        val encoded = encodeImagePromptPathSegment(styledPrompt)
        val seed = seedOverride ?: ((System.currentTimeMillis() xor parsed.subject.hashCode().toLong()) and 0x7FFFFFFFL).toInt()
        val w = parsed.aspect.width
        val h = parsed.aspect.height
        val metaSuffix = "${parsed.aspect.id} · ${parsed.style.label}"
        val modelParameter = URLEncoder.encode(modelChain.joinToString(","), StandardCharsets.UTF_8.name())
        val url = "https://gen.pollinations.ai/image/$encoded?model=$modelParameter&width=$w&height=$h&seed=$seed&nologo=true"
        val request = Request.Builder()
            .url(url)
            .header("User-Agent", "NOUS-Android")
            .header("Authorization", "Bearer $pollKey")
            .get()
            .build()

        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                val detail = response.body?.string().orEmpty()
                throw IllegalStateException(
                    imageHttpErrorMessage(
                        statusCode = response.code,
                        requestId = response.header("x-request-id"),
                        modelUsed = response.header("x-model-used"),
                        body = detail
                    )
                )
            }
            val contentType = response.header("Content-Type").orEmpty()
            val mimeType = normalizedImageMimeType(contentType)
                ?: throw IllegalStateException("Pollinations returned an unsupported image format ($contentType).")
            val bytes = response.body?.bytes()?.takeIf { it.isNotEmpty() }
                ?: throw IllegalStateException("Pollinations returned an empty image response.")
            val actualModelId = response.header("x-model-used")
                ?.trim()
                ?.takeIf { it.isNotBlank() }
                ?: modelChain.first()
            val requestId = response.header("x-request-id").orEmpty()
            val estimatedQuestPollen = PollinationsImageModelCatalog.modelInfo(actualModelId)?.pricePollenPerImage
            val questCostLabel = estimatedQuestPollen?.let {
                " · estimated Quest cost ${String.format(java.util.Locale.ROOT, "%.3f", it)} Pollen"
            }.orEmpty()
            val attachment = bytesToAttachment(
                bytes,
                "Pollinations $actualModelId: ${parsed.subject.take(30)}",
                mimeType
            )
            GeneratedImageOutcome(
                attachment = attachment,
                engineLabel = "Pollinations (Quest-only)",
                caption = "Generated with Pollinations · $actualModelId · Quest-only$questCostLabel · ${parsed.subject} ($metaSuffix · seed $seed)",
                resolvedPrompt = parsed.subject,
                modelId = actualModelId,
                questOnly = true,
                requestId = requestId,
                estimatedQuestPollen = estimatedQuestPollen
            )
        }

    }

    suspend fun generateImages(
        prompt: String,
        preferredProviderId: String,
        apiKeys: Map<String, String>,
        count: Int = 1,
        aspectRatioId: String = ImageAspectPreset.SQUARE.id,
        styleId: String = ImageStylePreset.NATURAL.id,
        referenceImageBase64: String? = null,
        referenceImageMimeType: String = "image/jpeg"
    ): List<GeneratedImageOutcome> {
        val safeCount = count.coerceIn(1, 10)
        if (safeCount == 1) {
            return listOf(
                generateImage(
                    prompt = prompt,
                    preferredProviderId = preferredProviderId,
                    apiKeys = apiKeys,
                    aspectRatioId = aspectRatioId,
                    styleId = styleId,
                    referenceImageBase64 = referenceImageBase64,
                    referenceImageMimeType = referenceImageMimeType
                )
            )
        }
        val baseSeed = ((System.currentTimeMillis() xor prompt.hashCode().toLong()) and 0x7FFFFFFFL).toInt()
        val results = mutableListOf<GeneratedImageOutcome>()
        for (i in 0 until safeCount) {
            results += generateImage(
                prompt = prompt,
                preferredProviderId = preferredProviderId,
                apiKeys = apiKeys,
                aspectRatioId = aspectRatioId,
                styleId = styleId,
                seedOverride = (baseSeed + i * 7919) and 0x7FFFFFFF,
                referenceImageBase64 = referenceImageBase64,
                referenceImageMimeType = referenceImageMimeType
            )
        }
        return results
    }
}
