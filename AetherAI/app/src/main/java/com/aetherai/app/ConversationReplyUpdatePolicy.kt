package com.aetherai.app

/**
 * Prevents a superseded asynchronous reply from mutating the UI. Every callback
 * must remain bound to both the originating conversation and request attempt.
 */
internal fun shouldApplyConversationReplyUpdate(
    requestConversationId: String,
    activeConversationId: String,
    requestAttemptId: Long,
    activeAttemptId: Long?
): Boolean = requestConversationId.isNotBlank() &&
    requestConversationId == activeConversationId &&
    requestAttemptId > 0L &&
    requestAttemptId == activeAttemptId

/** Keeps prior-attempt provenance visible when a paused answer is resumed. */
internal fun combineAttemptEvidence(previous: String, current: String, maxChars: Int): String {
    require(maxChars > 0) { "Evidence limit must be positive." }
    val prior = previous.trim()
    val next = current.trim()
    val combined = when {
        prior.isBlank() -> next
        next.isBlank() -> prior
        else -> "$prior\n\n[Continuation attempt]\n$next"
    }
    if (combined.length <= maxChars) return combined
    val marker = "…[earlier provenance truncated]\n"
    return marker.take(maxChars) + combined.takeLast((maxChars - marker.length).coerceAtLeast(0))
}

/** Keep retries of the deterministic local capability inventory on-device. */
internal fun shouldRegenerateLocalInventory(providerName: String?, actualModelId: String?): Boolean =
    providerName == "NOUS Local Capability Inventory" && actualModelId == "local-capability-inventory"
