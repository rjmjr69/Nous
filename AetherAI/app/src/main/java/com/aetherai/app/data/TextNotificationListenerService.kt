package com.aetherai.app.data

/** A reply approval was retired, but the external notification action was not dispatched. */
internal class NotificationReplyNotDispatchedException(
    message: String,
    cause: Throwable
) : Exception(message, cause)


import android.app.Notification
import android.app.PendingIntent
import android.app.RemoteInput
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import java.util.concurrent.CopyOnWriteArrayList

data class CapturedTextAlert(
    val id: String,
    val packageName: String,
    val sender: String,
    val message: String,
    val postedAtMillis: Long,
    val hasDirectReply: Boolean
)

private data class ReplyActionHandle(
    val pendingIntent: PendingIntent,
    val remoteInputKey: String
)

/**
 * Listens for live messaging/SMS notifications and stores recent incoming texts
 * plus inline notification reply actions (RemoteInput) for confirmed responses.
 */
class TextNotificationListenerService : NotificationListenerService() {

    override fun onListenerConnected() {
        super.onListenerConnected()
        isConnected = true
        runCatching {
            activeNotifications?.forEach { recordNotification(it) }
        }
    }

    override fun onListenerDisconnected() {
        isConnected = false
        replyHandles.clear()
        alerts.indices.forEach { index ->
            val current = alerts[index]
            if (current.hasDirectReply) alerts[index] = current.copy(hasDirectReply = false)
        }
        super.onListenerDisconnected()
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        sbn ?: return
        recordNotification(sbn)
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
        super.onNotificationRemoved(sbn)
        sbn ?: return
        val alertId = "${sbn.packageName.orEmpty()}|${sbn.key}"
        alerts.removeAll { it.id == alertId }
        replyHandles.remove(alertId)
    }

    private fun recordNotification(sbn: StatusBarNotification) {
        val pkg = sbn.packageName.orEmpty()
        if (pkg.isBlank() || pkg == packageName) return
        val isMessagingOrMailPkg = pkg.contains("messaging", ignoreCase = true) ||
            pkg.contains("mms", ignoreCase = true) ||
            pkg.contains("sms", ignoreCase = true) ||
            pkg.contains("messages", ignoreCase = true) ||
            pkg.contains("chat", ignoreCase = true) ||
            pkg.contains("whatsapp", ignoreCase = true) ||
            pkg.contains("signal", ignoreCase = true) ||
            pkg.contains("telegram", ignoreCase = true) ||
            pkg.contains("mail", ignoreCase = true) ||
            pkg.contains("gmail", ignoreCase = true) ||
            pkg.contains("outlook", ignoreCase = true) ||
            pkg.contains("proton", ignoreCase = true) ||
            pkg.contains("yahoo", ignoreCase = true)
        if (!isMessagingOrMailPkg) return

        val extras = sbn.notification?.extras ?: Bundle()
        val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString()?.trim().orEmpty()
        val text = (extras.getCharSequence(Notification.EXTRA_BIG_TEXT)
            ?: extras.getCharSequence(Notification.EXTRA_TEXT))?.toString()?.trim().orEmpty()
        if (title.isBlank() && text.isBlank()) return

        var replyHandle: ReplyActionHandle? = null
        val actions = sbn.notification?.actions
        if (actions != null) {
            for (action in actions) {
                val inputs = action.remoteInputs
                val pi = action.actionIntent
                if (inputs != null && pi != null) {
                    val textInput = inputs.firstOrNull { input ->
                        input.resultKey?.isNotBlank() == true &&
                            (input.allowFreeFormInput || input.choices.isNullOrEmpty())
                    }
                    if (textInput != null) {
                        replyHandle = ReplyActionHandle(pendingIntent = pi, remoteInputKey = textInput.resultKey)
                        break
                    }
                }
            }
        }

        val alertId = "${pkg}|${sbn.key}"
        val alert = CapturedTextAlert(
            id = alertId,
            packageName = pkg,
            sender = title.ifBlank { "Unknown Sender" },
            message = text.ifBlank { "(Message preview unavailable)" },
            postedAtMillis = sbn.postTime.takeIf { it > 0L } ?: System.currentTimeMillis(),
            hasDirectReply = replyHandle != null
        )

        alerts.removeAll { it.id == alertId }
        alerts.add(0, alert)
        if (replyHandle != null) {
            replyHandles.put(alertId, replyHandle)
        } else {
            replyHandles.remove(alertId)
        }
        while (alerts.size > MAX_ALERTS) {
            val removed = alerts.removeAt(alerts.lastIndex)
            replyHandles.remove(removed.id)
        }
    }

