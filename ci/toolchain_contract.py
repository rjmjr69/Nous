"""Explicit allowlist for reviewed and isolated-trial Android build toolchains."""
from __future__ import annotations

import re

# The second profile is a deliberate compatibility trial. KGP 2.5.0's published
# fully-supported Gradle ceiling is 9.8.1; the 9.9.4 pairing must pass project CI.
ALLOWED_TOOLCHAIN_PROFILES = {
    ("9.1.1", "2.4.21", "9.3.1"): "mainline-reviewed",
    ("9.4.1", "2.5.0", "9.9.4"): "isolated-security-trial",
}


def extract_toolchain_versions(root_gradle: str, wrapper_properties: str) -> tuple[str, str, str]:
    # Inspect active Kotlin DSL lines only. A commented example must never authorize a
    # different active plugin version in the reviewed toolchain allowlist.
    active_gradle = re.sub(r"/\\*.*?\\*/", "", root_gradle, flags=re.DOTALL)
    active_gradle = re.sub(r"(?m)^\\s*//.*$", "", active_gradle)
    agp = re.search(r'(?m)^\\s*id\("com\\.android\\.application"\) version "([^"]+)" apply false', active_gradle)
    kotlin = re.search(r'(?m)^\\s*id\("org\\.jetbrains\\.kotlin\\.plugin\\.compose"\) version "([^"]+)" apply false', active_gradle)
    gradle = re.search(r"^distributionUrl=.*?/gradle-([0-9][0-9A-Za-z.+-]*)-bin\.zip$", wrapper_properties, re.MULTILINE)
    checksum = re.search(r"^distributionSha256Sum=([0-9a-fA-F]{64})$", wrapper_properties, re.MULTILINE)
    if not agp or not kotlin or not gradle:
        raise ValueError("Could not establish exact AGP, Kotlin Compose plugin and Gradle wrapper versions.")
    if not checksum:
        raise ValueError("Gradle wrapper must pin a 64-character distribution SHA-256.")
    return agp.group(1), kotlin.group(1), gradle.group(1)


def validate_toolchain(root_gradle: str, wrapper_properties: str) -> tuple[str, str, str]:
    versions = extract_toolchain_versions(root_gradle, wrapper_properties)
    if versions not in ALLOWED_TOOLCHAIN_PROFILES:
        allowed = ", ".join(
            f"AGP {agp} / Kotlin Compose {kotlin} / Gradle {gradle}"
            for agp, kotlin, gradle in sorted(ALLOWED_TOOLCHAIN_PROFILES)
        )
        raise ValueError(
            "Android build toolchain is not an explicitly reviewed profile: "
            f"AGP {versions[0]} / Kotlin Compose {versions[1]} / Gradle {versions[2]}. "
            f"Allowed profiles: {allowed}."
        )
    return versions
