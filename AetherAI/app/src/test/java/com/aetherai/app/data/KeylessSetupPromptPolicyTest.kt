package com.aetherai.app.data

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class KeylessSetupPromptPolicyTest {
    private fun failure(providerId: String, kind: ProviderFailureKind) = ProviderException(
        providerId = providerId,
        model = "test-model",
        kind = kind,
        message = "test failure"
    )

    @Test
    fun unsupportedGeminiNanoOffersLocalSetupWhenNoModelExists() {
        assertTrue(
            KeylessSetupPromptPolicy.shouldOfferLocalModelSetup(
                failure("gemini_nano", ProviderFailureKind.UNSUPPORTED_CAPABILITY),
                localRuntimeAvailable = true,
                localModelAvailable = false,
                alreadyPrompted = false
            )
        )
    }

    @Test
    fun missingLocalDeviceModelOffersSetup() {
        assertTrue(
            KeylessSetupPromptPolicy.shouldOfferLocalModelSetup(
                failure("local_device", ProviderFailureKind.MODEL_OR_SERVICE_UNAVAILABLE),
                localRuntimeAvailable = true,
                localModelAvailable = false,
                alreadyPrompted = false
            )
        )
    }

    @Test
    fun existingLocalModelDoesNotTriggerDownloadPrompt() {
        assertFalse(
            KeylessSetupPromptPolicy.shouldOfferLocalModelSetup(
                failure("gemini_nano", ProviderFailureKind.UNSUPPORTED_CAPABILITY),
                localRuntimeAvailable = true,
                localModelAvailable = true,
                alreadyPrompted = false
            )
        )
    }

    @Test
    fun setupPromptIsShownOnlyOnceAutomatically() {
        assertFalse(
            KeylessSetupPromptPolicy.shouldOfferLocalModelSetup(
                failure("gemini_nano", ProviderFailureKind.UNSUPPORTED_CAPABILITY),
                localRuntimeAvailable = true,
                localModelAvailable = false,
                alreadyPrompted = true
            )
        )
    }

    @Test
    fun downloadableGeminiNanoDoesNotOfferQwenSetup() {
        assertFalse(
            KeylessSetupPromptPolicy.shouldOfferLocalModelSetup(
                failure("gemini_nano", ProviderFailureKind.MODEL_OR_SERVICE_UNAVAILABLE),
                localRuntimeAvailable = true,
                localModelAvailable = false,
                alreadyPrompted = false
            )
        )
    }

    @Test
    fun cloudProviderFailureDoesNotOfferLocalSetup() {
        assertFalse(
            KeylessSetupPromptPolicy.shouldOfferLocalModelSetup(
                failure("openrouter", ProviderFailureKind.UNSUPPORTED_CAPABILITY),
                localRuntimeAvailable = true,
                localModelAvailable = false,
                alreadyPrompted = false
            )
        )
    }
    @Test
    fun liteRuntimeStillExplainsUnsupportedNanoAndDirectsOwnerToFull() {
        assertTrue(
            KeylessSetupPromptPolicy.shouldOfferLocalModelSetup(
                failure("gemini_nano", ProviderFailureKind.UNSUPPORTED_CAPABILITY),
                localRuntimeAvailable = false,
                localModelAvailable = false,
                alreadyPrompted = false
            )
        )
    }

    @Test
    fun liteRuntimeExplainsLocalDeviceFailureWithoutOfferingModelDownload() {
        assertTrue(
            KeylessSetupPromptPolicy.shouldOfferLocalModelSetup(
                failure("local_device", ProviderFailureKind.MODEL_OR_SERVICE_UNAVAILABLE),
                localRuntimeAvailable = false,
                localModelAvailable = false,
                alreadyPrompted = false
            )
        )
    }

    @Test
    fun aicoreInitializationFailureOffersSetupWithoutTreatingDownloadableNanoAsUnsupported() {
        val initializationFailure = ProviderException(
            providerId = "gemini_nano",
            model = "gemini-nano-system",
            kind = ProviderFailureKind.MODEL_OR_SERVICE_UNAVAILABLE,
            message = "Android AICore could not be initialized on this device."
        )
        assertTrue(
            KeylessSetupPromptPolicy.shouldOfferLocalModelSetup(
                initializationFailure,
                localRuntimeAvailable = false,
                localModelAvailable = false,
                alreadyPrompted = false
            )
        )
        assertFalse(
            KeylessSetupPromptPolicy.shouldOfferLocalModelSetup(
                failure("gemini_nano", ProviderFailureKind.MODEL_OR_SERVICE_UNAVAILABLE),
                localRuntimeAvailable = false,
                localModelAvailable = false,
                alreadyPrompted = false
            )
        )
    }

}
