#!/usr/bin/env python3
"""Build260: add bounded, owner-selected Penpot MCP session lifecycle state."""
from pathlib import Path
import shutil
import sys

root = Path(sys.argv[1]).resolve()
repo = Path(__file__).resolve().parents[1]
gradle = root / "app/build.gradle.kts"
main = root / "app/src/main/java/com/aetherai/app/data"
tests = root / "app/src/test/java/com/aetherai/app/data"
for path in (gradle, main, tests):
    if not path.exists():
        raise SystemExit("Build260 required path missing: " + str(path))
g = gradle.read_text()
if 'versionCode = 260' in g and 'versionName = "1.10.214"' in g:
    print("Build260 already applied.")
    raise SystemExit(0)
if 'versionCode = 259' not in g or 'versionName = "1.10.213"' not in g:
    raise SystemExit("Build260 requires verified Build259 baseline (1.10.213 / 259).")
source = repo / "ci/overlays/build260/PenpotSessionRegistry.kt"
test = repo / "ci/overlays/build260/PenpotSessionRegistryTest.kt"
if not source.is_file() or not test.is_file():
    raise SystemExit("Build260 reviewed overlay files missing.")
shutil.copyfile(source, main / "PenpotSessionRegistry.kt")
shutil.copyfile(test, tests / "PenpotSessionRegistryTest.kt")
g = g.replace("versionCode = 259", "versionCode = 260", 1)
g = g.replace('versionName = "1.10.213"', 'versionName = "1.10.214"', 1)
gradle.write_text(g)
print("Build260 bounded Penpot session inventory and explicit selection policy applied.")
