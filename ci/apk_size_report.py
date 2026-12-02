#!/usr/bin/env python3
"""Produce a deterministic APK ZIP-content size report using only Python's stdlib."""
from __future__ import annotations
import json
import sys
import zipfile
from pathlib import Path
from collections import defaultdict

apk = Path(sys.argv[1])
out = Path(sys.argv[2]) if len(sys.argv) > 2 else Path("apk-size-report.md")
if not apk.is_file():
    raise SystemExit(f"APK not found: {apk}")

groups = defaultdict(lambda: [0, 0, 0])
rows = []
with zipfile.ZipFile(apk) as archive:
    for item in archive.infolist():
        if item.is_dir():
            continue
        name = item.filename
        if name.endswith(".dex") and name.startswith("classes"):
            group = "DEX bytecode"
        elif name.startswith("lib/"):
            group = "Native libraries"
        elif name.startswith("res/") or name == "resources.arsc":
            group = "Android resources"
        elif name.startswith("assets/"):
            group = "Assets"
        else:
            group = "Other"
        raw, packed = item.file_size, item.compress_size
        bucket = groups[group]
        bucket[0] += raw
        bucket[1] += packed
        bucket[2] += 1
        rows.append((packed, raw, name, group))

packed_total = sum(v[1] for v in groups.values())
raw_total = sum(v[0] for v in groups.values())
lines = [
    f"# APK size report — {apk.name}",
    "",
    f"- APK file size: **{apk.stat().st_size:,} bytes ({apk.stat().st_size / 1048576:.2f} MiB)**",
    f"- ZIP entries (uncompressed total): {raw_total:,} bytes ({raw_total / 1048576:.2f} MiB)",
    f"- ZIP entries (compressed total): {packed_total:,} bytes ({packed_total / 1048576:.2f} MiB)",
    "",
    "## Category breakdown",
    "",
    "| Category | Uncompressed | Stored in APK | Entries | Share of stored contents |",
    "|---|---:|---:|---:|---:|",
]
for group, (raw, packed, count) in sorted(groups.items(), key=lambda kv: kv[1][1], reverse=True):
    share = (packed / packed_total * 100) if packed_total else 0
    lines.append(f"| {group} | {raw / 1048576:.2f} MiB | {packed / 1048576:.2f} MiB | {count} | {share:.1f}% |")
lines += ["", "## Largest APK entries", "", "| Entry | Uncompressed | Stored | Category |", "|---|---:|---:|---|"]
for packed, raw, name, group in sorted(rows, reverse=True)[:25]:
    lines.append(f"| `{name}` | {raw / 1048576:.2f} MiB | {packed / 1048576:.2f} MiB | {group} |")
lines += [
    "",
    "## Interpretation",
    "",
    "- Native libraries are often stored uncompressed for direct loading; ZIP compression may not reduce their footprint.",
    "- DEX figures are shown both before and after APK compression. Compare stored size when estimating download size.",
    "- Debug APKs are not representative of optimized release APKs. Release size must be measured separately with R8 and resource shrinking enabled.",
    "- Use this report to compare builds and identify optional heavy dependencies before removing or splitting anything.",
    "",
]
out.parent.mkdir(parents=True, exist_ok=True)
out.write_text("\n".join(lines), encoding="utf-8")
print(f"Wrote {out}")
print("\n".join(lines[:16]))
