package com.aetherai.app.agent

import android.content.SharedPreferences
import org.junit.Assert.*
import org.junit.Test

class AgentTaskCheckpointStoreTest {
    private var now = 1_000_000L
    private val prefs = MemoryPreferences()
    private val cipher = object : AgentTaskCheckpointCipher {
        override fun encrypt(plaintext: String): String = java.util.Base64.getEncoder().encodeToString(plaintext.toByteArray())
        override fun decrypt(ciphertext: String): String = String(java.util.Base64.getDecoder().decode(ciphertext))
    }
    private fun store() = AgentTaskCheckpointStore(prefs, cipher) { now }
    private fun item(id: String = "task-1", status: AgentTaskCheckpointStatus = AgentTaskCheckpointStatus.RUNNING) =
        AgentTaskCheckpoint(id, "Research and summarize public sources", status, now, now, now + 86_400_000L,
            "Two sources checked", listOf("step-1"))

    @Test fun checkpointRoundTripsWithoutPlaintextInPreferences() {
        assertTrue(store().save(item()))
        val raw = prefs.getString("encrypted_task_checkpoints_v1", "")!!
        assertFalse(raw.contains("Research and summarize public sources"))
        assertEquals("Research and summarize public sources", store().recoverAfterProcessDeath().single().goal)
    }
    @Test fun runningTaskRequiresReviewAfterRestart() {
        store().save(item())
        assertEquals(AgentTaskCheckpointStatus.INTERRUPTED_NEEDS_REVIEW, store().recoverAfterProcessDeath().single().status)
    }
    @Test fun pendingApprovalNeverSurvivesRestartAsApproval() {
        store().save(item(status = AgentTaskCheckpointStatus.AWAITING_APPROVAL))
        val recovered = store().recoverAfterProcessDeath().single()
        assertEquals(AgentTaskCheckpointStatus.INTERRUPTED_NEEDS_REVIEW, recovered.status)
        assertFalse(recovered.progressSummary.contains("approved", ignoreCase = true))
    }
    @Test fun completedTaskRemainsCompleted() {
        store().save(item(status = AgentTaskCheckpointStatus.COMPLETED))
        assertEquals(AgentTaskCheckpointStatus.COMPLETED, store().recoverAfterProcessDeath().single().status)
    }
    @Test fun expiredTasksAreDiscarded() {
        store().save(item())
        now += 8L * 24L * 60L * 60L * 1000L
        assertTrue(store().recoverAfterProcessDeath().isEmpty())
    }
    @Test fun oversizedGoalIsRejected() {
        assertThrows(IllegalArgumentException::class.java) { store().save(item().copy(goal = "x".repeat(4_001))) }
    }
    @Test fun atMostTwentyTasksAreRetained() {
        repeat(21) { index -> now += 1_000L; store().save(item("task-$index", AgentTaskCheckpointStatus.COMPLETED)) }
        val ids = store().recoverAfterProcessDeath().map { it.taskId }
        assertEquals(20, ids.size)
        assertFalse(ids.contains("task-0"))
    }
    @Test fun olderSubmittedCheckpointIsNotDroppedWhenHistoryIsFull() {
        val checkpointStore = store()
        repeat(20) { index ->
            now += 1_000L
            assertTrue(checkpointStore.save(item("newer-$index", AgentTaskCheckpointStatus.COMPLETED)))
        }
        val older = AgentTaskCheckpoint(
            taskId = "older-submitted",
            goal = "Keep this submitted checkpoint",
            status = AgentTaskCheckpointStatus.COMPLETED,
            createdAtMillis = 1_000L,
            updatedAtMillis = 1_000L,
            expiresAtMillis = 1_000L + 86_400_000L
        )
        assertTrue(checkpointStore.save(older))
        val saved = checkpointStore.listAll()
        assertEquals(20, saved.size)
        assertTrue(saved.any { it.taskId == "older-submitted" })
        assertFalse(saved.any { it.taskId == "newer-0" })
    }

    @Test fun largeCheckpointHistoryEvictsOldestUntilUtf8BudgetFits() {
        val checkpointStore = store()
        repeat(11) { index ->
            now += 1_000L
            val large = AgentTaskCheckpoint(
                taskId = "large-$index",
                goal = "界".repeat(4_000),
                status = AgentTaskCheckpointStatus.COMPLETED,
                createdAtMillis = now,
                updatedAtMillis = now,
                expiresAtMillis = now + 86_400_000L
            )
            assertTrue(checkpointStore.save(large))
        }
        val saved = checkpointStore.listAll()
        assertTrue(saved.size < 11)
        assertTrue(saved.any { it.taskId == "large-10" })
        assertFalse(saved.any { it.taskId == "large-0" })
    }

