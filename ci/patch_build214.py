#!/usr/bin/env python3
from pathlib import Path
import sys
root=Path(sys.argv[1]); base=root/"app/src/main/java/com/aetherai/app"
chat=base/"data/ChatMessage.kt"; provider=base/"data/OpenAiCompatibleProvider.kt"; calling=base/"data/OpenRouterToolCalling.kt"
runtime=base/"agent/NousAgentToolRuntime.kt"; executor=base/"agent/AgentTaskExecutor.kt"; activity=base/"MainActivity.kt"
test=root/"app/src/test/java/com/aetherai/app/data/OpenRouterToolTranscriptTest.kt"; gradle=root/"app/build.gradle.kts"

s=chat.read_text(encoding="utf-8")
if 'val protocolRole: String = ""' not in s:
 s=s.replace('    val costCredits: String = ""\n)', '''    val costCredits: String = "",
    /** Ephemeral OpenAI-compatible transcript role; blank preserves legacy behavior. */
    val protocolRole: String = "",
    val toolCalls: List<ProviderToolCall> = emptyList(),
    val toolCallId: String = "",
    val toolName: String = ""
)''')
chat.write_text(s, encoding="utf-8")

s=calling.read_text(encoding="utf-8").replace("const val MAX_TOOL_CALLS = 8", "const val MAX_TOOL_CALLS = 4")
if "object OpenRouterToolTranscript" not in s:
 s += '''

object OpenRouterToolTranscript {
    const val MAX_ROUNDS = 2
    const val MAX_CALLS_PER_TURN = 4
    const val MAX_RESULT_CHARS = 12 * 1024
    const val MAX_TOTAL_RESULT_CHARS = 32 * 1024

    fun assistantToolCallMessage(content: String, calls: List<ProviderToolCall>): JSONObject {
        require(calls.isNotEmpty() && calls.size <= MAX_CALLS_PER_TURN)
        val array = JSONArray()
        calls.forEach { call ->
            require(call.id.matches(Regex("[A-Za-z0-9_-]{1,128}")))
            require(call.name.matches(Regex("[a-z][a-z0-9_.-]{1,63}")))
            require(call.argumentsJson.length <= OpenRouterToolCalling.MAX_ARGUMENTS_CHARS)
            array.put(JSONObject().put("id", call.id).put("type", "function")
                .put("function", JSONObject().put("name", call.name).put("arguments", call.argumentsJson)))
        }
        return JSONObject().put("role", "assistant").put("content", content).put("tool_calls", array)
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
'''
calling.write_text(s, encoding="utf-8")

s=provider.read_text(encoding="utf-8").replace("        val recent = history.takeLast(24)","        val recent = OpenRouterToolTranscript.completeHistoryWindow(history, 24)")
old='''            if (validImageParts.isNotEmpty()) {
                val contentArray = JSONArray()
                if (item.text.isNotBlank()) {
                    contentArray.put(JSONObject().put("type", "text").put("text", item.text))
                }
                validImageParts.forEach { contentArray.put(it) }
                messages.put(
                    JSONObject()
                        .put("role", "user")
                        .put("content", contentArray)
                )
            } else {
                messages.put(
                    JSONObject()
                        .put("role", if (item.fromUser) "user" else "assistant")
                        .put("content", item.text)
                )
            }'''
new='''            when (item.protocolRole) {
                "tool" -> if (item.toolCallId.isNotBlank() && item.toolName.isNotBlank()) {
                    messages.put(OpenRouterToolTranscript.toolResultMessage(
                        item.toolCallId, item.toolName, item.text.take(OpenRouterToolTranscript.MAX_RESULT_CHARS)
                    ))
                }
                "assistant" -> if (item.toolCalls.isNotEmpty()) {
                    messages.put(OpenRouterToolTranscript.assistantToolCallMessage(item.text, item.toolCalls))
                } else messages.put(JSONObject().put("role", "assistant").put("content", item.text))
                else -> if (validImageParts.isNotEmpty()) {
                    val contentArray = JSONArray()
                    if (item.text.isNotBlank()) contentArray.put(JSONObject().put("type", "text").put("text", item.text))
                    validImageParts.forEach { contentArray.put(it) }
                    messages.put(JSONObject().put("role", "user").put("content", contentArray))
                } else messages.put(JSONObject().put("role", if (item.fromUser) "user" else "assistant").put("content", item.text))
            }'''
if old in s:
    s = s.replace(old, new, 1)
