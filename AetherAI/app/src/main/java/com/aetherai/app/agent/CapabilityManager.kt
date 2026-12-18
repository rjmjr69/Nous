package com.aetherai.app.agent

import java.net.URI

/**
 * App-owned capability catalog and deterministic gap resolver.
 * This layer describes capabilities; it never executes tools or grants permissions.
 */
enum class CapabilityState {
    READY,
    DISABLED,
    NEEDS_CONNECTION,
    NEEDS_PERMISSION,
    TEMPORARILY_UNAVAILABLE,
    ALTERNATIVE_AVAILABLE,
    NEEDS_MODULE,
    NEEDS_IMPLEMENTATION,
    BLOCKED_BY_POLICY_OR_LAW,
    NOT_FEASIBLE,
    NEEDS_OWNER_DECISION
}

enum class CapabilityRisk { READ_ONLY, LOCAL_WRITE, EXTERNAL_WRITE, DESTRUCTIVE, FINANCIAL }
enum class CapabilityCost { FREE, FREE_TIER_LIMITED, PAID, UNKNOWN }

/** Origin and transport are descriptive metadata, never an execution grant. */
enum class CapabilitySource {
    BUILT_IN_TOOL, MODEL_PROVIDER, LOCAL_AGENT, MCP_TOOL, A2A_AGENT,
    APP_FUNCTION, ANDROID_INTENT, CONNECTED_SERVICE
}
enum class CapabilityProtocol { NATIVE, MODEL_API, MCP, A2A, APP_FUNCTIONS, ANDROID_INTENT, HTTPS_API }
enum class CapabilityExecutionLocation { DEVICE, LOCAL_NETWORK, REMOTE }
/** Ordered from least to most data leaving the device. UNKNOWN never qualifies for an automatic remote route. */
enum class CapabilityDataEgress { LOCAL_ONLY, PUBLIC_DATA_ONLY, OWNER_DATA_ALLOWED, SENSITIVE_DATA_ALLOWED, UNKNOWN }
enum class CapabilityTrust { BUILT_IN, OWNER_APPROVED, REVIEW_REQUIRED, BLOCKED }

data class CapabilityDescriptor(
    val id: String,
    val title: String,
    val description: String,
    val tags: Set<String>,
    val state: CapabilityState,
    val risk: CapabilityRisk = CapabilityRisk.READ_ONLY,
    val cost: CapabilityCost = CapabilityCost.FREE,
    val requiredConnections: Set<String> = emptySet(),
    val requiredPermissions: Set<String> = emptySet(),
    val moduleId: String? = null,
    val alternativeFor: Set<String> = emptySet(),
    val source: CapabilitySource = CapabilitySource.BUILT_IN_TOOL,
    val publisherId: String? = null,
    val protocol: CapabilityProtocol = CapabilityProtocol.NATIVE,
    val protocolVersion: String? = null,
    val endpointOrigin: String? = null,
    val endpointFingerprint: String? = null,
    val executionLocation: CapabilityExecutionLocation = CapabilityExecutionLocation.DEVICE,
    val dataEgress: CapabilityDataEgress = if (executionLocation == CapabilityExecutionLocation.DEVICE) CapabilityDataEgress.LOCAL_ONLY else CapabilityDataEgress.UNKNOWN,
    val trust: CapabilityTrust = CapabilityTrust.BUILT_IN,
    val requiredAuthScopes: Set<String> = emptySet(),
    val supportedModalities: Set<String> = setOf("text"),
    val estimatedLatencyMillis: Long? = null,
    val lastVerifiedAtMillis: Long? = null,
    val idempotent: Boolean = false
) {
    init {
        require(id.matches(Regex("[a-z][a-z0-9_.-]{1,63}")))
        require(title.isNotBlank() && description.isNotBlank())
        require(tags.none { it.isBlank() })
        require(moduleId == null || moduleId.isNotBlank())
        require(publisherId == null || publisherId.isNotBlank())
        require(protocolVersion == null || protocolVersion.isNotBlank())
        require(endpointOrigin == null || endpointOrigin.isNotBlank())
        require(executionLocation != CapabilityExecutionLocation.REMOTE || isValidHttpsOrigin(endpointOrigin)) {
            "Remote capability endpoints must be valid HTTPS origins without credentials, paths, queries or fragments."
        }
        require(endpointFingerprint == null || endpointOrigin != null) {
            "An endpoint fingerprint must be bound to an endpoint origin."
        }
        require(endpointFingerprint == null || endpointFingerprint.length in 8..256)
        require(requiredAuthScopes.none { it.isBlank() })
        require(supportedModalities.none { it.isBlank() })
        require(estimatedLatencyMillis == null || estimatedLatencyMillis >= 0L)
        require(lastVerifiedAtMillis == null || lastVerifiedAtMillis >= 0L)
        require(executionLocation != CapabilityExecutionLocation.REMOTE || dataEgress != CapabilityDataEgress.LOCAL_ONLY) {
            "A remote capability cannot claim a local-only data boundary."
        }
        require(executionLocation != CapabilityExecutionLocation.REMOTE || trust != CapabilityTrust.BUILT_IN) {
            "Remote capabilities must be explicitly owner-approved or held for review."
        }
        if (executionLocation == CapabilityExecutionLocation.REMOTE &&
            protocol in setOf(CapabilityProtocol.MCP, CapabilityProtocol.A2A)) {
            require(!protocolVersion.isNullOrBlank()) {
                "Remote MCP/A2A capabilities must declare the protocol version they were reviewed against."
            }
            require(!endpointFingerprint.isNullOrBlank()) {
                "Remote MCP/A2A capabilities must be bound to a reviewed endpoint fingerprint."
            }
        }
    }
}

