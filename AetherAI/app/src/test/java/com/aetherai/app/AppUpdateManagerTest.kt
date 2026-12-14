package com.aetherai.app

import java.io.IOException
import java.io.File
import java.io.RandomAccessFile
import java.nio.file.Files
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
    fun updateDownloadSizeLimitRejectsOversizedAndInconsistentBodies() {
        val limit = AppUpdateManager.MAX_UPDATE_APK_BYTES
        assertTrue(AppUpdateManager.isUpdateSizeWithinLimit(limit, limit))
        assertTrue(AppUpdateManager.isUpdateSizeWithinLimit(-1L, limit))
        assertFalse(AppUpdateManager.isUpdateSizeWithinLimit(limit + 1L, 0L))
        assertFalse(AppUpdateManager.isUpdateSizeWithinLimit(-1L, limit + 1L))
        assertFalse(AppUpdateManager.isUpdateSizeWithinLimit(1024L, 1025L))
        assertFalse(AppUpdateManager.isUpdateSizeWithinLimit(-2L, 1L))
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
        AppUpdateManager.parseManifestBody(valid, "https://example.com/manifest.json", "1.10.30", 76)
        assertEquals(validHash, AppUpdateManager.requirePublishedHash(url))

        val revoked = AppUpdateManager.generateReleaseManifestJson(
            versionName = "1.10.33", versionCode = 79,
            apkUrl = url, sha256Hex = "", releaseNotes = "Digest omitted"
        )
        AppUpdateManager.parseManifestBody(revoked, "https://example.com/manifest.json", "1.10.30", 76)
        assertThrows(IOException::class.java) { AppUpdateManager.requirePublishedHash(url) }
    }

    @Test
    fun paddedManifestApkUrlUsesNormalizedDigestCacheKey() {
        val url = "https://example.com/releases/padded-url.apk"
        val hash = "a1b2c3d4e5f60718293a4b5c6d7e8f90123456789abcdef0123456789abcdef0"
        val json = """{"versionName":"1.10.32","versionCode":78,"apkUrl":" $url ","sha256":"$hash","notes":"Padded URL"}"""
        val parsed = AppUpdateManager.parseManifestBody(json, "https://example.com/manifest.json", "1.10.30", 76)
        assertEquals(url, parsed.downloadUrl)
        assertEquals(hash, AppUpdateManager.requirePublishedHash(parsed.downloadUrl))
    }


    @Test
    fun directApkEndpointWithoutManifestDigestIsDiscoveredButNotOfferedForInstall() {
        val parsed = AppUpdateManager.parseManifestBody(
            "APK endpoint",
            "https://example.com/releases/app-debug.apk",
            "1.10.30",
            76
        )
        assertFalse(parsed.isUpdateAvailable)
        assertTrue(parsed.summaryMessage.contains("not installable"))
        assertThrows(IOException::class.java) { AppUpdateManager.requirePublishedHash(parsed.downloadUrl) }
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
    @Test
    fun githubReleaseSelectsApkForInstalledEditionAndUsesItsDigest() {
        val fullUrl = "https://github.com/rjmjr69/Nous/releases/download/v1.10.325/NOUS-Full-v1.10.325-build379.apk"
        val liteUrl = "https://github.com/rjmjr69/Nous/releases/download/v1.10.325/NOUS-Lite-v1.10.325-build379.apk"
        val fullHash = "a1b2c3d4e5f60718293a4b5c6d7e8f90123456789abcdef0123456789abcdef0"
        val liteHash = "b1b2c3d4e5f60718293a4b5c6d7e8f90123456789abcdef0123456789abcdef0"
        val release = """{"tag_name":"nous-v1.10.325-build379-abcdef12","body":"Build 379","assets":[
            {"name":"NOUS-Full-v1.10.325-build379.apk","browser_download_url":"$fullUrl","digest":"sha256:$fullHash"},
            {"name":"NOUS-Lite-v1.10.325-build379.apk","browser_download_url":"$liteUrl","digest":"sha256:$liteHash"}
        ]}"""

        val full = AppUpdateManager.parseManifestBody(
            release, "https://api.github.com/repos/rjmjr69/Nous/releases/latest",
            "1.10.324", 378, "com.aetherai.app"
        )
        assertTrue(full.isUpdateAvailable)
        assertEquals(fullUrl, full.downloadUrl)
        assertEquals(fullHash, AppUpdateManager.requirePublishedHash(full.downloadUrl))

        val lite = AppUpdateManager.parseManifestBody(
            release, "https://api.github.com/repos/rjmjr69/Nous/releases/latest",
            "1.10.324-lite", 378, "com.aetherai.app.lite"
        )
        assertTrue(lite.isUpdateAvailable)
        assertEquals(liteUrl, lite.downloadUrl)
        assertEquals(liteHash, AppUpdateManager.requirePublishedHash(lite.downloadUrl))
        assertEquals("1.10.325", lite.remoteVersionName)
        assertEquals(379, lite.remoteVersionCode)
    }

    @Test
    fun installedLiteReleaseBuildIsNotAdvertisedAsAnUpdateAgain() {
        val url = "https://github.com/rjmjr69/Nous/releases/download/nous-v1.10.324-build378-abcdef12/NOUS-Lite-v1.10.324-build378.apk"
        val hash = "c1b2c3d4e5f60718293a4b5c6d7e8f90123456789abcdef0123456789abcdef0"
        val release = """{"tag_name":"nous-v1.10.324-build378-abcdef12","assets":[
            {"name":"NOUS-Lite-v1.10.324-build378.apk","browser_download_url":"$url","digest":"sha256:$hash"}
        ]}"""
        val parsed = AppUpdateManager.parseManifestBody(
            release, "https://api.github.com/repos/rjmjr69/Nous/releases/latest",
            "1.10.324-lite", 378, "com.aetherai.app.lite"
        )
        assertFalse(parsed.isUpdateAvailable)
        assertEquals("1.10.324", parsed.remoteVersionName)
        assertEquals(378, parsed.remoteVersionCode)
    }

    @Test
    fun githubReleaseWithoutSelectedAssetDigestIsNotOfferedForInstall() {
        val url = "https://github.com/rjmjr69/Nous/releases/download/v1.10.325/NOUS-Lite-v1.10.325-build379.apk"
        val release = """{"tag_name":"v1.10.325","assets":[
            {"name":"NOUS-Lite-v1.10.325-build379.apk","browser_download_url":"$url"}
        ]}"""
        val parsed = AppUpdateManager.parseManifestBody(
            release, "https://api.github.com/repos/rjmjr69/Nous/releases/latest",
            "1.10.324-lite", 378, "com.aetherai.app.lite"
        )
        assertFalse(parsed.isUpdateAvailable)
        assertTrue(parsed.summaryMessage.contains("no valid SHA-256 digest"))
        assertThrows(IOException::class.java) { AppUpdateManager.requirePublishedHash(url) }
    }


    @Test
    fun acceptedUpdateResultKeepsItsDigestWhenLaterCheckChangesSameUrl() {
        val url = "https://example.com/releases/racing.apk"
        val firstHash = "a1b2c3d4e5f60718293a4b5c6d7e8f90123456789abcdef0123456789abcdef0"
        val secondHash = "b1b2c3d4e5f60718293a4b5c6d7e8f90123456789abcdef0123456789abcdef0"
        val firstManifest = AppUpdateManager.generateReleaseManifestJson(
            versionName = "1.10.32", versionCode = 78,
            apkUrl = url, sha256Hex = firstHash, releaseNotes = "First check"
        )
        val accepted = AppUpdateManager.parseManifestBody(
            firstManifest, "https://example.com/manifest.json", "1.10.30", 76
        )
        val laterManifest = AppUpdateManager.generateReleaseManifestJson(
            versionName = "1.10.33", versionCode = 79,
            apkUrl = url, sha256Hex = secondHash, releaseNotes = "Later check"
        )
        AppUpdateManager.parseManifestBody(
            laterManifest, "https://example.com/manifest.json", "1.10.30", 76
        )

        assertEquals(firstHash, accepted.publishedSha256)
        assertEquals(secondHash, AppUpdateManager.requirePublishedHash(url))
    }


    @Test
    fun githubReleaseSkipsUndigestedAssetWhenOneVerifiedEditionAssetExists() {
        val unverifiedUrl = "https://github.com/rjmjr69/Nous/releases/download/v1/NOUS-Lite-first.apk"
        val verifiedUrl = "https://github.com/rjmjr69/Nous/releases/download/v1/NOUS-Lite-second.apk"
        val hash = "a1b2c3d4e5f60718293a4b5c6d7e8f90123456789abcdef0123456789abcdef0"
        val release = """{"tag_name":"v1.10.325","assets":[
            {"name":"NOUS-Lite-first.apk","browser_download_url":"$unverifiedUrl"},
            {"name":"NOUS-Lite-second.apk","browser_download_url":"$verifiedUrl","digest":"sha256:$hash"}
        ]}"""
        val parsed = AppUpdateManager.parseManifestBody(
            release, "https://api.github.com/repos/rjmjr69/Nous/releases/latest",
            "1.10.324-lite", 378, "com.aetherai.app.lite"
        )
        assertTrue(parsed.isUpdateAvailable)
        assertEquals(verifiedUrl, parsed.downloadUrl)
        assertEquals(hash, parsed.publishedSha256)
    }

    @Test
    fun githubReleaseRejectsMultipleDigestVerifiedAssetsForSameEdition() {
        val firstUrl = "https://github.com/rjmjr69/Nous/releases/download/v1/NOUS-Lite-first.apk"
        val secondUrl = "https://github.com/rjmjr69/Nous/releases/download/v1/NOUS-Lite-second.apk"
        val firstHash = "a1b2c3d4e5f60718293a4b5c6d7e8f90123456789abcdef0123456789abcdef0"
        val secondHash = "b1b2c3d4e5f60718293a4b5c6d7e8f90123456789abcdef0123456789abcdef0"
        val release = """{"tag_name":"v1.10.325","assets":[
            {"name":"NOUS-Lite-first.apk","browser_download_url":"$firstUrl","digest":"sha256:$firstHash"},
            {"name":"NOUS-Lite-second.apk","browser_download_url":"$secondUrl","digest":"sha256:$secondHash"}
        ]}"""
        assertThrows(IllegalArgumentException::class.java) {
            AppUpdateManager.parseManifestBody(
                release, "https://api.github.com/repos/rjmjr69/Nous/releases/latest",
                "1.10.324-lite", 378, "com.aetherai.app.lite"
            )
        }
    }


    @Test
    fun verifiedApkPromotionAtomicallyReplacesExistingCacheEntry() {
        val directory = Files.createTempDirectory("nous-update-promotion").toFile()
        try {
            val existing = File(directory, "nous-upgrade.apk").apply { writeText("previous-good-apk") }
            val partial = File(directory, "nous-upgrade-unique.part").apply { writeText("verified-new-apk") }

            AppUpdateManager.promoteVerifiedApk(partial, existing)

            assertEquals("verified-new-apk", existing.readText())
            assertFalse(partial.exists())
        } finally {
            directory.deleteRecursively()
        }
    }

    @Test
    fun failedApkPromotionPreservesPreviousCachedFile() {
        val directory = Files.createTempDirectory("nous-update-promotion-failure").toFile()
        try {
            val existing = File(directory, "nous-upgrade.apk").apply { writeText("previous-good-apk") }
            val missingPartial = File(directory, "missing.part")

            assertThrows(IllegalArgumentException::class.java) {
                AppUpdateManager.promoteVerifiedApk(missingPartial, existing)
            }

            assertEquals("previous-good-apk", existing.readText())
        } finally {
            directory.deleteRecursively()
        }
    }

    @Test
    fun abandonedStagingCleanupDeletesOnlyStaleUnlockedFilesAndPreservesCachedApk() {
        val directory = Files.createTempDirectory("nous-update-staging-cleanup").toFile()
        val now = System.currentTimeMillis()
        val stale = File(directory, "nous-upgrade-stale.apk.part").apply {
            writeText("abandoned")
            setLastModified(now - AppUpdateManager.ABANDONED_STAGING_MAX_AGE_MS - 1_000L)
        }
        val active = File(directory, "nous-upgrade-active.apk.part").apply {
            writeText("active")
            setLastModified(now - AppUpdateManager.ABANDONED_STAGING_MAX_AGE_MS - 1_000L)
        }
        val fresh = File(directory, "nous-upgrade-fresh.apk.part").apply { writeText("fresh") }
        val cached = File(directory, "nous-upgrade.apk").apply { writeText("last-known-good") }
        val activeChannel = RandomAccessFile(active, "rw").channel
        val activeLock = activeChannel.lock()
        try {
            val deleted = AppUpdateManager.cleanupAbandonedStagingFiles(
                directory,
                now,
                AppUpdateManager.ABANDONED_STAGING_MAX_AGE_MS
            )

            assertEquals(1, deleted)
            assertFalse(stale.exists())
            assertTrue("An active download must not be reclaimed even with an old mtime.", active.exists())
            assertTrue(fresh.exists())
            assertEquals("last-known-good", cached.readText())
        } finally {
            activeLock.release()
            activeChannel.close()
        }

        assertEquals(
            1,
            AppUpdateManager.cleanupAbandonedStagingFiles(
                directory,
                now,
                AppUpdateManager.ABANDONED_STAGING_MAX_AGE_MS
            )
        )
        assertFalse(active.exists())
        assertTrue(fresh.exists())
        assertEquals("last-known-good", cached.readText())
        directory.deleteRecursively()
    }

}
