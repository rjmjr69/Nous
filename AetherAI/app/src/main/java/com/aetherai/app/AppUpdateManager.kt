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
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.IOException
import java.io.InputStream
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

    /** Compare numeric dotted versions; unknown or non-numeric versions are never upgrades. */
    private fun isStrictlyNewerVersion(remote: String, installed: String): Boolean {
        fun parts(value: String): List<Int>? {
            val match = Regex("""\d+(?:\.\d+)+""").find(value) ?: return null
            return match.value.split('.').map { it.toIntOrNull() ?: return null }
        }
        val remoteParts = parts(remote) ?: return false
        val installedParts = parts(installed) ?: return false
        val width = maxOf(remoteParts.size, installedParts.size)
        for (index in 0 until width) {
            val remotePart = remoteParts.getOrElse(index) { 0 }
            val installedPart = installedParts.getOrElse(index) { 0 }
            if (remotePart != installedPart) return remotePart > installedPart
        }
        return false
    }

    internal fun requirePublishedHash(url: String): String {
        val hash = publishedHashes[url.trim()]
        if (hash.isNullOrBlank()) {
            throw IOException("The update source did not publish a valid SHA-256 digest. The APK will not be installed.")
        }
        return hash
    }

    internal fun readBounded(input: InputStream, maxBytes: Int): ByteArray {
        require(maxBytes >= 0) { "Maximum byte count must not be negative." }
        val output = ByteArrayOutputStream(minOf(maxBytes, 8 * 1024))
        val buffer = ByteArray(8 * 1024)
        var total = 0
        while (total < maxBytes) {
            val count = input.read(buffer, 0, minOf(buffer.size, maxBytes - total))
            when {
                count < 0 -> break
                count == 0 -> {
                    val single = input.read()
                    if (single < 0) break
                    output.write(single)
                    total++
                }
                else -> {
                    output.write(buffer, 0, count)
                    total += count
                }
            }
        }
        return output.toByteArray()
    }

    private const val MAX_MANIFEST_BYTES = 256L * 1024L
    private const val MAX_APK_BYTES = 128L * 1024L * 1024L

    private val client = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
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

    internal fun normalizeInstalledVersionName(versionName: String): String =
        versionName.trim().removeSuffix("-test").removeSuffix("-lite").removeSuffix("-test")

    internal fun isLitePackageName(packageName: String?): Boolean =
        packageName?.split('.')?.any { it.equals("lite", ignoreCase = true) } == true

    internal fun isTestPackageName(packageName: String?): Boolean =
        packageName?.split('.')?.any { it.equals("test", ignoreCase = true) } == true

    internal fun isTestAssetName(assetName: String): Boolean =
        Regex("""(?:^|[-_.])test(?:[-_.]|$)""", RegexOption.IGNORE_CASE).containsMatchIn(assetName)

    internal fun requireMatchingPackageName(installedPackageName: String, candidatePackageName: String?) {
        if (installedPackageName.isBlank() || candidatePackageName.isNullOrBlank()) {
            throw IOException("The downloaded APK package identity could not be verified. The APK will not be installed.")
        }
        if (candidatePackageName != installedPackageName) {
            throw IOException(
                "The downloaded APK belongs to $candidatePackageName, not the installed $installedPackageName app. " +
                    "Preview/test builds must be installed side by side, not through Install Upgrade."
            )
        }
    }

    fun generateReleaseManifestJson(
        versionName: String,
        versionCode: Int,
        apkUrl: String,
        sha256Hex: String,
        releaseNotes: String,
        packageName: String? = null
    ): String {
        val obj = JSONObject()
        obj.put("versionName", versionName.trim())
        obj.put("versionCode", versionCode)
        obj.put("apkUrl", apkUrl.trim())
        if (sha256Hex.isNotBlank()) {
            obj.put("sha256", sha256Hex.removePrefix("sha256:").trim().lowercase())
        }
        obj.put("notes", releaseNotes.trim())
        packageName?.trim()?.takeIf { it.isNotBlank() }?.let { obj.put("packageName", it) }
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
            val expectedEdition = if (isLitePackageName(installedPackageName)) "lite" else "full"
            val expectedTestVariant = isTestPackageName(installedPackageName)
            val eligibleAssets = mutableListOf<Triple<String, String, String>>()
            val matchingAssets = mutableListOf<Pair<String, String>>()
            val variantMismatchAssets = mutableListOf<Pair<String, String>>()
            if (assets != null) {
                for (i in 0 until assets.length()) {
                    val asset = assets.optJSONObject(i) ?: continue
                    val assetName = asset.optString("name", "")
                    val browserUrl = asset.optString("browser_download_url", "").trim()
                    if (!assetName.endsWith(".apk", ignoreCase = true) ||
                        !assetName.contains(expectedEdition, ignoreCase = true) ||
                        browserUrl.isBlank()
                    ) continue
                    if (isTestAssetName(assetName) != expectedTestVariant) {
                        variantMismatchAssets += assetName to browserUrl
                        continue
                    }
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
            if (eligibleAssets.isEmpty() && matchingAssets.isEmpty() && variantMismatchAssets.isNotEmpty()) {
                variantMismatchAssets.forEach { (_, url) -> rememberHash(url, "") }
                val previewKind = if (expectedTestVariant) "production" else "preview/test"
                return UpdateCheckResult(
                    currentVersionName = curName,
                    currentVersionCode = curCode,
                    remoteVersionName = releaseVersionName.ifBlank { "GitHub Release" },
                    remoteVersionCode = releaseBuildCode,
                    downloadUrl = sourceUrl,
                    releaseNotes = notes,
                    isUpdateAvailable = false,
                    summaryMessage = "This release contains only $previewKind APK assets for a different package identity. It is not an in-place upgrade; install it side by side if that is what you intend.",
                    publishedSha256 = null
                )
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
            val installedComparableName = normalizeInstalledVersionName(curName)
            val newerVersion = when {
                releaseBuildCode != null -> releaseBuildCode > curCode
                releaseVersionName.isNotBlank() -> isStrictlyNewerVersion(releaseVersionName, installedComparableName)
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
            val manifestPackageName = jsonObj.optString("packageName", "").trim()
            if (installedPackageName != null && manifestPackageName.isNotBlank() &&
                manifestPackageName != installedPackageName
            ) {
                rememberHash(apkUrl, "")
                return UpdateCheckResult(
                    currentVersionName = curName,
                    currentVersionCode = curCode,
                    remoteVersionName = remoteName,
                    remoteVersionCode = remoteCode,
                    downloadUrl = sourceUrl,
                    releaseNotes = notes,
                    isUpdateAvailable = false,
                    summaryMessage = "The update manifest targets $manifestPackageName, not installed package $installedPackageName. It cannot replace this installation.",
                    publishedSha256 = null
                )
            }
            rememberHash(apkUrl, manifestDigest.orEmpty())
            val available = when {
                remoteCode != null && remoteCode > 0 -> remoteCode > curCode
                remoteName != null -> isStrictlyNewerVersion(remoteName, normalizeInstalledVersionName(curName))
                else -> false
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

                val responseBody = response.body ?: throw IOException("Upgrade service returned an empty manifest.")
                if (responseBody.contentLength() > MAX_MANIFEST_BYTES) throw IOException("Upgrade manifest exceeds the 256 KiB safety limit.")
                val bytes = responseBody.byteStream().use { readBounded(it, (MAX_MANIFEST_BYTES + 1).toInt()) }
                if (bytes.size.toLong() > MAX_MANIFEST_BYTES) throw IOException("Upgrade manifest exceeds the 256 KiB safety limit.")
                parseManifestBody(bytes.toString(Charsets.UTF_8).trim(), trimmed, curName, curCode, context.packageName)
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
        val apkFile = File(updatesDir, "nous-upgrade.apk")
        if (apkFile.exists()) apkFile.delete()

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
            if (body.contentLength() > MAX_APK_BYTES) throw IOException("Upgrade APK exceeds the 128 MiB safety limit.")
            body.byteStream().use { input ->
                FileOutputStream(apkFile).use { output ->
                    val buf = ByteArray(8192)
                    var total = 0L
                    var read: Int
                    while (input.read(buf).also { read = it } != -1) {
                        total += read
                        if (total > MAX_APK_BYTES) throw IOException("Upgrade APK exceeded the 128 MiB safety limit and was rejected.")
                        output.write(buf, 0, read)
                    }
                    output.flush()
                }
            }
        }
        require(apkFile.exists() && apkFile.length() > 1024L) {
            "Downloaded file is too small (${apkFile.length()} bytes) to be a valid Android APK."
        }
        val headerBytes = ByteArray(4)
        FileInputStream(apkFile).use { it.read(headerBytes) }
        val isZipApk = headerBytes[0] == 0x50.toByte() && headerBytes[1] == 0x4B.toByte() &&
            headerBytes[2] == 0x03.toByte() && headerBytes[3] == 0x04.toByte()
        require(isZipApk) {
            "Downloaded file is not a valid APK binary (likely an HTML login/redirect page). Use a direct public .apk download URL."
        }
        val digest = MessageDigest.getInstance("SHA-256")
        FileInputStream(apkFile).use { input ->
            val buffer = ByteArray(8192)
            var count: Int
            while (input.read(buffer).also { count = it } != -1) digest.update(buffer, 0, count)
        }
        val actualHash = digest.digest().joinToString("") { "%02x".format(it) }
        if (expectedHash != actualHash) {
            apkFile.delete()
            throw IOException("The downloaded APK does not match the published SHA-256 checksum, so it was deleted. Do not install it.")
        }
        val archiveFlags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            android.content.pm.PackageManager.GET_SIGNING_CERTIFICATES
        } else {
            @Suppress("DEPRECATION")
            android.content.pm.PackageManager.GET_SIGNATURES
        }
        val archiveInfo = context.packageManager.getPackageArchiveInfo(apkFile.absolutePath, archiveFlags)
            ?: run { apkFile.delete(); throw IOException("Downloaded file is not a readable Android package.") }
        try {
            requireMatchingPackageName(context.packageName, archiveInfo.packageName)
        } catch (failure: IOException) {
            apkFile.delete()
            throw failure
        }
        val currentVersion = getCurrentVersionInfo(context).second
        val candidateVersion = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) archiveInfo.longVersionCode.toInt() else {
            @Suppress("DEPRECATION")
            archiveInfo.versionCode
        }
        if (candidateVersion <= currentVersion) {
            apkFile.delete()
            throw IOException("Update package version is not newer than the installed build.")
        }
        val candidateSignatures = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val signingInfo = archiveInfo.signingInfo
            if (signingInfo != null) {
                if (signingInfo.hasMultipleSigners()) signingInfo.apkContentsSigners else signingInfo.signingCertificateHistory
            } else emptyArray()
        } else {
            @Suppress("DEPRECATION")
            archiveInfo.signatures ?: emptyArray()
        }
        val installedFingerprint = getInstalledSigningSha256(context).replace(":", "").lowercase()
        val candidateFingerprints = candidateSignatures.map { signature ->
            MessageDigest.getInstance("SHA-256").digest(signature.toByteArray()).joinToString("") { "%02x".format(it) }
        }
        if (installedFingerprint == "unavailable" || installedFingerprint !in candidateFingerprints) {
            apkFile.delete()
            throw IOException("Update signing certificate does not match the installed NOUS signing identity. The APK was deleted.")
        }
        val sizeKb = apkFile.length() / 1024
        onProgress(
            "SHA-256 verified ($sizeKb KB). Launching Android package installer…"
        )
        withContext(Dispatchers.Main) {
            launchPackageInstaller(context, apkFile)
        }
        apkFile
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
