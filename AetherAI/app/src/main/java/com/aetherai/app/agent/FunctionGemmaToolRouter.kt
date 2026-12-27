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

/** Conservative preflight estimate for FunctionGemma 270M's 512-token context. */
internal object FunctionGemmaPromptBudget {
    const val CONTEXT_TOKENS = 512
    const val RESERVED_OUTPUT_TOKENS = 64
    const val SAFETY_MARGIN_TOKENS = 24
    const val SYSTEM_INSTRUCTION = "You are a local function-selection model for NOUS. Choose at most one listed function only when it directly helps fulfill the user's request. Never invent function names or arguments. Do not execute actions, claim an action was completed, or provide a normal chat answer. If no listed function clearly applies or required arguments are missing, return no function call. The NOUS host will validate and authorize any proposal."
    fun estimatedPromptTokens(userIntent: String, tools: List<ProviderToolDefinition>): Int {
        val chars = SYSTEM_INSTRUCTION.length + userIntent.length + tools.sumOf { it.name.length + it.description.length + it.parametersJson.length }
        return (chars + 1) / 2
    }
    fun fits(userIntent: String, tools: List<ProviderToolDefinition>): Boolean =
        estimatedPromptTokens(userIntent, tools) + RESERVED_OUTPUT_TOKENS + SAFETY_MARGIN_TOKENS <= CONTEXT_TOKENS
}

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
        if (definitions.isEmpty() || !FunctionGemmaPromptBudget.fits(userIntent, definitions)) return null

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
        const val MAX_INTENT_CHARS = 256
        const val MAX_TOOLS = 2
        const val MIN_MODEL_BYTES = 1_000_000L
        const val MAX_MODEL_BYTES = 1_000_000_000L
    }
}
