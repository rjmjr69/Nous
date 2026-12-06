package com.aetherai.app.agent

import com.aetherai.app.data.ProviderToolDefinition
import org.json.JSONArray
import org.json.JSONObject

/** Converts app-owned tool specs to strict OpenAI-compatible function schemas. */
object AgentToolSchemaBuilder {
    fun fromSpec(spec: AgentToolSpec): ProviderToolDefinition {
        val properties = JSONObject()
        spec.argumentTypes.toSortedMap().forEach { (name, type) ->
            val jsonType = when (type) {
                AgentArgumentType.STRING -> "string"
                AgentArgumentType.BOOLEAN -> "boolean"
                AgentArgumentType.NUMBER -> "number"
            }
            properties.put(name, JSONObject().put("type", jsonType))
        }
        val parameters = JSONObject()
            .put("type", "object")
            .put("properties", properties)
            .put("additionalProperties", false)
        if (spec.requiredArguments.isNotEmpty()) {
            parameters.put("required", JSONArray(spec.requiredArguments.sorted()))
        }
        return ProviderToolDefinition(spec.name, spec.description, parameters.toString())
    }


    /** Chat only advertises executable read-only handlers; approval-gated actions use a separate owner UI. */
    fun executableReadOnlyDefinitions(registry: AgentToolRegistry, ownerSessionId: String = ""): List<ProviderToolDefinition> =
        registry.listTools()
            .filter { it.risk == AgentActionRisk.READ_ONLY && registry.isExecutableForOwner(it.name, ownerSessionId) }
            .map(::fromSpec)

    /** Only tools with registered trusted handlers are eligible for model advertisement. */
    fun executableDefinitions(registry: AgentToolRegistry, ownerSessionId: String = ""): List<ProviderToolDefinition> =
        registry.listTools()
            .filter { registry.isExecutableForOwner(it.name, ownerSessionId) }
            .map(::fromSpec)

    /**
     * Chat may propose read-only tools plus this one narrowly scoped owner-approved local write.
     * Every other write-capable tool stays out of model-visible schemas until separately reviewed.
     */
    fun executableChatDefinitions(
        registry: AgentToolRegistry,
        ownerSessionId: String = "",
        includeOwnerApprovedNote: Boolean = false
    ): List<ProviderToolDefinition> = registry.listTools()
        .filter { spec ->
            registry.isExecutableForOwner(spec.name, ownerSessionId) &&
                (spec.risk == AgentActionRisk.READ_ONLY ||
                    (includeOwnerApprovedNote && spec.name == "nous.notes.create" &&
                        spec.risk == AgentActionRisk.LOCAL_WRITE &&
                        spec.cost == CapabilityCost.FREE &&
                        spec.targetArgument == "title" &&
                        spec.destinationArgument == "destination" &&
                        spec.requiredArguments.containsAll(setOf("title", "body", "destination")) &&
                        spec.approvalPreviewArguments.containsAll(listOf("title", "body"))))
        }
        .map(::fromSpec)
}
