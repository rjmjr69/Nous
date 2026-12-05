#!/usr/bin/env python3
"""Build243: owner-selected adaptive presentation and truthful activity projection."""
from pathlib import Path
import sys

root = Path(sys.argv[1]).resolve()
app = root / "app"
gradle = app / "build.gradle.kts"
adaptive = app / "src/main/java/com/aetherai/app/data/AdaptiveInterfaceIntelligence.kt"
adaptive_test = app / "src/test/java/com/aetherai/app/AdaptiveInterfaceIntelligenceTest.kt"
agent_dir = app / "src/main/java/com/aetherai/app/agent"
agent_test_dir = app / "src/test/java/com/aetherai/app/agent"

for p in (gradle, adaptive, adaptive_test, agent_dir, agent_test_dir):
    if not p.exists():
        raise SystemExit(f"Build243 required path missing: {p}")

build = gradle.read_text()
if 'versionCode = 243' in build and 'versionName = "1.10.197"' in build:
    print("Build243 version already applied.")
else:
    if 'versionCode = 242' not in build or 'versionName = "1.10.196"' not in build:
        raise SystemExit("Build243 requires verified Build242 source (1.10.196 / 242).")
    build = build.replace('versionCode = 242', 'versionCode = 243', 1)
    build = build.replace('versionName = "1.10.196"', 'versionName = "1.10.197"', 1)
    gradle.write_text(build)

adaptive.write_text(r'''package com.aetherai.app.data

import android.content.Context

/** Owner-selected presentation modes. These are presentation preferences, never permission signals. */
enum class OwnerPresentationMode { BALANCED, CALM, FOCUSED, ENERGETIC, CREATIVE, QUIET }

/** Private, on-device aggregate usage learning for adaptive UI. */
object AdaptiveInterfaceIntelligence {
    const val MESSAGE_SENT = "message_sent"
    const val VOICE_USED = "voice_used"
    const val TOOLS_OPENED = "tools_opened"
    const val ATTACHMENT_ADDED = "attachment_added"
    const val IMAGE_GENERATED = "image_generated"

    private const val PREFS = "nous_adaptive_interface"
    private const val TOTAL = "total_events"
    private const val PRESENTATION_MODE = "owner_presentation_mode"
    private const val LEARNING_ENABLED = "owner_learning_enabled"

    data class Snapshot(
        val totalEvents: Int,
        val messages: Int,
        val voice: Int,
        val tools: Int,
        val attachments: Int,
        val images: Int
    )

    fun record(context: Context, action: String) {
        if (action !in setOf(MESSAGE_SENT, VOICE_USED, TOOLS_OPENED, ATTACHMENT_ADDED, IMAGE_GENERATED)) return
        val prefs = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        if (!prefs.getBoolean(LEARNING_ENABLED, true)) return
        prefs.edit()
            .putInt(action, (prefs.getInt(action, 0) + 1).coerceAtMost(10_000))
            .putInt(TOTAL, (prefs.getInt(TOTAL, 0) + 1).coerceAtMost(50_000))
            .apply()
    }

    fun snapshot(context: Context): Snapshot {
        val prefs = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        return Snapshot(
            prefs.getInt(TOTAL, 0), prefs.getInt(MESSAGE_SENT, 0), prefs.getInt(VOICE_USED, 0),
            prefs.getInt(TOOLS_OPENED, 0), prefs.getInt(ATTACHMENT_ADDED, 0), prefs.getInt(IMAGE_GENERATED, 0)
        )
    }

    /** The default is neutral; mood or emotional state is never inferred from behavior. */
    fun presentationMode(context: Context): OwnerPresentationMode {
        val stored = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(PRESENTATION_MODE, OwnerPresentationMode.BALANCED.name)
        return runCatching { OwnerPresentationMode.valueOf(stored ?: OwnerPresentationMode.BALANCED.name) }
            .getOrDefault(OwnerPresentationMode.BALANCED)
    }

    /** Only an explicit owner choice can change the current presentation mode. */
    fun setPresentationMode(context: Context, mode: OwnerPresentationMode): Boolean =
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putString(PRESENTATION_MODE, mode.name).commit()

    fun isLearningEnabled(context: Context): Boolean =
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getBoolean(LEARNING_ENABLED, true)

    fun setLearningEnabled(context: Context, enabled: Boolean): Boolean =
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putBoolean(LEARNING_ENABLED, enabled).commit()

    fun quickActionScore(id: String, snapshot: Snapshot): Int = when (id) {
        "voice" -> snapshot.voice * 4
        "tools" -> snapshot.tools * 3
        "attachments" -> snapshot.attachments * 3
        "image" -> snapshot.images * 4
        else -> 0
    }

    /** Preview-only ordering. Callers must show it as a suggestion; it is not an applied UI change. */
    fun suggestedQuickActions(context: Context, ids: List<String>): List<String> {
        if (!isLearningEnabled(context)) return ids.toList()
        val current = snapshot(context)
        return ids.withIndex()
            .sortedWith(compareByDescending<IndexedValue<String>> { quickActionScore(it.value, current) }.thenBy { it.index })
            .map { it.value }
    }

    @Deprecated("Use suggestedQuickActions and require an explicit owner choice before applying it.")
    fun orderedQuickActions(context: Context, ids: List<String>): List<String> = suggestedQuickActions(context, ids)

    fun buildContextBlock(context: Context): String? {
        if (!isLearningEnabled(context)) return null
        val current = snapshot(context)
        if (current.totalEvents < 5) return null
        val usage = listOf(
            "voice: ${current.voice}", "phone tools: ${current.tools}",
            "attachments: ${current.attachments}", "image generation: ${current.images}"
        ).joinToString(", ")
        return "ADAPTIVE INTERFACE LEARNING (private local aggregate counts only): Observed actions: $usage; messages sent: ${current.messages}. You may suggest a relevant shortcut improvement, explain the observed basis, and ask the owner. Do not claim that the interface has changed. A suggestion never grants permissions, changes provider eligibility, or approves an action."
    }

    /** Accurate suggestion text; it never claims an unperformed layout change. */
    fun recommendation(context: Context): String? {
        if (!isLearningEnabled(context)) return null
        val current = snapshot(context)
        if (current.totalEvents < 8) return null
        val suggestion = when {
            current.voice >= 3 && current.voice >= current.tools && current.voice >= current.attachments -> "voice"
            current.tools >= 3 && current.tools >= current.attachments -> "phone tools"
            current.attachments >= 3 -> "attachments"
            current.images >= 2 -> "image generation"
            else -> return null
        }
        return "Suggestion: you use $suggestion frequently. Would you like to make it easier to reach? No layout change has been applied."
    }

    fun clearLearning(context: Context) {
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().clear().apply()
    }
}
''')

