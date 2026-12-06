package com.aetherai.app

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.speech.RecognizerIntent
import android.util.TypedValue
import android.view.View
import android.widget.RemoteViews

internal fun resolveWidgetBackgroundColor(prefs: android.content.SharedPreferences): Int {
    val hex = prefs.getString("widget_bg_color", "#121622") ?: "#121622"
    val alphaPct = (prefs.getString("widget_bg_alpha", "92")?.toIntOrNull() ?: 92).coerceIn(15, 100)
    val base = runCatching { Color.parseColor(hex) }.getOrDefault(Color.parseColor("#121622"))
    val alphaByte = ((alphaPct / 100f) * 255f).toInt().coerceIn(0, 255)
    return Color.argb(alphaByte, Color.red(base), Color.green(base), Color.blue(base))
}

internal fun resolveWidgetFontColor(prefs: android.content.SharedPreferences, fallbackHex: String): Int {
    val hex = prefs.getString("widget_font_color", "")?.trim().orEmpty()
    val chosen = if (hex.isNotEmpty()) hex else fallbackHex
    return runCatching { Color.parseColor(chosen) }.getOrDefault(Color.parseColor(fallbackHex))
}

internal fun resolveWidgetScaleFactor(prefs: android.content.SharedPreferences): Float {
    val presetScale = when ((prefs.getString("widget_size_preset", "normal") ?: "normal").lowercase()) {
        "compact" -> 0.85f
        "large" -> 1.25f
        else -> 1.0f
    }
    val customPct = (prefs.getString("widget_scale_pct", "")?.toIntOrNull() ?: 100).coerceIn(75, 150)
    return (presetScale * (customPct / 100f)).coerceIn(0.75f, 1.5f)
}

class NousQuickChatWidgetProvider : AppWidgetProvider() {

