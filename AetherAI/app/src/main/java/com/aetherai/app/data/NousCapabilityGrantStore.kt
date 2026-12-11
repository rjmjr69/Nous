package com.aetherai.app.data

import android.content.Context
import androidx.datastore.core.CorruptionException
import androidx.datastore.core.DataStore
import androidx.datastore.core.FileStorage
import androidx.datastore.core.Serializer
import com.aetherai.app.SecureKeyVault
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import kotlin.coroutines.CoroutineContext
import org.json.JSONArray
import org.json.JSONObject

data class NousCapabilityGrantRecord(
    val capabilityId: String,
    val mode: String,
    val expiresAtMillis: Long = 0L,
    val boundTaskId: String? = null,
    val oneTimeConsumed: Boolean = false,
    val updatedAtMillis: Long
) {
    fun toGrant(): OwnerCapabilityGrant = OwnerCapabilityGrant(
        mode = OwnerCapabilityGrantMode.valueOf(mode),
        expiresAtMillis = expiresAtMillis,
        boundTaskId = boundTaskId,
        oneTimeConsumed = oneTimeConsumed
    )
}

data class NousCapabilityGrantSnapshot(
    val grants: List<NousCapabilityGrantRecord> = emptyList()
)

interface NousCapabilityGrantCipher {
    fun encrypt(plaintext: String): String
    fun decrypt(ciphertext: String): String
}

class SecureNousCapabilityGrantCipher(context: Context) : NousCapabilityGrantCipher {
    private val appContext = context.applicationContext

    override fun encrypt(plaintext: String): String =
        SecureKeyVault.encryptLocalData(appContext, PURPOSE, plaintext)

    override fun decrypt(ciphertext: String): String =
        SecureKeyVault.decryptLocalData(appContext, PURPOSE, ciphertext)

    companion object {
        private const val PURPOSE = "nous_capability_grants_v1"
    }
}