data class CapabilityRequirement(
    val id: String,
    val goal: String,
    val tags: Set<String>,
    val allowLimitedFreeTier: Boolean = true,
    val paidUseAuthorized: Boolean = false,
    val requireLocalExecution: Boolean = false,
    val allowedSources: Set<CapabilitySource> = emptySet(),
    val requiredModalities: Set<String> = emptySet(),
    val maximumRisk: CapabilityRisk? = null,
    val maximumDataEgress: CapabilityDataEgress? = null,
    val maximumLatencyMillis: Long? = null
) {
    init {
        require(id.isNotBlank() && goal.isNotBlank())
        require(tags.isNotEmpty() && tags.none { it.isBlank() })
        require(requiredModalities.none { it.isBlank() })
        require(maximumLatencyMillis == null || maximumLatencyMillis >= 0L)
    }
}

enum class CapabilityResolutionKind {
    READY,
    NEEDS_OWNER_ACTION,
    TEMPORARILY_UNAVAILABLE,
    ALTERNATIVE_AVAILABLE,
    NEEDS_MODULE,
    NEEDS_IMPLEMENTATION,
    BLOCKED,
    NOT_FEASIBLE
}

data class CapabilityResolution(
    val requirementId: String,
    val kind: CapabilityResolutionKind,
    val selected: CapabilityDescriptor? = null,
    val alternatives: List<CapabilityDescriptor> = emptyList(),
    val missingTags: Set<String> = emptySet(),
    val explanation: String
)

