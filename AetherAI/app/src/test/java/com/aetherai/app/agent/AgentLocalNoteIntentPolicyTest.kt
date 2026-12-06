package com.aetherai.app.agent

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AgentLocalNoteIntentPolicyTest {
    @Test fun recognizesExplicitNoteCreationAndRememberRequests() {
        assertTrue(AgentLocalNoteIntentPolicy.isExplicitNoteRequest("Please make a note that the car service is due Friday."))
        assertTrue(AgentLocalNoteIntentPolicy.isExplicitNoteRequest("Write this down for me: call the pharmacy."))
        assertTrue(AgentLocalNoteIntentPolicy.isExplicitNoteRequest("Please remember my appointment is at 3."))
        assertTrue(AgentLocalNoteIntentPolicy.isExplicitNoteRequest("Save this as a note: renew registration."))
    }

    @Test fun doesNotAdvertiseNoteToolForOrdinaryOrNegativeRequests() {
        assertFalse(AgentLocalNoteIntentPolicy.isExplicitNoteRequest("What is the weather tomorrow?"))
        assertFalse(AgentLocalNoteIntentPolicy.isExplicitNoteRequest("I do not want you to remember this."))
        assertFalse(AgentLocalNoteIntentPolicy.isExplicitNoteRequest("Never make a note of this."))
        assertFalse(AgentLocalNoteIntentPolicy.isExplicitNoteRequest("x".repeat(4_001)))
    }
}
