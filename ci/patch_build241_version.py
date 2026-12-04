#!/usr/bin/env python3
# CI trigger registration is active; this integration remains isolated on Build241. Integration validator now checks the Build236 workspace store's in-file backup API.
"""Stamp Build241 after Build236 security/backup and Build237/239 OpenRouter integrations."""
from pathlib import Path
import sys

root = Path(sys.argv[1]).resolve()
gradle = root / "app/build.gradle.kts"
if not gradle.is_file():
    raise SystemExit("Build241 app Gradle file is missing.")
version = gradle.read_text()
if "versionCode = 241" in version and 'versionName = "1.10.195"' in version:
    print("Build241 version stamp is already applied.")
elif "versionCode = 239" in version and 'versionName = "1.10.193"' in version:
    version = version.replace("versionCode = 239", "versionCode = 241", 1)
    version = version.replace('versionName = "1.10.193"', 'versionName = "1.10.195"', 1)
    gradle.write_text(version)
else:
    raise SystemExit("Build241 expected Build239 (1.10.193 / 239) after all feature patchers; refusing unknown baseline.")
print("Build241 integrated secure OpenRouter version 1.10.195 / 241.")
