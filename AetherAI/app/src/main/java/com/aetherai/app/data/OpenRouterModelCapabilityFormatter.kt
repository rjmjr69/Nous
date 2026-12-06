package com.aetherai.app.data

/** Human-readable labels derived only from the current verified OpenRouter model catalog. */
object OpenRouterModelCapabilityFormatter {
    fun labels(
        inputModalities: Set<String>,
        outputModalities: Set<String>,
        supportsTools: Boolean,
        contextLength: Int?,
        maxCompletionTokens: Int?
    ): List<String> = buildList {
        if ("image" in inputModalities) add("Vision")
        if ("audio" in inputModalities || "audio" in outputModalities) add("Audio")
        if ("video" in inputModalities) add("Video")
        if (supportsTools) add("Tools")
        contextLength?.takeIf { it > 0 }?.let { add("${compact(it)} context") }
        maxCompletionTokens?.takeIf { it > 0 }?.let { add("${compact(it)} max output") }
    }

    private fun compact(tokens: Int): String = when {
        tokens >= 1_000_000 -> "${tokens / 1_000_000}M"
        tokens >= 1_000 -> "${tokens / 1_000}K"
        else -> tokens.toString()
    }
}
