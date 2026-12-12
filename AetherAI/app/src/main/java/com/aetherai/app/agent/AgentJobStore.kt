package com.aetherai.app.agent

import android.content.Context
import android.content.SharedPreferences
import androidx.work.BackoffPolicy
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.aetherai.app.SecureKeyVault
import com.aetherai.app.data.OwnerAccessController
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID
import java.util.concurrent.TimeUnit

enum class AgentJobStatus {
    QUEUED, SCHEDULED, WAITING_FOR_OWNER, READY_FOR_OWNER, RUNNING, PAUSED,
    NEEDS_REVIEW, COMPLETED, PARTIALLY_COMPLETED, FAILED, CANCELLED
}
/**
 * Signals that encrypted job state could not be authenticated or validated.
 * The original ciphertext is deliberately retained; callers must not reset the store.
 */
class AgentJobStoreReadException(message: String, cause: Throwable) :
    IllegalStateException(message, cause)

data class AgentJobEvent(val id: String, val from: AgentJobStatus?, val to: AgentJobStatus, val at: Long, val summary: String)
data class AgentJobRecord(
    val jobId: String, val goal: String, val status: AgentJobStatus,
    val createdAt: Long, val updatedAt: Long, val expiresAt: Long,
    val attempts: Int = 0, val summary: String = "", val events: List<AgentJobEvent> = emptyList()
)

class SecureAgentJobCipher(context: Context) : AgentTaskCheckpointCipher {
    private val app = context.applicationContext
    override fun encrypt(plaintext: String) = SecureKeyVault.encryptLocalData(app, "agent_jobs_v1", plaintext)
    override fun decrypt(ciphertext: String) = SecureKeyVault.decryptLocalData(app, "agent_jobs_v1", ciphertext)
}

