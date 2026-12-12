package com.aetherai.app.data

/**
 * Keeps chat-tip restore scoped to the Settings category and preserves the
 * explicit Boolean value from the authenticated backup.
 */
object ChatTipsRestorePolicy {
    fun restoredValue(
        settingsSelected: Boolean,
        settings: Map<String, Any?>
    ): Boolean? {
        if (!settingsSelected) return null
        return settings["show_chat_tips"] as? Boolean
    }
}
