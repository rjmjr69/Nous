package com.aetherai.app

import android.content.Context
import android.content.SharedPreferences
import android.util.Base64
import com.google.crypto.tink.Aead
import java.io.File
import java.lang.reflect.Proxy
import java.util.concurrent.atomic.AtomicInteger
import java.security.GeneralSecurityException
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

@RunWith(RobolectricTestRunner::class)
class SecureKeyVaultReadPolicyTest {
    private class PassThroughAead : Aead {
        override fun encrypt(plaintext: ByteArray, associatedData: ByteArray): ByteArray = plaintext
        override fun decrypt(ciphertext: ByteArray, associatedData: ByteArray): ByteArray = ciphertext
    }

    private fun preferencesWithFailuresOnCommitNumbers(
        delegate: SharedPreferences,
        failingCommitNumbers: Set<Int>
    ): SharedPreferences {
        val commitCount = AtomicInteger(0)
        return Proxy.newProxyInstance(
            SharedPreferences::class.java.classLoader,
            arrayOf(SharedPreferences::class.java)
        ) { _, method, args ->
            if (method.name == "edit") {
                val editor = delegate.edit()
                Proxy.newProxyInstance(
                    SharedPreferences.Editor::class.java.classLoader,
                    arrayOf(SharedPreferences.Editor::class.java)
                ) { proxy, editorMethod, editorArgs ->
                    if (editorMethod.name == "commit") {
                        val commitNumber = commitCount.incrementAndGet()
                        if (commitNumber in failingCommitNumbers) {
                            false
                        } else {
                            editorMethod.invoke(editor, *(editorArgs ?: emptyArray<Any?>()))
                        }
                    } else {
                        val result = editorMethod.invoke(editor, *(editorArgs ?: emptyArray<Any?>()))
                        if (result === editor) proxy else result
                    }
                }
            } else {
                method.invoke(delegate, *(args ?: emptyArray<Any?>()))
            }
        } as SharedPreferences
    }

    private class FailOnSecondLinkedAccountsDecryptAead : Aead {
        private val linkedAccountsDecryptCount = AtomicInteger(0)

        override fun encrypt(plaintext: ByteArray, associatedData: ByteArray): ByteArray = plaintext

        override fun decrypt(ciphertext: ByteArray, associatedData: ByteArray): ByteArray {
            if (String(associatedData, Charsets.UTF_8) == "com.aetherai.app.linked_accounts.v1" &&
                linkedAccountsDecryptCount.incrementAndGet() == 2
            ) {
                throw GeneralSecurityException("Injected linked-account read-back failure")
            }
            return ciphertext
        }
    }

    private fun preferencesWithCommitFailures(
        delegate: SharedPreferences,
        failuresRemaining: AtomicInteger
    ): SharedPreferences {
        return Proxy.newProxyInstance(
            SharedPreferences::class.java.classLoader,
            arrayOf(SharedPreferences::class.java)
        ) { _, method, args ->
            if (method.name == "edit") {
                val editor = delegate.edit()
                Proxy.newProxyInstance(
                    SharedPreferences.Editor::class.java.classLoader,
                    arrayOf(SharedPreferences.Editor::class.java)
                ) { proxy, editorMethod, editorArgs ->
                    if (editorMethod.name == "commit") {
                        val actual = editorMethod.invoke(editor, *(editorArgs ?: emptyArray<Any?>())) as Boolean
                        val remaining = failuresRemaining.getAndUpdate { if (it > 0) it - 1 else it }
                        if (remaining > 0) false else actual
                    } else {
                        val result = editorMethod.invoke(editor, *(editorArgs ?: emptyArray<Any?>()))
                        if (result === editor) proxy else result
                    }
                }
            } else {
                method.invoke(delegate, *(args ?: emptyArray<Any?>()))
            }
        } as SharedPreferences
    }