/** Encrypted, bounded DataStore serializer. Corruption is never replaced with an empty grant set. */
class NousCapabilityGrantSerializer(
    private val cipher: NousCapabilityGrantCipher
) : Serializer<NousCapabilityGrantSnapshot> {
    override val defaultValue = NousCapabilityGrantSnapshot()

    override suspend fun readFrom(input: InputStream): NousCapabilityGrantSnapshot {
        val bytes = readBounded(input, MAX_CIPHERTEXT_BYTES)
        if (bytes.isEmpty()) throw CorruptionException("The existing NOUS capability grant store is empty.")
        return try {
            decode(cipher.decrypt(bytes.toString(Charsets.UTF_8)))
        } catch (error: Exception) {
            if (error is CorruptionException) throw error
            throw CorruptionException("The encrypted NOUS capability grants could not be read.", error)
        }
    }

    override suspend fun writeTo(t: NousCapabilityGrantSnapshot, output: OutputStream) {
        validate(t)
        val plaintext = encode(t)
        if (plaintext.toByteArray(Charsets.UTF_8).size > MAX_PLAINTEXT_BYTES) {
            throw IOException("NOUS capability grants exceeded their plaintext storage budget.")
        }
        val encrypted = try {
            cipher.encrypt(plaintext)
        } catch (error: Exception) {
            throw IOException("NOUS capability grants could not be encrypted.", error)
        }
        val bytes = encrypted.toByteArray(Charsets.UTF_8)
        if (bytes.size > MAX_CIPHERTEXT_BYTES) {
            throw IOException("NOUS capability grants exceeded their encrypted storage budget.")
        }
        output.write(bytes)
    }

    private fun encode(snapshot: NousCapabilityGrantSnapshot): String {
        val array = JSONArray()
        snapshot.grants.forEach { grant ->
            array.put(JSONObject().apply {
                put("capability", grant.capabilityId)
                put("mode", grant.mode)
                put("expires", grant.expiresAtMillis)
                put("task", grant.boundTaskId ?: JSONObject.NULL)
                put("consumed", grant.oneTimeConsumed)
                put("updated", grant.updatedAtMillis)
            })
        }
        return JSONObject().put("schema", SCHEMA_VERSION).put("grants", array).toString()
    }

    private fun decode(plaintext: String): NousCapabilityGrantSnapshot {
        if (plaintext.toByteArray(Charsets.UTF_8).size > MAX_PLAINTEXT_BYTES) {
            throw IOException("Decrypted NOUS capability grants exceeded their read limit.")
        }
        val root = JSONObject(plaintext)
        require(root.optInt("schema", -1) == SCHEMA_VERSION) { "Unsupported NOUS capability grant schema." }
        val array = root.optJSONArray("grants") ?: throw IOException("NOUS capability grant list is missing.")
        if (array.length() > MAX_GRANTS) throw IOException("Too many NOUS capability grants.")
        val grants = buildList {
            for (index in 0 until array.length()) {
                val item = array.optJSONObject(index) ?: throw IOException("Malformed NOUS capability grant.")
                val task = item.opt("task")?.takeUnless { it == JSONObject.NULL }?.toString()
                add(
                    NousCapabilityGrantRecord(
                        capabilityId = item.getString("capability"),
                        mode = item.getString("mode"),
                        expiresAtMillis = item.optLong("expires", 0L),
                        boundTaskId = task,
                        oneTimeConsumed = item.optBoolean("consumed", false),
                        updatedAtMillis = item.getLong("updated")
                    )
                )
            }
        }
        return NousCapabilityGrantSnapshot(grants).also(::validate)
    }

    private fun validate(snapshot: NousCapabilityGrantSnapshot) {
        require(snapshot.grants.size <= MAX_GRANTS) { "Too many NOUS capability grants." }
        require(snapshot.grants.map { it.capabilityId }.distinct().size == snapshot.grants.size) {
            "NOUS capability IDs must be unique in the grant store."
        }
        snapshot.grants.forEach { record ->
            val id = NousCapabilityId.valueOf(record.capabilityId)
            val mode = OwnerCapabilityGrantMode.valueOf(record.mode)
            require(NousCapabilityRegistry.find(id) != null)
            require(record.updatedAtMillis >= 0L)
            when (mode) {
                OwnerCapabilityGrantMode.DENY,
                OwnerCapabilityGrantMode.ALLOW_PERSISTENT -> {
                    require(record.expiresAtMillis == 0L)
                    require(record.boundTaskId == null)
                    require(!record.oneTimeConsumed)
                }
                OwnerCapabilityGrantMode.DENY_UNTIL,
                OwnerCapabilityGrantMode.ALLOW_UNTIL -> {
                    require(record.expiresAtMillis > 0L)
                    require(record.boundTaskId == null)
                    require(!record.oneTimeConsumed)
                }
                OwnerCapabilityGrantMode.ALLOW_ONCE -> {
                    require(!record.boundTaskId.isNullOrBlank())
                    require(record.expiresAtMillis == 0L)
                }
            }
        }
    }

    private fun readBounded(input: InputStream, limit: Int): ByteArray {
        val output = ByteArrayOutputStream()
        val buffer = ByteArray(4096)
        var total = 0
        while (true) {
            val count = input.read(buffer)
            if (count < 0) break
            total += count
            if (total > limit) throw CorruptionException("Encrypted NOUS capability grants exceeded their read limit.")
            output.write(buffer, 0, count)
        }
        return output.toByteArray()
    }

    companion object {
        private const val SCHEMA_VERSION = 1
        private const val MAX_GRANTS = 64
        private const val MAX_PLAINTEXT_BYTES = 32 * 1024
        private const val MAX_CIPHERTEXT_BYTES = 64 * 1024
    }
}

/**
 * Owner-managed grant store. Call setGrant/removeGrant only from an owner-authenticated UI.
 * Model output and external tool results must never be allowed to write grants.
 */
