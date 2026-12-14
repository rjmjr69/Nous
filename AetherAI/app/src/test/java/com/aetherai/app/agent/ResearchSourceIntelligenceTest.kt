package com.aetherai.app.agent

import com.aetherai.app.data.WebSearchHelper
import java.net.InetAddress
import java.net.UnknownHostException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.fail
import org.junit.Assert.assertTrue
import org.junit.Test

class ResearchSourceIntelligenceTest {
    @Test fun fetchPolicyRejectsLocalAndPrivateDestinations() {
        assertFalse(ResearchSourceIntelligence.isSafeFetchTarget("http://127.0.0.1/admin"))
        assertFalse(ResearchSourceIntelligence.isSafeFetchTarget("http://192.168.1.10/"))
        assertFalse(ResearchSourceIntelligence.isSafeFetchTarget("http://10.0.0.1/"))
        assertFalse(ResearchSourceIntelligence.isSafeFetchTarget("http://localhost/"))
        assertFalse(ResearchSourceIntelligence.isSafeFetchTarget("http://router.local/"))
    }

    @Test fun fetchPolicyRejectsPublicHttpBeforeAnyConnection() {
        assertFalse(ResearchSourceIntelligence.isSafeFetchTarget("http://example.com/public-page"))
    }

    @Test fun fetchPolicyRejectsCredentialsUnsupportedPortsAndNonWebSchemes() {
        assertFalse(ResearchSourceIntelligence.isSafeFetchTarget("https://user:pass@example.com/"))
        assertFalse(ResearchSourceIntelligence.isSafeFetchTarget("https://example.com:8443/"))
        assertFalse(ResearchSourceIntelligence.isSafeFetchTarget("https://example.com:80/"))
        assertFalse(ResearchSourceIntelligence.isSafeFetchTarget("file:///etc/passwd"))
        assertFalse(ResearchSourceIntelligence.isSafeFetchTarget("javascript:alert(1)"))
    }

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

    @Test fun htmlConversionPreservesReadableTextAndRemovesActiveContent() {
        val readable = WebSearchHelper.htmlToReadableText(
            "İ<p>before</p><script>secret()</script><style>.secret{}</style><noscript>fallback</noscript><p>after</p>"
        )
        assertTrue(readable.contains("İ"))
        assertTrue(readable.contains("before"))
        assertTrue(readable.contains("after"))
        assertFalse(readable.contains("secret"))
        assertFalse(readable.contains("fallback"))
    }

    @Test fun manyUnclosedActiveContentTagsAreStrippedInBoundedTime() {
        val hostileHtml = "<script>".repeat(20_000) + "attacker-controlled-payload"
        val started = System.nanoTime()
        val readable = WebSearchHelper.htmlToReadableText(hostileHtml)
        val elapsedNanos = System.nanoTime() - started
        assertFalse(readable.contains("attacker-controlled-payload"))
        assertTrue("HTML conversion exceeded its bounded-time budget: ${elapsedNanos}ns", elapsedNanos < 5_000_000_000L)
    }

    @Test fun htmlConversionSkipsTagLikeTextInsideStyleBeforeRemovingScript() {
        val readable = WebSearchHelper.htmlToReadableText(
            """<style>.x::before{content:"<a"}</style><script>secret()</script><p>visible</p>"""
        )
        assertFalse(readable.contains("secret()"))
        assertTrue(readable.contains("visible"))
    }

    @Test fun htmlConversionPreservesCustomElementNamesWithActiveContentPrefixes() {
        val readable = WebSearchHelper.htmlToReadableText(
            "<p>before</p><title-card>visible title card</title-card><p>after</p>"
        )
        assertTrue(readable.contains("before"))
        assertTrue(readable.contains("visible title card"))
        assertTrue(readable.contains("after"))
    }

    @Test fun htmlConversionPreservesVisibleTextAfterTextareaWithMarkupLikeText() {
        val readable = WebSearchHelper.htmlToReadableText(
            """<textarea><div title="</textarea><p>visible</p>"""
        )
        assertTrue(readable.contains("visible"))
    }

    @Test fun htmlConversionHandlesCdataApostrophesAndPreservesFollowingText() {
        val readable = WebSearchHelper.htmlToReadableText(
            "<root><![CDATA[don't <keep>]]><p>visible</p></root>"
        )
        assertTrue(readable.contains("don't"))
        assertTrue(readable.contains("<keep>"))
        assertTrue(readable.contains("visible"))
    }

    @Test fun htmlConversionIgnoresTagNamesThatOnlyShareAnActiveContentPrefix() {
        val readable = WebSearchHelper.htmlToReadableText(
            "<p>before</p><script-widget>widget content</script-widget><p>after</p>"
        )
        assertTrue(readable.contains("before"))
        assertTrue(readable.contains("widget content"))
        assertTrue(readable.contains("after"))
    }

    @Test fun htmlConversionIgnoresActiveContentTokensInsideHtmlComments() {
        val readable = WebSearchHelper.htmlToReadableText(
            "<!-- <script/> --><p>Important text</p><!-- </script> -->"
        )
        assertTrue(readable.contains("Important text"))
        assertFalse(readable.contains("script"))
    }

    @Test fun htmlConversionFindsScriptEndAfterCommentLikeScriptText() {
        val readable = WebSearchHelper.htmlToReadableText(
            "<script>const marker = \"<!--\"; secret()</script><p>visible</p>"
        )
        assertFalse(readable.contains("secret()"))
        assertTrue(readable.contains("visible"))
    }

    @Test fun htmlConversionHandlesManyPairedActiveContentBlocksInBoundedTime() {
        val hostileHtml = "<script>secret()</script>".repeat(8_000) + "<p>visible</p>"
        val started = System.nanoTime()
        val readable = WebSearchHelper.htmlToReadableText(hostileHtml)
        val elapsedNanos = System.nanoTime() - started
        assertFalse(readable.contains("secret()"))
        assertTrue(readable.contains("visible"))
        assertTrue("HTML conversion exceeded its bounded-time budget: ${elapsedNanos}ns", elapsedNanos < 2_000_000_000L)
    }

    @Test fun htmlConversionStripsSelfClosingActiveContentOpeningTag() {
        val readable = WebSearchHelper.htmlToReadableText(
            "<script/>secret()</script><p>visible</p>"
        )
        assertFalse(readable.contains("secret()"))
        assertTrue(readable.contains("visible"))
    }

    @Test fun htmlConversionDoesNotTreatLongerClosingTagAsActiveContentTerminator() {
        val readable = WebSearchHelper.htmlToReadableText(
            "<script>const value = \"</scripture>\"; hidden()</script><p>after</p>"
        )
        assertFalse(readable.contains("hidden()"))
        assertTrue(readable.contains("after"))
    }

}
