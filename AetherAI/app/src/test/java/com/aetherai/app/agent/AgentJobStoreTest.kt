package com.aetherai.app.agent

import android.content.SharedPreferences
import org.junit.Assert.*
import org.junit.Test
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.ConcurrentHashMap

class AgentJobStoreTest {
    private var now = 2_000_000L
    private val prefs = JobTestPreferences()
    private val cipher = object : AgentTaskCheckpointCipher {
        override fun encrypt(plaintext: String) = java.util.Base64.getEncoder().encodeToString(plaintext.toByteArray())
        override fun decrypt(ciphertext: String) = String(java.util.Base64.getDecoder().decode(ciphertext))
    }
    private fun store() = AgentJobStore(prefs, cipher) { now }


    @Test fun corruptCiphertextFailsClosedAndPreservesOriginalBytes() {
        val original = "opaque-corrupt-ciphertext"
        prefs.edit().putString("encrypted_agent_jobs_v1", original).commit()
        val brokenCipher = object : AgentTaskCheckpointCipher {
            override fun encrypt(plaintext: String) = plaintext
            override fun decrypt(ciphertext: String): String = throw SecurityException("authentication tag mismatch")
        }
        val protectedStore = AgentJobStore(prefs, brokenCipher) { now }
        val failure = assertThrows(AgentJobStoreReadException::class.java) { protectedStore.list() }
        assertTrue(failure.message!!.contains("Existing data was preserved"))
        assertEquals(original, prefs.getString("encrypted_agent_jobs_v1", null))
        assertThrows(AgentJobStoreReadException::class.java) { protectedStore.enqueue("Do not overwrite damaged state") }
        assertEquals(original, prefs.getString("encrypted_agent_jobs_v1", null))
    }

    @Test fun malformedDecryptedPayloadFailsClosedWithoutResettingCiphertext() {
        val original = "encrypted-malformed-payload"
        prefs.edit().putString("encrypted_agent_jobs_v1", original).commit()
        val malformedCipher = object : AgentTaskCheckpointCipher {
            override fun encrypt(plaintext: String) = plaintext
            override fun decrypt(ciphertext: String) = "not-json"
        }
        val protectedStore = AgentJobStore(prefs, malformedCipher) { now }
        assertThrows(AgentJobStoreReadException::class.java) { protectedStore.list() }
        assertEquals(original, prefs.getString("encrypted_agent_jobs_v1", null))
    }

    @Test fun separateStoreInstancesCannotOverwriteConcurrentInboxEnqueues() {
        val sharedPrefs = JobTestPreferences(readDelayMillis = 40)
        val firstStore = AgentJobStore(sharedPrefs, cipher) { now }
        val secondStore = AgentJobStore(sharedPrefs, cipher) { now }
        val start = CountDownLatch(1)
        val executor = Executors.newFixedThreadPool(2)
        try {
            val first = executor.submit {
                start.await()
                repeat(10) { firstStore.enqueue("Foreground job $it") }
            }
            val second = executor.submit {
                start.await()
                repeat(10) { secondStore.enqueue("Worker job $it") }
            }
            start.countDown()
            first.get(20, TimeUnit.SECONDS)
            second.get(20, TimeUnit.SECONDS)
            assertEquals(20, firstStore.list().size)
            assertEquals(20, secondStore.list().size)
        } finally {
            executor.shutdownNow()
        }
    }

    @Test fun metadataIsEncryptedAndRoundTrips() {
        val job = store().enqueue("Research public sources")
        assertFalse(prefs.getString("encrypted_agent_jobs_v1", "")!!.contains("Research public sources"))
        assertEquals(AgentJobStatus.QUEUED, store().get(job.jobId)?.status)
    }

    @Test fun invalidTransitionsAreRejectedAndRunningAttemptsAreCounted() {
        val job = store().enqueue("Research")
        assertFalse(store().transition(job.jobId, AgentJobStatus.COMPLETED, "skip execution"))
        assertTrue(store().transition(job.jobId, AgentJobStatus.READY_FOR_OWNER, "owner review"))
        assertTrue(store().transition(job.jobId, AgentJobStatus.RUNNING, "foreground execution"))
        assertEquals(1, store().get(job.jobId)?.attempts)
    }

