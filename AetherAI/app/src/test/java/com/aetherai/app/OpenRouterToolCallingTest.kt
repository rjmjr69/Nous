package com.aetherai.app

import com.aetherai.app.data.OpenRouterToolCalling
import com.aetherai.app.data.ProviderToolDefinition
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test

class OpenRouterToolCallingTest {
    @Test fun parsesMultipleFunctionCallsAsUntrustedStructuredRequests() {
        val first = JSONObject().put("id", "call_1").put("type", "function")
            .put("function", JSONObject().put("name", "search_web").put("arguments", JSONObject().put("query", "NOUS").toString()))
        val second = JSONObject().put("id", "call_2").put("type", "function")
            .put("function", JSONObject().put("name", "fetch_source").put("arguments", JSONObject().put("url", "https://example.org").toString()))
        val message = JSONObject().put("tool_calls", JSONArray().put(first).put(second))
        val calls = OpenRouterToolCalling.parseMessageToolCalls(message)
        assertEquals(2, calls.size)
        assertEquals("search_web", calls[0].name)
        assertEquals("call_2", calls[1].id)
    }

    @Test fun accumulatesStreamingToolCallDeltasByIndex() {
        val accumulator = OpenRouterToolCalling.ToolCallDeltaAccumulator()
        accumulator.add(JSONArray().put(JSONObject().put("index", 0).put("id", "call_1")
            .put("function", JSONObject().put("name", "search_web").put("arguments", "{\"query\":"))))
        accumulator.add(JSONArray().put(JSONObject().put("index", 0)
            .put("function", JSONObject().put("arguments", "\"NOUS\"}"))))
        val call = accumulator.build().single()
        assertEquals("search_web", call.name)
        assertEquals("{\"query\":\"NOUS\"}", call.argumentsJson)
    }

    @Test fun rejectsMalformedDefinitionsAndDuplicateNames() {
        assertThrows(IllegalArgumentException::class.java) {
            ProviderToolDefinition("Bad Name", "Search", "{}")
        }
        val duplicate = listOf(
            ProviderToolDefinition("search_web", "Search", "{}"),
            ProviderToolDefinition("search_web", "Search again", "{}")
        )
        assertThrows(IllegalArgumentException::class.java) { OpenRouterToolCalling.buildFunctionTools(duplicate) }
    }

    @Test fun buildsOnlyClientExecutedFunctionTools() {
        val tools = OpenRouterToolCalling.buildFunctionTools(listOf(
            ProviderToolDefinition("search_web", "Search public web", """{"type":"object","properties":{"query":{"type":"string"}},"required":["query"]}""")
        ))
        assertEquals("function", tools.getJSONObject(0).optString("type"))
        assertEquals("search_web", tools.getJSONObject(0).getJSONObject("function").optString("name"))
    }

    @Test fun reasoningDetailsAccumulatorMergesFragmentsInOrder() {
        val accumulator = OpenRouterToolCalling.ReasoningDetailsDeltaAccumulator()
        accumulator.add(JSONArray().put(JSONObject()
            .put("type", "reasoning.text").put("id", "r1").put("index", 0)
            .put("text", "first ").put("signature", JSONObject.NULL)))
        accumulator.add(JSONArray().put(JSONObject()
            .put("type", "reasoning.text").put("id", "r1").put("index", 0)
            .put("text", "second").put("signature", "sig-1")))
        val snapshot = accumulator.build()
        val item = JSONArray(snapshot.json).getJSONObject(0)
        assertTrue(snapshot.complete)
        assertEquals("first second", item.getString("text"))
        assertEquals("sig-1", item.getString("signature"))
    }

    @Test fun encryptedReasoningDataFragmentsAreConcatenatedWithoutLoss() {
        val accumulator = OpenRouterToolCalling.ReasoningDetailsDeltaAccumulator()
        accumulator.add(JSONArray().put(JSONObject()
            .put("type", "reasoning.encrypted").put("id", "enc-1")
            .put("data", "cipher-part-a").put("format", "provider-signed-v1")))
        accumulator.add(JSONArray().put(JSONObject()
            .put("type", "reasoning.encrypted").put("id", "enc-1")
            .put("data", "cipher-part-b").put("signature", "signature-1")))
        val snapshot = accumulator.build()
        val item = JSONArray(snapshot.json).getJSONObject(0)
        assertTrue(snapshot.complete)
        assertEquals("cipher-part-acipher-part-b", item.getString("data"))
        assertEquals("signature-1", item.getString("signature"))
    }

    @Test fun toolChoiceNoneKeepsFunctionDefinitionsInRequest() {
        val options = com.aetherai.app.data.ChatOptions(
            toolDefinitions = listOf(ProviderToolDefinition("nous.web_search", "Search", """{"type":"object"}""")),
            toolChoice = "none"
        )
        val payload = JSONObject()
        OpenRouterToolCalling.addToolConfiguration(payload, options)
        assertEquals("none", payload.getString("tool_choice"))
        assertEquals(1, payload.getJSONArray("tools").length())
    }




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

}
