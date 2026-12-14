package com.aetherai.app

import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class SecureKeyVaultMigrationValidationTest {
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

}
