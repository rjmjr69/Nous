package com.aetherai.app

import java.io.IOException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class AppUpdateManagerTest {

    @Test
    fun generatesAndParsesSignedUpdateManifestCorrectly() {
        val sampleHash = "a1b2c3d4e5f60718293a4b5c6d7e8f90123456789abcdef0123456789abcdef0"
        val json = AppUpdateManager.generateReleaseManifestJson(
            versionName = "1.10.31",
            versionCode = 77,
            apkUrl = "https://example.com/releases/app-release.apk",
            sha256Hex = sampleHash,
            releaseNotes = "Bug fixes and local model improvements"
        )
        val parsed = AppUpdateManager.parseManifestBody(json, "https://example.com/nous-update.json", "1.10.30", 76)
        assertTrue(parsed.isUpdateAvailable)
        assertEquals("1.10.31", parsed.remoteVersionName)
        assertEquals(77, parsed.remoteVersionCode)
        assertEquals("https://example.com/releases/app-release.apk", parsed.downloadUrl)
        assertEquals("Bug fixes and local model improvements", parsed.releaseNotes)
        assertEquals(sampleHash, AppUpdateManager.requirePublishedHash(parsed.downloadUrl))
    }

    @Test
    fun reportsNoUpgradeWhenVersionCodeMatchesInstalledBuild() {
        val json = AppUpdateManager.generateReleaseManifestJson(
            versionName = "1.10.30", versionCode = 76,
            apkUrl = "https://example.com/releases/app-release.apk",
            sha256Hex = "", releaseNotes = "Current build"
        )
        val parsed = AppUpdateManager.parseManifestBody(json, "https://example.com/nous-update.json", "1.10.30", 76)
        assertFalse(parsed.isUpdateAvailable)
    }

    @Test
    fun rejectsAnUpdateWhenManifestOmitsSha256() {
        val json = AppUpdateManager.generateReleaseManifestJson(
            versionName = "1.10.32", versionCode = 78,
            apkUrl = "https://example.com/releases/no-digest.apk",
            sha256Hex = "", releaseNotes = "Missing digest"
        )
        val parsed = AppUpdateManager.parseManifestBody(json, "https://example.com/nous-update.json", "1.10.30", 76)
        assertTrue(parsed.isUpdateAvailable)
        assertThrows(IOException::class.java) { AppUpdateManager.requirePublishedHash(parsed.downloadUrl) }
    }
}
