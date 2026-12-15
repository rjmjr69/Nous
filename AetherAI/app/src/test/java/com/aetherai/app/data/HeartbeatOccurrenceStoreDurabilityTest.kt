package com.aetherai.app.data

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = NoBackgroundStartupApplication::class)
class HeartbeatOccurrenceStoreDurabilityTest {
    private fun context(): Context = ApplicationProvider.getApplicationContext()

    @Before
    fun clearLedger() {
        context().getSharedPreferences("nous_heartbeat_occurrences_v1", Context.MODE_PRIVATE)
            .edit().clear().commit()
        HeartbeatOccurrenceStore.resetForTests()
    }

    @After
    fun reset() {
        HeartbeatOccurrenceStore.resetForTests()
    }

    @Test
    fun manualOccurrenceIdsAndFingerprintsRemainBoundToExactRuleScope() {
        val manualId = "8f14e45f-ea3d-4f1b-a2a3-426614174000"
        assertNotEquals(
            NousHeartbeatWorker.manualOccurrenceId(manualId, "job"),
            NousHeartbeatWorker.manualOccurrenceId(manualId, " job ")
        )
        val first = listOf(
            NousTriggerRule("job", "Daily", "schedule", "cron", "Summarize", enabled = true),
            NousTriggerRule("other", "Weekly", "schedule", "cron", "Review", enabled = true)
        )
        val reversed = first.reversed()
        assertEquals(
            NousTriggerEngine.scheduledRuleScopeFingerprint(first),
            NousTriggerEngine.scheduledRuleScopeFingerprint(reversed)
        )
        val changed = first.map { if (it.id == "job") it.copy(promptOrReplyTemplate = "Different") else it }
        assertNotEquals(
            NousTriggerEngine.scheduledRuleScopeFingerprint(first),
            NousTriggerEngine.scheduledRuleScopeFingerprint(changed)
        )
    }

    @Test
    fun exactRestoredRuleIdsRemainDistinct() {
        assertEquals("job", HeartbeatOccurrenceStore.boundedRuleIdentity("job", 200))
        assertNotEquals(
            HeartbeatOccurrenceStore.boundedRuleIdentity("job", 200),
            HeartbeatOccurrenceStore.boundedRuleIdentity(" job ", 200)
        )
        assertNotEquals(
            "sha256_literal",
            HeartbeatOccurrenceStore.boundedRuleIdentity("sha256_literal", 200)
        )
    }

    @Test
    fun longRuleReservationUsesOneCanonicalBoundedIdentity() {
        val context = context()
        val rawRuleId = "r".repeat(201)
        val boundedOnce = requireNotNull(HeartbeatOccurrenceStore.boundedRuleIdentity(rawRuleId, 200))
        assertTrue(boundedOnce.startsWith("sha256_"))
        val reserved = HeartbeatOccurrenceStore.reserve(context, rawRuleId, 60_000L, 120_000L)
        assertTrue(reserved.persistenceSucceeded)
        val occurrenceId = requireNotNull(reserved.occurrenceId)

        assertTrue(HeartbeatOccurrenceStore.isCurrentOccurrence(context, rawRuleId, occurrenceId))
        assertFalse(HeartbeatOccurrenceStore.isCurrentOccurrence(context, boundedOnce, occurrenceId))
        val manualId = "8f14e45f-ea3d-4f1b-a2a3-426614174000"
        assertEquals(
            "manual_${manualId}_${boundedOnce}",
            NousHeartbeatWorker.manualOccurrenceId(manualId, rawRuleId)
        )
    }


    @Test
    fun retryAfterIntervalBoundaryDoesNotRestartAlreadyCompletedRules() {
        val context = context()
        val interval = 60_000L
        val first = HeartbeatOccurrenceStore.reserve(
            context, "completed-rule", interval, 10L * interval,
            allowCompletedBucketAdvance = true
        )
        val firstId = requireNotNull(first.occurrenceId)
        assertTrue(HeartbeatOccurrenceStore.markCompleted(context, "completed-rule", firstId))

        val retry = HeartbeatOccurrenceStore.reserve(
            context, "completed-rule", interval, 11L * interval,
            allowCompletedBucketAdvance = false
        )
        assertTrue(retry.persistenceSucceeded)
        assertEquals(null, retry.occurrenceId)

        val nextPeriodicCycle = HeartbeatOccurrenceStore.reserve(
            context, "completed-rule", interval, 11L * interval,
            allowCompletedBucketAdvance = true
        )
        assertTrue(nextPeriodicCycle.persistenceSucceeded)
        assertNotEquals(firstId, nextPeriodicCycle.occurrenceId)
    }


    @Test
    fun failedReservationIsNotReloadedAsConfirmedState() {
        val context = context()
        HeartbeatOccurrenceStore.commitForTests = { editor ->
            editor.commit()
            false
        }

        val failed = HeartbeatOccurrenceStore.reserve(context, "job", 60_000L, 120_000L)
        assertFalse(failed.persistenceSucceeded)
        assertEquals(null, failed.occurrenceId)

        HeartbeatOccurrenceStore.commitForTests = null
        HeartbeatOccurrenceStore.reloadConfirmedStateFromStorage(context)
        val retried = HeartbeatOccurrenceStore.reserve(context, "job", 60_000L, 120_000L)
        assertTrue(retried.persistenceSucceeded)
        assertNotNull(retried.occurrenceId)
    }

    @Test
    fun failedCompletionIsNotReloadedAsConfirmedState() {
        val context = context()
        val reserved = HeartbeatOccurrenceStore.reserve(context, "job", 60_000L, 120_000L)
        assertTrue(reserved.persistenceSucceeded)
        val occurrenceId = requireNotNull(reserved.occurrenceId)

        HeartbeatOccurrenceStore.commitForTests = { editor ->
            editor.commit()
            false
        }
        assertFalse(HeartbeatOccurrenceStore.markCompleted(context, "job", occurrenceId))

        HeartbeatOccurrenceStore.commitForTests = null
        HeartbeatOccurrenceStore.reloadConfirmedStateFromStorage(context)
        assertTrue(HeartbeatOccurrenceStore.isCurrentOccurrence(context, "job", occurrenceId))
        assertTrue(HeartbeatOccurrenceStore.markCompleted(context, "job", occurrenceId))
    }
}
