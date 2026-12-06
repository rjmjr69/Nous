package com.aetherai.app.data

import android.content.Context
import android.speech.tts.TextToSpeech
import java.util.Locale

data class VoiceProfileSpec(
    val id: String,
    val label: String,
    val pitch: Float,
    val speechRate: Float,
    val localeTag: String = "en-US"
)

object NousAssistantPersona {
    private const val PREFS_NAME = "nous_assistant_persona"
    private const val KEY_NAME = "assistant_name"
    private const val KEY_VOICE_PROFILE = "voice_profile_id"
    private const val KEY_WAKE_WORD_ENABLED = "wake_word_enabled"
    private const val KEY_DIRECT_CALL_NO_CONFIRM = "direct_call_no_confirm"

    val voiceProfiles: List<VoiceProfileSpec> = listOf(
        VoiceProfileSpec("au_natural", "Australian (Default)", pitch = 1.00f, speechRate = 1.00f, localeTag = "en-AU"),
        VoiceProfileSpec("au_deep", "Australian Deep", pitch = 0.80f, speechRate = 0.96f, localeTag = "en-AU"),
        VoiceProfileSpec("deep_baritone", "US Deep Baritone", pitch = 0.78f, speechRate = 0.96f, localeTag = "en-US"),
        VoiceProfileSpec("natural_alto", "US Natural Alto", pitch = 1.00f, speechRate = 1.00f, localeTag = "en-US"),
        VoiceProfileSpec("bright_soprano", "US Bright Soprano", pitch = 1.24f, speechRate = 1.04f, localeTag = "en-US"),
        VoiceProfileSpec("calm_brisk", "UK Calm Brisk", pitch = 0.94f, speechRate = 1.08f, localeTag = "en-GB")
    )

    fun loadAssistantName(context: Context): String {
        val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_NAME, "NOUS")
            .orEmpty()
            .trim()
        return raw.ifBlank { "NOUS" }.take(32)
    }

    fun saveAssistantName(context: Context, name: String): String {
        val cleaned = name.trim().replace(Regex("\\s+"), " ").ifBlank { "NOUS" }.take(32)
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_NAME, cleaned)
            .apply()
        return cleaned
    }

    fun loadVoiceProfileId(context: Context, fallbackStyle: String = "natural"): String {
        val saved = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_VOICE_PROFILE, null)
        if (!saved.isNullOrBlank() && voiceProfiles.any { it.id == saved }) {
            return saved
        }
        return when (fallbackStyle.lowercase()) {
            "deep" -> "au_deep"
            "bright" -> "bright_soprano"
            else -> "au_natural"
        }
    }

    fun saveVoiceProfileId(context: Context, profileId: String) {
        val valid = if (voiceProfiles.any { it.id == profileId }) profileId else "au_natural"
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_VOICE_PROFILE, valid)
            .apply()
    }

    fun profileForId(profileId: String): VoiceProfileSpec {
        return voiceProfiles.firstOrNull { it.id == profileId } ?: voiceProfiles.first()
    }

    fun applyTtsVoiceProfile(tts: TextToSpeech, profile: VoiceProfileSpec) {
        val targetLocale = Locale.forLanguageTag(profile.localeTag)
        val langResult = runCatching { tts.setLanguage(targetLocale) }.getOrDefault(TextToSpeech.LANG_NOT_SUPPORTED)
        if (langResult == TextToSpeech.LANG_MISSING_DATA || langResult == TextToSpeech.LANG_NOT_SUPPORTED) {
            runCatching { tts.setLanguage(Locale.ENGLISH) }
        }
        runCatching {
            val matchingVoice = tts.voices?.firstOrNull { v ->
                !v.isNetworkConnectionRequired &&
                    v.locale != null &&
                    v.locale.language.equals(targetLocale.language, ignoreCase = true) &&
                    v.locale.country.equals(targetLocale.country, ignoreCase = true)
            } ?: tts.voices?.firstOrNull { v ->
                v.locale != null &&
                    v.locale.language.equals(targetLocale.language, ignoreCase = true) &&
                    v.locale.country.equals(targetLocale.country, ignoreCase = true)
            }
            if (matchingVoice != null) {
                tts.voice = matchingVoice
            }
        }
        tts.setPitch(profile.pitch)
        tts.setSpeechRate(profile.speechRate)
    }

    fun isWakeWordEnabled(context: Context): Boolean {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getBoolean(KEY_WAKE_WORD_ENABLED, true)
    }

    fun setWakeWordEnabled(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_WAKE_WORD_ENABLED, enabled)
            .apply()
    }

    fun isDirectCallWithoutConfirm(context: Context): Boolean {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getBoolean(KEY_DIRECT_CALL_NO_CONFIRM, false)
    }

    fun setDirectCallWithoutConfirm(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_DIRECT_CALL_NO_CONFIRM, enabled)
            .apply()
    }

    fun normalizeWakePhrase(utterance: String, assistantName: String): Pair<String, Boolean> {
        val trimmed = utterance.trim()
        if (trimmed.isBlank()) return "" to false
        val escapedName = Regex.escape(assistantName.trim().ifBlank { "NOUS" })
        val wakeRegex = Regex(
            "^(?:hey|hi|ok|okay|yo)?\\s*(?:$escapedName|nous)\\b[\\s,:;—\\-]*",
            RegexOption.IGNORE_CASE
        )
        val match = wakeRegex.find(trimmed) ?: return trimmed to false
        val remainder = trimmed.removeRange(match.range).trim()
        return if (remainder.isNotBlank()) remainder to true else trimmed to true
    }

    fun buildPersonaPromptRule(assistantName: String, voiceProfileLabel: String): String {
        return "Your name is $assistantName (voice profile: $voiceProfileLabel). Respond naturally when addressed as $assistantName."
    }
}
