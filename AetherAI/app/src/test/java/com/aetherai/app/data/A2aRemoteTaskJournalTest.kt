package com.aetherai.app.data

import android.content.Context
import com.aetherai.app.OwnerDataAccessGate
import com.aetherai.app.agent.AgentTaskCheckpointCipher
import java.util.Base64
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

@RunWith(RobolectricTestRunner::class)
class A2aRemoteTaskJournalTest {
    private class TestCipher : AgentTaskCheckpointCipher {
        override fun encrypt(plaintext: String): String =
            Base64.getEncoder().encodeToString(plaintext.toByteArray(Charsets.UTF_8))
        override fun decrypt(ciphertext: String): String =
            Base64.getDecoder().decode(ciphertext).toString(Charsets.UTF_8)
    }


    private class BlockingCipher(
        private val entered: CountDownLatch,
        private val release: CountDownLatch
    ) : AgentTaskCheckpointCipher {
        override fun encrypt(plaintext: String): String =
            Base64.getEncoder().encodeToString(plaintext.toByteArray(Charsets.UTF_8))
        override fun decrypt(ciphertext: String): String {
            entered.countDown()
            check(release.await(5, TimeUnit.SECONDS)) { "Timed out waiting for recovery test release." }
            return Base64.getDecoder().decode(ciphertext).toString(Charsets.UTF_8)
        }
    }

    private class FailOnceCipher : AgentTaskCheckpointCipher {
        private val failNextRead = AtomicBoolean(true)
        override fun encrypt(plaintext: String): String =
            Base64.getEncoder().encodeToString(plaintext.toByteArray(Charsets.UTF_8))
        override fun decrypt(ciphertext: String): String {
            if (failNextRead.compareAndSet(true, false)) error("Simulated journal read failure.")
            return Base64.getDecoder().decode(ciphertext).toString(Charsets.UTF_8)
        }
    }

    private fun journal(
        name: String,
        gate: OwnerDataAccessGate,
        clock: () -> Long = { 1_800_000_000_000L }
    ): A2aRemoteTaskJournal {
        val prefs = RuntimeEnvironment.getApplication()
            .getSharedPreferences(name, Context.MODE_PRIVATE)
        prefs.edit().clear().commit()
        return A2aRemoteTaskJournal(prefs, TestCipher(), gate, clock)
    }

    private fun gate(unlocked: Boolean = true) =
        OwnerDataAccessGate().apply { ownerUnlocked = unlocked }

    @Test
    fun processDeathMarksInFlightTaskForReviewWithoutReplaying() {
        val owner = gate()
        val store = journal("a2a_journal_recovery", owner)
        val pending = store.createSubmission("a".repeat(64), "https://agent.example.com",
            "Research public documentation")
        val recovered = store.recoverAfterProcessDeath().single()
        assertEquals(pending.localId, recovered.localId)
        assertEquals(A2aRemoteJournalState.INTERRUPTED_NEEDS_REVIEW, recovered.state)
        assertNull(recovered.remoteTaskId)
        assertTrue(recovered.safeSummary.contains("do not replay"))
        assertEquals(1, store.list().size)
    }

    @Test
    fun expiredUnresolvedTaskRetainsStatusAndControlPath() {
        val now = 1_000_000L
        val store = journal("a2a_journal_expired_unresolved", gate(), { now })
        val entry = store.createSubmission(
            "a".repeat(64),
            "https://agent.example.com",
            "Long-running remote task",
            ttlMillis = 60_000L
        )
        val submitted = store.recordRemoteTask(
            entry.localId,
            "remote-long-running",
            null,
            A2aRemoteJournalState.WORKING,
            "Remote agent is processing the task."
        )
        // Move beyond the original expiry while the remote task is still active.
        val expiryClock = now + 8L * 24L * 60L * 60L * 1000L
        val prefs = RuntimeEnvironment.getApplication()
            .getSharedPreferences("a2a_journal_expired_unresolved", Context.MODE_PRIVATE)
        val expiredStore = A2aRemoteTaskJournal(prefs, TestCipher(), gate(), { expiryClock })
        assertEquals(submitted.localId, expiredStore.list().single().localId)
        val recovered = expiredStore.recoverAfterProcessDeath().single()
        assertEquals(A2aRemoteJournalState.INTERRUPTED_NEEDS_REVIEW, recovered.state)
        assertTrue(recovered.expiresAtMillis > expiryClock)
        assertEquals(recovered.localId, expiredStore.list().single().localId)
    }