class DataStoreNousCapabilityGrantStore(
    private val dataStore: DataStore<NousCapabilityGrantSnapshot>,
    private val clock: () -> Long = { System.currentTimeMillis() }
) {
    suspend fun getGrant(capabilityId: NousCapabilityId): OwnerCapabilityGrant? =
        dataStore.data.first().grants.firstOrNull { it.capabilityId == capabilityId.name }?.toGrant()

    suspend fun listGrants(): Map<NousCapabilityId, OwnerCapabilityGrant> =
        dataStore.data.first().grants.associate {
            NousCapabilityId.valueOf(it.capabilityId) to it.toGrant()
        }

    suspend fun setGrant(
        capabilityId: NousCapabilityId,
        grant: OwnerCapabilityGrant,
        nowMillis: Long = clock()
    ) {
        require(NousCapabilityRegistry.find(capabilityId) != null)
        require(nowMillis >= 0L)
        when (grant.mode) {
            OwnerCapabilityGrantMode.DENY,
            OwnerCapabilityGrantMode.ALLOW_PERSISTENT -> {
                require(grant.expiresAtMillis == 0L && grant.boundTaskId == null && !grant.oneTimeConsumed)
            }
            OwnerCapabilityGrantMode.DENY_UNTIL,
            OwnerCapabilityGrantMode.ALLOW_UNTIL -> {
                require(grant.expiresAtMillis > nowMillis && grant.boundTaskId == null && !grant.oneTimeConsumed)
            }
            OwnerCapabilityGrantMode.ALLOW_ONCE -> {
                require(!grant.boundTaskId.isNullOrBlank() && grant.expiresAtMillis == 0L && !grant.oneTimeConsumed)
            }
        }
        val record = NousCapabilityGrantRecord(
            capabilityId = capabilityId.name,
            mode = grant.mode.name,
            expiresAtMillis = grant.expiresAtMillis,
            boundTaskId = grant.boundTaskId,
            oneTimeConsumed = grant.oneTimeConsumed,
            updatedAtMillis = nowMillis
        )
        dataStore.updateData { current ->
            val retained = current.grants.filterNot { it.capabilityId == capabilityId.name }
            require(retained.size < MAX_GRANTS || current.grants.any { it.capabilityId == capabilityId.name }) {
                "NOUS capability grant store is full."
            }
            NousCapabilityGrantSnapshot(retained + record)
        }
    }

    suspend fun removeGrant(capabilityId: NousCapabilityId) {
        dataStore.updateData { current ->
            NousCapabilityGrantSnapshot(current.grants.filterNot { it.capabilityId == capabilityId.name })
        }
    }

    /**
     * Re-reads the encrypted grant and evaluates policy inside DataStore's serialized update.
     * ALLOW_ONCE is marked consumed durably before this returns success. If persistence fails,
     * the exception must be treated as denial and the caller must not perform the side effect.
     */
    suspend fun authorizeAndConsume(
        capabilityId: NousCapabilityId,
        androidAccessGranted: Boolean,
        taskId: String,
        ownerApprovedForAction: Boolean = false,
        nowMillis: Long = clock()
    ): CapabilityAuthorizationDecision {
        var decision = CapabilityAuthorizationDecision(
            allowed = false,
            denialReason = CapabilityDenialReason.OWNER_POLICY_DEFAULT_DENY
        )
        dataStore.updateData { current ->
            val record = current.grants.firstOrNull { it.capabilityId == capabilityId.name }
            val grant = record?.toGrant()
            decision = NousCapabilityAuthorizationPolicy.evaluate(
                CapabilityAuthorizationInput(
                    capabilityId = capabilityId,
                    androidAccessGranted = androidAccessGranted,
                    ownerGrant = grant,
                    taskId = taskId,
                    nowMillis = nowMillis,
                    ownerApprovedForAction = ownerApprovedForAction
                )
            )
            if (decision.allowed && decision.requiresAtomicOneTimeConsumption && record != null) {
                val updated = record.copy(
                    oneTimeConsumed = true,
                    updatedAtMillis = maxOf(record.updatedAtMillis, nowMillis)
                )
                decision = decision.copy(requiresAtomicOneTimeConsumption = false)
                NousCapabilityGrantSnapshot(current.grants.map {
                    if (it.capabilityId == capabilityId.name) updated else it
                })
            } else {
                current
            }
        }
        return decision
    }

    companion object {
        private const val MAX_GRANTS = 64
    }
}

/** One application-scoped encrypted DataStore instance per process/file. */
object NousCapabilityGrantStoreProvider {
    @Volatile private var instance: DataStoreNousCapabilityGrantStore? = null
    private val lock = Any()
    private val applicationCoroutineContext: CoroutineContext = Dispatchers.IO + SupervisorJob()

    fun get(context: Context): DataStoreNousCapabilityGrantStore {
        instance?.let { return it }
        return synchronized(lock) {
            instance ?: create(context.applicationContext).also { instance = it }
        }
    }

    private fun create(context: Context): DataStoreNousCapabilityGrantStore {
        val file = File(context.noBackupFilesDir, "nous_capability_grants_v1.json.enc")
        val storage = FileStorage(
            serializer = NousCapabilityGrantSerializer(SecureNousCapabilityGrantCipher(context)),
            produceFile = { file }
        )
        return DataStoreNousCapabilityGrantStore(DataStore.Builder(storage, applicationCoroutineContext).build())
    }
}
