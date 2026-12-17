package com.aetherai.app.data

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import androidx.core.content.ContextCompat

/**
 * Reads Android prerequisites on demand. It never opens Settings, requests permissions,
 * or creates NOUS owner grants. The result is a point-in-time readiness snapshot only.
 */
object AndroidCapabilityAccessSnapshotProvider {
    internal const val ENABLED_NOTIFICATION_LISTENERS_SETTING = "enabled_notification_listeners"
    fun snapshot(context: Context): AndroidCapabilityAccessSnapshot {
        val apiLevel = Build.VERSION.SDK_INT
        val packageInfo = runCatching {
            @Suppress("DEPRECATION")
            context.packageManager.getPackageInfo(context.packageName, PackageManager.GET_PERMISSIONS)
        }.getOrNull()
        val manifestPermissions = packageInfo?.requestedPermissions?.toSet().orEmpty()
        val grantedPermissions = manifestPermissions.filterTo(linkedSetOf()) { permission ->
            ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED
        }

        val enabledSpecialAccess = buildSet {
            if (apiLevel >= Build.VERSION_CODES.O && runCatching {
                    context.packageManager.canRequestPackageInstalls()
                }.getOrDefault(false)
            ) {
                add(NousCapabilityId.PACKAGE_INSTALL)
            }

            val notificationListeners = runCatching {
                Settings.Secure.getString(
                    context.contentResolver,
                    ENABLED_NOTIFICATION_LISTENERS_SETTING
                )
            }.getOrNull()
            if (containsEnabledComponent(
                    notificationListeners,
                    context.packageName,
                    "com.aetherai.app.data.TextNotificationListenerService"
                )
            ) {
                add(NousCapabilityId.NOTIFICATION_ACCESS)
            }

            val accessibilityEnabled = runCatching {
                Settings.Secure.getInt(
                    context.contentResolver,
                    Settings.Secure.ACCESSIBILITY_ENABLED,
                    0
                ) == 1
            }.getOrDefault(false)
            val accessibilityServices = runCatching {
                Settings.Secure.getString(
                    context.contentResolver,
                    Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
                )
            }.getOrNull()
            if (accessibilityEnabled && containsEnabledComponent(
                    accessibilityServices,
                    context.packageName,
                    "com.aetherai.app.data.NousAccessibilityControlService"
                )
            ) {
                add(NousCapabilityId.ACCESSIBILITY_AUTOMATION)
            }
        }

        val selectedUriGrants = if (runCatching {
                context.contentResolver.persistedUriPermissions.any {
                    it.isReadPermission || it.isWritePermission
                }
            }.getOrDefault(false)
        ) {
            setOf(NousCapabilityId.USER_SELECTED_FILES)
        } else {
            emptySet()
        }

        return AndroidCapabilityAccessSnapshot(
            apiLevel = apiLevel,
            manifestPermissions = manifestPermissions,
            grantedPermissions = grantedPermissions,
            enabledSpecialAccess = enabledSpecialAccess,
            selectedUriGrants = selectedUriGrants
        )
    }

    /** Supports flattened full and relative ComponentName class names. */
    internal fun containsEnabledComponent(
        settingValue: String?,
        packageName: String,
        className: String
    ): Boolean {
        if (settingValue.isNullOrBlank()) return false
        return settingValue.split(':').any { flattened ->
            val separator = flattened.indexOf('/')
            if (separator <= 0 || separator == flattened.lastIndex) {
                false
            } else {
                val ownerPackage = flattened.substring(0, separator)
                val rawClass = flattened.substring(separator + 1)
                val resolvedClass = if (rawClass.startsWith(".")) ownerPackage + rawClass else rawClass
                ownerPackage == packageName && resolvedClass == className
            }
        }
    }
}
