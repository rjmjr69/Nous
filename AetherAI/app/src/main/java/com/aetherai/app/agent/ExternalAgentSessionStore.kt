package com.aetherai.app.agent

import android.content.Context
import android.content.SharedPreferences
import com.aetherai.app.SecureKeyVault
import com.aetherai.app.data.OwnerAccessController
import org.json.JSONArray
import org.json.JSONObject
import java.net.URI
import java.security.MessageDigest
import java.util.UUID

/**
 * Provider identity returned by a provider-specific successful authentication/identity
 * validation flow. The raw subject is used only to derive a stable, one-way account key.
 * Never construct this from a browser cookie, email address, display name, or user input.
 */
data class VerifiedExternalAgentIdentity(
    val providerId: String,
    val issuer: String,
    val subject: String,
    val displayLabel: String,
    val authMethod: AgentIdentityAuthMethod,
    val verifiedAtMillis: Long
) {
    fun accountKeyHash(nowMillis: Long = System.currentTimeMillis()): String {
        validate(nowMillis)
        val input = "$issuer\u0000$subject".toByteArray(Charsets.UTF_8)
        return MessageDigest.getInstance("SHA-256").digest(input)
            .joinToString("") { "%02x".format(it) }
    }

    fun validate(nowMillis: Long = System.currentTimeMillis()) {
        require(providerId.matches(Regex("[a-z0-9][a-z0-9._-]{1,63}")))
        require(isValidHttpsIssuer(issuer))
        require(subject.isNotBlank() && subject.length <= 512)
        require(displayLabel.isNotBlank() && displayLabel.length <= 120)
        require(verifiedAtMillis > 0 && verifiedAtMillis <= nowMillis)
        require(nowMillis - verifiedAtMillis <= MAX_IDENTITY_AGE_MILLIS) {
            "External account identity must be freshly verified before it is saved or resumed."
        }
    }

    companion object {
        private const val MAX_IDENTITY_AGE_MILLIS = 15L * 60L * 1000L
        internal fun isValidHttpsIssuer(value: String): Boolean = runCatching {
            val uri = URI(value)
            uri.isAbsolute && uri.scheme.equals("https", true) &&
                !uri.host.isNullOrBlank() && uri.rawUserInfo == null &&
                uri.rawQuery == null && uri.rawFragment == null
        }.getOrDefault(false)
    }
}

enum class AgentIdentityAuthMethod { OIDC, PROVIDER_API, DEVICE_CODE, WEBVIEW_REVALIDATED }
enum class ExternalAgentSessionState { ACTIVE, REAUTH_REQUIRED, INTERRUPTED, REVOKED }

data class ExternalAgentSessionRecord(
    val localSessionId: String,
    val ownerProfileId: String,
    val providerId: String,
    val issuer: String,
    val accountKeyHash: String,
    val accountLabel: String,
    val authMethod: AgentIdentityAuthMethod,
    val origin: String,
    val remoteSessionRef: String,
    val linkedTaskId: String,
    val createdAtMillis: Long,
    val updatedAtMillis: Long,
    val expiresAtMillis: Long,
    val lastIdentityVerifiedAtMillis: Long,
    val state: ExternalAgentSessionState
)

class ExternalAgentSessionStoreReadException(message: String, cause: Throwable) :
    IllegalStateException(message, cause)

enum class ExternalAgentResumeDecision {
    RESUME_EXISTING_SESSION,
    OWNER_UNLOCK_REQUIRED,
    SESSION_NOT_FOUND_OR_REVOKED,
    SESSION_EXPIRED,
    ACCOUNT_REAUTHENTICATION_REQUIRED,
    REMOTE_SESSION_REVALIDATION_REQUIRED,
    OWNER_REVIEW_REQUIRED
}

object ExternalAgentResumePolicy {
    fun evaluate(
        ownerSessionActive: Boolean,
        record: ExternalAgentSessionRecord?,
        verifiedIdentity: VerifiedExternalAgentIdentity?,
        remoteSessionValidated: Boolean,
        nowMillis: Long
    ): ExternalAgentResumeDecision {
        if (!ownerSessionActive) return ExternalAgentResumeDecision.OWNER_UNLOCK_REQUIRED
        if (record == null || record.state == ExternalAgentSessionState.REVOKED) {
            return ExternalAgentResumeDecision.SESSION_NOT_FOUND_OR_REVOKED
        }
        if (record.expiresAtMillis <= nowMillis) return ExternalAgentResumeDecision.SESSION_EXPIRED
        if (record.state == ExternalAgentSessionState.REAUTH_REQUIRED ||
            verifiedIdentity == null ||
            runCatching { verifiedIdentity.validate(nowMillis) }.isFailure ||
            verifiedIdentity.providerId != record.providerId ||
            verifiedIdentity.accountKeyHash(nowMillis) != record.accountKeyHash
        ) {
            return ExternalAgentResumeDecision.ACCOUNT_REAUTHENTICATION_REQUIRED
        }
        if (!remoteSessionValidated) {
            return ExternalAgentResumeDecision.REMOTE_SESSION_REVALIDATION_REQUIRED
        }
        // Restoring a conversation is not permission to replay unfinished actions.
        return if (record.state == ExternalAgentSessionState.INTERRUPTED) {
            ExternalAgentResumeDecision.OWNER_REVIEW_REQUIRED
        } else {
            ExternalAgentResumeDecision.RESUME_EXISTING_SESSION
        }
    }
}

