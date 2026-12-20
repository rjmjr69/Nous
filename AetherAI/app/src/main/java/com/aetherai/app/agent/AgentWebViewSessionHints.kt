package com.aetherai.app.agent

import android.webkit.CookieManager
import java.net.URI

/**
 * WebView cookie presence is a convenience hint only. It does not authenticate an account.
 * Custom Tabs use the external browser's cookie jar and are intentionally not inspected here.
 * Raw cookie values are never returned, persisted, copied, or logged.
 */
object AgentBrowserSessionPolicy {
    fun canonicalHttpsOrigin(value: String): String? = runCatching {
        val uri = URI(value)
        require(uri.isAbsolute && uri.scheme.equals("https", true) && !uri.host.isNullOrBlank())
        require(uri.rawUserInfo == null && uri.rawQuery == null && uri.rawFragment == null)
        require(uri.path.isNullOrEmpty() || uri.path == "/")
        val port = if (uri.port == -1 || uri.port == 443) "" else ":${uri.port}"
        "https://${uri.host.lowercase()}$port"
    }.getOrNull()

    /** A cookie may justify offering a return-to-site prompt, never skipping identity checks. */
    fun shouldOfferReturnPrompt(ownerSessionActive: Boolean, webViewCookiePresent: Boolean): Boolean =
        ownerSessionActive && webViewCookiePresent
}

class AgentWebViewSessionHints {
    fun hasStoredWebViewCookies(origin: String): Boolean {
        val canonical = AgentBrowserSessionPolicy.canonicalHttpsOrigin(origin) ?: return false
        // Keep the cookie string in this stack frame only; never expose or log it.
        return !CookieManager.getInstance().getCookie(canonical).isNullOrBlank()
    }

    fun flushAfterSuccessfulSignIn() {
        CookieManager.getInstance().flush()
    }
}
