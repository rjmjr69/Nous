package com.aetherai.app.data

import org.json.JSONArray
import org.json.JSONObject

/** Structured model request for an app-owned function. It is a proposal, never authority. */
data class ProviderToolDefinition(
    val name: String,
    val description: String,
    val parametersJson: String
) {
    init {
        require(name.matches(Regex("[a-z][a-z0-9_.-]{1,63}"))) { "Tool names must be stable lowercase identifiers." }
        require(description.isNotBlank() && description.length <= 500) { "Tool descriptions must contain 1–500 characters." }
        require(parametersJson.isNotBlank() && parametersJson.length <= 16_384) { "Tool parameter schema is missing or too large." }
        require(runCatching { JSONObject(parametersJson) }.isSuccess) { "Tool parameter schema must be a JSON object." }
    }
}

/** Untrusted tool request returned by a model; app code must validate and authorize before execution. */
data class ProviderToolCall(
    val id: String,
    val name: String,
    val argumentsJson: String
)

object OpenRouterToolCalling {
    const val MAX_TOOL_CALLS = 4
    const val MAX_ARGUMENTS_CHARS = 16_384
    const val MAX_REASONING_DETAILS_CHARS = 256 * 1024

    fun parseMessageToolCalls(message: JSONObject): List<ProviderToolCall> {
        if (!message.has("tool_calls") || message.isNull("tool_calls")) return emptyList()
        val array = message.optJSONArray("tool_calls")
            ?: throw IllegalArgumentException("OpenRouter tool_calls must be an array.")
        require(array.length() <= MAX_TOOL_CALLS) {
            "OpenRouter returned more than $MAX_TOOL_CALLS tool calls; the complete batch was rejected."
        }
        val calls = ArrayList<ProviderToolCall>(array.length())
        val seenIds = mutableSetOf<String>()
        for (index in 0 until array.length()) {
            val item = array.optJSONObject(index)
                ?: throw IllegalArgumentException("OpenRouter tool call $index was not an object.")
            require(item.optString("type", "function") == "function") {
                "OpenRouter returned an unsupported tool-call type."
            }
            val function = item.optJSONObject("function")
                ?: throw IllegalArgumentException("OpenRouter tool call $index had no function object.")
            val id = item.optString("id", "").trim()
            val name = function.optString("name", "").trim()
            val arguments = function.optString("arguments", "{}").trim().ifBlank { "{}" }
            require(id.matches(Regex("[A-Za-z0-9_-]{1,128}"))) {
                "OpenRouter returned a malformed tool-call ID."
            }
            require(name.matches(Regex("[a-z][a-z0-9_.-]{1,63}"))) {
                "OpenRouter returned a malformed tool name."
            }
            require(arguments.length <= MAX_ARGUMENTS_CHARS) {
                "OpenRouter tool arguments exceeded the size limit."
            }
            require(runCatching { JSONObject(arguments) }.isSuccess) {
                "OpenRouter tool arguments were not a valid JSON object."
            }
            require(seenIds.add(id)) { "OpenRouter reused a tool-call ID in one response." }
            calls += ProviderToolCall(id, name, arguments)
        }
        return calls
    }


    fun parseMessageReasoningDetails(message: JSONObject): String? =
        message.optJSONArray("reasoning_details")?.toString()

    fun isReasoningDetailsComplete(json: String?): Boolean =
        json == null || (json.length <= MAX_REASONING_DETAILS_CHARS && !json.contains("[REDACTED]"))

    fun addToolConfiguration(payload: JSONObject, options: ChatOptions) {
        if (options.toolDefinitions.isEmpty()) return
        val choice = options.toolChoice?.takeIf { it in setOf("auto", "none", "required") } ?: "auto"
        payload.put("tools", buildFunctionTools(options.toolDefinitions))
            .put("tool_choice", choice)
            .put("parallel_tool_calls", false)
    }

    data class ReasoningDetailsSnapshot(val json: String?, val complete: Boolean)

    class ReasoningDetailsDeltaAccumulator {
        private val ordered = mutableListOf<JSONObject>()
        private val byKey = mutableMapOf<String, JSONObject>()
        // Tracks the JSON-array size incrementally; build() still performs the exact final check.
        private var encodedChars = 2 // opening and closing brackets
        var complete: Boolean = true
            private set

