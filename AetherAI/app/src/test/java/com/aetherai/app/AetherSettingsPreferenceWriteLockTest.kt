package com.aetherai.app

import android.content.Context
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RuntimeEnvironment
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class AetherSettingsPreferenceWriteLockTest {
    private val context: Context = RuntimeEnvironment.getApplication()

    @After
    fun reset() {
        AetherSettingsPreferenceWriteLock.beforeWriteForTests = null
    }

    @Test
    fun wrappedEditorSerializesChainedCommitAndApplyCalls() {
        val raw = context.getSharedPreferences("aether_settings_write_lock_test", Context.MODE_PRIVATE)
        raw.edit().clear().commit()
        val preferences = AetherSettingsPreferenceWriteLock.wrap(raw)
        val lockHeld = mutableListOf<Boolean>()
        AetherSettingsPreferenceWriteLock.beforeWriteForTests = {
            lockHeld += Thread.holdsLock(AetherSettingsPreferenceWriteLock.monitor)
        }

        assertTrue(preferences.edit().putString("provider_key", "candidate").commit())
        preferences.edit().putBoolean("quota_enabled", true).apply()

        assertEquals(listOf(true, true), lockHeld)
        assertEquals("candidate", raw.getString("provider_key", null))
        assertTrue(raw.getBoolean("quota_enabled", false))
    }

    @Test
    fun rawEditorCommitHelperAlsoUsesSharedWriteLock() {
        val raw = context.getSharedPreferences("aether_settings_write_lock_test_helper", Context.MODE_PRIVATE)
        raw.edit().clear().commit()
        var lockHeld = false
        AetherSettingsPreferenceWriteLock.beforeWriteForTests = {
            lockHeld = Thread.holdsLock(AetherSettingsPreferenceWriteLock.monitor)
        }

        assertTrue(
            AetherSettingsPreferenceWriteLock.commit(
                raw.edit().putString("credential_marker", "confirmed")
            )
        )

        assertTrue(lockHeld)
        assertEquals("confirmed", raw.getString("credential_marker", null))
    }

    @Test
    fun wrappingIsIdempotentAndBooleanCommitsUseTheSameFence() {
        val raw = context.getSharedPreferences("aether_settings_write_lock_idempotence_test", Context.MODE_PRIVATE)
        raw.edit().clear().commit()
        val wrapped = AetherSettingsPreferenceWriteLock.wrap(raw)
        assertTrue(wrapped === AetherSettingsPreferenceWriteLock.wrap(wrapped))

        var lockHeld = false
        AetherSettingsPreferenceWriteLock.beforeWriteForTests = {
            lockHeld = Thread.holdsLock(AetherSettingsPreferenceWriteLock.monitor)
        }
        assertTrue(AetherSettingsPreferenceWriteLock.commitBoolean(raw, "owner_consent", true))
        assertTrue(lockHeld)
        assertTrue(raw.getBoolean("owner_consent", false))
    }
}
