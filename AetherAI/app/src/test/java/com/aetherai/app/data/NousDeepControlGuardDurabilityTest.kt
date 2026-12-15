package com.aetherai.app.data

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = NoBackgroundStartupApplication::class)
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
    fun policySaveRepairsLegacyMarkerTypesBeforeTypedReads() {
        val context = context()
        val prefs = context.getSharedPreferences("nous_deep_control_guard_v1", Context.MODE_PRIVATE)
        prefs.edit().clear()
            .putInt("scheduler_reconciliation_generation", 7)
            .putString("scheduler_reconciliation_pending", "false")
            .commit()
        NousDeepControlGuard.resetPolicySnapshotForTests()

        val generation = NousDeepControlGuard.persistPolicyForReconciliation(
            context,
            NousDeepControlGuard.loadPolicy(context).copy(scheduledHeartbeatEnabled = true)
        )

        assertNotNull(generation)
        assertTrue(prefs.getLong("scheduler_reconciliation_generation", 0L) > 0L)
        assertTrue(prefs.getBoolean("scheduler_reconciliation_pending", false))
    }

    @Test
    fun failedMarkerRepairBlocksPolicySaveBeforeSchedulerHandoff() {
        val context = context()
        val prefs = context.getSharedPreferences("nous_deep_control_guard_v1", Context.MODE_PRIVATE)
        prefs.edit().clear()
            .putInt("scheduler_reconciliation_generation", 7)
            .putString("scheduler_reconciliation_pending", "false")
            .commit()
        NousDeepControlGuard.resetPolicySnapshotForTests()
        NousDeepControlGuard.policyCommitForTests = { false }

        val generation = NousDeepControlGuard.persistPolicyForReconciliation(
            context,
            NousDeepControlGuard.loadPolicy(context).copy(scheduledHeartbeatEnabled = true)
        )

        assertNull(generation)
        assertFalse(prefs.contains("policy_json"))
        assertEquals("false", prefs.getString("scheduler_reconciliation_pending", null))
    }

    @Test
    fun failedMarkerRepairRestoresWrongTypesSoNextAttemptMustRepairAgain() {
        val context = context()
        val prefs = context.getSharedPreferences("nous_deep_control_guard_v1", Context.MODE_PRIVATE)
        prefs.edit().clear()
            .putInt("scheduler_reconciliation_generation", 7)
            .putString("scheduler_reconciliation_pending", "false")
            .commit()
        NousDeepControlGuard.resetPolicySnapshotForTests()
        NousDeepControlGuard.policyCommitForTests = { editor ->
            editor.commit()
            false
        }

        assertFalse(NousDeepControlGuard.ensureReconciliationMarkerTypes(context))
        assertEquals(7, prefs.getInt("scheduler_reconciliation_generation", -1))
        assertEquals("false", prefs.getString("scheduler_reconciliation_pending", null))

        NousDeepControlGuard.policyCommitForTests = null
        assertTrue(NousDeepControlGuard.ensureReconciliationMarkerTypes(context))
        assertEquals(0L, prefs.getLong("scheduler_reconciliation_generation", -1L))
        assertTrue(prefs.getBoolean("scheduler_reconciliation_pending", false))
    }

    @Test
    fun failedAllowedAuditCommitRestoresPreviousLogBeforeLaterPreferenceWrite() {
        val context = context()
        val prefs = context.getSharedPreferences("nous_deep_control_guard_v1", Context.MODE_PRIVATE)
        val previous = """[{"ts":1,"cap":"TEST","target":"previous","status":"CONFIRMED"}]"""
        prefs.edit().clear().putString("audit_json", previous).commit()
        NousDeepControlGuard.auditCommitForTests = { editor ->
            editor.commit()
            false
        }

        assertFalse(NousDeepControlGuard.recordAudit(context, "CONNECTOR_EXEC", "secret-target", "ALLOWED"))
        assertEquals(previous, prefs.getString("audit_json", null))
        prefs.edit().putString("unrelated_settings_flush", "true").commit()
        assertEquals(previous, prefs.getString("audit_json", null))
    }

    @Test
    fun authorizationFailsClosedWhenAuditCannotBeDurablyWritten() {
        val context = context()
        val prefs = context.getSharedPreferences("nous_deep_control_guard_v1", Context.MODE_PRIVATE)
        prefs.edit().clear().commit()
        NousDeepControlGuard.resetPolicySnapshotForTests()
        NousDeepControlGuard.auditCommitForTests = { false }

        val (allowed, reason) = NousDeepControlGuard.authorizeAndRecord(
            context = context,
            capability = "SMS_REPLY",
            target = "notification=durability-test"
        )

        assertFalse(allowed)
        assertTrue(reason.contains("durably persisted"))
        assertFalse(prefs.contains("audit_json"))
    }


    @Test
    fun malformedAuditArrayEntryFailsAuthorizationWithoutThrowingOrReplacingHistory() {
        val context = context()
        val prefs = context.getSharedPreferences("nous_deep_control_guard_v1", Context.MODE_PRIVATE)
        val malformed = "[null]"
        prefs.edit().clear().putString("audit_json", malformed).commit()
        NousDeepControlGuard.resetPolicySnapshotForTests()

        val (allowed, reason) = NousDeepControlGuard.authorizeAndRecord(
            context = context,
            capability = "SMS_REPLY",
            target = "notification=malformed-audit",
            requiresArmedSession = false
        )

        assertFalse(allowed)
        assertTrue(reason.contains("durably persisted"))
        assertEquals(malformed, prefs.getString("audit_json", null))
    }


    @Test
    fun authorizationDoesNotReplaceUnreadableAuditHistory() {
        val context = context()
        val prefs = context.getSharedPreferences("nous_deep_control_guard_v1", Context.MODE_PRIVATE)
        val corrupt = "{not-json"
        prefs.edit().clear().putString("audit_json", corrupt).commit()
        NousDeepControlGuard.resetPolicySnapshotForTests()

        val (allowed, _) = NousDeepControlGuard.authorizeAndRecord(
            context = context,
            capability = "SMS_REPLY",
            target = "notification=corrupt-audit"
        )

        assertFalse(allowed)
        assertEquals(corrupt, prefs.getString("audit_json", null))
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



    @Test
    fun malformedPolicyPreferenceTypeDoesNotCrashOrReplaceRejectedValueAfterFailedCommit() {
        val context = context()
        val prefs = context.getSharedPreferences("nous_deep_control_guard_v1", Context.MODE_PRIVATE)
        prefs.edit().clear()
            .putBoolean("policy_json", true)
            .putLong("scheduler_reconciliation_generation", 0L)
            .putBoolean("scheduler_reconciliation_pending", false)
            .commit()
        NousDeepControlGuard.resetPolicySnapshotForTests()

        val confirmed = NousDeepControlGuard.loadPolicy(context)
        NousDeepControlGuard.policyCommitForTests = { editor ->
            editor.commit()
            false
        }

        assertNull(
            NousDeepControlGuard.persistPolicyForReconciliation(
                context,
                confirmed.copy(scheduledHeartbeatEnabled = true)
            )
        )
        NousDeepControlGuard.policyCommitForTests = null
        NousDeepControlGuard.resetPolicySnapshotForTests()

        assertTrue(prefs.all["policy_json"] is Boolean)
        assertEquals(confirmed, NousDeepControlGuard.loadPolicy(context))
    }

    @Test
    fun malformedMarkerReadsFailClosedInsteadOfThrowingClassCastException() {
        val context = context()
        val prefs = context.getSharedPreferences("nous_deep_control_guard_v1", Context.MODE_PRIVATE)
        prefs.edit().clear()
            .putInt("scheduler_reconciliation_generation", 7)
            .putString("scheduler_reconciliation_pending", "false")
            .commit()
        NousDeepControlGuard.resetPolicySnapshotForTests()

        assertEquals(0L, NousDeepControlGuard.reconciliationGeneration(context))
        assertTrue(NousDeepControlGuard.isReconciliationPending(context))
    }

}
