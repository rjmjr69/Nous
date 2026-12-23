package com.aetherai.app

import com.aetherai.app.data.QuantumCircuitSimulator
import com.aetherai.app.data.QuantumGate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class QuantumCircuitSimulatorTest {

    @Test
    fun bellCircuitProducesEqualZeroZeroAndOneOneProbabilities() {
        val result = QuantumCircuitSimulator.simulate(2, QuantumCircuitSimulator.bellStateCircuit())
        val map = result.outcomes.associate { it.bitstring to it.probability }
        assertEquals(2, map.size)
        assertTrue(abs((map["00"] ?: 0.0) - 0.5) < 1e-6)
        assertTrue(abs((map["11"] ?: 0.0) - 0.5) < 1e-6)
    }

    @Test
    fun ghzThreeQubitCircuitProducesEqualAllZeroAndAllOneStates() {
        val result = QuantumCircuitSimulator.simulate(3, QuantumCircuitSimulator.ghzStateCircuit(3))
        val map = result.outcomes.associate { it.bitstring to it.probability }
        assertEquals(2, map.size)
        assertTrue(abs((map["000"] ?: 0.0) - 0.5) < 1e-6)
        assertTrue(abs((map["111"] ?: 0.0) - 0.5) < 1e-6)
    }

    @Test
    fun xGateFlipsZeroToOneWithCertainty() {
        val result = QuantumCircuitSimulator.simulate(1, listOf(QuantumGate.X(0)))
        assertEquals(1, result.outcomes.size)
        assertEquals("1", result.outcomes.first().bitstring)
        assertTrue(abs(result.outcomes.first().probability - 1.0) < 1e-6)
    }
}
