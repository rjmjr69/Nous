package com.aetherai.app.agent

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import com.aetherai.app.data.A2aAgentCardPolicy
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
    fun chatDraftIsNotHydratedUntilOwnerUnlocks() {
        val ownerUnlocked = mutableStateOf(false)
        composeRule.setContent {
            MaterialTheme {
                A2aAgentWorkspaceScreen(
                    ownerUnlocked = ownerUnlocked.value,
                    guestMode = false,
                    onDiscover = {
                        A2aAgentCardPolicy.parsePublicAgentCard(
                            """{"name":"Privacy Test Agent","description":"Test agent","version":"1.0","supportedInterfaces":[{"url":"https://agent.example.com/a2a","protocolBinding":"JSONRPC","protocolVersion":"1.0"}],"defaultInputModes":["text/plain"],"defaultOutputModes":["text/plain"],"capabilities":{"streaming":false},"skills":[{"id":"test","name":"Test","description":"Test skill","tags":["test"]}]}""",
                            "https://agent.example.com/.well-known/agent-card.json"
                        )
                    },
                    onIsPaired = { true },
                    onPair = { false },
                    onRevoke = { true },
                    onSubmit = { _, _, _ -> error("Not called by draft privacy test") },
                    onRefresh = { _, _, _ -> error("Not called by draft privacy test") },
                    onCancel = { _, _, _ -> error("Not called by draft privacy test") },
                    onListTasks = { emptyList() },
                    initialTaskText = "Private chat draft must remain hidden"
                )
            }
        }

        composeRule.waitForIdle()
        assertEquals(0, composeRule.onAllNodesWithText("Private chat draft must remain hidden").fetchSemanticsNodes().size)
        composeRule.runOnIdle { ownerUnlocked.value = true }
        composeRule.waitForIdle()
        // Discovery is unavailable until a valid HTTPS Agent Card URL is supplied.
        // The draft remains hidden until discovery confirms the existing pairing.
        composeRule.onNodeWithText("Public HTTPS Agent Card URL")
            .performTextInput("agent.example.com/.well-known/agent-card.json")
        composeRule.onNodeWithText("Discover agent").performClick()
        composeRule.waitUntil(5_000) {
            composeRule.onAllNodesWithText("Private chat draft must remain hidden").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("Private chat draft must remain hidden").assertIsDisplayed()
    }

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
        assertEquals(0, composeRule.onAllNodesWithText("Discover agent").fetchSemanticsNodes().size)
        assertEquals(0, composeRule.onAllNodesWithText("Public HTTPS Agent Card URL").fetchSemanticsNodes().size)
        assertEquals(0, journalReadCount)
    }

    @Test
    fun discoveryLocksEndpointEditingUntilTheRequestFinishes() {
        val discoveryStarted = mutableStateOf(false)
        composeRule.setContent {
            MaterialTheme {
                A2aAgentWorkspaceScreen(
                    ownerUnlocked = true,
                    guestMode = false,
                    onDiscover = {
                        discoveryStarted.value = true
                        awaitCancellation()
                    },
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

        composeRule.waitUntil(5_000) { discoveryStarted.value }
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Public HTTPS Agent Card URL").assertIsNotEnabled()
    }
}
