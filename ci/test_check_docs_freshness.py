#!/usr/bin/env python3
"""Unit tests for the active documentation freshness/consistency gate."""
from __future__ import annotations

import base64
import json
import sys
import tempfile
import unittest
from datetime import date
from pathlib import Path
from unittest.mock import patch

sys.path.insert(0, str(Path(__file__).resolve().parent))
import check_docs_freshness as freshness  # noqa: E402
from check_docs_freshness import dispatch_head_matches_live_pr, should_require_live_main_match, violations  # noqa: E402

MAIN_SHA = "8e5f8c990de392563c1bb99f6de516f4b7915c40"
PR_SHA = "a787dcda3f553d82d45d89d251662c17b59766af"
WORKFLOW = Path(__file__).resolve().parents[1] / ".github/workflows/docs-hygiene.yml"


class DocsFreshnessTest(unittest.TestCase):
    def _tree(self, root: Path, *, handoff: str = "2026-12-24", roadmap: str = "2026-12-24",
              state_date: str = "2026-12-24T12:00:00Z", roadmap_pr_sha: str = PR_SHA,
              version_code: int = 378) -> Path:
        docs = root / "docs"
        docs.mkdir()
        facts = f"Main {MAIN_SHA}; PR #210 head {roadmap_pr_sha}; Build378; versionName 1.10.324.\n"
        (docs / "ACTIVE_HANDOFF.md").write_text(f"# Live checkpoint — {handoff} current status\n{facts}")
        (docs / "ROADMAP.md").write_text(f"# Live integration update — {roadmap} current status\n{facts}")
        state = {
            "updated_at_utc": state_date,
            "main_checkpoint": {
                "latest_observed_main_sha": MAIN_SHA,
                "latest_integrated_app_build": "Build378",
                "version_name": "1.10.324",
                "version_code": 378,
                "app_source_sha": "b3f969c62f8faea92257b52856cb43a7dbda673f",
            },
            "active_integration_candidate": {
                "pr": 210,
                "branch": "feature/unified-capability-catalog-20261216",
                "head_sha": PR_SHA,
                "base": "main",
                "base_sha": MAIN_SHA,
                "checks": [
                    {"name": "Android CI", "status": "success", "head_sha": PR_SHA, "run_id": "123", "workflow_path": ".github/workflows/build.yml"}
                ],
            },
        }
        (docs / "agent-state.json").write_text(json.dumps(state))
        app = root / "AetherAI" / "app"
        app.mkdir(parents=True)
        (app / "build.gradle.kts").write_text(
            f"versionCode = {version_code}\nversionName = \"1.10.324\"\n"
        )
        return docs

    def test_non_object_ledger_json_fails_closed(self) -> None:
        for payload in ([], None):
            with self.subTest(payload=payload), tempfile.TemporaryDirectory() as temp:
                docs = self._tree(Path(temp))
                (docs / "agent-state.json").write_text(json.dumps(payload), encoding="utf-8")
                errors = violations(docs, today=date(2026, 12, 24), max_age_days=3)
                self.assertTrue(
                    any("top-level JSON value must be an object" in error for error in errors),
                    errors,
                )

    def test_live_main_sha_is_checked_on_prs_not_main_pushes(self) -> None:
        self.assertTrue(should_require_live_main_match("pull_request"))
        self.assertFalse(should_require_live_main_match("push"))
        self.assertFalse(should_require_live_main_match("schedule"))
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
            docs = self._tree(Path(temp), state_date="2026-12-17T12:00:00Z")
            errors = violations(docs, today=date(2026, 12, 24), max_age_days=3)
            self.assertTrue(any("agent-state.json" in error and "7 days old" in error for error in errors), errors)

    def test_future_checkpoint_fails(self) -> None:
        with tempfile.TemporaryDirectory() as temp:
            docs = self._tree(Path(temp), roadmap="2026-12-25")
            errors = violations(docs, today=date(2026, 12, 24), max_age_days=3)
            self.assertTrue(any("in the future" in error for error in errors), errors)

    def test_active_pr_sha_mismatch_fails(self) -> None:
        with tempfile.TemporaryDirectory() as temp:
            docs = self._tree(Path(temp), roadmap_pr_sha="0" * 40)
            errors = violations(docs, today=date(2026, 12, 24), max_age_days=3)
            self.assertTrue(any("active PR head SHA" in error for error in errors), errors)

    def test_live_pr_snapshot_must_match_candidate_branch_and_head(self) -> None:
        with tempfile.TemporaryDirectory() as temp:
            docs = self._tree(Path(temp))
            live = {
                "state": "open",
                "head": {"ref": "feature/unified-capability-catalog-20261216", "sha": PR_SHA},
                "base": {"ref": "main", "sha": MAIN_SHA},
            }
            self.assertEqual(
                violations(docs, today=date(2026, 12, 24), max_age_days=3, live_pr=live),
                [],
            )

    def test_self_candidate_pr_skips_ledger_head_but_checks_event_head(self) -> None:
        with tempfile.TemporaryDirectory() as temp:
            docs = self._tree(Path(temp))
            live = {
                "state": "open",
                "head": {"ref": "feature/unified-capability-catalog-20261216", "sha": "0" * 40},
                "base": {"ref": "main", "sha": MAIN_SHA},
            }
            self.assertEqual(
                violations(
                    docs,
                    today=date(2026, 12, 24),
                    max_age_days=3,
                    live_pr=live,
                    skip_candidate_head_match=True,
                    event_pr_number=210,
                    event_pr_head_sha="0" * 40,
                ),
                [],
            )

    def test_self_candidate_pr_rejects_event_head_that_disagrees_with_live_pr(self) -> None:
        with tempfile.TemporaryDirectory() as temp:
            docs = self._tree(Path(temp))
            live = {
                "state": "open",
                "head": {"ref": "feature/unified-capability-catalog-20261216", "sha": "0" * 40},
                "base": {"ref": "main", "sha": MAIN_SHA},
            }
            errors = violations(
                docs,
                today=date(2026, 12, 24),
                max_age_days=3,
                live_pr=live,
                skip_candidate_head_match=True,
                event_pr_number=210,
                event_pr_head_sha="1" * 40,
            )
            self.assertTrue(any("pull_request event head SHA disagrees with live PR head" in error for error in errors), errors)

    def test_self_candidate_pr_requires_event_head_sha(self) -> None:
        with tempfile.TemporaryDirectory() as temp:
            docs = self._tree(Path(temp))
            live = {
                "state": "open",
                "head": {"ref": "feature/unified-capability-catalog-20261216", "sha": "0" * 40},
                "base": {"ref": "main", "sha": MAIN_SHA},
            }
            errors = violations(
                docs,
                today=date(2026, 12, 24),
                max_age_days=3,
                live_pr=live,
                skip_candidate_head_match=True,
                event_pr_number=210,
            )
            self.assertTrue(any("pull_request event is missing a valid head SHA" in error for error in errors), errors)

    def test_other_pr_event_does_not_fail_on_candidate_ledger_self_reference(self) -> None:
        with tempfile.TemporaryDirectory() as temp:
            docs = self._tree(Path(temp))
            live_candidate = {
                "state": "open",
                "head": {"ref": "feature/unified-capability-catalog-20261216", "sha": "0" * 40},
                "base": {"ref": "main", "sha": MAIN_SHA},
            }
            self.assertEqual(
                violations(
                    docs,
                    today=date(2026, 12, 24),
                    max_age_days=3,
                    live_pr=live_candidate,
                    skip_candidate_head_match=True,
                    event_pr_number=344,
                    event_pr_head_sha="2" * 40,
                ),
                [],
            )

    def test_live_pr_head_mismatch_fails(self) -> None:
        with tempfile.TemporaryDirectory() as temp:
            docs = self._tree(Path(temp))
            live = {
                "state": "open",
                "head": {"ref": "feature/unified-capability-catalog-20261216", "sha": "0" * 40},
                "base": {"ref": "main", "sha": MAIN_SHA},
            }
            errors = violations(docs, today=date(2026, 12, 24), max_age_days=3, live_pr=live)
            self.assertTrue(any("live head SHA disagrees" in error for error in errors), errors)

    def test_confirmed_merged_candidate_is_valid_after_mainline_merge(self) -> None:
        with tempfile.TemporaryDirectory() as temp:
            docs = self._tree(Path(temp))
            live = {
                "state": "closed",
                "merged": True,
                "merge_commit_sha": "3" * 40,
                "head": {"ref": "feature/unified-capability-catalog-20261216", "sha": PR_SHA},
                "base": {"ref": "main", "sha": MAIN_SHA},
            }
            self.assertEqual(
                violations(
                    docs,
                    today=date(2026, 12, 24),
                    max_age_days=3,
                    live_pr=live,
                    live_candidate_merge_in_main=True,
                ),
                [],
            )

    def test_closed_unmerged_candidate_fails(self) -> None:
        with tempfile.TemporaryDirectory() as temp:
            docs = self._tree(Path(temp))
            live = {
                "state": "closed",
                "merged": False,
                "head": {"ref": "feature/unified-capability-catalog-20261216", "sha": PR_SHA},
                "base": {"ref": "main", "sha": MAIN_SHA},
            }
            errors = violations(docs, today=date(2026, 12, 24), max_age_days=3, live_pr=live)
            self.assertTrue(any("neither open nor confirmed merged" in error for error in errors), errors)

    def test_integrated_gradle_metadata_fetch_uses_exact_source_sha(self) -> None:
        gradle = 'versionCode = 378\nversionName = "1.10.324"\n'
        encoded = base64.b64encode(gradle.encode("utf-8")).decode("ascii")
        url = f"https://api.github.com/repos/rjmjr69/Nous/contents/AetherAI/app/build.gradle.kts?ref={MAIN_SHA}"
        with patch.object(freshness, "_github_json", return_value={"encoding": "base64", "content": encoded}) as fetch:
            self.assertEqual(freshness.fetch_integrated_gradle_text("rjmjr69/Nous", MAIN_SHA, "token"), gradle)
            fetch.assert_called_once_with(url, "token")

    def test_integrated_gradle_metadata_rejects_unexpected_encoding(self) -> None:
        with patch.object(freshness, "_github_json", return_value={"encoding": "utf-8", "content": "versionCode = 378"}):
            with self.assertRaisesRegex(ValueError, "did not return base64"):
                freshness.fetch_integrated_gradle_text("rjmjr69/Nous", MAIN_SHA, "token")

    def test_manual_dispatch_head_must_match_live_candidate_pr(self) -> None:
        self.assertTrue(dispatch_head_matches_live_pr(PR_SHA, PR_SHA))
        self.assertFalse(dispatch_head_matches_live_pr("0" * 40, PR_SHA))
        self.assertFalse(dispatch_head_matches_live_pr(None, PR_SHA))
        workflow = WORKFLOW.read_text(encoding="utf-8")
        self.assertIn("candidate_head_sha:", workflow)
        self.assertIn("type: string", workflow)

    def test_live_main_divergence_fails_for_pull_request_validation(self) -> None:
        with tempfile.TemporaryDirectory() as temp:
            docs = self._tree(Path(temp))
            errors = violations(
                docs,
                today=date(2026, 12, 24),
                max_age_days=3,
                live_main_sha="0" * 40,
                live_main_descends_from_checkpoint=False,
                require_live_main_match=True,
            )
            self.assertTrue(any("GitHub main is not a descendant" in error for error in errors), errors)

    def test_newer_live_main_is_accepted_when_recorded_checkpoint_is_ancestor(self) -> None:
        with tempfile.TemporaryDirectory() as temp:
            docs = self._tree(Path(temp))
            errors = violations(
                docs,
                today=date(2026, 12, 24),
                max_age_days=3,
                live_main_sha="1" * 40,
                live_main_descends_from_checkpoint=True,
                require_live_main_match=True,
            )
            self.assertFalse(any("GitHub main is not a descendant" in error for error in errors), errors)

    def test_live_main_ancestry_uses_github_compare_merge_base(self) -> None:
        with patch.object(
            freshness,
            "_github_json",
            return_value={"status": "ahead", "merge_base_commit": {"sha": MAIN_SHA}},
        ):
            self.assertTrue(
                freshness.fetch_live_main_descends_from("rjmjr69/Nous", MAIN_SHA, "1" * 40, "token")
            )
        with patch.object(
            freshness,
            "_github_json",
            return_value={"status": "diverged", "merge_base_commit": {"sha": "2" * 40}},
        ):
            self.assertFalse(
                freshness.fetch_live_main_descends_from("rjmjr69/Nous", MAIN_SHA, "1" * 40, "token")
            )

    def test_merged_candidate_requires_merge_commit_on_live_main(self) -> None:
        with tempfile.TemporaryDirectory() as temp:
            docs = self._tree(Path(temp))
            errors = violations(
                docs,
                today=date(2026, 12, 24),
                max_age_days=3,
                live_pr={
                    "state": "closed",
                    "merged": True,
                    "merge_commit_sha": "3" * 40,
                    "head": {"ref": "feature/unified-capability-catalog-20261216", "sha": PR_SHA},
                    "base": {"ref": "main", "sha": MAIN_SHA},
                },
                live_candidate_merge_in_main=False,
            )
            self.assertTrue(any("does not contain the active candidate PR merge commit" in error for error in errors), errors)

    def test_live_workflow_run_must_belong_to_candidate_head(self) -> None:
        with tempfile.TemporaryDirectory() as temp:
            docs = self._tree(Path(temp))
            errors = violations(
                docs,
                today=date(2026, 12, 24),
                max_age_days=3,
                live_pr={
                    "state": "open",
                    "head": {"ref": "feature/unified-capability-catalog-20261216", "sha": PR_SHA},
                    "base": {"ref": "main", "sha": MAIN_SHA},
                },
                live_workflow_runs={"123": {"head_sha": "0" * 40, "pull_requests": [{"number": 210, "head": {"ref": "feature/unified-capability-catalog-20261216", "sha": "0" * 40}, "base": {"ref": "main"}}]}},
                require_live_workflow_runs=True,
            )
            self.assertTrue(any("run 123 belongs to a different head SHA" in error for error in errors), errors)

    def test_historical_sha_cannot_satisfy_active_checkpoint_facts(self) -> None:
        with tempfile.TemporaryDirectory() as temp:
            docs = self._tree(Path(temp))
            (docs / "ACTIVE_HANDOFF.md").write_text(
                "# Live checkpoint — 2026-12-24 current checkpoint\n"
                "This active checkpoint intentionally omits current repository facts.\n"
                "---\n"
                f"Historical section: Main {MAIN_SHA}; PR #210 head {PR_SHA}; Build378; versionName 1.10.324.\n"
            )
            errors = violations(docs, today=date(2026, 12, 24), max_age_days=3)
            self.assertTrue(any("active checkpoint does not match agent-state main SHA" in error for error in errors), errors)

    def test_claimed_success_must_match_live_run_conclusion(self) -> None:
        with tempfile.TemporaryDirectory() as temp:
            docs = self._tree(Path(temp))
            live_pr = {
                "state": "open",
                "head": {"ref": "feature/unified-capability-catalog-20261216", "sha": PR_SHA},
                "base": {"ref": "main", "sha": MAIN_SHA},
            }
            errors = violations(
                docs,
                today=date(2026, 12, 24),
                max_age_days=3,
                live_pr=live_pr,
                live_workflow_runs={"123": {"head_sha": PR_SHA, "pull_requests": [{"number": 210, "head": {"ref": "feature/unified-capability-catalog-20261216", "sha": PR_SHA}, "base": {"ref": "main"}}], "status": "completed", "conclusion": "failure"}},
                require_live_workflow_runs=True,
            )
            self.assertTrue(any("recorded success but live status is completed/failure" in error for error in errors), errors)

    def test_claimed_success_cannot_be_live_in_progress(self) -> None:
        with tempfile.TemporaryDirectory() as temp:
            docs = self._tree(Path(temp))
            live_pr = {
                "state": "open",
                "head": {"ref": "feature/unified-capability-catalog-20261216", "sha": PR_SHA},
                "base": {"ref": "main", "sha": MAIN_SHA},
            }
            errors = violations(
                docs,
                today=date(2026, 12, 24),
                max_age_days=3,
                live_pr=live_pr,
                live_workflow_runs={"123": {"head_sha": PR_SHA, "pull_requests": [{"number": 210, "head": {"ref": "feature/unified-capability-catalog-20261216", "sha": PR_SHA}, "base": {"ref": "main"}}], "status": "in_progress", "conclusion": None}},
                require_live_workflow_runs=True,
            )
            self.assertTrue(any("recorded success but live status is in_progress/None" in error for error in errors), errors)

    def test_success_check_requires_run_id(self) -> None:
        with tempfile.TemporaryDirectory() as temp:
            docs = self._tree(Path(temp))
            state_path = docs / "agent-state.json"
            state = json.loads(state_path.read_text(encoding="utf-8"))
            state["active_integration_candidate"]["checks"][0].pop("run_id")
            state_path.write_text(json.dumps(state))
            live_pr = {
                "state": "open",
                "head": {"ref": "feature/unified-capability-catalog-20261216", "sha": PR_SHA},
                "base": {"ref": "main", "sha": MAIN_SHA},
            }
            errors = violations(
                docs,
                today=date(2026, 12, 24),
                max_age_days=3,
                live_pr=live_pr,
                require_live_workflow_runs=True,
            )
            self.assertTrue(any("claims success without a workflow run ID" in error for error in errors), errors)

    def test_live_workflow_run_exact_candidate_head_passes(self) -> None:
        with tempfile.TemporaryDirectory() as temp:
            docs = self._tree(Path(temp))
            errors = violations(
                docs,
                today=date(2026, 12, 24),
                max_age_days=3,
                live_pr={
                    "state": "open",
                    "head": {"ref": "feature/unified-capability-catalog-20261216", "sha": PR_SHA},
                    "base": {"ref": "main", "sha": MAIN_SHA},
                },
                live_workflow_runs={"123": {"head_sha": PR_SHA, "pull_requests": [{"number": 210, "head": {"ref": "feature/unified-capability-catalog-20261216", "sha": PR_SHA}, "base": {"ref": "main"}}], "status": "completed", "conclusion": "success", "path": ".github/workflows/build.yml"}},
                require_live_workflow_runs=True,
            )
            self.assertEqual(errors, [])


    def test_live_workflow_run_must_belong_to_candidate_pr(self) -> None:
        with tempfile.TemporaryDirectory() as temp:
            docs = self._tree(Path(temp))
            errors = violations(
                docs,
                today=date(2026, 12, 24),
                max_age_days=3,
                live_pr={
                    "state": "open",
                    "head": {"ref": "feature/unified-capability-catalog-20261216", "sha": PR_SHA},
                    "base": {"ref": "main", "sha": MAIN_SHA},
                },
                live_workflow_runs={"123": {
                    "head_sha": PR_SHA,
                    "pull_requests": [{"number": 211, "head": {"ref": "feature/unified-capability-catalog-20261216", "sha": PR_SHA}, "base": {"ref": "main"}}],
                    "status": "completed",
                    "conclusion": "success",
                    "path": ".github/workflows/build.yml",
                }},
                require_live_workflow_runs=True,
            )
            self.assertTrue(any("not associated with candidate PR #210" in error for error in errors), errors)

    def test_live_workflow_run_uses_immutable_run_head_when_pr_advances(self) -> None:
        with tempfile.TemporaryDirectory() as temp:
            docs = self._tree(Path(temp))
            current_pr_head = "0" * 40
            errors = violations(
                docs,
                today=date(2026, 12, 24),
                max_age_days=3,
                live_pr={
                    "state": "open",
                    "head": {"ref": "feature/unified-capability-catalog-20261216", "sha": current_pr_head},
                    "base": {"ref": "main", "sha": MAIN_SHA},
                },
                live_workflow_runs={"123": {
                    "head_sha": PR_SHA,
                    "pull_requests": [{
                        "number": 210,
                        "head": {"ref": "feature/unified-capability-catalog-20261216", "sha": current_pr_head},
                        "base": {"ref": "main"},
                    }],
                    "status": "completed",
                    "conclusion": "success",
                    "path": ".github/workflows/build.yml",
                }},
                require_live_workflow_runs=True,
                skip_candidate_head_match=True,
            )
            self.assertEqual(errors, [])

    def test_build_label_mismatch_fails(self) -> None:
        with tempfile.TemporaryDirectory() as temp:
            docs = self._tree(Path(temp))
            state_path = docs / "agent-state.json"
            state = json.loads(state_path.read_text(encoding="utf-8"))
            state["main_checkpoint"]["latest_integrated_app_build"] = "Build379"
            state_path.write_text(json.dumps(state))
            errors = violations(docs, today=date(2026, 12, 24), max_age_days=3)
            self.assertTrue(any("latest_integrated_app_build disagrees" in error for error in errors), errors)

    def test_build_label_requires_token_boundary(self) -> None:
        with tempfile.TemporaryDirectory() as temp:
            docs = self._tree(Path(temp))
            for name in ("ACTIVE_HANDOFF.md", "ROADMAP.md"):
                path = docs / name
                path.write_text(path.read_text(encoding="utf-8").replace("Build378", "Build3780"), encoding="utf-8")
            errors = violations(docs, today=date(2026, 12, 24), max_age_days=3)
            self.assertTrue(any("integrated build (Build378)" in error for error in errors), errors)

    def test_version_name_requires_complete_numeric_token(self) -> None:
        with tempfile.TemporaryDirectory() as temp:
            docs = self._tree(Path(temp))
            for name in ("ACTIVE_HANDOFF.md", "ROADMAP.md"):
                path = docs / name
                path.write_text(path.read_text(encoding="utf-8").replace("versionName 1.10.324.", "versionName 1.10.324.5"), encoding="utf-8")
            errors = violations(docs, today=date(2026, 12, 24), max_age_days=3)
            self.assertTrue(any("version name (1.10.324)" in error for error in errors), errors)

    def test_active_pr_number_requires_token_boundary(self) -> None:
        with tempfile.TemporaryDirectory() as temp:
            docs = self._tree(Path(temp))
            for name in ("ACTIVE_HANDOFF.md", "ROADMAP.md"):
                path = docs / name
                path.write_text(path.read_text(encoding="utf-8").replace("PR #210 head", "PR #2100 head"), encoding="utf-8")
            errors = violations(docs, today=date(2026, 12, 24), max_age_days=3)
            self.assertTrue(any("active PR (PR #210)" in error for error in errors), errors)

    def test_live_workflow_run_wrong_path_fails(self) -> None:
        with tempfile.TemporaryDirectory() as temp:
            docs = self._tree(Path(temp))
            errors = violations(
                docs,
                today=date(2026, 12, 24),
                max_age_days=3,
                live_pr={
                    "state": "open",
                    "head": {"ref": "feature/unified-capability-catalog-20261216", "sha": PR_SHA},
                    "base": {"ref": "main", "sha": MAIN_SHA},
                },
                live_workflow_runs={"123": {
                    "head_sha": PR_SHA,
                    "pull_requests": [{"number": 210, "head": {"ref": "feature/unified-capability-catalog-20261216", "sha": PR_SHA}, "base": {"ref": "main"}}],
                    "status": "completed",
                    "conclusion": "success",
                    "path": ".github/workflows/docs-hygiene.yml",
                }},
                require_live_workflow_runs=True,
            )
            self.assertTrue(any("workflow path" in error and "does not match" in error for error in errors), errors)

    def test_check_name_cannot_be_relabelled_with_matching_workflow_path(self) -> None:
        with tempfile.TemporaryDirectory() as temp:
            docs = self._tree(Path(temp))
            state_path = docs / "agent-state.json"
            state = json.loads(state_path.read_text(encoding="utf-8"))
            state["active_integration_candidate"]["checks"][0]["workflow_path"] = ".github/workflows/docs-hygiene.yml"
            state_path.write_text(json.dumps(state), encoding="utf-8")
            errors = violations(
                docs,
                today=date(2026, 12, 24),
                max_age_days=3,
                live_pr={
                    "state": "open",
                    "head": {"ref": "feature/unified-capability-catalog-20261216", "sha": PR_SHA},
                    "base": {"ref": "main", "sha": MAIN_SHA},
                },
                live_workflow_runs={"123": {
                    "head_sha": PR_SHA,
                    "pull_requests": [{"number": 210, "head": {"ref": "feature/unified-capability-catalog-20261216", "sha": PR_SHA}, "base": {"ref": "main"}}],
                    "status": "completed",
                    "conclusion": "success",
                    "path": ".github/workflows/docs-hygiene.yml",
                }},
                require_live_workflow_runs=True,
            )
            self.assertTrue(
                any("named 'Android CI' requires workflow path" in error for error in errors),
                errors,
            )

    def test_candidate_version_bump_is_allowed_before_integration(self) -> None:
        with tempfile.TemporaryDirectory() as temp:
            docs = self._tree(Path(temp), version_code=379)
            errors = violations(docs, today=date(2026, 12, 24), max_age_days=3)
            self.assertEqual(errors, [])

    def test_candidate_version_lower_than_integrated_baseline_fails(self) -> None:
        with tempfile.TemporaryDirectory() as temp:
            docs = self._tree(Path(temp), version_code=377)
            errors = violations(docs, today=date(2026, 12, 24), max_age_days=3)
            self.assertTrue(any("candidate versionCode is lower than the integrated baseline" in error for error in errors), errors)


if __name__ == "__main__":
    unittest.main()
