package com.aetherai.app.agent

import androidx.datastore.core.CorruptionException
import androidx.datastore.core.DataStore
import androidx.datastore.core.FileStorage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayInputStream
import java.io.File
import java.nio.file.Files

class DataStoreAgentActionIdempotencyJournalTest {
    private val key = "8e03978e-40d5-43e8-bc93-6894a57f9324"
    private val fingerprint = "a".repeat(64)

    private fun record(state: AgentActionDispatchState = AgentActionDispatchState.PREPARED, updated: Long = 1_000L) =
        AgentActionIdempotencyRecord(key, fingerprint, "task-1", "step-1", "notes.save", state, 1_000L, updated)

    private class TestCipher : AgentActionJournalCipher {
        override fun encrypt(plaintext: String): String = "sealed:$plaintext"
        override fun decrypt(ciphertext: String): String {
            require(ciphertext.startsWith("sealed:"))
            return ciphertext.removePrefix("sealed:")
        }
    }

    private fun store(file: File, scope: CoroutineScope): DataStore<AgentActionJournalSnapshot> {
        val storage = FileStorage(
            serializer = AgentActionJournalSerializer(TestCipher()),
            produceFile = { file }
        )
        return DataStore.Builder(storage, scope.coroutineContext).build()
    }

    @Test fun reserveIsDurableAndDuplicateKeyCannotReserveTwice() = runBlocking {
        val file = Files.createTempDirectory("nous-idempotency").resolve("journal.json").toFile()
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        try {
            val journal = DataStoreAgentActionIdempotencyJournal(store(file, scope)) { 2_000L }
            assertTrue(journal.reserve(record()))
            assertFalse(journal.reserve(record()))
            assertEquals(AgentActionDispatchState.PREPARED, journal.find(key)?.state)
        } finally {
            scope.cancel()
        }
    }

    @Test fun concurrentReservationsForSameKeyHaveExactlyOneWinner() = runBlocking {
        val file = Files.createTempDirectory("nous-idempotency-concurrent").resolve("journal.json").toFile()
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        try {
            val journal = DataStoreAgentActionIdempotencyJournal(store(file, scope))
            val results = listOf(async(Dispatchers.IO) { journal.reserve(record()) }, async(Dispatchers.IO) { journal.reserve(record()) })
            val outcomes = results.map { it.await() }
            assertEquals(1, outcomes.count { it })
            assertNotNull(journal.find(key))
        } finally {
            scope.cancel()
        }
    }

    @Test fun concurrentDifferentKeysForSameStepHaveExactlyOneWinner() = runBlocking {
        val file = Files.createTempDirectory("nous-idempotency-step-race").resolve("journal.json").toFile()
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        try {
            val journal = DataStoreAgentActionIdempotencyJournal(store(file, scope))
            val first = record()
            val second = record().copy(idempotencyKey = "aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa")
            val results = listOf(
                async(Dispatchers.IO) { journal.reserve(first) },
                async(Dispatchers.IO) { journal.reserve(second) }
            ).map { it.await() }
            assertEquals("Only one UUID may reserve the same task/step", 1, results.count { it })
            assertNotNull(journal.findLatestForStep("task-1", "step-1"))
        } finally {
            scope.cancel()
        }
    }

    @Test fun dispatchStartedSurvivesStoreRecreationAndRequiresReview() = runBlocking {
        val file = Files.createTempDirectory("nous-idempotency-restart").resolve("journal.json").toFile()
        val firstScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        val secondScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        try {
            val first = DataStoreAgentActionIdempotencyJournal(store(file, firstScope))
            assertTrue(first.reserve(record()))
            assertTrue(first.transition(key, AgentActionDispatchState.PREPARED, AgentActionDispatchState.DISPATCH_STARTED, 2_000L))
            firstScope.cancel()
            firstScope.coroutineContext[Job]?.join()

            val reopened = DataStoreAgentActionIdempotencyJournal(store(file, secondScope))
            val persisted = reopened.find(key)
            assertEquals(AgentActionDispatchState.DISPATCH_STARTED, persisted?.state)
            assertEquals(
                AgentActionIdempotencyDecision.BLOCK_DUPLICATE_IN_FLIGHT,
                AgentActionIdempotencyPolicy.evaluate(persisted, key, fingerprint)
            )
        } finally {
            firstScope.cancel()
            secondScope.cancel()
        }
    }

