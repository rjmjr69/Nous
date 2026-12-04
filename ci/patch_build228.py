#!/usr/bin/env python3
# Build228 patch is SHA-256 pinned and applied with zero fuzz; validator enforces fail-closed migration.
"""Apply encrypted Research Workspace migration to the verified Build225 source."""
from pathlib import Path
import base64, gzip, hashlib, shutil, subprocess, sys, tempfile

root=Path(sys.argv[1]).resolve()
asset=Path(__file__).resolve().parent/"build228"/"build228.patch.gz.b64"
gradle=root/"app/build.gradle.kts"
if not gradle.is_file() or not asset.is_file():
    raise SystemExit("Build228 patch asset or app Gradle file is missing.")
version=gradle.read_text()
if "versionCode = 228" in version and 'versionName = "1.10.182"' in version:
    print("Build228 patch is already applied.")
    raise SystemExit(0)
if "versionCode = 225" not in version or 'versionName = "1.10.179"' not in version:
    raise SystemExit("Expected verified Build225 source (1.10.179 / 225); refusing unknown baseline.")
if shutil.which("patch") is None:
    raise SystemExit("GNU patch utility is unavailable.")
try:
    compressed=base64.b64decode(asset.read_bytes(),validate=True)
    patch_bytes=gzip.decompress(compressed)
except Exception as error:
    raise SystemExit(f"Build228 patch asset failed integrity validation: {error}") from error
expected="7c4b2456b8572815b0c9e432700461350095fb44b0f4e24cbf3136081786bf27"
actual=hashlib.sha256(patch_bytes).hexdigest()
if actual!=expected:
    raise SystemExit(f"Build228 patch SHA-256 mismatch: {actual}")
if not patch_bytes.startswith(b"diff --git ") or b"--- " not in patch_bytes or b"+++ " not in patch_bytes:
    raise SystemExit("Build228 patch is not a valid unified source diff.")
with tempfile.TemporaryDirectory(prefix="nous-build228-") as tmp:
    patch_file=Path(tmp)/"build228.patch"
    patch_file.write_bytes(patch_bytes)
    command=["patch","--batch","--forward","--fuzz=0","-p1","-i",str(patch_file)]
    subprocess.run(command[:1]+["--dry-run"]+command[1:],cwd=root,check=True)
    subprocess.run(command,cwd=root,check=True)
updated=gradle.read_text()
if "versionCode = 228" not in updated or 'versionName = "1.10.182"' not in updated:
    raise SystemExit("Build228 patch did not produce expected version.")
print(f"Build228 encrypted workspace patch applied and SHA-256 verified: {actual}")
