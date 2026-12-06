package com.aetherai.app.data

import android.content.SharedPreferences
import java.security.MessageDigest
import java.util.Locale

/**
 * Short-lived owner attestation that no OpenRouter BYOK key can apply to this NOUS API key.
 * The raw API key is never copied into preferences; only its SHA-256 fingerprint is stored.
 *
 * This is an owner attestation, not remote proof of workspace configuration. It expires quickly
 * because NOUS cannot inspect every workspace BYOK credential using an ordinary inference key.
 */
object OpenRouterByokConfirmation {
    private const val PREF_KEY = "openrouter_byok_confirmed_api_key_sha256"
    private const val PREF_CONFIRMED_AT = "openrouter_byok_confirmed_at_epoch_ms"
    const val MAX_AGE_MILLIS = 15L * 60L * 1000L

    fun isConfirmed(
        prefs: SharedPreferences,
        apiKey: String,
        nowMillis: Long = System.currentTimeMillis()
    ): Boolean {
        val normalized = apiKey.trim()
        if (normalized.isBlank() || nowMillis <= 0L) return false
        val stored = prefs.getString(PREF_KEY, null) ?: return false
        val confirmedAt = prefs.getLong(PREF_CONFIRMED_AT, 0L)
        val age = nowMillis - confirmedAt
        if (confirmedAt <= 0L || age < 0L || age > MAX_AGE_MILLIS) {
            clear(prefs)
            return false
        }
        val matches = MessageDigest.isEqual(
            stored.toByteArray(Charsets.UTF_8),
            fingerprint(normalized).toByteArray(Charsets.UTF_8)
        )
        if (!matches) clear(prefs)
        return matches
    }

    fun setConfirmed(
        prefs: SharedPreferences,
        apiKey: String,
        confirmed: Boolean,
        nowMillis: Long = System.currentTimeMillis()
    ) {
        val normalized = apiKey.trim()
        val editor = prefs.edit()
        if (confirmed && normalized.isNotBlank() && nowMillis > 0L) {
            editor.putString(PREF_KEY, fingerprint(normalized))
            editor.putLong(PREF_CONFIRMED_AT, nowMillis)
        } else {
            editor.remove(PREF_KEY)
            editor.remove(PREF_CONFIRMED_AT)
        }
        editor.commit()
    }

    private fun clear(prefs: SharedPreferences) {
        prefs.edit().remove(PREF_KEY).remove(PREF_CONFIRMED_AT).commit()
    }

    private fun fingerprint(apiKey: String): String =
        MessageDigest.getInstance("SHA-256")
            .digest(apiKey.toByteArray(Charsets.UTF_8))
            .joinToString("") { byte -> "%02x".format(Locale.ROOT, byte.toInt() and 0xff) }
}
