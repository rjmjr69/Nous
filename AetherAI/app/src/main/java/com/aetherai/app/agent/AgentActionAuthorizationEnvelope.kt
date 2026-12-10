package com.aetherai.app.agent

import java.security.MessageDigest

/** Where a value came from. UNKNOWN is intentionally conservative and never treated as trusted. */
enum class AgentDataOrigin {
    USER_DIRECT, APP_PRIVATE, CONNECTED_SERVICE, EXTERNAL_CONTENT, TOOL_OUTPUT, MODEL_GENERATED, UNKNOWN
}

enum class AgentDataSensitivity { PUBLIC, PERSONAL, SENSITIVE, SECRET, UNKNOWN }

data class AgentDataProvenanceDescriptor(
    val sourceId: String,
    val origin: AgentDataOrigin,
    val sensitivity: AgentDataSensitivity
) {
    init {
        require(sourceId.isNotBlank() && sourceId.length <= 128)
    }
}

data class AgentDataProvenance(
    val sourceId: String,
    val origin: AgentDataOrigin,
    val sensitivity: AgentDataSensitivity,
    val valueSha256: String
) {
    init {
        require(sourceId.isNotBlank() && sourceId.length <= 128)
        require(valueSha256.matches(Regex("[0-9a-f]{64}")))
    }
}

/**
 * Immutable host-generated authorization envelope. It contains hashes plus the concrete target and
 * destination needed for an owner review; it never accepts an envelope supplied by a model.
 */
class AgentActionAuthorizationEnvelope internal constructor(
    val taskId: String,
    val stepId: String,
    val intentSha256: String,
    val toolName: String,
    val risk: AgentActionRisk,
    val argumentsSha256: String,
    val target: String,
    val approvalPreview: String,
    val destination: String?,
    val provenance: List<AgentDataProvenance>,
    val provenanceSha256: String,
    val estimatedCostMicros: Long?,
    val paidUseAuthorized: Boolean,
    val envelopeSha256: String,
    val createdAtMillis: Long,
    val expiresAtMillis: Long
)

class AgentActionAuthorizationEnvelopeFactory(
    private val clock: () -> Long = { System.nanoTime() / 1_000_000L },
    private val ttlMillis: Long = 180_000L
) {
    init { require(ttlMillis in 1_000L..300_000L) }

    fun create(
        taskId: String,
        stepId: String,
        intent: String,
        spec: AgentToolSpec,
        arguments: Map<String, Any?>,
        provenance: List<AgentDataProvenance>,
        paidUseAuthorized: Boolean
    ): AgentActionAuthorizationEnvelope? {
        if (taskId.isBlank() || taskId.length > 128 || stepId.isBlank() || stepId.length > 128) return null
        if (intent.isBlank() || intent.length > 4_000 || provenance.size > 32) return null
        if (spec.risk != AgentActionRisk.READ_ONLY && spec.targetArgument.isNullOrBlank()) return null
        val target = if (spec.targetArgument == null) spec.name else
            (arguments[spec.targetArgument] as? String)?.takeIf { it.isNotBlank() } ?: return null
        if (target.isBlank() || target.length > 512) return null
        val approvalPreview = spec.approvalPreviewArguments.mapNotNull { key ->
            (arguments[key] as? String)?.takeIf { it.isNotBlank() }?.let { "$key:\\n${it.take(700)}" }
        }.joinToString("\n\n").take(1_600)
        val destination = if (spec.destinationArgument == null) null else
            (arguments[spec.destinationArgument] as? String)?.takeIf { it.isNotBlank() } ?: return null
        if (destination != null && destination.length > 512) return null
        if (spec.risk == AgentActionRisk.EXTERNAL_WRITE || spec.risk == AgentActionRisk.FINANCIAL) {
            if (destination.isNullOrBlank() || destination.length > 512) return null
        }
        val estimatedCost = spec.estimatedCostMicros
        if (spec.risk == AgentActionRisk.FINANCIAL && estimatedCost == null) return null
        if (estimatedCost != null && estimatedCost < 0L) return null
        // A single value may have several origins/sensitivity labels. Keep every distinct
        // descriptor so an innocuous duplicate cannot overwrite a more restrictive source.
        val sortedProvenance = provenance.distinct()
            .sortedWith(
                compareBy<AgentDataProvenance> { it.sourceId }
                    .thenBy { it.valueSha256 }
                    .thenBy { it.origin.name }
                    .thenBy { it.sensitivity.name }
            )
        val intentHash = sha256(intent.trim())
        val argumentsHash = runCatching { AgentApprovalGrantManager.hashArguments(arguments) }.getOrNull() ?: return null
        val provenanceCanonical = sortedProvenance.joinToString("|") {
            listOf(it.sourceId, it.origin.name, it.sensitivity.name, it.valueSha256).joinToString(":")
        }
        val provenanceHash = sha256(provenanceCanonical)
        val createdAt = clock()
        if (createdAt <= 0L || createdAt > Long.MAX_VALUE - ttlMillis) return null
        val expiresAt = createdAt + ttlMillis
        val canonical = listOf(
            taskId, stepId, intentHash, spec.name, spec.risk.name, argumentsHash, target,
            approvalPreview, destination.orEmpty(), provenanceHash, estimatedCost?.toString().orEmpty(),
            paidUseAuthorized.toString()
        ).joinToString("|") { "${it.length}:$it" }
        val envelopeHash = sha256(canonical)
        return AgentActionAuthorizationEnvelope(
            taskId, stepId, intentHash, spec.name, spec.risk, argumentsHash, target,
            approvalPreview, destination, sortedProvenance, provenanceHash, estimatedCost, paidUseAuthorized,
            envelopeHash, createdAt, expiresAt
        )
    }

    private fun sha256(value: String): String = MessageDigest.getInstance("SHA-256")
        .digest(value.toByteArray(Charsets.UTF_8)).joinToString("") { "%02x".format(it) }
}

