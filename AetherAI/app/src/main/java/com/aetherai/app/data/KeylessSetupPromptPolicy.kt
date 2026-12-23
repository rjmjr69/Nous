package com.aetherai.app.data

/**
 * Keeps a missing on-device model from surfacing as an opaque chat failure.
 * Only the Gemini Nano startup failures below or a missing local-device model
 * should offer setup; model downloads and metered-network use still require
 * explicit owner consent.
 */
object KeylessSetupPromptPolicy {
    const val FULL_SETUP_PROMPT_SEEN_KEY = "keyless_local_setup_prompt_seen_v3"

    /** Gemini Nano errors that mean the keyless startup route cannot serve this request. */
    private val GEMINI_NANO_SETUP_TRIGGER_ERRORS = setOf(
        ProviderFailureKind.UNSUPPORTED_CAPABILITY,
        ProviderFailureKind.MODEL_OR_SERVICE_UNAVAILABLE
    )

    fun shouldOfferFirstRunLocalModelSetup(localRuntimeAvailable: Boolean, localModelAvailable: Boolean, alreadyPrompted: Boolean): Boolean =
        localRuntimeAvailable && !localModelAvailable && !alreadyPrompted

    fun shouldOfferLocalModelSetup(
        failure: ProviderException,
        localRuntimeAvailable: Boolean,
        localModelAvailable: Boolean,
        alreadyPrompted: Boolean
    ): Boolean {
        if (!localRuntimeAvailable || localModelAvailable || alreadyPrompted) return false
        return when (failure.providerId) {
            "gemini_nano" -> failure.kind in GEMINI_NANO_SETUP_TRIGGER_ERRORS
            "local_device" -> failure.kind == ProviderFailureKind.MODEL_OR_SERVICE_UNAVAILABLE
            else -> false
        }
    }
}


/** Resolves routing fallback without overriding a persisted owner decision. */
object OwnerFallbackPolicy {
    fun resolve(savedOwnerChoice: Boolean?, automaticRecoveryDefault: Boolean): Boolean =
        savedOwnerChoice ?: automaticRecoveryDefault
}
