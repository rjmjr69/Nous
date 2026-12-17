package com.aetherai.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GeminiNanoRequestPolicyTest {
    @Test
    fun conversationUsesExplicitRolesAndDropsToolTranscripts() {
        val history = listOf(
            ChatMessage(text = "What time is it?", fromUser = true),
            ChatMessage(text = "I cannot read the clock.", fromUser = false),
            ChatMessage(
                text = "tool output must not be replayed",
                fromUser = true,
                protocolRole = "tool",
                toolCallId = "call-1"
            )
        )

        val conversation = GeminiNanoRequestPolicy.buildConversationText(history)

        assertTrue(conversation.startsWith("User: What time is it?"))
        assertTrue(conversation.contains("\nAssistant: I cannot read the clock."))
        assertFalse(conversation.contains("tool output must not be replayed"))
    }

    @Test
    fun historyBudgetDropsOldestTurnsAndKeepsNewestUserTurn() {
        val history = (0 until 10).map { index ->
            ChatMessage(text = "turn-$index " + "x".repeat(1_500), fromUser = index % 2 == 0)
        }

        val conversation = GeminiNanoRequestPolicy.buildConversationText(history)

        assertTrue(conversation.length <= GeminiNanoRequestPolicy.MAX_HISTORY_CHARS)
        assertTrue(conversation.contains("turn-9"))
        assertFalse(conversation.contains("turn-0"))
    }

    @Test
    fun systemInstructionIsSeparateAndOwnerTextIsBounded() {
        val instruction = GeminiNanoRequestPolicy.buildSystemInstruction("owner-rule ".repeat(500))

        assertTrue(instruction.startsWith("You are NOUS"))
        assertTrue(instruction.contains("Owner preferences:"))
        assertTrue(instruction.length < 1_200)
    }

    @Test
    fun requestCarriesSystemInstructionAndBoundedOutputBudget() {
        val request = GeminiNanoRequestPolicy.buildRequest(
            history = listOf(ChatMessage(text = "Explain Kotlin coroutines.", fromUser = true)),
            ownerInstruction = "Use plain language."
        )

        assertEquals(1, request.contents.size)
        assertTrue(request.systemInstruction != null)
        assertEquals(GeminiNanoRequestPolicy.MAX_OUTPUT_TOKENS, request.maxOutputTokens)
    }
}