/** Encrypted business state is authoritative; WorkManager is only a bounded wake-up scheduler. */
class AgentJobStore(
    private val prefs: SharedPreferences,
    private val cipher: AgentTaskCheckpointCipher,
    private val clock: () -> Long = { System.currentTimeMillis() }
) {
    companion object {
        private const val KEY = "encrypted_agent_jobs_v1"
        private val PROCESS_LOCK = Any()
        private const val MAX_JOBS = 20
        private const val MAX_EVENTS = 30
        private const val MAX_GOAL = 4_000
        private const val MAX_SUMMARY = 500
        private const val TTL = 7L * 24 * 60 * 60 * 1000
        private val transitions = mapOf(
            AgentJobStatus.QUEUED to setOf(AgentJobStatus.SCHEDULED, AgentJobStatus.WAITING_FOR_OWNER, AgentJobStatus.READY_FOR_OWNER, AgentJobStatus.PAUSED, AgentJobStatus.CANCELLED, AgentJobStatus.FAILED),
            AgentJobStatus.SCHEDULED to setOf(AgentJobStatus.WAITING_FOR_OWNER, AgentJobStatus.READY_FOR_OWNER, AgentJobStatus.PAUSED, AgentJobStatus.CANCELLED, AgentJobStatus.FAILED),
            AgentJobStatus.WAITING_FOR_OWNER to setOf(AgentJobStatus.READY_FOR_OWNER, AgentJobStatus.PAUSED, AgentJobStatus.NEEDS_REVIEW, AgentJobStatus.CANCELLED),
            AgentJobStatus.READY_FOR_OWNER to setOf(AgentJobStatus.RUNNING, AgentJobStatus.PAUSED, AgentJobStatus.NEEDS_REVIEW, AgentJobStatus.CANCELLED),
            AgentJobStatus.RUNNING to setOf(AgentJobStatus.WAITING_FOR_OWNER, AgentJobStatus.PAUSED, AgentJobStatus.NEEDS_REVIEW, AgentJobStatus.COMPLETED, AgentJobStatus.PARTIALLY_COMPLETED, AgentJobStatus.FAILED, AgentJobStatus.CANCELLED),
            AgentJobStatus.PAUSED to setOf(AgentJobStatus.QUEUED, AgentJobStatus.CANCELLED),
            AgentJobStatus.NEEDS_REVIEW to setOf(AgentJobStatus.QUEUED, AgentJobStatus.CANCELLED)
        )
        fun create(context: Context): AgentJobStore {
            val app = context.applicationContext
            return AgentJobStore(app.getSharedPreferences("nous_agent_jobs_v1", Context.MODE_PRIVATE), SecureAgentJobCipher(app))
        }
    }

    /** Every read-modify-write transaction is process-wide serialized across store instances. */
    private inline fun <T> withProcessLock(block: () -> T): T = synchronized(PROCESS_LOCK, block)

    fun enqueue(goal: String): AgentJobRecord = withProcessLock {
        require(goal.isNotBlank() && goal.length <= MAX_GOAL)
        val now = clock()
        val job = AgentJobRecord(UUID.randomUUID().toString(), goal.trim(), AgentJobStatus.QUEUED, now, now, now + TTL,
            summary = "Queued; execution requires a fresh owner-session check.")
            .event(null, AgentJobStatus.QUEUED, now, "Created by owner request.")
        val retained = read().filter { it.expiresAt > now }
        check(retained.size < MAX_JOBS) {
            "Agent job capacity reached; delete a terminal job before creating another."
        }
        check(write(retained + job))
        job
    }

    fun transition(id: String, next: AgentJobStatus, summary: String): Boolean = withProcessLock {
        require(summary.length <= MAX_SUMMARY)
        val items = read().filter { it.expiresAt > clock() }
        val old = items.firstOrNull { it.jobId == id } ?: return@withProcessLock false
        if (next !in transitions[old.status].orEmpty()) return@withProcessLock false
        val attempts = old.attempts + if (next == AgentJobStatus.RUNNING) 1 else 0
        if (attempts > 20) return@withProcessLock false
        val now = clock().coerceAtLeast(old.updatedAt)
        val changed = old.copy(status = next, updatedAt = now, attempts = attempts, summary = summary)
            .event(old.status, next, now, summary)
        write(items.map { if (it.jobId == id) changed else it })
    }

    /** Process death never resumes execution; owner must review and create a fresh plan. */
    fun recoverAfterProcessDeath(): List<AgentJobRecord> = withProcessLock {
        val now = clock()
        val items = read().filter { it.expiresAt > now }
        val recovered = items.map { job ->
            if (job.status == AgentJobStatus.RUNNING || job.status == AgentJobStatus.READY_FOR_OWNER) {
                val at = now.coerceAtLeast(job.updatedAt)
                job.copy(status = AgentJobStatus.NEEDS_REVIEW, updatedAt = at,
                    summary = "Interrupted by restart. Review and create a fresh plan before continuing.")
                    .event(job.status, AgentJobStatus.NEEDS_REVIEW, at, "No replay occurred; owner review required.")
            } else job
        }
        if (recovered != items) check(write(recovered))
        recovered
    }

    fun get(id: String): AgentJobRecord? = withProcessLock {
        read().firstOrNull { it.jobId == id && it.expiresAt > clock() }
    }
    fun list(): List<AgentJobRecord> = withProcessLock {
        read().filter { it.expiresAt > clock() }.sortedByDescending { it.updatedAt }
    }
    fun clearExpired(): Boolean = withProcessLock {
        write(read().filter { it.expiresAt > clock() })
    }

    fun deleteTerminal(id: String): Boolean = withProcessLock {
        val items = read()
        val job = items.firstOrNull { it.jobId == id } ?: return@withProcessLock false
        if (job.status !in setOf(AgentJobStatus.COMPLETED, AgentJobStatus.PARTIALLY_COMPLETED, AgentJobStatus.FAILED, AgentJobStatus.CANCELLED)) return@withProcessLock false
        write(items.filterNot { it.jobId == id })
    }

    private fun AgentJobRecord.event(from: AgentJobStatus?, to: AgentJobStatus, at: Long, summary: String) =
        copy(events = (events + AgentJobEvent(UUID.randomUUID().toString(), from, to, at, summary.take(MAX_SUMMARY))).takeLast(MAX_EVENTS))

    private fun validate(j: AgentJobRecord) {
        require(j.jobId.isNotBlank() && j.jobId.length <= 128 && j.goal.isNotBlank() && j.goal.length <= MAX_GOAL)
        require(j.summary.length <= MAX_SUMMARY && j.createdAt > 0 && j.updatedAt >= j.createdAt)
        require(j.expiresAt > j.updatedAt && j.expiresAt - j.createdAt <= TTL && j.attempts in 0..20 && j.events.size <= MAX_EVENTS)
        require(j.events.all { it.id.isNotBlank() && it.id.length <= 128 && it.summary.length <= MAX_SUMMARY })
    }

    private fun read(): List<AgentJobRecord> {
        val encrypted = prefs.getString(KEY, null).orEmpty()
        if (encrypted.isBlank()) return emptyList()
        return try {
            require(encrypted.length <= 200_000)
            val plain = cipher.decrypt(encrypted)
            require(plain.toByteArray(Charsets.UTF_8).size <= 128 * 1024)
            val array = JSONArray(plain)
            require(array.length() <= MAX_JOBS)
            (0 until array.length()).map { i ->
                val o = array.getJSONObject(i)
                val e = o.optJSONArray("events") ?: JSONArray()
                AgentJobRecord(
                    o.getString("jobId"), o.getString("goal"), AgentJobStatus.valueOf(o.getString("status")),
                    o.getLong("createdAt"), o.getLong("updatedAt"), o.getLong("expiresAt"),
                    o.optInt("attempts", 0), o.optString("summary", "").take(MAX_SUMMARY),
                    (0 until minOf(e.length(), MAX_EVENTS)).map { n ->
                        val v = e.getJSONObject(n)
                        AgentJobEvent(v.getString("id"), v.optString("from", "").takeIf { it.isNotBlank() }?.let { AgentJobStatus.valueOf(it) },
                            AgentJobStatus.valueOf(v.getString("to")), v.getLong("at"), v.optString("summary", "").take(MAX_SUMMARY))
                    }
                ).also(::validate)
            }
        } catch (ex: Exception) {
            throw AgentJobStoreReadException(
                "Encrypted agent-job state could not be authenticated or validated. Existing data was preserved; no automatic reset was performed.",
                ex
            )
        }
    }

    private fun write(items: List<AgentJobRecord>): Boolean {
        require(items.size <= MAX_JOBS)
        items.forEach(::validate)
        val json = JSONArray().apply { items.forEach { j -> put(JSONObject().apply {
            put("jobId", j.jobId); put("goal", j.goal); put("status", j.status.name)
            put("createdAt", j.createdAt); put("updatedAt", j.updatedAt); put("expiresAt", j.expiresAt)
            put("attempts", j.attempts); put("summary", j.summary)
            put("events", JSONArray().apply { j.events.takeLast(MAX_EVENTS).forEach { e -> put(JSONObject().apply {
                put("id", e.id); put("from", e.from?.name ?: ""); put("to", e.to.name); put("at", e.at); put("summary", e.summary)
            }) } })
        }) } }.toString()
        require(json.toByteArray(Charsets.UTF_8).size <= 128 * 1024)
        val encrypted = cipher.encrypt(json)
        require(encrypted.length <= 200_000)
        return prefs.edit().putString(KEY, encrypted).commit()
    }
}

