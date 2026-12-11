#!/usr/bin/env python3
"""Analyze compressed APK contents and enforce a CI size budget."""
from __future__ import annotations

import argparse
import json
from pathlib import Path
import sys
import zipfile


def category(name: str) -> str:
    if name.endswith(".dex"):
        return "dex"
    if name.startswith("lib/"):
        return "native_libraries"
    if name.startswith("res/") or name == "resources.arsc":
        return "resources"
    if name.startswith("assets/"):
        return "assets"
    return "other"


def analyze_apk(apk_path: str | Path, max_bytes: int) -> dict:
    path = Path(apk_path)
    if not path.is_file():
        raise FileNotFoundError(path)
    if max_bytes <= 0:
        raise ValueError("max_bytes must be positive")

    groups: dict[str, dict[str, int]] = {}
    entries = []
    with zipfile.ZipFile(path, "r") as archive:
        for item in archive.infolist():
            if item.is_dir():
                continue
            kind = category(item.filename)
            bucket = groups.setdefault(
                kind, {"compressed_bytes": 0, "uncompressed_bytes": 0, "files": 0}
            )
            bucket["compressed_bytes"] += item.compress_size
            bucket["uncompressed_bytes"] += item.file_size
            bucket["files"] += 1
            entries.append({
                "name": item.filename,
                "compressed_bytes": item.compress_size,
                "uncompressed_bytes": item.file_size,
                "category": kind,
            })

    total = path.stat().st_size
    entries.sort(key=lambda item: item["compressed_bytes"], reverse=True)
    return {
        "apk": path.name,
        "apk_bytes": total,
        "budget_bytes": max_bytes,
        "within_budget": total <= max_bytes,
        "categories": groups,
        "largest_entries": entries[:15],
    }


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--apk", required=True)
    parser.add_argument("--max-bytes", type=int, required=True)
    parser.add_argument("--output")
    args = parser.parse_args()

    try:
        report = analyze_apk(args.apk, args.max_bytes)
    except (OSError, ValueError, zipfile.BadZipFile) as error:
        print(f"APK size audit failed: {error}", file=sys.stderr)
        return 2

    rendered = json.dumps(report, indent=2, sort_keys=True)
    if args.output:
        Path(args.output).parent.mkdir(parents=True, exist_ok=True)
        Path(args.output).write_text(rendered + "\n", encoding="utf-8")
    print(rendered)
    if not report["within_budget"]:
        print(
            f"APK is {report['apk_bytes']} bytes; budget is {report['budget_bytes']} bytes.",
            file=sys.stderr,
        )
        return 1
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
