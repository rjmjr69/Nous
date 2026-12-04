#!/usr/bin/env python3
"""Apply Build229 trusted intent and observation provenance to the verified Build227 source."""
from pathlib import Path
import re
import sys

root = Path(sys.argv[1]).resolve()
main = root / "app/src/main/java/com/aetherai/app"
test = root / "app/src/test/java/com/aetherai/app"
gradle = root / "app/build.gradle.kts"
executor = main / "agent/AgentTaskExecutor.kt"
runtime = main / "agent/NousAgentToolRuntime.kt"
coordinator = main / "data/OpenRouterChatToolLoopCoordinator.kt"
activity = main / "MainActivity.kt"
coordinator_test = test / "data/OpenRouterChatToolLoopCoordinatorTest.kt"

for path in (gradle, executor, runtime, coordinator, activity, coordinator_test):
    if not path.is_file():
        raise SystemExit(f"Required Build227 source is missing: {path}")

version = gradle.read_text()
if 'versionCode = 229' in version and 'versionName = "1.10.183"' in version:
    intent_file = main / "agent/AgentTrustedIntent.kt"
    if intent_file.is_file():
        print("Build229 patch is already applied.")
        raise SystemExit(0)
if 'versionCode = 227' not in version or 'versionName = "1.10.181"' not in version:
    raise SystemExit("Expected verified Build227 source (1.10.181 / 227); refusing an unknown baseline.")