    @Test
    fun processRecoveryGuardRunsOnlyOnceAndNeverInterruptsNewWork() {
        val store = journal("a2a_journal_guard_once", gate())
        val guard = A2aRemoteTaskRecoveryGuard()
        val first = store.createSubmission("a".repeat(64), "https://agent.example.com", "First task")
        val firstRecovery = guard.recoverOnce(store)
        assertEquals(A2aRemoteJournalState.INTERRUPTED_NEEDS_REVIEW, firstRecovery.single().state)

        val second = store.createSubmission("b".repeat(64), "https://agent.example.com", "Current process task")
        val secondRead = guard.recoverOnce(store)
        assertEquals(2, secondRead.size)
        assertEquals(A2aRemoteJournalState.INTERRUPTED_NEEDS_REVIEW,
            secondRead.single { it.localId == first.localId }.state)
        assertEquals(A2aRemoteJournalState.SUBMITTING,
            secondRead.single { it.localId == second.localId }.state)
    }

    @Test
    fun unknownSendOutcomeIsDurableAndCannotBeMarkedAsFreshSubmission() {
        val store = journal("a2a_journal_unknown", gate())
        val pending = store.createSubmission("b".repeat(64), "https://agent.example.com", "Public research")
        val unknown = store.markUnknownOutcome(pending.localId)
        assertEquals(A2aRemoteJournalState.UNKNOWN_OUTCOME, unknown.state)
        assertTrue(store.recoverAfterProcessDeath().single().state == A2aRemoteJournalState.UNKNOWN_OUTCOME)
        assertTrue(runCatching {
            store.recordRemoteTask(pending.localId, "remote-1", null, A2aRemoteJournalState.WORKING, "Working")
        }.isFailure)
    }

    @Test
    fun successfulSendBindsRemoteIdentityToApprovedCardAndOrigin() {
        val store = journal("a2a_journal_identity", gate())
        val pending = store.createSubmission("c".repeat(64), "https://agent.example.com:9443", "Public task")
        val updated = store.recordRemoteTask(
            pending.localId, "remote-task-42", "context-9",
            A2aRemoteJournalState.WORKING, "Remote agent is processing the task."
        )
        assertEquals("remote-task-42", updated.remoteTaskId)
        assertEquals("context-9", updated.contextId)
        assertEquals("c".repeat(64), updated.cardFingerprint)
        assertEquals("https://agent.example.com:9443", updated.endpointOrigin)
    }

    @Test
    fun oversizedOptionalContextDoesNotDiscardValidatedRemoteTaskIdentity() {
        val store = journal("a2a_journal_oversized_context", gate())
        val pending = store.createSubmission("d".repeat(64), "https://agent.example.com", "Safe task")
        val updated = store.recordRemoteTask(
            pending.localId,
            "remote-task-valid",
            "x".repeat(257),
            A2aRemoteJournalState.WORKING,
            "Remote agent is processing the task."
        )
        assertEquals("remote-task-valid", updated.remoteTaskId)
        assertNull(updated.contextId)
        assertEquals(pending.localId, store.list().single().localId)
    }

    @Test
    fun duplicateRemoteTaskIdsAreQuarantinedAndCannotBeSilentlySelected() {
        val store = journal("a2a_journal_duplicate_remote_id", gate())
        val first = store.createSubmission("e".repeat(64), "https://agent.example.com", "First task")
        store.recordRemoteTask(
            first.localId,
            "reused-remote-id",
            null,
            A2aRemoteJournalState.WORKING,
            "Remote agent is processing the task."
        )
        val second = store.createSubmission("e".repeat(64), "https://agent.example.com", "Second task")
        store.recordRemoteTask(
            second.localId,
            "reused-remote-id",
            null,
            A2aRemoteJournalState.WORKING,
            "Remote agent is processing the task."
        )
        val rows = store.list()
        assertEquals(2, rows.size)
        assertTrue(rows.all { it.state == A2aRemoteJournalState.IDENTITY_AMBIGUOUS })
        assertTrue(rows.all { it.remoteTaskId == "reused-remote-id" })
        assertTrue(rows.all { it.safeSummary.contains("reused a task ID") })
    }