    override fun onAppWidgetOptionsChanged(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: Bundle
    ) {
        super.onAppWidgetOptionsChanged(context, appWidgetManager, appWidgetId, newOptions)
        onUpdate(context, appWidgetManager, intArrayOf(appWidgetId))
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == ACTION_TOGGLE_BUBBLE) {
            val prefs = context.getSharedPreferences("aether_prefs", Context.MODE_PRIVATE)
            val current = prefs.getBoolean("widget_bubble_expanded", false)
            prefs.edit().putBoolean("widget_bubble_expanded", !current).apply()
            val mgr = AppWidgetManager.getInstance(context)
            val ids = mgr.getAppWidgetIds(android.content.ComponentName(context, NousQuickChatWidgetProvider::class.java))
            onUpdate(context, mgr, ids)
        }
    }

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        val prefs = context.getSharedPreferences("aether_prefs", Context.MODE_PRIVATE)
        val bgColor = resolveWidgetBackgroundColor(prefs)
        val fontColor = resolveWidgetFontColor(prefs, "#F4F6FB")
        val scale = resolveWidgetScaleFactor(prefs)
        val bubbleExpanded = prefs.getBoolean("widget_bubble_expanded", false)
        val provider = (prefs.getString("provider", "gemini") ?: "gemini").uppercase()
        val preset = (prefs.getString("personality_preset", "assistant") ?: "assistant").replaceFirstChar { it.uppercase() }

        appWidgetIds.forEach { appWidgetId ->
            val opts = appWidgetManager.getAppWidgetOptions(appWidgetId)
            val minWidthDp = opts?.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 180) ?: 180
            val minHeightDp = opts?.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 56) ?: 56
            val sizeBoost = when {
                minWidthDp >= 280 || minHeightDp >= 120 -> 1.12f
                minWidthDp <= 140 || minHeightDp <= 48 -> 0.88f
                else -> 1.0f
            }
            val effectiveScale = (scale * sizeBoost).coerceIn(0.75f, 1.6f)
            val padPx = (12f * effectiveScale * context.resources.displayMetrics.density).toInt().coerceAtLeast(6)

            val openChatIntent = Intent(context, MainActivity::class.java).apply {
                putExtra("open_chat_bubble", true)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val openChatPending = PendingIntent.getActivity(
                context,
                appWidgetId * 10 + 1,
                openChatIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val voiceIntent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak to NOUS")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            val voicePending = PendingIntent.getActivity(
                context,
                appWidgetId * 10 + 2,
                voiceIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val toggleBubbleIntent = Intent(context, NousQuickChatWidgetProvider::class.java).apply {
                action = ACTION_TOGGLE_BUBBLE
            }
            val toggleBubblePending = PendingIntent.getBroadcast(
                context,
                appWidgetId * 10 + 4,
                toggleBubbleIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val views = RemoteViews(context.packageName, R.layout.widget_nous_quick_chat).apply {
                setImageViewResource(R.id.widget_logo_icon, R.drawable.ic_launcher_foreground)
                setInt(R.id.widget_quick_chat_root, "setBackgroundColor", bgColor)
                setViewPadding(R.id.widget_quick_chat_root, padPx, padPx, padPx, padPx)
                setTextColor(R.id.widget_open_chat_btn, fontColor)
                setTextViewTextSize(R.id.widget_open_chat_btn, TypedValue.COMPLEX_UNIT_SP, 13f * effectiveScale)
                setTextViewTextSize(R.id.widget_voice_btn, TypedValue.COMPLEX_UNIT_SP, 13f * effectiveScale)
                setOnClickPendingIntent(R.id.widget_logo_icon, toggleBubblePending)
                setOnClickPendingIntent(R.id.widget_open_chat_btn, openChatPending)
                setOnClickPendingIntent(R.id.widget_voice_btn, voicePending)
                setViewVisibility(R.id.widget_chat_bubble_panel, if (bubbleExpanded) View.VISIBLE else View.GONE)
                setTextViewText(R.id.widget_bubble_title, "NOUS Chat Bubble · $provider ($preset)")
                setTextViewTextSize(R.id.widget_bubble_title, TypedValue.COMPLEX_UNIT_SP, 13f * effectiveScale)
                setTextViewText(
                    R.id.widget_bubble_body,
                    "Tap to open larger chat bubble in NOUS, or tap Voice to speak."
                )
                setTextViewTextSize(R.id.widget_bubble_body, TypedValue.COMPLEX_UNIT_SP, 12f * effectiveScale)
                setOnClickPendingIntent(R.id.widget_chat_bubble_panel, openChatPending)
            }
            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }

    companion object {
        const val ACTION_TOGGLE_BUBBLE = "com.aetherai.app.action.TOGGLE_WIDGET_CHAT_BUBBLE"
    }
}

class NousStatusWidgetProvider : AppWidgetProvider() {

    override fun onAppWidgetOptionsChanged(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: Bundle
    ) {
        super.onAppWidgetOptionsChanged(context, appWidgetManager, appWidgetId, newOptions)
        onUpdate(context, appWidgetManager, intArrayOf(appWidgetId))
    }

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        val prefs = context.getSharedPreferences("aether_prefs", Context.MODE_PRIVATE)
        val provider = (prefs.getString("provider", "gemini") ?: "gemini").uppercase()
        val preset = (prefs.getString("personality_preset", "assistant") ?: "assistant").replaceFirstChar { it.uppercase() }
        val attitude = (prefs.getString("attitude_style", "balanced") ?: "balanced").replaceFirstChar { it.uppercase() }
        val bgColor = resolveWidgetBackgroundColor(prefs)
        val primaryFont = resolveWidgetFontColor(prefs, "#5CE1E6")
        val secondaryFont = resolveWidgetFontColor(prefs, "#C9D1E5")
        val scale = resolveWidgetScaleFactor(prefs)

        appWidgetIds.forEach { appWidgetId ->
            val opts = appWidgetManager.getAppWidgetOptions(appWidgetId)
            val minWidthDp = opts?.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 180) ?: 180
            val minHeightDp = opts?.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 64) ?: 64
            val sizeBoost = when {
                minWidthDp >= 280 || minHeightDp >= 120 -> 1.15f
                minWidthDp <= 140 || minHeightDp <= 52 -> 0.88f
                else -> 1.0f
            }
            val effectiveScale = (scale * sizeBoost).coerceIn(0.75f, 1.6f)
            val padPx = (14f * effectiveScale * context.resources.displayMetrics.density).toInt().coerceAtLeast(8)

            val openIntent = Intent(context, MainActivity::class.java).apply {
                putExtra("open_chat_bubble", true)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val openPending = PendingIntent.getActivity(
                context,
                appWidgetId * 10 + 3,
                openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val views = RemoteViews(context.packageName, R.layout.widget_nous_status).apply {
                setImageViewResource(R.id.widget_status_logo, R.drawable.ic_launcher_foreground)
                setInt(R.id.widget_status_root, "setBackgroundColor", bgColor)
                setViewPadding(R.id.widget_status_root, padPx, padPx, padPx, padPx)
                setTextViewText(R.id.widget_status_provider, "$provider · $preset")
                setTextColor(R.id.widget_status_provider, primaryFont)
                setTextViewTextSize(R.id.widget_status_provider, TypedValue.COMPLEX_UNIT_SP, 13f * effectiveScale)
                setTextViewText(R.id.widget_status_tone, "Tone: $attitude · Tap for chat bubble")
                setTextColor(R.id.widget_status_tone, secondaryFont)
                setTextViewTextSize(R.id.widget_status_tone, TypedValue.COMPLEX_UNIT_SP, 11f * effectiveScale)
                setOnClickPendingIntent(R.id.widget_status_root, openPending)
            }
            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}

internal fun refreshAllNousWidgets(context: Context) {
    runCatching {
        val mgr = AppWidgetManager.getInstance(context)
        val quickIds = mgr.getAppWidgetIds(android.content.ComponentName(context, NousQuickChatWidgetProvider::class.java))
        if (quickIds.isNotEmpty()) {
            NousQuickChatWidgetProvider().onUpdate(context, mgr, quickIds)
        }
        val statusIds = mgr.getAppWidgetIds(android.content.ComponentName(context, NousStatusWidgetProvider::class.java))
        if (statusIds.isNotEmpty()) {
            NousStatusWidgetProvider().onUpdate(context, mgr, statusIds)
        }
    }
}
