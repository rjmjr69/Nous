package com.aetherai.app.data

import android.content.ClipData
import android.content.ClipDescription
import android.content.ClipboardManager
import android.content.Context
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.PersistableBundle

/**
 * Short-lived clipboard handoff for the owner-authorized Penpot MCP bearer token.
 * The token is never persisted by this helper and is cleared only while our clip is current.
 */
object PenpotMcpClipboard {
    const val CLIP_LABEL = "Penpot MCP key"
    const val CLEAR_AFTER_MILLIS = 60_000L

    fun copy(context: Context, token: String): Boolean = runCatching {
        if (token.isBlank() || token.length > 4096) return@runCatching false
        val appContext = context.applicationContext
        val clipboard = appContext.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
            ?: return@runCatching false
        val clip = ClipData.newPlainText(CLIP_LABEL, token)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            clip.description.extras = PersistableBundle().apply {
                putBoolean(ClipDescription.EXTRA_IS_SENSITIVE, true)
            }
        }
        clipboard.setPrimaryClip(clip)
        Handler(Looper.getMainLooper()).postDelayed(
            { clearIfOwned(appContext, token) },
            CLEAR_AFTER_MILLIS
        )
        true
    }.getOrDefault(false)

    /** Clear only our labeled key clip, and when supplied, only if the exact key still matches. */
    fun clearIfOwned(context: Context, expectedToken: String? = null) {
        val clipboard = context.applicationContext
            .getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return
        val label = clipboard.primaryClipDescription?.label?.toString()
        val currentText = clipboard.primaryClip?.takeIf { it.itemCount > 0 }
            ?.getItemAt(0)?.text?.toString()
        val owned = if (expectedToken == null) {
            label == CLIP_LABEL
        } else {
            matchesOwnedClip(label, currentText, expectedToken)
        }
        if (!owned) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            clipboard.clearPrimaryClip()
        } else {
            clipboard.setPrimaryClip(ClipData.newPlainText("", ""))
        }
    }

    internal fun matchesOwnedClip(
        label: String?,
        text: String?,
        expectedToken: String
    ): Boolean = label == CLIP_LABEL && expectedToken.isNotBlank() && text == expectedToken
}
