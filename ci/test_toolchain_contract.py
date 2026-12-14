#!/usr/bin/env python3
"""Regression tests for the exact Android toolchain allowlist."""
import unittest

from toolchain_contract import validate_toolchain


def root_gradle(agp: str, kotlin: str) -> str:
    return (
        f'id("com.android.application") version "{agp}" apply false\n'
        f'id("org.jetbrains.kotlin.plugin.compose") version "{kotlin}" apply false\n'
    )


def wrapper(gradle: str, checksum: str = "a" * 64) -> str:
    return (
        f"distributionUrl=https\\://services.gradle.org/distributions/gradle-{gradle}-bin.zip\n"
        f"distributionSha256Sum={checksum}\n"
    )


class ToolchainContractTest(unittest.TestCase):
    def test_mainline_profile_remains_allowed(self):
        self.assertEqual(
            ("9.1.1", "2.4.21", "9.3.1"),
            validate_toolchain(root_gradle("9.1.1", "2.4.21"), wrapper("9.3.1")),
        )

    def test_isolated_security_trial_profile_is_allowed(self):
        self.assertEqual(
            ("9.4.1", "2.5.0", "9.9.4"),
            validate_toolchain(root_gradle("9.4.1", "2.5.0"), wrapper("9.9.4")),
        )

    def test_commented_allowed_version_cannot_mask_active_mixed_profile(self):
        gradle = (
            '// id("org.jetbrains.kotlin.plugin.compose") version "2.5.0" apply false\\n'
            + root_gradle("9.4.1", "2.4.21")
        )
        with self.assertRaisesRegex(ValueError, "not an explicitly reviewed profile"):
            validate_toolchain(gradle, wrapper("9.9.4"))

    def test_unreviewed_mixed_profile_is_rejected(self):
        with self.assertRaisesRegex(ValueError, "not an explicitly reviewed profile"):
            validate_toolchain(root_gradle("9.4.1", "2.4.21"), wrapper("9.9.4"))

    def test_missing_distribution_checksum_is_rejected(self):
        with self.assertRaisesRegex(ValueError, "64-character distribution SHA-256"):
            validate_toolchain(root_gradle("9.4.1", "2.5.0"), wrapper("9.9.4", ""))


if __name__ == "__main__":
    unittest.main()
