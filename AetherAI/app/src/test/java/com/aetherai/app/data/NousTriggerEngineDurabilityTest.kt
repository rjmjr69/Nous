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
class NousTriggerEngineDurabilityTest {
    private fun context() = RuntimeEnvironment.getApplication().also {
        it.getSharedPreferences("nous_triggers_v1", Context.MODE_PRIVATE)
            .edit().clear().commit()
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
    fun durableRuleCommitReplacesDuplicateNameAndTypeWithoutDuplicates() {
        val context = context()
        val first = NousTriggerEngine.addRuleDurably(
            context, "Alert Watch", "schedule", "cron", "Check alerts.", false
        )
        val second = NousTriggerEngine.addRuleDurably(
            context, " alert watch ", "SCHEDULE", "cron", "Check new alerts.", false
        )

        assertNotNull(first)
        assertNotNull(second)
        val loaded = NousTriggerEngine.loadRules(context)
        assertEquals(1, loaded.size)
        assertEquals(second!!.id, loaded.single().id)
        assertEquals("Check new alerts.", loaded.single().promptOrReplyTemplate)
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

}
