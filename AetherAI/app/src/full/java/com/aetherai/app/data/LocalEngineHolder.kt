package com.aetherai.app.data

import android.content.Context
import com.google.ai.edge.litertlm.Backend
import com.google.ai.edge.litertlm.Conversation
import com.google.ai.edge.litertlm.ConversationConfig
import com.google.ai.edge.litertlm.Engine
import com.google.ai.edge.litertlm.EngineConfig
import com.google.ai.edge.litertlm.SamplerConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File
import java.util.concurrent.Executors
import kotlin.coroutines.EmptyCoroutineContext

/**
 * Owns the Full flavor's LiteRT-LM engine on one dedicated thread.
 *
 * Engine initialization, conversation creation/streaming/cancellation, and engine close
 * are serialized on the same dispatcher. Unload marks the session as closing, actively
 * cancels its current conversation, and closes the engine only after that conversation
 * has left its use block.
 */
object LocalEngineHolder {
    val isAvailable: Boolean = true

    private class ActiveSession(
        val modelPath: String,
        val requestedMode: LocalAcceleratorMode,
        override val activeBackendLabel: String,
        val engine: Engine,
        val ownerDispatcher: kotlinx.coroutines.ExecutorCoroutineDispatcher
    ) : LocalInferenceSession {
        // Only one LiteRT-LM Conversation may use this Engine at a time. Without
        // serialization, concurrent collectors can overwrite activeConversation and
        // unload could close the Engine while the other native stream is still active.
        private val streamMutex = Mutex()
        var activeConversation: Conversation? = null
            private set
        var closing: Boolean = false
            private set
        private var engineClosed: Boolean = false
        val closeCompleted = CompletableDeferred<Unit>()
        // Owner-dispatcher-only count of callers that observed this published session.
        // It prevents cancellation of the creator from revoking a session already handed
        // to a concurrent caller.
        var handoffCount: Int = 1

        override fun streamReply(promptText: String, systemPrompt: String): Flow<String> = flow {
            streamMutex.withLock {
            // This check runs on ownerDispatcher immediately before native conversation
            // creation. It closes the gap between getOrInitialize returning and collection
            // starting: unload may have invalidated this session in between.
            if (cached !== this@ActiveSession || closing) {
                throw CancellationException("Local model session was unloaded before generation started.")
            }
            val config = ConversationConfig(
                systemInstruction = systemPrompt.trim().takeIf { it.isNotBlank() }?.let {
                    com.google.ai.edge.litertlm.Contents.of(it)
                },
                samplerConfig = SamplerConfig(topK = 24, topP = 0.92, temperature = 0.7)
            )
            val conversation = engine.createConversation(config)
            activeConversation = conversation
            try {
                conversation.use {
                    try {
                        conversation.sendMessageAsync(promptText)
                            .collect { chunk -> emit(chunk.toString()) }
                    } catch (error: CancellationException) {
                        // Stop native generation before the use block closes the conversation.
                        runCatching { conversation.cancelProcess() }
                        throw error
                    } catch (error: Exception) {
                        throw ProviderException(
                            providerId = "local_device",
                            model = File(modelPath).name + " [" + activeBackendLabel + "]",
                            kind = ProviderFailureKind.NETWORK_OR_OTHER,
                            message = "On-device inference error (" + activeBackendLabel + "): " + (error.message ?: "unknown"),
                            cause = error
                        )
                    }
                }
            } finally {
                // use{} has closed the conversation before the engine can be closed.
                activeConversation = null
                closeEngineIfIdle()
            }
            }
        }.flowOn(ownerDispatcher)

        /** Must be called on ownerDispatcher. */
        fun requestClose() {
            closing = true
            activeConversation?.let { conversation ->
                // A generation may still be suspended in sendMessageAsync collection.
                // Cancel it now; the stream's finally block closes the engine afterwards.
                runCatching { conversation.cancelProcess() }
            }
            closeEngineIfIdle()
        }

        /** Must be called on ownerDispatcher. */
        private fun closeEngineIfIdle() {
            if (closing && activeConversation == null && !engineClosed) {
                engineClosed = true
                try {
                    engine.close()
                } catch (_: Exception) {
                    // Closing is best-effort, but completion must always release waiters.
                } finally {
                    closeCompleted.complete(Unit)
                }
            }
        }
    }

    private val executor = Executors.newSingleThreadExecutor { runnable ->
        Thread(runnable, "NOUS-LiteRT-LM").apply { isDaemon = true }
    }
    private val ownerDispatcher = executor.asCoroutineDispatcher()
    private val mutex = Mutex()
    @Volatile private var cached: ActiveSession? = null
    @Volatile private var closingSession: ActiveSession? = null

