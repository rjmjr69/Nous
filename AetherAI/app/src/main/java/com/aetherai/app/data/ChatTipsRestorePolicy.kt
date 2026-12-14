package com.aetherai.app.data

/**
 * Chat Tips is published to the running UI only when the Settings category
 * was selected. Workspace preference files are applied after top-level
 * settings, so callers pass the final raw SharedPreferences value after all
 * restore writes. Invalid or missing values normalize to the safe default
 * (disabled) before the restore transaction is committed.
 */
object ChatTipsRestorePolicy {
    fun restoredValue(
        settingsSelected: Boolean,
        committedPreferenceValue: Any?
    ): Boolean? {
        if (!settingsSelected) return null
        return committedPreferenceValue as? Boolean ?: false
    }

    /** Export must tolerate absent or malformed legacy preference values. */
    fun exportValue(preferenceValue: Any?): Boolean =
        preferenceValue as? Boolean ?: false
}
