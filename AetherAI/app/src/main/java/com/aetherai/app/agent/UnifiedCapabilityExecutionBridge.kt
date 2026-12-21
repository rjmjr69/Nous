package com.aetherai.app.agent

/**
 * Result of routing a catalog selection into the trusted task executor.
 * A null execution means no handler was invoked; refusalReason explains why.
 */
data class CapabilityExecutionOutcome(
    val resolution: CapabilityResolution,
    val execution: AgentTaskExecutionResult? = null,
    val refusalReason: String? = null
)

/**
 * Narrow first adapter from the unified metadata catalog to NOUS's built-in native tools.
 *
 * Catalog metadata is not an execution grant. Every dispatch takes a fresh snapshot, requires
 * the exact selected capability to match the current registry projection, checks the active
 * owner, and delegates all action execution to AgentTaskExecutor/AgentToolRegistry.
 *
 * Remote MCP/A2A, provider, AppFunctions and connected-service descriptors intentionally remain
 * unsupported here until their own host-authored adapters and policy checks are implemented.
 */
class UnifiedCapabilityExecutionBridge(
    private val catalogProvider: () -> CapabilityCatalogSnapshot,
    private val registry: AgentToolRegistry,
    private val taskExecutor: AgentTaskExecutor
) {
    private val analyzer = CapabilityGapAnalyzer()

    fun resolve(requirement: CapabilityRequirement): CapabilityResolution =
        runCatching {
            analyzer.analyze(requirement, catalogProvider().capabilities)
        }.getOrElse {
            unavailableResolution(requirement, "The capability catalog is unavailable; execution is blocked.")
        }

    suspend fun executeSelected(
        requirement: CapabilityRequirement,
        capabilityId: String,
        arguments: Map<String, Any?>,
        ownerSessionId: String,
        taskId: String,
        stepId: String,
        intent: String,
        approvalRequester: AgentApprovalRequester,
        resultVerifier: AgentToolResultVerifier,
        trustedIntent: AgentTrustedTaskIntent? = null,
        onEvent: suspend (AgentExecutionEvent) -> Unit = {},
        dispatchAuthorization: () -> Boolean = { true },
        recordCheckpoints: Boolean = true
    ): CapabilityExecutionOutcome {
        val snapshot = runCatching { catalogProvider() }.getOrElse {
            val unavailable = unavailableResolution(
                requirement,
                "The capability catalog could not be refreshed; no action was dispatched."
            )
            return CapabilityExecutionOutcome(unavailable, refusalReason = unavailable.explanation)
        }
        val resolution = analyzer.analyze(requirement, snapshot.capabilities)
        val selected = resolution.selected
        if (resolution.kind != CapabilityResolutionKind.READY || selected == null) {
            return CapabilityExecutionOutcome(resolution, refusalReason = resolution.explanation)
        }
        if (selected.id != capabilityId) {
            return CapabilityExecutionOutcome(
                resolution,
                refusalReason = "The requested capability is not the exact capability selected by the current resolver."
            )
        }
        if (selected.source != CapabilitySource.BUILT_IN_TOOL ||
            selected.protocol != CapabilityProtocol.NATIVE ||
            selected.executionLocation != CapabilityExecutionLocation.DEVICE ||
            selected.trust != CapabilityTrust.BUILT_IN
        ) {
            return CapabilityExecutionOutcome(
                resolution,
                refusalReason = "No host-owned execution adapter is registered for this capability type."
            )
        }

        // Full descriptor equality binds dispatch to current registry-owned metadata, not a stale
        // snapshot or model-authored descriptor with a reused ID.
        val currentDescriptor = registry.capabilityCatalog().singleOrNull { it.id == capabilityId }
        if (currentDescriptor == null || currentDescriptor != selected) {
            return CapabilityExecutionOutcome(
                resolution,
                refusalReason = "The capability changed after discovery; refresh the catalog before trying again."
            )
        }
        if (ownerSessionId.isBlank() || !registry.isExecutableForOwner(capabilityId, ownerSessionId)) {
            return CapabilityExecutionOutcome(
                resolution,
                refusalReason = "An active owner session with the required capability grants is required."
            )
        }
        val argumentErrors = registry.validateArgumentsFor(capabilityId, arguments)
        if (argumentErrors.isNotEmpty()) {
            return CapabilityExecutionOutcome(
                resolution,
                refusalReason = "The capability arguments are invalid: ${argumentErrors.joinToString(" ")}"
            )
        }
        if (trustedIntent != null && !trustedIntent.matches(taskId, intent, ownerSessionId)) {
            return CapabilityExecutionOutcome(
                resolution,
                refusalReason = "The task intent does not match the host-locked owner request."
            )
        }

        val plan = AgentTaskPlan(
            taskId = taskId,
            goal = intent,
            steps = listOf(
                AgentTaskStep(
                    id = stepId,
                    toolName = capabilityId,
                    description = selected.description.take(500),
                    arguments = arguments
                )
            )
        )
        val execution = taskExecutor.execute(
            plan = plan,
            ownerSessionId = ownerSessionId,
            approvalRequester = approvalRequester,
            resultVerifier = resultVerifier,
            trustedIntent = trustedIntent,
            dispatchAuthorization = dispatchAuthorization,
            recordCheckpoints = recordCheckpoints,
            onEvent = onEvent
        )
        return CapabilityExecutionOutcome(resolution = resolution, execution = execution)
    }

    private fun unavailableResolution(
        requirement: CapabilityRequirement,
        reason: String
    ) = CapabilityResolution(
        requirementId = requirement.id,
        kind = CapabilityResolutionKind.NEEDS_IMPLEMENTATION,
        explanation = reason
    )
}
