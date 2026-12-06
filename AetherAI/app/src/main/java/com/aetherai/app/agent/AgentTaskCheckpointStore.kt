package com.aetherai.app.agent

import android.content.Context
import android.content.SharedPreferences
import com.aetherai.app.SecureKeyVault
import org.json.JSONArray
import org.json.JSONObject

/** Cipher boundary allows deterministic JVM tests without Android Keystore. */
interface AgentTaskCheckpointCipher {
    fun encrypt(plaintext: String): String
    fun decrypt(ciphertext: String): String
}

class SecureAgentTaskCheckpointCipher(context: Context) : AgentTaskCheckpointCipher {
    private val appContext = context.applicationContext
    override fun encrypt(plaintext: String): String =
        SecureKeyVault.encryptLocalData(appContext, PURPOSE, plaintext)
    override fun decrypt(ciphertext: String): String =
        SecureKeyVault.decryptLocalData(appContext, PURPOSE, ciphertext)
    companion object { private const val PURPOSE = "agent_task_checkpoints_v1" }
}

enum class AgentTaskCheckpointStatus {
    DRAFT, PLANNING, VALIDATING, AWAITING_APPROVAL, READY, RUNNING, VERIFYING,
    COMPLETED, PARTIALLY_COMPLETED, FAILED, CANCELLED, BLOCKED, NEEDS_USER_INPUT,
    INTERRUPTED_NEEDS_REVIEW
}

data class AgentTaskCheckpoint(
    val taskId: String,
    val goal: String,
    val status: AgentTaskCheckpointStatus,
    val createdAtMillis: Long,
    val updatedAtMillis: Long,
    val expiresAtMillis: Long,
    val progressSummary: String = "",
    val completedStepIds: List<String> = emptyList()
)

/**
 * Stores only encrypted intent/progress metadata. It deliberately has no fields
 * for approval grants, owner-session IDs, credentials, tool arguments or outputs.
 */
