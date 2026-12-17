package com.aetherai.app.data

/**
 * Typed capability identifiers are NOUS policy keys, not Android permission names.
 * Model output may request a capability ID, but it cannot change its descriptor or grant.
 */
enum class NousCapabilityId {
    NETWORK_ACCESS,
    LOCATION_COARSE,
    LOCATION_FINE,
    CAMERA_CAPTURE,
    MICROPHONE_CAPTURE,
    CONTACTS_READ,
    PHONE_CALL,
    SMS_READ,
    SMS_RECEIVE,
    SMS_SEND,
    BLUETOOTH_CONNECT,
    LOCAL_NETWORK,
    NOTIFICATION_ACCESS,
    ACCESSIBILITY_AUTOMATION,
    USER_SELECTED_FILES,
    PACKAGE_INSTALL,
    SET_ALARM
}

enum class AndroidAccessClass {
    NORMAL_PERMISSION,
    RUNTIME_PERMISSION,
    SPECIAL_SETTINGS_ACCESS,
    SYSTEM_BOUND_SERVICE,
    USER_SELECTED_URI_GRANT
}

enum class CapabilitySensitivity { LOW, MODERATE, HIGH, VERY_HIGH }

data class NousCapabilityDescriptor(
    val id: NousCapabilityId,
    val title: String,
    val accessClass: AndroidAccessClass,
    val androidPermissions: List<String> = emptyList(),
    val settingsAction: String? = null,
    val sensitivity: CapabilitySensitivity,
    val requiresPerActionApproval: Boolean,
    val distributionReviewRequired: Boolean = false,
    val minimumApi: Int = 26,
    val rationale: String
)

/**
 * Registry entries describe only capabilities already present or intentionally planned.
 * This registry does not add manifest permissions or grant Android access.
 */
