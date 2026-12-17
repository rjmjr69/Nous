package com.aetherai.app.data

import com.google.mlkit.genai.common.FeatureStatus
import com.google.mlkit.genai.prompt.Generation
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/**
 * Keyless, system-managed Gemini Nano provider.
 *
 * Inference is delegated to Android AICore. NOUS never downloads or stores model weights,
 * never asks the owner for an API key, and never sends prompts to a cloud endpoint through
 * this provider. AICore availability is checked at request time because support and model
 * readiness vary by device, OS build, account enrollment and system-service state.
 */
class GeminiNanoProvider : AiProvider {
    override val id: String = "gemini_nano"
    override val displayName: String = "Android On-Device AI (Gemini Nano)"
    override val supportsImages: Boolean = false

    override suspend fun generateReply(
        history: List<ChatMessage>,
        apiKey: String,
        model: String,
        options: ChatOptions
    ): String {
        var latest = ""
        streamReply(history, apiKey, model, options).collect { latest = it }
        return latest.ifBlank {
            throw ProviderException(
                providerId = id,
                model = model,
                kind = ProviderFailureKind.MODEL_OR_SERVICE_UNAVAILABLE,
                message = "Android on-device AI returned an empty response."
            )
        }
    }

    override fun streamReply(
        history: List<ChatMessage>,
        apiKey: String,
        model: String,
        options: ChatOptions
    ): Flow<String> = flow {
        // The key parameter is intentionally ignored. This provider has no credential path.
        val generativeModel = try {
            Generation.getClient()
        } catch (error: CancellationException) {
            throw error
        } catch (error: Exception) {
            throw unavailable("Android AICore could not be initialized on this device.", error)
        }

        try {
            val status = try {
                generativeModel.checkStatus()
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                throw unavailable("Android AICore availability could not be checked.", error)
            }

            when (status) {
                FeatureStatus.AVAILABLE -> Unit
                FeatureStatus.DOWNLOADABLE -> throw ProviderException(
                    providerId = id,
                    model = model,
                    kind = ProviderFailureKind.MODEL_OR_SERVICE_UNAVAILABLE,
                    message = "Android on-device AI is supported but its system-managed model is not ready yet. Connect to Wi-Fi and finish the Android AICore model setup, then try again."
                )
                FeatureStatus.DOWNLOADING -> throw ProviderException(
                    providerId = id,
                    model = model,
                    kind = ProviderFailureKind.MODEL_OR_SERVICE_UNAVAILABLE,
                    message = "Android is still preparing its on-device AI model. Try again when setup finishes."
                )
                FeatureStatus.UNAVAILABLE -> throw ProviderException(
                    providerId = id,
                    model = model,
                    kind = ProviderFailureKind.UNSUPPORTED_CAPABILITY,
                    message = "This device does not currently expose a supported Gemini Nano model to Android apps."
                )
                else -> throw unavailable("Android AICore returned an unknown availability status.", IllegalStateException("Unknown FeatureStatus: $status"))
            }

            val prompt = buildPrompt(history, options.systemPrompt)
            var accumulated = ""
            try {
                generativeModel.generateContentStream(prompt).collect { chunk ->
                    val piece = chunk.candidates.firstOrNull()?.text.orEmpty()
                    if (piece.isNotEmpty()) {
                        accumulated += piece
                        emit(accumulated)
                    }
                }
            } catch (error: ProviderException) {
                throw error
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                throw unavailable("Android on-device AI could not complete this request.", error)
            }
        } finally {
            // ML Kit recommends closing the client when its request scope is finished.
            generativeModel.close()
        }
    }

    private fun buildPrompt(history: List<ChatMessage>, systemPrompt: String): String {
        val selected = history
            .asSequence()
            // Never feed provider protocol/tool transcripts into a fresh model session.
            .filter { it.protocolRole.isBlank() && it.toolCallId.isBlank() && it.toolCalls.isEmpty() }
            .toList()
            .takeLast(MAX_HISTORY_MESSAGES)

        // Reserve the instruction prefix and response marker first. Truncation must only
        // discard old conversation text, never the system instructions or response boundary.
        val prefix = buildString {
            appendLine("You are NOUS, a helpful Android assistant.")
            if (systemPrompt.isNotBlank()) {
                appendLine()
                appendLine("## Assistant instructions")
                appendLine(systemPrompt.take(MAX_SYSTEM_PROMPT_CHARS))
            }
            appendLine()
            appendLine("## Conversation")
        }
        val suffix = "\n## Response"
        val availableConversationChars =
            (MAX_TOTAL_PROMPT_CHARS - prefix.length - suffix.length).coerceAtLeast(0)
        val retained = mutableListOf<String>()
        var usedChars = 0
        for (message in selected.asReversed()) {
            val line = (if (message.fromUser) "User: " else "Assistant: ") +
                message.text.take(MAX_MESSAGE_CHARS)
            val extraChars = line.length + if (retained.isEmpty()) 0 else 1
            if (usedChars + extraChars <= availableConversationChars) {
                retained.add(0, line)
                usedChars += extraChars
            } else {
                if (retained.isEmpty() && availableConversationChars > 0) {
                    retained.add(line.takeLast(availableConversationChars))
                }
                break
            }
        }
        return prefix + retained.joinToString("\n") + suffix
    }

    private fun unavailable(message: String, cause: Throwable): ProviderException =
        ProviderException(
            providerId = id,
            model = "gemini-nano-system",
            kind = ProviderFailureKind.MODEL_OR_SERVICE_UNAVAILABLE,
            message = message,
            cause = cause
        )

    private companion object {
        const val MAX_HISTORY_MESSAGES = 12
        const val MAX_MESSAGE_CHARS = 2_000
        const val MAX_SYSTEM_PROMPT_CHARS = 2_000
        const val MAX_TOTAL_PROMPT_CHARS = 12_000
    }
}
