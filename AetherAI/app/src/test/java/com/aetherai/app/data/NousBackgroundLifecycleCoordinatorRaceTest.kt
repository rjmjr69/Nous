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
        val scheduled = mutableListOf<DeepControlPolicy>()
        val failure = AtomicReference<Throwable?>(null)

        NousBackgroundLifecycleCoordinator.schedulePolicyForTests = { _, policy ->
            synchronized(scheduled) { scheduled += policy }
        }
        NousBackgroundLifecycleCoordinator.afterStartupPolicyReadForTests = { policy ->
            // This hook can also observe the later async reconciliation. Only the first
            // read is the startup snapshot whose stale scheduling must be blocked.
            if (startupRead.count > 0) {
                assertFalse(policy.scheduledHeartbeatEnabled)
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
        failure.get()?.let { error ->
            throw AssertionError(
                "Background reconciliation worker failed: ${error.javaClass.name}: ${error.message}",
                error
            )
        }
        assertTrue(saveFinished.count == 0L)
        val applied = synchronized(scheduled) { scheduled.toList() }
        // Application startup may enqueue an additional reconciliation after the
        // controlled save. Assert the state transitions, not the incidental number
        // of identical current-policy scheduling events. A stale false transition
        // after the owner enables heartbeat must still fail this test.
        val appliedTransitions = applied.map { it.scheduledHeartbeatEnabled }
            .fold(mutableListOf<Boolean>()) { transitions, enabled ->
                if (transitions.lastOrNull() != enabled) transitions += enabled
                transitions
            }
        assertEquals(listOf(false, true), appliedTransitions)
        assertTrue(NousDeepControlGuard.loadPolicy(context).scheduledHeartbeatEnabled)
    }
}
