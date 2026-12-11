#!/usr/bin/env python3
"""Standard-library tests for NOUS supply-chain evidence generation."""

import json
import tempfile
import unittest
from pathlib import Path

from create_supply_chain_evidence import (
    parse_build_metadata,
    select_variant_apks,
    sha256_file,
    release_attestation_policy,
    validate_cyclonedx,
)


class SupplyChainEvidenceTests(unittest.TestCase):
    def test_build_metadata_captures_version_and_toolchain_pins(self):
        with tempfile.TemporaryDirectory() as directory:
            root = Path(directory)
            app = root / "app.gradle.kts"
            project = root / "build.gradle.kts"
            wrapper = root / "gradle-wrapper.properties"
            app.write_text('versionCode = 332\nversionName = "1.10.319"\n', encoding="utf-8")
            project.write_text(
                'id("com.android.application") version "9.1.1"\n'
                'id("org.jetbrains.kotlin.plugin.compose") version "2.4.21"\n',
                encoding="utf-8",
            )
            wrapper.write_text(
                "distributionUrl=https\\://services.gradle.org/distributions/gradle-9.3.1-bin.zip\n",
                encoding="utf-8",
            )
            metadata = parse_build_metadata(app, project, wrapper)
            self.assertEqual(332, metadata["versionCode"])
            self.assertEqual("1.10.319", metadata["versionName"])
            self.assertEqual("9.1.1", metadata["androidGradlePlugin"])
            self.assertEqual("2.4.21", metadata["kotlinComposePlugin"])
            self.assertEqual("9.3.1", metadata["gradle"])

    def test_cyclonedx_validation_requires_nonempty_component_inventory(self):
        with tempfile.TemporaryDirectory() as directory:
            bom = Path(directory) / "bom.json"
            bom.write_text(json.dumps({
                "bomFormat": "CycloneDX",
                "specVersion": "1.6",
                "serialNumber": "urn:uuid:test",
                "components": [{"type": "library", "name": "example", "version": "1.0"}],
            }), encoding="utf-8")
            self.assertEqual(1, validate_cyclonedx(bom)["componentCount"])
            bom.write_text(json.dumps({
                "bomFormat": "CycloneDX",
                "specVersion": "1.6",
                "components": [],
            }), encoding="utf-8")
            with self.assertRaisesRegex(ValueError, "no resolved dependency components"):
                validate_cyclonedx(bom)

    def test_apk_selection_requires_exactly_one_full_and_lite_debug_artifact(self):
        with tempfile.TemporaryDirectory() as directory:
            root = Path(directory)
            for variant in ("full", "lite"):
                path = root / variant / "debug" / f"app-{variant}-debug.apk"
                path.parent.mkdir(parents=True)
                path.write_bytes(variant.encode("ascii"))
            selected = select_variant_apks(root)
            self.assertEqual({"full", "lite"}, set(selected))
            extra = root / "full" / "debug" / "duplicate.apk"
            extra.write_bytes(b"duplicate")
            with self.assertRaisesRegex(ValueError, "Expected exactly one full"):
                select_variant_apks(root)

    def test_debug_artifact_attestation_is_deferred_until_release(self):
        policy = release_attestation_policy()
        self.assertEqual("DEFERRED_UNTIL_RELEASE", policy["status"])
        self.assertIn("signed production release artifacts", policy["reason"])

    def test_sha256_file_is_stable(self):
        with tempfile.TemporaryDirectory() as directory:
            path = Path(directory) / "artifact.bin"
            path.write_bytes(b"NOUS")
            self.assertEqual(
                "99c9bba2bb221e8584cbc29622bf9ea0",
                sha256_file(path)[:32],
            )


if __name__ == "__main__":
    unittest.main()
