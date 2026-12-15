package com.aetherai.app.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.net.URLDecoder
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import java.util.Locale
import java.util.UUID
import java.util.concurrent.TimeUnit

data class SearchCitation(
    val index: Int,
    val title: String,
    val url: String,
    val domain: String,
    val snippet: String = ""
)

fun extractDomainHost(rawUrl: String): String = runCatching {
    val uri = java.net.URI(rawUrl.trim())
    (uri.host ?: "").removePrefix("www.").lowercase(Locale.ROOT)
}.getOrDefault("")

fun buildCitationsFromResults(results: List<WebLookupResult>, maxItems: Int = 6): List<SearchCitation> =
    results
        .filter { it.sourceUrl.isNotBlank() }
        .distinctBy { it.sourceUrl.trim() }
        .take(maxItems)
        .mapIndexed { idx, item ->
            SearchCitation(
                index = idx + 1,
                title = item.sourceTitle.ifBlank { extractDomainHost(item.sourceUrl).ifBlank { "Source ${idx + 1}" } },
                url = item.sourceUrl.trim(),
                domain = extractDomainHost(item.sourceUrl),
                snippet = item.query.replace(Regex("\\s+"), " ").trim().take(220)
            )
        }

fun formatSourcesBlock(citations: List<SearchCitation>): String {
    if (citations.isEmpty()) return ""
    val lines = buildList {
        add("## Sources")
        for (c in citations) {
            val hostPart = if (c.domain.isNotBlank()) " (${c.domain})" else ""
            add("- [${c.index}] **${c.title}**$hostPart — ${c.url}")
        }
    }
    return lines.joinToString("\n")
}

data class WebLookupResult(
    val query: String,
    val summary: String,
    val sourceUrl: String = "",
    val sourceTitle: String = "",
    val citations: List<SearchCitation> = emptyList()
)

object WebSearchHelper {
    private const val MAX_EXTERNAL_HTML_CHARS = 1_000_000


fun filterCitationsByDomain(citations: List<SearchCitation>, domainFilter: String): List<SearchCitation> {
    val cleanFilter = domainFilter.trim().removePrefix("www.").lowercase(Locale.ROOT)
    if (cleanFilter.isBlank()) return citations
    val matching = citations.filter { c ->
        c.domain.contains(cleanFilter) || c.url.lowercase(Locale.ROOT).contains(cleanFilter)
    }
    return if (matching.isNotEmpty()) matching else citations
}

fun buildResearchPromptHeader(query: String, citations: List<SearchCitation>, citedOnly: Boolean): String {
    if (citations.isEmpty()) return query
    val modeRule = if (citedOnly) {
        "Answer strictly using the numbered sources below and cite every factual claim inline as [1], [2], etc. If a detail is not supported by the sources, state that clearly."
    } else {
        "Synthesize a clear, direct answer using the numbered sources below and cite source numbers like [1], [2] where applicable."
    }
    val sourceLines = citations.joinToString("\n") { c ->
        "[${c.index}] ${c.title} (${c.domain}) - ${c.url}\nSnippet: ${c.snippet}"
    }
    return """
$modeRule

Question: $query

Sources:
$sourceLines
""".trimIndent()
}

    private val client = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()

    private val urlRegex = Regex("https?://[^\\s<>\"')]+", setOf(RegexOption.IGNORE_CASE))

    fun extractUrls(text: String): List<String> =
        urlRegex.findAll(text)
            .map { it.value.trim().trimEnd('.', ',', ';', '!', '?') }
            .distinct()
            .toList()

    fun extractMetaDescription(html: String): String {
        val boundedHtml = html.take(MAX_EXTERNAL_HTML_CHARS)
        var index = 0
        while (index < boundedHtml.length) {
            if (boundedHtml.startsWith("<!--", index)) {
                val commentEnd = boundedHtml.indexOf("-->", index + 4)
                if (commentEnd < 0) break
                index = commentEnd + 3
                continue
            }
            if (boundedHtml.startsWith("<![CDATA[", index, ignoreCase = true)) {
                val cdataEnd = boundedHtml.indexOf("]]>", index + 9)
                if (cdataEnd < 0) break
                index = cdataEnd + 3
                continue
            }
            if (!isMarkupTagOpener(boundedHtml, index)) {
                index++
                continue
            }
            val tagEnd = findMarkupTagEnd(boundedHtml, index + 1)
            if (tagEnd < 0) break
            var nameStart = index + 1
            val closingTag = boundedHtml.getOrNull(nameStart) == '/'
            if (closingTag) nameStart++
            var nameEnd = nameStart
            while (nameEnd < tagEnd && isMarkupNameChar(boundedHtml[nameEnd])) nameEnd++
            val tagName = boundedHtml.substring(nameStart, nameEnd).lowercase(Locale.ROOT)
            val selfClosing = boundedHtml.substring(index, tagEnd).trimEnd().endsWith("/")
            if (!closingTag && tagName == "meta") {
                val attributes = parseMarkupAttributes(boundedHtml, nameEnd, tagEnd)
                val supportedDescriptions = setOf("description", "og:description", "twitter:description")
                val descriptor = sequenceOf(attributes["property"], attributes["name"])
                    .map { it.orEmpty().trim().lowercase(Locale.ROOT) }
                    .firstOrNull { it in supportedDescriptions }
                    .orEmpty()
                val content = attributes["content"].orEmpty().trim()
                if (descriptor.isNotBlank() && content.isNotBlank()) {
                    return content
                        .replace("&amp;", "&")
                        .replace("&quot;", "\"")
                        .replace("&#39;", "'")
                        .replace("&apos;", "'")
                        .replace("&lt;", "<")
                        .replace("&gt;", ">")
                        .replace(Regex("\\s+"), " ")
                        .trim()
                        .take(500)
                }
            }
            if (!closingTag && !selfClosing && tagName in rawTextElementNames) {
                val closing = findRawTextClosingTag(boundedHtml, "</$tagName", tagEnd + 1)
                if (closing < 0) break
                val closingEnd = findMarkupTagEnd(boundedHtml, closing + 1)
                if (closingEnd < 0) break
                index = closingEnd + 1
            } else {
                index = tagEnd + 1
            }
        }
        return ""
    }