    fun currentStatusLabel(): String {
        val current = cached
        if (current != null) return "Loaded: " + File(current.modelPath).name + " [" + current.activeBackendLabel + "]"
        val closing = closingSession ?: return "Unloaded (0 MB active)"
        return "Unloading: " + File(closing.modelPath).name
    }

    fun currentModelPath(): String? = cached?.modelPath

    /**
     * Invalidate immediately, cancel an active generation, then close only after the
     * conversation's use block exits. The first-collection guard handles a session
     * acquired just before this queued unload runs.
     */
    fun unload() {
        ownerDispatcher.dispatch(EmptyCoroutineContext) {
            val old = cached
            cached = null
            if (old != null) {
                closingSession = old
                old.requestClose()
            }
        }
    }

    suspend fun getOrInitialize(
        context: Context,
        modelPath: String,
        mode: LocalAcceleratorMode
    ): LocalInferenceSession {
        // withContext has prompt cancellation when dispatching its result back to the
        // caller. Keep track of a newly published session so that a cancellation in the
        // narrow post-initialize/return window cannot orphan its native Engine.
        var newlyPublished: ActiveSession? = null
        try {
            return withContext(ownerDispatcher) {
                mutex.withLock {
            // An unload clears cached immediately, but its active Conversation may still
            // be unwinding. Never initialize a replacement until that close has finished.
            closingSession?.let { closing ->
                closing.closeCompleted.await()
                if (closingSession === closing) closingSession = null
            }
            cached?.let { existing ->
                if (existing.modelPath == modelPath && existing.requestedMode == mode && !existing.closing) {
                    existing.handoffCount += 1
                    return@withLock existing
                }
                cached = null
                closingSession = existing
                existing.requestClose()
                // Do not initialize a replacement while the previous native conversation
                // is still unwinding after cancelProcess.
                existing.closeCompleted.await()
                if (closingSession === existing) closingSession = null
            }

            val nativeLibraryDir = context.applicationInfo.nativeLibraryDir.orEmpty()
            val socHint = LocalDeviceProvider.inspectHardware(context).socSummary
            val cpuCores = Runtime.getRuntime().availableProcessors().coerceIn(2, 8)
            // This generic Qwen3 INT4 file is documented for CPU/GPU, not an SoC-specific NPU build.
            val supportsNpu = !File(modelPath).name.equals(LocalDeviceProvider.STARTER_MODEL_FILE_NAME, ignoreCase = true)
            val candidates = LocalDeviceProvider.buildBackendCandidates(mode, socHint, supportsNpu).map { candidate ->
                when (candidate) {
                    LocalAcceleratorMode.NPU -> "NPU" to Backend.NPU(nativeLibraryDir = nativeLibraryDir)
                    LocalAcceleratorMode.GPU -> "GPU" to Backend.GPU()
                    LocalAcceleratorMode.CPU -> ("CPU (" + cpuCores + " cores)") to Backend.CPU(threadCount = cpuCores)
                    LocalAcceleratorMode.AUTO -> "GPU" to Backend.GPU()
                }
            }
            var lastError: Throwable? = null
            for ((label, backend) in candidates) {
                var engine: Engine? = null
                var initialized = false
                try {
                    engine = Engine(
                        EngineConfig(
                            modelPath = modelPath,
                            backend = backend,
                            cacheDir = context.cacheDir.absolutePath
                        )
                    )
                    engine.initialize()
                    initialized = true
                    // initialize() is blocking. If its caller was cancelled while it ran,
                    // close the now-successfully-initialized engine rather than publishing
                    // an orphaned session or treating cancellation as backend failure.
                    currentCoroutineContext().ensureActive()
                    val session = ActiveSession(modelPath, mode, label, engine, ownerDispatcher)
                    newlyPublished = session
                    cached = session
                    return@withLock session
                } catch (error: CancellationException) {
                    if (initialized) runCatching { engine?.close() }
                    throw error
                } catch (error: Throwable) {
                    // LiteRT-LM documents that an Engine whose initialize() threw must not
                    // be closed; retain the failure and move to the next backend candidate.
                    lastError = error
                }
            }
            throw ProviderException(
                providerId = "local_device",
                model = File(modelPath).name,
                kind = ProviderFailureKind.MODEL_OR_SERVICE_UNAVAILABLE,
                message = "Unable to initialize local model on NPU/GPU/CPU: " + (lastError?.message ?: "incompatible model format"),
                cause = lastError
                )
            }
        } catch (error: CancellationException) {
            val orphan = newlyPublished
            if (orphan != null) {
                withContext(NonCancellable + ownerDispatcher) {
                    // A concurrent getOrInitialize may have observed this session after
                    // publication but before this caller's prompt-cancellation cleanup.
                    // Keep it alive once another caller has received the handoff.
                    if (cached === orphan && orphan.handoffCount == 1) {
                        cached = null
                        closingSession = orphan
                        orphan.requestClose()
                    }
                }
            }
            throw error
        }
    }
}
