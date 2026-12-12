package com.aetherai.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ChatTipsRestorePolicyTest {
    @Test
    fun excludedSettingsDoNotPublishChatTipValue() {
        assertNull(
            ChatTipsRestorePolicy.restoredValue(
                settingsSelected = false,
                settings = mapOf("show_chat_tips" to true)
            )
        )
    }

    @Test
    fun selectedSettingsPreserveExplicitDisabledValue() {
        assertEquals(
            false,
            ChatTipsRestorePolicy.restoredValue(
                settingsSelected = true,
                settings = mapOf("show_chat_tips" to false)
            )
        )
    }

    @Test
    fun selectedSettingsPreserveExplicitEnabledValue() {
        assertEquals(
            true,
            ChatTipsRestorePolicy.restoredValue(
                settingsSelected = true,
                settings = mapOf("show_chat_tips" to true)
            )
        )
    }

    @Test
    fun missingChatTipPreferenceDoesNotPublishAValue() {
        assertNull(
            ChatTipsRestorePolicy.restoredValue(
                settingsSelected = true,
                settings = emptyMap()
            )
        )
    }
}