adaptive_test.write_text(r'''package com.aetherai.app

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
''')

(agent_dir / "AgentActivityPresentation.kt").write_text(r'''package com.aetherai.app.agent

/** A truthful, presentation-only projection of app-owned durable job state. */
data class AgentActivityPresentation(
    val title: String,
    val explanation: String,
    val requiresOwner: Boolean,
    val terminal: Boolean
)

object AgentActivityPresentationFactory {
    fun from(status: AgentJobStatus, recordedSummary: String): AgentActivityPresentation {
        val explanation = recordedSummary.trim().take(500).ifBlank {
            "No additional activity detail was recorded."
        }
        return when (status) {
            AgentJobStatus.QUEUED -> AgentActivityPresentation("Queued", explanation, false, false)
            AgentJobStatus.SCHEDULED -> AgentActivityPresentation("Scheduled", explanation, false, false)
            AgentJobStatus.WAITING_FOR_OWNER -> AgentActivityPresentation("Waiting for you", explanation, true, false)
            AgentJobStatus.READY_FOR_OWNER -> AgentActivityPresentation("Ready for your review", explanation, true, false)
            AgentJobStatus.RUNNING -> AgentActivityPresentation("Working", explanation, false, false)
            AgentJobStatus.PAUSED -> AgentActivityPresentation("Paused", explanation, true, false)
            AgentJobStatus.NEEDS_REVIEW -> AgentActivityPresentation("Review required", explanation, true, false)
            AgentJobStatus.COMPLETED -> AgentActivityPresentation("Completed", explanation, false, true)
            AgentJobStatus.PARTIALLY_COMPLETED -> AgentActivityPresentation("Partially completed", explanation, true, true)
            AgentJobStatus.FAILED -> AgentActivityPresentation("Could not complete", explanation, true, true)
            AgentJobStatus.CANCELLED -> AgentActivityPresentation("Cancelled", explanation, false, true)
        }
    }
}
''')

(agent_test_dir / "AgentActivityPresentationTest.kt").write_text(r'''package com.aetherai.app.agent

import org.junit.Assert.*
import org.junit.Test

class AgentActivityPresentationTest {
    @Test fun runningStateUsesRecordedDetailAndDoesNotInventProgress() {
        val view = AgentActivityPresentationFactory.from(AgentJobStatus.RUNNING, "Searching the approved source list.")
        assertEquals("Working", view.title)
        assertEquals("Searching the approved source list.", view.explanation)
        assertFalse(view.requiresOwner)
        assertFalse(view.terminal)
    }

    @Test fun waitingAndReviewStatesClearlyRequireOwner() {
        assertTrue(AgentActivityPresentationFactory.from(AgentJobStatus.WAITING_FOR_OWNER, "Owner session inactive.").requiresOwner)
        assertTrue(AgentActivityPresentationFactory.from(AgentJobStatus.NEEDS_REVIEW, "Interrupted by restart.").requiresOwner)
    }

    @Test fun completionIsTerminalAndUsesOnlyRecordedSummary() {
        val view = AgentActivityPresentationFactory.from(AgentJobStatus.COMPLETED, "Verified read-only result saved.")
        assertEquals("Completed", view.title)
        assertTrue(view.terminal)
        assertEquals("Verified read-only result saved.", view.explanation)
    }

    @Test fun missingSummaryDoesNotInventAnAction() {
        val view = AgentActivityPresentationFactory.from(AgentJobStatus.RUNNING, "  ")
        assertEquals("No additional activity detail was recorded.", view.explanation)
    }

    @Test fun summaryIsBounded() {
        val view = AgentActivityPresentationFactory.from(AgentJobStatus.FAILED, "x".repeat(700))
        assertEquals(500, view.explanation.length)
    }
}
''')

print("Build243 owner-controlled presentation preferences and truthful activity projection applied.")
