#!/usr/bin/env python3
"""Build259: add bounded MCP OAuth challenge, issuer and registration primitives."""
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
        raise SystemExit("Build259 required path missing: " + str(path))
g = gradle.read_text()
if 'versionCode = 259' in g and 'versionName = "1.10.213"' in g:
    print("Build259 already applied.")
    raise SystemExit(0)
if 'versionCode = 258' not in g or 'versionName = "1.10.212"' not in g:
    raise SystemExit("Build259 requires verified Build258 baseline (1.10.212 / 258).")
source = repo / "ci/overlays/build259/McpOAuthCoordinatorPrimitives.kt"
test = repo / "ci/overlays/build259/McpOAuthCoordinatorPrimitivesTest.kt"
if not source.is_file() or not test.is_file():
    raise SystemExit("Build259 reviewed overlay files missing.")
shutil.copyfile(source, main / "McpOAuthCoordinatorPrimitives.kt")
shutil.copyfile(test, tests / "McpOAuthCoordinatorPrimitivesTest.kt")
g = g.replace("versionCode = 258", "versionCode = 259", 1)
g = g.replace('versionName = "1.10.212"', 'versionName = "1.10.213"', 1)
gradle.write_text(g)
print("Build259 bounded OAuth challenge parsing, RFC9207 issuer validation and registration selection applied.")
