package com.aetherai.app.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class SignalLoomWorkCenterAccessibilityTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun primaryHeadlineIsExposedAsAHeading() {
        composeRule.setContent {
            MaterialTheme {
                SignalLoomWorkCenter(
                    snapshot = SignalLoomWorkCenterSnapshot(),
                    onNewChat = {},
                    onOpenTasks = {},
                    onOpenResearch = {},
                    onOpenModels = {},
                    onOpenApprovals = {},
                    onOpenNotes = {},
                    onOpenAgents = {}
                )
            }
        }

        composeRule.onNodeWithText("Your work, in one place")
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.Heading, Unit))
            .assertIsDisplayed()
        composeRule.onNodeWithText("Jump straight into a workspace")
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.Heading, Unit))
    }

    @Test
    fun quickAccessCardsExposeSingleLabeledButtonAndReachableTouchTargets() {
        val opened = mutableListOf<String>()
        composeRule.setContent {
            MaterialTheme {
                SignalLoomWorkCenter(
                    snapshot = SignalLoomWorkCenterSnapshot(),
                    onNewChat = { opened += "chat" },
                    onOpenTasks = { opened += "tasks" },
                    onOpenResearch = { opened += "research" },
                    onOpenModels = { opened += "models" },
                    onOpenApprovals = {},
                    onOpenNotes = {},
                    onOpenAgents = {}
                )
            }
        }

        val actions = listOf(
            "New chat. Start a conversation" to "chat",
            "Tasks. See active work" to "tasks",
            "Research. Open your workspace" to "research",
            "Models. Inspect capabilities" to "models"
        )
        actions.forEach { (label, _) ->
            composeRule.onNodeWithContentDescription(label)
                .performScrollTo()
                .assertIsDisplayed()
                .assertHasClickAction()
                .assertHeightIsAtLeast(48.dp)
                .performClick()
        }

        assertEquals(actions.map { it.second }, opened)
    }

    @Test
    fun metricPairsAreAnnouncedAsOneMeaningfulValue() {
        composeRule.setContent {
            MaterialTheme {
                SignalLoomWorkCenter(
                    snapshot = SignalLoomWorkCenterSnapshot(activeTasks = 2, pendingApprovals = 1, savedNotes = 3),
                    onNewChat = {},
                    onOpenTasks = {},
                    onOpenResearch = {},
                    onOpenModels = {},
                    onOpenApprovals = {},
                    onOpenNotes = {},
                    onOpenAgents = {}
                )
            }
        }

        composeRule.onNodeWithContentDescription("Active tasks: 2").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Approvals: 1").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Private notes: 3").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun unresolvedOutcomeWarningAndReviewActionRemainAccessible() {
        var openedTasks = 0
        composeRule.setContent {
            MaterialTheme {
                SignalLoomWorkCenter(
                    snapshot = SignalLoomWorkCenterSnapshot(unresolvedActionOutcomes = 2),
                    onNewChat = {},
                    onOpenTasks = { openedTasks += 1 },
                    onOpenResearch = {},
                    onOpenModels = {},
                    onOpenApprovals = {},
                    onOpenNotes = {},
                    onOpenAgents = {}
                )
            }
        }

        composeRule.onNodeWithContentDescription("2 consequential action outcomes require owner review")
            .performScrollTo()
            .assertIsDisplayed()
        composeRule.onNodeWithText("Review action outcomes")
            .performScrollTo()
            .assertIsDisplayed()
            .performClick()

        assertEquals(1, openedTasks)
    }
}
