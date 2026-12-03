#!/usr/bin/env python3
"""Build216: fail-closed Free Only billing classification and DNS-pinned source previews."""
from __future__ import annotations

import sys
from pathlib import Path

if len(sys.argv) != 2:
    raise SystemExit("Usage: patch_build216.py <AetherAI project directory>")

root = Path(sys.argv[1]).resolve()
app = root / "app"
main = app / "src/main/java/com/aetherai/app/MainActivity.kt"
security = app / "src/main/java/com/aetherai/app/data/NousSecurityHardening.kt"
research = app / "src/main/java/com/aetherai/app/agent/ResearchSourceIntelligence.kt"
security_test = app / "src/test/java/com/aetherai/app/NousSecurityHardeningTest.kt"
research_test = app / "src/test/java/com/aetherai/app/agent/ResearchSourceIntelligenceTest.kt"
build176_test = app / "src/test/java/com/aetherai/app/Build176HardeningTest.kt"
router_test = app / "src/test/java/com/aetherai/app/RouterAndExportTest.kt"
gradle = app / "build.gradle.kts"

required = [main, security, research, security_test, research_test, build176_test, router_test, gradle]
missing = [str(p) for p in required if not p.is_file()]
if missing:
    raise SystemExit("Build216 expected files are missing:\n" + "\n".join(missing))

# A secondary Gemini route must use the same billing classifier as the primary route.
main_text = main.read_text(encoding="utf-8")
old_gemini = 'if (primarySpec.id == "gemini" && primaryModel != "gemini-3.5-flash-lite") add(ProviderRoute("gemini", "gemini-3.5-flash-lite", true, true))'
new_gemini = 'if (primarySpec.id == "gemini" && primaryModel != "gemini-3.5-flash-lite") add(ProviderRoute("gemini", "gemini-3.5-flash-lite", ProviderCatalog.isModelFreeTier("gemini", "gemini-3.5-flash-lite"), true))'
if old_gemini in main_text:
    main_text = main_text.replace(old_gemini, new_gemini, 1)
elif new_gemini not in main_text:
    raise SystemExit("Build216 could not find the secondary Gemini fallback route.")
main.write_text(main_text, encoding="utf-8")

# Model names do not prove the billing plan of the account/key that owns them.
security_text = security.read_text(encoding="utf-8")
needle = 'if (spec.id == "openrouter") return OpenRouterModelCatalog.tierFor(cleanModel)'
addition = '''if (spec.id == "openrouter") return OpenRouterModelCatalog.tierFor(cleanModel)
        // These API providers have account-level billing modes or usage balances.
        // Static model presets cannot prove that this exact API key is on a free plan.
        // Fail closed until an account-level free-tier verification is implemented.
        if (spec.id in setOf("gemini", "mistral", "groq", "cerebras", "pollinations")) {
            return ModelBillingTier.UNKNOWN
        }'''
addition_count = security_text.count(addition)
if addition_count == 0:
    if needle not in security_text:
        raise SystemExit("Build216 could not find the provider billing classification anchor.")
    security_text = security_text.replace(needle, addition, 1)
elif addition_count > 1:
    first = security_text.find(addition)
    tail = security_text[first + len(addition):].replace(addition, "")
    security_text = security_text[:first + len(addition)] + tail
security.write_text(security_text, encoding="utf-8")

