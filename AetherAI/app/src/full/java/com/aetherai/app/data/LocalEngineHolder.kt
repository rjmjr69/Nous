package com.aetherai.app.data

import android.content.Context
import com.google.ai.edge.litertlm.Backend
import com.google.ai.edge.litertlm.ConversationConfig
import com.google.ai.edge.litertlm.Engine
import com.google.ai.edge.litertlm.EngineConfig
import com.google.ai.edge.litertlm.SamplerConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.io.File

object LocalEngineHolder {
    val isAvailable: Boolean = true

    private data class ActiveSession(
        val modelPath: String,
        val requestedMode: LocalAcceleratorMode,
        override val activeBackendLabel: String,
        val engine: Engine
    ) : LocalInferenceSession {
        override fun streamReply(promptText: String, systemPrompt: String): Flow<String> = flow {
            val config = ConversationConfig(
                systemInstruction = systemPrompt.trim().takeIf { it.isNotBlank() }?.let {
                    com.google.ai.edge.litertlm.Contents.of(it)
                },
                samplerConfig = SamplerConfig(topK = 24, topP = 0.92, temperature = 0.7)
            )
            engine.createConversation(config).use { conversation ->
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
            }
        }.flowOn(Dispatchers.IO)
    }

    private val mutex = Mutex()
    @Volatile private var cached: ActiveSession? = null

    fun currentStatusLabel(): String {
        val current = cached ?: return "Unloaded (0 MB active)"
        return "Loaded: " + File(current.modelPath).name + " [" + current.activeBackendLabel + "]"
    }

    fun currentModelPath(): String? = cached?.modelPath

    fun unload() {
        val old = cached
        cached = null
        runCatching { old?.engine?.close() }
    }

    suspend fun getOrInitialize(
        context: Context,
        modelPath: String,
        mode: LocalAcceleratorMode
    ): LocalInferenceSession = mutex.withLock {
        cached?.let { existing ->
            if (existing.modelPath == modelPath && existing.requestedMode == mode) return existing
            cached = null
            runCatching { existing.engine.close() }
        }

        val nativeLibraryDir = context.applicationInfo.nativeLibraryDir.orEmpty()
        val socHint = LocalDeviceProvider.inspectHardware(context).socSummary
        val cpuCores = Runtime.getRuntime().availableProcessors().coerceIn(2, 8)
        val candidates = LocalDeviceProvider.buildBackendCandidates(mode, socHint).map { candidate ->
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
                        maxNumTokens = LocalDeviceProvider.maxContextTokensForModel(File(modelPath).name)
                    )
                )
                    .also { it.initialize() }
            }
            if (initialized.isSuccess) {
                val session = ActiveSession(modelPath, mode, label, initialized.getOrThrow())
                cached = session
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
    }
}
