package com.aetherai.app.data

import android.content.Context
import android.content.Intent
import java.util.Locale

data class SocialPlatformSpec(
    val id: String,
    val name: String,
    val packageName: String
)

/**
 * Small native-share adapter for social destinations.
 *
 * NOUS does not host social logins, store social cookies, scrape authenticated
 * pages, or embed a social-network browser. Publishing remains an owner action
 * in the destination app or Android Sharesheet.
 */
object SocialHubHelper {
    val platforms: List<SocialPlatformSpec> = listOf(
        SocialPlatformSpec("x", "X (Twitter)", "com.twitter.android"),
        SocialPlatformSpec("reddit", "Reddit", "com.reddit.frontpage"),
        SocialPlatformSpec("instagram", "Instagram", "com.instagram.android"),
        SocialPlatformSpec("facebook", "Facebook", "com.facebook.katana"),
        SocialPlatformSpec("tiktok", "TikTok", "com.zhiliaoapp.musically"),
        SocialPlatformSpec("threads", "Threads", "com.instagram.barcelona"),
        SocialPlatformSpec("bluesky", "Bluesky", "xyz.blueskyweb.app"),
        SocialPlatformSpec("linkedin", "LinkedIn", "com.linkedin.android")
    )

    fun findPlatform(query: String): SocialPlatformSpec? {
        val q = query.lowercase(Locale.ROOT).trim()
        return platforms.firstOrNull { platform ->
            q == platform.id ||
                q.contains(platform.id) ||
                q.contains(platform.name.lowercase(Locale.ROOT)) ||
                (platform.id == "x" && q.contains("twitter"))
        }
    }

    fun shareToSocialPlatform(context: Context, platformQuery: String?, postText: String): Pair<Boolean, String> {
        val cleanText = postText.trim()
        if (cleanText.isBlank()) return false to "Post text cannot be empty."
        val platform = platformQuery?.let { findPlatform(it) }
        if (platform != null) {
            val targeted = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, cleanText)
                setPackage(platform.packageName)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            if (runCatching { context.startActivity(targeted) }.isSuccess) {
                return true to "Opened ${platform.name} with your draft. Review and publish it in that app."
            }
        }
        val chooser = Intent.createChooser(
            Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, cleanText)
            },
            if (platform != null) "Share to ${platform.name}" else "Share post"
        ).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
        return if (runCatching { context.startActivity(chooser) }.isSuccess) {
            true to "Opened Android's share sheet. Choose where to share your draft."
        } else {
            false to "Could not launch a share target on this device."
        }
    }

    fun parseSocialPostCommand(prompt: String): Pair<String?, String>? {
        val trimmed = prompt.trim()
        val regex = Regex(
            "^(?:post|publish|share|tweet)\\s+(?:to|on)\\s+([a-zA-Z0-9_()\\s-]+?)\\s*:\\s*(.+)$",
            setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)
        )
        val genericRegex = Regex(
            "^(?:post|share)\\s+to\\s+social(?:\\s+media)?\\s*:\\s*(.+)$",
            setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)
        )
        genericRegex.find(trimmed)?.let { match ->
            val body = match.groupValues[1].trim()
            if (body.isNotBlank()) return null to body
        }
        regex.find(trimmed)?.let { match ->
            val platform = match.groupValues[1].trim()
            val body = match.groupValues[2].trim()
            if (body.isNotBlank()) return platform to body
        }
        return null
    }
}