# Pin the validated DNS answer to the actual OkHttp connection for each redirect hop.
research_text = research.read_text(encoding="utf-8")
if "internal fun pinnedDns(" not in research_text:
    research_text = research_text.replace(
        "import okhttp3.OkHttpClient\n",
        "import okhttp3.Dns\nimport okhttp3.OkHttpClient\n",
        1
    )
    research_text = research_text.replace(
        "import java.net.URI\n",
        "import java.net.Proxy\nimport java.net.URI\nimport java.net.UnknownHostException\n",
        1
    )
    research_text = research_text.replace(
        ".readTimeout(12, TimeUnit.SECONDS)\n",
        ".readTimeout(12, TimeUnit.SECONDS)\n        .callTimeout(20, TimeUnit.SECONDS)\n",
        1
    )

    start = research_text.index("    /** Reject local/private destinations before every request, including each redirect hop. */")
    end = research_text.index("    suspend fun retrieve(", start)
    replacement = '''    /** A validated URL and the exact DNS answers that the connection must use. */
    internal data class SafeFetchTarget(
        val uri: URI,
        val host: String,
        val addresses: List<InetAddress>
    )

    /** Resolve once, reject every non-public answer, and retain those exact addresses for connect(). */
    internal fun resolveSafeFetchTarget(rawUrl: String): SafeFetchTarget? {
        val uri = runCatching { URI(rawUrl.trim()) }.getOrNull() ?: return null
        val scheme = uri.scheme?.lowercase()
        val host = uri.host?.removePrefix("[")?.removeSuffix("]")?.lowercase()?.trimEnd('.') ?: return null
        if (scheme !in setOf("http", "https") || uri.userInfo != null) return null
        if (uri.port != -1 && uri.port !in setOf(80, 443)) return null
        if (host == "localhost" || host.endsWith(".localhost") || host.endsWith(".local") || host.endsWith(".internal")) return null
        val addresses = runCatching { InetAddress.getAllByName(host).toList() }.getOrNull() ?: return null
        if (addresses.isEmpty() || addresses.any(::isPrivateAddress)) return null
        return SafeFetchTarget(uri, host, addresses)
    }

    fun isSafeFetchTarget(rawUrl: String): Boolean = resolveSafeFetchTarget(rawUrl) != null

    /** OkHttp still uses the URL hostname for Host, TLS SNI and certificate verification. */
    internal fun pinnedDns(expectedHost: String, addresses: List<InetAddress>): Dns {
        require(expectedHost.isNotBlank() && addresses.isNotEmpty())
        val normalizedHost = expectedHost.lowercase().trimEnd('.')
        val pinned = addresses.map { InetAddress.getByAddress(normalizedHost, it.address) }
        return object : Dns {
            override fun lookup(hostname: String): List<InetAddress> {
                if (!hostname.equals(normalizedHost, ignoreCase = true)) {
                    throw UnknownHostException("Unexpected hostname requested by pinned source-preview client.")
                }
                return pinned
            }
        }
    }

    private fun isPrivateAddress(address: InetAddress): Boolean {
        if (address.isAnyLocalAddress || address.isLoopbackAddress || address.isLinkLocalAddress ||
            address.isSiteLocalAddress || address.isMulticastAddress) return true
        val bytes = address.address
        if (bytes.size == 16) {
            val first = bytes[0].toInt() and 0xff
            val second = bytes[1].toInt() and 0xff
            val third = bytes[2].toInt() and 0xff
            val fourth = bytes[3].toInt() and 0xff
            // Permit only global-unicast 2000::/3; exclude documentation, transition and special-use ranges.
            if ((first and 0xe0) != 0x20) return true
            if (first == 0x20 && second == 0x01 && third == 0x0d && fourth == 0xb8) return true
            // Explicitly reject IANA special-purpose prefixes called out in review.
            // 2001:2::/48 is benchmarking space; 2001:20::/28 is ORCHIDv2.
            if (first == 0x20 && second == 0x01 && third == 0x00 && fourth == 0x02) return true
            if (first == 0x20 && second == 0x01 && third == 0x00 && (fourth and 0xf0) == 0x20) return true
            // IANA AS112 direct-delegation service: 2620:4f:8000::/48.
            if (bytes[0] == 0x26.toByte() && bytes[1] == 0x20.toByte() &&
                bytes[2] == 0x00.toByte() && bytes[3] == 0x4f.toByte() &&
                bytes[4] == 0x80.toByte() && bytes[5] == 0x00.toByte()) return true
            // Reject the full 2001::/23 IETF protocol-assignment block by default.
            if (first == 0x20 && second == 0x01 && third <= 0x01) return true
            if (first == 0x20 && second == 0x02) return true
            if (first == 0x3f && second == 0xff && (third and 0xf0) == 0x00) return true
        }
        if (bytes.size == 4) {
            val a = bytes[0].toInt() and 0xff
            val b = bytes[1].toInt() and 0xff
            val c = bytes[2].toInt() and 0xff
            if (a == 0 || a == 10 || a == 127 || a >= 224) return true
            if (a == 100 && b in 64..127) return true
            if (a == 169 && b == 254) return true
            if (a == 172 && b in 16..31) return true
            if (a == 192 && (b == 0 || b == 168)) return true
            if (a == 192 && b == 88 && c == 99) return true
            if (a == 198 && b in 18..19) return true
            if (a == 198 && b == 51 && c == 100) return true
            if (a == 203 && b == 0 && c == 113) return true
        }
        return false
    }

'''
    research_text = research_text[:start] + replacement + research_text[end:]

