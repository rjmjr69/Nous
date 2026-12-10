package com.aetherai.app.agent

import java.security.MessageDigest
import java.util.Locale

/**
 * Host-created, process-scoped binding between the original user request and a task.
 * Only a digest is exposed for diagnostics; originalIntent remains in memory for authorization.
 */
class AgentTrustedTaskIntent private constructor(
    val taskId: String,
    val intentSha256: String,
    val ownerSessionSha256: String,
    val createdAtMillis: Long,
    internal val originalIntent: String
) {
    fun matches(candidateTaskId: String, proposedIntent: String, ownerSessionId: String): Boolean {
        if (candidateTaskId != taskId || proposedIntent.isBlank() || ownerSessionId.isBlank()) return false
        return constantTimeEquals(intentSha256, sha256(normalize(proposedIntent))) &&
            constantTimeEquals(ownerSessionSha256, sha256(ownerSessionId))
    }

    companion object {
        fun create(
            taskId: String,
            originalIntent: String,
            ownerSessionId: String,
            createdAtMillis: Long = System.currentTimeMillis()
        ): AgentTrustedTaskIntent? {
            if (taskId.isBlank() || taskId.length > 128 ||
                originalIntent.isBlank() || originalIntent.length > 4_000 ||
                ownerSessionId.isBlank() || ownerSessionId.length > 512 ||
                createdAtMillis <= 0L
            ) return null
            val normalized = normalize(originalIntent)
            if (normalized.isBlank()) return null
            return AgentTrustedTaskIntent(
                taskId = taskId,
                intentSha256 = sha256(normalized),
                ownerSessionSha256 = sha256(ownerSessionId),
                createdAtMillis = createdAtMillis,
                originalIntent = originalIntent
            )
        }

        private fun normalize(value: String): String =
            value.trim().replace(Regex("\\s+"), " ").lowercase(Locale.ROOT)

        private fun sha256(value: String): String = MessageDigest.getInstance("SHA-256")
            .digest(value.toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }

        private fun constantTimeEquals(left: String, right: String): Boolean =
            MessageDigest.isEqual(left.toByteArray(Charsets.US_ASCII), right.toByteArray(Charsets.US_ASCII))
    }
}

enum class AgentObservationSource {
    USER_REQUEST, HOST_STATE, ACCESSIBILITY_NODE, SCREENSHOT_OCR, NOTIFICATION,
    CLIPBOARD, WEB_CONTENT, MESSAGE_CONTENT, FILE_CONTENT, TOOL_OUTPUT, MODEL_SUMMARY, UNKNOWN
}

enum class AgentObservationTrust { USER_AUTHORED, HOST_VERIFIED, UNTRUSTED, UNKNOWN }
enum class AgentObservationVisibility { VISIBLE, HIDDEN, UNKNOWN }

/**
 * Metadata-only record. Raw observed text is never retained here; only a content digest and lineage.
 */
data class AgentObservationEnvelope internal constructor(
    val observationId: String,
    val taskId: String,
    val source: AgentObservationSource,
    val sourcePackage: String?,
    val surface: String,
    val visibility: AgentObservationVisibility,
    val sensitivity: AgentDataSensitivity,
    val trust: AgentObservationTrust,
    val capturedAtMillis: Long,
    val contentSha256: String,
    val parentObservationIds: List<String>
) {
    fun toProvenanceDescriptor(): AgentDataProvenanceDescriptor {
        val origin = when {
            trust == AgentObservationTrust.UNKNOWN -> AgentDataOrigin.UNKNOWN
            source == AgentObservationSource.MODEL_SUMMARY -> AgentDataOrigin.MODEL_GENERATED
            source == AgentObservationSource.MESSAGE_CONTENT -> AgentDataOrigin.CONNECTED_SERVICE
            source == AgentObservationSource.TOOL_OUTPUT -> AgentDataOrigin.TOOL_OUTPUT
            trust == AgentObservationTrust.USER_AUTHORED -> AgentDataOrigin.USER_DIRECT
            trust == AgentObservationTrust.HOST_VERIFIED -> AgentDataOrigin.APP_PRIVATE
            else -> AgentDataOrigin.EXTERNAL_CONTENT
        }
        return AgentDataProvenanceDescriptor(observationId, origin, sensitivity)
    }
}

/** In-memory task-scoped observation lineage. Derived model summaries cannot upgrade trust. */
class AgentObservationLedger {
    private val byTask = linkedMapOf<String, MutableMap<String, AgentObservationEnvelope>>()
    // Once ancestry is incomplete, later observations cannot silently restore trust.
    private val overflowedTasks = linkedSetOf<String>()

