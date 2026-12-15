package com.aetherai.app.data

import android.content.Context
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.After
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean

@RunWith(RobolectricTestRunner::class)
class NousTriggerEngineDurabilityTest {
    @After
    fun clearOwnerSession() {
        OwnerAccessController.clearSession(RuntimeEnvironment.getApplication())
    }

    private fun context() = RuntimeEnvironment.getApplication().also {
        NousTriggerEngine.resetInMemorySnapshotsForTests()
        HeartbeatOccurrenceStore.resetForTests()
        it.getSharedPreferences("nous_triggers_v1", Context.MODE_PRIVATE)
            .edit().clear().commit()
        it.getSharedPreferences("nous_heartbeat_occurrences_v1", Context.MODE_PRIVATE)
            .edit().clear().commit()
    }

    @Test
    fun longRestoredRuleIdsCannotCrashScheduledOrManualOccurrenceIdentity() {
        val context = context()
        val longRuleId = "r".repeat(161)
        val interval = 60_000L

        val scheduled = HeartbeatOccurrenceStore.reserve(context, longRuleId, interval, 10 * interval + 1)

        assertTrue(scheduled.persistenceSucceeded)
        val scheduledId = requireNotNull(scheduled.occurrenceId)
        assertTrue(scheduledId.length <= 256)
        assertTrue(HeartbeatOccurrenceStore.markCompleted(context, longRuleId, scheduledId))

        val manualId = NousHeartbeatWorker.manualOccurrenceId(
            "123e4567-e89b-12d3-a456-426614174000",
            longRuleId
        )
        assertTrue(manualId.length <= 160)
        assertTrue(manualId.startsWith("manual_"))
    }

    @Test
    fun blankRuleIdIsRejectedWithoutWritingAnInvalidOccurrenceKey() {
        val context = context()
        val prefs = context.getSharedPreferences("nous_heartbeat_occurrences_v1", Context.MODE_PRIVATE)

        val reservation = HeartbeatOccurrenceStore.reserve(context, "   ", 60_000L, 120_000L)

        assertFalse(reservation.persistenceSucceeded)
        assertEquals(null, reservation.occurrenceId)
        assertEquals("{}", prefs.getString("occurrences_json", "{}"))
    }

    @Test
    fun corruptRuleStateIsPreservedAndCannotBeOverwrittenAsEmpty() {
        val context = context()
        val prefs = context.getSharedPreferences("nous_triggers_v1", Context.MODE_PRIVATE)
        val corrupt = "{not-json"
        prefs.edit().putString("rules_json", corrupt).commit()
        NousTriggerEngine.resetInMemorySnapshotsForTests()

        assertTrue(NousTriggerEngine.loadRules(context).isEmpty())
        assertFalse(NousTriggerEngine.saveRules(context, emptyList()))
        assertEquals(corrupt, prefs.getString("rules_json", null))
    }

    @Test
    fun corruptPendingApprovalStateIsPreservedAndBlocksNewWrites() {
        val context = context()
        val prefs = context.getSharedPreferences("nous_triggers_v1", Context.MODE_PRIVATE)
        val corrupt = "{not-json"
        prefs.edit().putString("pending_json", corrupt).commit()
        NousTriggerEngine.resetInMemorySnapshotsForTests()

        assertTrue(NousTriggerEngine.loadPendingActions(context).isEmpty())
        assertFalse(NousTriggerEngine.enqueuePendingAction(
            context,
            PendingTriggerAction("new-action", "Rule", "Must not overwrite unreadable approvals.")
        ))
        assertEquals(corrupt, prefs.getString("pending_json", null))
    }

    @Test
    fun corruptHeartbeatOccurrenceLedgerBlocksReservationsWithoutReplacingData() {
        val context = context()
        val prefs = context.getSharedPreferences("nous_heartbeat_occurrences_v1", Context.MODE_PRIVATE)
        val corrupt = "{not-json"
        prefs.edit().putString("occurrences_json", corrupt).commit()
        HeartbeatOccurrenceStore.resetForTests()

        val reservation = HeartbeatOccurrenceStore.reserve(context, "rule-corrupt", 60_000L, 120_000L)

        assertFalse(reservation.persistenceSucceeded)
        assertEquals(null, reservation.occurrenceId)
        assertEquals(corrupt, prefs.getString("occurrences_json", null))
    }


