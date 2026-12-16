package com.aetherai.app.data

import android.util.Base64
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.StringReader
import java.nio.charset.StandardCharsets
import java.util.zip.ZipInputStream

data class ExtractedDocument(
    val fileName: String,
    val mimeType: String,
    val extractedText: String,
    val formatLabel: String,
    val wasTruncated: Boolean = false,
    val truncationReason: String? = null
)

object DocumentExtractor {
    const val DEFAULT_MAX_EXTRACTED_CHARS = 16000
    const val MAX_HTML_INPUT_CHARS = 10 * 1024 * 1024
    internal const val MAX_XML_ENTRY_BYTES = 8 * 1024 * 1024
    private const val MAX_ARCHIVE_EXPANDED_BYTES = 64 * 1024 * 1024
    private const val MAX_ARCHIVE_ENTRIES = 256

    private val multiNewlineRegex = Regex("\\n{3,}")
    private val pdfTjRegex = Regex("\\(([^()\\\\]|\\\\.)*\\)\\s*Tj")
    private val pdfTjArrayRegex = Regex("\\[(.*?)\\]\\s*TJ", setOf(RegexOption.DOT_MATCHES_ALL))
    private val pdfLitRegex = Regex("\\(([^()\\\\]|\\\\.)*\\)")
    private val nonAsciiRegex = Regex("[^\\x09\\x0A\\x0D\\x20-\\x7E]")
    private val multiSpaceRegex = Regex("[ \\t]{2,}")

    val SUPPORTED_MIME_TYPES: List<String> = listOf(
        "application/pdf",
        "text/plain",
        "text/csv",
        "text/markdown",
        "application/json",
        "text/html",
        "application/xml",
        "text/xml",
        "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
    )

    fun resolveMimeType(fileName: String, reportedMime: String): String {
        val lower = fileName.trim().lowercase()
        val cleanMime = reportedMime.trim().lowercase()
        return when {
            lower.endsWith(".docx") || cleanMime == "application/vnd.openxmlformats-officedocument.wordprocessingml.document" ->
                "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
            lower.endsWith(".xlsx") || cleanMime == "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet" ->
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
            lower.endsWith(".pdf") || cleanMime == "application/pdf" -> "application/pdf"
            lower.endsWith(".md") || cleanMime == "text/markdown" -> "text/markdown"
            lower.endsWith(".csv") || cleanMime == "text/csv" -> "text/csv"
            lower.endsWith(".json") || cleanMime == "application/json" -> "application/json"
            lower.endsWith(".xml") || cleanMime in listOf("application/xml", "text/xml") -> "application/xml"
            lower.endsWith(".html") || lower.endsWith(".htm") || cleanMime == "text/html" -> "text/html"
            lower.endsWith(".txt") || cleanMime.startsWith("text/") -> "text/plain"
            else -> throw IllegalArgumentException(
                "NOUS supports PDF, DOCX, XLSX, TXT, CSV, Markdown, JSON, XML, and HTML documents."
            )
        }
    }

    fun formatLabelFor(fileName: String, mimeType: String): String {
        val lower = fileName.trim().lowercase()
        return when {
            lower.endsWith(".docx") || mimeType.contains("wordprocessingml") -> "DOCX"
            lower.endsWith(".xlsx") || mimeType.contains("spreadsheetml") -> "XLSX"
            lower.endsWith(".pdf") || mimeType == "application/pdf" -> "PDF"
            lower.endsWith(".csv") || mimeType == "text/csv" -> "CSV"
            lower.endsWith(".md") || mimeType == "text/markdown" -> "MD"
            lower.endsWith(".json") || mimeType == "application/json" -> "JSON"
            lower.endsWith(".xml") || mimeType.contains("xml") -> "XML"
            lower.endsWith(".html") || lower.endsWith(".htm") || mimeType == "text/html" -> "HTML"
            else -> "TXT"
        }
    }

    fun extractFromAttachment(
        attachment: ImageAttachment,
        maxChars: Int = DEFAULT_MAX_EXTRACTED_CHARS
    ): ExtractedDocument? {
        if (attachment.mimeType.startsWith("image/") || attachment.dataBase64.isBlank()) return null
        val bytes = runCatching { Base64.decode(attachment.dataBase64, Base64.DEFAULT) }.getOrNull() ?: return null
        val name = attachment.label.ifBlank { "Document" }
        return extractFromBytes(name, attachment.mimeType, bytes, maxChars)
    }

