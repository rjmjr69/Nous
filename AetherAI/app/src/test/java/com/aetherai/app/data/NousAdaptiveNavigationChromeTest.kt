package com.aetherai.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * These are pure window-policy tests. Compose rendering belongs in an instrumented
 * device test; createComposeRule() pulls Espresso's InputManager injector into
 * Robolectric, where InputManager.getInstance() is not implemented.
 */
class NousAdaptiveNavigationChromeTest {
    @Test
    fun bottomNavigationIsHiddenWhenRailLayoutIsSelected() {
        val layout = NousAdaptiveWindowLayoutPolicy.forWindow(600, 800)

        assertEquals(NousNavigationLayout.RAIL, layout.navigation)
        assertFalse(shouldShowBottomNavigation(layout, false, false, "Research", false))
    }

    @Test
    fun bottomNavigationIsHiddenWhenPermanentDrawerLayoutIsSelected() {
        val layout = NousAdaptiveWindowLayoutPolicy.forWindow(840, 800)

        assertEquals(NousNavigationLayout.DRAWER, layout.navigation)
        assertFalse(shouldShowBottomNavigation(layout, false, false, "Research", false))
    }

    @Test
    fun keyboardAndGuestSessionsSuppressBottomNavigationOnCompactWindows() {
        val layout = NousAdaptiveWindowLayoutPolicy.forWindow(390, 844)

        assertEquals(NousNavigationLayout.BOTTOM_BAR, layout.navigation)
        assertTrue(shouldShowBottomNavigation(layout, false, false, "Research", false))
        assertFalse(shouldShowBottomNavigation(layout, false, true, "Research", false))
        assertFalse(shouldShowBottomNavigation(layout, true, false, "Research", false))
    }

    @Test
    fun chatFocusModeHidesBottomNavigationOnlyForTheChatTab() {
        val layout = NousAdaptiveWindowLayoutPolicy.forWindow(390, 844)

        assertFalse(shouldShowBottomNavigation(layout, false, false, "Chat", true))
        assertTrue(shouldShowBottomNavigation(layout, false, false, "Research", true))
    }
}
