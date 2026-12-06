package com.aetherai.app.data

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.webkit.CookieManager
import android.webkit.WebViewClient
import android.webkit.WebView
import android.webkit.WebSettings
import android.webkit.WebResourceRequest
import android.webkit.WebChromeClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import java.util.Locale
import java.util.concurrent.TimeUnit

data class SocialPlatformSpec(
    val id: String,
    val name: String,
    val loginUrl: String,
    val composeUrl: String,
    val packageName: String,
    val supportsDirectWebCompose: Boolean = true
)

object SocialHubHelper {
    val platforms: List<SocialPlatformSpec> = listOf(
        SocialPlatformSpec("x", "X (Twitter)", "https://x.com/i/flow/login", "https://x.com/intent/post?text=", "com.twitter.android"),
        SocialPlatformSpec("reddit", "Reddit", "https://www.reddit.com/login/", "https://www.reddit.com/submit?title=", "com.reddit.frontpage"),
        SocialPlatformSpec("instagram", "Instagram", "https://www.instagram.com/accounts/login/", "https://www.instagram.com/", "com.instagram.android", false),
        SocialPlatformSpec("facebook", "Facebook", "https://m.facebook.com/login/", "https://www.facebook.com/sharer/sharer.php?quote=", "com.facebook.katana"),
        SocialPlatformSpec("tiktok", "TikTok", "https://www.tiktok.com/login", "https://www.tiktok.com/upload", "com.zhiliaoapp.musically", false),
        SocialPlatformSpec("threads", "Threads", "https://www.threads.net/login", "https://www.threads.net/intent/post?text=", "com.instagram.barcelona"),
        SocialPlatformSpec("bluesky", "Bluesky", "https://bsky.app/", "https://bsky.app/intent/compose?text=", "xyz.blueskyweb.app"),
        SocialPlatformSpec("linkedin", "LinkedIn", "https://www.linkedin.com/login", "https://www.linkedin.com/feed/?shareActive=true&text=", "com.linkedin.android")
    )


    private val socialBrowserAllowedHosts = setOf(
        "x.com", "twitter.com", "reddit.com", "instagram.com", "facebook.com",
        "tiktok.com", "threads.net", "bsky.app", "linkedin.com",
        "accounts.google.com", "appleid.apple.com", "login.microsoftonline.com"
    )

    fun isAllowedBrowserNavigation(rawUrl: String): Boolean {
        val uri = runCatching { java.net.URI(rawUrl) }.getOrNull() ?: return false
        if (!uri.scheme.equals("https", ignoreCase = true)) return false
        if (uri.rawUserInfo != null || uri.rawFragment != null) return false
        if (uri.port != -1 && uri.port != 443) return false
        val host = uri.host?.lowercase(Locale.ROOT) ?: return false
        return socialBrowserAllowedHosts.any { host == it || host.endsWith(".$it") }
    }

