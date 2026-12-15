package com.aetherai.app

import com.aetherai.app.data.HeartbeatOccurrenceStore
import com.aetherai.app.data.NousTriggerEngine
import android.content.Context
import android.content.SharedPreferences
import android.util.Base64
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec
import com.google.crypto.tink.Aead
import com.google.crypto.tink.KeyTemplates
import com.google.crypto.tink.RegistryConfiguration
import com.google.crypto.tink.aead.AeadConfig
import com.google.crypto.tink.integration.android.AndroidKeysetManager
import org.json.JSONArray
import org.json.JSONObject
import com.aetherai.app.data.LinkedProviderAccount

/**
 * Encrypts API keys and linked provider account credentials/tokens at rest using
 * Google Tink AES256-GCM backed by the Android Keystore, and migrates any legacy
 * plaintext entries out of SharedPreferences on first read.
 */
internal object AetherSettingsPreferenceWriteLock {
    val monitor = Any()
    @Volatile internal var beforeWriteForTests: (() -> Unit)? = null
    @Volatile internal var beforeLockAttemptForTests: ((Thread) -> Unit)? = null

    /**
     * One reentrant monitor fences credential reads, snapshots, writes and rollback.
     * The optional test observer runs immediately before acquisition so concurrency tests
     * can prove a competing thread is BLOCKED on this exact monitor before releasing a writer.
     */
    internal fun <T> withLock(block: () -> T): T {
        beforeLockAttemptForTests?.invoke(Thread.currentThread())
        return synchronized(monitor) { block() }
    }

    private class LockedSharedPreferences(
        private val delegate: SharedPreferences
    ) : SharedPreferences by delegate {
        override fun edit(): SharedPreferences.Editor = LockedEditor(delegate.edit())
    }

    private class LockedEditor(
        private val delegate: SharedPreferences.Editor
    ) : SharedPreferences.Editor {
        override fun putString(key: String, value: String?): SharedPreferences.Editor {
            delegate.putString(key, value)
            return this
        }

        override fun putStringSet(key: String, values: Set<String>?): SharedPreferences.Editor {
            delegate.putStringSet(key, values)
            return this
        }

        override fun putInt(key: String, value: Int): SharedPreferences.Editor {
            delegate.putInt(key, value)
            return this
        }

        override fun putLong(key: String, value: Long): SharedPreferences.Editor {
            delegate.putLong(key, value)
            return this
        }

        override fun putFloat(key: String, value: Float): SharedPreferences.Editor {
            delegate.putFloat(key, value)
            return this
        }

        override fun putBoolean(key: String, value: Boolean): SharedPreferences.Editor {
            delegate.putBoolean(key, value)
            return this
        }

        override fun remove(key: String): SharedPreferences.Editor {
            delegate.remove(key)
            return this
        }

        override fun clear(): SharedPreferences.Editor {
            delegate.clear()
            return this
        }

        override fun commit(): Boolean = AetherSettingsPreferenceWriteLock.withLock {
            AetherSettingsPreferenceWriteLock.beforeWriteForTests?.invoke()
            delegate.commit()
        }

        override fun apply() {
            AetherSettingsPreferenceWriteLock.withLock {
                AetherSettingsPreferenceWriteLock.beforeWriteForTests?.invoke()
                delegate.apply()
            }
        }
    }

    fun wrap(preferences: SharedPreferences): SharedPreferences =
        if (preferences is LockedSharedPreferences) preferences else LockedSharedPreferences(preferences)

    fun commit(editor: SharedPreferences.Editor): Boolean =
        if (editor is LockedEditor) editor.commit() else
            withLock { beforeWriteForTests?.invoke(); editor.commit() }

    fun apply(editor: SharedPreferences.Editor) {
        if (editor is LockedEditor) {
            editor.apply()
        } else {
            withLock { beforeWriteForTests?.invoke(); editor.apply() }
        }
    }

    fun commitBoolean(preferences: SharedPreferences, key: String, value: Boolean): Boolean =
        commit(preferences.edit().putBoolean(key, value))
}


class SecureVaultReadException(message: String, cause: Throwable? = null) : IllegalStateException(message, cause)
class CredentialCommitNotDurableException(message: String, val rollbackDiskCommitSucceeded: Boolean) : IllegalStateException(message)

object SecureKeyVault {
    private fun backupPreferenceFile(context: Context, fileName: String): SharedPreferences {
        val preferences = context.getSharedPreferences(fileName, Context.MODE_PRIVATE)
        return if (fileName == "aether_settings") AetherSettingsPreferenceWriteLock.wrap(preferences) else preferences
    }

    /** Snapshot aether_settings under the same fence as credential commits and rollback. */
    internal fun snapshotBackupPreferenceFile(context: Context, fileName: String): Map<String, *> {
        val source = backupPreferenceFile(context, fileName)
        return if (fileName == "aether_settings") {
            AetherSettingsPreferenceWriteLock.withLock { source.all }
        } else {
            source.all
        }
    }

    @Volatile internal var aeadForTests: Aead? = null
    @Volatile internal var credentialBlobCommitForTests: ((SharedPreferences.Editor) -> Boolean)? = null
    @Volatile internal var credentialBlobRollbackForTests: ((SharedPreferences.Editor) -> Boolean)? = null

    internal class CredentialCleanupException(message: String) : IllegalStateException(message)

    fun shouldRefreshCredentialSnapshotAfterWriteFailure(error: Throwable): Boolean =
        error !is CredentialCommitNotDurableException

    internal fun credentialCommitFailureRequiresRecovery(error: Throwable): Boolean =
        error is CredentialCommitNotDurableException && !error.rollbackDiskCommitSucceeded

    private fun commitCredentialBlob(editor: SharedPreferences.Editor): Boolean =
        credentialBlobCommitForTests?.invoke(editor) ?: AetherSettingsPreferenceWriteLock.commit(editor)

    internal fun isDurableCredentialCleanupFailure(error: Throwable): Boolean =
        error is CredentialCleanupException

    internal fun restoreFailedCredentialBlobCache(
        prefs: SharedPreferences,
        blobKey: String,
        previousBlobPresent: Boolean,
        previousBlob: String?,
        authoritativeKey: String,
        previousAuthoritativePresent: Boolean,
        previousAuthoritativeValue: Any?
    ): Boolean {
        val rollback = prefs.edit()
        if (previousBlobPresent) rollback.putString(blobKey, previousBlob.orEmpty()) else rollback.remove(blobKey)
        if (previousAuthoritativePresent) {
            restoreRawPreferenceValue(rollback, authoritativeKey, previousAuthoritativeValue)
        } else {
            rollback.remove(authoritativeKey)
        }
        return runCatching {
            credentialBlobRollbackForTests?.invoke(rollback) ?: AetherSettingsPreferenceWriteLock.commit(rollback)
        }.getOrDefault(false)
    }

    private fun restoreRawPreferenceValue(editor: SharedPreferences.Editor, key: String, value: Any?) {
        when (value) {
            is Boolean -> editor.putBoolean(key, value)
            is String -> editor.putString(key, value)
            is Int -> editor.putInt(key, value)
            is Long -> editor.putLong(key, value)
            is Float -> editor.putFloat(key, value)
            is Set<*> -> editor.putStringSet(key, value.filterIsInstance<String>().toSet())
            null -> editor.remove(key)
            else -> throw IllegalStateException("Unsupported SharedPreferences value type for credential authority marker.")
        }
    }

    private fun readAuthoritativeMarker(prefs: SharedPreferences, key: String, credentialLabel: String): Boolean {
        val raw = prefs.all[key] ?: return false
        return raw as? Boolean ?: throw SecureVaultReadException(
            "The $credentialLabel credential authority marker is malformed. Authenticate an owner-selected backup to repair this credential domain."
        )
    }

    private fun persistCredentialBlob(
        prefs: SharedPreferences,
        blobKey: String,
        authoritativeKey: String,
        encryptedBlob: String,
        credentialLabel: String
    ) = AetherSettingsPreferenceWriteLock.withLock {
        val previousBlobPresent = prefs.contains(blobKey)
        val previousBlob = prefs.getString(blobKey, null)
        val previousAuthoritativePresent = prefs.contains(authoritativeKey)
        val previousAuthoritative = prefs.all[authoritativeKey]
        val committed = commitCredentialBlob(
            prefs.edit().putString(blobKey, encryptedBlob).putBoolean(authoritativeKey, true)
        )
        if (committed) return@withLock
        val rollbackCommitted = restoreFailedCredentialBlobCache(
            prefs, blobKey, previousBlobPresent, previousBlob,
            authoritativeKey, previousAuthoritativePresent, previousAuthoritative
        )
        val recovery = if (rollbackCommitted) {
            "The previous encrypted value and authority marker were restored."
        } else {
            "The in-memory preference cache was restored, but the disk rollback could not be confirmed; no further preference writes will be attempted in this save operation."
        }
        throw CredentialCommitNotDurableException(
            "Android could not durably persist encrypted $credentialLabel credentials. $recovery",
            rollbackDiskCommitSucceeded = rollbackCommitted
        )
    }

    private const val KEYSET_NAME = "aether_api_keys_keyset"
    private const val KEYSET_PREF_FILE = "aether_tink_keyset_prefs"
    private const val MASTER_KEY_URI = "android-keystore://aether_master_key_v1"
    private const val ENCRYPTED_KEYS_BLOB = "encrypted_provider_keys_b64"
    private const val PROVIDER_REPLACEMENT_AUTHORITATIVE = "provider_replacement_authoritative_v1"
    private const val ACCOUNTS_REPLACEMENT_AUTHORITATIVE = "linked_accounts_replacement_authoritative_v1"
    private const val ASSOCIATED_DATA = "com.aetherai.app.provider_keys.v1"

    private val RESTORABLE_BACKUP_PREFERENCE_FILES = setOf(
        "aether_settings",
        "nous_skill_packs_v1",
        "nous_deep_control_guard_v1",
        "nous_assistant_persona",
        "nous_persistent_memory"
    )
    private val BLOCKED_BACKUP_PREFERENCE_KEYS = setOf(
        "provider_keys_json", "gemini_key", "openai_key",
        "linked_provider_accounts_json", "encrypted_provider_keys_b64",
        "encrypted_linked_accounts_b64", "persistent_vault_backup_uri", "chat_history",
        // Device-local migration authority is not portable backup state.
        "provider_replacement_authoritative_v1", "linked_accounts_replacement_authoritative_v1",
        // Device-local owner access controls must never be imported from a backup.
        "owner_app_lock_enabled",
        // Scheduler generation/pending markers are device-local transaction state, not policy.
        // Older restore builds could write them as the wrong primitive type and break startup.
        "scheduler_reconciliation_generation", "scheduler_reconciliation_pending",
        // Connected-assistant consent is device-local and must be granted again after restore.
        "android_assistant_bridge_enabled"
    )

    internal fun isRestorableBackupPreferenceFile(fileName: String): Boolean =
        fileName in RESTORABLE_BACKUP_PREFERENCE_FILES

    internal fun isRestorableBackupPreferenceKey(key: String): Boolean {
        val clean = key.trim()
        if (clean.isBlank() || clean.length > 256) return false
        val lower = clean.lowercase()
        if (lower in BLOCKED_BACKUP_PREFERENCE_KEYS) return false
        // Normalize separators so camelCase, snake_case and kebab-case aliases
        // cannot bypass device-local migration authority or credential policy.
        val compact = lower.filter { it.isLetterOrDigit() }
        val blockedCompact = BLOCKED_BACKUP_PREFERENCE_KEYS.map { it.filter(Char::isLetterOrDigit) }.toSet()
        if (compact in blockedCompact) return false
        // Linked-account identity/token records are restored only through the
        // explicit Credentials category and authenticated encrypted section.
        if ("linked" in compact && ("account" in compact || "provider" in compact)) return false
        return listOf("token", "secret", "password", "credential", "apikey", "privatekey")
            .none { compact.contains(it) }
    }

    private fun isSupportedRestorablePreferenceValue(value: Any?): Boolean = when (value) {
        is Boolean, is Int, is Long, is Double, is Float, is String, is JSONArray -> true
        else -> false
    }

