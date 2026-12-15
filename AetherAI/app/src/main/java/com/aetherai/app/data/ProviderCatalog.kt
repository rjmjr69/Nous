package com.aetherai.app.data

import org.json.JSONObject

data class ModelPreset(
    val id: String,
    val label: String,
    val isFreeTier: Boolean = true
)

data class ProviderSpec(
    val id: String,
    val displayName: String,
    val chatCompletionsUrl: String,
    val defaultModel: String,
    val presetModels: List<ModelPreset>,
    val isFreeTierDefault: Boolean,
    val supportsImages: Boolean = false,
    val supportsWebSearch: Boolean = false,
    val requiresApiKey: Boolean = true,
    val extraHeaders: Map<String, String> = emptyMap(),
    val isCustomEndpoint: Boolean = false
)

data class RestoredProviderModelSettings(
    val providerModels: Map<String, String>,
    val settings: Map<String, Any?>
)

object ProviderCatalog {
    val builtIn: List<ProviderSpec> = listOf(
        ProviderSpec(
            id = "pollinations",
            displayName = "Pollinations (Free Key)",
            chatCompletionsUrl = "https://gen.pollinations.ai/v1/chat/completions",
            defaultModel = "openai",
            presetModels = listOf(
                ModelPreset("openai", "Pollinations General Chat (Free Tier)", isFreeTier = true),
                ModelPreset("openai-fast", "Pollinations Fast Chat (Free Tier)", isFreeTier = true),
                ModelPreset("mistral", "Mistral Small via Pollinations (Free Tier)", isFreeTier = true),
                ModelPreset("qwen-coder", "Qwen Coder via Pollinations (Free Tier)", isFreeTier = true)
            ),
            isFreeTierDefault = true,
            supportsImages = false,
            supportsWebSearch = true,
            requiresApiKey = true
        ),
        ProviderSpec(
            id = "gemini",
            displayName = "Google Gemini",
            chatCompletionsUrl = "",
            defaultModel = "gemini-3.8-flash",
            presetModels = listOf(
                ModelPreset("gemini-3.8-flash", "Gemini 3.8 Flash (Free Tier model)", isFreeTier = true),
                ModelPreset("gemini-3.6-flash", "Gemini 3.6 Flash (Free Tier model)", isFreeTier = true),
                ModelPreset("gemini-3.5-flash-lite", "Gemini 3.5 Flash-Lite (Free Tier model)", isFreeTier = true)
            ),
            isFreeTierDefault = true,
            supportsImages = true,
            supportsWebSearch = true,
            requiresApiKey = true
        ),
        ProviderSpec(
            id = "openrouter",
            displayName = "OpenRouter",
            chatCompletionsUrl = "https://openrouter.ai/api/v1/chat/completions",
            defaultModel = "openrouter/free",
            // Live model IDs and billing tiers are supplied by OpenRouterModelCatalog.
            presetModels = emptyList(),
            isFreeTierDefault = true,
            supportsImages = true,
            supportsWebSearch = true,
            requiresApiKey = true,
            extraHeaders = mapOf("HTTP-Referer" to "https://github.com/rjmjr69/Nous", "X-Title" to "NOUS")
        ),
        ProviderSpec(
            id = "groq",
            displayName = "Groq",
            chatCompletionsUrl = "https://api.groq.com/openai/v1/chat/completions",
            defaultModel = "llama-3.3-70b-versatile",
            supportsImages = true,
            supportsWebSearch = true,
            requiresApiKey = true,
            presetModels = listOf(
                ModelPreset("llama-3.3-70b-versatile", "Llama 3.3 70B Versatile", isFreeTier = true),
                ModelPreset("llama-3.1-8b-instant", "Llama 3.1 8B Instant (Ultra-Fast)", isFreeTier = true),
                ModelPreset("openai/gpt-oss-120b", "GPT-OSS 120B (Reasoning + Tools)", isFreeTier = true),
                ModelPreset("openai/gpt-oss-20b", "GPT-OSS 20B (1,000 tok/s)", isFreeTier = true),
                ModelPreset("qwen/qwen3.8-27b", "Qwen 3.8 27B", isFreeTier = true),
                ModelPreset("qwen/qwen3-32b", "Qwen 3 32B", isFreeTier = true),
                ModelPreset("meta-llama/llama-4-scout-17b-16e-instruct", "Llama 4 Scout (17Bx16E)", isFreeTier = true),
                ModelPreset("moonshotai/kimi-k2-instruct", "Kimi K2 Instruct", isFreeTier = true)
            ),
            isFreeTierDefault = true
        ),
        ProviderSpec(
            id = "cerebras",
            displayName = "Cerebras",
            chatCompletionsUrl = "https://api.cerebras.ai/v1/chat/completions",
            defaultModel = "gpt-oss-120b",
            supportsWebSearch = true,
            requiresApiKey = true,
            presetModels = listOf(
                ModelPreset("gpt-oss-120b", "GPT-OSS 120B (Ultra-Fast)", isFreeTier = true),
                ModelPreset("qwen-3.8-27b", "Qwen 3.8 27B", isFreeTier = true),
                ModelPreset("llama-3.3-70b", "Llama 3.3 70B", isFreeTier = true),
                ModelPreset("llama3.1-8b", "Llama 3.1 8B", isFreeTier = true)
            ),
            isFreeTierDefault = true
        ),
        ProviderSpec(
            id = "mistral",
            displayName = "Mistral AI",
            chatCompletionsUrl = "https://api.mistral.ai/v1/chat/completions",
            defaultModel = "mistral-small-latest",
            supportsImages = true,
            supportsWebSearch = true,
            requiresApiKey = true,
            presetModels = listOf(
                ModelPreset("mistral-small-latest", "Mistral Small 4 (Latest)", isFreeTier = true),
                ModelPreset("mistral-large-latest", "Mistral Large 4 (Flagship)", isFreeTier = true),
                ModelPreset("ministral-3-14b-latest", "Ministral 3 14B", isFreeTier = true),
                ModelPreset("ministral-3-8b-latest", "Ministral 3 8B", isFreeTier = true),
                ModelPreset("ministral-3-3b-latest", "Ministral 3 3B", isFreeTier = true),
                ModelPreset("codestral-latest", "Codestral (Code Specialist)", isFreeTier = true),
                ModelPreset("zai-glm-5-3-flash", "GLM 5.3 Flash (Hosted)", isFreeTier = true),
                ModelPreset("deepseek-v4-1-flash-1017", "DeepSeek V4.1 Flash (Hosted)", isFreeTier = true)
            ),
            isFreeTierDefault = true
        ),
        ProviderSpec(
            id = "deepseek",
            displayName = "DeepSeek",
            chatCompletionsUrl = "https://api.deepseek.com/v1/chat/completions",
            defaultModel = "deepseek-flash",
            supportsWebSearch = true,
            requiresApiKey = true,
            presetModels = listOf(
                ModelPreset("deepseek-flash", "DeepSeek V4.1 Flash (Default + Thinking)", isFreeTier = false),
                ModelPreset("deepseek-v4-pro", "DeepSeek V4 Pro (Heavy Reasoning)", isFreeTier = false)
            ),
            isFreeTierDefault = false
        ),
        ProviderSpec(
            id = "anthropic",
            displayName = "Anthropic Claude",
            chatCompletionsUrl = "",
            defaultModel = "claude-sonnet-5-5",
            supportsImages = true,
            supportsWebSearch = false,
            requiresApiKey = true,
            presetModels = listOf(
                ModelPreset("claude-sonnet-5-5", "Claude Sonnet 5.5 (Paid)", isFreeTier = false),
                ModelPreset("claude-opus-5-5", "Claude Opus 5.5 (Paid, Most Capable)", isFreeTier = false),
                ModelPreset("claude-haiku-5-5", "Claude Haiku 5.5 (Paid, Fastest)", isFreeTier = false)
            ),
            isFreeTierDefault = false
        ),
        ProviderSpec(
            id = "openai",
            displayName = "OpenAI",
            chatCompletionsUrl = "https://api.openai.com/v1/chat/completions",
            defaultModel = "gpt-6-luna",
            supportsImages = true,
            supportsWebSearch = true,
            requiresApiKey = true,
            presetModels = listOf(
                ModelPreset("gpt-6-luna", "GPT-6 Luna (Fast, Low-Cost)", isFreeTier = false),
                ModelPreset("gpt-6.1-terra", "GPT-6.1 Terra (Balanced Flagship)", isFreeTier = false),
                ModelPreset("gpt-6.1-sol", "GPT-6.1 Sol (High Reasoning)", isFreeTier = false),
                ModelPreset("gpt-6-astra", "GPT-6 Astra (Maximum Reasoning)", isFreeTier = false),
                ModelPreset("gpt-5.4-mini", "GPT-5.4 Mini (Legacy)", isFreeTier = false),
                ModelPreset("gpt-5.4", "GPT-5.4 (Legacy)", isFreeTier = false)
            ),
            isFreeTierDefault = false
        ),
        ProviderSpec(
            id = "local_device",
            displayName = "On-Device Local AI (NPU / GPU)",
            chatCompletionsUrl = "",
            defaultModel = "auto-local",
            presetModels = listOf(
                ModelPreset("auto-local", "Auto-Detect Imported .litertlm Model", isFreeTier = true),
                ModelPreset("gemma-4-e2b-it", "Gemma 4 E2B IT (.litertlm, NPU/GPU)", isFreeTier = true),
                ModelPreset("gemma-3-1b-it", "Gemma 3 1B IT (.litertlm, Fast NPU/GPU)", isFreeTier = true),
                ModelPreset("qwen3-0.6b", "Qwen 3 0.6B (.litertlm, Ultra-Light)", isFreeTier = true)
            ),
            isFreeTierDefault = true,
            supportsImages = false,
            supportsWebSearch = false,
            requiresApiKey = false
        ),
        ProviderSpec(
            id = "custom",
            displayName = "Custom OpenAI-Compatible",
            chatCompletionsUrl = "",
            defaultModel = "default",
            presetModels = listOf(
                ModelPreset("default", "default (Endpoint Default)", isFreeTier = true),
                ModelPreset("llama3.2", "llama3.2 (Ollama / Local)", isFreeTier = true),
                ModelPreset("qwen3:8b", "qwen3:8b (Ollama / Local)", isFreeTier = true),
                ModelPreset("gemma4:e4b", "gemma4:e4b (Ollama / Local)", isFreeTier = true)
            ),
            isFreeTierDefault = true,
            supportsImages = true,
            supportsWebSearch = true,
            requiresApiKey = false,
            isCustomEndpoint = true
        )
    )

