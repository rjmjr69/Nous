package com.aetherai.app.data

import android.content.Context
import com.google.ai.edge.litertlm.Backend
import com.google.ai.edge.litertlm.ConversationConfig
import com.google.ai.edge.litertlm.Engine
import com.google.ai.edge.litertlm.EngineConfig
import com.google.ai.edge.litertlm.SamplerConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.ExecutorCoroutineDispatcher
import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File
import java.util.concurrent.Executors

object LocalEngineHolder {
    val isAvailable: Boolean = true

    /**
     * LiteRT-LM Engine and Conversation objects are thread-confined. A single executor owns
     * initialization, all conversations/streaming, and close. The operation mutex prevents
     * unload/model replacement from closing an engine while a conversation is still active.
     */
    private data class ActiveSession(
        val modelPath: String,
        val requestedMode: LocalAcceleratorMode,
        override val activeBackendLabel: String,
        val engine: Engine,
        val dispatcher: ExecutorCoroutineDispatcher
    ) : LocalInferenceSession {
        private val operationGate = LocalEngineSessionGate()

        override fun streamReply(promptText: String, systemPrompt: String): Flow<String> = flow {
            operationGate.withOpenSession {
                val config = ConversationConfig(
                    systemInstruction = systemPrompt.trim().takeIf { it.isNotBlank() }?.let {
                        com.google.ai.edge.litertlm.Contents.of(it)
                    },
                    samplerConfig = SamplerConfig(topK = 24, topP = 0.92, temperature = 0.7)
                )
                engine.createConversation(config).use { conversation ->
                    try {
                        conversation.sendMessageAsync(promptText)
                            .catch { cause ->
                                if (cause is CancellationException) throw cause
                                throw ProviderException(
                                    providerId = "local_device",
                                    model = File(modelPath).name + " [" + activeBackendLabel + "]",
                                    kind = ProviderFailureKind.NETWORK_OR_OTHER,
                                    message = "On-device inference error (" + activeBackendLabel + "): " + (cause.message ?: "unknown"),
                                    cause = cause
                                )
                            }
                            .collect { chunk -> emit(chunk.toString()) }
                    } catch (cancelled: CancellationException) {
                        // LiteRT-LM 0.20.1's callbackFlow does not cancel native generation on collector
                        // cancellation. Stop native work before the conversation and engine are closed.
                        runCatching { conversation.cancelProcess() }
                        throw cancelled
                    }
                }
            }
        }.flowOn(dispatcher)

        suspend fun closeSafely() = withContext(NonCancellable) {
            try {
                operationGate.close {
                    withContext(dispatcher) {
                        runCatching { engine.close() }
                    }
                }
            } finally {
                dispatcher.close()
            }
        }
    }

    private val mutex = Mutex()
    @Volatile private var cached: ActiveSession? = null

    fun currentStatusLabel(): String {
        val current = cached ?: return "Unloaded (0 MB active)"
        return "Loaded: " + File(current.modelPath).name + " [" + current.activeBackendLabel + "]"
    }

    fun currentModelPath(): String? = cached?.modelPath

    suspend fun unload() {
        mutex.withLock {
            val old = cached
            cached = null
            old?.closeSafely()
        }
    }

    suspend fun getOrInitialize(
        context: Context,
        modelPath: String,
        mode: LocalAcceleratorMode
    ): LocalInferenceSession = mutex.withLock {
        cached?.let { existing ->
            if (existing.modelPath == modelPath && existing.requestedMode == mode) return existing
            cached = null
            existing.closeSafely()
        }

        val dispatcher = Executors.newSingleThreadExecutor { runnable ->
            Thread(runnable, "NOUS-LiteRT-LM").apply { isDaemon = true }
        }.asCoroutineDispatcher()
        var handedOff = false
        try {
            val nativeLibraryDir = context.applicationInfo.nativeLibraryDir.orEmpty()
            val socHint = LocalDeviceProvider.inspectHardware(context).socSummary
            val cpuCores = Runtime.getRuntime().availableProcessors().coerceIn(2, 8)
            val candidates = LocalDeviceProvider.buildBackendCandidates(
                mode = mode,
                socHint = socHint,
                npuRuntimeAvailable = LocalDeviceProvider.hasQnnNpuRuntime(nativeLibraryDir),
                npuModelCompatible = LocalDeviceProvider.isNpuOptimizedModel(
                    fileName = File(modelPath).name,
                    socHint = socHint
                )
            ).map { candidate ->
                when (candidate) {
                    LocalAcceleratorMode.NPU -> "NPU" to Backend.NPU(nativeLibraryDir = nativeLibraryDir)
                    LocalAcceleratorMode.GPU -> "GPU" to Backend.GPU()
                    LocalAcceleratorMode.CPU -> ("CPU (" + cpuCores + " cores)") to Backend.CPU()
                    LocalAcceleratorMode.AUTO -> "GPU" to Backend.GPU()
                }
            }
            var lastError: Throwable? = null
            for ((label, backend) in candidates) {
                val initialized: Result<Engine> = try {
                    val callerContext = currentCoroutineContext()
                    callerContext.ensureActive()
                    val engine = withContext(NonCancellable + dispatcher) {
                        val candidate = Engine(
                            EngineConfig(
                                modelPath = modelPath,
                                backend = backend,
                                maxNumTokens = LocalDeviceProvider.maxContextTokensForModel(File(modelPath).name),
                                cacheDir = context.cacheDir.absolutePath
                            )
                        )
                        // Upstream LiteRT-LM requires failed initialization to be discarded;
                        // Engine.close() is valid only after initialize() succeeds.
                        candidate.initialize()
                        candidate
                    }
                    try {
                        callerContext.ensureActive()
                    } catch (cancelled: CancellationException) {
                        // initialize() is blocking/non-interruptible. If cancellation arrived
                        // during it, close the successfully initialized engine on its owner thread.
                        runCatching {
                            withContext(NonCancellable + dispatcher) { engine.close() }
                        }
                        throw cancelled
                    }
                    Result.success(engine)
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (failure: Exception) {
                    Result.failure(failure)
                }
                if (initialized.isSuccess) {
                    val session = ActiveSession(
                        modelPath = modelPath,
                        requestedMode = mode,
                        activeBackendLabel = label,
                        engine = initialized.getOrThrow(),
                        dispatcher = dispatcher
                    )
                    cached = session
                    handedOff = true
                    return session
                }
                lastError = initialized.exceptionOrNull()
            }
            throw ProviderException(
                providerId = "local_device",
                model = File(modelPath).name,
                kind = ProviderFailureKind.MODEL_OR_SERVICE_UNAVAILABLE,
                message = "Unable to initialize local model on NPU/GPU/CPU: " + (lastError?.message ?: "incompatible model format"),
                cause = lastError
            )
        } finally {
            if (!handedOff) dispatcher.close()
        }
    }
}
