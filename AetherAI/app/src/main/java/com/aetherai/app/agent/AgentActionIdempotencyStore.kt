package com.aetherai.app.agent

import android.content.Context
import androidx.datastore.core.CorruptionException
import androidx.datastore.core.DataStore
import androidx.datastore.core.FileStorage
import androidx.datastore.core.Serializer
import com.aetherai.app.SecureKeyVault
import kotlin.coroutines.CoroutineContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream

data class AgentActionJournalSnapshot(
    val records: List<AgentActionIdempotencyRecord> = emptyList()
)

interface AgentActionJournalCipher {
    fun encrypt(plaintext: String): String
    fun decrypt(ciphertext: String): String
}

class SecureAgentActionJournalCipher(context: Context) : AgentActionJournalCipher {
    private val appContext = context.applicationContext
    override fun encrypt(plaintext: String): String =
        SecureKeyVault.encryptLocalData(appContext, PURPOSE, plaintext)
    override fun decrypt(ciphertext: String): String =
        SecureKeyVault.decryptLocalData(appContext, PURPOSE, ciphertext)

    companion object {
        private const val PURPOSE = "agent_action_journal_v1"
    }
}

/** Encrypted DataStore serializer. Corrupt/unreadable state is an error, never an empty journal. */
class AgentActionJournalSerializer(
    private val cipher: AgentActionJournalCipher
) : Serializer<AgentActionJournalSnapshot> {
    override val defaultValue: AgentActionJournalSnapshot = AgentActionJournalSnapshot()

    override suspend fun readFrom(input: InputStream): AgentActionJournalSnapshot {
        val encrypted = readBounded(input, MAX_CIPHERTEXT_BYTES)
        if (encrypted.isEmpty()) {
            throw CorruptionException("The encrypted agent action journal is empty.")
        }
        return try {
            decode(cipher.decrypt(encrypted.toString(Charsets.UTF_8)))
        } catch (error: Exception) {
            // Never turn an unreadable encrypted journal into defaultValue: that could erase
            // an unresolved DISPATCH_STARTED record and make an external side effect replayable.
            throw CorruptionException("The encrypted agent action journal could not be read.", error)
        }
    }

    override suspend fun writeTo(t: AgentActionJournalSnapshot, output: OutputStream) {
        validateSnapshot(t)
        val plaintext = encode(t)
        if (plaintext.toByteArray(Charsets.UTF_8).size > MAX_PLAINTEXT_BYTES) {
            throw IOException("The agent action journal exceeded its storage budget.")
        }
        val encrypted = try {
            cipher.encrypt(plaintext)
        } catch (error: Exception) {
            throw IOException("The agent action journal could not be encrypted.", error)
        }
        val bytes = encrypted.toByteArray(Charsets.UTF_8)
        if (bytes.size > MAX_CIPHERTEXT_BYTES) throw IOException("The encrypted agent action journal exceeded its storage budget.")
        output.write(bytes)
    }

    private fun encode(snapshot: AgentActionJournalSnapshot): String {
        val array = JSONArray()
        snapshot.records.forEach { record ->
            array.put(JSONObject().apply {
                put("key", record.idempotencyKey)
                put("fingerprint", record.requestFingerprintSha256)
                put("task", record.taskId)
                put("step", record.stepId)
                put("tool", record.toolName)
                put("state", record.state.name)
                put("created", record.createdAtMillis)
                put("updated", record.updatedAtMillis)
            })
        }
        return JSONObject().put("schema", SCHEMA_VERSION).put("records", array).toString()
    }

    private fun decode(plaintext: String): AgentActionJournalSnapshot {
        if (plaintext.toByteArray(Charsets.UTF_8).size > MAX_PLAINTEXT_BYTES) {
            throw IOException("The decrypted agent action journal exceeded its storage budget.")
        }
        val root = JSONObject(plaintext)
        require(root.optInt("schema", -1) == SCHEMA_VERSION) { "Unsupported agent action journal schema." }
        val array = root.optJSONArray("records") ?: throw IOException("Agent action journal records are missing.")
        require(array.length() <= MAX_RECORDS) { "Agent action journal contains too many records." }
        val records = buildList {
            for (index in 0 until array.length()) {
                val item = array.optJSONObject(index) ?: throw IOException("Agent action journal record is malformed.")
                add(AgentActionIdempotencyRecord(
                    idempotencyKey = item.getString("key"),
                    requestFingerprintSha256 = item.getString("fingerprint"),
                    taskId = item.getString("task"),
                    stepId = item.getString("step"),
                    toolName = item.getString("tool"),
                    state = AgentActionDispatchState.valueOf(item.getString("state")),
                    createdAtMillis = item.getLong("created"),
                    updatedAtMillis = item.getLong("updated")
                ))
            }
        }
        return AgentActionJournalSnapshot(records)
    }

    private fun validateSnapshot(snapshot: AgentActionJournalSnapshot) {
        require(snapshot.records.size <= MAX_RECORDS) { "Agent action journal contains too many records." }
        require(snapshot.records.map { it.idempotencyKey }.distinct().size == snapshot.records.size) {
            "Agent action journal keys must be unique."
        }
    }

    private fun readBounded(input: InputStream, limit: Int): ByteArray {
        val output = java.io.ByteArrayOutputStream()
        val buffer = ByteArray(4_096)
        var total = 0
        while (true) {
            val count = input.read(buffer)
            if (count < 0) break
            total += count
            if (total > limit) throw CorruptionException("The encrypted agent action journal exceeded its read limit.")
            output.write(buffer, 0, count)
        }
        return output.toByteArray()
    }

    companion object {
        private const val SCHEMA_VERSION = 1
        private const val MAX_RECORDS = 128
        private const val MAX_PLAINTEXT_BYTES = 96 * 1024
        private const val MAX_CIPHERTEXT_BYTES = 160 * 1024
    }
}