    /**
     * Conservative model-level image capability. Provider-wide flags are not sufficient:
     * a provider can expose both vision and text-only models. Unknown models fail closed.
     */
    fun supportsImagesForModel(providerId: String, modelId: String): Boolean {
        val provider = providerId.trim().lowercase(java.util.Locale.ROOT)
        val model = modelId.trim().lowercase(java.util.Locale.ROOT)
        if (model.isBlank()) return false
        return when (provider) {
            "gemini" -> model.startsWith("gemini-")
            "groq" -> model.contains("llama-4-scout") || model.contains("llama-4-maverick")
            "mistral" -> model.startsWith("pixtral") || model in setOf(
                "mistral-small-latest", "ministral-3-14b-latest",
                "ministral-3-8b-latest", "ministral-3-3b-latest"
            )
            "anthropic" -> model.startsWith("claude-3") || model.startsWith("claude-sonnet-5") ||
                model.startsWith("claude-opus-5") || model.startsWith("claude-haiku-5")
            "openai" -> model.startsWith("gpt-4o") || model.startsWith("gpt-4.1") ||
                model.startsWith("gpt-5") || model.startsWith("gpt-6")
            // Custom endpoints must explicitly opt into image support at the route boundary.
            "custom" -> false
            else -> false
        }
    }

