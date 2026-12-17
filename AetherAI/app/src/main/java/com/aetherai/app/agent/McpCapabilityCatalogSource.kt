package com.aetherai.app.agent

import com.aetherai.app.data.McpSdkConnectorPolicy
import com.aetherai.app.data.McpToolDefinitionSnapshot
import com.aetherai.app.data.McpToolTrustFingerprint
import com.aetherai.app.data.PenpotReadOnlyInspectionPolicy
import java.net.URI
import java.util.Locale

/**
 * Cached result of an explicit MCP discovery/approval workflow. Construct this only after the
 * host has negotiated the protocol version, checked the live connection and consulted the
 * encrypted McpToolApprovalStore. This record contains no bearer token.
 */
data class McpCapabilityCatalogEntry(
    val definition: McpToolDefinitionSnapshot,
    val protocolVersion: String,
    val connectionReady: Boolean,
    val ownerApproved: Boolean,
    val cost: CapabilityCost = CapabilityCost.UNKNOWN,
    val estimatedLatencyMillis: Long? = null,
    val requiredAuthScopes: Set<String> = emptySet(),
    val lastVerifiedAtMillis: Long? = null
) {
    init {
        require(protocolVersion.isNotBlank())
        require(estimatedLatencyMillis == null || estimatedLatencyMillis >= 0L)
        require(requiredAuthScopes.none { it.isBlank() })
        require(lastVerifiedAtMillis == null || lastVerifiedAtMillis >= 0L)
    }
}

/**
 * Projects cached MCP definitions into metadata. It never connects to a server or invokes a tool.
 * Only Context7's documented docs workflow and Penpot's host-authored read-only inspection
 * operations receive an executable state. All other server tools remain NEEDS_IMPLEMENTATION,
 * even when their remote definition has been reviewed and pinned.
 */
