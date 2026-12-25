package com.aetherai.app.agent

import com.aetherai.app.data.ModelBillingTier
import com.aetherai.app.data.ModelPreset
import com.aetherai.app.data.NousSecurityHardening
import com.aetherai.app.data.ProviderCatalog
import com.aetherai.app.data.ProviderSpec
import java.net.URI
import java.util.Locale

/**
 * Projects the built-in model/provider catalog into capability metadata.
 *
 * Availability, owner trust and data egress are supplied by the host at snapshot time;
 * the static provider catalog alone is never treated as proof that a key, free tier,
 * endpoint or route is configured and healthy.
 */
/**
 * Projects provider metadata without assuming that a configured provider makes every preset ready.
 * The host supplies exact configured model IDs and, where needed, a per-model runtime readiness callback.
 * Remote providers and Android-managed models remain unavailable unless their exact state is supplied.
 */
class ProviderCatalogCapabilitySource(
    private val stateForModel: ((ProviderSpec, ModelPreset) -> CapabilityState)? = null,
    configuredModelIds: Map<String, Set<String>> = emptyMap(),
    private val trustForProvider: (ProviderSpec) -> CapabilityTrust = {
        if (it.id in setOf("local_device", "gemini_nano")) CapabilityTrust.BUILT_IN else CapabilityTrust.REVIEW_REQUIRED
    },
    private val dataEgressForProvider: (ProviderSpec) -> CapabilityDataEgress = {
        if (it.id in setOf("local_device", "gemini_nano")) CapabilityDataEgress.LOCAL_ONLY else CapabilityDataEgress.UNKNOWN
    },
    private val endpointOriginForProvider: (ProviderSpec) -> String? = ::defaultEndpointOrigin,
    private val endpointFingerprintForProvider: (ProviderSpec) -> String? = { null }
) : CapabilityCatalogSource {
    private val configuredModelIds = configuredModelIds.mapValues { (_, ids) ->
        ids.map(String::trim).filter(String::isNotBlank).toSortedSet()
    }

    override val sourceId: String = "provider_catalog"

    override fun snapshot(): Collection<CapabilityDescriptor> =
        ProviderCatalog.builtIn.flatMap { provider ->
            val local = provider.id in setOf("local_device", "gemini_nano")
            val endpoint = if (local) null else endpointOriginForProvider(provider)
            if (!local && endpoint.isNullOrBlank()) {
                emptyList()
            } else {
                val presetModels = provider.presetModels.ifEmpty {
                    listOf(ModelPreset(provider.defaultModel, provider.displayName, provider.isFreeTierDefault))
                }
                val additionalModels = configuredModelIds[provider.id].orEmpty()
                    .sorted()
                    .filterNot { configuredId -> presetModels.any { it.id == configuredId } }
                    .map { configuredId -> ModelPreset(configuredId, configuredId, isFreeTier = local) }
                (presetModels + additionalModels).map { model ->
                    val configured = model.id in configuredModelIds[provider.id].orEmpty()
                    val modelState = stateForModel?.invoke(provider, model) ?: when {
                        provider.id == "local_device" && configured -> CapabilityState.READY
                        provider.id in setOf("local_device", "gemini_nano") -> CapabilityState.NEEDS_MODULE
                        else -> CapabilityState.NEEDS_CONNECTION
                    }
                    providerCapability(provider, model, local, endpoint, modelState)
                }
            }
        }

    private fun providerCapability(
        provider: ProviderSpec,
        model: ModelPreset,
        local: Boolean,
        endpoint: String?,
        modelState: CapabilityState
    ): CapabilityDescriptor {
        val modelId = model.id.trim()
        val safeModel = modelId.lowercase(Locale.ROOT)
            .replace(Regex("[^a-z0-9_.-]+"), "-")
            .trim('-')
            .take(32)
            .ifBlank { "default" }
        val suffix = modelId.hashCode().toUInt().toString(16)
        val images = ProviderCatalog.supportsImagesForModel(provider.id, modelId)
        val tags = buildSet {
            add("chat")
            add("reasoning")
            add("text")
            add("provider_${provider.id}")
            if (images) add("image")
            if (provider.supportsWebSearch) add("web_search")
            if (modelId.contains("code", ignoreCase = true) || modelId.contains("coder", ignoreCase = true)) add("coding")
        }
        val cost = if (local) {
            CapabilityCost.FREE
        } else {
            when (NousSecurityHardening.classifyModelBillingTier(provider.id, modelId)) {
                ModelBillingTier.FREE -> CapabilityCost.FREE_TIER_LIMITED
                ModelBillingTier.PAID -> CapabilityCost.PAID
                ModelBillingTier.UNKNOWN -> CapabilityCost.UNKNOWN
            }
        }
        return CapabilityDescriptor(
            id = "provider.${provider.id}.${safeModel}-${suffix}",
            title = "${provider.displayName}: ${model.label}",
            description = "Model capability for chat and reasoning through ${provider.displayName}.",
            tags = tags,
            state = modelState,
            risk = CapabilityRisk.READ_ONLY,
            cost = cost,
            requiredConnections = if (provider.requiresApiKey) setOf(provider.id) else emptySet(),
            source = if (local) CapabilitySource.LOCAL_AGENT else CapabilitySource.MODEL_PROVIDER,
            publisherId = provider.id,
            protocol = if (local) CapabilityProtocol.NATIVE else CapabilityProtocol.MODEL_API,
            protocolVersion = if (local) null else "provider-adapter",
            endpointOrigin = endpoint,
            endpointFingerprint = if (local) null else endpointFingerprintForProvider(provider),
            executionLocation = if (local) CapabilityExecutionLocation.DEVICE else CapabilityExecutionLocation.REMOTE,
            dataEgress = dataEgressForProvider(provider),
            trust = trustForProvider(provider),
            supportedModalities = buildSet {
                add("text")
                if (images) add("image")
                if (provider.supportsWebSearch) add("web_search")
            },
            idempotent = true
        )
    }

    companion object {
        private fun defaultEndpointOrigin(provider: ProviderSpec): String? {
            val knownUrl = provider.chatCompletionsUrl.takeIf { it.isNotBlank() } ?: when (provider.id) {
                "gemini" -> "https://generativelanguage.googleapis.com"
                "anthropic" -> "https://api.anthropic.com"
                else -> null
            }
            return runCatching {
                val uri = URI(knownUrl ?: return null)
                val scheme = uri.scheme?.lowercase(Locale.ROOT)
                val host = uri.host?.lowercase(Locale.ROOT)
                if (scheme != "https" || host.isNullOrBlank()) null else "https://$host"
            }.getOrNull()
        }
    }
}
