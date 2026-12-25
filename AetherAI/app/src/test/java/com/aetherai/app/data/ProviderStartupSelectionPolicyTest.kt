package com.aetherai.app.data

import org.junit.Assert.assertEquals
import org.junit.Test

class ProviderStartupSelectionPolicyTest {
    @Test
    fun freshInstallDefaultsToKeylessGeminiNano() {
        assertEquals(
            "gemini_nano",
            ProviderCatalog.resolveStartupProvider(savedProviderId = null, configuredKeys = emptyMap())
        )
    }

    @Test
    fun savedCloudProviderWithoutItsCredentialFallsBackToKeylessNano() {
        assertEquals(
            "gemini_nano",
            ProviderCatalog.resolveStartupProvider(savedProviderId = "gemini", configuredKeys = emptyMap())
        )
    }

    @Test
    fun missingSelectedCredentialDoesNotSilentlySwitchToAnotherCloudProvider() {
        assertEquals(
            "gemini_nano",
            ProviderCatalog.resolveStartupProvider(
                savedProviderId = "gemini",
                configuredKeys = mapOf("openrouter" to "already-configured-key")
            )
        )
    }

    @Test
    fun selectedCloudProviderWithCredentialIsPreserved() {
        assertEquals(
            "openrouter",
            ProviderCatalog.resolveStartupProvider(
                savedProviderId = "openrouter",
                configuredKeys = mapOf("openrouter" to "already-configured-key")
            )
        )
    }

    @Test
    fun savedKeylessLocalProviderIsPreservedWhenFullRuntimeExists() {
        assertEquals(
            "local_device",
            ProviderCatalog.resolveStartupProvider(
                savedProviderId = "local_device",
                configuredKeys = emptyMap(),
                localRuntimeAvailable = true
            )
        )
    }

    @Test
    fun LiteRuntimeFallsBackFromSavedLocalProviderToGeminiNano() {
        assertEquals(
            "gemini_nano",
            ProviderCatalog.resolveStartupProvider(
                savedProviderId = "local_device",
                configuredKeys = emptyMap(),
                localRuntimeAvailable = false
            )
        )
    }

    @Test
    fun unknownSavedProviderFallsBackToKeylessNano() {
        assertEquals(
            "gemini_nano",
            ProviderCatalog.resolveStartupProvider(savedProviderId = "retired-provider", configuredKeys = emptyMap())
        )
    }

    @Test
    fun unsetProviderPreferenceUsesAnAlreadyConfiguredCloudProvider() {
        assertEquals(
            "gemini",
            ProviderCatalog.resolveStartupProvider(
                savedProviderId = null,
                configuredKeys = mapOf("gemini" to "owner-key")
            )
        )
    }

    @Test
    fun explicitUnconfiguredProviderDoesNotSilentlySwitchToAnotherCloudProvider() {
        assertEquals(
            "gemini_nano",
            ProviderCatalog.resolveStartupProvider(
                savedProviderId = "openrouter",
                configuredKeys = mapOf("gemini" to "owner-key")
            )
        )
    }

    @Test
    fun noSavedProviderAndNoCredentialsStillDefaultsToKeylessNano() {
        assertEquals(
            "gemini_nano",
            ProviderCatalog.resolveStartupProvider(savedProviderId = null, configuredKeys = emptyMap())
        )
    }

    @Test
    fun localModelPickerDoesNotAdvertiseUnimplementedDownloadModels() {
        assertEquals(
            listOf("auto-local"),
            ProviderCatalog.byId("local_device").presetModels.map { it.id }
        )
    }


    @Test
    fun savedOwnerFallbackDisabledIsNeverOverriddenByAutomaticRecovery() {
        assertEquals(
            false,
            OwnerFallbackPolicy.resolve(savedOwnerChoice = false, automaticRecoveryDefault = true)
        )
    }

    @Test
    fun savedOwnerFallbackEnabledRemainsEnabled() {
        assertEquals(
            true,
            OwnerFallbackPolicy.resolve(savedOwnerChoice = true, automaticRecoveryDefault = false)
        )
    }

    @Test
    fun automaticRecoveryIsEnabledWhenOwnerHasNotSavedAFallbackChoice() {
        assertEquals(
            true,
            OwnerFallbackPolicy.resolve(savedOwnerChoice = null, automaticRecoveryDefault = true)
        )
    }
}