    private fun oauthTransactionContext(): Pair<Context, SharedPreferences> {
        val context = RuntimeEnvironment.getApplication() as Context
        val prefs = context.getSharedPreferences("build374_oauth_transaction_test", Context.MODE_PRIVATE)
        prefs.edit().clear().commit()
        clearOAuthTransactionJournal(context)
        val previousKeys = Base64.encodeToString(
            """{"gemini":"previous-key"}""".toByteArray(Charsets.UTF_8), Base64.NO_WRAP
        )
        val previousAccounts = Base64.encodeToString(
            """{"gemini":{"providerId":"gemini","accountLabel":"Previous account"}}""".toByteArray(Charsets.UTF_8),
            Base64.NO_WRAP
        )
        prefs.edit()
            .putString("encrypted_provider_keys_b64", previousKeys)
            .putString("encrypted_linked_accounts_b64", previousAccounts)
            .commit()
        return context to prefs
    }

    private fun clearOAuthTransactionJournal(context: Context) {
        val base = File(context.noBackupFilesDir, "nous_openrouter_oauth_transaction_v1.enc")
        base.delete()
        File(base.path + ".new").delete()
        File(base.path + ".bak").delete()
    }

    @After
    fun cleanupOAuthTransactionTest() {
        val context = RuntimeEnvironment.getApplication() as Context
        context.getSharedPreferences("build374_oauth_transaction_test", Context.MODE_PRIVATE).edit().clear().commit()
        clearOAuthTransactionJournal(context)
    }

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
    fun failedOAuthCommitRestoresPreviousCredentialPairAndClearsJournal() {
        val (context, prefs) = oauthTransactionContext()
        val wrapped = preferencesWithCommitFailures(prefs, AtomicInteger(1))
        val newKeys = mapOf("gemini" to "previous-key", "openrouter" to "new-oauth-key")
        val newAccounts = """{"gemini":{"providerId":"gemini","accountLabel":"Previous account"},"openrouter":{"providerId":"openrouter","authMethod":"OAuth PKCE","accountLabel":"OpenRouter OAuth"}}"""

        assertThrows(IllegalStateException::class.java) {
            SecureKeyVault.saveOpenRouterOAuthCredentialsAtomicallyForTest(
                context, wrapped, newKeys, newAccounts, PassThroughAead()
            )
        }

        val restoredKeys = Base64.encodeToString(
            """{"gemini":"previous-key"}""".toByteArray(Charsets.UTF_8), Base64.NO_WRAP
        )
        val restoredAccounts = Base64.encodeToString(
            """{"gemini":{"providerId":"gemini","accountLabel":"Previous account"}}""".toByteArray(Charsets.UTF_8),
            Base64.NO_WRAP
        )
        assertEquals(restoredKeys, prefs.getString("encrypted_provider_keys_b64", ""))
        assertEquals(restoredAccounts, prefs.getString("encrypted_linked_accounts_b64", ""))
        assertFalse(SecureKeyVault.hasPendingOpenRouterOAuthTransaction(context))
    }

    @Test
    fun incompleteOAuthRollbackKeepsJournalAndStartupRecoveryRestoresPreviousPair() {
        val (context, prefs) = oauthTransactionContext()
        val wrapped = preferencesWithCommitFailures(prefs, AtomicInteger(2))
        val newKeys = mapOf("gemini" to "previous-key", "openrouter" to "new-oauth-key")
        val newAccounts = """{"gemini":{"providerId":"gemini","accountLabel":"Previous account"},"openrouter":{"providerId":"openrouter","authMethod":"OAuth PKCE","accountLabel":"OpenRouter OAuth"}}"""

        assertThrows(SecureVaultReadException::class.java) {
            SecureKeyVault.saveOpenRouterOAuthCredentialsAtomicallyForTest(
                context, wrapped, newKeys, newAccounts, PassThroughAead()
            )
        }
        assertTrue(SecureKeyVault.hasPendingOpenRouterOAuthTransaction(context))

        SecureKeyVault.recoverPendingOpenRouterOAuthTransactionForTest(context, prefs, PassThroughAead())

        val restoredKeys = Base64.encodeToString(
            """{"gemini":"previous-key"}""".toByteArray(Charsets.UTF_8), Base64.NO_WRAP
        )
        val restoredAccounts = Base64.encodeToString(
            """{"gemini":{"providerId":"gemini","accountLabel":"Previous account"}}""".toByteArray(Charsets.UTF_8),
            Base64.NO_WRAP
        )
        assertEquals(restoredKeys, prefs.getString("encrypted_provider_keys_b64", ""))
        assertEquals(restoredAccounts, prefs.getString("encrypted_linked_accounts_b64", ""))
        assertFalse(SecureKeyVault.hasPendingOpenRouterOAuthTransaction(context))
    }

