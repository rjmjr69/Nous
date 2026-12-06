from pathlib import Path
import sys

root = Path(sys.argv[1])
source_path = root / "app/src/main/java/com/aetherai/app/data/OpenRouterChatToolLoopCoordinator.kt"
test_path = root / "app/src/test/java/com/aetherai/app/data/OpenRouterChatToolLoopCoordinatorTest.kt"
source = source_path.read_text()
tests = test_path.read_text()
gradle_path = root / "app/build.gradle.kts"
gradle = gradle_path.read_text()

if "versionCode = 270" in gradle and 'versionName = "1.10.224"' in gradle:
    gradle = gradle.replace("versionCode = 270", "versionCode = 271", 1)
    gradle = gradle.replace('versionName = "1.10.224"', 'versionName = "1.10.225"', 1)
elif "versionCode = 271" not in gradle or 'versionName = "1.10.225"' not in gradle:
    raise SystemExit("Unexpected version stamp; refusing to patch.")

old_import = "import org.json.JSONObject\n"
new_import = "import java.math.BigDecimal\nimport java.security.MessageDigest\nimport org.json.JSONArray\nimport org.json.JSONObject\n"
if old_import in source:
    source = source.replace(old_import, new_import, 1)
elif not all(item in source for item in ("import java.math.BigDecimal", "import java.security.MessageDigest", "import org.json.JSONArray")):
    raise SystemExit("Unexpected OpenRouter coordinator imports; refusing to patch.")

helper = """
private object OpenRouterToolCallFingerprint {
    fun of(call: ProviderToolCall): String {
        val canonicalArguments = canonical(JSONObject(call.argumentsJson))
        val material = call.name + "\\n" + canonicalArguments
        val digest = MessageDigest.getInstance("SHA-256").digest(material.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { (it.toInt() and 0xff).toString(16).padStart(2, '0') }
    }

    private fun canonical(value: Any?): String = when (value) {
        null, JSONObject.NULL -> "null"
        is JSONObject -> value.keys().asSequence().toList().sorted().joinToString(
            prefix = "{", postfix = "}"
        ) { key -> JSONObject.quote(key) + ":" + canonical(value.get(key)) }
        is JSONArray -> (0 until value.length()).joinToString(
            prefix = "[", postfix = "]"
        ) { index -> canonical(value.get(index)) }
        is String -> JSONObject.quote(value)
        is Number -> runCatching {
            BigDecimal(value.toString()).stripTrailingZeros().toPlainString()
        }.getOrElse { value.toString() }
        is Boolean -> value.toString()
        else -> JSONObject.quote(value.toString())
    }
}
"""
marker = "class OpenRouterChatToolLoopCoordinator("
if "private object OpenRouterToolCallFingerprint" not in source:
    if marker not in source:
        raise SystemExit("Could not find coordinator declaration for fingerprint helper.")
    source = source.replace(marker, helper + "\n" + marker, 1)

old_state = "        val usedCallIds = mutableSetOf<String>()\n"
new_state = "        val usedCallIds = mutableSetOf<String>()\n        val usedCallFingerprints = mutableSetOf<String>()\n"
if old_state in source:
    source = source.replace(old_state, new_state, 1)
elif new_state not in source:
    raise SystemExit("Could not find used call ID state; refusing to patch.")

anchor = """            if (calls.map { it.id }.toSet().size != calls.size || calls.any { it.id in usedCallIds }) {
                return OpenRouterToolLoopResult(
                    lastProviderId, lastEvent, rounds, callsExecuted,
                    "The provider reused a tool-call ID. The request was stopped to protect transcript integrity."
                )
            }
"""
addition = anchor + """
            // Hash canonicalized name + arguments; retain no raw argument material in loop state.
            val callFingerprints = calls.map(OpenRouterToolCallFingerprint::of)
            if (callFingerprints.toSet().size != callFingerprints.size ||
                callFingerprints.any { it in usedCallFingerprints }) {
                return OpenRouterToolLoopResult(
                    lastProviderId, lastEvent, rounds, callsExecuted,
                    "The provider repeated a semantically identical tool call. NOUS stopped the loop before executing it again."
                )
            }
            usedCallFingerprints += callFingerprints
"""
if "The provider repeated a semantically identical tool call." not in source:
    if anchor not in source:
        raise SystemExit("Could not find duplicate-ID validation anchor; refusing to patch.")
    source = source.replace(anchor, addition, 1)

