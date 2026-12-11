package com.aetherai.app.data

import android.app.role.RoleManager
import android.content.Context
import android.content.Intent
import android.os.Build

enum class NousAssistantRoleStatus {
    UNSUPPORTED_ANDROID_VERSION,
    ROLE_UNAVAILABLE,
    AVAILABLE_NOT_SELECTED,
    SELECTED
}

/** Pure role-state mapping, kept separate so Android role behavior is testable. */
object NousAssistantRolePolicy {
    fun resolve(apiLevel: Int, roleAvailable: Boolean, roleHeld: Boolean): NousAssistantRoleStatus =
        when {
            apiLevel < 29 -> NousAssistantRoleStatus.UNSUPPORTED_ANDROID_VERSION
            !roleAvailable -> NousAssistantRoleStatus.ROLE_UNAVAILABLE
            roleHeld -> NousAssistantRoleStatus.SELECTED
            else -> NousAssistantRoleStatus.AVAILABLE_NOT_SELECTED
        }
}

/**
 * Optional integration with Android's default digital-assistant role.
 *
 * This uses the ACTION_ASSIST activity path only. It deliberately does not register
 * a VoiceInteractionService, hotword detector, microphone loop, or always-running
 * voice process. Android's role prompt is always shown to the owner.
 */
object NousAssistantRoleController {
    fun status(context: Context): NousAssistantRoleStatus {
        if (Build.VERSION.SDK_INT < 29) {
            return NousAssistantRolePolicy.resolve(Build.VERSION.SDK_INT, false, false)
        }
        val manager = context.getSystemService(RoleManager::class.java)
            ?: return NousAssistantRoleStatus.ROLE_UNAVAILABLE
        val available = manager.isRoleAvailable(RoleManager.ROLE_ASSISTANT)
        val held = available && manager.isRoleHeld(RoleManager.ROLE_ASSISTANT)
        return NousAssistantRolePolicy.resolve(Build.VERSION.SDK_INT, available, held)
    }

    fun createOwnerRequestIntent(context: Context): Intent? {
        if (Build.VERSION.SDK_INT < 29) return null
        val manager = context.getSystemService(RoleManager::class.java) ?: return null
        if (!manager.isRoleAvailable(RoleManager.ROLE_ASSISTANT)) return null
        return manager.createRequestRoleIntent(RoleManager.ROLE_ASSISTANT)
    }
}
