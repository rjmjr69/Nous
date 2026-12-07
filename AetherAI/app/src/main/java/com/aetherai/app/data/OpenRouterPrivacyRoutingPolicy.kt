package com.aetherai.app.data

import android.content.SharedPreferences
import org.json.JSONObject

/**
 * Optional, owner-controlled OpenRouter privacy constraints.
 *
 * When enabled, requests send zdr=true and data_collection=deny. The request-level
 * ZDR flag follows the account/guardrail Safety Retention choice; it does not independently
 * force ZDR-only account policy. ZDR applies to inference routing, not external tools, and
 * OpenRouter documents limited CSAM/legal-preservation exceptions. This is not a compliance
 * guarantee or proof that account-level settings have been configured.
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