    @Test
    fun retryableOccurrenceTombstonesSurviveRecentHistoryEviction() {
        val protected = setOf("dismissed-but-unacknowledged")
        val historical = ((0 until 512).map { "completed-$it" } + protected).toSet()
        val afterManyNewOccurrences = (0 until 520).fold(historical) { current, index ->
            NousTriggerEngine.boundedOccurrenceTombstones(
                existing = current,
                newOccurrenceId = "new-$index",
                protectedOccurrenceIds = protected
            )
        }

        assertTrue("An incomplete occurrence tombstone must survive bounded-history pruning.",
            "dismissed-but-unacknowledged" in afterManyNewOccurrences)
        assertTrue(afterManyNewOccurrences.size <= 513)
        assertFalse("Old completed history should still be bounded.",
            "completed-0" in afterManyNewOccurrences)
    }



    @Test
    fun ruleMutationWaitsUntilHeartbeatPublicationReleasesTheSharedRuleLock() {
        val context = context()
        val rule = requireNotNull(
            NousTriggerEngine.addRuleDurably(
                context, "Lock Rule", "schedule", "cron", "Prepare a draft.", false
            )
        )
        val publicationEntered = CountDownLatch(1)
        val allowPublicationToFinish = CountDownLatch(1)
        val mutationFinished = CountDownLatch(1)
        val ruleWasEnabledDuringPublication = AtomicBoolean(false)

        val publication = Thread {
            NousTriggerEngine.withRulesLock {
                publicationEntered.countDown()
                allowPublicationToFinish.await(5, TimeUnit.SECONDS)
                ruleWasEnabledDuringPublication.set(
                    NousTriggerEngine.loadRules(context).first { it.id == rule.id }.enabled
                )
            }
        }
        publication.start()
        assertTrue(publicationEntered.await(5, TimeUnit.SECONDS))

        val mutation = Thread {
            NousTriggerEngine.toggleRuleEnabled(context, rule.id)
            mutationFinished.countDown()
        }
        mutation.start()

        assertFalse("Rule mutation must wait while an approval is being published.",
            mutationFinished.await(100, TimeUnit.MILLISECONDS))
        allowPublicationToFinish.countDown()
        assertTrue(mutationFinished.await(5, TimeUnit.SECONDS))
        publication.join(5_000L)

        assertTrue(ruleWasEnabledDuringPublication.get())
        assertFalse(NousTriggerEngine.loadRules(context).first { it.id == rule.id }.enabled)
    }



    @Test
    fun occurrenceApprovalRejectsAChangedOwnerSessionAtTheQueueBoundary() {
        val context = context()
        OwnerAccessController.startOwnerSession(context)
        val expectedSessionId = OwnerAccessController.currentOwnerSessionId(context)
        assertTrue(expectedSessionId.isNotBlank())

        val reservation = HeartbeatOccurrenceStore.reserve(context, "session-bound-rule", 60_000L, 120_000L)
        val occurrenceId = requireNotNull(reservation.occurrenceId)
        val action = PendingTriggerAction(
            id = occurrenceId,
            ruleName = "Scheduled: Session Bound",
            summary = "Owner-session boundary test"
        )

        assertFalse(
            NousTriggerEngine.enqueuePendingActionForOccurrence(
                context,
                action,
                occurrenceId,
                expectedOwnerSessionId = "00000000-0000-4000-8000-000000000000"
            )
        )
        assertTrue(NousTriggerEngine.loadPendingActions(context).isEmpty())

        assertTrue(
            NousTriggerEngine.enqueuePendingActionForOccurrence(
                context,
                action,
                occurrenceId,
                expectedOwnerSessionId = expectedSessionId
            )
        )
        assertEquals(occurrenceId, NousTriggerEngine.loadPendingActions(context).single().id)
    }


