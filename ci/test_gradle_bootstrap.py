#!/usr/bin/env python3
"""Guard the repository's self-contained Gradle bootstrap security invariants."""
from pathlib import Path
import re

script = Path("AetherAI/gradlew").read_text(encoding="utf-8")
wrapper = Path("AetherAI/gradle/wrapper/gradle-wrapper.properties").read_text(encoding="utf-8")
official_checksums = {
    "9.3.1": "b266d5ff6b90eada6dc3b20cb090e3731302e553a27c5d3e4df1f0d76beaff06",
    "9.9.4": "b2e9488498a2495d12f499d55c9a16fc48b1961ef051d384e13276e333de9f9b",
}
version_match = re.search(r"^distributionUrl=https\\://services\.gradle\.org/distributions/gradle-([0-9][0-9A-Za-z.+-]*)-bin\.zip$", wrapper, re.MULTILINE)
checksum_match = re.search(r"^distributionSha256Sum=([0-9a-fA-F]{64})$", wrapper, re.MULTILINE)
if not version_match or not checksum_match:
    raise SystemExit("Gradle wrapper URL or independent checksum pin is missing/invalid.")
expected_checksum = official_checksums.get(version_match.group(1))
if expected_checksum is None or checksum_match.group(1).lower() != expected_checksum:
    raise SystemExit("Gradle wrapper distribution version/checksum is not in the independently reviewed official allowlist.")
required = {
    "unique temporary archive": 'mktemp "$DIST_DIR/gradle-${GRADLE_VER}-bin.zip.part.XXXXXX"',
    "portable Python download driver": 'python3 - "$DIST_URL" "$TMP_ZIP" <<\'PY\'',
    "overall download deadline": "deadline = time.monotonic() + 330.0",
    "bounded retries": "for attempt in range(3)",
    "curl connect timeout": '"--connect-timeout", "15"',
    "bounded curl transfer": '"--max-time", str(max(1, min(300, int(remaining))))',
    "bounded child process": "subprocess.run(command, check=True, timeout=remaining)",
    "urllib fallback isolated in child": "urllib_download = \"\"\"",
    "urllib child reads in chunks": "response.read(1048576)",
    "urllib child absolute deadline": "timeout=remaining,",
    "distribution checksum": ' "$TMP_ZIP")"',
    "atomic verified archive promotion": 'mv -f "$TMP_ZIP" "$ZIP_FILE"',
    "zip entry count limit": "len(members) > 10000",
    "zip expanded size limit": "sum(x.file_size for x in members) > 1024 * 1024 * 1024",
    "zip traversal rejection": '".." in name.parts',
    "zip symlink rejection": "stat.S_ISLNK(mode)",
}
if "timeout --signal=" in script:
    raise SystemExit("Gradle bootstrap must not require GNU timeout on supported macOS/BSD hosts.")

missing = [name for name, token in required.items() if token not in script]
if missing:
    raise SystemExit("Gradle bootstrap is missing security invariants: " + ", ".join(missing))

checksum_index = script.index('if [ "$ACTUAL_SHA" != "$EXPECTED_SHA" ]')
promotion_index = script.index('mv -f "$TMP_ZIP" "$ZIP_FILE"')
if checksum_index > promotion_index:
    raise SystemExit("Gradle archive is promoted before checksum verification.")

print("Gradle bootstrap portable deadline/retries, checksum, atomic promotion and extraction safety verified.")