enum class AgentActionAuthorizationDecision { ALLOW, REQUIRE_OWNER_APPROVAL, DENY }

class AgentActionAuthorizationPolicy(
    private val clock: () -> Long = { System.nanoTime() / 1_000_000L }
) {
    fun evaluate(
        envelope: AgentActionAuthorizationEnvelope,
        ownerSessionActive: Boolean,
        guestSessionActive: Boolean,
        paidUseAuthorized: Boolean
    ): AgentActionAuthorizationDecision {
        if (!ownerSessionActive || guestSessionActive || clock() >= envelope.expiresAtMillis) {
            return AgentActionAuthorizationDecision.DENY
        }
        if (envelope.risk == AgentActionRisk.FINANCIAL && envelope.estimatedCostMicros == null) {
            return AgentActionAuthorizationDecision.DENY
        }
        if ((envelope.estimatedCostMicros ?: 0L) > 0L && (!envelope.paidUseAuthorized || !paidUseAuthorized)) {
            return AgentActionAuthorizationDecision.DENY
        }
        val provenanceNeedsReview = envelope.destination != null && envelope.provenance.any {
            it.origin == AgentDataOrigin.UNKNOWN || it.origin == AgentDataOrigin.MODEL_GENERATED ||
                it.sensitivity in setOf(AgentDataSensitivity.SENSITIVE, AgentDataSensitivity.SECRET, AgentDataSensitivity.UNKNOWN)
        }
        if (envelope.risk in setOf(AgentActionRisk.LOCAL_WRITE, AgentActionRisk.EXTERNAL_WRITE, AgentActionRisk.DESTRUCTIVE, AgentActionRisk.FINANCIAL) || provenanceNeedsReview) {
            return AgentActionAuthorizationDecision.REQUIRE_OWNER_APPROVAL
        }
        return AgentActionAuthorizationDecision.ALLOW
    }
}

/** In-memory, task-scoped provenance. It is never persisted and is cleared when execution ends. */
class AgentProvenanceLedger {
    private val byTask = linkedMapOf<String, MutableMap<String, LinkedHashSet<AgentDataProvenance>>>()
    // Once descriptor overflow occurs, the task remains unclassified until explicit task cleanup.
    private val overflowedTasks = linkedSetOf<String>()

    @Synchronized
    fun recordVerifiedOutputs(
        taskId: String,
        output: Map<String, Any?>,
        descriptors: Map<String, AgentDataProvenanceDescriptor>
    ) {
        if (taskId.isBlank() || taskId.length > 128 || taskId in overflowedTasks) return
        val records = byTask.getOrPut(taskId) { linkedMapOf() }
        output.forEach { (field, value) ->
            val descriptor = descriptors[field] ?: return@forEach
            val hash = hashValueOrNull(value) ?: return@forEach
            records.getOrPut(hash) { linkedSetOf() } +=
                AgentDataProvenance(descriptor.sourceId, descriptor.origin, descriptor.sensitivity, hash)
        }
        val valueHashOverflow = records.size > MAX_VALUE_HASHES
        val descriptorOverflow = records.values.sumOf { it.size } > MAX_PROVENANCE_DESCRIPTORS
        if (valueHashOverflow || descriptorOverflow) {
            // Either bound overflowing is fail-closed for the remainder of this task.
            // Clearing the map alone is insufficient because later observations could
            // otherwise repopulate it and silently restore trust.
            records.clear()
            overflowedTasks += taskId
        }
    }

    @Synchronized
    fun resolveArguments(taskId: String, arguments: Map<String, Any?>): List<AgentDataProvenance> {
        val records = byTask[taskId].orEmpty()
        if (taskId in overflowedTasks) {
            return arguments.values.mapNotNull { value ->
                val hash = hashValueOrNull(value) ?: return@mapNotNull null
                AgentDataProvenance("unclassified:$hash", AgentDataOrigin.UNKNOWN, AgentDataSensitivity.UNKNOWN, hash)
            }.distinct().sortedBy { it.valueSha256 }
        }
        return arguments.values.flatMap { value ->
            val hash = hashValueOrNull(value) ?: return@flatMap emptyList()
            records[hash]?.toList() ?: listOf(
                AgentDataProvenance("unclassified:$hash", AgentDataOrigin.UNKNOWN, AgentDataSensitivity.UNKNOWN, hash)
            )
        }.distinct().sortedWith(
            compareBy<AgentDataProvenance> { it.sourceId }
                .thenBy { it.valueSha256 }
                .thenBy { it.origin.name }
                .thenBy { it.sensitivity.name }
        )
    }

    @Synchronized fun clear(taskId: String) {
        byTask.remove(taskId)
        overflowedTasks.remove(taskId)
    }
    @Synchronized fun clearAll() {
        byTask.clear()
        overflowedTasks.clear()
    }

    companion object {
        private const val MAX_VALUE_HASHES = 128
        private const val MAX_PROVENANCE_DESCRIPTORS = 256

        fun hashValue(value: Any?): String = hashValueOrNull(value)
            ?: throw IllegalArgumentException("Provenance values must be primitive and bounded.")

        private fun hashValueOrNull(value: Any?): String? = runCatching {
            AgentApprovalGrantManager.hashArguments(mapOf("value" to value))
        }.getOrNull()
    }
}
