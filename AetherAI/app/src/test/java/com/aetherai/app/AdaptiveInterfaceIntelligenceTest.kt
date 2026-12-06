package com.aetherai.app

import android.content.Context
import com.aetherai.app.data.AdaptiveInterfaceIntelligence
import com.aetherai.app.data.OwnerPresentationMode
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class AdaptiveInterfaceIntelligenceTest {
    private val context: Context get() = RuntimeEnvironment.getApplication()

    @Test fun frequentVoiceUsageGetsHigherPriorityInSuggestion() {
        val usage = AdaptiveInterfaceIntelligence.Snapshot(20, 12, 6, 1, 0, 0)
        assertEquals(24, AdaptiveInterfaceIntelligence.quickActionScore("voice", usage))
        assertEquals(0, AdaptiveInterfaceIntelligence.quickActionScore("research", usage))
    }

    @Test fun frequentImageUsageGetsHigherPriorityInSuggestion() {
        val usage = AdaptiveInterfaceIntelligence.Snapshot(10, 6, 0, 0, 0, 3)
        assertEquals(12, AdaptiveInterfaceIntelligence.quickActionScore("image", usage))
        assertEquals(0, AdaptiveInterfaceIntelligence.quickActionScore("code", usage))
    }

    @Test fun unknownActionHasNoPriority() {
        val usage = AdaptiveInterfaceIntelligence.Snapshot(10, 8, 2, 2, 1, 1)
        assertEquals(0, AdaptiveInterfaceIntelligence.quickActionScore("unknown", usage))
    }

    @Test fun presentationModeDefaultsToNeutralAndChangesOnlyAfterOwnerSelection() {
        AdaptiveInterfaceIntelligence.clearLearning(context)
        assertEquals(OwnerPresentationMode.BALANCED, AdaptiveInterfaceIntelligence.presentationMode(context))
        assertTrue(AdaptiveInterfaceIntelligence.setPresentationMode(context, OwnerPresentationMode.CALM))
        assertEquals(OwnerPresentationMode.CALM, AdaptiveInterfaceIntelligence.presentationMode(context))
    }

    @Test fun disablingLearningStopsRecordingAndSuggestions() {
        AdaptiveInterfaceIntelligence.clearLearning(context)
        assertTrue(AdaptiveInterfaceIntelligence.setLearningEnabled(context, false))
        AdaptiveInterfaceIntelligence.record(context, AdaptiveInterfaceIntelligence.VOICE_USED)
        assertEquals(0, AdaptiveInterfaceIntelligence.snapshot(context).totalEvents)
        assertEquals(listOf("chat", "voice"), AdaptiveInterfaceIntelligence.suggestedQuickActions(context, listOf("chat", "voice")))
        assertNull(AdaptiveInterfaceIntelligence.recommendation(context))
        AdaptiveInterfaceIntelligence.setLearningEnabled(context, true)
    }

    @Test fun recommendationNeverClaimsLayoutWasAlreadyChanged() {
        AdaptiveInterfaceIntelligence.clearLearning(context)
        AdaptiveInterfaceIntelligence.setLearningEnabled(context, true)
        repeat(8) { AdaptiveInterfaceIntelligence.record(context, AdaptiveInterfaceIntelligence.VOICE_USED) }
        val text = AdaptiveInterfaceIntelligence.recommendation(context)!!
        assertTrue(text.startsWith("Suggestion:"))
        assertTrue(text.contains("No layout change has been applied"))
        assertFalse(text.contains("has moved"))
    }
}
