#!/usr/bin/env python3
"""Build268: align Penpot read-only inspection with the current documented Plugin API."""
from pathlib import Path
import shutil
import sys

root = Path(sys.argv[1]).resolve()
repo = Path(__file__).resolve().parents[1]
gradle = root / "app/build.gradle.kts"
policy = root / "app/src/main/java/com/aetherai/app/data/PenpotReadOnlyInspectionPolicy.kt"
test = root / "app/src/test/java/com/aetherai/app/data/PenpotReadOnlyInspectionPolicyTest.kt"
policy_overlay = repo / "ci/overlays/build268/PenpotReadOnlyInspectionPolicy.kt"
test_overlay = repo / "ci/overlays/build268/PenpotReadOnlyInspectionPolicyTest.kt"

for path in (gradle, policy_overlay, test_overlay):
    if not path.is_file():
        raise SystemExit("Build268 required file missing: " + str(path))

version = gradle.read_text()
if 'versionCode = 268' in version and 'versionName = "1.10.222"' in version:
    pass
elif 'versionCode = 267' in version and 'versionName = "1.10.221"' in version:
    version = version.replace('versionCode = 267', 'versionCode = 268', 1)
    version = version.replace('versionName = "1.10.221"', 'versionName = "1.10.222"', 1)
    gradle.write_text(version)
else:
    raise SystemExit("Build268 requires the verified Build267 version baseline.")

shutil.copyfile(policy_overlay, policy)
shutil.copyfile(test_overlay, test)
print("Build268 Penpot Plugin API compatibility and read-only bounds applied.")
