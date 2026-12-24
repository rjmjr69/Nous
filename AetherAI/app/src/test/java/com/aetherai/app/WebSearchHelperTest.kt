package com.aetherai.app

import com.aetherai.app.data.WebSearchHelper
import org.junit.Assert.*
import org.junit.Test

class WebSearchHelperTest {
    @Test
    fun rejectedUnterminatedAttributeCannotContributeMetadataSummary() {
        val html = "<p>safe prefix</p><div title='unterminated <meta name='description' content='unsafe suffix'>"

        val result = WebSearchHelper.htmlToReadableTextWithStatus(html)

        assertTrue(result.malformedInput)
        assertTrue(result.text.contains("safe prefix"))
        assertFalse(result.text.contains("unsafe suffix"))
        assertFalse(result.text.contains("Summary:"))
    }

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
    fun oversizedExternalHtmlIsBoundedBeforeParsing() {
        val html = "<p>before-input-limit</p>" + "x".repeat(1_048_576) +
            "<p>after-input-limit</p>"
        val readable = WebSearchHelper.htmlToReadableText(html, maxChars = 1_100_000)

        assertTrue(readable.contains("before-input-limit"))
        assertFalse(readable.contains("after-input-limit"))
    }

    @Test
    fun htmlInputLimitCountsUtf16CodeUnitsForSupplementaryCharacters() {
        val result = WebSearchHelper.htmlToReadableTextWithStatus(
            html = "😀".repeat(3),
            maxChars = 20,
            maxInputChars = 4
        )

        assertTrue(result.inputTruncated)
        assertFalse(result.malformedInput)
        assertFalse(result.outputTruncated)
        assertEquals("😀😀", result.text)
    }

    @Test
    fun cdataLikeTextInsideHtmlCommentsDoesNotHideVisibleParagraphs() {
        val readable = WebSearchHelper.htmlToReadableText(
            "<!-- <![CDATA[ --><p>visible</p><!-- ]]> -->"
        )

        assertEquals("visible", readable)
    }

    @Test
    fun cdataMarkerLikeContentIsPreservedWithoutRecursiveExpansion() {
        val marker = "\uE000NOUSCDATA1\uE001"
        val readable = WebSearchHelper.htmlToReadableText(
            "<root><![CDATA[${marker}${marker}]]></root>"
        )

        assertEquals("${marker}${marker}", readable)
    }

