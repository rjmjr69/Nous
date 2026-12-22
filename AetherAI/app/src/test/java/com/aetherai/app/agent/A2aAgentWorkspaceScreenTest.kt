package com.aetherai.app.agent

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.assertExists
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlinx.coroutines.awaitCancellation

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class A2aAgentWorkspaceScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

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
