package com.aetherai.app.data

import android.content.Context
import com.google.ai.edge.litertlm.Backend
import com.google.ai.edge.litertlm.ConversationConfig
import com.google.ai.edge.litertlm.Engine
import com.google.ai.edge.litertlm.EngineConfig
import com.google.ai.edge.litertlm.SamplerConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.asCoroutineDispatcher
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
 * are serialized on the same dispatcher. This avoids concurrent native-runtime access
 * and keeps heavyweight model loading off the UI thread.
 */
object LocalEngineHolder {
    val isAvailable: Boolean = true

    private data class ActiveSession(
        val modelPath: String,
        val requestedMode: LocalAcceleratorMode,
        override val activeBackendLabel: String,
        val engine: Engine,
        val ownerDispatcher: kotlinx.coroutines.ExecutorCoroutineDispatcher
    ) : LocalInferenceSession {
        override fun streamReply(promptText: String, systemPrompt: String): Flow<String> = flow {
            val config = ConversationConfig(
                systemInstruction = systemPrompt.trim().takeIf { it.isNotBlank() }?.let {
                    com.google.ai.edge.litertlm.Contents.of(it)
                },
                samplerConfig = SamplerConfig(topK = 24, topP = 0.92, temperature = 0.7)
            )
            engine.createConversation(config).use { conversation ->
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
        }.flowOn(ownerDispatcher)
    }

    private val executor = Executors.newSingleThreadExecutor { runnable ->
        Thread(runnable, "NOUS-LiteRT-LM").apply { isDaemon = true }
    }
    private val ownerDispatcher = executor.asCoroutineDispatcher()
    private val mutex = Mutex()
    @Volatile private var cached: ActiveSession? = null

    fun currentStatusLabel(): String {
        val current = cached ?: return "Unloaded (0 MB active)"
        return "Loaded: " + File(current.modelPath).name + " [" + current.activeBackendLabel + "]"
    }

    fun currentModelPath(): String? = cached?.modelPath

    /**
     * Queue close behind any active inference. A subsequent initialization is queued
     * after this operation and therefore cannot race the previous engine's close.
     */
    fun unload() {
        ownerDispatcher.dispatch(EmptyCoroutineContext) {
            val old = cached
            cached = null
            runCatching { old?.engine?.close() }
        }
    }

    suspend fun getOrInitialize(
        context: Context,
        modelPath: String,
        mode: LocalAcceleratorMode
    ): LocalInferenceSession = withContext(ownerDispatcher) {
        mutex.withLock {
            cached?.let { existing ->
                if (existing.modelPath == modelPath && existing.requestedMode == mode) {
                    return@withLock existing
                }
                cached = null
                runCatching { existing.engine.close() }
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
                    LocalAcceleratorMode.CPU -> ("CPU (" + cpuCores + " cores)") to Backend.CPU()
                    LocalAcceleratorMode.AUTO -> "GPU" to Backend.GPU()
                }
            }
            var lastError: Throwable? = null
            for ((label, backend) in candidates) {
                val initialized = runCatching {
                    Engine(
                        EngineConfig(
                            modelPath = modelPath,
                            backend = backend,
                            maxNumTokens = 2048,
                            cacheDir = context.cacheDir.absolutePath
                        )
                    ).also { it.initialize() }
                }
                if (initialized.isSuccess) {
                    val session = ActiveSession(modelPath, mode, label, initialized.getOrThrow(), ownerDispatcher)
                    cached = session
                    return@withLock session
                }
                // LiteRT-LM documents that an Engine whose initialize() threw must not
                // be closed; retain the failure and move to the next backend candidate.
                lastError = initialized.exceptionOrNull()
            }
            throw ProviderException(
                providerId = "local_device",
                model = File(modelPath).name,
                kind = ProviderFailureKind.MODEL_OR_SERVICE_UNAVAILABLE,
                message = "Unable to initialize local model on NPU/GPU/CPU: " + (lastError?.message ?: "incompatible model format"),
                cause = lastError
            )
        }
    }
}
