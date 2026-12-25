#!/usr/bin/env python3
"""Regression tests for the NOUS agent continuity ledger gate."""
import subprocess
import sys
import unittest
from pathlib import Path

from check_agent_state import validate_state

VALID = {
    "schema_version": 1,
    "updated_at_utc": "2026-12-12T20:40:00Z",
    "repository": "rjmjr69/Nous",
    "default_branch": "main",
    "authority": {
        "required_reads": [
            "AGENTS.md",
            "docs/AGENT_CONTINUITY_PROTOCOL.md",
            "docs/INTEGRATION_ACCEPTANCE_POLICY.md",
            "docs/GUI_RESEARCH_AND_DIRECTION.md",
            "docs/agent-state.json",
            "docs/ROADMAP.md",
            "docs/ACTIVE_HANDOFF.md",
        ],
        "rule": "Resume from the exact ledger action after checking live refs.",
    },
    "main_checkpoint": {
        "latest_observed_main_sha": "a" * 40,
        "app_source_sha": "b" * 40,
        "latest_integrated_app_build": "Build376",
        "version_name": "1.10.322",
        "version_code": 335,
        "latest_successful_android_ci": {"run_id": "123", "source_sha": "b" * 40, "conclusion": "success"},
    },
    "mainline_artifacts": {
        "build": "Build376",
        "workflow_run_id": "123",
        "source_commit": "b" * 40,
        "artifact_ids": {
            "full_lite_apk_archive": None,
            "source_archive": None,
            "diagnostics": None,
            "supply_chain_evidence": None,
        },
        "apk_sha256": {"full": None, "lite": None},
        "package_identity": {"full": "com.aetherai.app", "lite": "com.aetherai.app.lite"},
    },
    "active_integration_candidate": {
        "pr": 166,
        "branch": "integration/build377-security-p0",
        "code_head_before_ledger_commit": "c" * 40,
        "head_sha": "c" * 40,
        "base": "main",
        "base_sha": "a" * 40,
        "ahead_behind": {"ahead": 2, "behind": 0},
        "checks": [{"name": "Android CI", "status": "in_progress", "head_sha": "c" * 40}],
        "owner_gates": ["physical device acceptance pending"],
        "status": "INTEGRATION_CANDIDATE_CHECKS_RUNNING",
    },
    "process_registry": [],
    "other_workstreams": [{
        "status": "open_stale",
        "next": "Reconcile after integration.",
        "branch": None,
        "pr": None,
        "head": None,
        "base_sha": None,
        "ahead_behind": None,
        "checks": [],
        "owner_gates": [],
    }],
    "last_completed": {
        "action": "Validated resume ledger fixture requirements.",
        "evidence": ["commit:" + "d" * 40],
    },
    "next_action": "Inspect exact-head CI and review findings on the active candidate, then merge only after every gate passes.",
}


