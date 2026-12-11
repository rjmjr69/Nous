package com.aetherai.app.agent

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.Bundle
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.Message
import android.os.Messenger
import android.os.ParcelFileDescriptor
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.util.UUID
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicReference

@RunWith(AndroidJUnit4::class)
class AgentProcessDeathRecoveryTest {
    @Test
    fun forceStoppedAppProcessReopensEncryptedJournalAndBlocksConsequentialReplay() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val context = instrumentation.targetContext
        val runId = UUID.randomUUID().toString()

        var firstConnection: ServiceConnection? = null
        var secondConnection: ServiceConnection? = null
        var secondMessenger: Messenger? = null

        try {
            val first = bind(context)
            firstConnection = first.connection
            val initial = send(first.messenger, AgentCrashProbeService.ACTION_FIRST_DISPATCH, runId)
            assertEquals("SUCCEEDED", initial.getString("status"))
            assertEquals("DISPATCH_STARTED", initial.getString("state"))
            assertEquals(1, initial.getInt("handler_count"))
            assertEquals(1, initial.getInt("review_count"))

            // Wait for the actual app service process to die. The instrumentation APK remains
            // separate, so the test can observe the abrupt package force-stop and then restart it.
            val processDeath = CountDownLatch(1)
            first.messenger.binder.linkToDeath({ processDeath.countDown() }, 0)
            val command = instrumentation.uiAutomation.executeShellCommand("am force-stop ${context.packageName}")
            ParcelFileDescriptor.AutoCloseInputStream(command).bufferedReader().use { it.readText() }
            assertTrue("The app service process did not die after force-stop.", processDeath.await(15, TimeUnit.SECONDS))
            runCatching { context.unbindService(first.connection) }
            firstConnection = null

            // Explicitly bind again. Android starts a fresh app process and the debug service
            // reopens the same encrypted DataStore file with a newly initialized Keystore AEAD.
            val second = bind(context)
            secondConnection = second.connection
            secondMessenger = second.messenger
            val replay = send(second.messenger, AgentCrashProbeService.ACTION_REPLAY_AFTER_RESTART, runId)
            assertEquals("UNAVAILABLE", replay.getString("status"))
            assertEquals("DISPATCH_STARTED", replay.getString("state"))
            assertEquals(1, replay.getInt("handler_count"))
            assertEquals(1, replay.getInt("review_count"))
            assertTrue(replay.getBoolean("replay"))

            val cleaned = send(second.messenger, AgentCrashProbeService.ACTION_CLEANUP, runId)
            assertTrue(cleaned.getBoolean("cleaned"))
            runCatching { context.unbindService(second.connection) }
            secondConnection = null
        } finally {
            if (secondMessenger != null) {
                runCatching { send(secondMessenger!!, AgentCrashProbeService.ACTION_CLEANUP, runId) }
            }
            secondConnection?.let { runCatching { context.unbindService(it) } }
            firstConnection?.let { runCatching { context.unbindService(it) } }
        }
    }

    private data class BoundProbe(val messenger: Messenger, val connection: ServiceConnection)

    private fun bind(context: Context): BoundProbe {
        val connected = CountDownLatch(1)
        val remote = AtomicReference<Messenger?>()
        val connection = object : ServiceConnection {
            override fun onServiceConnected(name: ComponentName, binder: IBinder) {
                remote.set(Messenger(binder))
                connected.countDown()
            }
            override fun onServiceDisconnected(name: ComponentName) = Unit
        }
        val intent = Intent(context, AgentCrashProbeService::class.java)
        assertTrue("Could not bind to the debug-only process probe.", context.bindService(intent, connection, Context.BIND_AUTO_CREATE))
        assertTrue("Timed out waiting for the process probe.", connected.await(15, TimeUnit.SECONDS))
        return BoundProbe(assertNotNullAndGet(remote.get()), connection)
    }

    private fun send(service: Messenger, action: Int, runId: String): Bundle {
        val received = CountDownLatch(1)
        val response = AtomicReference<Bundle?>()
        val reply = Messenger(Handler(Looper.getMainLooper()) { message ->
            response.set(message.data)
            received.countDown()
            true
        })
        val message = Message.obtain(null, action).apply {
            data = Bundle().apply { putString(AgentCrashProbeService.KEY_RUN_ID, runId) }
            replyTo = reply
        }
        service.send(message)
        assertTrue("Timed out waiting for process probe action $action.", received.await(20, TimeUnit.SECONDS))
        return response.get() ?: error("Process probe returned no response.")
    }

    private fun assertNotNullAndGet(value: Messenger?): Messenger {
        assertNotNull(value)
        return value!!
    }
}
