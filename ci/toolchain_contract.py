"""Explicit allowlist for reviewed and isolated-trial Android build toolchains."""
from __future__ import annotations

import re

# The second profile is a deliberate compatibility trial. KGP 2.5.0's published
# fully-supported Gradle ceiling is 9.8.1; the 9.9.4 pairing must pass project CI.
ALLOWED_TOOLCHAIN_PROFILES = {
    ("9.1.1", "2.4.21", "9.3.1"): "mainline-reviewed",
    ("9.4.1", "2.5.0", "9.9.4"): "isolated-security-trial",
}

ALLOWED_DISTRIBUTION_SHA256 = {
    "9.3.1": "b266d5ff6b90eada6dc3b20cb090e3731302e553a27c5d3e4df1f0d76beaff06",
    "9.9.4": "b2e9488498a2495d12f499d55c9a16fc48b1961ef051d384e13276e333de9f9b",
}


def strip_kotlin_comments(source: str) -> str:
    """Remove Kotlin comments without interpreting delimiters inside strings or line comments."""
    output: list[str] = []
    index = 0
    block_depth = 0
    state = "code"

    while index < len(source):
        if state == "code":
            if source.startswith("//", index):
                state = "line"
                index += 2
            elif source.startswith("/*", index):
                state = "block"
                block_depth = 1
                index += 2
            elif source.startswith('"""', index):
                # Raw strings may contain arbitrary declarations/comments. Mask their
                # contents so they can never satisfy the active plugin allowlist regex.
                output.append("   ")
                state = "triple"
                index += 3
            elif source[index] == '"':
                output.append(source[index])
                state = "string"
                index += 1
            elif source[index] == "'":
                output.append(source[index])
                state = "char"
                index += 1
            else:
                output.append(source[index])
                index += 1
        elif state == "line":
            if source[index] == "\n":
                output.append("\n")
                state = "code"
            index += 1
        elif state == "block":
            if source.startswith("/*", index):
                block_depth += 1
                index += 2
            elif source.startswith("*/", index):
                block_depth -= 1
                index += 2
                if block_depth == 0:
                    state = "code"
            else:
                if source[index] == "\n":
                    output.append("\n")
                index += 1
        elif state in ("string", "char"):
            # Ordinary Kotlin strings cannot contain literal newlines. If a template
            # expression starts, mask the rest of this physical line as opaque syntax;
            # nested quotes/comment markers inside ${...} must not alter scanner state.
            if state == "string" and source.startswith("${", index):
                while index < len(source) and source[index] != "\n":
                    output.append(" ")
                    index += 1
                if index < len(source):
                    output.append("\n")
                    index += 1
                state = "code"
                continue
            char = source[index]
            output.append(char)
            index += 1
            if char == "\\" and index < len(source):
                output.append(source[index])
                index += 1
            elif (state == "string" and char == '"') or (state == "char" and char == "'"):
                state = "code"
        else:  # triple-quoted string; preserve line structure but mask all contents
            if source[index] == '"':
                # A content quote can immediately precede the three-quote delimiter.
                # Consume the complete contiguous run so no trailing quote reopens a
                # normal string and changes how following comments are interpreted.
                quote_end = index
                while quote_end < len(source) and source[quote_end] == '"':
                    quote_end += 1
                quote_count = quote_end - index
                output.append(" " * quote_count)
                index = quote_end
                if quote_count >= 3:
                    state = "code"
            else:
                output.append("\n" if source[index] == "\n" else " ")
                index += 1

    return "".join(output)


def _single_property(properties: str, key: str) -> str:
    """Return exactly one effective Gradle property; duplicates are ambiguous."""
    prefix = f"{key}="
    values = [line[len(prefix):] for line in properties.splitlines() if line.startswith(prefix)]
    if len(values) != 1:
        raise ValueError(f"Gradle wrapper must contain exactly one {key} property.")
    return values[0]


def extract_toolchain_versions(root_gradle: str, wrapper_properties: str) -> tuple[str, str, str]:
    # Inspect active Kotlin DSL declarations only. Reject string templates in this
    # tiny root plugin contract rather than guessing how Gradle evaluates them.
    if "${" in root_gradle:
        raise ValueError("Gradle plugin declarations must use literal versions, not string templates.")
    active_gradle = strip_kotlin_comments(root_gradle)
    agp_matches = re.findall(
        r'(?m)^\\s*id\\("com\\.android\\.application"\\) version "([^"]+)" apply false\\s*$',
        active_gradle,
    )
    kotlin_matches = re.findall(
        r'(?m)^\\s*id\\("org\\.jetbrains\\.kotlin\\.plugin\\.compose"\\) version "([^"]+)" apply false\\s*$',
        active_gradle,
    )
    if len(agp_matches) != 1 or len(kotlin_matches) != 1:
        raise ValueError("Root Gradle file must contain exactly one literal AGP and Kotlin Compose plugin declaration.")
    distribution_url = _single_property(wrapper_properties, "distributionUrl")
    checksum = _single_property(wrapper_properties, "distributionSha256Sum")
    url_match = re.fullmatch(
        r"https\\\\://services\\.gradle\\.org/distributions/gradle-([0-9][0-9A-Za-z.+-]*)-bin\\.zip",
        distribution_url,
    )
    if not url_match:
        raise ValueError("Gradle wrapper distributionUrl must be the exact approved HTTPS Gradle distribution URL.")
    if not re.fullmatch(r"[0-9a-fA-F]{64}", checksum):
        raise ValueError("Gradle wrapper must pin a 64-character distribution SHA-256.")
    return agp_matches[0], kotlin_matches[0], url_match.group(1)


# Reject a changed wrapper checksum even when the editable properties file remains syntactically valid.
def validate_toolchain(root_gradle: str, wrapper_properties: str) -> tuple[str, str, str]:
    versions = extract_toolchain_versions(root_gradle, wrapper_properties)
    checksum = re.search(r"^distributionSha256Sum=([0-9a-fA-F]{64})$", wrapper_properties, re.MULTILINE)
    expected_checksum = ALLOWED_DISTRIBUTION_SHA256.get(versions[2])
    if expected_checksum is None or checksum is None or checksum.group(1).lower() != expected_checksum:
        raise ValueError(
            f"Gradle {versions[2]} distribution SHA-256 does not match the independently reviewed official checksum."
        )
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
