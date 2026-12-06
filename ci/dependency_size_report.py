from pathlib import Path
import re
import sys
from collections import defaultdict

if len(sys.argv) != 4:
    raise SystemExit("usage: dependency_size_report.py FULL_REPORT LITE_REPORT OUTPUT")

full_path, lite_path, output_path = map(Path, sys.argv[1:])

def modules(path):
    text = path.read_text(errors="replace")
    found = set()
    for line in text.splitlines():
        match = re.search(r"(?:\\+---|\\\\---)\\s+([A-Za-z0-9_.-]+:[A-Za-z0-9_.-]+:[^\\s]+)", line)
        if match:
            coordinate = match.group(1).split(" -> ")[0].strip()
            found.add(coordinate)
    return found

full = modules(full_path)
lite = modules(lite_path)
full_only = sorted(full - lite)
lite_only = sorted(lite - full)
common = sorted(full & lite)

versions = defaultdict(set)
for coordinate in full | lite:
    parts = coordinate.split(":")
    if len(parts) >= 3:
        versions[":".join(parts[:2])].add(parts[2])
multi = {key: sorted(value) for key, value in versions.items() if len(value) > 1}

lines = [
    "# NOUS Full/Lite runtime dependency comparison",
    "",
    f"- Full resolved module coordinates: **{len(full)}**",
    f"- Lite resolved module coordinates: **{len(lite)}**",
    f"- Shared coordinates: **{len(common)}**",
    f"- Full-only coordinates: **{len(full_only)}**",
    f"- Lite-only coordinates: **{len(lite_only)}**",
    "",
    "This is a dependency-graph inventory, not an APK-size attribution. Use the APK size report and APK Analyzer to determine actual packaged impact.",
    "",
    "## Full-only modules",
    *([f"- {x}" for x in full_only] or ["- None detected"]),
    "",
    "## Lite-only modules",
    *([f"- {x}" for x in lite_only] or ["- None detected"]),
    "",
    "## Multiple versions of the same module",
    *([f"- {name}: {', '.join(values)}" for name, values in sorted(multi.items())] or ["- None detected"]),
    "",
    "## Interpretation",
    "- Review new or unexpectedly Full-only dependencies before adding another SDK.",
    "- Prefer existing platform APIs and already-present shared dependencies.",
    "- Remove a dependency only after tests prove no runtime or transitive consumer requires it.",
    "- Keep this report paired with exact Full/Lite APK sizes and SHA-256 from CI.",
]
output_path.write_text("\\n".join(lines) + "\\n")
print(f"Dependency comparison written: {output_path}")
