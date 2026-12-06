package com.aetherai.app.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.util.concurrent.TimeUnit

/**
 * Server-attested policy for the Pollinations secret key currently stored by NOUS.
 * The key-info endpoint requires no account:usage or account:keys permission.
 */
data class PollinationsKeyPolicy(
    val valid: Boolean,
    val type: String,
    val expiresAt: String?,
    val expiresInSeconds: Long?,
    val allowedModels: Set<String>?,
    val accountPermissions: Set<String>?,
    val pollenBudgetUsd: Double?,
    val questPollenOnly: Boolean
) {
    fun allowsModel(modelId: String): Boolean {
        val allowed = allowedModels ?: return true
        return "image" in allowed || modelId in allowed
    }

    fun freeOnlyBlockReason(modelIds: List<String>): String? {
        if (!valid) return "Pollinations key is invalid or expired. Reconnect Pollinations in Settings."
        if (!type.equals("secret", ignoreCase = true)) {
            return "Pollinations requires a user-authorized secret key (sk_). Publishable App Keys (pk_) cannot authenticate image generation."
        }
        if (expiresInSeconds != null && expiresInSeconds <= 0L) {
            return "Pollinations key has expired. Reconnect Pollinations in Settings."
        }
        if (!questPollenOnly) {
            return "NOUS Free Only blocked Pollinations: this key can use paid balance. Reconnect Pollinations and enable Quest-only balance. No image request was sent."
        }
        if (pollenBudgetUsd != null && pollenBudgetUsd <= 0.0) {
            return "Pollinations key budget is exhausted. No image request was sent."
        }
        if (accountPermissions.orEmpty().any { it == "keys" || it == "machines" }) {
            return "Pollinations key has account-management permissions. Use a least-privilege image key; no image request was sent."
        }
        val denied = modelIds.filterNot(::allowsModel)
        if (denied.isNotEmpty()) {
            return "Pollinations key does not permit the selected image model(s): ${denied.joinToString()}. Reconnect with image-model access."
        }
        return null
    }

    fun leastPrivilegeNotice(): String? {
        if (accountPermissions.orEmpty().isNotEmpty()) {
            return "Quest-only is verified, but this key also has account scopes (${accountPermissions!!.joinToString()}); NOUS image generation does not need account permissions."
        }
        if (allowedModels == null) {
            return "Quest-only is verified. For least privilege, restrict this key to the image category or the approved image models."
        }
        if ("image" !in allowedModels && allowedModels.size > 2) {
            return "Quest-only is verified, but this key has broader model access than NOUS needs."
        }
        return null
    }

    companion object {
        fun fromJson(json: JSONObject): PollinationsKeyPolicy {
            val permissions = json.optJSONObject("permissions")
            return PollinationsKeyPolicy(
                valid = json.optBoolean("valid", false),
                type = json.optString("type", ""),
                expiresAt = json.optString("expiresAt").takeUnless { it.isBlank() || it == "null" },
                expiresInSeconds = json.optLongOrNull("expiresIn"),
                allowedModels = permissions?.optStringSetOrNull("models"),
                accountPermissions = permissions?.optStringSetOrNull("account"),
                pollenBudgetUsd = json.optDoubleOrNull("pollenBudget"),
                questPollenOnly = json.optBoolean("questPollenOnly", false)
            )
        }
    }
}

object PollinationsKeyPolicyClient {
    private val client = OkHttpClient.Builder()
        .followRedirects(false)
        .followSslRedirects(false)
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(12, TimeUnit.SECONDS)
        .callTimeout(18, TimeUnit.SECONDS)
        .build()

    suspend fun inspect(secretKey: String): PollinationsKeyPolicy = withContext(Dispatchers.IO) {
        if (!secretKey.startsWith("sk_") || secretKey.any(Char::isWhitespace)) {
            throw IOException("Pollinations requires a user-authorized secret key beginning with sk_. Reconnect Pollinations in Settings.")
        }
        val request = Request.Builder()
            .url("https://gen.pollinations.ai/account/key")
            .header("Authorization", "Bearer $secretKey")
            .header("User-Agent", "NOUS-Android")
            .get()
            .build()
        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                val detail = response.body?.string()?.take(240).orEmpty()
                val hint = when (response.code) {
                    401 -> "Pollinations key is invalid or expired. Reconnect Pollinations in Settings."
                    403 -> "Pollinations denied key inspection. Reconnect with a standard secret key."
                    429 -> "Pollinations key verification is rate-limited. Wait and try again."
                    else -> "Pollinations key verification failed (HTTP ${response.code})."
                }
                throw IOException(if (detail.isBlank()) hint else "$hint $detail")
            }
            val body = response.body?.string().orEmpty()
            if (body.isBlank()) throw IOException("Pollinations returned an empty key-policy response.")
            PollinationsKeyPolicy.fromJson(JSONObject(body))
        }
    }
}

internal fun JSONObject.optStringSetOrNull(name: String): Set<String>? {
    if (isNull(name) || !has(name)) return null
    val array = optJSONArray(name) ?: return null
    return array.toStringSet()
}

internal fun JSONArray.toStringSet(): Set<String> =
    buildSet {
        for (index in 0 until length()) {
            val value = optString(index).trim()
            if (value.isNotEmpty() && value != "null") add(value)
        }
    }

internal fun JSONObject.optLongOrNull(name: String): Long? {
    if (!has(name) || isNull(name)) return null
    val value = opt(name)
    return when (value) {
        is Number -> value.toLong()
        is String -> value.toLongOrNull()
        else -> null
    }
}

internal fun JSONObject.optDoubleOrNull(name: String): Double? {
    if (!has(name) || isNull(name)) return null
    val value = opt(name)
    return when (value) {
        is Number -> value.toDouble()
        is String -> value.toDoubleOrNull()
        else -> null
    }
}