    @Test fun latestAttemptLookupTracksNewKeyAfterConfirmedNonApplication() = runBlocking {
        val file = Files.createTempDirectory("nous-idempotency-attempts").resolve("journal.json").toFile()
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        try {
            val journal = DataStoreAgentActionIdempotencyJournal(store(file, scope))
            assertTrue(journal.reserve(record()))
            assertTrue(journal.transition(key, AgentActionDispatchState.PREPARED, AgentActionDispatchState.CONFIRMED_NOT_APPLIED, 2_000L))
            val nextKey = "aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa"
            val next = record().copy(
                idempotencyKey = nextKey,
                state = AgentActionDispatchState.PREPARED,
                createdAtMillis = 3_000L,
                updatedAtMillis = 3_000L
            )
            assertEquals(key, journal.findLatestForStep("task-1", "step-1")?.idempotencyKey)
            assertTrue(journal.reserve(next))
            assertEquals(nextKey, journal.findLatestForStep("task-1", "step-1")?.idempotencyKey)
        } finally {
            scope.cancel()
        }
    }

    @Test fun ownerReviewProjectionIncludesOnlyUnresolvedDispatchesInNewestFirstOrder() = runBlocking {
        val file = Files.createTempDirectory("nous-idempotency-owner-review").resolve("journal.json").toFile()
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        try {
            val journal = DataStoreAgentActionIdempotencyJournal(store(file, scope))
            suspend fun add(task: String, step: String, actionKey: String, finalState: AgentActionDispatchState?) {
                val item = record().copy(
                    idempotencyKey = actionKey,
                    taskId = task,
                    stepId = step,
                    createdAtMillis = 1_000L,
                    updatedAtMillis = 1_000L
                )
                assertTrue(journal.reserve(item))
                if (finalState != null) {
                    assertTrue(journal.transition(actionKey, AgentActionDispatchState.PREPARED, AgentActionDispatchState.DISPATCH_STARTED, 2_000L))
                    if (finalState != AgentActionDispatchState.DISPATCH_STARTED) {
                        assertTrue(journal.transition(actionKey, AgentActionDispatchState.DISPATCH_STARTED, finalState, 3_000L))
                    }
                }
            }
            add("task-dispatch", "send", "aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa", AgentActionDispatchState.DISPATCH_STARTED)
            add("task-unknown", "upload", "bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb", AgentActionDispatchState.OUTCOME_UNKNOWN)
            add("task-success", "save", "cccccccc-cccc-cccc-cccc-cccccccccccc", AgentActionDispatchState.CONFIRMED_SUCCEEDED)
            add("task-not-applied", "delete", "dddddddd-dddd-dddd-dddd-dddddddddddd", AgentActionDispatchState.CONFIRMED_NOT_APPLIED)
            add("task-prepared", "prepare", "eeeeeeee-eeee-eeee-eeee-eeeeeeeeeeee", null)

            val review = journal.listUnresolvedForOwnerReview()
            assertEquals(listOf("task-unknown", "task-dispatch"), review.map { it.taskId })
            assertEquals(AgentActionDispatchState.OUTCOME_UNKNOWN, review.first().state)
            assertEquals(AgentActionDispatchState.DISPATCH_STARTED, review.last().state)
            assertEquals("upload", review.first().stepId)
        } finally {
            scope.cancel()
        }
    }

    @Test fun terminalSuccessCannotBeTransitionedBackToDispatch() = runBlocking {
        val file = Files.createTempDirectory("nous-idempotency-terminal").resolve("journal.json").toFile()
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        try {
            val journal = DataStoreAgentActionIdempotencyJournal(store(file, scope))
            assertTrue(journal.reserve(record()))
            assertTrue(journal.transition(key, AgentActionDispatchState.PREPARED, AgentActionDispatchState.DISPATCH_STARTED, 2_000L))
            assertTrue(journal.transition(key, AgentActionDispatchState.DISPATCH_STARTED, AgentActionDispatchState.CONFIRMED_SUCCEEDED, 3_000L))
            assertFalse(journal.transition(key, AgentActionDispatchState.CONFIRMED_SUCCEEDED, AgentActionDispatchState.DISPATCH_STARTED, 4_000L))
            assertEquals(AgentActionDispatchState.CONFIRMED_SUCCEEDED, journal.find(key)?.state)
        } finally {
            scope.cancel()
        }
    }

