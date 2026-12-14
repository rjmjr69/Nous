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

    private val reconciliationExecutor = Executors.newSingleThreadExecutor { runnable ->
        Thread(runnable, "NOUS-background-reconcile").apply { isDaemon = true }
    }

    /**
     * Queue scheduler reconciliation off the application/UI thread. A single ordered executor
     * ensures rapid owner-policy changes are applied in order and the last policy wins.
     */
    fun reconcileAsync(
        context: Context,
        policy: DeepControlPolicy? = null,
        generation: Long? = null,
        onComplete: ((Boolean) -> Unit)? = null
    ) {
        val appContext = context.applicationContext
        reconciliationExecutor.execute {
            val targetGeneration = generation ?: NousDeepControlGuard.reconciliationGeneration(appContext)
            val resolvedPolicy = policy ?: NousDeepControlGuard.loadPolicy(appContext)
            val operationSucceeded = reconcile(appContext, resolvedPolicy)
            if (operationSucceeded) {
                NousDeepControlGuard.markReconciliationComplete(appContext, targetGeneration)
            }
            val currentPolicySynchronized = operationSucceeded &&
                !NousDeepControlGuard.isReconciliationPending(appContext)
            onComplete?.let { callback ->
                Handler(Looper.getMainLooper()).post { callback(currentPolicySynchronized) }
            }
        }
    }

    /**
     * Idempotently bring the scheduled heartbeat into line with the latest owner policy.
     * The WorkManager Operation is awaited on the background executor, never the UI thread.
     * A persisted pending marker is cleared only after the scheduler confirms the operation
     * and only if no newer owner-policy generation superseded it.
     */
    fun reconcile(context: Context, policy: DeepControlPolicy = NousDeepControlGuard.loadPolicy(context)): Boolean {
        val appContext = context.applicationContext
        return try {
            WorkManager.getInstance(appContext)
            val operationState = NousHeartbeatWorker.syncSchedule(appContext, policy)
                .result.get(30, TimeUnit.SECONDS)
            if (operationState == androidx.work.Operation.State.SUCCESS) {
                true
            } else {
                Log.w(TAG, "WorkManager did not confirm the requested scheduler operation.")
                false
            }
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
