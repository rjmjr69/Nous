package com.aetherai.app.data

data class ImageAttachment(
    val dataBase64: String,
    val mimeType: String,
    /** Small local preview retained in chat history; the full payload is intentionally not persisted. */
    val previewBase64: String = "",
    /** File name for documents; empty for photos. */
    val label: String = ""
)

data class ChatMessage(
    val id: Long = System.nanoTime(),
    val text: String,
    val fromUser: Boolean,
    val timestamp: Long = System.currentTimeMillis(),
    val images: List<ImageAttachment> = emptyList(),
    val providerName: String = "",
    val modelId: String = "",
    val didFailOver: Boolean = false,
    val routingModeLabel: String = "",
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
    /** Bounded source/context block actually supplied to the model for this reply. */
    val sourceContextSummary: String = "",
    /** Bounded tool handler outcomes recorded by the app-owned execution loop. */
    val toolExecutionTrace: String = "",
    /** Tool names and call IDs proposed during this reply; arguments are intentionally excluded. */
    val toolProposalTrace: String = "",
    /** Ephemeral OpenAI-compatible transcript role; blank preserves legacy behavior. */
    val protocolRole: String = "",
    val toolCalls: List<ProviderToolCall> = emptyList(),
    val toolCallId: String = "",
    val toolName: String = "",
    val reasoningText: String? = null,
    val reasoningDetailsJson: String? = null,
    val reasoningDetailsComplete: Boolean = true,
    /** Ephemeral host-authored context; never inferred from retained assistant replies. */
    val isRuntimeContext: Boolean = false
)