    internal fun countRestorableSettings(settings: Map<String, Any>, selected: Boolean): Int =
        if (!selected) 0 else settings.count { (key, value) ->
            isRestorableBackupPreferenceKey(key) && isSupportedRestorablePreferenceValue(value)
        }

    /** Counts only values that the selected, allowlisted workspace-preference restore can apply. */
    internal fun countRestorableWorkspacePreferenceValues(
        rawJson: String,
        restoreSettings: Boolean,
        restoreAssistantData: Boolean
    ): Int {
        if (rawJson.isBlank()) return 0
        val workspace = JSONObject(rawJson)
        var count = if (restoreAssistantData && workspace.opt("persistentMemoryEnabled") is Boolean) 1 else 0
        val files = workspace.optJSONObject("preferenceFiles") ?: return count
        val names = files.keys()
        while (names.hasNext()) {
            val fileName = names.next()
            if (!isRestorableBackupPreferenceFile(fileName)) continue
            val selected = if (fileName == "aether_settings") restoreSettings else restoreAssistantData
            if (!selected) continue
            val values = files.optJSONObject(fileName) ?: continue
            if (fileName == "nous_persistent_memory") {
                if (values.opt("memory_enabled") is Boolean) count++
                continue
            }
            val keys = values.keys()
            while (keys.hasNext()) {
                val key = keys.next()
                if (isRestorableBackupPreferenceKey(key) &&
                    isSupportedRestorablePreferenceValue(values.opt(key))
                ) count++
            }
        }
        return count
    }

    internal fun countRestorableMemoryFacts(rawJson: String, selected: Boolean): Int {
        if (!selected || rawJson.isBlank()) return 0
        val workspace = JSONObject(rawJson)
        val currentFacts = workspace.optString("persistentMemoryJson", "")
        val legacyFacts = workspace.optJSONObject("preferenceFiles")
            ?.optJSONObject("nous_persistent_memory")
            ?.optString("facts_json", "")
            .orEmpty()
        val facts = currentFacts.ifBlank { legacyFacts }
        return if (facts.isBlank()) 0 else com.aetherai.app.data.NousMemoryStore.parseFactsJson(facts).size
    }

    /** Writes only allowlisted top-level settings and verifies every persisted value by read-back. */
    internal fun restoreSettingsPreferenceValues(context: Context, settings: Map<String, Any?>): Int {
        val prefs = context.getSharedPreferences("aether_settings", Context.MODE_PRIVATE)
        val expected = linkedMapOf<String, Any>()
        val editor = prefs.edit()
        settings.forEach { (key, value) ->
            if (!isRestorableBackupPreferenceKey(key)) return@forEach
            when (value) {
                is Boolean -> { editor.putBoolean(key, value); expected[key] = value }
                is Int -> { editor.putInt(key, value); expected[key] = value }
                is Long -> { editor.putLong(key, value); expected[key] = value }
                is Double -> { val normalized = value.toFloat(); editor.putFloat(key, normalized); expected[key] = normalized }
                is Float -> { editor.putFloat(key, value); expected[key] = value }
                is String -> { editor.putString(key, value); expected[key] = value }
                is JSONArray -> {
                    val normalized = (0 until value.length()).map { value.optString(it) }.toSet()
                    editor.putStringSet(key, normalized)
                    expected[key] = normalized
                }
            }
        }
        check(editor.commit()) { "Restored settings could not be committed." }
        val persisted = prefs.all
        expected.forEach { (key, value) ->
            check(persisted[key] == value) { "Restored setting $key failed read-back verification." }
        }
        return expected.size
    }

    private const val ENCRYPTED_ACCOUNTS_BLOB = "encrypted_linked_accounts_b64"
    private const val LEGACY_ACCOUNTS_JSON = "linked_provider_accounts_json"
    private const val ACCOUNTS_ASSOCIATED_DATA = "com.aetherai.app.linked_accounts.v1"

    @Volatile
    private var cachedAead: Aead? = null

    private fun getOrInitAead(context: Context): Aead {
        aeadForTests?.let { return it }
        cachedAead?.let { return it }
        return synchronized(this) {
            aeadForTests?.let { return it }
            cachedAead?.let { return it }
            try {
                AeadConfig.register()
                val keysetHandle = AndroidKeysetManager.Builder()
                    .withSharedPref(context.applicationContext, KEYSET_NAME, KEYSET_PREF_FILE)
                    .withKeyTemplate(KeyTemplates.get("AES256_GCM"))
                    .withMasterKeyUri(MASTER_KEY_URI)
                    .build()
                    .keysetHandle
                keysetHandle.getPrimitive(RegistryConfiguration.get(), Aead::class.java).also { cachedAead = it }
            } catch (error: Exception) {
                throw SecureVaultReadException("Android secure storage is unavailable. Existing credential data was not replaced.", error)
            }
        }
    }

    internal fun decodeProviderKeysBlob(aead: Aead, encryptedBlob: String): MutableMap<String, String> = try {
        val cipherBytes = Base64.decode(encryptedBlob, Base64.NO_WRAP)
        val plainBytes = aead.decrypt(cipherBytes, ASSOCIATED_DATA.toByteArray(Charsets.UTF_8))
        val obj = JSONObject(String(plainBytes, Charsets.UTF_8))
        buildMap {
            obj.keys().forEach { key ->
                val value = obj.optString(key, "")
                if (value.isNotBlank()) put(key, value)
            }
        }.toMutableMap()
    } catch (error: Exception) {
        throw SecureVaultReadException("Saved provider credentials could not be authenticated or decoded. The original encrypted data was preserved.", error)
    }

    internal fun decodeLinkedAccountsBlob(aead: Aead, encryptedBlob: String): String = try {
        val cipherBytes = Base64.decode(encryptedBlob, Base64.NO_WRAP)
        val plainBytes = aead.decrypt(cipherBytes, ACCOUNTS_ASSOCIATED_DATA.toByteArray(Charsets.UTF_8))
        String(plainBytes, Charsets.UTF_8).also { JSONObject(it) }
    } catch (error: Exception) {
        throw SecureVaultReadException("Saved linked provider accounts could not be authenticated or decoded. The original encrypted data was preserved.", error)
    }

    /**
     * Merges only individually valid legacy accounts. Rejected legacy records are
     * left untouched in SharedPreferences by the caller; they must not make an
     * already authenticated encrypted collection unavailable.
     */
    internal fun mergeLinkedAccountsJsonPreservingInvalid(
        encryptedJson: String,
        legacyJson: String
    ): Pair<String, Boolean> {
        val mergedObject = if (encryptedJson.isBlank() || encryptedJson == "{}") JSONObject() else JSONObject(encryptedJson)
        val legacyObject = try {
            JSONObject(legacyJson)
        } catch (_: Exception) {
            return mergedObject.toString() to true
        }
        var rejected = false
        legacyObject.keys().forEach { key ->
            if (!mergedObject.has(key)) {
                val record = legacyObject.optJSONObject(key)
                val account = record?.let { runCatching { LinkedProviderAccount.fromJson(it) }.getOrNull() }
                if (account == null || account.providerId != key) {
                    rejected = true
                } else {
                    mergedObject.put(key, account.toJson())
                }
            }
        }
        return mergedObject.toString() to rejected
    }


    internal fun requireValidEncryptedBlobPresence(isPresent: Boolean, encryptedBlob: String, domain: String) {
        if (isPresent && encryptedBlob.isBlank()) {
            throw SecureVaultReadException("Saved $domain credential ciphertext is present but empty. The original storage was preserved.")
        }
    }

    private fun localDataPlaintextLimit(purpose: String): Int = when {
        purpose == "research_workspace_v2" -> 1_500_000
        purpose == "system_restore_transaction_v1" -> 8 * 1024 * 1024
        purpose == "conversation_index_v1" -> 256 * 1024
        purpose.startsWith("conversation_file_") -> 1_500_000
        else -> 128 * 1024
    }

    private fun localDataCiphertextLimit(purpose: String): Int = when {
        purpose == "research_workspace_v2" -> 2_500_000
        purpose == "system_restore_transaction_v1" -> 16 * 1024 * 1024
        purpose == "conversation_index_v1" -> 400_000
        purpose.startsWith("conversation_file_") -> 3_000_000
        else -> 200_000
    }

    /** Encrypt bounded app-private state with a purpose-specific AEAD domain. */
    fun encryptLocalData(context: Context, purpose: String, plaintext: String): String {
        require(purpose.matches(Regex("[a-z0-9_.-]{1,80}"))) { "Invalid local-data purpose." }
        val bytes = plaintext.toByteArray(Charsets.UTF_8)
        val maxBytes = localDataPlaintextLimit(purpose)
        require(bytes.size <= maxBytes) { "Local data exceeds the encrypted storage limit." }
        val aead = getOrInitAead(context) ?: throw IllegalStateException("Secure storage is unavailable.")
        val aad = "com.aetherai.app.local_data.v1:$purpose".toByteArray(Charsets.UTF_8)
        return Base64.encodeToString(aead.encrypt(bytes, aad), Base64.NO_WRAP)
    }

    /** Decrypts only data encrypted for the same explicit purpose. */
    fun decryptLocalData(context: Context, purpose: String, ciphertextB64: String): String {
        require(purpose.matches(Regex("[a-z0-9_.-]{1,80}"))) { "Invalid local-data purpose." }
        val maxCiphertextChars = localDataCiphertextLimit(purpose)
        require(ciphertextB64.length <= maxCiphertextChars) { "Encrypted local data exceeds the storage limit." }
        val aead = getOrInitAead(context) ?: throw IllegalStateException("Secure storage is unavailable.")
        val aad = "com.aetherai.app.local_data.v1:$purpose".toByteArray(Charsets.UTF_8)
        val plaintext = aead.decrypt(Base64.decode(ciphertextB64, Base64.NO_WRAP), aad)
        val maxBytes = localDataPlaintextLimit(purpose)
        require(plaintext.size <= maxBytes) { "Decrypted local data exceeds the storage limit." }
        return String(plaintext, Charsets.UTF_8)
    }

    internal fun resumeLegacyProviderCredentialCleanupIfNeeded(prefs: SharedPreferences, aead: Aead) {
        val hasLegacy = prefs.contains("provider_keys_json") ||
            prefs.contains("gemini_key") || prefs.contains("openai_key")
        if (!prefs.getBoolean(PROVIDER_REPLACEMENT_AUTHORITATIVE, false) || !hasLegacy) return
        val encryptedBlob = prefs.getString(ENCRYPTED_KEYS_BLOB, "").orEmpty()
        if (!prefs.contains(ENCRYPTED_KEYS_BLOB) || encryptedBlob.isBlank()) {
            throw SecureVaultReadException("Provider plaintext residue cannot be removed without an authoritative encrypted replacement.")
        }
        decodeProviderKeysBlob(aead, encryptedBlob)
        if (!prefs.edit().remove("provider_keys_json").remove("gemini_key").remove("openai_key").commit()) {
            throw SecureVaultReadException(
                "Encrypted provider credentials are authoritative, but leftover plaintext cleanup could not be committed. Retry secure vault recovery."
            )
        }
    }

    internal fun resumeLegacyLinkedAccountCleanupIfNeeded(prefs: SharedPreferences, aead: Aead) {
        if (!prefs.getBoolean(ACCOUNTS_REPLACEMENT_AUTHORITATIVE, false) ||
            !prefs.contains(LEGACY_ACCOUNTS_JSON)
        ) return
        val encryptedBlob = prefs.getString(ENCRYPTED_ACCOUNTS_BLOB, "").orEmpty()
        if (!prefs.contains(ENCRYPTED_ACCOUNTS_BLOB) || encryptedBlob.isBlank()) {
            throw SecureVaultReadException("Linked-account plaintext residue cannot be removed without an authoritative encrypted replacement.")
        }
        decodeLinkedAccountsBlob(aead, encryptedBlob)
        if (!prefs.edit().remove(LEGACY_ACCOUNTS_JSON).commit()) {
            throw SecureVaultReadException(
                "Encrypted linked accounts are authoritative, but leftover plaintext cleanup could not be committed. Retry secure vault recovery."
            )
        }
    }

