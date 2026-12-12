#!/usr/bin/env python3
"""Fail when superseded documentation families reappear outside docs/archive/.

See docs/ROADMAP.md, section "Documentation system": the repository keeps one
README, one roadmap, one project map and one security checklist. Per-build
status documents, handoffs, branch inventories and dated checkpoints are
historical and must stay in docs/archive/.
"""
from __future__ import annotations

import re
import sys
from pathlib import Path

# Filename families retired by the 2026-12-12 roadmap. Matching is on the file
# name only, so a file's location outside docs/ is not treated as a violation.
SUPERSEDED = re.compile(
    r"(STATUS|HANDOFF|BRANCH_INVENTORY|CLEANUP|RESUME_READ|SESSION_LOG"
    r"|ARTIFACT_VERIFICATION|README_HISTORICAL|DOCUMENTATION_COMPLETENESS"
    r"|PRUNE_AUDIT|CHECKPOINT)",
    re.IGNORECASE,
)

# Only docs/ROADMAP.md may carry "roadmap" in its name.
ROADMAP = re.compile(r"ROADMAP", re.IGNORECASE)
ROADMAP_KEEP = "ROADMAP.md"


def violations(docs: Path) -> list[str]:
    """Return human-readable problems found under ``docs``."""
    problems: list[str] = []

    roadmap = docs / ROADMAP_KEEP
    if not roadmap.is_file():
        problems.append(f"{ROADMAP_KEEP}: missing canonical roadmap")

    for path in sorted(docs.rglob("*.md")):
        rel = path.relative_to(docs).as_posix()
        if rel.startswith("archive/"):
            continue
        if SUPERSEDED.search(path.name):
            problems.append(
                f"{rel}: superseded document family; move it to docs/archive/ "
                "or rewrite it as a test, decision record or release note"
            )
        elif ROADMAP.search(path.name) and path.name != ROADMAP_KEEP:
            problems.append(
                f"{rel}: second roadmap; keep docs/{ROADMAP_KEEP} only"
            )
    return problems


def main(argv: list[str]) -> int:
    docs = Path(argv[1]) if len(argv) > 1 else Path("docs")
    problems = violations(docs)
    if problems:
        for problem in problems:
            print(problem, file=sys.stderr)
        print(f"docs hygiene: {len(problems)} violation(s)", file=sys.stderr)
        return 1
    print("docs hygiene: OK")
    return 0


if __name__ == "__main__":
    raise SystemExit(main(sys.argv))
