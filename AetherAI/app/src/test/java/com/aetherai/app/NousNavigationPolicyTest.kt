package com.aetherai.app

import com.aetherai.app.data.NousNavigationPolicy
import org.junit.Assert.*
import org.junit.Test

class NousNavigationPolicyTest {
    @Test fun compactNavigationHasFourPrimaryDestinations() {
        assertEquals(listOf("Chat", "Tasks", "Research", "Tools"), NousNavigationPolicy.primaryTabs)
    }

    @Test fun secondaryDestinationsRemainReachable() {
        assertEquals(listOf("Explore", "History"), NousNavigationPolicy.overflowTabs)
        assertTrue(NousNavigationPolicy.isKnownDestination("Explore"))
        assertTrue(NousNavigationPolicy.isKnownDestination("History"))
    }

    @Test fun overflowIsSelectedForSecondaryDestinations() {
        assertTrue(NousNavigationPolicy.isOverflowSelected("Explore"))
        assertTrue(NousNavigationPolicy.isOverflowSelected("History"))
        assertFalse(NousNavigationPolicy.isOverflowSelected("Chat"))
        assertFalse(NousNavigationPolicy.isOverflowSelected("Tasks"))
    }

    @Test fun unknownDestinationsAreRejectedByNavigationPolicy() {
        assertFalse(NousNavigationPolicy.isKnownDestination("Settings"))
        assertFalse(NousNavigationPolicy.isKnownDestination("Unknown"))
    }
}
