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
    fun metadataAndSearchLinkRegexesAreBoundedForOversizedExternalMarkup() {
        val oversizedMeta = "<meta " + "x".repeat(1_000_010) +
            " name=\"description\" content=\"must-not-be-read\">"
        val oversizedLinks = "x".repeat(1_000_010) +
            "<a class=\"result-link\" href=\"https://example.com/late\">late</a>"

        assertEquals("", WebSearchHelper.extractMetaDescription(oversizedMeta))
        assertTrue(WebSearchHelper.extractDuckDuckGoResultLinks(oversizedLinks).isEmpty())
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
    fun selfClosingTitleDoesNotDropFollowingVisibleContent() {
        val readable = WebSearchHelper.htmlToReadableText(
            "<root><title/><p>visible</p></root>"
        )

        assertTrue(readable.contains("visible"))
    }

    @Test
    fun malformedCdataWithManyOpenersStopsAtFirstUnterminatedSection() {
        val malformed = "<p>visible</p>" + "<![CDATA[".repeat(20_000)
        val startedAt = System.nanoTime()
        val readable = WebSearchHelper.htmlToReadableText(malformed)
        val elapsedNanos = System.nanoTime() - startedAt

        assertEquals("visible", readable)
        assertTrue("CDATA scan exceeded its bounded-time budget: ${elapsedNanos}ns", elapsedNanos < 5_000_000_000L)
    }

    @Test fun htmlCommentsDoNotLeakCommentedMarkupIntoReadableText() {
        val result = WebSearchHelper.htmlToReadableText(
            "<!-- <script>secret()</script> --><p>visible</p>"
        )
        assertEquals("visible", result)
    }


    @Test
    fun cdataLikeTextInsideCommentsDoesNotHideFollowingVisibleContent() {
        val readable = WebSearchHelper.htmlToReadableText(
            "<!-- <![CDATA[ --><p>visible</p><!-- ]]> -->"
        )
        assertEquals("visible", readable)
    }

    @Test
    fun xmlElementNamesWithUnderscoresAndDotsAreParsedAsCompleteNames() {
        val readable = WebSearchHelper.htmlToReadableText(
            "<root><title_card>visible</title_card><custom.node>after</custom.node></root>"
        )
        assertTrue(readable.contains("visible"))
        assertTrue(readable.contains("after"))
    }

    @Test
    fun cdataPlaceholderRestorationDoesNotRescanInsertedContent() {
        val nestedMarkerText = "\uE000NOUSCDATA0\uE001".repeat(64)
        val readable = WebSearchHelper.htmlToReadableText(
            "<root><![CDATA[$nestedMarkerText]]></root>"
        )
        assertTrue(readable.contains(nestedMarkerText))
        assertTrue(readable.length < 2_000)
    }

    @Test
    fun cdataLikeTextInsideQuotedAttributesAndRawTextIsNotProtectedAsPageText() {
        val readable = WebSearchHelper.htmlToReadableText(
            """<div data-x="<![CDATA[attribute-secret]]>">visible</div><script><![CDATA[script-secret]]></script>"""
        )
        assertTrue(readable.contains("visible"))
        assertFalse(readable.contains("attribute-secret"))
        assertFalse(readable.contains("script-secret"))
    }

    @Test
    fun negativeReadableTextLimitReturnsEmptyText() {
        assertEquals("", WebSearchHelper.htmlToReadableText("<p>visible</p>", -1))
    }

    @Test
    fun metaDescriptionScannerSkipsCommentsAndRawTextAndHandlesAttributeOrder() {
        val html = """<!-- <meta name="description" content="hidden"> --><script><meta name="description" content="script-hidden"></script><meta content='A &amp; B' name='description'>"""
        assertEquals("A & B", WebSearchHelper.extractMetaDescription(html))
    }

}