    @Test
    fun duplicateQuarantinePreservesEachRowsTimestampAfterClockRollback() {
        var now = 1_000_000L
        val store = journal("a2a_journal_duplicate_clock_rollback", gate()) { now }
        val first = store.createSubmission("a".repeat(64), "https://agent.example.com", "First task")
        now = 2_000_000L
        store.recordRemoteTask(
            first.localId, "reused-id", null, A2aRemoteJournalState.WORKING, "First task working"
        )
        now = 1_500_000L
        val second = store.createSubmission("a".repeat(64), "https://agent.example.com", "Second task")
        store.recordRemoteTask(
            second.localId, "reused-id", null, A2aRemoteJournalState.WORKING, "Second task working"
        )

        val rows = store.list().associateBy { it.localId }
        assertEquals(A2aRemoteJournalState.IDENTITY_AMBIGUOUS, rows.getValue(first.localId).state)
        assertEquals(2_000_000L, rows.getValue(first.localId).updatedAtMillis)
        assertEquals(1_500_000L, rows.getValue(second.localId).updatedAtMillis)
        assertTrue(rows.values.all { it.expiresAtMillis > it.updatedAtMillis })
    }

    @Test
    fun authorizedDuplicateQuarantinePreservesEachRowsTimestampAfterClockRollback() {
        var now = 1_000_000L
        val store = journal("a2a_journal_authorized_duplicate_clock_rollback", gate()) { now }
        val first = store.createSubmission("b".repeat(64), "https://agent.example.com", "First task")
        now = 2_000_000L
        store.recordRemoteTaskAfterAuthorizedOperation(
            first.localId, "reused-id", null, A2aRemoteJournalState.WORKING, "First task working"
        )
        now = 1_500_000L
        val second = store.createSubmission("b".repeat(64), "https://agent.example.com", "Second task")
        store.recordRemoteTaskAfterAuthorizedOperation(
            second.localId, "reused-id", null, A2aRemoteJournalState.WORKING, "Second task working"
        )

        val rows = store.list().associateBy { it.localId }
        assertEquals(A2aRemoteJournalState.IDENTITY_AMBIGUOUS, rows.getValue(first.localId).state)
        assertEquals(2_000_000L, rows.getValue(first.localId).updatedAtMillis)
        assertEquals(1_500_000L, rows.getValue(second.localId).updatedAtMillis)
        assertTrue(rows.values.all { it.expiresAtMillis > it.updatedAtMillis })
    }

    @Test
    fun ownerReviewedAmbiguousGroupCleanupRestoresCapacityForNewSubmissions() {
        val store = journal("a2a_journal_reviewed_ambiguous_capacity", gate())
        repeat(277) { index ->
            store.createSubmission(
                index.toString().padStart(64, '0'),
                "https://agent.example.com",
                "Filler task $index"
            )
        }
        val fingerprint = "e".repeat(64)
        val first = store.createSubmission(fingerprint, "https://agent.example.com", "First duplicate")
        store.recordRemoteTask(first.localId, "reused-id", null, A2aRemoteJournalState.WORKING, "Working")
        val second = store.createSubmission(fingerprint, "https://agent.example.com", "Second duplicate")
        store.recordRemoteTask(second.localId, "reused-id", null, A2aRemoteJournalState.WORKING, "Working")
        val third = store.createSubmission(fingerprint, "https://agent.example.com", "Third duplicate")
        store.recordRemoteTask(third.localId, "reused-id", null, A2aRemoteJournalState.WORKING, "Working")

        assertEquals(280, store.list().size)
        assertTrue(runCatching {
            store.createSubmission("f".repeat(64), "https://other.example.com", "Capacity blocked")
        }.isFailure)

        assertFalse(store.dismissAmbiguousTaskGroupAfterOwnerReview(first.localId, setOf(first.localId)))
        assertTrue(store.dismissAmbiguousTaskGroupAfterOwnerReview(first.localId, setOf(first.localId, second.localId, third.localId)))
        val recovered = store.createSubmission("f".repeat(64), "https://other.example.com", "Capacity recovered")
        assertEquals(278, store.list().size)
        assertTrue(store.list().any { it.localId == recovered.localId })
    }


