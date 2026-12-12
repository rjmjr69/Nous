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
                committedPreferenceValue = true
            )
        )
    }

    @Test
    fun selectedSettingsPublishTheFinalCommittedDisabledValue() {
        // The workspace preference copy may differ from the top-level settings
        // copy. The caller supplies the value read after all restore writes.
        assertEquals(
            false,
            ChatTipsRestorePolicy.restoredValue(
                settingsSelected = true,
                committedPreferenceValue = false
            )
        )
    }

    @Test
    fun selectedSettingsPublishTheFinalCommittedEnabledValue() {
        assertEquals(
            true,
            ChatTipsRestorePolicy.restoredValue(
                settingsSelected = true,
                committedPreferenceValue = true
            )
        )
    }
}
