package com.aetherai.app.data

import java.util.Locale
import java.nio.file.Files
import java.nio.file.StandardCopyOption

import android.app.ActivityManager
import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.os.Build
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext
import java.io.File
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.job
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.DisposableHandle
import kotlinx.coroutines.CancellationException
import java.security.MessageDigest
import java.net.URL
import java.net.HttpURLConnection
import java.io.FileOutputStream
import java.io.BufferedOutputStream
import java.io.BufferedInputStream
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.sync.Mutex

enum class LocalAcceleratorMode(val id: String, val label: String) {
    AUTO("auto", "Auto (NPU -> GPU -> CPU)"),
    NPU("npu", "NPU (Neural Engine / Hexagon)"),
    GPU("gpu", "GPU (OpenCL)"),
    CPU("cpu", "CPU (ARM NEON)");

    companion object {
        fun fromId(id: String?): LocalAcceleratorMode =
            entries.firstOrNull { it.id.equals(id?.trim(), ignoreCase = true) } ?: AUTO
    }
}

data class LocalDeviceHardwareReport(
    val socSummary: String,
    val totalRamMb: Long,
    val availableRamMb: Long,
    val supports64Bit: Boolean,
    val hasEnoughRamForSmallModel: Boolean,
    val recommendedBackend: LocalAcceleratorMode
)

data class LocalModelCatalogSpec(
    val id: String,
    val name: String,
    val fileNameHint: String,
    val approxSizeLabel: String,
    val approxSizeBytes: Long,
    val minTotalRamGb: Int,
    val capabilities: String,
    val bestFor: String,
    val downloadUrl: String? = null,
    val downloadNote: String? = null
)

data class LocalModelPreflightReport(
    val fileName: String,
    val fileSizeBytes: Long,
    val fileSizeFormatted: String,
    val freeInternalStorageBytes: Long,
    val freeInternalStorageFormatted: String,
    val availableRamMb: Long,
    val totalRamMb: Long,
    val hasEnoughDiskSpace: Boolean,
    val hasEnoughRam: Boolean,
    val matchedCatalogSpec: LocalModelCatalogSpec?,
    val warningMessage: String?
)

data class LocalModelIntrospection(
    val fileName: String,
    val sizeBytes: Long,
    val sizeFormatted: String,
    val formatLabel: String,
    val estimatedRamFootprintMb: Long,
    val fitsComfortablyInRam: Boolean,
    val recommendationNote: String
)

data class LocalModelFileInfo(
    val name: String,
    val absolutePath: String,
    val sizeBytes: Long,
    /** True when setup reused an already accepted model rather than downloading a pending candidate. */
    val reusedAcceptedModel: Boolean = false
) {
    val sizeFormatted: String
        get() {
            val mb = sizeBytes / (1024.0 * 1024.0)
            return if (mb >= 1024.0) String.format(Locale.ROOT, "%.2f GB", mb / 1024.0) else String.format(Locale.ROOT, "%.1f MB", mb)
        }
}

internal class LocalModelDownloadGate {
    private val mutex = Mutex()

    suspend fun <T> withExclusiveDownload(block: suspend () -> T): T = mutex.withLock {
        block()
    }
}

internal class LocalEngineSessionGate {
    private val mutex = Mutex()
    private var closed = false

    suspend fun <T> withOpenSession(block: suspend () -> T): T = mutex.withLock {
        check(!closed) { "The on-device model session is closed." }
        block()
    }

    suspend fun close(block: suspend () -> Unit) {
        mutex.withLock {
            if (!closed) {
                closed = true
                block()
            }
        }
    }
}

interface LocalInferenceSession {
    val activeBackendLabel: String
    fun streamReply(promptText: String, systemPrompt: String): Flow<String>
}

/**
 * Provides the shared local-model interface; the selected flavor supplies the inference runtime.
 */

internal class LocalModelFileOperationGate {
    private val mutex = Mutex()

    suspend fun <T> withExclusiveOperation(block: suspend () -> T): T = mutex.withLock {
        block()
    }
}

internal fun restorePreviousModelAfterFailedPromotion(backup: File, target: File, hadPrevious: Boolean): Boolean =
    !hadPrevious || backup.renameTo(target)

/**
 * A promotion marker is written before either rename. Its state lets startup distinguish
 * a crash before replacement from a crash after the candidate became the target.
 */
private const val MODEL_ACTIVATION_REJECTED_SUFFIX = ".activation-rejected"
private const val MODEL_PROMOTION_PENDING_WITH_PREVIOUS = "promotion-pending-with-previous"
private const val MODEL_PROMOTION_PENDING_WITHOUT_PREVIOUS = "promotion-pending-without-previous"
private const val MODEL_ACTIVATION_REJECTED = "activation rejected"

internal fun writeTextAtomically(target: File, value: String): Boolean {
    val parent = target.parentFile ?: return false
    if (!parent.exists() && !parent.mkdirs()) return false
    val temporary = File(parent, ".${target.name}.${java.util.UUID.randomUUID()}.tmp")
    return try {
        FileOutputStream(temporary).use { output ->
            output.write(value.toByteArray(Charsets.UTF_8))
            output.fd.sync()
        }
        // Same-directory rename is atomic on Android/Linux and replaces an existing marker.
        Files.move(temporary.toPath(), target.toPath(), StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING)
        true
    } catch (_: Exception) {
        false
    } finally {
        temporary.delete()
    }
}

internal fun recoverModelPromotionBackup(target: File): Boolean {
    val parent = target.parentFile ?: return false
    val backup = File(parent, "${target.name}.previous")
    val marker = File(target.absolutePath + MODEL_ACTIVATION_REJECTED_SUFFIX)
    val markerState = if (marker.isFile) runCatching { marker.readText() }.getOrNull() else null

    if (backup.exists()) {
        if (marker.exists()) {
            val rejectedTargetRemoved = !target.exists() || target.delete()
            if (!rejectedTargetRemoved) return false
            // Delete the marker before consuming the backup. If the process dies after
            // this point, the next pass sees a missing target plus backup and restores it.
            if (!marker.delete() && marker.exists()) return false
            return backup.renameTo(target)
        }
        return if (!target.exists()) backup.renameTo(target) else backup.delete()
    }

    return when (markerState) {
        MODEL_PROMOTION_PENDING_WITH_PREVIOUS -> {
            // The old target was never renamed, so it remains the accepted model.
            if (!target.isFile) return false
            !marker.exists() || marker.delete()
        }
        MODEL_PROMOTION_PENDING_WITHOUT_PREVIOUS -> {
            // The candidate may have reached the target, but there was no previous model.
            if (!target.exists()) !marker.exists() || marker.delete()
            else writeTextAtomically(marker, MODEL_ACTIVATION_REJECTED)
        }
        MODEL_ACTIVATION_REJECTED -> true
        else -> {
            // Unknown/partial marker content is not proof of acceptance. If no target
            // exists, the incomplete pre-rename marker can be removed; otherwise block.
            if (!target.exists()) !marker.exists() || marker.delete() else !marker.exists()
        }
    }
}