/**
 * Encrypted local registry. Owner profile identity is stable across unlocks on this
 * installation, while the expiring OwnerAccessController session is checked on every
 * read/write. Guest or locked sessions cannot enumerate or use these records.
 */
class ExternalAgentSessionStore(
    private val preferences: SharedPreferences,
    private val cipher: AgentTaskCheckpointCipher,
    private val ownerProfileId: () -> String?,
    private val clock: () -> Long = System::currentTimeMillis
) {
    companion object {
        private const val KEY = "encrypted_external_agent_sessions_v1"
        private const val MAX_SESSIONS = 32
        private const val MAX_REMOTE_REF = 512
        private const val MAX_TASK_ID = 128
        private const val MAX_LABEL = 120
        private const val MAX_PLAINTEXT_BYTES = 96 * 1024
        private const val MAX_TTL_MILLIS = 90L * 24L * 60L * 60L * 1000L
        private const val OWNER_PREFS = "nous_external_agent_identity_v1"
        private const val OWNER_PROFILE_KEY = "owner_profile_id"
        private val OWNER_PROFILE_LOCK = Any()
        private val PROCESS_LOCK = Any()

        fun create(context: Context): ExternalAgentSessionStore {
            val app = context.applicationContext
            val ownerPrefs = app.getSharedPreferences(OWNER_PREFS, Context.MODE_PRIVATE)
            return ExternalAgentSessionStore(
                app.getSharedPreferences("nous_external_agent_sessions_v1", Context.MODE_PRIVATE),
                object : AgentTaskCheckpointCipher {
                    override fun encrypt(plaintext: String): String =
                        SecureKeyVault.encryptLocalData(app, "external_agent_sessions_v1", plaintext)
                    override fun decrypt(ciphertext: String): String =
                        SecureKeyVault.decryptLocalData(app, "external_agent_sessions_v1", ciphertext)
                },
                ownerProfileId = {
                    if (!OwnerAccessController.isOwnerSessionActive(app)) null
                    else synchronized(OWNER_PROFILE_LOCK) {
                        val existing = ownerPrefs.getString(OWNER_PROFILE_KEY, null)
                        if (!existing.isNullOrBlank() && isUuid(existing)) existing
                        else {
                            val generated = UUID.randomUUID().toString()
                            if (ownerPrefs.edit().putString(OWNER_PROFILE_KEY, generated).commit()) generated else null
                        }
                    }
                }
            )
        }

        private fun isUuid(value: String) =
            value.matches(Regex("[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[1-8][0-9a-fA-F]{3}-[89abAB][0-9a-fA-F]{3}-[0-9a-fA-F]{12}"))
    }

    @Synchronized
    fun save(
        identity: VerifiedExternalAgentIdentity,
        origin: String,
        remoteSessionRef: String,
        linkedTaskId: String = "",
        expiresAtMillis: Long
    ): ExternalAgentSessionRecord = withProcessLock {
        val now = clock()
        identity.validate(now)
        val ownerId = requireOwnerProfile()
        val canonicalOrigin = canonicalHttpsOrigin(origin)
        require(remoteSessionRef.length <= MAX_REMOTE_REF &&
            (remoteSessionRef.isBlank() || remoteSessionRef.matches(Regex("[A-Za-z0-9._:-]{1,512}"))))
        require(linkedTaskId.length <= MAX_TASK_ID)
        require(expiresAtMillis > now && expiresAtMillis - now <= MAX_TTL_MILLIS)
        val records = read()
        val accountHash = identity.accountKeyHash(now)
        val existing = records.firstOrNull {
            it.ownerProfileId == ownerId && it.providerId == identity.providerId &&
                it.accountKeyHash == accountHash && it.origin == canonicalOrigin &&
                it.remoteSessionRef == remoteSessionRef &&
                it.state != ExternalAgentSessionState.REVOKED
        }
        val record = ExternalAgentSessionRecord(
            localSessionId = existing?.localSessionId ?: UUID.randomUUID().toString(),
            ownerProfileId = ownerId,
            providerId = identity.providerId,
            issuer = identity.issuer,
            accountKeyHash = accountHash,
            accountLabel = identity.displayLabel.take(MAX_LABEL),
            authMethod = identity.authMethod,
            origin = canonicalOrigin,
            remoteSessionRef = remoteSessionRef,
            linkedTaskId = linkedTaskId,
            createdAtMillis = existing?.createdAtMillis ?: now,
            updatedAtMillis = now,
            expiresAtMillis = expiresAtMillis,
            lastIdentityVerifiedAtMillis = identity.verifiedAtMillis,
            state = ExternalAgentSessionState.ACTIVE
        )
        validateRecord(record, now)
        val retained = records.filter { it.expiresAtMillis > now }
            .filterNot { it.localSessionId == record.localSessionId }
        check(retained.size < MAX_SESSIONS) {
            "External agent session capacity reached; revoke or remove an old session."
        }
        check(write(retained + record)) { "External agent session could not be saved durably." }
        record
    }

    @Synchronized
    fun list(): List<ExternalAgentSessionRecord> {
        val ownerId = requireOwnerProfile()
        val now = clock()
        return read().filter { it.ownerProfileId == ownerId && it.expiresAtMillis > now }
            .sortedByDescending { it.updatedAtMillis }
    }

    @Synchronized
    fun get(localSessionId: String): ExternalAgentSessionRecord? {
        require(localSessionId.isNotBlank() && localSessionId.length <= 128)
        val ownerId = requireOwnerProfile()
        return read().firstOrNull {
            it.ownerProfileId == ownerId && it.localSessionId == localSessionId && it.expiresAtMillis > clock()
        }
    }

    @Synchronized fun markNeedsReauthentication(localSessionId: String): Boolean =
        updateState(localSessionId, ExternalAgentSessionState.REAUTH_REQUIRED)

    @Synchronized fun markInterrupted(localSessionId: String): Boolean =
        updateState(localSessionId, ExternalAgentSessionState.INTERRUPTED)

    @Synchronized fun revoke(localSessionId: String): Boolean =
        updateState(localSessionId, ExternalAgentSessionState.REVOKED)

    @Synchronized
    fun clearExpired(): Boolean = withProcessLock {
        requireOwnerProfile()
        write(read().filter { it.expiresAtMillis > clock() })
    }

    private fun updateState(id: String, next: ExternalAgentSessionState): Boolean = withProcessLock {
        require(id.isNotBlank() && id.length <= 128)
        val ownerId = requireOwnerProfile()
        val records = read()
        val old = records.firstOrNull { it.ownerProfileId == ownerId && it.localSessionId == id }
            ?: return@withProcessLock false
        // Revocation is terminal; only a fresh provider-authenticated save may create a new record.
        if (old.state == ExternalAgentSessionState.REVOKED) return@withProcessLock false
        val changed = old.copy(state = next, updatedAtMillis = clock().coerceAtLeast(old.updatedAtMillis))
        write(records.map { if (it.localSessionId == id) changed else it })
    }

    private inline fun <T> withProcessLock(block: () -> T): T = synchronized(PROCESS_LOCK, block)

    private fun requireOwnerProfile(): String =
        ownerProfileId()?.takeIf { it.matches(Regex("[0-9a-fA-F-]{36}")) }
            ?: throw SecurityException("Unlock the NOUS owner session before accessing external agent sessions.")

    private fun read(): List<ExternalAgentSessionRecord> {
        val encrypted = preferences.getString(KEY, null) ?: return emptyList()
        if (encrypted.isBlank() || encrypted.length > 160_000) {
            throw ExternalAgentSessionStoreReadException(
                "Encrypted external-agent session data is invalid. Existing data was preserved.",
                IllegalStateException("Invalid encrypted session payload size.")
            )
        }
        return try {
            val plaintext = cipher.decrypt(encrypted)
            require(plaintext.toByteArray(Charsets.UTF_8).size <= MAX_PLAINTEXT_BYTES)
            val array = JSONArray(plaintext)
            require(array.length() <= MAX_SESSIONS)
            (0 until array.length()).map { index ->
                recordFromJson(array.getJSONObject(index)).also { validateRecord(it, clock(), allowExpired = true) }
            }.also { records ->
                require(records.map { it.localSessionId }.distinct().size == records.size)
            }
        } catch (error: Exception) {
            throw ExternalAgentSessionStoreReadException(
                "Encrypted external-agent session data could not be authenticated or validated. Existing data was preserved; no automatic reset was performed.",
                error
            )
        }
    }

    private fun write(records: List<ExternalAgentSessionRecord>): Boolean {
        require(records.size <= MAX_SESSIONS)
        records.forEach { validateRecord(it, clock(), allowExpired = true) }
        val json = JSONArray().apply { records.forEach { put(recordToJson(it)) } }.toString()
        require(json.toByteArray(Charsets.UTF_8).size <= MAX_PLAINTEXT_BYTES)
        val encrypted = cipher.encrypt(json)
        require(encrypted.isNotBlank() && encrypted.length <= 160_000)
        return preferences.edit().putString(KEY, encrypted).commit()
    }

    private fun validateRecord(record: ExternalAgentSessionRecord, now: Long, allowExpired: Boolean = false) {
        require(record.localSessionId.matches(Regex("[0-9a-fA-F-]{36}")))
        require(record.ownerProfileId.matches(Regex("[0-9a-fA-F-]{36}")))
        require(record.providerId.matches(Regex("[a-z0-9][a-z0-9._-]{1,63}")))
        require(VerifiedExternalAgentIdentity.isValidHttpsIssuer(record.issuer) && record.issuer.length <= 512)
        require(record.accountKeyHash.matches(Regex("[a-f0-9]{64}")))
        require(record.accountLabel.isNotBlank() && record.accountLabel.length <= MAX_LABEL)
        require(canonicalHttpsOrigin(record.origin) == record.origin)
        require(record.remoteSessionRef.length <= MAX_REMOTE_REF &&
            (record.remoteSessionRef.isBlank() || record.remoteSessionRef.matches(Regex("[A-Za-z0-9._:-]{1,512}"))))
        require(record.linkedTaskId.length <= MAX_TASK_ID)
        require(record.createdAtMillis > 0 && record.updatedAtMillis >= record.createdAtMillis)
        require(record.expiresAtMillis > record.createdAtMillis &&
            record.expiresAtMillis - record.updatedAtMillis <= MAX_TTL_MILLIS)
        require(record.lastIdentityVerifiedAtMillis in 1L..record.updatedAtMillis)
        if (!allowExpired) require(record.expiresAtMillis > now)
    }

    private fun recordToJson(record: ExternalAgentSessionRecord) = JSONObject().apply {
        put("localSessionId", record.localSessionId)
        put("ownerProfileId", record.ownerProfileId)
        put("providerId", record.providerId)
        put("issuer", record.issuer)
        put("accountKeyHash", record.accountKeyHash)
        put("accountLabel", record.accountLabel)
        put("authMethod", record.authMethod.name)
        put("origin", record.origin)
        put("remoteSessionRef", record.remoteSessionRef)
        put("linkedTaskId", record.linkedTaskId)
        put("createdAtMillis", record.createdAtMillis)
        put("updatedAtMillis", record.updatedAtMillis)
        put("expiresAtMillis", record.expiresAtMillis)
        put("lastIdentityVerifiedAtMillis", record.lastIdentityVerifiedAtMillis)
        put("state", record.state.name)
    }

    private fun recordFromJson(json: JSONObject) = ExternalAgentSessionRecord(
        localSessionId = json.getString("localSessionId"),
        ownerProfileId = json.getString("ownerProfileId"),
        providerId = json.getString("providerId"),
        issuer = json.getString("issuer"),
        accountKeyHash = json.getString("accountKeyHash"),
        accountLabel = json.getString("accountLabel"),
        authMethod = AgentIdentityAuthMethod.valueOf(json.getString("authMethod")),
        origin = json.getString("origin"),
        remoteSessionRef = json.optString("remoteSessionRef", ""),
        linkedTaskId = json.optString("linkedTaskId", ""),
        createdAtMillis = json.getLong("createdAtMillis"),
        updatedAtMillis = json.getLong("updatedAtMillis"),
        expiresAtMillis = json.getLong("expiresAtMillis"),
        lastIdentityVerifiedAtMillis = json.getLong("lastIdentityVerifiedAtMillis"),
        state = ExternalAgentSessionState.valueOf(json.getString("state"))
    )

    private fun canonicalHttpsOrigin(value: String): String {
        val uri = URI(value)
        require(uri.isAbsolute && uri.scheme.equals("https", true) && !uri.host.isNullOrBlank())
        require(uri.rawUserInfo == null && uri.rawQuery == null && uri.rawFragment == null)
        require(uri.path.isNullOrEmpty() || uri.path == "/")
        val host = uri.host.lowercase()
        val port = if (uri.port == -1 || uri.port == 443) "" else ":\u0024{uri.port}"
        return "https://$host$port"
    }
}
