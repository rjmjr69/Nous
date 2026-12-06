package com.aetherai.app

import com.aetherai.app.data.NousAssistantPersona
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NousAssistantPersonaTest {

    @Test
    fun normalizesWakePhraseBeforeCallCommand() {
        val (cleaned, triggered) = NousAssistantPersona.normalizeWakePhrase("Nous, can you call my mom?", "NOUS")
        assertTrue(triggered)
        assertEquals("can you call my mom?", cleaned)

        val (plain, notTriggered) = NousAssistantPersona.normalizeWakePhrase("What time is it?", "NOUS")
        assertFalse(notTriggered)
        assertEquals("What time is it?", plain)
    }

    @Test
    fun defaultsToAustralianVoiceProfileAndResolvesProfiles() {
        val defaultProfile = NousAssistantPersona.profileForId("unknown_id")
        assertEquals("au_natural", defaultProfile.id)
        assertEquals("en-AU", defaultProfile.localeTag)

        val deep = NousAssistantPersona.profileForId("deep_baritone")
        assertEquals("US Deep Baritone", deep.label)
        assertTrue(deep.pitch < 1.0f)

        val prompt = NousAssistantPersona.buildPersonaPromptRule("NOUS", defaultProfile.label)
        assertTrue(prompt.contains("NOUS"))
        assertTrue(prompt.contains("Australian"))
    }
}
