package com.aetherai.app.data

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

data class NousTriggerRule(
    val id: String,
    val name: String,
    val triggerType: String, // "notification" | "schedule" | "event"
    val matchPattern: String,
    val promptOrReplyTemplate: String,
    val autoExecute: Boolean = false,
    val enabled: Boolean = true
)

data class PendingTriggerAction(
    val id: String,
    val ruleName: String,
    val summary: String,
    val draftReply: String = "",
    val targetAlertId: String? = null,
    val createdAtMillis: Long = System.currentTimeMillis()
)

object NousTriggerEngine {
    private const val PREFS_NAME = "nous_triggers_v1"
    private const val KEY_RULES_JSON = "rules_json"
    private const val KEY_PENDING_JSON = "pending_json"
    private const val KEY_COMPLETED_OCCURRENCE_IDS_JSON = "completed_occurrence_ids_json"
    private const val MAX_COMPLETED_OCCURRENCE_IDS = 512
    internal const val MAX_PENDING_ACTIONS = 25
    private val rulesLock = Any()
    internal fun <T> withRulesLock(block: () -> T): T = synchronized(rulesLock, block)
    private val pendingActionsLock = Any()
    private val persistenceLock = Any()
    @Volatile private var confirmedRulesSnapshot: List<NousTriggerRule>? = null
    @Volatile private var confirmedPendingActionsSnapshot: List<PendingTriggerAction>? = null
    @Volatile private var confirmedCompletedOccurrenceIdsSnapshot: Set<String>? = null
    @Volatile private var rulesStorageUnreadable = false
    @Volatile private var pendingActionsStorageUnreadable = false
    @Volatile private var completedOccurrenceIdsStorageUnreadable = false
    @Volatile internal var rulesCommitForTests: ((SharedPreferences.Editor) -> Boolean)? = null
    @Volatile internal var pendingActionsCommitForTests: ((SharedPreferences.Editor) -> Boolean)? = null

    private fun restoreConfirmedPreferenceCache(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val rollback = prefs.edit()
        confirmedRulesSnapshot?.let { rollback.putString(KEY_RULES_JSON, serializeRules(it)) }
        confirmedPendingActionsSnapshot?.let { rollback.putString(KEY_PENDING_JSON, serializePendingActions(it)) }
        confirmedCompletedOccurrenceIdsSnapshot?.let {
            rollback.putString(KEY_COMPLETED_OCCURRENCE_IDS_JSON, serializeOccurrenceIds(it))
        }
        // Restore the last confirmed values in SharedPreferences' in-memory map even if
        // the device still cannot write to disk. Later writes must not flush a rejected edit.
        runCatching { rollback.commit() }
    }

    private fun commitRules(
        context: Context,
        editor: SharedPreferences.Editor,
        confirmedRules: List<NousTriggerRule>
    ): Boolean = synchronized(persistenceLock) {
        val committed = rulesCommitForTests?.invoke(editor) ?: editor.commit()
        if (committed) confirmedRulesSnapshot = confirmedRules.toList()
        else restoreConfirmedPreferenceCache(context)
        committed
    }

    private fun commitPendingActions(
        context: Context,
        editor: SharedPreferences.Editor,
        confirmedActions: List<PendingTriggerAction>
    ): Boolean = synchronized(persistenceLock) {
        val committed = pendingActionsCommitForTests?.invoke(editor) ?: editor.commit()
        if (committed) confirmedPendingActionsSnapshot = confirmedActions.toList()
        else restoreConfirmedPreferenceCache(context)
        committed
    }

    internal fun resetInMemorySnapshotsForTests() {
        synchronized(rulesLock) { confirmedRulesSnapshot = null; rulesStorageUnreadable = false; rulesCommitForTests = null }
        synchronized(pendingActionsLock) {
            confirmedPendingActionsSnapshot = null
            confirmedCompletedOccurrenceIdsSnapshot = null
            pendingActionsStorageUnreadable = false
            completedOccurrenceIdsStorageUnreadable = false
            pendingActionsCommitForTests = null
        }
    }

    /** Refresh confirmed snapshots after a successful external restore transaction. */
    fun reloadConfirmedSnapshotsFromStorage(context: Context) {
        synchronized(rulesLock) {
            confirmedRulesSnapshot = null
            rulesStorageUnreadable = false
            loadRules(context)
        }
        synchronized(pendingActionsLock) {
            confirmedPendingActionsSnapshot = null
            confirmedCompletedOccurrenceIdsSnapshot = null
            pendingActionsStorageUnreadable = false
            completedOccurrenceIdsStorageUnreadable = false
            loadPendingActions(context)
            loadCompletedOccurrenceIds(context)
        }
    }

