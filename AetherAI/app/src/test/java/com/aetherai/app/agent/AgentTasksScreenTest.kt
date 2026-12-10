package com.aetherai.app.agent

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollTo
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
// The Compose UI test rule needs an Android runtime; Robolectric supplies it in JVM CI.
class AgentTasksScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun compactTasksScreenCanScrollToRecentActivity() {
        composeRule.setContent {
            MaterialTheme {
                AgentTasksScreen(
                    tasks = emptyList(),
                    loading = false,
                    onDismiss = {}
                )
            }
        }

        composeRule.onNodeWithText("Recent agent activity")
            .performScrollTo()
            .assertIsDisplayed()
    }

    @Test
    fun workCenterShortcutRemainsAvailableAtTopOfScrollableScreen() {
        composeRule.setContent {
            MaterialTheme {
                AgentTasksScreen(
                    tasks = emptyList(),
                    loading = false,
                    onDismiss = {},
                    onOpenWorkCenter = {}
                )
            }
        }

        composeRule.onNodeWithText("Work Center overview").assertIsDisplayed()
        composeRule.onNodeWithText("Recent agent activity")
            .performScrollTo()
            .assertIsDisplayed()
    }
}