    @Test
    fun dismissedAmbiguousIdentityRemainsQuarantinedAfterHistoryCleanup() {
        val prefs = RuntimeEnvironment.getApplication()
            .getSharedPreferences("a2a_journal_identity_tombstone", Context.MODE_PRIVATE)
        prefs.edit().clear().commit()
        val owner = gate()
        val store = A2aRemoteTaskJournal(prefs, TestCipher(), owner)
        val fingerprint = "d".repeat(64)
        val origin = "https://agent.example.com"
        val first = store.createSubmission(fingerprint, origin, "First task")
        store.recordRemoteTask(first.localId, "reused-id", null, A2aRemoteJournalState.WORKING, "Working")
        val second = store.createSubmission(fingerprint, origin, "Second task")
        store.recordRemoteTask(second.localId, "reused-id", null, A2aRemoteJournalState.WORKING, "Working")

        assertTrue(store.dismissAmbiguousTaskGroupAfterOwnerReview(first.localId, setOf(first.localId, second.localId)))
        assertTrue(store.list().isEmpty())
        assertTrue(runCatching {
            store.requireIdentityNotQuarantined("reused-id", fingerprint, origin)
        }.isFailure)

        // Recreate the journal over the same preferences to prove the denylist survives process restart.
        val restarted = A2aRemoteTaskJournal(prefs, TestCipher(), owner)
        assertTrue(runCatching { restarted.ensureQuarantineStoreReadable() }.isSuccess)
        assertTrue(runCatching {
            restarted.requireIdentityNotQuarantined("reused-id", fingerprint, origin)
        }.isFailure)
        val later = restarted.createSubmission(fingerprint, origin, "Later task")
        val receipt = restarted.recordRemoteTask(
            later.localId, "reused-id", null, A2aRemoteJournalState.WORKING, "Working"
        )
        assertEquals(A2aRemoteJournalState.IDENTITY_AMBIGUOUS, receipt.state)
        assertTrue(restarted.list().isEmpty())
    }

    @Test
    fun reviewedCleanupRetainsLegacyAmbiguousSentinelForRollbackSafety() {
        val prefs = RuntimeEnvironment.getApplication()
            .getSharedPreferences("a2a_journal_rollback_safe_sentinel", Context.MODE_PRIVATE)
        prefs.edit().clear().commit()
        val store = A2aRemoteTaskJournal(prefs, TestCipher(), gate())
        val fingerprint = "f".repeat(64)
        val origin = "https://agent.example.com"
        val first = store.createSubmission(fingerprint, origin, "First duplicate")
        store.recordRemoteTask(first.localId, "reused-id", null, A2aRemoteJournalState.WORKING, "Working")
        val second = store.createSubmission(fingerprint, origin, "Second duplicate")
        store.recordRemoteTask(second.localId, "reused-id", null, A2aRemoteJournalState.WORKING, "Working")

        assertTrue(store.dismissAmbiguousTaskGroupAfterOwnerReview(first.localId, setOf(first.localId, second.localId)))
        assertTrue(store.list().isEmpty())

        // A pre-tombstone app ignores the new preference keys but still reads this legacy row
        // as IDENTITY_AMBIGUOUS, so it cannot turn the reused remote task ID into a singleton.
        val legacyRows = org.json.JSONArray(
            TestCipher().decrypt(prefs.getString("encrypted_a2a_remote_task_journal_v1", null)!!)
        )
        assertEquals(2, legacyRows.length())
        assertTrue((0 until legacyRows.length()).all {
            legacyRows.getJSONObject(it).getString("state") == "IDENTITY_AMBIGUOUS" &&
                legacyRows.getJSONObject(it).getString("remoteTaskId") == "reused-id"
        })
    }

    @Test
    fun hiddenRollbackSentinelsLeaveCapacityForTwentyFourActiveTasks() {
        val prefs = RuntimeEnvironment.getApplication()
            .getSharedPreferences("a2a_journal_hidden_sentinel_capacity", Context.MODE_PRIVATE)
        prefs.edit().clear().commit()
        val store = A2aRemoteTaskJournal(prefs, TestCipher(), gate())

        repeat(24) { index ->
            val fingerprint = index.toString(16).padStart(64, '0')
            val origin = "https://agent-$index.example.com"
            val remoteId = "reused-$index"
            val first = store.createSubmission(fingerprint, origin, "First duplicate")
            store.recordRemoteTask(first.localId, remoteId, null, A2aRemoteJournalState.WORKING, "Working")
            val second = store.createSubmission(fingerprint, origin, "Second duplicate")
            store.recordRemoteTask(second.localId, remoteId, null, A2aRemoteJournalState.WORKING, "Working")
            assertTrue(store.dismissAmbiguousTaskGroupAfterOwnerReview(first.localId, setOf(first.localId, second.localId)))
        }

        repeat(24) { index ->
            store.createSubmission(
                (index + 100).toString(16).padStart(64, '0'),
                "https://active-$index.example.com",
                "Active task $index"
            )
        }

        assertEquals(24, store.list().size)
        val legacyRows = org.json.JSONArray(
            TestCipher().decrypt(prefs.getString("encrypted_a2a_remote_task_journal_v1", null)!!)
        )
        assertEquals(72, legacyRows.length())
    }

