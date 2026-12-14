package com.aetherai.app.data

import android.content.Context
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicReference

@RunWith(RobolectricTestRunner::class)
class NousBackgroundLifecycleCoordinatorRaceTest {
    private fun context(): Context = ApplicationProvider.getApplicationContext()

    @After
    fun reset() {
        NousBackgroundLifecycleCoordinator.afterStartupPolicyReadForTests = null
        NousBackgroundLifecycleCoordinator.schedulePolicyForTests = null
        NousDeepControlGuard.resetPolicySnapshotForTests()
        context().getSharedPreferences("nous_deep_control_guard_v1", Context.MODE_PRIVATE)
            .edit().clear().commit()
    }

    @Test
    fun startupSnapshotCannotCancelHeartbeatEnabledByConcurrentPolicyChange() {
        val context = context()
        context.getSharedPreferences("nous_deep_control_guard_v1", Context.MODE_PRIVATE)
            .edit().clear().commit()
        NousDeepControlGuard.resetPolicySnapshotForTests()

        val startupRead = CountDownLatch(1)
        val releaseStartup = CountDownLatch(1)
        val saveStarted = CountDownLatch(1)
        val saveFinished = CountDownLatch(1)
        val enabledPolicyScheduled = CountDownLatch(1)
        val reconciliationCallback = CountDownLatch(1)
        val reconciliationResult = AtomicReference<Boolean?>(null)
        val scheduled = mutableListOf<DeepControlPolicy>()
        val failure = AtomicReference<Throwable?>(null)

        NousBackgroundLifecycleCoordinator.schedulePolicyForTests = { _, policy ->
            synchronized(scheduled) { scheduled += policy }
            if (policy.scheduledHeartbeatEnabled) enabledPolicyScheduled.countDown()
        }
        NousBackgroundLifecycleCoordinator.afterStartupPolicyReadForTests = { policy ->
            assertFalse(policy.scheduledHeartbeatEnabled)
            startupRead.countDown()
            check(releaseStartup.await(5, TimeUnit.SECONDS)) {
                "Test did not release startup reconciliation."
            }
        }

        val startup = Thread {
            runCatching { NousBackgroundLifecycleCoordinator.reconcile(context) }
                .onFailure { failure.compareAndSet(null, it) }
        }
        startup.start()
        assertTrue(
            "Startup did not reach the post-read synchronization point.",
            startupRead.await(5, TimeUnit.SECONDS)
        )

        val enabled = DeepControlPolicy(scheduledHeartbeatEnabled = true, heartbeatIntervalMinutes = 30)
        val save = Thread {
            saveStarted.countDown()
            runCatching {
                NousDeepControlGuard.savePolicy(context, enabled) { result ->
                    reconciliationResult.set(result)
                    reconciliationCallback.countDown()
                }
            }.onFailure { failure.compareAndSet(null, it) }
            saveFinished.countDown()
        }
        save.start()
        assertTrue("Policy-save thread did not start.", saveStarted.await(5, TimeUnit.SECONDS))

        // The policy writer must wait for startup's read-and-schedule critical section.
        assertFalse(
            "Policy save bypassed the startup reconciliation lock.",
            saveFinished.await(150, TimeUnit.MILLISECONDS)
        )
        releaseStartup.countDown()
        startup.join(5_000)
        save.join(5_000)

        assertFalse("Startup thread did not finish.", startup.isAlive)
        assertFalse("Policy-save thread did not finish.", save.isAlive)
        assertNull(failure.get())
        assertEquals(0L, saveFinished.count)
        assertTrue(
            "The latest enabled policy was not reconciled asynchronously.",
            enabledPolicyScheduled.await(5, TimeUnit.SECONDS)
        )
        val callbackDeadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(5)
        while (reconciliationCallback.count > 0 && System.nanoTime() < callbackDeadline) {
            shadowOf(Looper.getMainLooper()).idle()
            Thread.yield()
        }
        assertTrue("The async reconciliation callback did not complete.", reconciliationCallback.await(100, TimeUnit.MILLISECONDS))
        assertEquals(true, reconciliationResult.get())
        val applied = synchronized(scheduled) { scheduled.toList() }
        assertEquals(listOf(false, true), applied.map { it.scheduledHeartbeatEnabled })
        assertTrue(NousDeepControlGuard.loadPolicy(context).scheduledHeartbeatEnabled)
    }
}
