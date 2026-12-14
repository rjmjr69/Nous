package com.aetherai.app.data

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class NousDeepControlGuardDurabilityTest {
    private fun context(): Context = ApplicationProvider.getApplicationContext()

    @After
    fun reset() {
        NousDeepControlGuard.resetPolicySnapshotForTests()
    }

    @Test
    fun failedPolicyCommitCannotBeFlushedByLaterAuditOrSettingsWrite() {
        val context = context()
        val prefs = context.getSharedPreferences("nous_deep_control_guard_v1", Context.MODE_PRIVATE)
        prefs.edit().clear().commit()
        NousDeepControlGuard.resetPolicySnapshotForTests()
        val confirmed = NousDeepControlGuard.loadPolicy(context)
        val rejected = confirmed.copy(scheduledHeartbeatEnabled = true)

        NousDeepControlGuard.policyCommitForTests = { editor ->
            editor.commit()
            false
        }
        assertNull(NousDeepControlGuard.persistPolicyForReconciliation(context, rejected))
        NousDeepControlGuard.policyCommitForTests = null

        NousDeepControlGuard.recordAudit(context, "TEST", "policy", "after failed policy write")
        prefs.edit().putString("unrelated_settings_flush", "true").commit()
        NousDeepControlGuard.resetPolicySnapshotForTests()

        assertEquals(confirmed, NousDeepControlGuard.loadPolicy(context))
        assertFalse(NousDeepControlGuard.isReconciliationPending(context))
    }

    @Test
    fun failedCompletionCommitRestoresPendingMarkerBeforeLaterAuditWrite() {
        val context = context()
        val prefs = context.getSharedPreferences("nous_deep_control_guard_v1", Context.MODE_PRIVATE)
        prefs.edit().clear().commit()
        NousDeepControlGuard.resetPolicySnapshotForTests()
        val generation = NousDeepControlGuard.persistPolicyForReconciliation(
            context,
            NousDeepControlGuard.loadPolicy(context).copy(scheduledHeartbeatEnabled = true)
        )
        requireNotNull(generation)
        assertTrue(NousDeepControlGuard.isReconciliationPending(context))

        NousDeepControlGuard.policyCommitForTests = { editor ->
            editor.commit()
            false
        }
        assertFalse(NousDeepControlGuard.markReconciliationComplete(context, generation))
        NousDeepControlGuard.policyCommitForTests = null

        NousDeepControlGuard.recordAudit(context, "TEST", "reconciliation", "after failed completion")
        prefs.edit().putString("unrelated_settings_flush", "true").commit()
        NousDeepControlGuard.resetPolicySnapshotForTests()

        assertTrue(NousDeepControlGuard.isReconciliationPending(context))
    }
    @Test
    fun externalRestoreReloadReplacesConfirmedPolicySnapshot() {
        val context = context()
        val prefs = context.getSharedPreferences("nous_deep_control_guard_v1", Context.MODE_PRIVATE)
        prefs.edit().clear().commit()
        NousDeepControlGuard.resetPolicySnapshotForTests()
        val previous = NousDeepControlGuard.loadPolicy(context)
        val restored = previous.copy(
            allowedPackages = listOf("com.example.owner-approved"),
            scheduledHeartbeatEnabled = true,
            heartbeatIntervalMinutes = 45
        )
        val restoredJson = org.json.JSONObject().apply {
            put("accessibilityUiEnabled", restored.accessibilityUiEnabled)
            put("requirePerActionConfirm", restored.requirePerActionConfirm)
            put("allowedPackages", org.json.JSONArray(restored.allowedPackages))
            put("blockedPackages", org.json.JSONArray(restored.blockedPackages))
            put("scheduledHeartbeatEnabled", restored.scheduledHeartbeatEnabled)
            put("heartbeatIntervalMinutes", restored.heartbeatIntervalMinutes)
            put("assistantLockScreenAllowed", restored.assistantLockScreenAllowed)
            put("mediaControlEnabled", restored.mediaControlEnabled)
            put("armedUntilMillis", restored.armedUntilMillis)
        }.toString()

        // Simulate a verified backup restore replacing the policy preference file.
        prefs.edit().putString("policy_json", restoredJson).commit()
        assertEquals(previous, NousDeepControlGuard.loadPolicy(context))

        val refreshed = NousDeepControlGuard.reloadConfirmedPolicyFromStorage(context)
        assertEquals(restored, refreshed)
        assertEquals(restored, NousDeepControlGuard.loadPolicy(context))
    }

    @Test
    fun malformedSchedulerMarkerTypesAreRepairedFailSafeForStartup() {
        val context = context()
        val prefs = context.getSharedPreferences("nous_deep_control_guard_v1", Context.MODE_PRIVATE)
        prefs.edit()
            .putInt("scheduler_reconciliation_generation", 7)
            .putString("scheduler_reconciliation_pending", "false")
            .commit()

        assertTrue(NousDeepControlGuard.ensureReconciliationMarkerTypes(context))

        assertEquals(0L, prefs.getLong("scheduler_reconciliation_generation", -1L))
        assertTrue(prefs.getBoolean("scheduler_reconciliation_pending", false))
    }

}