    fun loadRules(context: Context): List<NousTriggerRule> = synchronized(rulesLock) {
        confirmedRulesSnapshot?.let { return@synchronized it.toList() }
        val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_RULES_JSON, "[]").orEmpty()
        val arr = try {
            JSONArray(raw)
        } catch (_: Exception) {
            // Preserve unreadable durable state; never reinterpret corruption as an empty rule set.
            rulesStorageUnreadable = true
            return@synchronized emptyList()
        }
        val out = mutableListOf<NousTriggerRule>()
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: run {
                rulesStorageUnreadable = true
                return@synchronized emptyList()
            }
            out.add(
                NousTriggerRule(
                    id = obj.optString("id", UUID.randomUUID().toString()),
                    name = obj.optString("name", "Rule"),
                    triggerType = obj.optString("triggerType", "notification"),
                    matchPattern = obj.optString("matchPattern", ""),
                    promptOrReplyTemplate = obj.optString("promptOrReplyTemplate", ""),
                    autoExecute = obj.optBoolean("autoExecute", false),
                    enabled = obj.optBoolean("enabled", true)
                )
            )
        }
        out.toList().also { confirmedRulesSnapshot = it }
    }

    private fun serializeRules(rules: List<NousTriggerRule>): String {
        val arr = JSONArray()
        rules.forEach { r ->
            arr.put(JSONObject().apply {
                put("id", r.id)
                put("name", r.name)
                put("triggerType", r.triggerType)
                put("matchPattern", r.matchPattern)
                put("promptOrReplyTemplate", r.promptOrReplyTemplate)
                put("autoExecute", r.autoExecute)
                put("enabled", r.enabled)
            })
        }
        return arr.toString()
    }

    /** Stable approval-scope fingerprint for one-time owner-requested Run Now work. */
    fun scheduledRuleScopeFingerprint(rules: List<NousTriggerRule>): String {
        val approvedScheduleRules = rules
            .filter { it.enabled && it.triggerType.equals("schedule", ignoreCase = true) }
            .sortedBy { it.id }
        val digest = java.security.MessageDigest.getInstance("SHA-256")
            .digest(serializeRules(approvedScheduleRules).toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { byte ->
            (byte.toInt() and 0xff).toString(16).padStart(2, '0')
        }
    }

    fun saveRules(context: Context, rules: List<NousTriggerRule>): Boolean =
        synchronized(rulesLock) {
            // Seed confirmed state before a failed commit can poison SharedPreferences' cache.
            loadRules(context)
            if (rulesStorageUnreadable) return@synchronized false
            commitRules(
                context,
                context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                    .edit().putString(KEY_RULES_JSON, serializeRules(rules)),
                rules
            )
        }

    fun addRuleDurably(
        context: Context,
        name: String,
        triggerType: String,
        matchPattern: String,
        promptOrReplyTemplate: String,
        autoExecute: Boolean = false
    ): NousTriggerRule? = synchronized(rulesLock) {
        val cleanName = name.trim().ifBlank { "Custom Trigger" }
        val cleanType = triggerType.trim().ifBlank { "notification" }
        val existingRules = loadRules(context)
        if (rulesStorageUnreadable) return@synchronized null
        val rule = NousTriggerRule(
            id = UUID.randomUUID().toString(),
            name = cleanName,
            triggerType = cleanType,
            matchPattern = matchPattern.trim(),
            promptOrReplyTemplate = promptOrReplyTemplate.trim(),
            autoExecute = autoExecute,
            enabled = true
        )
        val cleanPattern = matchPattern.trim()
        val cleanTemplate = promptOrReplyTemplate.trim()
        val identicalRule = existingRules.firstOrNull { existing ->
            existing.name.equals(cleanName, ignoreCase = true) &&
                existing.triggerType.equals(cleanType, ignoreCase = true) &&
                existing.matchPattern == cleanPattern &&
                existing.promptOrReplyTemplate == cleanTemplate &&
                existing.autoExecute == autoExecute
        }
        if (identicalRule != null) {
            if (identicalRule.enabled) return@synchronized identicalRule
            // Re-selecting a paused preset is an explicit request to reactivate it.
            // Preserve its stable ID and all other same-named rules.
            val reactivated = identicalRule.copy(enabled = true)
            val updated = existingRules.map { existing ->
                if (existing.id == identicalRule.id) reactivated else existing
            }
            return@synchronized reactivated.takeIf {
                commitRules(
                    context,
                    context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                        .edit().putString(KEY_RULES_JSON, serializeRules(updated)),
                    updated
                )
            }
        }
        // Display names are not identities: preserve custom rules that share a name
        // but target different patterns or prompts.
        val updated = existingRules + rule
        val committed = commitRules(
            context,
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit().putString(KEY_RULES_JSON, serializeRules(updated)),
            updated
        )
        if (committed) confirmedRulesSnapshot = updated.toList()
        rule.takeIf { committed }
    }

    fun addRule(
        context: Context,
        name: String,
        triggerType: String,
        matchPattern: String,
        promptOrReplyTemplate: String,
        autoExecute: Boolean = false
    ): NousTriggerRule? = addRuleDurably(
        context = context,
        name = name,
        triggerType = triggerType,
        matchPattern = matchPattern,
        promptOrReplyTemplate = promptOrReplyTemplate,
        autoExecute = autoExecute
    )

    fun matchingRulesForNotification(context: Context, alert: CapturedTextAlert): List<NousTriggerRule> {
        val haystack = "${alert.sender} ${alert.message} ${alert.packageName}"
        return loadRules(context).filter { rule ->
            rule.enabled &&
                rule.triggerType.equals("notification", ignoreCase = true) &&
                (rule.matchPattern.isBlank() || haystack.contains(rule.matchPattern, ignoreCase = true))
        }
    }

    fun loadPendingActions(context: Context): List<PendingTriggerAction> = synchronized(pendingActionsLock) {
        confirmedPendingActionsSnapshot?.let { return@synchronized it.toList() }
        val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_PENDING_JSON, "[]").orEmpty()
        val arr = try {
            JSONArray(raw)
        } catch (_: Exception) {
            // Pending approvals must not disappear or be overwritten after a corrupt read.
            pendingActionsStorageUnreadable = true
            return@synchronized emptyList()
        }
        val out = mutableListOf<PendingTriggerAction>()
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: run {
                pendingActionsStorageUnreadable = true
                return@synchronized emptyList()
            }
            out.add(
                PendingTriggerAction(
                    id = obj.optString("id", UUID.randomUUID().toString()),
                    ruleName = obj.optString("ruleName", "Trigger"),
                    summary = obj.optString("summary", ""),
                    draftReply = obj.optString("draftReply", ""),
                    targetAlertId = obj.optString("targetAlertId", "").ifBlank { null },
                    createdAtMillis = obj.optLong("createdAtMillis", System.currentTimeMillis())
                )
            )
        }
        out.toList().also { confirmedPendingActionsSnapshot = it }
    }

    private fun serializePendingActions(list: List<PendingTriggerAction>): String {
        val arr = JSONArray()
        list.forEach { item ->
            arr.put(
                JSONObject().apply {
                    put("id", item.id)
                    put("ruleName", item.ruleName)
                    put("summary", item.summary)
                    put("draftReply", item.draftReply)
                    put("targetAlertId", item.targetAlertId ?: "")
                    put("createdAtMillis", item.createdAtMillis)
                }
            )
        }
        return arr.toString()
    }

    private fun loadCompletedOccurrenceIds(context: Context): Set<String> {
        confirmedCompletedOccurrenceIdsSnapshot?.let { return it }
        val parsed = try {
            val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getString(KEY_COMPLETED_OCCURRENCE_IDS_JSON, "[]").orEmpty()
            val array = JSONArray(raw)
            buildSet<String> {
                for (index in 0 until array.length()) {
                    val id = array.optString(index)
                    require(id.isNotBlank() && id.length <= 256) {
                        "Completed heartbeat occurrence ID is invalid."
                    }
                    add(id)
                }
            }
        } catch (_: Exception) {
            // Never treat an unreadable deduplication ledger as empty; that could recreate a
            // dismissed approval after a process retry.
            completedOccurrenceIdsStorageUnreadable = true
            return emptySet()
        }
        return parsed.also { confirmedCompletedOccurrenceIdsSnapshot = it }
    }

    private fun serializeOccurrenceIds(ids: Set<String>): String =
        JSONArray().apply {
            ids.toList().takeLast(MAX_COMPLETED_OCCURRENCE_IDS).forEach { id -> put(id) }
        }.toString()


    fun savePendingActions(context: Context, list: List<PendingTriggerAction>): Boolean =
        synchronized(pendingActionsLock) {
            loadPendingActions(context)
            if (pendingActionsStorageUnreadable || list.size > MAX_PENDING_ACTIONS) return@synchronized false
            val committed = commitPendingActions(
                context,
                context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                    .edit()
                    .putString(KEY_PENDING_JSON, serializePendingActions(list)),
                list
            )
            if (committed) confirmedPendingActionsSnapshot = list.toList()
            committed
        }

    fun queuePendingAction(
        context: Context,
        ruleName: String,
        summary: String,
        draftReply: String = "",
        targetAlertId: String? = null
    ): PendingTriggerAction? {
        val item = PendingTriggerAction(
            id = UUID.randomUUID().toString(),
            ruleName = ruleName,
            summary = summary,
            draftReply = draftReply,
            targetAlertId = targetAlertId
        )
        val committed = synchronized(pendingActionsLock) {
            savePendingActions(context, loadPendingActions(context) + item)
        }
        return item.takeIf { committed }
    }

    /**
     * Durable, idempotent queue path for WorkManager and other process-boundary producers.
     * The caller may report success only after the pending action has reached disk.
     */
    fun enqueuePendingAction(
        context: Context,
        action: PendingTriggerAction
    ): Boolean = synchronized(pendingActionsLock) {
        val current = loadPendingActions(context)
        if (pendingActionsStorageUnreadable) return@synchronized false
        if (current.any { it.id == action.id }) return@synchronized true
        if (current.size >= MAX_PENDING_ACTIONS) return@synchronized false
        val updated = current + action
        val committed = commitPendingActions(
            context,
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_PENDING_JSON, serializePendingActions(updated)),
            updated
        )
        if (committed) confirmedPendingActionsSnapshot = updated.toList()
        committed
    }

    /**
     * Atomically persists a scheduled occurrence's approval and its deduplication tombstone in
     * the same preferences commit. The tombstone survives owner dismissal, so a retry after a
     * failed occurrence acknowledgement cannot recreate the dismissed approval.
     */
    internal fun boundedOccurrenceTombstones(
        existing: Set<String>,
        newOccurrenceId: String,
        protectedOccurrenceIds: Set<String>,
        maxRecent: Int = MAX_COMPLETED_OCCURRENCE_IDS
    ): Set<String> {
        val combined = LinkedHashSet(existing)
        combined.add(newOccurrenceId)
        val protected = combined.filter { it in protectedOccurrenceIds }
        val recent = combined.filterNot { it in protectedOccurrenceIds }.takeLast(maxRecent.coerceAtLeast(0))
        return LinkedHashSet<String>().apply {
            addAll(recent)
            addAll(protected)
        }
    }

    fun enqueuePendingActionForOccurrence(
        context: Context,
        action: PendingTriggerAction,
        occurrenceId: String,
        expectedOwnerSessionId: String? = null
    ): Boolean = synchronized(pendingActionsLock) {
        // Revalidate after acquiring the queue lock: a slow restore/read or lock wait must not
        // allow a draft captured by an expired owner session to be durably published.
        if (expectedOwnerSessionId != null &&
            (!OwnerAccessController.isOwnerSessionActive(context) ||
                OwnerAccessController.currentOwnerSessionId(context) != expectedOwnerSessionId)
        ) return@synchronized false
        if (occurrenceId.isBlank() || occurrenceId.length > 256 || action.id != occurrenceId) {
            return@synchronized false
        }
        val current = loadPendingActions(context)
        val completedIds = loadCompletedOccurrenceIds(context)
        if (pendingActionsStorageUnreadable || completedOccurrenceIdsStorageUnreadable) {
            return@synchronized false
        }
        if (occurrenceId in completedIds) return@synchronized true

        val alreadyQueued = current.any { it.id == occurrenceId }
        if (!alreadyQueued && current.size >= MAX_PENDING_ACTIONS) return@synchronized false
        val updatedActions = if (alreadyQueued) current else current + action
        // A dismissed approval can still be retried when its occurrence acknowledgement failed.
        // Never evict that tombstone merely because many newer schedules completed.
        val protectedOccurrences = HeartbeatOccurrenceStore.incompleteOccurrenceIds(context)
            ?: return@synchronized false
        val updatedOccurrences = boundedOccurrenceTombstones(
            existing = completedIds,
            newOccurrenceId = occurrenceId,
            protectedOccurrenceIds = protectedOccurrences
        )
        val editor = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_PENDING_JSON, serializePendingActions(updatedActions))
            .putString(KEY_COMPLETED_OCCURRENCE_IDS_JSON, serializeOccurrenceIds(updatedOccurrences))
        // Commit the queue and tombstone snapshots under the same persistence lock used
        // by rule/queue writes. A concurrent failed write must not restore an older tombstone
        // snapshot after this occurrence has been durably acknowledged.
        synchronized(persistenceLock) {
            val committed = pendingActionsCommitForTests?.invoke(editor) ?: editor.commit()
            if (committed) {
                confirmedPendingActionsSnapshot = updatedActions.toList()
                confirmedCompletedOccurrenceIdsSnapshot = updatedOccurrences
            } else {
                restoreConfirmedPreferenceCache(context)
            }
            committed
        }
    }

    fun approveAndSendReply(context: Context, pendingId: String): Result<String> {
        val current = loadPendingActions(context)
        if (pendingActionsStorageUnreadable) return Result.failure(IllegalStateException("Pending approvals could not be read safely; no reply was sent."))
        val match = current.firstOrNull { it.id == pendingId }
            ?: return Result.failure(IllegalArgumentException("Pending action not found."))
        val alertId = match.targetAlertId
            ?: return Result.failure(IllegalStateException("No target notification alert attached to this action."))
        val now = System.currentTimeMillis()
        if (NotificationReplyExpiryPolicy.isExpired(
                match.createdAtMillis, now, NotificationReplyExpiryPolicy.PENDING_REPLY_APPROVAL_TTL_MILLIS
            )
        ) {
            return Result.failure(IllegalStateException("This pending reply approval has expired. Review the notification again before sending."))
        }
        if (!OwnerAccessController.isOwnerSessionActive(context)) {
            return Result.failure(SecurityException("Unlock the owner session before approving a notification reply."))
        }
        val ownerSessionId = OwnerAccessController.currentOwnerSessionId(context)
        if (ownerSessionId.isBlank()) {
            return Result.failure(SecurityException("A valid owner session is required to approve a notification reply."))
        }

        // Retire the approval durably before the external reply. A process death after dispatch
        // must not resurrect the same approval and make a second send possible.
        val retired = synchronized(pendingActionsLock) {
            val latest = loadPendingActions(context)
            if (latest.none { it.id == pendingId }) {
                false
            } else {
                savePendingActions(context, latest.filterNot { it.id == pendingId })
            }
        }
        if (!retired) {
            return Result.failure(IllegalStateException("Could not durably retire this approval; no reply was sent."))
        }
        if (!OwnerAccessController.isOwnerSessionActive(context) ||
            OwnerAccessController.currentOwnerSessionId(context) != ownerSessionId
        ) {
            val restored = enqueuePendingAction(context, match)
            return Result.failure(
                SecurityException(
                    if (restored) {
                        "Owner authorization changed before dispatch. The unsent reply draft was restored to pending approvals."
                    } else {
                        "Owner authorization changed before dispatch. The reply was not sent, but its draft could not be restored; review the notification again."
                    }
                )
            )
        }
        val sendResult = TextNotificationListenerService.sendNotificationReply(
            context, alertId, match.draftReply, ownerSessionId
        )
        if (sendResult.exceptionOrNull() is NotificationReplyNotDispatchedException) {
            // The service reports this typed failure only for its pre-dispatch phase. It has not
            // consumed the one-time handle or invoked PendingIntent.send, so restoring the draft
            // cannot cause a duplicate external reply.
            val restored = enqueuePendingAction(context, match)
            if (!restored) {
                return Result.failure(
                    IllegalStateException(
                        "The reply was not sent, but its draft could not be restored to pending approvals.",
                        sendResult.exceptionOrNull()
                    )
                )
            }
        }
        return sendResult
    }

    fun toggleRuleEnabled(context: Context, ruleId: String): List<NousTriggerRule>? =
        synchronized(rulesLock) {
            val updated = loadRules(context).map { r ->
                if (r.id == ruleId) r.copy(enabled = !r.enabled) else r
            }
            if (saveRules(context, updated)) updated else null
        }

    fun dismissPendingAction(context: Context, pendingId: String): List<PendingTriggerAction>? =
        synchronized(pendingActionsLock) {
            val current = loadPendingActions(context)
            if (pendingActionsStorageUnreadable || current.none { it.id == pendingId }) {
                return@synchronized null
            }
            val updated = current.filterNot { it.id == pendingId }
            if (savePendingActions(context, updated)) updated else null
        }

    fun isConnectorWriteAction(action: PendingTriggerAction): Boolean =
        action.draftReply.startsWith("MCP_CALL:")

}
