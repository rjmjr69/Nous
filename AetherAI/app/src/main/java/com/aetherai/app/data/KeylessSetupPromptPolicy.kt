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
            "gemini_nano" -> isGeminiNanoUnavailable(failure)
            // Lite still needs an edition-specific explanation when local inference is requested.
            "local_device" -> failure.kind == ProviderFailureKind.MODEL_OR_SERVICE_UNAVAILABLE
            else -> false
        }
    }

    private fun isGeminiNanoUnavailable(failure: ProviderException): Boolean =
        failure.kind == ProviderFailureKind.UNSUPPORTED_CAPABILITY ||
            (failure.kind == ProviderFailureKind.MODEL_OR_SERVICE_UNAVAILABLE &&
                failure.message.orEmpty().contains("could not be initialized", ignoreCase = true))
}
