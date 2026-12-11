package com.aetherai.app.agent

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.performScrollToIndex
import org.junit.Assert.assertEquals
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
    @Test
    fun provenanceAcknowledgementIsForwardedThroughTasksApprovalCallback() {
        val now = System.nanoTime() / 1_000_000L
        val arguments = mapOf("title" to "Owner note", "body" to "Remember this")
        val spec = AgentToolSpec(
            "nous.notes.create",
            "Create an encrypted local note.",
            arguments.mapValues { AgentArgumentType.STRING },
            arguments.keys,
            AgentActionRisk.LOCAL_WRITE,
            AgentToolAvailability.AVAILABLE,
            targetArgument = "title",
            approvalPreviewArguments = listOf("title", "body")
        )
        val provenance = listOf(
            AgentDataProvenance(
                "web-source",
                AgentDataOrigin.EXTERNAL_CONTENT,
                AgentDataSensitivity.PUBLIC,
                "f".repeat(64)
            )
        )
        val envelope = AgentActionAuthorizationEnvelopeFactory({ now }).create(
            "task-approval",
            "step-approval",
            "Create a private note",
            spec,
            arguments,
            provenance,
            false
        )!!
        val request = AgentApprovalRequest(
            "task-approval",
            "step-approval",
            spec.name,
            envelope.argumentsSha256,
            envelope.risk,
            envelope.envelopeSha256,
            envelope.intentSha256,
            envelope.target,
            envelope.destination,
            envelope.provenance,
            envelope.estimatedCostMicros,
            envelope.createdAtMillis,
            envelope.expiresAtMillis,
            envelope.paidUseAuthorized,
            envelope.approvalPreview
        )
        var acknowledged: Boolean? = null

        composeRule.setContent {
            MaterialTheme {
                AgentTasksScreen(
                    tasks = emptyList(),
                    loading = false,
                    onDismiss = {},
                    pendingApprovals = listOf(request),
                    ownerSessionActive = true,
                    paidBudgetVerified = false,
                    onApproveApproval = { _, provenanceAcknowledged ->
                        acknowledged = provenanceAcknowledged
                    }
                )
            }
        }

        composeRule.onNodeWithTag("provenance-acknowledgement-toggle")
            .performScrollTo()
            .assertExists()
            .assertIsDisplayed()
            .assertHasClickAction()
            .performTouchInput { click() }
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.ToggleableState, ToggleableState.On))
        composeRule.onNodeWithText("Approve exact action")
            .assertExists()
            .assertIsEnabled()
            .performClick()
        composeRule.runOnIdle { assertEquals(true, acknowledged) }
    }
}
