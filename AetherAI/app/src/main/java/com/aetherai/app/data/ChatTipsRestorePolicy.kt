package com.aetherai.app.data

/**
 * Chat Tips is published to the running UI only when the Settings category
 * was selected. The supplied value must be read from SharedPreferences after
 * every restore write has committed; it is the final value, including any
 * workspace-preference copy, and must not be written back by this policy.
 */
object ChatTipsRestorePolicy {
    fun restoredValue(
        settingsSelected: Boolean,
        committedPreferenceValue: Boolean
    ): Boolean? {
        if (!settingsSelected) return null
        return committedPreferenceValue
    }
}
