#!/usr/bin/env python3
"""Build242: optionalize the LiteRT-LM native runtime while preserving the full NOUS APK."""
from pathlib import Path
import sys

root = Path(sys.argv[1]).resolve()
app = root / "app"
gradle = app / "build.gradle.kts"
provider = app / "src/main/java/com/aetherai/app/data/LocalDeviceProvider.kt"
test = app / "src/test/java/com/aetherai/app/LocalDeviceProviderTest.kt"
manifest = app / "src/main/AndroidManifest.xml"
strings = app / "src/main/res/values/strings.xml"

for path in (gradle, provider, test, manifest, strings):
    if not path.is_file():
        raise SystemExit(f"Build242 required source missing: {path}")

version = gradle.read_text()
if "versionCode = 242" in version and "productFlavors" in version and 'add("fullImplementation"' in version:
    print("Build242 optional local runtime flavors are already applied.")
    raise SystemExit(0)
if "versionCode = 241" not in version or 'versionName = "1.10.195"' not in version:
    raise SystemExit("Build242 requires verified Build241 source (1.10.195 / 237).")

version = version.replace("versionCode = 241", "versionCode = 242", 1)
version = version.replace('versionName = "1.10.195"', 'versionName = "1.10.196"', 1)
flavors = '''
    flavorDimensions += "localRuntime"
    productFlavors {
        create("full") {
            dimension = "localRuntime"
        }
        create("lite") {
            dimension = "localRuntime"
            applicationIdSuffix = ".lite"
            versionNameSuffix = "-lite"
        }
    }
'''
anchor = '    signingConfigs {'
if anchor not in version:
    raise SystemExit("Build242 Gradle signing config insertion anchor missing.")
version = version.replace(anchor, flavors + anchor, 1)
version = version.replace(
    'implementation("com.google.ai.edge.litertlm:litertlm-android:0.19.1")',
    'add("fullImplementation", "com.google.ai.edge.litertlm:litertlm-android:0.19.1")',
    1
)
if 'add("fullImplementation", "com.google.ai.edge.litertlm:litertlm-android:0.19.1")' not in version:
    raise SystemExit("Build242 could not scope LiteRT-LM to the full flavor.")
gradle.write_text(version)

source = provider.read_text()
for line in (
    "import com.google.ai.edge.litertlm.Backend\n",
    "import com.google.ai.edge.litertlm.Content\n",
    "import com.google.ai.edge.litertlm.ConversationConfig\n",
    "import com.google.ai.edge.litertlm.Engine\n",
    "import com.google.ai.edge.litertlm.EngineConfig\n",
    "import com.google.ai.edge.litertlm.Message\n",
    "import com.google.ai.edge.litertlm.SamplerConfig\n",
    "import kotlinx.coroutines.flow.catch\n",
    "import kotlinx.coroutines.sync.Mutex\n",
    "import kotlinx.coroutines.sync.withLock\n",
):
    source = source.replace(line, "")

source = source.replace(
    'override val displayName: String = "On-Device Local AI (NPU / GPU)"',
    'override val displayName: String = if (LocalEngineHolder.isAvailable) "On-Device Local AI (NPU / GPU)" else "On-Device Local AI (full runtime required)"',
    1
)

session_start = source.find("        val session = LocalEngineHolder.getOrInitialize(appContext, file.absolutePath, requestedBackend)")
session_end = source.find("    }.flowOn(Dispatchers.IO)", session_start)
if session_start < 0 or session_end < 0:
    raise SystemExit("Build242 LocalDeviceProvider inference block anchors missing.")
session_code = '''        val session = LocalEngineHolder.getOrInitialize(appContext, file.absolutePath, requestedBackend)
        val promptText = buildConversationPrompt(history, options.systemPrompt)
        var accumulated = ""
        session.streamReply(promptText, options.systemPrompt).collect { piece ->
            if (piece.isNotEmpty()) {
                accumulated += piece
                emit(accumulated)
            }
        }
'''
source = source[:session_start] + session_code + source[session_end:]

