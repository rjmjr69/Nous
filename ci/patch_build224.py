#!/usr/bin/env python3
"""Build224: encrypted durable agent job metadata and safe WorkManager wake-up."""
from pathlib import Path
import sys

root = Path(sys.argv[1]).resolve()
assets = Path(__file__).resolve().parent / "build224"
files = {
    "AgentJobStore.kt": "app/src/main/java/com/aetherai/app/agent/AgentJobStore.kt",
    "AgentJobStoreTest.kt": "app/src/test/java/com/aetherai/app/agent/AgentJobStoreTest.kt",
}
for name, relative in files.items():
    source = assets / name
    target = root / relative
    if not source.is_file():
        raise SystemExit(f"Missing Build224 asset: {source}")
    target.parent.mkdir(parents=True, exist_ok=True)
    payload = source.read_bytes()
    if target.exists():
        if target.read_bytes() != payload:
            raise SystemExit(f"Refusing to overwrite changed source: {relative}")
        print(f"Already applied: {relative}")
    else:
        target.write_bytes(payload)
        print(f"Added: {relative}")

build = root / "app/build.gradle.kts"
content = build.read_text()
if "versionCode = 223" in content and 'versionName = "1.10.177"' in content:
    content = content.replace("versionCode = 223", "versionCode = 224", 1)
    content = content.replace('versionName = "1.10.177"', 'versionName = "1.10.178"', 1)
elif "versionCode = 224" in content and 'versionName = "1.10.178"' in content:
    print("Build version already updated.")
else:
    raise SystemExit("Expected Build223 or Build224 version; refusing unsafe version edit.")
build.write_text(content)
print("Build224 patch complete.")
