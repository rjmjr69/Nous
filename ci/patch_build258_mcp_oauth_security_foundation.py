#!/usr/bin/env python3
"""Build258: add MCP OAuth discovery and PKCE security primitives."""
from pathlib import Path
import shutil
import sys

root = Path(sys.argv[1]).resolve()
repo = Path(__file__).resolve().parents[1]  # patcher lives in <repo>/ci/
gradle = root / "app/build.gradle.kts"
main = root / "app/src/main/java/com/aetherai/app/data"
tests = root / "app/src/test/java/com/aetherai/app/data"
for path in (gradle, main, tests):
    if not path.exists():
        raise SystemExit("Build258 required path missing: " + str(path))

g = gradle.read_text()
if 'versionCode = 258' in g and 'versionName = "1.10.212"' in g:
    print("Build258 already applied.")
    raise SystemExit(0)
if 'versionCode = 257' not in g or 'versionName = "1.10.211"' not in g:
    raise SystemExit("Build258 requires Build257 baseline (1.10.211 / 257).")

source = repo / "ci/overlays/build258/McpOAuthSecurity.kt"
test = repo / "ci/overlays/build258/McpOAuthSecurityTest.kt"
if not source.is_file() or not test.is_file():
    raise SystemExit("Build258 reviewed overlay files missing.")
shutil.copyfile(source, main / "McpOAuthSecurity.kt")
shutil.copyfile(test, tests / "McpOAuthSecurityTest.kt")
g = g.replace("versionCode = 257", "versionCode = 258", 1)
g = g.replace('versionName = "1.10.211"', 'versionName = "1.10.212"', 1)
gradle.write_text(g)
print("Build258 OAuth discovery/PKCE primitives applied; no token persistence or browser launch enabled.")