/**
 * Promote a fully copied/verified staging file from the same directory. The pending marker
 * is durable before either rename; the previous accepted model remains until smoke inference.
 * Callers must hold LocalModelPathCoordinator's mutation lease and await engine close.
 */
internal fun promoteVerifiedModelFile(
    staged: File,
    target: File,
    retainPreviousUntilAcceptance: Boolean = false,
    markPendingUntilAcceptance: Boolean = false
): Boolean {
    if (!staged.isFile || staged.length() <= 1024L) return false
    val stagedParent = runCatching { staged.canonicalFile.parentFile }.getOrNull() ?: return false
    val targetParent = runCatching { target.canonicalFile.parentFile }.getOrNull() ?: return false
    if (stagedParent != targetParent || !recoverModelPromotionBackup(target)) return false

    val parent = target.parentFile ?: return false
    val backup = File(parent, "${target.name}.previous")
    val marker = File(target.absolutePath + MODEL_ACTIVATION_REJECTED_SUFFIX)
    if (marker.exists() && !backup.exists() && marker.readTextOrNull() == MODEL_ACTIVATION_REJECTED) {
        // A rejected candidate is never a valid rollback source.
        if (target.exists() && !target.delete()) return false
        if (!marker.delete()) return false
    }
    val hadPrevious = target.exists()
    val pendingAcceptance = retainPreviousUntilAcceptance || markPendingUntilAcceptance

    if (pendingAcceptance) {
        val pendingState = if (hadPrevious) MODEL_PROMOTION_PENDING_WITH_PREVIOUS else MODEL_PROMOTION_PENDING_WITHOUT_PREVIOUS
        val written = writeTextAtomically(marker, pendingState) && marker.readTextOrNull() == pendingState
        if (!written) {
            if (marker.exists() && !marker.delete()) return false
            return false
        }
    }

    if (hadPrevious && !target.renameTo(backup)) {
        if (pendingAcceptance) marker.delete()
        return false
    }
    if (!staged.renameTo(target)) {
        val restored = !hadPrevious || restorePreviousModelAfterFailedPromotion(backup, target, hadPrevious = true)
        if (pendingAcceptance && restored) marker.delete()
        return false
    }

    if (pendingAcceptance) {
        val rejectedWritten = writeTextAtomically(marker, MODEL_ACTIVATION_REJECTED) &&
            marker.readTextOrNull() == MODEL_ACTIVATION_REJECTED
        if (!rejectedWritten) {
            val candidateRemoved = target.delete()
            val previousRestored = if (hadPrevious) candidateRemoved && backup.renameTo(target) else candidateRemoved
            if (previousRestored) {
                val recoveryState = if (hadPrevious) MODEL_PROMOTION_PENDING_WITH_PREVIOUS else MODEL_PROMOTION_PENDING_WITHOUT_PREVIOUS
                writeTextAtomically(marker, recoveryState)
                if (!marker.delete() && marker.exists()) return false
            }
            return false
        }
    } else if (hadPrevious) {
        backup.delete()
    }
    return true
}

private fun File.readTextOrNull(): String? = runCatching { readText() }.getOrNull()

internal fun isManagedModelPath(modelsDirectory: File, candidate: File): Boolean {
    val root = runCatching { modelsDirectory.canonicalFile }.getOrNull() ?: return false
    val file = runCatching { candidate.canonicalFile }.getOrNull() ?: return false
    return file.parentFile == root && LocalDeviceProvider.isSupportedModelFileName(file.name)
}

internal fun recoverAllModelPromotionBackups(directory: File): Boolean {
    if (!directory.exists() && !directory.mkdirs()) return false
    val files = directory.listFiles() ?: return false
    val backups = files.filter { it.isFile && it.name.endsWith(".previous", ignoreCase = false) }
    for (backup in backups) {
        val target = File(directory, backup.name.removeSuffix(".previous"))
        if (!recoverModelPromotionBackup(target)) return false
    }
    val pendingMarkers = directory.listFiles { file ->
        file.isFile && file.name.endsWith(MODEL_ACTIVATION_REJECTED_SUFFIX)
    } ?: return false
    for (marker in pendingMarkers) {
        val target = File(directory, marker.name.removeSuffix(MODEL_ACTIVATION_REJECTED_SUFFIX))
        if (!recoverModelPromotionBackup(target)) return false
    }
    val staleStagingFiles = directory.listFiles { file ->
        file.isFile && (file.name.endsWith(".download") || file.name.endsWith(".import"))
    } ?: return false
    return staleStagingFiles.all { it.delete() || !it.exists() }
}

internal fun cleanupPartialModelDownload(partial: File): Boolean =
    !partial.exists() || partial.delete()


