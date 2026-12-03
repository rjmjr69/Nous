#!/usr/bin/env python3
"""Build217: owner-session-bound notification replies and locked-heartbeat privacy."""
from __future__ import annotations

import sys
from pathlib import Path

if len(sys.argv) != 2:
    raise SystemExit("Usage: patch_build217.py <AetherAI project directory>")

root = Path(sys.argv[1]).resolve()
app = root / "app"
notification = app / "src/main/java/com/aetherai/app/data/TextNotificationListenerService.kt"
heartbeat = app / "src/main/java/com/aetherai/app/data/NousHeartbeatWorker.kt"
trigger = app / "src/main/java/com/aetherai/app/data/NousTriggerEngine.kt"
gradle = app / "build.gradle.kts"
registry = app / "src/main/java/com/aetherai/app/data/NotificationReplyHandleRegistry.kt"
registry_test = app / "src/test/java/com/aetherai/app/data/NotificationReplyHandleRegistryTest.kt"
heartbeat_test = app / "src/test/java/com/aetherai/app/data/HeartbeatOwnerSessionPolicyTest.kt"

required = [notification, heartbeat, trigger, gradle]
missing = [str(p) for p in required if not p.is_file()]
if missing:
    raise SystemExit("Build217 expected files are missing:\n" + "\n".join(missing))


def replace_once(source: str, old: str, new: str, label: str) -> str:
    # Check the completed replacement first because some new blocks intentionally
    # retain the old anchor as a prefix (for example onNotificationPosted).
    if new in source:
        return source
    if old in source:
        return source.replace(old, new, 1)
    raise SystemExit(f"Build217 could not find {label}.")


# A small synchronized registry provides bounded capacity, expiry and one-shot take().
registry_source = '''package com.aetherai.app.data

/**
 * Bounded, expiring, one-shot registry for short-lived notification reply handles.
 * Values are process-local and are never persisted.
 */
internal class NotificationReplyHandleRegistry<T>(
    private val maxEntries: Int,
    private val ttlMillis: Long,
    private val clock: () -> Long = System::currentTimeMillis
) {
    private data class Entry<T>(val value: T, val createdAtMillis: Long)

    private val entries = LinkedHashMap<String, Entry<T>>()

    init {
        require(maxEntries > 0)
        require(ttlMillis > 0L)
    }

    @Synchronized
    fun put(key: String, value: T) {
        require(key.isNotBlank())
        pruneExpired()
        entries.remove(key)
        entries[key] = Entry(value, clock())
        while (entries.size > maxEntries) {
            val oldestKey = entries.keys.firstOrNull() ?: break
            entries.remove(oldestKey)
        }
    }

    @Synchronized
    fun get(key: String): T? {
        pruneExpired()
        return entries[key]?.value
    }

    /** Atomically returns and removes a value so an approval cannot be replayed. */
    @Synchronized
    fun take(key: String): T? {
        pruneExpired()
        return entries.remove(key)?.value
    }

    @Synchronized
    fun remove(key: String): T? = entries.remove(key)?.value

    @Synchronized
    fun clear() {
        entries.clear()
    }

    @Synchronized
    fun size(): Int {
        pruneExpired()
        return entries.size
    }

    private fun pruneExpired() {
        val now = clock()
        val iterator = entries.entries.iterator()
        while (iterator.hasNext()) {
            val entry = iterator.next().value
            if (now - entry.createdAtMillis >= ttlMillis) iterator.remove()
        }
    }
}
'''
registry.write_text(registry_source, encoding="utf-8")

