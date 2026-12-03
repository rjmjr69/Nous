#!/usr/bin/env python3
"""Build218: fail closed on malformed, truncated, or over-limit OpenRouter tool-call batches."""
from __future__ import annotations
import re
import sys
from pathlib import Path

def replace_regex_once(text: str, pattern: str, replacement: str, label: str) -> str:
    updated, count = re.subn(pattern, lambda _match: replacement, text, count=1, flags=re.S)
    if count != 1:
        raise SystemExit(f"Build218 expected exactly one {label} replacement; found {count}.")
    return updated

def replace_once(text: str, old: str, new: str, label: str) -> str:
    count = text.count(old)
    if count != 1:
        raise SystemExit(f"Build218 expected exactly one {label} anchor; found {count}.")
    return text.replace(old, new, 1)

def read(root: Path, relative: str) -> str:
    path = root / relative
    if not path.is_file():
        raise SystemExit(f"Build218 source file missing: {relative}")
    return path.read_text(encoding="utf-8")

def write(root: Path, relative: str, content: str) -> None:
    (root / relative).write_text(content, encoding="utf-8")

def patch(root: Path) -> None:
    gradle_path = "app/build.gradle.kts"
    gradle = read(root, gradle_path)
    if 'versionCode = 217' in gradle:
        gradle = replace_once(gradle, 'versionCode = 217', 'versionCode = 218', "versionCode 217→218")
    elif 'versionCode = 218' not in gradle:
        raise SystemExit("Build218 expected versionCode 217 or 218.")
    if 'versionName = "1.10.171"' in gradle:
        gradle = replace_once(gradle, 'versionName = "1.10.171"', 'versionName = "1.10.172"', "versionName 1.10.171→1.10.172")
    elif 'versionName = "1.10.172"' not in gradle:
        raise SystemExit("Build218 expected versionName 1.10.171 or 1.10.172.")
    write(root, gradle_path, gradle)

    tool_path = "app/src/main/java/com/aetherai/app/data/OpenRouterToolCalling.kt"
    tool = read(root, tool_path)
    strict_parser = r'''    fun parseMessageToolCalls(message: JSONObject): List<ProviderToolCall> {
        if (!message.has("tool_calls") || message.isNull("tool_calls")) return emptyList()
        val array = message.optJSONArray("tool_calls")
            ?: throw IllegalArgumentException("OpenRouter tool_calls must be an array.")
        require(array.length() <= MAX_TOOL_CALLS) {
            "OpenRouter returned more than $MAX_TOOL_CALLS tool calls; the complete batch was rejected."
        }
        val calls = ArrayList<ProviderToolCall>(array.length())
        val seenIds = mutableSetOf<String>()
        for (index in 0 until array.length()) {
            val item = array.optJSONObject(index)
                ?: throw IllegalArgumentException("OpenRouter tool call $index was not an object.")
            require(item.optString("type", "function") == "function") {
                "OpenRouter returned an unsupported tool-call type."
            }
            val function = item.optJSONObject("function")
                ?: throw IllegalArgumentException("OpenRouter tool call $index had no function object.")
            val id = item.optString("id", "").trim()
            val name = function.optString("name", "").trim()
            val arguments = function.optString("arguments", "{}").trim().ifBlank { "{}" }
            require(id.matches(Regex("[A-Za-z0-9_-]{1,128}"))) {
                "OpenRouter returned a malformed tool-call ID."
            }
            require(name.matches(Regex("[a-z][a-z0-9_.-]{1,63}"))) {
                "OpenRouter returned a malformed tool name."
            }
            require(arguments.length <= MAX_ARGUMENTS_CHARS) {
                "OpenRouter tool arguments exceeded the size limit."
            }
            require(runCatching { JSONObject(arguments) }.isSuccess) {
                "OpenRouter tool arguments were not a valid JSON object."
            }
            require(seenIds.add(id)) { "OpenRouter reused a tool-call ID in one response." }
            calls += ProviderToolCall(id, name, arguments)
        }
        return calls
    }'''
    tool = replace_regex_once(
        tool,
        r"    fun parseMessageToolCalls\(message: JSONObject\): List<ProviderToolCall> \{.*?\n    \}",
        strict_parser,
        "strict non-stream tool-call parser"
    )
    strict_accumulator = r'''    class ToolCallDeltaAccumulator {
        private data class Partial(
            var id: String = "",
            val name: StringBuilder = StringBuilder(),
            val arguments: StringBuilder = StringBuilder()
        )
        private val partials = sortedMapOf<Int, Partial>()

        fun add(deltaArray: JSONArray?) {
            if (deltaArray == null) return
            require(deltaArray.length() <= MAX_TOOL_CALLS) {
                "OpenRouter streamed more than $MAX_TOOL_CALLS tool calls; the complete batch was rejected."
            }
            val indexesInChunk = mutableSetOf<Int>()
            for (position in 0 until deltaArray.length()) {
                val delta = deltaArray.optJSONObject(position)
                    ?: throw IllegalArgumentException("OpenRouter tool-call delta was not an object.")
                val rawIndex = delta.opt("index")
                require(rawIndex is Number && rawIndex.toDouble() % 1.0 == 0.0) {
                    "OpenRouter tool-call delta had no valid index."
                }
                val index = rawIndex.toInt()
                require(index in 0 until MAX_TOOL_CALLS) {
                    "OpenRouter tool-call delta index exceeded the supported range."
                }
                require(indexesInChunk.add(index)) {
                    "OpenRouter sent duplicate tool-call indexes in one stream chunk."
                }
                if (delta.has("type") && !delta.isNull("type")) {
                    require(delta.optString("type") == "function") {
                        "OpenRouter streamed an unsupported tool-call type."
                    }
                }
                val partial = partials.getOrPut(index) { Partial() }
                val incomingId = delta.optString("id", "").trim()
                if (incomingId.isNotBlank()) {
                    if (partial.id.isBlank()) {
                        partial.id = incomingId
                    } else {
                        require(partial.id == incomingId) {
                            "OpenRouter changed a tool-call ID while streaming."
                        }
                    }
                }
                if (delta.has("function")) {
                    require(!delta.isNull("function") && delta.optJSONObject("function") != null) {
                        "OpenRouter streamed a malformed function object."
                    }
                }
                val function = delta.optJSONObject("function") ?: continue
                val nameFragment = function.optString("name", "")
                if (nameFragment.isNotEmpty()) {
                    require(partial.name.length + nameFragment.length <= 64) {
                        "OpenRouter streamed a tool name over the size limit."
                    }
                    partial.name.append(nameFragment)
                }
                val argumentsFragment = function.optString("arguments", "")
                require(partial.arguments.length + argumentsFragment.length <= MAX_ARGUMENTS_CHARS) {
                    "OpenRouter streamed tool arguments over the size limit."
                }
                partial.arguments.append(argumentsFragment)
            }
            require(partials.size <= MAX_TOOL_CALLS) {
                "OpenRouter streamed more than $MAX_TOOL_CALLS distinct tool calls."
            }
        }

        fun build(): List<ProviderToolCall> {
            if (partials.isEmpty()) return emptyList()
            require(partials.keys.toList() == (0 until partials.size).toList()) {
                "OpenRouter tool-call stream had missing or non-contiguous indexes."
            }
            val seenIds = mutableSetOf<String>()
            return partials.values.map { partial ->
                val name = partial.name.toString()
                val arguments = partial.arguments.toString().trim().ifBlank { "{}" }
                require(partial.id.matches(Regex("[A-Za-z0-9_-]{1,128}"))) {
                    "OpenRouter streamed a malformed tool-call ID."
                }
                require(name.matches(Regex("[a-z][a-z0-9_.-]{1,63}"))) {
                    "OpenRouter streamed a malformed tool name."
                }
                require(arguments.length <= MAX_ARGUMENTS_CHARS) {
                    "OpenRouter streamed tool arguments over the size limit."
                }
                require(runCatching { JSONObject(arguments) }.isSuccess) {
                    "OpenRouter streamed arguments that were not a valid JSON object."
                }
                require(seenIds.add(partial.id)) {
                    "OpenRouter reused a tool-call ID in one streamed response."
                }
                ProviderToolCall(partial.id, name, arguments)
            }
        }
    }
}


object OpenRouterToolTranscript'''
    tool = replace_regex_once(
        tool,
        r"    class ToolCallDeltaAccumulator \{.*?\n    \}\n\}\n\n\nobject OpenRouterToolTranscript",
        strict_accumulator,
        "strict streaming tool-call accumulator"
    )
    write(root, tool_path, tool)

    provider_path = "app/src/main/java/com/aetherai/app/data/OpenAiCompatibleProvider.kt"
    provider = read(root, provider_path)
    if "val parsedObject = runCatching { JSONObject(dataStr) }.getOrNull()" not in provider:
        provider = replace_once(
            provider,
            '                    val obj = runCatching { JSONObject(dataStr) }.getOrNull() ?: continue',
            '''                    val parsedObject = runCatching { JSONObject(dataStr) }.getOrNull()
                    if (parsedObject == null) {
                        if (id == "openrouter" && options.toolDefinitions.isNotEmpty()) {
                            throw IllegalArgumentException("OpenRouter streamed malformed JSON during a tool-enabled response.")
                        }
                        continue
                    }
                    val obj = parsedObject''',
            "strict malformed SSE event handling"
        )
    if "OpenRouter tool_calls delta was not an array." not in provider:
        provider = replace_once(
            provider,
            '                    toolCallAccumulator.add(deltaObject.optJSONArray("tool_calls"))',
            '''                    if (id == "openrouter" && deltaObject.has("tool_calls") &&
                        !deltaObject.isNull("tool_calls") && deltaObject.optJSONArray("tool_calls") == null) {
                        throw IllegalArgumentException("OpenRouter tool_calls delta was not an array.")
                    }
                    toolCallAccumulator.add(deltaObject.optJSONArray("tool_calls"))''',
            "strict streamed tool_calls field type"
        )
    if "catch (e: IllegalArgumentException)" not in provider:
        provider = replace_once(
            provider,
            '        } catch (e: ProviderException) { throw e }\n        catch (e: IOException) {',
            '''        } catch (e: ProviderException) { throw e }
        catch (e: IllegalArgumentException) {
            throw ProviderException(
                providerId = id,
                model = model,
                kind = ProviderFailureKind.NETWORK_OR_OTHER,
                message = "OpenRouter returned malformed or over-limit tool-call data. NOUS stopped before execution.",
                cause = e
            )
        }
        catch (e: IOException) {''',
            "safe provider error conversion for malformed tool calls"
        )
    write(root, provider_path, provider)

    coordinator_path = "app/src/main/java/com/aetherai/app/data/OpenRouterChatToolLoopCoordinator.kt"
    coordinator = read(root, coordinator_path)
    if "!runCatching { JSONObject(it.argumentsJson) }.isSuccess" not in coordinator:
        coordinator = replace_once(
            coordinator,
            '                    it.argumentsJson.length > OpenRouterToolCalling.MAX_ARGUMENTS_CHARS }) {',
            '                    it.argumentsJson.length > OpenRouterToolCalling.MAX_ARGUMENTS_CHARS ||\n                    !runCatching { JSONObject(it.argumentsJson) }.isSuccess }) {',
            "coordinator JSON-object argument validation"
        )
    write(root, coordinator_path, coordinator)

    tool_test_path = "app/src/test/java/com/aetherai/app/OpenRouterToolCallingTest.kt"
    tool_tests = read(root, tool_test_path)
    if "rejectsOverLimitMessageBatchInsteadOfTruncating" not in tool_tests:
        test_methods = r'''
    @Test fun rejectsOverLimitMessageBatchInsteadOfTruncating() {
        val calls = JSONArray()
        repeat(OpenRouterToolCalling.MAX_TOOL_CALLS + 1) { index ->
            calls.put(JSONObject().put("id", "call_$index").put("type", "function")
                .put("function", JSONObject().put("name", "search_web").put("arguments", "{}")))
        }
        assertThrows(IllegalArgumentException::class.java) {
            OpenRouterToolCalling.parseMessageToolCalls(JSONObject().put("tool_calls", calls))
        }
    }

    @Test fun rejectsMalformedMessageCallInsteadOfSkippingIt() {
        val calls = JSONArray().put(JSONObject().put("id", "call_missing_function"))
        assertThrows(IllegalArgumentException::class.java) {
            OpenRouterToolCalling.parseMessageToolCalls(JSONObject().put("tool_calls", calls))
        }
    }

    @Test fun rejectsNonObjectArgumentsInMessageCall() {
        val call = JSONObject().put("id", "call_array_args").put("type", "function")
            .put("function", JSONObject().put("name", "search_web").put("arguments", "[]"))
        assertThrows(IllegalArgumentException::class.java) {
            OpenRouterToolCalling.parseMessageToolCalls(JSONObject().put("tool_calls", JSONArray().put(call)))
        }
    }

    @Test fun rejectsDuplicateMessageCallIds() {
        val calls = JSONArray()
        repeat(2) {
            calls.put(JSONObject().put("id", "call_duplicate").put("type", "function")
                .put("function", JSONObject().put("name", "search_web").put("arguments", "{}")))
        }
        assertThrows(IllegalArgumentException::class.java) {
            OpenRouterToolCalling.parseMessageToolCalls(JSONObject().put("tool_calls", calls))
        }
    }

    @Test fun rejectsOverLimitStreamingBatchInsteadOfTruncating() {
        val deltas = JSONArray()
        repeat(OpenRouterToolCalling.MAX_TOOL_CALLS + 1) { index ->
            deltas.put(JSONObject().put("index", index).put("id", "call_$index")
                .put("function", JSONObject().put("name", "search_web").put("arguments", "{}")))
        }
        assertThrows(IllegalArgumentException::class.java) {
            OpenRouterToolCalling.ToolCallDeltaAccumulator().add(deltas)
        }
    }

    @Test fun rejectsOutOfRangeStreamingIndexInsteadOfClamping() {
        val delta = JSONObject().put("index", OpenRouterToolCalling.MAX_TOOL_CALLS)
            .put("id", "call_bad_index")
            .put("function", JSONObject().put("name", "search_web").put("arguments", "{}"))
        assertThrows(IllegalArgumentException::class.java) {
            OpenRouterToolCalling.ToolCallDeltaAccumulator().add(JSONArray().put(delta))
        }
    }

    @Test fun rejectsOversizedStreamingArgumentsInsteadOfDroppingTheCall() {
        val delta = JSONObject().put("index", 0).put("id", "call_large_args")
            .put("function", JSONObject().put("name", "search_web")
                .put("arguments", "x".repeat(OpenRouterToolCalling.MAX_ARGUMENTS_CHARS + 1)))
        assertThrows(IllegalArgumentException::class.java) {
            OpenRouterToolCalling.ToolCallDeltaAccumulator().add(JSONArray().put(delta))
        }
    }

    @Test fun rejectsInvalidStreamingArgumentsAtBuild() {
        val delta = JSONObject().put("index", 0).put("id", "call_invalid_json")
            .put("function", JSONObject().put("name", "search_web").put("arguments", "[]"))
        val accumulator = OpenRouterToolCalling.ToolCallDeltaAccumulator()
        accumulator.add(JSONArray().put(delta))
        assertThrows(IllegalArgumentException::class.java) { accumulator.build() }
    }

    @Test fun rejectsNonContiguousStreamingIndexes() {
        val delta = JSONObject().put("index", 2).put("id", "call_gap")
            .put("function", JSONObject().put("name", "search_web").put("arguments", "{}"))
        val accumulator = OpenRouterToolCalling.ToolCallDeltaAccumulator()
        accumulator.add(JSONArray().put(delta))
        assertThrows(IllegalArgumentException::class.java) { accumulator.build() }
    }
'''
        class_end = tool_tests.rfind("\n}")
        if class_end < 0:
            raise SystemExit("Build218 could not find OpenRouterToolCallingTest class terminator.")
        tool_tests = tool_tests[:class_end] + "\n" + test_methods + tool_tests[class_end:]
    write(root, tool_test_path, tool_tests)

    coordinator_test_path = "app/src/test/java/com/aetherai/app/data/OpenRouterChatToolLoopCoordinatorTest.kt"
    coordinator_tests = read(root, coordinator_test_path)
    if "invalidJsonArgumentsStopBeforeAnyHandlerRuns" not in coordinator_tests:
        test_methods = r'''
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
            executeReadOnlyCall = { _, _ ->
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
            executeReadOnlyCall = { _, _ ->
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
'''
        class_end = coordinator_tests.rfind("\n}")
        if class_end < 0:
            raise SystemExit("Build218 could not find OpenRouterChatToolLoopCoordinatorTest class terminator.")
        coordinator_tests = coordinator_tests[:class_end] + "\n" + test_methods + coordinator_tests[class_end:]
    write(root, coordinator_test_path, coordinator_tests)

if __name__ == "__main__":
    if len(sys.argv) != 2:
        raise SystemExit("Usage: patch_build218.py <extracted-project-root>")
    patch(Path(sys.argv[1]))
