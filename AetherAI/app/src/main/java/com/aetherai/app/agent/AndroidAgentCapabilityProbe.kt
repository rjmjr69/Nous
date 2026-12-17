package com.aetherai.app.agent

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.app.role.RoleManager
import androidx.annotation.RequiresApi
import androidx.appfunctions.AppFunctionManager

data class AndroidAgentPlatformFacts(
    val sdkInt: Int,
    val appFunctionsApiAvailable: Boolean,
    val ownAppFunctionServiceDeclared: Boolean,
    val ownAppFunctionsRuntimeGateOpen: Boolean,
    val assistantRoleAvailable: Boolean,
    val assistantRoleHeld: Boolean,
    val executeAppFunctionsPermissionGranted: Boolean,
    val executeSystemAppFunctionsPermissionGranted: Boolean
)

data class AndroidAgentCapabilityStatus(
    val sdkInt: Int,
    val ownAppFunctionServiceAvailable: Boolean,
    val ownAppFunctionsRuntimeGateOpen: Boolean,
    val canInvokeOtherAppFunctions: Boolean,
    val canInvokeSystemAppFunctions: Boolean,
    val assistantRoleAvailable: Boolean,
    val assistantRoleHeld: Boolean,
    val executeAppFunctionsPermissionGranted: Boolean,
    val executeSystemAppFunctionsPermissionGranted: Boolean,
    val limitations: List<String>
)

/**
 * Diagnostics-only probe. It never requests permissions or the assistant role and never discovers
 * or invokes another application's functions. A default-assistant role is not treated as proof
 * that EXECUTE_APP_FUNCTIONS was granted.
 */
class AndroidAgentCapabilityProbe(
    private val readFacts: () -> AndroidAgentPlatformFacts
) {
    fun inspect(): AndroidAgentCapabilityStatus {
        val facts = readFacts()
        val apiAvailable = facts.sdkInt >= MIN_APP_FUNCTIONS_API &&
            facts.appFunctionsApiAvailable
        val ownServiceAvailable = apiAvailable && facts.ownAppFunctionServiceDeclared
        val ownFunctionsEnabled = ownServiceAvailable && facts.ownAppFunctionsRuntimeGateOpen
        val canInvokeOther = apiAvailable && (facts.executeAppFunctionsPermissionGranted || facts.executeSystemAppFunctionsPermissionGranted)
        val canInvokeSystem = apiAvailable && facts.executeSystemAppFunctionsPermissionGranted
        val limitations = buildList {
            if (!apiAvailable) add("Android AppFunctions API is not available on this device build.")
            if (apiAvailable && !facts.ownAppFunctionServiceDeclared) {
                add("NOUS AppFunctionService is not declared in the installed package.")
            }
            if (ownServiceAvailable && !facts.ownAppFunctionsRuntimeGateOpen) {
                add("NOUS AppFunctions are installed but disabled by owner policy or the current process authorization gate.")
            }
            if (!facts.assistantRoleAvailable) {
                add("The platform does not expose the assistant role to this app.")
            } else if (!facts.assistantRoleHeld) {
                add("NOUS is not the default assistant; requesting that role is optional and must never happen automatically.")
            }
            if (facts.assistantRoleHeld && !facts.executeAppFunctionsPermissionGranted && !facts.executeSystemAppFunctionsPermissionGranted) {
                add("The assistant role is held, but EXECUTE_APP_FUNCTIONS was not granted; cross-app AppFunctions invocation is unavailable.")
            } else if (apiAvailable && !facts.executeAppFunctionsPermissionGranted && !facts.executeSystemAppFunctionsPermissionGranted) {
                add("Cross-app AppFunctions invocation is unavailable; use approved MCP, A2A or official application APIs.")
            }
            if (canInvokeOther) {
                add("Permission is present, but each discovered function still requires a host adapter and owner authorization.")
            }
            if (facts.executeSystemAppFunctionsPermissionGranted) {
                add("System AppFunctions permission is present; system-function use still requires a separately reviewed host adapter.")
            }
        }
        return AndroidAgentCapabilityStatus(
            sdkInt = facts.sdkInt,
            ownAppFunctionServiceAvailable = ownServiceAvailable,
            ownAppFunctionsRuntimeGateOpen = ownFunctionsEnabled,
            canInvokeOtherAppFunctions = canInvokeOther,
            canInvokeSystemAppFunctions = canInvokeSystem,
            assistantRoleAvailable = facts.assistantRoleAvailable,
            assistantRoleHeld = facts.assistantRoleHeld,
            executeAppFunctionsPermissionGranted = facts.executeAppFunctionsPermissionGranted,
            executeSystemAppFunctionsPermissionGranted = facts.executeSystemAppFunctionsPermissionGranted,
            limitations = limitations
        )
    }

    companion object {
        const val MIN_APP_FUNCTIONS_API = 36
        const val EXECUTE_APP_FUNCTIONS_PERMISSION = "android.permission.EXECUTE_APP_FUNCTIONS"
        const val EXECUTE_SYSTEM_APP_FUNCTIONS_PERMISSION = "android.permission.EXECUTE_APP_FUNCTIONS_SYSTEM"
        const val NOUS_APP_FUNCTION_SERVICE =
            "com.aetherai.app.agent.NousAppFunctionService"

        fun forContext(context: Context): AndroidAgentCapabilityProbe {
            val appContext = context.applicationContext
            return AndroidAgentCapabilityProbe {
                val sdkInt = Build.VERSION.SDK_INT
                val (assistantAvailable, assistantHeld) =
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        runCatching { readAssistantRole(appContext) }.getOrDefault(false to false)
                    } else {
                        false to false
                    }
                // The AndroidX class may be packaged in a work profile where the platform
                // service is unavailable. Ask the manager for actual user/profile support.
                val apiAvailable = sdkInt >= MIN_APP_FUNCTIONS_API &&
                    runCatching { AppFunctionManager.getInstance(appContext) != null }.getOrDefault(false)
                val serviceDeclared = runCatching {
                    appContext.packageManager.getServiceInfo(
                        ComponentName(appContext, NOUS_APP_FUNCTION_SERVICE),
                        PackageManager.GET_META_DATA
                    )
                    true
                }.getOrDefault(false)
                AndroidAgentPlatformFacts(
                    sdkInt = sdkInt,
                    appFunctionsApiAvailable = apiAvailable,
                    ownAppFunctionServiceDeclared = serviceDeclared,
                    ownAppFunctionsRuntimeGateOpen = runCatching {
                        NousAppFunctionRuntimeBridge.isEnabled(appContext)
                    }.getOrDefault(false),
                    assistantRoleAvailable = assistantAvailable,
                    assistantRoleHeld = assistantHeld,
                    executeAppFunctionsPermissionGranted =
                        appContext.checkSelfPermission(EXECUTE_APP_FUNCTIONS_PERMISSION) == PackageManager.PERMISSION_GRANTED,
                    executeSystemAppFunctionsPermissionGranted =
                        appContext.checkSelfPermission(EXECUTE_SYSTEM_APP_FUNCTIONS_PERMISSION) == PackageManager.PERMISSION_GRANTED
                )
            }
        }

        @RequiresApi(Build.VERSION_CODES.Q)
        private fun readAssistantRole(context: Context): Pair<Boolean, Boolean> {
            val manager = context.getSystemService(RoleManager::class.java)
                ?: return false to false
            val available = manager.isRoleAvailable(RoleManager.ROLE_ASSISTANT)
            val held = available && manager.isRoleHeld(RoleManager.ROLE_ASSISTANT)
            return available to held
        }

    }
}
