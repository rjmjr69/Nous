#!/usr/bin/env python3
"""Regression tests for pixel-identical, size-reducing NOUS WebP build assets."""
from pathlib import Path
import shutil
import tempfile
import unittest

from PIL import Image, ImageChops

from optimize_android_brand_assets import ASSETS, optimize_assets

ROOT = Path(__file__).resolve().parents[1]
SOURCE = ROOT / "AetherAI/app/src/main/res/drawable-nodpi"


class AndroidBrandAssetOptimizationTests(unittest.TestCase):
    def test_exact_brand_assets_are_converted_losslessly_and_shrunk(self):
        with tempfile.TemporaryDirectory() as temporary:
            target = Path(temporary)
            for name in ASSETS:
                shutil.copy2(SOURCE / f"{name}.png", target / f"{name}.png")
            report = optimize_assets(target)
            self.assertEqual(set(ASSETS), {item["name"] for item in report["assets"]})
            self.assertGreater(report["total_saved_bytes"], 100_000)
            for name in ASSETS:
                self.assertFalse((target / f"{name}.png").exists())
                webp = target / f"{name}.webp"
                self.assertTrue(webp.is_file())
                self.assertLess(webp.stat().st_size, (SOURCE / f"{name}.png").stat().st_size)
                with Image.open(SOURCE / f"{name}.png") as original, Image.open(webp) as optimized:
                    self.assertEqual(original.size, optimized.size)
                    self.assertIsNone(
                        ImageChops.difference(original.convert("RGBA"), optimized.convert("RGBA")).getbbox()
                    )

    def test_missing_asset_fails_closed(self):
        with tempfile.TemporaryDirectory() as temporary:
            with self.assertRaises(FileNotFoundError):
                optimize_assets(Path(temporary))

    def test_damaged_source_artwork_fails_before_conversion(self):
        with tempfile.TemporaryDirectory() as temporary:
            target = Path(temporary)
            damaged = target / f"{ASSETS[0]}.png"
            shutil.copy2(SOURCE / f"{ASSETS[0]}.png", damaged)
            damaged.write_bytes(damaged.read_bytes()[:-1])
            with self.assertRaises(RuntimeError):
                optimize_assets(target)

    def test_duplicate_resource_names_fail_closed(self):
        with tempfile.TemporaryDirectory() as temporary:
            target = Path(temporary)
            shutil.copy2(SOURCE / f"{ASSETS[0]}.png", target / f"{ASSETS[0]}.png")
            (target / f"{ASSETS[0]}.webp").write_bytes(b"duplicate")
            with self.assertRaises(RuntimeError):
                optimize_assets(target)


if __name__ == "__main__":
    unittest.main()
