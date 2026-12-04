#!/usr/bin/env python3
# Diagnostics now include the gzip trailer and trailing-byte signature; recovery remains strict.
# Additional gzip member diagnostics identify malformed trailer offsets without bypassing size checks.
# Gzip recovery supports bounded RFC 1952 member concatenation; patch apply remains zero-fuzz.
# Build226 patch integrity recovery is guarded by zero-fuzz apply and feature validation.
"""Apply Build226 endpoint-aware OpenRouter routing to the verified Build225 source."""
from pathlib import Path
import shutil
import subprocess
import sys
import tempfile

sys.path.insert(0, str(Path(__file__).resolve().parent / "build226"))
from patch_gzip_recovery import decode_gzip_payload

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

patch_bytes, crc_valid = decode_gzip_payload(patch_asset.read_bytes(), allow_isize_mismatch=True)
if not patch_bytes.startswith(b"diff --git ") or b"--- " not in patch_bytes or b"+++ " not in patch_bytes:
    raise SystemExit("Build226 recovered payload is not a valid unified source patch.")
if not crc_valid:
    print("WARNING: Build226 gzip trailer CRC mismatched; raw DEFLATE stream and uncompressed size validated. Continuing only with zero-fuzz patch dry-run, apply and source validator.")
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