    @Test
    fun newRuleAndQueuedActionIdsUseFullUuidIdentity() {
        val context = context()
        val rule = NousTriggerEngine.addRuleDurably(
            context, "UUID Rule", "schedule", "cron", "Review priorities.", false
        )
        val action = NousTriggerEngine.queuePendingAction(
            context, "UUID Rule", "Scheduled approval."
        )

        val uuid = Regex("[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}")
        assertTrue(rule?.id?.matches(uuid) == true)
        assertTrue(action?.id?.matches(uuid) == true)
    }

    @Test
    fun durableRuleCommitCanBeReadBackAndDoesNotEnableAutoExecution() {
        val context = context()
        val saved = NousTriggerEngine.addRuleDurably(
            context = context,
            name = " Morning Brief ",
            triggerType = "schedule",
            matchPattern = "cron",
            promptOrReplyTemplate = "Summarize priorities.",
            autoExecute = false
        )

        assertNotNull(saved)
        assertEquals("Morning Brief", saved!!.name)
        val loaded = NousTriggerEngine.loadRules(context)
        assertEquals(1, loaded.size)
        assertEquals(saved.id, loaded.single().id)
        assertFalse(loaded.single().autoExecute)
        assertTrue(loaded.single().enabled)
    }

    @Test
    fun sameNameAndTypeRulesWithDifferentPromptsArePreservedAndExactDuplicatesAreIdempotent() {
        val context = context()
        val first = NousTriggerEngine.addRuleDurably(
            context, "Alert Watch", "schedule", "cron", "Check alerts.", false
        )
        val second = NousTriggerEngine.addRuleDurably(
            context, " alert watch ", "SCHEDULE", "cron", "Check new alerts.", false
        )

        assertNotNull(first)
        assertNotNull(second)
        assertTrue(first!!.id != second!!.id)
        assertEquals(
            setOf("Check alerts.", "Check new alerts."),
            NousTriggerEngine.loadRules(context).map { it.promptOrReplyTemplate }.toSet()
        )

        val duplicate = NousTriggerEngine.addRuleDurably(
            context, "Alert Watch", "schedule", "cron", "Check new alerts.", false
        )
        assertEquals(second.id, duplicate!!.id)
        assertEquals(2, NousTriggerEngine.loadRules(context).size)
    }

    @Test
    fun selectingAnIdenticalPausedPresetReactivatesItBeforeReturning() {
        val context = context()
        val created = NousTriggerEngine.addRuleDurably(
            context, "Morning Brief", "schedule", "cron", "Summarize priorities.", false
        )
        assertNotNull(created)
        assertFalse(NousTriggerEngine.toggleRuleEnabled(context, created!!.id)!!.single { it.id == created.id }.enabled)

        val reselected = NousTriggerEngine.addRuleDurably(
            context, "Morning Brief", "schedule", "cron", "Summarize priorities.", false
        )

        assertNotNull(reselected)
        assertEquals(created.id, reselected!!.id)
        assertTrue(reselected.enabled)
        assertTrue(NousTriggerEngine.loadRules(context).single().enabled)
    }

    @Test
    fun pendingApprovalDraftIsCommittedBeforeEnqueueReturns() {
        val context = context()
        val action = PendingTriggerAction(
            id = "scheduled-rule-interval-42",
            ruleName = "Scheduled: Morning Brief",
            summary = "Scheduled check-in",
            draftReply = "Summarize priorities."
        )

        assertTrue(NousTriggerEngine.enqueuePendingAction(context, action))
        val loaded = NousTriggerEngine.loadPendingActions(context)
        assertEquals(1, loaded.size)
        assertEquals(action.id, loaded.single().id)
        assertEquals(action.draftReply, loaded.single().draftReply)
    }

