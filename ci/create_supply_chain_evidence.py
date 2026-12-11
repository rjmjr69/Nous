#!/usr/bin/env python3
"""Create a metadata-only, checksum-verifiable NOUS Android build evidence package."""

from __future__ import annotations

import argparse
import hashlib
import json
import re
import shutil
from pathlib import Path
from typing import Any


def sha256_file(path: Path) -> str:
    digest = hashlib.sha256()
    with path.open("rb") as stream:
        for chunk in iter(lambda: stream.read(1024 * 1024), b""):
            digest.update(chunk)
    return digest.hexdigest()


def parse_build_metadata(app_build_file: Path, root_build_file: Path, wrapper_properties: Path) -> dict[str, Any]:
    app_text = app_build_file.read_text(encoding="utf-8")
    root_text = root_build_file.read_text(encoding="utf-8")
    wrapper_text = wrapper_properties.read_text(encoding="utf-8")

    code = re.search(r"versionCode\s*=\s*(\d+)", app_text)
    name = re.search(r'versionName\s*=\s*"([^"]+)"', app_text)
    agp = re.search(r'id\("com\.android\.application"\)\s+version\s+"([^"]+)"', root_text)
    kotlin = re.search(r'id\("org\.jetbrains\.kotlin\.plugin\.compose"\)\s+version\s+"([^"]+)"', root_text)
    gradle = re.search(r"distributionUrl=.*?/gradle-([^/]+?)-(?:bin|all)\.zip", wrapper_text)

    if not all((code, name, agp, kotlin, gradle)):
        raise ValueError("Could not read complete Android/Gradle build identity.")
    return {
        "versionCode": int(code.group(1)),
        "versionName": name.group(1),
        "androidGradlePlugin": agp.group(1),
        "kotlinComposePlugin": kotlin.group(1),
        "gradle": gradle.group(1),
        "javaRuntime": "Eclipse Temurin 21",
    }


def validate_cyclonedx(path: Path) -> dict[str, Any]:
    with path.open("r", encoding="utf-8") as stream:
        bom = json.load(stream)
    if bom.get("bomFormat") != "CycloneDX":
        raise ValueError("Dependency inventory is not a CycloneDX BOM.")
    if not isinstance(bom.get("specVersion"), str) or not bom["specVersion"]:
        raise ValueError("CycloneDX schema version is missing.")
    components = bom.get("components")
    if not isinstance(components, list) or not components:
        raise ValueError("CycloneDX BOM contains no resolved dependency components.")
    return {
        "format": "CycloneDX",
        "specVersion": bom["specVersion"],
        "serialNumber": bom.get("serialNumber"),
        "componentCount": len(components),
    }


def select_variant_apks(apk_root: Path) -> dict[str, Path]:
    candidates = [p for p in apk_root.rglob("*.apk") if "debug" in p.parts]
    selected: dict[str, Path] = {}
    for variant in ("full", "lite"):
        matches = [p for p in candidates if variant in p.parts]
        if len(matches) != 1:
            raise ValueError(f"Expected exactly one {variant} debug APK; found {len(matches)}.")
        selected[variant] = matches[0]
    if len(candidates) != 2:
        raise ValueError(f"Expected exactly two Full/Lite debug APKs; found {len(candidates)}.")
    return selected


def release_attestation_policy() -> dict[str, str]:
    return {
        "status": "DEFERRED_UNTIL_RELEASE",
        "reason": (
            "Only signed production release artifacts should receive GitHub artifact attestations; "
            "frequent automated debug/test builds remain unattested."
        ),
    }


def file_record(path: Path, display_path: str) -> dict[str, Any]:
    return {
        "path": display_path,
        "sizeBytes": path.stat().st_size,
        "sha256": sha256_file(path),
    }


