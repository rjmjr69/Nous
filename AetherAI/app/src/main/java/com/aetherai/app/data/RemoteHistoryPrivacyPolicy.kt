package com.aetherai.app.data

/**
 * Keeps local-only sensitive command results out of remote model requests.
 *
 * Local-only routes retain their full recent conversation context. When any remote
 * route is eligible (including automatic fallback), the shared request history is
 * projected without local SMS results before it can reach a remote provider.
 * The UI and encrypted conversation store always retain the original messages.
 */
object RemoteHistoryPrivacyPolicy {
    private val localOnlyModelIds = setOf("sms")
    private val onDeviceProviderIds = setOf("local_device", "gemini_nano")

    fun filterForRemoteModel(messages: List<ChatMessage>): List<ChatMessage> =
        messages.filterNot { message ->
            !message.fromUser && message.modelId.trim().lowercase() in localOnlyModelIds
        }

    fun buildRequestHistory(
        messages: List<ChatMessage>,
        streamMessageId: String?,
        hasRemoteRoute: Boolean
    ): List<ChatMessage> {
        val recentHistory = messages
            .filterNot { message -> streamMessageId != null && message.id == streamMessageId }
            .takeLast(16)
        return if (hasRemoteRoute) filterForRemoteModel(recentHistory) else recentHistory
    }

    fun hasRemoteRoute(providerIds: List<String>): Boolean =
        providerIds.any { it !in onDeviceProviderIds }
}
