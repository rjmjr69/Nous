package com.aetherai.app

import android.util.Base64
import com.aetherai.app.data.DocumentExtractor
import com.aetherai.app.data.ImageAttachment
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.ByteArrayOutputStream
import java.nio.charset.StandardCharsets
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], manifest = Config.NONE)
class DocumentExtractorTest {

    private fun buildZipBytes(entries: Map<String, String>): ByteArray {
        val baos = ByteArrayOutputStream()
        ZipOutputStream(baos).use { zos ->
            for ((name, content) in entries) {
                zos.putNextEntry(ZipEntry(name))
                zos.write(content.toByteArray(StandardCharsets.UTF_8))
                zos.closeEntry()
            }
        }
        return baos.toByteArray()
    }

    @Test
    fun extractsDocxParagraphsAndTables() {
        val docxBytes = buildZipBytes(
            mapOf(
                "word/document.xml" to """
                    <?xml version="1.0" encoding="UTF-8"?>
                    <w:document xmlns:w="http://schemas.openxmlformats.org/wordprocessingml/2006/main">
                      <w:body>
                        <w:p><w:r><w:t>NOUS Build 152 Specification</w:t></w:r></w:p>
                        <w:p><w:r><w:t>Supports local DOCX and XLSX extraction.</w:t></w:r></w:p>
                      </w:body>
                    </w:document>
                """.trimIndent()
            )
        )
        val extracted = DocumentExtractor.extractFromBytes(
            fileName = "spec.docx",
            mimeType = "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
            bytes = docxBytes
        )
        assertEquals("DOCX", extracted.formatLabel)
        assertTrue(extracted.extractedText.contains("NOUS Build 152 Specification"))
        assertTrue(extracted.extractedText.contains("Supports local DOCX and XLSX extraction."))
    }

    @Test
    fun extractsXlsxSharedStringsAndRows() {
        val xlsxBytes = buildZipBytes(
            mapOf(
                "xl/sharedStrings.xml" to """
                    <?xml version="1.0" encoding="UTF-8"?>
                    <sst xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main">
                      <si><t>Item</t></si>
                      <si><t>Price</t></si>
                      <si><t>Copper #1</t></si>
                    </sst>
                """.trimIndent(),
                "xl/worksheets/sheet1.xml" to """
                    <?xml version="1.0" encoding="UTF-8"?>
                    <worksheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main">
                      <sheetData>
                        <row r="1"><c r="A1" t="s"><v>0</v></c><c r="B1" t="s"><v>1</v></c></row>
                        <row r="2"><c r="A2" t="s"><v>2</v></c><c r="B2"><v>3.85</v></c></row>
                      </sheetData>
                    </worksheet>
                """.trimIndent()
            )
        )
        val extracted = DocumentExtractor.extractFromBytes(
            fileName = "rates.xlsx",
            mimeType = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
            bytes = xlsxBytes
        )
        assertEquals("XLSX", extracted.formatLabel)
        assertTrue(extracted.extractedText.contains("Item | Price"))
        assertTrue(extracted.extractedText.contains("Copper #1 | 3.85"))
    }

    @Test
    fun buildsContextBlockForPlainTextAndJson() {
        val jsonBytes = """{"project":"NOUS","build":152}""".toByteArray(StandardCharsets.UTF_8)
        val b64 = java.util.Base64.getEncoder().encodeToString(jsonBytes)
        val att = ImageAttachment(dataBase64 = b64, mimeType = "application/json", previewBase64 = "", label = "config.json")
        val block = DocumentExtractor.buildDocumentContextBlock(listOf(att))
        assertNotNull(block)
        assertTrue(block!!.contains("config.json (JSON)"))
        assertTrue(block.contains("\"build\":152"))
    }

    @Test
    fun htmlAttachmentReportsInputTruncationEvenWhenRetainedPrefixIsBlank() {
        val html = "<script>" + "x".repeat(1_048_576) + "</script><p>late content</p>"
        val b64 = java.util.Base64.getEncoder().encodeToString(html.toByteArray(StandardCharsets.UTF_8))
        val attachment = ImageAttachment(dataBase64 = b64, mimeType = "text/html", previewBase64 = "", label = "large.html")
        val context = DocumentExtractor.buildDocumentContextBlock(listOf(attachment), maxTotalChars = 4_000)
        assertNotNull(context)
        assertTrue(context!!.contains("HTML input truncated at 1,048,576 UTF-16 code units"))
        assertFalse(context.contains("late content"))
    }

    @Test
    fun htmlAttachmentReportsInputTruncationWhenUsefulPrefixExists() {
        val html = "<p>safe prefix</p>" + "x".repeat(1_048_576) + "<p>late content</p>"
        val extracted = DocumentExtractor.extractFromBytes(
            fileName = "large.html", mimeType = "text/html",
            bytes = html.toByteArray(StandardCharsets.UTF_8), maxChars = 4_000
        )
        assertTrue(extracted.wasTruncated)
        assertTrue(extracted.extractedText.contains("safe prefix"))
        assertTrue(extracted.extractedText.contains("HTML input truncated at 1,048,576 UTF-16 code units"))
        assertFalse(extracted.extractedText.contains("late content"))
    }


    @Test
    fun htmlAttachmentReportsParserOutputTruncation() {
        val html = "<p>" + "visible text ".repeat(1_000) + "</p>"
        val extracted = DocumentExtractor.extractFromBytes(
            fileName = "long.html",
            mimeType = "text/html",
            bytes = html.toByteArray(StandardCharsets.UTF_8),
            maxChars = 4_000
        )

        assertTrue(extracted.wasTruncated)
        assertTrue(extracted.extractedText.contains("HTML extraction output limit reached"))
        assertTrue(extracted.extractedText.length > 4_000)
    }

}
