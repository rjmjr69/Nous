package com.aetherai.app.data

import java.io.File
import java.net.URI

enum class ModelBillingTier {
    FREE,
    PAID,
    UNKNOWN
}

object NousSecurityHardening {
    private val uuidRegex = Regex("^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}$")

    fun validateCustomEndpointUrl(rawUrl: String): Pair<Boolean, String> {
        val trimmed = rawUrl.trim()
        if (trimmed.isBlank()) return false to "Custom endpoint URL is blank."
        val uri = runCatching { URI(trimmed) }.getOrNull()
            ?: return false to "Malformed custom endpoint URL."
        val scheme = uri.scheme?.lowercase().orEmpty()
        val host = uri.host?.lowercase().orEmpty()
        if (host.isBlank()) return false to "Custom endpoint URL must include a valid hostname."
        if (uri.userInfo != null) return false to "Custom endpoint URLs must not contain embedded usernames or passwords."
        if (uri.fragment != null) return false to "Custom endpoint URLs must not contain fragments."
        if (uri.port !in -1..65535) return false to "Custom endpoint URL contains an invalid port."
        val isLoopback = isLiteralLoopbackHost(host)
        if (scheme != "https" && !(scheme == "http" && isLoopback)) {
            return false to "External custom endpoints must use HTTPS. Plain HTTP is permitted only for localhost or a loopback IP address."
        }
        return true to "OK"
    }

    fun classifyModelBillingTier(providerId: String, modelId: String): ModelBillingTier {
        val cleanModel = modelId.trim()
        if (cleanModel.isBlank()) return ModelBillingTier.UNKNOWN
        val spec = ProviderCatalog.byId(providerId)
        if (!spec.id.equals(providerId.trim(), ignoreCase = true)) return ModelBillingTier.UNKNOWN
        // Local inference never incurs provider/API billing; legacy model IDs remain Free Only eligible.
        if (spec.id == "local_device" || spec.id == "gemini_nano") return ModelBillingTier.FREE
        if (spec.id == "openrouter") {
            if (cleanModel == "openrouter/free") return ModelBillingTier.FREE
            return OpenRouterModelCatalog.tierFor(cleanModel)
        }
        if (spec.id == "freeai") {
            return if (cleanModel in setOf("auto/chat:free", "auto/coding:free", "auto/reasoning:free")) {
                ModelBillingTier.FREE
            } else ModelBillingTier.UNKNOWN
        }
        // These API providers have account-level billing modes or usage balances.
        // Static model presets cannot prove that this exact API key is on a free plan.
        // Fail closed until an account-level free-tier verification is implemented.
        if (spec.id in setOf("gemini", "mistral", "groq", "cerebras", "pollinations")) {
            return ModelBillingTier.UNKNOWN
        }
        // A custom endpoint can be a paid hosted service; model names alone cannot establish its billing tier.
        if (spec.id == "custom") return ModelBillingTier.UNKNOWN
        val preset = spec.presetModels.firstOrNull { it.id.equals(cleanModel, ignoreCase = true) }
        if (preset != null) {
            return if (preset.isFreeTier) ModelBillingTier.FREE else ModelBillingTier.PAID
        }
        // A provider's default tier is not proof that an arbitrary model ID is free.
        return ModelBillingTier.UNKNOWN
    }

    fun isAllowedInFreeOnlyMode(providerId: String, modelId: String): Boolean {
        return classifyModelBillingTier(providerId, modelId) == ModelBillingTier.FREE
    }

    fun isValidConversationId(id: String): Boolean {
        val trimmed = id.trim()
        if (trimmed.isBlank() || trimmed.contains("..") || trimmed.contains("/") || trimmed.contains("\\")) {
            return false
        }
        return uuidRegex.matches(trimmed)
    }

    fun resolveSafeConversationFile(conversationsDir: File, id: String): File? {
        if (!isValidConversationId(id)) return null
        val dirCanonical = runCatching { conversationsDir.canonicalPath }.getOrNull() ?: return null
        val canonicalId = id.trim().lowercase()
        val canonicalTarget = File(conversationsDir, "${canonicalId}.json")
        // Read/delete legacy uppercase UUID filenames as the same logical identity.
        // Prefer the canonical lowercase path if both variants exist.
        val target = if (canonicalTarget.exists()) canonicalTarget else {
            conversationsDir.listFiles()?.firstOrNull { candidate ->
                candidate.isFile && candidate.extension.equals("json", ignoreCase = true) &&
                    candidate.nameWithoutExtension.equals(canonicalId, ignoreCase = true)
            } ?: canonicalTarget
        }
        val targetCanonical = runCatching { target.canonicalPath }.getOrNull() ?: return null
        val prefix = if (dirCanonical.endsWith(File.separator)) dirCanonical else dirCanonical + File.separator
        return if (targetCanonical.startsWith(prefix)) target else null
    }

    fun redactPersonalData(raw: String): String {
        var out = raw
            .replace(Regex("""(?i)\b[A-Z0-9._%+-]+@[A-Z0-9.-]+\.[A-Z]{2,}\b"""), "[REDACTED_EMAIL]")
            .replace(Regex("""(?<!\w)(?:\+?\d{1,3}[\s.-]?)?\(?\d{3}\)?[\s.-]?\d{3}[\s.-]?\d{4}(?!\w)"""), "[REDACTED_PHONE]")
            .replace(Regex("""(?i)(bearer\s+[a-z0-9._-]+|sk-[a-z0-9_-]{8,}|AIza[0-9A-Za-z_-]{10,}|token=[a-z0-9._-]+|password=[^\s,;]+)"""), "[REDACTED_SECRET]")
        return out.replace(Regex("""\s+"""), " ").trim().take(160)
    }

    private fun isLiteralLoopbackHost(rawHost: String): Boolean {
        val host = rawHost.lowercase().removePrefix("[").removeSuffix("]")
        return host == "localhost" || host == "127.0.0.1" || host == "::1"
    }

    fun isLocalLoopbackHost(rawUrl: String): Boolean {
        val uri = runCatching { URI(rawUrl.trim()) }.getOrNull() ?: return false
        return isLiteralLoopbackHost(uri.host.orEmpty())
    }

    fun isRoutePermittedUnderLocalOnly(providerId: String, endpointUrl: String, localOnlyMode: Boolean): Boolean {
        if (!localOnlyMode) return true
        if (providerId.equals("local_device", ignoreCase = true) || providerId.equals("gemini_nano", ignoreCase = true)) return true
        if (providerId.equals("custom", ignoreCase = true) && isLocalLoopbackHost(endpointUrl)) return true
        return false
    }
}
