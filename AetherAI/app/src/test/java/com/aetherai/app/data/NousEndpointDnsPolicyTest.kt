package com.aetherai.app.data

import java.net.Inet6Address
import java.net.InetAddress
import java.net.UnknownHostException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class NousEndpointDnsPolicyTest {
    private fun address(value: String): InetAddress = InetAddress.getByName(value)

    @Test
    fun acceptsPublicIpv4AndGlobalIpv6Answers() {
        val answers = listOf(address("1.1.1.1"), address("2606:4700:4700::1111"))
        assertEquals(answers, NousEndpointDnsPolicy.validateResolvedAddresses("api.example.com", "openai", answers))
    }

    @Test
    fun rejectsPrivateDnsAnswerEvenForCustomHostname() {
        assertThrows(UnknownHostException::class.java) {
            NousEndpointDnsPolicy.validateResolvedAddresses("attacker.example", "custom", listOf(address("192.168.1.10")))
        }
    }

    @Test
    fun rejectsMixedPublicAndPrivateDnsAnswersAsAWhole() {
        assertThrows(UnknownHostException::class.java) {
            NousEndpointDnsPolicy.validateResolvedAddresses(
                "mixed.example",
                "custom",
                listOf(address("1.1.1.1"), address("10.0.0.8"))
            )
        }
    }

    @Test
    fun allowsExplicitCustomPrivateIpLiteralButNotForBuiltInProvider() {
        val local = address("192.168.1.20")
        assertEquals(listOf(local), NousEndpointDnsPolicy.validateResolvedAddresses("192.168.1.20", "custom", listOf(local)))
        assertThrows(UnknownHostException::class.java) {
            NousEndpointDnsPolicy.validateResolvedAddresses("192.168.1.20", "openai", listOf(local))
        }
    }

    @Test
    fun allowsLoopbackOnlyForExplicitCustomOrLocalDeviceLiteral() {
        val loopback = address("127.0.0.1")
        assertEquals(listOf(loopback), NousEndpointDnsPolicy.validateResolvedAddresses("127.0.0.1", "custom", listOf(loopback)))
        assertEquals(listOf(loopback), NousEndpointDnsPolicy.validateResolvedAddresses("127.0.0.1", "local_device", listOf(loopback)))
        assertThrows(UnknownHostException::class.java) {
            NousEndpointDnsPolicy.validateResolvedAddresses("localhost", "openai", listOf(loopback))
        }
    }

    @Test
    fun rejectsLinkLocalSharedAndDocumentationIpv4Ranges() {
        listOf("169.254.1.1", "100.64.0.1", "192.0.2.1", "192.88.99.1", "198.18.0.1", "198.51.100.1", "203.0.113.1", "224.0.0.1").forEach {
            assertThrows(UnknownHostException::class.java) {
                NousEndpointDnsPolicy.validateResolvedAddresses(it, "custom", listOf(address(it)))
            }
        }
    }

    @Test
    fun blocksUlaDnsAnswersButAllowsExplicitCustomUlaLiteral() {
        val ula = address("fd12:3456:789a::10")
        assertThrows(UnknownHostException::class.java) {
            NousEndpointDnsPolicy.validateResolvedAddresses("lan.example", "custom", listOf(ula))
        }
        assertEquals(listOf(ula), NousEndpointDnsPolicy.validateResolvedAddresses("fd12:3456:789a::10", "custom", listOf(ula)))
    }

    @Test
    fun rejectsIpv6DocumentationAndNonGlobalAnswers() {
        listOf("2001:db8::1", "2001:0::1", "2002::1", "3fff::1", "fe80::1", "ff02::1", "::").forEach {
            assertThrows(UnknownHostException::class.java) {
                NousEndpointDnsPolicy.validateResolvedAddresses(it, "custom", listOf(address(it)))
            }
        }
        assertTrue(NousEndpointDnsPolicy.isIpLiteral("[2001:4860:4860::8888]"))
        assertTrue(!NousEndpointDnsPolicy.isIpLiteral("lan.example"))
    }

    @Test
    fun allowsLocalhostOnlyWhenEveryAnswerIsLoopback() {
        val loopbacks = listOf(address("127.0.0.1"), address("::1"))
        assertEquals(loopbacks, NousEndpointDnsPolicy.validateResolvedAddresses("localhost", "custom", loopbacks))
        assertThrows(UnknownHostException::class.java) {
            NousEndpointDnsPolicy.validateResolvedAddresses("localhost", "custom", listOf(address("127.0.0.1"), address("1.1.1.1")))
        }
    }

    @Test
    fun rejectsEmptyResolution() {
        assertThrows(UnknownHostException::class.java) {
            NousEndpointDnsPolicy.validateResolvedAddresses("api.example.com", "openai", emptyList())
        }
    }

    @Test
    fun rejectsIpv4MappedLoopbackForNonCustomProvider() {
        val mapped = ByteArray(16).apply {
            this[10] = 0xff.toByte()
            this[11] = 0xff.toByte()
            this[12] = 127
            this[15] = 1
        }
        val mappedAddress = Inet6Address.getByAddress(null, mapped, -1)
        assertThrows(UnknownHostException::class.java) {
            NousEndpointDnsPolicy.validateResolvedAddresses("::ffff:127.0.0.1", "openai", listOf(mappedAddress))
        }
    }
}
