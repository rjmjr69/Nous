#!/usr/bin/env python3
"""Unit tests for the APK size audit, using only the Python standard library."""
from __future__ import annotations

import tempfile
import unittest
import zipfile
from pathlib import Path

from analyze_apk_size import analyze_apk, category


class ApkSizeAuditTest(unittest.TestCase):
    def test_categories_cover_dex_resources_native_assets_and_other(self):
        self.assertEqual(category("classes.dex"), "dex")
        self.assertEqual(category("res/drawable/icon.png"), "resources")
        self.assertEqual(category("resources.arsc"), "resources")
        self.assertEqual(category("lib/arm64-v8a/libdemo.so"), "native_libraries")
        self.assertEqual(category("assets/model.bin"), "assets")
        self.assertEqual(category("META-INF/LICENSE"), "other")

    def test_report_uses_compressed_zip_sizes_and_enforces_budget(self):
        with tempfile.TemporaryDirectory() as temp:
            apk = Path(temp) / "sample.apk"
            with zipfile.ZipFile(apk, "w", compression=zipfile.ZIP_DEFLATED) as archive:
                archive.writestr("classes.dex", b"dex-data" * 100)
                archive.writestr("res/drawable/icon.png", b"image-data" * 20)
                archive.writestr("lib/arm64-v8a/libdemo.so", b"native")
            report = analyze_apk(apk, max_bytes=apk.stat().st_size + 1)
            self.assertTrue(report["within_budget"])
            self.assertIn("dex", report["categories"])
            self.assertGreater(report["categories"]["dex"]["uncompressed_bytes"], 0)
            self.assertLessEqual(
                report["categories"]["dex"]["compressed_bytes"],
                report["categories"]["dex"]["uncompressed_bytes"],
            )
            self.assertFalse(analyze_apk(apk, max_bytes=1)["within_budget"])

    def test_invalid_budget_is_rejected(self):
        with tempfile.TemporaryDirectory() as temp:
            apk = Path(temp) / "sample.apk"
            with zipfile.ZipFile(apk, "w") as archive:
                archive.writestr("classes.dex", b"x")
            with self.assertRaises(ValueError):
                analyze_apk(apk, max_bytes=0)


if __name__ == "__main__":
    unittest.main()