    fun byId(id: String): ProviderSpec =
        builtIn.firstOrNull { it.id == id } ?: builtIn.first()

    /**
     * Gemini's published model price can be free while a particular API project is not
     * eligible for the Free Tier. Keep the provider UNKNOWN by default; only the owner may
     * attest to a verified Free-Tier project, and only for models currently listed as free.
     */
    fun isKnownGeminiFreeTierModel(modelId: String): Boolean =
        modelId.trim().lowercase(java.util.Locale.ROOT) in setOf(
            "gemini-3.8-flash",
            "gemini-3.6-flash",
            "gemini-3.5-flash-lite"
        )

    /** Migrate persisted model IDs that are no longer current Gemini Developer API choices. */
    fun normalizeModelId(providerId: String, modelId: String): String {
        if (!providerId.equals("gemini", ignoreCase = true)) return modelId
        return when (modelId.trim().lowercase(java.util.Locale.ROOT)) {
            "gemini-2.5-flash",
            "gemini-2.5-flash-lite",
            "gemini-3.1-flash-lite" -> "gemini-3.5-flash-lite"
            "gemini-3.5-flash",
            "gemini-3-flash-preview" -> "gemini-3.6-flash"
            "gemini-3.7-flash" -> "gemini-3.8-flash"
            else -> modelId
        }
    }

