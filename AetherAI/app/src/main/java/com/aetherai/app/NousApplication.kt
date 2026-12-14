package com.aetherai.app

import android.app.Application
import android.os.Process
import android.util.Log
import com.aetherai.app.data.NousBackgroundLifecycleCoordinator

/**
 * Minimal process entry point. No resident agent loop is started here.
 * Durable background work is reconciled with Android's scheduler on a short-lived,
 * background-priority thread so WorkManager initialization never blocks first Activity
 * launch. The process remains disposable and can become idle or be reclaimed by Android.
 */
class NousApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        try {
            Thread({
                runCatching {
                    Process.setThreadPriority(Process.THREAD_PRIORITY_BACKGROUND)
                }
                try {
                    NousBackgroundLifecycleCoordinator.reconcileAsync(this)
                } catch (error: Exception) {
                    Log.w(TAG, "Background scheduler reconciliation deferred; it will retry on next startup or policy change.", error)
                }
            }, THREAD_NAME).start()
        } catch (error: RuntimeException) {
            Log.w(TAG, "Unable to start background scheduler reconciliation; it will retry on next startup or policy change.", error)
        }
    }

    private companion object {
        const val TAG = "NousApplication"
        const val THREAD_NAME = "nous-background-reconcile"
    }
}
