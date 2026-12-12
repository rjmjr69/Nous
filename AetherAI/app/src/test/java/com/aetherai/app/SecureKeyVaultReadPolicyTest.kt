package com.aetherai.app

import android.util.Base64
import com.google.crypto.tink.Aead
import java.security.GeneralSecurityException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.assertThrows
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class SecureKeyVaultReadPolicyTest {
    private class FixedAead(private val plaintext: ByteArray?, private val fail: Boolean = false) : Aead {
        override fun encrypt(plaintext: ByteArray, associatedData: ByteArray): ByteArray = plaintext
        override fun decrypt(ciphertext: ByteArray, associatedData: ByteArray): ByteArray {
            if (fail || plaintext == null) throw GeneralSecurityException("authentication failed")
            return plaintext
        }
    }

    private fun blob(): String = Base64.encodeToString(byteArrayOf(1, 2, 3), Base64.NO_WRAP)

    @Test fun providerCredentialAuthenticationFailureIsNotConvertedToEmptyMap() {
        val error = assertThrows(SecureVaultReadException::class.java) {
            SecureKeyVault.decodeProviderKeysBlob(FixedAead(null, fail = true), blob())
        }
        assertEquals(true, error.message?.contains("original encrypted data was preserved") == true)
    }

    @Test fun malformedAuthenticatedProviderPayloadIsNotSilentlyDiscarded() {
        assertThrows(SecureVaultReadException::class.java) {
            SecureKeyVault.decodeProviderKeysBlob(FixedAead("not-json".toByteArray()), blob())
        }
    }

    @Test fun validProviderCredentialPayloadIsDecoded() {
        val aead = FixedAead("""{"gemini":"secret-value","openai":""}""".toByteArray())
        assertEquals(mapOf("gemini" to "secret-value"), SecureKeyVault.decodeProviderKeysBlob(aead, blob()))
    }

    @Test fun linkedAccountAuthenticationFailureIsNotConvertedToEmptyObject() {
        assertThrows(SecureVaultReadException::class.java) {
            SecureKeyVault.decodeLinkedAccountsBlob(FixedAead(null, fail = true), blob())
        }
    }

    @Test fun malformedAuthenticatedLinkedAccountPayloadIsNotSilentlyDiscarded() {
        assertThrows(SecureVaultReadException::class.java) {
            SecureKeyVault.decodeLinkedAccountsBlob(FixedAead("[]".toByteArray()), blob())
        }
    }

    @Test fun presentBlankEncryptedCredentialBlobIsRejected() {
        assertThrows(SecureVaultReadException::class.java) {
            SecureKeyVault.requireEncryptedBlobPresenceIsValid(
                preferencePresent = true,
                encryptedBlob = ""
            )
        }
    }

    @Test fun absentEncryptedCredentialBlobRemainsEligibleForLegacyMigration() {
        SecureKeyVault.requireEncryptedBlobPresenceIsValid(
            preferencePresent = false,
            encryptedBlob = ""
        )
    }

    @Test fun authenticatedRestoreMayReplacePresentBlankCredentialBlob() {
        SecureKeyVault.requireEncryptedBlobPresenceIsValid(
            preferencePresent = true,
            encryptedBlob = "",
            allowUnreadableExisting = true
        )
    }

    @Test fun ordinaryCredentialWritesAreRejectedAfterStartupReadFailure() {
        assertThrows(SecureVaultReadException::class.java) {
            SecureKeyVault.requireProviderKeyWriteAllowed(
                startupReadFailureActive = true,
                allowUnreadableExisting = false
            )
        }
    }

    @Test fun authenticatedRestoreIsTheOnlyWritePathAllowedAfterStartupReadFailure() {
        SecureKeyVault.requireProviderKeyWriteAllowed(
            startupReadFailureActive = true,
            allowUnreadableExisting = true
        )
    }

    @Test fun emptyBackupCannotReplaceAnUnreadableCredentialDomain() {
        assertThrows(IllegalArgumentException::class.java) {
            SecureKeyVault.requireNonEmptyRecoveryDomains(
                providerKeyCount = 0,
                linkedAccountCount = 0,
                providerReadFailureActive = true,
                linkedReadFailureActive = true
            )
        }
    }

    @Test fun authenticatedBackupMustContainDataForEachUnreadableDomain() {
        SecureKeyVault.requireNonEmptyRecoveryDomains(
            providerKeyCount = 1,
            linkedAccountCount = 1,
            providerReadFailureActive = true,
            linkedReadFailureActive = true
        )
        assertThrows(IllegalArgumentException::class.java) {
            SecureKeyVault.requireNonEmptyRecoveryDomains(
                providerKeyCount = 1,
                linkedAccountCount = 0,
                providerReadFailureActive = false,
                linkedReadFailureActive = true
            )
        }
    }

    @Test fun restorablePreferenceKeysRejectLegacyLinkedAccountAliasesCaseInsensitively() {
        assertFalse(SecureKeyVault.isRestorableBackupPreferenceKey("linked_provider_accounts_json"))
        assertFalse(SecureKeyVault.isRestorableBackupPreferenceKey("linkedProviderAccountsJson"))
        assertFalse(SecureKeyVault.isRestorableBackupPreferenceKey("encryptedLinkedAccountsB64"))
        assertFalse(SecureKeyVault.isRestorableBackupPreferenceKey("OWNER_APP_LOCK_ENABLED"))
        assertTrue(SecureKeyVault.isRestorableBackupPreferenceKey("theme_mode"))
    }

    @Test fun successfulRestoreRollbackPreservesPreviousCredentialReadBarriers() {
        val state = SecureKeyVault.credentialReadFailureStateAfterRestoreRollback(
            previousProviderFailureActive = true,
            previousLinkedAccountsFailureActive = false,
            rollbackFailures = emptyList()
        )
        assertTrue(state.providerKeys)
        assertFalse(state.linkedAccounts)
    }

    @Test fun incompleteSettingsRollbackReactivatesBothCredentialWriteBarriers() {
        val state = SecureKeyVault.credentialReadFailureStateAfterRestoreRollback(
            previousProviderFailureActive = false,
            previousLinkedAccountsFailureActive = false,
            rollbackFailures = listOf("aether_settings")
        )
        assertTrue(state.providerKeys)
        assertTrue(state.linkedAccounts)
    }

    @Test fun unrelatedConversationRollbackFailurePreservesHealthyCredentialState() {
        val state = SecureKeyVault.credentialReadFailureStateAfterRestoreRollback(
            previousProviderFailureActive = false,
            previousLinkedAccountsFailureActive = false,
            rollbackFailures = listOf("conversation_history")
        )
        assertFalse(state.providerKeys)
        assertFalse(state.linkedAccounts)
    }

    @Test fun legacyLinkedAccountsAreMergedWithoutOverwritingEncryptedRecords() {
        val merged = org.json.JSONObject(SecureKeyVault.mergeLinkedAccountsJson(
            """{"gemini":{"accountLabel":"encrypted"}}""",
            """{"gemini":{"accountLabel":"legacy"},"openai":{"accountLabel":"legacy-openai"}}"""
        ))
        assertEquals("encrypted", merged.getJSONObject("gemini").getString("accountLabel"))
        assertEquals("legacy-openai", merged.getJSONObject("openai").getString("accountLabel"))
    }
}
