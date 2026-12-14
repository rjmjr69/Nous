package com.aetherai.app.data

import android.content.Context
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

@RunWith(RobolectricTestRunner::class)
class NousDeepControlGuardTest {
    private fun context() = RuntimeEnvironment.getApplication().also {
        it.getSharedPreferences("nous_deep_control_guard_v1", Context.MODE_PRIVATE)
            .edit().clear().commit()
    }

    @Test
    fun defaultsKeepBackgroundSchedulingAndAccessibilityDisabled() {
        val context = context()
        val policy = NousDeepControlGuard.loadPolicy(context)

        assertFalse(policy.scheduledHeartbeatEnabled)
        assertFalse(policy.accessibilityUiEnabled)
        assertTrue(policy.requirePerActionConfirm)
        assertFalse(NousDeepControlGuard.isReconciliationPending(context))
    }

    @Test
    fun policyCommitPersistsPendingMarkerAndMonotonicGeneration() {
        val context = context()
        val first = NousDeepControlGuard.persistPolicyForReconciliation(
            context,
            DeepControlPolicy(scheduledHeartbeatEnabled = true, heartbeatIntervalMinutes = 240)
        )

        assertNotNull(first)
        assertEquals(1L, first)
        assertEquals(1L, NousDeepControlGuard.reconciliationGeneration(context))
        assertTrue(NousDeepControlGuard.isReconciliationPending(context))
        assertEquals(240, NousDeepControlGuard.loadPolicy(context).heartbeatIntervalMinutes)

        assertTrue(NousDeepControlGuard.markReconciliationComplete(context, first!!))
        assertFalse(NousDeepControlGuard.isReconciliationPending(context))
    }

    @Test
    fun staleReconciliationCannotClearNewerPolicyPendingMarker() {
        val context = context()
        val first = NousDeepControlGuard.persistPolicyForReconciliation(context, DeepControlPolicy())
        val second = NousDeepControlGuard.persistPolicyForReconciliation(
            context,
            DeepControlPolicy(scheduledHeartbeatEnabled = true)
        )

        assertNotNull(first)
        assertNotNull(second)
        assertTrue(second!! > first!!)
        assertFalse(NousDeepControlGuard.markReconciliationComplete(context, first))
        assertTrue(NousDeepControlGuard.isReconciliationPending(context))
        assertTrue(NousDeepControlGuard.markReconciliationComplete(context, second))
        assertFalse(NousDeepControlGuard.isReconciliationPending(context))
    }
}