class AgentStateValidationTest(unittest.TestCase):
    def test_valid_resume_ledger_passes(self):
        self.assertEqual(validate_state(VALID), [])

    def test_live_exact_head_full_lite_and_process_death_status_is_allowed(self):
        state = {**VALID, "active_integration_candidate": {
            **VALID["active_integration_candidate"],
            "status": "exact_head_full_lite_and_process_death_running",
        }}
        self.assertEqual(validate_state(state), [])


    def test_missing_next_action_fails(self):
        state = dict(VALID)
        state.pop("next_action")
        self.assertTrue(any("next_action" in error for error in validate_state(state)))

    def test_invalid_main_sha_fails(self):
        state = dict(VALID)
        state["main_checkpoint"] = dict(VALID["main_checkpoint"], latest_observed_main_sha="stale")
        self.assertTrue(any("latest_observed_main_sha" in error for error in validate_state(state)))

    def test_missing_mandatory_read_pointer_fails(self):
        state = dict(VALID)
        state["authority"] = dict(VALID["authority"], required_reads=["AGENTS.md"])
        self.assertTrue(any("required_reads missing" in error for error in validate_state(state)))

    def test_timezone_naive_timestamp_fails(self):
        state = dict(VALID)
        state["updated_at_utc"] = "2026-12-12T20:40:00"
        self.assertTrue(any("UTC offset" in error for error in validate_state(state)))

    def test_stale_completed_check_sha_fails(self):
        state = {**VALID, "active_integration_candidate": {**VALID["active_integration_candidate"]}}
        state["active_integration_candidate"]["checks"] = [
            {"name": "Android CI", "status": "success", "head_sha": "d" * 40}
        ]
        self.assertTrue(any("exact candidate head SHA" in error for error in validate_state(state)))

    def test_completed_check_without_head_sha_fails(self):
        state = {**VALID, "active_integration_candidate": {**VALID["active_integration_candidate"]}}
        state["active_integration_candidate"]["checks"] = [
            {"name": "Android CI", "status": "success"}
        ]
        self.assertTrue(any("exact candidate head SHA" in error for error in validate_state(state)))

    def test_boolean_values_are_rejected_for_integer_fields(self):
        for value in (True, False):
            state = {**VALID, "main_checkpoint": {**VALID["main_checkpoint"], "version_code": value}}
            self.assertTrue(any("version_code must be a positive integer" in e for e in validate_state(state)))
            state = {**VALID, "active_integration_candidate": {**VALID["active_integration_candidate"], "pr": value}}
            self.assertTrue(any("pr must be a positive PR number" in e for e in validate_state(state)))
            state = {**VALID, "active_integration_candidate": {
                **VALID["active_integration_candidate"], "ahead_behind": {"ahead": value, "behind": 0}
            }}
            self.assertTrue(any("ahead_behind" in e for e in validate_state(state)))

    def test_active_workstream_checks_must_match_its_exact_head(self):
        state = {**VALID, "other_workstreams": [{
            "status": "open_active",
            "next": "Continue after exact-head checks.",
            "branch": "feature/active",
            "pr": 123,
            "head": "d" * 40,
            "base_sha": "a" * 40,
            "ahead_behind": {"ahead": 1, "behind": 0},
            "checks": [{"name": "Android CI", "status": "success", "head_sha": "c" * 40}],
            "owner_gates": [],
        }]}
        self.assertTrue(any("exact workstream head SHA" in e for e in validate_state(state)))

    def test_closed_workstream_may_keep_historical_check_sha(self):
        state = {**VALID, "other_workstreams": [{
            "status": "closed_unmerged_superseded",
            "next": "Keep historical evidence.",
            "branch": "feature/closed",
            "pr": 123,
            "head": "d" * 40,
            "base_sha": "a" * 40,
            "ahead_behind": {"ahead": 1, "behind": 0},
            "checks": [{"name": "Old Android CI", "status": "success", "head_sha": "c" * 40}],
            "owner_gates": [],
        }]}
        self.assertEqual(validate_state(state), [])

    def test_process_registry_requires_stable_identifiers_and_next_action(self):
        state = {**VALID, "process_registry": [{
            "kind": "github_actions",
            "id": "49447989823",
            "branch": "security/credential-commit-durability-20261214",
            "head_sha": "e" * 40,
            "job_ids": ["152214098680"],
            "status": "in_progress",
            "started_at": "2026-12-16T02:00:00Z",
            "last_checked_at": "2026-12-16T02:01:00Z",
            "next_action": "Poll the exact job and inspect logs if it fails.",
        }]}
        self.assertEqual(validate_state(state), [])

    def test_process_registry_requires_timezone_aware_timestamps(self):
        entry = {
            "kind": "github_actions",
            "id": "49447989823",
            "branch": "security/credential-commit-durability-20261214",
            "head_sha": "e" * 40,
            "job_ids": ["152214098680"],
            "status": "in_progress",
            "started_at": "2026-12-16T02:00:00Z",
            "last_checked_at": "2026-12-16T02:01:00Z",
            "next_action": "Poll the exact job.",
        }
        self.assertEqual(validate_state({**VALID, "process_registry": [entry]}), [])
        for field in ("started_at", "last_checked_at"):
            missing = dict(entry)
            missing.pop(field)
            self.assertTrue(any(f"process_registry[0].{field} is required" in error
                                for error in validate_state({**VALID, "process_registry": [missing]})))
        naive = dict(entry, started_at="2026-12-16T02:00:00")
        self.assertTrue(any("started_at must be an ISO-8601 UTC timestamp" in error
                            for error in validate_state({**VALID, "process_registry": [naive]})))

    def test_process_registry_rejects_missing_job_identifier(self):
        state = {**VALID, "process_registry": [{
            "kind": "github_actions",
            "id": "49447989823",
            "branch": "security/credential-commit-durability-20261214",
            "head_sha": "e" * 40,
            "status": "in_progress",
            "next_action": "Poll the exact job.",
        }]}
        self.assertTrue(any("needs a job identifier" in error for error in validate_state(state)))

    def test_process_registry_rejects_invalid_head_sha_and_duplicate_run(self):
        entry = {
            "kind": "github_actions",
            "id": "49447989823",
            "branch": "security/credential-commit-durability-20261214",
            "head_sha": "invalid",
            "job_ids": ["152214098680"],
            "status": "in_progress",
            "next_action": "Poll the exact job.",
        }
        state = {**VALID, "process_registry": [entry, dict(entry)]}
        errors = validate_state(state)
        self.assertTrue(any("head_sha" in error for error in errors))
        self.assertTrue(any("duplicates process identifier" in error for error in errors))

    def test_workstream_without_next_action_fails(self):
        state = dict(VALID)
        state["other_workstreams"] = [{"status": "open"}]
        self.assertTrue(any("needs status and next action" in error for error in validate_state(state)))


    def test_missing_apk_hash_or_package_identity_fails(self):
        state = {**VALID, "mainline_artifacts": {**VALID["mainline_artifacts"]}}
        state["mainline_artifacts"].pop("apk_sha256")
        self.assertTrue(any("apk_sha256" in error for error in validate_state(state)))
        state = {**VALID, "mainline_artifacts": {**VALID["mainline_artifacts"]}}
        state["mainline_artifacts"].pop("package_identity")
        self.assertTrue(any("package_identity" in error for error in validate_state(state)))

    def test_invalid_apk_digest_fails_but_explicit_unknown_is_valid(self):
        state = {**VALID, "mainline_artifacts": {**VALID["mainline_artifacts"]}}
        state["mainline_artifacts"]["apk_sha256"] = {"full": "bad", "lite": None}
        self.assertTrue(any("64-character lowercase SHA-256" in error for error in validate_state(state)))


    def test_autonomous_engineering_worker_publisher_contract(self):
        contract = Path(__file__).with_name("test_nous_autonomous_engineering_workflow.py")
        if not contract.is_file():
            self.skipTest("autonomous engineering worker contract is not present on this branch")
        result = subprocess.run(
            [sys.executable, str(contract)],
            cwd=Path(__file__).resolve().parents[1],
            capture_output=True,
            text=True,
            timeout=60,
            check=False,
        )
        self.assertEqual(result.returncode, 0, result.stdout + result.stderr)


if __name__ == "__main__":
    unittest.main()
