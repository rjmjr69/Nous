package com.aetherai.app.data

import com.aetherai.app.NoBackgroundStartupApplication
import org.robolectric.annotation.Config

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RuntimeEnvironment
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
@Config(application = NoBackgroundStartupApplication::class)
class NousBackgroundLifecyclePolicyPersistenceTest {
    private val context = RuntimeEnvironment.getApplication()

    @Before
    fun clearPreferences() {
        NousDeepControlGuard.resetPolicySnapshotForTests()
        NousTriggerEngine.resetInMemorySnapshotsForTests()
        HeartbeatOccurrenceStore.resetForTests()
        context.getSharedPreferences("nous_deep_control_guard_v1", 0).edit().clear().commit()
        context.getSharedPreferences("nous_triggers_v1", 0).edit().clear().commit()
        context.getSharedPreferences("nous_heartbeat_occurrences_v1", 0).edit().clear().commit()
    }

    @Test
    fun policyAndPendingMarkerAreCommittedTogether() {
        val policy = DeepControlPolicy(
            scheduledHeartbeatEnabled = true,
            heartbeatIntervalMinutes = 30
        )

        val generation = NousDeepControlGuard.persistPolicyForReconciliation(context, policy)

        assertNotNull(generation)
        assertTrue(NousDeepControlGuard.isReconciliationPending(context))
        assertEquals(generation, NousDeepControlGuard.reconciliationGeneration(context))
        assertEquals(policy, NousDeepControlGuard.loadPolicy(context))
    }

    @Test
    fun failedPolicyCommitDoesNotPublishRejectedCachedPolicy() {
        val original = DeepControlPolicy(
            scheduledHeartbeatEnabled = false,
            heartbeatIntervalMinutes = 60
        )
        val generation = NousDeepControlGuard.persistPolicyForReconciliation(context, original)
        assertNotNull(generation)

        NousDeepControlGuard.policyCommitForTests = { editor ->
            editor.commit()
            false
        }
        val rejected = original.copy(scheduledHeartbeatEnabled = true, heartbeatIntervalMinutes = 15)

        assertEquals(null, NousDeepControlGuard.persistPolicyForReconciliation(context, rejected))
        assertEquals(original, NousDeepControlGuard.loadPolicy(context))
    }

    @Test
    fun failedCompletionCommitIsNotReportedAsSynchronized() {
        val generation = NousDeepControlGuard.persistPolicyForReconciliation(
            context,
            DeepControlPolicy(scheduledHeartbeatEnabled = false)
        )
        assertNotNull(generation)
        NousDeepControlGuard.policyCommitForTests = { editor ->
            editor.commit()
            false
        }

        assertFalse(NousDeepControlGuard.markReconciliationComplete(context, generation!!))
    }

    @Test
    fun staleReconciliationCannotClearNewerPolicyPendingMarker() {
        val firstGeneration = NousDeepControlGuard.persistPolicyForReconciliation(
            context,
            DeepControlPolicy(scheduledHeartbeatEnabled = true, heartbeatIntervalMinutes = 30)
        )
        val secondGeneration = NousDeepControlGuard.persistPolicyForReconciliation(
            context,
            DeepControlPolicy(scheduledHeartbeatEnabled = false, heartbeatIntervalMinutes = 60)
        )

        assertNotNull(firstGeneration)
        assertNotNull(secondGeneration)
        assertTrue(secondGeneration!! > firstGeneration!!)
        assertFalse(NousDeepControlGuard.markReconciliationComplete(context, firstGeneration))
        assertTrue(NousDeepControlGuard.isReconciliationPending(context))
        assertTrue(NousDeepControlGuard.markReconciliationComplete(context, secondGeneration))
        assertFalse(NousDeepControlGuard.isReconciliationPending(context))
    }

    @Test
    fun triggerRuleIsCommittedBeforeDurableAddReturns() {
        val rule = NousTriggerEngine.addRuleDurably(
            context = context,
            name = "Morning Brief",
            triggerType = "schedule",
            matchPattern = "cron",
            promptOrReplyTemplate = "Summarize today's priorities.",
            autoExecute = false
        )

        assertNotNull(rule)
        assertEquals("Morning Brief", NousTriggerEngine.loadRules(context).single().name)
        assertFalse(NousTriggerEngine.loadRules(context).single().autoExecute)
    }
}
