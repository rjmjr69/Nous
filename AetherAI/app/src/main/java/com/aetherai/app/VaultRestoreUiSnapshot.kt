package com.aetherai.app

import com.aetherai.app.data.LinkedProviderAccount

data class VaultRestoreUiSnapshot(
    val providerKeys: Map<String, String>,
    val linkedAccounts: Map<String, LinkedProviderAccount>,
    val selectedProvider: String,
    val providerModels: Map<String, String>,
    val customEndpointUrl: String,
    val upgradeServiceUrl: String,
    val instructions: String,
    val voiceStyle: String,
    val attitudeStyle: String,
    val personalityPreset: String,
    val responseStyle: String,
    val proactiveFollowUps: Boolean,
    val allowAdultContent: Boolean,
    val tipsEnabled: Boolean,
    val webSearch: Boolean,
    val freeOnlyMode: Boolean,
    val routingMode: String,
    val automaticFallback: Boolean,
    val allowPaidApi: Boolean,
    val fallbackOrder: List<String>,
    val themeMode: String,
    val textScale: Float,
    val accentColor: String
)
