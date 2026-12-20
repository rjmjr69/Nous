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

    @Test
    fun localCapabilityInventoryRegenerationMustRemainLocal() {
        assertTrue(shouldRegenerateLocalInventory("NOUS Local Capability Inventory", "local-capability-inventory"))
        assertFalse(shouldRegenerateLocalInventory("OpenRouter", "local-capability-inventory"))
        assertFalse(shouldRegenerateLocalInventory("NOUS Local Capability Inventory", "gpt-4.1"))
        assertFalse(shouldRegenerateLocalInventory(null, null))
    }
}
