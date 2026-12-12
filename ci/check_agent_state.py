#!/usr/bin/env python3
"""Validate the durable NOUS agent-resume ledger and its required pointers."""
from __future__ import annotations

import json
import re
import sys
from datetime import datetime
from pathlib import Path
from typing import Any

SHA40 = re.compile(r"^[0-9a-f]{40}$")
REQUIRED_READS = {
    "AGENTS.md",
    "docs/AGENT_CONTINUITY_PROTOCOL.md",
    "docs/INTEGRATION_ACCEPTANCE_POLICY.md",
    "docs/GUI_RESEARCH_AND_DIRECTION.md",
    "docs/agent-state.json",
    "docs/NOUS_UNIVERSAL_ASSISTANT_ROADMAP.md",
}


def validate_state(state: dict[str, Any], repo_root: Path | None = None) -> list[str]:
    errors: list[str] = []
    if state.get("schema_version") != 1:
        errors.append("schema_version must equal 1")
    if state.get("repository") != "rjmjr69/Nous":
        errors.append("repository must be rjmjr69/Nous")
    if state.get("default_branch") != "main":
        errors.append("default_branch must be main")

    timestamp = state.get("updated_at_utc")
    try:
        parsed = datetime.fromisoformat(str(timestamp).replace("Z", "+00:00"))
        if parsed.tzinfo is None:
            errors.append("updated_at_utc must include a UTC offset")
        elif parsed.utcoffset().total_seconds() != 0:
            errors.append("updated_at_utc must be UTC")
    except (TypeError, ValueError):
        errors.append("updated_at_utc must be an ISO-8601 UTC timestamp")

    authority = state.get("authority")
    if not isinstance(authority, dict):
        errors.append("authority object is required")
        authority = {}
    required_reads = authority.get("required_reads")
    if not isinstance(required_reads, list):
        errors.append("authority.required_reads must be a list")
    else:
        missing = sorted(REQUIRED_READS - set(required_reads))
        if missing:
            errors.append("authority.required_reads missing: " + ", ".join(missing))
    if not isinstance(authority.get("rule"), str) or not authority["rule"].strip():
        errors.append("authority.rule must explain the resume-first requirement")

    main = state.get("main_checkpoint")
    if not isinstance(main, dict):
        errors.append("main_checkpoint object is required")
        main = {}
    if not SHA40.fullmatch(str(main.get("latest_observed_main_sha", ""))):
        errors.append("main_checkpoint.latest_observed_main_sha must be a 40-character commit SHA")
    if not SHA40.fullmatch(str(main.get("app_source_sha", ""))):
        errors.append("main_checkpoint.app_source_sha must be a 40-character commit SHA")
    ci = main.get("latest_successful_android_ci")
    if not isinstance(ci, dict) or not ci.get("run_id") or ci.get("conclusion") != "success":
        errors.append("main_checkpoint must identify the latest successful main Android CI run")

    candidate = state.get("active_integration_candidate")
    if not isinstance(candidate, dict):
        errors.append("active_integration_candidate object is required")
        candidate = {}
    if not isinstance(candidate.get("pr"), int) or candidate["pr"] <= 0:
        errors.append("active_integration_candidate.pr must be a positive PR number")
    if not isinstance(candidate.get("branch"), str) or not candidate["branch"].strip():
        errors.append("active_integration_candidate.branch is required")
    if not SHA40.fullmatch(str(candidate.get("code_head_before_ledger_commit", ""))):
        errors.append("active_integration_candidate.code_head_before_ledger_commit must be a 40-character SHA")
    if candidate.get("base") != "main":
        errors.append("active_integration_candidate.base must be main")
    if candidate.get("status") not in {
        "INTEGRATION_CANDIDATE_CHECKS_RUNNING",
        "INTEGRATION_CANDIDATE_CHECKS_PASSED",
        "BLOCKED",
        "MERGED_MAINLINE_VERIFICATION_PENDING",
        "MAINLINE_VERIFIED",
    }:
        errors.append("active_integration_candidate.status must use an allowed evidence state")

    next_action = state.get("next_action")
    if not isinstance(next_action, str) or len(next_action.strip()) < 30:
        errors.append("next_action must be a concrete, executable instruction")

    workstreams = state.get("other_workstreams")
    if not isinstance(workstreams, list):
        errors.append("other_workstreams must be a list")
    else:
        for index, workstream in enumerate(workstreams):
            if not isinstance(workstream, dict):
                errors.append(f"other_workstreams[{index}] must be an object")
                continue
            if not workstream.get("status") or not workstream.get("next"):
                errors.append(f"other_workstreams[{index}] needs status and next action")

    if repo_root is not None:
        for relative in REQUIRED_READS:
            if not (repo_root / relative).is_file():
                errors.append(f"required continuity document is missing: {relative}")

    return errors


def main() -> int:
    root = Path(__file__).resolve().parents[1]
    state_path = root / "docs" / "agent-state.json"
    try:
        state = json.loads(state_path.read_text(encoding="utf-8"))
    except (OSError, json.JSONDecodeError) as exc:
        print(f"Agent continuity ledger could not be read: {exc}", file=sys.stderr)
        return 2
    errors = validate_state(state, root)
    if errors:
        print("NOUS agent continuity validation FAILED:")
        for error in errors:
            print(f"- {error}")
        return 1
    candidate = state["active_integration_candidate"]
    print(
        "NOUS agent continuity validation PASSED: "
        f"main={state['main_checkpoint']['latest_observed_main_sha'][:8]} "
        f"active_pr=#{candidate['pr']} branch={candidate['branch']} "
        f"next_action_present=yes"
    )
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
