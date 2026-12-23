package com.aetherai.app.data

import android.content.Context
import com.google.ai.edge.litertlm.ConversationConfig
import com.google.ai.edge.litertlm.EngineConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.async
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], manifest = Config.NONE)
class LocalEngineHolderLifecycleTest {
    private lateinit var context: Context

    @Before
    fun setUp() {
        context = RuntimeEnvironment.getApplication()
    }

    @After
    fun tearDown() = runBlocking {
        LocalEngineHolder.resetForTests()
    }

    @Test
    fun unloadCancelsActiveStreamOnceAndClosesConversationBeforeEngine() = runBlocking {
        val events = CopyOnWriteArrayList<String>()
        val engine = FakeEngine("one", events)
        installEngines(engine)
        val session = LocalEngineHolder.getOrInitialize(context, "/models/one.litertlm", LocalAcceleratorMode.CPU)
        val stream = launch { session.streamReply("hello", "").collect() }
        withTimeout(5_000) { engine.conversation.started.await() }

        LocalEngineHolder.unloadAndWait("/models/one.litertlm")
        stream.join()

        assertEquals(1, engine.conversation.cancelCalls.get())
        assertEquals(listOf("one.engine.initialize", "one.conversation.close", "one.engine.close"), events)
    }

    @Test
    fun replacementWaitsForPreviousConversationAndEngineClose() = runBlocking {
        val events = CopyOnWriteArrayList<String>()
        val first = FakeEngine("first", events)
        val second = FakeEngine("second", events)
        installEngines(first, second)
        val oldSession = LocalEngineHolder.getOrInitialize(context, "/models/first.litertlm", LocalAcceleratorMode.CPU)
        val stream = launch { oldSession.streamReply("hello", "").collect() }
        withTimeout(5_000) { first.conversation.started.await() }

        LocalEngineHolder.getOrInitialize(context, "/models/second.litertlm", LocalAcceleratorMode.CPU)
        stream.join()

        assertTrue(events.indexOf("first.conversation.close") >= 0)
        assertTrue(events.indexOf("first.engine.close") >= 0)
        assertTrue(events.indexOf("second.engine.initialize") > events.indexOf("first.engine.close"))
        assertEquals("/models/second.litertlm", LocalEngineHolder.currentModelPath())
        LocalEngineHolder.unloadAndWait("/models/second.litertlm")
    }

    @Test
    fun cancellationAfterSuccessfulBlockingInitializeClosesUnpublishedEngine() = runBlocking {
        val events = CopyOnWriteArrayList<String>()
        val engine = FakeEngine("cancelled-successful-init", events)
        val entered = CompletableDeferred<Unit>()
        val release = CountDownLatch(1)
        engine.initializeAction = {
            entered.complete(Unit)
            check(release.await(5, TimeUnit.SECONDS))
            events += "cancelled-successful-init.initialize-returned"
        }
        LocalEngineHolder.nativeEngineFactory = LocalEngineNativeEngineFactory { engine }

        val caller = async {
            LocalEngineHolder.getOrInitialize(context, "/models/cancelled-success.litertlm", LocalAcceleratorMode.CPU)
        }
        withTimeout(5_000) { entered.await() }
        caller.cancel()
        release.countDown()
        val failure = runCatching { caller.await() }.exceptionOrNull()

        assertTrue(failure is CancellationException)
        assertEquals(1, engine.closeCalls.get())
        assertNull(LocalEngineHolder.currentModelPath())
        assertEquals(0, engine.createConversationCalls.get())
    }

    @Test
    fun cancellationDuringFailedBlockingInitializeDoesNotTryAnotherBackendOrCloseEngine() = runBlocking {
        val events = CopyOnWriteArrayList<String>()
        val engine = FakeEngine("cancelled-init", events)
        val entered = CompletableDeferred<Unit>()
        val release = CountDownLatch(1)
        engine.initializeAction = {
            entered.complete(Unit)
            check(release.await(5, TimeUnit.SECONDS))
            throw IllegalStateException("initialize failed after cancellation")
        }
        val created = AtomicInteger()
        LocalEngineHolder.nativeEngineFactory = LocalEngineNativeEngineFactory {
            created.incrementAndGet()
            engine
        }

        val caller = async {
            LocalEngineHolder.getOrInitialize(context, "/models/cancelled.litertlm", LocalAcceleratorMode.CPU)
        }
        withTimeout(5_000) { entered.await() }
        caller.cancel()
        release.countDown()
        val failure = runCatching { caller.await() }.exceptionOrNull()

        assertTrue(failure is CancellationException)
        assertEquals(1, created.get())
        assertEquals(0, engine.closeCalls.get())
    }

    @Test
    fun failedNativeCancelPoisonsSessionAndRetainsBothNativeHandles() = runBlocking {
        val events = CopyOnWriteArrayList<String>()
        val engine = FakeEngine("cancel-failure", events)
        engine.conversation.cancelFailure = IllegalStateException("native cancel failed")
        installEngines(engine)
        val session = LocalEngineHolder.getOrInitialize(context, "/models/cancel-failure.litertlm", LocalAcceleratorMode.CPU)
        val stream = launch { session.streamReply("hello", "").collect() }
        withTimeout(5_000) { engine.conversation.started.await() }

        val unloadFailure = runCatching {
            LocalEngineHolder.unloadAndWait("/models/cancel-failure.litertlm")
        }.exceptionOrNull()
        stream.cancelAndJoin()

        assertTrue(unloadFailure != null)
        assertEquals(1, engine.conversation.cancelCalls.get())
        assertEquals(0, engine.conversation.closeCalls.get())
        assertEquals(0, engine.closeCalls.get())
    }

