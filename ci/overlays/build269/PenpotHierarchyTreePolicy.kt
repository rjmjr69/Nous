package com.aetherai.app.data

import org.json.JSONArray
import org.json.JSONObject

/**
 * Strict parser for the bounded Penpot hierarchy payload.
 *
 * This is intentionally separate from the flat inventory policy so the existing
 * four read-only operations remain behaviorally stable while hierarchy is developed.
 */
object PenpotHierarchyTreePolicy {
    const val MAX_RESPONSE_CHARS = 48 * 1024
    const val MAX_NODES = 60
    const val MAX_DEPTH = 4
    const val MAX_ID_CHARS = 128
    const val MAX_NAME_CHARS = 128

    data class Result(
        val pageId: String,
        val pageName: String,
        val nodeCount: Int,
        val truncated: Boolean,
        val json: String
    )

    fun parseResponse(responseText: String): Result {
        require(responseText.length in 1..MAX_RESPONSE_CHARS) {
            "Penpot hierarchy response is empty or exceeds 48 KiB."
        }
        val envelope = JSONObject(responseText)
        val result = envelope.optJSONObject("result")
            ?: throw IllegalArgumentException("Penpot hierarchy result is missing.")
        require(result.optString("kind") == "hierarchy_inventory") {
            "Penpot returned an unexpected hierarchy result type."
        }
        val page = result.optJSONObject("page")
            ?: throw IllegalArgumentException("Penpot hierarchy page is missing.")
        val pageId = boundedString(page, "id", MAX_ID_CHARS)
        val pageName = boundedString(page, "name", MAX_NAME_CHARS)
        val roots = result.optJSONArray("roots")
            ?: throw IllegalArgumentException("Penpot hierarchy roots are missing.")
        val ids = HashSet<String>()
        var visited = 0
        for (i in 0 until roots.length()) {
            validateNode(roots.getJSONObject(i), 1, ids).also { visited += it }
        }
        require(visited <= MAX_NODES) { "Penpot hierarchy exceeds its node budget." }
        val reportedNodeCount = result.opt("nodeCount")
        require(reportedNodeCount is Number &&
            reportedNodeCount.toDouble().isFinite() &&
            reportedNodeCount.toDouble() == visited.toDouble()) {
            "Penpot hierarchy node count does not match the returned tree."
        }
        require(result.opt("truncated") is Boolean) {
            "Penpot hierarchy truncation state is missing or invalid."
        }
        return Result(pageId, pageName, visited, result.getBoolean("truncated"), result.toString())
    }

    private fun validateNode(node: JSONObject, depth: Int, ids: MutableSet<String>): Int {
        require(depth <= MAX_DEPTH) { "Penpot hierarchy exceeds maximum depth." }
        val allowed = setOf("id", "name", "type", "layout", "component", "children")
        val keys = node.keys()
        while (keys.hasNext()) {
            require(keys.next() in allowed) { "Penpot hierarchy contains an unsupported node field." }
        }
        val id = boundedString(node, "id", MAX_ID_CHARS)
        require(ids.add(id)) { "Penpot hierarchy contains duplicate shape IDs." }
        boundedString(node, "name", MAX_NAME_CHARS, required = false)
        boundedString(node, "type", 64)
        if (node.has("layout") && !node.isNull("layout")) {
            require(node.optJSONObject("layout") != null) { "Penpot hierarchy layout must be an object." }
        }
        node.optJSONObject("layout")?.let { layout ->
            val layoutKeys = layout.keys()
            val allowedLayout = setOf("kind", "direction", "gap", "rowGap", "columnGap")
            while (layoutKeys.hasNext()) {
                require(layoutKeys.next() in allowedLayout) {
                    "Penpot hierarchy layout contains an unsupported field."
                }
            }
            boundedString(layout, "kind", 32, required = false)
            boundedString(layout, "direction", 32, required = false)
            listOf("gap", "rowGap", "columnGap").forEach { key ->
                if (layout.has(key) && !layout.isNull(key)) {
                    val value = layout.opt(key)
                    require(value is Number && value.toDouble().isFinite() && value.toDouble() in -10000.0..10000.0) {
                        "Penpot hierarchy layout value is invalid."
                    }
                }
            }
        }
        if (node.has("component") && !node.isNull("component")) {
            require(node.optJSONObject("component") != null) { "Penpot hierarchy component must be an object." }
        }
        node.optJSONObject("component")?.let { component ->
            val componentKeys = component.keys()
            while (componentKeys.hasNext()) {
                require(componentKeys.next() in setOf("id", "name")) {
                    "Penpot hierarchy component contains an unsupported field."
                }
            }
            boundedString(component, "id", MAX_ID_CHARS, required = false)
            boundedString(component, "name", MAX_NAME_CHARS, required = false)
        }
        if (node.has("children") && !node.isNull("children")) {
            require(node.optJSONArray("children") != null) { "Penpot hierarchy children must be an array." }
        }
        val children = node.optJSONArray("children") ?: JSONArray()
        var count = 1
        for (i in 0 until children.length()) {
            count += validateNode(children.getJSONObject(i), depth + 1, ids)
            require(count <= MAX_NODES) { "Penpot hierarchy exceeds its node budget." }
        }
        return count
    }

    private fun boundedString(
        json: JSONObject,
        key: String,
        maxChars: Int,
        required: Boolean = true
    ): String {
        if (!json.has(key) || json.isNull(key)) {
            require(!required) { "Penpot hierarchy field '$key' is missing." }
            return ""
        }
        val value = json.opt(key)
        require(value is String && value.isNotBlank() && value.length <= maxChars) {
            "Penpot hierarchy field '$key' is invalid or too long."
        }
        return value
    }
}
