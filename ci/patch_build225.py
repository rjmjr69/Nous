#!/usr/bin/env python3
"""Build225: preserve queued/active jobs when the bounded job store is full."""
from pathlib import Path
import sys

root = Path(sys.argv[1]).resolve()
ci = Path(__file__).resolve().parent
base = ci / "build224"
assets = ci / "build225"
files = {
    "AgentJobStore.kt": "app/src/main/java/com/aetherai/app/agent/AgentJobStore.kt",
    "AgentJobStoreTest.kt": "app/src/test/java/com/aetherai/app/agent/AgentJobStoreTest.kt",
}
for name, relative in files.items():
    baseline = base / name
    source = assets / name
    target = root / relative
    if not baseline.is_file() or not source.is_file() or not target.is_file():
        raise SystemExit(f"Missing Build225 input/output for {name}")
    before, payload, current = baseline.read_bytes(), source.read_bytes(), target.read_bytes()
    if current == payload:
        print(f"Already applied: {relative}")
    elif current == before:
        target.write_bytes(payload)
        print(f"Updated: {relative}")
    else:
        raise SystemExit(f"Refusing to overwrite unexpected source: {relative}")

build = root / "app/build.gradle.kts"
content = build.read_text()
if "versionCode = 224" in content and 'versionName = "1.10.178"' in content:
    content = content.replace("versionCode = 224", "versionCode = 225", 1)
    content = content.replace('versionName = "1.10.178"', 'versionName = "1.10.179"', 1)
elif "versionCode = 225" in content and 'versionName = "1.10.179"' in content:
    print("Build version already updated.")
else:
    raise SystemExit("Expected Build224 or Build225 version; refusing unsafe version edit.")
build.write_text(content)
print("Build225 patch complete.")

# Build225 source patch is deliberately idempotent and rejects unexpected baseline drift.
