package com.aetherai.app.data

/**
 * Keeps local-only sensitive command results out of subsequent remote model requests.
 *
 * The UI and encrypted conversation store retain the original messages. This projection
 * is applied only when constructing a remote provider request, so a local SMS read remains
 * visible to the owner but is not silently forwarded on a later cloud turn.
 */
object RemoteHistoryPrivacyPolicy {
    private val localOnlyModelIds = setOf("sms")

    fun filterForRemoteModel(messages: List<ChatMessage>): List<ChatMessage> =
        messages.filterNot { message ->
            !message.fromUser && message.modelId.trim().lowercase() in localOnlyModelIds
        }
}
