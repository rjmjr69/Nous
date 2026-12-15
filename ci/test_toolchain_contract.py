#!/usr/bin/env python3
"""Regression tests for the exact Android toolchain allowlist."""
import unittest

from toolchain_contract import validate_toolchain

OFFICIAL_CHECKSUMS = {
    "9.3.1": "b266d5ff6b90eada6dc3b20cb090e3731302e553a27c5d3e4df1f0d76beaff06",
    "9.9.4": "b2e9488498a2495d12f499d55c9a16fc48b1961ef051d384e13276e333de9f9b",
}


def root_gradle(agp: str, kotlin: str) -> str:
    return (
        f'id("com.android.application") version "{agp}" apply false\n'
        f'id("org.jetbrains.kotlin.plugin.compose") version "{kotlin}" apply false\n'
    )


def wrapper(gradle: str, checksum: str | None = None) -> str:
    checksum = OFFICIAL_CHECKSUMS[gradle] if checksum is None else checksum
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
            '// id("org.jetbrains.kotlin.plugin.compose") version "2.5.0" apply false\n'
            + root_gradle("9.4.1", "2.4.21")
        )
        with self.assertRaisesRegex(ValueError, "not an explicitly reviewed profile"):
            validate_toolchain(gradle, wrapper("9.9.4"))

    def test_block_delimiters_inside_line_comments_do_not_hide_active_plugins(self):
        gradle = (
            "// Mention /*\n"
            + root_gradle("9.4.1", "2.5.0")
            + "// Mention */\n"
        )
        self.assertEqual(
            ("9.4.1", "2.5.0", "9.9.4"),
            validate_toolchain(gradle, wrapper("9.9.4")),
        )

    def test_nested_block_comments_and_comment_markers_in_strings_are_safe(self):
        gradle = (
            'val marker = "/* not a comment */ // still a string"\n'
            + 'val rawMarker = """/* raw comment markers */"""\n'
            + "/* outer /* nested */ end */\n"
            + root_gradle("9.4.1", "2.5.0")
        )
        self.assertEqual(
            ("9.4.1", "2.5.0", "9.9.4"),
            validate_toolchain(gradle, wrapper("9.9.4")),
        )

    def test_nested_string_template_literals_do_not_open_comments(self):
        for inner_literal in ('"ok"', '"/*"'):
            with self.subTest(inner_literal=inner_literal):
                gradle = (
                    'buildscript { val marker = "${' + inner_literal + '}" }\n'
                    + root_gradle("9.4.1", "2.4.21")
                )
                with self.assertRaisesRegex(ValueError, "literal versions|not an explicitly reviewed profile"):
                    validate_toolchain(gradle, wrapper("9.9.4"))

    def test_raw_string_content_cannot_supply_active_plugin_declarations(self):
        gradle = (
            'buildscript { val marker = """\n'
            '/* id("org.jetbrains.kotlin.plugin.compose") version "2.5.0" apply false */\n'
            '""" }\n'
            + root_gradle("9.4.1", "2.4.21")
        )
        with self.assertRaisesRegex(ValueError, "not an explicitly reviewed profile"):
            validate_toolchain(gradle, wrapper("9.9.4"))

    def test_raw_string_content_quote_before_delimiter_does_not_reopen_string(self):
        gradle = (
            'buildscript { val marker = """say "hi"""" }\n'
            '/* id("org.jetbrains.kotlin.plugin.compose") version "2.5.0" apply false */\n'
            + root_gradle("9.4.1", "2.4.21")
        )
        with self.assertRaisesRegex(ValueError, "not an explicitly reviewed profile"):
            validate_toolchain(gradle, wrapper("9.9.4"))

    def test_unreviewed_mixed_profile_is_rejected(self):
        with self.assertRaisesRegex(ValueError, "not an explicitly reviewed profile"):
            validate_toolchain(root_gradle("9.4.1", "2.4.21"), wrapper("9.9.4"))

    def test_wrong_but_well_formed_distribution_checksum_is_rejected(self):
        with self.assertRaisesRegex(ValueError, "independently reviewed official checksum"):
            validate_toolchain(root_gradle("9.4.1", "2.5.0"), wrapper("9.9.4", "a" * 64))

    def test_missing_distribution_checksum_is_rejected(self):
        with self.assertRaisesRegex(ValueError, "64-character distribution SHA-256"):
            validate_toolchain(root_gradle("9.4.1", "2.5.0"), wrapper("9.9.4", ""))

    def test_duplicate_distribution_url_is_rejected(self):
        properties = wrapper("9.9.4") + wrapper("9.3.1").splitlines()[0] + "\n"
        with self.assertRaisesRegex(ValueError, "exactly one distributionUrl"):
            validate_toolchain(root_gradle("9.4.1", "2.5.0"), properties)

    def test_duplicate_checksum_is_rejected(self):
        properties = wrapper("9.9.4") + "distributionSha256Sum=" + OFFICIAL_CHECKSUMS["9.3.1"] + "\n"
        with self.assertRaisesRegex(ValueError, "exactly one distributionSha256Sum"):
            validate_toolchain(root_gradle("9.4.1", "2.5.0"), properties)

    def test_invalid_first_url_cannot_be_masked_by_later_valid_url(self):
        properties = "distributionUrl=https\\://example.invalid/gradle-9.9.4-bin.zip\n" + wrapper("9.9.4")
        with self.assertRaisesRegex(ValueError, "exact approved HTTPS Gradle distribution URL"):
            validate_toolchain(root_gradle("9.4.1", "2.5.0"), properties)


if __name__ == "__main__":
    unittest.main()
