package com.aetherai.app.data

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.util.Log
import com.aetherai.app.SecureKeyVault
import androidx.work.Operation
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
    @Volatile internal var awaitScheduleForTests: (() -> Boolean)? = null

    private data class EnqueuedReconciliation(
        val targetGeneration: Long,
        val requestedGeneration: Long?,
        val operation: Operation?,
        val enqueueSucceeded: Boolean
    )

    /**
     * Shared serialization boundary for owner policy commits and scheduler enqueue ordering.
     * Never wait for WorkManager while holding this lock: UI policy changes and Emergency
     * Disarm must remain able to persist a newer generation while a scheduler operation runs.
     */
    internal fun <T> withPolicySyncLock(block: () -> T): T =
        synchronized(policySyncLock) { block() }

    /**
     * Global lock order for policy reads, commits and scheduler reconciliation:
     * system restore transaction -> scheduler policy -> reconciliation preferences.
     * Never acquire the restore lock while already holding policySyncLock.
     */
    internal fun <T> withPolicyStateLock(block: () -> T): T =
        SecureKeyVault.withSystemRestoreLock { withPolicySyncLock(block) }

    /**
     * Queue scheduler reconciliation off the application/UI thread. A single ordered executor
     * ensures the last committed policy is eventually applied. The policy read and WorkManager
     * enqueue are serialized with owner policy commits; the potentially slow Operation wait is
     * deliberately outside the policy lock.
     */
    fun reconcileAsync(
        context: Context,
        policy: DeepControlPolicy? = null,
        generation: Long? = null,
        onComplete: ((Boolean) -> Unit)? = null
    ) {
        val appContext = context.applicationContext
        reconciliationExecutor.execute {
            val (completed, synchronizedResult) = try {
                val queued = withPolicyStateLock {
                    // Never enqueue from a fail-closed policy snapshot while a restore journal
                    // is unresolved. Keep the durable generation/pending marker for a later retry.
                    if (SecureKeyVault.hasUnresolvedSystemRestoreRollback(appContext)) {
                        return@withPolicyStateLock EnqueuedReconciliation(
                            targetGeneration = -1L,
                            requestedGeneration = generation,
                            operation = null,
                            enqueueSucceeded = false
                        )
                    }
                    val currentGeneration = NousDeepControlGuard.reconciliationGeneration(appContext)
                    val requestIsCurrent = generation == null || generation == currentGeneration
                    val mustReadLatest = policy == null || !requestIsCurrent
                    val resolvedPolicy = if (mustReadLatest) {
                        NousDeepControlGuard.loadPolicy(appContext).also {
                            afterStartupPolicyReadForTests?.invoke(it)
                        }
                    } else {
                        checkNotNull(policy)
                    }
                    val enqueueAttempt = runCatching { enqueueLocked(appContext, resolvedPolicy) }
                    enqueueAttempt.exceptionOrNull()?.let { error ->
                        Log.w(TAG, "Background scheduler operation could not be enqueued; durable retry remains pending.", error)
                    }
                    EnqueuedReconciliation(
                        targetGeneration = currentGeneration,
                        requestedGeneration = generation,
                        operation = enqueueAttempt.getOrNull(),
                        enqueueSucceeded = enqueueAttempt.isSuccess
                    )
                }

                val operationSucceeded = queued.enqueueSucceeded && awaitEnqueuedOperation(queued.operation)
                val result = withPolicyStateLock {
                    // A restore may begin while WorkManager is running. Do not clear the
                    // scheduler handoff marker or report success until rollback is resolved.
                    if (SecureKeyVault.hasUnresolvedSystemRestoreRollback(appContext)) {
                        return@withPolicyStateLock false
                    }
                    val currentGeneration = NousDeepControlGuard.reconciliationGeneration(appContext)
                    // A newer owner commit supersedes this operation. Leave its durable pending
                    // marker untouched; the newer queued request will reconcile and complete it.
                    val stillTargetGeneration = currentGeneration == queued.targetGeneration
                    val completionCommitted = operationSucceeded && stillTargetGeneration &&
                        NousDeepControlGuard.markReconciliationComplete(appContext, queued.targetGeneration)
                    completionCommitted &&
                        !NousDeepControlGuard.isReconciliationPending(appContext) &&
                        NousDeepControlGuard.reconciliationGeneration(appContext) == queued.targetGeneration
                }
                queued to result
            } catch (error: Exception) {
                Log.w(TAG, "Background scheduler reconciliation failed; durable retry remains pending.", error)
                null to false
            }

            val callback = onComplete
            if (completed != null && callback != null &&
                (completed.requestedGeneration == null ||
                    completed.requestedGeneration == completed.targetGeneration)
            ) {
                Handler(Looper.getMainLooper()).post {
                    // A generation can become obsolete after Operation completion but before
                    // this main-thread callback runs. Never acknowledge a superseded request.
                    // This read-only generation check does not inspect restore-owned state;
                    // keep the main-thread callback off the potentially long restore lock.
                    val stillCurrent = withPolicySyncLock {
                        NousDeepControlGuard.reconciliationGeneration(appContext) == completed.targetGeneration
                    }
                    if (stillCurrent) callback(synchronizedResult)
                }
            }
        }
    }

    /**
     * Synchronous reconciliation is retained for deterministic host/Robolectric tests and
     * controlled callers. Application startup and UI policy changes must use reconcileAsync.
     * Enqueue ordering is protected by the policy lock; Operation completion is awaited outside it.
     */
    fun reconcile(context: Context, policy: DeepControlPolicy? = null): Boolean {
        val appContext = context.applicationContext
        val enqueued = try {
            withPolicyStateLock {
                if (SecureKeyVault.hasUnresolvedSystemRestoreRollback(appContext)) {
                    return@withPolicyStateLock EnqueuedReconciliation(
                        targetGeneration = -1L,
                        requestedGeneration = null,
                        operation = null,
                        enqueueSucceeded = false
                    )
                }
                val currentGeneration = NousDeepControlGuard.reconciliationGeneration(appContext)
                val resolvedPolicy = (policy ?: NousDeepControlGuard.loadPolicy(appContext)).also {
                    if (policy == null) afterStartupPolicyReadForTests?.invoke(it)
                }
                EnqueuedReconciliation(
                    targetGeneration = currentGeneration,
                    requestedGeneration = null,
                    operation = enqueueLocked(appContext, resolvedPolicy),
                    enqueueSucceeded = true
                )
            }
        } catch (error: Exception) {
            Log.w(TAG, "Background scheduler policy could not be enqueued; durable retry remains pending.", error)
            return false
        }
        val operationSucceeded = awaitEnqueuedOperation(enqueued.operation)
        return withPolicyStateLock {
            if (SecureKeyVault.hasUnresolvedSystemRestoreRollback(appContext)) return@withPolicyStateLock false
            val stillCurrent = NousDeepControlGuard.reconciliationGeneration(appContext) == enqueued.targetGeneration
            val completionCommitted = operationSucceeded && stillCurrent &&
                NousDeepControlGuard.markReconciliationComplete(appContext, enqueued.targetGeneration)
            completionCommitted &&
                !NousDeepControlGuard.isReconciliationPending(appContext) &&
                NousDeepControlGuard.reconciliationGeneration(appContext) == enqueued.targetGeneration
        }
    }

    /** Called only while policySyncLock is held; this function enqueues but never waits. */
    private fun enqueueLocked(context: Context, policy: DeepControlPolicy): Operation? {
        val testScheduler = schedulePolicyForTests
        if (testScheduler != null) {
            testScheduler(context, policy)
            return null
        }
        WorkManager.getInstance(context)
        return NousHeartbeatWorker.syncSchedule(context, policy)
    }

    /** Wait for the durable WorkManager operation only after releasing policySyncLock. */
    private fun awaitEnqueuedOperation(operation: Operation?): Boolean {
        return try {
            val testAwait = awaitScheduleForTests
            if (testAwait != null) {
                testAwait()
            } else {
                operation?.result?.get(30, TimeUnit.SECONDS)
                true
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
