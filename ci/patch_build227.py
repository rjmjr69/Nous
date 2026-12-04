#!/usr/bin/env python3
# Build227 patch SHA-256, zero-fuzz apply and idempotency are verified locally.
"""Apply Build227 action-provenance and exact-approval binding to Build225."""
from pathlib import Path
import base64
import gzip
import hashlib
import shutil
import subprocess
import sys
import tempfile

root = Path(sys.argv[1]).resolve()
assets = Path(__file__).resolve().parent / "build227"
asset = assets / "build227.patch.gz.b64"
gradle = root / "app/build.gradle.kts"
envelope = root / "app/src/main/java/com/aetherai/app/agent/AgentActionAuthorizationEnvelope.kt"

if not gradle.is_file() or not asset.is_file():
    raise SystemExit("Build227 patch asset or app Gradle file is missing.")
version = gradle.read_text()
if "versionCode = 227" in version and 'versionName = "1.10.181"' in version and envelope.is_file():
    print("Build227 patch is already applied.")
    raise SystemExit(0)
if "versionCode = 225" not in version or 'versionName = "1.10.179"' not in version:
    raise SystemExit("Expected verified Build225 source (1.10.179 / 225); refusing an unknown baseline.")
if shutil.which("patch") is None:
    raise SystemExit("GNU patch utility is unavailable.")

try:
    compressed = base64.b64decode(asset.read_bytes(), validate=True)
    patch_bytes = gzip.decompress(compressed)
except Exception as error:
    raise SystemExit(f"Build227 patch asset failed base64/gzip integrity validation: {error}") from error

expected_sha256 = "788847483acd4bf8c81890976a02ba4db867c6b8710c75f9033f523a7edaff3d"
actual_sha256 = hashlib.sha256(patch_bytes).hexdigest()
if actual_sha256 != expected_sha256:
    raise SystemExit(f"Build227 patch SHA-256 mismatch: {actual_sha256}")
if not patch_bytes.startswith(b"diff --git ") or b"--- " not in patch_bytes or b"+++ " not in patch_bytes:
    raise SystemExit("Build227 patch is not a valid unified source diff.")

with tempfile.TemporaryDirectory(prefix="nous-build227-") as temporary:
    patch_file = Path(temporary) / "build227.patch"
    patch_file.write_bytes(patch_bytes)
    command = ["patch", "--batch", "--forward", "--fuzz=0", "-p1", "-i", str(patch_file)]
    subprocess.run(command[:1] + ["--dry-run"] + command[1:], cwd=root, check=True)
    subprocess.run(command, cwd=root, check=True)

updated = gradle.read_text()
if "versionCode = 227" not in updated or 'versionName = "1.10.181"' not in updated:
    raise SystemExit("Build227 patch did not produce the expected version.")
if not envelope.is_file():
    raise SystemExit("Build227 authorization envelope source was not created.")
print(f"Build227 patch applied and SHA-256 verified: {actual_sha256}")