    @Test fun invalidExpiryIsRejected() {
        assertThrows(IllegalArgumentException::class.java) { store().save(item().copy(expiresAtMillis = now - 1L)) }
    }

    @Test fun recoveryGuardRunsOnlyOnceWithinOneProcess() {
        val checkpointStore = store()
        val guard = AgentTaskRecoveryGuard()
        checkpointStore.save(item("interrupted"))
        assertEquals(listOf("interrupted"), guard.recoverOnce(checkpointStore).map { it.taskId })
        val recoveredAt = checkpointStore.listAll().single().updatedAtMillis
        now += 1_000L
        checkpointStore.save(item("new-live-task"))
        assertEquals(listOf("interrupted"), guard.recoverOnce(checkpointStore).map { it.taskId })
        val records = checkpointStore.listAll().associateBy { it.taskId }
        assertEquals(recoveredAt, records.getValue("interrupted").updatedAtMillis)
        assertEquals(AgentTaskCheckpointStatus.RUNNING, records.getValue("new-live-task").status)
    }

    @Test fun taskHistoryListsCompletedAndInterruptedRecordsNewestFirst() {
        val checkpointStore = store()
        checkpointStore.save(item("completed", AgentTaskCheckpointStatus.COMPLETED))
        now += 1_000L
        checkpointStore.save(item("running", AgentTaskCheckpointStatus.RUNNING))
        val guard = AgentTaskRecoveryGuard()
        guard.recoverOnce(checkpointStore)
        val history = checkpointStore.listAll().sortedByDescending { it.updatedAtMillis }
        assertEquals(listOf("running", "completed"), history.map { it.taskId })
        assertEquals(AgentTaskCheckpointStatus.INTERRUPTED_NEEDS_REVIEW, history.first().status)
        assertEquals(AgentTaskCheckpointStatus.COMPLETED, history.last().status)
    }

    @Test fun historyRemovalCanDeleteTerminalRecordsWithoutResumingThem() {
        val checkpointStore = store()
        checkpointStore.save(item("done", AgentTaskCheckpointStatus.COMPLETED))
        assertTrue(checkpointStore.delete("done"))
        assertTrue(checkpointStore.listAll().isEmpty())
    }

    @Test fun dismissDeletesOnlyInterruptedRecoveryRecord() {
        val checkpointStore = store()
        checkpointStore.save(item("interrupted"))
        val guard = AgentTaskRecoveryGuard()
        guard.recoverOnce(checkpointStore)
        assertTrue(checkpointStore.delete("interrupted"))
        assertTrue(checkpointStore.listInterruptedForReview().isEmpty())
    }

    @Test fun executorRecorderPersistsVerifiedCompletionWithoutToolPayloads() = kotlinx.coroutines.runBlocking {
        val approval = AgentApprovalGrantManager({ it == "owner" })
        val registry = AgentToolRegistry(GuestSessionManager(), approval) { it == "owner" }
        registry.register(
            AgentToolSpec("local.read", "Read a test item.", mapOf("id" to AgentArgumentType.STRING), setOf("id"), availability = AgentToolAvailability.AVAILABLE, cost = CapabilityCost.FREE),
            AgentToolHandler { AgentToolResult(AgentToolResultStatus.SUCCEEDED, "read complete", mapOf("private" to "not stored")) }
        )
        val checkpointStore = store()
        val recorder = AgentTaskCheckpointRecorder(checkpointStore, clock = { now })
        val executor = AgentTaskExecutor(registry, AgentTaskPlanValidator(registry), clock = { now }, checkpointRecorder = recorder)
        val plan = AgentTaskPlan("task-recorded", "Read a public item", listOf(AgentTaskStep("read-1", "local.read", "Read item", mapOf("id" to "one"))))
        val result = executor.execute(plan, "owner", AgentApprovalRequester { null }, AgentToolResultVerifier { _, r -> r.status == AgentToolResultStatus.SUCCEEDED })
        assertEquals(AgentTaskStatus.COMPLETED, result.status)
        val saved = checkpointStore.listAll().single()
        assertEquals(AgentTaskCheckpointStatus.COMPLETED, saved.status)
        assertEquals(listOf("read-1"), saved.completedStepIds)
        assertFalse(saved.progressSummary.contains("private"))
    }

