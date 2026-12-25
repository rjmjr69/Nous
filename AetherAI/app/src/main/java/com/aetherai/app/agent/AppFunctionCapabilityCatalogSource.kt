package com.aetherai.app.agent

/**
 * Projects the small, explicitly exposed NOUS AppFunctions surface into the unified catalog.
 * The caller supplies the live result of NousAppFunctionExposurePolicy and a separate authorization
 * gate (Android 16+, feature enabled, owner session active, non-guest). This class repeats the
 * safety filters so an accidental caller cannot expose a write-capable or paid tool.
 */
class AppFunctionCapabilityCatalogSource(
    private val eligibleTools: () -> List<AgentToolSpec>,
    private val isExposureAuthorized: () -> Boolean,
    private val explicitlyAllowlistedNames: Set<String> = DEFAULT_ALLOWLIST
) : CapabilityCatalogSource {
    override val sourceId: String = "appfunctions"

    override fun snapshot(): Collection<CapabilityDescriptor> {
        if (!isExposureAuthorized() || explicitlyAllowlistedNames.isEmpty()) return emptyList()
        return eligibleTools().asSequence()
            .filter { it.name in explicitlyAllowlistedNames }
            .filter { it.availability == AgentToolAvailability.AVAILABLE }
            .filter { it.risk == AgentActionRisk.READ_ONLY }
            .filter { it.cost == CapabilityCost.FREE && it.estimatedCostMicros == 0L }
            .filter { it.capabilityRequirements.isEmpty() }
            .filter { it.requiredConnections.isEmpty() && it.requiredPermissions.isEmpty() }
            .distinctBy { it.name }
            .map { tool ->
                CapabilityDescriptor(
                    id = "appfunction.nous.${tool.name.removePrefix("nous.")}",
                    title = tool.name,
                    description = tool.description,
                    tags = tool.capabilityTags.ifEmpty { setOf("research", "read") },
                    state = CapabilityState.READY,
                    risk = CapabilityRisk.READ_ONLY,
                    cost = CapabilityCost.FREE,
                    source = CapabilitySource.APP_FUNCTION,
                    publisherId = "nous",
                    protocol = CapabilityProtocol.APP_FUNCTIONS,
                    executionLocation = CapabilityExecutionLocation.DEVICE,
                    dataEgress = when (tool.name) {
                        "nous.web_search", "nous.fetch_source_preview" -> CapabilityDataEgress.OWNER_DATA_ALLOWED
                        else -> CapabilityDataEgress.LOCAL_ONLY
                    },
                    trust = CapabilityTrust.BUILT_IN,
                    supportedModalities = setOf("text"),
                    idempotent = true
                )
            }
            .toList()
    }

    companion object {
        val DEFAULT_ALLOWLIST: Set<String> = setOf(
            "nous.web_search",
            "nous.fetch_source_preview"
        )
    }
}
