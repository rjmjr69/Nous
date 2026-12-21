package com.aetherai.app.data

import com.aetherai.app.agent.AgentToolResult
import com.aetherai.app.agent.AgentToolResultStatus
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class OpenRouterChatToolLoopCoordinatorTest {
    private val toolDefinition = ProviderToolDefinition(
        name = "nous.web_search",
        description = "Search public web sources.",
        parametersJson = """{"type":"object","properties":{"query":{"type":"string"}},"required":["query"]}"""
    )
    private val toolOptions = ChatOptions(toolDefinitions = listOf(toolDefinition))
    private val ordinaryRoutes = listOf(ProviderRoute("gemini", "models/gemini-flash"))
    private val toolRoutes = listOf(
        ProviderRoute("openrouter", "free-tool-model", supportsTools = true),
        ProviderRoute("openrouter", "second-tool-model", supportsTools = true)
    )
    private val call = ProviderToolCall("call_1", "nous.web_search", """{"query":"NOUS"}""")

    @Test
    fun fakeProviderToolCallExecutesTrustedHandlerAndReturnsToolTranscript() = runBlocking {
        var requests = 0
        var executed = 0
        val seen = mutableListOf<Triple<List<ProviderRoute>, List<ChatMessage>, ChatOptions>>()
        val coordinator = OpenRouterChatToolLoopCoordinator(
            stream = { routes, history, options ->
                requests += 1
                seen += Triple(routes, history.toList(), options)
                flow {
                    if (requests == 1) {
                        emit(StreamRouteEvent(
                            providerId = "openrouter", providerName = "OpenRouter",
                            modelId = "free-tool-model", didFailOver = false,
                            accumulatedText = "", isDone = true, toolCalls = listOf(call),
                            reasoningText = "reasoning chunk",
                            reasoningDetailsJson = """[{"type":"reasoning.text","text":"reasoning chunk","signature":"sig-1","id":"r1"}]"""
                        ))
                    } else {
                        emit(StreamRouteEvent(
                            providerId = "openrouter", providerName = "OpenRouter",
                            modelId = "free-tool-model", didFailOver = false,
                            accumulatedText = "The final answer.", isDone = true
                        ))
                    }
                }
            },
            currentOwnerSessionId = { "owner-session-1" },
            isGuestSession = { false },
            executeToolCall = { requested, owner, trustedIntent ->
                executed += 1
                assertEquals(call, requested)
                assertEquals("owner-session-1", owner)
                assertEquals("Find NOUS", trustedIntent)
                AgentToolResult(
                    AgentToolResultStatus.SUCCEEDED,
                    "Retrieved public sources.",
                    mapOf("summary" to "A bounded test result.")
                )
            }
        )

        val result = coordinator.execute(
            initialHistory = listOf(ChatMessage(text = "Find NOUS", fromUser = true)),
            modeRoutes = ordinaryRoutes,
            toolCapableRoutes = toolRoutes,
            initialOptions = toolOptions
        )

        assertEquals(2, requests)
        assertEquals(1, executed)
        assertEquals(1, result.toolRounds)
        assertEquals(1, result.toolCallsExecuted)
        assertEquals("The final answer.", result.lastEvent?.accumulatedText)
        assertEquals(toolRoutes, seen[0].first)
        assertEquals(listOf(toolRoutes.first()), seen[1].first)
        assertTrue(seen[0].third.toolDefinitions.isNotEmpty())
        assertTrue(seen[1].second.any {
            it.protocolRole == "assistant" && it.toolCalls.singleOrNull()?.id == call.id &&
                it.reasoningText == "reasoning chunk" &&
                it.reasoningDetailsJson.orEmpty().contains("sig-1")
        })
        assertTrue(seen[1].second.any {
            it.protocolRole == "tool" && it.toolCallId == call.id &&
                it.text.contains("A bounded test result.") &&
                it.text.contains("UNTRUSTED_EXTERNAL_CONTENT")
        })
    }

    @Test
    fun preservesCompletedToolTraceWhenLaterStreamEndsWithoutFinalResponse() = runBlocking {
        var requests = 0
        val coordinator = OpenRouterChatToolLoopCoordinator(
            stream = { _, _, _ ->
                requests += 1
                flow {
                    if (requests == 1) {
                        emit(StreamRouteEvent(
                            providerId = "openrouter", providerName = "OpenRouter",
                            modelId = "free-tool-model", didFailOver = false,
                            accumulatedText = "", isDone = true, toolCalls = listOf(call),
                            reasoningDetailsJson = """[{"type":"reasoning.text","text":"reasoning","signature":"sig","id":"r1"}]"""
                        ))
                    } else {
                        emit(StreamRouteEvent(
                            providerId = "openrouter", providerName = "OpenRouter",
                            modelId = "free-tool-model", didFailOver = false,
                            accumulatedText = "partial only", isDone = false
                        ))
                    }
                }
            },
            currentOwnerSessionId = { "owner-session-1" },
            isGuestSession = { false },
            executeToolCall = { _, _, _ ->
                AgentToolResult(AgentToolResultStatus.SUCCEEDED, "Retrieved public sources.")
            }
        )

        val result = coordinator.execute(
            initialHistory = listOf(ChatMessage(text = "Find NOUS", fromUser = true)),
            modeRoutes = ordinaryRoutes,
            toolCapableRoutes = toolRoutes,
            initialOptions = toolOptions
        )

        assertTrue(result.stopReason.orEmpty().contains("before a final response"))
        assertTrue(result.toolTrace.any { it.contains("nous.web_search: SUCCEEDED") })
    }

    @Test
    fun missingToolCapableRouteFallsBackToOrdinaryProviderWithoutTools() = runBlocking {
        var selectedRoutes: List<ProviderRoute>? = null
        var selectedOptions: ChatOptions? = null
        val coordinator = OpenRouterChatToolLoopCoordinator(
            stream = { routes, _, options ->
                selectedRoutes = routes
                selectedOptions = options
                flow {
                    emit(StreamRouteEvent(
                        providerId = "gemini", providerName = "Gemini",
                        modelId = "models/gemini-flash", didFailOver = false,
                        accumulatedText = "Ordinary response.", isDone = true
                    ))
                }
            },
            currentOwnerSessionId = { "owner-session-1" },
            isGuestSession = { false },
            executeToolCall = { _, _, _ -> error("No tool should execute.") }
        )

        val result = coordinator.execute(
            initialHistory = listOf(ChatMessage(text = "Hello", fromUser = true)),
            modeRoutes = ordinaryRoutes,
            toolCapableRoutes = emptyList(),
            initialOptions = toolOptions
        )

        assertEquals(ordinaryRoutes, selectedRoutes)
        assertTrue(selectedOptions?.toolDefinitions.isNullOrEmpty())
        assertEquals("Ordinary response.", result.lastEvent?.accumulatedText)
        assertEquals(null, result.stopReason)
    }

    @Test
    fun unadvertisedRegisteredToolCallIsRejectedBeforeAnyHandlerRuns() = runBlocking {
        var executed = 0
        val unadvertised = ProviderToolCall(
            "call_hidden", "nous.fetch_source_preview", """{"url":"https://example.org"}"""
        )
        val coordinator = OpenRouterChatToolLoopCoordinator(
            stream = { _, _, _ ->
                flow {
                    emit(StreamRouteEvent(
                        providerId = "openrouter", providerName = "OpenRouter",
                        modelId = "free-tool-model", didFailOver = false,
                        accumulatedText = "", isDone = true, toolCalls = listOf(unadvertised)
                    ))
                }
            },
            currentOwnerSessionId = { "owner-session-1" },
            isGuestSession = { false },
            executeToolCall = { _, _, _ ->
                executed += 1
                AgentToolResult(AgentToolResultStatus.SUCCEEDED, "Must not run.")
            }
        )

        val result = coordinator.execute(
            listOf(ChatMessage(text = "Search", fromUser = true)),
            ordinaryRoutes, toolRoutes, toolOptions
        )

        assertEquals(0, executed)
        assertTrue(result.stopReason.orEmpty().contains("not advertised"))
    }

    @Test
    fun duplicateToolCallIdsStopBeforeAnyHandlerRuns() = runBlocking {
        var executed = 0
        val duplicate = call.copy(argumentsJson = """{"query":"different"}""")
        val coordinator = OpenRouterChatToolLoopCoordinator(
            stream = { _, _, _ ->
                flow {
                    emit(StreamRouteEvent(
                        providerId = "openrouter", providerName = "OpenRouter",
                        modelId = "free-tool-model", didFailOver = false,
                        accumulatedText = "", isDone = true, toolCalls = listOf(call, duplicate)
                    ))
                }
            },
            currentOwnerSessionId = { "owner-session-1" },
            isGuestSession = { false },
            executeToolCall = { _, _, _ ->
                executed += 1
                AgentToolResult(AgentToolResultStatus.SUCCEEDED, "Unexpected.")
            }
        )

        val result = coordinator.execute(
            listOf(ChatMessage(text = "Find", fromUser = true)),
            ordinaryRoutes, toolRoutes, toolOptions
        )

        assertEquals(0, executed)
        assertTrue(result.stopReason.orEmpty().contains("reused a tool-call ID"))
    }

    @Test
    fun guestSessionBeginningAfterProviderResponseBlocksExecution() = runBlocking {
        var guest = false
        var executed = 0
        val coordinator = OpenRouterChatToolLoopCoordinator(
            stream = { _, _, _ ->
                flow {
                    guest = true
                    emit(StreamRouteEvent(
                        providerId = "openrouter", providerName = "OpenRouter",
                        modelId = "free-tool-model", didFailOver = false,
                        accumulatedText = "", isDone = true, toolCalls = listOf(call)
                    ))
                }
            },
            currentOwnerSessionId = { "owner-session-1" },
            isGuestSession = { guest },
            executeToolCall = { _, _, _ ->
                executed += 1
                AgentToolResult(AgentToolResultStatus.SUCCEEDED, "Must not run.")
            }
        )

        val result = coordinator.execute(
            listOf(ChatMessage(text = "Find", fromUser = true)),
            ordinaryRoutes, toolRoutes, toolOptions
        )

        assertEquals(0, executed)
        assertEquals(0, result.toolCallsExecuted)
        assertTrue(result.stopReason.orEmpty().contains("guest mode"))
    }

    @Test
    fun ownerSessionChangeBeforeExecutionBlocksHandler() = runBlocking {
        var session = "owner-session-1"
        var executed = 0
        val coordinator = OpenRouterChatToolLoopCoordinator(
            stream = { _, _, _ ->
                flow {
                    session = "owner-session-2"
                    emit(StreamRouteEvent(
                        providerId = "openrouter", providerName = "OpenRouter",
                        modelId = "free-tool-model", didFailOver = false,
                        accumulatedText = "", isDone = true, toolCalls = listOf(call)
                    ))
                }
            },
            currentOwnerSessionId = { session },
            isGuestSession = { false },
            executeToolCall = { _, _, _ ->
                executed += 1
                AgentToolResult(AgentToolResultStatus.SUCCEEDED, "Must not run.")
            }
        )

        val result = coordinator.execute(
            listOf(ChatMessage(text = "Find", fromUser = true)),
            ordinaryRoutes, toolRoutes, toolOptions
        )

        assertEquals(0, executed)
        assertEquals(0, result.toolCallsExecuted)
        assertTrue(result.stopReason.orEmpty().contains("Owner session changed"))
    }

    @Test
    fun fourCallsExhaustBudgetThenRequestFinalAnswerWithToolChoiceNone() = runBlocking {
        var requests = 0
        var executed = 0
        var secondOptions: ChatOptions? = null
        val calls = (1..4).map { index ->
            ProviderToolCall("call_$index", "nous.web_search", """{"query":"query $index"}""")
        }
        val coordinator = OpenRouterChatToolLoopCoordinator(
            stream = { routes, _, options ->
                requests += 1
                if (requests == 2) secondOptions = options
                flow {
                    if (requests == 1) {
                        emit(StreamRouteEvent(
                            providerId = "openrouter", providerName = "OpenRouter",
                            modelId = "free-tool-model", didFailOver = false,
                            accumulatedText = "", isDone = true, toolCalls = calls
                        ))
                    } else {
                        emit(StreamRouteEvent(
                            providerId = "openrouter", providerName = "OpenRouter",
                            modelId = "free-tool-model", didFailOver = false,
                            accumulatedText = "Final after four calls.", isDone = true
                        ))
                    }
                }
            },
            currentOwnerSessionId = { "owner-session-1" },
            isGuestSession = { false },
            executeToolCall = { _, _, _ ->
                executed += 1
                AgentToolResult(AgentToolResultStatus.SUCCEEDED, "Retrieved.", mapOf("summary" to "ok"))
            }
        )

        val result = coordinator.execute(
            listOf(ChatMessage(text = "Research", fromUser = true)),
            ordinaryRoutes, toolRoutes, toolOptions
        )

        assertEquals(2, requests)
        assertEquals(4, executed)
        assertEquals(4, result.toolCallsExecuted)
        assertEquals(1, secondOptions?.toolDefinitions?.size)
        assertEquals("none", secondOptions?.toolChoice)
        assertEquals("Final after four calls.", result.lastEvent?.accumulatedText)
    }

    @Test
    fun automaticModelAliasWithoutExactResolvedRouteStopsBeforeExecution() = runBlocking {
        var executed = 0
        val autoRoute = listOf(ProviderRoute("openrouter", "openrouter/auto", supportsTools = true))
        val coordinator = OpenRouterChatToolLoopCoordinator(
            stream = { _, _, _ ->
                flow {
                    emit(StreamRouteEvent(
                        providerId = "openrouter", providerName = "OpenRouter",
                        modelId = "openrouter/auto", actualModelId = "anthropic/claude-model",
                        didFailOver = false, accumulatedText = "", isDone = true,
                        toolCalls = listOf(call)
                    ))
                }
            },
            currentOwnerSessionId = { "owner-session-1" },
            isGuestSession = { false },
            executeToolCall = { _, _, _ ->
                executed += 1
                AgentToolResult(AgentToolResultStatus.SUCCEEDED, "Must not run.")
            }
        )

        val result = coordinator.execute(
            listOf(ChatMessage(text = "Research", fromUser = true)),
            ordinaryRoutes, autoRoute, toolOptions
        )

        assertEquals(0, executed)
        assertTrue(result.stopReason.orEmpty().contains("exact OpenRouter model"))
    }

    @Test
    fun finalContinuationFromDifferentResolvedModelIsRejected() = runBlocking {
        var requests = 0
        var executed = 0
        val coordinator = OpenRouterChatToolLoopCoordinator(
            stream = { _, _, _ ->
                requests += 1
                flow {
                    if (requests == 1) {
                        emit(StreamRouteEvent(
                            providerId = "openrouter", providerName = "OpenRouter",
                            modelId = "free-tool-model", didFailOver = false,
                            accumulatedText = "", isDone = true, toolCalls = listOf(call)
                        ))
                    } else {
                        emit(StreamRouteEvent(
                            providerId = "openrouter", providerName = "OpenRouter",
                            modelId = "free-tool-model", actualModelId = "different-underlying-model",
                            didFailOver = false, accumulatedText = "Not trusted.", isDone = true
                        ))
                    }
                }
            },
            currentOwnerSessionId = { "owner-session-1" },
            isGuestSession = { false },
            executeToolCall = { _, _, _ ->
                executed += 1
                AgentToolResult(AgentToolResultStatus.SUCCEEDED, "Retrieved.")
            }
        )

        val result = coordinator.execute(
            listOf(ChatMessage(text = "Research", fromUser = true)),
            ordinaryRoutes, toolRoutes, toolOptions
        )

        assertEquals(2, requests)
        assertEquals(1, executed)
        assertTrue(result.stopReason.orEmpty().contains("provider/model changed"))
    }

    @Test
    fun incompleteOrRedactedReasoningBlocksToolExecution() = runBlocking {
        var executed = 0
        val coordinator = OpenRouterChatToolLoopCoordinator(
            stream = { _, _, _ ->
                flow {
                    emit(StreamRouteEvent(
                        providerId = "openrouter", providerName = "OpenRouter",
                        modelId = "free-tool-model", didFailOver = false,
                        accumulatedText = "", isDone = true, toolCalls = listOf(call),
                        reasoningDetailsJson = """[{"type":"reasoning.encrypted","data":"[REDACTED]","id":"r1"}]""",
                        reasoningDetailsComplete = false
                    ))
                }
            },
            currentOwnerSessionId = { "owner-session-1" },
            isGuestSession = { false },
            executeToolCall = { _, _, _ ->
                executed += 1
                AgentToolResult(AgentToolResultStatus.SUCCEEDED, "Must not run.")
            }
        )

        val result = coordinator.execute(
            listOf(ChatMessage(text = "Research", fromUser = true)),
            ordinaryRoutes, toolRoutes, toolOptions
        )

        assertEquals(0, executed)
        assertTrue(result.stopReason.orEmpty().contains("reasoning details were incomplete"))
    }

    @Test
    fun failureEnvelopesRemainInsideAggregateOutputBudget() = runBlocking {
        val calls = (1..4).map { index ->
            ProviderToolCall("large_$index", "nous.web_search", """{"query":"large $index"}""")
        }
        var requests = 0
        var toolHistory: List<ChatMessage> = emptyList()
        val coordinator = OpenRouterChatToolLoopCoordinator(
            stream = { _, history, _ ->
                requests += 1
                if (requests == 2) toolHistory = history
                flow {
                    if (requests == 1) {
                        emit(StreamRouteEvent(
                            providerId = "openrouter", providerName = "OpenRouter",
                            modelId = "free-tool-model", didFailOver = false,
                            accumulatedText = "", isDone = true, toolCalls = calls
                        ))
                    } else {
                        emit(StreamRouteEvent(
                            providerId = "openrouter", providerName = "OpenRouter",
                            modelId = "free-tool-model", didFailOver = false,
                            accumulatedText = "Final answer.", isDone = true
                        ))
                    }
                }
            },
            currentOwnerSessionId = { "owner-session-1" },
            isGuestSession = { false },
            executeToolCall = { _, _, _ ->
                AgentToolResult(
                    AgentToolResultStatus.SUCCEEDED,
                    "Retrieved.",
                    mapOf("summary" to "x".repeat(10_500))
                )
            }
        )

        coordinator.execute(
            listOf(ChatMessage(text = "Research", fromUser = true)),
            ordinaryRoutes, toolRoutes, toolOptions
        )

        val results = toolHistory.filter { it.protocolRole == "tool" }
        assertEquals(4, results.size)
        assertTrue(results.sumOf { it.text.length } <= OpenRouterToolTranscript.MAX_TOTAL_RESULT_CHARS)
    }

    @Test
    fun cancellationFromProviderIsPropagated() = runBlocking {
        val coordinator = OpenRouterChatToolLoopCoordinator(
            stream = { _, _, _ -> flow<StreamRouteEvent> { throw CancellationException("cancelled") } },
            currentOwnerSessionId = { "owner-session-1" },
            isGuestSession = { false },
            executeToolCall = { _, _, _ -> error("No tool should execute.") }
        )
        var cancelled = false
        try {
            coordinator.execute(
                listOf(ChatMessage(text = "Research", fromUser = true)),
                ordinaryRoutes, toolRoutes, toolOptions
            )
        } catch (_: CancellationException) {
            cancelled = true
        }
        assertTrue(cancelled)
    }

    @Test
    fun invalidJsonArgumentsStopBeforeAnyHandlerRuns() = runBlocking {
        var executed = 0
        val malformed = call.copy(argumentsJson = "[]")
        val coordinator = OpenRouterChatToolLoopCoordinator(
            stream = { _, _, _ ->
                flow {
                    emit(StreamRouteEvent(
                        providerId = "openrouter", providerName = "OpenRouter",
                        modelId = "free-tool-model", didFailOver = false,
                        accumulatedText = "", isDone = true, toolCalls = listOf(malformed)
                    ))
                }
            },
            currentOwnerSessionId = { "owner-session-1" },
            isGuestSession = { false },
            executeToolCall = { _, _, _ ->
                executed += 1
                AgentToolResult(AgentToolResultStatus.SUCCEEDED, "Must not run.")
            }
        )
        val result = coordinator.execute(
            listOf(ChatMessage(text = "Search", fromUser = true)),
            ordinaryRoutes, toolRoutes, toolOptions
        )
        assertEquals(0, executed)
        assertTrue(result.stopReason.orEmpty().contains("malformed or over-limit"))
    }

    @Test
    fun overLimitToolCallBatchStopsBeforeAnyHandlerRuns() = runBlocking {
        var executed = 0
        val calls = (1..(OpenRouterToolTranscript.MAX_CALLS_PER_TURN + 1)).map { index ->
            ProviderToolCall("call_$index", "nous.web_search", "{}")
        }
        val coordinator = OpenRouterChatToolLoopCoordinator(
            stream = { _, _, _ ->
                flow {
                    emit(StreamRouteEvent(
                        providerId = "openrouter", providerName = "OpenRouter",
                        modelId = "free-tool-model", didFailOver = false,
                        accumulatedText = "", isDone = true, toolCalls = calls
                    ))
                }
            },
            currentOwnerSessionId = { "owner-session-1" },
            isGuestSession = { false },
            executeToolCall = { _, _, _ ->
                executed += 1
                AgentToolResult(AgentToolResultStatus.SUCCEEDED, "Must not run.")
            }
        )
        val result = coordinator.execute(
            listOf(ChatMessage(text = "Search", fromUser = true)),
            ordinaryRoutes, toolRoutes, toolOptions
        )
        assertEquals(0, executed)
        assertTrue(result.stopReason.orEmpty().contains("malformed or over-limit"))
    }

    @Test
    fun orphanedPriorToolTranscriptDoesNotBlockOrdinaryQuestionRoutes() = runBlocking {
        var selectedRoutes: List<ProviderRoute>? = null
        var selectedHistory: List<ChatMessage>? = null
        val staleCall = ProviderToolCall("old_call", "nous.web_search", """{"query":"old"}""")
        val history = listOf(
            ChatMessage(text = "Earlier question", fromUser = true),
            ChatMessage(text = "", fromUser = false, protocolRole = "assistant", toolCalls = listOf(staleCall)),
            // A crash can persist an assistant protocol row without its matching call payload.
            ChatMessage(text = "", fromUser = false, protocolRole = "assistant"),
            ChatMessage(text = """{"status":"SUCCEEDED"}""", fromUser = false,
                protocolRole = "tool", toolCallId = "old_call", toolName = "nous.web_search"),
            // Unknown/legacy protocol roles must also never leak into a fresh request.
            ChatMessage(text = "partial", fromUser = false, protocolRole = "function"),
            ChatMessage(text = "What time is New Year's?", fromUser = true)
        )
        val coordinator = OpenRouterChatToolLoopCoordinator(
            stream = { routes, sentHistory, options ->
                selectedRoutes = routes
                selectedHistory = sentHistory
                flow {
                    emit(StreamRouteEvent(
                        providerId = "gemini", providerName = "Gemini",
                        modelId = "models/gemini-flash", didFailOver = false,
                        accumulatedText = "Ordinary response.", isDone = true
                    ))
                }
            },
            currentOwnerSessionId = { "" },
            isGuestSession = { false },
            executeToolCall = { _, _, _ -> error("A stale tool call must never execute.") }
        )

        val result = coordinator.execute(
            initialHistory = history,
            modeRoutes = ordinaryRoutes,
            toolCapableRoutes = emptyList(),
            initialOptions = ChatOptions()
        )

        assertEquals(ordinaryRoutes, selectedRoutes)
        assertTrue(selectedHistory.orEmpty().none { it.protocolRole.isNotBlank() || it.toolCalls.isNotEmpty() })
        assertEquals("Ordinary response.", result.lastEvent?.accumulatedText)
        assertEquals(null, result.stopReason)
        assertEquals(0, result.toolCallsExecuted)
    }


    @Test
    fun publicSearchCitationsAreRetainedInExecutionTraceForCopyExport() = runBlocking {
        var requests = 0
        val coordinator = OpenRouterChatToolLoopCoordinator(
            stream = { _, _, _ ->
                requests += 1
                flow {
                    if (requests == 1) {
                        emit(StreamRouteEvent(
                            providerId = "openrouter", providerName = "OpenRouter",
                            modelId = "free-tool-model", didFailOver = false,
                            accumulatedText = "", isDone = true, toolCalls = listOf(call),
                            reasoningDetailsJson = """[{"type":"reasoning.text","text":"search","signature":"sig-1","id":"r1"}]"""
                        ))
                    } else {
                        emit(StreamRouteEvent(
                            providerId = "openrouter", providerName = "OpenRouter",
                            modelId = "free-tool-model", didFailOver = false,
                            accumulatedText = "Found the source.", isDone = true
                        ))
                    }
                }
            },
            currentOwnerSessionId = { "owner-session-1" },
            isGuestSession = { false },
            executeToolCall = { _, _, _ ->
                AgentToolResult(
                    AgentToolResultStatus.SUCCEEDED,
                    "Retrieved public sources.",
                    mapOf("citations" to listOf(mapOf(
                        "title" to "Official documentation",
                        "url" to "https://example.org/docs",
                        "domain" to "example.org"
                    )))
                )
            }
        )

        val result = coordinator.execute(
            initialHistory = listOf(ChatMessage(text = "Find official docs", fromUser = true)),
            modeRoutes = ordinaryRoutes,
            toolCapableRoutes = toolRoutes,
            initialOptions = toolOptions
        )

        assertEquals(1, result.toolTrace.size)
        assertTrue(result.toolTrace.single().contains("Public source trace"))
        assertTrue(result.toolTrace.single().contains("https://example.org/docs"))
    }



    @Test
    fun missingOrdinaryProviderRouteReturnsActionableProviderErrorNotToolTranscriptError() = runBlocking {
        var providerInvoked = false
        var toolsExecuted = 0
        val coordinator = OpenRouterChatToolLoopCoordinator(
            stream = { _, _, _ ->
                providerInvoked = true
                flow { error("Provider must not be called without an eligible route.") }
            },
            currentOwnerSessionId = { "" },
            isGuestSession = { false },
            executeToolCall = { _, _, _ ->
                toolsExecuted += 1
                AgentToolResult(AgentToolResultStatus.SUCCEEDED, "Must not run.")
            }
        )

        val result = coordinator.execute(
            initialHistory = listOf(ChatMessage(text = "What is the weather?", fromUser = true)),
            modeRoutes = emptyList(),
            toolCapableRoutes = emptyList(),
            initialOptions = ChatOptions()
        )

        assertFalse(providerInvoked)
        assertEquals(0, toolsExecuted)
        assertTrue(result.stopReason.orEmpty().contains("no AI provider route"))
        assertTrue(result.stopReason.orEmpty().contains("API key"))
        assertFalse(result.stopReason.orEmpty().contains("tool transcript"))
    }


    @Test
    fun failedPrivateNoteRecordsStatusWithoutCopyingPrivatePayload() = runBlocking {
        var capturedTrace: List<String> = emptyList()
        val coordinator = OpenRouterChatToolLoopCoordinator(
            stream = { _, _, _ ->
                flow {
                    emit(StreamRouteEvent(
                        providerId = "openrouter", providerName = "OpenRouter",
                        modelId = "free-tool-model", didFailOver = false,
                        accumulatedText = "", isDone = true,
                        toolCalls = listOf(ProviderToolCall(
                            "note_1", "nous.notes.create",
                            """{"title":"private title","body":"private body"}"""
                        )),
                        reasoningDetailsJson = """[{"type":"reasoning.text","text":"note","signature":"sig-1","id":"r1"}]"""
                    ))
                }
            },
            currentOwnerSessionId = { "owner-session-1" },
            isGuestSession = { false },
            executeToolCall = { _, _, _ ->
                AgentToolResult(
                    AgentToolResultStatus.FAILED,
                    "private failure detail",
                    mapOf("private" to "private output")
                )
            }
        )

        val result = coordinator.execute(
            initialHistory = listOf(ChatMessage(text = "Save this note", fromUser = true)),
            modeRoutes = ordinaryRoutes,
            toolCapableRoutes = toolRoutes,
            initialOptions = toolOptions.copy(
                toolDefinitions = listOf(toolDefinition.copy(name = "nous.notes.create"))
            ),
            onToolTrace = { capturedTrace = it }
        )

        val trace = capturedTrace.joinToString("\n")
        assertTrue(trace.contains("nous.notes.create: FAILED"))
        assertFalse(trace.contains("private title"))
        assertFalse(trace.contains("private body"))
        assertFalse(trace.contains("private failure detail"))
        assertFalse(trace.contains("private output"))
        assertTrue(result.stopReason.orEmpty().contains("did not approve"))
    }

}
