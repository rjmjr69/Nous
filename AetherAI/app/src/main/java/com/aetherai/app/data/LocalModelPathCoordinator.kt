package com.aetherai.app.data

import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * One serialized access lease for NOUS's process-wide LiteRT-LM engine and its model files.
 *
 * The Full flavor currently owns one cached native Engine, not one engine per model path.
 * A single gate is intentionally stricter than a per-path lock: model switching can close
 * the previous Engine while a different path is being initialized, so path-only locks
 * would still allow file replacement to race native teardown. This gate serializes model
 * inference/initialization against import, download promotion, deletion and explicit unload.
 */
internal class LocalModelPathCoordinatorGate {
    private val lease = Mutex()

    suspend fun <T> withModelUse(modelPath: String, block: suspend () -> T): T =
        withLease(modelPath, block)

    suspend fun <T> withModelMutation(modelPath: String, block: suspend () -> T): T =
        withLease(modelPath, block)

    private suspend fun <T> withLease(modelPath: String, block: suspend () -> T): T {
        require(modelPath.isNotBlank()) { "A model path is required for a local-model lease." }
        return lease.withLock { block() }
    }
}

/** Shared by all Full/Lite provider and model-file operations in this process. */
internal object LocalModelPathCoordinator {
    private val gate = LocalModelPathCoordinatorGate()

    suspend fun <T> withModelUse(modelPath: String, block: suspend () -> T): T =
        gate.withModelUse(modelPath, block)

    suspend fun <T> withModelMutation(modelPath: String, block: suspend () -> T): T =
        gate.withModelMutation(modelPath, block)
}