    fun extractFromBytes(
        fileName: String,
        mimeType: String,
        bytes: ByteArray,
        maxChars: Int = DEFAULT_MAX_EXTRACTED_CHARS
    ): ExtractedDocument {
        val format = formatLabelFor(fileName, mimeType)
        var htmlParseResult: HtmlReadableTextResult? = null
        var archiveLimitExceeded = false
        val rawText = when (format) {
            "DOCX" -> try {
                extractDocxText(bytes)
            } catch (_: ArchiveEntryLimitExceededException) {
                archiveLimitExceeded = true
                ""
            }
            "XLSX" -> try {
                extractXlsxText(bytes)
            } catch (_: ArchiveEntryLimitExceededException) {
                archiveLimitExceeded = true
                ""
            }
            "PDF" -> extractPdfTextFallback(bytes)
            "HTML" -> {
                val parsed = WebSearchHelper.htmlToReadableTextWithStatus(
                    String(bytes, StandardCharsets.UTF_8),
                    maxChars = maxChars * 2,
                    maxInputChars = MAX_HTML_INPUT_CHARS
                )
                htmlParseResult = parsed
                parsed.text
            }
            else -> String(bytes, StandardCharsets.UTF_8)
        }
        // WebSearchHelper already normalizes ordinary HTML text while preserving literal
        // CDATA chunks. A second whole-document trim/collapse would corrupt those chunks.
        val normalized = if (format == "HTML") {
            rawText
        } else {
            rawText
                .replace("\r\n", "\n")
                .replace("\r", "\n")
                .replace(multiNewlineRegex, "\n\n")
                .trim()
        }
        val truncated = normalized.length > maxChars || archiveLimitExceeded ||
            htmlParseResult?.let { it.inputTruncated || it.malformedInput || it.outputTruncated } == true
        val truncationReason = when {
            htmlParseResult?.inputTruncated == true ->
                "HTML input exceeded the 10 MiB extraction limit; only the bounded prefix was parsed"
            htmlParseResult?.malformedInput == true ->
                "HTML markup was malformed; only the safe prefix was extracted"
            archiveLimitExceeded ->
                "Document archive exceeded bounded expanded-size or XML-entry limits; archive text was not extracted"
            normalized.length > maxChars || htmlParseResult?.outputTruncated == true ->
                "Extracted text exceeded the context budget"
            else -> null
        }
        val finalContent = if (normalized.length > maxChars) {
            normalized.take(maxChars) + "\n...[truncated for context budget]"
        } else {
            normalized
        }
        return ExtractedDocument(
            fileName = fileName,
            mimeType = mimeType,
            extractedText = finalContent,
            formatLabel = format,
            wasTruncated = truncated,
            truncationReason = truncationReason
        )
    }

    fun buildDocumentContextBlock(
        attachments: List<ImageAttachment>,
        maxTotalChars: Int = 24000
    ): String? {
        val docs = attachments.filter { !it.mimeType.startsWith("image/") && it.dataBase64.isNotBlank() }
        if (docs.isEmpty()) return null
        val perDocBudget = (maxTotalChars / docs.size).coerceAtLeast(4000)
        val sections = docs.mapNotNull { att ->
            val extracted = extractFromAttachment(att, maxChars = perDocBudget) ?: return@mapNotNull null
            if (extracted.extractedText.isBlank()) {
                when {
                    extracted.formatLabel == "PDF" ->
                        "Document: ${extracted.fileName} [PDF text was not extracted; paste the relevant text or attach page images for visual analysis]"
                    extracted.wasTruncated ->
                        "Document: ${extracted.fileName} [partial extraction: ${extracted.truncationReason ?: "content could not be fully parsed"}; only the extracted text is included here. Paste any missing section as text or attach page images for visual analysis]"
                    else -> null
                }
            } else {
                buildString {
                    appendLine("=== Attached Document: ${extracted.fileName} (${extracted.formatLabel}) ===")
                    if (extracted.wasTruncated) {
                        appendLine("[Extraction warning: ${extracted.truncationReason ?: "document text was truncated"}; only extracted text is included in this message. Paste missing text or attach page images for visual analysis.]")
                    }
                    append(extracted.extractedText)
                }
            }
        }
        if (sections.isEmpty()) return null
        return buildString {
            appendLine("[LOCAL DOCUMENT INTELLIGENCE — EXTRACTED FILE CONTENT]")
            appendLine("Use the extracted document text below to answer questions accurately without guessing:")
            append(sections.joinToString("\n\n"))
        }
    }

