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

    @Test fun htmlCommentsDoNotLeakCommentedMarkupIntoReadableText() {
        val result = WebSearchHelper.htmlToReadableText(
            "<!-- <script>secret()</script> --><p>visible</p>"
        )
        assertEquals("visible", result)
    }

}
