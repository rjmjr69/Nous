package com.aetherai.app.data

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.Operation
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import java.util.concurrent.TimeUnit

class NousHeartbeatWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        val policy = NousDeepControlGuard.loadPolicy(applicationContext)
        if (!policy.scheduledHeartbeatEnabled) {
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
        val rules = NousTriggerEngine.loadRules(applicationContext)
            .filter { it.enabled && it.triggerType.equals("schedule", ignoreCase = true) }

        if (rules.isEmpty()) {
            NousDeepControlGuard.recordAudit(
                applicationContext,
                "HEARTBEAT_CRON",
                "Scheduled check ran (no enabled schedule rules)",
                "SKIPPED"
            )
            return Result.success()
        }

        // Recheck immediately before reading private notification previews.
        if (HeartbeatOwnerSessionPolicy.shouldSkip(
                OwnerAccessController.isOwnerSessionActive(applicationContext)
            )
        ) {
            NousDeepControlGuard.recordAudit(
                applicationContext,
                "HEARTBEAT_CRON",
                "Scheduled check skipped because the owner session expired before notification access",
                "SKIPPED"
            )
            return Result.success()
        }

        val recentAlerts = TextNotificationListenerService.recentAlerts(5)
        val alertDigest = if (recentAlerts.isEmpty()) {
            "No unread captured notifications."
        } else {
            recentAlerts.joinToString(" | ") { "${it.sender}: ${it.message.take(60)}" }
        }
        val intervalMillis = policy.heartbeatIntervalMinutes.coerceIn(15, 720).toLong() * 60_000L
        val intervalBucket = System.currentTimeMillis() / intervalMillis

        for (rule in rules) {
            // Do not persist private notification context after the owner session expires.
            if (HeartbeatOwnerSessionPolicy.shouldSkip(
                    OwnerAccessController.isOwnerSessionActive(applicationContext)
                )
            ) {
                NousDeepControlGuard.recordAudit(
                    applicationContext,
                    "HEARTBEAT_CRON",
                    "Scheduled check stopped because the owner session expired",
                    "SKIPPED"
                )
                return Result.success()
            }
            val draft = buildString {
                append(rule.promptOrReplyTemplate.ifBlank { "Scheduled NOUS check-in" })
                append("\nContext: ")
                append(alertDigest)
            }
            val persisted = NousTriggerEngine.enqueuePendingAction(
                context = applicationContext,
                action = PendingTriggerAction(
                    id = "sched_" + rule.id + "_" + intervalBucket,
                    ruleName = "Scheduled: " + rule.name,
                    summary = "Cron heartbeat triggered (" + policy.heartbeatIntervalMinutes + "m interval)",
                    draftReply = draft
                )
            )
            if (!persisted) {
                NousDeepControlGuard.recordAudit(
                    applicationContext,
                    "HEARTBEAT_CRON",
                    "Approval draft could not be durably persisted",
                    "SAVE_FAILED"
                )
                return Result.retry()
            }
            NousDeepControlGuard.recordAudit(
                applicationContext,
                "HEARTBEAT_CRON",
                "Queued approval draft for a scheduled rule",
                "QUEUED_FOR_APPROVAL"
            )
        }
        return Result.success()
    }

    companion object {
        private const val UNIQUE_WORK_NAME = "nous_scheduled_heartbeat_v1"

        fun syncSchedule(context: Context, policy: DeepControlPolicy): Operation {
            val wm = WorkManager.getInstance(context)
            if (!policy.scheduledHeartbeatEnabled) {
                return wm.cancelUniqueWork(UNIQUE_WORK_NAME)
            }
            val interval = policy.heartbeatIntervalMinutes.coerceIn(15, 720).toLong()
            val req = PeriodicWorkRequestBuilder<NousHeartbeatWorker>(interval, TimeUnit.MINUTES)
                .build()
            return wm.enqueueUniquePeriodicWork(
                UNIQUE_WORK_NAME,
                ExistingPeriodicWorkPolicy.UPDATE,
                req
            )
        }

        fun runImmediateCheck(context: Context) {
            val req = OneTimeWorkRequestBuilder<NousHeartbeatWorker>().build()
            WorkManager.getInstance(context).enqueue(req)
        }
    }
}


internal object HeartbeatOwnerSessionPolicy {
    fun shouldSkip(ownerSessionActive: Boolean): Boolean = !ownerSessionActive
}
