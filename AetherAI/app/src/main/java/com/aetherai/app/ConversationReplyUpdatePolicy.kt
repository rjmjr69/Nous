package com.aetherai.app

/**
 * Prevents an asynchronous reply from mutating the UI after the owner has
 * navigated to another conversation. A request must remain bound to the
 * conversation that created it for every stream, progress and tool callback.
 */
internal fun shouldApplyConversationReplyUpdate(
    requestConversationId: String,
    activeConversationId: String
): Boolean = requestConversationId.isNotBlank() && requestConversationId == activeConversationId

/** Keep retries of the deterministic local capability inventory on-device. */
internal fun shouldRegenerateLocalInventory(providerName: String?, actualModelId: String?): Boolean =
    providerName == "NOUS Local Capability Inventory" && actualModelId == "local-capability-inventory"