    @Synchronized
    fun capture(
        taskId: String,
        observationId: String,
        source: AgentObservationSource,
        content: String,
        sourcePackage: String? = null,
        surface: String = "unknown",
        visibility: AgentObservationVisibility = AgentObservationVisibility.UNKNOWN,
        sensitivity: AgentDataSensitivity = AgentDataSensitivity.UNKNOWN,
        capturedAtMillis: Long = System.currentTimeMillis(),
        parentObservationIds: List<String> = emptyList()
    ): AgentObservationEnvelope? {
        if (taskId.isBlank() || taskId.length > 128 || taskId in overflowedTasks ||
            !observationId.matches(Regex("[A-Za-z0-9_.:-]{1,128}")) ||
            content.length > 100_000 || capturedAtMillis <= 0L ||
            surface.isBlank() || surface.length > 128 ||
            (sourcePackage != null && sourcePackage.length > 256) ||
            parentObservationIds.size > 32 || parentObservationIds.distinct().size != parentObservationIds.size
        ) return null
        val records = byTask[taskId].orEmpty()
        if (parentObservationIds.any { it !in records }) return null
        var parentTrust: AgentObservationTrust? = null
        for (parentId in parentObservationIds) {
            val parent = records[parentId]?.trust ?: return null
            parentTrust = parentTrust?.let { lessTrusted(it, parent) } ?: parent
        }
        val baseTrust = when (source) {
            AgentObservationSource.USER_REQUEST -> AgentObservationTrust.USER_AUTHORED
            AgentObservationSource.HOST_STATE -> AgentObservationTrust.HOST_VERIFIED
            AgentObservationSource.UNKNOWN -> AgentObservationTrust.UNKNOWN
            else -> AgentObservationTrust.UNTRUSTED
        }
        val trust = parentTrust?.let { lessTrusted(baseTrust, it) } ?: baseTrust
        val envelope = AgentObservationEnvelope(
            observationId, taskId, source, sourcePackage, surface, visibility, sensitivity, trust,
            capturedAtMillis, sha256(content), parentObservationIds.toList()
        )
        val mutable = byTask.getOrPut(taskId) { linkedMapOf() }
        if (observationId in mutable) return null
        mutable[observationId] = envelope
        if (mutable.size > MAX_OBSERVATIONS_PER_TASK) {
            mutable.clear()
            byTask.remove(taskId)
            overflowedTasks += taskId
            return null
        }
        return envelope
    }

    @Synchronized
    fun deriveModelSummary(
        taskId: String,
        observationId: String,
        summary: String,
        parentObservationIds: List<String>,
        capturedAtMillis: Long = System.currentTimeMillis()
    ): AgentObservationEnvelope? {
        if (parentObservationIds.isEmpty() || taskId in overflowedTasks) return null
        val records = byTask[taskId] ?: return null
        val parents = parentObservationIds.map { records[it] ?: return null }
        return capture(
            taskId = taskId,
            observationId = observationId,
            source = AgentObservationSource.MODEL_SUMMARY,
            content = summary,
            surface = "model-summary",
            visibility = mostRestrictiveVisibility(parents.map { it.visibility }),
            sensitivity = mostRestrictiveSensitivity(parents.map { it.sensitivity }),
            capturedAtMillis = capturedAtMillis,
            parentObservationIds = parentObservationIds
        )
    }

    /** Resolves the bounded parent-first lineage for an observation; missing ancestors fail closed. */
    @Synchronized
    fun resolveLineage(taskId: String, observationId: String): List<AgentObservationEnvelope>? {
        if (taskId in overflowedTasks) return null
        val records = byTask[taskId] ?: return null
        val visited = linkedSetOf<String>()
        val ordered = mutableListOf<AgentObservationEnvelope>()
        fun visit(id: String, depth: Int): Boolean {
            if (depth > MAX_LINEAGE_DEPTH) return false
            val record = records[id] ?: return false
            if (!visited.add(id)) return true
            for (parentId in record.parentObservationIds) {
                if (!visit(parentId, depth + 1)) return false
            }
            ordered += record
            return true
        }
        return if (visit(observationId, 0)) ordered else null
    }

    /** Returns only bounded metadata identifiers in deterministic capture order. */
    @Synchronized
    fun observationIdsForTask(taskId: String): List<String> =
        if (taskId in overflowedTasks) emptyList()
        else byTask[taskId]?.values?.sortedBy { it.capturedAtMillis }?.map { it.observationId }.orEmpty()

    @Synchronized fun get(taskId: String, observationId: String): AgentObservationEnvelope? =
        if (taskId in overflowedTasks) null else byTask[taskId]?.get(observationId)

    @Synchronized fun clear(taskId: String) {
        byTask.remove(taskId)
        overflowedTasks.remove(taskId)
    }

    private fun mostRestrictiveSensitivity(values: List<AgentDataSensitivity>): AgentDataSensitivity =
        values.maxByOrNull { sensitivityRank(it) } ?: AgentDataSensitivity.UNKNOWN

    private fun sensitivityRank(value: AgentDataSensitivity): Int = when (value) {
        AgentDataSensitivity.PUBLIC -> 0
        AgentDataSensitivity.PERSONAL -> 1
        AgentDataSensitivity.SENSITIVE -> 2
        AgentDataSensitivity.SECRET -> 3
        AgentDataSensitivity.UNKNOWN -> 4
    }

    private fun mostRestrictiveVisibility(values: List<AgentObservationVisibility>): AgentObservationVisibility =
        when {
            values.any { it == AgentObservationVisibility.HIDDEN } -> AgentObservationVisibility.HIDDEN
            values.any { it == AgentObservationVisibility.UNKNOWN } -> AgentObservationVisibility.UNKNOWN
            else -> AgentObservationVisibility.VISIBLE
        }

    companion object {
        private const val MAX_LINEAGE_DEPTH = 32
        private const val MAX_OBSERVATIONS_PER_TASK = 256
    }

    private fun lessTrusted(left: AgentObservationTrust, right: AgentObservationTrust): AgentObservationTrust {
        if (left == AgentObservationTrust.UNKNOWN || right == AgentObservationTrust.UNKNOWN) return AgentObservationTrust.UNKNOWN
        if (left == AgentObservationTrust.UNTRUSTED || right == AgentObservationTrust.UNTRUSTED) return AgentObservationTrust.UNTRUSTED
        if (left == AgentObservationTrust.USER_AUTHORED && right == AgentObservationTrust.USER_AUTHORED) return AgentObservationTrust.USER_AUTHORED
        return AgentObservationTrust.HOST_VERIFIED
    }

    private fun sha256(value: String): String = MessageDigest.getInstance("SHA-256")
        .digest(value.toByteArray(Charsets.UTF_8))
        .joinToString("") { "%02x".format(it) }
}