    @Test
    fun ownerCanDismissCompleteAmbiguousIdentityGroupWithoutAffectingOtherAgents() {
        val owner = gate()
        val store = journal("a2a_journal_reviewed_ambiguous_group", owner)
        val fingerprint = "c".repeat(64)
        val first = store.createSubmission(fingerprint, "https://agent.example.com", "First duplicate")
        store.recordRemoteTask(first.localId, "reused-id", null, A2aRemoteJournalState.WORKING, "Working")
        val second = store.createSubmission(fingerprint, "https://agent.example.com", "Second duplicate")
        store.recordRemoteTask(second.localId, "reused-id", null, A2aRemoteJournalState.WORKING, "Working")
        val unrelated = store.createSubmission("d".repeat(64), "https://other.example.com", "Other agent")
        store.recordRemoteTask(unrelated.localId, "reused-id", null, A2aRemoteJournalState.WORKING, "Working")

        assertEquals(3, store.list().size)
        assertTrue(store.dismissAmbiguousTaskGroupAfterOwnerReview(first.localId, setOf(first.localId, second.localId)))
        assertEquals(listOf(unrelated.localId), store.list().map { it.localId })
        assertFalse(store.dismissAmbiguousTaskGroupAfterOwnerReview(second.localId, setOf(first.localId, second.localId)))
        owner.ownerUnlocked = false
        assertTrue(runCatching {
            store.dismissAmbiguousTaskGroupAfterOwnerReview(unrelated.localId, setOf(unrelated.localId))
        }.isFailure)
    }

    @Test
    fun expiredEntriesArePrunedBeforeJournalCapacityCheck() {
        var now = 1_800_000_000_000L
        val store = journal("a2a_journal_expiry_capacity", gate()) { now }
        repeat(280) { index ->
            val pending = store.createSubmission(
                (index.toString().padStart(64, 'a')).takeLast(64),
                "https://agent.example.com",
                "Terminal task $index",
                ttlMillis = 60_000L
            )
            store.recordRemoteTask(
                pending.localId,
                "remote-terminal-$index",
                null,
                A2aRemoteJournalState.FAILED,
                "Remote agent reports a terminal failure."
            )
        }
        assertEquals(280, store.list().size)
        now += 7L * 24L * 60L * 60L * 1000L + 1L
        val fresh = store.createSubmission(
            "f".repeat(64),
            "https://agent.example.com",
            "Fresh task",
            ttlMillis = 60_000L
        )
        assertEquals(listOf(fresh.localId), store.list().map { it.localId })
    }

    @Test
    fun ownerCanDismissReviewedUnknownOutcomeToRecoverFullJournalCapacity() {
        val store = journal("a2a_journal_reviewed_unknown_capacity", gate())
        val entries = mutableListOf<A2aRemoteTaskJournalEntry>()
        repeat(280) { index ->
            val pending = store.createSubmission(
                "a".repeat(63) + (index % 10),
                "https://agent.example.com",
                "Approved remote task $index"
            )
            entries += store.markUnknownOutcome(pending.localId)
        }
        assertEquals(280, store.list().size)
        assertTrue(runCatching {
            store.createSubmission("f".repeat(64), "https://agent.example.com", "Blocked until review")
        }.isFailure)

        val reviewed = entries.first()
        assertTrue(store.dismissUnknownOutcomeAfterOwnerReview(reviewed.localId))
        val fresh = store.createSubmission("f".repeat(64), "https://agent.example.com", "Fresh approved task")

        assertEquals(280, store.list().size)
        assertFalse(store.list().any { it.localId == reviewed.localId })
        assertTrue(store.list().any { it.localId == fresh.localId })
    }

