#!/usr/bin/env python3
"""Build261: bounded MCP OAuth metadata discovery and modern registration policy."""
from pathlib import Path
import shutil
import sys

root = Path(sys.argv[1]).resolve()
repo = Path(__file__).resolve().parents[1]
gradle = root / "app/build.gradle.kts"
main = root / "app/src/main/java/com/aetherai/app/data"
tests = root / "app/src/test/java/com/aetherai/app/data"
required = (gradle, main, tests)
for path in required:
    if not path.exists():
        raise SystemExit("Build261 required path missing: " + str(path))

g = gradle.read_text()
if 'versionCode = 261' in g and 'versionName = "1.10.215"' in g:
    print("Build261 already applied.")
    raise SystemExit(0)
if 'versionCode = 260' not in g or 'versionName = "1.10.214"' not in g:
    raise SystemExit("Build261 requires verified Build260 baseline (1.10.214 / 260).")

files = [
    (repo / "ci/overlays/build261/McpOAuthMetadataDiscovery.kt", main / "McpOAuthMetadataDiscovery.kt"),
    (repo / "ci/overlays/build261/McpOAuthMetadataDiscoveryTest.kt", tests / "McpOAuthMetadataDiscoveryTest.kt"),
    (repo / "ci/overlays/build259/McpOAuthCoordinatorPrimitives.kt", main / "McpOAuthCoordinatorPrimitives.kt"),
    (repo / "ci/overlays/build259/McpOAuthCoordinatorPrimitivesTest.kt", tests / "McpOAuthCoordinatorPrimitivesTest.kt"),
]
for source, target in files:
    if not source.is_file():
        raise SystemExit("Build261 reviewed overlay missing: " + str(source))
    shutil.copyfile(source, target)

g = g.replace("versionCode = 260", "versionCode = 261", 1)
g = g.replace('versionName = "1.10.214"', 'versionName = "1.10.215"', 1)
gradle.write_text(g)
print("Build261 bounded metadata discovery and CIMD-first registration policy applied.")