    @Test fun failedTransitionAndMissingKeyDoNotMutateJournal() = runBlocking {
        val file = Files.createTempDirectory("nous-idempotency-fail").resolve("journal.json").toFile()
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        try {
            val journal = DataStoreAgentActionIdempotencyJournal(store(file, scope))
            assertFalse(journal.transition(key, AgentActionDispatchState.PREPARED, AgentActionDispatchState.DISPATCH_STARTED, 2_000L))
            assertTrue(journal.reserve(record()))
            assertFalse(journal.transition(key, AgentActionDispatchState.DISPATCH_STARTED, AgentActionDispatchState.CONFIRMED_SUCCEEDED, 3_000L))
            assertNull(journal.find("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa"))
        } finally {
            scope.cancel()
        }
    }

    @Test fun serializerRoundTripsMetadataWithoutSensitiveFields() = runBlocking {
        val serializer = AgentActionJournalSerializer(TestCipher())
        val file = Files.createTempDirectory("nous-idempotency-serializer").resolve("journal.json").toFile()
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        try {
            val journal = DataStoreAgentActionIdempotencyJournal(store(file, scope))
            assertTrue(journal.reserve(record()))
            val persistedText = file.readText()
            assertTrue(persistedText.startsWith("sealed:"))
            assertFalse(persistedText.contains("private note body"))
            assertNotNull(journal.find(key))
        } finally {
            scope.cancel()
        }
    }

    @Test fun processRestartAfterHandlerReturnButBeforeVerificationBlocksReplay() = runBlocking {
        val file = Files.createTempDirectory("nous-idempotency-process-restart").resolve("journal.json").toFile()
        val firstScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        val secondScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        val args = mapOf("path" to "notes/restart.txt", "content" to "owner approved note")
        var handlerCalls = 0
        try {
            val firstJournal = DataStoreAgentActionIdempotencyJournal(store(file, firstScope))
            val firstApprovals = AgentApprovalGrantManager({ it == "owner" })
            val firstRegistry = AgentToolRegistry(
                GuestSessionManager(),
                firstApprovals,
                idempotencyJournal = firstJournal
            ) { it == "owner" }
            firstRegistry.register(
                AgentToolSpec(
                    "notes.save", "Save a private note.",
                    mapOf("path" to AgentArgumentType.STRING, "content" to AgentArgumentType.STRING),
                    setOf("path", "content"),
                    AgentActionRisk.LOCAL_WRITE,
                    AgentToolAvailability.AVAILABLE,
                    targetArgument = "path",
                    cost = CapabilityCost.FREE
                ),
                AgentToolHandler {
                    handlerCalls += 1
                    AgentToolResult(AgentToolResultStatus.SUCCEEDED, "saved")
                }
            )
            val firstRequest = firstRegistry.createApprovalRequest(
                "notes.save", args, "task-process-restart", "save", "owner", "Save this note"
            )!!
            val firstGrant = firstApprovals.issueAfterOwnerConfirmation(firstRequest, "owner")
            val firstResult = firstRegistry.execute(
                "notes.save", args, "owner", "task-process-restart", "save", firstGrant, "Save this note"
            )
            assertEquals(AgentToolResultStatus.SUCCEEDED, firstResult.status)
            assertEquals(
                AgentActionDispatchState.DISPATCH_STARTED,
                firstJournal.findLatestForStep("task-process-restart", "save")?.state
            )

            // Simulate abrupt process loss after the handler returned but before the
            // executor's independent verifier could persist CONFIRMED_SUCCEEDED.
            // Wait for DataStore's scope to finish releasing its file lock before reopening.
            firstScope.cancel()
            firstScope.coroutineContext[Job]?.join()
            val reopened = DataStoreAgentActionIdempotencyJournal(store(file, secondScope))
            val secondApprovals = AgentApprovalGrantManager({ it == "owner" })
            val secondRegistry = AgentToolRegistry(
                GuestSessionManager(),
                secondApprovals,
                idempotencyJournal = reopened
            ) { it == "owner" }
            secondRegistry.register(
                AgentToolSpec(
                    "notes.save", "Save a private note.",
                    mapOf("path" to AgentArgumentType.STRING, "content" to AgentArgumentType.STRING),
                    setOf("path", "content"),
                    AgentActionRisk.LOCAL_WRITE,
                    AgentToolAvailability.AVAILABLE,
                    targetArgument = "path",
                    cost = CapabilityCost.FREE
                ),
                AgentToolHandler {
                    handlerCalls += 1
                    AgentToolResult(AgentToolResultStatus.SUCCEEDED, "saved again")
                }
            )
            val secondRequest = secondRegistry.createApprovalRequest(
                "notes.save", args, "task-process-restart", "save", "owner", "Save this note"
            )!!
            val secondGrant = secondApprovals.issueAfterOwnerConfirmation(secondRequest, "owner")
            val replay = secondRegistry.execute(
                "notes.save", args, "owner", "task-process-restart", "save", secondGrant, "Save this note"
            )

            assertEquals(AgentToolResultStatus.UNAVAILABLE, replay.status)
            assertEquals(1, handlerCalls)
            val unresolved = secondRegistry.listActionsRequiringOwnerReview()
            assertEquals(1, unresolved.size)
            assertEquals(AgentActionDispatchState.DISPATCH_STARTED, unresolved.single().state)
        } finally {
            firstScope.cancel()
            secondScope.cancel()
            firstScope.coroutineContext[Job]?.join()
            secondScope.coroutineContext[Job]?.join()
        }
    }