    fun loadProviderKeys(context: Context, prefs: SharedPreferences): MutableMap<String, String> {
        val encryptedBlob = prefs.getString(ENCRYPTED_KEYS_BLOB, "").orEmpty()
        val hasEncryptedBlob = prefs.contains(ENCRYPTED_KEYS_BLOB)
        requireValidEncryptedBlobPresence(hasEncryptedBlob, encryptedBlob, "provider")
        // Once an encrypted replacement and this marker are committed atomically,
        // any leftover plaintext is cleanup residue, never a source to resurrect.
        val encryptedReplacementIsAuthoritative = prefs.getBoolean(PROVIDER_REPLACEMENT_AUTHORITATIVE, false)
        if (encryptedReplacementIsAuthoritative) {
            resumeLegacyProviderCredentialCleanupIfNeeded(prefs, getOrInitAead(context))
        }
        val legacyJson = if (encryptedReplacementIsAuthoritative) "" else prefs.getString("provider_keys_json", "").orEmpty()
        val legacyGemini = if (encryptedReplacementIsAuthoritative) "" else prefs.getString("gemini_key", "").orEmpty()
        val legacyOpenAi = if (encryptedReplacementIsAuthoritative) "" else prefs.getString("openai_key", "").orEmpty()
        val hasLegacy = legacyJson.isNotBlank() || legacyGemini.isNotBlank() || legacyOpenAi.isNotBlank()
        if (!hasEncryptedBlob && !hasLegacy) return mutableMapOf()
        val aead = getOrInitAead(context)
        val decryptedMap = if (hasEncryptedBlob) decodeProviderKeysBlob(aead, encryptedBlob) else mutableMapOf()
        if (legacyJson.isNotBlank()) {
            val obj = try { JSONObject(legacyJson) } catch (error: Exception) {
                throw SecureVaultReadException("Legacy provider credentials could not be decoded. The original values were preserved.", error)
            }
            obj.keys().forEach { key ->
                val value = obj.optString(key, "")
                if (value.isNotBlank() && decryptedMap[key].isNullOrBlank()) decryptedMap[key] = value
            }
        }
        if (legacyGemini.isNotBlank() && decryptedMap["gemini"].isNullOrBlank()) decryptedMap["gemini"] = legacyGemini
        if (legacyOpenAi.isNotBlank() && decryptedMap["openai"].isNullOrBlank()) decryptedMap["openai"] = legacyOpenAi
        if (hasLegacy) saveProviderKeys(context, prefs, decryptedMap)
        return decryptedMap
    }

    /** Compares only nonblank provider credentials; never exposes or logs their values. */
    fun providerKeyMapsMatch(expected: Map<String, String>, actual: Map<String, String>): Boolean {
        val cleanExpected = expected.filterValues { it.isNotBlank() }
        val cleanActual = actual.filterValues { it.isNotBlank() }
        return cleanActual.keys.containsAll(cleanExpected.keys) &&
            cleanExpected.all { (provider, key) -> cleanActual[provider] == key }
    }

    internal fun requireProviderKeyWriteAllowed(
        startupReadFailureActive: Boolean,
        allowUnreadableExisting: Boolean
    ) {
        if (startupReadFailureActive && !allowUnreadableExisting) {
            throw SecureVaultReadException(
                "Provider credentials were not changed because the startup vault read failed. Only an authenticated owner-selected backup restore may replace this credential domain."
            )
        }
    }

    internal fun requireNonEmptyRecoveryDomains(
        providerKeyCount: Int,
        linkedAccountCount: Int,
        providerReadFailureActive: Boolean,
        linkedReadFailureActive: Boolean
    ) {
        require(!providerReadFailureActive || providerKeyCount > 0) {
            "Credential recovery refused: the authenticated backup contains no provider keys for the unreadable provider-key domain."
        }
        require(!linkedReadFailureActive || linkedAccountCount > 0) {
            "Credential recovery refused: the authenticated backup contains no linked accounts for the unreadable linked-account domain."
        }
    }

    internal fun requireFullBackupCredentialState(
        providerReadFailureActive: Boolean,
        linkedReadFailureActive: Boolean,
        restoreJournalUnresolved: Boolean
    ) {
        require(!providerReadFailureActive && !linkedReadFailureActive && !restoreJournalUnresolved) {
            "Full System Backup refused because saved credentials or restore rollback state could not be verified. Retry secure vault recovery before exporting."
        }
    }

    internal fun requireCredentialWriteAllowedDuringRestore(
        allowAuthenticatedRestoreTransaction: Boolean,
        restoreJournalUnresolved: Boolean
    ) {
        require(allowAuthenticatedRestoreTransaction || !restoreJournalUnresolved) {
            "Credential writes are blocked while a backup restore rollback is unresolved. Retry secure vault recovery first."
        }
    }

    internal data class CredentialReadFailureState(
        val providerKeys: Boolean,
        val linkedAccounts: Boolean
    )

    internal fun credentialReadFailureStateAfterRestoreRollback(
        previousProviderFailureActive: Boolean,
        previousLinkedAccountsFailureActive: Boolean,
        rollbackFailures: List<String>
    ): CredentialReadFailureState {
        val credentialStateUnverified = rollbackFailures.any {
            it == "aether_settings" || it == "restore_terminal_marker" || it == "restore_journal_cleanup" || it == "conversation_history"
        }
        return if (credentialStateUnverified) {
            CredentialReadFailureState(providerKeys = true, linkedAccounts = true)
        } else {
            CredentialReadFailureState(
                providerKeys = previousProviderFailureActive,
                linkedAccounts = previousLinkedAccountsFailureActive
            )
        }
    }

    fun saveProviderKeys(
        context: Context,
        prefs: SharedPreferences,
        keysMap: Map<String, String>,
        startupReadFailureActive: Boolean = false
    ) = saveProviderKeysInternal(
        context, prefs, keysMap, allowUnreadableExisting = false,
        startupReadFailureActive = startupReadFailureActive
    )

    /** Only call after the owner selects and authenticates a portable System Backup for credential recovery. */
    fun saveProviderKeysFromVerifiedRestore(
        context: Context,
        prefs: SharedPreferences,
        keysMap: Map<String, String>,
        replaceUnreadableExisting: Boolean = false
    ) = saveProviderKeysInternal(
        context, prefs, keysMap, allowUnreadableExisting = replaceUnreadableExisting,
        startupReadFailureActive = false,
        allowAuthenticatedRestoreTransaction = true
    )

    private fun saveProviderKeysInternal(
        context: Context,
        prefs: SharedPreferences,
        keysMap: Map<String, String>,
        allowUnreadableExisting: Boolean,
        startupReadFailureActive: Boolean,
        allowAuthenticatedRestoreTransaction: Boolean = false
    ) {
        requireProviderKeyWriteAllowed(startupReadFailureActive, allowUnreadableExisting)
        requireCredentialWriteAllowedDuringRestore(
            allowAuthenticatedRestoreTransaction = allowAuthenticatedRestoreTransaction,
            restoreJournalUnresolved = hasUnresolvedSystemRestoreRollback(context)
        )
        val cleanMap = keysMap.filterValues { it.isNotBlank() }
        val jsonPayload = JSONObject().apply { cleanMap.forEach { (k, v) -> put(k, v) } }.toString()
        val aead = getOrInitAead(context)
        val existingBlob = prefs.getString(ENCRYPTED_KEYS_BLOB, "").orEmpty()
        if (!allowUnreadableExisting) {
            requireValidEncryptedBlobPresence(prefs.contains(ENCRYPTED_KEYS_BLOB), existingBlob, "provider")
            if (prefs.contains(ENCRYPTED_KEYS_BLOB)) decodeProviderKeysBlob(aead, existingBlob)
        }
        val encrypted = aead.encrypt(jsonPayload.toByteArray(Charsets.UTF_8), ASSOCIATED_DATA.toByteArray(Charsets.UTF_8))
        val previousBlobPresent = prefs.contains(ENCRYPTED_KEYS_BLOB)
        val previousBlob = prefs.getString(ENCRYPTED_KEYS_BLOB, null)
        val previousAuthoritativePresent = prefs.contains(PROVIDER_REPLACEMENT_AUTHORITATIVE)
        val previousAuthoritative = prefs.getBoolean(PROVIDER_REPLACEMENT_AUTHORITATIVE, false)
        val committed = prefs.edit()
            .putString(ENCRYPTED_KEYS_BLOB, Base64.encodeToString(encrypted, Base64.NO_WRAP))
            .putBoolean(PROVIDER_REPLACEMENT_AUTHORITATIVE, true)
            .commit()
        if (!committed) {
            restoreFailedCredentialBlobCache(
                prefs, ENCRYPTED_KEYS_BLOB, previousBlobPresent, previousBlob,
                PROVIDER_REPLACEMENT_AUTHORITATIVE, previousAuthoritativePresent, previousAuthoritative
            )
            throw IllegalStateException("Android could not persist encrypted provider credentials.")
        }
        val persisted = decodeProviderKeysBlob(aead, prefs.getString(ENCRYPTED_KEYS_BLOB, "").orEmpty())
        check(providerKeyMapsMatch(cleanMap, persisted)) {
            "Encrypted provider credentials failed read-back verification. Legacy recovery values were preserved."
        }
        if (!prefs.edit().remove("provider_keys_json").remove("gemini_key").remove("openai_key").commit()) {
            throw CredentialCleanupException(
                "Encrypted provider credentials were verified, but legacy cleanup could not be committed."
            )
        }
    }


    fun loadLinkedAccountsJson(context: Context, prefs: SharedPreferences): String {
        val encryptedBlob = prefs.getString(ENCRYPTED_ACCOUNTS_BLOB, "").orEmpty()
        val hasEncryptedBlob = prefs.contains(ENCRYPTED_ACCOUNTS_BLOB)
        requireValidEncryptedBlobPresence(hasEncryptedBlob, encryptedBlob, "linked-account")
        val encryptedReplacementIsAuthoritative = prefs.getBoolean(ACCOUNTS_REPLACEMENT_AUTHORITATIVE, false)
        if (encryptedReplacementIsAuthoritative && prefs.contains(LEGACY_ACCOUNTS_JSON)) {
            // Run before the empty-domain fast path: an authoritative marker with a
            // leftover plaintext key must verify the encrypted replacement and finish cleanup.
            resumeLegacyLinkedAccountCleanupIfNeeded(prefs, getOrInitAead(context))
        }
        val legacyRaw = if (encryptedReplacementIsAuthoritative) "" else prefs.getString(LEGACY_ACCOUNTS_JSON, "").orEmpty()
        if (!hasEncryptedBlob && legacyRaw.isBlank()) return "{}"
        val aead = getOrInitAead(context)
        val decryptedJson = if (hasEncryptedBlob) decodeLinkedAccountsBlob(aead, encryptedBlob) else "{}"
        if (legacyRaw.isNotBlank()) {
            // The tolerant merger distinguishes malformed legacy residue from the
            // authenticated encrypted collection. Do not pre-parse and fail early.
            val (merged, rejectedLegacyRecords) =
                mergeLinkedAccountsJsonPreservingInvalid(decryptedJson, legacyRaw)
            if (rejectedLegacyRecords) {
                // An authenticated encrypted collection remains usable even if an old
                // plaintext migration residue contains one malformed/untrusted record.
                // Keep the legacy source untouched for forensic recovery; do not let it
                // take the authenticated domain offline. If no encrypted collection
                // exists, retain the previous fail-closed behavior for legacy-only data.
                if (!hasEncryptedBlob) {
                    throw SecureVaultReadException(
                        "Legacy linked provider accounts contain invalid records. The original values were preserved."
                    )
                }
            } else {
                saveLinkedAccountsJson(context, prefs, merged)
            }
            return merged
        }
        return decryptedJson
    }

    fun saveLinkedAccountsJson(
        context: Context,
        prefs: SharedPreferences,
        accountsJson: String,
        startupReadFailureActive: Boolean = false
    ) = saveLinkedAccountsJsonInternal(
        context, prefs, accountsJson, allowUnreadableExisting = false,
        startupReadFailureActive = startupReadFailureActive
    )

    /** Only call after the owner selects and authenticates a portable System Backup for credential recovery. */
    fun saveLinkedAccountsJsonFromVerifiedRestore(
        context: Context,
        prefs: SharedPreferences,
        accountsJson: String,
        replaceUnreadableExisting: Boolean = false
    ) = saveLinkedAccountsJsonInternal(
        context, prefs, accountsJson, allowUnreadableExisting = replaceUnreadableExisting,
        startupReadFailureActive = false,
        allowAuthenticatedRestoreTransaction = true
    )

