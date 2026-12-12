package com.aetherai.app

import android.app.Application
import com.aetherai.app.data.NousBackgroundLifecycleCoordinator

/**
 * Minimal process entry point. No resident agent loop is started here.
 * Durable background work is reconciled with Android's scheduler and then the
 * process is free to become idle or be reclaimed by the operating system.
 */
class NousApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        NousBackgroundLifecycleCoordinator.reconcileAsync(this)
    }
}
