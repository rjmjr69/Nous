package com.aetherai.app

import android.content.Context
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

@RunWith(RobolectricTestRunner::class)
class SecureKeyVaultCredentialRollbackTest {
    @Test
    fun failedProviderCredentialWriteRestoresPreviousBlobAndAuthorityMarker() {
        val context = RuntimeEnvironment.getApplication()
        val prefs = context.getSharedPreferences("credential_rollback_provider_test", Context.MODE_PRIVATE)
        prefs.edit().clear().commit()
        prefs.edit()
            .putString("provider_blob", "rejected-write")
            .putBoolean("provider_authoritative", false)
            .commit()

        SecureKeyVault.restoreFailedCredentialBlobCache(
            prefs,
            blobKey = "provider_blob",
            previousBlobPresent = true,
            previousBlob = "last-confirmed-provider-blob",
            authoritativeKey = "provider_authoritative",
            previousAuthoritativePresent = true,
            previousAuthoritativeValue = true
        )

        assertEquals("last-confirmed-provider-blob", prefs.getString("provider_blob", null))
        assertTrue(prefs.getBoolean("provider_authoritative", false))
    }

    @Test
    fun failedLinkedAccountWriteRemovesPreviouslyAbsentBlobAndAuthorityMarker() {
        val context = RuntimeEnvironment.getApplication()
        val prefs = context.getSharedPreferences("credential_rollback_accounts_test", Context.MODE_PRIVATE)
        prefs.edit().clear().commit()
        prefs.edit()
            .putString("accounts_blob", "rejected-write")
            .putBoolean("accounts_authoritative", true)
            .commit()

        SecureKeyVault.restoreFailedCredentialBlobCache(
            prefs,
            blobKey = "accounts_blob",
            previousBlobPresent = false,
            previousBlob = null,
            authoritativeKey = "accounts_authoritative",
            previousAuthoritativePresent = false,
            previousAuthoritativeValue = false
        )

        assertFalse(prefs.contains("accounts_blob"))
        assertFalse(prefs.contains("accounts_authoritative"))
    }
}
