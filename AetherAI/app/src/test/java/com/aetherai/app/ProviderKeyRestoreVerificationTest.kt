package com.aetherai.app

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ProviderKeyRestoreVerificationTest {
    @Test
    fun acceptsExactPersistedNonblankCredentials() {
        assertTrue(SecureKeyVault.providerKeyMapsMatch(
            mapOf("gemini" to "secret-a", "openrouter" to "secret-b"),
            mapOf("gemini" to "secret-a", "openrouter" to "secret-b", "unused" to "")
        ))
    }

    @Test
    fun rejectsMissingOrChangedCredential() {
        assertFalse(SecureKeyVault.providerKeyMapsMatch(
            mapOf("gemini" to "secret-a", "openrouter" to "secret-b"),
            mapOf("gemini" to "secret-a")
        ))
        assertFalse(SecureKeyVault.providerKeyMapsMatch(
            mapOf("gemini" to "secret-a"),
            mapOf("gemini" to "different-secret")
        ))
    }

    @Test
    fun ignoresBlankExpectedValues() {
        assertTrue(SecureKeyVault.providerKeyMapsMatch(
            mapOf("gemini" to "", "openrouter" to "secret-b"),
            mapOf("openrouter" to "secret-b")
        ))
    }
}
