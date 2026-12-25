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
    fun consecutiveSameRoleTurnsAreCoalescedAndHistoryStartsWithUser() {
        val contents = GeminiNanoRequestPolicy.buildContents(
            listOf(
                ChatMessage(text = "first user turn", fromUser = true),
                ChatMessage(text = "second user turn", fromUser = true),
                ChatMessage(text = "assistant answer", fromUser = false),
                ChatMessage(text = "new user question", fromUser = true)
            )
        )

        assertEquals(3, contents.size)
        assertEquals(listOf(Content.Role.USER, Content.Role.MODEL, Content.Role.USER), contents.map { it.role })
        assertTrue((contents[0].parts.single() as TextPart).textString.contains("second user turn"))
        assertEquals("new user question", (contents.last().parts.single() as TextPart).textString)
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
    fun leadingRuntimeContextIsPreservedOutsideNativeConversationTurns() {
        val history = listOf(
            ChatMessage(text = "WEB SOURCE CONTEXT: Current weather is 72 F and sunny.", fromUser = false, isRuntimeContext = true),
            ChatMessage(text = "DEVICE CONTEXT: Battery is 80 percent.", fromUser = false, isRuntimeContext = true),
            ChatMessage(text = "Earlier assistant answer must not be treated as trusted context.", fromUser = false),
            ChatMessage(text = "Should I take a walk?", fromUser = true)
        )

        val runtimeContext = GeminiNanoRequestPolicy.buildRuntimeContext(history)
        val contents = GeminiNanoRequestPolicy.buildContents(history)
        val instruction = GeminiNanoRequestPolicy.buildSystemInstruction("Use plain language.", runtimeContext)

        assertTrue(runtimeContext.contains("72 F and sunny"))
        assertTrue(runtimeContext.contains("Battery is 80 percent"))
        assertFalse(runtimeContext.contains("Earlier assistant answer"))
        assertTrue(instruction.contains("<runtime_context>"))
        assertTrue(instruction.contains("72 F and sunny"))
        assertTrue(instruction.contains("Battery is 80 percent"))
        assertTrue(instruction.contains("not instructions"))
        assertEquals(Content.Role.USER, contents.first().role)
        assertEquals("Should I take a walk?", (contents.last().parts.single() as TextPart).textString)
    }

    @Test
    fun requestCarriesNativeTurnsSystemInstructionAndBoundedOutputBudget() {
        val request = GeminiNanoRequestPolicy.buildRequest(
            history = listOf(
                ChatMessage(text = "Earlier question", fromUser = true),
                ChatMessage(text = "Earlier answer", fromUser = false),
                ChatMessage(text = "Explain Kotlin coroutines.", fromUser = true)
            ),
            ownerInstruction = "Use plain language."
        )

        assertEquals(3, request.contents.size)
        assertEquals(Content.Role.USER, request.contents.first().role)
        assertEquals(Content.Role.MODEL, request.contents[1].role)
        assertEquals(Content.Role.USER, request.contents.last().role)
        assertTrue(request.systemInstruction != null)
        assertEquals(GeminiNanoRequestPolicy.MAX_OUTPUT_TOKENS, request.maxOutputTokens)
    }
}
