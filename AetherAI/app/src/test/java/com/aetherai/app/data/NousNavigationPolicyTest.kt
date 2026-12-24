package com.aetherai.app.data

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NousNavigationPolicyTest {
    @Test
    fun agentsIsARecognizedSecondaryDestination() {
        assertTrue(NousNavigationPolicy.isKnownDestination("Agents"))
        assertTrue(NousNavigationPolicy.isOverflowSelected("Agents"))
        assertTrue(NousNavigationPolicy.overflowTabs.contains("Agents"))
    }

    @Test
    fun guestSessionCannotOpenAgentsDestination() {
        assertFalse(NousNavigationPolicy.canNavigateTo("Agents", guestMode = true))
    }

    @Test
    fun guestSessionCanOnlyOpenChat() {
        assertTrue(NousNavigationPolicy.canNavigateTo("Chat", guestMode = true))
        assertFalse(NousNavigationPolicy.canNavigateTo("Tasks", guestMode = true))
        assertFalse(NousNavigationPolicy.canNavigateTo("Agents", guestMode = true))
    }

    @Test
    fun ownerSessionCanOpenAgentsDestination() {
        assertTrue(NousNavigationPolicy.canNavigateTo("Agents", guestMode = false))
    }
}
