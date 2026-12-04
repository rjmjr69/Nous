package com.aetherai.app.data

import android.content.SharedPreferences
import java.security.MessageDigest
import java.util.Locale

/**
 * Owner attestation that no OpenRouter BYOK key can apply to this NOUS API key.
 * The raw API key is never copied into this preference; only its SHA-256 fingerprint is stored.
 */
object OpenRouterByokConfirmation {
    private const val PREF_KEY = "openrouter_byok_confirmed_api_key_sha256"

    fun isConfirmed(prefs: SharedPreferences, apiKey: String): Boolean {
        val normalized = apiKey.trim()
        if (normalized.isBlank()) return false
        val stored = prefs.getString(PREF_KEY, null) ?: return false
        return MessageDigest.isEqual(
            stored.toByteArray(Charsets.UTF_8),
            fingerprint(normalized).toByteArray(Charsets.UTF_8)
        )
    }

    fun setConfirmed(prefs: SharedPreferences, apiKey: String, confirmed: Boolean) {
        val normalized = apiKey.trim()
        val editor = prefs.edit()
        if (confirmed && normalized.isNotBlank()) {
            editor.putString(PREF_KEY, fingerprint(normalized))
        } else {
            editor.remove(PREF_KEY)
        }
        editor.apply()
    }

    private fun fingerprint(apiKey: String): String =
        MessageDigest.getInstance("SHA-256")
            .digest(apiKey.toByteArray(Charsets.UTF_8))
            .joinToString("") { byte -> "%02x".format(Locale.ROOT, byte.toInt() and 0xff) }
}
