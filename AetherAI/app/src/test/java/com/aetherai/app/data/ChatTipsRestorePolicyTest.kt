package com.aetherai.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ChatTipsRestorePolicyTest {
    @Test
    fun excludedSettingsDoNotPublishChatTipValue() {
        assertNull(ChatTipsRestorePolicy.restoredValue(false, true))
    }

    @Test
    fun selectedSettingsPublishTheFinalCommittedDisabledValue() {
        assertEquals(false, ChatTipsRestorePolicy.restoredValue(true, false))
    }

    @Test
    fun selectedSettingsPublishTheFinalCommittedEnabledValue() {
        assertEquals(true, ChatTipsRestorePolicy.restoredValue(true, true))
    }

    @Test
    fun missingOrMalformedRestoredPreferenceNormalizesToDisabled() {
        assertEquals(false, ChatTipsRestorePolicy.restoredValue(true, null))
        assertEquals(false, ChatTipsRestorePolicy.restoredValue(true, "not-a-boolean"))
        assertEquals(false, ChatTipsRestorePolicy.restoredValue(true, 1))
    }

    @Test
    fun exportFallbackIsDisabledForMissingOrMalformedPreference() {
        assertEquals(false, ChatTipsRestorePolicy.exportValue(null))
        assertEquals(false, ChatTipsRestorePolicy.exportValue("not-a-boolean"))
    }

    @Test
    fun exportPreservesValidBooleanPreference() {
        assertEquals(false, ChatTipsRestorePolicy.exportValue(false))
        assertEquals(true, ChatTipsRestorePolicy.exportValue(true))
    }
}