    private fun parseMarkupAttributes(html: String, fromIndex: Int, tagEnd: Int): Map<String, String> {
        val attributes = linkedMapOf<String, String>()
        var index = fromIndex
        while (index < tagEnd) {
            while (index < tagEnd && (html[index].isWhitespace() || html[index] == '/')) index++
            if (index >= tagEnd) break
            val nameStart = index
            while (index < tagEnd && isMarkupNameChar(html[index])) index++
            if (index == nameStart) {
                index++
                continue
            }
            val name = html.substring(nameStart, index).lowercase(Locale.ROOT)
            while (index < tagEnd && html[index].isWhitespace()) index++
            var value = ""
            if (index < tagEnd && html[index] == '=') {
                index++
                while (index < tagEnd && html[index].isWhitespace()) index++
                if (index < tagEnd && (html[index] == '"' || html[index] == '\'')) {
                    val quote = html[index++]
                    val valueStart = index
                    while (index < tagEnd && html[index] != quote) index++
                    value = html.substring(valueStart, index)
                    if (index < tagEnd) index++
                } else {
                    val valueStart = index
                    while (index < tagEnd && !html[index].isWhitespace() && html[index] != '>') index++
                    value = html.substring(valueStart, index)
                }
            }
            if (!attributes.containsKey(name)) attributes[name] = value
        }
        return attributes
    }

    private fun isMarkupNameStartChar(char: Char): Boolean =
        char.isLetter() || char == '_' || char == ':'

    private fun isMarkupNameChar(char: Char): Boolean =
        char.isLetterOrDigit() || char == '_' || char == ':' || char == '-' || char == '.'

    private fun isMarkupTagOpener(html: String, index: Int): Boolean {
        if (html.getOrNull(index) != '<') return false
        val next = html.getOrNull(index + 1) ?: return false
        return when {
            next == '/' -> html.getOrNull(index + 2)?.let(::isMarkupNameStartChar) == true
            next == '!' -> html.startsWith("<!--", index) ||
                html.startsWith("<!doctype", index, ignoreCase = true) ||
                html.startsWith("<![CDATA[", index, ignoreCase = true)
            next == '?' -> true
            else -> isMarkupNameStartChar(next)
        }
    }

    private fun findMarkupTagEnd(html: String, fromIndex: Int): Int {
        var quote: Char? = null
        var index = fromIndex.coerceAtLeast(0)
        while (index < html.length) {
            val current = html[index]
            if (quote != null) {
                if (current == quote) quote = null
            } else {
                when (current) {
                    '\'', '"' -> quote = current
                    '>' -> return index
                }
            }
            index++
        }
        return -1
    }

    private val rawTextElementNames = setOf("script", "style", "textarea", "title", "noscript")

    /**
     * Returns -1 when the target token is absent. Malformed markup returns a negative
     * encoded offset so callers can preserve only the safe prefix and drop the remainder.
     */
    private fun findTagToken(html: String, token: String, fromIndex: Int, skipComments: Boolean = true): Int {
        var index = fromIndex.coerceAtLeast(0)
        val lastStart = html.length - token.length
        val targetName = token.removePrefix("<").removePrefix("/").lowercase()
        while (index <= lastStart) {
            val tokenStart = html.indexOf('<', index)
            if (tokenStart < 0 || tokenStart > lastStart) return -1
            if (skipComments && html.startsWith("<!--", tokenStart)) {
                val commentEnd = html.indexOf("-->", tokenStart + 4)
                if (commentEnd < 0) return -(tokenStart + 2)
                index = commentEnd + 3
                continue
            }
            if (html.startsWith("<![CDATA[", tokenStart, ignoreCase = true)) {
                val cdataEnd = html.indexOf("]]>", tokenStart + 9)
                if (cdataEnd < 0) return -(tokenStart + 2)
                index = cdataEnd + 3
                continue
            }
            if (!isMarkupTagOpener(html, tokenStart)) {
                index = tokenStart + 1
                continue
            }
            if (html.regionMatches(tokenStart, token, 0, token.length, ignoreCase = true)) {
                val boundary = html.getOrNull(tokenStart + token.length)
                if (boundary == null || boundary == '>' || boundary == '/' || boundary.isWhitespace()) return tokenStart
            }
            val tagEnd = findMarkupTagEnd(html, tokenStart + 1)
            if (tagEnd < 0) return -(tokenStart + 2)

            var nameStart = tokenStart + 1
            val closingTag = html.getOrNull(nameStart) == '/'
            if (closingTag) nameStart++
            var nameEnd = nameStart
            while (nameEnd < tagEnd && isMarkupNameChar(html[nameEnd])) nameEnd++
            val tagName = html.substring(nameStart, nameEnd).lowercase()
            val selfClosing = html.substring(tokenStart, tagEnd).trimEnd().endsWith("/")
            if (!closingTag && !selfClosing && tagName in rawTextElementNames && tagName != targetName) {
                val closing = findRawTextClosingTag(html, "</$tagName", tagEnd + 1)
                if (closing < 0) return -(tokenStart + 2)
                val closingEnd = findMarkupTagEnd(html, closing + 1)
                if (closingEnd < 0) return -(tokenStart + 2)
                index = closingEnd + 1
            } else {
                index = tagEnd + 1
            }
        }
        return -1
    }

    private fun findRawTextClosingTag(html: String, token: String, fromIndex: Int): Int {
        var index = fromIndex.coerceAtLeast(0)
        val lastStart = html.length - token.length
        while (index <= lastStart) {
            val candidate = html.indexOf(token, index, ignoreCase = true)
            if (candidate < 0 || candidate > lastStart) return -1
            val boundary = html.getOrNull(candidate + token.length)
            if (boundary == null || boundary == '>' || boundary == '/' || boundary.isWhitespace()) return candidate
            index = candidate + token.length
        }
        return -1
    }

