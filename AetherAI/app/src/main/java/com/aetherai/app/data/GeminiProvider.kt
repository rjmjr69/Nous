package com.aetherai.app.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.util.concurrent.TimeUnit

class GeminiProvider : AiProvider {
    override val id = "gemini"
    override val displayName = "Google Gemini"
    override val supportsImages = true
    private val client = OkHttpClient.Builder()
        .connectTimeout(25, TimeUnit.SECONDS)
        .readTimeout(90, TimeUnit.SECONDS)
        .callTimeout(120, TimeUnit.SECONDS)
        .followRedirects(false)
        .followSslRedirects(false)
        .build()

    private fun buildPayload(
        history: List<ChatMessage>,
        apiKey: String,
        model: String,
        options: ChatOptions
    ): JSONObject {
        if (apiKey.isBlank()) {
            throw ProviderException(
                providerId = id,
                model = model,
                kind = ProviderFailureKind.MISSING_OR_INVALID_KEY,
                message = "Add your Gemini API key in Settings to start chatting."
            )
        }

        val contents = JSONArray()
        val recent = history.takeLast(24)
        val selectedImages = mutableSetOf<Pair<Long, Int>>()
        var remainingImageBytes = 14L * 1024L * 1024L
        recent.asReversed().forEach { message ->
            if (message.fromUser) {
                message.images.indices.reversed().forEach { index ->
                    val image = message.images[index]
                    val estimatedBytes = image.dataBase64.length * 3L / 4L
                    if (image.dataBase64.isNotBlank() && estimatedBytes <= remainingImageBytes) {
                        selectedImages.add(message.id to index)
                        remainingImageBytes -= estimatedBytes
                    }
                }
            }
        }

        recent.forEach { message ->
            val parts = JSONArray()
            if (message.text.isNotBlank()) parts.put(JSONObject().put("text", message.text))
            if (message.fromUser) {
                message.images.forEachIndexed { index, image ->
                    if ((message.id to index) in selectedImages) {
                        parts.put(
                            JSONObject().put(
                                "inline_data",
                                JSONObject()
                                    .put("mime_type", image.mimeType)
                                    .put("data", image.dataBase64)
                            )
                        )
                    }
                }
            }
            contents.put(
                JSONObject()
                    .put("role", if (message.fromUser) "user" else "model")
                    .put("parts", parts)
            )
        }

        val payload = JSONObject()
            .put("contents", contents)
            .put("generationConfig", JSONObject().put("temperature", 0.7).put("maxOutputTokens", 4096))

        if (options.systemPrompt.isNotBlank()) {
            payload.put(
                "system_instruction",
                JSONObject().put("parts", JSONArray().put(JSONObject().put("text", options.systemPrompt)))
            )
        }
        if (options.webSearch) {
            payload.put("tools", JSONArray().put(JSONObject().put("google_search", JSONObject())))
        }
        return payload
    }

    private fun extractChunkTextAndSources(json: JSONObject, sourcesOut: LinkedHashSet<String>): String {
        val candidate = json.optJSONArray("candidates")?.optJSONObject(0) ?: return ""
        val parts = candidate.optJSONObject("content")?.optJSONArray("parts")
        val chunkText = buildString {
            if (parts != null) {
                for (i in 0 until parts.length()) {
                    val partObj = parts.optJSONObject(i) ?: continue
                    // Skip internal thought summaries if present while streaming visible answer text
                    if (partObj.optBoolean("thought", false)) continue
                    val text = partObj.optString("text").orEmpty()
                    if (text.isNotEmpty()) append(text)
                }
            }
        }
        val chunks = candidate.optJSONObject("groundingMetadata")?.optJSONArray("groundingChunks")
        if (chunks != null) {
            for (i in 0 until chunks.length()) {
                val web = chunks.optJSONObject(i)?.optJSONObject("web") ?: continue
                val uri = web.optString("uri")
                if (uri.isNotBlank()) {
                    sourcesOut.add("- " + web.optString("title").ifBlank { uri } + ": " + uri)
                }
            }
        }
        return chunkText
    }