    @Test fun processRecoveryGuardRunsOnceAndRequiresReview() {
        val job = store().enqueue("Recover this request")
        assertTrue(store().transition(job.jobId, AgentJobStatus.READY_FOR_OWNER, "ready"))
        val guard = AgentJobRecoveryGuard()
        assertEquals(AgentJobStatus.NEEDS_REVIEW, guard.recoverOnce(store()).single().status)
        assertTrue(store().transition(job.jobId, AgentJobStatus.QUEUED, "owner requested fresh review"))
        assertEquals(AgentJobStatus.QUEUED, guard.recoverOnce(store()).single().status)
    }


    @Test fun queuedInboxItemCanBecomeReadyWithoutStartingExecution() {
        val job = store().enqueue("Review this request later")
        assertTrue(store().transition(job.jobId, AgentJobStatus.READY_FOR_OWNER, "owner review"))
        val ready = store().get(job.jobId)!!
        assertEquals(AgentJobStatus.READY_FOR_OWNER, ready.status)
        assertEquals(0, ready.attempts)
    }

    @Test fun waitingInboxItemCanBecomeReadyWhenOwnerReturns() {
        val job = store().enqueue("Review after owner returns")
        assertTrue(store().transition(job.jobId, AgentJobStatus.WAITING_FOR_OWNER, "owner inactive"))
        assertTrue(store().transition(job.jobId, AgentJobStatus.READY_FOR_OWNER, "owner returned"))
        val ready = store().get(job.jobId)!!
        assertEquals(AgentJobStatus.READY_FOR_OWNER, ready.status)
        assertEquals(0, ready.attempts)
    }

    @Test fun processDeathRequiresReviewAndNeverReplays() {
        val job = store().enqueue("Research")
        store().transition(job.jobId, AgentJobStatus.READY_FOR_OWNER, "ready")
        store().transition(job.jobId, AgentJobStatus.RUNNING, "running")
        val recovered = store().recoverAfterProcessDeath().single()
        assertEquals(AgentJobStatus.NEEDS_REVIEW, recovered.status)
        assertTrue(recovered.summary.contains("fresh plan"))
        assertEquals(AgentJobStatus.NEEDS_REVIEW, recovered.events.last().to)
    }

    @Test fun waitingOwnerStateIsNotPromotedDuringRecovery() {
        val job = store().enqueue("Research")
        store().transition(job.jobId, AgentJobStatus.WAITING_FOR_OWNER, "inactive")
        assertEquals(AgentJobStatus.WAITING_FOR_OWNER, store().recoverAfterProcessDeath().single().status)
    }

    @Test fun expiredJobsAreHidden() {
        store().enqueue("Research")
        now += 8L * 24 * 60 * 60 * 1000
        assertTrue(store().list().isEmpty())
    }

    @Test fun capacityLimitRejectsOverflowWithoutEvictingExistingJobs() {
        val ids = mutableListOf<String>()
        repeat(20) { now += 1_000; ids += store().enqueue("Job $it").jobId }
        val before = store().list().map { it.jobId }.toSet()
        assertThrows(IllegalStateException::class.java) { store().enqueue("Overflow") }
        assertEquals(20, store().list().size)
        assertEquals(before, store().list().map { it.jobId }.toSet())
        assertTrue(ids.all { store().get(it) != null })
    }

    @Test fun eventHistoryIsBounded() {
        val job = store().enqueue("Research")
        repeat(12) {
            store().transition(job.jobId, AgentJobStatus.SCHEDULED, "scheduled")
            store().transition(job.jobId, AgentJobStatus.WAITING_FOR_OWNER, "waiting")
            store().transition(job.jobId, AgentJobStatus.READY_FOR_OWNER, "ready")
            store().transition(job.jobId, AgentJobStatus.PAUSED, "paused")
            store().transition(job.jobId, AgentJobStatus.QUEUED, "queued")
        }
        assertTrue(store().get(job.jobId)!!.events.size <= 30)
    }