elif "when (item.protocolRole)" not in s:
    raise SystemExit("Provider message serialization anchor missing and replacement is absent")
provider.write_text(s, encoding="utf-8")

s=executor.read_text(encoding="utf-8")
s=s.replace('''    val verified: Boolean,
    val message: String
)''','''    val verified: Boolean,
    val message: String,
    val output: Map<String, Any?> = emptyMap()
)''',1)
s=s.replace('results += AgentStepExecutionResult(step.id, step.toolName, result.status, verified, result.message)',
            'results += AgentStepExecutionResult(step.id, step.toolName, result.status, verified, result.message, result.output)',1)
executor.write_text(s, encoding="utf-8")

s=runtime.read_text(encoding="utf-8")
if "import org.json.JSONObject" not in s:
 s=s.replace("import com.aetherai.app.data.WebSearchHelper", "import com.aetherai.app.data.WebSearchHelper\nimport com.aetherai.app.data.ProviderToolCall\nimport com.aetherai.app.data.OpenRouterToolCalling\nimport com.aetherai.app.data.OpenRouterToolTranscript\nimport org.json.JSONObject")
if "suspend fun executeReadOnlyCall" not in s:
 insert='''
    /** Executes a single untrusted provider proposal through the app-owned plan validator/executor. */
    suspend fun executeReadOnlyCall(call: ProviderToolCall, expectedOwnerSessionId: String): AgentToolResult {
        if (expectedOwnerSessionId.isBlank() || currentOwnerSessionId() != expectedOwnerSessionId)
            return AgentToolResult(AgentToolResultStatus.UNAVAILABLE, "Owner session changed before tool execution.")
        if (guestSessionManager.authorize(GuestOperation.EXECUTE_AGENT_TOOL).decision != GuestDecision.NO_ACTIVE_SESSION)
            return AgentToolResult(AgentToolResultStatus.UNAVAILABLE, "Agent tools are unavailable during guest sessions.")
        val spec = registry.find(call.name) ?: return AgentToolResult(AgentToolResultStatus.UNAVAILABLE, "Tool is not registered.")
        if (spec.risk != AgentActionRisk.READ_ONLY || !registry.isExecutable(call.name))
            return AgentToolResult(AgentToolResultStatus.UNAVAILABLE, "Only registered read-only tools are available in chat.")
        if (call.argumentsJson.length > OpenRouterToolCalling.MAX_ARGUMENTS_CHARS)
            return AgentToolResult(AgentToolResultStatus.INVALID_ARGUMENTS, "Tool arguments exceed the size limit.")
        val json = runCatching { JSONObject(call.argumentsJson) }.getOrNull()
            ?: return AgentToolResult(AgentToolResultStatus.INVALID_ARGUMENTS, "Tool arguments must be a JSON object.")
        val args = linkedMapOf<String, Any?>()
        val keys = json.keys()
        while (keys.hasNext()) {
            val key = keys.next()
            when (val value = json.opt(key)) {
                is String, is Boolean, is Number -> args[key] = value
                else -> return AgentToolResult(AgentToolResultStatus.INVALID_ARGUMENTS, "Nested argument values are not accepted.")
            }
        }
        val errors = registry.validateArgumentsFor(call.name, args)
        if (errors.isNotEmpty()) return AgentToolResult(AgentToolResultStatus.INVALID_ARGUMENTS, errors.joinToString(" "))
        val taskId = java.util.UUID.randomUUID().toString()
        val plan = AgentTaskPlan(taskId, "Execute one user-requested read-only research tool.", listOf(
            AgentTaskStep("tool-1", call.name, "Run the app-registered read-only handler.", args)
        ))
        val execution = taskExecutor.execute(
            plan, expectedOwnerSessionId,
            AgentApprovalRequester { null },
            AgentToolResultVerifier { step, result ->
                if (result.status != AgentToolResultStatus.SUCCEEDED) false else when (step.toolName) {
                    "nous.web_search" -> (result.output["sourceUrl"] as? String)?.startsWith("https://", true) == true &&
                        !(result.output["summary"] as? String).isNullOrBlank()
                    "nous.fetch_source_preview" -> (result.output["finalUrl"] as? String)?.startsWith("https://", true) == true &&
                        !(result.output["excerpt"] as? String).isNullOrBlank() &&
                        (result.output["contentSha256"] as? String)?.matches(Regex("[a-fA-F0-9]{64}")) == true
                    else -> false
                }
            }
        )
        if (currentOwnerSessionId() != expectedOwnerSessionId)
            return AgentToolResult(AgentToolResultStatus.UNAVAILABLE, "Owner session changed while the tool was running.")
        val step = execution.stepResults.firstOrNull()
        if (execution.status != AgentTaskStatus.COMPLETED || step == null || !step.verified)
            return AgentToolResult(AgentToolResultStatus.FAILED, execution.failureReason ?: step?.message ?: "Tool result could not be verified.")
        val encoded = runCatching { JSONObject(step.output).toString() }.getOrDefault("{}")
        if (encoded.length > OpenRouterToolTranscript.MAX_RESULT_CHARS)
            return AgentToolResult(AgentToolResultStatus.FAILED, "Tool result exceeded the safe output limit.")
        return AgentToolResult(AgentToolResultStatus.SUCCEEDED, step.message, step.output)
    }

'''
 anchor="    /** Tools are not even advertised in guest mode or without a live owner session. */"
 if anchor not in s: raise SystemExit("Runtime insertion anchor missing")
 s=s.replace(anchor,insert+anchor,1)