    @SuppressLint("SetJavaScriptEnabled")
    fun configureSecureSocialWebView(webView: WebView, initialUrl: String) {
        require(isAllowedBrowserNavigation(initialUrl)) { "Social browser URL is not on the HTTPS allowlist." }
        CookieManager.getInstance().setAcceptCookie(true)
        CookieManager.getInstance().setAcceptThirdPartyCookies(webView, false)
        webView.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            allowFileAccess = false
            allowContentAccess = false
            mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
            javaScriptCanOpenWindowsAutomatically = false
            setSupportMultipleWindows(false)
            safeBrowsingEnabled = true
            userAgentString = "Mozilla/5.0 (Linux; Android 14; Pixel 8) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Mobile Safari/537.36"
        }
        webView.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                val url = request?.url?.toString() ?: return true
                return request.isForMainFrame && !isAllowedBrowserNavigation(url)
            }
        }
        webView.webChromeClient = WebChromeClient()
        webView.loadUrl(initialUrl)
    }

    private val client = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(18, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()

    fun findPlatform(query: String): SocialPlatformSpec? {
        val q = query.lowercase(Locale.ROOT).trim()
        return platforms.firstOrNull { spec ->
            q == spec.id ||
                q.contains(spec.id) ||
                q.contains(spec.name.lowercase(Locale.ROOT)) ||
                (spec.id == "x" && (q.contains("twitter") || q == "x"))
        }
    }

    fun getSessionCookieHeader(url: String): String =
        runCatching { CookieManager.getInstance()?.getCookie(url).orEmpty() }.getOrDefault("")

    fun hasActiveSessionForPlatform(spec: SocialPlatformSpec): Boolean =
        getSessionCookieHeader(spec.loginUrl).isNotBlank()

    fun clearAllSocialSessions() {
        runCatching {
            val cm = CookieManager.getInstance()
            cm?.removeAllCookies(null)
            cm?.flush()
        }
    }

    suspend fun scrapeWithSessionCookies(url: String, maxChars: Int = 3200): WebLookupResult? = withContext(Dispatchers.IO) {
        val normalized = WebSearchHelper.normalizeTargetUrl(url)
        if (!normalized.startsWith("http://", true) && !normalized.startsWith("https://", true)) return@withContext null
        val cookieHeader = getSessionCookieHeader(normalized)
        runCatching {
            val builder = Request.Builder()
                .url(normalized)
                .header("User-Agent", "Mozilla/5.0 (Linux; Android 14; Pixel 8) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Mobile Safari/537.36")
                .header("Accept", "text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8")
                .header("Accept-Language", "en-US,en;q=0.9")
            if (cookieHeader.isNotBlank()) {
                builder.header("Cookie", cookieHeader)
            }
            client.newCall(builder.get().build()).execute().use { resp ->
                if (!resp.isSuccessful) return@use null
                val body = resp.body?.string().orEmpty()
                if (body.isBlank()) return@use null
                val titleMatch = Regex("(?is)<title[^>]*>(.*?)</title>").find(body)
                val pageTitle = titleMatch?.groupValues?.get(1)
                    ?.replace(Regex("<[^>]+>"), " ")
                    ?.replace(Regex("\\s+"), " ")
                    ?.trim()
                    .orEmpty()
                    .ifBlank { normalized }
                val readable = WebSearchHelper.htmlToReadableText(body, maxChars = maxChars)
                if (readable.isBlank()) return@use null
                WebLookupResult(
                    query = normalized,
                    summary = readable,
                    sourceUrl = normalized,
                    sourceTitle = if (cookieHeader.isNotBlank()) "$pageTitle (Authenticated Session)" else pageTitle
                )
            }
        }.getOrNull()
    }

    fun buildComposeUrl(spec: SocialPlatformSpec, postText: String): String {
        val encoded = URLEncoder.encode(postText.trim(), StandardCharsets.UTF_8.name())
        return if (spec.supportsDirectWebCompose) "${spec.composeUrl}$encoded" else spec.composeUrl
    }

    fun shareToSocialPlatform(context: Context, platformQuery: String?, postText: String): Pair<Boolean, String> {
        val cleanText = postText.trim()
        if (cleanText.isBlank()) return false to "Post text cannot be empty."
        val spec = platformQuery?.let { findPlatform(it) }
        if (spec != null) {
            val targeted = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, cleanText)
                setPackage(spec.packageName)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            if (runCatching { context.startActivity(targeted) }.isSuccess) {
                return true to "Opened ${spec.name} app with your drafted post ready to publish."
            }
        }
        val chooser = Intent.createChooser(
            Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, cleanText)
            },
            if (spec != null) "Post to ${spec.name}" else "Post to Social Media"
        ).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
        return if (runCatching { context.startActivity(chooser) }.isSuccess) {
            true to "Opened share sheet to publish your post to ${spec?.name ?: "your social media app"}."
        } else {
            false to "Could not launch a social media share target on this device."
        }
    }

    fun parseSocialPostCommand(prompt: String): Pair<String?, String>? {
        val trimmed = prompt.trim()
        val regex = Regex("^(?:post|publish|share|tweet)\\s+(?:to|on)\\s+([a-zA-Z0-9_()\\s-]+?)\\s*:\\s*(.+)$", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL))
        val genericRegex = Regex("^(?:post|share)\\s+to\\s+social(?:\\s+media)?\\s*:\\s*(.+)$", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL))
        genericRegex.find(trimmed)?.let { m ->
            val body = m.groupValues[1].trim()
            if (body.isNotBlank()) return null to body
        }
        regex.find(trimmed)?.let { m ->
            val platform = m.groupValues[1].trim()
            val body = m.groupValues[2].trim()
            if (body.isNotBlank()) return platform to body
        }
        return null
    }

    fun sanitizeScrapedPreview(rawText: String, maxChars: Int = 2400): String {
        val redacted = NousSecurityHardening.redactPersonalData(rawText)
        return redacted.replace(Regex("\\s+"), " ").trim().take(maxChars)
    }
}