old_current = "            var currentUrl = rawUrl.trim()\n            repeat(MAX_REDIRECTS + 1) { redirectCount ->"
new_current = "            var currentUrl = rawUrl.trim()\n            val deadlineNanos = System.nanoTime() + TimeUnit.SECONDS.toNanos(20)\n            repeat(MAX_REDIRECTS + 1) { redirectCount ->\n                if (deadlineNanos - System.nanoTime() <= 0L) return@withContext null"
if old_current in research_text:
    research_text = research_text.replace(old_current, new_current, 1)
elif new_current not in research_text:
    raise SystemExit("Build216 could not find the source-preview loop deadline anchor.")

old_guard = "                if (!isSafeFetchTarget(currentUrl)) return@withContext null"
new_guard = "                val target = resolveSafeFetchTarget(currentUrl) ?: return@withContext null\n                val remainingNanos = deadlineNanos - System.nanoTime()\n                if (remainingNanos <= 0L) return@withContext null"
if old_guard in research_text:
    research_text = research_text.replace(old_guard, new_guard, 1)
elif new_guard not in research_text:
    raise SystemExit("Build216 could not find the source-preview destination guard.")
old_call = "                    client.newCall(request).execute().use { response ->"
new_call = '''                    client.newBuilder()
                        .callTimeout(remainingNanos, TimeUnit.NANOSECONDS)
                        .proxy(Proxy.NO_PROXY)
                        .dns(pinnedDns(target.host, target.addresses))
                        .build()
                        .newCall(request).execute().use { response ->'''
if old_call in research_text:
    research_text = research_text.replace(old_call, new_call, 1)
elif new_call not in research_text:
    raise SystemExit("Build216 could not find the source-preview HTTP call.")
research.write_text(research_text, encoding="utf-8")

# Update regression expectations: model-level flags are not account-level proof.
test_text = security_test.read_text(encoding="utf-8")
old_expectation = 'assertEquals(ModelBillingTier.FREE, NousSecurityHardening.classifyModelBillingTier("gemini", "gemini-3.5-flash"))'
new_expectation = '''assertEquals(ModelBillingTier.UNKNOWN, NousSecurityHardening.classifyModelBillingTier("gemini", "gemini-3.5-flash"))
        assertFalse(NousSecurityHardening.isAllowedInFreeOnlyMode("gemini", "gemini-3.5-flash"))
        listOf("mistral", "groq", "cerebras", "pollinations").forEach { provider ->
            assertEquals(ModelBillingTier.UNKNOWN, NousSecurityHardening.classifyModelBillingTier(provider, "default-model"))
            assertFalse(NousSecurityHardening.isAllowedInFreeOnlyMode(provider, "default-model"))
        }
        assertEquals(ModelBillingTier.FREE, NousSecurityHardening.classifyModelBillingTier("local_device", "auto-local"))'''
if old_expectation in test_text:
    test_text = test_text.replace(old_expectation, new_expectation, 1)
elif new_expectation not in test_text:
    raise SystemExit("Build216 could not find the old Gemini billing-tier test expectation.")
security_test.write_text(test_text, encoding="utf-8")

# Free Only deliberately blocks providers whose exact API-key billing tier is unknown.
build176_text = build176_test.read_text(encoding="utf-8")
old_pollinations_expectation = 'assertTrue(ProviderCatalog.isModelFreeTier("pollinations", "openai"))'
new_pollinations_expectation = 'assertFalse(ProviderCatalog.isModelFreeTier("pollinations", "openai"))'
if old_pollinations_expectation in build176_text:
    build176_text = build176_text.replace(old_pollinations_expectation, new_pollinations_expectation, 1)
elif new_pollinations_expectation not in build176_text:
    raise SystemExit("Build216 could not find the Pollinations Free Only test expectation.")
build176_test.write_text(build176_text, encoding="utf-8")

