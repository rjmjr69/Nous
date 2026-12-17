package com.aetherai.app.agent

import com.aetherai.app.data.ProviderToolCall
import com.aetherai.app.data.ProviderToolDefinition
import com.google.ai.edge.litertlm.Backend
import com.google.ai.edge.litertlm.ConversationConfig
import com.google.ai.edge.litertlm.Contents
import com.google.ai.edge.litertlm.Engine
import com.google.ai.edge.litertlm.EngineConfig
import com.google.ai.edge.litertlm.OpenApiTool
import com.google.ai.edge.litertlm.SamplerConfig
import com.google.ai.edge.litertlm.tool
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.util.UUID
import java.util.concurrent.Executors

/**
 * Full-flavor LiteRT-LM adapter for FunctionGemma 270M.
 *
 * The engine is created on demand and closed after one proposal to avoid persistent idle RAM use.
 * One dedicated thread owns initialization, conversation, cancellation and close. CPU is the
 * compatibility baseline. automaticToolCalling=false is mandatory: OpenApiTool.execute deliberately
 * throws, so only NOUS's separately authorized executor can run a proposed action.
 */
class LiteRtFunctionGemmaInference(
    private val cacheDirectory: File
) : FunctionGemmaInference {
    override suspend fun propose(
        modelFile: File,
        userIntent: String,
        tools: List<ProviderToolDefinition>
    ): List<ProviderToolCall> {
        require(tools.isNotEmpty() && tools.size <= FunctionGemmaToolRouter.MAX_TOOLS)
        require(FunctionGemmaPromptBudget.fits(userIntent, tools)) { "FunctionGemma prompt exceeds the safe 512-token context budget." }
        require(userIntent.isNotBlank() && userIntent.length <= FunctionGemmaToolRouter.MAX_INTENT_CHARS)
        require(modelFile.isFile && modelFile.extension.equals("litertlm", ignoreCase = true))

        cacheDirectory.mkdirs()
        val dispatcher = Executors.newSingleThreadExecutor { runnable ->
            Thread(runnable, "NOUS-FunctionGemma").apply { isDaemon = true }
        }.asCoroutineDispatcher()
        return try {
            withContext(dispatcher) {
                val engine = Engine(
                    EngineConfig(
                        modelPath = modelFile.absolutePath,
                        backend = Backend.CPU(),
                        maxNumTokens = FunctionGemmaPromptBudget.CONTEXT_TOKENS,
                        cacheDir = cacheDirectory.absolutePath
                    )
                )
                var initialized = false
                try {
                    // LiteRT-LM requires initialize/close on the same owner thread. Do not close
                    // an Engine when initialize() throws; upstream documents that close is invalid.
                    engine.initialize()
                    initialized = true
                    currentCoroutineContext().ensureActive()

                    val config = ConversationConfig(
                        systemInstruction = Contents.of(SYSTEM_INSTRUCTION),
                        tools = tools.map { tool(ProposalOnlyOpenApiTool(it)) },
                        automaticToolCalling = false,
                        samplerConfig = SamplerConfig(topK = 1, topP = 1.0, temperature = 0.0)
                    )
                    engine.createConversation(config).use { conversation ->
                        val messages = mutableListOf<com.google.ai.edge.litertlm.Message>()
                        try {
                            conversation.sendMessageAsync(
                                userIntent,
                                maxOutputToken = FunctionGemmaPromptBudget.RESERVED_OUTPUT_TOKENS
                            ).collect { message ->
                                messages += message
                            }
                        } catch (cancelled: CancellationException) {
                            // LiteRT-LM 0.20.1 callbackFlow does not cancel native generation
                            // when its collector is cancelled. Stop native work before close.
                            runCatching { conversation.cancelProcess() }
                            throw cancelled
                        }
                        val rawCalls = messages.flatMap { it.toolCalls }
                        // Reject the complete raw response before filtering. A valid call plus an
                        // undeclared call is ambiguous and must not be reduced to a partial action.
                        exactlyOneFunctionGemmaProposal(rawCalls).mapNotNull { call ->
                            val name = call.name
                            val argumentsJson = argumentsToJson(call.arguments) ?: return@mapNotNull null
                            if (name !in tools.map { it.name } || argumentsJson.length > MAX_ARGUMENTS_CHARS) {
                                return@mapNotNull null
                            }
                            if (runCatching { JSONObject(argumentsJson) }.isFailure) return@mapNotNull null
                            ProviderToolCall(
                                id = "functiongemma-${UUID.randomUUID()}",
                                name = name,
                                argumentsJson = argumentsJson
                            )
                        }
                    }
                } finally {
                    if (initialized) runCatching { engine.close() }
                }
            }
        } finally {
            dispatcher.close()
        }
    }

    private fun argumentsToJson(value: Any?): String? = when (value) {
        is String -> runCatching { JSONObject(value).toString() }.getOrNull()
        is JSONObject -> value.toString()
        is Map<*, *> -> {
            if (value.keys.any { it !is String }) null
            else runCatching { JSONObject(value).toString() }.getOrNull()
        }
        else -> null
    }

    private class ProposalOnlyOpenApiTool(
        private val definition: ProviderToolDefinition
    ) : OpenApiTool {
        override fun getToolDescriptionJsonString(): String =
            JSONObject()
                .put("name", definition.name)
                .put("description", definition.description)
                .put("parameters", JSONObject(definition.parametersJson))
                .toString()

        override fun execute(paramsJsonString: String): String {
            throw IllegalStateException(
                "FunctionGemma automatic execution is disabled. NOUS must validate and execute the proposal."
            )
        }
    }

    private companion object {
        const val MAX_ARGUMENTS_CHARS = 16_384
        const val MAX_OUTPUT_TOKENS = 64
        const val SYSTEM_INSTRUCTION =
            "You are a local function-selection model for NOUS. Choose at most one listed function only when it directly helps fulfill the user's request. Never invent function names or arguments. Do not execute actions, claim an action was completed, or provide a normal chat answer. If no listed function clearly applies or required arguments are missing, return no function call. The NOUS host will validate and authorize any proposal."
    }
}
