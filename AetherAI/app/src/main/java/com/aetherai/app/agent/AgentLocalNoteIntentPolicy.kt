package com.aetherai.app.agent

import java.util.Locale

/** Conservative intent gate for advertising the one owner-approved local note action in chat. */
object AgentLocalNoteIntentPolicy {
    private val explicitPatterns = listOf(
        Regex("""\b(?:make|create|write|save|add|keep)\s+(?:(?:me|a|the|this|that|private)\s+){0,3}note\b"""),
        Regex("""\b(?:jot\s+down|write\s+(?:this|that)\s+down|write\s+down|note\s+(?:this|that)\s+down|make\s+a\s+note\s+of|take\s+a\s+note|remember\s+(?:this|that|my)|please\s+remember)\b"""),
        Regex("""\b(?:save|store|keep)\s+(?:this|that|it|the\s+following)\s+(?:as\s+)?(?:a\s+)?(?:private\s+)?note\b""")
    )
    private val negativePattern = Regex("""\b(?:don't|do\s+not|never|stop)\s+(?:(?:want|need|wish)\s+(?:you\s+to\s+)?)?(?:make|create|write|save|add|keep|remember|note)\b""")

    fun trustedTaskIntent(userText: String?, fallbackTitle: String): String {
        val candidate = userText?.trim().orEmpty()
        return if (isExplicitNoteRequest(candidate)) {
            candidate
        } else {
            "Create a private NOUS note titled: ${fallbackTitle.trim().take(OwnerLocalNoteStore.MAX_TITLE_CHARS)}"
        }
    }

    fun isExplicitNoteRequest(userText: String): Boolean {
        if (userText.isBlank() || userText.length > 4_000) return false
        val normalized = userText.lowercase(Locale.US)
        if (negativePattern.containsMatchIn(normalized)) return false
        return explicitPatterns.any { it.containsMatchIn(normalized) }
    }
}
