#!/usr/bin/env python3
"""Use an alternate Maven Central mirror for Robolectric's runtime Android SDK downloads."""
from pathlib import Path
import sys

root = Path(sys.argv[1]).resolve()
gradle = root / "app/build.gradle.kts"
if not gradle.is_file():
    raise SystemExit("Build231 app Gradle file is missing.")
source = gradle.read_text()
old = '''        unitTests.all {
            it.systemProperty("robolectric.dependency.repo.url", "https://repo.maven.apache.org/maven2")
        }'''
new = '''        unitTests.all {
            // Robolectric downloads the instrumented Android SDK jar at test runtime.
            // Use Google's Maven Central mirror to avoid central's observed HTTP 429s in CI.
            it.systemProperty("robolectric.dependency.repo.url", "https://maven-central.storage-download.googleapis.com/maven2/")
            it.systemProperty("robolectric.dependency.repo.id", "google-maven-central")
        }'''
if "https://maven-central.storage-download.googleapis.com/maven2/" in source and "google-maven-central" in source:
    print("Robolectric GCS mirror is already configured.")
    raise SystemExit(0)
if source.count(old) != 1:
    raise SystemExit("Expected exactly one original Robolectric Maven Central runtime URL; refusing an ambiguous edit.")
gradle.write_text(source.replace(old, new, 1))
updated = gradle.read_text()
if "https://maven-central.storage-download.googleapis.com/maven2/" not in updated or "google-maven-central" not in updated:
    raise SystemExit("Robolectric mirror update did not verify.")
print("Robolectric runtime repository set to Google's Maven Central mirror.")
