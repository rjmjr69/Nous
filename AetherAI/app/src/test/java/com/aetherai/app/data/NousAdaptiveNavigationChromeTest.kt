package com.aetherai.app.data

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationRail
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import org.junit.Assert.assertTrue
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class NousAdaptiveNavigationChromeTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun bottomNavigationIsHiddenWhenRailLayoutIsSelected() {
        composeRule.setContent {
            val layout = NousAdaptiveWindowLayoutPolicy.forWindow(600, 800)
            if (shouldShowBottomNavigation(layout, false, false, "Research", false)) {
                NavigationBar(modifier = Modifier.testTag("nous-bottom-navigation")) {}
            }
            if (layout.navigation == NousNavigationLayout.RAIL) {
                NavigationRail(modifier = Modifier.testTag("nous-navigation-rail")) {}
            }
        }
        assertTrue(composeRule.onAllNodesWithTag("nous-bottom-navigation").fetchSemanticsNodes().isEmpty())
        assertFalse(composeRule.onAllNodesWithTag("nous-navigation-rail").fetchSemanticsNodes().isEmpty())
    }

    @Test
    fun bottomNavigationIsHiddenWhenPermanentDrawerLayoutIsSelected() {
        composeRule.setContent {
            val layout = NousAdaptiveWindowLayoutPolicy.forWindow(840, 800)
            if (shouldShowBottomNavigation(layout, false, false, "Research", false)) {
                NavigationBar(modifier = Modifier.testTag("nous-bottom-navigation")) {}
            }
            if (layout.navigation == NousNavigationLayout.DRAWER) {
                Box(Modifier.fillMaxSize().testTag("nous-permanent-drawer"))
            }
        }
        assertTrue(composeRule.onAllNodesWithTag("nous-bottom-navigation").fetchSemanticsNodes().isEmpty())
        assertFalse(composeRule.onAllNodesWithTag("nous-permanent-drawer").fetchSemanticsNodes().isEmpty())
    }

    @Test
    fun keyboardAndGuestSessionsSuppressBottomNavigationOnCompactWindows() {
        composeRule.setContent {
            val layout = NousAdaptiveWindowLayoutPolicy.forWindow(390, 844)
            val visibleForKeyboard = shouldShowBottomNavigation(layout, false, true, "Research", false)
            val visibleForGuest = shouldShowBottomNavigation(layout, true, false, "Research", false)
            if (visibleForKeyboard || visibleForGuest) {
                NavigationBar(modifier = Modifier.testTag("nous-bottom-navigation")) {}
            }
        }
        assertTrue(composeRule.onAllNodesWithTag("nous-bottom-navigation").fetchSemanticsNodes().isEmpty())
    }
}
