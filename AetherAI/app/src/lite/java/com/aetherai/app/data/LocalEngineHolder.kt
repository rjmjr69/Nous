package com.aetherai.app.data

import android.content.Context

object LocalEngineHolder {
    val isAvailable: Boolean = false

    fun currentStatusLabel(): String =
        "Local inference runtime is not included in NOUS Lite. Install the full NOUS APK to run offline models."

    fun currentModelPath(): String? = null

    fun unload() = Unit

    suspend fun getOrInitialize(
        context: Context,
        modelPath: String,
        mode: LocalAcceleratorMode
    ): LocalInferenceSession {
        throw ProviderException(
            providerId = "local_device",
            model = modelPath.substringAfterLast('/'),
            kind = ProviderFailureKind.MODEL_OR_SERVICE_UNAVAILABLE,
            message = "Offline model execution requires the full NOUS APK. NOUS Lite intentionally excludes the LiteRT-LM native runtime."
        )
    }
}
