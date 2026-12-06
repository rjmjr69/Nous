#!/usr/bin/env python3
from pathlib import Path
from penpot_readonly_hashes import LEGACY_BUILD264_HASHES, TEMPLATE_NAMES, load_read_only_template_hashes

root = Path.cwd()
hashes = load_read_only_template_hashes(root)
assert len(TEMPLATE_NAMES) == 5
assert len(hashes) == 5
assert LEGACY_BUILD264_HASHES.issubset(hashes)
print("PASS five Build280 Penpot read-only templates are pinned; all four legacy Build264 hashes are unchanged.")