    @Test
    fun duplicatePendingApprovalDraftIsIdempotent() {
        val context = context()
        val action = PendingTriggerAction(
            id = "scheduled-rule-interval-43",
            ruleName = "Scheduled: Alert Watch",
            summary = "Scheduled check-in",
            draftReply = "Review alerts."
        )

        assertTrue(NousTriggerEngine.enqueuePendingAction(context, action))
        assertTrue(NousTriggerEngine.enqueuePendingAction(context, action))
        assertEquals(1, NousTriggerEngine.loadPendingActions(context).size)
    }


    @Test
    fun customRulesWithSameNameAndTypePreserveDistinctPatterns() {
        val context = context()
        val first = NousTriggerEngine.addRuleDurably(
            context, "Updates", "notification", "release", "Review release updates.", false
        )
        val second = NousTriggerEngine.addRuleDurably(
            context, "Updates", "notification", "security", "Review security updates.", false
        )
        val duplicate = NousTriggerEngine.addRuleDurably(
            context, "Updates", "notification", "release", "Review release updates.", false
        )

        assertNotNull(first)
        assertNotNull(second)
        assertNotNull(duplicate)
        assertTrue(first!!.id != second!!.id)
        assertEquals(first!!.id, duplicate!!.id)
        assertEquals(setOf("release", "security"), NousTriggerEngine.loadRules(context).map { it.matchPattern }.toSet())
    }

    @Test
    fun ruleEnableToggleIsCommittedBeforeReturn() {
        val context = context()
        val rule = NousTriggerEngine.addRuleDurably(
            context, "Quiet Hours", "schedule", "cron", "Check quiet hours.", false
        )
        assertNotNull(rule)

        val updated = NousTriggerEngine.toggleRuleEnabled(context, rule!!.id)

        assertNotNull(updated)
        assertFalse(NousTriggerEngine.loadRules(context).single().enabled)
    }

    @Test
    fun failedRuleCommitDoesNotPublishRejectedCachedRule() {
        val context = context()
        val rule = NousTriggerEngine.addRuleDurably(
            context, "Protected Rule", "notification", "urgent", "Review this.", false
        )
        assertNotNull(rule)

        NousTriggerEngine.rulesCommitForTests = { editor ->
            editor.commit()
            false
        }

        assertEquals(null, NousTriggerEngine.toggleRuleEnabled(context, rule!!.id))
        assertTrue(NousTriggerEngine.loadRules(context).single().enabled)

        // A later unrelated queue write must not flush the rejected cached rule edit.
        NousTriggerEngine.rulesCommitForTests = null
        assertTrue(
            NousTriggerEngine.enqueuePendingAction(
                context,
                PendingTriggerAction("after-failed-rule", "Audit", "Unrelated write.")
            )
        )
        NousTriggerEngine.resetInMemorySnapshotsForTests()
        assertTrue(NousTriggerEngine.loadRules(context).single().enabled)
    }

    @Test
    fun failedQueueWriteIsNotAcknowledgedAsAnExistingDuplicate() {
        val context = context()
        val action = PendingTriggerAction(
            id = "retry-safe-action",
            ruleName = "Scheduled: Retry",
            summary = "Retry this approval."
        )
        NousTriggerEngine.pendingActionsCommitForTests = { editor ->
            editor.commit()
            false
        }

        assertFalse(NousTriggerEngine.enqueuePendingAction(context, action))
        assertFalse(NousTriggerEngine.enqueuePendingAction(context, action))
        assertTrue(NousTriggerEngine.loadPendingActions(context).isEmpty())

        // A later unrelated rules write must not flush the rejected cached approval.
        NousTriggerEngine.pendingActionsCommitForTests = null
        assertTrue(NousTriggerEngine.saveRules(context, emptyList()))
        NousTriggerEngine.resetInMemorySnapshotsForTests()
        assertTrue(NousTriggerEngine.loadPendingActions(context).isEmpty())
    }

