#!/usr/bin/env python3
"""Build226 test-first scaffold for endpoint-aware OpenRouter routing."""
from pathlib import Path
import sys

root = Path(sys.argv[1]).resolve()
ci = Path(__file__).resolve().parent
assets = ci / "build226"
files = {
    "OpenRouterProviderRoutingPolicy.kt": "app/src/main/java/com/aetherai/app/data/OpenRouterProviderRoutingPolicy.kt",
    "OpenRouterProviderRoutingPolicyTest.kt": "app/src/test/java/com/aetherai/app/OpenRouterProviderRoutingPolicyTest.kt",
}
for name, relative in files.items():
    source = assets / name
    target = root / relative
    if not source.is_file():
        raise SystemExit(f"Missing Build226 asset: {source}")
    payload = source.read_bytes()
    if target.exists():
        if target.read_bytes() != payload:
            raise SystemExit(f"Refusing to overwrite unexpected Build226 target: {relative}")
        print(f"Already applied: {relative}")
    else:
        target.parent.mkdir(parents=True, exist_ok=True)
        target.write_bytes(payload)
        print(f"Added: {relative}")

build = root / "app/build.gradle.kts"
content = build.read_text()
if "versionCode = 225" in content and 'versionName = "1.10.179"' in content:
    content = content.replace("versionCode = 225", "versionCode = 226", 1)
    content = content.replace('versionName = "1.10.179"', 'versionName = "1.10.180"', 1)
elif "versionCode = 226" in content and 'versionName = "1.10.180"' in content:
    print("Build version already updated.")
else:
    raise SystemExit("Expected Build225 or Build226 version; refusing unsafe version edit.")
build.write_text(content)
print("Build226 test-first patch complete.")
