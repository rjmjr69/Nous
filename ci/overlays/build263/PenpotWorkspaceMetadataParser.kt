package com.aetherai.app.data

import org.json.JSONObject

data class PenpotWorkspaceMetadata(
    val sessionId: String,
    val fileId: String?,
    val fileName: String?,
    val workspaceState: String
)

/** Parses only the bounded, fixed-probe result shape; logs and other fields are discarded. */
object PenpotWorkspaceMetadataParser {
    const val MAX_RESULT_CHARS = 16 * 1024

    fun parse(responseText: String, expectedSessionId: String): PenpotWorkspaceMetadata {
        require(PenpotSessionRegistry.isValidSessionId(expectedSessionId)) {
            "Invalid Penpot session identifier."
        }
        require(responseText.length in 1..MAX_RESULT_CHARS) {
            "Penpot workspace metadata response is empty or too large."
        }
        val envelope = JSONObject(responseText)
        val result = envelope.optJSONObject("result")
            ?: throw IllegalArgumentException("Penpot workspace metadata result is missing.")
        val fileId = optionalString(result, "fileId", PenpotSessionRegistry.MAX_FILE_ID_LENGTH)
        val fileName = optionalString(result, "fileName", PenpotSessionRegistry.MAX_FILE_NAME_LENGTH)
        val workspaceState = result.optString("workspaceState", "")
        require(workspaceState in setOf("none", "loading", "ready")) {
            "Penpot returned an unsupported workspace state."
        }
        return PenpotWorkspaceMetadata(
            sessionId = expectedSessionId,
            fileId = fileId,
            fileName = fileName,
            workspaceState = workspaceState
        )
    }

    private fun optionalString(json: JSONObject, key: String, maxLength: Int): String? {
        if (!json.has(key) || json.isNull(key)) return null
        val value = json.opt(key)
        require(value is String && value.length <= maxLength) {
            "Penpot returned invalid $key metadata."
        }
        return value.takeIf { it.isNotBlank() }
    }
}
