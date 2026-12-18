package com.aetherai.app.data
import kotlinx.coroutines.flow.map

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Dns
import java.net.Proxy
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.util.concurrent.TimeUnit

/** Uses the OpenAI Chat Completions API. Compatible services can use custom endpoints. */
class OpenAiCompatibleProvider(
    override val id: String = "openai",
    override val displayName: String = "OpenAI",
    private val chatCompletionsUrl: String = "https://api.openai.com/v1/chat/completions",
    override val supportsImages: Boolean = false,
    private val requiresApiKey: Boolean = true,
    private val extraHeaders: Map<String, String> = emptyMap(),
    private val kiloAccessAllowed: () -> Boolean = { false },
    private val kiloQuotaAcquire: () -> KiloFreeQuotaDecision = {
        KiloFreeQuotaDecision(false, "Kilo free-model request guard is not configured.")
    }
) : AiProvider {
    private val client = OkHttpClient.Builder()
        // Resolve once per connection, reject private/reserved DNS answers, and connect only
        // to the address objects returned by this policy; do not preflight and resolve twice.
        // to the validated address list. Explicit custom IP literals remain available for LAN endpoints.
        .dns(Dns { hostname ->
            NousEndpointDnsPolicy.validateResolvedAddresses(hostname, id, Dns.SYSTEM.lookup(hostname))
        })
        // A configured HTTP proxy could resolve the target host outside this validation boundary.
        .proxy(Proxy.NO_PROXY)
        .connectTimeout(25, TimeUnit.SECONDS)
        .readTimeout(90, TimeUnit.SECONDS)
        .callTimeout(120, TimeUnit.SECONDS)
        .followRedirects(false)
        .followSslRedirects(false)
        .build()

    internal fun buildRequest(
        history: List<ChatMessage>,
        apiKey: String,
        model: String,
        options: ChatOptions,
        stream: Boolean
    ): Request {
        if (requiresApiKey && apiKey.isBlank()) {
            throw ProviderException(
                providerId = id,
                model = model,
                kind = ProviderFailureKind.MISSING_OR_INVALID_KEY,
                message = "Add your $displayName API key in Settings to use this provider."
            )
        }

        val kiloLatestUserMessage = if (id == "kilo") history.lastOrNull { it.fromUser } else null
        if (id == "kilo") {
            if (!kiloAccessAllowed()) throw ProviderException(
                providerId = id, model = model, kind = ProviderFailureKind.UNSUPPORTED_CAPABILITY,
                message = "Kilo Free Online Models are disabled. Enable the owner consent switch in Settings first."
            )
            if (!KiloFreeModelCatalog.isVerifiedFreeModel(model)) throw ProviderException(
                providerId = id, model = model, kind = ProviderFailureKind.UNSUPPORTED_CAPABILITY,
                message = "Kilo model pricing is unverified, stale, or not explicitly free. Refresh the live catalog and choose a verified :free model."
            )
            if (kiloLatestUserMessage == null || kiloLatestUserMessage.text.isBlank()) throw ProviderException(
                providerId = id, model = model, kind = ProviderFailureKind.UNSUPPORTED_CAPABILITY,
                message = "Kilo's privacy-limited route requires a text message. Attachments are not sent."
            )
            if (kiloLatestUserMessage.images.isNotEmpty()) throw ProviderException(
                providerId = id, model = model, kind = ProviderFailureKind.UNSUPPORTED_CAPABILITY,
                message = "Kilo's first release is text-only. Remove attachments or choose another provider."
            )
            val quota = kiloQuotaAcquire()
            if (!quota.allowed) throw ProviderException(
                providerId = id, model = model, kind = ProviderFailureKind.QUOTA_OR_RATE_LIMIT,
                message = quota.reason, quotaMetric = "kilo_anonymous_local_rate_limit",
                quotaScope = "account", retryDelayMillis = quota.retryAfterMillis
            )
        }
        // Kilo receives only the current user text; no transcript, memory, device context, files or tools.
        val recent = if (id == "kilo") listOf(ChatMessage(text = kiloLatestUserMessage!!.text, fromUser = true))
            else OpenRouterToolTranscript.completeHistoryWindow(history, 24)
        val hasBinaryAttachments = recent.any { it.fromUser && it.images.any { att -> att.dataBase64.isNotBlank() } }
        if (hasBinaryAttachments && !supportsImages) {
            throw ProviderException(
                providerId = id,
                model = model,
                kind = ProviderFailureKind.UNSUPPORTED_CAPABILITY,
                message = "$displayName does not support image or document attachments on this route."
            )
        }

        // Enforce 14 MB total inline base64 budget across the 24-message window
        val selectedImages = mutableSetOf<Pair<Long, Int>>()
        var remainingImageBytes = 14L * 1024L * 1024L
        recent.asReversed().forEach { message ->
            if (message.fromUser) {
                message.images.indices.reversed().forEach { index ->
                    val att = message.images[index]
                    val estimatedBytes = att.dataBase64.length * 3L / 4L
                    if (att.dataBase64.isNotBlank() && att.mimeType.startsWith("image/") && estimatedBytes <= remainingImageBytes) {
                        selectedImages.add(message.id to index)
                        remainingImageBytes -= estimatedBytes
                    }
                }
            }
        }

        val systemContent = if (id == "kilo") {
            "You are NOUS, a helpful AI assistant. Only the current user message is available. Do not claim access to previous conversation, private memory, files, or device data."
        } else {
            "You are NOUS, a helpful AI assistant." +
                if (options.systemPrompt.isNotBlank()) "\n\n" + options.systemPrompt else ""
        }

        val messages = JSONArray()
            .put(JSONObject().put("role", "system").put("content", systemContent))

        recent.forEach { item ->
            val validImageParts = if (item.fromUser) {
                item.images.mapIndexedNotNull { index, att ->
                    if ((item.id to index) in selectedImages) {
                        JSONObject()
                            .put("type", "image_url")
                            .put(
                                "image_url",
                                JSONObject().put("url", "data:${att.mimeType};base64,${att.dataBase64}")
                            )
                    } else null
                }
            } else emptyList()

            when (item.protocolRole) {
                "tool" -> if (item.toolCallId.isNotBlank() && item.toolName.isNotBlank()) {
                    messages.put(OpenRouterToolTranscript.toolResultMessage(
                        item.toolCallId, item.toolName, item.text.take(OpenRouterToolTranscript.MAX_RESULT_CHARS)
                    ))
                }
                "assistant" -> if (item.toolCalls.isNotEmpty()) {
                    messages.put(OpenRouterToolTranscript.assistantToolCallMessage(item.text, item.toolCalls, item.reasoningText?.takeIf { item.reasoningDetailsComplete }, item.reasoningDetailsJson?.takeIf { item.reasoningDetailsComplete }))
                } else messages.put(OpenRouterToolTranscript.assistantMessage(item.text, item.reasoningText?.takeIf { item.reasoningDetailsComplete }, item.reasoningDetailsJson?.takeIf { item.reasoningDetailsComplete }))
                else -> if (validImageParts.isNotEmpty()) {
                    val contentArray = JSONArray()
                    if (item.text.isNotBlank()) contentArray.put(JSONObject().put("type", "text").put("text", item.text))
                    validImageParts.forEach { contentArray.put(it) }
                    messages.put(JSONObject().put("role", "user").put("content", contentArray))
                } else if (!item.fromUser && id == "openrouter") {
                    messages.put(OpenRouterToolTranscript.assistantMessage(
                        item.text, item.reasoningText?.takeIf { item.reasoningDetailsComplete }, item.reasoningDetailsJson?.takeIf { item.reasoningDetailsComplete }
                    ))
                } else messages.put(JSONObject().put("role", if (item.fromUser) "user" else "assistant").put("content", item.text))
            }
        }

        val payload = JSONObject()
            .put("model", model)
            .put("messages", messages)
            .put("temperature", 0.7)
            .apply {
                if (id == "kilo") {
                    val advertisedMax = KiloFreeModelCatalog.modelFor(model)?.maxCompletionTokens ?: 1024
                    put("max_tokens", advertisedMax.coerceIn(1, 2048))
                }
            }
            .put("stream", stream)
        if (id == "openrouter") {
            if (model.endsWith(":free", ignoreCase = true)) {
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
            OpenRouterToolCalling.addToolConfiguration(payload, options)
            if (OpenRouterProviderRoutingPolicy.isFreeOnlyEnforced(options)) {
                if (!options.openRouterByokDisabledConfirmed) {
                    throw ProviderException(
                        providerId = id, model = model, kind = ProviderFailureKind.UNSUPPORTED_CAPABILITY,
                        message = "OpenRouter Free Only is blocked until you confirm no BYOK key can apply to this NOUS API key."
                    )
                }
                val tags = if (options.toolDefinitions.isNotEmpty()) options.openRouterToolProviders else options.openRouterAllowedProviders
                val providerConfig = OpenRouterProviderRoutingPolicy.buildProviderConfig(
                    tags,
                    requireParameters = options.toolDefinitions.isNotEmpty(),
                    preferredMaxLatencyP90Seconds =
                        OpenRouterProviderRoutingPolicy.preferredMaxLatencyP90SecondsForRoutingMode(options)
                )
                    ?: throw ProviderException(
                        providerId = id, model = model, kind = ProviderFailureKind.UNSUPPORTED_CAPABILITY,
                        message = "No verified zero-priced OpenRouter endpoint is available for this model; the request was skipped."
                    )
                payload.put("provider", providerConfig)
            }
        }

        // Apply owner-controlled privacy filters after routing config is assembled so
        // they merge with, rather than replace, Free Only allowlists, caps and latency sort.
        if (id == "openrouter") {
            OpenRouterPrivacyRoutingPolicy.apply(payload, options.openRouterStrictPrivacy)
        }

        val effectiveUrl = if (id == "pollinations") {
            "https://gen.pollinations.ai/v1/chat/completions"
        } else {
            chatCompletionsUrl
        }
        if (id == "custom" || effectiveUrl.startsWith("http://", ignoreCase = true) || effectiveUrl.startsWith("https://", ignoreCase = true)) {
            val (validUrl, urlReason) = NousSecurityHardening.validateCustomEndpointUrl(effectiveUrl)
            if (!validUrl) {
                throw ProviderException(
                    providerId = id,
                    model = model,
                    kind = ProviderFailureKind.NETWORK_OR_OTHER,
                    message = urlReason
                )
            }
        }
        val requestBuilder = Request.Builder()
            .url(effectiveUrl)
        if (apiKey.isNotBlank() && id != "kilo") {
            requestBuilder.header("Authorization", "Bearer $apiKey")
        }
        applyOpenRouterResponseMetadataHeader(requestBuilder, id)
        if (stream) {
            requestBuilder.header("Accept", "text/event-stream")
        }
        extraHeaders.forEach { (k, v) -> requestBuilder.header(k, v) }
        return requestBuilder
            .post(payload.toString().toRequestBody("application/json; charset=utf-8".toMediaType()))
            .build()
    }

    override fun streamReply(
        history: List<ChatMessage>, apiKey: String, model: String, options: ChatOptions
    ): Flow<String> = streamReplyWithMetadata(history, apiKey, model, options).map { it.text }

    override fun streamReplyWithMetadata(
        history: List<ChatMessage>, apiKey: String, model: String, options: ChatOptions
    ): Flow<ProviderStreamChunk> = flow {
        enforceOpenRouterPaidSpendBudget(id, apiKey, model, options)
        val request = buildRequest(history, apiKey, model, options, stream = true)
        try {
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    val body = response.body?.string().orEmpty()
                    val errorObject = runCatching { JSONObject(body).optJSONObject("error") }.getOrNull()
                    val detail = errorObject?.optString("message")?.takeIf { it.isNotBlank() }
                    val message = detail ?: "$displayName request failed (${response.code}). Check your key and model."
                    val quotaScope = openRouterQuotaScope(response.code, body)
                    if (quotaScope == "account" && response.code == 429) recordOpenRouterPlatformLimit(response)
                    throw ProviderException(
                        providerId = id, model = model,
                        kind = if (quotaScope == "account") ProviderFailureKind.QUOTA_OR_RATE_LIMIT else classifyFailure(response.code, message),
                        message = message, statusCode = response.code, quotaScope = quotaScope
                    )
                }
                var metadata = ProviderResponseMetadata()
                val contentType = response.header("Content-Type").orEmpty().lowercase()
                if ("application/json" in contentType) {
                    val body = response.body?.string().orEmpty()
                    val obj = JSONObject(body)
                    if (id == "openrouter") metadata = parseOpenRouterResponseMetadata(obj, model)
                    val message = obj.optJSONArray("choices")?.optJSONObject(0)?.optJSONObject("message") ?: JSONObject()
                    val full = if (message.isNull("content")) "" else message.optString("content", "")
                    val toolCalls = if (id == "openrouter") OpenRouterToolCalling.parseMessageToolCalls(message) else emptyList()
                    val reasoningText = if (id == "openrouter") message.optString("reasoning", "").takeIf { it.isNotBlank() && it != "null" } else null
                    val reasoningDetails = if (id == "openrouter") OpenRouterToolCalling.parseMessageReasoningDetails(message) else null
                    val reasoningComplete = OpenRouterToolCalling.isReasoningDetailsComplete(reasoningDetails)
                    if (full.isBlank() && toolCalls.isEmpty()) throw ProviderException(providerId=id, model=model, kind=ProviderFailureKind.MODEL_OR_SERVICE_UNAVAILABLE, message="The provider returned an empty response.")
                    emit(ProviderStreamChunk(
                        full, metadata.takeIf { id == "openrouter" }, toolCalls,
                        reasoningText, reasoningDetails, reasoningComplete
                    ))
                    return@use
                }
                val source = response.body?.source() ?: throw ProviderException(providerId=id, model=model, kind=ProviderFailureKind.MODEL_OR_SERVICE_UNAVAILABLE, message="The provider returned an empty stream.")
                val accumulated = StringBuilder()
                val toolCallAccumulator = OpenRouterToolCalling.ToolCallDeltaAccumulator()
                val reasoningTextAccumulator = StringBuilder()
                val reasoningDetailsAccumulator = OpenRouterToolCalling.ReasoningDetailsDeltaAccumulator()
                while (!source.exhausted()) {
                    val line = source.readUtf8Line() ?: break
                    if (!line.startsWith("data:")) continue
                    val dataStr = line.removePrefix("data:").trim()
                    if (dataStr.isEmpty() || dataStr == "[DONE]") continue
                    val parsedObject = runCatching { JSONObject(dataStr) }.getOrNull()
                    if (parsedObject == null) {
                        if (id == "openrouter" && options.toolDefinitions.isNotEmpty()) {
                            throw IllegalArgumentException("OpenRouter streamed malformed JSON during a tool-enabled response.")
                        }
                        continue
                    }
                    val obj = parsedObject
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
                    }
                    val choice = obj.optJSONArray("choices")?.optJSONObject(0) ?: continue
                    val deltaObject = choice.optJSONObject("delta") ?: JSONObject()
                    if (id == "openrouter" && deltaObject.has("tool_calls") &&
                        !deltaObject.isNull("tool_calls") && deltaObject.optJSONArray("tool_calls") == null) {
                        throw IllegalArgumentException("OpenRouter tool_calls delta was not an array.")
                    }
                    toolCallAccumulator.add(deltaObject.optJSONArray("tool_calls"))
                    if (id == "openrouter") {
                        val reasoningDelta = deltaObject.optString("reasoning", "")
                        if (reasoningDelta.isNotEmpty()) reasoningTextAccumulator.append(reasoningDelta)
                        reasoningDetailsAccumulator.add(deltaObject.optJSONArray("reasoning_details"))
                    }
                    val delta = if (deltaObject.isNull("content")) "" else deltaObject.optString("content", "")
                    if (delta.isNotEmpty()) {
                        accumulated.append(delta)
                        emit(ProviderStreamChunk(accumulated.toString()))
                    }
                }
                val toolCalls = if (id == "openrouter") toolCallAccumulator.build() else emptyList()
                val reasoningSnapshot = if (id == "openrouter") reasoningDetailsAccumulator.build() else OpenRouterToolCalling.ReasoningDetailsSnapshot(null, true)
                val reasoningText = reasoningTextAccumulator.toString().takeIf { it.isNotBlank() }
                if (accumulated.isBlank() && toolCalls.isEmpty()) throw ProviderException(providerId=id, model=model, kind=ProviderFailureKind.MODEL_OR_SERVICE_UNAVAILABLE, message="The provider returned an empty response.")
                emit(ProviderStreamChunk(
                    accumulated.toString(), metadata.takeIf { id == "openrouter" }, toolCalls,
                    reasoningText, reasoningSnapshot.json, reasoningSnapshot.complete
                ))
            }
        } catch (e: ProviderException) { throw e }
        catch (e: IllegalArgumentException) {
            throw ProviderException(
                providerId = id,
                model = model,
                kind = ProviderFailureKind.NETWORK_OR_OTHER,
                message = "OpenRouter returned malformed or over-limit tool-call data. NOUS stopped before execution.",
                cause = e
            )
        }
        catch (e: IOException) {
            throw ProviderException(providerId=id, model=model, kind=ProviderFailureKind.MODEL_OR_SERVICE_UNAVAILABLE, message=e.message?.takeIf { it.isNotBlank() } ?: "Network error while contacting $displayName.", cause=e)
        }
    }.flowOn(Dispatchers.IO)

    override suspend fun generateReply(
        history: List<ChatMessage>,
        apiKey: String,
        model: String,
        options: ChatOptions
    ): String = withContext(Dispatchers.IO) {
        enforceOpenRouterPaidSpendBudget(id, apiKey, model, options)
        if (id == "openrouter" && options.toolDefinitions.isNotEmpty()) throw ProviderException(providerId=id, model=model, kind=ProviderFailureKind.UNSUPPORTED_CAPABILITY, message="OpenRouter tool calls require the metadata streaming route.")
        val request = buildRequest(history, apiKey, model, options, stream = false)
        try {
            client.newCall(request).execute().use { response ->
                val body = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    val errorObject = runCatching { JSONObject(body).optJSONObject("error") }.getOrNull()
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
                    )
                }

                JSONObject(body)
                    .optJSONArray("choices")
                    ?.optJSONObject(0)
                    ?.optJSONObject("message")
                    ?.optString("content")
                    ?.takeIf { it.isNotBlank() }
                    ?: throw ProviderException(
                        providerId = id,
                        model = model,
                        kind = ProviderFailureKind.MODEL_OR_SERVICE_UNAVAILABLE,
                        message = "The provider returned an empty response."
                    )
            }
        } catch (e: ProviderException) {
            throw e
        } catch (e: IOException) {
            throw ProviderException(
                providerId = id,
                model = model,
                kind = ProviderFailureKind.MODEL_OR_SERVICE_UNAVAILABLE,
                message = e.message?.takeIf { it.isNotBlank() } ?: "Network error while contacting $displayName.",
                cause = e
            )
        }
    }

    suspend fun fetchAvailableModelIds(apiKey: String): List<String> = withContext(Dispatchers.IO) {
        if (apiKey.isBlank()) return@withContext emptyList()
        val modelsUrl = chatCompletionsUrl
            .removeSuffix("/chat/completions")
            .removeSuffix("/") + "/models"
        val reqBuilder = Request.Builder()
            .url(modelsUrl)
            .header("Authorization", "Bearer $apiKey")
            .get()
        extraHeaders.forEach { (k, v) -> reqBuilder.header(k, v) }
        runCatching {
            client.newCall(reqBuilder.build()).execute().use { resp ->
                if (!resp.isSuccessful) return@use emptyList()
                val arr = JSONObject(resp.body?.string().orEmpty()).optJSONArray("data") ?: return@use emptyList()
                buildList {
                    for (i in 0 until arr.length()) {
                        val id = arr.optJSONObject(i)?.optString("id").orEmpty()
                        if (id.isNotBlank()) add(id)
                    }
                }.sorted()
            }
        }.getOrDefault(emptyList())
    }

    private fun openRouterQuotaScope(code: Int, body: String): String {
        if (id != "openrouter") return "model"
        return OpenRouterFreeQuotaManager.accountQuotaScopeFromErrorBody(code, body)
    }

    private fun recordOpenRouterPlatformLimit(response: okhttp3.Response) {
        if (id == "openrouter") OpenRouterFreeQuotaManager.recordPlatformRateLimit(
            OpenRouterFreeQuotaManager.parsePlatformResetAtMillis(
                response.header("X-RateLimit-Reset"),
                response.header("Retry-After")
            )
        )
    }

    private fun classifyFailure(code: Int, message: String): ProviderFailureKind {
        val lower = message.lowercase()
        return when {
            code in listOf(402, 429) || "quota" in lower || "rate limit" in lower || "insufficient_quota" in lower ->
                ProviderFailureKind.QUOTA_OR_RATE_LIMIT
            code in listOf(404, 500, 502, 503, 504) || "overloaded" in lower || "unavailable" in lower || "no endpoints" in lower ->
                ProviderFailureKind.MODEL_OR_SERVICE_UNAVAILABLE
            code == 401 || ("api key" in lower && code == 403) ->
                ProviderFailureKind.MISSING_OR_INVALID_KEY
            else -> ProviderFailureKind.NETWORK_OR_OTHER
        }
    }
}