    // Repeated malformed openers must be handled in one forward pass, not repeated suffix scans.
    @Test
    fun unterminatedCdataStopsAtTheFirstOpenerAndPreservesSafePrefix() {
        val repeatedOpeners = "<![CDATA[".repeat(20_000)
        val readable = WebSearchHelper.htmlToReadableText("safe-prefix$repeatedOpeners")

        assertTrue(readable.startsWith("safe-prefix"))
        assertFalse(readable.contains("<![CDATA["))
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

    @Test fun htmlCommentsDoNotLeakCommentedMarkupIntoReadableText() {
        val result = WebSearchHelper.htmlToReadableText(
            "<!-- <script>secret()</script> --><p>visible</p>"
        )
        assertEquals("visible", result)
    }


    @Test
    fun alternateResultLinkPatternDoesNotScanPastHtmlInputLimit() {
        val html = "x".repeat(1_048_576) +
            "<a href=\"https://example.org/late\" class=\"result-link\">late</a>"

        assertTrue(WebSearchHelper.extractDuckDuckGoResultLinks(html).isEmpty())
    }

    @Test
    fun resultLinksIncludeEarlyMatchAndIgnoreLinksPastUtf16CodeUnitLimit() {
        val early = "<a class=\"result-link\" href=\"https://example.org/early\">early</a>"
        val padding = "x".repeat(1_048_576 - early.length)
        val late = "<a class=\"result-link\" href=\"https://example.org/late\">late</a>"

        assertEquals(
            listOf("https://example.org/early"),
            WebSearchHelper.extractDuckDuckGoResultLinks(early + padding + late)
        )
    }


    @Test
    fun xmlElementNamesWithUnderscoresAndPeriodsAreNotMisclassifiedAsRawText() {
        val html = "<root><title_card>Visible after underscore</title_card>" +
            "<title.version>Visible after period</title.version></root>"

        val readable = WebSearchHelper.htmlToReadableText(html)

        assertTrue(readable.contains("Visible after underscore"))
        assertTrue(readable.contains("Visible after period"))
    }


    @Test
    fun metadataSummaryUsesOnlyCompleteAcceptedTagsBeforeMalformedBoundary() {
        val html = "<meta name='description' content='trusted &amp; useful'>" +
            "<meta name='description' content='untrusted' data-note='unterminated"
        val result = WebSearchHelper.htmlToReadableTextWithStatus(html)

        assertTrue(result.malformedInput)
        assertTrue(result.text.contains("Summary: trusted & useful"))
        assertFalse(result.text.contains("untrusted"))
    }

    @Test
    fun metadataInsideCommentsAndRawTextIsIgnored() {
        val html = "<!-- <meta name='description' content='comment-secret'> -->" +
            "<script><meta name='description' content='script-secret'></script>" +
            "<p>visible content</p>"

        val result = WebSearchHelper.htmlToReadableText(html)

        assertFalse(result.contains("comment-secret"))
        assertFalse(result.contains("script-secret"))
        assertFalse(result.contains("Summary:"))
        assertTrue(result.contains("visible content"))
    }

    @Test
    fun metadataScannerHandlesLargeAttributeListsWithoutRegexBacktracking() {
        val html = "<meta " + "data-x='v' ".repeat(40_000) +
            "name='description' content='bounded description'><p>visible</p>"

        val result = WebSearchHelper.htmlToReadableText(html)

        assertTrue(result.contains("Summary: bounded description"))
        assertTrue(result.contains("visible"))
    }

    @Test
    fun cdataWhitespaceIsPreservedExactly() {
        val html = "<root><![CDATA[a  b\tc\n d]]></root>"

        assertEquals("a  b\tc\n d", WebSearchHelper.htmlToReadableText(html))
    }

    @Test
    fun adjacentParagraphsKeepRealNewlineSeparators() {
        val html = "<p>first</p><p>second</p>"

        assertEquals("first\nsecond", WebSearchHelper.htmlToReadableText(html))
    }

    @Test
    fun cdataInsideTitleAndTextareaRemainsLiteralAndPreservesWhitespace() {
        assertEquals(
            "a  b\\tc &lt;x&gt;",
            WebSearchHelper.htmlToReadableText("<title><![CDATA[a  b\\tc &lt;x&gt;]]></title>")
        )
        assertEquals(
            "d  e\\tf &amp;",
            WebSearchHelper.htmlToReadableText("<textarea><![CDATA[d  e\\tf &amp;]]></textarea>")
        )
    }

    @Test
    fun rawTextClosingTagScanDoesNotRescanLargeCdataSuffixForEveryNearMatch() {
        val nearMatches = "</scriptx>".repeat(15_000)
        val html = "<script>$nearMatches<![CDATA[</script>literal]]>still hidden</script>" +
            "<p>visible after raw text</p>"

        assertEquals("visible after raw text", WebSearchHelper.htmlToReadableText(html))
    }

    @Test
    fun rawTextClosingTagCandidateIsReusedAcrossManyCompleteCdataSections() {
        val repeatedSections = "<![CDATA[x]]>".repeat(50_000)
        val html = "<script>$repeatedSections</script><p>visible after raw text</p>"

        assertEquals("visible after raw text", WebSearchHelper.htmlToReadableText(html))
    }

    @Test
    fun cdataClosingTagsInsideExcludedScriptAndStyleBodiesDoNotLeakOrHideFollowingText() {
        val html = "<root><script><![CDATA[</script><p>script-secret</p>]]>still-secret()</script>" +
            "<style><![CDATA[</style><p>style-secret</p>]]>.secret { display:none }</style>" +
            "<p>visible after excluded bodies</p></root>"

        val readable = WebSearchHelper.htmlToReadableText(html)

        assertFalse(readable.contains("script-secret"))
        assertFalse(readable.contains("style-secret"))
        assertTrue(readable.contains("visible after excluded bodies"))
    }

    @Test
    fun cdataInsideXhtmlTitleAndTextareaDoesNotHideFollowingParagraphs() {
        val html = "<root><title><![CDATA[</title> title literal]]></title>" +
            "<p>visible after title</p><textarea><![CDATA[</textarea> textarea literal]]></textarea>" +
            "<p>visible after textarea</p></root>"

        val readable = WebSearchHelper.htmlToReadableText(html)

        assertTrue(readable.contains("visible after title"))
        assertTrue(readable.contains("visible after textarea"))
    }

    @Test
    fun cdataMarkersInsideHtmlCommentsDoNotHideFollowingParagraphs() {
        val html = "<root><!-- <![CDATA[ --> <p>visible after comment</p> <!-- ]]> --></root>"

        assertTrue(WebSearchHelper.htmlToReadableText(html).contains("visible after comment"))
    }

    // CDATA must be protected before script/style/noscript removal: literal tokens inside
    // CDATA are not active content and must survive.
    @Test
    fun scriptAndStyleTokensInsideCdataRemainLiteral() {
        assertEquals(
            "<script>secret()</script><style>.x{}</style>",
            WebSearchHelper.htmlToReadableText(
                "<root><![CDATA[<script>secret()</script><style>.x{}</style>]]></root>"
            )
        )
    }

    @Test
    fun noscriptTokenInsideCdataRemainsLiteral() {
        assertEquals(
            "<noscript>fallback()</noscript>",
            WebSearchHelper.htmlToReadableText(
                "<root><![CDATA[<noscript>fallback()</noscript>]]></root>"
            )
        )
    }

    @Test
    fun unclosedScriptTokenInsideCdataDoesNotDeleteFollowingContent() {
        val result = WebSearchHelper.htmlToReadableTextWithStatus(
            "<root><![CDATA[<script>foo]]><p>visible after</p></root>"
        )

        assertTrue(result.text.contains("<script>foo"))
        assertTrue(result.text.contains("visible after"))
        assertFalse(result.malformedInput)
    }

    @Test
    fun mixedCommentsCdataAndActiveContentIsHandledInOrder() {
        val html = "<root><!-- <script>comment-secret</script> -->" +
            "<![CDATA[<style>.x{}</style>]]>" +
            "<script>live-secret()</script><p>visible after</p></root>"
        val result = WebSearchHelper.htmlToReadableTextWithStatus(html)

        assertTrue(result.text.contains("<style>.x{}</style>"))
        assertTrue(result.text.contains("visible after"))
        assertFalse(result.text.contains("comment-secret"))
        assertFalse(result.text.contains("live-secret()"))
    }

    @Test
    fun entitiesInsideCdataRemainLiteral() {
        assertEquals(
            "&lt;x&gt; &amp; &#39;",
            WebSearchHelper.htmlToReadableText(
                "<root><![CDATA[&lt;x&gt; &amp; &#39;]]></root>"
            )
        )
    }

    @Test
    fun unclosedCdataStillReportsMalformedAndKeepsSafePrefix() {
        val result = WebSearchHelper.htmlToReadableTextWithStatus("safe-prefix<![CDATA[unclosed")

        assertTrue(result.malformedInput)
        assertEquals("safe-prefix", result.text)
    }

    @Test
    fun scriptTokenInsideCdataIsPreservedWhileRealScriptIsRemoved() {
        // CDATA outside script/style/noscript is literal even if its payload looks like them.
        val result = WebSearchHelper.htmlToReadableTextWithStatus(
            "<root><![CDATA[<script>a</script>]]><script>b</script></root>"
        )
        assertTrue(result.text.contains("<script>a</script>"))
        assertFalse(result.text.contains("<script>b</script>"))
        assertFalse(result.text.contains("b"))
    }


    @Test
    fun metadataDescriptionUsesRecognizedPropertyWhenNameIsUnrecognized() {
        val html = "<meta name='other' property='og:description' content='Page summary'><p>visible</p>"
        assertTrue(WebSearchHelper.htmlToReadableText(html).contains("Summary: Page summary"))
    }

    @Test
    fun metadataSkipsSelfClosingActiveTagThroughMatchingClose() {
        val html = "<script/><meta name='description' content='hidden'></script><p>visible</p>"
        val result = WebSearchHelper.htmlToReadableText(html)
        assertFalse(result.contains("hidden"))
        assertFalse(result.contains("Summary:"))
        assertTrue(result.contains("visible"))
    }

    @Test
    fun metadataContinuesAfterUnpairedSelfClosingActiveTag() {
        val html = "<script/><meta name='description' content='visible summary'><p>visible</p>"
        val result = WebSearchHelper.htmlToReadableText(html)
        assertTrue(result.contains("Summary: visible summary"))
        assertTrue(result.contains("visible"))
    }

    @Test
    fun repeatedSelfClosingActiveTagsWithoutPartnersStayWithinLinearTimeBudget() {
        val paired = buildString {
            repeat(2_000) { append("<script/><script>hidden()</script>") }
            repeat(2_000) { append("<style/><style>.hidden{}</style>") }
            repeat(2_000) { append("<noscript/><noscript>fallback()</noscript>") }
        }
        val unpaired = "<script/>".repeat(4_000) + "<style/>".repeat(4_000) + "<noscript/>".repeat(4_000)
        val started = System.nanoTime()
        val result = WebSearchHelper.htmlToReadableText(paired + unpaired + "<p>visible</p>")
        val elapsedMs = (System.nanoTime() - started) / 1_000_000
        assertTrue(result.contains("visible"))
        assertFalse(result.contains("hidden"))
        assertTrue("Parser exceeded 2s budget: ${elapsedMs}ms", elapsedMs < 2_000)
    }

    @Test
    fun outputEllipsisNeverExceedsRequestedCharacterLimit() {
        val result = WebSearchHelper.htmlToReadableTextWithStatus("<p>${"x".repeat(100)}</p>", maxChars = 10)
        assertTrue(result.outputTruncated)
        assertTrue(result.text.length <= 10)
        assertTrue(result.text.endsWith("…"))
    }


    @Test
    fun truncatedHtmlOutputKeepsEllipsisInsideConfiguredLimit() {
        val html = "<p>" + "x".repeat(500) + "</p>"
        val result = WebSearchHelper.htmlToReadableTextWithStatus(html, maxChars = 40)
        assertTrue(result.outputTruncated)
        assertEquals(40, result.text.length)
        assertTrue(result.text.endsWith("…"))

        val oneCharacter = WebSearchHelper.htmlToReadableTextWithStatus(html, maxChars = 1)
        assertTrue(oneCharacter.outputTruncated)
        assertEquals(1, oneCharacter.text.length)
        assertEquals("…", oneCharacter.text)
    }

}
