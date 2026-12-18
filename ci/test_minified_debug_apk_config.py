#!/usr/bin/env python3
"""Regression guard: distributable debug APK variants must be minified and resource-shrunk."""
from pathlib import Path
import sys

BUILD_FILE = Path(sys.argv[1]) if len(sys.argv) > 1 else Path("AetherAI/app/build.gradle.kts")
source = BUILD_FILE.read_text(encoding="utf-8")
if 'versionCode = 386' not in source or 'versionName = "1.10.332"' not in source:
    raise SystemExit("Build386 version identity is not present in the Android build file.")
start = source.find('getByName("debug") {')
end = source.find('getByName("release") {', start + 1)
if start < 0 or end < 0:
    raise SystemExit("Could not locate the debug build type block.")
debug = source[start:end]
required = {
    "R8 minification": "isMinifyEnabled = true",
    "resource shrinking": "isShrinkResources = true",
    "optimized default ProGuard rules": 'getDefaultProguardFile("proguard-android-optimize.txt")',
    "NOUS ProGuard rules": '"proguard-rules.pro"',
}
missing = [label for label, token in required.items() if token not in debug]
if missing:
    raise SystemExit("Debug APK packaging contract failed: " + ", ".join(missing))
print("Minified, resource-shrunk, debuggable Full/Lite APK packaging contract verified.")