class AgentTaskCheckpointStore(
    private val preferences: SharedPreferences,
    private val cipher: AgentTaskCheckpointCipher,
    private val clock: () -> Long = { System.currentTimeMillis() }
) {
    companion object {
        private const val KEY = "encrypted_task_checkpoints_v1"
        private const val MAX_TASKS = 20
        private const val MAX_GOAL_CHARS = 4_000
        private const val MAX_SUMMARY_CHARS = 500
        private const val MAX_STEPS = 12
        private const val MAX_PLAINTEXT_BYTES = 128 * 1024
        private const val MAX_TTL_MILLIS = 7L * 24L * 60L * 60L * 1000L

        fun create(context: Context): AgentTaskCheckpointStore {
            val app = context.applicationContext
            return AgentTaskCheckpointStore(
                app.getSharedPreferences("nous_agent_task_checkpoints_v1", Context.MODE_PRIVATE),
                SecureAgentTaskCheckpointCipher(app)
            )
        }
    }

    @Synchronized
    fun save(checkpoint: AgentTaskCheckpoint): Boolean {
        val now = clock()
        val current = readStored()
        val existing = current.firstOrNull { it.taskId == checkpoint.taskId && it.expiresAtMillis > now }
        val normalized = if (existing == null) checkpoint else checkpoint.copy(
            createdAtMillis = existing.createdAtMillis,
            expiresAtMillis = existing.expiresAtMillis
        )
        validate(normalized)
        val retained = current.filter { it.expiresAtMillis > now && it.taskId != normalized.taskId }
            .sortedByDescending { it.updatedAtMillis }
            .take(MAX_TASKS - 1)
        val next = (retained + normalized).sortedByDescending { it.updatedAtMillis }.toMutableList()
        // Preserve the checkpoint being saved while evicting the oldest history until the
        // UTF-8 encrypted-store payload fits the persisted plaintext budget.
        while (next.size > 1 && encodePayload(next).toByteArray(Charsets.UTF_8).size > MAX_PLAINTEXT_BYTES) {
            val oldest = next.filterNot { it.taskId == normalized.taskId }.minByOrNull { it.updatedAtMillis }
                ?: break
            next.removeAll { it.taskId == oldest.taskId }
        }
        if (encodePayload(next).toByteArray(Charsets.UTF_8).size > MAX_PLAINTEXT_BYTES) return false
        return writeStored(next)
    }

    /** Active or approval-waiting work is recovered for review, never auto-resumed. */
    @Synchronized
    fun recoverAfterProcessDeath(): List<AgentTaskCheckpoint> {
        val now = clock()
        val retained = readStored().filter { it.expiresAtMillis > now }
        val recovered = retained.map { item ->
            if (item.status in setOf(
                    AgentTaskCheckpointStatus.DRAFT,
                    AgentTaskCheckpointStatus.PLANNING,
                    AgentTaskCheckpointStatus.VALIDATING,
                    AgentTaskCheckpointStatus.AWAITING_APPROVAL,
                    AgentTaskCheckpointStatus.READY,
                    AgentTaskCheckpointStatus.RUNNING,
                    AgentTaskCheckpointStatus.VERIFYING
                )
            ) item.copy(
                status = AgentTaskCheckpointStatus.INTERRUPTED_NEEDS_REVIEW,
                updatedAtMillis = now,
                progressSummary = "Interrupted by app/process restart. Review before taking further action."
            ) else item
        }
        if (recovered != retained) check(writeStored(recovered)) { "Could not persist recovered task state." }
        return recovered
    }

    /** Returns only unexpired interrupted records; never exposes active task payloads. */
    @Synchronized
    fun listInterruptedForReview(): List<AgentTaskCheckpoint> = readStored().filter {
        it.expiresAtMillis > clock() && it.status == AgentTaskCheckpointStatus.INTERRUPTED_NEEDS_REVIEW
    }

    /** Read-only snapshot used by focused persistence tests and recovery coordination. */
    @Synchronized
    fun listAll(): List<AgentTaskCheckpoint> = readStored().filter { it.expiresAtMillis > clock() }

    @Synchronized
    fun delete(taskId: String): Boolean {
        require(taskId.isNotBlank() && taskId.length <= 128)
        return writeStored(readStored().filterNot { it.taskId == taskId })
    }

    @Synchronized
    fun clearExpired(): Boolean = writeStored(readStored().filter { it.expiresAtMillis > clock() })

    private fun validate(item: AgentTaskCheckpoint) {
        val now = clock()
        require(item.taskId.isNotBlank() && item.taskId.length <= 128)
        require(item.goal.isNotBlank() && item.goal.length <= MAX_GOAL_CHARS)
        require(item.progressSummary.length <= MAX_SUMMARY_CHARS)
        require(item.completedStepIds.size <= MAX_STEPS && item.completedStepIds.all { it.isNotBlank() && it.length <= 64 })
        require(item.createdAtMillis > 0L && item.updatedAtMillis >= item.createdAtMillis)
        require(item.updatedAtMillis <= now + 60_000L)
        require(item.expiresAtMillis > now && item.expiresAtMillis > item.updatedAtMillis)
        require(item.expiresAtMillis - item.createdAtMillis <= MAX_TTL_MILLIS)
    }

    private fun readStored(): List<AgentTaskCheckpoint> {
        val encrypted = preferences.getString(KEY, null).orEmpty()
        if (encrypted.isBlank()) return emptyList()
        require(encrypted.length <= 200_000) { "Encrypted task checkpoint store exceeds its size limit." }
        val plaintext = cipher.decrypt(encrypted)
        require(plaintext.toByteArray(Charsets.UTF_8).size <= MAX_PLAINTEXT_BYTES) {
            "Task checkpoint store exceeds its size limit."
        }
        val array = JSONArray(plaintext)
        require(array.length() <= MAX_TASKS) { "Task checkpoint store contains too many records." }
        return (0 until array.length()).map { index ->
            val obj = array.getJSONObject(index)
            AgentTaskCheckpoint(
                taskId = obj.getString("taskId"),
                goal = obj.getString("goal"),
                status = AgentTaskCheckpointStatus.valueOf(obj.getString("status")),
                createdAtMillis = obj.getLong("createdAtMillis"),
                updatedAtMillis = obj.getLong("updatedAtMillis"),
                expiresAtMillis = obj.getLong("expiresAtMillis"),
                progressSummary = obj.optString("progressSummary", "").take(MAX_SUMMARY_CHARS),
                completedStepIds = obj.optJSONArray("completedStepIds")?.let { steps ->
                    (0 until minOf(steps.length(), MAX_STEPS)).map { steps.getString(it).take(64) }
                }.orEmpty()
            )
        }
    }

    private fun encodePayload(items: List<AgentTaskCheckpoint>): String = JSONArray().apply {
        items.forEach { item ->
            put(JSONObject().apply {
                put("taskId", item.taskId)
                put("goal", item.goal)
                put("status", item.status.name)
                put("createdAtMillis", item.createdAtMillis)
                put("updatedAtMillis", item.updatedAtMillis)
                put("expiresAtMillis", item.expiresAtMillis)
                put("progressSummary", item.progressSummary.take(MAX_SUMMARY_CHARS))
                put("completedStepIds", JSONArray(item.completedStepIds.take(MAX_STEPS)))
            })
        }
    }.toString()

    private fun writeStored(items: List<AgentTaskCheckpoint>): Boolean {
        require(items.size <= MAX_TASKS)
        val payload = encodePayload(items)
        require(payload.toByteArray(Charsets.UTF_8).size <= MAX_PLAINTEXT_BYTES) {
            "Task checkpoint store exceeds its size limit."
        }
        val encrypted = cipher.encrypt(payload)
        require(encrypted.length <= 200_000) { "Encrypted task checkpoint store exceeds its size limit." }
        return preferences.edit().putString(KEY, encrypted).commit()
    }
}