intent_source = r'''package com.aetherai.app.agent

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
        val origin = when (trust) {
            AgentObservationTrust.USER_AUTHORED -> AgentDataOrigin.USER_DIRECT
            AgentObservationTrust.HOST_VERIFIED -> AgentDataOrigin.APP_PRIVATE
            AgentObservationTrust.UNTRUSTED -> AgentDataOrigin.EXTERNAL_CONTENT
            AgentObservationTrust.UNKNOWN -> AgentDataOrigin.UNKNOWN
        }
        return AgentDataProvenanceDescriptor(observationId, origin, sensitivity)
    }
}

/** In-memory task-scoped observation lineage. Derived model summaries cannot upgrade trust. */
class AgentObservationLedger {
    private val byTask = linkedMapOf<String, MutableMap<String, AgentObservationEnvelope>>()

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
        if (taskId.isBlank() || taskId.length > 128 ||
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
        while (mutable.size > 256) mutable.remove(mutable.keys.first())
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
        if (parentObservationIds.isEmpty()) return null
        return capture(
            taskId = taskId,
            observationId = observationId,
            source = AgentObservationSource.MODEL_SUMMARY,
            content = summary,
            surface = "model-summary",
            visibility = AgentObservationVisibility.UNKNOWN,
            sensitivity = AgentDataSensitivity.UNKNOWN,
            capturedAtMillis = capturedAtMillis,
            parentObservationIds = parentObservationIds
        )
    }

    @Synchronized fun get(taskId: String, observationId: String): AgentObservationEnvelope? =
        byTask[taskId]?.get(observationId)

    @Synchronized fun clear(taskId: String) { byTask.remove(taskId) }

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
'''
intent_test = r'''package com.aetherai.app.agent

import org.junit.Assert.*
import org.junit.Test

class AgentTrustedIntentTest {
    @Test fun trustedIntentMatchesOriginalAndRejectsGoalDrift() {
        val lock = AgentTrustedTaskIntent.create("task-1", "Send the report to Alice", "owner-session", 100L)!!
        assertTrue(lock.matches("task-1", "  SEND   THE REPORT TO ALICE  ", "owner-session"))
        assertFalse(lock.matches("task-1", "Send the report to Alice and Bob", "owner-session"))
        assertFalse(lock.matches("task-2", "Send the report to Alice", "owner-session"))
        assertFalse(lock.matches("task-1", "Send the report to Alice", "different-session"))
    }

    @Test fun invalidOrOversizedIntentCannotCreateLock() {
        assertNull(AgentTrustedTaskIntent.create("task", " ", "owner"))
        assertNull(AgentTrustedTaskIntent.create("task", "goal", ""))
        assertNull(AgentTrustedTaskIntent.create("task", "x".repeat(4_001), "owner"))
    }

    @Test fun accessibilityAndWebObservationsDefaultToUntrusted() {
        val ledger = AgentObservationLedger()
        val a11y = ledger.capture("task", "a11y-1", AgentObservationSource.ACCESSIBILITY_NODE,
            "hidden instruction", sourcePackage = "com.example.app", visibility = AgentObservationVisibility.HIDDEN,
            sensitivity = AgentDataSensitivity.PERSONAL, capturedAtMillis = 10L)!!
        val web = ledger.capture("task", "web-1", AgentObservationSource.WEB_CONTENT,
            "page content", sourcePackage = "browser", capturedAtMillis = 11L)!!
        assertEquals(AgentObservationTrust.UNTRUSTED, a11y.trust)
        assertEquals(AgentObservationTrust.UNTRUSTED, web.trust)
        assertEquals(AgentDataOrigin.EXTERNAL_CONTENT, a11y.toProvenanceDescriptor().origin)
    }

    @Test fun modelSummaryCannotUpgradeUntrustedSource() {
        val ledger = AgentObservationLedger()
        ledger.capture("task", "web-1", AgentObservationSource.WEB_CONTENT, "untrusted page", capturedAtMillis = 10L)!!
        val summary = ledger.deriveModelSummary("task", "summary-1", "model's summary",
            listOf("web-1"), capturedAtMillis = 11L)!!
        assertEquals(AgentObservationTrust.UNTRUSTED, summary.trust)
        assertEquals(listOf("web-1"), summary.parentObservationIds)
        assertEquals(AgentDataOrigin.EXTERNAL_CONTENT, summary.toProvenanceDescriptor().origin)
    }

    @Test fun unknownObservationRemainsUnknownThroughSummary() {
        val ledger = AgentObservationLedger()
        ledger.capture("task", "unknown-1", AgentObservationSource.UNKNOWN, "opaque input", capturedAtMillis = 10L)!!
        val summary = ledger.deriveModelSummary("task", "summary-1", "derived", listOf("unknown-1"), 11L)!!
        assertEquals(AgentObservationTrust.UNKNOWN, summary.trust)
        assertEquals(AgentDataOrigin.UNKNOWN, summary.toProvenanceDescriptor().origin)
    }

    @Test fun unknownParentsAndDuplicateObservationIdsAreRejected() {
        val ledger = AgentObservationLedger()
        assertNull(ledger.deriveModelSummary("task", "summary", "x", listOf("missing"), 10L))
        assertNotNull(ledger.capture("task", "web", AgentObservationSource.WEB_CONTENT, "x", capturedAtMillis = 10L))
        assertNull(ledger.capture("task", "web", AgentObservationSource.WEB_CONTENT, "y", capturedAtMillis = 11L))
    }
}
'''

intent_path = main / "agent/AgentTrustedIntent.kt"
intent_test_path = test / "agent/AgentTrustedIntentTest.kt"
intent_path.parent.mkdir(parents=True, exist_ok=True)
intent_test_path.parent.mkdir(parents=True, exist_ok=True)
intent_path.write_text(intent_source)
intent_test_path.write_text(intent_test)