    @Test fun onlyTerminalJobsCanBeDeleted() {
        val job = store().enqueue("Research")
        assertFalse(store().deleteTerminal(job.jobId))
        store().transition(job.jobId, AgentJobStatus.READY_FOR_OWNER, "ready")
        store().transition(job.jobId, AgentJobStatus.RUNNING, "running")
        store().transition(job.jobId, AgentJobStatus.COMPLETED, "verified")
        assertTrue(store().deleteTerminal(job.jobId))
    }

    @Test fun backgroundSliceRequiresOwnerReadOnlyAndIdempotent() {
        assertFalse(AgentJobSchedulingPolicy.allowBackgroundSlice(false, true, true))
        assertFalse(AgentJobSchedulingPolicy.allowBackgroundSlice(true, false, true))
        assertFalse(AgentJobSchedulingPolicy.allowBackgroundSlice(true, true, false))
        assertTrue(AgentJobSchedulingPolicy.allowBackgroundSlice(true, true, true))
    }

    @Test fun uniqueWorkNameIsStableAndRejectsUnsafeIds() {
        assertEquals("nous_agent_job_v1_job-123", AgentJobSchedulingPolicy.uniqueWorkName("job-123"))
        assertThrows(IllegalArgumentException::class.java) { AgentJobSchedulingPolicy.uniqueWorkName("../bad") }
    }


    @Test
    fun backgroundWakeDoesNotReadPrivateJobWithoutActiveOwnerSession() {
        assertFalse(AgentJobWakePolicy.shouldReadOwnerJob(ownerSessionActive = false))
        assertTrue(AgentJobWakePolicy.shouldReadOwnerJob(ownerSessionActive = true))
    }

    @Test
    fun backgroundWakeOnlyMovesJobToOwnerReviewAndNeverExecution() {
        val active = AgentJobWakePolicy.forOwnerSession(ownerSessionActive = true)
        assertEquals(AgentJobStatus.READY_FOR_OWNER, active.status)
        assertTrue(active.summary.contains("no model or tool was executed"))
        assertFalse(active.status in setOf(AgentJobStatus.RUNNING, AgentJobStatus.COMPLETED))

        val inactive = AgentJobWakePolicy.forOwnerSession(ownerSessionActive = false)
        assertEquals(AgentJobStatus.WAITING_FOR_OWNER, inactive.status)
        assertFalse(inactive.status in setOf(AgentJobStatus.RUNNING, AgentJobStatus.COMPLETED))
    }
}

private class JobTestPreferences(private val readDelayMillis: Long = 0L) : SharedPreferences {
    private val values = ConcurrentHashMap<String, Any>()
    override fun getAll(): MutableMap<String, *> = values.toMutableMap()
    override fun getString(key: String, defValue: String?): String? {
        val value = values[key] as? String ?: defValue
        if (readDelayMillis > 0L && key == "encrypted_agent_jobs_v1") Thread.sleep(readDelayMillis)
        return value
    }
    override fun getStringSet(key: String, defValues: MutableSet<String>?): MutableSet<String>? = (values[key] as? Set<String>)?.toMutableSet() ?: defValues?.toMutableSet()
    override fun getInt(key: String, defValue: Int) = values[key] as? Int ?: defValue
    override fun getLong(key: String, defValue: Long) = values[key] as? Long ?: defValue
    override fun getFloat(key: String, defValue: Float) = values[key] as? Float ?: defValue
    override fun getBoolean(key: String, defValue: Boolean) = values[key] as? Boolean ?: defValue
    override fun contains(key: String) = values.containsKey(key)
    override fun edit(): SharedPreferences.Editor = Editor()
    override fun registerOnSharedPreferenceChangeListener(listener: SharedPreferences.OnSharedPreferenceChangeListener?) = Unit
    override fun unregisterOnSharedPreferenceChangeListener(listener: SharedPreferences.OnSharedPreferenceChangeListener?) = Unit
    private inner class Editor : SharedPreferences.Editor {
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