/** Deterministic, side-effect-free resolver. It cannot authorize paid routes or blocked tools. */
class CapabilityGapAnalyzer {
    fun analyze(
        requirement: CapabilityRequirement,
        catalog: Collection<CapabilityDescriptor>
    ): CapabilityResolution {
        val relevant = catalog
            .map { it to it.tags.intersect(requirement.tags).size }
            .filter { it.second > 0 }
            .sortedWith(compareByDescending<Pair<CapabilityDescriptor, Int>> { it.second }
                .thenBy { statePriority(it.first.state) }
                .thenBy { it.first.executionLocation.ordinal }
                .thenBy { it.first.dataEgress.ordinal }
                .thenBy { it.first.cost.ordinal }
                .thenBy { it.first.estimatedLatencyMillis ?: Long.MAX_VALUE }
                .thenBy { it.first.id })

        val eligible = relevant.filter { (capability, _) ->
            meetsNonTrustRequirements(capability, requirement) &&
                (capability.executionLocation != CapabilityExecutionLocation.REMOTE ||
                    capability.trust == CapabilityTrust.OWNER_APPROVED) &&
                capability.state != CapabilityState.BLOCKED_BY_POLICY_OR_LAW &&
                capability.state != CapabilityState.NOT_FEASIBLE &&
                (capability.cost != CapabilityCost.PAID || requirement.paidUseAuthorized) &&
                (capability.cost != CapabilityCost.UNKNOWN || requirement.paidUseAuthorized) &&
                (requirement.allowLimitedFreeTier || capability.cost != CapabilityCost.FREE_TIER_LIMITED)
        }

        val ready = eligible.firstOrNull { it.first.state == CapabilityState.READY }
        if (ready != null) {
            return CapabilityResolution(requirement.id, CapabilityResolutionKind.READY, ready.first,
                explanation = "A ready capability matches the requested goal.")
        }

        val candidate = eligible.firstOrNull()?.first
        if (candidate != null) {
            val kind = when (candidate.state) {
                CapabilityState.DISABLED,
                CapabilityState.NEEDS_CONNECTION,
                CapabilityState.NEEDS_PERMISSION,
                CapabilityState.NEEDS_OWNER_DECISION -> CapabilityResolutionKind.NEEDS_OWNER_ACTION
                CapabilityState.TEMPORARILY_UNAVAILABLE -> CapabilityResolutionKind.TEMPORARILY_UNAVAILABLE
                CapabilityState.ALTERNATIVE_AVAILABLE -> CapabilityResolutionKind.ALTERNATIVE_AVAILABLE
                CapabilityState.NEEDS_MODULE -> CapabilityResolutionKind.NEEDS_MODULE
                CapabilityState.NEEDS_IMPLEMENTATION -> CapabilityResolutionKind.NEEDS_IMPLEMENTATION
                CapabilityState.BLOCKED_BY_POLICY_OR_LAW -> CapabilityResolutionKind.BLOCKED
                CapabilityState.NOT_FEASIBLE -> CapabilityResolutionKind.NOT_FEASIBLE
                CapabilityState.READY -> CapabilityResolutionKind.READY
            }
            val alternatives = eligible.drop(1).map { it.first }
            return CapabilityResolution(requirement.id, kind, candidate, alternatives,
                explanation = explanationFor(candidate.state))
        }

        val needsReview = relevant.firstOrNull { (capability, _) ->
            capability.executionLocation == CapabilityExecutionLocation.REMOTE &&
                capability.trust == CapabilityTrust.REVIEW_REQUIRED &&
                meetsNonTrustRequirements(capability, requirement)
        }?.first
        if (needsReview != null) {
            return CapabilityResolution(requirement.id, CapabilityResolutionKind.NEEDS_OWNER_ACTION, needsReview,
                explanation = "A matching capability exists, but its publisher or endpoint has not been approved by the owner.")
        }

        val unknownEgress = relevant.firstOrNull { (capability, _) ->
            capability.executionLocation == CapabilityExecutionLocation.REMOTE &&
                capability.dataEgress == CapabilityDataEgress.UNKNOWN &&
                meetsNonTrustRequirements(capability, requirement, ignoreDataEgress = true)
        }?.first
        if (unknownEgress != null) {
            return CapabilityResolution(requirement.id, CapabilityResolutionKind.NEEDS_OWNER_ACTION, unknownEgress,
                explanation = "The remote capability's data handling is unknown; it cannot be selected until reviewed.")
        }

        val blocked = relevant.firstOrNull { (capability, _) ->
            val candidateForConstraintCheck = capability.copy(
                state = if (capability.state == CapabilityState.BLOCKED_BY_POLICY_OR_LAW) {
                    CapabilityState.NEEDS_OWNER_DECISION
                } else capability.state,
                trust = if (capability.trust == CapabilityTrust.BLOCKED) {
                    CapabilityTrust.REVIEW_REQUIRED
                } else capability.trust
            )
            (capability.trust == CapabilityTrust.BLOCKED ||
                capability.state == CapabilityState.BLOCKED_BY_POLICY_OR_LAW) &&
                meetsNonTrustRequirements(candidateForConstraintCheck, requirement)
        }?.first
        if (blocked != null) {
            return CapabilityResolution(requirement.id, CapabilityResolutionKind.BLOCKED, blocked,
                explanation = "The matching route is blocked by policy or law; it will not be bypassed.")
        }
        val paidOnly = relevant.firstOrNull { (capability, _) ->
            (capability.cost == CapabilityCost.PAID || capability.cost == CapabilityCost.UNKNOWN) &&
                meetsNonTrustRequirements(capability, requirement)
        }?.first
        if (paidOnly != null && !requirement.paidUseAuthorized) {
            return CapabilityResolution(requirement.id, CapabilityResolutionKind.NEEDS_OWNER_ACTION, paidOnly,
                explanation = "The matching route may incur charges or has unknown cost; explicit owner authorization is required before use.")
        }
        val remoteOnly = relevant.firstOrNull { (capability, _) ->
            requirement.requireLocalExecution &&
                capability.executionLocation == CapabilityExecutionLocation.REMOTE &&
                meetsNonTrustRequirements(capability, requirement.copy(requireLocalExecution = false))
        }?.first
        if (remoteOnly != null) {
            return CapabilityResolution(requirement.id, CapabilityResolutionKind.NOT_FEASIBLE,
                explanation = "Only remote capabilities match, but this task requires local execution.")
        }
        val needsImplementation = relevant.firstOrNull { (capability, _) ->
            capability.state == CapabilityState.NEEDS_IMPLEMENTATION &&
                meetsNonTrustRequirements(
                    capability,
                    requirement,
                    allowNeedsImplementation = true
                ) &&
                (capability.executionLocation != CapabilityExecutionLocation.REMOTE ||
                    capability.trust == CapabilityTrust.OWNER_APPROVED) &&
                (capability.cost != CapabilityCost.PAID || requirement.paidUseAuthorized) &&
                (capability.cost != CapabilityCost.UNKNOWN || requirement.paidUseAuthorized) &&
                (requirement.allowLimitedFreeTier || capability.cost != CapabilityCost.FREE_TIER_LIMITED)
        }?.first
        if (needsImplementation != null) {
            return CapabilityResolution(
                requirement.id,
                CapabilityResolutionKind.NEEDS_IMPLEMENTATION,
                selected = needsImplementation,
                explanation = "A matching capability is registered, but its host-owned execution adapter is not implemented."
            )
        }

        val missing = requirement.tags - catalog.flatMap { it.tags }.toSet()
        val explanation = if (missing.isEmpty()) {
            "Matching capabilities are registered, but none satisfy all requested risk, modality, latency, data-egress or execution constraints."
        } else {
            "Missing capabilities: " + missing.joinToString()
        }
        return CapabilityResolution(requirement.id, CapabilityResolutionKind.NEEDS_IMPLEMENTATION,
            missingTags = missing,
            explanation = explanation)
    }

