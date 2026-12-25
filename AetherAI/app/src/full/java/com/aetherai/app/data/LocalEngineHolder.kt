package com.aetherai.app.data

import android.content.Context
import com.google.ai.edge.litertlm.Backend
import com.google.ai.edge.litertlm.Contents
import com.google.ai.edge.litertlm.ConversationConfig
import com.google.ai.edge.litertlm.Engine
import com.google.ai.edge.litertlm.EngineConfig
import com.google.ai.edge.litertlm.SamplerConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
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

/** SDK-free configuration types keep Robolectric tests from loading LiteRT-LM bytecode. */
internal enum class LocalEngineBackendKind { NPU, GPU, CPU }

internal data class LocalEngineNativeConfig(
    val modelPath: String,
    val backend: LocalEngineBackendKind,
    val nativeLibraryDir: String?,
    val threadCount: Int?,
    val cacheDir: String
)

internal data class LocalEngineConversationConfig(
    val systemInstruction: String?,
    val topK: Int,
    val topP: Double,
    val temperature: Double
)

/** Narrow native boundary so the production lifecycle can be exercised with deterministic fakes. */
internal interface LocalEngineNativeConversation {
    fun sendMessageAsync(promptText: String): Flow<Any>
    fun cancelProcess()
    fun close()
}

internal interface LocalEngineNativeEngine {
    fun initialize()
    fun createConversation(config: LocalEngineConversationConfig): LocalEngineNativeConversation
    fun close()
}

internal fun interface LocalEngineNativeEngineFactory {
    fun create(config: LocalEngineNativeConfig): LocalEngineNativeEngine
}

private class LiteRtLocalEngineNativeEngine(config: LocalEngineNativeConfig) : LocalEngineNativeEngine {
    private val engine = Engine(
        EngineConfig(
            // Respect each model artifact's declared KV-cache metadata; do not apply a global maxNumTokens override.
            modelPath = config.modelPath,
            backend = when (config.backend) {
                LocalEngineBackendKind.NPU -> Backend.NPU(nativeLibraryDir = config.nativeLibraryDir.orEmpty())
                LocalEngineBackendKind.GPU -> Backend.GPU()
                LocalEngineBackendKind.CPU -> Backend.CPU(threadCount = config.threadCount ?: 4)
            },
            cacheDir = config.cacheDir
        )
    )

    override fun initialize() = engine.initialize()

    override fun createConversation(config: LocalEngineConversationConfig): LocalEngineNativeConversation {
        val nativeConfig = ConversationConfig(
            systemInstruction = config.systemInstruction?.let(Contents::of),
            samplerConfig = SamplerConfig(
                topK = config.topK,
                topP = config.topP,
                temperature = config.temperature
            )
        )
        val conversation = engine.createConversation(nativeConfig)
        return object : LocalEngineNativeConversation {
            override fun sendMessageAsync(promptText: String): Flow<Any> = conversation.sendMessageAsync(promptText)
            override fun cancelProcess() = conversation.cancelProcess()
            override fun close() = conversation.close()
        }
    }