/**
 * Transactional journal backed by encrypted DataStore. DataStore serializes updateData
 * calls and completes them only after the new snapshot is durably persisted.
 */
class DataStoreAgentActionIdempotencyJournal(
    private val dataStore: DataStore<AgentActionJournalSnapshot>,
    private val clock: () -> Long = { System.currentTimeMillis() }
) : AgentActionIdempotencyJournal {
    override suspend fun reserve(record: AgentActionIdempotencyRecord): Boolean {
        require(record.state == AgentActionDispatchState.PREPARED) { "New journal records must begin PREPARED." }
        var reserved = false
        dataStore.updateData { current ->
            if (current.records.any { it.idempotencyKey == record.idempotencyKey }) return@updateData current
            val latestForStep = current.records.lastOrNull {
                it.taskId == record.taskId && it.stepId == record.stepId
            }
            if (latestForStep != null) {
                if (latestForStep.state != AgentActionDispatchState.CONFIRMED_NOT_APPLIED ||
                    latestForStep.requestFingerprintSha256 != record.requestFingerprintSha256 ||
                    latestForStep.toolName != record.toolName) {
                    return@updateData current
                }
            }
            val now = clock()
            val retained = current.records.filterNot { old ->
                when (old.state) {
                    AgentActionDispatchState.CONFIRMED_SUCCEEDED,
                    AgentActionDispatchState.CONFIRMED_NOT_APPLIED -> now >= old.updatedAtMillis && now - old.updatedAtMillis > TERMINAL_RETENTION_MILLIS
                    AgentActionDispatchState.PREPARED -> now >= old.updatedAtMillis && now - old.updatedAtMillis > PREPARED_RETENTION_MILLIS
                    AgentActionDispatchState.DISPATCH_STARTED,
                    AgentActionDispatchState.OUTCOME_UNKNOWN -> false
                }
            }
            if (retained.size >= MAX_RECORDS) return@updateData current
            reserved = true
            AgentActionJournalSnapshot(retained + record)
        }
        return reserved
    }

    override suspend fun transition(
        idempotencyKey: String,
        expectedState: AgentActionDispatchState,
        nextState: AgentActionDispatchState,
        updatedAtMillis: Long
    ): Boolean {
        if (!AgentActionIdempotencyPolicy.canTransition(expectedState, nextState)) return false
        var changed = false
        dataStore.updateData { current ->
            val index = current.records.indexOfFirst { it.idempotencyKey == idempotencyKey }
            if (index < 0) return@updateData current
            val record = current.records[index]
            if (record.state != expectedState || updatedAtMillis < record.updatedAtMillis) return@updateData current
            val updated = record.copy(state = nextState, updatedAtMillis = updatedAtMillis)
            changed = true
            AgentActionJournalSnapshot(current.records.toMutableList().also { it[index] = updated })
        }
        return changed
    }

    override suspend fun find(idempotencyKey: String): AgentActionIdempotencyRecord? =
        dataStore.data.first().records.firstOrNull { it.idempotencyKey == idempotencyKey }

    override suspend fun findLatestForStep(taskId: String, stepId: String): AgentActionIdempotencyRecord? =
        dataStore.data.first().records.lastOrNull { it.taskId == taskId && it.stepId == stepId }

    override suspend fun listUnresolvedForOwnerReview(): List<AgentActionOutcomeReviewItem> =
        dataStore.data.first().records
            .asSequence()
            .filter { it.state in setOf(AgentActionDispatchState.DISPATCH_STARTED, AgentActionDispatchState.OUTCOME_UNKNOWN) }
            .sortedByDescending { it.updatedAtMillis }
            .map { record ->
                AgentActionOutcomeReviewItem(
                    taskId = record.taskId,
                    stepId = record.stepId,
                    toolName = record.toolName,
                    state = record.state,
                    updatedAtMillis = record.updatedAtMillis
                )
            }
            .toList()

    companion object {
        private const val MAX_RECORDS = 128
        private const val PREPARED_RETENTION_MILLIS = 7L * 24L * 60L * 60L * 1_000L
        private const val TERMINAL_RETENTION_MILLIS = 30L * 24L * 60L * 60L * 1_000L
    }
}

/** One application-scoped DataStore instance per process/file. */
object AgentActionIdempotencyJournalProvider {
    @Volatile private var instance: DataStoreAgentActionIdempotencyJournal? = null
    private val lock = Any()
    private val applicationCoroutineContext: CoroutineContext = Dispatchers.IO + SupervisorJob()

    fun get(context: Context): DataStoreAgentActionIdempotencyJournal {
        instance?.let { return it }
        return synchronized(lock) {
            instance ?: create(context.applicationContext).also { instance = it }
        }
    }

    private fun create(context: Context): DataStoreAgentActionIdempotencyJournal {
        val file = File(context.noBackupFilesDir, "agent_action_journal_v1.json")
        val storage = FileStorage(
            serializer = AgentActionJournalSerializer(SecureAgentActionJournalCipher(context)),
            produceFile = { file }
        )
        val store = DataStore.Builder(storage, applicationCoroutineContext).build()
        return DataStoreAgentActionIdempotencyJournal(store)
    }
}
