package com.aetherai.app.agent

import java.util.Collections

/**
 * Read-only projection of capabilities already owned by the app or explicitly connected by the owner.
 * Sources must be host-authored adapters that return cached/current metadata; discovery and network I/O
 * are performed separately and never during route selection.
 */
interface CapabilityCatalogSource {
    val sourceId: String
    fun snapshot(): Collection<CapabilityDescriptor>
}

data class CapabilitySourceStatus(
    val sourceId: String,
    val available: Boolean,
    val capabilityCount: Int,
    /** Exception type only; never retain exception messages that might contain tokens or endpoint data. */
    val errorType: String? = null
) {
    init {
        require(sourceId.matches(Regex("[a-z][a-z0-9_.-]{1,63}")))
        require(capabilityCount >= 0)
        require((available && errorType == null) || (!available && !errorType.isNullOrBlank()))
    }
}

data class CapabilityCatalogSnapshot(
    val observedAtMillis: Long,
    val capabilities: List<CapabilityDescriptor>,
    val sourceStatuses: List<CapabilitySourceStatus>
) {
    init {
        require(observedAtMillis >= 0L)
        require(capabilities.map { it.id }.distinct().size == capabilities.size) {
            "Unified capability IDs must be unique."
        }
        require(capabilities == capabilities.sortedBy { it.id }) {
            "Unified capability snapshots must be sorted by stable ID."
        }
        require(sourceStatuses.map { it.sourceId }.distinct().size == sourceStatuses.size)
    }
}

/**
 * Combines existing host-owned catalog sources without granting, installing or executing anything.
 * A failed source is reported but does not hide capabilities supplied by healthy sources.
 * Duplicate IDs fail closed rather than allowing one source to shadow another.
 */
class UnifiedCapabilityCatalog(
    private val sources: List<CapabilityCatalogSource>,
    private val clock: () -> Long = { System.currentTimeMillis() }
) {
    init {
        require(sources.map { it.sourceId }.distinct().size == sources.size) {
            "Capability catalog source IDs must be unique."
        }
        require(sources.all { it.sourceId.matches(Regex("[a-z][a-z0-9_.-]{1,63}")) })
    }

    fun snapshot(): CapabilityCatalogSnapshot {
        val descriptors = mutableListOf<CapabilityDescriptor>()
        val statuses = mutableListOf<CapabilitySourceStatus>()
        sources.sortedBy { it.sourceId }.forEach { source ->
            try {
                val sourceDescriptors = source.snapshot().map { it.detachedSnapshot() }
                require(sourceDescriptors.map { it.id }.distinct().size == sourceDescriptors.size) {
                    "Source '${source.sourceId}' returned duplicate capability IDs."
                }
                descriptors += sourceDescriptors
                statuses += CapabilitySourceStatus(
                    sourceId = source.sourceId,
                    available = true,
                    capabilityCount = sourceDescriptors.size
                )
            } catch (error: Exception) {
                statuses += CapabilitySourceStatus(
                    sourceId = source.sourceId,
                    available = false,
                    capabilityCount = 0,
                    errorType = error.javaClass.simpleName.ifBlank { "Exception" }
                )
            }
        }
        val duplicateIds = descriptors.groupBy { it.id }.filterValues { it.size > 1 }.keys
        require(duplicateIds.isEmpty()) {
            "Multiple capability sources returned the same IDs: ${duplicateIds.sorted().joinToString()}."
        }
        return CapabilityCatalogSnapshot(
            observedAtMillis = clock(),
            capabilities = Collections.unmodifiableList(descriptors.sortedBy { it.id }),
            sourceStatuses = Collections.unmodifiableList(statuses.sortedBy { it.sourceId })
        )
    }
}

/** Adapter for the existing trusted local action registry. */
class AgentToolRegistryCapabilitySource(
    private val registry: AgentToolRegistry
) : CapabilityCatalogSource {
    override val sourceId: String = "agent_tool_registry"
    override fun snapshot(): Collection<CapabilityDescriptor> = registry.capabilityCatalog()
}

private fun CapabilityDescriptor.detachedSnapshot(): CapabilityDescriptor = copy(
    tags = Collections.unmodifiableSet(LinkedHashSet(tags)),
    requiredConnections = Collections.unmodifiableSet(LinkedHashSet(requiredConnections)),
    requiredPermissions = Collections.unmodifiableSet(LinkedHashSet(requiredPermissions)),
    alternativeFor = Collections.unmodifiableSet(LinkedHashSet(alternativeFor)),
    requiredAuthScopes = Collections.unmodifiableSet(LinkedHashSet(requiredAuthScopes)),
    supportedModalities = Collections.unmodifiableSet(LinkedHashSet(supportedModalities))
)
