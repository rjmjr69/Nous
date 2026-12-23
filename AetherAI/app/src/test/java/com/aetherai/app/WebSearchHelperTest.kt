package com.aetherai.app

import com.aetherai.app.data.WebSearchHelper
import org.junit.Assert.*
import org.junit.Test

class WebSearchHelperTest {
    @Test
    fun commentMarkersInsideQuotedAttributesDoNotRemoveVisibleText() {
        val html = """<img alt="<!--"><p>visible</p><img alt="-->">"""
        val readable = WebSearchHelper.htmlToReadableText(html)
        assertTrue(readable.contains("visible"))
    }

    @Test
    fun literalLessThanDoesNotDisableCommentRemoval() {
        val readable = WebSearchHelper.htmlToReadableText(
            "<p>1 < 2<!-- <b>hidden</b> --></p><p>visible</p>"
        )

        assertTrue(readable.contains("1 < 2"))
        assertTrue(readable.contains("visible"))
        assertFalse(readable.contains("hidden"))
    }

    @Test
    fun commentMarkersInsideAttributesDoNotHideActiveElements() {
        val readable = WebSearchHelper.htmlToReadableText(
            """<img alt="<!--"><script>secret()</script><p>visible</p><img alt="-->">"""
        )

        assertTrue(readable.contains("visible"))
        assertFalse(readable.contains("secret()"))
    }

    @Test
    fun scriptLikeTextInsideStyleDoesNotDisruptScriptRemoval() {
        val readable = WebSearchHelper.htmlToReadableText(
            """<style>.x::before{content:"<script>style-marker</script>";}</style><p>visible</p><script>secret()</script><p>after</p>"""
        )

        assertTrue(readable.contains("visible"))
        assertTrue(readable.contains("after"))
        assertFalse(readable.contains("style-marker"))
        assertFalse(readable.contains("secret()"))
    }

    @Test
    fun lessThanInsideStyleStringDoesNotPreventFollowingScriptRemoval() {
        val readable = WebSearchHelper.htmlToReadableText(
            """<style>.x::before{content:"<a"}</style><script>secret()</script><p>visible</p>"""
        )

        assertEquals("visible", readable)
        assertFalse(readable.contains("secret()"))
    }

    @Test
    fun unterminatedQuotedTagFailsClosedBeforeFollowingActiveContent() {
        val readable = WebSearchHelper.htmlToReadableText(
            """<p>visible</p><div title="unterminated <script>secret()</script><p>after</p>"""
        )

        assertTrue(readable.contains("visible"))
        assertFalse(readable.contains("secret()"))
        assertFalse(readable.contains("after"))
    }

    @Test
    fun greaterThanInsideQuotedAttributeDoesNotLeakAttributeText() {
        val readable = WebSearchHelper.htmlToReadableText(
            """<div title="1 > 0">visible text</div>"""
        )

        assertEquals("visible text", readable)
        assertFalse(readable.contains("1 > 0"))
    }

    @Test fun parsesWeatherQueryAndOpenMeteoJson() {
        assertTrue(WebSearchHelper.isWeatherQuery("What is the weather in Melrose FL right now?"))
        assertEquals("Melrose FL", WebSearchHelper.extractLocationForWeather("What is the weather in Melrose FL right now?"))
        assertFalse(WebSearchHelper.isWeatherQuery("latest Florida Gators football score"))
    }
    @Test fun extractsUrlsAndNormalizesSocialUrls() {
        val urls = WebSearchHelper.extractUrls("Check https://example.com/article")
        assertEquals(listOf("https://example.com/article"), urls)
        assertEquals("https://old.reddit.com/r/android/", WebSearchHelper.rewriteSocialUrlForPublicRead("https://www.reddit.com/r/android/"))
    }

    @Test fun publicPageFetchRejectsPrivateNetworkDestinations() = kotlinx.coroutines.runBlocking {
        assertNull(WebSearchHelper.fetchUrlContent("http://127.0.0.1/admin"))
        assertNull(WebSearchHelper.fetchUrlContent("http://192.168.1.10/"))
    }

