package com.aetherai.app.data

/**
 * Keeps a missing on-device model from surfacing as an opaque chat failure.
 * Only unsupported Gemini Nano or a missing local-device model should offer setup;
 * model downloads and metered-network use still require explicit owner consent.
 */
object KeylessSetupPromptPolicy {
    fun shouldOfferFullFirstRunSetup(
        localRuntimeAvailable: Boolean,
        localModelAvailable: Boolean,
        alreadyPrompted: Boolean
    ): Boolean = localRuntimeAvailable && !localModelAvailable && !alreadyPrompted

    fun shouldOfferLiteUpgrade(failure: ProviderException, localRuntimeAvailable: Boolean): Boolean {
        if (localRuntimeAvailable) return false
        return (failure.providerId == "gemini_nano" &&
            failure.kind == ProviderFailureKind.UNSUPPORTED_CAPABILITY) ||
            (failure.providerId == "local_device" &&
            failure.kind == ProviderFailureKind.MODEL_OR_SERVICE_UNAVAILABLE)
    }

    fun shouldOfferLocalModelSetup(
        failure: ProviderException,
        localRuntimeAvailable: Boolean,
        localModelAvailable: Boolean,
        alreadyPrompted: Boolean
    ): Boolean {
        if (!localRuntimeAvailable || localModelAvailable || alreadyPrompted) return false
        return when (failure.providerId) {
            "gemini_nano" -> failure.kind == ProviderFailureKind.UNSUPPORTED_CAPABILITY
            "local_device" -> failure.kind == ProviderFailureKind.MODEL_OR_SERVICE_UNAVAILABLE
            else -> false
        }
    }
}
