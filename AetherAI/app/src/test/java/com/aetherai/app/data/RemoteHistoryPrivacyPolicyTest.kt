package com.aetherai.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RemoteHistoryPrivacyPolicyTest {
    @Test
    fun localSmsResultsRemainVisibleLocallyButAreExcludedFromRemoteHistory() {
        val userRequest = ChatMessage(text = "Read my recent messages", fromUser = true)
        val localSmsResult = ChatMessage(
            text = "SMS Inbox:\\n• +15551234567: private message body",
            fromUser = false,
            modelId = "sms"
        )
        val ordinaryAssistantReply = ChatMessage(
            text = "I can help with that.",
            fromUser = false,
            modelId = "gemini"
        )

        val visibleConversation = listOf(userRequest, localSmsResult, ordinaryAssistantReply)
        val remoteHistory = RemoteHistoryPrivacyPolicy.buildRequestHistory(
            messages = visibleConversation,
            streamMessageId = null,
            hasRemoteRoute = true
        )

        assertEquals(3, visibleConversation.size)
        assertTrue(visibleConversation.any { it.text.contains("private message body") })
        assertEquals(listOf(userRequest, ordinaryAssistantReply), remoteHistory)
        assertFalse(remoteHistory.any { it.text.contains("private message body") })
    }

    @Test
    fun localOnlyRouteRetainsSmsResultForOnDeviceFollowUp() {
        val userRequest = ChatMessage(text = "What did that text say?", fromUser = true)
        val localSmsResult = ChatMessage(text = "private body", fromUser = false, modelId = "sms")

        val localHistory = RemoteHistoryPrivacyPolicy.buildRequestHistory(
            messages = listOf(userRequest, localSmsResult),
            streamMessageId = null,
            hasRemoteRoute = false
        )

        assertEquals(listOf(userRequest, localSmsResult), localHistory)
    }

    @Test
    fun requestProjectionExcludesStreamMessageAndKeepsOnlyLastSixteenBeforePrivacyFilter() {
        val messages = (1..18).map { ChatMessage(text = "message-$it", fromUser = true) } +
            ChatMessage(text = "streaming", fromUser = false, id = "stream")
        val history = RemoteHistoryPrivacyPolicy.buildRequestHistory(
            messages = messages,
            streamMessageId = "stream",
            hasRemoteRoute = false
        )

        assertEquals(16, history.size)
        assertEquals("message-3", history.first().text)
        assertEquals("message-18", history.last().text)
        assertTrue(history.none { it.id == "stream" })
    }

    @Test
    fun filteringIsCaseInsensitiveAndPreservesUserRequestsAndOrder() {
        val first = ChatMessage(text = "Read my texts", fromUser = true)
        val privateResult = ChatMessage(text = "private body", fromUser = false, modelId = " SMS ")
        val second = ChatMessage(text = "What else can you do?", fromUser = true)
        val normalResult = ChatMessage(text = "I can help.", fromUser = false, modelId = "local-tool")

        assertEquals(
            listOf(first, second, normalResult),
            RemoteHistoryPrivacyPolicy.buildRequestHistory(
                listOf(first, privateResult, second, normalResult),
                streamMessageId = null,
                hasRemoteRoute = true
            )
        )
    }

    @Test
    fun unrelatedAssistantMessagesAreNotFiltered() {
        val messages = listOf(
            ChatMessage(text = "Local device status", fromUser = false, modelId = "system-status"),
            ChatMessage(text = "Regular response", fromUser = false, modelId = "gemini")
        )

        assertEquals(
            messages,
            RemoteHistoryPrivacyPolicy.buildRequestHistory(messages, null, hasRemoteRoute = true)
        )
    }

    @Test
    fun onDeviceProvidersAreNotClassifiedAsRemote() {
        assertFalse(RemoteHistoryPrivacyPolicy.hasRemoteRoute(listOf("local_device", "gemini_nano")))
        assertTrue(RemoteHistoryPrivacyPolicy.hasRemoteRoute(listOf("local_device", "gemini")))
    }
}
