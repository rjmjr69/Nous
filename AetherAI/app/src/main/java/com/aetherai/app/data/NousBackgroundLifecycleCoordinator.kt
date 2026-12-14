package com.aetherai.app.data

import android.content.Context
import android.util.Log
import androidx.work.WorkManager

/**
 * Reconciles NOUS's persisted background policy with Android's durable scheduler.
 *
 * The application process is disposable: this coordinator does not start a service,
 * hold a wake lock, poll, or keep a model/network client alive. WorkManager owns the
 * lifetime of eligible scheduled work.
 */
object NousBackgroundLifecycleCoordinator {

    private const val TAG = "NousBackground"
    private val policySyncLock = Any()

    // Deterministic race-test seams; null in production.
    @Volatile internal var afterStartupPolicyReadForTests: ((DeepControlPolicy) -> Unit)? = null
    @Volatile internal var schedulePolicyForTests: ((Context, DeepControlPolicy) -> Unit)? = null

    /**
     * Persist a new owner policy and reconcile WorkManager as one serialized operation.
     * Startup reconciliation uses the same lock and reads persisted policy only after
     * acquiring it, so an older startup snapshot cannot cancel newly enabled work.
     */
    fun persistPolicyAndReconcile(
        context: Context,
        policy: DeepControlPolicy,
        persist: () -> Boolean
    ): Boolean = synchronized(policySyncLock) {
        check(persist()) { "NOUS background policy could not be durably saved." }
        reconcileLocked(context, policy)
    }

    /**
     * Idempotently bring the scheduled heartbeat into line with the latest owner policy.
     * Call on process startup and whenever the persisted deep-control policy changes.
     *
     * WorkManager may be unavailable in isolated test/application contexts where its
     * AndroidX Startup initializer is intentionally not installed. In that case NOUS
     * remains usable and the next process/policy reconciliation can retry scheduling.
     */
    fun reconcile(context: Context): Boolean = synchronized(policySyncLock) {
        val latestPolicy = NousDeepControlGuard.loadPolicy(context)
        afterStartupPolicyReadForTests?.invoke(latestPolicy)
        reconcileLocked(context, latestPolicy)
    }

    private fun reconcileLocked(context: Context, policy: DeepControlPolicy): Boolean {
        val appContext = context.applicationContext
        return try {
            val testScheduler = schedulePolicyForTests
            if (testScheduler != null) {
                testScheduler(appContext, policy)
            } else {
                WorkManager.getInstance(appContext)
                NousHeartbeatWorker.syncSchedule(appContext, policy)
            }
            true
        } catch (error: IllegalStateException) {
            Log.w(TAG, "Background scheduler is not initialized; reconciliation deferred.")
            false
        }
    }
}
