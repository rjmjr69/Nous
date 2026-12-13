#!/usr/bin/env python3
"""Convert the two large NOUS brand PNG resources to pixel-identical lossless WebP.

This runs only in the CI build workspace. The committed source archive retains
the original PNGs plus this deterministic build transform.
"""
from __future__ import annotations

import argparse
import hashlib
import json
from pathlib import Path
from PIL import Image, ImageChops

ASSETS = ("ic_nous_adaptive_fg", "ic_nous_brand_logo")
EXPECTED_SHA256 = {
    "ic_nous_adaptive_fg": "6fef718140ccbad76bc320db9a85d5d85bdabd1a63d3dc1c9ab7d58c32b592f8",
    "ic_nous_brand_logo": "42ce74cc8ee1d11d9c83880cb8369a4bd0f07002f67f3589465e764e8eb4a9d6",
}


def optimize_assets(resource_dir: Path) -> dict:
    report = {"format": "lossless-webp", "assets": [], "total_saved_bytes": 0}
    for name in ASSETS:
        png = resource_dir / f"{name}.png"
        webp = resource_dir / f"{name}.webp"
        if not png.exists():
            if webp.exists():
                report["assets"].append({
                    "name": name, "status": "already-optimized",
                    "webp_bytes": webp.stat().st_size, "saved_bytes": 0,
                })
                continue
            raise FileNotFoundError(f"Missing expected NOUS brand asset: {png}")
        if webp.exists():
            raise RuntimeError(f"Refusing ambiguous duplicate resource: {png} and {webp}")
        source_sha256 = hashlib.sha256(png.read_bytes()).hexdigest()
        if source_sha256 != EXPECTED_SHA256[name]:
            raise RuntimeError(
                f"Unexpected or damaged source artwork for {name}: {source_sha256}"
            )
        with Image.open(png) as source:
            source.load()
            if source.format != "PNG":
                raise ValueError(f"Expected PNG source for {name}")
            original = source.convert("RGBA")
            original_bytes = png.stat().st_size
            original.save(webp, format="WEBP", lossless=True, method=6)
        with Image.open(webp) as encoded:
            encoded.load()
            if encoded.format != "WEBP" or encoded.size != original.size:
                webp.unlink(missing_ok=True)
                raise RuntimeError(f"WebP validation failed for {name}")
            decoded = encoded.convert("RGBA")
            if ImageChops.difference(original, decoded).getbbox() is not None:
                webp.unlink(missing_ok=True)
                raise RuntimeError(f"Lossless pixel verification failed for {name}")
        optimized_bytes = webp.stat().st_size
        if optimized_bytes >= original_bytes:
            webp.unlink(missing_ok=True)
            raise RuntimeError(
                f"WebP did not reduce {name}: {original_bytes} -> {optimized_bytes}"
            )
        png.unlink()
        saved = original_bytes - optimized_bytes
        report["assets"].append({
            "name": name, "status": "converted",
            "width": original.width, "height": original.height,
            "png_bytes": original_bytes, "webp_bytes": optimized_bytes,
            "saved_bytes": saved, "pixel_identical": True,
            "source_sha256": source_sha256,
        })
        report["total_saved_bytes"] += saved
    return report


def main() -> None:
    parser = argparse.ArgumentParser()
    parser.add_argument("--resource-dir", type=Path,
                        default=Path("AetherAI/app/src/main/res/drawable-nodpi"))
    parser.add_argument("--report", type=Path, default=None)
    args = parser.parse_args()
    result = optimize_assets(args.resource_dir)
    rendered = json.dumps(result, indent=2, sort_keys=True)
    print(rendered)
    if args.report:
        args.report.parent.mkdir(parents=True, exist_ok=True)
        args.report.write_text(rendered + "\\n", encoding="utf-8")


if __name__ == "__main__":
    main()
