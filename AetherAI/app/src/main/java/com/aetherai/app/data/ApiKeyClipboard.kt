package com.aetherai.app.data

import android.content.ClipboardManager
import android.content.Context

/** Helpers for filling in an API key from the clipboard after the user copies it from a provider's website. */
object ApiKeyClipboard {
    // Google AI Studio keys start with "AIza" followed by 35 URL-safe characters.
    private val geminiKey = Regex("AIza[0-9A-Za-z_\\-]{35}")

    fun extractGeminiKey(text: String?): String? =
        text?.let { geminiKey.find(it)?.value }

    fun readClipboardText(context: Context): String? {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return null
        val clip = clipboard.primaryClip?.takeIf { it.itemCount > 0 } ?: return null
        return clip.getItemAt(0)?.coerceToText(context)?.toString()
    }
}