        fun add(deltaArray: JSONArray?) {
            if (!complete || deltaArray == null) return
            for (index in 0 until deltaArray.length()) {
                val incoming = deltaArray.optJSONObject(index) ?: continue
                val item = JSONObject(incoming.toString())
                val type = item.optString("type", "")
                val id = item.optString("id", "")
                val itemIndex = item.optInt("index", -1)
                val format = item.optString("format", "")
                val key = when {
                    id.isNotBlank() -> "$type|$id"
                    itemIndex >= 0 -> "$type|$itemIndex|$format"
                    else -> ""
                }
                val existing = key.takeIf { it.isNotBlank() }?.let { byKey[it] }
                if (existing == null) {
                    val itemChars = item.toString().length
                    val nextSize = encodedChars + itemChars + if (ordered.isEmpty()) 0 else 1
                    if (nextSize > MAX_REASONING_DETAILS_CHARS) {
                        complete = false
                        return
                    }
                    ordered += item
                    encodedChars = nextSize
                    if (key.isNotBlank()) byKey[key] = item
                } else {
                    val previousChars = existing.toString().length
                    listOf("text", "summary", "data").forEach { field ->
                        if (item.has(field) && !item.isNull(field)) {
                            existing.put(field, existing.optString(field) + item.optString(field))
                        }
                    }
                    if (item.has("signature") && !item.isNull("signature")) {
                        existing.put("signature", item.opt("signature"))
                    }
                    val keys = item.keys()
                    while (keys.hasNext()) {
                        val field = keys.next()
                        if (!existing.has(field)) existing.put(field, item.opt(field))
                    }
                    encodedChars += existing.toString().length - previousChars
                    if (encodedChars > MAX_REASONING_DETAILS_CHARS) {
                        complete = false
                        return
                    }
                }
                if (item.toString().contains("[REDACTED]")) complete = false
                if (!complete) return
            }
        }

        fun build(): ReasoningDetailsSnapshot {
            if (ordered.isEmpty()) return ReasoningDetailsSnapshot(null, complete)
            val json = JSONArray().apply { ordered.forEach { put(it) } }.toString()
            val valid = complete && json.length <= MAX_REASONING_DETAILS_CHARS && !json.contains("[REDACTED]")
            return ReasoningDetailsSnapshot(json.takeIf { it.length <= MAX_REASONING_DETAILS_CHARS }, valid)
        }
    }

    fun buildFunctionTools(definitions: List<ProviderToolDefinition>): JSONArray {
        require(definitions.size <= MAX_TOOL_CALLS) { "At most $MAX_TOOL_CALLS tools may be offered in one request." }
        val names = definitions.map { it.name }
        require(names.size == names.toSet().size) { "Tool names must be unique in a request." }
        return JSONArray().apply {
            definitions.forEach { tool ->
                put(JSONObject()
                    .put("type", "function")
                    .put("function", JSONObject()
                        .put("name", tool.name)
                        .put("description", tool.description)
                        .put("parameters", JSONObject(tool.parametersJson))))
            }
        }
    }

    class ToolCallDeltaAccumulator {
        private data class Partial(
            var id: String = "",
            val name: StringBuilder = StringBuilder(),
            val arguments: StringBuilder = StringBuilder()
        )
        private val partials = sortedMapOf<Int, Partial>()

        fun add(deltaArray: JSONArray?) {
            if (deltaArray == null) return
            require(deltaArray.length() <= MAX_TOOL_CALLS) {
                "OpenRouter streamed more than $MAX_TOOL_CALLS tool calls; the complete batch was rejected."
            }
            val indexesInChunk = mutableSetOf<Int>()
            for (position in 0 until deltaArray.length()) {
                val delta = deltaArray.optJSONObject(position)
                    ?: throw IllegalArgumentException("OpenRouter tool-call delta was not an object.")
                val rawIndex = delta.opt("index")
                require(rawIndex is Number && rawIndex.toDouble() % 1.0 == 0.0) {
                    "OpenRouter tool-call delta had no valid index."
                }
                val index = rawIndex.toInt()
                require(index in 0 until MAX_TOOL_CALLS) {
                    "OpenRouter tool-call delta index exceeded the supported range."
                }
                require(indexesInChunk.add(index)) {
                    "OpenRouter sent duplicate tool-call indexes in one stream chunk."
                }
                if (delta.has("type") && !delta.isNull("type")) {
                    require(delta.optString("type") == "function") {
                        "OpenRouter streamed an unsupported tool-call type."
                    }
                }
                val partial = partials.getOrPut(index) { Partial() }
                val incomingId = delta.optString("id", "").trim()
                if (incomingId.isNotBlank()) {
                    if (partial.id.isBlank()) {
                        partial.id = incomingId
                    } else {
                        require(partial.id == incomingId) {
                            "OpenRouter changed a tool-call ID while streaming."
                        }
                    }
                }
                if (delta.has("function")) {
                    require(!delta.isNull("function") && delta.optJSONObject("function") != null) {
                        "OpenRouter streamed a malformed function object."
                    }
                }
                val function = delta.optJSONObject("function") ?: continue
                val nameFragment = function.optString("name", "")
                if (nameFragment.isNotEmpty()) {
                    require(partial.name.length + nameFragment.length <= 64) {
                        "OpenRouter streamed a tool name over the size limit."
                    }
                    partial.name.append(nameFragment)
                }
                val argumentsFragment = function.optString("arguments", "")
                require(partial.arguments.length + argumentsFragment.length <= MAX_ARGUMENTS_CHARS) {
                    "OpenRouter streamed tool arguments over the size limit."
                }
                partial.arguments.append(argumentsFragment)
            }
            require(partials.size <= MAX_TOOL_CALLS) {
                "OpenRouter streamed more than $MAX_TOOL_CALLS distinct tool calls."
            }
        }