    @Test fun formatsCitationsAndDomainFiltersForResearchQueries() {
        val lookup = com.aetherai.app.data.WebLookupResult(
            query = "Android 15 edge to edge site:developer.android.com cite sources",
            summary = "Official guidance on edge-to-edge enforcement in Android 15.",
            sourceUrl = "https://developer.android.com/develop/ui/views/layout/edge-to-edge",
            sourceTitle = "Android Developers Edge-to-Edge"
        )
        assertEquals("developer.android.com", WebSearchHelper.extractDomainFilter(lookup.query))
        assertTrue(WebSearchHelper.isCitedOnlyRequest(lookup.query))
        val formatted = WebSearchHelper.formatSystemContext(lookup)
        assertTrue(formatted.contains("## Sources"))
        assertTrue(formatted.contains("[1]"))
        assertTrue(formatted.contains("developer.android.com"))
    }

    @Test
    fun cdataEntityReferencesRemainLiteral() {
        val readable = WebSearchHelper.htmlToReadableText(
            "<root><![CDATA[&lt;x&gt;]]></root>"
        )

        assertTrue(readable.contains("&lt;x&gt;"))
        assertFalse(readable.contains("<x>"))
    }

    @Test
    fun multipleCdataSectionsRemainLiteralAndOrdered() {
        val readable = WebSearchHelper.htmlToReadableText(
            "<root><![CDATA[first &amp; <b>literal</b>]]><p>middle</p><![CDATA[second &lt;y&gt;]]></root>"
        )

        assertTrue(readable.contains("first &amp; <b>literal</b>"))
        assertTrue(readable.contains("middle"))
        assertTrue(readable.contains("second &lt;y&gt;"))
        assertFalse(readable.contains("second <y>"))
    }

    @Test
    fun unclosedCdataKeepsOnlySafePrefix() {
        val readable = WebSearchHelper.htmlToReadableText(
            "<p>safe prefix</p><![CDATA[unfinished <p>unsafe suffix</p>"
        )

        assertTrue(readable.contains("safe prefix"))
        assertFalse(readable.contains("unfinished"))
        assertFalse(readable.contains("unsafe suffix"))
    }

    @Test
    fun cdataInsideHtmlCommentDoesNotLeakCommentedText() {
        val readable = WebSearchHelper.htmlToReadableText(
            "<!-- <![CDATA[hidden comment payload]]> --><p>visible</p>"
        )

        assertTrue(readable.contains("visible"))
        assertFalse(readable.contains("hidden comment payload"))
    }

    @Test
    fun literalPlaceholderLikeTextDoesNotCollideWithCdataRestoration() {
        val literal = "\uE000NOUSCDATA0\uE001"
        val readable = WebSearchHelper.htmlToReadableText(
            "<p>$literal</p><![CDATA[actual &lt;tag&gt;]]>"
        )

        assertTrue(readable.contains(literal))
        assertTrue(readable.contains("actual &lt;tag&gt;"))
    }

    @Test
    fun oversizedHtmlIsBoundedBeforeParsing() {
        val html = "<p>safe prefix</p>" + "x".repeat(200_000) + "<p>outside-cap</p>"
        val readable = WebSearchHelper.htmlToReadableText(html, maxChars = 210_000)

        assertTrue(readable.startsWith("safe prefix"))
        assertFalse(readable.contains("outside-cap"))
        assertTrue(readable.length <= 200_000)
    }

    @Test
    fun selfClosingTitleDoesNotDropFollowingVisibleContent() {
        val readable = WebSearchHelper.htmlToReadableText(
            "<root><title/><p>visible</p></root>"
        )

        assertTrue(readable.contains("visible"))
    }

    @Test fun htmlCommentsDoNotLeakCommentedMarkupIntoReadableText() {
        val result = WebSearchHelper.htmlToReadableText(
            "<!-- <script>secret()</script> --><p>visible</p>"
        )
        assertEquals("visible", result)
    }

}