    @Test
    fun failedPendingRemovalKeepsTheConfirmedApprovalVisible() {
        val context = context()
        val action = PendingTriggerAction(
            id = "retain-on-failure",
            ruleName = "Scheduled: Keep",
            summary = "Keep this approval."
        )
        assertTrue(NousTriggerEngine.enqueuePendingAction(context, action))
        NousTriggerEngine.pendingActionsCommitForTests = { editor ->
            editor.commit()
            false
        }

        assertEquals(null, NousTriggerEngine.dismissPendingAction(context, action.id))
        assertEquals(action.id, NousTriggerEngine.loadPendingActions(context).single().id)
    }

    @Test
    fun occurrenceTombstoneSurvivesLaterFailedRulePreferenceWrite() {
        val context = context()
        val occurrenceId = "sched_rule-stable_60000_42"
        val action = PendingTriggerAction(
            id = occurrenceId,
            ruleName = "Scheduled: Stable",
            summary = "One durable occurrence"
        )

        assertTrue(NousTriggerEngine.enqueuePendingActionForOccurrence(context, action, occurrenceId))
        assertEquals(1, NousTriggerEngine.loadPendingActions(context).size)
        assertNotNull(NousTriggerEngine.dismissPendingAction(context, occurrenceId))

        NousTriggerEngine.rulesCommitForTests = { false }
        assertFalse(NousTriggerEngine.saveRules(context, emptyList()))
        NousTriggerEngine.rulesCommitForTests = null

        assertTrue(NousTriggerEngine.enqueuePendingActionForOccurrence(context, action, occurrenceId))
        assertTrue(NousTriggerEngine.loadPendingActions(context).isEmpty())
    }

    @Test
    fun heartbeatRetryReusesOccurrenceAcrossIntervalBoundaryAndAdvancesAfterCompletion() {
        val context = context()
        val interval = 60_000L
        val first = HeartbeatOccurrenceStore.reserve(context, "rule-1", interval, 10 * interval + 1)
        assertTrue(first.persistenceSucceeded)
        val firstId = first.occurrenceId
        assertNotNull(firstId)

        val retryAfterBoundary = HeartbeatOccurrenceStore.reserve(context, "rule-1", interval, 12 * interval + 1)
        assertTrue(retryAfterBoundary.persistenceSucceeded)
        assertEquals(firstId, retryAfterBoundary.occurrenceId)

        assertTrue(HeartbeatOccurrenceStore.markCompleted(context, "rule-1", firstId!!))
        val nextOccurrence = HeartbeatOccurrenceStore.reserve(context, "rule-1", interval, 12 * interval + 2)
        assertTrue(nextOccurrence.persistenceSucceeded)
        assertNotNull(nextOccurrence.occurrenceId)
        assertTrue(nextOccurrence.occurrenceId != firstId)
        assertTrue(HeartbeatOccurrenceStore.markCompleted(context, "rule-1", nextOccurrence.occurrenceId!!))

        val duplicateInSameBucket = HeartbeatOccurrenceStore.reserve(context, "rule-1", interval, 12 * interval + 3)
        assertTrue(duplicateInSameBucket.persistenceSucceeded)
        assertEquals(null, duplicateInSameBucket.occurrenceId)

        val followingInterval = HeartbeatOccurrenceStore.reserve(context, "rule-1", interval, 13 * interval + 1)
        assertTrue(followingInterval.persistenceSucceeded)
        assertNotNull(followingInterval.occurrenceId)
        assertTrue(followingInterval.occurrenceId != nextOccurrence.occurrenceId)
    }