/** Executor adapter: records state transitions and verified step IDs, never tool payloads. */
class AgentTaskCheckpointRecorder(
    private val store: AgentTaskCheckpointStore,
    private val clock: () -> Long = { System.currentTimeMillis() },
    private val ttlMillis: Long = 7L * 24L * 60L * 60L * 1000L
) {
    init { require(ttlMillis in 60_000L..7L * 24L * 60L * 60L * 1000L) }
    fun record(taskId: String, goal: String, status: AgentTaskStatus, completedStepIds: List<String>) {
        val now = clock()
        val boundedSteps = completedStepIds.distinct().take(12)
        val summary = when (status) {
            AgentTaskStatus.COMPLETED -> "Task completed; all recorded step outcomes were verified."
            AgentTaskStatus.PARTIALLY_COMPLETED -> "Task stopped after partial progress; review completed steps before continuing."
            AgentTaskStatus.FAILED -> "Task failed; inspect the task before retrying."
            AgentTaskStatus.CANCELLED -> "Task was cancelled."
            AgentTaskStatus.BLOCKED -> "Task is blocked and requires owner review."
            AgentTaskStatus.AWAITING_APPROVAL -> "Waiting for owner approval; approval will not survive process restart."
            else -> "Task progress saved; review is required after process restart."
        }
        check(store.save(AgentTaskCheckpoint(
            taskId = taskId, goal = goal.take(4_000), status = AgentTaskCheckpointStatus.valueOf(status.name),
            createdAtMillis = now, updatedAtMillis = now, expiresAtMillis = now + ttlMillis,
            progressSummary = summary, completedStepIds = boundedSteps
        ))) { "Could not save encrypted task checkpoint." }
    }
}

/**
 * Prevents Activity recreation from being mistaken for process death. A fresh app
 * process gets a fresh guard; within one process recovery runs once, on owner demand.
 */
class AgentTaskRecoveryGuard {
    private var recovered = false

    @Synchronized
    fun recoverOnce(store: AgentTaskCheckpointStore): List<AgentTaskCheckpoint> {
        if (!recovered) {
            store.recoverAfterProcessDeath()
            recovered = true
        }
        return store.listInterruptedForReview()
    }
}