runtime.write_text(s, encoding="utf-8")

# Pass runtime into NousApp.
s=activity.read_text(encoding="utf-8")
if "import com.aetherai.app.data.OpenRouterToolTranscript" not in s:
 s=s.replace("import com.aetherai.app.data.ChatMessage", "import com.aetherai.app.data.ChatMessage\nimport com.aetherai.app.data.OpenRouterToolTranscript")
if "agentToolRuntime = nousAgentToolRuntime" not in s:
 s=s.replace('''                    guestSessionManager = guestSessionManager
                )''','''                    guestSessionManager = guestSessionManager,
                    agentToolRuntime = nousAgentToolRuntime
                )''',1)
 s=s.replace('''    guestSessionManager: com.aetherai.app.agent.GuestSessionManager
) {''','''    guestSessionManager: com.aetherai.app.agent.GuestSessionManager,
    agentToolRuntime: com.aetherai.app.agent.NousAgentToolRuntime?
) {''',1)

# Add exact model capability preflight to request options.
old='''                val executionOptions = modeOptions.copy(
                    routingModeLabel = diagnosticModeLabel,
                    plannedRouteOrder = diagnosticRouteOrder,
                    eligibleRouteCount = modeRoutes.size
                )'''
new='''                val availableAgentTools = if (!guestMode) agentToolRuntime?.availableToolDefinitions().orEmpty() else emptyList()
                val toolCapableRoutes = modeRoutes.filter { it.providerId == "openrouter" && it.supportsTools }
                val enableClientTools = availableAgentTools.isNotEmpty() && toolCapableRoutes.isNotEmpty()
                val executionRoutes = if (enableClientTools) toolCapableRoutes else modeRoutes
                val executionOptions = modeOptions.copy(
                    routingModeLabel = diagnosticModeLabel,
                    plannedRouteOrder = executionRoutes.joinToString(" → ") { "${it.providerId}:${it.model}" },
                    eligibleRouteCount = executionRoutes.size,
                    toolDefinitions = if (enableClientTools) availableAgentTools.take(OpenRouterToolTranscript.MAX_CALLS_PER_TURN) else emptyList()
                )'''
if old in s:
 s=s.replace(old,new,1)
elif "val availableAgentTools =" not in s:
 raise SystemExit("Execution options anchor missing and replacement is absent")