    override fun close() = engine.close()
}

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
        val engine: LocalEngineNativeEngine,
        val ownerDispatcher: kotlinx.coroutines.ExecutorCoroutineDispatcher
    ) : LocalInferenceSession {
        // Only one LiteRT-LM Conversation may use this Engine at a time. Without
        // serialization, concurrent collectors can overwrite activeConversation and
        // unload could close the Engine while the other native stream is still active.
        private val streamMutex = Mutex()
        var activeConversation: LocalEngineNativeConversation? = null
            private set
        var closing: Boolean = false
            private set
        private var engineCloseAttempted: Boolean = false
        private var cancellationAttempted: Boolean = false
        private var cleanupFailure: Throwable? = null
        val closeCompleted = CompletableDeferred<Unit>()
        // Owner-dispatcher-only marker: once another caller observes this published
        // session, creator cancellation must not revoke the cache entry. This is a
        // deliberate cache-retention policy, not a caller-lifetime reference count.
        var handoffObserved: Boolean = false

        override fun streamReply(promptText: String, systemPrompt: String): Flow<String> = flow {
            streamMutex.withLock {
            // This check runs on ownerDispatcher immediately before native conversation
            // creation. It closes the gap between getOrInitialize returning and collection
            // starting: unload may have invalidated this session in between.
            if (cached !== this@ActiveSession || closing) {
                throw CancellationException("Local model session was unloaded before generation started.")
            }
            val config = LocalEngineConversationConfig(
                systemInstruction = systemPrompt.trim().takeIf { it.isNotBlank() },
                topK = 24,
                topP = 0.92,
                temperature = 0.7
            )
            val conversation = engine.createConversation(config)
            activeConversation = conversation
            try {
                try {
                    conversation.sendMessageAsync(promptText)
                        .collect { chunk -> emit(chunk.toString()) }
                } catch (error: CancellationException) {
                    // Do not delete the native Conversation unless cancellation was
                    // acknowledged. A failed native cancel poisons this session and
                    // deliberately retains native handles until process teardown.
                    cancelActiveConversation(conversation)?.let { error.addSuppressed(it) }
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
            } finally {
                if (cleanupFailure == null) {
                    try {
                        // Close the Conversation before considering Engine.close().
                        conversation.close()
                        activeConversation = null
                        cancellationAttempted = false
                        closeEngineIfIdle()
                    } catch (error: Exception) {
                        // A failed native delete is not successful cleanup. Keep the
                        // session poisoned and do not close its parent Engine.
                        markCleanupFailure(error)
                    }
                }
            }
            }
        }.flowOn(ownerDispatcher)

        /** Must be called on ownerDispatcher. */
        fun requestClose() {
            closing = true
            activeConversation?.let(::cancelActiveConversation)
            closeEngineIfIdle()
        }

        /** Must be called on ownerDispatcher; never silently treat native cancel failure as success. */
        private fun cancelActiveConversation(conversation: LocalEngineNativeConversation): Throwable? {
            if (cancellationAttempted) return cleanupFailure
            cancellationAttempted = true
            return try {
                conversation.cancelProcess()
                null
            } catch (error: Exception) {
                markCleanupFailure(error)
                error
            }
        }

        /** Must be called on ownerDispatcher. */
        private fun markCleanupFailure(error: Throwable) {
            if (cleanupFailure == null) cleanupFailure = error
            closing = true
            if (cached === this) cached = null
            closingSession = this
            closeCompleted.completeExceptionally(cleanupFailure ?: error)
        }

        /** Must be called on ownerDispatcher. */
        private fun closeEngineIfIdle() {
            if (closing && activeConversation == null && !engineCloseAttempted && cleanupFailure == null) {
                engineCloseAttempted = true
                try {
                    engine.close()
                    closeCompleted.complete(Unit)
                    if (closingSession === this) closingSession = null
                } catch (error: Exception) {
                    // Do not report a failed native delete as a completed unload.
                    markCleanupFailure(error)
                }
            }
        }
    }

    private val executor = Executors.newSingleThreadExecutor { runnable ->
        Thread(runnable, "NOUS-LiteRT-LM").apply { isDaemon = true }
    }
    private val ownerDispatcher = executor.asCoroutineDispatcher()
    private val mutex = Mutex()
    private val defaultNativeEngineFactory = LocalEngineNativeEngineFactory { config -> LiteRtLocalEngineNativeEngine(config) }
    @Volatile internal var nativeEngineFactory: LocalEngineNativeEngineFactory = defaultNativeEngineFactory
    @Volatile internal var afterPublicationForTest: (suspend () -> Unit)? = null
    @Volatile private var cached: ActiveSession? = null
    @Volatile private var closingSession: ActiveSession? = null
    @Volatile private var unloadRequestedPath: String? = null

    fun currentStatusLabel(): String {
        unloadRequestedPath?.let { return "Unloading: " + File(it).name }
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
        // Publish the transition synchronously so Compose callers do not snapshot a stale
        // "Loaded" label before the owner dispatcher processes the native close request.
        unloadRequestedPath = cached?.modelPath
        ownerDispatcher.dispatch(EmptyCoroutineContext) {
            val old = cached
            cached = null
            if (old != null) {
                closingSession = old
                old.requestClose()
            }
            unloadRequestedPath = null
        }
    }

    /**
     * Unload a model and wait until its native Conversation and Engine handles are
     * closed before a caller removes or replaces the backing model file.
     * If native cleanup fails, this throws and the file must remain untouched.
     */
    suspend fun unloadAndWait(modelPath: String? = null) {
        val sessionToAwait = withContext(ownerDispatcher) {
            val current = cached
            if (current != null && (modelPath == null || current.modelPath == modelPath)) {
                cached = null
                closingSession = current
                current.requestClose()
                current
            } else {
                closingSession?.takeIf { modelPath == null || it.modelPath == modelPath }
            }
        }
        sessionToAwait?.closeCompleted?.await()
    }

    /** Test-only isolation for deterministic native lifecycle tests. */
    internal suspend fun resetForTests() {
        try {
            unloadAndWait()
        } catch (_: Throwable) {
            // Failed native cleanup intentionally poisons production sessions. Tests clear
            // the singleton only after asserting that failure and its retained handles.
        }
        withContext(NonCancellable + ownerDispatcher) {
            cached = null
            closingSession = null
            unloadRequestedPath = null
            nativeEngineFactory = defaultNativeEngineFactory
            afterPublicationForTest = null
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
                val session = mutex.withLock {
            // An unload clears cached immediately, but its active Conversation may still
            // be unwinding. Never initialize a replacement until that close has finished.
            closingSession?.let { closing ->
                closing.closeCompleted.await()
                if (closingSession === closing) closingSession = null
            }
            cached?.let { existing ->
                if (existing.modelPath == modelPath && existing.requestedMode == mode && !existing.closing) {
                    existing.handoffObserved = true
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
                    LocalAcceleratorMode.NPU -> "NPU" to LocalEngineNativeConfig(
                        modelPath, LocalEngineBackendKind.NPU, nativeLibraryDir, null, context.cacheDir.absolutePath
                    )
                    LocalAcceleratorMode.GPU -> "GPU" to LocalEngineNativeConfig(
                        modelPath, LocalEngineBackendKind.GPU, null, null, context.cacheDir.absolutePath
                    )
                    LocalAcceleratorMode.CPU -> ("CPU (" + cpuCores + " cores)") to LocalEngineNativeConfig(
                        modelPath, LocalEngineBackendKind.CPU, null, cpuCores, context.cacheDir.absolutePath
                    )
                    LocalAcceleratorMode.AUTO -> "GPU" to LocalEngineNativeConfig(
                        modelPath, LocalEngineBackendKind.GPU, null, null, context.cacheDir.absolutePath
                    )
                }
            }
            var lastError: Throwable? = null
            for ((label, engineConfig) in candidates) {
                var engine: LocalEngineNativeEngine? = null
                var initialized = false
                try {
                    engine = nativeEngineFactory.create(engineConfig)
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
                    // initialize() is blocking and may throw after its caller was cancelled.
                    // Re-check cancellation before trying another backend so cancellation is
                    // never converted into a provider failure or a second native init attempt.
                    currentCoroutineContext().ensureActive()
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
                if (session === newlyPublished) afterPublicationForTest?.invoke()
                session
            }
        } catch (error: CancellationException) {
            val orphan = newlyPublished
            if (orphan != null) {
                withContext(NonCancellable + ownerDispatcher) {
                    // A concurrent getOrInitialize may have observed this session after
                    // publication but before this caller's prompt-cancellation cleanup.
                    // Keep it cached once another caller has observed the session.
                    if (cached === orphan && !orphan.handoffObserved) {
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
