package com.aetherai.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test
import java.net.InetAddress
import java.net.UnknownHostException

class McpSdkConnectorPolicyTest {
    private fun address(value: String): InetAddress = InetAddress.getByName(value)

    @Test
    fun builtInContext7AndPenpotEndpointsRemainPinned() {
        assertEquals(true, McpSdkConnectorPolicy.isAllowedEndpoint(
            McpSdkConnectorPolicy.CONTEXT7_ENDPOINT, "builtin_context7_mcp"
        ))
        assertEquals(true, McpSdkConnectorPolicy.isAllowedEndpoint(
            McpSdkConnectorPolicy.PENPOT_ENDPOINT, "builtin_penpot_mcp"
        ))
        assertEquals(false, McpSdkConnectorPolicy.isAllowedEndpoint(
            "https://attacker.example/mcp", "builtin_context7_mcp"
        ))
        assertEquals(false, McpSdkConnectorPolicy.isAllowedEndpoint(
            "http://mcp.context7.com/mcp", "builtin_context7_mcp"
        ))
        assertEquals(false, McpSdkConnectorPolicy.isAllowedEndpoint(
            "https://attacker.example/mcp", "builtin_penpot_mcp"
        ))
    }

    @Test
    fun mcpDnsAcceptsPublicAddressesAndReturnsTheSamePinnedObjects() {
        val publicAddress = address("8.8.8.8")
        val result = McpSdkConnectorPolicy.validateResolvedAddresses(
            "mcp.context7.com",
            "builtin_context7_mcp",
            listOf(publicAddress)
        )

        assertEquals(1, result.size)
        assertEquals(publicAddress, result.single())
    }

    @Test
    fun mcpDnsRejectsPrivateLoopbackAndMixedAnswerSets() {
        assertThrows(UnknownHostException::class.java) {
            McpSdkConnectorPolicy.validateResolvedAddresses(
                "mcp.context7.com", "builtin_context7_mcp", listOf(address("10.0.0.2"))
            )
        }
        assertThrows(UnknownHostException::class.java) {
            McpSdkConnectorPolicy.validateResolvedAddresses(
                "mcp.context7.com", "builtin_context7_mcp", listOf(address("127.0.0.1"))
            )
        }
        assertThrows(UnknownHostException::class.java) {
            McpSdkConnectorPolicy.validateResolvedAddresses(
                "mcp.context7.com", "builtin_context7_mcp",
                listOf(address("8.8.8.8"), address("192.168.1.20"))
            )
        }
    }

    @Test
    fun builtInConnectorCannotOptIntoPrivateIpLiteralException() {
        assertThrows(UnknownHostException::class.java) {
            McpSdkConnectorPolicy.validateResolvedAddresses(
                "192.168.1.10", "builtin_penpot_mcp", listOf(address("192.168.1.10"))
            )
        }
    }
}
