#!/usr/bin/env python3
"""Fail-fast checks for the committed NOUS Android source tree."""
from pathlib import Path
import re
import sys
import xml.etree.ElementTree as ET

from chat_compose_contract import has_chat_content_invocation

root = Path(sys.argv[1]).resolve() if len(sys.argv) > 1 else Path("AetherAI").resolve()
required = [
    root / "settings.gradle.kts",
    root / "build.gradle.kts",
    root / "app/build.gradle.kts",
    root / "app/src/main/java/com/aetherai/app/MainActivity.kt",
    root / "app/src/main/java/com/aetherai/app/data/OpenRouterFreeQuotaManager.kt",
    root / "app/src/test/java/com/aetherai/app/data/OpenRouterFreeQuotaManagerTest.kt",
    root / "gradle/wrapper/gradle-wrapper.properties",
    root / "app/src/main/AndroidManifest.xml",
]
missing = [str(path) for path in required if not path.is_file()]
if missing:
    raise SystemExit("Committed source tree is incomplete:\n" + "\n".join(missing))

repo_root = root.parent
root_zips = sorted(path.name for path in repo_root.glob("NOUS-*.zip") if path.is_file())
if root_zips:
    raise SystemExit("Legacy root-level NOUS ZIP build inputs are forbidden: " + ", ".join(root_zips))

workflow_dir = repo_root / ".github" / "workflows"
legacy_patterns = (
    re.compile(r"NOUS-\*\.zip", re.IGNORECASE),
    re.compile(r"patch_build(?:\d+)?\.py", re.IGNORECASE),
    re.compile(r"unzip\s+[^\n]*NOUS-[^\n]*\.zip", re.IGNORECASE),
)
legacy_workflows = []
if workflow_dir.is_dir():
    workflow_paths = sorted(workflow_dir.glob("*.yml")) + sorted(workflow_dir.glob("*.yaml"))
    for workflow_path in workflow_paths:
        workflow_text = workflow_path.read_text(errors="replace")
        if any(pattern.search(workflow_text) for pattern in legacy_patterns):
            legacy_workflows.append(workflow_path.relative_to(repo_root).as_posix())
if legacy_workflows:
    raise SystemExit("Legacy ZIP/patcher workflow logic is forbidden: " + ", ".join(legacy_workflows))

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

manifest_root = ET.parse(root / "app/src/main/AndroidManifest.xml").getroot()
android_name = "{http://schemas.android.com/apk/res/android}name"
permission_tags = {"uses-permission", "uses-permission-sdk-23"}
declared_permissions = {
    element.get(android_name)
    for element in manifest_root.iter()
    if element.tag in permission_tags and element.get(android_name)
}
if "android.permission.READ_SMS" not in declared_permissions:
    raise SystemExit("READ_SMS must remain an explicit, owner-authorized capability.")
if {"android.permission.SEND_SMS", "android.permission.RECEIVE_SMS"} & declared_permissions:
    raise SystemExit("NOUS must not request direct SMS send/receive permissions; sending uses the system composer.")

for flavor in ('create("full")', 'create("lite")'):
    if flavor not in app_gradle:
        raise SystemExit(f"Required Full/Lite product flavor missing: {flavor}")

if (
    "fun ColumnScope.ChatTabContent()" not in activity
    or not has_chat_content_invocation(activity)
    or "modifier = Modifier.weight(1f).fillMaxWidth()" not in activity
):
    raise SystemExit("The current Chat Compose extraction must own a weighted Column inside a full-height Crossfade.")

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

print("Committed NOUS source tree verified; legacy root ZIP and patcher build path are absent.")
print(f"Application: {application_id.group(1)}")
print(f"Version: {version_name.group(1)} / Build {version_code.group(1)}")
print("Full/Lite flavors: present")
print("Compose ChatTabContent extraction and Crossfade height contract: present")
print("OpenRouter limit_source classification and regression tests: present")
print("Legacy root ZIP inputs and ZIP/patcher workflows: absent")
print("AGP 9.1.1 / Compose plugin 2.4.21 / Gradle 9.3.1: pinned")