# Notification listener: remove stale handles on notification removal/disconnect and cap/expire all state.
n = notification.read_text(encoding="utf-8")
n = replace_once(
    n,
    '''    override fun onListenerDisconnected() {
        isConnected = false
        super.onListenerDisconnected()
    }''',
    '''    override fun onListenerDisconnected() {
        isConnected = false
        replyHandles.clear()
        alerts.indices.forEach { index ->
            val current = alerts[index]
            if (current.hasDirectReply) alerts[index] = current.copy(hasDirectReply = false)
        }
        super.onListenerDisconnected()
    }''',
    "notification listener disconnect cleanup"
)
n = replace_once(
    n,
    '''    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        sbn ?: return
        recordNotification(sbn)
    }''',
    '''    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        sbn ?: return
        recordNotification(sbn)
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
        super.onNotificationRemoved(sbn)
        sbn ?: return
        val alertId = "${sbn.packageName.orEmpty()}|${sbn.key}"
        alerts.removeAll { it.id == alertId }
        replyHandles.remove(alertId)
    }''',
    "notification removal callback"
)
n = replace_once(
    n,
    '''        alerts.removeAll { it.id == alertId }
        alerts.add(0, alert)
        while (alerts.size > 40) {
            alerts.removeAt(alerts.lastIndex)
        }
        if (replyHandle != null) {
            replyHandles[alertId] = replyHandle
        }''',
    '''        alerts.removeAll { it.id == alertId }
        alerts.add(0, alert)
        if (replyHandle != null) {
            replyHandles.put(alertId, replyHandle)
        } else {
            replyHandles.remove(alertId)
        }
        while (alerts.size > MAX_ALERTS) {
            val removed = alerts.removeAt(alerts.lastIndex)
            replyHandles.remove(removed.id)
        }''',
    "bounded notification and reply-handle insertion"
)
n = replace_once(
    n,
    '''        private val alerts = CopyOnWriteArrayList<CapturedTextAlert>()
        private val replyHandles = java.util.concurrent.ConcurrentHashMap<String, ReplyActionHandle>()''',
    '''        private const val MAX_ALERTS = 40
        private const val REPLY_HANDLE_TTL_MILLIS = 24L * 60L * 60L * 1000L
        private val alerts = CopyOnWriteArrayList<CapturedTextAlert>()
        private val replyHandles = NotificationReplyHandleRegistry<ReplyActionHandle>(
            maxEntries = MAX_ALERTS,
            ttlMillis = REPLY_HANDLE_TTL_MILLIS
        )

        private fun pruneExpiredAlerts() {
            val cutoff = System.currentTimeMillis() - REPLY_HANDLE_TTL_MILLIS
            val expired = alerts.filter { it.postedAtMillis < cutoff }
            expired.forEach { alert ->
                alerts.remove(alert)
                replyHandles.remove(alert.id)
            }
        }''',
    "bounded reply-handle registry declaration"
)
n = replace_once(
    n,
    '''        fun recentAlerts(limit: Int = 12): List<CapturedTextAlert> =
            alerts.sortedByDescending { it.postedAtMillis }.take(limit)''',
    '''        fun recentAlerts(limit: Int = 12): List<CapturedTextAlert> {
            pruneExpiredAlerts()
            return alerts.sortedByDescending { it.postedAtMillis }.take(limit)
        }''',
    "recent alert expiry"
)
n = replace_once(
    n,
    '''        fun searchAlerts(query: String, limit: Int = 10): List<CapturedTextAlert> {
            val q = query.trim()''',
    '''        fun searchAlerts(query: String, limit: Int = 10): List<CapturedTextAlert> {
            pruneExpiredAlerts()
            val q = query.trim()''',
    "search alert expiry"
)
old_send = '''        fun sendNotificationReply(alertId: String, replyText: String): Result<String> {
            val cleanReply = replyText.trim()
            if (cleanReply.isBlank()) {
                return Result.failure(IllegalArgumentException("Reply text cannot be empty."))
            }
            val handle = replyHandles[alertId]
                ?: return Result.failure(IllegalStateException("No active notification reply action found for this message."))
            return runCatching {
                val fillIntent = Intent().addFlags(Intent.FLAG_RECEIVER_FOREGROUND)
                val remoteInput = RemoteInput.Builder(handle.remoteInputKey).build()
                val bundle = Bundle().apply {
                    putCharSequence(handle.remoteInputKey, cleanReply)
                }
                RemoteInput.addResultsToIntent(arrayOf(remoteInput), fillIntent, bundle)
                handle.pendingIntent.send(null, 0, fillIntent)
                "Sent notification reply: \\"$cleanReply\\""
            }
        }'''