    private fun saveLinkedAccountsJsonInternal(
        context: Context,
        prefs: SharedPreferences,
        accountsJson: String,
        allowUnreadableExisting: Boolean,
        startupReadFailureActive: Boolean,
        allowAuthenticatedRestoreTransaction: Boolean = false
    ) {
        requireProviderKeyWriteAllowed(startupReadFailureActive, allowUnreadableExisting)
        requireCredentialWriteAllowedDuringRestore(
            allowAuthenticatedRestoreTransaction = allowAuthenticatedRestoreTransaction,
            restoreJournalUnresolved = hasUnresolvedSystemRestoreRollback(context)
        )
        val cleanJson = accountsJson.trim().ifBlank { "{}" }
        val aead = getOrInitAead(context)
        val existingBlob = prefs.getString(ENCRYPTED_ACCOUNTS_BLOB, "").orEmpty()
        if (!allowUnreadableExisting) {
            requireValidEncryptedBlobPresence(prefs.contains(ENCRYPTED_ACCOUNTS_BLOB), existingBlob, "linked-account")
            if (prefs.contains(ENCRYPTED_ACCOUNTS_BLOB)) decodeLinkedAccountsBlob(aead, existingBlob)
        }
        try { JSONObject(cleanJson) } catch (error: Exception) {
            throw IllegalArgumentException("Linked provider accounts must be a valid JSON object.", error)
        }
        val encrypted = aead.encrypt(cleanJson.toByteArray(Charsets.UTF_8), ACCOUNTS_ASSOCIATED_DATA.toByteArray(Charsets.UTF_8))
        val previousBlobPresent = prefs.contains(ENCRYPTED_ACCOUNTS_BLOB)
        val previousBlob = prefs.getString(ENCRYPTED_ACCOUNTS_BLOB, null)
        val previousAuthoritativePresent = prefs.contains(ACCOUNTS_REPLACEMENT_AUTHORITATIVE)
        val previousAuthoritative = prefs.getBoolean(ACCOUNTS_REPLACEMENT_AUTHORITATIVE, false)
        val committed = prefs.edit()
            .putString(ENCRYPTED_ACCOUNTS_BLOB, Base64.encodeToString(encrypted, Base64.NO_WRAP))
            .putBoolean(ACCOUNTS_REPLACEMENT_AUTHORITATIVE, true)
            .commit()
        if (!committed) {
            restoreFailedCredentialBlobCache(
                prefs, ENCRYPTED_ACCOUNTS_BLOB, previousBlobPresent, previousBlob,
                ACCOUNTS_REPLACEMENT_AUTHORITATIVE, previousAuthoritativePresent, previousAuthoritative
            )
            throw IllegalStateException("Android could not persist encrypted linked-account credentials.")
        }
        val persisted = decodeLinkedAccountsBlob(aead, prefs.getString(ENCRYPTED_ACCOUNTS_BLOB, "").orEmpty()).trim().ifBlank { "{}" }
        check(persisted == cleanJson) { "Encrypted linked-account credentials failed read-back verification. Legacy recovery values were preserved." }
        if (!prefs.edit().remove(LEGACY_ACCOUNTS_JSON).commit()) {
            throw CredentialCleanupException(
                "Encrypted linked-account credentials were verified, but legacy cleanup could not be committed."
            )
        }
    }


    fun serializeWorkspaceData(context: Context): String = JSONObject().apply {
        put("triggerRules", JSONArray().apply {
            com.aetherai.app.data.NousTriggerEngine.loadRules(context).forEach { r ->
                put(JSONObject().put("id", r.id).put("name", r.name).put("triggerType", r.triggerType)
                    .put("matchPattern", r.matchPattern).put("promptOrReplyTemplate", r.promptOrReplyTemplate)
                    .put("autoExecute", r.autoExecute).put("enabled", r.enabled))
            }
        })
        put("pendingTriggerActions", JSONArray().apply {
            com.aetherai.app.data.NousTriggerEngine.loadPendingActions(context).forEach { a ->
                put(JSONObject().put("id", a.id).put("ruleName", a.ruleName).put("summary", a.summary)
                    .put("draftReply", a.draftReply).put("targetAlertId", a.targetAlertId ?: "")
                    .put("createdAtMillis", a.createdAtMillis))
            }
        })
        put("connectorTokens", JSONObject().apply {
            com.aetherai.app.data.NousSkillPackEngine.loadConnectors(context).forEach { connector ->
                val token = com.aetherai.app.data.NousSkillPackEngine.loadConnectorToken(context, connector.id)
                if (token.isNotBlank()) put(connector.id, token)
            }
        })
        // Export plaintext only inside the outer PBKDF2/AES-GCM backup envelope. The
        // per-device Keystore ciphertext is intentionally not portable and must never
        // be copied to another installation.
        put("researchWorkspaceSnapshot", com.aetherai.app.agent.ResearchWorkspaceStore.create(context).exportForBackup())
        // Persistent memory is decrypted locally, then protected only by the outer user-passphrase backup envelope.
        // Never export device-bound Keystore ciphertext as if it were portable.
        put("persistentMemoryJson", com.aetherai.app.data.NousMemoryStore.exportFactsJson(context))
        put("persistentMemoryEnabled", com.aetherai.app.data.NousMemoryStore.isMemoryEnabled(context))
        put("preferenceFiles", JSONObject().apply {
            listOf("aether_settings", "nous_skill_packs_v1", "nous_deep_control_guard_v1",
                "nous_assistant_persona").forEach { fileName ->
                val source = context.getSharedPreferences(fileName, Context.MODE_PRIVATE)
                val safe = JSONObject()
                source.all.forEach { (key, value) ->
                    if (isRestorableBackupPreferenceKey(key)) when (value) {
                        is String, is Boolean, is Int, is Long, is Float -> safe.put(key, value)
                        is Set<*> -> safe.put(key, JSONArray(value.filterIsInstance<String>()))
                    }
                }
                put(fileName, safe)
            }
        })
    }.toString()

    fun restoreWorkspaceData(
        context: Context,
        rawJson: String,
        restoreTriggers: Boolean = true,
        restoreSettings: Boolean = true,
        restoreAssistantData: Boolean = true,
        restoreConnectorTokens: Boolean = true,
        restoreResearchWorkspace: Boolean = true,
        replaceExistingResearchWorkspace: Boolean = false
    ): Pair<Int, Int> {
        if (rawJson.isBlank()) return 0 to 0
        val workspace = JSONObject(rawJson)
        var rulesCount = 0
        var pendingCount = 0
        if (restoreTriggers) {
            val rulesArray = workspace.optJSONArray("triggerRules") ?: JSONArray()
            val rules = (0 until rulesArray.length()).mapNotNull { i ->
                val r = rulesArray.optJSONObject(i) ?: return@mapNotNull null
                com.aetherai.app.data.NousTriggerRule(
                    id = r.optString("id"), name = r.optString("name", "Restored rule"),
                    triggerType = r.optString("triggerType", "notification"), matchPattern = r.optString("matchPattern"),
                    promptOrReplyTemplate = r.optString("promptOrReplyTemplate"), autoExecute = r.optBoolean("autoExecute"),
                    enabled = r.optBoolean("enabled", true)
                )
            }
            check(com.aetherai.app.data.NousTriggerEngine.saveRules(context, rules)) {
                "Restored trigger rules could not be durably saved."
            }
            check(com.aetherai.app.data.NousTriggerEngine.loadRules(context) == rules) {
                "Restored trigger rules could not be verified."
            }
            val pendingArray = workspace.optJSONArray("pendingTriggerActions") ?: JSONArray()
            val pending = (0 until pendingArray.length()).mapNotNull { i ->
                val a = pendingArray.optJSONObject(i) ?: return@mapNotNull null
                com.aetherai.app.data.PendingTriggerAction(
                    id = a.optString("id"), ruleName = a.optString("ruleName"), summary = a.optString("summary"),
                    draftReply = a.optString("draftReply"), targetAlertId = a.optString("targetAlertId").ifBlank { null },
                    createdAtMillis = a.optLong("createdAtMillis", System.currentTimeMillis())
                )
            }
            // Workspace restore is an import boundary: retain the newest bounded approvals.
            // Live queue writes still reject overflow so a new draft cannot evict an existing one.
            val retainedPending = pending.takeLast(com.aetherai.app.data.NousTriggerEngine.MAX_PENDING_ACTIONS)
            check(com.aetherai.app.data.NousTriggerEngine.savePendingActions(context, retainedPending)) {
                "Restored pending trigger actions could not be durably saved."
            }
            check(com.aetherai.app.data.NousTriggerEngine.loadPendingActions(context) == retainedPending) {
                "Restored pending trigger actions could not be verified."
            }
            rulesCount = rules.size
            pendingCount = retainedPending.size
        }
        val prefFiles = workspace.optJSONObject("preferenceFiles")
        if (prefFiles != null && (restoreSettings || restoreAssistantData)) {
            prefFiles.keys().forEach { fileName ->
                // A backup may select only preference files that the current exporter owns.
                // Never let backup data target Keystore, OAuth, owner-lock or arbitrary app state.
                if (!isRestorableBackupPreferenceFile(fileName)) return@forEach
                val allowed = if (fileName == "aether_settings") restoreSettings else restoreAssistantData
                if (!allowed) return@forEach
                val values = prefFiles.optJSONObject(fileName) ?: return@forEach
                if (fileName == "nous_persistent_memory") {
                    // Older backups stored legacy plaintext facts inside the outer encrypted envelope.
                    // Ignore any device-bound ciphertext from intermediate builds.
                    if (restoreAssistantData) {
                        if (values.has("memory_enabled")) {
                            val expectedEnabled = values.optBoolean("memory_enabled", true)
                            com.aetherai.app.data.NousMemoryStore.setMemoryEnabled(context, expectedEnabled)
                            check(com.aetherai.app.data.NousMemoryStore.isMemoryEnabled(context) == expectedEnabled) {
                                "Restored saved-memory setting failed read-back verification."
                            }
                        }
                        val legacyFacts = values.optString("facts_json", "")
                        if (legacyFacts.isNotBlank()) {
                            com.aetherai.app.data.NousMemoryStore.restoreFactsJson(context, legacyFacts)
                        }
                    }
                    return@forEach
                }
                val expectedValues = linkedMapOf<String, Any>()
                val editor = context.getSharedPreferences(fileName, Context.MODE_PRIVATE).edit()
                values.keys().forEach { key ->
                    if (!isRestorableBackupPreferenceKey(key)) return@forEach
                    val value = values.opt(key)
                    if (fileName == "nous_deep_control_guard_v1" && key == "policy_json") {
                        require(value is String) {
                            "Restored Deep Control policy must be a JSON string; wrong primitive types are rejected before commit."
                        }
                        // Validate before the preference editor is committed so malformed backup
                        // data cannot make the terminal restore marker point at an unreadable policy.
                        org.json.JSONObject(value)
                    }
                    when (value) {
                        is Boolean -> { editor.putBoolean(key, value); expectedValues[key] = value }
                        is Int -> { editor.putInt(key, value); expectedValues[key] = value }
                        is Long -> { editor.putLong(key, value); expectedValues[key] = value }
                        is Double -> { val normalized = value.toFloat(); editor.putFloat(key, normalized); expectedValues[key] = normalized }
                        is String -> { editor.putString(key, value); expectedValues[key] = value }
                        is JSONArray -> {
                            val normalized = (0 until value.length()).map { value.optString(it) }.toSet()
                            editor.putStringSet(key, normalized)
                            expectedValues[key] = normalized
                        }
                    }
                }
                check(editor.commit()) { "Could not persist restored preferences for $fileName." }
                val persistedValues = context.getSharedPreferences(fileName, Context.MODE_PRIVATE).all
                expectedValues.forEach { (key, expected) ->
                    check(persistedValues[key] == expected) {
                        "Restored preference $fileName/$key failed read-back verification."
                    }
                }
            }
        }
        if (restoreAssistantData && workspace.has("persistentMemoryJson")) {
            val memoryJson = workspace.optString("persistentMemoryJson", "")
            if (memoryJson.isNotBlank()) {
                com.aetherai.app.data.NousMemoryStore.restoreFactsJson(context, memoryJson)
            }
        }
        // The enabled/disabled preference is independent of whether this backup contains facts.
        if (restoreAssistantData && workspace.has("persistentMemoryEnabled")) {
            val expectedEnabled = workspace.optBoolean("persistentMemoryEnabled", true)
            com.aetherai.app.data.NousMemoryStore.setMemoryEnabled(context, expectedEnabled)
            check(com.aetherai.app.data.NousMemoryStore.isMemoryEnabled(context) == expectedEnabled) {
                "Restored saved-memory setting failed read-back verification."
            }
        }
        if (restoreConnectorTokens) {
            val connectorTokens = workspace.optJSONObject("connectorTokens")
            if (connectorTokens != null) connectorTokens.keys().forEach { connectorId ->
                val token = connectorTokens.optString(connectorId)
                if (token.isNotBlank()) {
                    com.aetherai.app.data.NousSkillPackEngine.saveConnectorToken(context, connectorId, token)
                    check(com.aetherai.app.data.NousSkillPackEngine.loadConnectorToken(context, connectorId) == token) { "Connector credential $connectorId could not be verified after restore." }
                }
            }
        }
        val researchSnapshot = workspace.optString("researchWorkspaceSnapshot", "")
        if (restoreResearchWorkspace && researchSnapshot.isNotBlank()) {
            check(com.aetherai.app.agent.ResearchWorkspaceStore.create(context).restoreFromBackup(researchSnapshot, replaceExistingResearchWorkspace)) {
                "Research Workspace could not be restored and verified on this device. Existing encrypted workspace data was preserved."
            }
        }
        return rulesCount to pendingCount
    }