    fun extractDocxText(bytes: ByteArray): String {
        val docXml = readZipEntry(bytes, "word/document.xml") ?: return ""
        return parseXmlText(docXml, paragraphTags = setOf("p", "tr", "br"))
    }

    fun extractXlsxText(bytes: ByteArray): String {
        val entries = readAllZipEntries(bytes)
        val sharedStringsXml = entries["xl/sharedStrings.xml"]
        val sharedStrings = if (sharedStringsXml != null) parseSharedStrings(sharedStringsXml) else emptyList()
        val sheetKeys = entries.keys
            .filter { key -> key.startsWith("xl/worksheets/sheet") && key.endsWith(".xml") }
            .sorted()
        if (sheetKeys.isEmpty()) return ""
        return buildString {
            sheetKeys.forEachIndexed { idx, key ->
                val sheetXml = entries[key].orEmpty()
                val rows = parseWorksheetRows(sheetXml, sharedStrings)
                if (rows.isNotEmpty()) {
                    appendLine("--- Sheet ${idx + 1} (${key.substringAfterLast('/')}) ---")
                    rows.forEach { row -> appendLine(row.joinToString(" | ")) }
                    appendLine()
                }
            }
        }.trim()
    }

    fun extractPdfTextFallback(bytes: ByteArray): String {
        val raw = String(bytes, StandardCharsets.ISO_8859_1)
        val sb = StringBuilder()
        for (match in pdfTjRegex.findAll(raw)) {
            val token = unescapePdfLiteral(match.groupValues[1])
            if (token.isNotBlank()) sb.append(token).append(' ')
        }
        for (match in pdfTjArrayRegex.findAll(raw)) {
            val inner = match.groupValues[1]
            for (lit in pdfLitRegex.findAll(inner)) {
                val token = unescapePdfLiteral(lit.groupValues[1])
                if (token.isNotBlank()) sb.append(token)
            }
            sb.append('\n')
        }
        val cleaned = sb.toString()
            .replace(nonAsciiRegex, " ")
            .replace(multiSpaceRegex, " ")
            .replace(multiNewlineRegex, "\n\n")
            .trim()
        return if (cleaned.length >= 24) cleaned else ""
    }

    private fun unescapePdfLiteral(raw: String): String =
        raw.replace("\\(", "(")
            .replace("\\)", ")")
            .replace("\\\\", "\\")
            .replace("\\n", "\n")
            .replace("\\r", " ")
            .replace("\\t", " ")

    private class ArchiveEntryLimitExceededException : IllegalArgumentException()

    private data class BoundedEntryRead(val bytes: ByteArray?, val byteCount: Int)

    /** Consume every entry with a hard expanded-byte ceiling; capture only requested XML payloads. */
    private fun readEntryBounded(zis: ZipInputStream, maxBytes: Int, capture: Boolean): BoundedEntryRead {
        val output = if (capture) ByteArrayOutputStream(minOf(maxBytes, 32 * 1024)) else null
        val buffer = ByteArray(8 * 1024)
        var total = 0
        while (true) {
            val count = zis.read(buffer)
            if (count < 0) break
            if (count > maxBytes - total) throw ArchiveEntryLimitExceededException()
            output?.write(buffer, 0, count)
            total += count
        }
        return BoundedEntryRead(output?.toByteArray(), total)
    }

    private fun readZipEntry(bytes: ByteArray, targetEntry: String): String? {
        ZipInputStream(ByteArrayInputStream(bytes)).use { zis ->
            var expandedBytes = 0
            var entryCount = 0
            var entry = zis.nextEntry
            while (entry != null) {
                entryCount++
                if (entryCount > MAX_ARCHIVE_ENTRIES) throw ArchiveEntryLimitExceededException()
                if (!entry.isDirectory) {
                    val capture = entry.name == targetEntry
                    val remaining = MAX_ARCHIVE_EXPANDED_BYTES - expandedBytes
                    if (remaining <= 0) throw ArchiveEntryLimitExceededException()
                    val entryLimit = if (capture) minOf(MAX_XML_ENTRY_BYTES, remaining) else remaining
                    val read = readEntryBounded(zis, entryLimit, capture)
                    expandedBytes += read.byteCount
                    if (capture) {
                        return String(read.bytes ?: ByteArray(0), StandardCharsets.UTF_8)
                    }
                }
                entry = zis.nextEntry
            }
        }
        return null
    }

