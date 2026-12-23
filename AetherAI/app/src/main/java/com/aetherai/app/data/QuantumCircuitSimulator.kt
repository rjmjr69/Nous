package com.aetherai.app.data

import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

data class ComplexAmplitude(
    val re: Double,
    val im: Double
) {
    val magnitudeSquared: Double
        get() = re * re + im * im

    operator fun plus(other: ComplexAmplitude) = ComplexAmplitude(re + other.re, im + other.im)
    operator fun minus(other: ComplexAmplitude) = ComplexAmplitude(re - other.re, im - other.im)
    operator fun times(other: ComplexAmplitude) = ComplexAmplitude(
        re = re * other.re - im * other.im,
        im = re * other.im + im * other.re
    )
    fun scale(s: Double) = ComplexAmplitude(re * s, im * s)
}

sealed interface QuantumGate {
    data class H(val qubit: Int) : QuantumGate
    data class X(val qubit: Int) : QuantumGate
    data class Y(val qubit: Int) : QuantumGate
    data class Z(val qubit: Int) : QuantumGate
    data class Ry(val qubit: Int, val thetaRadians: Double) : QuantumGate
    data class Cnot(val control: Int, val target: Int) : QuantumGate
}

data class BasisOutcome(
    val bitstring: String,
    val probability: Double,
    val amplitudeRe: Double,
    val amplitudeIm: Double
)

data class QuantumSimulationResult(
    val numQubits: Int,
    val gateCount: Int,
    val outcomes: List<BasisOutcome>,
    val summaryText: String
)

/**
 * Local statevector simulator for 1-to-6 qubit quantum circuits on Android.
 * Computes exact complex amplitudes across 2^n basis states and formats readable
 * state probabilities and OpenQASM / Qiskit starter prompts.
 */
object QuantumCircuitSimulator {
    private const val MAX_QUBITS = 6

    fun simulate(numQubits: Int, gates: List<QuantumGate>): QuantumSimulationResult {
        val n = numQubits.coerceIn(1, MAX_QUBITS)
        val dim = 1 shl n
        var state = Array(dim) { idx ->
            if (idx == 0) ComplexAmplitude(1.0, 0.0) else ComplexAmplitude(0.0, 0.0)
        }

        for (gate in gates) {
            state = when (gate) {
                is QuantumGate.H -> applySingleQubit(state, n, gate.qubit.coerceIn(0, n - 1)) { a0, a1 ->
                    val invSqrt2 = 1.0 / sqrt(2.0)
                    (a0 + a1).scale(invSqrt2) to (a0 - a1).scale(invSqrt2)
                }
                is QuantumGate.X -> applySingleQubit(state, n, gate.qubit.coerceIn(0, n - 1)) { a0, a1 ->
                    a1 to a0
                }
                is QuantumGate.Y -> applySingleQubit(state, n, gate.qubit.coerceIn(0, n - 1)) { a0, a1 ->
                    // Y = [[0, -i], [i, 0]]
                    val negImA1 = ComplexAmplitude(a1.im, -a1.re)
                    val posImA0 = ComplexAmplitude(-a0.im, a0.re)
                    negImA1 to posImA0
                }
                is QuantumGate.Z -> applySingleQubit(state, n, gate.qubit.coerceIn(0, n - 1)) { a0, a1 ->
                    a0 to ComplexAmplitude(-a1.re, -a1.im)
                }
                is QuantumGate.Ry -> applySingleQubit(state, n, gate.qubit.coerceIn(0, n - 1)) { a0, a1 ->
                    val c = cos(gate.thetaRadians / 2.0)
                    val s = sin(gate.thetaRadians / 2.0)
                    val out0 = a0.scale(c) - a1.scale(s)
                    val out1 = a0.scale(s) + a1.scale(c)
                    out0 to out1
                }
                is QuantumGate.Cnot -> applyCnot(
                    state,
                    n,
                    gate.control.coerceIn(0, n - 1),
                    gate.target.coerceIn(0, n - 1)
                )
            }
        }

        // Normalize for floating-point safety
        val norm = sqrt(state.sumOf { it.magnitudeSquared }).coerceAtLeast(1e-12)
        val normalized = state.map { it.scale(1.0 / norm) }

        val outcomes = normalized.mapIndexed { idx, amp ->
            val bits = idx.toString(2).padStart(n, '0')
            BasisOutcome(
                bitstring = bits,
                probability = amp.magnitudeSquared,
                amplitudeRe = amp.re,
                amplitudeIm = amp.im
            )
        }.filter { it.probability > 1e-4 }
            .sortedByDescending { it.probability }

        val topSummary = outcomes.take(4).joinToString(", ") { o ->
            "|${o.bitstring}> ${String.format("%.1f", o.probability * 100)}%"
        }

        return QuantumSimulationResult(
            numQubits = n,
            gateCount = gates.size,
            outcomes = outcomes,
            summaryText = "$n-qubit state (${gates.size} gates): $topSummary"
        )
    }

    private fun applySingleQubit(
        state: Array<ComplexAmplitude>,
        numQubits: Int,
        target: Int,
        transform: (ComplexAmplitude, ComplexAmplitude) -> Pair<ComplexAmplitude, ComplexAmplitude>
    ): Array<ComplexAmplitude> {
        val next = state.copyOf()
        val bitMask = 1 shl (numQubits - 1 - target)
        for (i in state.indices) {
            if ((i and bitMask) == 0) {
                val j = i or bitMask
                val (new0, new1) = transform(state[i], state[j])
                next[i] = new0
                next[j] = new1
            }
        }
        return next
    }

    private fun applyCnot(
        state: Array<ComplexAmplitude>,
        numQubits: Int,
        control: Int,
        target: Int
    ): Array<ComplexAmplitude> {
        if (control == target) return state.copyOf()
        val next = state.copyOf()
        val controlMask = 1 shl (numQubits - 1 - control)
        val targetMask = 1 shl (numQubits - 1 - target)
        for (i in state.indices) {
            if ((i and controlMask) != 0 && (i and targetMask) == 0) {
                val j = i or targetMask
                next[i] = state[j]
                next[j] = state[i]
            }
        }
        return next
    }

    fun bellStateCircuit(): List<QuantumGate> = listOf(
        QuantumGate.H(0),
        QuantumGate.Cnot(0, 1)
    )

    fun ghzStateCircuit(qubits: Int = 3): List<QuantumGate> {
        val n = qubits.coerceIn(2, MAX_QUBITS)
        return buildList {
            add(QuantumGate.H(0))
            for (i in 0 until n - 1) {
                add(QuantumGate.Cnot(i, i + 1))
            }
        }
    }

    fun quantumPrompts(): List<Pair<String, String>> = listOf(
        "Quantum Bell & GHZ Lab" to "Simulate a 3-qubit GHZ entangled circuit (H on q0, CNOT q0->q1, CNOT q1->q2), explain the measurement probabilities, and provide a runnable Qiskit circuit.",
        "QAOA & Variational AI" to "Explain how QAOA and VQE work for combinatorial optimization and quantum machine learning, with a clear Python/PennyLane example.",
        "OpenQASM 3 & Quantum Circuits" to "Write an OpenQASM 3.0 circuit for a 2-qubit Bell state and quantum phase estimation, and explain each gate's effect on the statevector."
    )
}