object NousCapabilityRegistry {
    val all: List<NousCapabilityDescriptor> = listOf(
        NousCapabilityDescriptor(
            NousCapabilityId.NETWORK_ACCESS, "Internet and provider access",
            AndroidAccessClass.NORMAL_PERMISSION, listOf("android.permission.INTERNET"),
            sensitivity = CapabilitySensitivity.MODERATE, requiresPerActionApproval = false,
            rationale = "Connect to a selected provider or user-requested network service."
        ),
        NousCapabilityDescriptor(
            NousCapabilityId.LOCATION_COARSE, "Approximate location",
            AndroidAccessClass.RUNTIME_PERMISSION,
            listOf("android.permission.ACCESS_COARSE_LOCATION"),
            sensitivity = CapabilitySensitivity.HIGH, requiresPerActionApproval = false,
            rationale = "Use approximate location for a task that needs nearby or regional context."
        ),
        NousCapabilityDescriptor(
            NousCapabilityId.LOCATION_FINE, "Precise location",
            AndroidAccessClass.RUNTIME_PERMISSION,
            listOf("android.permission.ACCESS_FINE_LOCATION"),
            sensitivity = CapabilitySensitivity.VERY_HIGH, requiresPerActionApproval = true,
            rationale = "Use precise device location only when the requested task requires it."
        ),
        NousCapabilityDescriptor(
            NousCapabilityId.CAMERA_CAPTURE, "Camera capture",
            AndroidAccessClass.RUNTIME_PERMISSION, listOf("android.permission.CAMERA"),
            sensitivity = CapabilitySensitivity.VERY_HIGH, requiresPerActionApproval = true,
            rationale = "Capture an image or video after the owner starts that task."
        ),
        NousCapabilityDescriptor(
            NousCapabilityId.MICROPHONE_CAPTURE, "Microphone capture",
            AndroidAccessClass.RUNTIME_PERMISSION, listOf("android.permission.RECORD_AUDIO"),
            sensitivity = CapabilitySensitivity.VERY_HIGH, requiresPerActionApproval = true,
            rationale = "Current voice recognition is delegated to the system recognizer; do not request RECORD_AUDIO until NOUS implements in-app audio capture."
        ),
        NousCapabilityDescriptor(
            NousCapabilityId.CONTACTS_READ, "Read contacts",
            AndroidAccessClass.RUNTIME_PERMISSION, listOf("android.permission.READ_CONTACTS"),
            sensitivity = CapabilitySensitivity.HIGH, requiresPerActionApproval = true,
            rationale = "Look up a contact when the requested task identifies a contact."
        ),
        NousCapabilityDescriptor(
            NousCapabilityId.PHONE_CALL, "Place phone calls",
            AndroidAccessClass.RUNTIME_PERMISSION, listOf("android.permission.CALL_PHONE"),
            sensitivity = CapabilitySensitivity.VERY_HIGH, requiresPerActionApproval = true,
            rationale = "Place a call only after reviewing the recipient and confirming the action."
        ),
        NousCapabilityDescriptor(
            NousCapabilityId.SMS_READ, "Read SMS messages",
            AndroidAccessClass.RUNTIME_PERMISSION, listOf("android.permission.READ_SMS"),
            sensitivity = CapabilitySensitivity.VERY_HIGH, requiresPerActionApproval = true,
            distributionReviewRequired = true,
            rationale = "Read the SMS inbox only while NOUS holds Android default Assistant role and the owner has granted READ_SMS; otherwise use Notification Access."
        ),
        NousCapabilityDescriptor(
            NousCapabilityId.SMS_RECEIVE, "Receive SMS events",
            AndroidAccessClass.RUNTIME_PERMISSION, listOf("android.permission.RECEIVE_SMS"),
            sensitivity = CapabilitySensitivity.VERY_HIGH, requiresPerActionApproval = true,
            distributionReviewRequired = true,
            rationale = "Reserved for a future SMS receiver. No SMS_RECEIVED receiver is currently implemented; do not declare or request this permission until a reviewed feature exists."
        ),
        NousCapabilityDescriptor(
            NousCapabilityId.SMS_SEND, "Send SMS messages",
            AndroidAccessClass.RUNTIME_PERMISSION, listOf("android.permission.SEND_SMS"),
            sensitivity = CapabilitySensitivity.VERY_HIGH, requiresPerActionApproval = true,
            distributionReviewRequired = true,
            rationale = "Current messaging uses the system ACTION_SENDTO composer or an owner-confirmed notification reply; no direct SEND_SMS permission is needed."
        ),
        NousCapabilityDescriptor(
            NousCapabilityId.BLUETOOTH_CONNECT, "Connect to Bluetooth devices",
            AndroidAccessClass.RUNTIME_PERMISSION, listOf("android.permission.BLUETOOTH_CONNECT"),
            sensitivity = CapabilitySensitivity.MODERATE, requiresPerActionApproval = true,
            minimumApi = 31,
            rationale = "Connect to a device the owner selected for the current task."
        ),
        NousCapabilityDescriptor(
            NousCapabilityId.LOCAL_NETWORK, "Access local network devices",
            AndroidAccessClass.RUNTIME_PERMISSION, listOf("android.permission.ACCESS_LOCAL_NETWORK"),
            sensitivity = CapabilitySensitivity.HIGH, requiresPerActionApproval = true,
            minimumApi = 37,
            rationale = "Connect to a local device or service selected by the owner."
        ),
        NousCapabilityDescriptor(
            NousCapabilityId.NOTIFICATION_ACCESS, "Read selected notifications",
            AndroidAccessClass.SPECIAL_SETTINGS_ACCESS,
            settingsAction = "android.settings.ACTION_NOTIFICATION_LISTENER_SETTINGS",
            sensitivity = CapabilitySensitivity.VERY_HIGH, requiresPerActionApproval = true,
            rationale = "Read only notification data needed for an owner-enabled feature."
        ),
        NousCapabilityDescriptor(
            NousCapabilityId.ACCESSIBILITY_AUTOMATION, "Assist with screen interaction",
            AndroidAccessClass.SPECIAL_SETTINGS_ACCESS,
            settingsAction = "android.settings.ACCESSIBILITY_SETTINGS",
            sensitivity = CapabilitySensitivity.VERY_HIGH, requiresPerActionApproval = true,
            rationale = "Inspect or interact with selected apps only while an owner-armed session is active."
        ),
        NousCapabilityDescriptor(
            NousCapabilityId.USER_SELECTED_FILES, "Open owner-selected files",
            AndroidAccessClass.USER_SELECTED_URI_GRANT,
            sensitivity = CapabilitySensitivity.MODERATE, requiresPerActionApproval = false,
            rationale = "Access only files or folders the owner selects through Android's picker."
        ),
        NousCapabilityDescriptor(
            NousCapabilityId.PACKAGE_INSTALL, "Install external packages",
            AndroidAccessClass.SPECIAL_SETTINGS_ACCESS,
            settingsAction = "android.settings.MANAGE_UNKNOWN_APP_SOURCES",
            sensitivity = CapabilitySensitivity.VERY_HIGH, requiresPerActionApproval = true,
            rationale = "Allow package installation only for a user-reviewed, explicit install task."
        ),
        NousCapabilityDescriptor(
            NousCapabilityId.SET_ALARM, "Create alarms",
            AndroidAccessClass.NORMAL_PERMISSION,
            listOf("com.android.alarm.permission.SET_ALARM"),
            sensitivity = CapabilitySensitivity.LOW, requiresPerActionApproval = false,
            rationale = "Current Clock integration only opens the alarm list. Add SET_ALARM only with a verified alarm-create handler."
        )
    )

    private val byId = all.associateBy { it.id }

    init {
        require(byId.size == all.size) { "NOUS capability IDs must be unique." }
        all.forEach { descriptor ->
            require(descriptor.title.isNotBlank())
            require(descriptor.rationale.isNotBlank())
            require(descriptor.minimumApi >= 1)
            require(descriptor.androidPermissions.distinct().size == descriptor.androidPermissions.size)
        }
    }

    fun find(id: NousCapabilityId): NousCapabilityDescriptor? = byId[id]
}