    @Test
    fun reviewedUnknownOutcomeDismissalRejectsKnownRemoteTasksAndRequiresOwnerUnlock() {
        val owner = gate()
        val store = journal("a2a_journal_reviewed_unknown_policy", owner)
        val pending = store.createSubmission("b".repeat(64), "https://agent.example.com", "Task")
        val active = store.recordRemoteTask(
            pending.localId,
            "remote-task-1",
            null,
            A2aRemoteJournalState.WORKING,
            "Remote agent is processing the task."
        )
        assertTrue(runCatching {
            store.dismissUnknownOutcomeAfterOwnerReview(active.localId)
        }.isFailure)

        val unknownPending = store.createSubmission("c".repeat(64), "https://agent.example.com", "Unknown task")
        val unknown = store.markUnknownOutcome(unknownPending.localId)
        owner.ownerUnlocked = false
        assertTrue(runCatching {
            store.dismissUnknownOutcomeAfterOwnerReview(unknown.localId)
        }.isFailure)
        owner.ownerUnlocked = true
        assertTrue(store.dismissUnknownOutcomeAfterOwnerReview(unknown.localId))
    }

    @Test
    fun authorizedOperationCanPersistReceiptAfterOwnerLocksDuringNetworkCall() {
        val owner = gate()
        val store = journal("a2a_journal_authorized_finalize", owner)
        val pending = store.createSubmission("e".repeat(64), "https://agent.example.com", "Safe summary")
        owner.ownerUnlocked = false
        val updated = store.recordRemoteTaskAfterAuthorizedOperation(
            pending.localId,
            "remote-after-lock",
            null,
            A2aRemoteJournalState.WORKING,
            "Remote agent is processing the task."
        )
        assertEquals(A2aRemoteJournalState.WORKING, updated.state)
        owner.ownerUnlocked = true
        assertEquals("remote-after-lock", store.list().single().remoteTaskId)
    }

    @Test
    fun ownerLockPreventsReadingOrChangingRemoteTaskHistory() {
        val owner = gate()
        val store = journal("a2a_journal_owner", owner)
        store.createSubmission("d".repeat(64), "https://agent.example.com", "Safe summary")
        owner.ownerUnlocked = false
        assertTrue(runCatching { store.list() }.isFailure)
        assertTrue(runCatching {
            store.createSubmission("e".repeat(64), "https://agent.example.com", "Another task")
        }.isFailure)
    }

    @Test
    fun invalidFingerprintAndNonOriginEndpointAreRejected() {
        val store = journal("a2a_journal_validation", gate())
        assertTrue(runCatching {
            store.createSubmission("not-a-fingerprint", "https://agent.example.com", "Safe summary")
        }.isFailure)
        assertTrue(runCatching {
            store.createSubmission("f".repeat(64), "https://agent.example.com/private/path", "Safe summary")
        }.isFailure)
    }

    @Test
    fun corruptedQuarantineStoreFailsClosedBeforeNetworkCanBeStarted() {
        val prefs = RuntimeEnvironment.getApplication()
            .getSharedPreferences("a2a_journal_corrupt_quarantine", Context.MODE_PRIVATE)
        prefs.edit().clear().commit()
        val store = A2aRemoteTaskJournal(prefs, TestCipher(), gate())
        store.ensureQuarantineStoreReadable()
        prefs.edit().putString("encrypted_a2a_quarantined_identity_keys_v1", "not-base64").commit()
        assertTrue(runCatching { store.ensureQuarantineStoreReadable() }.isFailure)
    }

    @Test
    fun corruptedEncryptedJournalFailsClosedWithoutReplacingCiphertext() {
        val prefs = RuntimeEnvironment.getApplication()
            .getSharedPreferences("a2a_journal_corrupt", Context.MODE_PRIVATE)
        prefs.edit().putString("encrypted_a2a_remote_task_journal_v1", "not-base64").commit()
        val original = prefs.getString("encrypted_a2a_remote_task_journal_v1", null)
        val store = A2aRemoteTaskJournal(prefs, TestCipher(), gate())
        assertTrue(runCatching { store.list() }.isFailure)
        assertTrue(runCatching { store.delete("missing") }.isFailure)
        assertEquals(original, prefs.getString("encrypted_a2a_remote_task_journal_v1", null))
    }

