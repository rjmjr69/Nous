package com.aetherai.app

import android.app.Application
import android.os.Process
import android.util.Log
import com.aetherai.app.data.NousBackgroundLifecycleCoordinator
import com.aetherai.app.data.NousDeepControlGuard

/**
 * Minimal process entry point. No resident agent loop is started here.
 * Recovery of an interrupted system restore must complete before the scheduler reads policy:
 * otherwise startup could enqueue a temporary policy from the interrupted restore before the
 * rollback snapshot is recovered. Durable background work is then reconciled on a short-lived,
 * background-priority thread so WorkManager initialization never blocks first Activity launch.
 */
class NousApplication : Application() {
    @Volatile internal var startupReconciliationCompleted: Boolean = false
        private set

    override fun onCreate() {
        super.onCreate()
        startupReconciliationCompleted = false
        try {
            Thread({
                runCatching {
                    Process.setThreadPriority(Process.THREAD_PRIORITY_BACKGROUND)
                }
                try {
                    val store = ConversationStore(
                        filesDir,
                        { true },
                        SecureConversationCipher(this)
                    )
                    val recoveryNotice = SecureKeyVault.recoverPendingSystemRestore(this, store)
                    if (recoveryNotice != null) {
                        Log.w(TAG, recoveryNotice)
                    }

                    if (SecureKeyVault.hasUnresolvedSystemRestoreRollback(this)) {
                        // Never schedule work from a partially restored policy. The next startup
                        // retries journal recovery before the scheduler may read confirmed policy.
                        Log.w(TAG, "System restore rollback remains unresolved; scheduler reconciliation is deferred.")
                    } else if (NousDeepControlGuard.ensureReconciliationMarkerTypes(this)) {
                        // Invalidate any policy snapshot that could have been populated during
                        // recovery and reconcile only the post-recovery durable policy.
                        NousDeepControlGuard.reloadConfirmedPolicyFromStorage(this)
                        NousBackgroundLifecycleCoordinator.reconcileAsync(this) { succeeded ->
                            startupReconciliationCompleted = succeeded
                        }
                    } else {
                        Log.w(TAG, "Scheduler marker type repair was not durable; reconciliation is deferred until a later startup.")
                    }
                } catch (error: Exception) {
                    Log.w(TAG, "Startup restore recovery or background scheduler reconciliation deferred; it will retry on next startup or policy change.", error)
                }
            }, THREAD_NAME).start()
        } catch (error: RuntimeException) {
            Log.w(TAG, "Unable to start startup recovery and scheduler reconciliation; it will retry on next startup or policy change.", error)
        }
    }

    private companion object {
        const val TAG = "NousApplication"
        const val THREAD_NAME = "nous-background-reconcile"
    }
}
