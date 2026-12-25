#!/usr/bin/env python3
"""Unit tests for the active documentation freshness/consistency gate."""
from __future__ import annotations

import json
import sys
import tempfile
import unittest
from datetime import date
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
from check_docs_freshness import violations  # noqa: E402


class DocsFreshnessTest(unittest.TestCase):
    def _tree(self, root: Path, *, handoff: str = "2026-12-24", roadmap: str = "2026-12-24",
              state: str = "2026-12-24T12:00:00Z") -> Path:
        docs = root / "docs"
        docs.mkdir()
        (docs / "ACTIVE_HANDOFF.md").write_text(f"# Live checkpoint — {handoff} current status\\n")
        (docs / "ROADMAP.md").write_text(f"# Live integration update — {roadmap} current status\\n")
        (docs / "agent-state.json").write_text(json.dumps({"updated_at_utc": state}))
        return docs

    def test_current_consistent_checkpoints_pass(self) -> None:
        with tempfile.TemporaryDirectory() as temp:
            docs = self._tree(Path(temp))
            self.assertEqual(violations(docs, today=date(2026, 12, 24), max_age_days=3), [])

    def test_stale_handoff_reports_exact_file_and_line(self) -> None:
        with tempfile.TemporaryDirectory() as temp:
            docs = self._tree(Path(temp), handoff="2026-12-17")
            errors = violations(docs, today=date(2026, 12, 24), max_age_days=3)
            self.assertTrue(any("docs/ACTIVE_HANDOFF.md:1" in error and "7 days old" in error for error in errors), errors)

    def test_checkpoint_date_disagreement_fails(self) -> None:
        with tempfile.TemporaryDirectory() as temp:
            docs = self._tree(Path(temp), roadmap="2026-12-23")
            errors = violations(docs, today=date(2026, 12, 24), max_age_days=3)
            self.assertTrue(any("dates disagree" in error for error in errors), errors)

    def test_stale_ledger_fails_even_if_markdown_is_current(self) -> None:
        with tempfile.TemporaryDirectory() as temp:
            docs = self._tree(Path(temp), state="2026-12-17T12:00:00Z")
            errors = violations(docs, today=date(2026, 12, 24), max_age_days=3)
            self.assertTrue(any("agent-state.json" in error and "7 days old" in error for error in errors), errors)

    def test_future_checkpoint_fails(self) -> None:
        with tempfile.TemporaryDirectory() as temp:
            docs = self._tree(Path(temp), roadmap="2026-12-25")
            errors = violations(docs, today=date(2026, 12, 24), max_age_days=3)
            self.assertTrue(any("in the future" in error for error in errors), errors)


if __name__ == "__main__":
    unittest.main()