    private fun stripElementContents(html: String, tagName: String): String {
        val openingToken = "<$tagName"
        val closingToken = "</$tagName"
        val output = StringBuilder(html.length)
        var cursor = 0
        while (cursor < html.length) {
            val opening = findTagToken(html, openingToken, cursor)
            if (opening <= -2) {
                val malformedStart = -opening - 2
                if (malformedStart > cursor) output.append(html, cursor, malformedStart)
                break
            }
            if (opening < 0) {
                output.append(html, cursor, html.length)
                break
            }
            output.append(html, cursor, opening)
            val openingEnd = findMarkupTagEnd(html, opening + 1)
            if (openingEnd < 0) break
            val closing = findRawTextClosingTag(html, closingToken, openingEnd + 1)
            if (closing < 0) break
            val closingEnd = findMarkupTagEnd(html, closing + 1)
            if (closingEnd < 0) break
            output.append(' ')
            cursor = closingEnd + 1
        }
        return output.toString()
    }

    private fun stripHtmlCommentsOutsideTags(html: String): String {
        val output = StringBuilder(html.length)
        var index = 0
        while (index < html.length) {
            if (html.startsWith("<!--", index)) {
                val end = html.indexOf("-->", index + 4)
                if (end < 0) {
                    output.append(' ')
                    break
                }
                output.append(' ')
                index = end + 3
            } else if (html.startsWith("<![CDATA[", index, ignoreCase = true)) {
                val end = html.indexOf("]]>", index + 9)
                if (end < 0) {
                    output.append(' ')
                    break
                }
                // CDATA contents are text, not markup. Escape '<' until the final
                // entity-decoding pass so embedded tag-like text remains visible.
                output.append(html.substring(index + 9, end).replace("<", "&lt;"))
                index = end + 3
            } else if (isMarkupTagOpener(html, index)) {
                val end = findMarkupTagEnd(html, index + 1)
                if (end < 0) break
                var nameStart = index + 1
                val closingTag = html.getOrNull(nameStart) == '/'
                if (closingTag) nameStart++
                var nameEnd = nameStart
                while (nameEnd < end && isMarkupNameChar(html[nameEnd])) nameEnd++
                val tagName = html.substring(nameStart, nameEnd).lowercase()
                val selfClosing = html.substring(index, end).trimEnd().endsWith("/")
                if (!closingTag && !selfClosing && tagName in setOf("textarea", "title")) {
                    val closing = findRawTextClosingTag(html, "</$tagName", end + 1)
                    if (closing < 0) {
                        output.append(' ')
                        break
                    }
                    val closingEnd = findMarkupTagEnd(html, closing + 1)
                    if (closingEnd < 0) {
                        output.append(' ')
                        break
                    }
                    output.append(html, index, end + 1)
                    output.append(html.substring(end + 1, closing).replace("<", "&lt;"))
                    output.append(html, closing, closingEnd + 1)
                    index = closingEnd + 1
                } else {
                    output.append(html, index, end + 1)
                    index = end + 1
                }
            } else {
                output.append(html[index])
                index++
            }
        }
        return output.toString()
    }

    private fun stripMarkupTagsToReadableText(html: String): String {
        val blockTags = setOf("br", "p", "div", "li", "tr", "h1", "h2", "h3", "h4", "h5", "h6", "section", "article")
        val output = StringBuilder(html.length)
        var index = 0
        while (index < html.length) {
            if (isMarkupTagOpener(html, index)) {
                val end = findMarkupTagEnd(html, index + 1)
                if (end < 0) {
                    output.append(html, index, html.length)
                    break
                }
                var nameStart = index + 1
                if (html.getOrNull(nameStart) == '/') nameStart++
                var nameEnd = nameStart
                while (nameEnd < end && isMarkupNameChar(html[nameEnd])) nameEnd++
                val name = html.substring(nameStart, nameEnd).lowercase()
                output.append(if (name in blockTags) '\n' else ' ')
                index = end + 1
            } else {
                output.append(html[index])
                index++
            }
        }
        return output.toString()
    }

    private data class ProtectedCdataHtml(
        val html: String,
        val markerPrefix: String,
        val segments: List<String>
    )

    /**
     * Protect only actual CDATA sections in text context. Comments, quoted attributes,
     * and raw-text elements are copied as opaque spans so attacker-controlled markup
     * cannot make a comment or script body swallow later visible page text.
     */
    private fun protectCdataSections(html: String): ProtectedCdataHtml {
        var markerPrefix = "\uE000NOUSCDATA_${UUID.randomUUID().toString().replace("-", "")}_"
        while (html.contains(markerPrefix)) {
            markerPrefix = "\uE000NOUSCDATA_${UUID.randomUUID().toString().replace("-", "")}_"
        }
        val segments = mutableListOf<String>()
        val output = StringBuilder(html.length)
        var index = 0
        while (index < html.length) {
            if (html.startsWith("<!--", index)) {
                val commentEnd = html.indexOf("-->", index + 4)
                if (commentEnd < 0) {
                    output.append(html, index, html.length)
                    break
                }
                output.append(html, index, commentEnd + 3)
                index = commentEnd + 3
                continue
            }
            if (html.startsWith("<![CDATA[", index, ignoreCase = true)) {
                val cdataEnd = html.indexOf("]]>", index + 9)
                if (cdataEnd < 0) {
                    output.append(html, index, html.length)
                    break
                }
                val segmentIndex = segments.size
                segments += html.substring(index + 9, cdataEnd)
                output.append(markerPrefix).append(segmentIndex).append('\uE001')
                index = cdataEnd + 3
                continue
            }
            if (isMarkupTagOpener(html, index)) {
                val tagEnd = findMarkupTagEnd(html, index + 1)
                if (tagEnd < 0) {
                    output.append(html, index, html.length)
                    break
                }
                var nameStart = index + 1
                val closingTag = html.getOrNull(nameStart) == '/'
                if (closingTag) nameStart++
                var nameEnd = nameStart
                while (nameEnd < tagEnd && isMarkupNameChar(html[nameEnd])) nameEnd++
                val tagName = html.substring(nameStart, nameEnd).lowercase(Locale.ROOT)
                val selfClosing = html.substring(index, tagEnd).trimEnd().endsWith("/")
                output.append(html, index, tagEnd + 1)
                if (!closingTag && !selfClosing && tagName in rawTextElementNames) {
                    val closing = findRawTextClosingTag(html, "</$tagName", tagEnd + 1)
                    if (closing < 0) {
                        output.append(html, tagEnd + 1, html.length)
                        break
                    }
                    val closingEnd = findMarkupTagEnd(html, closing + 1)
                    if (closingEnd < 0) {
                        output.append(html, tagEnd + 1, html.length)
                        break
                    }
                    output.append(html, tagEnd + 1, closingEnd + 1)
                    index = closingEnd + 1
                } else {
                    index = tagEnd + 1
                }
                continue
            }
            output.append(html[index])
            index++
        }
        return ProtectedCdataHtml(output.toString(), markerPrefix, segments)
    }

