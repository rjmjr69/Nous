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
        assertEquals(sampleHash, AppUpdateManager.requirePublishedHash(parsed.expectedSha256))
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
    fun laterManifestWithoutDigestRevokesPreviouslyCachedDigest() {
        val url = "https://example.com/releases/revoked-digest.apk"
        val validHash = "a1b2c3d4e5f60718293a4b5c6d7e8f90123456789abcdef0123456789abcdef0"
        val valid = AppUpdateManager.generateReleaseManifestJson(
            versionName = "1.10.32", versionCode = 78,
            apkUrl = url, sha256Hex = validHash, releaseNotes = "Valid digest"
        )
        val validResult = AppUpdateManager.parseManifestBody(valid, "https://example.com/manifest.json", "1.10.30", 76)
        assertEquals(validHash, AppUpdateManager.requirePublishedHash(validResult.expectedSha256))

        val revoked = AppUpdateManager.generateReleaseManifestJson(
            versionName = "1.10.33", versionCode = 79,
            apkUrl = url, sha256Hex = "", releaseNotes = "Digest omitted"
        )
        val revokedResult = AppUpdateManager.parseManifestBody(revoked, "https://example.com/manifest.json", "1.10.30", 76)
        assertThrows(IOException::class.java) { AppUpdateManager.requirePublishedHash(revokedResult.expectedSha256) }
    }

    @Test
    fun paddedManifestApkUrlUsesNormalizedDigestCacheKey() {
        val url = "https://example.com/releases/padded-url.apk"
        val hash = "a1b2c3d4e5f60718293a4b5c6d7e8f90123456789abcdef0123456789abcdef0"
        val json = """{"versionName":"1.10.32","versionCode":78,"apkUrl":" $url ","sha256":"$hash","notes":"Padded URL"}"""
        val parsed = AppUpdateManager.parseManifestBody(json, "https://example.com/manifest.json", "1.10.30", 76)
        assertEquals(url, parsed.downloadUrl)
        assertEquals(hash, AppUpdateManager.requirePublishedHash(parsed.expectedSha256))
    }

    @Test
    fun digestlessDirectApkCheckCannotBorrowDigestFromEarlierManifestForSameUrl() {
        val url = "https://example.com/releases/shared-url.apk"
        val hash = "a1b2c3d4e5f60718293a4b5c6d7e8f90123456789abcdef0123456789abcdef0"
        val manifest = AppUpdateManager.generateReleaseManifestJson(
            versionName = "1.10.32", versionCode = 78,
            apkUrl = url, sha256Hex = hash, releaseNotes = "Published manifest"
        )
        val manifestResult = AppUpdateManager.parseManifestBody(
            manifest, "https://example.com/manifest.json", "1.10.30", 76
        )
        assertEquals(hash, AppUpdateManager.requirePublishedHash(manifestResult.expectedSha256))

        val directResult = AppUpdateManager.parseManifestBody(
            "binary placeholder", url, "1.10.30", 76
        )
        assertEquals(url, directResult.downloadUrl)
        assertEquals(null, directResult.expectedSha256)
        assertThrows(IOException::class.java) {
            AppUpdateManager.requirePublishedHash(directResult.expectedSha256)
        }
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
        assertThrows(IOException::class.java) { AppUpdateManager.requirePublishedHash(parsed.expectedSha256) }
    }
}
