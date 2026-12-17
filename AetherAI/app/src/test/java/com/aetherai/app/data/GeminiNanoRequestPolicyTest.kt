package com.aetherai.app.data

import com.google.mlkit.genai.prompt.Content
import com.google.mlkit.genai.prompt.TextPart
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GeminiNanoRequestPolicyTest {
    @Test
    fun conversationUsesNativeUserAndModelRolesAndDropsToolTranscripts() {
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

        val contents = GeminiNanoRequestPolicy.buildContents(history)

        assertEquals(2, contents.size)
        assertEquals(Content.Role.USER, contents[0].role)
        assertEquals("What time is it?", (contents[0].parts.single() as TextPart).textString)
        assertEquals(Content.Role.MODEL, contents[1].role)
        assertEquals("I cannot read the clock.", (contents[1].parts.single() as TextPart).textString)
        assertFalse(contents.any { item ->
            item.parts.filterIsInstance<TextPart>().any { it.textString.contains("tool output") }
        })
    }

    @Test
    fun historyBudgetDropsOldestTurnsAndKeepsNewestUserTurn() {
        val history = (0 until 10).map { index ->
            ChatMessage(text = "turn-$index " + "x".repeat(1_500), fromUser = index % 2 == 0)
        }

        val contents = GeminiNanoRequestPolicy.buildContents(history)
        val allText = contents.flatMap { it.parts.filterIsInstance<TextPart>() }
            .joinToString("\n") { it.textString }

        assertTrue(allText.length <= GeminiNanoRequestPolicy.MAX_HISTORY_CHARS)
        assertTrue(allText.contains("turn-9"))
        assertFalse(allText.contains("turn-0"))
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
