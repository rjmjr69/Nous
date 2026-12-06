package com.aetherai.app

import com.aetherai.app.data.ChatMessage
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class ExportFormat(val label: String, val extension: String, val mimeType: String) {
    MARKDOWN("Markdown (.md)", "md", "text/markdown"),
    HTML_REPORT("HTML Report (.html)", "html", "text/html"),
    JSON("JSON (.json)", "json", "application/json"),
    PLAIN_TEXT("Plain Text (.txt)", "txt", "text/plain")
}

object ConversationExporter {
    fun formatConversation(
        title: String,
        messages: List<ChatMessage>,
        format: ExportFormat
    ): String {
        val safeTitle = title.ifBlank { "NOUS Conversation" }
        val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US)

        return when (format) {
            ExportFormat.HTML_REPORT -> buildString {
                fun escHtml(s: String): String = s
                    .replace("&", "&amp;")
                    .replace("<", "&lt;")
                    .replace(">", "&gt;")
                    .replace("\"", "&quot;")
                appendLine("<!DOCTYPE html><html><head><meta charset=\"utf-8\">")
                appendLine("<meta name=\"viewport\" content=\"width=device-width,initial-scale=1\">")
                appendLine("<title>${escHtml(safeTitle)}</title>")
                appendLine("<style>body{font-family:system-ui,-apple-system,sans-serif;background:#090d16;color:#e2e8f0;max-width:860px;margin:24px auto;padding:0 16px;line-height:1.6}h1{color:#c084fc}.msg{background:#111827;border:1px solid #1f2937;border-radius:12px;padding:14px 16px;margin:12px 0}.user{border-left:4px solid #38bdf8}.ai{border-left:4px solid #a855f7}.meta{font-size:12px;color:#94a3b8;margin-bottom:6px;font-weight:600}pre{background:#030712;padding:10px;border-radius:8px;overflow-x:auto}img{max-width:100%;border-radius:10px;margin-top:8px}</style>")
                appendLine("</head><body>")
                appendLine("<h1>${escHtml(safeTitle)}</h1>")
                appendLine("<p class=\"meta\">Exported from NOUS on ${escHtml(dateFormat.format(Date()))}</p>")
                messages.forEach { msg ->
                    val role = if (msg.fromUser) "You" else "NOUS"
                    val cls = if (msg.fromUser) "msg user" else "msg ai"
                    val time = dateFormat.format(Date(msg.timestamp))
                    appendLine("<div class=\"$cls\"><div class=\"meta\">$role · ${escHtml(time)}</div>")
                    appendLine("<div>${escHtml(msg.text).replace("\n", "<br>")}</div>")
                    msg.images.filter { it.mimeType.startsWith("image/") && it.dataBase64.isNotBlank() }.forEach { img ->
                        appendLine("<img src=\"data:${escHtml(img.mimeType)};base64,${img.dataBase64}\" alt=\"Attachment\"/>")
                    }
                    appendLine("</div>")
                }
                appendLine("</body></html>")
            }

            ExportFormat.MARKDOWN -> buildString {
                appendLine("# $safeTitle")
                appendLine()
                appendLine("_Exported from NOUS on ${dateFormat.format(Date())}_")
                appendLine()
                messages.forEach { msg ->
                    val role = if (msg.fromUser) "User" else "NOUS"
                    val time = dateFormat.format(Date(msg.timestamp))
                    appendLine("### $role ($time)")
                    if (msg.images.isNotEmpty()) {
                        val labels = msg.images.mapIndexed { idx, att ->
                            att.label.ifBlank { "Attachment ${idx + 1} (${att.mimeType})" }
                        }
                        appendLine("_Attachments: ${labels.joinToString(", ")}_")
                        appendLine()
                    }
                    appendLine(msg.text)
                    appendLine()
                    appendLine("---")
                    appendLine()
                }
            }.trimEnd()

            ExportFormat.PLAIN_TEXT -> buildString {
                appendLine(safeTitle.uppercase(Locale.US))
                appendLine("Exported: ${dateFormat.format(Date())}")
                appendLine("========================================")
                appendLine()
                messages.forEach { msg ->
                    val role = if (msg.fromUser) "You" else "NOUS"
                    val time = dateFormat.format(Date(msg.timestamp))
                    appendLine("[$time] $role:")
                    if (msg.images.isNotEmpty()) {
                        val labels = msg.images.mapIndexed { idx, att ->
                            att.label.ifBlank { "Attachment ${idx + 1} (${att.mimeType})" }
                        }
                        appendLine("(Attachments: ${labels.joinToString(", ")})")
                    }
                    appendLine(msg.text)
                    appendLine()
                }
            }.trimEnd()

            ExportFormat.JSON -> {
                val root = JSONObject()
                    .put("title", safeTitle)
                    .put("exportedAt", System.currentTimeMillis())
                val arr = JSONArray()
                messages.forEach { msg ->
                    val obj = JSONObject()
                        .put("id", msg.id)
                        .put("role", if (msg.fromUser) "user" else "assistant")
                        .put("text", msg.text)
                        .put("timestamp", msg.timestamp)
                    if (msg.images.isNotEmpty()) {
                        val attachments = JSONArray()
                        msg.images.forEach { att ->
                            attachments.put(
                                JSONObject()
                                    .put("mimeType", att.mimeType)
                                    .put("label", att.label)
                            )
                        }
                        obj.put("attachments", attachments)
                    }
                    arr.put(obj)
                }
                root.put("messages", arr).toString(2)
            }
        }
    }

    fun suggestedFileName(title: String, format: ExportFormat): String {
        val slug = title.lowercase(Locale.US)
            .replace(Regex("[^a-z0-9]+"), "-")
            .trim('-')
            .take(40)
            .ifBlank { "nous-chat" }
        return "$slug.${format.extension}"
    }

    fun buildWorkspaceBundleJson(
        conversationsJson: String,
        triggerRulesJson: String,
        settingsJson: String
    ): String {
        val root = JSONObject()
            .put("format", "nous-workspace-bundle-v1")
            .put("exportedAt", System.currentTimeMillis())
            .put("conversations", runCatching { JSONArray(conversationsJson) }.getOrElse { JSONArray() })
            .put("triggerRules", runCatching { JSONArray(triggerRulesJson) }.getOrElse { JSONArray() })
            .put("settings", runCatching { JSONObject(settingsJson) }.getOrElse { JSONObject() })
        return root.toString(2)
    }
}
