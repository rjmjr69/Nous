package com.aetherai.app.data

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.webkit.WebView
import android.webkit.WebViewClient
import android.webkit.WebSettings
import androidx.core.content.FileProvider
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object CodeCanvasExporter {

    private val previewableLanguages = setOf(
        "html", "htm", "svg", "xml", "css", "js", "javascript", "xhtml", "markdown", "md"
    )

    fun isPreviewable(language: String, code: String): Boolean {
        val norm = language.trim().lowercase(Locale.US)
        if (norm in previewableLanguages) return true
        val trimmed = code.trimStart()
        return trimmed.startsWith("<!DOCTYPE html", ignoreCase = true) ||
            trimmed.startsWith("<html", ignoreCase = true) ||
            trimmed.startsWith("<svg", ignoreCase = true) ||
            (trimmed.startsWith("<div", ignoreCase = true) && trimmed.contains("</"))
    }

    fun fileExtensionForLanguage(language: String, code: String = ""): String {
        return when (language.trim().lowercase(Locale.US)) {
            "html", "htm", "xhtml" -> "html"
            "css" -> "css"
            "js", "javascript" -> "js"
            "ts", "typescript" -> "ts"
            "py", "python" -> "py"
            "kt", "kotlin" -> "kt"
            "java" -> "java"
            "json" -> "json"
            "xml" -> "xml"
            "svg" -> "svg"
            "yaml", "yml" -> "yaml"
            "md", "markdown" -> "md"
            "csv" -> "csv"
            "sql" -> "sql"
            "sh", "bash", "zsh" -> "sh"
            "c" -> "c"
            "cpp", "cc", "cxx" -> "cpp"
            else -> if (isPreviewable(language, code)) "html" else "txt"
        }
    }

    fun mimeTypeForExtension(ext: String): String {
        return when (ext.trim().lowercase(Locale.US)) {
            "html", "htm" -> "text/html"
            "css" -> "text/css"
            "js" -> "application/javascript"
            "json" -> "application/json"
            "xml", "svg" -> "text/xml"
            "md" -> "text/markdown"
            "csv" -> "text/csv"
            else -> "text/plain"
        }
    }

    private const val CANVAS_CSP = "default-src 'none'; script-src 'unsafe-inline'; style-src 'unsafe-inline'; img-src data: blob:; font-src data:; media-src data: blob:; connect-src 'none'; frame-src 'none'; object-src 'none'; base-uri 'none'; form-action 'none'"

    private fun applyCanvasContentSecurityPolicy(html: String): String {
        val meta = """<meta http-equiv="Content-Security-Policy" content="$CANVAS_CSP">"""
        val head = Regex("(?i)<head[^>]*>")
        val headMatch = head.find(html)
        if (headMatch != null) return html.replaceRange(headMatch.range.last + 1, headMatch.range.last + 1, meta)
        val htmlTag = Regex("(?i)<html[^>]*>")
        val htmlMatch = htmlTag.find(html)
        if (htmlMatch != null) return html.replaceRange(htmlMatch.range.last + 1, htmlMatch.range.last + 1, "<head>$meta</head>")
        return "<!DOCTYPE html><html><head>$meta</head><body>$html</body></html>"
    }

    fun wrapAsHtmlDocument(language: String, code: String): String {
        val norm = language.trim().lowercase(Locale.US)
        val trimmed = code.trim()
        val html = when {
            trimmed.contains("<html", ignoreCase = true) || trimmed.startsWith("<!DOCTYPE", ignoreCase = true) -> trimmed
            norm == "css" -> """<!DOCTYPE html>
<html><head><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1">
<style>$trimmed</style></head>
<body><div class="preview-card"><h2>CSS Preview</h2><p>Styled sample content inside NOUS Canvas.</p><button>Sample Button</button></div></body></html>"""
            norm == "js" || norm == "javascript" -> """<!DOCTYPE html>
<html><head><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1">
<style>body{font-family:system-ui,sans-serif;background:#090d1a;color:#eef2ff;padding:16px;}pre{background:#12182b;padding:12px;border-radius:10px;overflow:auto;}</style>
</head><body><h3>JS Canvas Output</h3><pre id="out"></pre>
<script>
const out = document.getElementById('out');
const log = (...a) => { out.textContent += a.map(x => typeof x === 'object' ? JSON.stringify(x, null, 2) : String(x)).join(' ') + '\n'; };
console.log = log; console.warn = log; console.error = log;
try {
$trimmed
} catch (e) { log('Error:', e.message); }
</script></body></html>"""
            norm == "svg" || trimmed.startsWith("<svg", ignoreCase = true) -> """<!DOCTYPE html>
<html><head><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1">
<style>html,body{margin:0;padding:16px;background:#090d1a;display:flex;justify-content:center;align-items:center;min-height:90vh;}svg{max-width:100%;height:auto;}</style>
</head><body>$trimmed</body></html>"""
            else -> """<!DOCTYPE html>
<html><head><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1">
<style>body{font-family:system-ui,-apple-system,sans-serif;background:#090d1a;color:#eef2ff;padding:16px;line-height:1.5;}</style></head>
<body>$trimmed</body></html>"""
        }
        return applyCanvasContentSecurityPolicy(html)
    }

    @SuppressLint("SetJavaScriptEnabled")
    fun configurePreviewWebView(webView: WebView) {
        webView.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = false
            allowFileAccess = false
            allowContentAccess = false
            allowFileAccessFromFileURLs = false
            allowUniversalAccessFromFileURLs = false
            blockNetworkLoads = true
            mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
            javaScriptCanOpenWindowsAutomatically = false
            setSupportMultipleWindows(false)
            safeBrowsingEnabled = true
        }
        webView.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView?, request: android.webkit.WebResourceRequest?): Boolean = true
        }
    }

    fun exportCodeSnippet(context: Context, language: String, code: String): Result<Pair<File, Uri>> {
        return runCatching {
            val ext = fileExtensionForLanguage(language, code)
            val stamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
            val dir = File(context.cacheDir, "exports").apply { mkdirs() }
            val outFile = File(dir, "nous_canvas_$stamp.$ext")
            outFile.writeText(code, Charsets.UTF_8)
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", outFile)
            outFile to uri
        }
    }

    fun shareExportedFile(context: Context, file: File, uri: Uri) {
        val ext = file.extension.lowercase(Locale.US)
        val mime = mimeTypeForExtension(ext)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mime
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, file.name)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(intent, "Save or share ${file.name}").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
    }
}
