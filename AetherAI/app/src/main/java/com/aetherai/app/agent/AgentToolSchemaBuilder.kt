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
}
