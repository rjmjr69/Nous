package com.aetherai.app.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/** Per-request settings chosen by the user. */
data class ChatOptions(
    val systemPrompt: String = "",
    val webSearch: Boolean = false,
    val freeOnlyMode: Boolean = true,
    val automaticFallback: Boolean = true,
    val allowPaidApi: Boolean = false,
    val routingModeLabel: String = "Smart",
    val plannedRouteOrder: String = "",
    val eligibleRouteCount: Int = 0,
    val openRouterBudgetCredits: Double = 0.0,
    val openRouterMonthSpendCredits: Double = 0.0,
    val toolDefinitions: List<ProviderToolDefinition> = emptyList(),
    val toolChoice: String? = null,
    val openRouterAllowedProviders: List<String> = emptyList(),
    val openRouterToolProviders: List<String> = emptyList(),
    val openRouterByokDisabledConfirmed: Boolean = false,
    /** Explicit per-request OpenRouter privacy constraints; false preserves provider defaults. */
    val openRouterStrictPrivacy: Boolean = false
)

/** Describes a candidate provider/model route in priority order. */
data class ProviderRoute(
    val providerId: String,
    val model: String,
    val isFreeTier: Boolean = true,
    val supportsWebSearch: Boolean = false,
    val supportsTools: Boolean = false,
    val openRouterAllowedProviders: List<String> = emptyList(),
    val openRouterToolProviders: List<String> = emptyList(),
    /** Explicit model-level image capability; null falls back to provider defaults. */
    val supportsImages: Boolean? = null
)

/** Result of a routed completion, including which provider/model answered and whether failover occurred. */
data class RouteExecutionResult(
    val text: String,
    val providerId: String,
    val providerName: String,
    val modelId: String,
    val didFailOver: Boolean
)

/** Provider-reported execution details; absent fields remain unknown rather than being inferred. */
data class ProviderResponseMetadata(
    val actualModel: String = "",
    val actualProvider: String = "",
    val requestId: String = "",
    val promptTokens: Long? = null,
    val completionTokens: Long? = null,
    val totalTokens: Long? = null,
    val costCredits: String = ""
)
data class ProviderStreamChunk(
    val text: String,
    val metadata: ProviderResponseMetadata? = null,
    val toolCalls: List<ProviderToolCall> = emptyList(),
    val reasoningText: String? = null,
    val reasoningDetailsJson: String? = null,
    val reasoningDetailsComplete: Boolean = true
)

/** Emitted during live SSE streaming so the UI can show the active route badge immediately and append tokens. */
data class StreamRouteEvent(
    val providerId: String,
    val providerName: String,
    val modelId: String,
    val didFailOver: Boolean,
    val accumulatedText: String,
    val isDone: Boolean = false,
    val routingModeLabel: String = "Smart",
    val plannedRouteOrder: String = "",
    val eligibleRouteCount: Int = 0,
    val routeExecutionTrace: String = "",
    val fallbackReason: String = "",
    val actualModelId: String = "",
    val actualProviderName: String = "",
    val requestId: String = "",
    val promptTokens: Long? = null,
    val completionTokens: Long? = null,
    val totalTokens: Long? = null,
    val costCredits: String = "",
    val toolCalls: List<ProviderToolCall> = emptyList(),
    val reasoningText: String? = null,
    val reasoningDetailsJson: String? = null,
    val reasoningDetailsComplete: Boolean = true
)

/** Structured failure reason used by the router to decide whether to fail over. */
enum class ProviderFailureKind {
    QUOTA_OR_RATE_LIMIT,
    MODEL_OR_SERVICE_UNAVAILABLE,
    MISSING_OR_INVALID_KEY,
    UNSUPPORTED_CAPABILITY,
    /** Android AICore has a system-managed model download/in-progress state; do not offer a separate Qwen setup. */
    ON_DEVICE_MODEL_SETUP_REQUIRED,
    NETWORK_OR_OTHER
}

class ProviderException(
    val providerId: String,
    val model: String,
    val kind: ProviderFailureKind,
    override val message: String,
    val statusCode: Int? = null,
    cause: Throwable? = null,
    val diagnosticDetails: String = "",
    val quotaId: String = "",
    val quotaMetric: String = "",
    val quotaScope: String = "model",
    val retryDelayMillis: Long? = null
) : Exception(message, cause) {
    val isQuotaOrAvailabilityIssue: Boolean
        get() = kind == ProviderFailureKind.QUOTA_OR_RATE_LIMIT ||
            kind == ProviderFailureKind.MODEL_OR_SERVICE_UNAVAILABLE ||
            kind == ProviderFailureKind.MISSING_OR_INVALID_KEY

    /** Capability mismatch is not a reliability failure and must not silently change data-egress scope. */
    val isFallbackEligible: Boolean
        get() = isQuotaOrAvailabilityIssue
}

/** On-device capability failures require an explicit owner choice before any cloud route is tried. */
internal fun shouldStopAfterUnsupportedOnDeviceCapability(providerId: String): Boolean =
    providerId == "gemini_nano" || providerId == "local_device"

/** Common contract for text-capable AI providers with token streaming support. */
interface AiProvider {
    val id: String
    val displayName: String
    /** True when the provider can receive image attachments. */
    val supportsImages: Boolean

    suspend fun generateReply(
        history: List<ChatMessage>,
        apiKey: String,
        model: String,
        options: ChatOptions = ChatOptions()
    ): String

    /** Emits cumulative assistant text as SSE chunks arrive; defaults to emitting the full reply once. */
    fun streamReply(
        history: List<ChatMessage>,
        apiKey: String,
        model: String,
        options: ChatOptions = ChatOptions()
    ): Flow<String> = flow {
        emit(generateReply(history, apiKey, model, options))
    }

    /** Metadata-capable stream. Existing providers remain source-compatible via this default adapter. */
    fun streamReplyWithMetadata(
        history: List<ChatMessage>, apiKey: String, model: String, options: ChatOptions = ChatOptions()
    ): Flow<ProviderStreamChunk> = flow {
        streamReply(history, apiKey, model, options).collect { emit(ProviderStreamChunk(it)) }
    }
}