        fun build(): List<ProviderToolCall> {
            if (partials.isEmpty()) return emptyList()
            require(partials.keys.toList() == (0 until partials.size).toList()) {
                "OpenRouter tool-call stream had missing or non-contiguous indexes."
            }
            val seenIds = mutableSetOf<String>()
            return partials.values.map { partial ->
                val name = partial.name.toString()
                val arguments = partial.arguments.toString().trim().ifBlank { "{}" }
                require(partial.id.matches(Regex("[A-Za-z0-9_-]{1,128}"))) {
                    "OpenRouter streamed a malformed tool-call ID."
                }
                require(name.matches(Regex("[a-z][a-z0-9_.-]{1,63}"))) {
                    "OpenRouter streamed a malformed tool name."
                }
                require(arguments.length <= MAX_ARGUMENTS_CHARS) {
                    "OpenRouter streamed tool arguments over the size limit."
                }
                require(runCatching { JSONObject(arguments) }.isSuccess) {
                    "OpenRouter streamed arguments that were not a valid JSON object."
                }
                require(seenIds.add(partial.id)) {
                    "OpenRouter reused a tool-call ID in one streamed response."
                }
                ProviderToolCall(partial.id, name, arguments)
            }
        }
    }
}


object OpenRouterToolTranscript {
    const val MAX_ROUNDS = 2
    const val MAX_CALLS_PER_TURN = 4
    const val MAX_RESULT_CHARS = 12 * 1024
    const val MAX_TOTAL_RESULT_CHARS = 32 * 1024

    private fun addReasoningFields(
        message: JSONObject,
        reasoningText: String?,
        reasoningDetailsJson: String?
    ): JSONObject {
        reasoningText?.takeIf { it.isNotBlank() }?.let { message.put("reasoning", it) }
        reasoningDetailsJson?.takeIf { it.isNotBlank() }?.let {
            require(it.length <= OpenRouterToolCalling.MAX_REASONING_DETAILS_CHARS)
            message.put("reasoning_details", JSONArray(it))
        }
        return message
    }

    fun assistantMessage(
        content: String,
        reasoningText: String? = null,
        reasoningDetailsJson: String? = null
    ): JSONObject = addReasoningFields(
        JSONObject().put("role", "assistant").put("content", content),
        reasoningText,
        reasoningDetailsJson
    )

    fun assistantToolCallMessage(
        content: String,
        calls: List<ProviderToolCall>,
        reasoningText: String? = null,
        reasoningDetailsJson: String? = null
    ): JSONObject {
        require(calls.isNotEmpty() && calls.size <= MAX_CALLS_PER_TURN)
        val array = JSONArray()
        calls.forEach { call ->
            require(call.id.matches(Regex("[A-Za-z0-9_-]{1,128}")))
            require(call.name.matches(Regex("[a-z][a-z0-9_.-]{1,63}")))
            require(call.argumentsJson.length <= OpenRouterToolCalling.MAX_ARGUMENTS_CHARS)
            array.put(JSONObject().put("id", call.id).put("type", "function")
                .put("function", JSONObject().put("name", call.name).put("arguments", call.argumentsJson)))
        }
        return addReasoningFields(
            JSONObject().put("role", "assistant").put("content", content).put("tool_calls", array),
            reasoningText,
            reasoningDetailsJson
        )
    }

    fun toolResultMessage(callId: String, name: String, content: String): JSONObject {
        require(callId.matches(Regex("[A-Za-z0-9_-]{1,128}")))
        require(name.matches(Regex("[a-z][a-z0-9_.-]{1,63}")))
        require(content.length <= MAX_RESULT_CHARS)
        return JSONObject().put("role", "tool").put("tool_call_id", callId).put("name", name).put("content", content)
    }

    fun completeHistoryWindow(history: List<ChatMessage>, maxMessages: Int = 24): List<ChatMessage> {
        require(maxMessages in 1..100)
        val selected = history.takeLast(maxMessages).toMutableList()
        while (selected.firstOrNull()?.protocolRole == "tool") selected.removeAt(0)
        return selected
    }

    fun canContinue(rounds: Int, calls: Int): Boolean =
        rounds < MAX_ROUNDS && calls < MAX_CALLS_PER_TURN
}
