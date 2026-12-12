package com.aetherai.app.data

import android.content.Context
import android.util.Log
import androidx.work.WorkManager
import java.util.concurrent.Executors

/**
 * Reconciles NOUS's persisted background policy with Android's durable scheduler.
 *
 * The application process is disposable: this coordinator does not start a service,
 * hold a wake lock, poll, or keep a model/network client alive. WorkManager owns the
 * lifetime of eligible scheduled work.
 */
object NousBackgroundLifecycleCoordinator {

    private const val TAG = "NousBackground"

    private val reconciliationExecutor = Executors.newSingleThreadExecutor { runnable ->
        Thread(runnable, "NOUS-background-reconcile").apply { isDaemon = true }
    }

    /**
     * Queue scheduler reconciliation off the application/UI thread. A single ordered executor
     * ensures rapid owner-policy changes are applied in order and the last policy wins.
     */
    fun reconcileAsync(context: Context, policy: DeepControlPolicy? = null) {
        val appContext = context.applicationContext
        reconciliationExecutor.execute {
            val resolvedPolicy = policy ?: NousDeepControlGuard.loadPolicy(appContext)
            reconcile(appContext, resolvedPolicy)
        }
    }

    /**
     * Idempotently bring the scheduled heartbeat into line with the latest owner policy.
     * Call on process startup and whenever the persisted deep-control policy changes.
     *
     * WorkManager may be unavailable in isolated test/application contexts where its
     * AndroidX Startup initializer is intentionally not installed. In that case NOUS
     * remains usable and the next process/policy reconciliation can retry scheduling.
     */
    fun reconcile(context: Context, policy: DeepControlPolicy = NousDeepControlGuard.loadPolicy(context)): Boolean {
        val appContext = context.applicationContext
        return try {
            WorkManager.getInstance(appContext)
            NousHeartbeatWorker.syncSchedule(appContext, policy)
            true
        } catch (error: IllegalStateException) {
            Log.w(TAG, "Background scheduler is not initialized; reconciliation deferred.")
            false
        }
    }
}
