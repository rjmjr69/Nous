package com.aetherai.app.agent

import com.aetherai.app.data.WebSearchHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.Dns
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.ByteArrayOutputStream
import java.net.InetAddress
import java.net.Proxy
import java.net.URI
import java.net.UnknownHostException
import java.security.MessageDigest
import java.util.concurrent.TimeUnit

/** A bounded, user-initiated capture. Retrieval is provenance, not independent fact verification. */
data class ResearchSourceCapture(
    val requestedUrl: String,
    val finalUrl: String,
    val title: String,
    val excerpt: String,
    val retrievedAtMillis: Long,
    val contentSha256: String,
    val isPartial: Boolean = false,
    val warning: String? = null
)

object ResearchSourceIntelligence {
    internal data class PreviewExcerpt(
        val text: String,
        val isPartial: Boolean,
        val warning: String?
    )

    /** Do not persist a warning-only capture over a previously useful source excerpt. */
    internal fun buildPreviewExcerpt(
        parsed: com.aetherai.app.data.HtmlReadableTextResult
    ): PreviewExcerpt? {
        val warning = when {
            parsed.inputTruncated -> "The HTML response exceeded the parser input limit."
            parsed.malformedInput -> "Malformed HTML prevented complete extraction; only safely extracted text is shown."
            else -> null
        }
        if (parsed.text.isBlank()) return null
        val excerpt = if (warning != null) {
            ("PARTIAL PREVIEW — $warning\n\n" + parsed.text).take(MAX_EXCERPT_CHARS)
        } else {
            parsed.text
        }
        return PreviewExcerpt(excerpt, warning != null, warning)
    }

    const val MAX_EXCERPT_CHARS = 1_800
    private const val MAX_RESPONSE_BYTES = 1_048_576
    private const val MAX_REDIRECTS = 4
    private val client = OkHttpClient.Builder()
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(12, TimeUnit.SECONDS)
        .callTimeout(20, TimeUnit.SECONDS)
        .followRedirects(false)
        .followSslRedirects(false)
        .build()

    /** A validated URL and the exact DNS answers that the connection must use. */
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
        if (scheme != "https" || uri.userInfo != null) return null
        if (uri.port != -1 && uri.port != 443) return null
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

    suspend fun retrieve(rawUrl: String, nowMillis: Long = System.currentTimeMillis()): ResearchSourceCapture? =
        withContext(Dispatchers.IO) {
            if (!ResearchWorkspacePolicy.isAllowedEvidenceUrl(rawUrl)) return@withContext null
            var currentUrl = rawUrl.trim()
            val deadlineNanos = System.nanoTime() + TimeUnit.SECONDS.toNanos(20)
            repeat(MAX_REDIRECTS + 1) { redirectCount ->
                if (deadlineNanos - System.nanoTime() <= 0L) return@withContext null
                val target = resolveSafeFetchTarget(currentUrl) ?: return@withContext null
                val remainingNanos = deadlineNanos - System.nanoTime()
                if (remainingNanos <= 0L) return@withContext null
                val request = runCatching {
                    Request.Builder().url(currentUrl)
                        .header("User-Agent", "NOUS-Research/1.0 (Android; owner-initiated source preview)")
                        .header("Accept", "text/html,application/xhtml+xml,text/plain;q=0.9")
                        .get().build()
                }.getOrNull() ?: return@withContext null
                val outcome = runCatching {
                    client.newBuilder()
                        .callTimeout(remainingNanos, TimeUnit.NANOSECONDS)
                        .proxy(Proxy.NO_PROXY)
                        .dns(pinnedDns(target.host, target.addresses))
                        .build()
                        .newCall(request).execute().use { response ->
                        if (response.code in 300..399) {
                            val location = response.header("Location") ?: return@use FetchOutcome.Stop
                            val next = runCatching { URI(currentUrl).resolve(location).toString() }.getOrNull()
                                ?: return@use FetchOutcome.Stop
                            FetchOutcome.Redirect(next)
                        } else {
                            if (!response.isSuccessful) return@use FetchOutcome.Stop
                            val body = response.body ?: return@use FetchOutcome.Stop
                            val type = body.contentType()?.type?.lowercase().orEmpty()
                            val subtype = body.contentType()?.subtype?.lowercase().orEmpty()
                            if (type !in setOf("text", "application") ||
                                (type == "application" && subtype !in setOf("xhtml+xml", "xml"))) return@use FetchOutcome.Stop
                            if (body.contentLength() > MAX_RESPONSE_BYTES) return@use FetchOutcome.Stop
                            val bytes = body.byteStream().use { input ->
                                val output = ByteArrayOutputStream()
                                val buffer = ByteArray(8_192)
                                var total = 0
                                var exceeded = false
                                while (true) {
                                    val count = input.read(buffer)
                                    if (count < 0) break
                                    total += count
                                    if (total > MAX_RESPONSE_BYTES) { exceeded = true; break }
                                    output.write(buffer, 0, count)
                                }
                                if (exceeded) null else output.toByteArray()
                            }
                            if (bytes == null) return@use FetchOutcome.Stop
                            val html = String(bytes, Charsets.UTF_8)
                            val title = Regex("(?is)<title[^>]*>(.*?)</title>").find(html)?.groupValues?.get(1)
                                ?.replace(Regex("<[^>]+>"), " ")?.replace(Regex("\\s+"), " ")?.trim().orEmpty()
                                .ifBlank { currentUrl }
                            val parsed = WebSearchHelper.htmlToReadableTextWithStatus(html, MAX_EXCERPT_CHARS)
                            val preview = buildPreviewExcerpt(parsed) ?: return@use FetchOutcome.Stop
                            FetchOutcome.Content(
                                currentUrl,
                                title,
                                preview.text,
                                isPartial = preview.isPartial,
                                warning = preview.warning
                            )
                        }
                    }
                }.getOrNull() ?: return@withContext null
                when (outcome) {
                    is FetchOutcome.Redirect -> {
                        if (redirectCount >= MAX_REDIRECTS) return@withContext null
                        currentUrl = outcome.url
                    }
                    is FetchOutcome.Content -> {
                        val digest = MessageDigest.getInstance("SHA-256")
                            .digest(outcome.excerpt.toByteArray(Charsets.UTF_8))
                            .joinToString("") { byte -> "%02x".format(byte.toInt() and 0xff) }
                        return@withContext ResearchSourceCapture(
                            requestedUrl = rawUrl.trim(), finalUrl = outcome.url,
                            title = outcome.title.take(ResearchWorkspacePolicy.MAX_TITLE_LENGTH),
                            excerpt = outcome.excerpt,
                            retrievedAtMillis = nowMillis,
                            contentSha256 = digest,
                            isPartial = outcome.isPartial,
                            warning = outcome.warning
                        )
                    }
                    FetchOutcome.Stop -> return@withContext null
                }
            }
            null
        }

    private sealed interface FetchOutcome {
        data class Redirect(val url: String) : FetchOutcome
        data class Content(
            val url: String,
            val title: String,
            val excerpt: String,
            val isPartial: Boolean = false,
            val warning: String? = null
        ) : FetchOutcome
        data object Stop : FetchOutcome
    }
}
