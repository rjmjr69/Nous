package com.aetherai.app.data

import android.content.Context

/**
 * Reconciles NOUS's persisted background policy with Android's durable scheduler.
 *
 * The application process is disposable: this coordinator does not start a service,
 * hold a wake lock, poll, or keep a model/network client alive. WorkManager owns the
 * lifetime of eligible scheduled work.
 */
object NousBackgroundLifecycleCoordinator {

    /**
     * Idempotently bring the scheduled heartbeat into line with the latest owner policy.
     * Call on process startup and whenever the persisted deep-control policy changes.
     */
    fun reconcile(context: Context, policy: DeepControlPolicy = NousDeepControlGuard.loadPolicy(context)) {
        val appContext = context.applicationContext
        NousHeartbeatWorker.syncSchedule(appContext, policy)
    }
}
