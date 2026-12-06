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
    fun explicitlyRequestedPrivateNoteCanContinueOnlyAfterApprovedSuccess() = runBlocking {
        val noteDefinition = ProviderToolDefinition(
            name = "nous.notes.create",
            description = "Create an encrypted private note after owner approval.",
            parametersJson = """{"type":"object","properties":{"title":{"type":"string"},"body":{"type":"string"},"destination":{"type":"string"}},"required":["title","body","destination"],"additionalProperties":false}"""
        )
        val noteOptions = ChatOptions(toolDefinitions = listOf(noteDefinition))
        val noteCall = ProviderToolCall(
            "call_note_success",
            "nous.notes.create",
            """{"title":"Car service","body":"Due Friday","destination":"NOUS encrypted private notes"}"""
        )
        var requests = 0
        var executed = 0
        val coordinator = OpenRouterChatToolLoopCoordinator(
            stream = { _, history, _ ->
                requests += 1
                flow {
                    if (requests == 1) {
                        emit(StreamRouteEvent(
                            providerId = "openrouter", providerName = "OpenRouter",
                            modelId = "free-tool-model", didFailOver = false,
                            accumulatedText = "", isDone = true, toolCalls = listOf(noteCall),
                            reasoningDetailsJson = """[{"type":"reasoning.text","text":"create note","signature":"sig-note-success"}]"""
                        ))
                    } else {
                        assertTrue(history.any { it.protocolRole == "tool" && it.toolCallId == noteCall.id })
                        emit(StreamRouteEvent(
                            providerId = "openrouter", providerName = "OpenRouter",
                            modelId = "free-tool-model", didFailOver = false,
                            accumulatedText = "Your private note is saved.", isDone = true
                        ))
                    }
                }
            },
            currentOwnerSessionId = { "owner-session-1" },
            isGuestSession = { false },
            executeToolCall = { requested, owner, trustedIntent ->
                executed += 1
                assertEquals(noteCall, requested)
                assertEquals("owner-session-1", owner)
                assertEquals("Please make a note that car service is due Friday.", trustedIntent)
                AgentToolResult(AgentToolResultStatus.SUCCEEDED, "Private note saved and verified.", mapOf("noteId" to "note-1"))
            }
        )
        val result = coordinator.execute(
            initialHistory = listOf(ChatMessage(text = "Please make a note that car service is due Friday.", fromUser = true)),
            modeRoutes = ordinaryRoutes,
            toolCapableRoutes = toolRoutes,
            initialOptions = noteOptions
        )
        assertEquals(2, requests)
        assertEquals(1, executed)
        assertEquals("Your private note is saved.", result.lastEvent?.accumulatedText)
        assertEquals(null, result.stopReason)
    }

    @Test
    fun chatTurnCanExecuteAtMostOnePrivateNoteEvenIfModelRequestsTwo() = runBlocking {
        val noteDefinition = ProviderToolDefinition(
            name = "nous.notes.create",
            description = "Create an encrypted private note after owner approval.",
            parametersJson = """{"type":"object","properties":{"title":{"type":"string"},"body":{"type":"string"},"destination":{"type":"string"}},"required":["title","body","destination"],"additionalProperties":false}"""
        )
        val noteOptions = ChatOptions(toolDefinitions = listOf(noteDefinition))
        val first = ProviderToolCall(
            "call_note_first", "nous.notes.create",
            """{"title":"First","body":"One","destination":"NOUS encrypted private notes"}"""
        )
        val second = ProviderToolCall(
            "call_note_second", "nous.notes.create",
            """{"title":"Second","body":"Two","destination":"NOUS encrypted private notes"}"""
        )
        var executed = 0
        val coordinator = OpenRouterChatToolLoopCoordinator(
            stream = { _, _, _ ->
                flow {
                    emit(StreamRouteEvent(
                        providerId = "openrouter", providerName = "OpenRouter",
                        modelId = "free-tool-model", didFailOver = false,
                        accumulatedText = "", isDone = true, toolCalls = listOf(first, second),
                        reasoningDetailsJson = """[{"type":"reasoning.text","text":"two notes","signature":"sig-two-notes"}]"""
                    ))
                }
            },
            currentOwnerSessionId = { "owner-session-1" },
            isGuestSession = { false },
            executeToolCall = { _, _, _ ->
                executed += 1
                AgentToolResult(AgentToolResultStatus.SUCCEEDED, "Saved.")
            }
        )
        val result = coordinator.execute(
            initialHistory = listOf(ChatMessage(text = "Please make a note of two items.", fromUser = true)),
            modeRoutes = ordinaryRoutes,
            toolCapableRoutes = toolRoutes,
            initialOptions = noteOptions
        )
        assertEquals(1, executed)
        assertEquals(1, result.toolCallsExecuted)
        assertTrue(result.stopReason.orEmpty().contains("Only one private note"))
    }

    @Test
    fun ownerDenialStopsLocalNoteToolLoopWithoutRetrying() = runBlocking {
        val noteDefinition = ProviderToolDefinition(
            name = "nous.notes.create",
            description = "Create an encrypted private note after owner approval.",
            parametersJson = """{"type":"object","properties":{"title":{"type":"string"},"body":{"type":"string"},"destination":{"type":"string"}},"required":["title","body","destination"],"additionalProperties":false}"""
        )
        val noteOptions = ChatOptions(toolDefinitions = listOf(noteDefinition))
        val noteCall = ProviderToolCall(
            "call_note_1",
            "nous.notes.create",
            """{"title":"Car service","body":"Due Friday","destination":"NOUS encrypted private notes"}"""
        )
        var requests = 0
        var executed = 0
        val coordinator = OpenRouterChatToolLoopCoordinator(
            stream = { _, _, _ ->
                requests += 1
                flow {
                    emit(StreamRouteEvent(
                        providerId = "openrouter", providerName = "OpenRouter",
                        modelId = "free-tool-model", didFailOver = false,
                        accumulatedText = "", isDone = true, toolCalls = listOf(noteCall),
                        reasoningDetailsJson = """[{"type":"reasoning.text","text":"save this note","signature":"sig-note"}]"""
                    ))
                }
            },
            currentOwnerSessionId = { "owner-session-1" },
            isGuestSession = { false },
            executeToolCall = { requested, owner, trustedIntent ->
                executed += 1
                assertEquals(noteCall, requested)
                assertEquals("owner-session-1", owner)
                assertEquals("Please make a note that car service is due Friday.", trustedIntent)
                AgentToolResult(AgentToolResultStatus.UNAVAILABLE, "Owner denied or approval expired.")
            }
        )
        val result = coordinator.execute(
            initialHistory = listOf(ChatMessage(text = "Please make a note that car service is due Friday.", fromUser = true)),
            modeRoutes = ordinaryRoutes,
            toolCapableRoutes = toolRoutes,
            initialOptions = noteOptions
        )
        assertEquals(1, requests)
        assertEquals(1, executed)
        assertEquals(1, result.toolCallsExecuted)
        assertTrue(result.stopReason.orEmpty().contains("will not retry"))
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
            "call_hidden", "nous.notes.create",
            """{"title":"Unrequested note","body":"Must not be written","destination":"NOUS encrypted private notes"}"""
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

}
