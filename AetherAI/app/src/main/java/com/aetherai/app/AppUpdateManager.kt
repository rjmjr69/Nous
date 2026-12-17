package com.aetherai.app

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.RandomAccessFile
import java.io.IOException
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.security.MessageDigest
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit

data class UpdateCheckResult(
    val currentVersionName: String,
    val currentVersionCode: Int,
    val remoteVersionName: String?,
    val remoteVersionCode: Int?,
    val downloadUrl: String,
    val releaseNotes: String,
    val isUpdateAvailable: Boolean,
    val summaryMessage: String,
    val publishedSha256: String? = null
)

object AppUpdateManager {
    internal const val MAX_UPDATE_APK_BYTES = 100L * 1024L * 1024L
    internal const val ABANDONED_STAGING_MAX_AGE_MS = 24L * 60L * 60L * 1000L

    /**
     * Reclaim only stale NOUS staging files. Active downloads hold an exclusive OS file lock,
     * so even an unusually long-running download is never deleted based on age alone.
     */
    internal fun cleanupAbandonedStagingFiles(
        updatesDir: File,
        nowMillis: Long = System.currentTimeMillis(),
        maxAgeMillis: Long = ABANDONED_STAGING_MAX_AGE_MS
    ): Int {
        if (!updatesDir.isDirectory || maxAgeMillis < 0L) return 0
        val cutoff = nowMillis - maxAgeMillis
        val candidates = updatesDir.listFiles { file ->
            file.isFile && file.name.startsWith("nous-upgrade-") && file.name.endsWith(".apk.part")
        } ?: return 0
        var deleted = 0
        candidates.forEach { file ->
            if (file.lastModified() > cutoff) return@forEach
            val channel = runCatching { RandomAccessFile(file, "rw").channel }.getOrNull()
                ?: return@forEach
            try {
                val lock = runCatching { channel.tryLock() }.getOrNull() ?: return@forEach
                lock.use {
                    if (file.exists() && file.lastModified() <= cutoff && file.delete()) {
                        deleted++
                    }
                }
            } finally {
                runCatching { channel.close() }
            }
        }
        return deleted
    }

    /** Promote a fully verified APK without deleting the last known-good cached APK first. */
    internal fun promoteVerifiedApk(partialFile: File, apkFile: File) {
        require(partialFile.isFile) { "Verified APK staging file is missing." }
        require(partialFile.parentFile?.canonicalFile == apkFile.parentFile?.canonicalFile) {
            "APK staging and destination must be on the same filesystem."
        }
        Files.move(
            partialFile.toPath(),
            apkFile.toPath(),
            StandardCopyOption.ATOMIC_MOVE,
            StandardCopyOption.REPLACE_EXISTING
        )
    }

    internal fun isUpdateSizeWithinLimit(contentLength: Long, downloadedBytes: Long): Boolean =
        contentLength >= -1L &&
            downloadedBytes >= 0L &&
            downloadedBytes <= MAX_UPDATE_APK_BYTES &&
            (contentLength == -1L || (contentLength <= MAX_UPDATE_APK_BYTES && downloadedBytes <= contentLength))

    /** SHA-256 values published by the update source, keyed by download URL. */
    private val publishedHashes = ConcurrentHashMap<String, String>()

    private fun normalizedHash(raw: String): String? =
        raw.removePrefix("sha256:").trim().lowercase().takeIf { hex ->
            hex.length == 64 && hex.all { it in "0123456789abcdef" }
        }

    private fun rememberHash(url: String, raw: String) {
        val normalizedUrl = url.trim()
        if (normalizedUrl.isBlank()) return
        val hex = normalizedHash(raw)
        if (hex != null) {
            publishedHashes[normalizedUrl] = hex
        } else {
            // A later manifest without a valid digest revokes any previously cached value.
            publishedHashes.remove(normalizedUrl)
        }
    }

    internal fun requirePublishedHash(url: String): String {
        val hash = publishedHashes[url.trim()]
        if (hash.isNullOrBlank()) {
            throw IOException("The update source did not publish a valid SHA-256 digest. The APK will not be installed.")
        }
        return hash
    }

    private val client = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .callTimeout(5, TimeUnit.MINUTES)
        .followRedirects(true)
        .followSslRedirects(false)
        .build()