    override fun streamReply(
        history: List<ChatMessage>,
        apiKey: String,
        model: String,
        options: ChatOptions
    ): Flow<String> = flow {
        val payload = buildPayload(history, apiKey, model, options)
        val request = Request.Builder()
            .url("https://generativelanguage.googleapis.com/v1beta/models/$model:streamGenerateContent?alt=sse")
            .header("Accept", "text/event-stream")
            .header("x-goog-api-key", apiKey)
            .post(payload.toString().toRequestBody("application/json; charset=utf-8".toMediaType()))
            .build()

        try {
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    val body = response.body?.string().orEmpty()
                    val parsedError = GeminiQuotaErrorParser.parse(body)
                    val detail = parsedError.message.takeIf { it.isNotBlank() }
                    val message = detail ?: "Gemini request failed (${response.code}). Check your API key and model."
                    throw ProviderException(
                        providerId = id,
                        model = model,
                        kind = classifyGeminiFailure(response.code, message),
                        message = message,
                        statusCode = response.code,
                        diagnosticDetails = parsedError.diagnosticDetails,
                        quotaId = parsedError.quotaId,
                        quotaMetric = parsedError.quotaMetric,
                        quotaScope = parsedError.scope,
                        retryDelayMillis = parsedError.retryDelayMillis
                    )
                }

                val source = response.body?.source() ?: throw ProviderException(
                    providerId = id,
                    model = model,
                    kind = ProviderFailureKind.MODEL_OR_SERVICE_UNAVAILABLE,
                    message = "Gemini returned an empty stream."
                )

                val accumulated = StringBuilder()
                val sources = LinkedHashSet<String>()
                while (!source.exhausted()) {
                    val line = source.readUtf8Line() ?: break
                    if (!line.startsWith("data:")) continue
                    val dataStr = line.removePrefix("data:").trim()
                    if (dataStr.isEmpty() || dataStr == "[DONE]") continue
                    val obj = runCatching { JSONObject(dataStr) }.getOrNull() ?: continue
                    val piece = extractChunkTextAndSources(obj, sources)
                    if (piece.isNotEmpty()) {
                        accumulated.append(piece)
                        emit(accumulated.toString())
                    }
                }

                val finalWithSources = if (sources.isEmpty()) {
                    accumulated.toString()
                } else {
                    accumulated.toString() + "\n\nSources:\n" + sources.take(5).joinToString("\n")
                }

                if (finalWithSources.isBlank()) {
                    throw ProviderException(
                        providerId = id,
                        model = model,
                        kind = ProviderFailureKind.MODEL_OR_SERVICE_UNAVAILABLE,
                        message = "Gemini returned an empty response. Please try again."
                    )
                }
                if (sources.isNotEmpty()) {
                    emit(finalWithSources)
                }
            }
        } catch (e: ProviderException) {
            throw e
        } catch (e: IOException) {
            throw ProviderException(
                providerId = id,
                model = model,
                kind = ProviderFailureKind.MODEL_OR_SERVICE_UNAVAILABLE,
                message = e.message?.takeIf { it.isNotBlank() } ?: "Network error while contacting Gemini.",
                cause = e
            )
        }
    }.flowOn(Dispatchers.IO)

    override suspend fun generateReply(
        history: List<ChatMessage>,
        apiKey: String,
        model: String,
        options: ChatOptions
    ): String = withContext(Dispatchers.IO) {
        val payload = buildPayload(history, apiKey, model, options)
        val request = Request.Builder()
            .url("https://generativelanguage.googleapis.com/v1beta/models/$model:generateContent")
            .header("x-goog-api-key", apiKey)
            .post(payload.toString().toRequestBody("application/json; charset=utf-8".toMediaType()))
            .build()

        try {
            client.newCall(request).execute().use { response ->
                val body = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    val parsedError = GeminiQuotaErrorParser.parse(body)
                    val detail = parsedError.message.takeIf { it.isNotBlank() }

                    val message = detail ?: "Gemini request failed (${response.code}). Check your API key and model."
                    throw ProviderException(
                        providerId = id,
                        model = model,
                        kind = classifyGeminiFailure(response.code, message),
                        message = message,
                        statusCode = response.code,
                        diagnosticDetails = parsedError.diagnosticDetails,
                        quotaId = parsedError.quotaId,
                        quotaMetric = parsedError.quotaMetric,
                        quotaScope = parsedError.scope,
                        retryDelayMillis = parsedError.retryDelayMillis
                    )
                }

                val obj = JSONObject(body)
                val sources = LinkedHashSet<String>()
                val answer = extractChunkTextAndSources(obj, sources)
                val withSources = if (sources.isEmpty()) {
                    answer
                } else {
                    answer + "\n\nSources:\n" + sources.take(5).joinToString("\n")
                }

                withSources.ifBlank {
                    throw ProviderException(
                        providerId = id,
                        model = model,
                        kind = ProviderFailureKind.MODEL_OR_SERVICE_UNAVAILABLE,
                        message = "Gemini returned an empty response. Please try again."
                    )
                }
            }
        } catch (e: ProviderException) {
            throw e
        } catch (e: IOException) {
            throw ProviderException(
                providerId = id,
                model = model,
                kind = ProviderFailureKind.MODEL_OR_SERVICE_UNAVAILABLE,
                message = e.message?.takeIf { it.isNotBlank() } ?: "Network error while contacting Gemini.",
                cause = e
            )
        }
    }

    internal fun classifyGeminiFailure(code: Int, message: String): ProviderFailureKind {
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
}