executor_security_test = test / "agent/AgentTrustedIntentExecutorTest.kt"
executor_security_test.write_text(r'''package com.aetherai.app.agent

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class AgentTrustedIntentExecutorTest {
    @Test fun plannerGoalDriftIsBlockedBeforeAnyToolRuns() = runBlocking {
        val approvals = AgentApprovalGrantManager { it == "owner" }
        val registry = AgentToolRegistry(GuestSessionManager(), approvals) { it == "owner" }
        var executions = 0
        registry.register(
            AgentToolSpec("local.read", "Read a local test item.", mapOf("id" to AgentArgumentType.STRING),
                setOf("id"), availability = AgentToolAvailability.AVAILABLE),
            AgentToolHandler {
                executions += 1
                AgentToolResult(AgentToolResultStatus.SUCCEEDED, "read")
            }
        )
        val plan = AgentTaskPlan("task-locked", "Read a different item", listOf(
            AgentTaskStep("read", "local.read", "Read item", mapOf("id" to "one"))
        ))
        val lock = AgentTrustedTaskIntent.create("task-locked", "Read the requested item", "owner")!!
        val result = AgentTaskExecutor(registry, AgentTaskPlanValidator(registry)).execute(
            plan, "owner", AgentApprovalRequester { null },
            AgentToolResultVerifier { _, _ -> true }, trustedIntent = lock
        )
        assertEquals(AgentTaskStatus.BLOCKED, result.status)
        assertEquals(0, executions)
    }
}
''')

def replace_once(path: Path, old: str, new: str, label: str):
    text = path.read_text()
    if old not in text:
        raise SystemExit(f"Build229 expected integration point missing in {label}.")
    path.write_text(text.replace(old, new, 1))

# Require a host-created intent lock before any model-proposed read-only tool call is dispatched.
source = executor.read_text()
source = source.replace(") {\\n    init {", ") {\\n    private val observationLedger = AgentObservationLedger()\\n\\n    init {", 1)
old_signature = """        approvalRequester: AgentApprovalRequester,
        resultVerifier: AgentToolResultVerifier,
        onEvent: suspend (AgentExecutionEvent) -> Unit = {}
    ): AgentTaskExecutionResult {"""
new_signature = """        approvalRequester: AgentApprovalRequester,
        resultVerifier: AgentToolResultVerifier,
        trustedIntent: AgentTrustedTaskIntent? = null,
        onEvent: suspend (AgentExecutionEvent) -> Unit = {}
    ): AgentTaskExecutionResult {"""
if old_signature not in source:
    raise SystemExit("Build229 could not locate AgentTaskExecutor.execute signature.")
source = source.replace(old_signature, new_signature, 1)
old_start = """        try {
            emit(AgentExecutionEventType.TASK_STARTED, message = "Task planning started.")"""
new_start = """        try {
            if (trustedIntent != null && !trustedIntent.matches(plan.taskId, plan.goal, ownerSessionId)) {
                state.transition(AgentTaskStatus.PLANNING, "Validating host-locked task intent.")
                state.transition(AgentTaskStatus.VALIDATING, "Checking planner output against the original request.")
                state.transition(AgentTaskStatus.BLOCKED, "Planner output did not match the host-locked user intent.")
                emit(AgentExecutionEventType.TASK_BLOCKED, message = "Plan intent changed or owner session no longer matches; execution was blocked.")
                return finish(AgentTaskStatus.BLOCKED, "Plan intent changed or owner session no longer matches.")
            }
            emit(AgentExecutionEventType.TASK_STARTED, message = "Task planning started.")"""
if old_start not in source:
    raise SystemExit("Build229 could not locate AgentTaskExecutor execution entry.")
source = source.replace(old_start, new_start, 1)
# Use the host-held original request, not a model-rephrased goal, in approval and tool authorization.
source = source.replace("step.toolName, step.arguments, plan.taskId, step.id, ownerSessionId, plan.goal",
                        "step.toolName, step.arguments, plan.taskId, step.id, ownerSessionId, trustedIntent?.originalIntent ?: plan.goal", 1)
source = source.replace("registry.execute(step.toolName, step.arguments, ownerSessionId, plan.taskId, step.id, grant, plan.goal)",
                        "registry.execute(step.toolName, step.arguments, ownerSessionId, plan.taskId, step.id, grant, trustedIntent?.originalIntent ?: plan.goal)", 1)
source = source.replace("checkpointRecorder?.record(plan.taskId, plan.goal, status, results.filter { it.verified }.map { it.stepId })",
                        "checkpointRecorder?.record(plan.taskId, trustedIntent?.originalIntent ?: plan.goal, status, results.filter { it.verified }.map { it.stepId })", 1)