    @Test
    fun failedOccurrenceReservationAndCompletionRemainRetryable() {
        val context = context()
        val interval = 60_000L
        HeartbeatOccurrenceStore.commitForTests = { editor ->
            editor.commit()
            false
        }
        val failedReservation = HeartbeatOccurrenceStore.reserve(context, "rule-failure", interval, 5 * interval)
        assertFalse(failedReservation.persistenceSucceeded)
        assertEquals(null, failedReservation.occurrenceId)

        HeartbeatOccurrenceStore.commitForTests = null
        val reservation = HeartbeatOccurrenceStore.reserve(context, "rule-failure", interval, 5 * interval)
        assertTrue(reservation.persistenceSucceeded)
        val occurrenceId = reservation.occurrenceId!!
        HeartbeatOccurrenceStore.commitForTests = { editor ->
            editor.commit()
            false
        }
        assertFalse(HeartbeatOccurrenceStore.markCompleted(context, "rule-failure", occurrenceId))

        HeartbeatOccurrenceStore.commitForTests = null
        val retry = HeartbeatOccurrenceStore.reserve(context, "rule-failure", interval, 7 * interval)
        assertTrue(retry.persistenceSucceeded)
        assertEquals(occurrenceId, retry.occurrenceId)
    }

    @Test
    fun fullApprovalQueueRejectsNewItemsWithoutDroppingExistingApprovals() {
        val context = context()
        val existing = (1..25).map { index ->
            PendingTriggerAction(
                id = "queued-$index",
                ruleName = "Scheduled: Rule $index",
                summary = "Approval $index"
            )
        }
        assertTrue(NousTriggerEngine.savePendingActions(context, existing))

        val scheduled = PendingTriggerAction(
            id = "scheduled-overflow",
            ruleName = "Scheduled: Overflow",
            summary = "Must remain queued for retry."
        )
        assertFalse(NousTriggerEngine.enqueuePendingAction(context, scheduled))
        assertEquals(existing.map { it.id }, NousTriggerEngine.loadPendingActions(context).map { it.id })

        assertEquals(
            null,
            NousTriggerEngine.queuePendingAction(
                context,
                ruleName = "Manual overflow",
                summary = "Must not evict an existing approval."
            )
        )
        assertEquals(existing.map { it.id }, NousTriggerEngine.loadPendingActions(context).map { it.id })
    }

    @Test
    fun pendingApprovalDismissalIsCommittedBeforeReturn() {
        val context = context()
        val action = PendingTriggerAction(
            id = "dismiss-me",
            ruleName = "Scheduled: Alert Watch",
            summary = "Review recent alerts."
        )
        assertTrue(NousTriggerEngine.enqueuePendingAction(context, action))

        val remaining = NousTriggerEngine.dismissPendingAction(context, action.id)

        assertNotNull(remaining)
        assertTrue(NousTriggerEngine.loadPendingActions(context).isEmpty())
    }

    @Test
    fun externalRestoreReloadReplacesConfirmedRuleAndApprovalSnapshots() {
        val context = context()
        val previousRule = NousTriggerEngine.addRuleDurably(
            context, "Previous", "notification", "old", "Old prompt.", false
        )!!
        val previousAction = PendingTriggerAction("previous-action", "Previous", "Old approval.")
        assertTrue(NousTriggerEngine.enqueuePendingAction(context, previousAction))

        val restoredRule = NousTriggerRule(
            id = "restored-rule-id",
            name = "Restored",
            triggerType = "schedule",
            matchPattern = "daily",
            promptOrReplyTemplate = "Restored prompt.",
            autoExecute = false,
            enabled = true
        )
        val restoredAction = PendingTriggerAction(
            id = "restored-action-id",
            ruleName = "Restored",
            summary = "Restored approval."
        )
        val restoredRulesJson = org.json.JSONArray().put(org.json.JSONObject().apply {
            put("id", restoredRule.id)
            put("name", restoredRule.name)
            put("triggerType", restoredRule.triggerType)
            put("matchPattern", restoredRule.matchPattern)
            put("promptOrReplyTemplate", restoredRule.promptOrReplyTemplate)
            put("autoExecute", restoredRule.autoExecute)
            put("enabled", restoredRule.enabled)
        }).toString()
        val restoredPendingJson = org.json.JSONArray().put(org.json.JSONObject().apply {
            put("id", restoredAction.id)
            put("ruleName", restoredAction.ruleName)
            put("summary", restoredAction.summary)
            put("draftReply", restoredAction.draftReply)
            put("targetAlertId", "")
            put("createdAtMillis", restoredAction.createdAtMillis)
        }).toString()

        // Simulate the preference files being replaced by the system-restore transaction.
        context.getSharedPreferences("nous_triggers_v1", Context.MODE_PRIVATE).edit()
            .putString("rules_json", restoredRulesJson)
            .putString("pending_json", restoredPendingJson)
            .commit()

        // Cached confirmed snapshots intentionally remain old until the restore is committed.
        assertEquals(previousRule, NousTriggerEngine.loadRules(context).single())
        assertEquals(previousAction, NousTriggerEngine.loadPendingActions(context).single())

        NousTriggerEngine.reloadConfirmedSnapshotsFromStorage(context)

        assertEquals(listOf(restoredRule), NousTriggerEngine.loadRules(context))
        assertEquals(listOf(restoredAction), NousTriggerEngine.loadPendingActions(context))
    }