# Replace one-shot stream call with bounded tool loop.
legacy_stream_anchor = "                var lastAnsweredProviderId = selectedProvider\n                router.streamExecute(modeRoutes, effectiveHistory, executionOptions).collect { event ->"
if legacy_stream_anchor in s:
 start=s.index(legacy_stream_anchor)
 end_marker="                val elapsedMs = (android.os.SystemClock.elapsedRealtime() - requestStartMs).coerceAtLeast(1L)"
 end=s.index(end_marker,start)
 newblock='''                var lastAnsweredProviderId = selectedProvider
                val loopHistory = effectiveHistory.toMutableList()
                var activeOptions = executionOptions
                var rounds = 0
                var callsUsed = 0
                val usedCallIds = mutableSetOf<String>()
                var aggregateToolOutputChars = 0
                val ownerSessionAtRequest = if (activeOptions.toolDefinitions.isNotEmpty()) agentToolRuntime?.currentOwnerSessionId().orEmpty() else ""
                while (true) {
                    var finalEvent: com.aetherai.app.data.StreamRouteEvent? = null
                    val hasToolTranscript = loopHistory.any { it.protocolRole.isNotBlank() }
                    val routesForRound = if (activeOptions.toolDefinitions.isNotEmpty() || hasToolTranscript) toolCapableRoutes else modeRoutes
                    router.streamExecute(routesForRound, loopHistory, activeOptions).collect { event ->
                        lastAnsweredProviderId = event.providerId
                        if (!guestMode && event.isDone && event.providerId == "openrouter") {
                            openRouterUsageLedger.record(com.aetherai.app.data.OpenRouterUsageEntry(
                                timestamp = System.currentTimeMillis(), model = event.actualModelId.ifBlank { event.modelId },
                                requestId = event.requestId, promptTokens = event.promptTokens,
                                completionTokens = event.completionTokens, totalTokens = event.totalTokens,
                                reportedCostCredits = event.costCredits
                            ))
                        }
                        if (event.isDone) finalEvent = event
                        val combinedText = if (!resumePartialThought.isNullOrBlank()) resumePartialThought.trimEnd() + "\\n" + event.accumulatedText else event.accumulatedText
                        latestAccumulated = combinedText
                        pausedThoughtDraft = combinedText
                        val updatedMsg = ChatMessage(
                            id = streamMsgId, text = combinedText, fromUser = false,
                            providerName = event.providerName, modelId = event.modelId,
                            didFailOver = event.didFailOver, routingModeLabel = event.routingModeLabel,
                            plannedRouteOrder = event.plannedRouteOrder, eligibleRouteCount = event.eligibleRouteCount,
                            routeExecutionTrace = event.routeExecutionTrace, fallbackReason = event.fallbackReason,
                            actualModelId = event.actualModelId, actualProviderName = event.actualProviderName,
                            requestId = event.requestId, promptTokens = event.promptTokens,
                            completionTokens = event.completionTokens, totalTokens = event.totalTokens,
                            costCredits = event.costCredits
                        )
                        if (!insertedBubble) { messages.add(updatedMsg); insertedBubble = true }
                        else { val idx = messages.indexOfLast { it.id == streamMsgId }; if (idx >= 0) messages[idx] = updatedMsg }
                    }
                    val completed = finalEvent ?: break
                    val calls = completed.toolCalls
                    if (calls.isEmpty() || activeOptions.toolDefinitions.isEmpty()) break
                    rounds += 1
                    val accepted = calls.filter { it.id !in usedCallIds }.distinctBy { it.id }.take(OpenRouterToolTranscript.MAX_CALLS_PER_TURN)
                    loopHistory.add(ChatMessage(text = completed.accumulatedText, fromUser = false, protocolRole = "assistant", toolCalls = accepted))
                    for ((callIndex, call) in accepted.withIndex()) {
                        val result = when {
                            !usedCallIds.add(call.id) -> com.aetherai.app.agent.AgentToolResult(com.aetherai.app.agent.AgentToolResultStatus.INVALID_ARGUMENTS, "Duplicate tool call ID rejected.")
                            callsUsed >= OpenRouterToolTranscript.MAX_CALLS_PER_TURN -> com.aetherai.app.agent.AgentToolResult(com.aetherai.app.agent.AgentToolResultStatus.UNAVAILABLE, "Per-turn tool-call limit reached.")
                            guestMode || agentToolRuntime == null -> com.aetherai.app.agent.AgentToolResult(com.aetherai.app.agent.AgentToolResultStatus.UNAVAILABLE, "Agent tools unavailable in this session.")
                            else -> {
                                callsUsed += 1
                                val progress = when (call.name) {
                                    "nous.web_search" -> "Searching public sources…"
                                    "nous.fetch_source_preview" -> "Reading a source preview…"
                                    else -> "Checking requested tool…"
                                }
                                val idx = messages.indexOfLast { it.id == streamMsgId }
                                if (idx >= 0) messages[idx] = messages[idx].copy(text = progress)
                                agentToolRuntime.executeReadOnlyCall(call, ownerSessionAtRequest)
                            }
                        }
                        val payload = org.json.JSONObject().put("status", result.status.name)
                            .put("message", result.message.take(1_000)).put("output", org.json.JSONObject(result.output)).toString()
                        val failureEnvelope = org.json.JSONObject().put("status", "FAILED")
                            .put("message", "Tool output omitted at the safe size limit.").toString()
                        val remainingAcceptedCalls = accepted.size - callIndex
                        val reservedFailureChars = failureEnvelope.length * remainingAcceptedCalls
                        val payloadBudget = (OpenRouterToolTranscript.MAX_TOTAL_RESULT_CHARS -
                            aggregateToolOutputChars - reservedFailureChars).coerceAtLeast(0)
                        val bounded = if (payload.length <= OpenRouterToolTranscript.MAX_RESULT_CHARS &&
                            payload.length <= payloadBudget) payload else failureEnvelope
                        aggregateToolOutputChars += bounded.length
                        loopHistory.add(ChatMessage(text = bounded, fromUser = false, protocolRole = "tool", toolCallId = call.id, toolName = call.name))
                    }
                    calls.drop(accepted.size).forEach { call ->
                        if (call.id.matches(Regex("[A-Za-z0-9_-]{1,128}")) &&
                            call.name.matches(Regex("[a-z][a-z0-9_.-]{1,63}")) && usedCallIds.add(call.id)) {
                            loopHistory.add(ChatMessage(
                                text = "Tool-call limit reached.",
                                fromUser = false, protocolRole = "tool", toolCallId = call.id, toolName = call.name
                            ))
                        }
                    }
                    if (!OpenRouterToolTranscript.canContinue(rounds, callsUsed)) {
                        activeOptions = activeOptions.copy(toolDefinitions = emptyList())
                    }
                }
'''
 s=s[:start]+newblock+s[end:]