internal object AgentJobSchedulingPolicy {
    fun uniqueWorkName(id: String): String {
        require(id.matches(Regex("[A-Za-z0-9_-]{1,128}")))
        return "nous_agent_job_v1_$id"
    }
    fun allowBackgroundSlice(ownerActive: Boolean, readOnly: Boolean, idempotent: Boolean) =
        ownerActive && readOnly && idempotent
}

/** Wakes a job for explicit foreground review; it never executes tools or model-generated plans. */
data class AgentJobWakeDecision(val status: AgentJobStatus, val summary: String)

object AgentJobWakePolicy {
    /** Private job payloads must not be decrypted while the owner session is inactive. */
    fun shouldReadOwnerJob(ownerSessionActive: Boolean): Boolean = ownerSessionActive

    /** A background wake can only request foreground owner review; it never starts execution. */
    fun forOwnerSession(ownerSessionActive: Boolean): AgentJobWakeDecision =
        if (ownerSessionActive) {
            AgentJobWakeDecision(
                AgentJobStatus.READY_FOR_OWNER,
                "Ready for explicit foreground owner review; no model or tool was executed."
            )
        } else {
            AgentJobWakeDecision(
                AgentJobStatus.WAITING_FOR_OWNER,
                "Wake skipped because owner session is inactive. Reopen NOUS to review."
            )
        }
}

class AgentJobWakeWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val id = inputData.getString(INPUT_JOB_ID)?.takeIf { it.isNotBlank() } ?: return Result.failure()
        // Do not even decrypt/read the owner's private job record while the owner
        // session is inactive (including guest/locked state). Leave it queued; the
        // foreground owner inbox will reconcile it when NOUS is reopened.
        if (!AgentJobWakePolicy.shouldReadOwnerJob(
                OwnerAccessController.isOwnerSessionActive(applicationContext)
            )
        ) {
            return Result.success(workDataOf("agent_job_state" to "owner_inactive_private_read_skipped"))
        }
        val store = AgentJobStore.create(applicationContext)
        val job = try {
            store.get(id)
        } catch (_: AgentJobStoreReadException) {
            // Do not delete/reset the ciphertext or retry a non-actionable corrupt record.
            return Result.failure(workDataOf("agent_job_store_state" to "unreadable_preserved"))
        } ?: return Result.success()
        if (job.status !in setOf(AgentJobStatus.QUEUED, AgentJobStatus.SCHEDULED)) return Result.success()
        // Revalidate after the read to avoid transitioning a private job if the owner
        // session expired while the encrypted record was being loaded.
        if (!AgentJobWakePolicy.shouldReadOwnerJob(
                OwnerAccessController.isOwnerSessionActive(applicationContext)
            )
        ) {
            return Result.success(workDataOf("agent_job_state" to "owner_session_expired_after_read"))
        }
        val decision = AgentJobWakePolicy.forOwnerSession(ownerSessionActive = true)
        return if (store.transition(id, decision.status, decision.summary)) Result.success() else Result.retry()
    }
    companion object { const val INPUT_JOB_ID = "agent_job_id" }
}

class AgentJobRecoveryGuard {
    private var recovered = false

    @Synchronized
    fun recoverOnce(store: AgentJobStore): List<AgentJobRecord> {
        if (!recovered) {
            store.recoverAfterProcessDeath()
            recovered = true
        }
        return store.list()
    }
}

object AgentJobScheduler {
    fun enqueue(context: Context, id: String) {
        val request = OneTimeWorkRequestBuilder<AgentJobWakeWorker>()
            .setInputData(workDataOf(AgentJobWakeWorker.INPUT_JOB_ID to id))
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.SECONDS).build()
        WorkManager.getInstance(context.applicationContext).enqueueUniqueWork(
            AgentJobSchedulingPolicy.uniqueWorkName(id), ExistingWorkPolicy.KEEP, request)
    }
    fun cancel(context: Context, id: String) {
        WorkManager.getInstance(context.applicationContext).cancelUniqueWork(AgentJobSchedulingPolicy.uniqueWorkName(id))
    }
}
