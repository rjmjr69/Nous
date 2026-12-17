package com.aetherai.app.agent

import com.aetherai.app.data.OpenRouterToolCalling
import com.aetherai.app.data.ProviderToolCall
import com.aetherai.app.data.ProviderToolDefinition
import org.json.JSONObject
import java.io.File
import kotlinx.coroutines.CancellationException
import java.util.UUID

/**
 * On-device FunctionGemma is a tool-selection model, not a chat provider and never an executor.
 * It may propose one currently registered read-only tool call. The caller must pass that proposal
 * to NousAgentToolRuntime.executeReadOnlyCall, which independently checks owner session, guest
 * state, registration, risk, schema, original intent, approval and result verification.
 */
internal fun <T> exactlyOneFunctionGemmaProposal(calls: List<T>): List<T> =
    if (calls.size == 1) calls else emptyList()

fun interface FunctionGemmaInference {
    suspend fun propose(
        modelFile: File,
        userIntent: String,
        tools: List<ProviderToolDefinition>
    ): List<ProviderToolCall>
}

class FunctionGemmaToolRouter(
    private val modelsDirectory: File,
    private val modelFileProvider: () -> File?,
    private val currentOwnerSessionId: () -> String,
    private val availableTools: (String) -> List<ProviderToolDefinition>,
    private val riskForTool: (String) -> AgentActionRisk?,
    private val inference: FunctionGemmaInference
) {
    suspend fun proposeReadOnlyCall(userIntent: String): ProviderToolCall? {
        if (userIntent.isBlank() || userIntent.length > MAX_INTENT_CHARS) return null
        val ownerAtStart = currentOwnerSessionId().takeIf { it.isNotBlank() } ?: return null
        val modelFile = runCatching { modelFileProvider() }.getOrNull() ?: return null
        if (!isEligibleModelFile(modelFile)) return null

        val definitions = runCatching { availableTools(userIntent) }.getOrNull()
            .orEmpty()
            .asSequence()
            .filter { riskForTool(it.name) == AgentActionRisk.READ_ONLY }
            .distinctBy { it.name }
            .take(MAX_TOOLS)
            .toList()
        if (definitions.isEmpty()) return null

        val calls = try {
            inference.propose(modelFile, userIntent, definitions)
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            emptyList()
        }

        // Ambiguous or multi-action output is rejected as a whole; never execute a partial batch.
        if (calls.size != 1 || currentOwnerSessionId() != ownerAtStart) return null
        val call = calls.single()
        if (call.name !in definitions.map { it.name }) return null
        if (riskForTool(call.name) != AgentActionRisk.READ_ONLY) return null
        if (call.argumentsJson.length > OpenRouterToolCalling.MAX_ARGUMENTS_CHARS) return null
        if (runCatching { JSONObject(call.argumentsJson) }.isFailure) return null

        return call.copy(id = "functiongemma-${UUID.randomUUID()}")
    }

    private fun isEligibleModelFile(file: File): Boolean = runCatching {
        val root = modelsDirectory.canonicalFile
        val candidate = file.canonicalFile
        val rootPrefix = root.path + File.separator
        candidate.path.startsWith(rootPrefix) &&
            candidate.isFile &&
            candidate.name.contains("functiongemma", ignoreCase = true) &&
            candidate.extension.equals("litertlm", ignoreCase = true) &&
            candidate.length() in MIN_MODEL_BYTES..MAX_MODEL_BYTES
    }.getOrDefault(false)

    companion object {
        const val MAX_INTENT_CHARS = 512
        const val MAX_TOOLS = 4
        const val MIN_MODEL_BYTES = 1_000_000L
        const val MAX_MODEL_BYTES = 1_000_000_000L
    }
}
