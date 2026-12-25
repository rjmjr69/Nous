package com.aetherai.app.data

import java.net.Inet4Address
import java.net.Inet6Address
import java.net.InetAddress
import java.net.UnknownHostException

/**
 * Rejects DNS answers that could route a provider request into a private or special-use
 * network. Explicit custom IP literals are the only opt-in for RFC1918/ULA-style local
 * endpoints; DNS hostnames are never allowed to resolve to private addresses.
 *
 * The returned InetAddress instances are the exact addresses OkHttp will connect to,
 * so the lookup result is pinned for that connection attempt. Call this for every lookup.
 */
object NousEndpointDnsPolicy {
    fun validateResolvedAddresses(
        hostname: String,
        providerId: String,
        addresses: List<InetAddress>
    ): List<InetAddress> {
        if (addresses.isEmpty()) throw UnknownHostException("Endpoint host resolved to no addresses.")
        val literal = isIpLiteral(hostname)
        val localProvider = providerId.equals("custom", ignoreCase = true) ||
            providerId.equals("local_device", ignoreCase = true)
        val localhostName = hostname.equals("localhost", ignoreCase = true)
        val allowPrivateLiteral = providerId.equals("custom", ignoreCase = true) && literal
        val allowLoopbackLiteral = localProvider && (literal || localhostName)
        if (localhostName && addresses.any { !it.isLoopbackAddress }) {
            throw UnknownHostException("The localhost name resolved to a non-loopback address.")
        }
        if (addresses.any { !isPermittedAddress(it, allowPrivateLiteral, allowLoopbackLiteral) }) {
            throw UnknownHostException("Endpoint host resolved to a private, reserved, or otherwise disallowed address.")
        }
        return addresses.toList()
    }

    internal fun isIpLiteral(rawHost: String): Boolean {
        val host = rawHost.trim().removePrefix("[").removeSuffix("]")
        if (host.isBlank() || '%' in host) return false
        val ipv4Parts = host.split('.')
        if (ipv4Parts.size == 4 && ipv4Parts.all { part ->
                part.isNotEmpty() && part.length <= 3 && part.all { it in '0'..'9' } &&
                    part.toIntOrNull()?.let { it in 0..255 } == true
            }) return true
        return host.contains(':') && host.all { it in '0'..'9' || it.lowercaseChar() in 'a'..'f' || it == ':' || it == '.' }
    }

    private fun isPermittedAddress(
        address: InetAddress,
        allowPrivateLiteral: Boolean,
        allowLoopbackLiteral: Boolean
    ): Boolean {
        if (address.isAnyLocalAddress || address.isMulticastAddress || address.isLinkLocalAddress) return false
        if (address.isLoopbackAddress) return allowLoopbackLiteral

        val bytes = address.address
        if (address is Inet4Address) {
            val a = bytes[0].toInt() and 0xff
            val b = bytes[1].toInt() and 0xff
            val c = bytes[2].toInt() and 0xff
            if (address.isSiteLocalAddress) return allowPrivateLiteral
            if (a == 0 || a >= 224) return false
            if (a == 100 && b in 64..127) return false // shared address space (100.64/10)
            if (a == 192 && b == 0 && c == 0) return false // IETF protocol assignments
            if (a == 192 && b == 0 && c == 2) return false // documentation
            if (a == 192 && b == 88 && c == 99) return false // deprecated 6to4 relay anycast
            if (a == 198 && b in 18..19) return false // benchmarking
            if (a == 198 && b == 51 && c == 100) return false // documentation
            if (a == 203 && b == 0 && c == 113) return false // documentation
            if (a == 255) return false
            return true
        }

        if (address is Inet6Address) {
            // IPv4-mapped IPv6 must receive the same checks as its embedded IPv4 address.
            if (bytes.size == 16 && bytes.sliceArray(0..9).all { it == 0.toByte() } &&
                bytes[10] == 0xff.toByte() && bytes[11] == 0xff.toByte()) {
                val mapped = InetAddress.getByAddress(bytes.copyOfRange(12, 16))
                return isPermittedAddress(mapped, allowPrivateLiteral, allowLoopbackLiteral)
            }
            // Explicit custom IPv6 literals may target a ULA (fc00::/7) on the owner's LAN.
            if ((bytes[0].toInt() and 0xfe) == 0xfc) return allowPrivateLiteral
            // Only global-unicast 2000::/3 is accepted for DNS hostnames. This excludes
            // link-local, site-local, multicast, unspecified and special-purpose ranges.
            if ((bytes[0].toInt() and 0xe0) != 0x20) return false
            val first = bytes[0].toInt() and 0xff
            val second = bytes[1].toInt() and 0xff
            val third = bytes[2].toInt() and 0xff
            val fourth = bytes[3].toInt() and 0xff
            // IETF protocol assignments (2001:0000::/23), benchmarking (2001:2::/48),
            // ORCHID (2001:10::/28), 6to4 (2002::/16), documentation (2001:db8::/32),
            // and the newer documentation block (3fff::/20) are not accepted.
            if (first == 0x20 && second == 0x01 && third <= 0x01) return false
            if (first == 0x20 && second == 0x01 && third == 0x00 && fourth == 0x02 &&
                bytes[4] == 0.toByte() && bytes[5] == 0.toByte()) return false
            if (first == 0x20 && second == 0x01 && third == 0x00 && (fourth and 0xf0) == 0x10) return false
            if (first == 0x20 && second == 0x02) return false
            if (first == 0x20 && second == 0x01 && third == 0x0d && fourth == 0xb8) return false
            if (first == 0x3f && second == 0xff && (third and 0xf0) == 0x00) return false
            return true
        }
        return false
    }
}
