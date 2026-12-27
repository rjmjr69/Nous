package com.aetherai.app.data

import org.json.JSONObject

/** Small allow-list and bounds for the A2A 1.0 JSON-RPC task surface. */
internal object A2aTaskProtocolPolicy {
    private const val MAX_MESSAGE_CHARS = 12_000
    private const val MAX_TASK_ID_CHARS = 256
    private val TASK_ID = Regex("[A-Za-z0-9][A-Za-z0-9._:-]{0,255}")
    private val METHODS = setOf("SendMessage", "GetTask", "CancelTask")
    private val STATES = setOf(
        "TASK_STATE_SUBMITTED",
        "TASK_STATE_WORKING",
        "TASK_STATE_INPUT_REQUIRED",
        "TASK_STATE_COMPLETED",
        "TASK_STATE_CANCELED",
        "TASK_STATE_FAILED",
        "TASK_STATE_REJECTED",
        "TASK_STATE_AUTH_REQUIRED"
    )

    fun validateMessage(message: String) {
        require(message.isNotBlank() && message.length <= MAX_MESSAGE_CHARS) {
            "Delegated task text must contain 1 to $MAX_MESSAGE_CHARS characters."
        }
        require(message.none { it == '\u0000' }) { "Delegated task text contains an invalid character." }
    }

    fun isValidTaskId(taskId: String): Boolean =
        taskId.length in 1..MAX_TASK_ID_CHARS && TASK_ID.matches(taskId)

    fun requireValidTaskId(taskId: String) {
        require(isValidTaskId(taskId)) { "A2A task ID is invalid or exceeds the supported length." }
    }

    fun isKnownTaskState(state: String): Boolean = state in STATES

    fun buildRequest(method: String, params: JSONObject, requestId: String): JSONObject {
        require(method in METHODS) { "A2A method is not supported." }
        require(requestId.length in 1..128 && requestId.none { it.isISOControl() }) {
            "A2A request ID is invalid."
        }
        return JSONObject()
            .put("jsonrpc", "2.0")
            .put("id", requestId)
            .put("method", method)
            .put("params", params)
    }
}
