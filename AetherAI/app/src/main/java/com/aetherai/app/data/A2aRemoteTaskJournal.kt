package com.aetherai.app.data

import android.content.Context
import android.content.SharedPreferences
import com.aetherai.app.OwnerDataAccessGate
import com.aetherai.app.agent.AgentTaskCheckpointCipher
import com.aetherai.app.SecureKeyVault
import org.json.JSONArray
import org.json.JSONObject
import java.net.URI
import java.security.MessageDigest
import java.util.UUID
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Encrypted lifecycle journal for remote A2A tasks.
 *
 * Stores identifiers and safe status summaries only: never task text, chat history,
 * credentials, artifacts, owner approvals, or raw remote output. An interrupted send is
 * marked UNKNOWN_OUTCOME and is never automatically replayed.
 */
enum class A2aRemoteJournalState {
    SUBMITTING,
    UNKNOWN_OUTCOME,
    SUBMITTED,
    WORKING,
    INPUT_REQUIRED,
    INTERRUPTED_NEEDS_REVIEW,
    IDENTITY_AMBIGUOUS,
    COMPLETED,
    CANCELED,
    FAILED
}

data class A2aRemoteTaskJournalEntry(
    val localId: String,
    val remoteTaskId: String?,
    val cardFingerprint: String,
    val endpointOrigin: String,
    val contextId: String?,
    val state: A2aRemoteJournalState,
    val safeSummary: String,
    val createdAtMillis: Long,
    val updatedAtMillis: Long,
    val expiresAtMillis: Long
)

private class SecureA2aRemoteTaskJournalCipher(context: Context) : AgentTaskCheckpointCipher {
    private val app = context.applicationContext
    override fun encrypt(plaintext: String): String =
        SecureKeyVault.encryptLocalData(app, "a2a_remote_task_journal_v1", plaintext)
    override fun decrypt(ciphertext: String): String =
        SecureKeyVault.decryptLocalData(app, "a2a_remote_task_journal_v1", ciphertext)
}

