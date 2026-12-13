#!/usr/bin/env python3
"""Enforce the active NOUS documentation entry points and archive boundaries."""
from __future__ import annotations

import re
import sys
from pathlib import Path
from urllib.parse import unquote

SUPERSEDED_FAMILIES = (
    re.compile(r"^NOUS_BUILD\d+_STATUS(?:_.*)?$", re.IGNORECASE),
    re.compile(r"^NOUS_STATUS_.*$", re.IGNORECASE),
    re.compile(r"^NOUS_MASTER_HANDOFF.*$", re.IGNORECASE),
    re.compile(r"^.*_HANDOFF_.*(?:BUILD|2026-).*$", re.IGNORECASE),
    re.compile(r"^NOUS_BRANCH_INVENTORY_.*$", re.IGNORECASE),
    re.compile(r"^NOUS_GITHUB_CLEANUP.*$", re.IGNORECASE),
    re.compile(r"^NOUS_RESUME_READ_ORDER_.*$", re.IGNORECASE),
    re.compile(r"^NOUS_SESSION_LOG_.*$", re.IGNORECASE),
    re.compile(r"^NOUS_ARTIFACT_VERIFICATION_.*$", re.IGNORECASE),
    re.compile(r"^NOUS_README_HISTORICAL_CHECKPOINTS_.*$", re.IGNORECASE),
    re.compile(r"^NOUS_DOCUMENTATION_COMPLETENESS_DIRECTIVE_.*$", re.IGNORECASE),
)
ROADMAP = re.compile(r"ROADMAP", re.IGNORECASE)
ROADMAP_KEEP = "ROADMAP.md"
REQUIRED_DOCS = (
    "ACTIVE_HANDOFF.md",
    "ROADMAP.md",
    "NOUS_PROJECT_MAP.md",
    "NOUS_SECURITY_REVIEW_CHECKLIST.md",
    "archive/README.md",
)

def _mask_markdown_code(content: str) -> str:
    """Blank fenced blocks and inline code spans before link parsing."""
    chars = list(content)
    offset = 0
    fence_char: str | None = None
    fence_length = 0
    tick = chr(96)

    for line in content.splitlines(keepends=True):
        line_end = offset + len(line)
        fence_match = re.match(r"^ {0,3}([\x60]{3,}|~{3,})", line)
        if fence_char is not None:
            for index in range(offset, line_end):
                if chars[index] not in "\r\n":
                    chars[index] = " "
            closing = re.match(r"^ {0,3}([~]+|[\x60]+)[ \t]*$", line.rstrip("\r\n"))
            if closing and closing.group(1)[0] == fence_char and len(closing.group(1)) >= fence_length:
                fence_char = None
                fence_length = 0
        elif fence_match:
            marker = fence_match.group(1)
            fence_char = marker[0]
            fence_length = len(marker)
            for index in range(offset, line_end):
                if chars[index] not in "\r\n":
                    chars[index] = " "
        else:
            index = offset
            while index < line_end:
                if chars[index] != tick:
                    index += 1
                    continue
                backslashes = 0
                probe = index - 1
                while probe >= offset and content[probe] == "\\":
                    backslashes += 1
                    probe -= 1
                if backslashes % 2:
                    index += 1
                    continue
                run_end = index
                while run_end < line_end and content[run_end] == tick:
                    run_end += 1
                # Backticks are legal literal characters in a Markdown link
                # destination. Do not mistake them for an inline-code delimiter
                # while scanning the text between ]( and its closing ).
                link_open = content.rfind("](", offset, index)
                link_close = content.rfind(")", offset, index)
                if link_open > link_close:
                    # Exempt this run only when a real, balanced inline-link
                    # destination begins before it and closes after it. A stray
                    # literal "](" must not disable inline-code masking.
                    label_open = content.rfind("[", offset, link_open)
                    destination_close = -1
                    if label_open >= offset:
                        probe = link_open + 2
                        while probe < line_end and content[probe].isspace():
                            probe += 1
                        if probe < line_end and content[probe] == "<":
                            probe += 1
                            while probe < line_end:
                                char = content[probe]
                                if char == "\\" and probe + 1 < line_end:
                                    probe += 2
                                    continue
                                if char == ">":
                                    destination_close = probe
                                    break
                                probe += 1
                        else:
                            depth = 0
                            while probe < line_end:
                                char = content[probe]
                                if char == "\\" and probe + 1 < line_end:
                                    probe += 2
                                    continue
                                if char == "(":
                                    depth += 1
                                elif char == ")":
                                    if depth == 0:
                                        destination_close = probe
                                        break
                                    depth -= 1
                                probe += 1
                    if destination_close > index:
                        index = run_end
                        continue
                run_length = run_end - index
                search = run_end
                closing_start = -1
                closing_end = -1
                while search < line_end:
                    candidate = content.find(tick, search, line_end)
                    if candidate < 0:
                        break
                    candidate_end = candidate
                    while candidate_end < line_end and content[candidate_end] == tick:
                        candidate_end += 1
                    if candidate_end - candidate == run_length:
                        closing_start = candidate
                        closing_end = candidate_end
                        break
                    search = candidate_end
                if closing_start >= 0:
                    for masked_index in range(index, closing_end):
                        if chars[masked_index] not in "\r\n":
                            chars[masked_index] = " "
                    index = closing_end
                else:
                    index = run_end
        offset = line_end
    return "".join(chars)


