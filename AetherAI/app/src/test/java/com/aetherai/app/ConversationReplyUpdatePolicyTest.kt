package com.aetherai.app

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ConversationReplyUpdatePolicyTest {
    @Test
    fun acceptsUpdatesOnlyForTheConversationThatStartedTheRequest() {
        assertTrue(shouldApplyConversationReplyUpdate("conversation-a", "conversation-a"))
        assertFalse(shouldApplyConversationReplyUpdate("conversation-a", "conversation-b"))
        assertFalse(shouldApplyConversationReplyUpdate("", "conversation-a"))
        assertFalse(shouldApplyConversationReplyUpdate("conversation-a", ""))
    }
}
