package com.aetherai.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NousAdaptiveWindowLayoutPolicyTest {
    @Test fun compactWindowUsesBottomNavigation() {
        assertEquals(NousNavigationLayout.BOTTOM_BAR, NousAdaptiveWindowLayoutPolicy.forWindow(599, 900).navigation)
    }

    @Test fun compactHeightKeepsBottomNavigationEvenWhenWide() {
        assertEquals(NousNavigationLayout.BOTTOM_BAR, NousAdaptiveWindowLayoutPolicy.forWindow(900, 479).navigation)
    }

    @Test fun exactWideButShortWindowUsesBottomNavigationAt840By479() {
        assertEquals(NousNavigationLayout.BOTTOM_BAR, NousAdaptiveWindowLayoutPolicy.forWindow(840, 479).navigation)
    }

    @Test fun mediumWindowUsesNavigationRailAtBreakpoint() {
        assertEquals(NousNavigationLayout.RAIL, NousAdaptiveWindowLayoutPolicy.forWindow(600, 480).navigation)
        assertEquals(NousNavigationLayout.RAIL, NousAdaptiveWindowLayoutPolicy.forWindow(839, 700).navigation)
    }

    @Test fun expandedWindowUsesPermanentDrawerAtBreakpoint() {
        assertEquals(NousNavigationLayout.DRAWER, NousAdaptiveWindowLayoutPolicy.forWindow(840, 700).navigation)
    }

    @Test fun contextInspectorRequiresLargeWidthAndEnoughHeight() {
        assertFalse(NousAdaptiveWindowLayoutPolicy.forWindow(1199, 900).showContextInspector)
        assertFalse(NousAdaptiveWindowLayoutPolicy.forWindow(1200, 599).showContextInspector)
        assertTrue(NousAdaptiveWindowLayoutPolicy.forWindow(1200, 600).showContextInspector)
    }
}