    @Test
    fun incompleteOAuthRollbackKeepsMintedKeyStoredButBlocksSnapshotPublicationUntilRecovery() {
        val (context, prefs) = oauthTransactionContext()
        // Commit 1 writes the new pair. Commit 2 simulates failed compensation.
        // Commit 3 simulates failed startup recovery, leaving the new key in storage.
        val wrapped = preferencesWithFailuresOnCommitNumbers(prefs, setOf(2, 3))
        val aead = FailOnSecondLinkedAccountsDecryptAead()
        val newKeys = mapOf("gemini" to "previous-key", "openrouter" to "new-oauth-key")
        val newAccounts = """{"gemini":{"providerId":"gemini","accountLabel":"Previous account"},"openrouter":{"providerId":"openrouter","authMethod":"OAuth PKCE","accountLabel":"OpenRouter OAuth"}}"""

        assertThrows(SecureVaultReadException::class.java) {
            SecureKeyVault.saveOpenRouterOAuthCredentialsAtomicallyForTest(
                context, wrapped, newKeys, newAccounts, aead
            )
        }
        assertTrue(SecureKeyVault.hasPendingOpenRouterOAuthTransaction(context))

        val expectedNewKeysBlob = Base64.encodeToString(
            """{"gemini":"previous-key","openrouter":"new-oauth-key"}""".toByteArray(Charsets.UTF_8),
            Base64.NO_WRAP
        )
        assertEquals(expectedNewKeysBlob, prefs.getString("encrypted_provider_keys_b64", ""))

        // Simulate the next owner-unlock reload while startup compensation is still failing.
        val blockedSnapshot = SecureKeyVault.readProviderKeysSnapshotForTest(context, wrapped, aead)
        assertTrue(blockedSnapshot.failure != null)
        assertTrue(blockedSnapshot.keys.isEmpty())
        assertTrue(SecureKeyVault.hasPendingOpenRouterOAuthTransaction(context))
        assertEquals(expectedNewKeysBlob, prefs.getString("encrypted_provider_keys_b64", ""))

        // Once persistence is available again, startup recovery restores the previous pair.
        SecureKeyVault.recoverPendingOpenRouterOAuthTransactionForTest(context, prefs, PassThroughAead())
        val restoredKeysBlob = Base64.encodeToString(
            """{"gemini":"previous-key"}""".toByteArray(Charsets.UTF_8), Base64.NO_WRAP
        )
        assertEquals(restoredKeysBlob, prefs.getString("encrypted_provider_keys_b64", ""))
        assertFalse(SecureKeyVault.hasPendingOpenRouterOAuthTransaction(context))
    }

    @Test
    fun oversizedOAuthTransactionJournalIsRejectedBeforeDecryption() {
        val (context, prefs) = oauthTransactionContext()
        val journal = File(context.noBackupFilesDir, "nous_openrouter_oauth_transaction_v1.enc")
        journal.writeBytes(ByteArray(512 * 1024 + 1) { 0x41.toByte() })

        assertThrows(SecureVaultReadException::class.java) {
            SecureKeyVault.recoverPendingOpenRouterOAuthTransactionForTest(
                context, prefs, PassThroughAead()
            )
        }
        assertTrue(SecureKeyVault.hasPendingOpenRouterOAuthTransaction(context))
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