    @Test fun verifiedStepIsCheckpointedBeforeTheNextStepStarts() = kotlinx.coroutines.runBlocking {
        val checkpointStore = store()
        val approval = AgentApprovalGrantManager({ it == "owner" })
        val registry = AgentToolRegistry(GuestSessionManager(), approval) { it == "owner" }
        var completedStepsSeenBySecondHandler: List<String>? = null
        registry.register(
            AgentToolSpec("local.read", "Read a test item.", mapOf("id" to AgentArgumentType.STRING), setOf("id"), availability = AgentToolAvailability.AVAILABLE, cost = CapabilityCost.FREE),
            AgentToolHandler { arguments ->
                if (arguments["id"] == "two") {
                    completedStepsSeenBySecondHandler = checkpointStore.listAll().singleOrNull()?.completedStepIds
                }
                AgentToolResult(AgentToolResultStatus.SUCCEEDED, "read complete")
            }
        )
        val recorder = AgentTaskCheckpointRecorder(checkpointStore, clock = { now })
        val executor = AgentTaskExecutor(registry, AgentTaskPlanValidator(registry), clock = { now }, checkpointRecorder = recorder)
        val plan = AgentTaskPlan("task-progress", "Read two items", listOf(
            AgentTaskStep("step-1", "local.read", "Read first", mapOf("id" to "one")),
            AgentTaskStep("step-2", "local.read", "Read second", mapOf("id" to "two"), listOf("step-1"))
        ))

        val result = executor.execute(
            plan, "owner", AgentApprovalRequester { null },
            AgentToolResultVerifier { _, toolResult -> toolResult.status == AgentToolResultStatus.SUCCEEDED }
        )

        assertEquals(AgentTaskStatus.COMPLETED, result.status)
        assertEquals(listOf("step-1"), completedStepsSeenBySecondHandler)
        assertEquals(listOf("step-1", "step-2"), checkpointStore.listAll().single().completedStepIds)
    }

}

private class MemoryPreferences : SharedPreferences {
    private val values = mutableMapOf<String, Any>()
    override fun getAll(): MutableMap<String, *> = values.toMutableMap()
    override fun getString(key: String, defValue: String?): String? = values[key] as? String ?: defValue
    override fun getStringSet(key: String, defValues: MutableSet<String>?): MutableSet<String>? = (values[key] as? Set<String>)?.toMutableSet() ?: defValues?.toMutableSet()
    override fun getInt(key: String, defValue: Int): Int = values[key] as? Int ?: defValue
    override fun getLong(key: String, defValue: Long): Long = values[key] as? Long ?: defValue
    override fun getFloat(key: String, defValue: Float): Float = values[key] as? Float ?: defValue
    override fun getBoolean(key: String, defValue: Boolean): Boolean = values[key] as? Boolean ?: defValue
    override fun contains(key: String): Boolean = values.containsKey(key)
    override fun edit(): SharedPreferences.Editor = MemoryEditor()
    override fun registerOnSharedPreferenceChangeListener(listener: SharedPreferences.OnSharedPreferenceChangeListener?) = Unit
    override fun unregisterOnSharedPreferenceChangeListener(listener: SharedPreferences.OnSharedPreferenceChangeListener?) = Unit
    private inner class MemoryEditor : SharedPreferences.Editor {
        private val updates = mutableMapOf<String, Any?>()
        override fun putString(key: String, value: String?): SharedPreferences.Editor = apply { updates[key] = value }
        override fun putStringSet(key: String, values: MutableSet<String>?): SharedPreferences.Editor = apply { updates[key] = values }
        override fun putInt(key: String, value: Int): SharedPreferences.Editor = apply { updates[key] = value }
        override fun putLong(key: String, value: Long): SharedPreferences.Editor = apply { updates[key] = value }
        override fun putFloat(key: String, value: Float): SharedPreferences.Editor = apply { updates[key] = value }
        override fun putBoolean(key: String, value: Boolean): SharedPreferences.Editor = apply { updates[key] = value }
        override fun remove(key: String): SharedPreferences.Editor = apply { updates[key] = null }
        override fun clear(): SharedPreferences.Editor = apply { values.clear() }
        override fun commit(): Boolean { apply(); return true }
        override fun apply() { updates.forEach { (key, value) -> if (value == null) values.remove(key) else values[key] = value!! } }
    }
}