    fun getCurrentVersionInfo(context: Context): Pair<String, Int> {
        return runCatching {
            val pInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                context.packageManager.getPackageInfo(
                    context.packageName,
                    android.content.pm.PackageManager.PackageInfoFlags.of(0)
                )
            } else {
                @Suppress("DEPRECATION")
                context.packageManager.getPackageInfo(context.packageName, 0)
            }
            val vName = pInfo.versionName ?: "1.10.31"
            val vCode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                pInfo.longVersionCode.toInt()
            } else {
                @Suppress("DEPRECATION")
                pInfo.versionCode
            }
            vName to vCode
        }.getOrDefault("1.10.31" to 77)
    }

    fun getInstalledSigningSha256(context: Context): String {
        return runCatching {
            val pm = context.packageManager
            val signatures = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                val pInfo = pm.getPackageInfo(
                    context.packageName,
                    android.content.pm.PackageManager.GET_SIGNING_CERTIFICATES
                )
                val signingInfo = pInfo.signingInfo
                if (signingInfo != null) {
                    if (signingInfo.hasMultipleSigners()) signingInfo.apkContentsSigners
                    else signingInfo.signingCertificateHistory
                } else emptyArray()
            } else {
                @Suppress("DEPRECATION")
                pm.getPackageInfo(context.packageName, android.content.pm.PackageManager.GET_SIGNATURES).signatures
                    ?: emptyArray()
            }
            val firstCert = signatures.firstOrNull()?.toByteArray() ?: return@runCatching "Unavailable"
            val digest = MessageDigest.getInstance("SHA-256").digest(firstCert)
            digest.joinToString(":") { "%02X".format(it) }
        }.getOrDefault("Unavailable")
    }

    fun generateReleaseManifestJson(
        versionName: String,
        versionCode: Int,
        apkUrl: String,
        sha256Hex: String,
        releaseNotes: String
    ): String {
        val obj = JSONObject()
        obj.put("versionName", versionName.trim())
        obj.put("versionCode", versionCode)
        obj.put("apkUrl", apkUrl.trim())
        if (sha256Hex.isNotBlank()) {
            obj.put("sha256", sha256Hex.removePrefix("sha256:").trim().lowercase())
        }
        obj.put("notes", releaseNotes.trim())
        return obj.toString(2)
    }

    fun parseManifestBody(
        body: String,
        sourceUrl: String,
        curName: String,
        curCode: Int,
        installedPackageName: String? = null
    ): UpdateCheckResult {
        val trimmedBody = body.trim()
        val jsonObj = runCatching { JSONObject(trimmedBody) }.getOrNull()
        if (jsonObj != null && jsonObj.has("assets") && jsonObj.has("tag_name")) {
            val tagName = jsonObj.optString("tag_name", "").trim()
            val releaseVersionName = Regex("""(?:^|[-_])v?(\d+\.\d+\.\d+)(?:[-_]|$)""")
                .find(tagName)?.groupValues?.get(1) ?: tagName.removePrefix("v")
            val releaseBuildCode = Regex("""(?:^|[-_])build(\d+)(?:[-_]|$)""", RegexOption.IGNORE_CASE)
                .find(tagName)?.groupValues?.get(1)?.toIntOrNull()
            val notes = jsonObj.optString("body", "GitHub Release $releaseVersionName").trim()
            val assets = jsonObj.optJSONArray("assets")
            val expectedEdition = if (installedPackageName?.endsWith(".lite", ignoreCase = true) == true) "lite" else "full"
            val eligibleAssets = mutableListOf<Triple<String, String, String>>()
            val matchingAssets = mutableListOf<Pair<String, String>>()
            if (assets != null) {
                for (i in 0 until assets.length()) {
                    val asset = assets.optJSONObject(i) ?: continue
                    val assetName = asset.optString("name", "")
                    val browserUrl = asset.optString("browser_download_url", "").trim()
                    if (!assetName.endsWith(".apk", ignoreCase = true) ||
                        !assetName.contains(expectedEdition, ignoreCase = true) ||
                        browserUrl.isBlank()
                    ) continue
                    matchingAssets += assetName to browserUrl
                    val digest = asset.optString("digest", "")
                        .removePrefix("sha256:")
                        .trim()
                        .lowercase()
                    if (digest.length == 64 && digest.all { it in "0123456789abcdef" }) {
                        eligibleAssets += Triple(assetName, browserUrl, digest)
                    }
                }
            }
            if (eligibleAssets.isEmpty() && matchingAssets.isNotEmpty()) {
                // A digest-less release is a normal, non-installable update state, not a parser crash.
                // Revoke any previously cached digest for every matching URL before returning.
                matchingAssets.forEach { (_, url) -> rememberHash(url, "") }
                val candidateUrl = matchingAssets.singleOrNull()?.second ?: sourceUrl
                return UpdateCheckResult(
                    currentVersionName = curName,
                    currentVersionCode = curCode,
                    remoteVersionName = releaseVersionName.ifBlank { "GitHub Release" },
                    remoteVersionCode = releaseBuildCode,
                    downloadUrl = candidateUrl,
                    releaseNotes = notes,
                    isUpdateAvailable = false,
                    summaryMessage = "GitHub Release $releaseVersionName has $expectedEdition APK assets, but no valid SHA-256 digest is published for any matching asset. The update is not installable until its digest is published.",
                    publishedSha256 = null
                )
            }
            require(eligibleAssets.isNotEmpty()) {
                "GitHub release '$tagName' has no $expectedEdition APK asset for this installation."
            }
            require(eligibleAssets.size == 1) {
                "GitHub release '$tagName' has multiple digest-verified $expectedEdition APK assets; refusing ambiguous selection."
            }
            val (selectedAssetName, apkDownloadUrl, selectedDigest) = eligibleAssets.single()
            rememberHash(apkDownloadUrl, selectedDigest)
            val hasUsableDigest = true
            val installedComparableName = curName.removeSuffix("-lite")
            val newerVersion = when {
                releaseBuildCode != null -> releaseBuildCode > curCode
                releaseVersionName.isNotBlank() -> releaseVersionName != installedComparableName
                else -> false
            }
            val available = newerVersion && hasUsableDigest
            val summary = when {
                !hasUsableDigest -> "GitHub Release $releaseVersionName contains $selectedAssetName, but that asset has no valid SHA-256 digest. The update is not installable until its digest is published."
                available -> "GitHub Release $releaseVersionName (build $releaseBuildCode) found for the $expectedEdition edition (installed: $curName / build $curCode)."
                else -> "Installed version $curName ($curCode) matches GitHub release $releaseVersionName (build $releaseBuildCode)."
            }
            return UpdateCheckResult(
                currentVersionName = curName,
                currentVersionCode = curCode,
                remoteVersionName = releaseVersionName.ifBlank { "GitHub Release" },
                remoteVersionCode = releaseBuildCode,
                downloadUrl = apkDownloadUrl,
                releaseNotes = notes,
                isUpdateAvailable = available,
                summaryMessage = summary,
                // Bind the accepted result to this response, not the mutable shared cache.
                publishedSha256 = selectedDigest
            )
        } else if (jsonObj != null && (jsonObj.has("versionCode") || jsonObj.has("apkUrl") || jsonObj.has("url") || jsonObj.has("versionName"))) {
            val remoteCode = if (jsonObj.has("versionCode")) jsonObj.optInt("versionCode", -1) else null
            val remoteName = jsonObj.optString("versionName", jsonObj.optString("version", "")).takeIf { it.isNotBlank() }
            val apkUrl = jsonObj.optString("apkUrl", jsonObj.optString("url", sourceUrl)).ifBlank { sourceUrl }.trim()
            val notes = jsonObj.optString("notes", jsonObj.optString("changelog", "Upgrade package from configured service.")).trim()
            val manifestDigest = normalizedHash(jsonObj.optString("sha256", ""))
            rememberHash(apkUrl, manifestDigest.orEmpty())
            val available = when {
                remoteCode != null && remoteCode > 0 -> remoteCode > curCode
                remoteName != null && remoteName != curName -> true
                else -> true
            }
            val msg = if (available) {
                "Upgrade available (${remoteName ?: "remote"} / code ${remoteCode ?: "?"}) over installed $curName ($curCode)."
            } else {
                "Installed version $curName ($curCode) matches ${remoteName ?: "remote"} (${remoteCode ?: curCode})."
            }
            return UpdateCheckResult(
                currentVersionName = curName,
                currentVersionCode = curCode,
                remoteVersionName = remoteName,
                remoteVersionCode = remoteCode,
                downloadUrl = apkUrl,
                releaseNotes = notes,
                isUpdateAvailable = available,
                summaryMessage = msg,
                // Bind the accepted result to this manifest, not the mutable shared cache.
                publishedSha256 = manifestDigest
            )
        } else {
            require(!trimmedBody.startsWith("<!DOCTYPE", ignoreCase = true) && !trimmedBody.startsWith("<html", ignoreCase = true)) {
                "URL returned an HTML webpage instead of a JSON manifest or direct .apk binary. Paste the direct .apk link or GitHub releases URL."
            }
            return UpdateCheckResult(
                currentVersionName = curName,
                currentVersionCode = curCode,
                remoteVersionName = "Direct APK Endpoint",
                remoteVersionCode = null,
                downloadUrl = sourceUrl,
                releaseNotes = "Direct APK download URL configured.",
                // A discovered direct APK URL is not installable until a trusted
                // manifest publishes its SHA-256 digest. Do not advertise a dead-end install action.
                isUpdateAvailable = false,
                summaryMessage = "A direct APK endpoint was discovered, but it is not installable yet: publish a versioned manifest with a valid SHA-256 digest or use a GitHub Release asset."
            )
        }
    }

    fun canRequestPackageInstalls(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.packageManager.canRequestPackageInstalls()
        } else {
            true
        }
    }

    fun openUnknownSourcesSettings(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val intent = Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:${context.packageName}")
            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        }
    }

    private fun normalizeManifestOrGithubUrl(rawUrl: String): String {
        val trimmed = rawUrl.trim()
        val ghTagRegex = Regex("^https?://github\\.com/([^/]+)/([^/]+)/releases/tag/([^/?#]+)", RegexOption.IGNORE_CASE)
        val tagMatch = ghTagRegex.find(trimmed)
        if (tagMatch != null) {
            val owner = tagMatch.groupValues[1]
            val repo = tagMatch.groupValues[2].removeSuffix(".git")
            val tag = tagMatch.groupValues[3]
            return "https://api.github.com/repos/$owner/$repo/releases/tags/$tag"
        }
        val ghReleaseRegex = Regex("^https?://github\\.com/([^/]+)/([^/]+)/releases(?:/latest)?/?$", RegexOption.IGNORE_CASE)
        val match = ghReleaseRegex.find(trimmed)
        if (match != null) {
            val owner = match.groupValues[1]
            val repo = match.groupValues[2].removeSuffix(".git")
            return "https://api.github.com/repos/$owner/$repo/releases/latest"
        }
        return trimmed
    }

    suspend fun checkUpgradeService(context: Context, serviceUrl: String): UpdateCheckResult =
        withContext(Dispatchers.IO) {
            val trimmed = normalizeManifestOrGithubUrl(serviceUrl)
            require(trimmed.startsWith("https://", ignoreCase = true)) {
                "Update links must start with https:// so the download cannot be tampered with."
            }
            val (curName, curCode) = getCurrentVersionInfo(context)
            val request = Request.Builder()
                .url(trimmed)
                .header("Accept", "application/vnd.github+json, application/json, */*")
                .header("User-Agent", "NOUS-Android/$curName")
                .get()
                .build()
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    throw IOException("Upgrade service returned HTTP ${response.code}.")
                }
                val contentType = response.header("Content-Type").orEmpty()
                if (contentType.contains("application/vnd.android.package-archive", ignoreCase = true) ||
                    trimmed.endsWith(".apk", ignoreCase = true)
                ) {
                    return@use UpdateCheckResult(
                        currentVersionName = curName,
                        currentVersionCode = curCode,
                        remoteVersionName = "Direct APK Endpoint",
                        remoteVersionCode = null,
                        downloadUrl = "",
                        releaseNotes = "Direct APK endpoints are not accepted because this source does not publish a verified SHA-256 digest. Configure a signed update manifest or GitHub release that publishes the APK digest.",
                        isUpdateAvailable = false,
                        summaryMessage = "This direct APK source cannot be installed safely. Configure a digest-bearing update manifest or GitHub release before upgrading."
                    )
                }

                val body = response.body?.string().orEmpty().trim()
                parseManifestBody(body, trimmed, curName, curCode, context.packageName)
            }
        }

    suspend fun downloadAndTriggerInstall(
        context: Context,
        apkUrl: String,
        expectedSha256: String? = null,
        onProgress: (String) -> Unit = {}
    ): File = withContext(Dispatchers.IO) {
        val trimmed = apkUrl.trim()
        require(trimmed.startsWith("https://", ignoreCase = true)) {
            "Upgrade download URL must start with https://."
        }
        // Reject a missing or revoked digest before progress UI, disk writes or network I/O.
        val expectedHash = expectedSha256?.trim()?.lowercase()?.also { hash ->
            require(hash.length == 64 && hash.all { it in "0123456789abcdef" }) {
                "The accepted update result has no valid SHA-256 digest."
            }
        } ?: requirePublishedHash(trimmed)
        onProgress("Downloading upgrade APK…")
        val updatesDir = File(context.cacheDir, "updates").apply { mkdirs() }
        require(updatesDir.isDirectory) { "Upgrade cache directory is unavailable." }
        val apkFile = File(updatesDir, "nous-upgrade.apk")
        // Reclaim only stale, unlocked staging files from previous processes. Active
        // downloads hold an OS lock and are excluded even if their mtime is old.
        cleanupAbandonedStagingFiles(updatesDir)
        // Each concurrent download owns a unique staging file; one cancelled request
        // can never delete another request's in-flight bytes.
        val partialFile = File.createTempFile("nous-upgrade-", ".apk.part", updatesDir)
        val stagingChannel = RandomAccessFile(partialFile, "rw").channel
        val stagingLock = try {
            stagingChannel.lock()
        } catch (error: Exception) {
            runCatching { stagingChannel.close() }
            partialFile.delete()
            throw IOException("Could not protect the active upgrade staging file.", error)
        }

        try {
            val request = Request.Builder()
                .url(trimmed)
                .header("Accept", "application/vnd.android.package-archive, application/octet-stream, */*")
                .header("User-Agent", "NOUS-Android-Updater")
                .get()
                .build()
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    throw IOException("Failed to download APK (HTTP ${response.code}).")
                }
                val body = response.body ?: throw IOException("Upgrade server returned an empty download body.")
                val declaredLength = body.contentLength()
                if (!isUpdateSizeWithinLimit(declaredLength, 0L)) {
                    throw IOException("The published APK exceeds the 100 MiB update download limit.")
                }
                body.byteStream().use { input ->
                    FileOutputStream(partialFile, false).use { output ->
                        val buf = ByteArray(8192)
                        var downloaded = 0L
                        while (true) {
                            val read = input.read(buf)
                            if (read == -1) break
                            downloaded += read.toLong()
                            if (!isUpdateSizeWithinLimit(declaredLength, downloaded)) {
                                throw IOException("The APK download exceeded its declared length or the 100 MiB safety limit.")
                            }
                            output.write(buf, 0, read)
                        }
                        if (declaredLength >= 0L && downloaded != declaredLength) {
                            throw IOException("The APK download ended before its declared content length.")
                        }
                        output.flush()
                        output.fd.sync()
                    }
                }
            }
            require(partialFile.exists() && partialFile.length() > 1024L) {
                "Downloaded file is too small (${partialFile.length()} bytes) to be a valid Android APK."
            }
            val headerBytes = ByteArray(4)
            val headerRead = FileInputStream(partialFile).use { it.read(headerBytes) }
            val isZipApk = headerRead == 4 &&
                headerBytes[0] == 0x50.toByte() && headerBytes[1] == 0x4B.toByte() &&
                headerBytes[2] == 0x03.toByte() && headerBytes[3] == 0x04.toByte()
            require(isZipApk) {
                "Downloaded file is not a valid APK binary (likely an HTML login/redirect page). Use a direct public .apk download URL."
            }
            val digest = MessageDigest.getInstance("SHA-256")
            FileInputStream(partialFile).use { input ->
                val buffer = ByteArray(8192)
                var count: Int
                while (input.read(buffer).also { count = it } != -1) digest.update(buffer, 0, count)
            }
            val actualHash = digest.digest().joinToString("") { "%02x".format(it) }
            if (expectedHash != actualHash) {
                throw IOException("The downloaded APK does not match the published SHA-256 checksum. The partial file was deleted; do not install it.")
            }
            try {
                promoteVerifiedApk(partialFile, apkFile)
            } catch (error: Exception) {
                throw IOException("The verified APK could not be atomically promoted; the previous cached APK was preserved.", error)
            }
            val sizeKb = apkFile.length() / 1024
            onProgress("SHA-256 verified ($sizeKb KB). Launching Android package installer…")
            withContext(Dispatchers.Main) {
                launchPackageInstaller(context, apkFile)
            }
            apkFile
        } catch (error: Exception) {
            partialFile.delete()
            throw error
        } finally {
            runCatching { stagingLock.release() }
            runCatching { stagingChannel.close() }
        }
    }

    fun launchPackageInstaller(context: Context, apkFile: File) {
        val apkUri: Uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            apkFile
        )
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(apkUri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
            putExtra(Intent.EXTRA_NOT_UNKNOWN_SOURCE, true)
        }
        val resolvedTargets = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            context.packageManager.queryIntentActivities(intent, android.content.pm.PackageManager.ResolveInfoFlags.of(0L))
        } else {
            @Suppress("DEPRECATION") context.packageManager.queryIntentActivities(intent, 0)
        }
        resolvedTargets.forEach { info ->
            val pkg = info.activityInfo?.packageName
            if (!pkg.isNullOrBlank()) {
                context.grantUriPermission(pkg, apkUri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
        }
        if (resolvedTargets.isNotEmpty()) {
            context.startActivity(intent)
        } else {
            val browserIntent = Intent(Intent.ACTION_VIEW, apkUri).apply {
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(browserIntent)
        }
    }
}