    /** Restore markers in one forward pass; inserted CDATA is never rescanned. */
    private fun restoreCdataSections(
        text: String,
        markerPrefix: String,
        segments: List<String>
    ): String {
        if (segments.isEmpty()) return text
        val output = StringBuilder(text.length)
        var cursor = 0
        while (cursor < text.length) {
            val markerStart = text.indexOf(markerPrefix, cursor)
            if (markerStart < 0) {
                output.append(text, cursor, text.length)
                break
            }
            output.append(text, cursor, markerStart)
            val indexStart = markerStart + markerPrefix.length
            val markerEnd = text.indexOf('\uE001', indexStart)
            if (markerEnd < 0) {
                output.append(text, markerStart, text.length)
                break
            }
            val segmentIndex = text.substring(indexStart, markerEnd).toIntOrNull()
            if (segmentIndex != null && segmentIndex in segments.indices) {
                output.append(segments[segmentIndex])
            } else {
                output.append(text, markerStart, markerEnd + 1)
            }
            cursor = markerEnd + 1
        }
        return output.toString()
    }

    fun htmlToReadableText(html: String, maxChars: Int = 2800): String {
        // Bound parser work and intermediate allocations for untrusted public pages.
        val boundedHtml = html.take(MAX_EXTERNAL_HTML_CHARS)
        val metaDesc = extractMetaDescription(boundedHtml)
        val protected = protectCdataSections(boundedHtml)
        val normalizedWithoutCdata = stripMarkupTagsToReadableText(
            stripHtmlCommentsOutsideTags(
                stripElementContents(
                    stripElementContents(
                        stripElementContents(protected.html, "script"),
                        "style"
                    ),
                    "noscript"
                )
            )
        )
            .replace("&amp;", "&")
            .replace("&quot;", "\"")
            .replace("&#39;", "'")
            .replace("&apos;", "'")
            .replace("&lt;", "<")
            .replace("&gt;", ">")
            .replace("&nbsp;", " ")
            .replace(Regex("[ \\t\\x0B\\f\\r]+"), " ")
            .replace(Regex("\\n[ \\t]*\\n+"), "\n")
            .trim()

        val withoutScripts = restoreCdataSections(
            normalizedWithoutCdata,
            protected.markerPrefix,
            protected.segments
        )
        val combined = buildString {
            if (metaDesc.isNotBlank() && !withoutScripts.contains(metaDesc.take(80))) appendLine("Summary: $metaDesc")
            append(withoutScripts)
        }.trim()
        val limit = maxChars.coerceAtLeast(0)
        if (limit == 0) return ""
        return if (combined.length <= limit) combined else combined.take(limit).trimEnd() + "…"
    }

    fun normalizeTargetUrl(rawUrl: String): String {
        val trimmed = rawUrl.trim()
        if (trimmed.contains("duckduckgo.com/l/?") && trimmed.contains("uddg=")) {
            val encodedTarget = trimmed.substringAfter("uddg=").substringBefore("&")
            val decoded = runCatching { URLDecoder.decode(encodedTarget, StandardCharsets.UTF_8.name()) }.getOrNull()
            if (!decoded.isNullOrBlank() && (decoded.startsWith("http://") || decoded.startsWith("https://"))) {
                return decoded
            }
        }
        return if (trimmed.startsWith("//")) "https:$trimmed" else trimmed
    }

