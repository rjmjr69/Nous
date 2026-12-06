package com.aetherai.app.data

import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.util.concurrent.TimeUnit

/** Anthropic Claude through the Messages API. Reads photos, PDFs, and plain-text files. */
class AnthropicProvider : AiProvider {
    override val id = "anthropic"
    override val displayName = "Anthropic Claude"
    override val supportsImages = true

    private val client = OkHttpClient.Builder()
        .connectTimeout(25, TimeUnit.SECONDS)
        .readTimeout(120, TimeUnit.SECONDS)
        .callTimeout(150, TimeUnit.SECONDS)
        .followRedirects(false)
        .followSslRedirects(false)
        .build()

    private fun fail(model: String, kind: ProviderFailureKind, message: String, code: Int? = null, cause: Throwable? = null): Nothing =
        throw ProviderException(providerId = id, model = model, kind = kind, message = message, statusCode = code, cause = cause)

    private fun buildPayload(history: List<ChatMessage>, apiKey: String, model: String, options: ChatOptions): JSONObject {
        if (apiKey.isBlank()) fail(model, ProviderFailureKind.MISSING_OR_INVALID_KEY, "Add your Anthropic API key in Settings to use Claude.")
        val recent = history.takeLast(24).dropWhile { !it.fromUser }

        // Same 14 MB attachment budget as the other providers, newest attachments first.
        val selected = mutableSetOf<Pair<Long, Int>>()
        var remaining = 14L * 1024L * 1024L
        recent.asReversed().forEach { message ->
            if (message.fromUser) message.images.indices.reversed().forEach { index ->
                val attachment = message.images[index]
                val size = attachment.dataBase64.length * 3L / 4L
                if (attachment.dataBase64.isNotBlank() && size <= remaining) {
                    selected.add(message.id to index)
                    remaining -= size
                }
            }
        }

        // Neighbouring messages with the same role are merged so roles always alternate.
        val roles = mutableListOf<String>()
        val blocks = mutableListOf<JSONArray>()
        recent.forEach { message ->
            val content = JSONArray()
            if (message.fromUser) message.images.forEachIndexed { index, file ->
                if ((message.id to index) !in selected) return@forEachIndexed
                when {
                    file.mimeType.startsWith("image/") -> content.put(
                        JSONObject().put("type", "image").put(
                            "source", JSONObject().put("type", "base64").put("media_type", file.mimeType).put("data", file.dataBase64)
                        )
                    )
                    file.mimeType == "application/pdf" -> content.put(
                        JSONObject().put("type", "document").put(
                            "source", JSONObject().put("type", "base64").put("media_type", "application/pdf").put("data", file.dataBase64)
                        )
                    )
                    else -> {
                        val text = runCatching { String(Base64.decode(file.dataBase64, Base64.DEFAULT), Charsets.UTF_8) }.getOrDefault("")
                        if (text.isNotBlank()) content.put(JSONObject().put("type", "text").put("text", "Attached file ${file.label}:\n$text"))
                    }
                }
            }
            if (message.text.isNotBlank()) content.put(JSONObject().put("type", "text").put("text", message.text))
            if (content.length() == 0) return@forEach
            val role = if (message.fromUser) "user" else "assistant"
            if (roles.lastOrNull() == role) {
                val target = blocks.last()
                for (i in 0 until content.length()) target.put(content.get(i))
            } else {
                roles.add(role)
                blocks.add(content)
            }
        }
        val messages = JSONArray()
        roles.indices.forEach { messages.put(JSONObject().put("role", roles[it]).put("content", blocks[it])) }
        val system = "You are NOUS, a helpful AI assistant." + if (options.systemPrompt.isNotBlank()) "\n\n" + options.systemPrompt else ""
        return JSONObject().put("model", model).put("max_tokens", 4096).put("system", system).put("messages", messages)
    }

    override suspend fun generateReply(history: List<ChatMessage>, apiKey: String, model: String, options: ChatOptions): String =
        withContext(Dispatchers.IO) {
            val payload = buildPayload(history, apiKey, model, options)
            val request = Request.Builder()
                .url("https://api.anthropic.com/v1/messages")
                .header("x-api-key", apiKey)
                .header("anthropic-version", "2023-06-01")
                .post(payload.toString().toRequestBody("application/json; charset=utf-8".toMediaType()))
                .build()
            try {
                client.newCall(request).execute().use { response ->
                    val body = response.body?.string().orEmpty()
                    if (!response.isSuccessful) {
                        val detail = runCatching { JSONObject(body).optJSONObject("error")?.optString("message") }.getOrNull()?.takeIf { it.isNotBlank() }
                        val message = detail ?: "Claude request failed (${response.code}). Check your API key and model."
                        fail(model, classify(response.code, message), message, response.code)
                    }
                    val parts = JSONObject(body).optJSONArray("content")
                    val answer = buildString {
                        if (parts != null) for (i in 0 until parts.length()) {
                            val block = parts.optJSONObject(i) ?: continue
                            if (block.optString("type") == "text") {
                                if (isNotEmpty()) append("\n")
                                append(block.optString("text"))
                            }
                        }
                    }
                    answer.ifBlank { fail(model, ProviderFailureKind.MODEL_OR_SERVICE_UNAVAILABLE, "Claude returned an empty response. Please try again.") }
                }
            } catch (e: ProviderException) {
                throw e
            } catch (e: IOException) {
                fail(model, ProviderFailureKind.NETWORK_OR_OTHER, e.message?.takeIf { it.isNotBlank() } ?: "Network error while contacting Claude.", cause = e)
            }
        }

    private fun classify(code: Int, message: String): ProviderFailureKind {
        val lower = message.lowercase()
        return when {
            code == 429 || "rate limit" in lower || "credit balance" in lower || "quota" in lower -> ProviderFailureKind.QUOTA_OR_RATE_LIMIT
            code in listOf(500, 502, 503, 504, 529) || "overloaded" in lower -> ProviderFailureKind.MODEL_OR_SERVICE_UNAVAILABLE
            code == 404 && "model" in lower -> ProviderFailureKind.MODEL_OR_SERVICE_UNAVAILABLE
            code == 401 || code == 403 -> ProviderFailureKind.MISSING_OR_INVALID_KEY
            else -> ProviderFailureKind.NETWORK_OR_OTHER
        }
    }
}