source = source.replace(
    '''        private fun ContentsOfText(text: String) =
            com.google.ai.edge.litertlm.Contents.of(text)

''',
    "",
    1
)

backend_start = source.find("        fun buildBackendCandidates(")
backend_end = source.find("        fun buildConversationPrompt(", backend_start)
if backend_start < 0 or backend_end < 0:
    raise SystemExit("Build242 backend candidate helper anchors missing.")
backend_helper = '''        fun buildBackendCandidates(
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

'''
source = source[:backend_start] + backend_helper + source[backend_end:]

engine_start = source.find("\nobject LocalEngineHolder {")
if engine_start < 0:
    raise SystemExit("Build242 LocalEngineHolder extraction anchor missing.")
source = source[:engine_start].rstrip() + "\n"
interface_anchor = """/**
 * Runs quantized .litertlm models completely offline on-device via Google AI Edge LiteRT-LM,
 * trying the requested hardware accelerator (NPU -> GPU -> CPU) with automatic fallback.
 */"""
interface_code = '''interface LocalInferenceSession {
    val activeBackendLabel: String
    fun streamReply(promptText: String, systemPrompt: String): Flow<String>
}

/**
 * Provides the shared local-model interface; the selected flavor supplies the inference runtime.
 */
'''
if interface_anchor not in source:
    raise SystemExit("Build242 LocalInferenceSession interface insertion anchor missing.")
source = source.replace(interface_anchor, interface_code, 1)
provider.write_text(source)

full_dir = app / "src/full/java/com/aetherai/app/data"
lite_dir = app / "src/lite/java/com/aetherai/app/data"
full_dir.mkdir(parents=True, exist_ok=True)
lite_dir.mkdir(parents=True, exist_ok=True)

full_engine = r'''package com.aetherai.app.data

import android.content.Context
import com.google.ai.edge.litertlm.Backend
import com.google.ai.edge.litertlm.ConversationConfig
import com.google.ai.edge.litertlm.Engine
import com.google.ai.edge.litertlm.EngineConfig
import com.google.ai.edge.litertlm.SamplerConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.io.File

object LocalEngineHolder {
    val isAvailable: Boolean = true

    private data class ActiveSession(
        val modelPath: String,
        val requestedMode: LocalAcceleratorMode,
        override val activeBackendLabel: String,
        val engine: Engine
    ) : LocalInferenceSession {
        override fun streamReply(promptText: String, systemPrompt: String): Flow<String> = flow {
            val config = ConversationConfig(
                systemInstruction = systemPrompt.trim().takeIf { it.isNotBlank() }?.let {
                    com.google.ai.edge.litertlm.Contents.of(it)
                },
                samplerConfig = SamplerConfig(topK = 24, topP = 0.92, temperature = 0.7)
            )
            engine.createConversation(config).use { conversation ->
                conversation.sendMessageAsync(promptText)
                    .catch { cause ->
                        throw ProviderException(
                            providerId = "local_device",
                            model = File(modelPath).name + " [" + activeBackendLabel + "]",
                            kind = ProviderFailureKind.NETWORK_OR_OTHER,
                            message = "On-device inference error (" + activeBackendLabel + "): " + (cause.message ?: "unknown"),
                            cause = cause
                        )
                    }
                    .collect { chunk -> emit(chunk.toString()) }
            }
        }.flowOn(Dispatchers.IO)
    }

    private val mutex = Mutex()
    @Volatile private var cached: ActiveSession? = null

    fun currentStatusLabel(): String {
        val current = cached ?: return "Unloaded (0 MB active)"
        return "Loaded: " + File(current.modelPath).name + " [" + current.activeBackendLabel + "]"
    }

    fun currentModelPath(): String? = cached?.modelPath

    fun unload() {
        val old = cached
        cached = null
        runCatching { old?.engine?.close() }
    }

    suspend fun getOrInitialize(
        context: Context,
        modelPath: String,
        mode: LocalAcceleratorMode
    ): LocalInferenceSession = mutex.withLock {
        cached?.let { existing ->
            if (existing.modelPath == modelPath && existing.requestedMode == mode) return existing
            cached = null
            runCatching { existing.engine.close() }
        }

        val nativeLibraryDir = context.applicationInfo.nativeLibraryDir.orEmpty()
        val socHint = LocalDeviceProvider.inspectHardware(context).socSummary
        val cpuCores = Runtime.getRuntime().availableProcessors().coerceIn(2, 8)
        val candidates = LocalDeviceProvider.buildBackendCandidates(mode, socHint).map { candidate ->
            when (candidate) {
                LocalAcceleratorMode.NPU -> "NPU" to Backend.NPU(nativeLibraryDir = nativeLibraryDir)
                LocalAcceleratorMode.GPU -> "GPU" to Backend.GPU()
                LocalAcceleratorMode.CPU -> ("CPU (" + cpuCores + " cores)") to Backend.CPU()
                LocalAcceleratorMode.AUTO -> "GPU" to Backend.GPU()
            }
        }
        var lastError: Throwable? = null
        for ((label, backend) in candidates) {
            val initialized = runCatching {
                Engine(EngineConfig(modelPath = modelPath, backend = backend, maxNumTokens = 2048))
                    .also { it.initialize() }
            }
            if (initialized.isSuccess) {
                val session = ActiveSession(modelPath, mode, label, initialized.getOrThrow())
                cached = session
                return session
            }
            lastError = initialized.exceptionOrNull()
        }
        throw ProviderException(
            providerId = "local_device",
            model = File(modelPath).name,
            kind = ProviderFailureKind.MODEL_OR_SERVICE_UNAVAILABLE,
            message = "Unable to initialize local model on NPU/GPU/CPU: " + (lastError?.message ?: "incompatible model format"),
            cause = lastError
        )
    }
}
'''
(full_dir / "LocalEngineHolder.kt").write_text(full_engine)