enum class OwnerCapabilityGrantMode {
    DENY,
    DENY_UNTIL,
    ALLOW_ONCE,
    ALLOW_UNTIL,
    ALLOW_PERSISTENT
}

data class OwnerCapabilityGrant(
    val mode: OwnerCapabilityGrantMode,
    val expiresAtMillis: Long = 0L,
    val boundTaskId: String? = null,
    val oneTimeConsumed: Boolean = false
)

data class CapabilityAuthorizationInput(
    val capabilityId: NousCapabilityId,
    val androidAccessGranted: Boolean,
    val ownerGrant: OwnerCapabilityGrant?,
    val taskId: String,
    val nowMillis: Long,
    val ownerApprovedForAction: Boolean = false
)

enum class CapabilityDenialReason {
    UNKNOWN_CAPABILITY,
    ANDROID_ACCESS_NOT_GRANTED,
    OWNER_POLICY_DEFAULT_DENY,
    OWNER_DENIED,
    OWNER_TEMPORARY_DENIAL_ACTIVE,
    OWNER_TEMPORARY_DENIAL_EXPIRED_DEFAULT_DENY,
    OWNER_GRANT_EXPIRED,
    OWNER_GRANT_BOUND_TO_DIFFERENT_TASK,
    OWNER_ONE_TIME_GRANT_ALREADY_CONSUMED,
    OWNER_ONE_TIME_GRANT_NOT_BOUND_TO_TASK,
    OWNER_ACTION_APPROVAL_REQUIRED
}

data class CapabilityAuthorizationDecision(
    val allowed: Boolean,
    val requiresAtomicOneTimeConsumption: Boolean = false,
    val denialReason: CapabilityDenialReason? = null
)

/**
 * Pure policy evaluator. It never requests Android permissions and never persists grants.
 * A caller must atomically consume an ALLOW_ONCE grant before any side effect; do not
 * treat this decision alone as permission to perform a consequential action.
 */
object NousCapabilityAuthorizationPolicy {
    fun evaluate(input: CapabilityAuthorizationInput): CapabilityAuthorizationDecision {
        val descriptor = NousCapabilityRegistry.find(input.capabilityId)
            ?: return denied(CapabilityDenialReason.UNKNOWN_CAPABILITY)

        if (descriptor.accessClass != AndroidAccessClass.NORMAL_PERMISSION &&
            !input.androidAccessGranted
        ) {
            return denied(CapabilityDenialReason.ANDROID_ACCESS_NOT_GRANTED)
        }

        val grant = input.ownerGrant
            ?: return denied(CapabilityDenialReason.OWNER_POLICY_DEFAULT_DENY)

        when (grant.mode) {
            OwnerCapabilityGrantMode.DENY ->
                return denied(CapabilityDenialReason.OWNER_DENIED)
            OwnerCapabilityGrantMode.DENY_UNTIL ->
                return if (input.nowMillis < grant.expiresAtMillis) {
                    denied(CapabilityDenialReason.OWNER_TEMPORARY_DENIAL_ACTIVE)
                } else {
                    denied(CapabilityDenialReason.OWNER_TEMPORARY_DENIAL_EXPIRED_DEFAULT_DENY)
                }
            OwnerCapabilityGrantMode.ALLOW_UNTIL ->
                if (input.nowMillis >= grant.expiresAtMillis) {
                    return denied(CapabilityDenialReason.OWNER_GRANT_EXPIRED)
                }
            else -> Unit
        }

        val validOneTimeTaskGrant = if (grant.mode == OwnerCapabilityGrantMode.ALLOW_ONCE) {
            when {
                grant.oneTimeConsumed ->
                    return denied(CapabilityDenialReason.OWNER_ONE_TIME_GRANT_ALREADY_CONSUMED)
                grant.boundTaskId.isNullOrBlank() ->
                    return denied(CapabilityDenialReason.OWNER_ONE_TIME_GRANT_NOT_BOUND_TO_TASK)
                grant.boundTaskId != input.taskId ->
                    return denied(CapabilityDenialReason.OWNER_GRANT_BOUND_TO_DIFFERENT_TASK)
                else -> true
            }
        } else false

        if (descriptor.requiresPerActionApproval &&
            !input.ownerApprovedForAction &&
            !validOneTimeTaskGrant
        ) {
            return denied(CapabilityDenialReason.OWNER_ACTION_APPROVAL_REQUIRED)
        }

        return when (grant.mode) {
            OwnerCapabilityGrantMode.DENY,
            OwnerCapabilityGrantMode.DENY_UNTIL -> error("Denials are handled above.")

            OwnerCapabilityGrantMode.ALLOW_ONCE -> CapabilityAuthorizationDecision(
                allowed = true,
                requiresAtomicOneTimeConsumption = true
            )

            OwnerCapabilityGrantMode.ALLOW_UNTIL,
            OwnerCapabilityGrantMode.ALLOW_PERSISTENT -> CapabilityAuthorizationDecision(allowed = true)
        }
    }

    private fun denied(reason: CapabilityDenialReason) =
        CapabilityAuthorizationDecision(allowed = false, denialReason = reason)
}
