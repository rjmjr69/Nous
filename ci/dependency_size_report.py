from pathlib import Path
import re
import sys
from collections import defaultdict

if len(sys.argv) != 4:
    raise SystemExit("usage: dependency_size_report.py FULL_REPORT LITE_REPORT OUTPUT")

full_path, lite_path, output_path = map(Path, sys.argv[1:])

def parse_graph(path):
    text = path.read_text(errors="replace")
    resolved = set()
    requested_upgrades = defaultdict(set)
    for line in text.splitlines():
        match = re.search(
            r"(?:\+---|\\---)\s+([A-Za-z0-9_.-]+:[A-Za-z0-9_.-]+:[^\s]+)(?:\s+->\s+([^\s]+))?",
            line
        )
        if not match:
            continue
        requested = match.group(1).strip()
        selected = (match.group(2) or requested).strip()
        resolved.add(selected)
        requested_parts = requested.split(":")
        selected_parts = selected.split(":")
        if len(requested_parts) >= 3 and len(selected_parts) >= 3 and requested != selected:
            module = ":".join(requested_parts[:2])
            requested_upgrades[module].add(requested_parts[2] + " -> " + selected_parts[2])
    return resolved, requested_upgrades

full, full_upgrades = parse_graph(full_path)
lite, lite_upgrades = parse_graph(lite_path)
full_only = sorted(full - lite)
lite_only = sorted(lite - full)
common = sorted(full & lite)

versions = defaultdict(set)
for coordinate in full | lite:
    parts = coordinate.split(":")
    if len(parts) >= 3:
        versions[":".join(parts[:2])].add(parts[2])
multi = {key: sorted(value) for key, value in versions.items() if len(value) > 1}

upgrades = defaultdict(set)
for source in (full_upgrades, lite_upgrades):
    for module, changes in source.items():
        upgrades[module].update(changes)

lines = [
    "# NOUS Full/Lite runtime dependency comparison",
    "",
    f"- Full resolved module coordinates: **{len(full)}**",
    f"- Lite resolved module coordinates: **{len(lite)}**",
    f"- Shared resolved coordinates: **{len(common)}**",
    f"- Full-only resolved coordinates: **{len(full_only)}**",
    f"- Lite-only resolved coordinates: **{len(lite_only)}**",
    "",
    "Gradle conflict notation is normalized to the selected/resolved version. Requested versions are reported separately so an older requested version is not incorrectly counted as a second packaged version.",
    "This is a dependency-graph inventory, not APK-size attribution. Use APK Analyzer and exact artifact sizes to determine packaged impact.",
    "",
    "## Full-only resolved modules",
    *([f"- {x}" for x in full_only] or ["- None detected"]),
    "",
    "## Lite-only resolved modules",
    *([f"- {x}" for x in lite_only] or ["- None detected"]),
    "",
    "## Requested versions upgraded by Gradle conflict resolution",
    *([f"- {name}: {', '.join(values)}" for name, values in sorted(upgrades.items())] or ["- None detected"]),
    "",
    "## Multiple selected versions of the same module",
    *([f"- {name}: {', '.join(values)}" for name, values in sorted(multi.items())] or ["- None detected"]),
    "",
    "## Interpretation",
    "- Review newly introduced or unexpectedly Full-only resolved modules before adding another SDK.",
    "- Requested-to-selected upgrades are not automatically duplicate packaged libraries.",
    "- Prefer existing platform APIs and already-present shared dependencies.",
    "- Remove a dependency only after tests prove no runtime or transitive consumer requires it.",
    "- Keep this report paired with exact Full/Lite APK sizes and SHA-256 from CI.",
]
output_path.write_text("\n".join(lines) + "\n")
print(f"Dependency comparison written: {output_path}")
