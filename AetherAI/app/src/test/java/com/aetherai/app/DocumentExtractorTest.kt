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
    fun oversizedDocxXmlEntryFailsClosedWithinExpandedArchiveBudget() {
        val oversizedXml = "<w:document>" + "x".repeat(DocumentExtractor.MAX_XML_ENTRY_BYTES + 1)
        val bytes = buildZipBytes(mapOf("word/document.xml" to oversizedXml))

        val extracted = DocumentExtractor.extractFromBytes(
            fileName = "oversized.docx",
            mimeType = "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
            bytes = bytes
        )

        assertTrue(extracted.wasTruncated)
        assertTrue(extracted.truncationReason.orEmpty().contains("bounded expanded-size"))
        assertEquals("", extracted.extractedText)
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
    fun partialHtmlContextDoesNotClaimOriginalAttachmentWasSent() {
        val html = "<div data-note='unterminated"
        val bytes = html.toByteArray(StandardCharsets.UTF_8)
        val attachment = ImageAttachment(
            dataBase64 = Base64.encodeToString(bytes, Base64.NO_WRAP),
            mimeType = "text/html",
            previewBase64 = "",
            label = "partial.html"
        )

        val context = DocumentExtractor.buildDocumentContextBlock(listOf(attachment))

        assertNotNull(context)
        assertTrue(context!!.contains("only extracted text is included"))
        assertFalse(context.contains("original attachment remains available"))
        assertTrue(context.contains("Paste missing text"))
    }

    @Test
    fun htmlAttachmentPreservesLiteralCdataWhitespaceThroughContextBuilding() {
        val html = "<root><![CDATA[a  b\tc\n d &lt;x&gt;]]></root>"
        val bytes = html.toByteArray(StandardCharsets.UTF_8)
        val expected = "a  b\tc\n d &lt;x&gt;"

        val extracted = DocumentExtractor.extractFromBytes(
            fileName = "literal.html",
            mimeType = "text/html",
            bytes = bytes
        )
        assertEquals(expected, extracted.extractedText)

        val attachment = ImageAttachment(
            dataBase64 = Base64.encodeToString(bytes, Base64.NO_WRAP),
            mimeType = "text/html",
            previewBase64 = "",
            label = "literal.html"
        )
        val context = DocumentExtractor.buildDocumentContextBlock(listOf(attachment))
        assertNotNull(context)
        assertTrue(context!!.contains(expected))
    }

}
