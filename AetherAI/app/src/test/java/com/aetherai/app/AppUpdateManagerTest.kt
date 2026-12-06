package com.aetherai.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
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

        val parsed = AppUpdateManager.parseManifestBody(
            body = json,
            sourceUrl = "https://example.com/nous-update.json",
            curName = "1.10.30",
            curCode = 76
        )

        assertTrue(parsed.isUpdateAvailable)
        assertEquals("1.10.31", parsed.remoteVersionName)
        assertEquals(77, parsed.remoteVersionCode)
        assertEquals("https://example.com/releases/app-release.apk", parsed.downloadUrl)
        assertEquals("Bug fixes and local model improvements", parsed.releaseNotes)
    }

    @Test
    fun reportsNoUpgradeWhenVersionCodeMatchesInstalledBuild() {
        val json = AppUpdateManager.generateReleaseManifestJson(
            versionName = "1.10.30",
            versionCode = 76,
            apkUrl = "https://example.com/releases/app-release.apk",
            sha256Hex = "",
            releaseNotes = "Current build"
        )

        val parsed = AppUpdateManager.parseManifestBody(
            body = json,
            sourceUrl = "https://example.com/nous-update.json",
            curName = "1.10.30",
            curCode = 76
        )

        assertFalse(parsed.isUpdateAvailable)
    }
}