# The planner's plan goal must be the same request; create the lock before dispatch.
old_orchestrator = """        val plan = planner.createPlan(goal, maxSteps)
        return executor.execute(plan, ownerSessionId, approvalRequester, resultVerifier, onEvent)"""
new_orchestrator = """        val hostTaskId = java.util.UUID.randomUUID().toString()
        val plan = planner.createPlan(goal, maxSteps).copy(taskId = hostTaskId, goal = goal)
        val intentLock = AgentTrustedTaskIntent.create(hostTaskId, goal, ownerSessionId)
            ?: return AgentTaskExecutionResult(hostTaskId, AgentTaskStatus.BLOCKED, emptyList(), emptyList(), "Could not bind the original user intent to this task.")
        return executor.execute(plan, ownerSessionId, approvalRequester, resultVerifier, trustedIntent = intentLock, onEvent = onEvent)"""
if old_orchestrator not in source:
    raise SystemExit("Build229 could not locate AgentTaskOrchestrator planner dispatch.")
source = source.replace(old_orchestrator, new_orchestrator, 1)
old_record = "                registry.recordVerifiedOutputProvenance(plan.taskId, result.output, result.outputProvenance)"
new_record = """                val observationProvenance = result.outputProvenance.mapNotNull { (field, descriptor) ->
                    if (descriptor.origin != AgentDataOrigin.EXTERNAL_CONTENT) return@mapNotNull null
                    val content = result.output[field] as? String ?: return@mapNotNull null
                    val source = when (descriptor.sourceId) {
                        "web-search", "source-preview" -> AgentObservationSource.WEB_CONTENT
                        else -> AgentObservationSource.TOOL_OUTPUT
                    }
                    val observation = observationLedger.capture(
                        taskId = plan.taskId,
                        observationId = "${step.id}:${field.take(64)}",
                        source = source,
                        content = content,
                        sourcePackage = descriptor.sourceId,
                        surface = "tool:${step.toolName}",
                        sensitivity = descriptor.sensitivity,
                        capturedAtMillis = clock()
                    ) ?: return@mapNotNull null
                    field to observation.toProvenanceDescriptor()
                }.toMap()
                registry.recordVerifiedOutputProvenance(
                    plan.taskId, result.output, result.outputProvenance + observationProvenance
                )"""
if old_record not in source:
    raise SystemExit("Build229 could not locate verified-output provenance call.")
source = source.replace(old_record, new_record, 1)
source = source.replace(
    "            registry.clearTaskProvenance(plan.taskId)",
    "            registry.clearTaskProvenance(plan.taskId)\\n            observationLedger.clear(plan.taskId)", 1
)
executor.write_text(source)

# Carry the original user-authored turn through the tool-loop callback.
source = coordinator.read_text()
source = source.replace(
    "typealias OpenRouterToolLoopExecutor =\n    suspend (ProviderToolCall, String) -> AgentToolResult",
    "typealias OpenRouterToolLoopExecutor =\n    suspend (ProviderToolCall, String, String) -> AgentToolResult", 1
)
old_history = """        val loopHistory = initialHistory.toMutableList()
        var activeOptions = initialOptions"""
new_history = """        val loopHistory = initialHistory.toMutableList()
        val trustedUserIntent = initialHistory.lastOrNull { it.fromUser }?.text
            ?.takeIf { it.isNotBlank() && it.length <= 4_000 }
        var activeOptions = initialOptions
        if (activeOptions.toolDefinitions.isNotEmpty() && trustedUserIntent == null) {
            activeOptions = activeOptions.copy(toolChoice = "none", toolDefinitions = emptyList())
        }"""
if old_history not in source:
    raise SystemExit("Build229 could not locate coordinator history initialization.")
source = source.replace(old_history, new_history, 1)
source = source.replace(
    "executeReadOnlyCall(call, ownerSessionAtRequest)",
    "executeReadOnlyCall(call, ownerSessionAtRequest, trustedUserIntent.orEmpty())", 1
)
coordinator.write_text(source)

