package com.aetherai.app.agent

import com.aetherai.app.data.PhoneActionCommand

/**
 * Routes only narrow, read-only Android intent handoffs into the unified trusted executor.
 * Calls, messages, settings changes and accessibility actions remain on their existing guarded
 * confirmation paths until their own typed adapters and verification contracts are implemented.
 */
sealed interface AndroidPhoneIntentTask {
    data class MapsSearch(val query: String) : AndroidPhoneIntentTask
    data object ClockAlarms : AndroidPhoneIntentTask
}

object AndroidPhoneCommandCapabilityRouter {
    fun resolve(command: PhoneActionCommand): AndroidPhoneIntentTask? = when (command) {
        is PhoneActionCommand.OpenMaps -> AndroidPhoneIntentTask.MapsSearch(command.query)
        PhoneActionCommand.OpenClock -> AndroidPhoneIntentTask.ClockAlarms
        else -> null
    }
}
