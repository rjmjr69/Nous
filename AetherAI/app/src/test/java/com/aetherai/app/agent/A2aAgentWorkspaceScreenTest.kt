package com.aetherai.app.agent

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.mutableStateOf
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicReference
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextReplacement
import com.aetherai.app.data.A2aAgentCardPolicy
import com.aetherai.app.data.A2aRemoteTaskJournalEntry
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
        val discoveryCalled = AtomicBoolean(false)
        val pairingCheckCalled = AtomicBoolean(false)
        val discoveryFailure = AtomicReference<String?>(null)
        composeRule.setContent {
            MaterialTheme {
                A2aAgentWorkspaceScreen(
                    ownerUnlocked = ownerUnlocked.value,
                    guestMode = false,
                    onDiscover = {
                        discoveryCalled.set(true)
                        try {
                            A2aAgentCardPolicy.parsePublicAgentCard(
                            """{
                                "name":"Privacy Test Agent",
                                "description":"Test agent",
                                "version":"1.0",
                                "supportedInterfaces":[{"url":"https://agent.example.com/a2a","protocolBinding":"JSONRPC","protocolVersion":"1.0"}],
                                "capabilities":{"streaming":false,"pushNotifications":false},
                                "defaultInputModes":["text/plain"],
                                "defaultOutputModes":["text/plain"],
                                "skills":[{"id":"test","name":"Test","description":"Test skill","tags":["test"]}]
                            }""",
                            "https://agent.example.com/.well-known/agent-card.json"
                            )
                        } catch (failure: Exception) {
                            discoveryFailure.set(failure.message ?: failure.javaClass.simpleName)
                            throw failure
                        }
                    },
                    onIsPaired = {
                        pairingCheckCalled.set(true)
                        true
                    },
                    onPair = { false },
                    onRevoke = { true },
                    onSubmit = { _, _, _ -> error("Not called by draft privacy test") },
                    onRefresh = { _, _, _ -> error("Not called by draft privacy test") },
                    onCancel = { _, _, _ -> error("Not called by draft privacy test") },
                    onDismissUnknownOutcome = { false },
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
            .performTextReplacement("https://agent.example.com/.well-known/agent-card.json")
        composeRule.onNodeWithText("Discover agent").performClick()
        composeRule.runOnIdle { assertEquals(true, discoveryCalled.get()) }
        composeRule.waitUntil(5_000) {
            pairingCheckCalled.get() || discoveryFailure.get() != null
        }
        assertEquals("Agent Card parsing must succeed before pairing is checked: ${discoveryFailure.get()}", true, pairingCheckCalled.get())
        composeRule.waitUntil(5_000) {
            composeRule.onAllNodesWithText("Paired to this exact Agent Card fingerprint.")
                .fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Privacy Test Agent").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Pricing is not verified by the Agent Card. The agent or its provider may charge you for pairing, task submission, status checks or cancellation. NOUS does not assume this agent is free.")
            .performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("I understand this agent or its provider may charge me and pricing may be unverified; I approve sending only this task text to this agent now.")
            .performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Paired to this exact Agent Card fingerprint.").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Your current chat draft has been copied here for review only. Nothing is sent until you approve the task below.")
            .performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Private chat draft must remain hidden").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Exact task text to send").performScrollTo().assertIsDisplayed()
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
                    onDismissUnknownOutcome = { error("Guest dismissal must remain blocked") },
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
        val discoveryStarted = AtomicBoolean(false)
        composeRule.setContent {
            MaterialTheme {
                A2aAgentWorkspaceScreen(
                    ownerUnlocked = true,
                    guestMode = false,
                    onDiscover = {
                        discoveryStarted.set(true)
                        awaitCancellation()
                    },
                    onIsPaired = { false },
                    onPair = { false },
                    onRevoke = { true },
                    onSubmit = { _, _, _ -> error("Not called by discovery test") },
                    onRefresh = { _, _, _ -> error("Not called by discovery test") },
                    onCancel = { _, _, _ -> error("Not called by discovery test") },
                    onDismissUnknownOutcome = { false },
                    onListTasks = { emptyList() }
                )
            }
        }

        composeRule.onNodeWithText("Public HTTPS Agent Card URL")
            .performTextReplacement("https://agent.example.com/.well-known/agent-card.json")
        composeRule.onNodeWithText("Discover agent").performClick()

        composeRule.runOnIdle { assertEquals(true, discoveryStarted.get()) }
        composeRule.onNodeWithText("Public HTTPS Agent Card URL").assertIsNotEnabled()
    }
    @Test
    fun unknownOutcomeRequiresOwnerAcknowledgementBeforeLocalDismissal() {
        val dismissedId = AtomicReference<String?>(null)
        val now = 1_800_000_000_000L
        val unknown = A2aRemoteTaskJournalEntry(
            localId = "unknown-1",
            remoteTaskId = null,
            cardFingerprint = "a".repeat(64),
            endpointOrigin = "https://agent.example.com",
            contextId = null,
            state = com.aetherai.app.data.A2aRemoteJournalState.UNKNOWN_OUTCOME,
            safeSummary = "The remote send outcome is unknown. Check the agent before retrying.",
            createdAtMillis = now,
            updatedAtMillis = now,
            expiresAtMillis = now + 7L * 24L * 60L * 60L * 1000L
        )
        composeRule.setContent {
            MaterialTheme {
                A2aAgentWorkspaceScreen(
                    ownerUnlocked = true,
                    guestMode = false,
                    onDiscover = { error("Not called by dismissal test") },
                    onIsPaired = { false },
                    onPair = { false },
                    onRevoke = { true },
                    onSubmit = { _, _, _ -> error("Not called by dismissal test") },
                    onRefresh = { _, _, _ -> error("Not called by dismissal test") },
                    onCancel = { _, _, _ -> error("Not called by dismissal test") },
                    onDismissUnknownOutcome = { localId ->
                        dismissedId.set(localId)
                        true
                    },
                    onListTasks = { listOf(unknown) }
                )
            }
        }

        composeRule.waitUntil(5_000) {
            composeRule.onAllNodesWithText("Remove reviewed local record")
                .fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("Remove reviewed local record").assertIsNotEnabled()
        assertEquals(null, dismissedId.get())

        val acknowledgement = composeRule.onNodeWithContentDescription("Acknowledge unknown remote outcome")
        acknowledgement.performScrollTo()
        acknowledgement.performClick()
        composeRule.waitForIdle()
        acknowledgement.assertIsOn()
        composeRule.onNodeWithText("Remove reviewed local record").assertIsEnabled()
        composeRule.onNodeWithText("Remove reviewed local record").performScrollTo().performClick()
        composeRule.waitUntil(5_000) { dismissedId.get() != null }
        composeRule.runOnIdle { assertEquals("unknown-1", dismissedId.get()) }
        composeRule.onNodeWithText("No remote tasks have been recorded.").assertIsDisplayed()
    }

    @Test
    fun ambiguousIdentityGroupRequiresOwnerReviewAndRemovesAllMatchingLocalRows() {
        val dismissedId = AtomicReference<String?>(null)
        val dismissedGroupIds = AtomicReference<Set<String>?>(null)
        val now = 1_800_000_000_000L
        val first = A2aRemoteTaskJournalEntry(
            localId = "ambiguous-1",
            remoteTaskId = "reused-task-id",
            cardFingerprint = "a".repeat(64),
            endpointOrigin = "https://agent.example.com",
            contextId = null,
            state = com.aetherai.app.data.A2aRemoteJournalState.IDENTITY_AMBIGUOUS,
            safeSummary = "The paired agent reused a task ID.",
            createdAtMillis = now,
            updatedAtMillis = now,
            expiresAtMillis = now + 7L * 24L * 60L * 60L * 1000L
        )
        val second = first.copy(localId = "ambiguous-2")
        composeRule.setContent {
            MaterialTheme {
                A2aAgentWorkspaceScreen(
                    ownerUnlocked = true,
                    guestMode = false,
                    onDiscover = { error("Not called by ambiguous dismissal test") },
                    onIsPaired = { false },
                    onPair = { false },
                    onRevoke = { true },
                    onSubmit = { _, _, _ -> error("Not called by ambiguous dismissal test") },
                    onRefresh = { _, _, _ -> error("Not called by ambiguous dismissal test") },
                    onCancel = { _, _, _ -> error("Ambiguous tasks must never be remotely controlled") },
                    onDismissUnknownOutcome = { false },
                    onDismissAmbiguousGroup = { localId, groupIds ->
                        dismissedId.set(localId)
                        dismissedGroupIds.set(groupIds)
                        true
                    },
                    onListTasks = { listOf(first, second) }
                )
            }
        }

        composeRule.waitUntil(5_000) {
            composeRule.onAllNodesWithText("Remove reviewed ambiguous group locally")
                .fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onAllNodesWithText("Remove reviewed ambiguous group locally")[0].assertIsNotEnabled()
        assertEquals(null, dismissedId.get())

        composeRule.onAllNodesWithText("Paired agent: https://agent.example.com")[0].performScrollTo().assertIsDisplayed()
        composeRule.onAllNodesWithText("Card fingerprint: ${"a".repeat(12)}…")[0].performScrollTo().assertIsDisplayed()
        val acknowledgement = composeRule.onNodeWithContentDescription("Acknowledge ambiguous remote task group ambiguous-1")
        acknowledgement.performScrollTo()
        acknowledgement.performClick()
        composeRule.waitForIdle()
        acknowledgement.assertIsOn()
        composeRule.onAllNodesWithText("Remove reviewed ambiguous group locally")[0]
            .assertIsEnabled()
            .performScrollTo()
            .performClick()
        composeRule.waitUntil(5_000) { dismissedId.get() != null }
        composeRule.runOnIdle {
            assertEquals("ambiguous-1", dismissedId.get())
            assertEquals(setOf("ambiguous-1", "ambiguous-2"), dismissedGroupIds.get())
        }
        composeRule.onNodeWithText("No remote tasks have been recorded.").assertIsDisplayed()
    }

}
