package com.aetherai.app.data

import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class OpenRouterReasoningAccumulatorTest {
    @Test fun mergesReasoningFragmentsAndKeepsExactFinalJson() {
        val accumulator = OpenRouterToolCalling.ReasoningDetailsDeltaAccumulator()
        accumulator.add(JSONArray().put(JSONObject().put("type", "reasoning.text").put("id", "r1").put("text", "A")))
        accumulator.add(JSONArray().put(JSONObject().put("type", "reasoning.text").put("id", "r1").put("text", "B")))
        val result = accumulator.build()
        assertTrue(result.complete)
        assertTrue(result.json!!.contains("AB"))
    }

    @Test fun marksOversizedFirstDeltaIncompleteWithoutRetainingIt() {
        val accumulator = OpenRouterToolCalling.ReasoningDetailsDeltaAccumulator()
        val oversized = JSONObject()
            .put("type", "reasoning.text")
            .put("id", "r1")
            .put("text", "x".repeat(OpenRouterToolCalling.MAX_REASONING_DETAILS_CHARS))
        accumulator.add(JSONArray().put(oversized))
        val result = accumulator.build()
        assertFalse(result.complete)
        assertTrue(result.json == null)
    }
}
