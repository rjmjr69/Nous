package com.aetherai.app

import com.aetherai.app.data.NousNavigationPolicy
import org.junit.Assert.*
import org.junit.Test

class NousNavigationPolicyTest {
    @Test fun compactNavigationKeepsOnlyTheTwoCoreDestinationsVisible() {
        assertEquals(listOf("Chat", "Tasks"), NousNavigationPolicy.primaryTabs)
    }

    @Test fun secondaryDestinationsRemainReachable() {
        assertEquals(listOf("Research", "Explore", "History", "Tools", "Work Center"), NousNavigationPolicy.overflowTabs)
        NousNavigationPolicy.overflowTabs.forEach { assertTrue(NousNavigationPolicy.isKnownDestination(it)) }
    }

    @Test fun overflowIsSelectedForSecondaryDestinations() {
        assertTrue(NousNavigationPolicy.isOverflowSelected("Research"))
        assertTrue(NousNavigationPolicy.isOverflowSelected("Explore"))
        assertTrue(NousNavigationPolicy.isOverflowSelected("History"))
        assertTrue(NousNavigationPolicy.isOverflowSelected("Work Center"))
        assertFalse(NousNavigationPolicy.isOverflowSelected("Chat"))
        assertFalse(NousNavigationPolicy.isOverflowSelected("Tasks"))
    }

    @Test fun unknownDestinationsAreRejectedByNavigationPolicy() {
        assertFalse(NousNavigationPolicy.isKnownDestination("Settings"))
        assertFalse(NousNavigationPolicy.isKnownDestination("Unknown"))
    }

    @Test fun primaryAndOverflowDestinationsAreDisjointAndComplete() {
        assertEquals(NousNavigationPolicy.allTabs.size, NousNavigationPolicy.allTabs.toSet().size)
        assertEquals(7, NousNavigationPolicy.allTabs.size)
        assertEquals(listOf("Chat", "Tasks"), NousNavigationPolicy.allTabs.take(2))
    }
}