    @Test
    fun failedConversationClosePoisonsSessionAndPreventsEngineClose() = runBlocking {
        val events = CopyOnWriteArrayList<String>()
        val engine = FakeEngine("conversation-close-failure", events)
        engine.conversation.release.complete(Unit)
        engine.conversation.closeFailure = IllegalStateException("conversation close failed")
        installEngines(engine)
        val session = LocalEngineHolder.getOrInitialize(context, "/models/conversation-close-failure.litertlm", LocalAcceleratorMode.CPU)

        session.streamReply("hello", "").collect()
        val unloadFailure = runCatching {
            LocalEngineHolder.unloadAndWait("/models/conversation-close-failure.litertlm")
        }.exceptionOrNull()

        assertTrue(unloadFailure != null)
        assertEquals(1, engine.conversation.closeCalls.get())
        assertEquals(0, engine.closeCalls.get())
    }

    @Test
    fun failedEngineCloseIsNotReportedAsSuccessfulUnload() = runBlocking {
        val events = CopyOnWriteArrayList<String>()
        val engine = FakeEngine("engine-close-failure", events)
        engine.closeFailure = IllegalStateException("engine close failed")
        installEngines(engine)
        LocalEngineHolder.getOrInitialize(context, "/models/engine-close-failure.litertlm", LocalAcceleratorMode.CPU)

        val unloadFailure = runCatching {
            LocalEngineHolder.unloadAndWait("/models/engine-close-failure.litertlm")
        }.exceptionOrNull()

        assertTrue(unloadFailure != null)
        assertEquals(1, engine.closeCalls.get())
    }

    @Test
    fun collectionAfterUnloadCannotUseStaleNativeSession() = runBlocking {
        val events = CopyOnWriteArrayList<String>()
        val engine = FakeEngine("stale", events)
        installEngines(engine)
        val session = LocalEngineHolder.getOrInitialize(context, "/models/stale.litertlm", LocalAcceleratorMode.CPU)
        LocalEngineHolder.unloadAndWait("/models/stale.litertlm")

        val failure = runCatching { session.streamReply("hello", "").collect() }.exceptionOrNull()

        assertTrue(failure is CancellationException)
        assertEquals(0, engine.createConversationCalls.get())
    }

    @Test
    fun cancellationAfterAnotherCallerObservesPublishedSessionKeepsCacheEntry() = runBlocking {
        val events = CopyOnWriteArrayList<String>()
        val engine = FakeEngine("handoff", events)
        val created = AtomicInteger()
        LocalEngineHolder.nativeEngineFactory = LocalEngineNativeEngineFactory {
            created.incrementAndGet()
            engine
        }
        val hookEntered = CompletableDeferred<Unit>()
        val releaseHook = CompletableDeferred<Unit>()
        LocalEngineHolder.afterPublicationForTest = {
            hookEntered.complete(Unit)
            releaseHook.await()
        }

        val creator = async {
            LocalEngineHolder.getOrInitialize(context, "/models/handoff.litertlm", LocalAcceleratorMode.CPU)
        }
        withTimeout(5_000) { hookEntered.await() }
        val observed = LocalEngineHolder.getOrInitialize(context, "/models/handoff.litertlm", LocalAcceleratorMode.CPU)
        creator.cancel()
        releaseHook.complete(Unit)
        val creatorFailure = runCatching { creator.await() }.exceptionOrNull()
        val reused = LocalEngineHolder.getOrInitialize(context, "/models/handoff.litertlm", LocalAcceleratorMode.CPU)

        assertTrue(creatorFailure is CancellationException)
        assertSame(observed, reused)
        assertEquals(1, created.get())
        LocalEngineHolder.unloadAndWait("/models/handoff.litertlm")
    }

    private fun installEngines(vararg engines: FakeEngine) {
        var next = 0
        LocalEngineHolder.nativeEngineFactory = LocalEngineNativeEngineFactory {
            engines[next++]
        }
    }

    private class FakeEngine(
        private val name: String,
        private val events: MutableList<String>
    ) : LocalEngineNativeEngine {
        val closeCalls = AtomicInteger()
        val createConversationCalls = AtomicInteger()
        val conversation = FakeConversation(name, events)
        var createdConversation: LocalEngineNativeConversation? = null
        var initializeAction: () -> Unit = { events += "$name.engine.initialize" }
        var closeFailure: Throwable? = null

        override fun initialize() = initializeAction()

        override fun createConversation(config: ConversationConfig): LocalEngineNativeConversation {
            createConversationCalls.incrementAndGet()
            createdConversation = conversation
            return conversation
        }

        override fun close() {
            closeCalls.incrementAndGet()
            events += "$name.engine.close"
            closeFailure?.let { throw it }
        }
    }

    private class FakeConversation(
        private val name: String,
        private val events: MutableList<String>
    ) : LocalEngineNativeConversation {
        val started = CompletableDeferred<Unit>()
        val release = CompletableDeferred<Unit>()
        val cancelCalls = AtomicInteger()
        val closeCalls = AtomicInteger()
        var cancelFailure: Throwable? = null
        var closeFailure: Throwable? = null

        override fun sendMessageAsync(promptText: String) = flow<Any> {
            started.complete(Unit)
            release.await()
            emit("reply")
        }

        override fun cancelProcess() {
            cancelCalls.incrementAndGet()
            cancelFailure?.let { throw it }
            release.complete(Unit)
        }

        override fun close() {
            closeCalls.incrementAndGet()
            events += "$name.conversation.close"
            closeFailure?.let { throw it }
        }
    }
}
