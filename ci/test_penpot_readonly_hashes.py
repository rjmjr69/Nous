#!/usr/bin/env python3
from pathlib import Path
from penpot_readonly_hashes import LEGACY_BUILD264_HASHES, TEMPLATE_NAMES, load_read_only_template_hashes, load_read_only_templates

root = Path.cwd()
templates = load_read_only_templates(root)
hashes = load_read_only_template_hashes(root)
assert len(TEMPLATE_NAMES) == 5
assert len(templates) == 5
assert len(hashes) == 5
assert LEGACY_BUILD264_HASHES.issubset(hashes)
write_api = re.compile(
    r"\\bpenpot(?:Utils)?\\s*\\.\\s*(?:create|delete|remove|add|set|update|move|duplicate|paste|undo|redo|import|rename|resize|reorder)\\w*\\s*\\(",
    re.IGNORECASE,
)
for name, code in templates.items():
    assert not write_api.search(code), f"{name} contains a Penpot write API call"
print("PASS five Build280 Penpot read-only templates are pinned, read-only, and preserve all four legacy Build264 hashes.")
