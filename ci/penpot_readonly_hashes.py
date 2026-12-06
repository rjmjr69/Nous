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
LEGACY_BUILD264_HASHES = {
    "d2e15765deb34bc68af3360e1f1cd007961c1a4c15987a7d99f72f753c6cb6cd",
    "7e0375134613608697b01329da4a240fc197b7c3dc27125ee797183ac9b71fa8",
    "197a6a6c604f2831599c5dd05bf8e12f0a65c6525946bd156ef7777c48d1ce35",
    "80d50228343f796631a23791582eb7586f1b67e828bd438359f0f2c02429cb8d3c",
}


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
    hashes = {sha256(code.encode("utf-8")).hexdigest() for code in templates.values()}
    if not LEGACY_BUILD264_HASHES.issubset(hashes):
        missing = sorted(LEGACY_BUILD264_HASHES - hashes)
        raise SystemExit(
            "Build280 read templates drifted from the four previously reviewed Build264 templates: "
            + ", ".join(missing)
        )
    return hashes
