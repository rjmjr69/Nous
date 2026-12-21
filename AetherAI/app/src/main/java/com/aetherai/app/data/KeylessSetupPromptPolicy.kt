package com.aetherai.app.data

/**
 * Keeps an unavailable on-device provider from surfacing as an opaque chat failure.
 * Gemini Nano setup must still be explained in Lite, where the offline runtime is absent;
 * only Full can execute or download the local model. Downloads and metered use require consent.
 */
object KeylessSetupPromptPolicy {
    fun shouldOfferLocalModelSetup(
        failure: ProviderException,
        localRuntimeAvailable: Boolean,
        localModelAvailable: Boolean,
        alreadyPrompted: Boolean
    ): Boolean {
        if (localModelAvailable || alreadyPrompted) return false
        return when (failure.providerId) {
            // Lite must explain why Nano is unavailable and direct the owner to Full.
            "gemini_nano" -> failure.kind == ProviderFailureKind.UNSUPPORTED_CAPABILITY
            // A missing local-device runtime in Lite cannot be repaired by downloading a model.
            "local_device" -> localRuntimeAvailable &&
                failure.kind == ProviderFailureKind.MODEL_OR_SERVICE_UNAVAILABLE
            else -> false
        }
    }
}
