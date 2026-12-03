#!/usr/bin/env python3
"""Validate Build214 generated Kotlin and prove its patcher is idempotent."""
from __future__ import annotations

import hashlib
import subprocess
import sys
from pathlib import Path

if len(sys.argv) != 2:
    raise SystemExit("Usage: validate_build214_patch.py <AetherAI project directory>")

root = Path(sys.argv[1]).resolve()
app = root / "app"
main = app / "src/main/java/com/aetherai/app/MainActivity.kt"
runtime = app / "src/main/java/com/aetherai/app/agent/NousAgentToolRuntime.kt"
provider = app / "src/main/java/com/aetherai/app/data/OpenAiCompatibleProvider.kt"
calling = app / "src/main/java/com/aetherai/app/data/OpenRouterToolCalling.kt"
test = app / "src/test/java/com/aetherai/app/data/OpenRouterToolTranscriptTest.kt"
gradle = app / "build.gradle.kts"
required = [main, runtime, provider, calling, test, gradle]
missing = [str(path) for path in required if not path.is_file()]
if missing:
    raise SystemExit("Build214 expected files are missing:\n" + "\n".join(missing))


def tracked_snapshot() -> dict[str, str]:
    paths = sorted((app / "src/main/java").rglob("*.kt"))
    paths += sorted((app / "src/test/java").rglob("*.kt"))
    paths.append(gradle)
    return {
        str(path.relative_to(root)): hashlib.sha256(path.read_bytes()).hexdigest()
        for path in paths
    }


before = tracked_snapshot()
patcher = Path(__file__).with_name("patch_build214.py")
patcher_text = patcher.read_text(encoding="utf-8")
subprocess.run([sys.executable, str(patcher), str(root)], check=True)
after = tracked_snapshot()
if before != after:
    changed = sorted(set(before) | set(after))
    changed = [path for path in changed if before.get(path) != after.get(path)]
    raise SystemExit(
        "Build214 patcher is not idempotent; second application changed: "
        + ", ".join(changed)
    )

main_text = main.read_text(encoding="utf-8")
runtime_text = runtime.read_text(encoding="utf-8")
provider_text = provider.read_text(encoding="utf-8")
calling_text = calling.read_text(encoding="utf-8")
gradle_text = gradle.read_text(encoding="utf-8")

for path, source in ((main, main_text), (runtime, runtime_text), (provider, provider_text), (calling, calling_text)):
    if "\\nimport " in source:
        raise SystemExit(f"Literal escaped newline before Kotlin import in {path}")

required_imports = {
    main: ["import com.aetherai.app.data.OpenRouterToolTranscript"],
    runtime: [
        "import com.aetherai.app.data.ProviderToolCall",
        "import com.aetherai.app.data.OpenRouterToolCalling",
        "import com.aetherai.app.data.OpenRouterToolTranscript",
        "import org.json.JSONObject",
    ],
}
for path, imports in required_imports.items():
    lines = set(path.read_text(encoding="utf-8").splitlines())
    for declaration in imports:
        if declaration not in lines:
            raise SystemExit(f"Missing Kotlin import in {path}: {declaration}")

checks = [
    (patcher_text, "reservedFailureChars", "aggregate failure-envelope reservation"),
    (provider_text, "when (item.protocolRole)", "protocol-role transcript serializer"),
    (runtime_text, "suspend fun executeReadOnlyCall", "trusted read-only runtime entry point"),
    (main_text, "val loopHistory = effectiveHistory.toMutableList()", "bounded chat tool loop"),
    (calling_text, "object OpenRouterToolTranscript", "tool transcript model"),
    (calling_text, "data class ProviderToolCall", "provider tool-call model"),
    (gradle_text, 'versionName = "1.10.168"', "Build214 version name"),
    (gradle_text, "versionCode = 214", "Build214 version code"),
]
for source, needle, label in checks:
    if needle not in source:
        raise SystemExit(f"Missing {label}: {needle}")

print("PASS: Build214 generated Kotlin imports and transcript/runtime anchors are present.")
print("PASS: no literal escaped-newline import corruption was found.")
print("PASS: applying ci/patch_build214.py a second time made no source or version changes.")
print("PASS: generated project version is NOUS 1.10.168 / Build214.")
