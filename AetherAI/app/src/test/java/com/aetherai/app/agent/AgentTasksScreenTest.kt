package com.aetherai.app.agent

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToIndex
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class AgentTasksScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun compactScreenCanReachRecentActivityBelowOwnerControls() {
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
    fun boundedTaskHistoryCanScrollToLastTaskWithoutBreakingOuterScroll() {
        val tasks = (1..15).map { index ->
            AgentTaskCheckpoint(
                taskId = "task-$index",
                goal = "Compact task $index",
                status = AgentTaskCheckpointStatus.COMPLETED,
                createdAtMillis = 1_000L,
                updatedAtMillis = 2_000L + index,
                expiresAtMillis = 604_801_000L,
                progressSummary = "Task $index completed and verified.",
                completedStepIds = listOf("step-$index")
            )
        }

        composeRule.setContent {
            MaterialTheme {
                AgentTasksScreen(
                    tasks = tasks,
                    loading = false,
                    onDismiss = {}
                )
            }
        }

        composeRule.onNodeWithText("Recent agent activity")
            .performScrollTo()
            .assertIsDisplayed()
        composeRule.onNodeWithTag("agent-task-history-list")
            .performScrollTo()
            .performScrollToIndex(14)
        composeRule.onNodeWithText("Compact task 15").assertIsDisplayed()
    }

    @Test
    fun workCenterShortcutRemainsReachableAboveScrollableTaskHistory() {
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
