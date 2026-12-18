package com.aetherai.app.data

/**
 * Keeps a missing on-device model from surfacing as an opaque chat failure.
 * Only unsupported Gemini Nano or a missing local-device model should offer setup;
 * model downloads and metered-network use still require explicit owner consent.
 */
object KeylessSetupPromptPolicy {
    // Bump when the first-run setup experience materially changes; older dismissed prompts must not suppress this recovery offer.
    const val FULL_SETUP_PROMPT_SEEN_KEY = "keyless_local_setup_prompt_seen_v3"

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
    fun shouldOfferFirstRunLocalModelSetup(
        localRuntimeAvailable: Boolean,
        localModelAvailable: Boolean,
        alreadyPrompted: Boolean
    ): Boolean = localRuntimeAvailable && !localModelAvailable && !alreadyPrompted

    /**
     * Lite has no bundled LiteRT-LM runtime. When no owner-configured provider exists,
     * explain the available keyless/device and free-provider setup paths on first launch.
     */
    fun shouldOfferFirstRunLiteProviderSetup(
        localRuntimeAvailable: Boolean,
        hasConfiguredProvider: Boolean,
        alreadyPrompted: Boolean
    ): Boolean = !localRuntimeAvailable && !hasConfiguredProvider && !alreadyPrompted

}