internal fun applyOpenRouterResponseMetadataHeader(builder: Request.Builder, providerId: String) {
    if (providerId.equals("openrouter", ignoreCase = true)) {
        // Opt in to OpenRouter's authoritative selected-endpoint response metadata.
        builder.header("X-OpenRouter-Metadata", "enabled")
    }
}

internal fun parseOpenRouterResponseMetadata(obj: JSONObject, requestedModel: String): ProviderResponseMetadata {
    val usage = obj.optJSONObject("usage") ?: JSONObject()
    val routing = obj.optJSONObject("openrouter_metadata") ?: JSONObject()
    val endpointRows = routing.optJSONObject("endpoints")?.optJSONArray("available") ?: JSONArray()
    var selectedProvider = ""
    var selectedModel = ""
    for (index in 0 until minOf(endpointRows.length(), 64)) {
        val endpoint = endpointRows.optJSONObject(index) ?: continue
        if (!endpoint.optBoolean("selected", false)) continue
        selectedProvider = endpoint.optString("provider", "")
            .takeIf { it.isNotBlank() && it != "null" }
            ?.take(160).orEmpty()
        selectedModel = endpoint.optString("model", "")
            .takeIf { it.isNotBlank() && it != "null" }
            ?.take(192).orEmpty()
        if (selectedProvider.isNotBlank() || selectedModel.isNotBlank()) break
    }
    val responseModel = obj.optString("model", "")
        .takeIf { it.isNotBlank() && it != "null" }
        ?.take(192).orEmpty()
    val legacyProvider = obj.optString("provider", "")
        .takeIf { it.isNotBlank() && it != "null" }
        ?.take(160).orEmpty()
    val cost = if (usage.has("cost") && !usage.isNull("cost")) usage.opt("cost")?.toString().orEmpty() else ""
    return ProviderResponseMetadata(
        actualModel = responseModel.ifBlank { selectedModel },
        actualProvider = selectedProvider.ifBlank { legacyProvider },
        requestId = obj.optString("id", "").takeIf { it.isNotBlank() && it != "null" }?.take(192).orEmpty(),
        promptTokens = usage.optLong("prompt_tokens").takeIf { usage.has("prompt_tokens") && !usage.isNull("prompt_tokens") },
        completionTokens = usage.optLong("completion_tokens").takeIf { usage.has("completion_tokens") && !usage.isNull("completion_tokens") },
        totalTokens = usage.optLong("total_tokens").takeIf { usage.has("total_tokens") && !usage.isNull("total_tokens") },
        costCredits = cost
    )
}
internal fun mergeOpenRouterMetadata(old: ProviderResponseMetadata, next: ProviderResponseMetadata)=ProviderResponseMetadata(
    actualModel=next.actualModel.ifBlank{old.actualModel}, actualProvider=next.actualProvider.ifBlank{old.actualProvider},
    requestId=next.requestId.ifBlank{old.requestId}, promptTokens=next.promptTokens?:old.promptTokens,
    completionTokens=next.completionTokens?:old.completionTokens,totalTokens=next.totalTokens?:old.totalTokens,
    costCredits=next.costCredits.ifBlank{old.costCredits}
)

