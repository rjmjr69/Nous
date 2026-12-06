from pathlib import Path
import re
import sys
from collections import defaultdict

if len(sys.argv) != 4:
    raise SystemExit("usage: dependency_size_report.py FULL_REPORT LITE_REPORT OUTPUT")

full_path, lite_path, output_path = map(Path, sys.argv[1:])

def parse_graph(path):
    text = path.read_text(errors="replace")
    modules = {}
    requested_upgrades = defaultdict(set)
    for line in text.splitlines():
        if line.rstrip().endswith("(c)"):
            continue
        match = re.search(
            r"(?:\+---|\\---)\s+([A-Za-z0-9_.-]+:[A-Za-z0-9_.-]+:[^\s]+)(?:\s+->\s+([^\s]+))?",
            line
        )
        if not match:
            continue
        requested = match.group(1).strip()
        parts = requested.split(":")
        if len(parts) < 3:
            continue
        selected_version = (match.group(2) or parts[2]).strip()
        module = ":".join(parts[:2])
        modules[module] = selected_version
        if parts[2] != selected_version:
            requested_upgrades[module].add(parts[2] + " -> " + selected_version)
    return modules, requested_upgrades

full, full_upgrades = parse_graph(full_path)
lite, lite_upgrades = parse_graph(lite_path)
full_only = sorted((key, full[key]) for key in full.keys() - lite.keys())
lite_only = sorted((key, lite[key]) for key in lite.keys() - full.keys())
shared = sorted(full.keys() & lite.keys())
version_differences = sorted(
    (key, full[key], lite[key]) for key in shared if full[key] != lite[key]
)

upgrades = defaultdict(set)
for source in (full_upgrades, lite_upgrades):
    for module, changes in source.items():
        upgrades[module].update(changes)

lines = [
    "# NOUS Full/Lite runtime dependency comparison",
    "",
    f"- Full resolved modules: **{len(full)}**",
    f"- Lite resolved modules: **{len(lite)}**",
    f"- Modules present in both variants: **{len(shared)}**",
    f"- Full-only modules: **{len(full_only)}**",
    f"- Lite-only modules: **{len(lite_only)}**",
    f"- Shared modules with different selected versions: **{len(version_differences)}**",
    "",
    "Gradle conflict notation is normalized to the selected/resolved version. Constraints are excluded. A module present at different versions in Full and Lite is reported as a variant difference, not as two copies inside one APK.",
    "This is a dependency-graph inventory, not APK-size attribution. Use APK Analyzer and exact artifact sizes to determine packaged impact.",
    "",
    "## Full-only modules",
    *([f"- {name}:{version}" for name, version in full_only] or ["- None detected"]),
    "",
    "## Lite-only modules",
    *([f"- {name}:{version}" for name, version in lite_only] or ["- None detected"]),
    "",
    "## Shared modules with different Full/Lite versions",
    *([f"- {name}: Full {full_version}; Lite {lite_version}" for name, full_version, lite_version in version_differences] or ["- None detected"]),
    "",
    "## Requested versions upgraded by Gradle conflict resolution",
    *([f"- {name}: {', '.join(values)}" for name, values in sorted(upgrades.items())] or ["- None detected"]),
    "",
    "## Interpretation",
    "- Review newly introduced or unexpectedly Full-only modules before adding another SDK.",
    "- A requested-to-selected upgrade is not a duplicate packaged library.",
    "- Compare variant-specific versions before attempting dependency convergence; do not force a downgrade just to make version strings match.",
    "- Prefer existing platform APIs and already-present shared dependencies.",
    "- Remove a dependency only after tests prove no runtime or transitive consumer requires it.",
    "- Keep this report paired with exact Full/Lite APK sizes and SHA-256 from CI.",
]
output_path.write_text("\n".join(lines) + "\n")
print(f"Dependency comparison written: {output_path}")
