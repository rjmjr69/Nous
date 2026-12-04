package com.aetherai.app.data

import android.content.Context
import org.junit.After
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class OpenRouterByokConfirmationTest {
    private val prefs by lazy {
        RuntimeEnvironment.getApplication().getSharedPreferences("aether_settings", Context.MODE_PRIVATE)
    }

    @After fun cleanup() {
        prefs.edit().remove("openrouter_byok_confirmed_api_key_sha256").commit()
    }

    @Test fun confirmationIsBoundToTheExactApiKey() {
        assertFalse(OpenRouterByokConfirmation.isConfirmed(prefs, ""))
        assertFalse(OpenRouterByokConfirmation.isConfirmed(prefs, "sk-or-first"))
        OpenRouterByokConfirmation.setConfirmed(prefs, "sk-or-first", true)
        assertTrue(OpenRouterByokConfirmation.isConfirmed(prefs, "sk-or-first"))
        assertFalse(OpenRouterByokConfirmation.isConfirmed(prefs, "sk-or-second"))
    }

    @Test fun confirmationCanBeRevokedAndDoesNotStoreTheRawKey() {
        val key = "sk-or-private-test-key"
        OpenRouterByokConfirmation.setConfirmed(prefs, key, true)
        val stored = prefs.getString("openrouter_byok_confirmed_api_key_sha256", null)
        assertNotNull(stored)
        assertNotEquals(key, stored)
        OpenRouterByokConfirmation.setConfirmed(prefs, key, false)
        assertFalse(OpenRouterByokConfirmation.isConfirmed(prefs, key))
        assertFalse(prefs.contains("openrouter_byok_confirmed_api_key_sha256"))
    }
}