private suspend fun enforceOpenRouterPaidSpendBudget(
    providerId: String,
    apiKey: String,
    model: String,
    options: ChatOptions
) {
    if (!providerId.equals("openrouter", ignoreCase = true)) return
    if (model.endsWith(":free", ignoreCase = true)) return
    when (OpenRouterModelCatalog.tierFor(model)) {
        ModelBillingTier.FREE -> return
        ModelBillingTier.PAID -> Unit
        ModelBillingTier.UNKNOWN -> throw ProviderException(
            providerId = providerId, model = model, kind = ProviderFailureKind.QUOTA_OR_RATE_LIMIT,
            message = "OpenRouter model pricing is not verified; the request was blocked before dispatch."
        )
    }
    if (options.freeOnlyMode || !options.allowPaidApi) {
        throw ProviderException(
            providerId = providerId, model = model, kind = ProviderFailureKind.UNSUPPORTED_CAPABILITY,
            message = "Paid OpenRouter routing is disabled; the request was blocked before dispatch."
        )
    }
    val status = OpenRouterFreeQuotaManager.refreshPaidSpendStatus(apiKey)
        ?: throw ProviderException(
            providerId = providerId, model = model, kind = ProviderFailureKind.QUOTA_OR_RATE_LIMIT,
            message = "Current OpenRouter spend and budget status could not be verified; paid routing was blocked."
        )
    val currentSpend = maxOf(options.openRouterMonthSpendCredits, status.usageMonthlyCredits)
    if (OpenRouterBudgetPolicy.shouldBlockPaid(
            currentSpend, options.openRouterBudgetCredits, options.freeOnlyMode, options.allowPaidApi
        )) {
        throw ProviderException(
            providerId = providerId, model = model, kind = ProviderFailureKind.QUOTA_OR_RATE_LIMIT,
            message = "The configured OpenRouter monthly spend limit has been reached; paid routing was blocked."
        )
    }
    if (status.limitRemainingCredits?.let { it <= 0.0 } == true ||
        (status.hasEffectiveBudget && status.effectiveBudgetRemainingCredits?.let { it <= 0.0 } != false)) {
        throw ProviderException(
            providerId = providerId, model = model, kind = ProviderFailureKind.QUOTA_OR_RATE_LIMIT,
            message = "OpenRouter reports no remaining key or effective budget; paid routing was blocked."
        )
    }
}

