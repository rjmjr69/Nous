package com.aetherai.app.data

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