    private const val BACKUP_V4_FORMAT = "nous_system_backup_v4"
    private const val BACKUP_V4_TYPE = "FULL_SYSTEM_BACKUP"
    private const val BACKUP_V4_KDF = "PBKDF2-HMAC-SHA256"
    private const val BACKUP_V4_CIPHER = "AES-256-GCM"
    private const val BACKUP_V4_PURPOSE = "nous-system-backup-v4"
    private const val BACKUP_V4_SCHEMA = 4
    private const val BACKUP_V4_ITERATIONS = 600000
    private const val BACKUP_V4_MIN_ITERATIONS = 310000
    private const val BACKUP_V4_MAX_ITERATIONS = 600000
    private const val MAX_BACKUP_JSON_CHARS = 50_000_000
    private const val MAX_BACKUP_CIPHER_B64_CHARS = 49_000_000

    private const val BACKUP_V4_GCM_TAG_BYTES = 16L

    /** Includes the GCM authentication tag in the encoded-ciphertext limit before encryption. */
    internal fun isBackupPlaintextWithinCipherLimit(plaintextBytes: Long): Boolean {
        if (plaintextBytes < 0L) return false
        val maximumCipherBytes = MAX_BACKUP_CIPHER_B64_CHARS.toLong() * 3L / 4L
        return plaintextBytes <= maximumCipherBytes - BACKUP_V4_GCM_TAG_BYTES
    }

    private fun deriveBackupAesKey(passphrase: String, salt: ByteArray, iterations: Int): SecretKeySpec {
        val passChars = passphrase.toCharArray()
        val spec = PBEKeySpec(passChars, salt, iterations, 256)
        val keyBytes = try {
            SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
        } finally {
            spec.clearPassword()
            passChars.fill('\u0000')
        }
        return try {
            SecretKeySpec(keyBytes, "AES")
        } finally {
            keyBytes.fill(0)
        }
    }

    private fun backupV4AssociatedData(
        format: String,
        schemaVersion: Int,
        backupType: String,
        kdf: String,
        iterations: Int,
        cipherName: String,
        purpose: String,
        saltB64: String,
        ivB64: String
    ): ByteArray = listOf(
        "product=NOUS",
        "format=$format",
        "schemaVersion=$schemaVersion",
        "backupType=$backupType",
        "kdf=$kdf",
        "kdfIterations=$iterations",
        "cipher=$cipherName",
        "purpose=$purpose",
        "saltB64=$saltB64",
        "ivB64=$ivB64"
    ).joinToString("\\n").toByteArray(Charsets.UTF_8)


    fun exportEncryptedVaultBackup(
        passphrase: String,
        keysMap: Map<String, String>,
        linkedAccountsJson: String,
        settingsMap: Map<String, Any?>,
        conversationsJson: String = "",
        workspaceDataJson: String = ""
    ): String {
        val cleanPass = passphrase.trim()
        require(cleanPass.length >= 20) { "Use a memorable backup passphrase of at least 20 characters for new backups." }
        val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }
        val iv = ByteArray(12).also { SecureRandom().nextBytes(it) }
        val saltB64 = java.util.Base64.getEncoder().encodeToString(salt)
        val ivB64 = java.util.Base64.getEncoder().encodeToString(iv)
        val secretKey = deriveBackupAesKey(cleanPass, salt, BACKUP_V4_ITERATIONS)