    private fun meetsNonTrustRequirements(
        capability: CapabilityDescriptor,
        requirement: CapabilityRequirement,
        ignoreDataEgress: Boolean = false,
        allowNeedsImplementation: Boolean = false
    ): Boolean {
        if (capability.trust == CapabilityTrust.BLOCKED ||
            capability.state == CapabilityState.BLOCKED_BY_POLICY_OR_LAW ||
            capability.state == CapabilityState.NOT_FEASIBLE ||
            (capability.state == CapabilityState.NEEDS_IMPLEMENTATION && !allowNeedsImplementation)) return false
        if (requirement.requireLocalExecution && capability.executionLocation == CapabilityExecutionLocation.REMOTE) return false
        if (requirement.allowedSources.isNotEmpty() && capability.source !in requirement.allowedSources) return false
        if (requirement.requiredModalities.isNotEmpty() &&
            !capability.supportedModalities.containsAll(requirement.requiredModalities)) return false
        if (requirement.maximumRisk != null && capability.risk.ordinal > requirement.maximumRisk.ordinal) return false
        if (!ignoreDataEgress && requirement.maximumDataEgress != null &&
            (capability.dataEgress == CapabilityDataEgress.UNKNOWN ||
                capability.dataEgress.ordinal > requirement.maximumDataEgress.ordinal)) return false
        if (requirement.maximumLatencyMillis != null &&
            (capability.estimatedLatencyMillis == null ||
                capability.estimatedLatencyMillis > requirement.maximumLatencyMillis)) return false
        if (!ignoreDataEgress && capability.executionLocation == CapabilityExecutionLocation.REMOTE &&
            capability.dataEgress == CapabilityDataEgress.UNKNOWN) return false
        return true
    }

