"""Shared hash derivation for the pinned NOUS Penpot read-only scripts."""
from hashlib import sha256
from pathlib import Path
import re

TEMPLATE_NAMES = (
    "FILE_OVERVIEW_SCRIPT",
    "LAYER_INVENTORY_SCRIPT",
    "TOKEN_INVENTORY_SCRIPT",
    "LIBRARY_INVENTORY_SCRIPT",
    "HIERARCHY_TREE_SCRIPT",
)

def load_read_only_templates(root: Path) -> dict[str, str]:
    source_path = root / "ci" / "fixtures" / "PenpotReadOnlyInspectionPolicy.kt"
    source = source_path.read_text(encoding="utf-8")
    templates: dict[str, str] = {}
    for name in TEMPLATE_NAMES:
        pattern = re.compile(
            rf"private const val {re.escape(name)}\s*=\s*\"\"\"(.*?)\"\"\"",
            re.DOTALL,
        )
        matches = pattern.findall(source)
        if len(matches) != 1:
            raise SystemExit(f"Expected exactly one {name} in {source_path}; found {len(matches)}.")
        code = matches[0]
        if "${" in code:
            raise SystemExit(f"{name} contains Kotlin interpolation; hash extraction must be reviewed.")
        templates[name] = code
    return templates


def load_read_only_template_hashes(root: Path) -> set[str]:
    templates = load_read_only_templates(root)
    return {sha256(code.encode("utf-8")).hexdigest() for code in templates.values()}
