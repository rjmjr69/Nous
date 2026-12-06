package com.aetherai.app.data

import android.util.Base64
import org.json.JSONArray
import org.json.JSONObject
import java.nio.charset.StandardCharsets
import java.security.MessageDigest
import java.util.Locale
import kotlin.math.E
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.ln
import kotlin.math.log10
import kotlin.math.pow
import kotlin.math.round
import kotlin.math.roundToLong
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

data class SandboxExecutionResult(
    val toolName: String,
    val inputSummary: String,
    val outputMarkdown: String
)

object LocalCodeSandbox {

    fun tryExecuteCommand(userText: String): SandboxExecutionResult? {
        val trimmed = userText.trim()
        val lower = trimmed.lowercase(Locale.ROOT)

        when {
            lower.startsWith("/calc ") || lower.startsWith("/eval ") || lower.startsWith("calculate ") -> {
                val expr = trimmed.substringAfter(" ").trim()
                if (expr.isBlank()) return null
                return runCatching {
                    val value = evaluateMathExpression(expr)
                    val formatted = if (abs(value - value.roundToLong()) < 1e-9 && abs(value) < 1e15) {
                        value.roundToLong().toString()
                    } else {
                        String.format(Locale.US, "%.8f", value).trimEnd('0').trimEnd('.')
                    }
                    SandboxExecutionResult(
                        toolName = "NOUS Local Math Sandbox",
                        inputSummary = expr,
                        outputMarkdown = "### Computed Result\n- **Expression:** `$expr`\n- **Result:** **$formatted**"
                    )
                }.getOrElse { err ->
                    SandboxExecutionResult(
                        toolName = "NOUS Local Math Sandbox",
                        inputSummary = expr,
                        outputMarkdown = "Could not evaluate `$expr`: ${err.message}"
                    )
                }
            }

            lower.startsWith("/json ") -> {
                val raw = trimmed.substringAfter(" ").trim()
                return runCatching {
                    val pretty = if (raw.startsWith("[")) JSONArray(raw).toString(2) else JSONObject(raw).toString(2)
                    SandboxExecutionResult(
                        toolName = "NOUS JSON Formatter",
                        inputSummary = "JSON validation & pretty-print",
                        outputMarkdown = "### Valid JSON\n```json\n$pretty\n```"
                    )
                }.getOrElse { err ->
                    SandboxExecutionResult(
                        toolName = "NOUS JSON Formatter",
                        inputSummary = "JSON validation",
                        outputMarkdown = "### Invalid JSON\n- **Error:** ${err.message}"
                    )
                }
            }

            lower.startsWith("/hash ") -> {
                val payload = trimmed.substringAfter(" ")
                val bytes = payload.toByteArray(StandardCharsets.UTF_8)
                val sha256 = MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(it) }
                val md5 = MessageDigest.getInstance("MD5").digest(bytes).joinToString("") { "%02x".format(it) }
                val b64 = Base64.encodeToString(bytes, Base64.NO_WRAP)
                return SandboxExecutionResult(
                    toolName = "NOUS Crypto & Encoding Sandbox",
                    inputSummary = payload.take(40),
                    outputMarkdown = "### Digest & Encoding\n- **SHA-256:** `$sha256`\n- **MD5:** `$md5`\n- **Base64:** `$b64`"
                )
            }

            lower.startsWith("/stats ") -> {
                val nums = Regex("""-?\d+(?:\.\d+)?""").findAll(trimmed.substringAfter(" "))
                    .mapNotNull { it.value.toDoubleOrNull() }
                    .toList()
                if (nums.isEmpty()) return null
                val sorted = nums.sorted()
                val sum = nums.sum()
                val mean = sum / nums.size
                val median = if (sorted.size % 2 == 1) sorted[sorted.size / 2]
                else (sorted[sorted.size / 2 - 1] + sorted[sorted.size / 2]) / 2.0
                val variance = nums.sumOf { (it - mean).pow(2) } / nums.size
                val stdDev = sqrt(variance)
                return SandboxExecutionResult(
                    toolName = "NOUS Data & Stats Sandbox",
                    inputSummary = "${nums.size} values",
                    outputMarkdown = """
                        ### Statistical Summary (${nums.size} items)
                        | Metric | Value |
                        | :--- | :--- |
                        | Count | ${nums.size} |
                        | Sum | ${fmtNum(sum)} |
                        | Mean | ${fmtNum(mean)} |
                        | Median | ${fmtNum(median)} |
                        | Min / Max | ${fmtNum(sorted.first())} / ${fmtNum(sorted.last())} |
                        | Std Dev | ${fmtNum(stdDev)} |
                    """.trimIndent()
                )
            }
        }
        return null
    }

    private fun fmtNum(v: Double): String =
        if (abs(v - v.roundToLong()) < 1e-9 && abs(v) < 1e15) v.roundToLong().toString()
        else String.format(Locale.US, "%.4f", v).trimEnd('0').trimEnd('.')

    fun evaluateMathExpression(rawExpr: String): Double {
        val cleaned = rawExpr
            .replace("×", "*")
            .replace("÷", "/")
            .replace(",", "")
            .trim()
        return ExprParser(cleaned).parse()
    }

    private class ExprParser(private val expr: String) {
        private var pos = 0

        private fun peek(): Char = if (pos < expr.length) expr[pos] else '\u0000'
        private fun skipWs() {
            while (pos < expr.length && expr[pos].isWhitespace()) pos++
        }

        fun parse(): Double {
            val result = parseExpr()
            skipWs()
            require(pos == expr.length) { "Unexpected trailing input '${expr.substring(pos)}'" }
            return result
        }

        private fun parseExpr(): Double {
            var x = parseTerm()
            while (true) {
                skipWs()
                when (peek()) {
                    '+' -> {
                        pos++
                        x += parseTerm()
                    }
                    '-' -> {
                        pos++
                        x -= parseTerm()
                    }
                    else -> return x
                }
            }
        }

        private fun parseTerm(): Double {
            var x = parsePower()
            while (true) {
                skipWs()
                when (peek()) {
                    '*' -> {
                        pos++
                        x *= parsePower()
                    }
                    '/' -> {
                        pos++
                        val d = parsePower()
                        require(d != 0.0) { "Division by zero" }
                        x /= d
                    }
                    '%' -> {
                        pos++
                        x %= parsePower()
                    }
                    else -> return x
                }
            }
        }

        private fun parsePower(): Double {
            var x = parseUnary()
            skipWs()
            if (peek() == '^') {
                pos++
                x = x.pow(parsePower())
            }
            return x
        }

        private fun parseUnary(): Double {
            skipWs()
            return when (peek()) {
                '+' -> {
                    pos++
                    parseUnary()
                }
                '-' -> {
                    pos++
                    -parseUnary()
                }
                else -> parsePrimary()
            }
        }

        private fun parsePrimary(): Double {
            skipWs()
            if (peek() == '(') {
                pos++
                val v = parseExpr()
                skipWs()
                require(peek() == ')') { "Missing closing parenthesis" }
                pos++
                return v
            }
            if (peek().isLetter()) {
                val start = pos
                while (pos < expr.length && (expr[pos].isLetter() || expr[pos].isDigit())) pos++
                val name = expr.substring(start, pos).lowercase(Locale.ROOT)
                if (name == "pi") return PI
                if (name == "e") return E
                skipWs()
                require(peek() == '(') { "Unknown identifier '$name'" }
                pos++
                val arg = parseExpr()
                skipWs()
                require(peek() == ')') { "Missing ')' after $name(" }
                pos++
                return when (name) {
                    "sqrt" -> sqrt(arg)
                    "sin" -> sin(arg)
                    "cos" -> cos(arg)
                    "tan" -> tan(arg)
                    "abs" -> abs(arg)
                    "ln" -> ln(arg)
                    "log", "log10" -> log10(arg)
                    "ceil" -> ceil(arg)
                    "floor" -> floor(arg)
                    "round" -> round(arg)
                    else -> throw IllegalArgumentException("Unsupported function '$name'")
                }
            }
            val start = pos
            while (pos < expr.length && (expr[pos].isDigit() || expr[pos] == '.')) pos++
            require(pos > start) { "Unexpected character '${peek()}' at index $pos" }
            return expr.substring(start, pos).toDouble()
        }
    }
}
