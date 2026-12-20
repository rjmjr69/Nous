package com.aetherai.app

import com.aetherai.app.data.ChatMessage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ChatProvenanceExportTest {
    @Test
    fun copiedConversationMetadataSurvivesEncryptedStoreSerializationBoundary() {
        val original = ChatMessage(
            text = "Found three sources and used the registered search tool.",
            fromUser = false,
            providerName = "OpenRouter",
            modelId = "example-free-model",
            actualProviderName = "OpenRouter",
            actualModelId = "example-free-model",
            requestId = "req-test-123",
            routingModeLabel = "Free Only",
            plannedRouteOrder = "openrouter:example-free-model",
            eligibleRouteCount = 1,
            routeExecutionTrace = "openrouter:example-free-model succeeded",
            sourceContextSummary = "Sources:\\n[1] Example documentation — https://example.org/docs",
            toolExecutionTrace = "nous.web_search: SUCCEEDED — Returned bounded search results.",
            toolProposalTrace = "nous.web_search [callId=call-1]"
        )

        val restored = loadMessages(serializeMessages(listOf(original))).single()

        assertEquals(original.sourceContextSummary, restored.sourceContextSummary)
        assertEquals(original.toolExecutionTrace, restored.toolExecutionTrace)
        assertEquals(original.toolProposalTrace, restored.toolProposalTrace)
        assertEquals(original.requestId, restored.requestId)
        assertEquals(original.routeExecutionTrace, restored.routeExecutionTrace)
    }

    @Test
    fun capabilityInventoryQuestionsStayOutOfWebSearchIntent() {
        assertTrue(isNousToolInventoryQuestion("What tools does NOUS possess?"))
        assertTrue(isNousToolInventoryQuestion("What tools NOUS possess"))
        assertTrue(isNousToolInventoryQuestion("List the available NOUS capabilities"))
        assertTrue(isNousToolInventoryQuestion("What tools do you have?"))
        assertTrue(isNousToolInventoryQuestion("What tools do you have in NOUS?"))
        assertFalse(isNousToolInventoryQuestion("What tools do you use for woodworking?"))
        assertFalse(isNousToolInventoryQuestion("What tools do you have for my car?"))
        assertFalse(isNousToolInventoryQuestion("Find the best toolbox tools for a mechanic"))
        assertFalse(isNousToolInventoryQuestion("Search DuckDuckGo for Kotlin documentation"))
    }
}