    @Test
    fun separateJournalInstancesSerializeConcurrentTransactions() {
        val app = RuntimeEnvironment.getApplication()
        val prefs = app.getSharedPreferences("a2a_journal_cross_instance_lock", Context.MODE_PRIVATE)
        prefs.edit().clear().commit()
        val owner = gate()
        val first = A2aRemoteTaskJournal(prefs, TestCipher(), owner)
        val second = A2aRemoteTaskJournal(prefs, TestCipher(), owner)
        val start = CountDownLatch(1)
        val done = CountDownLatch(2)
        val failures = java.util.Collections.synchronizedList(mutableListOf<Throwable>())
        val workers = listOf(first, second).mapIndexed { worker, store ->
            Thread {
                try {
                    start.await()
                    repeat(10) { index ->
                        store.createSubmission(
                            (worker.toString() + index.toString()).padEnd(64, 'a').take(64),
                            "https://agent.example.com",
                            "Concurrent checkpoint"
                        )
                    }
                } catch (failure: Throwable) {
                    failures += failure
                } finally {
                    done.countDown()
                }
            }.apply { start() }
        }
        start.countDown()
        assertTrue("Concurrent journal writers did not finish", done.await(10, TimeUnit.SECONDS))
        workers.forEach { it.join(1_000) }
        assertTrue("Concurrent journal write failed: $failures", failures.isEmpty())
        assertEquals(20, first.list().size)
    }

    @Test
    fun wallClockRollbackDoesNotMakePreviouslyStoredEntriesUnreadable() {
        var now = 1_800_000_000_000L
        val store = journal("a2a_journal_clock_rollback", gate()) { now }
        val created = store.createSubmission(
            "a".repeat(64),
            "https://agent.example.com",
            "Clock rollback task"
        )
        now -= 60L * 60L * 1000L
        assertEquals(created.localId, store.list().single().localId)
        val recovered = store.recoverAfterProcessDeath().single()
        assertEquals(created.localId, recovered.localId)
        assertEquals(A2aRemoteJournalState.INTERRUPTED_NEEDS_REVIEW, recovered.state)
        assertTrue(recovered.updatedAtMillis >= created.updatedAtMillis)
        assertEquals(created.localId, store.list().single().localId)
    }

    @Test
    fun concurrentRecoveryCallersWaitUntilFirstRecoveryFinishes() {
        val app = RuntimeEnvironment.getApplication()
        val prefs = app.getSharedPreferences("a2a_recovery_guard_concurrency", Context.MODE_PRIVATE)
        prefs.edit().clear().commit()
        val owner = gate()
        val seed = A2aRemoteTaskJournal(prefs, TestCipher(), owner)
        seed.createSubmission("b".repeat(64), "https://agent.example.com", "Recovery guard test")
        val entered = CountDownLatch(1)
        val release = CountDownLatch(1)
        val journal = A2aRemoteTaskJournal(prefs, BlockingCipher(entered, release), owner)
        val guard = A2aRemoteTaskRecoveryGuard()
        val firstDone = CountDownLatch(1)
        val secondDone = CountDownLatch(1)
        val first = Thread {
            runCatching { guard.recoverOnce(journal) }
            firstDone.countDown()
        }.apply { start() }
        assertTrue("First recovery did not enter journal read", entered.await(3, TimeUnit.SECONDS))
        val second = Thread {
            runCatching { guard.recoverOnce(journal) }
            secondDone.countDown()
        }.apply { start() }
        assertFalse("Second caller returned before recovery completed", secondDone.await(200, TimeUnit.MILLISECONDS))
        release.countDown()
        assertTrue(firstDone.await(5, TimeUnit.SECONDS))
        assertTrue(secondDone.await(5, TimeUnit.SECONDS))
        first.join(1_000)
        second.join(1_000)
    }

    @Test
    fun failedRecoveryCanBeRetriedAndDoesNotPublishCompletionEarly() {
        val app = RuntimeEnvironment.getApplication()
        val prefs = app.getSharedPreferences("a2a_recovery_guard_retry", Context.MODE_PRIVATE)
        prefs.edit().clear().commit()
        val owner = gate()
        val seed = A2aRemoteTaskJournal(prefs, TestCipher(), owner)
        seed.createSubmission("c".repeat(64), "https://agent.example.com", "Recovery retry test")
        val journal = A2aRemoteTaskJournal(prefs, FailOnceCipher(), owner)
        val guard = A2aRemoteTaskRecoveryGuard()
        assertTrue(runCatching { guard.recoverOnce(journal) }.isFailure)
        val recovered = guard.recoverOnce(journal)
        assertEquals(1, recovered.size)
        assertEquals(A2aRemoteJournalState.INTERRUPTED_NEEDS_REVIEW, recovered.single().state)
    }
}