class McpCapabilityCatalogSource(
    private val entries: () -> Collection<McpCapabilityCatalogEntry>
) : CapabilityCatalogSource {
    override val sourceId: String = "mcp_catalog"

    override fun snapshot(): Collection<CapabilityDescriptor> {
        val cached = entries().toList()
        val context7Groups = cached.filter {
            it.definition.serverId == CONTEXT7_SERVER &&
                McpSdkConnectorPolicy.isContext7Endpoint(it.definition.endpointUrl)
        }.groupBy { it.definition.endpointUrl }
        return cached.mapNotNull { entry ->
            val definition = entry.definition
            require(McpSdkConnectorPolicy.isAllowedEndpoint(definition.endpointUrl, definition.serverId)) {
                "Cached MCP capability has an endpoint that is not allowed by host policy."
            }
            if (definition.serverId == PENPOT_SERVER) {
                require(McpSdkConnectorPolicy.isPenpotEndpoint(definition.endpointUrl)) {
                    "The built-in Penpot profile is pinned to its official HTTPS MCP endpoint."
                }
            }
            // This internal helper is called only as part of the host-authored docs-search workflow.
            if (definition.serverId == CONTEXT7_SERVER && definition.toolName == "resolve-library-id") {
                return@mapNotNull null
            }
            // Never expose the internal fixed-script Penpot bridge as a model-callable tool.
            if (definition.serverId == PENPOT_SERVER &&
                definition.toolName.equals("execute_code", ignoreCase = true)) {
                return@mapNotNull null
            }

            val context7Pair = context7Groups[definition.endpointUrl].orEmpty().map { it.definition.toolName }.toSet()
            val isContext7Docs = definition.serverId == CONTEXT7_SERVER &&
                definition.toolName == "query-docs" &&
                "resolve-library-id" in context7Pair &&
                "query-docs" in context7Pair
            val isPenpotOverview = definition.serverId == PENPOT_SERVER &&
                McpSdkConnectorPolicy.isPenpotEndpoint(definition.endpointUrl) &&
                definition.toolName == "high_level_overview"
            val isPenpotInspection = definition.serverId == PENPOT_SERVER &&
                McpSdkConnectorPolicy.isPenpotEndpoint(definition.endpointUrl) &&
                PenpotReadOnlyInspectionPolicy.Operation.fromToolName(definition.toolName) != null
            val hasHostAdapter = isContext7Docs || isPenpotOverview || isPenpotInspection

            val fingerprint = McpToolTrustFingerprint.compute(definition)
            val uri = URI(definition.endpointUrl)
            val origin = "${uri.scheme.lowercase(Locale.ROOT)}://${uri.host.lowercase(Locale.ROOT)}"
            val serverSlug = safeSlug(definition.serverId, 18)
            val toolSlug = safeSlug(definition.toolName, 18)
            val id = "mcp.$serverSlug.$toolSlug-${fingerprint.take(12)}"
            val title: String
            val description: String
            val tags: Set<String>
            val egress: CapabilityDataEgress
            if (isContext7Docs) {
                title = "Context7 documentation search"
                description = "Resolve a public library identifier and retrieve relevant official documentation through the approved Context7 workflow."
                tags = setOf("research", "documentation", "developer_docs", "read")
                egress = CapabilityDataEgress.PUBLIC_DATA_ONLY
            } else if (isPenpotOverview) {
                title = "Penpot workspace overview"
                description = "Retrieve a bounded overview of the explicitly selected Penpot workspace."
                tags = setOf("design", "inspection", "read")
                egress = CapabilityDataEgress.OWNER_DATA_ALLOWED
            } else if (isPenpotInspection) {
                title = "Penpot read-only inspection: ${definition.toolName}"
                description = "Run a fixed, host-authored, bounded read-only inspection of the explicitly selected Penpot design."
                tags = setOf("design", "inspection", "read")
                egress = CapabilityDataEgress.OWNER_DATA_ALLOWED
            } else {
                title = "Unimplemented MCP tool: ${definition.toolName.take(80)}"
                description = "Remote tool metadata is untrusted. NOUS has no host-authored execution adapter for this tool."
                tags = setOf("mcp", "unclassified")
                egress = CapabilityDataEgress.UNKNOWN
            }

            CapabilityDescriptor(
                id = id,
                title = title,
                description = description,
                tags = tags,
                state = when {
                    !hasHostAdapter -> CapabilityState.NEEDS_IMPLEMENTATION
                    entry.connectionReady -> CapabilityState.READY
                    else -> CapabilityState.NEEDS_CONNECTION
                },
                risk = if (hasHostAdapter) CapabilityRisk.READ_ONLY else CapabilityRisk.DESTRUCTIVE,
                cost = if (hasHostAdapter) entry.cost else CapabilityCost.UNKNOWN,
                requiredConnections = setOf(definition.serverId),
                source = CapabilitySource.MCP_TOOL,
                publisherId = definition.serverId,
                protocol = CapabilityProtocol.MCP,
                protocolVersion = entry.protocolVersion,
                endpointOrigin = origin,
                endpointFingerprint = "sha256:$fingerprint",
                executionLocation = CapabilityExecutionLocation.REMOTE,
                dataEgress = egress,
                trust = if (entry.ownerApproved) CapabilityTrust.OWNER_APPROVED else CapabilityTrust.REVIEW_REQUIRED,
                requiredAuthScopes = entry.requiredAuthScopes,
                supportedModalities = setOf("text"),
                estimatedLatencyMillis = entry.estimatedLatencyMillis,
                lastVerifiedAtMillis = entry.lastVerifiedAtMillis,
                idempotent = hasHostAdapter
            )
        }.distinctBy { it.id }.sortedBy { it.id }
    }

    private fun safeSlug(value: String, maxLength: Int): String =
        value.lowercase(Locale.ROOT)
            .replace(Regex("[^a-z0-9_.-]+"), "-")
            .trim('-', '.', '_')
            .take(maxLength)
            .ifBlank { "tool" }

    private companion object {
        const val CONTEXT7_SERVER = "builtin_context7_mcp"
        const val PENPOT_SERVER = "builtin_penpot_mcp"
    }
}
