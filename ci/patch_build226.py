#!/usr/bin/env python3
"""Apply Build226 endpoint-aware OpenRouter routing to the verified Build225 source."""
from pathlib import Path
import gzip
import shutil
import subprocess
import sys
import tempfile

root = Path(sys.argv[1]).resolve()
assets = Path(__file__).resolve().parent / "build226"
patch_asset = assets / "build226.patch.gz"
gradle = root / "app/build.gradle.kts"
endpoint_catalog = root / "app/src/main/java/com/aetherai/app/data/OpenRouterEndpointCatalog.kt"
policy = root / "app/src/main/java/com/aetherai/app/data/OpenRouterProviderRoutingPolicy.kt"

if not gradle.is_file() or not patch_asset.is_file():
    raise SystemExit("Build226 patch asset or app Gradle file is missing.")
version = gradle.read_text()
if "versionCode = 226" in version and 'versionName = "1.10.180"' in version and endpoint_catalog.is_file() and policy.is_file():
    print("Build226 patch is already applied.")
    raise SystemExit(0)
if "versionCode = 225" not in version or 'versionName = "1.10.179"' not in version:
    raise SystemExit("Expected verified Build225 source (1.10.179 / 225); refusing an unknown baseline.")
if shutil.which("patch") is None:
    raise SystemExit("GNU patch utility is unavailable in the CI environment.")

patch_bytes = gzip.decompress(patch_asset.read_bytes())
with tempfile.TemporaryDirectory(prefix="nous-build226-") as temporary:
    patch_file = Path(temporary) / "build226.patch"
    patch_file.write_bytes(patch_bytes)
    command = ["patch", "--batch", "--forward", "--fuzz=0", "-p5", "-i", str(patch_file)]
    subprocess.run(command[:1] + ["--dry-run"] + command[1:], cwd=root, check=True)
    subprocess.run(command, cwd=root, check=True)

updated = gradle.read_text()
if "versionCode = 226" not in updated or 'versionName = "1.10.180"' not in updated:
    raise SystemExit("Build226 patch did not produce the expected version.")
if not endpoint_catalog.is_file() or not policy.is_file():
    raise SystemExit("Build226 endpoint policy files were not created.")
print("Build226 endpoint-aware OpenRouter source patch applied.")