def create_evidence(
    *,
    app_build_file: Path,
    root_build_file: Path,
    wrapper_properties: Path,
    sbom_path: Path,
    apk_root: Path,
    source_archive: Path,
    repository: str,
    branch: str,
    commit: str,
    run_id: str,
    run_number: str,
    event: str,
    output: Path,
) -> dict[str, Any]:
    if not source_archive.is_file():
        raise ValueError("Committed source archive is missing.")
    if not re.fullmatch(r"[0-9a-f]{40}", commit):
        raise ValueError("Source commit must be a full lowercase Git SHA-1.")

    build = parse_build_metadata(app_build_file, root_build_file, wrapper_properties)
    sbom_info = validate_cyclonedx(sbom_path)
    apks = select_variant_apks(apk_root)

    output.mkdir(parents=True, exist_ok=True)
    apk_output = output / "apks"
    apk_output.mkdir(parents=True, exist_ok=True)
    copied_apks: dict[str, Path] = {}
    for variant, source in apks.items():
        destination = apk_output / f"nous-{variant}-debug.apk"
        shutil.copy2(source, destination)
        copied_apks[variant] = destination

    sbom_output = output / "cyclonedx-bom.json"
    shutil.copy2(sbom_path, sbom_output)

    artifacts = [
        file_record(copied_apks["full"], "apks/nous-full-debug.apk"),
        file_record(copied_apks["lite"], "apks/nous-lite-debug.apk"),
    ]
    evidence = {
        "schemaVersion": 1,
        "product": "NOUS",
        "artifactClass": "DEBUG_TEST_ONLY",
        "repository": repository,
        "branch": branch,
        "sourceCommit": commit,
        "workflow": {
            "path": ".github/workflows/build.yml",
            "event": event,
            "runId": run_id,
            "runNumber": run_number,
        },
        "build": build,
        "sbom": {
            **sbom_info,
            **file_record(sbom_output, "cyclonedx-bom.json"),
        },
        "artifacts": artifacts,
        "sourceArchive": {
            "fileName": source_archive.name,
            "sizeBytes": source_archive.stat().st_size,
            "sha256": sha256_file(source_archive),
        },
        "signing": {
            "releaseSigned": False,
            "note": "Full/Lite debug test APKs only; no production signing or release authorization.",
        },
        "attestationPolicy": release_attestation_policy(),
    }
    evidence_path = output / "build-evidence.json"
    evidence_path.write_text(json.dumps(evidence, indent=2, sort_keys=True) + "\n", encoding="utf-8")

    checksummed = [sbom_output, copied_apks["full"], copied_apks["lite"], evidence_path]
    sums = "".join(f"{sha256_file(p)}  {p.relative_to(output).as_posix()}\n" for p in sorted(checksummed))
    (output / "SHA256SUMS").write_text(sums, encoding="utf-8")
    return evidence


def main() -> None:
    parser = argparse.ArgumentParser(description=__doc__)
    for name in (
        "app-build-file", "root-build-file", "wrapper-properties", "sbom",
        "apk-root", "source-archive", "repository", "branch", "commit",
        "run-id", "run-number", "event", "output",
    ):
        parser.add_argument(f"--{name}", required=True)
    args = parser.parse_args()
    evidence = create_evidence(
        app_build_file=Path(args.app_build_file),
        root_build_file=Path(args.root_build_file),
        wrapper_properties=Path(args.wrapper_properties),
        sbom_path=Path(args.sbom),
        apk_root=Path(args.apk_root),
        source_archive=Path(args.source_archive),
        repository=args.repository,
        branch=args.branch,
        commit=args.commit,
        run_id=args.run_id,
        run_number=args.run_number,
        event=args.event,
        output=Path(args.output),
    )
    print(
        f"Supply-chain evidence created: Build {evidence['build']['versionCode']}, "
        f"{evidence['sbom']['componentCount']} CycloneDX components, "
        f"{len(evidence['artifacts'])} debug APKs."
    )


if __name__ == "__main__":
    main()
