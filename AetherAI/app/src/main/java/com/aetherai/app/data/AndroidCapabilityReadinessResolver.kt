package com.aetherai.app.data

/**
 * Point-in-time Android access snapshot supplied by the host. This is descriptive state only;
 * it does not request permissions, open settings or grant owner authorization.
 */
data class AndroidCapabilityAccessSnapshot(
    val apiLevel: Int,
    val manifestPermissions: Set<String> = emptySet(),
    val grantedPermissions: Set<String> = emptySet(),
    val enabledSpecialAccess: Set<NousCapabilityId> = emptySet(),
    val enabledSystemBoundServices: Set<NousCapabilityId> = emptySet(),
    val selectedUriGrants: Set<NousCapabilityId> = emptySet()
)

enum class AndroidCapabilityReadinessState {
    READY,
    NEEDS_RUNTIME_PERMISSION,
    NEEDS_SPECIAL_SETTINGS_ACCESS,
    NEEDS_SYSTEM_BOUND_SERVICE,
    NEEDS_USER_SELECTION,
    MISSING_MANIFEST_DECLARATION,
    UNSUPPORTED_API
}

data class AndroidCapabilityReadiness(
    val capabilityId: NousCapabilityId,
    val state: AndroidCapabilityReadinessState,
    val missingManifestPermissions: List<String> = emptyList(),
    val missingRuntimePermissions: List<String> = emptyList(),
    val settingsAction: String? = null,
    val rationale: String,
    val requiresPerActionApproval: Boolean,
    val minimumApi: Int
)

/**
 * Separates Android prerequisite discovery from owner authorization and execution.
 * Callers may use this to render a just-in-time permission explanation. This resolver
 * never launches a permission dialog, opens Settings, or treats Android access as owner consent.
 */
object AndroidCapabilityReadinessResolver {
    fun resolve(
        capabilityId: NousCapabilityId,
        access: AndroidCapabilityAccessSnapshot
    ): AndroidCapabilityReadiness {
        val descriptor = NousCapabilityRegistry.find(capabilityId)
            ?: return AndroidCapabilityReadiness(
                capabilityId = capabilityId,
                state = AndroidCapabilityReadinessState.MISSING_MANIFEST_DECLARATION,
                rationale = "This capability is not registered.",
                requiresPerActionApproval = true,
                minimumApi = Int.MAX_VALUE
            )

        fun result(
            state: AndroidCapabilityReadinessState,
            missingManifest: List<String> = emptyList(),
            missingRuntime: List<String> = emptyList(),
            settingsAction: String? = null
        ) = AndroidCapabilityReadiness(
            capabilityId = capabilityId,
            state = state,
            missingManifestPermissions = missingManifest,
            missingRuntimePermissions = missingRuntime,
            settingsAction = settingsAction,
            rationale = descriptor.rationale,
            requiresPerActionApproval = descriptor.requiresPerActionApproval,
            minimumApi = descriptor.minimumApi
        )

        if (access.apiLevel < descriptor.minimumApi) {
            return result(AndroidCapabilityReadinessState.UNSUPPORTED_API)
        }

        val missingManifest = descriptor.androidPermissions
            .filterNot(access.manifestPermissions::contains)

        return when (descriptor.accessClass) {
            AndroidAccessClass.NORMAL_PERMISSION -> {
                if (missingManifest.isNotEmpty()) {
                    result(AndroidCapabilityReadinessState.MISSING_MANIFEST_DECLARATION, missingManifest = missingManifest)
                } else {
                    result(AndroidCapabilityReadinessState.READY)
                }
            }
            AndroidAccessClass.RUNTIME_PERMISSION -> {
                if (missingManifest.isNotEmpty()) {
                    result(AndroidCapabilityReadinessState.MISSING_MANIFEST_DECLARATION, missingManifest = missingManifest)
                } else {
                    val missingRuntime = descriptor.androidPermissions
                        .filterNot(access.grantedPermissions::contains)
                    if (missingRuntime.isNotEmpty()) {
                        result(AndroidCapabilityReadinessState.NEEDS_RUNTIME_PERMISSION, missingRuntime = missingRuntime)
                    } else {
                        result(AndroidCapabilityReadinessState.READY)
                    }
                }
            }
            AndroidAccessClass.SPECIAL_SETTINGS_ACCESS -> {
                if (capabilityId in access.enabledSpecialAccess) {
                    result(AndroidCapabilityReadinessState.READY)
                } else {
                    result(
                        AndroidCapabilityReadinessState.NEEDS_SPECIAL_SETTINGS_ACCESS,
                        settingsAction = descriptor.settingsAction
                    )
                }
            }
            AndroidAccessClass.SYSTEM_BOUND_SERVICE -> {
                if (capabilityId in access.enabledSystemBoundServices) {
                    result(AndroidCapabilityReadinessState.READY)
                } else {
                    result(AndroidCapabilityReadinessState.NEEDS_SYSTEM_BOUND_SERVICE)
                }
            }
            AndroidAccessClass.USER_SELECTED_URI_GRANT -> {
                if (capabilityId in access.selectedUriGrants) {
                    result(AndroidCapabilityReadinessState.READY)
                } else {
                    result(AndroidCapabilityReadinessState.NEEDS_USER_SELECTION)
                }
            }
        }
    }
}
