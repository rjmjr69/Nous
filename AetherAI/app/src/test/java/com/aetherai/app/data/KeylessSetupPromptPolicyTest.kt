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
    fun geminiNanoModelOrServiceUnavailableStartsRecovery() {
        assertTrue(
            KeylessSetupPromptPolicy.shouldOfferLocalModelSetup(
                failure("gemini_nano", ProviderFailureKind.MODEL_OR_SERVICE_UNAVAILABLE),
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
                failure("gemini_nano", ProviderFailureKind.MODEL_OR_SERVICE_UNAVAILABLE),
                localRuntimeAvailable = true,
                localModelAvailable = false,
                alreadyPrompted = true
            )
        )
    }

    @Test
    fun nonGeminiProviderErrorDoesNotOfferGeminiRecovery() {
        assertFalse(
            KeylessSetupPromptPolicy.shouldOfferLocalModelSetup(
                failure("openrouter", ProviderFailureKind.MODEL_OR_SERVICE_UNAVAILABLE),
                localRuntimeAvailable = true,
                localModelAvailable = false,
                alreadyPrompted = false
            )
        )
    }

    @Test
    fun liteRuntimeDoesNotOfferAnUnusableLocalModelDownload() {
        assertFalse(
            KeylessSetupPromptPolicy.shouldOfferLocalModelSetup(
                failure("gemini_nano", ProviderFailureKind.UNSUPPORTED_CAPABILITY),
                localRuntimeAvailable = false,
                localModelAvailable = false,
                alreadyPrompted = false
            )
        )
    }

    @Test
    fun firstRunSetupIsOfferedWhenFullRuntimeHasNoModelAndPromptWasNotHandled() {
        assertTrue(KeylessSetupPromptPolicy.shouldOfferFirstRunLocalModelSetup(true, false, false))
    }

    @Test
    fun firstRunSetupIsNotOfferedWhenModelExistsOrOwnerAlreadyHandledPrompt() {
        assertFalse(KeylessSetupPromptPolicy.shouldOfferFirstRunLocalModelSetup(true, true, false))
        assertFalse(KeylessSetupPromptPolicy.shouldOfferFirstRunLocalModelSetup(true, false, true))
        assertFalse(KeylessSetupPromptPolicy.shouldOfferFirstRunLocalModelSetup(false, false, false))
    }

    @Test
    fun downloadableGeminiNanoDoesNotOfferQwenSetup() {
        assertFalse(
            KeylessSetupPromptPolicy.shouldOfferLocalModelSetup(
                failure("gemini_nano", ProviderFailureKind.ON_DEVICE_MODEL_SETUP_REQUIRED),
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

}
