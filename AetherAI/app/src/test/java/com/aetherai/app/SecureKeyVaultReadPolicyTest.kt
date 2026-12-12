package com.aetherai.app

import android.util.Base64
import com.google.crypto.tink.Aead
import java.security.GeneralSecurityException
import org.junit.Assert.assertEquals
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

    @Test
    fun malformedLegacyProviderJsonDoesNotDiscardAuthenticatedEncryptedKeys() {
        val encrypted = mutableMapOf("gemini" to "encrypted-key")
        assertThrows(SecureVaultReadException::class.java) {
            SecureKeyVault.mergeProviderKeysWithLegacy(encrypted, "not-json", "", "")
        }
        assertEquals("encrypted-key", encrypted["gemini"])
    }

    @Test
    fun malformedLegacyProviderValueDoesNotDiscardAuthenticatedEncryptedKeys() {
        val encrypted = mutableMapOf("gemini" to "encrypted-key")
        assertThrows(SecureVaultReadException::class.java) {
            SecureKeyVault.mergeProviderKeysWithLegacy(encrypted, """{"openai":{"unexpected":"object"}}""", "", "")
        }
        assertEquals("encrypted-key", encrypted["gemini"])
    }

    @Test
    fun ordinaryProviderKeyWriteIsRejectedAfterStartupReadFailure() {
        assertThrows(SecureVaultReadException::class.java) {
            SecureKeyVault.requireProviderKeyWriteAllowed(
                startupReadFailureActive = true,
                allowUnreadableExisting = false
            )
        }
    }

    @Test
    fun verifiedOwnerRestoreIsTheOnlyWritePathAllowedAfterStartupReadFailure() {
        SecureKeyVault.requireProviderKeyWriteAllowed(
            startupReadFailureActive = true,
            allowUnreadableExisting = true
        )
    }

    @Test
    fun backupExportIsBlockedWhileCredentialVaultRecoveryIsIncomplete() {
        assertThrows(IllegalStateException::class.java) {
            SecureKeyVault.requireBackupExportAllowed(credentialVaultHealthy = false)
        }
        SecureKeyVault.requireBackupExportAllowed(credentialVaultHealthy = true)
    }

    @Test
    fun emptyBackupCannotReplaceAnUnreadableCredentialDomain() {
        assertThrows(IllegalArgumentException::class.java) {
            SecureKeyVault.requireNonEmptyRecoveryDomains(
                providerKeyCount = 0,
                linkedAccountCount = 0,
                providerReadFailureActive = true,
                linkedReadFailureActive = true
            )
        }
    }

    @Test
    fun nonEmptyAuthenticatedBackupCanRecoverUnreadableCredentialDomains() {
        SecureKeyVault.requireNonEmptyRecoveryDomains(
            providerKeyCount = 1,
            linkedAccountCount = 1,
            providerReadFailureActive = true,
            linkedReadFailureActive = true
        )
    }

    @Test
    fun openRouterOAuthPairRequiresBothKeyAndAuthenticatedPkceAccount() {
        val validAccount = """{"openrouter":{"providerId":"openrouter","authMethod":"OAuth PKCE"}}"""
        assertThrows(IllegalArgumentException::class.java) {
            SecureKeyVault.validateOpenRouterOAuthCredentialPair(emptyMap(), validAccount)
        }
        assertThrows(IllegalArgumentException::class.java) {
            SecureKeyVault.validateOpenRouterOAuthCredentialPair(mapOf("openrouter" to "key"), "{}")
        }
        assertThrows(IllegalArgumentException::class.java) {
            SecureKeyVault.validateOpenRouterOAuthCredentialPair(
                mapOf("openrouter" to "key"),
                """{"openrouter":{"providerId":"openrouter","authMethod":"API key"}}"""
            )
        }
        val validated = SecureKeyVault.validateOpenRouterOAuthCredentialPair(
            mapOf("openrouter" to "key", "gemini" to ""), validAccount
        )
        assertEquals(mapOf("openrouter" to "key"), validated.first)
        assertEquals(validAccount, validated.second)
    }
    @Test
    fun providerCredentialAuthenticationFailureIsNotConvertedToEmptyMap() {
        val error = assertThrows(SecureVaultReadException::class.java) {
            SecureKeyVault.decodeProviderKeysBlob(FixedAead(null, fail = true), blob())
        }
        assertEquals(true, error.message?.contains("original encrypted data was preserved") == true)
    }

    @Test
    fun validProviderCredentialPayloadIsDecoded() {
        val aead = FixedAead("""{"gemini":"secret-value","openai":""}""".toByteArray())
        assertEquals(
            mapOf("gemini" to "secret-value"),
            SecureKeyVault.decodeProviderKeysBlob(aead, blob())
        )
    }

    @Test
    fun malformedAuthenticatedProviderPayloadIsNotSilentlyDiscarded() {
        val aead = FixedAead("not-json".toByteArray())
        assertThrows(SecureVaultReadException::class.java) {
            SecureKeyVault.decodeProviderKeysBlob(aead, blob())
        }
    }

    @Test
    fun linkedAccountAuthenticationFailureIsNotConvertedToEmptyObject() {
        assertThrows(SecureVaultReadException::class.java) {
            SecureKeyVault.decodeLinkedAccountsBlob(FixedAead(null, fail = true), blob())
        }
    }

    @Test
    fun malformedAuthenticatedLinkedAccountPayloadIsNotSilentlyDiscarded() {
        assertThrows(SecureVaultReadException::class.java) {
            SecureKeyVault.decodeLinkedAccountsBlob(FixedAead("[]".toByteArray()), blob())
        }
    }

    @Test
    fun legacyLinkedAccountsArePreservedUnlessAnEncryptedEntryAlreadyExists() {
        val merged = org.json.JSONObject(
            SecureKeyVault.mergeLinkedAccountsJson(
                """{"gemini":{"accountLabel":"encrypted"}}""",
                """{"gemini":{"accountLabel":"legacy"},"openai":{"accountLabel":"legacy-openai"}}"""
            )
        )
        assertEquals("encrypted", merged.getJSONObject("gemini").getString("accountLabel"))
        assertEquals("legacy-openai", merged.getJSONObject("openai").getString("accountLabel"))
    }

    @Test
    fun linkedAccountPayloadMissingProviderIdIsRejected() {
        val json = """{"gemini":{"accountLabel":"owner"}}"""
        assertThrows(SecureVaultReadException::class.java) {
            SecureKeyVault.decodeLinkedAccountsBlob(FixedAead(json.toByteArray()), blob())
        }
    }

    @Test
    fun linkedAccountPayloadWithMismatchedProviderIdIsRejected() {
        val json = """{"gemini":{"providerId":"openai","accountLabel":"owner"}}"""
        assertThrows(SecureVaultReadException::class.java) {
            SecureKeyVault.decodeLinkedAccountsBlob(FixedAead(json.toByteArray()), blob())
        }
    }

    @Test
    fun validLinkedAccountPayloadIsPreservedExactly() {
        val json = """{"gemini":{"providerId":"gemini","accountLabel":"owner"}}"""
        assertEquals(
            json,
            SecureKeyVault.decodeLinkedAccountsBlob(FixedAead(json.toByteArray()), blob())
        )
    }
}