    fun extractDuckDuckGoResultLinks(html: String, maxLinks: Int = 3): List<String> {
        val boundedHtml = html.take(MAX_EXTERNAL_HTML_CHARS)
        val linkRegex = Regex("<a[^>]+class=['\"][^'\"]*result-link[^'\"]*['\"][^>]+href=['\"](.*?)['\"]", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL))
        val altLinkRegex = Regex("<a[^>]+href=['\"](.*?)['\"][^>]+class=['\"][^'\"]*result-link[^'\"]*['\"]", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL))
        return (linkRegex.findAll(boundedHtml).map { it.groupValues[1] } +
            altLinkRegex.findAll(boundedHtml).map { it.groupValues[1] })
            .map { normalizeTargetUrl(it.replace("&amp;", "&")) }
            .filter { it.startsWith("http://") || it.startsWith("https://") }
            .filterNot { it.contains("duckduckgo.com") }
            .distinct()
            .take(maxLinks)
            .toList()
    }

    fun rewriteSocialUrlForPublicRead(url: String): String {
        val lower = url.lowercase(Locale.ROOT)
        return when {
            lower.contains("reddit.com/") && !lower.contains("old.reddit.com") ->
                url.replaceFirst(Regex("(?i)https?://(www\\.)?reddit\\.com"), "https://old.reddit.com")
            else -> url
        }
    }

    /**
     * Public research fetches use the same DNS-pinned, redirect-by-redirect public
     * destination guard as Research Workspace. They never attach WebView session cookies.
     */
    suspend fun fetchUrlContent(url: String, maxChars: Int = 2400): WebLookupResult? {
        val normalized = rewriteSocialUrlForPublicRead(normalizeTargetUrl(url))
        if (!normalized.startsWith("http://", true) && !normalized.startsWith("https://", true)) return null
        val capture = com.aetherai.app.agent.ResearchSourceIntelligence.retrieve(normalized) ?: return null
        val excerpt = capture.excerpt.take(maxChars.coerceIn(1, 8_000))
        if (excerpt.isBlank()) return null
        return WebLookupResult(
            query = normalized,
            summary = excerpt,
            sourceUrl = capture.finalUrl,
            sourceTitle = capture.title
        )
    }

    fun isWeatherQuery(query: String): Boolean {
        val q = query.lowercase(Locale.ROOT)
        return listOf("weather", "forecast", "temperature", "temp ", "raining", "rain ", "humidity", "wind", "storm", "hurricane").any { q.contains(it) }
    }

    fun extractLocationForWeather(query: String): String =
        query
            .replace(Regex("(?i)\\b(what('s| is)?|tell me|check|current|live|today('s)?|right now|the|weather|forecast|temperature|temp|like|in|for|at|around|near)\\b"), " ")
            .replace(Regex("[?.!,]+"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()

    private fun weatherCodeDescription(code: Int): String = when (code) {
        0 -> "Clear sky"
        1 -> "Mainly clear"
        2 -> "Partly cloudy"
        3 -> "Overcast"
        45, 48 -> "Foggy"
        51, 53, 55 -> "Drizzle"
        61, 63, 65 -> "Rain"
        66, 67 -> "Freezing rain"
        71, 73, 75 -> "Snow"
        80, 81, 82 -> "Rain showers"
        95, 96, 99 -> "Thunderstorm"
        else -> "Mixed conditions (WMO $code)"
    }

    fun parseOpenMeteoWeatherJson(locationLabel: String, rawJson: String): WebLookupResult? {
        val root = runCatching { JSONObject(rawJson) }.getOrNull() ?: return null
        val current = root.optJSONObject("current") ?: return null
        val tempF = current.optDouble("temperature_2m", Double.NaN)
        val feelsF = current.optDouble("apparent_temperature", Double.NaN)
        val humidity = current.optInt("relative_humidity_2m", -1)
        val windMph = current.optDouble("wind_speed_10m", Double.NaN)
        val code = current.optInt("weather_code", -1)
        val time = current.optString("time", "")

        val daily = root.optJSONObject("daily")
        val maxArr = daily?.optJSONArray("temperature_2m_max")
        val minArr = daily?.optJSONArray("temperature_2m_min")
        val precipArr = daily?.optJSONArray("precipitation_probability_max")

        val summary = buildString {
            append("Live Weather for $locationLabel")
            if (time.isNotBlank()) append(" (Updated: $time)")
            appendLine(":")
            if (!tempF.isNaN()) appendLine("- Current Temperature: ${"%.1f".format(Locale.US, tempF)}°F" + if (!feelsF.isNaN()) " (Feels like ${"%.1f".format(Locale.US, feelsF)}°F)" else "")
            if (code >= 0) appendLine("- Sky Conditions: ${weatherCodeDescription(code)}")
            if (humidity >= 0) appendLine("- Humidity: $humidity%")
            if (!windMph.isNaN()) appendLine("- Wind Speed: ${"%.1f".format(Locale.US, windMph)} mph")
            if (maxArr != null && minArr != null && maxArr.length() > 0 && minArr.length() > 0) {
                val hi = maxArr.optDouble(0, Double.NaN)
                val lo = minArr.optDouble(0, Double.NaN)
                val pop = precipArr?.optInt(0, -1) ?: -1
                if (!hi.isNaN() && !lo.isNaN()) {
                    append("- Today's Forecast: High ${"%.0f".format(Locale.US, hi)}°F / Low ${"%.0f".format(Locale.US, lo)}°F")
                    if (pop >= 0) append(", Precipitation Chance $pop%")
                    appendLine()
                }
            }
        }.trim()

        return WebLookupResult(query = locationLabel, summary = summary, sourceUrl = "https://open-meteo.com", sourceTitle = "Open-Meteo Live Weather API")
    }

    fun reverseGeocodeCoordinates(lat: Double, lon: Double): String? {
        return runCatching {
            val url = String.format(
                Locale.US,
                "https://nominatim.openstreetmap.org/reverse?format=jsonv2&lat=%.6f&lon=%.6f&zoom=14&addressdetails=1",
                lat,
                lon
            )
            val req = Request.Builder()
                .url(url)
                .header("User-Agent", "NOUS-Android/1.9.6 (contact@nous.local)")
                .header("Accept-Language", "en-US,en;q=0.9")
                .get()
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@use null
                val body = resp.body?.string().orEmpty()
                val obj = JSONObject(body)
                val addr = obj.optJSONObject("address")
                val place = listOfNotNull(
                    addr?.optString("city")?.takeIf { it.isNotBlank() },
                    addr?.optString("town")?.takeIf { it.isNotBlank() },
                    addr?.optString("village")?.takeIf { it.isNotBlank() },
                    addr?.optString("hamlet")?.takeIf { it.isNotBlank() },
                    addr?.optString("county")?.takeIf { it.isNotBlank() },
                    addr?.optString("state")?.takeIf { it.isNotBlank() },
                    addr?.optString("postcode")?.takeIf { it.isNotBlank() }
                ).distinct().joinToString(", ")
                val displayName = obj.optString("display_name", "").trim()
                when {
                    place.isNotBlank() && displayName.isNotBlank() -> "$place ($displayName)"
                    place.isNotBlank() -> place
                    displayName.isNotBlank() -> displayName
                    else -> null
                }
            }
        }.getOrNull()
    }

    fun lookupLiveWeatherByCoordinates(lat: Double, lon: Double, locationLabel: String? = null): WebLookupResult? {
        val resolvedPlace = locationLabel?.takeIf { it.isNotBlank() }
            ?: reverseGeocodeCoordinates(lat, lon)?.substringBefore(" (")
            ?: String.format(Locale.US, "GPS %.5f, %.5f", lat, lon)
        val forecastUrl = String.format(
            Locale.US,
            "https://api.open-meteo.com/v1/forecast?latitude=%.6f&longitude=%.6f" +
                "&current=temperature_2m,apparent_temperature,relative_humidity_2m,weather_code,wind_speed_10m" +
                "&daily=temperature_2m_max,temperature_2m_min,precipitation_probability_max" +
                "&temperature_unit=fahrenheit&wind_speed_unit=mph&timezone=auto&forecast_days=2",
            lat,
            lon
        )
        val wxReq = Request.Builder().url(forecastUrl).header("User-Agent", "NOUS-Android/1.9.6").get().build()
        val wxBody = client.newCall(wxReq).execute().use { resp ->
            if (!resp.isSuccessful) return null
            resp.body?.string().orEmpty()
        }
        val labelWithCoords = String.format(Locale.US, "%s [GPS: %.5f, %.5f]", resolvedPlace, lat, lon)
        return parseOpenMeteoWeatherJson(labelWithCoords, wxBody)
    }

    fun lookupPlaceOrPlusCode(query: String): WebLookupResult? {
        val plusCodeRegex = Regex("\\b[23456789CFGHJMPQRVWX]{4,8}\\+[23456789CFGHJMPQRVWX]{2,3}\\b", RegexOption.IGNORE_CASE)
        val hasPlusCode = plusCodeRegex.containsMatchIn(query)
        val lower = query.lowercase(Locale.ROOT)
        val isPlaceLookup = hasPlusCode || lower.startsWith("where is ") || lower.contains("plus code") || lower.contains("coordinates for")
        if (!isPlaceLookup) return null
        return runCatching {
            val encoded = URLEncoder.encode(query.trim(), StandardCharsets.UTF_8.name())
            val url = "https://nominatim.openstreetmap.org/search?format=jsonv2&q=$encoded&limit=3&addressdetails=1"
            val req = Request.Builder()
                .url(url)
                .header("User-Agent", "NOUS-Android/1.9.6 (contact@nous.local)")
                .header("Accept-Language", "en-US,en;q=0.9")
                .get()
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@use null
                val arr = JSONArray(resp.body?.string().orEmpty())
                if (arr.length() == 0) return@use null
                val lines = mutableListOf<String>()
                for (i in 0 until arr.length()) {
                    val item = arr.optJSONObject(i) ?: continue
                    val lat = item.optString("lat", "")
                    val lon = item.optString("lon", "")
                    val name = item.optString("display_name", "")
                    if (lat.isNotBlank() && lon.isNotBlank()) {
                        lines.add("- $name -> Coordinates: $lat, $lon")
                    }
                }
                if (lines.isEmpty()) return@use null
                WebLookupResult(
                    query = query,
                    summary = "Verified OpenStreetMap Geocoding Results:\n" + lines.joinToString("\n"),
                    sourceUrl = "https://nominatim.openstreetmap.org",
                    sourceTitle = "OpenStreetMap Nominatim Geocoder"
                )
            }
        }.getOrNull()
    }

    private fun lookupLiveWeather(query: String, deviceLat: Double? = null, deviceLon: Double? = null): WebLookupResult? {
        val lower = query.lowercase(Locale.ROOT)
        val refersToCurrentDevice = listOf("my location", "current location", "here", "where i am", "near me", "gps", "local").any { lower.contains(it) }
        val locQuery = extractLocationForWeather(query)
        val genericWords = setOf("my", "location", "here", "gps", "not", "ip", "using", "try", "can", "you", "redo", "that", "am", "where")
        val meaningfulTokens = locQuery.split(" ").filter { it.isNotBlank() && it.lowercase(Locale.ROOT) !in genericWords }
        if ((refersToCurrentDevice || meaningfulTokens.isEmpty()) && deviceLat != null && deviceLon != null) {
            return lookupLiveWeatherByCoordinates(deviceLat, deviceLon)
        }
        if (locQuery.isBlank() || meaningfulTokens.isEmpty()) return null
        val parts = locQuery.split(",").map { it.trim() }.filter { it.isNotBlank() }
        val primaryName = parts.firstOrNull()?.split(" ")?.take(2)?.joinToString(" ") ?: locQuery
        val encodedCity = URLEncoder.encode(primaryName, StandardCharsets.UTF_8.name())
        val geoUrl = "https://geocoding-api.open-meteo.com/v1/search?name=$encodedCity&count=6&language=en&format=json"
        val geoReq = Request.Builder().url(geoUrl).header("User-Agent", "NOUS-Android/1.9.1").get().build()
        val geoBody = client.newCall(geoReq).execute().use { resp ->
            if (!resp.isSuccessful) return null
            resp.body?.string().orEmpty()
        }
        val geoJson = runCatching { JSONObject(geoBody) }.getOrNull() ?: return null
        val results = geoJson.optJSONArray("results") ?: return null
        if (results.length() == 0) return null

        val lowerHint = locQuery.lowercase(Locale.ROOT)
        var chosen = results.optJSONObject(0) ?: return null
        for (i in 0 until results.length()) {
            val candidate = results.optJSONObject(i) ?: continue
            val admin1 = candidate.optString("admin1", "").lowercase(Locale.ROOT)
            val country = candidate.optString("country", "").lowercase(Locale.ROOT)
            val name = candidate.optString("name", "").lowercase(Locale.ROOT)
            if ((admin1.isNotBlank() && lowerHint.contains(admin1)) ||
                (lowerHint.contains("fl") && admin1 == "florida") ||
                (country.isNotBlank() && lowerHint.contains(country) && lowerHint.contains(name))
            ) {
                chosen = candidate
                break
            }
        }

        val lat = chosen.optDouble("latitude", Double.NaN)
        val lon = chosen.optDouble("longitude", Double.NaN)
        if (lat.isNaN() || lon.isNaN()) return null
        val label = listOf(
            chosen.optString("name", ""),
            chosen.optString("admin1", ""),
            chosen.optString("country_code", "")
        ).filter { it.isNotBlank() }.joinToString(", ")

        val forecastUrl = "https://api.open-meteo.com/v1/forecast?latitude=$lat&longitude=$lon" +
            "&current=temperature_2m,apparent_temperature,relative_humidity_2m,weather_code,wind_speed_10m" +
            "&daily=temperature_2m_max,temperature_2m_min,precipitation_probability_max" +
            "&temperature_unit=fahrenheit&wind_speed_unit=mph&timezone=auto&forecast_days=2"
        val wxReq = Request.Builder().url(forecastUrl).header("User-Agent", "NOUS-Android/1.9.1").get().build()
        val wxBody = client.newCall(wxReq).execute().use { resp ->
            if (!resp.isSuccessful) return null
            resp.body?.string().orEmpty()
        }
        return parseOpenMeteoWeatherJson(label.ifBlank { locQuery }, wxBody)
    }

    fun parseDuckDuckGoJson(query: String, rawJson: String): WebLookupResult? {
        val obj = runCatching { JSONObject(rawJson) }.getOrNull() ?: return null
        val heading = obj.optString("Heading", "").trim()
        val abstractText = obj.optString("AbstractText", "").trim()
        val abstractUrl = obj.optString("AbstractURL", "").trim()
        val abstractSource = obj.optString("AbstractSource", "").trim()
        val answer = obj.optString("Answer", "").trim()
        val definition = obj.optString("Definition", "").trim()
        val definitionUrl = obj.optString("DefinitionURL", "").trim()

        val snippets = mutableListOf<String>()
        if (answer.isNotBlank()) snippets.add("Instant Answer: $answer")
        if (abstractText.isNotBlank()) {
            val prefix = if (heading.isNotBlank()) "$heading: " else ""
            snippets.add("$prefix$abstractText")
        }
        if (definition.isNotBlank() && definition != abstractText) {
            snippets.add("Definition: $definition")
        }

        val relatedTopics = obj.optJSONArray("RelatedTopics") ?: JSONArray()
        for (i in 0 until minOf(relatedTopics.length(), 4)) {
            val entry = relatedTopics.optJSONObject(i) ?: continue
            val text = entry.optString("Text", "").trim()
            if (text.isNotBlank()) {
                snippets.add("- $text")
            } else {
                val subTopics = entry.optJSONArray("Topics") ?: continue
                for (j in 0 until minOf(subTopics.length(), 2)) {
                    val subText = subTopics.optJSONObject(j)?.optString("Text", "").orEmpty().trim()
                    if (subText.isNotBlank()) snippets.add("- $subText")
                }
            }
        }

        if (snippets.isEmpty()) return null
        val url = abstractUrl.ifBlank { definitionUrl }
        val source = abstractSource.ifBlank { if (url.isNotBlank()) "Web Reference" else "DuckDuckGo Instant Answer" }
        return WebLookupResult(query = query, summary = snippets.take(4).joinToString("\n"), sourceUrl = url, sourceTitle = source)
    }

    fun parseDuckDuckGoLiteHtml(query: String, html: String): WebLookupResult? {
        val snippetRegex = Regex("<td class=['\"']result-snippet['\"']>(.*?)</td>", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL))
        val matches = snippetRegex.findAll(html)
            .map { m ->
                m.groupValues[1]
                    .replace(Regex("<[^>]+>"), " ")
                    .replace("&amp;", "&")
                    .replace("&quot;", "\"")
                    .replace("&#39;", "'")
                    .replace("&lt;", "<")
                    .replace("&gt;", ">")
                    .replace(Regex("\\s+"), " ")
                    .trim()
            }
            .filter { it.length > 20 }
            .take(5)
            .toList()
        if (matches.isEmpty()) return null
        return WebLookupResult(query = query, summary = matches.joinToString("\n") { "- $it" }, sourceUrl = "https://lite.duckduckgo.com", sourceTitle = "DuckDuckGo Live Web Search")
    }

    suspend fun lookupInstantContext(
        query: String,
        deviceLat: Double? = null,
        deviceLon: Double? = null
    ): WebLookupResult? = withContext(Dispatchers.IO) {
        val trimmed = query.trim()
        if (trimmed.length < 2) return@withContext null

        val urls = extractUrls(trimmed)
        if (urls.isNotEmpty()) {
            val pages = coroutineScope {
                urls.take(3).map { url ->
                    async {
                        fetchUrlContent(url, maxChars = 2400)
                    }
                }.awaitAll().filterNotNull()
            }
            if (pages.isNotEmpty()) {
                val combined = pages.joinToString("\n\n") { page ->
                    "Page Title: ${page.sourceTitle}\nURL: ${page.sourceUrl}\nExtracted Content:\n${page.summary}"
                }
                return@withContext WebLookupResult(
                    query = trimmed,
                    summary = combined,
                    sourceUrl = pages.first().sourceUrl,
                    sourceTitle = pages.first().sourceTitle,
                    citations = buildCitationsFromResults(pages)
                )
            }
        }

        runCatching { lookupPlaceOrPlusCode(trimmed) }.getOrNull()?.let { return@withContext it }

        if (isWeatherQuery(trimmed)) {
            runCatching { lookupLiveWeather(trimmed, deviceLat, deviceLon) }.getOrNull()?.let { return@withContext it }
        }

        val lowerTrimmed = trimmed.lowercase(Locale.ROOT)
        val hasProximityRef = listOf("near me", "close to me", "around me", "nearby", "where am i", "current location", "my location").any { lowerTrimmed.contains(it) }
        val resolvedPlaceHint = if (hasProximityRef && deviceLat != null && deviceLon != null) {
            reverseGeocodeCoordinates(deviceLat, deviceLon)?.substringBefore(" (")
        } else {
            null
        }
        val effectiveSearchQuery = if (!resolvedPlaceHint.isNullOrBlank()) {
            "$trimmed near $resolvedPlaceHint"
        } else {
            trimmed
        }
        val encoded = URLEncoder.encode(effectiveSearchQuery, StandardCharsets.UTF_8.name())

        val liveSearchResult = runCatching {
            val liteUrl = "https://lite.duckduckgo.com/lite/?q=$encoded"
            val req = Request.Builder()
                .url(liteUrl)
                .header("User-Agent", "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 Chrome/126.0 Mobile Safari/537.36")
                .get()
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@use null
                val html = resp.body?.string().orEmpty()
                val snippetResult = parseDuckDuckGoLiteHtml(trimmed, html)
                val topLinks = extractDuckDuckGoResultLinks(html, maxLinks = 2)
                val scrapedPages = if (topLinks.isNotEmpty()) {
                    coroutineScope {
                        topLinks.map { link ->
                            async {
                                fetchUrlContent(link, maxChars = 1500)
                            }
                        }.awaitAll().filterNotNull()
                    }
                } else {
                    emptyList()
                }
                if (snippetResult == null && scrapedPages.isEmpty()) return@use null
                val mergedSummary = buildString {
                    if (snippetResult != null) {
                        appendLine("Top Search Snippets:")
                        appendLine(snippetResult.summary)
                    }
                    if (scrapedPages.isNotEmpty()) {
                        appendLine("\nExtracted Full-Page Content from Top Results:")
                        scrapedPages.forEachIndexed { idx, page ->
                            appendLine("[Result ${idx + 1}] ${page.sourceTitle} (${page.sourceUrl})")
                            appendLine(page.summary)
                            appendLine()
                        }
                    }
                }.trim()
                val rawCitations = buildCitationsFromResults(
                    scrapedPages.map { page ->
                        page.copy(query = page.summary.take(220))
                    } + listOfNotNull(snippetResult),
                    maxItems = 5
                )
                val primaryUrl = scrapedPages.firstOrNull()?.sourceUrl ?: snippetResult?.sourceUrl.orEmpty()
                val primaryTitle = scrapedPages.firstOrNull()?.sourceTitle ?: snippetResult?.sourceTitle.orEmpty()
                WebLookupResult(
                    query = trimmed,
                    summary = mergedSummary,
                    sourceUrl = primaryUrl,
                    sourceTitle = primaryTitle.ifBlank { "Live Web & Page Scrape" },
                    citations = rawCitations
                )
            }
        }.getOrElse { error ->
            if (error is CancellationException) throw error
            null
        }
        if (liveSearchResult != null) return@withContext liveSearchResult

        runCatching {
            val url = "https://api.duckduckgo.com/?q=$encoded&format=json&no_html=1&skip_disambig=1"
            val req = Request.Builder().url(url).header("User-Agent", "NOUS-Android/1.9.1").get().build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@use null
                parseDuckDuckGoJson(trimmed, resp.body?.string().orEmpty())
            }
        }.getOrNull()
    }

    fun isDeepResearchRequest(query: String): Boolean {
        val lower = query.trim().lowercase(Locale.ROOT)
        return lower.startsWith("/research ") ||
            lower.startsWith("deep research ") ||
            lower.startsWith("research ") ||
            lower.contains("deep dive on ")
    }

    fun stripDeepResearchPrefix(query: String): String =
        query.trim()
            .replace(Regex("""^(?:/research|deep\s+research|research|deep\s+dive\s+on)\s+""", RegexOption.IGNORE_CASE), "")
            .trim()

    suspend fun lookupDeepResearch(
        rawQuery: String,
        deviceLat: Double? = null,
        deviceLon: Double? = null
    ): WebLookupResult? = coroutineScope {
        val topic = stripDeepResearchPrefix(rawQuery).ifBlank { rawQuery.trim() }
        if (topic.isBlank()) return@coroutineScope null
        val subQueries = listOf(
            topic,
            "$topic latest updates overview",
            "$topic key facts comparison"
        ).distinct()

        val deferred = subQueries.map { sq ->
            async {
                lookupInstantContext(
                    query = sq,
                    deviceLat = deviceLat,
                    deviceLon = deviceLon
                )
            }
        }
        val results = deferred.awaitAll().filterNotNull()
        if (results.isEmpty()) return@coroutineScope null

        val allCitations = buildCitationsFromResults(
            results.flatMap { r ->
                if (r.citations.isNotEmpty()) {
                    r.citations.map { c ->
                        WebLookupResult(
                            query = c.snippet.ifBlank { topic },
                            summary = c.snippet,
                            sourceUrl = c.url,
                            sourceTitle = c.title
                        )
                    }
                } else {
                    listOf(r)
                }
            },
            maxItems = 8
        )

        val mergedBody = buildString {
            appendLine("=== MULTI-ANGLE DEEP RESEARCH BRIEF: $topic ===")
            results.forEachIndexed { idx, res ->
                appendLine()
                appendLine("--- Research Angle ${idx + 1}: ${res.query} ---")
                appendLine(res.summary.take(2400))
            }
        }.trim()

        val topCitation = allCitations.firstOrNull()
        WebLookupResult(
            query = "/research $topic",
            summary = mergedBody,
            sourceUrl = topCitation?.url ?: results.first().sourceUrl,
            sourceTitle = topCitation?.title ?: "NOUS Deep Research ($topic)",
            citations = allCitations
        )
    }

    fun extractDomainFilter(query: String): String {
        val siteMatch = Regex("""\bsite:([a-zA-Z0-9.-]+\.[a-zA-Z]{2,})\b""", RegexOption.IGNORE_CASE).find(query)
        if (siteMatch != null) return siteMatch.groupValues[1]
        val fromMatch = Regex("""\b(?:only\s+from|filter\s+by|sources\s+from)\s+([a-zA-Z0-9.-]+\.[a-zA-Z]{2,})\b""", RegexOption.IGNORE_CASE).find(query)
        return fromMatch?.groupValues?.get(1).orEmpty()
    }

    fun isCitedOnlyRequest(query: String): Boolean {
        val lower = query.lowercase(Locale.ROOT)
        return listOf("cite sources", "with citations", "cited only", "strictly from sources", "verify with sources", "/research").any { lower.contains(it) }
    }

    fun formatSystemContext(result: WebLookupResult, domainFilter: String = "", citedOnly: Boolean = false): String {
        val effectiveDomain = domainFilter.ifBlank { extractDomainFilter(result.query) }
        val effectiveCitedOnly = citedOnly || isCitedOnlyRequest(result.query)
        val baseCitations = result.citations.ifEmpty {
            buildCitationsFromResults(listOf(result), maxItems = 4)
        }
        val filteredCitations = filterCitationsByDomain(baseCitations, effectiveDomain)
        val researchHeader = if (filteredCitations.isNotEmpty()) {
            buildResearchPromptHeader(result.query, filteredCitations, effectiveCitedOnly)
        } else {
            ""
        }
        val sourcesBlock = formatSourcesBlock(filteredCitations)
        val sourceLine = if (result.sourceUrl.isNotBlank()) "Source: ${result.sourceTitle} (${result.sourceUrl})" else "Source: ${result.sourceTitle}"
        return buildString {
            appendLine("[LIVE INTERNET SEARCH & WEBPAGE SCRAPE — YOU HAVE REAL-TIME INTERNET ACCESS]")
            appendLine("The NOUS app searched the live web and scraped page content for \"${result.query}\".")
            appendLine("IMPORTANT: Do NOT claim you lack internet access or tell the user to open a browser/app. Answer directly using the live web data below.")
            if (researchHeader.isNotBlank()) {
                appendLine()
                appendLine(researchHeader)
            }
            appendLine()
            appendLine("Extracted Research Context:")
            appendLine(result.summary)
            if (sourcesBlock.isNotBlank()) {
                appendLine()
                appendLine("Include a compact '## Sources' list at the end using the verified source URLs below:")
                append(sourcesBlock)
            } else {
                append(sourceLine)
            }
        }
    }
}
