package com.aetherai.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PenpotBridgeManifestCheckerTest {
    private val validManifest = """
        {
          "name": "NOUS Penpot Read-Only Bridge",
          "code": "plugin.js",
          "icon": "icon.svg",
          "version": 2,
          "scope": "workspace",
          "permissions": ["user:read", "content:read", "library:read"]
        }
    """.trimIndent()

    @Test
    fun acceptsExactReadOnlyManifest() {
        val manifest = PenpotBridgeManifestChecker.parseManifest(validManifest)
        assertEquals("NOUS Penpot Read-Only Bridge", manifest.name)
        assertEquals("plugin.js", manifest.codeAsset)
        assertEquals("icon.svg", manifest.iconAsset)
        assertEquals(setOf("user:read", "content:read", "library:read"), manifest.permissions)
    }

    @Test
    fun rejectsWriteAndGlobalPermissions() {
        val unsafe = validManifest.replace(
            """ "library:read"]""",
            """ "library:read", "content:write", "allow:global"]"""
        )
        assertTrue(runCatching { PenpotBridgeManifestChecker.parseManifest(unsafe) }.isFailure)
    }

    @Test
    fun rejectsWrongScopeAndUnapprovedAssets() {
        val globalScope = validManifest.replace("workspace", "global")
        val externalCode = validManifest.replace("plugin.js", "https://evil.example/plugin.js")
        assertTrue(runCatching { PenpotBridgeManifestChecker.parseManifest(globalScope) }.isFailure)
        assertTrue(runCatching { PenpotBridgeManifestChecker.parseManifest(externalCode) }.isFailure)
    }

    @Test
    fun rejectsOversizedManifest() {
        val oversized = validManifest + " ".repeat(PenpotBridgeManifestChecker.MAX_MANIFEST_BYTES)
        assertTrue(runCatching { PenpotBridgeManifestChecker.parseManifest(oversized) }.isFailure)
    }

    @Test
    fun pinsManifestAndAssetUrlsToPinnedRawGitHub() {
        assertTrue(PenpotBridgeManifestChecker.isAllowedManifestUrl(
            "https://raw.githubusercontent.com/rjmjr69/Nous/b3427385b1ac37bc61bc12049e3fa7c988482953/penpot-readonly-plugin/dist/manifest.json"
        ))
        assertFalse(PenpotBridgeManifestChecker.isAllowedManifestUrl(
            "http://rjmjr69.github.io/Nous/manifest.json"
        ))
        assertFalse(PenpotBridgeManifestChecker.isAllowedManifestUrl(
            "https://evil.example/Nous/manifest.json"
        ))
        assertTrue(PenpotBridgeManifestChecker.isAllowedAssetUrl(
            "https://raw.githubusercontent.com/rjmjr69/Nous/b3427385b1ac37bc61bc12049e3fa7c988482953/penpot-readonly-plugin/dist/plugin.js"
        ))
        assertFalse(PenpotBridgeManifestChecker.isAllowedAssetUrl(
            "https://raw.githubusercontent.com/rjmjr69/Nous/b3427385b1ac37bc61bc12049e3fa7c988482953/penpot-readonly-plugin/dist/other.js"
        ))
    }

    @Test
    fun acceptsWildcardOrExactPenpotCorsAndRejectsMissingHeader() {
        assertTrue(PenpotBridgeManifestChecker.hasAllowedCorsHeader("*"))
        assertTrue(PenpotBridgeManifestChecker.hasAllowedCorsHeader("https://design.penpot.app"))
        assertFalse(PenpotBridgeManifestChecker.hasAllowedCorsHeader(null))
        assertFalse(PenpotBridgeManifestChecker.hasAllowedCorsHeader("https://evil.example"))
    }

    @Test
    fun resolvesOnlyApprovedRelativeAssets() {
        assertEquals(
            "https://raw.githubusercontent.com/rjmjr69/Nous/b3427385b1ac37bc61bc12049e3fa7c988482953/penpot-readonly-plugin/dist/plugin.js",
            PenpotBridgeManifestChecker.resolveAssetUrl(
                PenpotBridgeManifestChecker.MANIFEST_URL,
                "plugin.js"
            )
        )
        assertTrue(runCatching {
            PenpotBridgeManifestChecker.resolveAssetUrl(
                PenpotBridgeManifestChecker.MANIFEST_URL,
                "../outside.js"
            )
        }.isFailure)
    }
}
