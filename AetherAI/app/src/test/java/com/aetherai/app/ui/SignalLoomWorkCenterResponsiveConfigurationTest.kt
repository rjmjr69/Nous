package com.aetherai.app.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class SignalLoomWorkCenterResponsiveConfigurationTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val actions = listOf(
        "New chat. Start a conversation",
        "Tasks. See active work",
        "Research. Open your workspace",
        "Models. Inspect capabilities"
    )

    @Test
    fun quickAccessReflowsAcrossCompactMediumAndExpandedWindowWidths() {
        val width = mutableStateOf(320.dp)
        val height = mutableStateOf(800.dp)
        val fontScale = mutableStateOf(1f)

        composeRule.setContent {
            val baseDensity = LocalDensity.current
            CompositionLocalProvider(
                LocalDensity provides Density(baseDensity.density, fontScale.value)
            ) {
                Box(Modifier.requiredSize(width.value, height.value).testTag("work-center-viewport")) {
                    MaterialTheme {
                        SignalLoomWorkCenter(
                            snapshot = SignalLoomWorkCenterSnapshot(
                                activeTasks = 2,
                                pendingApprovals = 1,
                                savedNotes = 3,
                                recentActivity = listOf(
                                    SignalLoomActivityItem(
                                        id = "task-1",
                                        title = "Research checkpoint",
                                        detail = "The latest verified task activity.",
                                        status = "RUNNING"
                                    )
                                )
                            ),
                            onNewChat = {},
                            onOpenTasks = {},
                            onOpenResearch = {},
                            onOpenModels = {},
                            onOpenApprovals = {},
                            onOpenNotes = {},
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }
        }

        listOf(320, 360, 393, 599, 600, 839, 840, 1_200).forEach { widthDp ->
            composeRule.runOnIdle { width.value = widthDp.dp }
            composeRule.waitForIdle()
            val viewport = composeRule.onNodeWithTag("work-center-viewport", useUnmergedTree = true)
                .fetchSemanticsNode().boundsInRoot

            actions.forEach { label ->
                val node = composeRule.onNodeWithContentDescription(label)
                    .performScrollTo()
                    .fetchSemanticsNode()
                assertInsideViewport(node.boundsInRoot, viewport, "width=$widthDp label=$label")
            }
        }
    }

    @Test
    fun largeFontAndShortLandscapeWindowsKeepReviewAndNavigationReachable() {
        val width = mutableStateOf(360.dp)
        val height = mutableStateOf(400.dp)
        val fontScale = mutableStateOf(1f)

        composeRule.setContent {
            val baseDensity = LocalDensity.current
            CompositionLocalProvider(
                LocalDensity provides Density(baseDensity.density, fontScale.value)
            ) {
                Box(Modifier.requiredSize(width.value, height.value).testTag("work-center-viewport")) {
                    MaterialTheme {
                        SignalLoomWorkCenter(
                            snapshot = SignalLoomWorkCenterSnapshot(
                                unresolvedActionOutcomes = 1,
                                recentActivity = listOf(
                                    SignalLoomActivityItem(
                                        id = "recent-1",
                                        title = "A long-running research task checkpoint",
                                        detail = "The owner must be able to read this activity without horizontal scrolling.",
                                        status = "NEEDS_REVIEW"
                                    )
                                )
                            ),
                            onNewChat = {},
                            onOpenTasks = {},
                            onOpenResearch = {},
                            onOpenModels = {},
                            onOpenApprovals = {},
                            onOpenNotes = {},
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }
        }

        listOf(1f, 1.3f, 1.5f, 2f).forEach { scale ->
            composeRule.runOnIdle { fontScale.value = scale }
            composeRule.waitForIdle()

            composeRule.onNodeWithText("Review action outcomes")
                .performScrollTo()
                .assertIsDisplayed()
            composeRule.onNodeWithContentDescription(actions[1])
                .performScrollTo()
                .assertIsDisplayed()
            composeRule.onNodeWithText("A long-running research task checkpoint")
                .performScrollTo()
                .assertIsDisplayed()
        }

        composeRule.runOnIdle {
            width.value = 320.dp
            height.value = 320.dp
            fontScale.value = 1.5f
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Review action outcomes")
            .performScrollTo()
            .assertIsDisplayed()
        composeRule.onNodeWithContentDescription(actions[0])
            .performScrollTo()
            .assertIsDisplayed()
    }

    @Test
    fun compactHeightPrioritizesUnresolvedOwnerReviewBeforeWorkspaceMetrics() {
        composeRule.setContent {
            Box(
                Modifier.requiredSize(360.dp, 400.dp).testTag("compact-height-viewport")
            ) {
                MaterialTheme {
                    SignalLoomWorkCenter(
                        snapshot = SignalLoomWorkCenterSnapshot(
                            activeTasks = 2,
                            pendingApprovals = 1,
                            unresolvedActionOutcomes = 1
                        ),
                        onNewChat = {},
                        onOpenTasks = {},
                        onOpenResearch = {},
                        onOpenModels = {},
                        onOpenApprovals = {},
                        onOpenNotes = {},
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }

        val semanticsTree = composeRule.onRoot(useUnmergedTree = true).printToString()
        val reviewIndex = semanticsTree.indexOf("Review action outcomes")
        val overviewIndex = semanticsTree.indexOf("TODAY AT A GLANCE")
        val quickAccessIndex = semanticsTree.indexOf("QUICK ACCESS")

        assertTrue("Review action must exist in the compact-height semantics tree", reviewIndex >= 0)
        assertTrue("Overview must exist in the compact-height semantics tree", overviewIndex >= 0)
        assertTrue("Quick access must exist in the compact-height semantics tree", quickAccessIndex >= 0)
        assertTrue("Owner review must precede overview", reviewIndex < overviewIndex)
        assertTrue("Overview must precede quick access", overviewIndex < quickAccessIndex)
        composeRule.onNodeWithText("Review action outcomes")
            .performScrollTo()
            .assertIsDisplayed()
    }

    @Test
    fun compactHeightWithoutOwnerAttentionKeepsNormalWorkspaceOrder() {
        composeRule.setContent {
            Box(Modifier.requiredSize(360.dp, 400.dp)) {
                MaterialTheme {
                    SignalLoomWorkCenter(
                        snapshot = SignalLoomWorkCenterSnapshot(activeTasks = 1),
                        onNewChat = {},
                        onOpenTasks = {},
                        onOpenResearch = {},
                        onOpenModels = {},
                        onOpenApprovals = {},
                        onOpenNotes = {},
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }

        val semanticsTree = composeRule.onRoot(useUnmergedTree = true).printToString()
        val quickAccessIndex = semanticsTree.indexOf("QUICK ACCESS")
        val ownerControlIndex = semanticsTree.indexOf("OWNER CONTROL")
        assertTrue("Quick access must exist in the normal semantics tree", quickAccessIndex >= 0)
        assertTrue("Owner control must exist in the normal semantics tree", ownerControlIndex >= 0)
        assertTrue("Without pending owner attention, normal section order is preserved", quickAccessIndex < ownerControlIndex)
    }

    private fun assertInsideViewport(bounds: Rect, viewport: Rect, label: String) {
        assertTrue("$label has no measurable width", bounds.width > 0f)
        assertTrue("$label has no measurable height", bounds.height > 0f)
        assertTrue("$label clips beyond the left edge: $bounds / $viewport", bounds.left >= viewport.left - 1f)
        assertTrue("$label clips beyond the right edge: $bounds / $viewport", bounds.right <= viewport.right + 1f)
    }
}