elif "val loopHistory = effectiveHistory.toMutableList()" not in s:
 raise SystemExit("Bounded tool-loop replacement is missing")

activity.write_text(s, encoding="utf-8")

test.write_text("""package com.aetherai.app.data

import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class OpenRouterToolTranscriptTest {
    @Test fun assistantAndToolMessagesUseExpectedRoles() {
        val args = JSONObject().put("query", "NOUS").toString()
        val call = ProviderToolCall("call_123", "nous.web_search", args)
        val assistant = OpenRouterToolTranscript.assistantToolCallMessage("Searching", listOf(call))
        val result = OpenRouterToolTranscript.toolResultMessage("call_123", "nous.web_search", "ok")
        assertEquals("assistant", assistant.getString("role"))
        assertEquals("call_123", assistant.getJSONArray("tool_calls").getJSONObject(0).getString("id"))
        assertEquals("tool", result.getString("role"))
        assertEquals("call_123", result.getString("tool_call_id"))
    }

    @Test fun historyWindowDropsOrphanLeadingToolResults() {
        val history = listOf(
            ChatMessage(text="old", fromUser=true),
            ChatMessage(text="result", fromUser=false, protocolRole="tool", toolCallId="c1", toolName="nous.web_search"),
            ChatMessage(text="next", fromUser=true)
        )
        val window = OpenRouterToolTranscript.completeHistoryWindow(history, 2)
        assertEquals(1, window.size)
        assertEquals("next", window.single().text)
    }

    @Test fun loopLimitsAreBounded() {
        assertTrue(OpenRouterToolTranscript.canContinue(0,0))
        assertTrue(OpenRouterToolTranscript.canContinue(1,3))
        assertFalse(OpenRouterToolTranscript.canContinue(2,0))
        assertFalse(OpenRouterToolTranscript.canContinue(1,4))
    }

    @Test(expected=IllegalArgumentException::class)
    fun rejectsOversizedToolResults() {
        OpenRouterToolTranscript.toolResultMessage("c1","nous.web_search","x".repeat(OpenRouterToolTranscript.MAX_RESULT_CHARS+1))
    }
}
""", encoding="utf-8")

lines=gradle.read_text(encoding="utf-8").splitlines(keepends=True)
ci=next((i for i,x in enumerate(lines) if "versionCode" in x and "=" in x),None)
ni=next((i for i,x in enumerate(lines) if "versionName" in x and "=" in x),None)
if ci is None or ni is None: raise SystemExit("Version declarations not found")
left,right=lines[ci].split("=",1); current=int(right.strip())
if current==213:
 lines[ci]=left.rstrip()+" = 214"+("\n" if lines[ci].endswith("\n") else "")
 line=lines[ni]; q1=line.find('"'); q2=line.find('"',q1+1)
 parts=line[q1+1:q2].split(".")
 if len(parts)<3 or not parts[-1].isdigit(): raise SystemExit("Unexpected versionName")
 parts[-1]=str(int(parts[-1])+1); lines[ni]=line[:q1+1]+".".join(parts)+line[q2:]
 gradle.write_text("".join(lines), encoding="utf-8")
elif current!=214: raise SystemExit(f"Unexpected versionCode {current}")
print("Build214 bounded OpenRouter tool loop applied")
