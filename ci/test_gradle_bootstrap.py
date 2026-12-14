#!/usr/bin/env python3
"""Guard the repository's self-contained Gradle bootstrap security invariants."""
from pathlib import Path

script = Path("AetherAI/gradlew").read_text(encoding="utf-8")
required = {
    "unique temporary archive": 'mktemp "$DIST_DIR/gradle-${GRADLE_VER}-bin.zip.part.XXXXXX"',
    "curl connect timeout": "--connect-timeout 15",
    "curl total timeout": "--max-time 300",
    "bounded wget fallback": "timeout --signal=TERM --kill-after=5s 300s wget",
    "bounded Python fallback": "timeout --signal=TERM --kill-after=5s 300s python3",
    "distribution checksum": ' "$TMP_ZIP")"',
    "atomic verified archive promotion": 'mv -f "$TMP_ZIP" "$ZIP_FILE"',
    "zip entry count limit": "len(members) > 10000",
    "zip expanded size limit": "sum(x.file_size for x in members) > 1024 * 1024 * 1024",
    "zip traversal rejection": '".." in name.parts',
    "zip symlink rejection": "stat.S_ISLNK(mode)",
}
missing = [name for name, token in required.items() if token not in script]
if missing:
    raise SystemExit("Gradle bootstrap is missing security invariants: " + ", ".join(missing))

checksum_index = script.index('if [ "$ACTUAL_SHA" != "$EXPECTED_SHA" ]')
promotion_index = script.index('mv -f "$TMP_ZIP" "$ZIP_FILE"')
if checksum_index > promotion_index:
    raise SystemExit("Gradle archive is promoted before checksum verification.")

print("Gradle bootstrap timeout, checksum, atomic promotion and extraction safety verified.")
