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
}
