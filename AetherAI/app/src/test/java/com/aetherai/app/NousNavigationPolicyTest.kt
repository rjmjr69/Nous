package com.aetherai.app

import com.aetherai.app.data.NousNavigationPolicy
import org.junit.Assert.*
import org.junit.Test

class NousNavigationPolicyTest {
    @Test fun compactNavigationHasFourPrimaryDestinations() {
        assertEquals(listOf("Chat", "Tasks", "Research", "Tools"), NousNavigationPolicy.primaryTabs)
    }

    @Test fun secondaryDestinationsRemainReachable() {
        assertEquals(listOf("Explore", "History", "Work Center"), NousNavigationPolicy.overflowTabs)
        assertTrue(NousNavigationPolicy.isKnownDestination("Explore"))
        assertTrue(NousNavigationPolicy.isKnownDestination("History"))
        assertTrue(NousNavigationPolicy.isKnownDestination("Work Center"))
    }

    @Test fun overflowIsSelectedForSecondaryDestinations() {
        assertTrue(NousNavigationPolicy.isOverflowSelected("Research"))
        assertTrue(NousNavigationPolicy.isOverflowSelected("Tools"))
        assertTrue(NousNavigationPolicy.isOverflowSelected("Explore"))
        assertTrue(NousNavigationPolicy.isOverflowSelected("History"))
        assertTrue(NousNavigationPolicy.isOverflowSelected("Work Center"))
        assertFalse(NousNavigationPolicy.isOverflowSelected("Chat"))
        assertFalse(NousNavigationPolicy.isOverflowSelected("Tasks"))
        assertFalse(NousNavigationPolicy.isOverflowSelected("Unknown"))
    }

    @Test fun unknownDestinationsAreRejectedByNavigationPolicy() {
        assertFalse(NousNavigationPolicy.isKnownDestination("Settings"))
        assertFalse(NousNavigationPolicy.isKnownDestination("Unknown"))
    }
}
