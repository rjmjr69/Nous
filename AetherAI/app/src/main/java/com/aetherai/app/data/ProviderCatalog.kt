package com.aetherai.app.data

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
            defaultModel = "gemini-3.5-flash",
            presetModels = listOf(
                ModelPreset("gemini-3.5-flash", "Gemini 3.5 Flash (Google model catalog)", isFreeTier = true),
                ModelPreset("gemini-3.5-flash-lite", "Gemini 3.5 Flash-Lite (Google model catalog)", isFreeTier = true),
                ModelPreset("gemini-2.5-flash", "Gemini 2.5 Flash", isFreeTier = true),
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
            id = "freeai",
            displayName = "FreeAI (Free Models)",
            chatCompletionsUrl = "https://www.freeai.com/api/v1/chat/completions",
            defaultModel = "auto/chat:free",
            presetModels = listOf(
                ModelPreset("auto/chat:free", "FreeAI Auto Chat (Free)", isFreeTier = true),
                ModelPreset("auto/coding:free", "FreeAI Auto Coding (Free)", isFreeTier = true),
                ModelPreset("auto/reasoning:free", "FreeAI Auto Reasoning (Free)", isFreeTier = true)
            ),
            isFreeTierDefault = true,
            supportsImages = false,
            supportsWebSearch = false,
            requiresApiKey = true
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
            id = "gemini_nano",
            displayName = "Android On-Device AI (Gemini Nano)",
            chatCompletionsUrl = "",
            defaultModel = "gemini-nano-system",
            presetModels = listOf(ModelPreset("gemini-nano-system", "Android-managed Gemini Nano", isFreeTier = true)),
            isFreeTierDefault = true,
            supportsImages = false,
            supportsWebSearch = false,
            requiresApiKey = false
        ),
        ProviderSpec(
            id = "local_device",
            displayName = "On-Device Local AI (NPU / GPU)",
            chatCompletionsUrl = "",
            defaultModel = "auto-local",
            // A model preset is selectable only when it maps to an installed artifact.
            // NOUS currently ships one verified download through the first-run guide;
            // imported artifacts are discovered by file path rather than speculative model IDs.
            presetModels = listOf(
                ModelPreset("auto-local", "Auto-Detect Installed .litertlm Model", isFreeTier = true)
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

    /**
     * Preserve the keyless-first startup path. A missing cloud credential must never silently
     * select an unconfigured cloud provider; Android-managed Gemini Nano is the safe first route.
     */
    fun resolveStartupProvider(
        savedProviderId: String?,
        configuredKeys: Map<String, String>,
        localRuntimeAvailable: Boolean = false
    ): String {
        val savedId = savedProviderId?.trim().orEmpty()
        val requestedId = savedId.takeIf { candidate ->
            candidate.isNotEmpty() && builtIn.any { it.id == candidate }
        }
        // A genuinely unset/unknown preference may use an already configured provider.
        // An explicit saved provider that lacks its own key still fails closed to Nano;
        // never silently switch away from an owner's deliberate provider selection.
        if (requestedId == null) {
            return builtIn.firstOrNull { spec ->
                spec.requiresApiKey && !configuredKeys[spec.id].isNullOrBlank()
            }?.id ?: "gemini_nano"
        }
        val requested = builtIn.firstOrNull { it.id == requestedId } ?: return "gemini_nano"
        if (requestedId == "local_device" && !localRuntimeAvailable) return "gemini_nano"
        return if (requested.requiresApiKey && configuredKeys[requestedId].isNullOrBlank()) {
            "gemini_nano"
        } else {
            requestedId
        }
    }

    fun byId(id: String): ProviderSpec =
        builtIn.firstOrNull { it.id == id } ?: builtIn.first()

    fun isModelFreeTier(providerId: String, modelId: String): Boolean {
        return NousSecurityHardening.isAllowedInFreeOnlyMode(providerId, modelId)
    }
}
