package com.aetherai.app.data

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.util.Log
import androidx.work.WorkManager
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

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

    private val reconciliationExecutor = Executors.newSingleThreadExecutor { runnable ->
        Thread(runnable, "NOUS-background-reconcile").apply { isDaemon = true }
    }

    // Deterministic race-test seams; null in production.
    @Volatile internal var afterStartupPolicyReadForTests: ((DeepControlPolicy) -> Unit)? = null
    @Volatile internal var schedulePolicyForTests: ((Context, DeepControlPolicy) -> Unit)? = null

    /**
     * Shared serialization boundary for owner policy commits and startup scheduler reads.
     * DeepControlGuard acquires this lock before its own preference lock, preserving one
     * lock order across policy writes, startup reconciliation and generation completion.
     */
    internal fun <T> withPolicySyncLock(block: () -> T): T =
        synchronized(policySyncLock) { block() }

    /**
     * Queue scheduler reconciliation off the application/UI thread. A single ordered executor
     * ensures rapid owner-policy changes are applied in order and the last policy wins.
     * A stale queued snapshot is replaced with the latest durable policy before scheduling.
     */
    fun reconcileAsync(
        context: Context,
        policy: DeepControlPolicy? = null,
        generation: Long? = null,
        onComplete: ((Boolean) -> Unit)? = null
    ) {
        val appContext = context.applicationContext
        reconciliationExecutor.execute {
            val synchronizedResult = try {
                withPolicySyncLock {
                    val currentGeneration = NousDeepControlGuard.reconciliationGeneration(appContext)
                    // Capture the generation while holding the shared lock; completion can never
                    // clear a marker written by a newer owner-policy transaction.
                    val targetGeneration = currentGeneration
                    val staleRequest = generation != null && generation != currentGeneration
                    val mustReadLatest = policy == null || staleRequest
                    val resolvedPolicy = if (mustReadLatest) {
                        NousDeepControlGuard.loadPolicy(appContext).also {
                            afterStartupPolicyReadForTests?.invoke(it)
                        }
                    } else {
                        checkNotNull(policy)
                    }
                    val operationSucceeded = reconcileLocked(appContext, resolvedPolicy)
                    val completionCommitted = operationSucceeded &&
                        NousDeepControlGuard.markReconciliationComplete(appContext, targetGeneration)
                    completionCommitted &&
                        !NousDeepControlGuard.isReconciliationPending(appContext) &&
                        NousDeepControlGuard.reconciliationGeneration(appContext) == targetGeneration
                }
            } catch (error: Exception) {
                Log.w(TAG, "Background scheduler reconciliation failed before completion could be recorded.", error)
                false
            }
            onComplete?.let { callback ->
                Handler(Looper.getMainLooper()).post { callback(synchronizedResult) }
            }
        }
    }

    /**
     * Synchronous reconciliation is retained for deterministic host/Robolectric tests and
     * controlled callers. Application startup and UI policy changes must use reconcileAsync.
     * The policy read occurs inside the same lock as owner policy persistence.
     */
    fun reconcile(context: Context, policy: DeepControlPolicy? = null): Boolean =
        withPolicySyncLock {
            val resolvedPolicy = (policy ?: NousDeepControlGuard.loadPolicy(context)).also {
                if (policy == null) afterStartupPolicyReadForTests?.invoke(it)
            }
            reconcileLocked(context.applicationContext, resolvedPolicy)
        }

    private fun reconcileLocked(context: Context, policy: DeepControlPolicy): Boolean {
        val appContext = context.applicationContext
        return try {
            val testScheduler = schedulePolicyForTests
            if (testScheduler != null) {
                testScheduler(appContext, policy)
            } else {
                WorkManager.getInstance(appContext)
                // getResult() resolves only with Operation.State.SUCCESS; failures throw.
                NousHeartbeatWorker.syncSchedule(appContext, policy)
                    .result.get(30, TimeUnit.SECONDS)
            }
            true
        } catch (error: InterruptedException) {
            Thread.currentThread().interrupt()
            Log.w(TAG, "Background scheduler reconciliation was interrupted; durable retry remains pending.")
            false
        } catch (error: Exception) {
            Log.w(TAG, "Background scheduler reconciliation did not complete; durable retry remains pending (${error.javaClass.simpleName}).")
            false
        }
    }
}