lite_engine = r'''package com.aetherai.app.data

import android.content.Context

object LocalEngineHolder {
    val isAvailable: Boolean = false

    fun currentStatusLabel(): String =
        "Local inference runtime is not included in NOUS Lite. Install the full NOUS APK to run offline models."

    fun currentModelPath(): String? = null

    fun unload() = Unit

    suspend fun getOrInitialize(
        context: Context,
        modelPath: String,
        mode: LocalAcceleratorMode
    ): LocalInferenceSession {
        throw ProviderException(
            providerId = "local_device",
            model = modelPath.substringAfterLast('/'),
            kind = ProviderFailureKind.MODEL_OR_SERVICE_UNAVAILABLE,
            message = "Offline model execution requires the full NOUS APK. NOUS Lite intentionally excludes the LiteRT-LM native runtime."
        )
    }
}
'''
(lite_dir / "LocalEngineHolder.kt").write_text(lite_engine)

# Convert tests from LiteRT-specific Backend objects to the shared accelerator policy.
test_source = test.read_text()
test_source = test_source.replace(
    '''        val autoChain = LocalDeviceProvider.buildBackendCandidates(LocalAcceleratorMode.AUTO, "/data/app/lib/arm64")
        assertEquals("NPU", autoChain[0].first)
        assertEquals("GPU", autoChain[1].first)
        assertTrue(autoChain[2].first.startsWith("CPU"))

        val gpuChain = LocalDeviceProvider.buildBackendCandidates(LocalAcceleratorMode.GPU, "/data/app/lib/arm64")
        assertEquals("GPU", gpuChain[0].first)
        assertTrue(gpuChain[1].first.startsWith("CPU"))

        val cpuChain = LocalDeviceProvider.buildBackendCandidates(LocalAcceleratorMode.CPU, "/data/app/lib/arm64")
        assertEquals(1, cpuChain.size)
        assertTrue(cpuChain[0].first.startsWith("CPU"))''',
    '''        val autoChain = LocalDeviceProvider.buildBackendCandidates(LocalAcceleratorMode.AUTO)
        assertEquals(listOf(LocalAcceleratorMode.NPU, LocalAcceleratorMode.GPU, LocalAcceleratorMode.CPU), autoChain)

        val gpuChain = LocalDeviceProvider.buildBackendCandidates(LocalAcceleratorMode.GPU)
        assertEquals(listOf(LocalAcceleratorMode.GPU, LocalAcceleratorMode.CPU), gpuChain)

        val cpuChain = LocalDeviceProvider.buildBackendCandidates(LocalAcceleratorMode.CPU)
        assertEquals(listOf(LocalAcceleratorMode.CPU), cpuChain)'''
)
test_source = test_source.replace(
    '''            LocalAcceleratorMode.AUTO,
            "/data/app/lib/arm64",
            socHint = "MediaTek MT6989"
        )
        assertEquals("GPU", mtkChain[0].first)
        assertTrue(mtkChain[1].first.startsWith("CPU"))''',
    '''            LocalAcceleratorMode.AUTO,
            socHint = "MediaTek MT6989"
        )
        assertEquals(listOf(LocalAcceleratorMode.GPU, LocalAcceleratorMode.CPU), mtkChain)'''
)
if 'assertEquals(listOf(LocalAcceleratorMode.NPU, LocalAcceleratorMode.GPU, LocalAcceleratorMode.CPU), autoChain)' not in test_source:
    raise SystemExit("Build242 LocalDeviceProviderTest migration did not apply.")
