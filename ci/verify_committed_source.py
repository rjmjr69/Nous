#!/usr/bin/env python3
"""Fail-fast checks for the committed NOUS Android source tree."""
from pathlib import Path
import re
import sys

root = Path(sys.argv[1]).resolve() if len(sys.argv) > 1 else Path("AetherAI").resolve()
repo_root = root.parent
legacy_root_zips = sorted(repo_root.glob("NOUS-*.zip"))
if legacy_root_zips:
    raise SystemExit(
        "Legacy root-level NOUS ZIPs must stay out of the source-of-truth branch: "
        + ", ".join(path.name for path in legacy_root_zips)
    )
workflow_path = repo_root / ".github/workflows/build.yml"
if workflow_path.is_file():
    workflow_text = workflow_path.read_text()
    if "unzip " in workflow_text or "ci/patch_build" in workflow_text:
        raise SystemExit("Direct-source workflow must not unzip legacy snapshots or run historical patchers.")
required = [
    root / "settings.gradle.kts",
    root / "build.gradle.kts",
    root / "app/build.gradle.kts",
    root / "app/src/main/java/com/aetherai/app/MainActivity.kt",
    root / "app/src/main/java/com/aetherai/app/data/OpenRouterFreeQuotaManager.kt",
    root / "app/src/test/java/com/aetherai/app/data/OpenRouterFreeQuotaManagerTest.kt",
    root / "gradle/wrapper/gradle-wrapper.properties",
]
missing = [str(path) for path in required if not path.is_file()]
if missing:
    raise SystemExit("Committed source tree is incomplete:\n" + "\n".join(missing))

app_gradle = (root / "app/build.gradle.kts").read_text()
root_gradle = (root / "build.gradle.kts").read_text()
wrapper = (root / "gradle/wrapper/gradle-wrapper.properties").read_text()
activity = (root / "app/src/main/java/com/aetherai/app/MainActivity.kt").read_text()
manager = (root / "app/src/main/java/com/aetherai/app/data/OpenRouterFreeQuotaManager.kt").read_text()
tests = (root / "app/src/test/java/com/aetherai/app/data/OpenRouterFreeQuotaManagerTest.kt").read_text()

version_code = re.search(r"versionCode\s*=\s*(\d+)", app_gradle)
version_name = re.search(r'versionName\s*=\s*"([^"]+)"', app_gradle)
application_id = re.search(r'applicationId\s*=\s*"([^"]+)"', app_gradle)
if not version_code or not version_name or not application_id:
    raise SystemExit("Could not establish Android application identity from app/build.gradle.kts.")
if application_id.group(1) != "com.aetherai.app":
    raise SystemExit("Unexpected applicationId; refusing source migration.")

for flavor in ('create("full")', 'create("lite")'):
    if flavor not in app_gradle:
        raise SystemExit(f"Required Full/Lite product flavor missing: {flavor}")

if "fun ColumnScope.ChatTabContent()" not in activity or '"Chat" -> ChatTabContent()' not in activity:
    raise SystemExit("The Build178 Compose method-size extraction is not present in committed MainActivity.kt.")

for marker in (
    "openrouter_free_tier_per_minute",
    "openrouter_free_tier_daily",
    "openrouter_in_flight_budget",
    "openrouter_key_limit",
    "openrouter_credits",
    "upstream_provider_shared_pool",
    "limit_source",
):
    if marker not in manager:
        raise SystemExit(f"OpenRouter quota-source handling missing: {marker}")

for marker in ("explicitLimitSourceOverridesLegacyProviderCode", "unknownLimitSourceUsesLegacyProviderCodeFallback"):
    if marker not in tests:
        raise SystemExit(f"OpenRouter limit_source regression coverage missing: {marker}")

if 'id("com.android.application") version "9.1.1" apply false' not in root_gradle:
    raise SystemExit("Android Gradle Plugin version is not the reviewed 9.1.1 baseline.")
if 'id("org.jetbrains.kotlin.plugin.compose") version "2.4.21" apply false' not in root_gradle:
    raise SystemExit("Kotlin Compose plugin version is not the reviewed 2.4.21 baseline.")
if "gradle-9.3.1-bin.zip" not in wrapper:
    raise SystemExit("Gradle wrapper is not pinned to 9.3.1.")

print("Committed NOUS source tree verified.")
print(f"Application: {application_id.group(1)}")
print(f"Version: {version_name.group(1)} / Build {version_code.group(1)}")
print("Full/Lite flavors: present")
print("Compose ChatTabContent extraction: present")
print("OpenRouter limit_source classification and regression tests: present")
print("AGP 9.1.1 / Compose plugin 2.4.21 / Gradle 9.3.1: pinned")