class LocalDeviceProvider(
    private val appContext: Context,
    private val modelPathProvider: () -> String,
    private val acceleratorModeProvider: () -> LocalAcceleratorMode,
    private val allowPendingCandidateActivation: Boolean = false
) : AiProvider {
    override val id: String = "local_device"
    override val displayName: String = if (LocalEngineHolder.isAvailable) "On-Device Local AI (NPU / GPU)" else "On-Device Local AI (full runtime required)"
    override val supportsImages: Boolean = false

    override suspend fun generateReply(
        history: List<ChatMessage>,
        apiKey: String,
        model: String,
        options: ChatOptions
    ): String {
        var latest = ""
        streamReply(history, apiKey, model, options).collect { latest = it }
        return latest.ifBlank {
            throw ProviderException(
                providerId = id,
                model = model,
                kind = ProviderFailureKind.MODEL_OR_SERVICE_UNAVAILABLE,
                message = "Local model returned an empty response."
            )
        }
    }

    override fun streamReply(
        history: List<ChatMessage>,
        apiKey: String,
        model: String,
        options: ChatOptions
    ): Flow<String> = flow {
        val requestedModelPath = modelPathProvider()
        LocalModelPathCoordinator.withModelUse("single-native-engine") {
            // Resolve and validate only after acquiring the lease so a concurrent import,
            // download promotion or delete cannot change the selected path mid-resolution.
            val resolvedPath = if (allowPendingCandidateActivation) {
                resolvePendingModelPathForActivation(appContext, requestedModelPath)
            } else {
                resolveModelFilePath(appContext, requestedModelPath, model)
            } ?: throw ProviderException(
                    providerId = id,
                    model = model,
                    kind = ProviderFailureKind.MODEL_OR_SERVICE_UNAVAILABLE,
                    message = "No on-device .litertlm model file is loaded. Import a .litertlm file in Settings -> On-Device Local AI."
                )
            val file = File(resolvedPath)
            if (!file.exists() || file.length() < 1024L) {
                throw ProviderException(
                    providerId = id,
                    model = model,
                    kind = ProviderFailureKind.MODEL_OR_SERVICE_UNAVAILABLE,
                    message = "Local model file not found or incomplete: ${file.name}"
                )
            }

            val hw = inspectHardware(appContext)
            if (!hw.hasEnoughRamForSmallModel) {
                throw ProviderException(
                    providerId = id,
                    model = file.name,
                    kind = ProviderFailureKind.MODEL_OR_SERVICE_UNAVAILABLE,
                    message = "Low available RAM (${hw.availableRamMb} MB free). Close background apps before loading ${file.name}."
                )
            }

            val requestedBackend = acceleratorModeProvider()
            val session = LocalEngineHolder.getOrInitialize(appContext, file.absolutePath, requestedBackend)
            val promptText = buildConversationPrompt(history, options.systemPrompt)
            var accumulated = ""
            session.streamReply(promptText, options.systemPrompt).collect { piece ->
                if (piece.isNotEmpty()) {
                    accumulated += piece
                    emit(accumulated)
                }
            }
        }
    }.flowOn(Dispatchers.IO)

    companion object {
        const val MIN_SAFE_FREE_RAM_MB = 1536L

        const val STARTER_MODEL_FILE_NAME = "qwen3_0.6b_nothink_q4_block32_ekv1280.litertlm"
        const val STARTER_MODEL_SIZE_BYTES = 347_251_840L
        const val STARTER_MODEL_SHA256 = "2df6821ec12702dafd33915e7a1a1adc7c4b053f3672fd9555dfaf3a114c4139"
        const val STARTER_MODEL_DOWNLOAD_URL = "https://huggingface.co/litert-community/Qwen3-0.6B-int4/resolve/677c3daa175e7950962460ef052355a7f92e3049/qwen3_0.6b_nothink_q4_block32_ekv1280.litertlm?download=true"

        private val STARTER_MODEL_REDIRECT_HOSTS = setOf(
            "huggingface.co",
            "cas-server.xethub.hf.co",
            "cas-server.xethub-eu.hf.co",
            "transfer.xethub.hf.co",
            "transfer.xethub-eu.hf.co",
            "us.aws.cdn.hf.co",
            "us.gcp.cdn.hf.co",
            "cdn-lfs-us-1.hf.co",
            "cdn-lfs-eu-1.hf.co"
        )

        internal fun isStarterModelRedirectAllowed(protocol: String, host: String, port: Int): Boolean =
            protocol.equals("https", ignoreCase = true) &&
                host.lowercase(Locale.ROOT) in STARTER_MODEL_REDIRECT_HOSTS &&
                (port == -1 || port == 443)

        internal fun resolveStarterModelRedirect(currentUrl: URL, location: String?): URL {
            require(!location.isNullOrBlank()) {
                "Model download redirect omitted its destination."
            }
            val nextUrl = currentUrl.toURI().resolve(location).toURL()
            require(
                nextUrl.userInfo == null &&
                    nextUrl.ref == null &&
                    isStarterModelRedirectAllowed(nextUrl.protocol, nextUrl.host, nextUrl.port)
            ) {
                "Model download redirect destination is not an approved HTTPS host; download was blocked."
            }
            return nextUrl
        }

        private val modelFileOperationGate = LocalModelFileOperationGate()

        /**
         * Downloads the Apache-2.0 Qwen3 0.6B INT4 no-think starter model only after an
         * explicit owner action. A fixed HTTPS source, exact byte count and SHA-256 pin
         * prevent partial, substituted or corrupted artifacts from entering the model vault.
         */
        fun isStarterDownloadNetworkAllowed(isUnmetered: Boolean, allowMetered: Boolean): Boolean =
            isUnmetered || allowMetered

        fun hasUnmeteredNetwork(context: Context): Boolean {
            val connectivity = context.getSystemService(ConnectivityManager::class.java) ?: return false
            val activeNetwork = connectivity.activeNetwork ?: return false
            return connectivity.getNetworkCapabilities(activeNetwork)
                ?.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_METERED) == true
        }

        @OptIn(kotlinx.coroutines.InternalCoroutinesApi::class)
        suspend fun downloadVerifiedStarterModel(
            context: Context,
            allowMetered: Boolean = false,
            onProgress: (downloadedBytes: Long, totalBytes: Long) -> Unit = { _, _ -> }
        ): Result<LocalModelFileInfo> = modelFileOperationGate.withExclusiveOperation {
            val modelDirectory = modelsDirectory(context)
            val target = File(modelDirectory, STARTER_MODEL_FILE_NAME)
            val partial = File(modelDirectory, "$STARTER_MODEL_FILE_NAME.download")
            try {
                withContext(Dispatchers.IO) {
                var connection: HttpURLConnection? = null
                var cancellationRegistration: DisposableHandle? = null
                try {
                    val existingModel = LocalModelPathCoordinator.withModelMutation(target.absolutePath) {
                        val backup = File(modelDirectory, "$STARTER_MODEL_FILE_NAME.previous")
                        if (!target.exists() && backup.exists()) {
                            LocalEngineHolder.unloadAndWait(target.absolutePath)
                        }
                        check(recoverModelPromotionBackup(target)) {
                            "An interrupted model replacement could not be recovered safely."
                        }
                        if (target.isFile && isModelActivationAccepted(target) && target.length() == STARTER_MODEL_SIZE_BYTES &&
                            sha256Hex(target).equals(STARTER_MODEL_SHA256, ignoreCase = true)
                        ) {
                            LocalModelFileInfo(target.name, target.absolutePath, target.length(), reusedAcceptedModel = true)
                        } else {
                            null
                        }
                    }
                    if (existingModel != null) return@withContext Result.success(existingModel)

                    // Keep any previously installed model intact until the new file is fully verified.
                    val freeBytes = android.os.StatFs(context.filesDir.absolutePath).availableBytes
                    require(freeBytes >= STARTER_MODEL_SIZE_BYTES + 512L * 1024L * 1024L) {
                        "Not enough free internal storage. Keep at least 347 MB plus a 512 MB safety buffer available."
                    }
                    val isUnmetered = hasUnmeteredNetwork(context)
                    require(isStarterDownloadNetworkAllowed(isUnmetered, allowMetered)) {
                        "A Wi-Fi or unmetered connection is required by default. Explicitly choose the mobile-data download option to use a metered connection."
                    }
                    check(cleanupPartialModelDownload(partial)) { "A stale partial model download could not be removed safely." }
                    val connectivity = context.getSystemService(ConnectivityManager::class.java)
                        ?: error("Network status is unavailable; model download was blocked.")
                    val downloadNetwork = connectivity.activeNetwork
                        ?: error("No active network is available for the model download.")
                    val initialCapabilities = connectivity.getNetworkCapabilities(downloadNetwork)
                        ?: error("The active network cannot be validated.")
                    require(initialCapabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)) {
                        "The active network does not provide internet access."
                    }
                    require(allowMetered || initialCapabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_METERED)) {
                        "The connection became metered. Enable mobile-data download explicitly to continue."
                    }
                    // Open through the exact Android Network approved above. This prevents
                    // a default-network switch from silently moving the transfer onto mobile data.
                    var requestUrl = URL(STARTER_MODEL_DOWNLOAD_URL)
                    var resolvedConnection: HttpURLConnection? = null
                    cancellationRegistration = currentCoroutineContext().job.invokeOnCompletion(
                        onCancelling = true,
                        invokeImmediately = true
                    ) { cause ->
                        if (cause is CancellationException) connection?.disconnect()
                    }
                    for (redirectCount in 0..5) {
                        currentCoroutineContext().ensureActive()
                        require(isStarterModelRedirectAllowed(requestUrl.protocol, requestUrl.host, requestUrl.port)) {
                            "Model download URL is not an approved HTTPS host; download was blocked."
                        }
                        require(requestUrl.userInfo == null && requestUrl.ref == null) {
                            "Model download URL contains an unsupported authority or fragment."
                        }
                        val candidate = (downloadNetwork.openConnection(requestUrl) as? HttpURLConnection)
                            ?: error("The approved network did not provide an HTTP connection.")
                        connection = candidate
                        candidate.apply {
                            connectTimeout = 20_000
                            readTimeout = 45_000
                            instanceFollowRedirects = false
                            useCaches = false
                            setRequestProperty("Accept-Encoding", "identity")
                            setRequestProperty("User-Agent", "NOUS-Android")
                        }
                        val responseCode = candidate.responseCode
                        if (responseCode in 300..399) {
                            val location = candidate.getHeaderField("Location")
                            candidate.disconnect()
                            connection = null
                            require(redirectCount < 5 && !location.isNullOrBlank()) {
                                "Model download exceeded the approved redirect limit or omitted Location."
                            }
                            requestUrl = resolveStarterModelRedirect(requestUrl, location)
                            continue
                        }
                        require(responseCode == HttpURLConnection.HTTP_OK) {
                            "Model download server returned HTTP $responseCode."
                        }
                        require(
                            isStarterModelRedirectAllowed(
                                candidate.url.protocol,
                                candidate.url.host,
                                candidate.url.port
                            )
                        ) {
                            "Model download resolved to an unapproved host; download was blocked."
                        }
                        resolvedConnection = candidate
                        break
                    }
                    val activeConnection = resolvedConnection
                        ?: error("Model download did not reach an approved server.")
                    connection = activeConnection
                    val responseLength = activeConnection.contentLengthLong
                    require(responseLength <= 0L || responseLength == STARTER_MODEL_SIZE_BYTES) {
                        "Model download size does not match the verified release manifest."
                    }
    
                    val digest = MessageDigest.getInstance("SHA-256")
                    var downloaded = 0L
                    var lastProgress = 0L
                    BufferedInputStream(activeConnection.inputStream).use { input ->
                        BufferedOutputStream(FileOutputStream(partial)).use { output ->
                            val buffer = ByteArray(64 * 1024)
                            while (true) {
                                currentCoroutineContext().ensureActive()
                                val read = input.read(buffer)
                                if (read < 0) break
                                downloaded += read
                                require(downloaded <= STARTER_MODEL_SIZE_BYTES) {
                                    "Model download exceeded the verified file size."
                                }
                                digest.update(buffer, 0, read)
                                output.write(buffer, 0, read)
                                if (downloaded - lastProgress >= 512L * 1024L) {
                                    val progressValue = downloaded
                                    withContext(kotlinx.coroutines.Dispatchers.Main.immediate) {
                                        onProgress(progressValue, STARTER_MODEL_SIZE_BYTES)
                                    }
                                    lastProgress = downloaded
                            }
                        }
                        output.flush()
                    }
                }
                require(downloaded == STARTER_MODEL_SIZE_BYTES) {
                    "Model download was incomplete ($downloaded of $STARTER_MODEL_SIZE_BYTES bytes)."
                }
                val actualHash = digest.digest().joinToString("") { "%02x".format(it) }
                require(actualHash.equals(STARTER_MODEL_SHA256, ignoreCase = true)) {
                    "Model SHA-256 verification failed. The downloaded file was discarded."
                }
                val currentNetwork = connectivity.activeNetwork
                require(currentNetwork == downloadNetwork) {
                    "The network changed during download. The partial file was discarded; retry on the approved connection."
                }
                val currentCapabilities = currentNetwork?.let(connectivity::getNetworkCapabilities)
                require(currentCapabilities?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) == true) {
                    "The network lost internet validation during download."
                }
                require(allowMetered || currentCapabilities?.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_METERED) == true) {
                    "The connection became metered during download. The partial file was discarded."
                }

                // Promote only after byte-count and SHA-256 verification. The shared model
                // lease waits for active inference and the native Engine before touching the file.
                val promoted = LocalModelPathCoordinator.withModelMutation(target.absolutePath) {
                    LocalEngineHolder.unloadAndWait(target.absolutePath)
                    promoteVerifiedModelFile(
                        partial,
                        target,
                        retainPreviousUntilAcceptance = true,
                        markPendingUntilAcceptance = true
                    )
                }
                if (!promoted) {
                    val recovered = LocalModelPathCoordinator.withModelMutation(target.absolutePath) {
                        recoverModelPromotionBackup(target)
                    }
                    if (!recovered) {
                        error("Verified model could not be promoted, and the previous model could not be restored automatically. Recovery copy remains at ${File(modelDirectory, "$STARTER_MODEL_FILE_NAME.previous").absolutePath}.")
                    }
                    error("Verified model could not be promoted; the previous model was restored.")
                }
                withContext(kotlinx.coroutines.Dispatchers.Main.immediate) {
                    onProgress(STARTER_MODEL_SIZE_BYTES, STARTER_MODEL_SIZE_BYTES)
                }
                Result.success(LocalModelFileInfo(target.name, target.absolutePath, target.length()))
            } catch (cancelled: CancellationException) {
                // If cancellation arrives after the candidate was promoted but before the
                // downloader returned it to the activation flow, restore the prior model now.
                // The pending marker makes this safe even if cancellation follows a process
                // restart; startup recovery uses the same marker/backup contract.
                withContext(kotlinx.coroutines.NonCancellable) {
                    runCatching {
                        LocalModelPathCoordinator.withModelMutation(target.absolutePath) {
                            LocalEngineHolder.unloadAndWait(target.absolutePath)
                            recoverModelPromotionBackup(target)
                        }
                    }
                }
                cleanupPartialModelDownload(partial)
                throw cancelled
            } catch (failure: Exception) {
                currentCoroutineContext().ensureActive()
                // The cleanup helper is shared with the regression test; keep the original failure.
                cleanupPartialModelDownload(partial)
                Result.failure(failure)
            } finally {
                // Also clean up on I/O exceptions and cancellation paths that bypass catch blocks.
                cleanupPartialModelDownload(partial)
                cancellationRegistration?.dispose()
                connection?.disconnect()
            }
                }
            } catch (cancelled: CancellationException) {
                // withContext can deliver prompt cancellation after its IO block has completed.
                // Keep the operation gate and reconcile the promoted candidate before rethrowing.
                withContext(kotlinx.coroutines.NonCancellable) {
                    runCatching {
                        LocalModelPathCoordinator.withModelMutation(target.absolutePath) {
                            LocalEngineHolder.unloadAndWait(target.absolutePath)
                            recoverModelPromotionBackup(target)
                        }
                    }
                }
                cleanupPartialModelDownload(partial)
                throw cancelled
            }
        }

        private fun sha256Hex(file: File): String {
            val digest = MessageDigest.getInstance("SHA-256")
            file.inputStream().buffered().use { input ->
                val buffer = ByteArray(64 * 1024)
                while (true) {
                    val read = input.read(buffer)
                    if (read < 0) break
                    digest.update(buffer, 0, read)
                }
            }
            return digest.digest().joinToString("") { "%02x".format(it) }
        }

        data class AutoSetupOutcome(
            val autoConfigured: Boolean,
            val modelPath: String = "",
            val modelName: String = "",
            val sourceLabel: String = "",
            val recommendedAccelerator: LocalAcceleratorMode = LocalAcceleratorMode.AUTO,
            val statusSummary: String = "",
            val pendingExternalUri: Uri? = null,
            val pendingExternalName: String = ""
        )

        /**
         * Zero-footprint hardware & model check:
         * - Never downloads or copies large model files into app storage without explicit user double-permission.
         * - Tunes accelerator priority (NPU / GPU / CPU) for the device chipset immediately.
         * - Only links models already approved inside NOUS's private models folder; if an external
         *   model exists in Downloads, surfaces its URI as a pending suggestion requiring confirmation.
         */
        suspend fun autoDetectAndConfigureLocalModel(
            context: Context,
            existingConfiguredPath: String,
            allowExternalDiscoveryScan: Boolean = false
        ): AutoSetupOutcome = withContext(Dispatchers.IO) {
            val hw = inspectHardware(context)

            // 1. Check already-approved & configured path inside app storage
            val existing = existingConfiguredPath.trim()
            if (existing.isNotBlank() && File(existing).let { isModelActivationAccepted(it) && it.length() > 1024L }) {
                val f = File(existing)
                return@withContext AutoSetupOutcome(
                    autoConfigured = true,
                    modelPath = f.absolutePath,
                    modelName = f.name,
                    sourceLabel = "App Vault Storage",
                    recommendedAccelerator = hw.recommendedBackend,
                    statusSummary = "Linked ${f.name} (${hw.recommendedBackend.label})"
                )
            }

            // 2. Check models already explicitly installed into filesDir/models/
            listImportedModels(context).firstOrNull()?.let { already ->
                return@withContext AutoSetupOutcome(
                    autoConfigured = true,
                    modelPath = already.absolutePath,
                    modelName = already.name,
                    sourceLabel = "App Models Folder",
                    recommendedAccelerator = hw.recommendedBackend,
                    statusSummary = "Ready: ${already.name} (${already.sizeFormatted})"
                )
            }

            // 3. Optional metadata-only scan (NO file copy!) when user explicitly opts in
            if (allowExternalDiscoveryScan && Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                runCatching {
                    val resolver = context.contentResolver
                    val collection = android.provider.MediaStore.Downloads.EXTERNAL_CONTENT_URI
                    val projection = arrayOf(
                        android.provider.MediaStore.MediaColumns._ID,
                        android.provider.MediaStore.MediaColumns.DISPLAY_NAME,
                        android.provider.MediaStore.MediaColumns.SIZE
                    )
                    resolver.query(
                        collection,
                        projection,
                        null,
                        null,
                        "${android.provider.MediaStore.MediaColumns.DATE_MODIFIED} DESC"
                    )?.use { cursor ->
                        while (cursor.moveToNext()) {
                            val id = cursor.getLong(0)
                            val name = cursor.getString(1).orEmpty()
                            val size = cursor.getLong(2)
                            if (size > 1024L && isSupportedModelFileName(name)) {
                                val contentUri = android.content.ContentUris.withAppendedId(collection, id)
                                return@withContext AutoSetupOutcome(
                                    autoConfigured = false,
                                    recommendedAccelerator = hw.recommendedBackend,
                                    statusSummary = "Found $name in Downloads (awaiting double-permission to install)",
                                    pendingExternalUri = contentUri,
                                    pendingExternalName = name
                                )
                            }
                        }
                    }
                }
            }

            AutoSetupOutcome(
                autoConfigured = false,
                recommendedAccelerator = hw.recommendedBackend,
                statusSummary = "Chipset tuned (${hw.recommendedBackend.label}) · 0 MB model weights installed (optional)"
            )
        }

        fun inspectLocalModelFile(context: Context, pathOrUriString: String): LocalModelIntrospection? {
            val trimmed = pathOrUriString.trim()
            if (trimmed.isBlank()) return null
            val f = File(trimmed)
            if (!f.exists() || !f.isFile || f.length() <= 0L) return null
            val lowerName = f.name.lowercase()
            val formatLabel = when {
                lowerName.endsWith(".litertlm") -> "LiteRT-LM Task Bundle (.litertlm)"
                lowerName.endsWith(".task") -> "MediaPipe / LiteRT Task Archive (.task)"
                else -> "Custom Model Binary (${f.extension.ifBlank { "bin" }})"
            }
            val sizeMb = f.length() / (1024L * 1024L)
            val estRamMb = maxOf(256L, (sizeMb * 125L) / 100L)
            val hw = inspectHardware(context)
            val fitsRam = estRamMb <= maxOf(900L, (hw.availableRamMb * 75L) / 100L)
            val note = when {
                !fitsRam -> "High memory load (~${estRamMb} MB est. vs ${hw.availableRamMb} MB free RAM). Unload after use or close background apps."
                sizeMb >= 2400L -> "Multimodal / larger model (~${sizeMb} MB). Best on ${hw.recommendedBackend.label} with ample free RAM."
                else -> "Compact footprint (~${sizeMb} MB). Runs smoothly on ${hw.recommendedBackend.label}."
            }
            return LocalModelIntrospection(
                fileName = f.name,
                sizeBytes = f.length(),
                sizeFormatted = formatByteSize(f.length()),
                formatLabel = formatLabel,
                estimatedRamFootprintMb = estRamMb,
                fitsComfortablyInRam = fitsRam,
                recommendationNote = note
            )
        }

        fun isSupportedModelFileName(name: String): Boolean {
            val lower = name.trim().lowercase()
            return lower.endsWith(".litertlm") || lower.endsWith(".task")
        }

        val recommendedCatalog: List<LocalModelCatalogSpec> = listOf(
            LocalModelCatalogSpec(
                id = "functiongemma-270m",
                name = "FunctionGemma 270M",
                fileNameHint = "functiongemma-270m-it.litertlm",
                approxSizeLabel = "~289 MB",
                approxSizeBytes = 289L * 1024L * 1024L,
                minTotalRamGb = 4,
                capabilities = "Fast tool & command execution",
                bestFor = "4–6 GB RAM phones or instant phone actions"
            ),
            LocalModelCatalogSpec(
                id = "qwen3-0.6b",
                name = "Qwen3 0.6B INT4 (verified NOUS starter)",
                fileNameHint = STARTER_MODEL_FILE_NAME,
                approxSizeLabel = "347 MB · verified Download",
                approxSizeBytes = STARTER_MODEL_SIZE_BYTES,
                minTotalRamGb = 6,
                capabilities = "Compact multilingual chat & quick Q&A",
                bestFor = "6 GB RAM phones & fast battery-friendly replies"
            ),
            LocalModelCatalogSpec(
                id = "gemma3-1b",
                name = "Gemma 3 1B INT4",
                fileNameHint = "gemma3-1b-it-int4.litertlm",
                approxSizeLabel = "~700 MB (INT4 LiteRT-LM)",
                approxSizeBytes = 700L * 1024L * 1024L,
                minTotalRamGb = 6,
                capabilities = "Balanced everyday offline text & summaries",
                bestFor = "6–8 GB RAM phones",
                downloadUrl = "https://huggingface.co/litert-community/Gemma3-1B-IT/resolve/main/gemma3-1b-it-int4.litertlm?download=true",
                downloadNote = "Gemma terms apply. Hugging Face sign-in and license acceptance may be required before downloading."
            ),
            LocalModelCatalogSpec(
                id = "qwen2.5-1.5b",
                name = "Qwen 2.5 1.5B",
                fileNameHint = "Qwen2.5-1.5B-Instruct_multi-prefill-seq_q8_ekv4096.litertlm",
                approxSizeLabel = "~1.6 GB (Q8 · 4096 context)",
                approxSizeBytes = 1598L * 1024L * 1024L,
                minTotalRamGb = 8,
                capabilities = "Stronger instruction following & coding help",
                bestFor = "8 GB+ RAM devices with adequate free memory",
                downloadUrl = "https://huggingface.co/litert-community/Qwen2.5-1.5B-Instruct/resolve/main/Qwen2.5-1.5B-Instruct_multi-prefill-seq_q8_ekv4096.litertlm",
                downloadNote = "Apache-2.0. After download, return to NOUS and use Import. First-load compatibility and performance still need device testing."
            ),
            LocalModelCatalogSpec(
                id = "gemma4-e2b",
                name = "Gemma 4 E2B (Multimodal)",
                fileNameHint = "gemma-4-E2B-it.litertlm",
                approxSizeLabel = "~2.58 – 2.96 GB",
                approxSizeBytes = 2583L * 1024L * 1024L,
                minTotalRamGb = 12,
                capabilities = "Text, image & audio understanding + reasoning",
                bestFor = "12 GB+ RAM devices; not recommended for 8 GB phones"
            ),
            LocalModelCatalogSpec(
                id = "gemma4-e4b",
                name = "Gemma 4 E4B / Phi-4 Mini",
                fileNameHint = "gemma-4-E4B-it.litertlm",
                approxSizeLabel = "~3.65 – 3.9 GB",
                approxSizeBytes = 3654L * 1024L * 1024L,
                minTotalRamGb = 12,
                capabilities = "Deep reasoning, multimodal & long context",
                bestFor = "12 GB+ RAM devices (S24/S25/S26 Ultra, Pixel Pro)"
            )
        )

        fun formatByteSize(bytes: Long): String {
            if (bytes <= 0L) return "0 MB"
            val mb = bytes / (1024.0 * 1024.0)
            return if (mb >= 1024.0) String.format(Locale.ROOT, "%.2f GB", mb / 1024.0) else String.format(Locale.ROOT, "%.1f MB", mb)
        }

        fun matchCatalogByFileName(fileName: String): LocalModelCatalogSpec? {
            val lower = fileName.lowercase()
            return when {
                lower.contains("functiongemma") || lower.contains("270m") -> recommendedCatalog[0]
                lower.contains("0.6b") || lower.contains("0.5b") -> recommendedCatalog[1]
                lower.contains("gemma3-1b") || lower.contains("gemma-3-1b") || lower.contains("1b") -> recommendedCatalog[2]
                lower.contains("1.5b") -> recommendedCatalog[3]
                lower.contains("e2b") -> recommendedCatalog[4]
                lower.contains("e4b") || lower.contains("phi-4") || lower.contains("phi4") -> recommendedCatalog[5]
                else -> null
            }
        }

        fun recommendedTierForDevice(totalRamMb: Long): LocalModelCatalogSpec {
            val totalGb = totalRamMb / 1024.0
            // Keep the compact, verified Qwen3 starter as the default on capable phones.
            // Larger catalog entries are opt-in downloads, not automatic default upgrades.
            return if (totalGb >= 5.5) recommendedCatalog[1] else recommendedCatalog[0]
        }

        fun inspectUriBeforeImport(
            context: Context,
            uri: Uri,
            displayNameHint: String?
        ): LocalModelPreflightReport {
            var queriedName: String? = displayNameHint
            var queriedSize = 0L
            runCatching {
                context.contentResolver.query(
                    uri,
                    arrayOf(
                        android.provider.OpenableColumns.DISPLAY_NAME,
                        android.provider.OpenableColumns.SIZE
                    ),
                    null,
                    null,
                    null
                )?.use { c ->
                    if (c.moveToFirst()) {
                        if (queriedName.isNullOrBlank() && !c.isNull(0)) {
                            queriedName = c.getString(0)
                        }
                        if (!c.isNull(1)) {
                            queriedSize = c.getLong(1)
                        }
                    }
                }
            }
            val safeName = queriedName?.takeIf { it.isNotBlank() }
                ?: uri.lastPathSegment?.substringAfterLast('/')
                ?: "local-model.litertlm"

            val stat = android.os.StatFs(context.filesDir.absolutePath)
            val freeDiskBytes = stat.availableBytes
            val hw = inspectHardware(context)
            // Require file size + 512 MB safety buffer inside internal storage
            val requiredBytes = if (queriedSize > 0L) queriedSize + (512L * 1024L * 1024L) else (512L * 1024L * 1024L)
            val enoughDisk = freeDiskBytes >= requiredBytes

            val fileSizeMb = queriedSize / (1024L * 1024L)
            // Keep runtime memory comfortable: require at least ~1.1x model size or 1400 MB free RAM
            val neededRamMb = maxOf(1400L, (fileSizeMb * 11L) / 10L)
            val enoughRam = hw.availableRamMb >= neededRamMb || hw.totalRamMb >= maxOf(6144L, fileSizeMb * 3L)

            val matched = matchCatalogByFileName(safeName)
            val warning = buildString {
                if (!isSupportedModelFileName(safeName)) {
                    append("Warning: \"$safeName\" does not end in .litertlm or .task and may fail to load. ")
                }
                if (!enoughDisk) {
                    append("Low storage: importing needs ${formatByteSize(queriedSize)} + 512 MB buffer, but only ${formatByteSize(freeDiskBytes)} is free. ")
                }
                if (!enoughRam) {
                    append("Tight RAM: ${hw.availableRamMb} MB free RAM detected for a ${formatByteSize(queriedSize)} model — close background apps before running.")
                }
            }.trim().ifBlank { null }

            return LocalModelPreflightReport(
                fileName = safeName,
                fileSizeBytes = queriedSize,
                fileSizeFormatted = if (queriedSize > 0L) formatByteSize(queriedSize) else "Unknown size",
                freeInternalStorageBytes = freeDiskBytes,
                freeInternalStorageFormatted = formatByteSize(freeDiskBytes),
                availableRamMb = hw.availableRamMb,
                totalRamMb = hw.totalRamMb,
                hasEnoughDiskSpace = enoughDisk,
                hasEnoughRam = enoughRam,
                matchedCatalogSpec = matched,
                warningMessage = warning
            )
        }

        fun modelsDirectory(context: Context): File =
            File(context.filesDir, "models").apply { mkdirs() }

        /**
         * Startup recovery for interrupted model promotion/import. The operation gate
         * excludes concurrent downloads/imports/deletes, and the model lease excludes
         * active inference while native handles are closed and backup files are repaired.
         */
        suspend fun recoverModelFiles(context: Context): Boolean = withContext(Dispatchers.IO) {
            try {
                modelFileOperationGate.withExclusiveOperation {
                    LocalModelPathCoordinator.withModelMutation("model-directory-recovery") {
                        val directory = modelsDirectory(context)
                        val backups = directory.listFiles { file ->
                            file.isFile && file.name.endsWith(".previous")
                        } ?: return@withModelMutation false
                        for (backup in backups) {
                            val target = File(directory, backup.name.removeSuffix(".previous"))
                            if (!target.exists()) {
                                // Only unload when restoring a missing target; routine Activity
                                // recreation must not discard an otherwise healthy cached Engine.
                                LocalEngineHolder.unloadAndWait(target.absolutePath)
                            }
                        }
                        recoverAllModelPromotionBackups(directory)
                    }
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                false
            }
        }

        /**
         * Records whether a model passed runtime initialization and smoke inference.
         * Rejected candidates remain on disk for diagnosis/retry but are invisible to
         * import inventory and automatic routing until a later activation succeeds.
         */
        fun markModelActivationRejected(modelFile: File): Boolean = runCatching {
            require(isSupportedModelFileName(modelFile.name))
            val marker = File(modelFile.absolutePath + MODEL_ACTIVATION_REJECTED_SUFFIX)
            writeTextAtomically(marker, MODEL_ACTIVATION_REJECTED) &&
                marker.isFile && marker.readTextOrNull() == MODEL_ACTIVATION_REJECTED
        }.getOrDefault(false)

        fun rejectModelActivationAndRestorePrevious(modelFile: File): Boolean = runCatching {
            require(isSupportedModelFileName(modelFile.name))
            val marker = File(modelFile.absolutePath + MODEL_ACTIVATION_REJECTED_SUFFIX)
            // Only roll back a candidate that still has its own pending/rejected marker.
            // Startup recovery or successful acceptance consumes that marker. A late
            // Activity cancellation callback must never synthesize a new rejection marker
            // on the restored predecessor (or on a candidate already accepted).
            if (!marker.isFile) return@runCatching false
            recoverModelPromotionBackup(modelFile)
        }.getOrDefault(false)

        fun markModelActivationAccepted(modelFile: File): Boolean = runCatching {
            require(isSupportedModelFileName(modelFile.name))
            val marker = File(modelFile.absolutePath + MODEL_ACTIVATION_REJECTED_SUFFIX)
            val markerRemoved = !marker.exists() || marker.delete()
            val backup = File(modelFile.parentFile, "${modelFile.name}.previous")
            markerRemoved && (!backup.exists() || backup.delete())
        }.getOrDefault(false)

        fun isModelActivationAccepted(modelFile: File): Boolean =
            modelFile.isFile && modelFile.length() > 0L &&
                !File(modelFile.absolutePath + MODEL_ACTIVATION_REJECTED_SUFFIX).exists()

        fun listImportedModels(context: Context): List<LocalModelFileInfo> {
            val dir = modelsDirectory(context)
            return dir.listFiles()
                ?.filter { isModelActivationAccepted(it) && (it.name.endsWith(".litertlm", true) || it.name.endsWith(".task", true)) }
                ?.sortedByDescending { it.lastModified() }
                ?.map { LocalModelFileInfo(name = it.name, absolutePath = it.absolutePath, sizeBytes = it.length()) }
                .orEmpty()
        }

        fun resolveModelFilePath(context: Context, configuredPath: String, requestedModelId: String): String? {
            val direct = configuredPath.trim()
            if (direct.isNotBlank()) {
                val candidate = File(direct)
                // A persisted path is still untrusted input. Only accept a regular model
                // directly inside NOUS's canonical private model vault; otherwise fail
                // closed instead of loading an arbitrary external file or silently
                // switching to a different imported model.
                return direct.takeIf {
                    isManagedModelPath(modelsDirectory(context), candidate) &&
                        isModelActivationAccepted(candidate)
                }
            }
            val imported = listImportedModels(context)
            if (imported.isEmpty()) return null
            val cleanModel = requestedModelId.trim().lowercase()
            if (cleanModel.isNotBlank() && cleanModel != "auto-local") {
                imported.firstOrNull { it.name.lowercase().contains(cleanModel) }?.let { return it.absolutePath }
            }
            return imported.first().absolutePath
        }

        /**
         * Resolve only the exact pending candidate during its one-time acceptance smoke test.
         * This deliberately does not consult normal inventory or fall back to another model.
         * Callers must hold the model-use lease and may not expose this path to ordinary routing.
         */
        internal fun resolvePendingModelPathForActivation(context: Context, candidatePath: String): String? {
            val candidate = File(candidatePath.trim())
            val marker = File(candidate.absolutePath + MODEL_ACTIVATION_REJECTED_SUFFIX)
            return candidate.absolutePath.takeIf {
                isManagedModelPath(modelsDirectory(context), candidate) &&
                    candidate.isFile && candidate.length() > 0L &&
                    marker.isFile && marker.readTextOrNull() == MODEL_ACTIVATION_REJECTED
            }
        }

        suspend fun importModelFromUri(context: Context, uri: Uri, displayName: String? = null): Result<LocalModelFileInfo> =
            withContext(Dispatchers.IO) {
                val safeName = (displayName?.trim().takeUnless { it.isNullOrBlank() } ?: "local-model-${System.currentTimeMillis()}.litertlm")
                    .replace(Regex("[^a-zA-Z0-9._-]"), "_")
                var result: Result<LocalModelFileInfo>
                val modelDirectory = modelsDirectory(context)
                val targetFile = File(modelDirectory, safeName)
                val stagedFile = File(modelDirectory, "$safeName.${java.util.UUID.randomUUID()}.import")
                try {
                    require(safeName.endsWith(".litertlm", ignoreCase = true) || safeName.endsWith(".task", ignoreCase = true)) {
                        "Select a .litertlm (or .task) quantized model file."
                    }
                    modelFileOperationGate.withExclusiveOperation {
                        context.contentResolver.openInputStream(uri)?.use { input ->
                            stagedFile.outputStream().use { output ->
                                input.copyTo(output, bufferSize = 64 * 1024)
                            }
                        } ?: error("Could not read selected model file.")
                        require(stagedFile.length() > 1024L) { "Imported model file is empty." }

                        LocalModelPathCoordinator.withModelMutation(targetFile.absolutePath) {
                            // Close only the Engine using this exact path before replacing its bytes.
                            LocalEngineHolder.unloadAndWait(targetFile.absolutePath)
                            check(recoverModelPromotionBackup(targetFile)) {
                                "An interrupted model replacement could not be recovered safely."
                            }
                            check(promoteVerifiedModelFile(stagedFile, targetFile)) {
                                "Imported model could not be promoted safely; the previous model was preserved."
                            }
                        }
                    }
                    result = Result.success(
                        LocalModelFileInfo(
                            name = targetFile.name,
                            absolutePath = targetFile.absolutePath,
                            sizeBytes = targetFile.length()
                        )
                    )
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (failure: Exception) {
                    result = Result.failure(failure)
                } finally {
                    if (stagedFile.exists()) stagedFile.delete()
                }
                result
            }

        suspend fun deleteImportedModel(context: Context, absolutePath: String): Boolean = withContext(Dispatchers.IO) {
            try {
                modelFileOperationGate.withExclusiveOperation {
                    val modelDirectory = modelsDirectory(context)
                    val target = File(absolutePath)
                    if (!isManagedModelPath(modelDirectory, target) || (target.exists() && !target.isFile)) {
                        return@withExclusiveOperation false
                    }
                    LocalModelPathCoordinator.withModelMutation(target.absolutePath) {
                        // If native close fails, no target, backup or staging file is touched.
                        LocalEngineHolder.unloadAndWait(target.absolutePath)
                        val backup = File(modelDirectory, "${target.name}.previous")
                        val partial = File(modelDirectory, "${target.name}.download")
                        val stagedImports = modelDirectory.listFiles { file ->
                            file.isFile && file.name.startsWith("${target.name}.") && file.name.endsWith(".import")
                        }.orEmpty()
                        // Delete the recovery copy first. If that fails, leave the current
                        // target untouched so a false result always means the model remains.
                        val backupDeleted = !backup.exists() || backup.delete()
                        if (!backupDeleted) return@withModelMutation false
                        val targetDeleted = !target.exists() || target.delete()
                        if (!targetDeleted) return@withModelMutation false
                        // Temporary partial/staging cleanup is best-effort; startup recovery
                        // retries it, and it must not misreport a successfully deleted model.
                        partial.delete()
                        stagedImports.forEach { it.delete() }
                        true
                    }
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                false
            }
        }

        fun inspectHardware(context: Context): LocalDeviceHardwareReport {
            val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
            val memInfo = ActivityManager.MemoryInfo()
            am?.getMemoryInfo(memInfo)
            val totalMb = memInfo.totalMem / (1024L * 1024L)
            val availMb = memInfo.availMem / (1024L * 1024L)
            val soc = buildString {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    val socModel = Build.SOC_MODEL.takeIf { it.isNotBlank() && it != Build.UNKNOWN }
                    val socMfg = Build.SOC_MANUFACTURER.takeIf { it.isNotBlank() && it != Build.UNKNOWN }
                    if (socMfg != null || socModel != null) {
                        append(listOfNotNull(socMfg, socModel).joinToString(" "))
                    }
                }
                if (isEmpty()) {
                    append("${Build.MANUFACTURER} ${Build.HARDWARE}")
                }
            }
            val is64 = Build.SUPPORTED_64_BIT_ABIS.isNotEmpty()
            val socLower = soc.lowercase()
            val recommended = when {
                !is64 || totalMb < 4096L -> LocalAcceleratorMode.CPU
                socLower.contains("qualcomm") || socLower.contains("sm8") || socLower.contains("tensor") || socLower.contains("mediatek") || socLower.contains("mt69") ->
                    LocalAcceleratorMode.AUTO
                else -> LocalAcceleratorMode.GPU
            }
            return LocalDeviceHardwareReport(
                socSummary = soc,
                totalRamMb = totalMb,
                availableRamMb = availMb,
                supports64Bit = is64,
                hasEnoughRamForSmallModel = availMb >= MIN_SAFE_FREE_RAM_MB || totalMb >= 6144L,
                recommendedBackend = recommended
            )
        }

        fun isDeviceOffline(context: Context): Boolean {
            val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return false
            val net = cm.activeNetwork ?: return true
            val caps = cm.getNetworkCapabilities(net) ?: return true
            return !caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        }

        fun buildBackendCandidates(
            mode: LocalAcceleratorMode,
            socHint: String = "",
            supportsNpu: Boolean = true
        ): List<LocalAcceleratorMode> {
            val socLower = socHint.lowercase(Locale.ROOT)
            val isNonQualcommKnown = socLower.contains("mediatek") ||
                socLower.contains("exynos") || socLower.contains("unisoc") || socLower.contains("mt6")
            val allowNpu = supportsNpu && !isNonQualcommKnown
            return when (mode) {
                LocalAcceleratorMode.AUTO -> if (allowNpu) {
                    listOf(LocalAcceleratorMode.NPU, LocalAcceleratorMode.GPU, LocalAcceleratorMode.CPU)
                } else {
                    listOf(LocalAcceleratorMode.GPU, LocalAcceleratorMode.CPU)
                }
                LocalAcceleratorMode.NPU -> if (allowNpu) {
                    listOf(LocalAcceleratorMode.NPU, LocalAcceleratorMode.GPU, LocalAcceleratorMode.CPU)
                } else {
                    listOf(LocalAcceleratorMode.GPU, LocalAcceleratorMode.CPU)
                }
                LocalAcceleratorMode.GPU -> listOf(LocalAcceleratorMode.GPU, LocalAcceleratorMode.CPU)
                LocalAcceleratorMode.CPU -> listOf(LocalAcceleratorMode.CPU)
            }
        }

        fun buildConversationPrompt(history: List<ChatMessage>, systemPrompt: String): String {
            // Tool protocol rows are execution metadata, not conversation text. Never feed
            // tool arguments/results back into the local model as if they were user intent.
            val recent = history.filter { message ->
                message.text.isNotBlank() &&
                    message.protocolRole.isBlank() &&
                    message.toolCallId.isBlank() &&
                    message.toolCalls.isEmpty()
            }
            val lastUserIndex = recent.indexOfLast { it.fromUser }
            if (lastUserIndex < 0) return ""

            // The system prompt is passed separately to LiteRT-LM. Reserve its budget here
            // so the combined request stays bounded while always retaining the current question.
            var remaining = (8_000 - systemPrompt.length.coerceAtMost(7_999)).coerceAtLeast(1)
            val currentPrefix = "User: "
            val currentText = recent[lastUserIndex].text.trim()
            val currentLine = currentPrefix + currentText.take((remaining - currentPrefix.length).coerceAtLeast(0))
            val selected = ArrayDeque<String>()
            selected.addFirst(currentLine)
            remaining -= currentLine.length

            recent.take(lastUserIndex).takeLast(11).asReversed().forEach { message ->
                if (remaining <= 2) return@forEach
                val prefix = if (message.fromUser) "User: " else "Assistant: "
                val available = (remaining - prefix.length - 2).coerceAtLeast(0)
                if (available <= 0) return@forEach
                val text = message.text.trim()
                val clipped = if (text.length > available) text.takeLast(available) else text
                if (clipped.isBlank()) return@forEach
                val line = prefix + clipped
                selected.addFirst(line)
                remaining -= line.length + 2
            }
            return selected.joinToString("\n\n")
        }
    }
}
