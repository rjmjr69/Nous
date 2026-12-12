#!/usr/bin/env python3
"""Regression tests for the NOUS agent continuity ledger gate."""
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
            "docs/NOUS_UNIVERSAL_ASSISTANT_ROADMAP.md",
        ],
        "rule": "Resume from the exact ledger action after checking live refs.",
    },
    "main_checkpoint": {
        "latest_observed_main_sha": "a" * 40,
        "app_source_sha": "b" * 40,
        "latest_successful_android_ci": {"run_id": "123", "conclusion": "success"},
    },
    "active_integration_candidate": {
        "pr": 166,
        "branch": "integration/build377-security-p0",
        "code_head_before_ledger_commit": "c" * 40,
        "base": "main",
        "status": "INTEGRATION_CANDIDATE_CHECKS_RUNNING",
    },
    "other_workstreams": [{"status": "open_stale", "next": "Reconcile after integration."}],
    "next_action": "Inspect exact-head CI and review findings on the active candidate, then merge only after every gate passes.",
}


class AgentStateValidationTest(unittest.TestCase):
    def test_valid_resume_ledger_passes(self):
        self.assertEqual(validate_state(VALID), [])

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

    def test_workstream_without_next_action_fails(self):
        state = dict(VALID)
        state["other_workstreams"] = [{"status": "open"}]
        self.assertTrue(any("needs status and next action" in error for error in validate_state(state)))


if __name__ == "__main__":
    unittest.main()