    companion object {
        @Volatile
        var isConnected: Boolean = false
            private set

        private const val MAX_ALERTS = 40
        // TTL is centralized in NotificationReplyExpiryPolicy.
        private val alerts = CopyOnWriteArrayList<CapturedTextAlert>()
        private val replyHandles = NotificationReplyHandleRegistry<ReplyActionHandle>(
            maxEntries = MAX_ALERTS,
            ttlMillis = NotificationReplyExpiryPolicy.REPLY_HANDLE_TTL_MILLIS
        )

        private fun pruneExpiredAlerts() {
            val now = System.currentTimeMillis()
            val expired = alerts.filter {
                NotificationReplyExpiryPolicy.isExpired(
                    it.postedAtMillis, now, NotificationReplyExpiryPolicy.REPLY_HANDLE_TTL_MILLIS
                )
            }
            expired.forEach { alert ->
                alerts.remove(alert)
                replyHandles.remove(alert.id)
            }
        }

        fun isNotificationAccessEnabled(context: Context): Boolean {
            if (isConnected) return true
            val enabledListeners = runCatching {
                Settings.Secure.getString(context.contentResolver, "enabled_notification_listeners")
            }.getOrNull().orEmpty()
            if (enabledListeners.isBlank()) return false
            val expectedComponent = ComponentName(context, TextNotificationListenerService::class.java).flattenToString()
            return enabledListeners.split(':').any { it.equals(expectedComponent, ignoreCase = true) }
        }

        fun openNotificationAccessSettings(context: Context): Boolean {
            return runCatching {
                val intent = Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(intent)
                true
            }.getOrDefault(false)
        }

        fun recentAlerts(limit: Int = 12): List<CapturedTextAlert> {
            pruneExpiredAlerts()
            return alerts.sortedByDescending { it.postedAtMillis }.take(limit)
        }

        fun searchAlerts(query: String, limit: Int = 10): List<CapturedTextAlert> {
            pruneExpiredAlerts()
            val q = query.trim()
            if (q.isBlank()) return recentAlerts(limit)
            return alerts
                .filter {
                    it.sender.contains(q, ignoreCase = true) ||
                        it.message.contains(q, ignoreCase = true) ||
                        it.packageName.contains(q, ignoreCase = true)
                }
                .sortedByDescending { it.postedAtMillis }
                .take(limit)
        }

        fun formatAlertsSummary(limit: Int = 8): String {
            val list = recentAlerts(limit)
            if (list.isEmpty()) return "No recent message or email notifications captured yet."
            return list.mapIndexed { i, item ->
                val tag = if (item.hasDirectReply) "[direct-reply ready]" else "[read-only]"
                "${i + 1}. ${item.sender} (${item.packageName}) $tag: ${item.message} (id=${item.id})"
            }.joinToString("\n")
        }


        fun sendNotificationReply(
            context: Context,
            alertId: String,
            replyText: String,
            expectedOwnerSessionId: String
        ): Result<String> {
            val cleanReply = replyText.trim()
            val (appContext, handle) = runCatching {
                if (cleanReply.isBlank()) {
                    throw IllegalArgumentException("Reply text cannot be empty.")
                }
                val app = context.applicationContext
                if (expectedOwnerSessionId.isBlank() || !OwnerAccessController.isOwnerSessionActive(app)) {
                    throw SecurityException("An active owner session is required to send a notification reply.")
                }
                if (OwnerAccessController.currentOwnerSessionId(app) != expectedOwnerSessionId) {
                    throw SecurityException("Owner session changed before notification reply approval.")
                }
                // Audit persistence is part of authorization. Any storage or policy exception
                // must be returned as a failed Result rather than escaping the service boundary.
                val (authorized, reason) = NousDeepControlGuard.authorizeAndRecord(
                    context = app,
                    capability = "SMS_REPLY",
                    target = "notification=$alertId",
                    requiresArmedSession = false
                )
                if (!authorized) {
                    throw SecurityException("Notification reply blocked by NOUS security policy: $reason")
                }
                pruneExpiredAlerts()
                if (alerts.none { it.id == alertId }) {
                    replyHandles.remove(alertId)
                    throw IllegalStateException("The target notification is no longer active.")
                }
                val oneTimeHandle = replyHandles.take(alertId)
                    ?: throw IllegalStateException("The notification reply action is expired, removed or already used.")
                app to oneTimeHandle
            }.getOrElse { error ->
                return Result.failure(
                    NotificationReplyNotDispatchedException(
                        error.message ?: "Notification reply was not dispatched.",
                        error
                    )
                )
            }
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
                "Sent notification reply: \"$cleanReply\""
            }
        }
    }
}
