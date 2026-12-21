package com.aetherai.app

import com.aetherai.app.data.NousNavigationPolicy
import org.junit.Assert.*
import org.junit.Test

class NousNavigationPolicyTest {
    @Test fun compactNavigationShowsOnlyChatAndTasksAsPrimary() {
        assertEquals(listOf("Chat", "Tasks"), NousNavigationPolicy.primaryTabs)
    }

    @Test fun secondaryDestinationsRemainReachable() {
        assertEquals(listOf("Research", "Tools", "Explore", "History", "Work Center", "Agents"), NousNavigationPolicy.overflowTabs)
        assertTrue(NousNavigationPolicy.isKnownDestination("Research"))
        assertTrue(NousNavigationPolicy.isKnownDestination("Tools"))
        assertTrue(NousNavigationPolicy.isKnownDestination("Explore"))
        assertTrue(NousNavigationPolicy.isKnownDestination("History"))
        assertTrue(NousNavigationPolicy.isKnownDestination("Work Center"))
        assertTrue(NousNavigationPolicy.isKnownDestination("Agents"))
    }

    @Test fun overflowIsSelectedForSecondaryDestinations() {
        assertTrue(NousNavigationPolicy.isOverflowSelected("Research"))
        assertTrue(NousNavigationPolicy.isOverflowSelected("Tools"))
        assertTrue(NousNavigationPolicy.isOverflowSelected("Explore"))
        assertTrue(NousNavigationPolicy.isOverflowSelected("History"))
        assertTrue(NousNavigationPolicy.isOverflowSelected("Work Center"))
        assertTrue(NousNavigationPolicy.isOverflowSelected("Agents"))
        assertFalse(NousNavigationPolicy.isOverflowSelected("Chat"))
        assertFalse(NousNavigationPolicy.isOverflowSelected("Tasks"))
        assertFalse(NousNavigationPolicy.isOverflowSelected("Unknown"))
    }

    @Test fun unknownDestinationsAreRejectedByNavigationPolicy() {
        assertFalse(NousNavigationPolicy.isKnownDestination("Settings"))
        assertFalse(NousNavigationPolicy.isKnownDestination("Unknown"))
    }
}