test.write_text(test_source)

# Make the flavor identity visible without changing the existing full app package.
manifest_text = manifest.read_text()
if 'android:label="NOUS"' in manifest_text:
    manifest_text = manifest_text.replace('android:label="NOUS"', 'android:label="@string/app_name"', 1)
manifest.write_text(manifest_text)
strings_text = strings.read_text()
if 'name="app_name"' not in strings_text:
    strings_text = strings_text.replace(
        '<resources>',
        '<resources>\n    <string name="app_name">NOUS</string>',
        1
    )
strings.write_text(strings_text)

lite_strings = app / "src/lite/res/values/strings.xml"
lite_strings.parent.mkdir(parents=True, exist_ok=True)
lite_strings.write_text('''<?xml version="1.0" encoding="utf-8"?>\n<resources>\n    <string name="app_name">NOUS Lite</string>\n</resources>\n''')

# One shared test runs in both variants and verifies their runtime contract.
test_source = test.read_text()
if "localRuntimeAvailabilityMatchesFlavorImplementation" not in test_source:
    test_source = test_source.replace(
        'import com.aetherai.app.data.LocalDeviceProvider\n',
        'import com.aetherai.app.data.LocalEngineHolder\nimport com.aetherai.app.data.LocalDeviceProvider\n',
        1
    )
    test_source = test_source.replace(
        '    @Test\n    fun formatsMultiTurnPromptCleanlyForLocalEngine() {',
        '    @Test\n    fun localRuntimeAvailabilityMatchesFlavorImplementation() {\n        val provider = LocalDeviceProvider(\n            appContext = org.robolectric.RuntimeEnvironment.getApplication(),\n            modelPathProvider = { "" },\n            acceleratorModeProvider = { LocalAcceleratorMode.AUTO }\n        )\n        if (LocalEngineHolder.isAvailable) {\n            assertTrue(provider.displayName.contains("NPU / GPU"))\n        } else {\n            assertTrue(provider.displayName.contains("full runtime required"))\n            assertTrue(LocalEngineHolder.currentStatusLabel().contains("NOUS Lite"))\n        }\n    }\n\n    @Test\n    fun formatsMultiTurnPromptCleanlyForLocalEngine() {',
        1
    )
    test.write_text(test_source)

print("Build242 full/lite flavors and optional LiteRT-LM runtime separation applied.")
