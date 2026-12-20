package com.aetherai.app.agent

import ai.koog.agents.core.dsl.builder.strategy
import org.junit.Assert.assertNotNull
import org.junit.Test

/**
 * Isolated Koog 1.4.0 compatibility spike.
 *
 * This test constructs a deterministic graph only. It uses no model, network, credential,
 * external tool, persistence backend or side effect. The purpose is to check whether Koog's
 * published stable core can be consumed by NOUS's current Android/Kotlin build.
 */
class KoogWorkflowSpikeTest {

    @Test
    fun typedGraphStrategyBuildsWithoutModelOrNetwork() {
        val graph = strategy<String, String>("nous_jarvis_koog_spike") {
            nodeStart then nodeFinish
        }

        assertNotNull(graph)
    }
}
