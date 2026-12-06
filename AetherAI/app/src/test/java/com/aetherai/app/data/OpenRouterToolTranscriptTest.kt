package com.aetherai.app.data

import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class OpenRouterToolTranscriptTest {
    @Test fun assistantAndToolMessagesUseExpectedRoles() {
        val args = JSONObject().put("query", "NOUS").toString()
        val call = ProviderToolCall("call_123", "nous.web_search", args)
        val assistant = OpenRouterToolTranscript.assistantToolCallMessage("Searching", listOf(call))
        val result = OpenRouterToolTranscript.toolResultMessage("call_123", "nous.web_search", "ok")
        assertEquals("assistant", assistant.getString("role"))
        assertEquals("call_123", assistant.getJSONArray("tool_calls").getJSONObject(0).getString("id"))
        assertEquals("tool", result.getString("role"))
        assertEquals("call_123", result.getString("tool_call_id"))
    }

    @Test fun historyWindowDropsOrphanLeadingToolResults() {
        val history = listOf(
            ChatMessage(text="old", fromUser=true),
            ChatMessage(text="result", fromUser=false, protocolRole="tool", toolCallId="c1", toolName="nous.web_search"),
            ChatMessage(text="next", fromUser=true)
        )
        val window = OpenRouterToolTranscript.completeHistoryWindow(history, 2)
        assertEquals(1, window.size)
        assertEquals("next", window.single().text)
    }

    @Test fun loopLimitsAreBounded() {
        assertTrue(OpenRouterToolTranscript.canContinue(0,0))
        assertTrue(OpenRouterToolTranscript.canContinue(1,3))
        assertFalse(OpenRouterToolTranscript.canContinue(2,0))
        assertFalse(OpenRouterToolTranscript.canContinue(1,4))
    }

    @Test(expected=IllegalArgumentException::class)
    fun rejectsOversizedToolResults() {
        OpenRouterToolTranscript.toolResultMessage("c1","nous.web_search","x".repeat(OpenRouterToolTranscript.MAX_RESULT_CHARS+1))
    }

    @Test fun assistantToolCallMessagePreservesReasoningBlocks() {
        val call = ProviderToolCall("call_reasoning", "nous.web_search", """{"query":"NOUS"}""")
        val details = """[{"type":"reasoning.encrypted","data":"ciphertext","id":"r1","format":"anthropic-claude-v1"}]"""
        val assistant = OpenRouterToolTranscript.assistantToolCallMessage(
            "Searching", listOf(call), "reasoning text", details
        )
        assertEquals("reasoning text", assistant.getString("reasoning"))
        assertEquals("ciphertext", assistant.getJSONArray("reasoning_details").getJSONObject(0).getString("data"))
    }



}
