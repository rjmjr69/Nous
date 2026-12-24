package com.aetherai.app

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SecureKeyVaultProviderKeyMapsMatchTest {
    @Test
    fun matchingEncryptedReadBackConfirmsExpectedProviderCredential() {
        assertTrue(
            SecureKeyVault.providerKeyMapsMatch(
                expected = mapOf("pollinations" to "issued-token"),
                actual = mapOf("pollinations" to "issued-token")
            )
        )
    }

    @Test
    fun missingOrChangedCredentialFailsReadBackVerification() {
        assertFalse(
            SecureKeyVault.providerKeyMapsMatch(
                expected = mapOf("pollinations" to "issued-token"),
                actual = emptyMap()
            )
        )
        assertFalse(
            SecureKeyVault.providerKeyMapsMatch(
                expected = mapOf("pollinations" to "issued-token"),
                actual = mapOf("pollinations" to "different-token")
            )
        )
    }

    @Test
    fun unrelatedPersistedCredentialsAreAllowedButExpectedOnesMustMatch() {
        assertTrue(
            SecureKeyVault.providerKeyMapsMatch(
                expected = mapOf("pollinations" to "issued-token"),
                actual = mapOf(
                    "pollinations" to "issued-token",
                    "freeai" to "existing-token"
                )
            )
        )
    }
}