    @Test fun tamperedCiphertextFailsClosedWithoutReplacingJournal() = runBlocking {
        val file = Files.createTempDirectory("nous-idempotency-tamper").resolve("journal.json").toFile()
        val writeScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        try {
            val journal = DataStoreAgentActionIdempotencyJournal(store(file, writeScope))
            assertTrue(journal.reserve(record()))
        } finally {
            writeScope.cancel()
            writeScope.coroutineContext[Job]?.join()
        }

        val tampered = file.readBytes().also { bytes ->
            assertTrue(String(bytes, Charsets.UTF_8).startsWith("sealed:"))
            bytes[0] = 'x'.code.toByte()
        }
        file.writeBytes(tampered)
        val bytesBeforeRead = file.readBytes()
        val readScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        try {
            val failure = runCatching { store(file, readScope).data.first() }.exceptionOrNull()
            assertCorruptionFailure(failure)
            assertArrayEquals(
                "A failed integrity check must not replace the journal with an empty default.",
                bytesBeforeRead,
                file.readBytes()
            )
        } finally {
            readScope.cancel()
            readScope.coroutineContext[Job]?.join()
        }
    }

    @Test fun malformedDecryptedPayloadIsClassifiedAsCorruption() = runBlocking {
        val serializer = AgentActionJournalSerializer(TestCipher())
        val encrypted = "sealed:not-json".toByteArray(Charsets.UTF_8)
        val failure = runCatching {
            serializer.readFrom(ByteArrayInputStream(encrypted))
        }.exceptionOrNull()
        assertCorruptionFailure(failure)
    }

    @Test fun unsupportedJournalSchemaIsClassifiedAsCorruption() = runBlocking {
        val serializer = AgentActionJournalSerializer(TestCipher())
        val encrypted = "sealed:{\"schema\":999,\"records\":[]}".toByteArray(Charsets.UTF_8)
        val failure = runCatching {
            serializer.readFrom(ByteArrayInputStream(encrypted))
        }.exceptionOrNull()
        assertCorruptionFailure(failure)
    }

    @Test fun emptyExistingJournalIsNotSilentlyAcceptedAsAnEmptySnapshot() = runBlocking {
        val serializer = AgentActionJournalSerializer(TestCipher())
        val failure = runCatching {
            serializer.readFrom(ByteArrayInputStream(ByteArray(0)))
        }.exceptionOrNull()
        assertCorruptionFailure(failure)
    }

    private fun assertCorruptionFailure(error: Throwable?) {
        val actual = error ?: throw AssertionError("Expected the encrypted journal read to fail closed.")
        assertTrue(
            "Expected CorruptionException in the failure chain, got ${actual.javaClass.name}.",
            generateSequence(actual) { it.cause }.any { it is CorruptionException }
        )
    }

}
