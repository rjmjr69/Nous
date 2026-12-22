package com.aetherai.app.agent

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.assertDoesNotExist
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import kotlinx.coroutines.awaitCancellation
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class A2aAgentWorkspaceScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun guestSessionCannotDiscoverOrReadOwnerJournal() {
        var journalReadCount = 0
        composeRule.setContent {
            MaterialTheme {
                A2aAgentWorkspaceScreen(
                    ownerUnlocked = true,
                    guestMode = true,
                    onDiscover = { error("Guest discovery must remain blocked") },
                    onIsPaired = { false },
                    onPair = { false },
                    onRevoke = { true },
                    onSubmit = { _, _, _ -> error("Guest submission must remain blocked") },
                    onRefresh = { _, _, _ -> error("Guest refresh must remain blocked") },
                    onCancel = { _, _, _ -> error("Guest cancellation must remain blocked") },
                    onListTasks = { journalReadCount++; emptyList() }
                )
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithText("Guest sessions cannot access owner agent connections.", substring = true)
            .assertIsDisplayed()
        composeRule.onNodeWithText("Discover agent").assertDoesNotExist()
        composeRule.onNodeWithText("Public HTTPS Agent Card URL").assertDoesNotExist()
        assertEquals(0, journalReadCount)
    }

    @Test
    fun discoveryLocksEndpointEditingUntilTheRequestFinishes() {
        composeRule.setContent {
            MaterialTheme {
                A2aAgentWorkspaceScreen(
                    ownerUnlocked = true,
                    guestMode = false,
                    onDiscover = { awaitCancellation() },
                    onIsPaired = { false },
                    onPair = { false },
                    onRevoke = { true },
                    onSubmit = { _, _, _ -> error("Not called by discovery test") },
                    onRefresh = { _, _, _ -> error("Not called by discovery test") },
                    onCancel = { _, _, _ -> error("Not called by discovery test") },
                    onListTasks = { emptyList() }
                )
            }
        }

        composeRule.onNodeWithText("Public HTTPS Agent Card URL")
            .performTextInput("agent.example.com/.well-known/agent-card.json")
        composeRule.onNodeWithText("Discover agent").performClick()

        composeRule.onNodeWithText("Working…").assertIsDisplayed()
        composeRule.onNodeWithText("Public HTTPS Agent Card URL").assertIsNotEnabled()
    }
}
