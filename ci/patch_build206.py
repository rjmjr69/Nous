#!/usr/bin/env python3
"""Stage the first Build206 capability catalog into the Android project."""
from pathlib import Path
import re
import shutil
import sys

project = Path(sys.argv[1]).resolve()
repo_root = Path(__file__).resolve().parents[1]
source_dir = repo_root / "ci" / "build206"
main_source = source_dir / "CapabilityManager.kt"
test_source = source_dir / "CapabilityGapAnalyzerTest.kt"
if not project.is_dir() or not main_source.is_file() or not test_source.is_file():
    raise SystemExit("Build206 source inputs or Android project directory are missing.")

main_target = project / "app/src/main/java/com/aetherai/app/agent/CapabilityManager.kt"
test_target = project / "app/src/test/java/com/aetherai/app/agent/CapabilityGapAnalyzerTest.kt"
for source, target in ((main_source, main_target), (test_source, test_target)):
    target.parent.mkdir(parents=True, exist_ok=True)
    content = source.read_text()
    if target.exists() and target.read_text() != content:
        raise SystemExit(f"Refusing to overwrite different existing source: {target}")
    target.write_text(content)

gradle_candidates = []
for path in project.rglob("build.gradle*"):
    if path.is_file() and "versionCode" in path.read_text(errors="ignore"):
        gradle_candidates.append(path)
if len(gradle_candidates) != 1:
    raise SystemExit(f"Expected one app Gradle file with versionCode; found {len(gradle_candidates)}.")

gradle = gradle_candidates[0]
text = gradle.read_text()
code_pattern = re.compile(r"(versionCode\\s*=?\\s*)205\\b")
name_pattern = re.compile(r'(versionName\\s*=?\\s*)"1\\.10\\.159"')
if code_pattern.search(text):
    text = code_pattern.sub(r"\\g<1>206", text, count=1)
elif not re.search(r"versionCode\\s*=?\\s*206\\b", text):
    raise SystemExit("Unexpected versionCode; refusing to guess.")
if name_pattern.search(text):
    text = name_pattern.sub(r'\\g<1>"1.10.160"', text, count=1)
elif '"1.10.160"' not in text:
    raise SystemExit("Unexpected versionName; refusing to guess.")
gradle.write_text(text)
print(f"Staged Build206 capability manager and tests. Version file: {gradle}")