    private fun readAllZipEntries(bytes: ByteArray): Map<String, String> {
        val map = linkedMapOf<String, String>()
        ZipInputStream(ByteArrayInputStream(bytes)).use { zis ->
            var expandedBytes = 0
            var entryCount = 0
            var entry = zis.nextEntry
            while (entry != null) {
                entryCount++
                if (entryCount > MAX_ARCHIVE_ENTRIES) throw ArchiveEntryLimitExceededException()
                if (!entry.isDirectory) {
                    val capture = entry.name.endsWith(".xml")
                    val remaining = MAX_ARCHIVE_EXPANDED_BYTES - expandedBytes
                    if (remaining <= 0) throw ArchiveEntryLimitExceededException()
                    val entryLimit = if (capture) minOf(MAX_XML_ENTRY_BYTES, remaining) else remaining
                    val read = readEntryBounded(zis, entryLimit, capture)
                    expandedBytes += read.byteCount
                    if (capture) {
                        map[entry.name] = String(read.bytes ?: ByteArray(0), StandardCharsets.UTF_8)
                    }
                }
                entry = zis.nextEntry
            }
        }
        return map
    }

    private fun parseXmlText(xml: String, paragraphTags: Set<String>): String {
        val factory = XmlPullParserFactory.newInstance().apply { isNamespaceAware = true }
        val parser = factory.newPullParser()
        parser.setInput(StringReader(xml))
        val sb = StringBuilder()
        var event = parser.eventType
        while (event != XmlPullParser.END_DOCUMENT) {
            when (event) {
                XmlPullParser.TEXT -> sb.append(parser.text)
                XmlPullParser.END_TAG -> {
                    val local = parser.name?.substringAfter(':').orEmpty()
                    if (local in paragraphTags) sb.append('\n')
                }
            }
            event = parser.next()
        }
        return sb.toString()
    }

    private fun parseSharedStrings(xml: String): List<String> {
        val factory = XmlPullParserFactory.newInstance().apply { isNamespaceAware = true }
        val parser = factory.newPullParser()
        parser.setInput(StringReader(xml))
        val result = mutableListOf<String>()
        var inSi = false
        val current = StringBuilder()
        var event = parser.eventType
        while (event != XmlPullParser.END_DOCUMENT) {
            val local = parser.name?.substringAfter(':').orEmpty()
            when (event) {
                XmlPullParser.START_TAG -> if (local == "si") {
                    inSi = true
                    current.clear()
                }
                XmlPullParser.TEXT -> if (inSi) current.append(parser.text)
                XmlPullParser.END_TAG -> if (local == "si" && inSi) {
                    result.add(current.toString())
                    inSi = false
                }
            }
            event = parser.next()
        }
        return result
    }

    private fun parseWorksheetRows(xml: String, sharedStrings: List<String>): List<List<String>> {
        val factory = XmlPullParserFactory.newInstance().apply { isNamespaceAware = true }
        val parser = factory.newPullParser()
        parser.setInput(StringReader(xml))
        val rows = mutableListOf<List<String>>()
        var currentRow = mutableListOf<String>()
        var currentCellType = ""
        var inValue = false
        val cellText = StringBuilder()
        var event = parser.eventType
        while (event != XmlPullParser.END_DOCUMENT) {
            val local = parser.name?.substringAfter(':').orEmpty()
            when (event) {
                XmlPullParser.START_TAG -> {
                    when (local) {
                        "row" -> currentRow = mutableListOf()
                        "c" -> {
                            currentCellType = parser.getAttributeValue(null, "t").orEmpty()
                            cellText.clear()
                        }
                        "v", "t" -> inValue = true
                    }
                }
                XmlPullParser.TEXT -> if (inValue) cellText.append(parser.text)
                XmlPullParser.END_TAG -> {
                    when (local) {
                        "v", "t" -> inValue = false
                        "c" -> {
                            val rawVal = cellText.toString().trim()
                            val resolved = if (currentCellType == "s") {
                                rawVal.toIntOrNull()?.let { idx -> sharedStrings.getOrNull(idx) } ?: rawVal
                            } else {
                                rawVal
                            }
                            if (resolved.isNotBlank()) currentRow.add(resolved)
                        }
                        "row" -> if (currentRow.isNotEmpty()) rows.add(currentRow)
                    }
                }
            }
            event = parser.next()
        }
        return rows
    }
}
