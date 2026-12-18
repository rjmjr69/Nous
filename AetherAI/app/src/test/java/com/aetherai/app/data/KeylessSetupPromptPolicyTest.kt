package com.aetherai.app.data

import org.junit.Assert.assertEquals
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
    fun firstRunFullInstallOffersLocalModelSetupWhenNoModelExists() {
        assertTrue(
            KeylessSetupPromptPolicy.shouldOfferFirstRunLocalModelSetup(
                localRuntimeAvailable = true,
                localModelAvailable = false,
                alreadyPrompted = false
            )
        )
    }

    @Test
    fun firstRunDoesNotOfferSetupWhenModelAlreadyExists() {
        assertFalse(
            KeylessSetupPromptPolicy.shouldOfferFirstRunLocalModelSetup(
                localRuntimeAvailable = true,
                localModelAvailable = true,
                alreadyPrompted = false
            )
        )
    }

    @Test
    fun firstRunDoesNotRepeatDismissedSetupPrompt() {
        assertFalse(
            KeylessSetupPromptPolicy.shouldOfferFirstRunLocalModelSetup(
                localRuntimeAvailable = true,
                localModelAvailable = false,
                alreadyPrompted = true
            )
        )
    }

    @Test
    fun LiteInstallDoesNotOfferUnavailableLocalRuntimeSetup() {
        assertFalse(
            KeylessSetupPromptPolicy.shouldOfferFirstRunLocalModelSetup(
                localRuntimeAvailable = false,
                localModelAvailable = false,
                alreadyPrompted = false
            )
        )
    }

    @Test
    fun firstRunLiteOffersProviderSetupWhenNoCredentialedProviderExists() {
        assertTrue(
            KeylessSetupPromptPolicy.shouldOfferFirstRunLiteProviderSetup(
                localRuntimeAvailable = false,
                hasConfiguredProvider = false,
                alreadyPrompted = false
            )
        )
    }

    @Test
    fun firstRunLiteDoesNotPromptWhenProviderIsAlreadyConfigured() {
        assertFalse(
            KeylessSetupPromptPolicy.shouldOfferFirstRunLiteProviderSetup(
                localRuntimeAvailable = false,
                hasConfiguredProvider = true,
                alreadyPrompted = false
            )
        )
    }

    @Test
    fun firstRunLiteDoesNotRepeatDismissedProviderSetupPrompt() {
        assertFalse(
            KeylessSetupPromptPolicy.shouldOfferFirstRunLiteProviderSetup(
                localRuntimeAvailable = false,
                hasConfiguredProvider = false,
                alreadyPrompted = true
            )
        )
    }

    @Test
    fun FullInstallUsesLocalModelSetupInsteadOfLiteProviderPrompt() {
        assertFalse(
            KeylessSetupPromptPolicy.shouldOfferFirstRunLiteProviderSetup(
                localRuntimeAvailable = true,
                hasConfiguredProvider = false,
                alreadyPrompted = false
            )
        )
    }

    @Test
    fun refreshedFullSetupPromptUsesNewPreferenceGeneration() {
        // A previously dismissed v2 prompt must not suppress the revised setup offer after upgrade.
        assertEquals(
            "keyless_local_setup_prompt_seen_v3",
            KeylessSetupPromptPolicy.FULL_SETUP_PROMPT_SEEN_KEY
        )
        assertTrue(
            KeylessSetupPromptPolicy.shouldOfferFirstRunLocalModelSetup(
                localRuntimeAvailable = true,
                localModelAvailable = false,
                alreadyPrompted = false
            )
        )
    }

}