    @Test
    fun scheduledOccurrenceTombstoneSurvivesDismissalAndProcessReload() {
        val context = context()
        val occurrenceId = "sched_rule_900000_42"
        val action = PendingTriggerAction(
            id = occurrenceId,
            ruleName = "Scheduled: Morning Brief",
            summary = "Scheduled check",
            draftReply = "Review this approval."
        )

        assertTrue(NousTriggerEngine.enqueuePendingActionForOccurrence(context, action, occurrenceId))
        assertEquals(listOf(action), NousTriggerEngine.loadPendingActions(context))
        assertNotNull(NousTriggerEngine.dismissPendingAction(context, occurrenceId))
        assertTrue(NousTriggerEngine.loadPendingActions(context).isEmpty())

        NousTriggerEngine.reloadConfirmedSnapshotsFromStorage(context)
        assertTrue(
            "A retry after dismissal must acknowledge the tombstone, not recreate the approval.",
            NousTriggerEngine.enqueuePendingActionForOccurrence(context, action, occurrenceId)
        )
        assertTrue(NousTriggerEngine.loadPendingActions(context).isEmpty())
    }

    @Test
    fun failedOccurrenceQueueCommitDoesNotPersistDeduplicationTombstone() {
        val context = context()
        val occurrenceId = "sched_rule_900000_43"
        val action = PendingTriggerAction(
            id = occurrenceId,
            ruleName = "Scheduled: Retry",
            summary = "Retry after failed commit."
        )
        NousTriggerEngine.pendingActionsCommitForTests = { false }

        assertFalse(NousTriggerEngine.enqueuePendingActionForOccurrence(context, action, occurrenceId))
        assertTrue(NousTriggerEngine.loadPendingActions(context).isEmpty())

        NousTriggerEngine.pendingActionsCommitForTests = null
        assertTrue(NousTriggerEngine.enqueuePendingActionForOccurrence(context, action, occurrenceId))
        assertEquals(listOf(action), NousTriggerEngine.loadPendingActions(context))
    }

    @Test
    fun occurrenceTombstoneRetentionKeepsNewestIdsInInsertionOrder() {
        val context = context()
        val prefs = context.getSharedPreferences("nous_triggers_v1", Context.MODE_PRIVATE)
        val existingIds = (0 until 512).map { "completed-$it" }
        val ledger = org.json.JSONArray().apply { existingIds.forEach { put(it) } }
        assertTrue(
            prefs.edit().putString("completed_occurrence_ids_json", ledger.toString()).commit()
        )
        NousTriggerEngine.resetInMemorySnapshotsForTests()

        val newestId = "completed-newest"
        val newestAction = PendingTriggerAction(
            id = newestId,
            ruleName = "Scheduled: newest",
            summary = "Newest occurrence."
        )
        assertTrue(NousTriggerEngine.enqueuePendingActionForOccurrence(context, newestAction, newestId))

        val stored = org.json.JSONArray(prefs.getString("completed_occurrence_ids_json", "[]"))
        assertEquals(512, stored.length())
        assertEquals("completed-1", stored.optString(0))
        assertEquals(newestId, stored.optString(stored.length() - 1))
    }

}