/** Use explicit route/model capability when present; provider-wide flags are only a legacy fallback. */
internal fun routeSupportsImages(route: ProviderRoute, providerSupportsImages: Boolean): Boolean =
    route.supportsImages ?: providerSupportsImages

/** Routes requests across ordered routes while enforcing free-only, multimodal, streaming, and fallback preferences. */
class QuotaAwareRouter(
    private val providers: Map<String, AiProvider>,
    private val apiKeys: Map<String, String>,
    private val geminiCooldowns: GeminiQuotaCooldownStore? = null
) {
    internal fun filterEligibleRoutes(routes: List<ProviderRoute>, options: ChatOptions): List<ProviderRoute> {
        // OpenRouter endpoint prices are authoritative whenever paid API use is not explicitly enabled.
        val eligible = routes.filter { route ->
            if (route.providerId == "openrouter") {
                if (OpenRouterProviderRoutingPolicy.isFreeOnlyEnforced(options)) {
                    val tags = if (options.toolDefinitions.isNotEmpty()) route.openRouterToolProviders else route.openRouterAllowedProviders
                    OpenRouterProviderRoutingPolicy.isFreeOnlyRouteEligible(options, tags)
                } else when (NousSecurityHardening.classifyModelBillingTier(route.providerId, route.model)) {
                    ModelBillingTier.FREE -> true
                    ModelBillingTier.PAID -> !OpenRouterBudgetPolicy.shouldBlockPaid(options.openRouterMonthSpendCredits, options.openRouterBudgetCredits, options.freeOnlyMode, options.allowPaidApi)
                    ModelBillingTier.UNKNOWN -> false
                }
            } else route.isFreeTier || (!options.freeOnlyMode && options.allowPaidApi)
        }
        if (eligible.isEmpty()) {
            throw IllegalStateException(
                "No eligible provider route is available. Paid providers remain blocked until Allow Paid Fallback is explicitly enabled."
            )
        }
        return eligible
    }

    suspend fun execute(
        routes: List<ProviderRoute>,
        history: List<ChatMessage>,
        options: ChatOptions
    ): String = executeWithMetadata(routes, history, options).text

    suspend fun executeWithMetadata(
        routes: List<ProviderRoute>,
        history: List<ChatMessage>,
        options: ChatOptions
    ): RouteExecutionResult {
        val eligibleRoutes = filterEligibleRoutes(routes, options)
        val recent = OpenRouterToolTranscript.completeHistoryWindow(history, 24)
        val hasImages = recent.any { msg -> msg.fromUser && msg.images.any { it.dataBase64.isNotBlank() && it.mimeType.startsWith("image/") } }
        val hasNonImageDocs = recent.any { msg -> msg.fromUser && msg.images.any { it.dataBase64.isNotBlank() && !it.mimeType.startsWith("image/") } }

        var lastError: Throwable? = null
        val providersWithRejectedCredentials = mutableSetOf<String>()
        for ((index, route) in eligibleRoutes.withIndex()) {
            if (route.providerId in providersWithRejectedCredentials) continue
            val provider = providers[route.providerId] ?: continue
            if (options.toolDefinitions.isNotEmpty() && (provider.id != "openrouter" || !route.supportsTools)) {
                lastError = ProviderException(providerId=provider.id, model=route.model, kind=ProviderFailureKind.UNSUPPORTED_CAPABILITY, message="This route does not advertise OpenRouter client tool-calling support.")
                continue
            }

            val routeImageCapability = routeSupportsImages(route, provider.supportsImages)
            if ((hasImages && !routeImageCapability) || (hasNonImageDocs && provider.id != "gemini" && provider.id != "anthropic")) {
                lastError = ProviderException(
                    providerId = provider.id,
                    model = route.model,
                    kind = ProviderFailureKind.UNSUPPORTED_CAPABILITY,
                    message = "${provider.displayName} does not support these attachments."
                )
                if (!options.automaticFallback || index == eligibleRoutes.lastIndex) break
                continue
            }

            val key = apiKeys[route.providerId].orEmpty()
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
                webSearch = options.webSearch && route.supportsWebSearch,
                toolDefinitions = if (provider.id == "openrouter" && route.supportsTools) options.toolDefinitions else emptyList(),
                openRouterAllowedProviders = route.openRouterAllowedProviders,
                openRouterToolProviders = route.openRouterToolProviders
            )

            try {
                val text = provider.generateReply(
                    history = history,
                    apiKey = key,
                    model = route.model,
                    options = perCallOptions
                )
                return RouteExecutionResult(
                    text = text,
                    providerId = provider.id,
                    providerName = provider.displayName,
                    modelId = route.model,
                    didFailOver = index > 0
                )
            } catch (ex: ProviderException) {
                lastError = ex
                if (ex.kind == ProviderFailureKind.MISSING_OR_INVALID_KEY) {
                    providersWithRejectedCredentials.add(provider.id)
                }
                if (ex.quotaScope == "account") {
                    providersWithRejectedCredentials.add(provider.id)
                }
                val canFailOver = options.automaticFallback &&
                    ex.isAutomaticFallbackEligible &&
                    index < eligibleRoutes.lastIndex
                if (!canFailOver) {
                    throw ex
                }
            }
        }

        throw lastError ?: IllegalStateException(
            "All configured free providers are currently unavailable or at quota."
        )
    }

    fun streamExecute(
        routes: List<ProviderRoute>,
        history: List<ChatMessage>,
        options: ChatOptions
    ): Flow<StreamRouteEvent> = flow {
        val eligibleRoutes = filterEligibleRoutes(routes, options)
        val recent = OpenRouterToolTranscript.completeHistoryWindow(history, 24)
        val hasImages = recent.any { msg -> msg.fromUser && msg.images.any { it.dataBase64.isNotBlank() && it.mimeType.startsWith("image/") } }
        val hasNonImageDocs = recent.any { msg -> msg.fromUser && msg.images.any { it.dataBase64.isNotBlank() && !it.mimeType.startsWith("image/") } }

        var lastError: Throwable? = null
        val providersWithRejectedCredentials = mutableSetOf<String>()
        val routeExecutionTrace = mutableListOf<String>()
        for ((index, route) in eligibleRoutes.withIndex()) {
            if (route.providerId == "gemini") {
                val cd=geminiCooldowns?.get(route.model)
                if(cd!=null){val sec=((cd.untilMillis-System.currentTimeMillis()).coerceAtLeast(0L)+999L)/1000L
                    routeExecutionTrace.add("Google Gemini:${route.model} — skipped: quota cooldown (${sec}s remaining; ${cd.scope} scope)")
                    lastError=ProviderException("gemini",route.model,ProviderFailureKind.QUOTA_OR_RATE_LIMIT,"Gemini quota cooldown active for ${sec}s. ${cd.reason}")
                    continue
                }
            }
            if (route.providerId in providersWithRejectedCredentials) {
                routeExecutionTrace.add("${route.providerId}:${route.model} — skipped: credentials already rejected")
                continue
            }
            val provider = providers[route.providerId]
            if (provider == null) {
                routeExecutionTrace.add("${route.providerId}:${route.model} — skipped: provider not registered")
                continue
            }
            if (options.toolDefinitions.isNotEmpty() && (provider.id != "openrouter" || !route.supportsTools)) {
                routeExecutionTrace.add("${provider.displayName}:${route.model} — skipped: model/provider does not advertise client tool calling")
                lastError = ProviderException(providerId=provider.id, model=route.model, kind=ProviderFailureKind.UNSUPPORTED_CAPABILITY, message="This route does not advertise OpenRouter client tool-calling support.")
                continue
            }

            val routeImageCapability = routeSupportsImages(route, provider.supportsImages)
            if ((hasImages && !routeImageCapability) || (hasNonImageDocs && provider.id != "gemini" && provider.id != "anthropic")) {
                routeExecutionTrace.add("${provider.displayName}:${route.model} — skipped: unsupported attachment capability")
                lastError = ProviderException(
                    providerId = provider.id,
                    model = route.model,
                    kind = ProviderFailureKind.UNSUPPORTED_CAPABILITY,
                    message = "${provider.displayName} does not support these attachments."
                )
                if (!options.automaticFallback || index == eligibleRoutes.lastIndex) break
                continue
            }

            val key = apiKeys[route.providerId].orEmpty()
            if (ProviderCatalog.byId(route.providerId).requiresApiKey && key.isBlank()) {
                val missingKey = ProviderException(
                    providerId = provider.id,
                    model = route.model,
                    kind = ProviderFailureKind.MISSING_OR_INVALID_KEY,
                    message = "Add your ${provider.displayName} API key in Settings to use this provider."
                )
                lastError = missingKey
                routeExecutionTrace.add("${provider.displayName}:${route.model} — skipped: missing or invalid API key")
                providersWithRejectedCredentials.add(provider.id)
                if (!options.automaticFallback || index == eligibleRoutes.lastIndex) throw missingKey
                continue
            }
            val perCallOptions = options.copy(
                webSearch = options.webSearch && route.supportsWebSearch,
                toolDefinitions = if (provider.id == "openrouter" && route.supportsTools) options.toolDefinitions else emptyList(),
                openRouterAllowedProviders = route.openRouterAllowedProviders,
                openRouterToolProviders = route.openRouterToolProviders
            )
            var emittedAnyChunk = false
            var latestText = ""
            var latestToolCalls = emptyList<ProviderToolCall>()
            var latestReasoningText: String? = null
            var latestReasoningDetailsJson: String? = null
            var reasoningDetailsComplete = true
            var responseMetadata = ProviderResponseMetadata()
            routeExecutionTrace.add("${provider.displayName}:${route.model} — request started")
            val currentAttemptIndex = routeExecutionTrace.lastIndex
            val actualFallback = routeExecutionTrace.dropLast(1).any { it.contains(" — failed:") || it.contains(" — skipped:") }
            val fallbackReason = routeExecutionTrace.dropLast(1).filter { it.contains(" — failed:") || it.contains(" — skipped:") }.joinToString("; ")

            try {
                provider.streamReplyWithMetadata(
                    history = history, apiKey = key, model = route.model, options = perCallOptions
                ).collect { chunk ->
                    val partial = chunk.text
                    chunk.metadata?.let { responseMetadata = mergeOpenRouterMetadata(responseMetadata, it) }
                    emittedAnyChunk = true
                    latestText = partial
                    if (chunk.toolCalls.isNotEmpty()) latestToolCalls = chunk.toolCalls
                    if (chunk.reasoningText != null) latestReasoningText = chunk.reasoningText
                    if (chunk.reasoningDetailsJson != null) latestReasoningDetailsJson = chunk.reasoningDetailsJson
                    if (!chunk.reasoningDetailsComplete) reasoningDetailsComplete = false
                    emit(
                        StreamRouteEvent(
                            providerId = provider.id,
                            providerName = provider.displayName,
                            modelId = route.model,
                            didFailOver = actualFallback,
                            accumulatedText = partial,
                            isDone = false,
                            routingModeLabel = options.routingModeLabel,
                            plannedRouteOrder = options.plannedRouteOrder,
                            eligibleRouteCount = eligibleRoutes.size,
                            routeExecutionTrace = routeExecutionTrace.joinToString("\n"),
                            fallbackReason = fallbackReason,
                            actualModelId = responseMetadata.actualModel,
                            actualProviderName = responseMetadata.actualProvider,
                            requestId = responseMetadata.requestId,
                            promptTokens = responseMetadata.promptTokens,
                            completionTokens = responseMetadata.completionTokens,
                            totalTokens = responseMetadata.totalTokens,
                            costCredits = responseMetadata.costCredits,
                            toolCalls = chunk.toolCalls,
                            reasoningText = latestReasoningText,
                            reasoningDetailsJson = latestReasoningDetailsJson,
                            reasoningDetailsComplete = reasoningDetailsComplete
                        )
                    )
                }
                if (latestText.isNotBlank() || latestToolCalls.isNotEmpty()) {
                    if(provider.id=="gemini") geminiCooldowns?.clear(route.model)
                    routeExecutionTrace[currentAttemptIndex] = "${provider.displayName}:${route.model} — succeeded"
                    emit(
                        StreamRouteEvent(
                            providerId = provider.id,
                            providerName = provider.displayName,
                            modelId = route.model,
                            didFailOver = actualFallback,
                            accumulatedText = latestText,
                            isDone = true,
                            routingModeLabel = options.routingModeLabel,
                            plannedRouteOrder = options.plannedRouteOrder,
                            eligibleRouteCount = eligibleRoutes.size,
                            routeExecutionTrace = routeExecutionTrace.joinToString("\n"),
                            fallbackReason = fallbackReason,
                            actualModelId = responseMetadata.actualModel,
                            actualProviderName = responseMetadata.actualProvider,
                            requestId = responseMetadata.requestId,
                            promptTokens = responseMetadata.promptTokens,
                            completionTokens = responseMetadata.completionTokens,
                            totalTokens = responseMetadata.totalTokens,
                            costCredits = responseMetadata.costCredits,
                            toolCalls = latestToolCalls,
                            reasoningText = latestReasoningText,
                            reasoningDetailsJson = latestReasoningDetailsJson,
                            reasoningDetailsComplete = reasoningDetailsComplete
                        )
                    )
                    return@flow
                } else {
                    val emptyResponse = ProviderException(
                        providerId = provider.id,
                        model = route.model,
                        kind = ProviderFailureKind.MODEL_OR_SERVICE_UNAVAILABLE,
                        message = "Provider returned an empty response."
                    )
                    lastError = emptyResponse
                    routeExecutionTrace[currentAttemptIndex] = "${provider.displayName}:${route.model} — failed: MODEL_OR_SERVICE_UNAVAILABLE — Provider returned an empty response"
                    if (!options.automaticFallback || index == eligibleRoutes.lastIndex) throw emptyResponse
                }
            } catch (ex: ProviderException) {
                lastError = ex
                val status = ex.statusCode?.let { " HTTP ${it}" }.orEmpty()
                val detail = ProviderDiagnosticRedactor.sanitize(
                    ex.message.orEmpty() + if (ex.diagnosticDetails.isNotBlank()) " | " + ex.diagnosticDetails else "",
                    maxChars = 420
                )
                if(provider.id=="gemini"&&ex.kind==ProviderFailureKind.QUOTA_OR_RATE_LIMIT){
                    val cd=geminiCooldowns?.record(route.model,ex)
                    if(cd!=null){val sec=((cd.untilMillis-System.currentTimeMillis()).coerceAtLeast(0L)+999L)/1000L
                        routeExecutionTrace[currentAttemptIndex]="${provider.displayName}:${route.model} — failed: ${ex.kind}${status} — ${detail} — cooldown ${sec}s (${cd.scope})"
                    }else routeExecutionTrace[currentAttemptIndex]="${provider.displayName}:${route.model} — failed: ${ex.kind}${status} — ${detail}"
                }else routeExecutionTrace[currentAttemptIndex]="${provider.displayName}:${route.model} — failed: ${ex.kind}${status} — ${detail}"
                if (ex.kind == ProviderFailureKind.MISSING_OR_INVALID_KEY) {
                    providersWithRejectedCredentials.add(provider.id)
                }
                if (ex.quotaScope == "account") {
                    providersWithRejectedCredentials.add(provider.id)
                }
                val canFailOver = !emittedAnyChunk &&
                    options.automaticFallback &&
                    ex.isAutomaticFallbackEligible &&
                    index < eligibleRoutes.lastIndex
                if (!canFailOver) {
                    throw ex
                }
            }
        }

        throw lastError ?: IllegalStateException(
            "All configured free providers are currently unavailable or at quota."
        )
    }
}