        val payloadObj = JSONObject().apply {
            put("keys", JSONObject().apply {
                keysMap.filterValues { it.isNotBlank() }.forEach { (k, v) -> put(k, v) }
            })
            put("linkedAccountsJson", linkedAccountsJson.ifBlank { "{}" })
            put("settings", JSONObject().apply {
                settingsMap.forEach { (k, v) -> if (v != null) put(k, v) }
            })
            if (conversationsJson.isNotBlank()) put("conversationsJson", conversationsJson)
            if (workspaceDataJson.isNotBlank()) put("workspaceData", JSONObject(workspaceDataJson))
            put("backupManifest", JSONObject().apply {
                put("product", "NOUS")
                put("backupType", BACKUP_V4_TYPE)
                put("formatVersion", BACKUP_V4_SCHEMA)
                put("included", JSONArray(listOf(
                    "provider_api_keys", "linked_account_tokens", "provider_and_routing_settings",
                    "appearance_and_assistant_preferences", "conversation_history_and_saved_previews",
                    "trigger_rules", "pending_trigger_actions", "custom_skills_and_connectors",
                    "connector_credentials", "assistant_persona", "persistent_memory",
                    "safety_configuration", "research_workspace_portable"
                )))
                put("excluded", JSONArray(listOf(
                    "installed_apk_and_android_os", "downloaded_local_ai_models_and_rebuildable_cache",
                    "android_permission_grants_and_device_bound_keystore_keys",
                    "original_full_resolution_chat_attachments_not_retained_by_chat_history"
                )))
                put("notes", "NOUS system backup v4. PBKDF2-HMAC-SHA256 with 600000 iterations (imports accept 310000-600000) and AES-256-GCM. Header metadata is authenticated as GCM associated data. Credentials are re-encrypted on restore. Research Workspace records are serialized in memory and re-encrypted with the destination device Keystore key on restore.")
            })
            put("exportedAt", System.currentTimeMillis())
        }

        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, secretKey, GCMParameterSpec(128, iv))
        cipher.updateAAD(backupV4AssociatedData(
            BACKUP_V4_FORMAT, BACKUP_V4_SCHEMA, BACKUP_V4_TYPE, BACKUP_V4_KDF,
            BACKUP_V4_ITERATIONS, BACKUP_V4_CIPHER, BACKUP_V4_PURPOSE, saltB64, ivB64
        ))
        val payloadBytes = payloadObj.toString().toByteArray(Charsets.UTF_8)
        require(isBackupPlaintextWithinCipherLimit(payloadBytes.size.toLong())) {
            "Backup contents exceed the supported size limit."
        }
        val cipherText = cipher.doFinal(payloadBytes)
        val cipherB64 = java.util.Base64.getEncoder().encodeToString(cipherText)
        val wrapper = JSONObject().apply {
            put("format", BACKUP_V4_FORMAT)
            put("schemaVersion", BACKUP_V4_SCHEMA)
            put("backupType", BACKUP_V4_TYPE)
            put("kdf", BACKUP_V4_KDF)
            put("kdfIterations", BACKUP_V4_ITERATIONS)
            put("cipher", BACKUP_V4_CIPHER)
            put("purpose", BACKUP_V4_PURPOSE)
            put("saltB64", saltB64)
            put("ivB64", ivB64)
            put("cipherB64", cipherB64)
        }.toString(2)
        require(wrapper.length <= MAX_BACKUP_JSON_CHARS) { "Encrypted backup exceeds the supported size limit." }
        return wrapper
    }

    data class RestoredVaultData(
        val keys: Map<String, String>,
        val linkedAccountsJson: String,
        val settings: Map<String, Any?>,
        val conversationsJson: String = "",
        val workspaceDataJson: String = "",
        val backupManifestJson: String = "{}",
        val formatVersion: Int = 1
    )

    /**
     * Metadata-only summary of a decrypted backup. It never exposes credential values,
     * connector tokens, preference values, conversation text or workspace content.
     */
    data class BackupPreflightReport(
        val formatVersion: Int,
        val credentialCount: Int,
        val linkedAccountCount: Int,
        val settingCount: Int,
        val conversationCount: Int,
        val malformedConversationCount: Int,
        val triggerRuleCount: Int,
        val pendingActionCount: Int,
        val connectorCount: Int,
        val preferenceFileCount: Int,
        val preferenceValueCount: Int,
        val researchWorkspaceRecordCount: Int,
        val errors: List<String>,
        val warnings: List<String>
    ) {
        val isValid: Boolean get() = errors.isEmpty()
    }

    private const val MAX_BACKUP_CONVERSATIONS = 500

    /**
     * Validate decrypted V4 payload structure before any restore transaction can mutate
     * owner data. Counts are safe to show in a restore preview; secret values are omitted.
     */
    fun preflightRestoredVaultData(restored: RestoredVaultData): BackupPreflightReport {
        val errors = mutableListOf<String>()
        val warnings = mutableListOf<String>()
        fun objectValue(raw: String, field: String): JSONObject? {
            if (raw.isBlank()) return JSONObject()
            return runCatching { JSONObject(raw) }.getOrElse {
                errors += "Backup $field is not a valid JSON object."
                null
            }
        }
        val linkedAccounts = objectValue(restored.linkedAccountsJson, "linked-account data")
        val conversations = if (restored.conversationsJson.isBlank()) JSONArray() else runCatching {
            JSONArray(restored.conversationsJson)
        }.getOrElse {
            errors += "Backup conversation history is not a valid JSON array."
            JSONArray()
        }
        if (conversations.length() > MAX_BACKUP_CONVERSATIONS) {
            errors += "Backup contains more than the supported 500 conversations."
        }
        var validConversations = 0
        var malformedConversations = 0
        for (index in 0 until conversations.length()) {
            val item = conversations.optJSONObject(index)
            val messages = item?.optJSONArray("messages")
            if (item == null || messages == null || messages.length() == 0) {
                malformedConversations++
            } else {
                validConversations++
            }
        }
        if (malformedConversations > 0) {
            warnings += "$malformedConversations conversation record(s) are malformed and will be skipped."
        }

        val workspace = objectValue(restored.workspaceDataJson, "workspace data")
        var triggerRules = 0
        var pendingActions = 0
        var connectors = 0
        var preferenceFiles = 0
        var preferenceValues = 0
        var researchRecords = 0
        if (workspace != null) {
            if (workspace.has("triggerRules")) {
                val rules = workspace.optJSONArray("triggerRules")
                if (rules == null) errors += "Backup trigger rules must be a JSON array."
                else {
                    triggerRules = rules.length()
                    if ((0 until rules.length()).any { rules.optJSONObject(it) == null }) {
                        errors += "Backup trigger rules contain a malformed record."
                    }
                }
            }
            if (workspace.has("pendingTriggerActions")) {
                val actions = workspace.optJSONArray("pendingTriggerActions")
                if (actions == null) errors += "Backup pending trigger actions must be a JSON array."
                else {
                    pendingActions = actions.length()
                    if ((0 until actions.length()).any { actions.optJSONObject(it) == null }) {
                        errors += "Backup pending trigger actions contain a malformed record."
                    }
                }
            }
            if (workspace.has("connectorTokens")) {
                val tokenObject = workspace.optJSONObject("connectorTokens")
                if (tokenObject == null) errors += "Backup connector data must be a JSON object."
                else {
                    connectors = tokenObject.length()
                    val keys = tokenObject.keys()
                    while (keys.hasNext()) {
                        val key = keys.next()
                        if (tokenObject.opt(key) !is String) {
                            errors += "Backup connector data contains an invalid credential entry."
                            break
                        }
                    }
                }
            }
            if (workspace.has("preferenceFiles")) {
                val files = workspace.optJSONObject("preferenceFiles")
                if (files == null) errors += "Backup preference data must be a JSON object."
                else {
                    val names = files.keys()
                    while (names.hasNext()) {
                        val name = names.next()
                        val values = files.optJSONObject(name)
                        if (values == null) {
                            errors += "Backup preference file entry is malformed."
                            break
                        }
                        preferenceFiles++
                        preferenceValues += values.length()
                        if (!isRestorableBackupPreferenceFile(name)) {
                            warnings += "One unsupported preference file will be ignored."
                        }
                    }
                }
            }
            if (workspace.has("researchWorkspaceSnapshot")) {
                val snapshotRaw = workspace.opt("researchWorkspaceSnapshot")
                if (snapshotRaw !is String) {
                    errors += "Backup Research Workspace snapshot must be text."
                } else if (snapshotRaw.isNotBlank()) {
                    val snapshot = runCatching { JSONObject(snapshotRaw) }.getOrElse {
                        errors += "Backup Research Workspace snapshot is malformed."
                        null
                    }
                    if (snapshot != null) {
                        listOf("projects", "tasks", "evidence").forEach { field ->
                            val array = snapshot.optJSONArray(field)
                            if (array != null) researchRecords += array.length()
                            else if (snapshot.has(field)) errors += "Backup Research Workspace $field must be an array."
                        }
                    }
                }
            }
        }
        return BackupPreflightReport(
            formatVersion = restored.formatVersion,
            credentialCount = restored.keys.size,
            linkedAccountCount = linkedAccounts?.length() ?: 0,
            settingCount = restored.settings.size,
            conversationCount = validConversations,
            malformedConversationCount = malformedConversations,
            triggerRuleCount = triggerRules,
            pendingActionCount = pendingActions,
            connectorCount = connectors,
            preferenceFileCount = preferenceFiles,
            preferenceValueCount = preferenceValues,
            researchWorkspaceRecordCount = researchRecords,
            errors = errors.distinct(),
            warnings = warnings.distinct()
        )
    }


    fun importEncryptedVaultBackup(rawJson: String, passphrase: String): RestoredVaultData {
        require(rawJson.isNotBlank() && rawJson.length <= MAX_BACKUP_JSON_CHARS) {
            "Selected backup is empty or exceeds the supported size limit."
        }
        val cleanPass = passphrase.trim()
        require(cleanPass.isNotEmpty()) { "Enter the passphrase used when exporting this vault backup." }
        val wrapper = JSONObject(rawJson)
        val format = wrapper.optString("format")
        val isV4 = format == BACKUP_V4_FORMAT
        require(format == "aether_encrypted_vault_v1" ||
            format == "nous_system_backup_v2" ||
            format == "nous_system_backup_v3" ||
            isV4
        ) { "Selected file is not a supported NOUS backup." }

        val saltB64 = wrapper.getString("saltB64")
        val ivB64 = wrapper.getString("ivB64")
        val cipherB64 = wrapper.getString("cipherB64")
        require(cipherB64.isNotBlank() && cipherB64.length <= MAX_BACKUP_CIPHER_B64_CHARS) {
            "Encrypted backup payload is missing or too large."
        }
        if (isV4) {
            require(wrapper.optInt("schemaVersion", -1) == BACKUP_V4_SCHEMA) { "Unsupported backup schema version." }
            require(wrapper.optString("backupType") == BACKUP_V4_TYPE) { "Unsupported backup type." }
            require(wrapper.optString("kdf") == BACKUP_V4_KDF) { "Unsupported backup key-derivation algorithm." }
            require(wrapper.optString("cipher") == BACKUP_V4_CIPHER) { "Unsupported backup encryption algorithm." }
            require(wrapper.optString("purpose") == BACKUP_V4_PURPOSE) { "Unsupported backup purpose." }
            require(saltB64.length == 24 && ivB64.length == 16) { "Backup salt or nonce length is invalid." }
        }

        val salt = java.util.Base64.getDecoder().decode(saltB64)
        val iv = java.util.Base64.getDecoder().decode(ivB64)
        val cipherBytes = java.util.Base64.getDecoder().decode(cipherB64)
        if (isV4) {
            require(salt.size == 16 && iv.size == 12 && cipherBytes.size >= 16) {
                "Backup salt, nonce or authenticated payload is invalid."
            }
            require(java.util.Base64.getEncoder().encodeToString(salt) == saltB64 &&
                java.util.Base64.getEncoder().encodeToString(iv) == ivB64) {
                "Backup header encoding is not canonical."
            }
        }

        val iterations = if (isV4) {
            wrapper.optInt("kdfIterations", -1).also {
                require(it in BACKUP_V4_MIN_ITERATIONS..BACKUP_V4_MAX_ITERATIONS) {
                    "Backup key-derivation work factor is outside the supported range."
                }
            }
        } else {
            wrapper.optInt("kdfIterations", 65536).coerceIn(65536, 600000)
        }
        val secretKey = deriveBackupAesKey(cleanPass, salt, iterations)
        val plainBytes = runCatching {
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.DECRYPT_MODE, secretKey, GCMParameterSpec(128, iv))
            if (isV4) {
                cipher.updateAAD(backupV4AssociatedData(
                    format,
                    wrapper.getInt("schemaVersion"),
                    wrapper.getString("backupType"),
                    wrapper.getString("kdf"),
                    iterations,
                    wrapper.getString("cipher"),
                    wrapper.getString("purpose"),
                    saltB64,
                    ivB64
                ))
            }
            cipher.doFinal(cipherBytes)
        }.getOrElse {
            throw IllegalArgumentException("Incorrect passphrase, tampered backup header or corrupted backup file.")
        }

        val payload = JSONObject(String(plainBytes, Charsets.UTF_8))
        if (isV4) {
            val manifest = payload.optJSONObject("backupManifest")
                ?: throw IllegalArgumentException("Authenticated backup manifest is missing.")
            require(manifest.optInt("formatVersion", -1) == BACKUP_V4_SCHEMA) {
                "Backup manifest version does not match the authenticated envelope."
            }
            require(manifest.optString("product") == "NOUS") {
                "Backup manifest product does not match NOUS."
            }
            require(manifest.optString("backupType") == BACKUP_V4_TYPE) {
                "Backup manifest type does not match the authenticated backup type."
            }
            require(payload.optJSONObject("keys") != null) {
                "Authenticated backup credentials must be a JSON object."
            }
            require(payload.optJSONObject("settings") != null) {
                "Authenticated backup settings must be a JSON object."
            }
            require(payload.opt("linkedAccountsJson") is String) {
                "Authenticated linked-account data must be text."
            }
            require(!payload.has("conversationsJson") || payload.opt("conversationsJson") is String) {
                "Authenticated conversation history must be text."
            }
            require(!payload.has("workspaceData") || payload.opt("workspaceData") is JSONObject) {
                "Authenticated workspace data must be a JSON object."
            }
        }
        val keysObj = payload.optJSONObject("keys") ?: JSONObject()
        val restoredKeys = buildMap {
            keysObj.keys().forEach { k ->
                val v = keysObj.optString(k, "")
                if (v.isNotBlank()) put(k, v)
            }
        }
        val settingsObj = payload.optJSONObject("settings") ?: JSONObject()
        val restoredSettings = buildMap<String, Any?> {
            settingsObj.keys().forEach { k -> put(k, settingsObj.opt(k)) }
        }
        val restored = RestoredVaultData(
            keys = restoredKeys,
            linkedAccountsJson = payload.optString("linkedAccountsJson", "{}"),
            settings = restoredSettings,
            conversationsJson = payload.optString("conversationsJson", ""),
            workspaceDataJson = payload.optJSONObject("workspaceData")?.toString().orEmpty(),
            backupManifestJson = payload.optJSONObject("backupManifest")?.toString().orEmpty().ifBlank { "{}" },
            formatVersion = payload.optJSONObject("backupManifest")?.optInt("formatVersion", 1) ?: 1
        )
        if (isV4) {
            val preflight = preflightRestoredVaultData(restored)
            require(preflight.isValid) {
                preflight.errors.firstOrNull() ?: "Authenticated backup contents are invalid."
            }
        }
        return restored
    }


    data class SystemRestoreRollbackSnapshot(
        val preferenceFiles: Map<String, Map<String, Any?>>,
        val conversationIds: Set<String>,
        val createdConversationIds: Set<String> = emptySet()
    )

    private val systemRestoreLock = Any()

    /** Serialize policy readers/writers with restore journal inspection and rollback. */
    internal fun <T> withSystemRestoreLock(block: () -> T): T =
        synchronized(systemRestoreLock, block)

    private const val RESTORE_JOURNAL_FILENAME = "nous_restore_transaction_v1.enc"
    private const val RESTORE_JOURNAL_COMMIT_FILENAME = "nous_restore_transaction_v1.committed"
    private const val RESTORE_JOURNAL_PURPOSE = "system_restore_transaction_v1"
    private const val MAX_RESTORE_JOURNAL_BYTES = 8 * 1024 * 1024

    private val RESTORE_ROLLBACK_PREFERENCE_FILES = listOf(
        "aether_settings",
        "nous_skill_packs_v1",
        "nous_deep_control_guard_v1",
        "nous_assistant_persona",
        "nous_persistent_memory",
        "nous_triggers_v1",
        "nous_heartbeat_occurrences_v1",
        "nous_research_workspace"
    )

    private fun restoreJournalFile(context: Context) =
        java.io.File(context.noBackupFilesDir, RESTORE_JOURNAL_FILENAME)

    private fun restoreJournalCommitFile(context: Context) =
        java.io.File(context.noBackupFilesDir, RESTORE_JOURNAL_COMMIT_FILENAME)

    private fun encodeRestoreRollbackSnapshot(snapshot: SystemRestoreRollbackSnapshot): String {
        val preferenceFiles = JSONObject()
        snapshot.preferenceFiles.forEach { (fileName, values) ->
            val fileObject = JSONObject()
            values.forEach { (key, value) ->
                val entry = JSONObject()
                when (value) {
                    is String -> { entry.put("type", "string"); entry.put("value", value) }
                    is Boolean -> { entry.put("type", "boolean"); entry.put("value", value) }
                    is Int -> { entry.put("type", "int"); entry.put("value", value) }
                    is Long -> { entry.put("type", "long"); entry.put("value", value) }
                    is Float -> { entry.put("type", "float"); entry.put("value", value.toDouble()) }
                    is Set<*> -> {
                        entry.put("type", "string_set")
                        entry.put("value", JSONArray(value.filterIsInstance<String>()))
                    }
                    else -> throw IllegalArgumentException("Unsupported preference value in restore journal: $fileName/$key")
                }
                fileObject.put(key, entry)
            }
            preferenceFiles.put(fileName, fileObject)
        }
        return JSONObject()
            .put("schemaVersion", 1)
            .put("preferenceFiles", preferenceFiles)
            .put("conversationIds", JSONArray(snapshot.conversationIds.toList()))
            .put("createdConversationIds", JSONArray(snapshot.createdConversationIds.toList()))
            .toString()
    }

    private fun decodeRestoreRollbackSnapshot(raw: String): SystemRestoreRollbackSnapshot {
        require(raw.toByteArray(Charsets.UTF_8).size <= MAX_RESTORE_JOURNAL_BYTES) {
            "Restore journal exceeds the supported size."
        }
        val root = JSONObject(raw)
        require(root.optInt("schemaVersion", -1) == 1) { "Unsupported restore journal version." }
        val fileObject = root.optJSONObject("preferenceFiles")
            ?: throw IllegalArgumentException("Restore journal is missing preference snapshots.")
        val allowedFiles = RESTORE_ROLLBACK_PREFERENCE_FILES.toSet()
        val preferenceFiles = linkedMapOf<String, Map<String, Any?>>()
        val fileKeys = fileObject.keys()
        while (fileKeys.hasNext()) {
            val fileName = fileKeys.next()
            require(fileName in allowedFiles) { "Restore journal contains an unexpected preference file." }
            val valuesObject = fileObject.optJSONObject(fileName)
                ?: throw IllegalArgumentException("Restore journal preference file is malformed.")
            val values = linkedMapOf<String, Any?>()
            val keys = valuesObject.keys()
            while (keys.hasNext()) {
                val key = keys.next()
                val entry = valuesObject.optJSONObject(key)
                    ?: throw IllegalArgumentException("Restore journal preference entry is malformed.")
                val value = when (entry.optString("type")) {
                    "string" -> entry.getString("value")
                    "boolean" -> entry.getBoolean("value")
                    "int" -> entry.getInt("value")
                    "long" -> entry.getLong("value")
                    "float" -> entry.getDouble("value").toFloat()
                    "string_set" -> {
                        val array = entry.optJSONArray("value")
                            ?: throw IllegalArgumentException("Restore journal string set is malformed.")
                        (0 until array.length()).map { array.getString(it) }.toSet()
                    }
                    else -> throw IllegalArgumentException("Restore journal contains an unknown value type.")
                }
                values[key] = value
            }
            preferenceFiles[fileName] = values
        }
        val ids = root.optJSONArray("conversationIds")
            ?: throw IllegalArgumentException("Restore journal is missing conversation identifiers.")
        val conversationIds = (0 until ids.length()).map { ids.getString(it) }.toSet()
        require(conversationIds.all { com.aetherai.app.data.NousSecurityHardening.isValidConversationId(it) }) {
            "Restore journal contains an invalid conversation identifier."
        }
        val createdArray = root.optJSONArray("createdConversationIds") ?: JSONArray()
        val createdConversationIds = (0 until createdArray.length()).map { createdArray.getString(it) }.toSet()
        require(createdConversationIds.size <= 500 && createdConversationIds.all {
            com.aetherai.app.data.NousSecurityHardening.isValidConversationId(it)
        }) { "Restore journal contains an invalid imported conversation identifier." }
        return SystemRestoreRollbackSnapshot(preferenceFiles, conversationIds, createdConversationIds)
    }

    private fun persistRestoreRollbackSnapshot(context: Context, snapshot: SystemRestoreRollbackSnapshot) {
        val journal = restoreJournalFile(context)
        val encrypted = encryptLocalData(context, RESTORE_JOURNAL_PURPOSE, encodeRestoreRollbackSnapshot(snapshot))
        val temporary = java.io.File(context.noBackupFilesDir, "$RESTORE_JOURNAL_FILENAME.tmp")
        java.io.FileOutputStream(temporary).use { stream ->
            stream.write(encrypted.toByteArray(Charsets.UTF_8))
            stream.fd.sync()
        }
        try {
            java.nio.file.Files.move(
                temporary.toPath(), journal.toPath(),
                java.nio.file.StandardCopyOption.REPLACE_EXISTING,
                java.nio.file.StandardCopyOption.ATOMIC_MOVE
            )
        } catch (_: Exception) {
            java.nio.file.Files.move(
                temporary.toPath(), journal.toPath(),
                java.nio.file.StandardCopyOption.REPLACE_EXISTING
            )
        }
    }

    fun recordRestoreConversationIntent(
        context: Context,
        snapshot: SystemRestoreRollbackSnapshot,
        conversationId: String
    ): SystemRestoreRollbackSnapshot = synchronized(systemRestoreLock) {
        require(com.aetherai.app.data.NousSecurityHardening.isValidConversationId(conversationId)) {
            "Restore attempted to register an invalid conversation identifier."
        }
        check(restoreJournalFile(context).exists() && !restoreJournalCommitFile(context).exists()) {
            "Secure restore journal is unavailable for imported conversation tracking."
        }
        if (conversationId in snapshot.createdConversationIds) return@synchronized snapshot
        check(snapshot.createdConversationIds.size < 500) { "Restore exceeds the supported imported conversation count." }
        val updated = snapshot.copy(createdConversationIds = snapshot.createdConversationIds + conversationId)
        persistRestoreRollbackSnapshot(context, updated)
        updated
    }

    fun captureSystemRestoreRollbackSnapshot(
        context: Context,
        store: ConversationStore
    ): SystemRestoreRollbackSnapshot = synchronized(systemRestoreLock) {
        val journal = restoreJournalFile(context)
        val commitMarker = restoreJournalCommitFile(context)
        check(!journal.exists() && !commitMarker.exists()) {
            "An earlier restore transaction still needs recovery before another restore can start."
        }
        val snapshots = RESTORE_ROLLBACK_PREFERENCE_FILES.associateWith { fileName ->
            context.getSharedPreferences(fileName, Context.MODE_PRIVATE).all.mapValues { (_, value) ->
                if (value is Set<*>) value.filterIsInstance<String>().toSet() else value
            }
        }
        val existingConversations = store.list()
        check(store.lastReadError == null) {
            "Cannot begin system restore because conversation history could not be read safely: ${store.lastReadError}"
        }
        val snapshot = SystemRestoreRollbackSnapshot(
            preferenceFiles = snapshots,
            conversationIds = existingConversations.map { it.id }.toSet()
        )
        persistRestoreRollbackSnapshot(context, snapshot)
        snapshot
    }

    private fun markSystemRestoreTerminal(context: Context, state: String): Boolean =
        synchronized(systemRestoreLock) {
            runCatching {
                require(state in setOf("COMMITTED", "ROLLED_BACK"))
                check(restoreJournalFile(context).exists()) { "Restore journal is missing." }
                val marker = restoreJournalCommitFile(context)
                val temporary = java.io.File(context.noBackupFilesDir, "$RESTORE_JOURNAL_COMMIT_FILENAME.tmp")
                java.io.FileOutputStream(temporary).use { stream ->
                    stream.write(state.toByteArray(Charsets.UTF_8))
                    stream.fd.sync()
                }
                check(temporary.renameTo(marker)) { "Could not atomically persist the restore terminal marker." }
                true
            }.getOrDefault(false)
        }

    fun markSystemRestoreCommitted(context: Context): Boolean =
        markSystemRestoreTerminal(context, "COMMITTED")

    private fun markSystemRestoreRolledBack(context: Context): Boolean =
        markSystemRestoreTerminal(context, "ROLLED_BACK")

    fun clearSystemRestoreRollbackSnapshot(context: Context): Boolean = synchronized(systemRestoreLock) {
        val journal = restoreJournalFile(context)
        val marker = restoreJournalCommitFile(context)
        // A valid commit marker must survive if the journal cannot be deleted.
        // Otherwise a later launch could mistake a committed restore for an interrupted one.
        val journalDeleted = !journal.exists() || journal.delete()
        if (!journalDeleted) return@synchronized false
        val markerDeleted = !marker.exists() || marker.delete()
        markerDeleted
    }

    fun hasUnresolvedSystemRestoreRollback(context: Context): Boolean = synchronized(systemRestoreLock) {
        val journal = restoreJournalFile(context)
        if (!journal.exists()) return@synchronized false
        val marker = restoreJournalCommitFile(context)
        val terminalState = if (marker.exists()) runCatching { marker.readText() }.getOrNull() else null
        terminalState !in setOf("COMMITTED", "ROLLED_BACK")
    }

    fun recoverPendingSystemRestore(context: Context, store: ConversationStore): String? =
        synchronized(systemRestoreLock) {
            val journal = restoreJournalFile(context)
            val marker = restoreJournalCommitFile(context)
            val terminalState = if (marker.exists()) runCatching { marker.readText() }.getOrNull() else null
            if (terminalState in setOf("COMMITTED", "ROLLED_BACK")) {
                clearSystemRestoreRollbackSnapshot(context)
                NousTriggerEngine.reloadConfirmedSnapshotsFromStorage(context)
                HeartbeatOccurrenceStore.reloadConfirmedStateFromStorage(context)
                return@synchronized null
            }
            if (!journal.exists()) return@synchronized null
            runCatching {
                require(journal.length() <= 16L * 1024L * 1024L) { "Restore journal file exceeds the supported size." }
                val encrypted = journal.readText()
                val raw = decryptLocalData(context, RESTORE_JOURNAL_PURPOSE, encrypted)
                val snapshot = decodeRestoreRollbackSnapshot(raw)
                // rollbackSystemRestore owns the terminal marker and journal cleanup. Do not
                // write a second marker after it has safely finalized and removed the journal.
                val failures = rollbackSystemRestore(context, store, snapshot)
                if (failures.isEmpty() || failures.all { it == "restore_journal_cleanup" }) {
                    // A durable ROLLED_BACK marker makes the preference snapshots authoritative
                    // even when only journal-file deletion remains pending.
                    NousTriggerEngine.reloadConfirmedSnapshotsFromStorage(context)
                    HeartbeatOccurrenceStore.reloadConfirmedStateFromStorage(context)
                    if (failures.isEmpty()) {
                        "An interrupted system restore was safely rolled back to the previous data."
                    } else {
                        "The previous data was safely restored; secure journal cleanup remains pending."
                    }
                } else {
                    "An interrupted system restore could not be fully rolled back: " + failures.joinToString(", ") + "."
                }
            }.getOrElse {
                "An interrupted system restore needs recovery, but the secure rollback journal could not be opened or finalized: " + (it.message ?: "secure storage unavailable") + "."
            }
        }

    fun rollbackSystemRestore(
        context: Context,
        store: ConversationStore,
        snapshot: SystemRestoreRollbackSnapshot
    ): List<String> = synchronized(systemRestoreLock) {
        val terminalMarker = restoreJournalCommitFile(context)
        val terminalState = runCatching {
            if (terminalMarker.exists()) terminalMarker.readText() else null
        }.getOrElse {
            return@synchronized listOf("restore_terminal_marker_unreadable")
        }
        when (terminalState) {
            "COMMITTED" -> return@synchronized listOf("restore_already_committed")
            "ROLLED_BACK" -> return@synchronized if (clearSystemRestoreRollbackSnapshot(context)) {
                emptyList()
            } else {
                listOf("restore_journal_cleanup")
            }
            null -> Unit
            else -> return@synchronized listOf("restore_terminal_marker_invalid")
        }
        val failures = mutableListOf<String>()
        for ((fileName, values) in snapshot.preferenceFiles) {
            runCatching {
                val editor = context.getSharedPreferences(fileName, Context.MODE_PRIVATE).edit().clear()
                values.forEach { (key, value) ->
                    when (value) {
                        is String -> editor.putString(key, value)
                        is Boolean -> editor.putBoolean(key, value)
                        is Int -> editor.putInt(key, value)
                        is Long -> editor.putLong(key, value)
                        is Float -> editor.putFloat(key, value)
                        is Set<*> -> editor.putStringSet(key, value.filterIsInstance<String>().toSet())
                    }
                }
                check(editor.commit()) { "Could not restore preference file $fileName." }
            }.onFailure { failures += fileName }
        }
        runCatching {
            // Delete only IDs durably registered by this restore before each save.
            // Concurrent owner-created chats are never inferred from a before/after diff.
            snapshot.createdConversationIds.forEach { id ->
                store.delete(id)
                val remainingMessages = store.load(id)
                check(store.lastReadError == null) {
                    "Conversation history could not be verified during rollback: ${store.lastReadError}"
                }
                check(remainingMessages.isEmpty()) {
                    "Imported conversation $id could not be removed during restore rollback."
                }
            }
            val remaining = store.list()
            check(store.lastReadError == null) {
                "Conversation history could not be verified after rollback: ${store.lastReadError}"
            }
            check(remaining.none { it.id in snapshot.createdConversationIds }) {
                "Imported conversations remain after restore rollback."
            }
        }.onFailure { failures += "conversation_history" }
        if (failures.isEmpty()) {
            if (!markSystemRestoreRolledBack(context)) {
                failures += "restore_terminal_marker"
            } else if (!clearSystemRestoreRollbackSnapshot(context)) {
                failures += "restore_journal_cleanup"
            }
        }
        failures
    }

    private const val PREF_VAULT_URI = "persistent_vault_backup_uri"
    private const val PREF_VAULT_PROMPT_DISMISSED = "vault_first_launch_prompt_dismissed"

    fun saveVaultDocumentUri(context: Context, prefs: SharedPreferences, uri: android.net.Uri) {
        // OpenDocument grants read access. Requesting write access here can throw
        // SecurityException on providers that only granted READ; never persist a dead URI.
        context.contentResolver.takePersistableUriPermission(
            uri, android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
        )
        val readable = context.contentResolver.openInputStream(uri)?.use { true } ?: false
        check(readable) { "Android could not open the selected backup file." }
        prefs.edit()
            .putString(PREF_VAULT_URI, uri.toString())
            .putBoolean(PREF_VAULT_PROMPT_DISMISSED, true)
            .apply()
    }

    fun getSavedVaultDocumentUri(prefs: SharedPreferences): android.net.Uri? {
        val raw = prefs.getString(PREF_VAULT_URI, "").orEmpty().trim()
        if (raw.isBlank()) return null
        return runCatching { android.net.Uri.parse(raw) }.getOrNull()
    }

    fun isFirstLaunchRestorePromptDismissed(prefs: SharedPreferences): Boolean =
        prefs.getBoolean(PREF_VAULT_PROMPT_DISMISSED, false)

    fun setFirstLaunchRestorePromptDismissed(prefs: SharedPreferences, dismissed: Boolean = true) {
        prefs.edit().putBoolean(PREF_VAULT_PROMPT_DISMISSED, dismissed).apply()
    }

    /**
     * Automatically mirrors the encrypted vault backup to the user's linked SAF document URI
     * AND (when permitted on Android 10+) to Downloads/NOUS-KeyVault-Backup.json so
     * fresh installs can auto-restore keys on launch without manual export steps.
     */
    fun defaultLocalVaultFile(context: Context): java.io.File {
        val dir = java.io.File(context.filesDir, "AetherAI").apply { mkdirs() }
        return java.io.File(dir, "default_key_vault.enc.json")
    }

    fun serializeAllConversations(store: ConversationStore): String {
        val all = store.list()
        check(store.lastReadError == null) {
            store.lastReadError ?: "Conversation history could not be read safely for backup."
        }
        val arr = org.json.JSONArray()
        for (info in all) {
            val msgs = store.load(info.id)
            check(store.lastReadError == null) { store.lastReadError ?: "A conversation could not be read for backup." }
            if (msgs.isNotEmpty()) {
                arr.put(
                    JSONObject()
                        .put("id", info.id)
                        .put("title", info.title)
                        .put("updatedAt", info.updatedAt)
                        .put("messages", JSONArray(serializeMessages(msgs)))
                )
            }
        }
        return arr.toString()
    }

    data class ConversationRestoreReport(
        val imported: Int,
        val duplicates: Int,
        val malformed: Int,
        val failed: Int,
        val total: Int
    )

    fun restoreAllConversationsDetailed(
        store: ConversationStore,
        rawJson: String,
        beforeImport: (String) -> Unit = {}
    ): ConversationRestoreReport {
        if (rawJson.isBlank()) return ConversationRestoreReport(0, 0, 0, 0, 0)
        val arr = JSONArray(rawJson) // Invalid top-level JSON is a restore error, never a false success.
        var imported = 0
        var duplicates = 0
        var malformed = 0
        var failed = 0
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i)
            if (obj == null) { malformed++; continue }
            val msgsArr = obj.optJSONArray("messages")
            if (msgsArr == null || msgsArr.length() == 0) { malformed++; continue }
            val msgs = runCatching { loadMessages(msgsArr.toString()) }.getOrNull()
            if (msgs.isNullOrEmpty()) { malformed++; continue }
            val importedId = obj.optString("id", "")
            val id = if (com.aetherai.app.data.NousSecurityHardening.isValidConversationId(importedId)) importedId else store.newId()
            val title = obj.optString("title", "Restored Chat").take(60).ifBlank { "Restored Chat" }
            try {
                val existing = store.load(id)
                check(store.lastReadError == null) {
                    store.lastReadError ?: "Conversation history could not be read safely during restore."
                }
                if (existing.isNotEmpty()) { duplicates++; continue }
                beforeImport(id) // Persist rollback intent before any imported conversation bytes are written.
                store.save(id, msgs)
                val persisted = store.load(id)
                check(store.lastReadError == null) {
                    store.lastReadError ?: "Restored conversation could not be read back safely."
                }
                if (persisted.isNotEmpty()) {
                    store.rename(id, title)
                    imported++
                } else failed++
            } catch (_: Exception) { failed++ }
        }
        return ConversationRestoreReport(imported, duplicates, malformed, failed, arr.length())
    }

    fun restoreAllConversations(store: ConversationStore, rawJson: String): Int =
        restoreAllConversationsDetailed(store, rawJson).imported

    fun autoMirrorEncryptedVault(
        context: Context,
        prefs: SharedPreferences,
        passphrase: String,
        keysMap: Map<String, String>,
        linkedAccountsJson: String,
        settingsMap: Map<String, Any?>,
        conversationsJson: String = ""
    ): Boolean {
        val cleanKeys = keysMap.filterValues { it.isNotBlank() }
        if (cleanKeys.isEmpty() && settingsMap.isEmpty() && conversationsJson.isBlank()) return false
        // Automatic mirroring is disabled: backups must use a user-chosen passphrase.
        // Never create a portable backup protected by a password embedded in the APK.
        val effectivePass = passphrase.trim()
        if (effectivePass.length < 4) return false
        val encryptedJson = runCatching {
            exportEncryptedVaultBackup(effectivePass, cleanKeys, linkedAccountsJson, settingsMap, conversationsJson)
        }.getOrNull() ?: return false

        var wroteAny = false

        // 0. Always write to the default local app vault file first
        runCatching {
            val localFile = defaultLocalVaultFile(context)
            localFile.writeText(encryptedJson, Charsets.UTF_8)
            wroteAny = true
        }

        // 1. Write to persisted SAF document URI if user linked one
        getSavedVaultDocumentUri(prefs)?.let { uri ->
            runCatching {
                context.contentResolver.openOutputStream(uri, "wt")?.use { out ->
                    out.write(encryptedJson.toByteArray(Charsets.UTF_8))
                }
                wroteAny = true
            }
        }

        // 2. Also mirror to MediaStore Downloads (Android 10+) so clean reinstalls find it automatically
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
            runCatching {
                val resolver = context.contentResolver
                val collection = android.provider.MediaStore.Downloads.EXTERNAL_CONTENT_URI
                val selection = android.provider.MediaStore.MediaColumns.DISPLAY_NAME + " IN (?, ?)"
                val selectionArgs = arrayOf("NOUS-System-Backup.json", "NOUS-KeyVault-Backup.json")
                var existingUri: android.net.Uri? = null
                resolver.query(
                    collection,
                    arrayOf(android.provider.MediaStore.MediaColumns._ID),
                    selection,
                    selectionArgs,
                    null
                )?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val id = cursor.getLong(0)
                        existingUri = android.content.ContentUris.withAppendedId(collection, id)
                    }
                }
                val targetUri = existingUri ?: resolver.insert(
                    collection,
                    android.content.ContentValues().apply {
                        put(android.provider.MediaStore.MediaColumns.DISPLAY_NAME, "NOUS-KeyVault-Backup.json")
                        put(android.provider.MediaStore.MediaColumns.MIME_TYPE, "application/json")
                        put(android.provider.MediaStore.MediaColumns.RELATIVE_PATH, android.os.Environment.DIRECTORY_DOWNLOADS)
                    }
                )
                if (targetUri != null) {
                    resolver.openOutputStream(targetUri, "wt")?.use { out ->
                        out.write(encryptedJson.toByteArray(Charsets.UTF_8))
                    }
                    wroteAny = true
                }
            }
        }
        return wroteAny
    }

    data class AutoLaunchVaultResult(
        val restored: RestoredVaultData? = null,
        val lockedBackupRawJson: String? = null,
        val sourceLabel: String = ""
    )

    /**
     * Called on app launch when local key store is empty:
     * 1. Looks for a persisted SAF vault URI or Downloads/NOUS-KeyVault-Backup.json.
     * 2. If encrypted with the automatic device-portable vault key (or supplied passphrase), decrypts and restores immediately.
     * 3. If protected by a custom user passphrase, returns lockedBackupRawJson so the UI can immediately prompt for the passphrase.
     */
    internal fun isSupportedBackupFormat(raw: String): Boolean {
        if (raw.isBlank() || raw.length > MAX_BACKUP_JSON_CHARS) return false
        val format = runCatching { JSONObject(raw).optString("format", "") }.getOrDefault("")
        return format in setOf(
            "aether_encrypted_vault_v1",
            "nous_system_backup_v2",
            "nous_system_backup_v3",
            BACKUP_V4_FORMAT
        )
    }

    /** Reads only a bounded candidate; oversized backups are skipped before allocating the full file. */
    internal fun readBoundedBackupCandidate(
        input: java.io.InputStream?,
        maxBytes: Int = MAX_BACKUP_JSON_CHARS
    ): String? {
        if (input == null || maxBytes < 1) return null
        return input.use { stream ->
            val output = java.io.ByteArrayOutputStream(minOf(maxBytes, 8192))
            val buffer = ByteArray(8192)
            var total = 0
            while (true) {
                val count = stream.read(buffer)
                if (count < 0) break
                total += count
                if (total > maxBytes) return@use null
                output.write(buffer, 0, count)
            }
            output.toByteArray().toString(Charsets.UTF_8)
        }
    }

    fun tryAutoRestoreOnLaunch(
        context: Context,
        prefs: SharedPreferences,
        customPassphrase: String = ""
    ): AutoLaunchVaultResult {
        var foundJson: String? = null
        var sourceName = ""

        val localVault = defaultLocalVaultFile(context)
        if (localVault.exists() && localVault.length() > 0L) {
            runCatching {
                val txt = readBoundedBackupCandidate(localVault.inputStream())
                if (txt != null && isSupportedBackupFormat(txt)) {
                    foundJson = txt
                    sourceName = "Local Vault (files/AetherAI/default_key_vault.enc.json)"
                }
            }
        }

        if (foundJson == null) {
        getSavedVaultDocumentUri(prefs)?.let { uri ->
            runCatching {
                val txt = readBoundedBackupCandidate(context.contentResolver.openInputStream(uri))
                if (txt != null && isSupportedBackupFormat(txt)) {
                    foundJson = txt
                    sourceName = "Linked Vault File"
                }
            }
        }

        }

        if (foundJson == null && android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
            runCatching {
                val resolver = context.contentResolver
                val collection = android.provider.MediaStore.Downloads.EXTERNAL_CONTENT_URI
                val selection = android.provider.MediaStore.MediaColumns.DISPLAY_NAME + " IN (?, ?)"
                val selectionArgs = arrayOf("NOUS-System-Backup.json", "NOUS-KeyVault-Backup.json")
                resolver.query(
                    collection,
                    arrayOf(android.provider.MediaStore.MediaColumns._ID),
                    selection,
                    selectionArgs,
                    "${android.provider.MediaStore.MediaColumns.DATE_MODIFIED} DESC"
                )?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val id = cursor.getLong(0)
                        val uri = android.content.ContentUris.withAppendedId(collection, id)
                        val txt = readBoundedBackupCandidate(resolver.openInputStream(uri))
                        if (txt != null && isSupportedBackupFormat(txt)) {
                            foundJson = txt
                            sourceName = "Downloads/NOUS-KeyVault-Backup.json"
                        }
                    }
                }
            }
        }

        val raw = foundJson ?: return AutoLaunchVaultResult()
        // Only the passphrase explicitly supplied by the user may decrypt a backup.
        val candidates = listOfNotNull(customPassphrase.trim().takeIf { it.isNotEmpty() })
        for (pass in candidates) {
            val decrypted = runCatching { importEncryptedVaultBackup(raw, pass) }.getOrNull()
            if (decrypted != null && (decrypted.keys.isNotEmpty() || decrypted.settings.isNotEmpty() || decrypted.conversationsJson.isNotBlank())) {
                return AutoLaunchVaultResult(
                    restored = decrypted,
                    sourceLabel = sourceName
                )
            }
        }
        return AutoLaunchVaultResult(
            lockedBackupRawJson = raw,
            sourceLabel = sourceName
        )
    }
}
