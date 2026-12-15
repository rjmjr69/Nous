package com.aetherai.app.data

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicReference

@RunWith(RobolectricTestRunner::class)
class NousBackgroundLifecycleCoordinatorRaceTest {
    private fun context(): Context = ApplicationProvider.getApplicationContext()

    @After
    fun reset() {
        NousBackgroundLifecycleCoordinator.afterStartupPolicyReadForTests = null
        NousBackgroundLifecycleCoordinator.schedulePolicyForTests = null
        context().getSharedPreferences("nous_deep_control_guard_v1", Context.MODE_PRIVATE)
            .edit().clear().commit()
    }

    @Test
    fun startupSnapshotCannotCancelHeartbeatEnabledByConcurrentPolicyChange() {
        val context = context()
        context.getSharedPreferences("nous_deep_control_guard_v1", Context.MODE_PRIVATE)
            .edit().clear().commit()

        val startupRead = CountDownLatch(1)
        val releaseStartup = CountDownLatch(1)
        val saveFinished = CountDownLatch(1)
        val enabledPolicyScheduled = CountDownLatch(1)
        val scheduled = mutableListOf<DeepControlPolicy>()
        val recordSchedule = AtomicBoolean(false)
        val failure = AtomicReference<Throwable?>(null)

        NousBackgroundLifecycleCoordinator.schedulePolicyForTests = { _, policy ->
            if (recordSchedule.get()) {
                synchronized(scheduled) { scheduled += policy }
                if (policy.scheduledHeartbeatEnabled) enabledPolicyScheduled.countDown()
            }
        }
        NousBackgroundLifecycleCoordinator.afterStartupPolicyReadForTests = { policy ->
            // This hook can also observe the later async reconciliation. Only the first
            // read is the startup snapshot whose stale scheduling must be blocked.
            if (startupRead.count > 0) {
                assertFalse(policy.scheduledHeartbeatEnabled)
                recordSchedule.set(true)
                startupRead.countDown()
                check(releaseStartup.await(5, TimeUnit.SECONDS)) {
                    "Test did not release startup reconciliation."
                }
            }
        }

        val startup = Thread {
            runCatching { NousBackgroundLifecycleCoordinator.reconcile(context) }
                .onFailure { failure.compareAndSet(null, it) }
        }
        startup.start()
        assertTrue("Startup did not reach the post-read synchronization point.", startupRead.await(5, TimeUnit.SECONDS))

        val enabled = DeepControlPolicy(scheduledHeartbeatEnabled = true, heartbeatIntervalMinutes = 30)
        val save = Thread {
            runCatching { NousDeepControlGuard.savePolicy(context, enabled) }
                .onFailure { failure.compareAndSet(null, it) }
            saveFinished.countDown()
        }
        save.start()

        // The policy writer must wait for startup's read-and-schedule critical section.
        assertFalse("Policy save bypassed the startup reconciliation lock.", saveFinished.await(150, TimeUnit.MILLISECONDS))
        releaseStartup.countDown()
        startup.join(5_000)
        save.join(5_000)

        assertFalse("Startup thread did not finish.", startup.isAlive)
        assertFalse("Policy-save thread did not finish.", save.isAlive)
        assertTrue(
            "The asynchronous reconciliation never scheduled the owner-enabled policy.",
            enabledPolicyScheduled.await(5, TimeUnit.SECONDS)
        )
        failure.get()?.let { error ->
            throw AssertionError(
                "Background reconciliation worker failed: ${error.javaClass.name}: ${error.message}",
                error
            )
        }
        assertTrue(saveFinished.count == 0L)
        val applied = synchronized(scheduled) { scheduled.toList() }
        val appliedStates = applied.map { it.scheduledHeartbeatEnabled }
        assertEquals("Startup must apply the disabled snapshot first.", false, appliedStates.firstOrNull())
        val firstEnabledIndex = appliedStates.indexOf(true)
        assertTrue("The owner-enabled policy was never scheduled: $appliedStates", firstEnabledIndex > 0)
        assertTrue(
            "A stale disabled snapshot was applied after the owner enabled the heartbeat: $appliedStates",
            appliedStates.drop(firstEnabledIndex).all { it }
        )
        assertTrue(NousDeepControlGuard.loadPolicy(context).scheduledHeartbeatEnabled)
    }
}