new_send = '''        fun sendNotificationReply(
            context: Context,
            alertId: String,
            replyText: String,
            expectedOwnerSessionId: String
        ): Result<String> {
            val cleanReply = replyText.trim()
            if (cleanReply.isBlank()) {
                return Result.failure(IllegalArgumentException("Reply text cannot be empty."))
            }
            val appContext = context.applicationContext
            if (expectedOwnerSessionId.isBlank() || !OwnerAccessController.isOwnerSessionActive(appContext)) {
                return Result.failure(SecurityException("An active owner session is required to send a notification reply."))
            }
            if (OwnerAccessController.currentOwnerSessionId(appContext) != expectedOwnerSessionId) {
                return Result.failure(SecurityException("Owner session changed before notification reply approval."))
            }
            pruneExpiredAlerts()
            if (alerts.none { it.id == alertId }) {
                replyHandles.remove(alertId)
                return Result.failure(IllegalStateException("The target notification is no longer active."))
            }
            val handle = replyHandles.take(alertId)
                ?: return Result.failure(IllegalStateException("The notification reply action is expired, removed or already used."))
            return runCatching {
                // Recheck at the final external-write boundary; the handle is already consumed.
                if (!OwnerAccessController.isOwnerSessionActive(appContext) ||
                    OwnerAccessController.currentOwnerSessionId(appContext) != expectedOwnerSessionId
                ) {
                    throw SecurityException("Owner session changed immediately before notification reply.")
                }
                val fillIntent = Intent().addFlags(Intent.FLAG_RECEIVER_FOREGROUND)
                val remoteInput = RemoteInput.Builder(handle.remoteInputKey).build()
                val bundle = Bundle().apply {
                    putCharSequence(handle.remoteInputKey, cleanReply)
                }
                RemoteInput.addResultsToIntent(arrayOf(remoteInput), fillIntent, bundle)
                handle.pendingIntent.send(appContext, 0, fillIntent)
                val alertIndex = alerts.indexOfFirst { it.id == alertId }
                if (alertIndex >= 0) alerts[alertIndex] = alerts[alertIndex].copy(hasDirectReply = false)
                "Sent notification reply: \\"$cleanReply\\""
            }
        }'''
n = replace_once(n, old_send, new_send, "owner-session-bound one-shot notification send")
notification.write_text(n, encoding="utf-8")

# Trigger approval is now bound to the exact active owner session and a short-lived pending draft.
t = trigger.read_text(encoding="utf-8")
old_approve = '''        val alertId = match.targetAlertId
            ?: return Result.failure(IllegalStateException("No target notification alert attached to this action."))
        val sendResult = TextNotificationListenerService.sendNotificationReply(alertId, match.draftReply)'''
new_approve = '''        val alertId = match.targetAlertId
            ?: return Result.failure(IllegalStateException("No target notification alert attached to this action."))
        val now = System.currentTimeMillis()
        if (now - match.createdAtMillis > 24L * 60L * 60L * 1000L) {
            return Result.failure(IllegalStateException("This pending reply approval has expired. Review the notification again before sending."))
        }
        if (!OwnerAccessController.isOwnerSessionActive(context)) {
            return Result.failure(SecurityException("Unlock the owner session before approving a notification reply."))
        }
        val ownerSessionId = OwnerAccessController.currentOwnerSessionId(context)
        if (ownerSessionId.isBlank()) {
            return Result.failure(SecurityException("A valid owner session is required to approve a notification reply."))
        }
        val sendResult = TextNotificationListenerService.sendNotificationReply(
            context, alertId, match.draftReply, ownerSessionId
        )'''
t = replace_once(t, old_approve, new_approve, "owner-session-bound trigger approval")
trigger.write_text(t, encoding="utf-8")

# Background heartbeat must not read rules or notification previews without an active owner session.
h = heartbeat.read_text(encoding="utf-8")
anchor = '''        if (!policy.scheduledHeartbeatEnabled) {
            return Result.success()
        }
        val rules = NousTriggerEngine.loadRules(applicationContext)'''
