package com.aetherai.app

import android.content.SharedPreferences
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class SecureKeyVaultMigrationValidationTest {
    @Test
    fun uncertainCredentialRollbackRequiresOwnerRecoveryBeforeFurtherWrites() {
        assertEquals(
            true,
            SecureKeyVault.credentialCommitFailureRequiresRecovery(
                CredentialCommitNotDurableException("rollback not confirmed", rollbackDiskCommitSucceeded = false)
            )
        )
        assertEquals(
            false,
            SecureKeyVault.credentialCommitFailureRequiresRecovery(
                CredentialCommitNotDurableException("rollback confirmed", rollbackDiskCommitSucceeded = true)
            )
        )
        assertEquals(false, SecureKeyVault.credentialCommitFailureRequiresRecovery(IllegalStateException("other failure")))
    }

    private fun account(providerId: String = "google", label: String = "Personal") = JSONObject()
        .put("providerId", providerId)
        .put("accountLabel", label)
        .put("identityBadge", "email")
        .put("authMethod", "OAuth")
        .put("linkedAtMillis", 123L)

    @Test fun malformedLegacyRootIsRejectedWithoutDiscardingAuthenticatedAccounts() {
        val encrypted = JSONObject().put("google", account(label = "Encrypted")).toString()
        val (merged, rejected) = SecureKeyVault.mergeLinkedAccountsJsonPreservingInvalid(encrypted, "{broken")
        assertEquals(true, rejected)
        assertEquals(encrypted, merged)
    }

    @Test fun mismatchedLegacyProviderIdentifierIsRejectedWhileAuthenticatedRecordRemains() {
        val encrypted = JSONObject().put("google", account(label = "Encrypted")).toString()
        val legacy = JSONObject().put("google", account("github")).toString()
        val (merged, rejected) = SecureKeyVault.mergeLinkedAccountsJsonPreservingInvalid(encrypted, legacy)
        // The authenticated duplicate wins; invalid legacy data is ignored rather than imported.
        assertEquals(false, rejected)
        assertEquals(encrypted, merged)
    }

    @Test fun malformedLegacyResidueDoesNotTakeAuthenticatedAccountsOffline() {
        val encrypted = JSONObject().put("google", account(label = "Encrypted")).toString()
        val legacy = JSONObject()
            .put("google", account(label = "Stale duplicate"))
            .put("github", "malformed legacy record")
            .toString()
        val (merged, rejected) = SecureKeyVault.mergeLinkedAccountsJsonPreservingInvalid(encrypted, legacy)
        assertEquals(true, rejected)
        assertEquals("Encrypted", JSONObject(merged).getJSONObject("google").getString("accountLabel"))
        assertEquals(false, JSONObject(merged).has("github"))
    }

    @Test fun malformedLegacyJsonIsReportedWithoutDiscardingEncryptedCollection() {
        val encrypted = JSONObject().put("google", account()).toString()
        val (merged, rejected) = SecureKeyVault.mergeLinkedAccountsJsonPreservingInvalid(encrypted, "{broken")
        assertEquals(true, rejected)
        assertEquals(encrypted, merged)
    }

    @Test fun migrationCopiesOnlyValidatedLegacyAccountRecords() {
        val (merged, rejected) = SecureKeyVault.mergeLinkedAccountsJsonPreservingInvalid(
            "{}",
            JSONObject().put("google", account()).toString()
        )
        assertEquals(false, rejected)
        assertEquals("google", JSONObject(merged).getJSONObject("google").getString("providerId"))
        assertEquals("Personal", JSONObject(merged).getJSONObject("google").getString("accountLabel"))
    }

    @Test fun existingEncryptedRecordRemainsAuthoritativeOverLegacyValue() {
        val (merged, rejected) = SecureKeyVault.mergeLinkedAccountsJsonPreservingInvalid(
            JSONObject().put("google", account(label = "Encrypted")).toString(),
            JSONObject().put("google", account(label = "Legacy")).toString()
        )
        assertEquals(false, rejected)
        assertEquals("Encrypted", JSONObject(merged).getJSONObject("google").getString("accountLabel"))
    }

    @Test
    fun failedCredentialCommitRestoresPreviousCachedBlobAndAuthorityFlag() {
        val prefs = FakeSharedPreferences(commitResult = false)
        prefs.edit().putString("encrypted_blob", "confirmed-old").putBoolean("authoritative", false).commit()
        // Android updates the in-process map before a failed disk commit returns.
        prefs.edit().putString("encrypted_blob", "unverified-new").putBoolean("authoritative", true).commit()

        SecureKeyVault.restoreFailedCredentialBlobCache(
            prefs = prefs,
            blobKey = "encrypted_blob",
            previousBlobPresent = true,
            previousBlob = "confirmed-old",
            authoritativeKey = "authoritative",
            previousAuthoritativePresent = true,
            previousAuthoritativeValue = false
        )

        assertEquals("confirmed-old", prefs.getString("encrypted_blob", null))
        assertEquals(false, prefs.getBoolean("authoritative", true))
    }

    @Test
    fun failedCredentialCommitRemovesPreviouslyAbsentCachedBlob() {
        val prefs = FakeSharedPreferences(commitResult = false)
        prefs.edit().putString("encrypted_blob", "unverified-new").putBoolean("authoritative", true).commit()

        SecureKeyVault.restoreFailedCredentialBlobCache(
            prefs = prefs,
            blobKey = "encrypted_blob",
            previousBlobPresent = false,
            previousBlob = null,
            authoritativeKey = "authoritative",
            previousAuthoritativePresent = false,
            previousAuthoritativeValue = false
        )

        assertEquals(false, prefs.contains("encrypted_blob"))
        assertEquals(false, prefs.contains("authoritative"))
    }

    @Test fun absentCiphertextIsDistinctFromPresentBlankCiphertext() {
        SecureKeyVault.requireValidEncryptedBlobPresence(false, "", "provider")
        assertThrows(SecureVaultReadException::class.java) {
            SecureKeyVault.requireValidEncryptedBlobPresence(true, "", "provider")
        }
        assertThrows(SecureVaultReadException::class.java) {
            SecureKeyVault.requireValidEncryptedBlobPresence(true, "   ", "linked-account")
        }
    }
    @Test fun ordinaryCredentialWritesAreBlockedWhileRestoreJournalCanReplay() {
        assertThrows(IllegalArgumentException::class.java) {
            SecureKeyVault.requireCredentialWriteAllowedDuringRestore(
                allowAuthenticatedRestoreTransaction = false,
                restoreJournalUnresolved = true
            )
        }
    }

    @Test fun authenticatedOwnerRestoreMayWriteWhileItsOwnJournalIsActive() {
        SecureKeyVault.requireCredentialWriteAllowedDuringRestore(
            allowAuthenticatedRestoreTransaction = true,
            restoreJournalUnresolved = true
        )
    }

    @Test fun ordinaryCredentialWritesResumeAfterRestoreJournalIsTerminal() {
        SecureKeyVault.requireCredentialWriteAllowedDuringRestore(
            allowAuthenticatedRestoreTransaction = false,
            restoreJournalUnresolved = false
        )
    }

    private class FakeSharedPreferences(
        private val commitResult: Boolean
    ) : SharedPreferences {
        private val values = linkedMapOf<String, Any?>()

        override fun getAll(): MutableMap<String, *> = values.toMutableMap()
        override fun getString(key: String, defValue: String?): String? = values[key] as? String ?: defValue
        @Suppress("UNCHECKED_CAST")
        override fun getStringSet(key: String, defValues: MutableSet<String>?): MutableSet<String>? =
            (values[key] as? Set<String>)?.toMutableSet() ?: defValues
        override fun getInt(key: String, defValue: Int): Int = values[key] as? Int ?: defValue
        override fun getLong(key: String, defValue: Long): Long = values[key] as? Long ?: defValue
        override fun getFloat(key: String, defValue: Float): Float = values[key] as? Float ?: defValue
        override fun getBoolean(key: String, defValue: Boolean): Boolean = values[key] as? Boolean ?: defValue
        override fun contains(key: String): Boolean = values.containsKey(key)
        override fun edit(): SharedPreferences.Editor = FakeEditor()
        override fun registerOnSharedPreferenceChangeListener(listener: SharedPreferences.OnSharedPreferenceChangeListener?) = Unit
        override fun unregisterOnSharedPreferenceChangeListener(listener: SharedPreferences.OnSharedPreferenceChangeListener?) = Unit

        private inner class FakeEditor : SharedPreferences.Editor {
            private val updates = linkedMapOf<String, Any?>()
            private val removals = mutableSetOf<String>()
            private var clear = false
            override fun putString(key: String, value: String?): SharedPreferences.Editor = apply { updates[key] = value; removals.remove(key) }
            override fun putStringSet(key: String, values: MutableSet<String>?): SharedPreferences.Editor = apply { updates[key] = values?.toSet(); removals.remove(key) }
            override fun putInt(key: String, value: Int): SharedPreferences.Editor = apply { updates[key] = value; removals.remove(key) }
            override fun putLong(key: String, value: Long): SharedPreferences.Editor = apply { updates[key] = value; removals.remove(key) }
            override fun putFloat(key: String, value: Float): SharedPreferences.Editor = apply { updates[key] = value; removals.remove(key) }
            override fun putBoolean(key: String, value: Boolean): SharedPreferences.Editor = apply { updates[key] = value; removals.remove(key) }
            override fun remove(key: String): SharedPreferences.Editor = apply { updates.remove(key); removals += key }
            override fun clear(): SharedPreferences.Editor = apply { clear = true; updates.clear(); removals.clear() }
            override fun commit(): Boolean {
                if (clear) values.clear()
                removals.forEach(values::remove)
                updates.forEach { (key, value) -> if (value == null) values.remove(key) else values[key] = value }
                return commitResult
            }
            override fun apply() { commit() }
        }
    }

}
