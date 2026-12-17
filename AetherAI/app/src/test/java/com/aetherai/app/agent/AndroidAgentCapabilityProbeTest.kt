package com.aetherai.app.agent

import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28])
class AndroidAgentCapabilityProbeTest {
    private fun probe(
        sdk: Int = 36,
        api: Boolean = true,
        service: Boolean = true,
        roleAvailable: Boolean = true,
        roleHeld: Boolean = false,
        ownEnabled: Boolean = false,
        executeFunctions: Boolean = false,
        executeSystem: Boolean = false
    ) = AndroidAgentCapabilityProbe {
        AndroidAgentPlatformFacts(
            sdkInt = sdk,
            appFunctionsApiAvailable = api,
            ownAppFunctionServiceDeclared = service,
            ownAppFunctionsRuntimeGateOpen = ownEnabled,
            assistantRoleAvailable = roleAvailable,
            assistantRoleHeld = roleHeld,
            executeAppFunctionsPermissionGranted = executeFunctions,
            executeSystemAppFunctionsPermissionGranted = executeSystem
        )
    }

    @Test
    fun appCanExposeItsOwnFunctionsWithoutCrossAppExecutionPermission() {
        val status = probe(executeFunctions = false).inspect()

        assertTrue(status.ownAppFunctionServiceAvailable)
        assertFalse(status.ownAppFunctionsRuntimeGateOpen)
        assertFalse(status.canInvokeOtherAppFunctions)
    }

    @Test
    fun assistantRoleDoesNotImplyCrossAppAppFunctionsPermission() {
        val status = probe(roleHeld = true, executeFunctions = false).inspect()

        assertTrue(status.assistantRoleHeld)
        assertFalse(status.canInvokeOtherAppFunctions)
        assertTrue(status.limitations.any { it.contains("assistant role is held") })
    }

    @Test
    fun otherAppFunctionsRequireApiAndExplicitPlatformPermission() {
        assertFalse(probe(api = false, executeFunctions = true).inspect().canInvokeOtherAppFunctions)
        assertFalse(probe(executeFunctions = false).inspect().canInvokeOtherAppFunctions)
        assertTrue(probe(executeFunctions = true).inspect().canInvokeOtherAppFunctions)
    }

    @Test
    fun ownFunctionsRequireApiAndDeclaredService() {
        assertFalse(probe(api = false, service = true).inspect().ownAppFunctionServiceAvailable)
        assertFalse(probe(api = true, service = false).inspect().ownAppFunctionServiceAvailable)
        assertTrue(probe(api = true, service = true).inspect().ownAppFunctionServiceAvailable)
        assertTrue(probe(api = true, service = true, ownEnabled = true).inspect().ownAppFunctionsRuntimeGateOpen)
    }

    @Test
    fun systemFunctionPermissionAlsoAuthorizesCrossAppCallsOnSupportedBuilds() {
        val status = probe(executeFunctions = false, executeSystem = true).inspect()

        assertTrue(status.canInvokeOtherAppFunctions)
        assertTrue(status.canInvokeSystemAppFunctions)
        assertTrue(status.limitations.any { it.contains("System AppFunctions permission is present") })
    }

    @Test
    fun systemPermissionDoesNotReportCrossAppFunctionsUnavailableWhenAssistantRoleHeld() {
        val status = probe(roleHeld = true, executeFunctions = false, executeSystem = true).inspect()
        assertTrue(status.canInvokeOtherAppFunctions)
        assertTrue(status.limitations.none { it.contains("cross-app AppFunctions invocation is unavailable") })
    }

    @Test
    fun oldAndroidBuildFailsClosed() {
        val status = probe(sdk = 35, api = false, service = true, executeFunctions = true, executeSystem = true).inspect()

        assertFalse(status.ownAppFunctionServiceAvailable)
        assertFalse(status.canInvokeOtherAppFunctions)
        assertFalse(status.canInvokeSystemAppFunctions)
        assertTrue(status.limitations.any { it.contains("API is not available") })
    }

    @Test
    fun assistantRoleRequestIsOnlyDescribedAsOptional() {
        val status = probe(roleAvailable = true, roleHeld = false).inspect()

        assertTrue(status.limitations.any { it.contains("must never happen automatically") })
    }
    @Test
    fun contextProbeDoesNotResolveAssistantRoleManagerBelowApi29() {
        val context = RuntimeEnvironment.getApplication()
        val status = AndroidAgentCapabilityProbe.forContext(context).inspect()

        assertFalse(status.assistantRoleAvailable)
        assertFalse(status.assistantRoleHeld)
        assertFalse(status.canInvokeOtherAppFunctions)
    }

}
