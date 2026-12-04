#!/usr/bin/env python3
"""Apply Build231 portable encrypted Research Workspace backup to verified Build229 source."""
from pathlib import Path
import base64, gzip, hashlib, shutil, subprocess, sys, tempfile

root = Path(sys.argv[1]).resolve()
repo_root = Path(__file__).resolve().parents[1]
asset = repo_root / "ci/build231/build231.patch.gz.b64"
gradle = root / "app/build.gradle.kts"
if not gradle.is_file() or not asset.is_file():
    raise SystemExit("Build231 patch asset or app Gradle file is missing.")
version = gradle.read_text()
if "versionCode = 231" in version and 'versionName = "1.10.185"' in version:
    store = root / "app/src/main/java/com/aetherai/app/agent/ResearchWorkspace.kt"
    if store.is_file() and "fun exportForBackup()" in store.read_text() and "fun restoreFromBackup(" in store.read_text():
        print("Build231 portable workspace backup patch is already applied.")
        raise SystemExit(0)
if "versionCode = 229" not in version or 'versionName = "1.10.183"' not in version:
    raise SystemExit("Expected verified Build229 source (1.10.183 / 229); refusing an unknown baseline.")
if shutil.which("patch") is None:
    raise SystemExit("GNU patch utility is unavailable.")
try:
    compressed = base64.b64decode(asset.read_bytes(), validate=True)
    patch_bytes = gzip.decompress(compressed)
except Exception as error:
    raise SystemExit(f"Build231 patch asset failed integrity validation: {error}") from error
expected = "9383005477e3fd668b667e0cbadc419b8410e468bb4e3e03819207000c9167c5"
actual = hashlib.sha256(patch_bytes).hexdigest()
if actual != expected:
    raise SystemExit(f"Build231 patch SHA-256 mismatch: {actual}")
if not patch_bytes.startswith(b"diff --git ") or b"--- " not in patch_bytes or b"+++ " not in patch_bytes:
    raise SystemExit("Build231 patch is not a valid unified source diff.")
with tempfile.TemporaryDirectory(prefix="nous-build231-") as tmp:
    patch_file = Path(tmp) / "build231.patch"
    patch_file.write_bytes(patch_bytes)
    command = ["patch", "--batch", "--forward", "--fuzz=0", "-p1", "-i", str(patch_file)]
    subprocess.run(command[:1] + ["--dry-run"] + command[1:], cwd=root, check=True)
    subprocess.run(command, cwd=root, check=True)
updated = gradle.read_text()
if "versionCode = 231" not in updated or 'versionName = "1.10.185"' not in updated:
    raise SystemExit("Build231 patch did not produce expected version metadata.")
print(f"Build231 portable encrypted Research Workspace backup applied; SHA-256 verified: {actual}")