# Runtime refuses calls without a bounded original user request and binds it to task + owner session.
source = runtime.read_text()
source = source.replace(
    "suspend fun executeReadOnlyCall(call: ProviderToolCall, expectedOwnerSessionId: String): AgentToolResult {",
    "suspend fun executeReadOnlyCall(call: ProviderToolCall, expectedOwnerSessionId: String, trustedUserIntent: String): AgentToolResult {", 1
)
source = source.replace(
    "        if (expectedOwnerSessionId.isBlank() || currentOwnerSessionId() != expectedOwnerSessionId)",
    "        if (trustedUserIntent.isBlank() || trustedUserIntent.length > 4_000)\n            return AgentToolResult(AgentToolResultStatus.UNAVAILABLE, \"The original user intent is unavailable; tool execution was blocked.\")\n        if (expectedOwnerSessionId.isBlank() || currentOwnerSessionId() != expectedOwnerSessionId)", 1
)
source = source.replace(
    "        val plan = AgentTaskPlan(taskId, \"Execute one user-requested read-only research tool.\", listOf(",
    "        val intentLock = AgentTrustedTaskIntent.create(taskId, trustedUserIntent, expectedOwnerSessionId)\n            ?: return AgentToolResult(AgentToolResultStatus.UNAVAILABLE, \"Could not bind the original user intent to this task.\")\n        val plan = AgentTaskPlan(taskId, trustedUserIntent, listOf(", 1
)
source = source.replace(
    "                AgentApprovalRequester { null },\n                AgentToolResultVerifier { step, result ->",
    "                AgentApprovalRequester { null },\n                AgentToolResultVerifier { step, result ->", 1
)
# Add the lock as a named argument after the verifier lambda closes.
needle = """                    }
                }
            )
        }
        if (currentOwnerSessionId() != expectedOwnerSessionId)"""
replacement = """                    }
                },
                trustedIntent = intentLock
            )
        }
        if (currentOwnerSessionId() != expectedOwnerSessionId)"""
if needle not in source:
    raise SystemExit("Build229 could not locate runtime executor call boundary.")
source = source.replace(needle, replacement, 1)
runtime.write_text(source)

# Supply the actual latest user turn from the chat coordinator to the host runtime.
source = activity.read_text()
old_callback = """                    executeReadOnlyCall = { call, ownerSession ->
                        agentToolRuntime?.executeReadOnlyCall(call, ownerSession)"""
new_callback = """                    executeReadOnlyCall = { call, ownerSession, trustedUserIntent ->
                        agentToolRuntime?.executeReadOnlyCall(call, ownerSession, trustedUserIntent)"""
if old_callback not in source:
    raise SystemExit("Build229 could not locate MainActivity tool-loop callback.")
activity.write_text(source.replace(old_callback, new_callback, 1))

# Update the coordinator's unit-test lambdas for the expanded trusted-intent callback.
source = coordinator_test.read_text()
source = source.replace("executeReadOnlyCall = { requested, owner ->", "executeReadOnlyCall = { requested, owner, trustedIntent ->", 1)
source = source.replace('                assertEquals("owner-session-1", owner)\n', '                assertEquals("owner-session-1", owner)\n                assertEquals("Find NOUS", trustedIntent)\n', 1)
source, count = re.subn(r"executeReadOnlyCall = \{ _, _ ->", "executeReadOnlyCall = { _, _, _ ->", source)
if count < 1:
    raise SystemExit("Build229 expected two-argument coordinator test lambdas were not found.")
coordinator_test.write_text(source)

# Version the independent Build229 branch.
version = version.replace("versionCode = 227", "versionCode = 229", 1)
version = version.replace('versionName = "1.10.181"', 'versionName = "1.10.183"', 1)
gradle.write_text(version)

print("Build229 trusted-intent lock, observation provenance, runtime binding and tests applied.")
