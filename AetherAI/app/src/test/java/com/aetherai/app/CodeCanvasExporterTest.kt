package com.aetherai.app

import com.aetherai.app.data.CodeCanvasExporter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CodeCanvasExporterTest {

    @Test
    fun detectsPreviewableLanguagesAndMarkup() {
        assertTrue(CodeCanvasExporter.isPreviewable("html", "<h1>Hi</h1>"))
        assertTrue(CodeCanvasExporter.isPreviewable("svg", "<svg></svg>"))
        assertTrue(CodeCanvasExporter.isPreviewable("javascript", "console.log(42)"))
        assertTrue(CodeCanvasExporter.isPreviewable("", "<!DOCTYPE html><html><body>OK</body></html>"))
        assertFalse(CodeCanvasExporter.isPreviewable("python", "print('hello')"))
    }

    @Test
    fun mapsExtensionsAndMimeTypesAccurately() {
        assertEquals("py", CodeCanvasExporter.fileExtensionForLanguage("python", "print(1)"))
        assertEquals("kt", CodeCanvasExporter.fileExtensionForLanguage("kotlin", "fun main() {}"))
        assertEquals("csv", CodeCanvasExporter.fileExtensionForLanguage("csv", "a,b\n1,2"))
        assertEquals("html", CodeCanvasExporter.fileExtensionForLanguage("", "<html><body>Test</body></html>"))
        assertEquals("text/csv", CodeCanvasExporter.mimeTypeForExtension("csv"))
        assertEquals("text/html", CodeCanvasExporter.mimeTypeForExtension("html"))
    }

    @Test
    fun wrapsFragmentsIntoCompleteHtmlDocuments() {
        val wrappedJs = CodeCanvasExporter.wrapAsHtmlDocument("js", "console.log(2 + 2)")
        assertTrue(wrappedJs.contains("<!DOCTYPE html>"))
        assertTrue(wrappedJs.contains("console.log(2 + 2)"))

        val fullDoc = "<!DOCTYPE html><html><head></head><body>Ready</body></html>"
        val protectedDoc = CodeCanvasExporter.wrapAsHtmlDocument("html", fullDoc)
        assertTrue(protectedDoc.contains("Content-Security-Policy"))
        assertTrue(protectedDoc.contains("connect-src 'none'"))
        assertTrue(protectedDoc.contains("<body>Ready</body>"))
    }

    @Test
    fun canvasDocumentsBlockExternalResources() {
        val html = CodeCanvasExporter.wrapAsHtmlDocument(
            "javascript",
            "console.log('offline preview')"
        )
        assertTrue(html.contains("script-src 'unsafe-inline'"))
        assertTrue(html.contains("connect-src 'none'"))
        assertTrue(html.contains("form-action 'none'"))
    }

}