router_text = router_test.read_text(encoding="utf-8")
old_gemini_expectation = 'assertTrue(ProviderCatalog.isModelFreeTier("gemini", "gemini-3.5-flash"))'
new_gemini_expectation = 'assertFalse(ProviderCatalog.isModelFreeTier("gemini", "gemini-3.5-flash"))'
if old_gemini_expectation in router_text:
    router_text = router_text.replace(old_gemini_expectation, new_gemini_expectation, 1)
elif new_gemini_expectation not in router_text:
    raise SystemExit("Build216 could not find the Gemini Free Only catalog test expectation.")
router_test.write_text(router_text, encoding="utf-8")

research_test_text = research_test.read_text(encoding="utf-8")
if "pinnedDnsReturnsOnlyPreviouslyValidatedAddresses" not in research_test_text:
    research_test_text = research_test_text.replace(
        "import org.junit.Assert.assertFalse\n",
        "import java.net.InetAddress\nimport java.net.UnknownHostException\nimport org.junit.Assert.assertEquals\nimport org.junit.Assert.assertFalse\nimport org.junit.Assert.fail\n",
        1
    )
    if not research_test_text.rstrip().endswith("}"):
        raise SystemExit("Build216 could not locate the research test class terminator.")
    test_method = '''
    @Test fun pinnedDnsReturnsOnlyPreviouslyValidatedAddresses() {
        val address = InetAddress.getByAddress("example.com", byteArrayOf(93.toByte(), 184.toByte(), 216.toByte(), 34.toByte()))
        val dns = ResearchSourceIntelligence.pinnedDns("example.com", listOf(address))
        assertEquals(listOf(address), dns.lookup("example.com"))
        try {
            dns.lookup("other.example")
            fail("Pinned DNS must reject an unexpected hostname.")
        } catch (_: UnknownHostException) {
            // Expected: a request may only resolve to the hostname validated for this hop.
        }
    }
'''
    class_end = research_test_text.rfind("\n}")
    if class_end < 0:
        raise SystemExit("Build216 could not find the research test class terminator.")
    research_test_text = research_test_text[:class_end] + "\n" + test_method + research_test_text[class_end:]

if "fetchPolicyRejectsIanaIpv6SpecialPurposeRanges" not in research_test_text:
    if "import org.junit.Assert.assertNotNull" not in research_test_text:
        research_test_text = research_test_text.replace(
            "import org.junit.Assert.assertFalse\n",
            "import org.junit.Assert.assertFalse\nimport org.junit.Assert.assertNotNull\n",
            1
        )
    test_methods = '''
    @Test fun fetchPolicyRejectsIanaIpv6SpecialPurposeRanges() {
        assertFalse(ResearchSourceIntelligence.isSafeFetchTarget("https://[2001:2::1]/"))
        assertFalse(ResearchSourceIntelligence.isSafeFetchTarget("https://[2001:20::1]/"))
        assertFalse(ResearchSourceIntelligence.isSafeFetchTarget("https://[2620:4f:8000::1]/"))
    }

    @Test fun ipv6LiteralHostIsNormalizedBeforePinnedDns() {
        val target = ResearchSourceIntelligence.resolveSafeFetchTarget("https://[2606:4700:4700::1111]/")
        assertNotNull(target)
        val resolved = target!!
        assertEquals("2606:4700:4700::1111", resolved.host)
        assertEquals(
            resolved.addresses,
            ResearchSourceIntelligence.pinnedDns(resolved.host, resolved.addresses).lookup(resolved.host)
        )
    }
'''
    class_end = research_test_text.rfind("\n}")
    if class_end < 0:
        raise SystemExit("Build216 could not find the research test class terminator for IPv6 regression tests.")
    research_test_text = research_test_text[:class_end] + "\n" + test_methods + research_test_text[class_end:]

research_test.write_text(research_test_text, encoding="utf-8")

gradle_text = gradle.read_text(encoding="utf-8")
gradle_text = gradle_text.replace('versionName = "1.10.169"', 'versionName = "1.10.170"', 1)
gradle_text = gradle_text.replace("versionCode = 215", "versionCode = 216", 1)
if 'versionName = "1.10.170"' not in gradle_text or "versionCode = 216" not in gradle_text:
    raise SystemExit("Build216 version metadata could not be updated.")
gradle.write_text(gradle_text, encoding="utf-8")

print("Build216: fail-closed API account billing classification, secondary Gemini route correction, DNS-pinned source previews, and regression tests applied.")
