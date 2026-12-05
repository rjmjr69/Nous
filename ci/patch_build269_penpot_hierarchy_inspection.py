#!/usr/bin/env python3
"""Build269: install the isolated bounded Penpot hierarchy parser foundation."""
from pathlib import Path
import shutil
import sys

root = Path(sys.argv[1]).resolve()
repo = Path(__file__).resolve().parents[1]
gradle = root / "app/build.gradle.kts"
source = root / "app/src/main/java/com/aetherai/app/data/PenpotHierarchyTreePolicy.kt"
test = root / "app/src/test/java/com/aetherai/app/data/PenpotHierarchyTreePolicyTest.kt"
source_overlay = repo / "ci/overlays/build269/PenpotHierarchyTreePolicy.kt"
test_overlay = repo / "ci/overlays/build269/PenpotHierarchyTreePolicyTest.kt"
for path in (gradle, source_overlay, test_overlay):
    if not path.is_file():
        raise SystemExit("Build269 required file missing: " + str(path))

version = gradle.read_text()
if 'versionCode = 269' in version and 'versionName = "1.10.223"' in version:
    pass
elif 'versionCode = 268' in version and 'versionName = "1.10.222"' in version:
    version = version.replace('versionCode = 268', 'versionCode = 269', 1)
    version = version.replace('versionName = "1.10.222"', 'versionName = "1.10.223"', 1)
    gradle.write_text(version)
else:
    raise SystemExit("Build269 requires the Build268 version baseline.")

source.parent.mkdir(parents=True, exist_ok=True)
test.parent.mkdir(parents=True, exist_ok=True)
shutil.copyfile(source_overlay, source)
shutil.copyfile(test_overlay, test)
print("Build269 bounded Penpot hierarchy parser foundation applied.")
