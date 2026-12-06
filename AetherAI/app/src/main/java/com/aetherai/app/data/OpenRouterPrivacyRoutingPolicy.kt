package com.aetherai.app.data

import android.content.SharedPreferences
import org.json.JSONObject

/**
 * Optional, owner-controlled OpenRouter privacy constraints.
 *
 * When enabled, requests ask OpenRouter to select only Zero Data Retention endpoints and
 * providers that deny data collection. This is a routing request, not a legal compliance
 * guarantee; account-level privacy settings and provider terms still apply.
 */
object OpenRouterPrivacyRoutingPolicy {
    const val PREF_STRICT_PRIVACY = "openrouter_strict_provider_privacy"

    fun isEnabled(prefs: SharedPreferences): Boolean =
        prefs.getBoolean(PREF_STRICT_PRIVACY, false)

    fun setEnabled(prefs: SharedPreferences, enabled: Boolean): Boolean =
        prefs.edit().putBoolean(PREF_STRICT_PRIVACY, enabled).commit()

    /** Adds privacy constraints without weakening any existing routing or price restrictions. */
    fun apply(payload: JSONObject, enabled: Boolean): JSONObject {
        if (!enabled) return payload
        val provider = payload.optJSONObject("provider") ?: JSONObject()
        provider.put("zdr", true)
        provider.put("data_collection", "deny")
        payload.put("provider", provider)
        return payload
    }
}