def _markdown_link_targets(content: str) -> list[str]:
    """Extract inline-link destinations, including balanced/escaped parentheses."""
    content = _mask_markdown_code(content)
    targets: list[str] = []
    cursor = 0
    while True:
        marker = content.find("](", cursor)
        if marker < 0:
            break
        if content.rfind("[", 0, marker) < 0:
            cursor = marker + 2
            continue
        index = marker + 2
        while index < len(content) and content[index].isspace():
            index += 1
        if index >= len(content):
            break

        if content[index] == "<":
            index += 1
            destination: list[str] = []
            while index < len(content):
                char = content[index]
                if char == "\\" and index + 1 < len(content):
                    destination.append(content[index + 1])
                    index += 2
                    continue
                if char == ">":
                    index += 1
                    break
                destination.append(char)
                index += 1
            target = "".join(destination)
        else:
            destination = []
            depth = 0
            while index < len(content):
                char = content[index]
                if char == "\\" and index + 1 < len(content):
                    destination.append(content[index + 1])
                    index += 2
                    continue
                if char == "(":
                    depth += 1
                    destination.append(char)
                    index += 1
                    continue
                if char == ")":
                    if depth == 0:
                        break
                    depth -= 1
                    destination.append(char)
                    index += 1
                    continue
                if char.isspace() and depth == 0:
                    break
                destination.append(char)
                index += 1
            target = "".join(destination).strip()

        if target:
            targets.append(target)
        # Skip the current link's optional title/closing delimiter. The next
        # search starts after the destination, so nested ')' in filenames
        # cannot truncate the path or become a second link.
        cursor = max(index + (1 if index < len(content) else 0), marker + 2)
    return targets



def _local_links(path: Path) -> list[str]:
    """Return missing relative Markdown link targets in one active entry point."""
    missing: list[str] = []
    try:
        content = path.read_text(encoding="utf-8")
    except OSError:
        return missing
    for raw_target in _markdown_link_targets(content):
        target = raw_target.strip()
        if not target or target.startswith(("#", "https://", "http://", "mailto:", "tel:")):
            continue
        target_path = target.split("#", 1)[0].split("?", 1)[0]
        if not target_path:
            continue
        resolved = (path.parent / unquote(target_path)).resolve()
        if not resolved.exists():
            missing.append(target)
    return missing


def violations(docs: Path) -> list[str]:
    """Return human-readable problems found in the active documentation tree."""
    problems: list[str] = []
    root = docs.parent
    roadmap = docs / ROADMAP_KEEP
    if not roadmap.is_file():
        problems.append(f"{ROADMAP_KEEP}: missing canonical roadmap")

    for relative in REQUIRED_DOCS:
        required = docs / relative
        if not required.is_file():
            problems.append(f"{relative}: missing required active documentation entry point")

    readme = root / "README.md"
    if not readme.is_file():
        problems.append("README.md: missing repository entry point")
    else:
        line_count = len(readme.read_text(encoding="utf-8").splitlines())
        if line_count > 150:
            problems.append(f"README.md: {line_count} lines exceeds the 150-line entry-point limit")
        for target in _local_links(readme):
            problems.append(f"README.md: broken local link target {target!r}")

    archive_index = docs / "archive" / "README.md"
    if archive_index.is_file():
        for target in _local_links(archive_index):
            problems.append(f"docs/archive/README.md: broken local link target {target!r}")

    for path in sorted(docs.rglob("*.md")):
        rel = path.relative_to(docs).as_posix()
        if rel.startswith("archive/"):
            continue
        if any(pattern.fullmatch(path.stem) for pattern in SUPERSEDED_FAMILIES):
            problems.append(
                f"{rel}: superseded document family; move it to docs/archive/ "
                "or rewrite it as a test, decision record or release note"
            )
        elif ROADMAP.search(path.name) and rel != ROADMAP_KEEP:
            problems.append(f"{rel}: second roadmap; keep docs/{ROADMAP_KEEP} only")
        elif rel == "README.md":
            problems.append(f"{rel}: competing README; keep the repository-root README.md only")
        elif "PROJECT_MAP" in path.stem.upper() and rel != "NOUS_PROJECT_MAP.md":
            problems.append(f"{rel}: competing project map; keep docs/NOUS_PROJECT_MAP.md only")
        elif "SECURITY_REVIEW_CHECKLIST" in path.stem.upper() and rel != "NOUS_SECURITY_REVIEW_CHECKLIST.md":
            problems.append(f"{rel}: competing security checklist; keep docs/NOUS_SECURITY_REVIEW_CHECKLIST.md only")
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
