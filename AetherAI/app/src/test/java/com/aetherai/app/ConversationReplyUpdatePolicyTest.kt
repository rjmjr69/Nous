package com.aetherai.app

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ConversationReplyUpdatePolicyTest {
    @Test
    fun acceptsUpdatesOnlyForTheConversationAndAttemptThatStartedTheRequest() {
        assertTrue(shouldApplyConversationReplyUpdate("conversation-a", "conversation-a", 1L, 1L))
        assertFalse(shouldApplyConversationReplyUpdate("conversation-a", "conversation-b", 1L, 1L))
        assertFalse(shouldApplyConversationReplyUpdate("conversation-a", "conversation-a", 1L, 2L))
        assertFalse(shouldApplyConversationReplyUpdate("conversation-a", "conversation-a", 2L, 1L))
        assertFalse(shouldApplyConversationReplyUpdate("", "conversation-a", 1L, 1L))
        assertFalse(shouldApplyConversationReplyUpdate("conversation-a", "", 1L, 1L))
        assertFalse(shouldApplyConversationReplyUpdate("conversation-a", "conversation-a", 1L, null))
        assertFalse(shouldApplyConversationReplyUpdate("conversation-a", "conversation-a", 0L, 0L))
    }

    @Test
    fun localCapabilityInventoryRegenerationMustRemainLocal() {
        assertTrue(shouldRegenerateLocalInventory("NOUS Local Capability Inventory", "local-capability-inventory"))
        assertFalse(shouldRegenerateLocalInventory("OpenRouter", "local-capability-inventory"))
        assertFalse(shouldRegenerateLocalInventory("NOUS Local Capability Inventory", "gpt-4.1"))
        assertFalse(shouldRegenerateLocalInventory(null, null))
    }

    @Test
    fun resumedAttemptEvidenceRetainsEarlierAndCurrentContextWithBoundedTruncation() {
        val combined = combineAttemptEvidence("Earlier source A", "New source B", 200)
        assertTrue(combined.contains("Earlier source A"))
        assertTrue(combined.contains("[Continuation attempt]"))
        assertTrue(combined.contains("New source B"))

        val bounded = combineAttemptEvidence("old".repeat(100), "new".repeat(100), 80)
        assertTrue(bounded.length <= 80)
        assertTrue(bounded.startsWith("…[earlier provenance truncated]"))
        assertTrue(bounded.contains("new"))
    }
}
