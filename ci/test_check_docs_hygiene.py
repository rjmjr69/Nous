#!/usr/bin/env python3
"""Unit tests for ci/check_docs_hygiene.py. Standard library only."""
from __future__ import annotations

import sys
import tempfile
import unittest
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))

from check_docs_hygiene import violations  # noqa: E402

# Docs Hygiene is the always-on PR gate, including stacked PRs whose own
# workflow files are not yet present on the default branch. When the
# autonomous worker contract suite is in this checkout, include it here so
# its publisher security tests run before that workflow can be merged.
if Path(__file__).with_name("test_nous_autonomous_engineering_workflow.py").is_file():
    from test_nous_autonomous_engineering_workflow import (  # noqa: E402,F401
        AutonomousEngineeringWorkflowTests,
    )


class DocsHygieneTest(unittest.TestCase):
    def _docs_with_entry_points(self, temp: str) -> Path:
        root = Path(temp)
        docs = root / "docs"
        archive = docs / "archive"
        archive.mkdir(parents=True)
        (docs / "ACTIVE_HANDOFF.md").write_text("# Active handoff\n")
        (docs / "ROADMAP.md").write_text("# roadmap\n")
        (docs / "NOUS_PROJECT_MAP.md").write_text("# map\n")
        (docs / "NOUS_SECURITY_REVIEW_CHECKLIST.md").write_text("# security\n")
        (archive / "README.md").write_text(
            "# archive\n[Roadmap](../ROADMAP.md)\n"
            "[Project map](../NOUS_PROJECT_MAP.md)\n"
        )
        (root / "README.md").write_text(
            "# NOUS\n[Roadmap](docs/ROADMAP.md)\n"
            "[Project map](docs/NOUS_PROJECT_MAP.md)\n"
            "[Security](docs/NOUS_SECURITY_REVIEW_CHECKLIST.md)\n"
            "[Archive](docs/archive/README.md)\n"
        )
        return docs

    def test_clean_tree_passes(self) -> None:
        with tempfile.TemporaryDirectory() as temp:
            docs = self._docs_with_entry_points(temp)
            (docs / "archive" / "NOUS_BUILD239_STATUS.md").write_text("old\n")
            self.assertEqual(violations(docs), [])

    def test_missing_active_handoff_pointer_is_reported(self) -> None:
        with tempfile.TemporaryDirectory() as temp:
            docs = self._docs_with_entry_points(temp)
            (docs / "ACTIVE_HANDOFF.md").unlink()
            problems = violations(docs)
            self.assertTrue(any("ACTIVE_HANDOFF.md" in p for p in problems), problems)

    def test_missing_roadmap_is_reported(self) -> None:
        with tempfile.TemporaryDirectory() as temp:
            docs = self._docs_with_entry_points(temp)
            (docs / "ROADMAP.md").unlink()
            problems = violations(docs)
            self.assertTrue(any("ROADMAP.md" in p for p in problems))

    def test_missing_project_map_is_reported(self) -> None:
        with tempfile.TemporaryDirectory() as temp:
            docs = self._docs_with_entry_points(temp)
            (docs / "NOUS_PROJECT_MAP.md").unlink()
            problems = violations(docs)
            self.assertTrue(any("NOUS_PROJECT_MAP.md" in p for p in problems))

    def test_superseded_family_outside_archive_is_reported(self) -> None:
        with tempfile.TemporaryDirectory() as temp:
            docs = self._docs_with_entry_points(temp)
            for name in (
                "NOUS_BUILD400_STATUS.md",
                "NOUS_MASTER_HANDOFF.md",
                "NOUS_BRANCH_INVENTORY_2026-12-13.md",
                "NOUS_GITHUB_CLEANUP_2026-12-13.md",
            ):
                (docs / name).write_text("x\n")
            problems = violations(docs)
            self.assertEqual(len(problems), 4, problems)

    def test_second_roadmap_is_reported(self) -> None:
        with tempfile.TemporaryDirectory() as temp:
            docs = self._docs_with_entry_points(temp)
            (docs / "NOUS_ROADMAP_TO_COMPLETION.md").write_text("x\n")
            problems = violations(docs)
            self.assertTrue(any("second roadmap" in p for p in problems), problems)

    def test_nested_roadmap_is_reported(self) -> None:
        with tempfile.TemporaryDirectory() as temp:
            docs = self._docs_with_entry_points(temp)
            nested = docs / "component"
            nested.mkdir()
            (nested / "ROADMAP.md").write_text("x\n")
            problems = violations(docs)
            self.assertTrue(any("component/ROADMAP.md" in p for p in problems), problems)

    def test_duplicate_project_map_is_reported(self) -> None:
        with tempfile.TemporaryDirectory() as temp:
            docs = self._docs_with_entry_points(temp)
            (docs / "PROJECT_MAP.md").write_text("x\n")
            problems = violations(docs)
            self.assertTrue(any("competing project map" in p for p in problems), problems)

    def test_duplicate_security_checklist_is_reported(self) -> None:
        with tempfile.TemporaryDirectory() as temp:
            docs = self._docs_with_entry_points(temp)
            (docs / "SECURITY_REVIEW_CHECKLIST.md").write_text("x\n")
            problems = violations(docs)
            self.assertTrue(any("competing security checklist" in p for p in problems), problems)

    def test_docs_readme_is_reported_as_competing_entry_point(self) -> None:
        with tempfile.TemporaryDirectory() as temp:
            docs = self._docs_with_entry_points(temp)
            (docs / "README.md").write_text("# duplicate\n")
            problems = violations(docs)
            self.assertTrue(any("competing README" in p for p in problems), problems)

    def test_markdown_link_optional_title_is_parsed(self) -> None:
        with tempfile.TemporaryDirectory() as temp:
            docs = self._docs_with_entry_points(temp)
            readme = docs.parent / "README.md"
            readme.write_text('# NOUS\n[Roadmap](docs/ROADMAP.md "Roadmap")\n')
            problems = violations(docs)
            self.assertFalse(any("broken local link" in p for p in problems), problems)

    def test_markdown_link_with_balanced_parentheses_is_parsed(self) -> None:
        with tempfile.TemporaryDirectory() as temp:
            docs = self._docs_with_entry_points(temp)
            target = docs / "component_(v2)" / "guide_(setup).md"
            target.parent.mkdir(parents=True)
            target.write_text("# component guide\n")
            readme = docs.parent / "README.md"
            readme.write_text(
                "# NOUS\n[Component](docs/component_(v2)/guide_(setup).md)\n"
            )
            problems = violations(docs)
            self.assertFalse(any("broken local link" in p for p in problems), problems)

    def test_markdown_link_with_escaped_parentheses_is_parsed(self) -> None:
        with tempfile.TemporaryDirectory() as temp:
            docs = self._docs_with_entry_points(temp)
            target = docs / "escaped(name).md"
            target.write_text("# escaped path\n")
            readme = docs.parent / "README.md"
            readme.write_text("# NOUS\n[Escaped](docs/escaped\\(name\\).md)\n")
            problems = violations(docs)
            self.assertFalse(any("broken local link" in p for p in problems), problems)

    def test_nested_decision_readme_is_allowed(self) -> None:
        with tempfile.TemporaryDirectory() as temp:
            docs = self._docs_with_entry_points(temp)
            decisions = docs / "decisions"
            decisions.mkdir()
            (decisions / "README.md").write_text("# decisions index\n")
            problems = violations(docs)
            self.assertFalse(any("competing README" in p for p in problems), problems)

    def test_archive_is_exempt_at_any_depth(self) -> None:
        with tempfile.TemporaryDirectory() as temp:
            docs = self._docs_with_entry_points(temp)
            nested = docs / "archive" / "2026-12"
            nested.mkdir(parents=True)
            (nested / "NOUS_BUILD350_STATUS.md").write_text("x\n")
            self.assertEqual(violations(docs), [])

    def test_readme_must_remain_compact(self) -> None:
        with tempfile.TemporaryDirectory() as temp:
            docs = self._docs_with_entry_points(temp)
            readme = docs.parent / "README.md"
            readme.write_text("\n".join("line" for _ in range(151)))
            problems = violations(docs)
            self.assertTrue(any("150-line" in p for p in problems), problems)

    def test_broken_readme_link_is_reported(self) -> None:
        with tempfile.TemporaryDirectory() as temp:
            docs = self._docs_with_entry_points(temp)
            readme = docs.parent / "README.md"
            readme.write_text("# NOUS\n[missing](docs/does-not-exist.md)\n")
            problems = violations(docs)
            self.assertTrue(any("broken local link" in p for p in problems), problems)


    def test_status_word_in_decision_filename_is_not_superseded(self) -> None:
        with tempfile.TemporaryDirectory() as temp:
            docs = self._docs_with_entry_points(temp)
            decisions = docs / "decisions"
            decisions.mkdir()
            (decisions / "0001-status-bar.md").write_text("# Status bar decision\n")
            problems = violations(docs)
            self.assertFalse(any("0001-status-bar.md" in p for p in problems), problems)

    def test_links_inside_fenced_and_inline_code_are_ignored(self) -> None:
        with tempfile.TemporaryDirectory() as temp:
            docs = self._docs_with_entry_points(temp)
            readme = docs.parent / "README.md"
            readme.write_text(
                "# NOUS\n"
                "~~~markdown\n[Example](docs/missing-example.md)\n~~~\n"
                "Inline example: `[Example](docs/missing-inline.md)`\n"
            )
            problems = violations(docs)
            self.assertFalse(any("broken local link" in p for p in problems), problems)

    def test_tilde_fence_info_may_contain_backticks(self) -> None:
        with tempfile.TemporaryDirectory() as temp:
            docs = self._docs_with_entry_points(temp)
            readme = docs.parent / "README.md"
            readme.write_text(
                "# NOUS\n"
                "~~~\x60example-info\n"
                "[Hidden](docs/missing-hidden.md)\n"
                "~~~\n"
                "[Visible](docs/missing-visible.md)\n"
            )
            problems = violations(docs)
            self.assertFalse(any("missing-hidden.md" in p for p in problems), problems)
            self.assertTrue(any("missing-visible.md" in p for p in problems), problems)

    def test_same_link_outside_code_is_still_checked(self) -> None:
        with tempfile.TemporaryDirectory() as temp:
            docs = self._docs_with_entry_points(temp)
            readme = docs.parent / "README.md"
            readme.write_text("# NOUS\n`[Example](docs/missing.md)`\n[Example](docs/missing.md)\n")
            problems = violations(docs)
            self.assertTrue(any("docs/missing.md" in p for p in problems), problems)

    def test_unmatched_link_marker_does_not_disable_inline_code_masking(self) -> None:
        with tempfile.TemporaryDirectory() as temp:
            docs = self._docs_with_entry_points(temp)
            readme = docs.parent / "README.md"
            readme.write_text("# NOUS\nStray ]( marker: `[Example](docs/missing.md)`\n")
            problems = violations(docs)
            self.assertFalse(any("broken local link" in p for p in problems), problems)

    def test_backticks_inside_link_destination_are_preserved(self) -> None:
        with tempfile.TemporaryDirectory() as temp:
            docs = self._docs_with_entry_points(temp)
            target = docs / "`draft`.md"
            target.write_text("# Draft guide\n")
            readme = docs.parent / "README.md"
            readme.write_text("# NOUS\n[Guide](docs/`draft`.md)\n")
            problems = violations(docs)
            self.assertFalse(any("broken local link" in p for p in problems), problems)

    def test_angle_bracket_destination_preserves_spaces(self) -> None:
        with tempfile.TemporaryDirectory() as temp:
            docs = self._docs_with_entry_points(temp)
            (docs / "my guide.md").write_text("# Guide\n")
            readme = docs.parent / "README.md"
            readme.write_text("# NOUS\n[Guide](<docs/my guide.md>)\n")
            problems = violations(docs)
            self.assertFalse(any("broken local link" in p for p in problems), problems)

    def test_percent_encoded_destination_is_decoded_before_lookup(self) -> None:
        with tempfile.TemporaryDirectory() as temp:
            docs = self._docs_with_entry_points(temp)
            (docs / "my guide.md").write_text("# Guide\n")
            readme = docs.parent / "README.md"
            readme.write_text("# NOUS\n[Guide](docs/my%20guide.md)\n")
            problems = violations(docs)
            self.assertFalse(any("broken local link" in p for p in problems), problems)


    def test_angle_bracket_destination_ignores_parentheses_and_backticks(self) -> None:
        with tempfile.TemporaryDirectory() as temp:
            docs = self._docs_with_entry_points(temp)
            (docs / "`guide (draft)`.md").write_text("# Guide\\n")
            readme = docs.parent / "README.md"
            readme.write_text("# NOUS\\n[Guide](<docs/`guide (draft)`.md>)\\n")
            problems = violations(docs)
            self.assertFalse(any("broken local link" in p for p in problems), problems)

if __name__ == "__main__":
    unittest.main()
