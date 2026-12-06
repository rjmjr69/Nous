package com.aetherai.app.data

import java.util.Locale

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
        val promptText = buildConversationPrompt(history, options.systemPrompt)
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

        fun resolveModelFilePath(context: Context, configuredPath: String, requestedModelId: String): String? {
            val direct = configuredPath.trim()
            if (direct.isNotBlank() && File(direct).exists()) return direct
            val imported = listImportedModels(context)
            if (imported.isEmpty()) return null
            val cleanModel = requestedModelId.trim().lowercase()
            if (cleanModel.isNotBlank() && cleanModel != "auto-local") {
                imported.firstOrNull { it.name.lowercase().contains(cleanModel) }?.let { return it.absolutePath }
            }
            return imported.first().absolutePath
        }

        suspend fun importModelFromUri(context: Context, uri: Uri, displayName: String? = null): Result<LocalModelFileInfo> =
            withContext(Dispatchers.IO) {
                runCatching {
                    val safeName = (displayName?.trim().takeUnless { it.isNullOrBlank() } ?: "local-model-${System.currentTimeMillis()}.litertlm")
                        .replace(Regex("[^a-zA-Z0-9._-]"), "_")
                    require(safeName.endsWith(".litertlm", ignoreCase = true) || safeName.endsWith(".task", ignoreCase = true)) {
                        "Select a .litertlm (or .task) quantized model file."
                    }
                    val targetFile = File(modelsDirectory(context), safeName)
                    context.contentResolver.openInputStream(uri)?.use { input ->
                        targetFile.outputStream().use { output ->
                            input.copyTo(output, bufferSize = 64 * 1024)
                        }
                    } ?: error("Could not read selected model file.")
                    require(targetFile.length() > 1024L) { "Imported model file is empty." }
                    LocalModelFileInfo(
                        name = targetFile.name,
                        absolutePath = targetFile.absolutePath,
                        sizeBytes = targetFile.length()
                    )
                }
            }

        fun deleteImportedModel(absolutePath: String): Boolean {
            if (LocalEngineHolder.currentModelPath() == absolutePath) {
                LocalEngineHolder.unload()
            }
            return runCatching { File(absolutePath).delete() }.getOrDefault(false)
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
            socHint: String = ""
        ): List<LocalAcceleratorMode> {
            val socLower = socHint.lowercase()
            val isNonQualcommKnown = socLower.contains("mediatek") ||
                socLower.contains("exynos") || socLower.contains("unisoc") || socLower.contains("mt6")
            return when (mode) {
                LocalAcceleratorMode.AUTO -> if (isNonQualcommKnown) {
                    listOf(LocalAcceleratorMode.GPU, LocalAcceleratorMode.CPU)
                } else {
                    listOf(LocalAcceleratorMode.NPU, LocalAcceleratorMode.GPU, LocalAcceleratorMode.CPU)
                }
                LocalAcceleratorMode.NPU -> listOf(LocalAcceleratorMode.NPU, LocalAcceleratorMode.GPU, LocalAcceleratorMode.CPU)
                LocalAcceleratorMode.GPU -> listOf(LocalAcceleratorMode.GPU, LocalAcceleratorMode.CPU)
                LocalAcceleratorMode.CPU -> listOf(LocalAcceleratorMode.CPU)
            }
        }

        fun buildConversationPrompt(history: List<ChatMessage>, systemPrompt: String): String {
            val recent = history.takeLast(12).filter { it.text.isNotBlank() }
            if (recent.size <= 1) {
                return recent.lastOrNull()?.text.orEmpty()
            }
            return buildString {
                for (msg in recent.dropLast(1)) {
                    val role = if (msg.fromUser) "User" else "Assistant"
                    append(role).append(": ").append(msg.text.trim()).append("\n\n")
                }
                append("User: ").append(recent.last().text.trim())
            }
        }
    }
}