same_batch_test = '''
    @Test
    fun semanticallyDuplicateCallsInSameBatchAreBlockedBeforeAnyHandlerRuns() = runBlocking {
        var executed = 0
        val first = ProviderToolCall("call_sem_1", "nous.web_search", """{"page":1.0,"query":"NOUS"}""")
        val reordered = ProviderToolCall("call_sem_2", "nous.web_search", """{"query":"NOUS","page":1}""")
        val coordinator = OpenRouterChatToolLoopCoordinator(
            stream = { _, _, _ ->
                flow {
                    emit(StreamRouteEvent(
                        providerId = "openrouter", providerName = "OpenRouter",
                        modelId = "free-tool-model", didFailOver = false,
                        accumulatedText = "", isDone = true, toolCalls = listOf(first, reordered)
                    ))
                }
            },
            currentOwnerSessionId = { "owner-session-1" },
            isGuestSession = { false },
            executeReadOnlyCall = { _, _, _ ->
                executed += 1
                AgentToolResult(AgentToolResultStatus.SUCCEEDED, "Must not run.")
            }
        )

        val result = coordinator.execute(
            listOf(ChatMessage(text = "Research NOUS", fromUser = true)),
            ordinaryRoutes, toolRoutes, toolOptions
        )

        assertEquals(0, executed)
        assertTrue(result.stopReason.orEmpty().contains("semantically identical"))
    }

    @Test
    fun semanticallyDuplicateCallAcrossRoundsIsBlockedBeforeSecondExecution() = runBlocking {
        var requests = 0
        var executed = 0
        val first = ProviderToolCall("call_round_1", "nous.web_search", """{"page":1.0,"query":"NOUS"}""")
        val repeated = ProviderToolCall("call_round_2", "nous.web_search", """{"query":"NOUS","page":1}""")
        val coordinator = OpenRouterChatToolLoopCoordinator(
            stream = { _, _, _ ->
                requests += 1
                flow {
                    emit(StreamRouteEvent(
                        providerId = "openrouter", providerName = "OpenRouter",
                        modelId = "free-tool-model", didFailOver = false,
                        accumulatedText = "", isDone = true,
                        toolCalls = listOf(if (requests == 1) first else repeated),
                        reasoningDetailsJson = """[{"type":"reasoning.text","text":"bounded test","signature":"sig","id":"r1"}]"""
                    ))
                }
            },
            currentOwnerSessionId = { "owner-session-1" },
            isGuestSession = { false },
            executeReadOnlyCall = { _, _, _ ->
                executed += 1
                AgentToolResult(AgentToolResultStatus.SUCCEEDED, "One bounded result.")
            }
        )

        val result = coordinator.execute(
            listOf(ChatMessage(text = "Research NOUS", fromUser = true)),
            ordinaryRoutes, toolRoutes, toolOptions
        )

        assertEquals(2, requests)
        assertEquals(1, executed)
        assertEquals(1, result.toolCallsExecuted)
        assertTrue(result.stopReason.orEmpty().contains("semantically identical"))
    }
'''
test_anchor = "    @Test\n    fun guestSessionBeginningAfterProviderResponseBlocksExecution()"
if "semanticallyDuplicateCallsInSameBatchAreBlockedBeforeAnyHandlerRuns" not in tests:
    if test_anchor not in tests:
        raise SystemExit("Could not find OpenRouter test insertion anchor.")
    tests = tests.replace(test_anchor, same_batch_test + "\n" + test_anchor, 1)

source_path.write_text(source)
test_path.write_text(tests)
gradle_path.write_text(gradle)
print("Build271 semantic duplicate-call fingerprint guard and version stamp applied.")