replacement = '''        if (!policy.scheduledHeartbeatEnabled) {
            return Result.success()
        }
        if (HeartbeatOwnerSessionPolicy.shouldSkip(
                OwnerAccessController.isOwnerSessionActive(applicationContext)
            )
        ) {
            NousDeepControlGuard.recordAudit(
                applicationContext,
                "HEARTBEAT_CRON",
                "Scheduled check skipped because the owner session is inactive; private rules and notification previews were not read",
                "SKIPPED"
            )
            return Result.success()
        }
        val rules = NousTriggerEngine.loadRules(applicationContext)'''
h = replace_once(h, anchor, replacement, "heartbeat owner-session gate")
if "internal object HeartbeatOwnerSessionPolicy" not in h:
    h += '''

internal object HeartbeatOwnerSessionPolicy {
    fun shouldSkip(ownerSessionActive: Boolean): Boolean = !ownerSessionActive
}
'''
heartbeat.write_text(h, encoding="utf-8")

# Regression tests for expiry, capacity, one-shot consumption and locked-heartbeat policy.
registry_test_source = '''package com.aetherai.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class NotificationReplyHandleRegistryTest {
    @Test fun expiredHandlesAreNeverReturned() {
        var now = 100L
        val registry = NotificationReplyHandleRegistry<String>(maxEntries = 4, ttlMillis = 50L) { now }
        registry.put("alert", "reply-action")
        now = 150L
        assertNull(registry.get("alert"))
        assertEquals(0, registry.size())
    }

    @Test fun capacityEvictsOldestHandle() {
        var now = 0L
        val registry = NotificationReplyHandleRegistry<String>(maxEntries = 2, ttlMillis = 1_000L) { now++ }
        registry.put("first", "1")
        registry.put("second", "2")
        registry.put("third", "3")
        assertNull(registry.get("first"))
        assertEquals("2", registry.get("second"))
        assertEquals("3", registry.get("third"))
        assertEquals(2, registry.size())
    }

    @Test fun takeConsumesApprovalExactlyOnce() {
        val registry = NotificationReplyHandleRegistry<String>(maxEntries = 2, ttlMillis = 1_000L) { 10L }
        registry.put("alert", "reply-action")
        assertEquals("reply-action", registry.take("alert"))
        assertNull(registry.take("alert"))
        assertNull(registry.get("alert"))
    }

    @Test fun removedNotificationCannotRetainReplyHandle() {
        val registry = NotificationReplyHandleRegistry<String>(maxEntries = 2, ttlMillis = 1_000L) { 10L }
        registry.put("alert", "reply-action")
        registry.remove("alert")
        assertNull(registry.get("alert"))
    }
}
'''
registry_test.write_text(registry_test_source, encoding="utf-8")

heartbeat_test_source = '''package com.aetherai.app.data

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HeartbeatOwnerSessionPolicyTest {
    @Test fun lockedOrGuestSessionSkipsScheduledBackgroundWork() {
        assertTrue(HeartbeatOwnerSessionPolicy.shouldSkip(ownerSessionActive = false))
    }

    @Test fun activeOwnerSessionMayRunScheduledBackgroundWork() {
        assertFalse(HeartbeatOwnerSessionPolicy.shouldSkip(ownerSessionActive = true))
    }
}
'''
heartbeat_test.write_text(heartbeat_test_source, encoding="utf-8")

gradle_text = gradle.read_text(encoding="utf-8")
gradle_text = gradle_text.replace('versionName = "1.10.170"', 'versionName = "1.10.171"', 1)
gradle_text = gradle_text.replace("versionCode = 216", "versionCode = 217", 1)
if 'versionName = "1.10.171"' not in gradle_text or "versionCode = 217" not in gradle_text:
    raise SystemExit("Build217 version metadata could not be updated.")
gradle.write_text(gradle_text, encoding="utf-8")

print("Build217: bounded expiring one-shot notification handles, owner-session-bound reply approval, locked-heartbeat privacy gate, and regression tests applied.")
