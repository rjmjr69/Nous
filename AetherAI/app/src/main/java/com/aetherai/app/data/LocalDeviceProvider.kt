package com.aetherai.app.data

import java.util.Locale

import android.app.ActivityManager
import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.os.Build
import android.os.StatFs
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.io.File
import java.io.BufferedInputStream
import java.io.BufferedOutputStream
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.DisposableHandle
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.job
import kotlinx.coroutines.ensureActive

enum class LocalAcceleratorMode(val id: String, val label: String) {
    AUTO("auto", "Auto (model/runtime-aware)"),
    NPU("npu", "NPU (requires QAIRT / QNN and a matching SoC model)"),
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
    val bestFor: String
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
    val sizeBytes: Long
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

class LocalDeviceProvider(
    private val appContext: Context,
    private val modelPathProvider: () -> String,
    private val acceleratorModeProvider: () -> LocalAcceleratorMode
) : AiProvider {
    override val id: String = "local_device"
    override val displayName: String = if (LocalEngineHolder.isAvailable) {
        if (hasQnnNpuRuntime(appContext.applicationInfo.nativeLibraryDir.orEmpty())) {
            "On-Device Local AI (NPU / GPU / CPU)"
        } else {
            "On-Device Local AI (GPU / CPU)"
        }
    } else {
        "On-Device Local AI (full runtime required)"
    }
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
        val resolvedPath = resolveModelFilePath(appContext, modelPathProvider(), model)
            ?: throw ProviderException(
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
        val promptText = buildConversationPrompt(history)
        var accumulated = ""
        session.streamReply(promptText, options.systemPrompt).collect { piece ->
            if (piece.isNotEmpty()) {
                accumulated += piece
                emit(accumulated)
            }
        }
    }.flowOn(Dispatchers.IO)

    companion object {
        const val MIN_SAFE_FREE_RAM_MB = 1536L
        const val DEFAULT_LOCAL_CONTEXT_TOKENS = 2048
        const val QWEN3_06B_CONTEXT_TOKENS = 1280
        const val MAX_IMPORTED_MODEL_SIZE_BYTES = 6L * 1024L * 1024L * 1024L
        const val MIN_IMPORT_FREE_SPACE_BYTES = 512L * 1024L * 1024L

        const val STARTER_MODEL_FILE_NAME = "qwen3_0.6b_nothink_q4_block32_ekv1280.litertlm"
        const val STARTER_MODEL_SIZE_BYTES = 347_251_840L
        const val STARTER_MODEL_SHA256 = "2df6821ec12702dafd33915e7a1a1adc7c4b053f3672fd9555dfaf3a114c4139"
        const val STARTER_MODEL_DOWNLOAD_URL = "https://huggingface.co/litert-community/Qwen3-0.6B-int4/resolve/main/qwen3_0.6b_nothink_q4_block32_ekv1280.litertlm"

        private val starterDownloadGate = LocalModelDownloadGate()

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

        suspend fun downloadVerifiedStarterModel(
            context: Context,
            allowMetered: Boolean = false,
            onProgress: (downloadedBytes: Long, totalBytes: Long) -> Unit = { _, _ -> }
        ): Result<LocalModelFileInfo> = starterDownloadGate.withExclusiveDownload {
            withContext(Dispatchers.IO) {
                val modelDirectory = modelsDirectory(context)
                val target = File(modelDirectory, STARTER_MODEL_FILE_NAME)
                val partial = File(modelDirectory, "$STARTER_MODEL_FILE_NAME.download")
                var connection: HttpURLConnection? = null
                var cancellationRegistration: DisposableHandle? = null
                try {
                    if (target.isFile && target.length() == STARTER_MODEL_SIZE_BYTES &&
                        sha256Hex(target).equals(STARTER_MODEL_SHA256, ignoreCase = true)
                    ) {
                        return@withContext Result.success(
                            LocalModelFileInfo(target.name, target.absolutePath, target.length())
                        )
                    }
                    if (target.exists()) check(target.delete()) { "An unverified existing model file could not be replaced." }
                    val freeBytes = android.os.StatFs(context.filesDir.absolutePath).availableBytes
                    require(freeBytes >= STARTER_MODEL_SIZE_BYTES + 512L * 1024L * 1024L) {
                        "Not enough free internal storage. Keep at least 347 MB plus a 512 MB safety buffer available."
                    }
                    val isUnmetered = hasUnmeteredNetwork(context)
                    require(isStarterDownloadNetworkAllowed(isUnmetered, allowMetered)) {
                        "A Wi-Fi or unmetered connection is required by default. Explicitly choose the mobile-data download option to use a metered connection."
                    }
                    if (partial.exists()) partial.delete()
                    val activeConnection = (URL(STARTER_MODEL_DOWNLOAD_URL).openConnection() as HttpURLConnection).apply {
                        connectTimeout = 20_000
                        readTimeout = 45_000
                        instanceFollowRedirects = true
                        useCaches = false
                        setRequestProperty("Accept-Encoding", "identity")
                        setRequestProperty("User-Agent", "NOUS-Android")
                    }
                    connection = activeConnection
                    cancellationRegistration = currentCoroutineContext().job.invokeOnCompletion { cause ->
                        if (cause is CancellationException) activeConnection.disconnect()
                    }
                    val responseCode = activeConnection.responseCode
                    require(responseCode == HttpURLConnection.HTTP_OK) {
                        "Model download server returned HTTP $responseCode."
                    }
                    require(activeConnection.url.protocol.equals("https", ignoreCase = true)) {
                        "Model download redirected to a non-HTTPS address; download was blocked."
                    }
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
                check(partial.renameTo(target)) { "Verified model could not be moved into NOUS storage." }
                withContext(kotlinx.coroutines.Dispatchers.Main.immediate) {
                    onProgress(STARTER_MODEL_SIZE_BYTES, STARTER_MODEL_SIZE_BYTES)
                }
                Result.success(LocalModelFileInfo(target.name, target.absolutePath, target.length()))
            } catch (cancelled: CancellationException) {
                partial.delete()
                throw cancelled
            } catch (failure: Exception) {
                currentCoroutineContext().ensureActive()
                partial.delete()
                Result.failure(failure)
            } finally {
                cancellationRegistration?.dispose()
                connection?.disconnect()
            }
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
            if (existing.isNotBlank() && File(existing).let { it.exists() && it.length() > 1024L }) {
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

        fun maxContextTokensForModel(fileName: String): Int =
            if (fileName.lowercase(Locale.ROOT).contains("_ekv1280")) {
                QWEN3_06B_CONTEXT_TOKENS
            } else {
                DEFAULT_LOCAL_CONTEXT_TOKENS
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
                name = "Qwen 3 0.6B / Qwen 2.5 0.5B",
                fileNameHint = "Qwen3-0.6B.litertlm",
                approxSizeLabel = "~520–586 MB",
                approxSizeBytes = 586L * 1024L * 1024L,
                minTotalRamGb = 6,
                capabilities = "Compact multilingual chat & quick Q&A",
                bestFor = "6 GB RAM phones & fast battery-friendly replies"
            ),
            LocalModelCatalogSpec(
                id = "gemma3-1b",
                name = "Gemma 3 1B (4-bit / 8-bit)",
                fileNameHint = "gemma3-1b-it-int4.litertlm",
                approxSizeLabel = "~658 MB – 1.7 GB",
                approxSizeBytes = 1005L * 1024L * 1024L,
                minTotalRamGb = 6,
                capabilities = "Balanced everyday offline text & summaries",
                bestFor = "6–8 GB RAM phones (best everyday starter)"
            ),
            LocalModelCatalogSpec(
                id = "qwen2.5-1.5b",
                name = "Qwen 2.5 1.5B",
                fileNameHint = "Qwen2.5-1.5B-Instruct.litertlm",
                approxSizeLabel = "~1.6 GB",
                approxSizeBytes = 1598L * 1024L * 1024L,
                minTotalRamGb = 8,
                capabilities = "Stronger instruction following & coding help",
                bestFor = "8 GB+ RAM devices"
            ),
            LocalModelCatalogSpec(
                id = "gemma4-e2b",
                name = "Gemma 4 E2B (Multimodal)",
                fileNameHint = "gemma-4-E2B-it.litertlm",
                approxSizeLabel = "~2.58 – 2.96 GB",
                approxSizeBytes = 2583L * 1024L * 1024L,
                minTotalRamGb = 8,
                capabilities = "Text, image & audio understanding + reasoning",
                bestFor = "8–12 GB RAM flagship & upper-midrange phones"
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
            ),
            LocalModelCatalogSpec(
                id = "qwen3-0.6b-int4-starter",
                name = "Qwen3 0.6B INT4 (NO-THINK starter)",
                fileNameHint = STARTER_MODEL_FILE_NAME,
                approxSizeLabel = "347 MB",
                approxSizeBytes = STARTER_MODEL_SIZE_BYTES,
                minTotalRamGb = 6,
                capabilities = "Fast, concise offline chat and everyday Q&A",
                bestFor = "6–8 GB+ RAM devices as a small keyless starter model"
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
                lower == STARTER_MODEL_FILE_NAME.lowercase() -> recommendedCatalog.first { it.id == "qwen3-0.6b-int4-starter" }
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
            return when {
                totalGb >= 11.0 -> recommendedCatalog[5]
                totalGb >= 7.5 -> recommendedCatalog[4]
                totalGb >= 5.5 -> recommendedCatalog[2]
                else -> recommendedCatalog[0]
            }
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

        fun listImportedModels(context: Context): List<LocalModelFileInfo> {
            val dir = modelsDirectory(context)
            return dir.listFiles()
                ?.filter { it.isFile && it.length() > 0L && (it.name.endsWith(".litertlm", true) || it.name.endsWith(".task", true)) }
                ?.sortedByDescending { it.lastModified() }
                ?.map { LocalModelFileInfo(name = it.name, absolutePath = it.absolutePath, sizeBytes = it.length()) }
                .orEmpty()
        }

        /**
         * Resolve only model files owned by NOUS's private models directory.
         * A stale or tampered preference must never make the inference engine open an
         * arbitrary path elsewhere on shared or app-private storage.
         */
        fun resolveModelFilePath(context: Context, configuredPath: String, requestedModelId: String): String? {
            val direct = configuredPath.trim()
            if (direct.isNotBlank()) {
                managedModelFile(context, direct)?.takeIf { it.length() > 1024L }?.let {
                    return it.absolutePath
                }
            }
            val imported = listImportedModels(context)
            if (imported.isEmpty()) return null
            val cleanModel = requestedModelId.trim().lowercase(Locale.ROOT)
            if (cleanModel.isNotBlank() && cleanModel != "auto-local") {
                imported.firstOrNull { it.name.lowercase(Locale.ROOT).contains(cleanModel) }?.let {
                    return it.absolutePath
                }
            }
            return imported.first().absolutePath
        }

        /**
         * Returns a canonical, direct child of NOUS's private model directory.
         * Canonical parent comparison also rejects traversal and symlink escapes.
         */
        fun managedModelFile(context: Context, path: String): File? = runCatching {
            val candidate = File(path).canonicalFile
            val managedDirectory = modelsDirectory(context).canonicalFile
            if (candidate.parentFile != managedDirectory) return@runCatching null
            if (!candidate.isFile || candidate.length() <= 0L) return@runCatching null
            if (!isSupportedModelFileName(candidate.name)) return@runCatching null
            candidate
        }.getOrNull()

        fun sanitizeImportedModelName(displayName: String?): String {
            val candidate = displayName?.trim().takeUnless { it.isNullOrBlank() }
                ?: "local-model-${System.currentTimeMillis()}.litertlm"
            return candidate.substringAfterLast('/').substringAfterLast('\\')
                .replace(Regex("[^a-zA-Z0-9._-]"), "_")
                .take(160)
                .ifBlank { "local-model-${System.currentTimeMillis()}.litertlm" }
        }

        fun availableImportedModelName(directory: File, requestedName: String): String {
            if (!File(directory, requestedName).exists()) return requestedName
            val extension = requestedName.substringAfterLast('.', "")
            val stem = requestedName.removeSuffix(".$extension")
            var suffix = 2
            while (true) {
                val candidate = "$stem ($suffix).$extension"
                if (!File(directory, candidate).exists()) return candidate
                suffix++
            }
        }

        suspend fun importModelFromUri(context: Context, uri: Uri, displayName: String? = null): Result<LocalModelFileInfo> =
            withContext(Dispatchers.IO) {
                var temporaryFile: File? = null
                try {
                    val safeName = sanitizeImportedModelName(displayName)
                    require(safeName.endsWith(".litertlm", ignoreCase = true) || safeName.endsWith(".task", ignoreCase = true)) {
                        "Select a .litertlm (or .task) quantized model file."
                    }
                    val directory = modelsDirectory(context)
                    val freeBeforeImport = StatFs(context.filesDir.absolutePath).availableBytes
                    require(freeBeforeImport > MIN_IMPORT_FREE_SPACE_BYTES) {
                        "Not enough free storage to import a model safely. Keep at least 512 MB free."
                    }
                    val targetFile = File(directory, availableImportedModelName(directory, safeName))
                    val partial = File.createTempFile("nous-import-", ".part", directory)
                    temporaryFile = partial
                    val source = context.contentResolver.openInputStream(uri)
                        ?: error("Could not read selected model file.")
                    val importContext = currentCoroutineContext()
                    var importedBytes = 0L
                    source.use { input ->
                        partial.outputStream().buffered().use { output ->
                            val buffer = ByteArray(64 * 1024)
                            while (true) {
                                importContext.ensureActive()
                                val read = input.read(buffer)
                                if (read < 0) break
                                importedBytes += read
                                require(importedBytes <= MAX_IMPORTED_MODEL_SIZE_BYTES) {
                                    "The selected model exceeds NOUS's 6 GB import safety limit."
                                }
                                val remainingSpace = StatFs(context.filesDir.absolutePath).availableBytes
                                require(remainingSpace >= MIN_IMPORT_FREE_SPACE_BYTES) {
                                    "Import stopped to preserve 512 MB of free internal storage."
                                }
                                output.write(buffer, 0, read)
                            }
                            output.flush()
                        }
                    }
                    importContext.ensureActive()
                    require(importedBytes > 1024L) { "Imported model file is empty or incomplete." }
                    check(partial.renameTo(targetFile)) {
                        "Imported model could not be safely moved into NOUS storage."
                    }
                    temporaryFile = null
                    Result.success(
                        LocalModelFileInfo(
                            name = targetFile.name,
                            absolutePath = targetFile.absolutePath,
                            sizeBytes = targetFile.length()
                        )
                    )
                } catch (cancelled: CancellationException) {
                    temporaryFile?.delete()
                    throw cancelled
                } catch (failure: Exception) {
                    currentCoroutineContext().ensureActive()
                    temporaryFile?.delete()
                    Result.failure(failure)
                }
            }

        suspend fun deleteImportedModel(context: Context, absolutePath: String): Boolean {
            val ownedFile = managedModelFile(context, absolutePath) ?: return false
            if (LocalEngineHolder.currentModelPath() == ownedFile.absolutePath) {
                // Wait for any active conversation to finish before deleting its model file.
                LocalEngineHolder.unload()
            }
            return withContext(Dispatchers.IO) {
                runCatching { ownedFile.delete() }.getOrDefault(false)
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
            val hasQnnRuntime = hasQnnNpuRuntime(context.applicationInfo.nativeLibraryDir)
            val recommended = when {
                !is64 || totalMb < 4096L -> LocalAcceleratorMode.CPU
                hasQnnRuntime -> LocalAcceleratorMode.AUTO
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

        private val REQUIRED_QNN_RUNTIME_LIBRARIES = setOf(
            "libQnnHtp.so",
            "libQnnSystem.so",
            "libQnnHtpPrepare.so"
        )

        /**
         * LiteRT-LM's Qualcomm NPU backend needs QAIRT/QNN and dispatch libraries.
         * Do not infer NPU support from a Snapdragon chipset alone: the runtime must
         * actually be packaged in this app's nativeLibraryDir.
         */
        fun hasQnnNpuRuntime(nativeLibraryDir: String): Boolean {
            val names = File(nativeLibraryDir).listFiles()?.map { it.name }?.toSet().orEmpty()
            return REQUIRED_QNN_RUNTIME_LIBRARIES.all(names::contains) &&
                names.any { it.startsWith("libQnnHtp") && it.endsWith("Stub.so") }
        }

        fun isNpuOptimizedModel(fileName: String, socHint: String): Boolean {
            val deviceSoc = Regex("sm\\d{4}").find(socHint.lowercase())?.value ?: return false
            val modelSoc = Regex("sm\\d{4}").find(fileName.lowercase())?.value ?: return false
            return deviceSoc == modelSoc
        }

        fun buildBackendCandidates(
            mode: LocalAcceleratorMode,
            socHint: String = "",
            npuRuntimeAvailable: Boolean = false,
            npuModelCompatible: Boolean = false
        ): List<LocalAcceleratorMode> {
            val socLower = socHint.lowercase()
            val isQualcomm = socLower.contains("qualcomm") ||
                socLower.contains("sm8") || socLower.contains("snapdragon")
            val useNpu = npuRuntimeAvailable && isQualcomm && npuModelCompatible
            val acceleratedCandidates = if (useNpu) {
                listOf(LocalAcceleratorMode.NPU, LocalAcceleratorMode.GPU, LocalAcceleratorMode.CPU)
            } else {
                listOf(LocalAcceleratorMode.GPU, LocalAcceleratorMode.CPU)
            }
            return when (mode) {
                LocalAcceleratorMode.AUTO, LocalAcceleratorMode.NPU -> acceleratedCandidates
                LocalAcceleratorMode.GPU -> listOf(LocalAcceleratorMode.GPU, LocalAcceleratorMode.CPU)
                LocalAcceleratorMode.CPU -> listOf(LocalAcceleratorMode.CPU)
            }
        }

        fun buildConversationPrompt(history: List<ChatMessage>): String {
            val recent = history
                .filter {
                    it.protocolRole.isBlank() &&
                        it.toolCallId.isBlank() &&
                        it.toolCalls.isEmpty() &&
                        it.text.isNotBlank()
                }
                .takeLast(10)
                .map { it.fromUser to it.text.trim().take(1_800) }
                .toMutableList()

            var totalChars = recent.sumOf { it.second.length }
            while (totalChars > 8_000 && recent.size > 1) {
                totalChars -= recent.removeAt(0).second.length
            }
            if (totalChars > 8_000 && recent.isNotEmpty()) {
                val last = recent.last()
                recent[recent.lastIndex] = last.first to last.second.takeLast(8_000)
            }

            return recent.joinToString("\n\n") { (fromUser, text) ->
                (if (fromUser) "User: " else "Assistant: ") + text
            }
        }
    }
}
