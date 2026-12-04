#!/usr/bin/env python3
"""Diagnose Build226's committed gzip asset without modifying the CI source tree."""
from pathlib import Path
import hashlib
import shutil
import struct
import subprocess
import sys
import tempfile
import zlib

sys.path.insert(0, str(Path(__file__).resolve().parent))
from patch_gzip_recovery import _header_end

project = Path(sys.argv[1]).resolve()
asset = Path("ci/build226/build226.patch.gz")
if not asset.is_file() or not project.is_dir():
    raise SystemExit("Build226 diagnostic requires the compressed patch and selected source tree.")

data = asset.read_bytes()
header_end = _header_end(data, 0)
decoder = zlib.decompressobj(-zlib.MAX_WBITS)
try:
    payload = decoder.decompress(data[header_end:]) + decoder.flush()
except zlib.error as error:
    raise SystemExit(f"Raw DEFLATE recovery failed: {error}") from error
if not decoder.eof or decoder.unconsumed_tail:
    raise SystemExit("Raw DEFLATE stream did not terminate cleanly.")
consumed = len(data[header_end:]) - len(decoder.unused_data)
trailer_start = header_end + consumed
if trailer_start + 8 > len(data):
    raise SystemExit("Gzip trailer is truncated.")
stored_crc, stored_size = struct.unpack_from("<II", data, trailer_start)
actual_crc = zlib.crc32(payload) & 0xFFFFFFFF
actual_size = len(payload) & 0xFFFFFFFF
asset_sha = hashlib.sha256(data).hexdigest()
payload_sha = hashlib.sha256(payload).hexdigest()
print(f"ASSET_SHA256={asset_sha}")
print(f"RECOVERED_PATCH_SHA256={payload_sha}")
print(f"DECODED_BYTES={len(payload)} STORED_ISIZE={stored_size} ACTUAL_ISIZE={actual_size}")
print(f"STORED_CRC32={stored_crc:08x} ACTUAL_CRC32={actual_crc:08x}")
print(f"UNUSED_BYTES_AFTER_DEFLATE={len(decoder.unused_data)}")
if not payload.startswith(b"diff --git ") or b"--- " not in payload or b"+++ " not in payload:
    raise SystemExit("Recovered bytes are not a unified Git patch.")

with tempfile.TemporaryDirectory(prefix="nous-build226-diagnostic-") as temporary:
    temp_root = Path(temporary)
    temp_project = temp_root / "AetherAI"
    shutil.copytree(project, temp_project)
    patch_file = temp_root / "build226.patch"
    patch_file.write_bytes(payload)
    command = ["patch", "--batch", "--forward", "--fuzz=0", "-p5", "-i", str(patch_file)]
    subprocess.run(command[:1] + ["--dry-run"] + command[1:], cwd=temp_project, check=True)
    subprocess.run(command, cwd=temp_project, check=True)
    subprocess.run([sys.executable, "ci/validate_build226.py", str(temp_project)], check=True)
print("Build226 recovered patch passed zero-fuzz dry-run, isolated application and full feature validator.")