    private fun statePriority(state: CapabilityState): Int = when (state) {
        CapabilityState.READY -> 0
        CapabilityState.ALTERNATIVE_AVAILABLE -> 1
        CapabilityState.DISABLED -> 2
        CapabilityState.NEEDS_CONNECTION -> 3
        CapabilityState.NEEDS_PERMISSION -> 4
        CapabilityState.TEMPORARILY_UNAVAILABLE -> 5
        CapabilityState.NEEDS_MODULE -> 6
        CapabilityState.NEEDS_OWNER_DECISION -> 7
        CapabilityState.NEEDS_IMPLEMENTATION -> 8
        CapabilityState.BLOCKED_BY_POLICY_OR_LAW -> 9
        CapabilityState.NOT_FEASIBLE -> 10
    }

    private fun explanationFor(state: CapabilityState): String = when (state) {
        CapabilityState.DISABLED -> "A matching capability exists but is disabled."
        CapabilityState.NEEDS_CONNECTION -> "A matching capability exists but needs an account connection."
        CapabilityState.NEEDS_PERMISSION -> "A matching capability exists but needs an owner-granted permission."
        CapabilityState.TEMPORARILY_UNAVAILABLE -> "A matching capability is temporarily unavailable."
        CapabilityState.ALTERNATIVE_AVAILABLE -> "A legitimate alternative capability is available."
        CapabilityState.NEEDS_MODULE -> "A matching optional module is available but not installed."
        CapabilityState.NEEDS_IMPLEMENTATION -> "The capability needs implementation work."
        CapabilityState.NEEDS_OWNER_DECISION -> "A matching capability requires an owner decision."
        CapabilityState.READY -> "A ready capability matches the requested goal."
        CapabilityState.BLOCKED_BY_POLICY_OR_LAW -> "The matching route is blocked by policy or law."
        CapabilityState.NOT_FEASIBLE -> "No technically feasible route is currently available."
    }
}

/** Reviewable proposal only. Creating a proposal never installs or activates code. */
data class CapabilityProposal(
    val id: String,
    val capabilityId: String,
    val summary: String,
    val implementationPlan: List<String>,
    val permissions: Set<String>,
    val dataAccess: Set<String>,
    val networkDestinations: Set<String>,
    val cost: CapabilityCost,
    val acceptanceCriteria: List<String>,
    val rollbackPlan: String,
    val requiresOwnerApproval: Boolean = true
) {
    init {
        require(id.isNotBlank() && capabilityId.isNotBlank() && summary.isNotBlank())
        require(implementationPlan.isNotEmpty() && implementationPlan.all { it.isNotBlank() })
        require(acceptanceCriteria.isNotEmpty() && acceptanceCriteria.all { it.isNotBlank() })
        require(rollbackPlan.isNotBlank())
        require(cost != CapabilityCost.PAID || requiresOwnerApproval) {
            "Paid capability proposals must require explicit owner approval."
        }
    }
}

private fun isValidHttpsOrigin(raw: String?): Boolean {
    if (raw.isNullOrBlank()) return false
    val uri = runCatching { URI(raw) }.getOrNull() ?: return false
    return uri.isAbsolute &&
        uri.scheme.equals("https", ignoreCase = true) &&
        !uri.host.isNullOrBlank() &&
        (uri.port == -1 || uri.port in 1..65535) &&
        uri.rawUserInfo == null &&
        uri.rawPath.orEmpty() in setOf("", "/") &&
        uri.rawQuery == null &&
        uri.rawFragment == null
}