    fun isGeminiFreeTierVerifiedForSession(
        attestationMatchesCurrentKey: Boolean,
        ownerUnlocked: Boolean,
        guestMode: Boolean
    ): Boolean = attestationMatchesCurrentKey && ownerUnlocked && !guestMode

    /**
     * Merge restored model preferences into the live model map and normalize legacy Gemini IDs
     * before persistence. Modern provider_models_json wins over the legacy gemini_model key.
     */
    fun normalizeRestoredProviderModelSettings(
        currentModels: Map<String, String>,
        restoredSettings: Map<String, Any?>
    ): RestoredProviderModelSettings {
        val merged = currentModels.toMutableMap()
        val rawModelMap = restoredSettings["provider_models_json"] as? String
        var restoredGeminiModel: String? = null
        if (!rawModelMap.isNullOrBlank()) {
            val json = try {
                JSONObject(rawModelMap)
            } catch (error: Exception) {
                throw IllegalArgumentException("Restored provider model settings are malformed.", error)
            }
            json.keys().forEach { providerId ->
                val modelId = json.optString(providerId, "")
                if (modelId.isNotBlank()) {
                    val normalized = normalizeModelId(providerId, modelId)
                    merged[providerId] = normalized
                    if (providerId.equals("gemini", ignoreCase = true)) restoredGeminiModel = normalized
                }
            }
        }
        val legacyGeminiModel = restoredSettings["gemini_model"] as? String
        if (restoredGeminiModel.isNullOrBlank() && !legacyGeminiModel.isNullOrBlank()) {
            // A legacy-only backup must restore its Gemini model over the current device value.
            merged["gemini"] = normalizeModelId("gemini", legacyGeminiModel)
        }

        val normalizedSettings = restoredSettings.toMutableMap()
        if (restoredSettings.containsKey("provider_models_json") ||
            restoredSettings.containsKey("gemini_model")
        ) {
            val normalizedJson = JSONObject()
            merged.forEach { (providerId, modelId) -> normalizedJson.put(providerId, modelId) }
            normalizedSettings["provider_models_json"] = normalizedJson.toString()
        }
        if (restoredSettings.containsKey("gemini_model")) {
            normalizedSettings["gemini_model"] = merged["gemini"]
                ?: legacyGeminiModel?.let { normalizeModelId("gemini", it) }
                ?: ""
        }
        return RestoredProviderModelSettings(merged, normalizedSettings)
    }

    fun isModelFreeTier(
        providerId: String,
        modelId: String,
        geminiFreeTierVerified: Boolean = false
    ): Boolean {
        if (providerId.equals("gemini", ignoreCase = true)) {
            return geminiFreeTierVerified && isKnownGeminiFreeTierModel(modelId)
        }
        return NousSecurityHardening.isAllowedInFreeOnlyMode(providerId, modelId)
    }
}