class A2aRemoteTaskJournal(
    private val preferences: SharedPreferences,
    private val cipher: AgentTaskCheckpointCipher,
    private val ownerGate: OwnerDataAccessGate,
    private val clock: () -> Long = { System.currentTimeMillis() }
) {
    companion object {
        private const val KEY = "encrypted_a2a_remote_task_journal_v1"
        private const val QUARANTINE_KEY = "encrypted_a2a_quarantined_identity_keys_v1"
        private const val HIDDEN_IDENTITY_KEY = "encrypted_a2a_hidden_identity_keys_v1"
        private const val MAX_QUARANTINED_IDENTITIES = 128
        // Keep room for 24 active tasks plus up to 256 rollback-safe hidden identity sentinels.
        private const val MAX_ENTRIES = 280
        private const val MAX_PLAINTEXT_BYTES = 192 * 1024
        private const val MAX_ENCRYPTED_CHARS = 300_000
        private const val MAX_SUMMARY_CHARS = 240
        private const val MAX_TTL_MILLIS = 7L * 24L * 60L * 60L * 1000L
        // All instances sharing the app journal preferences serialize complete transactions.
        private val PROCESS_LOCK = Any()

        fun create(context: Context, ownerGate: OwnerDataAccessGate): A2aRemoteTaskJournal {
            val app = context.applicationContext
            return A2aRemoteTaskJournal(
                app.getSharedPreferences("nous_a2a_remote_task_journal_v1", Context.MODE_PRIVATE),
                SecureA2aRemoteTaskJournalCipher(app),
                ownerGate
            )
        }
    }

        fun createSubmission(
        cardFingerprint: String,
        endpointOrigin: String,
        safeSummary: String,
        ttlMillis: Long = MAX_TTL_MILLIS
    ): A2aRemoteTaskJournalEntry {
        synchronized(PROCESS_LOCK) {
        requireOwner()
        val now = clock()
        require(ttlMillis in 60_000L..MAX_TTL_MILLIS)
        val entry = A2aRemoteTaskJournalEntry(
            localId = UUID.randomUUID().toString(),
            remoteTaskId = null,
            cardFingerprint = cardFingerprint,
            endpointOrigin = endpointOrigin,
            contextId = null,
            state = A2aRemoteJournalState.SUBMITTING,
            safeSummary = safeSummary,
            createdAtMillis = now,
            updatedAtMillis = now,
            expiresAtMillis = now + ttlMillis
        )
        // Expired records must not permanently consume the bounded journal capacity.
        val retained = readStored().filter { it.expiresAtMillis > now || it.state.requiresOwnerReviewOrControl() }
        check(write(retained + entry)) { "Could not persist the remote task submission checkpoint." }
        return entry
    
        }
    }

    /** Records the remote task identity only after a successful SendMessage response. */
        fun recordRemoteTask(
        localId: String,
        remoteTaskId: String,
        contextId: String?,
        state: A2aRemoteJournalState,
        safeSummary: String
    ): A2aRemoteTaskJournalEntry {
        synchronized(PROCESS_LOCK) {
        requireOwner()
        require(state !in setOf(A2aRemoteJournalState.SUBMITTING, A2aRemoteJournalState.UNKNOWN_OUTCOME,
            A2aRemoteJournalState.INTERRUPTED_NEEDS_REVIEW, A2aRemoteJournalState.IDENTITY_AMBIGUOUS))
        val current = readStored()
        val previous = current.firstOrNull { it.localId == localId }
            ?: throw IllegalArgumentException("Remote task journal entry was not found.")
        val now = maxOf(clock(), previous.updatedAtMillis)
        require(previous.state == A2aRemoteJournalState.SUBMITTING ||
            previous.state == A2aRemoteJournalState.SUBMITTED ||
            previous.state == A2aRemoteJournalState.WORKING ||
            previous.state == A2aRemoteJournalState.INPUT_REQUIRED ||
            previous.state == A2aRemoteJournalState.INTERRUPTED_NEEDS_REVIEW) {
            "This remote task can no longer accept a state update."
        }
        val safeContextId = contextId?.takeIf { it.length in 1..256 }
        val duplicateIds = current.filter {
            it.localId != localId &&
                it.remoteTaskId == remoteTaskId &&
                it.cardFingerprint == previous.cardFingerprint &&
                it.endpointOrigin == previous.endpointOrigin
        }.map { it.localId }.toSet()
        val identityKey = quarantineIdentityKey(remoteTaskId, previous.cardFingerprint, previous.endpointOrigin)
        val quarantinedIdentities = readQuarantinedIdentityKeys()
        val identityWasPreviouslyQuarantined = identityKey in quarantinedIdentities
        if (duplicateIds.isNotEmpty() || identityWasPreviouslyQuarantined) {
            // Keep a durable encrypted denylist independently of visible history. Clearing rows
            // must never make a previously ambiguous remote control identity safe again.
            val ambiguousSummary = "The paired agent reused a task ID. NOUS disabled remote controls because the local task identity is ambiguous; review with the agent provider."
            val ambiguous = current.map { entry ->
                if (entry.localId == localId || entry.localId in duplicateIds) {
                    val quarantineTime = maxOf(now, entry.updatedAtMillis)
                    entry.copy(
                        remoteTaskId = remoteTaskId,
                        contextId = safeContextId,
                        state = A2aRemoteJournalState.IDENTITY_AMBIGUOUS,
                        safeSummary = ambiguousSummary,
                        updatedAtMillis = quarantineTime,
                        expiresAtMillis = quarantineTime + MAX_TTL_MILLIS
                    )
                } else entry
            }
            check(write(ambiguous)) { "Could not persist the ambiguous remote task identity." }
            if (duplicateIds.isNotEmpty()) {
                check(writeQuarantinedIdentityKeys(quarantinedIdentities + identityKey)) {
                    "Could not persist the encrypted remote identity quarantine."
                }
            }
            return ambiguous.first { it.localId == localId }
        }
        val updated = previous.copy(
            remoteTaskId = remoteTaskId,
            // Context is optional metadata; discard an oversized value without losing the
            // validated task ID needed for owner status/cancellation.
            contextId = safeContextId,
            state = state,
            safeSummary = safeSummary,
            updatedAtMillis = now,
            expiresAtMillis = now + MAX_TTL_MILLIS
        )
        check(write(current.map { if (it.localId == localId) updated else it })) {
            "Could not persist the remote task state."
        }
        return updated
    
        }
    }

    /** Finalizes a task receipt after a previously approved request, even if owner UI locked meanwhile. */
        internal fun recordRemoteTaskAfterAuthorizedOperation(
        localId: String,
        remoteTaskId: String,
        contextId: String?,
        state: A2aRemoteJournalState,
        safeSummary: String
    ): A2aRemoteTaskJournalEntry = synchronized(PROCESS_LOCK) {
        recordRemoteTaskInternal(localId, remoteTaskId, contextId, state, safeSummary)
    }

    private fun recordRemoteTaskInternal(
        localId: String,
        remoteTaskId: String,
        contextId: String?,
        state: A2aRemoteJournalState,
        safeSummary: String
    ): A2aRemoteTaskJournalEntry {
        require(state !in setOf(A2aRemoteJournalState.SUBMITTING, A2aRemoteJournalState.UNKNOWN_OUTCOME,
            A2aRemoteJournalState.INTERRUPTED_NEEDS_REVIEW, A2aRemoteJournalState.IDENTITY_AMBIGUOUS))
        val current = readStored()
        val previous = current.firstOrNull { it.localId == localId }
            ?: throw IllegalArgumentException("Remote task journal entry was not found.")
        val now = maxOf(clock(), previous.updatedAtMillis)
        require(previous.state == A2aRemoteJournalState.SUBMITTING ||
            previous.state == A2aRemoteJournalState.SUBMITTED ||
            previous.state == A2aRemoteJournalState.WORKING ||
            previous.state == A2aRemoteJournalState.INPUT_REQUIRED ||
            previous.state == A2aRemoteJournalState.INTERRUPTED_NEEDS_REVIEW) {
            "This remote task can no longer accept a state update."
        }
        val safeContextId = contextId?.takeIf { it.length in 1..256 }
        val duplicateIds = current.filter {
            it.localId != localId &&
                it.remoteTaskId == remoteTaskId &&
                it.cardFingerprint == previous.cardFingerprint &&
                it.endpointOrigin == previous.endpointOrigin
        }.map { it.localId }.toSet()
        val identityKey = quarantineIdentityKey(remoteTaskId, previous.cardFingerprint, previous.endpointOrigin)
        val quarantinedIdentities = readQuarantinedIdentityKeys()
        val identityWasPreviouslyQuarantined = identityKey in quarantinedIdentities
        if (duplicateIds.isNotEmpty() || identityWasPreviouslyQuarantined) {
            val ambiguousSummary = "The paired agent reused a task ID. NOUS disabled remote controls because the local task identity is ambiguous; review with the agent provider."
            val ambiguous = current.map { entry ->
                if (entry.localId == localId || entry.localId in duplicateIds) {
                    val quarantineTime = maxOf(now, entry.updatedAtMillis)
                    entry.copy(
                        remoteTaskId = remoteTaskId,
                        contextId = safeContextId,
                        state = A2aRemoteJournalState.IDENTITY_AMBIGUOUS,
                        safeSummary = ambiguousSummary,
                        updatedAtMillis = quarantineTime,
                        expiresAtMillis = quarantineTime + MAX_TTL_MILLIS
                    )
                } else entry
            }
            check(write(ambiguous)) { "Could not persist the ambiguous remote task identity." }
            if (duplicateIds.isNotEmpty()) {
                check(writeQuarantinedIdentityKeys(quarantinedIdentities + identityKey)) {
                    "Could not persist the encrypted remote identity quarantine."
                }
            }
            return ambiguous.first { it.localId == localId }
        }
        val updated = previous.copy(
            remoteTaskId = remoteTaskId,
            contextId = safeContextId,
            state = state,
            safeSummary = safeSummary,
            updatedAtMillis = now,
            expiresAtMillis = now + MAX_TTL_MILLIS
        )
        check(write(current.map { if (it.localId == localId) updated else it })) {
            "Could not persist the remote task state."
        }
        return updated
    }

    /** Explicitly records a timeout/connection loss where the remote send may have succeeded. */
        fun markUnknownOutcome(localId: String): A2aRemoteTaskJournalEntry {
        synchronized(PROCESS_LOCK) {
        requireOwner()
        return markUnknownOutcomeInternal(localId)
    
        }
    }

    /** Completes bookkeeping for an already-approved request if the owner locks during network I/O. */
        internal fun markUnknownOutcomeAfterAuthorizedOperation(localId: String): A2aRemoteTaskJournalEntry =
        synchronized(PROCESS_LOCK) { markUnknownOutcomeInternal(localId) }

    private fun markUnknownOutcomeInternal(localId: String): A2aRemoteTaskJournalEntry {
        val current = readStored()
        val previous = current.firstOrNull { it.localId == localId }
            ?: throw IllegalArgumentException("Remote task journal entry was not found.")
        require(previous.state == A2aRemoteJournalState.SUBMITTING ||
            previous.state == A2aRemoteJournalState.UNKNOWN_OUTCOME)
        val now = maxOf(clock(), previous.updatedAtMillis)
        val updated = previous.copy(
            state = A2aRemoteJournalState.UNKNOWN_OUTCOME,
            safeSummary = "The remote send outcome is unknown. Check the agent before retrying.",
            updatedAtMillis = now,
            expiresAtMillis = now + MAX_TTL_MILLIS
        )
        check(write(current.map { if (it.localId == localId) updated else it })) {
            "Could not persist the unknown remote send outcome."
        }
        return updated
    }

    /** Called on fresh-process recovery. It never retries or resumes a remote task. */
        fun recoverAfterProcessDeath(): List<A2aRemoteTaskJournalEntry> {
        synchronized(PROCESS_LOCK) {
        requireOwner()
        val now = clock()
        // Expiry removes only terminal history. Unresolved tasks retain their owner control path
        // until a verified terminal state or an explicit owner deletion.
        val retained = readStored().filter { it.expiresAtMillis > now || it.state.requiresOwnerReviewOrControl() }
        val recovered = retained.map { entry ->
            val interrupted = entry.state in setOf(
                A2aRemoteJournalState.SUBMITTING,
                A2aRemoteJournalState.SUBMITTED,
                A2aRemoteJournalState.WORKING,
                A2aRemoteJournalState.INPUT_REQUIRED
            )
            if (entry.state.requiresOwnerReviewOrControl()) entry.copy(
                state = if (interrupted) A2aRemoteJournalState.INTERRUPTED_NEEDS_REVIEW else entry.state,
                safeSummary = if (!interrupted) entry.safeSummary else if (entry.remoteTaskId == null) {
                    "The app stopped while sending. The remote outcome is unknown; do not replay automatically."
                } else {
                    "The app stopped during remote work. Check the existing remote task before continuing."
                },
                updatedAtMillis = maxOf(now, entry.updatedAtMillis),
                expiresAtMillis = maxOf(now, entry.updatedAtMillis) + MAX_TTL_MILLIS
            ) else entry
        }
        if (recovered != retained) {
            check(write(recovered)) { "Could not persist remote task recovery state." }
        }
        return recovered
    
        }
    }

        fun list(): List<A2aRemoteTaskJournalEntry> {
        synchronized(PROCESS_LOCK) {
        requireOwner()
        val hiddenIdentities = readHiddenIdentityKeys()
        return readStored().filter { entry ->
            val hidden = entry.remoteTaskId?.let {
                quarantineIdentityKey(it, entry.cardFingerprint, entry.endpointOrigin) in hiddenIdentities
            } == true
            !hidden && (entry.expiresAtMillis > clock() || entry.state.requiresOwnerReviewOrControl())
        }.sortedByDescending { it.updatedAtMillis }
    
        }
    }

    /**
     * Removes only a no-ID unresolved send after the owner explicitly reviews the warning.
     * This is local journal cleanup only; it never contacts the agent or cancels remote work.
     */
        fun dismissUnknownOutcomeAfterOwnerReview(localId: String): Boolean {
        synchronized(PROCESS_LOCK) {
        requireOwner()
        require(localId.length in 1..64)
        val current = readStored()
        val entry = current.firstOrNull { it.localId == localId } ?: return false
        require(
            entry.remoteTaskId == null &&
                entry.state in setOf(
                    A2aRemoteJournalState.UNKNOWN_OUTCOME,
                    A2aRemoteJournalState.INTERRUPTED_NEEDS_REVIEW
                )
        ) { "Only an unresolved remote send without a task ID can be dismissed after owner review." }
        return write(current.filterNot { it.localId == localId })
    
        }
    }

        fun delete(localId: String): Boolean {
        synchronized(PROCESS_LOCK) {
        requireOwner()
        require(localId.length in 1..64)
        return write(readStored().filterNot { it.localId == localId })
    
        }
    }

    /**
     * Removes every local row in one owner-reviewed ambiguous identity group.
     * This is local history cleanup only; it never contacts, cancels, or verifies remote work.
     */
    fun dismissAmbiguousTaskGroupAfterOwnerReview(
        localId: String,
        expectedGroupLocalIds: Set<String>
    ): Boolean {
        synchronized(PROCESS_LOCK) {
            requireOwner()
            require(localId.length in 1..64)
            require(expectedGroupLocalIds.isNotEmpty() && expectedGroupLocalIds.size <= MAX_ENTRIES)
            val current = readStored()
            val selected = current.firstOrNull { it.localId == localId } ?: return false
            require(
                selected.state == A2aRemoteJournalState.IDENTITY_AMBIGUOUS &&
                    !selected.remoteTaskId.isNullOrBlank()
            ) { "Only an ambiguous remote task identity can be removed through group review." }
            val groupIds = current.filter {
                it.state == A2aRemoteJournalState.IDENTITY_AMBIGUOUS &&
                    it.remoteTaskId == selected.remoteTaskId &&
                    it.cardFingerprint == selected.cardFingerprint &&
                    it.endpointOrigin == selected.endpointOrigin
            }.map { it.localId }.toSet()
            // The acknowledgement is valid only for the exact membership shown to the owner.
            if (groupIds != expectedGroupLocalIds || localId !in groupIds) return false
            // A completed cleanup is not repeatable, but a tombstone without a hidden marker
            // means the previous attempt stopped partway through and must be safely completed.
            val identityKey = quarantineIdentityKey(
                selected.remoteTaskId,
                selected.cardFingerprint,
                selected.endpointOrigin
            )
            val hiddenIdentityKeys = readHiddenIdentityKeys()
            if (identityKey in hiddenIdentityKeys) return false

            // Persist the fail-closed identity tombstone before changing visible history.
            if (!writeQuarantinedIdentityKeys(readQuarantinedIdentityKeys() + identityKey)) return false

            // Keep two IDENTITY_AMBIGUOUS sentinel rows in the legacy journal. The previous
            // coordinator blocks a task only when more than one matching row exists; a single
            // sentinel would become actionable after rollback. The current app hides both rows
            // using the separately encrypted hidden set.
            val secondSentinelId = groupIds.first { it != selected.localId }
            val sentinelLocalIds = setOf(selected.localId, secondSentinelId)
            check(sentinelLocalIds.size == 2) { "An ambiguous identity requires two legacy sentinel rows." }
            val rollbackSafeRows = current.filter { it.localId !in groupIds || it.localId in sentinelLocalIds }
            if (!write(rollbackSafeRows)) return false
            return writeHiddenIdentityKeys(hiddenIdentityKeys + identityKey)
        }
    }

    /** Verifies encrypted quarantine storage before any network request can depend on it. */
    fun ensureQuarantineStoreReadable() {
        synchronized(PROCESS_LOCK) {
            requireOwner()
            readQuarantinedIdentityKeys()
        }
    }

    /** Rejects remote status/cancel for an identity that remains quarantined after local cleanup. */
    fun requireIdentityNotQuarantined(
        remoteTaskId: String,
        cardFingerprint: String,
        endpointOrigin: String
    ) {
        synchronized(PROCESS_LOCK) {
            requireOwner()
            val identityKey = quarantineIdentityKey(remoteTaskId, cardFingerprint, endpointOrigin)
            check(identityKey !in readQuarantinedIdentityKeys()) {
                "This remote task identity remains quarantined; NOUS will not contact the agent."
            }
        }
    }

    private fun readHiddenIdentityKeys(): Set<String> {
        val encrypted = preferences.getString(HIDDEN_IDENTITY_KEY, null).orEmpty()
        if (encrypted.isBlank()) return emptySet()
        require(encrypted.length <= MAX_ENCRYPTED_CHARS) { "Hidden remote identity set exceeds its encrypted size limit." }
        val plaintext = cipher.decrypt(encrypted)
        val array = JSONArray(plaintext)
        require(array.length() <= MAX_QUARANTINED_IDENTITIES)
        return (0 until array.length()).map { index ->
            array.getString(index).also { require(it.matches(Regex("[a-f0-9]{64}"))) }
        }.toSet()
    }

    private fun writeHiddenIdentityKeys(keys: Set<String>): Boolean {
        if (keys.size > MAX_QUARANTINED_IDENTITIES) return false
        if (keys.any { !it.matches(Regex("[a-f0-9]{64}")) }) return false
        val encrypted = cipher.encrypt(JSONArray(keys.sorted()).toString())
        if (encrypted.length > MAX_ENCRYPTED_CHARS) return false
        if (!preferences.edit().putString(HIDDEN_IDENTITY_KEY, encrypted).commit()) return false
        return runCatching { readHiddenIdentityKeys() == keys }.getOrDefault(false)
    }

    private fun quarantineIdentityKey(remoteTaskId: String, cardFingerprint: String, endpointOrigin: String): String {
        val input = "$cardFingerprint\n$endpointOrigin\n$remoteTaskId".toByteArray(Charsets.UTF_8)
        return MessageDigest.getInstance("SHA-256").digest(input).joinToString("") { "%02x".format(it) }
    }

    private fun readQuarantinedIdentityKeys(): Set<String> {
        val encrypted = preferences.getString(QUARANTINE_KEY, null).orEmpty()
        if (encrypted.isBlank()) return emptySet()
        require(encrypted.length <= MAX_ENCRYPTED_CHARS) { "Remote identity quarantine exceeds its encrypted size limit." }
        val plaintext = cipher.decrypt(encrypted)
        val array = JSONArray(plaintext)
        require(array.length() <= MAX_QUARANTINED_IDENTITIES)
        return (0 until array.length()).map { index ->
            array.getString(index).also { require(it.matches(Regex("[a-f0-9]{64}"))) }
        }.toSet()
    }

    private fun writeQuarantinedIdentityKeys(keys: Set<String>): Boolean {
        if (keys.size > MAX_QUARANTINED_IDENTITIES) return false
        if (keys.any { !it.matches(Regex("[a-f0-9]{64}")) }) return false
        val encrypted = cipher.encrypt(JSONArray(keys.sorted()).toString())
        if (encrypted.length > MAX_ENCRYPTED_CHARS) return false
        if (!preferences.edit().putString(QUARANTINE_KEY, encrypted).commit()) return false
        return runCatching { readQuarantinedIdentityKeys() == keys }.getOrDefault(false)
    }

    private fun requireOwner() {
        check(ownerGate.canAccessOwnerData()) { "Unlock NOUS owner mode to access remote task history." }
    }

    private fun validate(entry: A2aRemoteTaskJournalEntry) {
        require(entry.localId.length in 1..64 && entry.localId.all { it.isLetterOrDigit() || it == '-' })
        require(entry.cardFingerprint.matches(Regex("[A-Fa-f0-9]{64}")))
        val uri = URI(entry.endpointOrigin)
        require(uri.scheme == "https" && !uri.host.isNullOrBlank() && uri.userInfo == null &&
            uri.rawPath.isNullOrEmpty() && uri.rawQuery == null && uri.rawFragment == null) {
            "Remote task journal endpoint must be a bare HTTPS origin."
        }
        require(entry.remoteTaskId == null || entry.remoteTaskId.matches(Regex("[A-Za-z0-9][A-Za-z0-9._:-]{0,255}")))
        require(entry.contextId == null || entry.contextId.length in 1..256)
        require(entry.safeSummary.length <= MAX_SUMMARY_CHARS)
        require(entry.createdAtMillis > 0 && entry.updatedAtMillis >= entry.createdAtMillis)
        require(entry.expiresAtMillis > entry.updatedAtMillis &&
            entry.expiresAtMillis - entry.updatedAtMillis <= MAX_TTL_MILLIS)
    }

    private fun readStored(): List<A2aRemoteTaskJournalEntry> {
        val encrypted = preferences.getString(KEY, null).orEmpty()
        if (encrypted.isBlank()) return emptyList()
        require(encrypted.length <= MAX_ENCRYPTED_CHARS) { "Remote task journal exceeds its encrypted size limit." }
        val plaintext = cipher.decrypt(encrypted)
        require(plaintext.toByteArray(Charsets.UTF_8).size <= MAX_PLAINTEXT_BYTES)
        val array = JSONArray(plaintext)
        require(array.length() <= MAX_ENTRIES)
        return (0 until array.length()).map { index ->
            val obj = array.getJSONObject(index)
            A2aRemoteTaskJournalEntry(
                localId = obj.getString("localId"),
                remoteTaskId = obj.optString("remoteTaskId").takeIf { it.isNotBlank() },
                cardFingerprint = obj.getString("cardFingerprint"),
                endpointOrigin = obj.getString("endpointOrigin"),
                contextId = obj.optString("contextId").takeIf { it.isNotBlank() },
                state = A2aRemoteJournalState.valueOf(obj.getString("state")),
                safeSummary = obj.getString("safeSummary"),
                createdAtMillis = obj.getLong("createdAtMillis"),
                updatedAtMillis = obj.getLong("updatedAtMillis"),
                expiresAtMillis = obj.getLong("expiresAtMillis")
            ).also(::validate)
        }
    }

    private fun write(entries: List<A2aRemoteTaskJournalEntry>): Boolean {
        require(entries.size <= MAX_ENTRIES)
        entries.forEach(::validate)
        val payload = JSONArray().apply {
            entries.forEach { entry ->
                put(JSONObject().apply {
                    put("localId", entry.localId)
                    put("remoteTaskId", entry.remoteTaskId)
                    put("cardFingerprint", entry.cardFingerprint)
                    put("endpointOrigin", entry.endpointOrigin)
                    put("contextId", entry.contextId)
                    put("state", entry.state.name)
                    put("safeSummary", entry.safeSummary)
                    put("createdAtMillis", entry.createdAtMillis)
                    put("updatedAtMillis", entry.updatedAtMillis)
                    put("expiresAtMillis", entry.expiresAtMillis)
                })
            }
        }.toString()
        require(payload.toByteArray(Charsets.UTF_8).size <= MAX_PLAINTEXT_BYTES)
        val encrypted = cipher.encrypt(payload)
        require(encrypted.length <= MAX_ENCRYPTED_CHARS)
        if (!preferences.edit().putString(KEY, encrypted).commit()) return false
        // Verify committed readback before reporting success.
        return runCatching { readStored() == entries }.getOrDefault(false)
    }
}


/** Ensures process-death classification runs once per app process, not on every journal read. */
class A2aRemoteTaskRecoveryGuard {
    private val completed = AtomicBoolean(false)
    private val recoveryLock = Any()

    fun recoverOnce(journal: A2aRemoteTaskJournal): List<A2aRemoteTaskJournalEntry> = synchronized(recoveryLock) {
        if (completed.get()) return@synchronized journal.list()
        // Publish completion only after durable recovery succeeds. Concurrent callers wait here.
        val recovered = journal.recoverAfterProcessDeath()
        completed.set(true)
        recovered
    }
}


private fun A2aRemoteJournalState.requiresOwnerReviewOrControl(): Boolean = this in setOf(
    A2aRemoteJournalState.SUBMITTING,
    A2aRemoteJournalState.UNKNOWN_OUTCOME,
    A2aRemoteJournalState.SUBMITTED,
    A2aRemoteJournalState.WORKING,
    A2aRemoteJournalState.INPUT_REQUIRED,
    A2aRemoteJournalState.INTERRUPTED_NEEDS_REVIEW,
    A2aRemoteJournalState.IDENTITY_AMBIGUOUS
)
