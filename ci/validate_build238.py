#!/usr/bin/env python3
"""Validate Build238 optional local-runtime distribution architecture."""
from pathlib import Path
import sys

root = Path(sys.argv[1]).resolve()
app = root / "app"
gradle = (app / "build.gradle.kts").read_text()
provider = (app / "src/main/java/com/aetherai/app/data/LocalDeviceProvider.kt").read_text()
full = app / "src/full/java/com/aetherai/app/data/LocalEngineHolder.kt"
lite = app / "src/lite/java/com/aetherai/app/data/LocalEngineHolder.kt"
test = (app / "src/test/java/com/aetherai/app/LocalDeviceProviderTest.kt").read_text()
manifest = (app / "src/main/AndroidManifest.xml").read_text()
main_strings = (app / "src/main/res/values/strings.xml").read_text()
lite_strings = (app / "src/lite/res/values/strings.xml").read_text()

if "versionCode = 238" not in gradle or 'versionName = "1.10.192"' not in gradle:
    raise SystemExit("Build238 version mismatch.")
for marker in ('flavorDimensions += "localRuntime"', 'create("full")', 'create("lite")',
               'applicationIdSuffix = ".lite"', 'versionNameSuffix = "-lite"',
               'add("fullImplementation", "com.google.ai.edge.litertlm:litertlm-android:0.19.1")'):
    if marker not in gradle:
        raise SystemExit(f"Missing Build238 Gradle flavor invariant: {marker}")
if 'implementation("com.google.ai.edge.litertlm:litertlm-android:0.19.1")' in gradle:
    raise SystemExit("LiteRT-LM must not remain on the shared implementation configuration.")

if "com.google.ai.edge.litertlm" in provider:
    raise SystemExit("Shared LocalDeviceProvider still has a compile-time LiteRT-LM dependency.")
if "* trying the requested hardware accelerator" in provider:
    raise SystemExit("Build238 LocalDeviceProvider comment extraction left an orphaned comment line.")
for marker in ("interface LocalInferenceSession", "LocalEngineHolder.isAvailable",
               "List<LocalAcceleratorMode>", "session.streamReply(promptText, options.systemPrompt)"):
    if marker not in provider:
        raise SystemExit(f"Missing shared local-runtime abstraction: {marker}")
if not full.is_file() or not lite.is_file():
    raise SystemExit("Both flavor-specific LocalEngineHolder implementations are required.")
full_text = full.read_text()
lite_text = lite.read_text()
for marker in ("com.google.ai.edge.litertlm", "val isAvailable: Boolean = true",
               "EngineConfig", "Backend.NPU", "Backend.GPU", "Backend.CPU"):
    if marker not in full_text:
        raise SystemExit(f"Full flavor runtime missing: {marker}")
for marker in ("val isAvailable: Boolean = false", "NOUS Lite", "full NOUS APK"):
    if marker not in lite_text:
        raise SystemExit(f"Lite flavor runtime exclusion missing: {marker}")
if "com.google.ai.edge.litertlm" in lite_text:
    raise SystemExit("Lite flavor must not reference LiteRT-LM classes.")

for marker in ("localRuntimeAvailabilityMatchesFlavorImplementation",
               "LocalEngineHolder.isAvailable", "LocalDeviceProvider(",
               "provider.displayName.contains", "listOf(LocalAcceleratorMode.NPU"):
    if marker not in test:
        raise SystemExit(f"Missing Build238 shared regression: {marker}")
if 'android:label="@string/app_name"' not in manifest:
    raise SystemExit("Manifest app label is not flavor-overridable.")
if 'name="app_name">NOUS<' not in main_strings or 'name="app_name">NOUS Lite<' not in lite_strings:
    raise SystemExit("Full and Lite app labels are not configured.")
print("Build238 full/lite flavor separation, LiteRT-LM dependency scoping and tests validated.")
