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
        prefs.edit()
            .remove("openrouter_byok_confirmed_api_key_sha256")
            .remove("openrouter_byok_confirmed_at_epoch_ms")
            .commit()
    }

    @Test fun confirmationIsBoundToTheExactApiKey() {
        assertFalse(OpenRouterByokConfirmation.isConfirmed(prefs, ""))
        assertFalse(OpenRouterByokConfirmation.isConfirmed(prefs, "sk-or-first", nowMillis = 1_001L))
        OpenRouterByokConfirmation.setConfirmed(prefs, "sk-or-first", true, nowMillis = 1_000L)
        assertTrue(OpenRouterByokConfirmation.isConfirmed(prefs, "sk-or-first", nowMillis = 1_001L))
        assertFalse(OpenRouterByokConfirmation.isConfirmed(prefs, "sk-or-second", nowMillis = 1_001L))
    }

    @Test fun expiredConfirmationIsRejectedAndCleared() {
        OpenRouterByokConfirmation.setConfirmed(prefs, "sk-or-first", true, nowMillis = 1_000L)
        assertFalse(OpenRouterByokConfirmation.isConfirmed(
            prefs, "sk-or-first", nowMillis = 1_000L + OpenRouterByokConfirmation.MAX_AGE_MILLIS + 1L
        ))
        assertFalse(prefs.contains("openrouter_byok_confirmed_api_key_sha256"))
        assertFalse(prefs.contains("openrouter_byok_confirmed_at_epoch_ms"))
    }

    @Test fun clockRollbackInvalidatesConfirmation() {
        OpenRouterByokConfirmation.setConfirmed(prefs, "sk-or-first", true, nowMillis = 2_000L)
        assertFalse(OpenRouterByokConfirmation.isConfirmed(prefs, "sk-or-first", nowMillis = 1_999L))
        assertFalse(prefs.contains("openrouter_byok_confirmed_api_key_sha256"))
    }

    @Test fun confirmationCanBeRevokedAndDoesNotStoreTheRawKey() {
        val key = "sk-or-private-test-key"
        OpenRouterByokConfirmation.setConfirmed(prefs, key, true, nowMillis = 1_000L)
        val stored = prefs.getString("openrouter_byok_confirmed_api_key_sha256", null)
        assertNotNull(stored)
        assertNotEquals(key, stored)
        OpenRouterByokConfirmation.setConfirmed(prefs, key, false, nowMillis = 1_001L)
        assertFalse(OpenRouterByokConfirmation.isConfirmed(prefs, key, nowMillis = 1_002L))
        assertFalse(prefs.contains("openrouter_byok_confirmed_api_key_sha256"))
        assertFalse(prefs.contains("openrouter_byok_confirmed_at_epoch_ms"))
    }
}
