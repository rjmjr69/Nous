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
import org.robolectric.Shadows
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicReference
import java.util.concurrent.atomic.AtomicInteger

class NoBackgroundStartupApplication : android.app.Application()

@RunWith(RobolectricTestRunner::class)
@Config(application = NoBackgroundStartupApplication::class)
class NousBackgroundLifecycleCoordinatorRaceTest {
    private fun context(): Context = ApplicationProvider.getApplicationContext()

    @After
    fun reset() {
        NousBackgroundLifecycleCoordinator.afterStartupPolicyReadForTests = null
        NousBackgroundLifecycleCoordinator.schedulePolicyForTests = null
        NousBackgroundLifecycleCoordinator.awaitScheduleForTests = null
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
        val recordSchedule = AtomicBoolean(false)
        val failure = AtomicReference<Throwable?>(null)

        NousBackgroundLifecycleCoordinator.schedulePolicyForTests = { _, policy ->
            if (recordSchedule.get()) synchronized(scheduled) { scheduled += policy }
            if (recordSchedule.get() && policy.scheduledHeartbeatEnabled) enabledPolicyScheduled.countDown()
        }
        NousBackgroundLifecycleCoordinator.afterStartupPolicyReadForTests = { policy ->
            // Later async reconciliation can legitimately read the enabled policy.
            // Only the first callback is the startup snapshot under test.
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
        failure.get()?.let { error ->
            throw AssertionError(
                "Background reconciliation worker failed: ${error.javaClass.name}: ${error.message}",
                error
            )
        }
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
        val appliedStates = applied.map { it.scheduledHeartbeatEnabled }
        assertEquals("Startup must enqueue the disabled snapshot first.", false, appliedStates.firstOrNull())
        val firstEnabledIndex = appliedStates.indexOf(true)
        assertTrue("The owner-enabled policy was never enqueued: $appliedStates", firstEnabledIndex > 0)
        assertTrue(
            "A stale disabled snapshot was enqueued after the owner enabled the heartbeat: $appliedStates",
            appliedStates.drop(firstEnabledIndex).all { it }
        )
        assertTrue(NousDeepControlGuard.loadPolicy(context).scheduledHeartbeatEnabled)
    }
    @Test
    fun slowWorkManagerWaitDoesNotBlockNewPolicyAndSuppressesSupersededCallback() {
        val context = context()
        val startupPolicy = DeepControlPolicy(scheduledHeartbeatEnabled = false)
        val enabledPolicy = DeepControlPolicy(scheduledHeartbeatEnabled = true, heartbeatIntervalMinutes = 30)
        val firstAwaitStarted = CountDownLatch(1)
        val releaseFirstAwait = CountDownLatch(1)
        val policyPersisted = CountDownLatch(1)
        val secondAwaitFinished = CountDownLatch(1)
        val newCallbackDelivered = CountDownLatch(1)
        val oldCallbackCount = AtomicInteger(0)
        val newCallbackResult = AtomicReference<Boolean?>(null)
        val awaitCount = AtomicInteger(0)
        val scheduled = mutableListOf<DeepControlPolicy>()

        NousBackgroundLifecycleCoordinator.schedulePolicyForTests = { _, policy ->
            synchronized(scheduled) { scheduled += policy }
        }
        NousBackgroundLifecycleCoordinator.awaitScheduleForTests = {
            when (awaitCount.incrementAndGet()) {
                1 -> {
                    firstAwaitStarted.countDown()
                    check(releaseFirstAwait.await(5, TimeUnit.SECONDS)) {
                        "Test did not release the first scheduler wait."
                    }
                }
                2 -> secondAwaitFinished.countDown()
            }
            true
        }

        val oldGeneration = requireNotNull(
            NousDeepControlGuard.persistPolicyForReconciliation(context, startupPolicy)
        )
        NousBackgroundLifecycleCoordinator.reconcileAsync(context, startupPolicy, oldGeneration) {
            oldCallbackCount.incrementAndGet()
        }
        assertTrue("First WorkManager wait did not start.", firstAwaitStarted.await(5, TimeUnit.SECONDS))

        // This durable policy write must acquire the policy lock while the first Operation is
        // still unresolved. A lock held across Operation.result.get() would make this time out.
        val persist = Thread {
            val generation = NousDeepControlGuard.persistPolicyForReconciliation(context, enabledPolicy)
            if (generation != null) {
                NousBackgroundLifecycleCoordinator.reconcileAsync(context, enabledPolicy, generation) {
                    newCallbackResult.set(it)
                    newCallbackDelivered.countDown()
                }
            }
            policyPersisted.countDown()
        }
        persist.start()
        assertTrue(
            "A slow WorkManager operation blocked the owner policy commit.",
            policyPersisted.await(1, TimeUnit.SECONDS)
        )
        releaseFirstAwait.countDown()
        persist.join(5_000)
        assertFalse("Policy writer thread did not finish.", persist.isAlive)

        assertTrue("Latest generation did not finish reconciliation.", secondAwaitFinished.await(5, TimeUnit.SECONDS))
        // The worker releases the test latch immediately before posting to the main looper.
        // Drain/poll briefly so this assertion does not race the background Handler.post.
        val callbackDeadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(2)
        while (newCallbackDelivered.count > 0 && System.nanoTime() < callbackDeadline) {
            Shadows.shadowOf(Looper.getMainLooper()).idle()
            Thread.sleep(10)
        }
        assertEquals("Latest-generation callback was not delivered.", 0L, newCallbackDelivered.count)
        assertEquals(true, newCallbackResult.get())
        assertEquals("Superseded generation callback must be suppressed.", 0, oldCallbackCount.get())
        val appliedPolicies = synchronized(scheduled) { scheduled.toList() }
            .map { it.scheduledHeartbeatEnabled }
        assertEquals("The initial disabled policy must be enqueued first.", false, appliedPolicies.first())
        assertTrue("The newer enabled policy must be enqueued after the initial policy.", appliedPolicies.size >= 2)
        assertTrue(
            "No stale disabled policy may be enqueued after the newer enabled policy.",
            appliedPolicies.drop(1).all { it }
        )
        assertTrue(NousDeepControlGuard.loadPolicy(context).scheduledHeartbeatEnabled)
    }

}
