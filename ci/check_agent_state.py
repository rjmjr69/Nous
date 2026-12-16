#!/usr/bin/env python3
"""Validate the durable NOUS agent-resume ledger and its required pointers."""
from __future__ import annotations

import json
import re
import sys
from datetime import datetime, timezone
from pathlib import Path
from typing import Any

SHA40 = re.compile(r"^[0-9a-f]{40}$")
REQUIRED_READS = {
    "AGENTS.md",
    "docs/AGENT_CONTINUITY_PROTOCOL.md",
    "docs/INTEGRATION_ACCEPTANCE_POLICY.md",
    "docs/GUI_RESEARCH_AND_DIRECTION.md",
    "docs/agent-state.json",
    "docs/ROADMAP.md",
    "docs/ACTIVE_HANDOFF.md",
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
    if not isinstance(main.get("latest_integrated_app_build"), str) or not main["latest_integrated_app_build"].strip():
        errors.append("main_checkpoint.latest_integrated_app_build is required")
    if not isinstance(main.get("version_name"), str) or not main["version_name"].strip():
        errors.append("main_checkpoint.version_name is required")
    if type(main.get("version_code")) is not int or main["version_code"] <= 0:
        errors.append("main_checkpoint.version_code must be a positive integer")
    ci = main.get("latest_successful_android_ci")
    if (
        not isinstance(ci, dict)
        or not ci.get("run_id")
        or ci.get("conclusion") != "success"
        or not SHA40.fullmatch(str(ci.get("source_sha", "")))
    ):
        errors.append("main_checkpoint must identify the latest successful main Android CI run and its source SHA")

    artifacts = state.get("mainline_artifacts")
    if not isinstance(artifacts, dict):
        errors.append("mainline_artifacts object is required")
        artifacts = {}
    if not isinstance(artifacts.get("build"), str) or not artifacts["build"].strip():
        errors.append("mainline_artifacts.build is required")
    if not SHA40.fullmatch(str(artifacts.get("source_commit", ""))):
        errors.append("mainline_artifacts.source_commit must be a 40-character SHA")
    if not artifacts.get("workflow_run_id"):
        errors.append("mainline_artifacts.workflow_run_id is required")
    artifact_ids = artifacts.get("artifact_ids")
    if not isinstance(artifact_ids, dict):
        errors.append("mainline_artifacts.artifact_ids must be an object")
    else:
        for key in ("full_lite_apk_archive", "source_archive", "diagnostics", "supply_chain_evidence"):
            if key not in artifact_ids:
                errors.append(f"mainline_artifacts.artifact_ids must include {key} (use null when unknown)")
            elif artifact_ids[key] is not None and not str(artifact_ids[key]).strip():
                errors.append(f"mainline_artifacts.artifact_ids.{key} must be non-empty or null")

    apk_hashes = artifacts.get("apk_sha256")
    if not isinstance(apk_hashes, dict):
        errors.append("mainline_artifacts.apk_sha256 must include explicit Full/Lite values")
    else:
        for key in ("full", "lite"):
            if key not in apk_hashes:
                errors.append(f"mainline_artifacts.apk_sha256 must include {key} (use null when unknown)")
            elif apk_hashes[key] is not None and not re.fullmatch(r"[0-9a-f]{64}", str(apk_hashes[key])):
                errors.append(f"mainline_artifacts.apk_sha256.{key} must be a 64-character lowercase SHA-256 or null")

    package_identity = artifacts.get("package_identity")
    if not isinstance(package_identity, dict):
        errors.append("mainline_artifacts.package_identity must include explicit Full/Lite values")
    else:
        for key in ("full", "lite"):
            if key not in package_identity:
                errors.append(f"mainline_artifacts.package_identity must include {key} (use null when unknown)")
            elif package_identity[key] is not None and (
                not isinstance(package_identity[key], str) or not package_identity[key].strip()
            ):
                errors.append(f"mainline_artifacts.package_identity.{key} must be a non-empty string or null")

    candidate = state.get("active_integration_candidate")
    if not isinstance(candidate, dict):
        errors.append("active_integration_candidate object is required")
        candidate = {}
    if type(candidate.get("pr")) is not int or candidate["pr"] <= 0:
        errors.append("active_integration_candidate.pr must be a positive PR number")
    if not isinstance(candidate.get("branch"), str) or not candidate["branch"].strip():
        errors.append("active_integration_candidate.branch is required")
    if not SHA40.fullmatch(str(candidate.get("code_head_before_ledger_commit", ""))):
        errors.append("active_integration_candidate.code_head_before_ledger_commit must be a 40-character SHA")
    if candidate.get("base") != "main":
        errors.append("active_integration_candidate.base must be main")
    if candidate.get("status") not in {
        "INTEGRATION_CANDIDATE_CHECKS_RUNNING",
        "exact_head_full_lite_and_process_death_running",
        "INTEGRATION_CANDIDATE_CHECKS_PASSED",
        "BLOCKED",
        "MERGED_MAINLINE_VERIFICATION_PENDING",
        "MAINLINE_VERIFIED",
    }:
        errors.append("active_integration_candidate.status must use an allowed evidence state")
    if not SHA40.fullmatch(str(candidate.get("head_sha", ""))):
        errors.append("active_integration_candidate.head_sha must be a 40-character SHA")
    if not SHA40.fullmatch(str(candidate.get("base_sha", ""))):
        errors.append("active_integration_candidate.base_sha must be a 40-character SHA")
    ahead_behind = candidate.get("ahead_behind")
    if not isinstance(ahead_behind, dict) or any(
        type(ahead_behind.get(key)) is not int or ahead_behind[key] < 0 for key in ("ahead", "behind")
    ):
        errors.append("active_integration_candidate.ahead_behind must include non-negative ahead and behind counts")
    checks = candidate.get("checks")
    if not isinstance(checks, list) or not checks:
        errors.append("active_integration_candidate.checks must list exact-head check evidence")
    else:
        for index, check_item in enumerate(checks):
            if not isinstance(check_item, dict) or not check_item.get("name") or check_item.get("status") not in {
                "success", "failure", "in_progress", "queued", "pending", "unverified", "not_required"
            }:
                errors.append(f"active_integration_candidate.checks[{index}] needs name and an allowed status")
                continue
            if check_item["status"] not in {"unverified", "not_required"}:
                check_sha = check_item.get("head_sha")
                if not SHA40.fullmatch(str(check_sha or "")) or check_sha != candidate.get("head_sha"):
                    errors.append(
                        f"active_integration_candidate.checks[{index}] must identify the exact candidate head SHA"
                    )
    if not isinstance(candidate.get("owner_gates"), list):
        errors.append("active_integration_candidate.owner_gates must be a list")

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
            for required in ("branch", "pr", "head", "base_sha", "ahead_behind", "checks", "owner_gates"):
                if required not in workstream:
                    errors.append(f"other_workstreams[{index}] must include {required} (explicit null is allowed)")
            if workstream.get("head") is not None and not SHA40.fullmatch(str(workstream["head"])):
                errors.append(f"other_workstreams[{index}].head must be a SHA or null")
            if workstream.get("base_sha") is not None and not SHA40.fullmatch(str(workstream["base_sha"])):
                errors.append(f"other_workstreams[{index}].base_sha must be a SHA or null")
            if workstream.get("ahead_behind") is not None:
                counts = workstream["ahead_behind"]
                if not isinstance(counts, dict) or any(
                    type(counts.get(key)) is not int or counts[key] < 0 for key in ("ahead", "behind")
                ):
                    errors.append(f"other_workstreams[{index}].ahead_behind must be counts or null")
            if not isinstance(workstream.get("checks"), list) or not isinstance(workstream.get("owner_gates"), list):
                errors.append(f"other_workstreams[{index}] checks and owner_gates must be lists")
            elif workstream.get("head") is not None and not any(
                marker in str(workstream.get("status", "")).lower()
                for marker in ("closed", "superseded")
            ):
                for check_index, check_item in enumerate(workstream["checks"]):
                    if not isinstance(check_item, dict) or not check_item.get("name") or check_item.get("status") not in {
                        "success", "failure", "in_progress", "queued", "pending", "unverified", "not_required"
                    }:
                        errors.append(
                            f"other_workstreams[{index}].checks[{check_index}] needs name and an allowed status"
                        )
                        continue
                    if check_item["status"] not in {"unverified", "not_required"}:
                        if check_item.get("head_sha") != workstream["head"]:
                            errors.append(
                                f"other_workstreams[{index}].checks[{check_index}] must identify the exact workstream head SHA"
                            )

    registry = state.get("process_registry")
    if not isinstance(registry, list):
        errors.append("process_registry must be a list of recoverable external process records")
    else:
        seen_processes: set[tuple[str, str]] = set()
        allowed_process_statuses = {
            "queued", "waiting", "in_progress", "completed", "success",
            "failure", "cancelled", "superseded_by_docs_sync", "expired",
        }
        for index, process in enumerate(registry):
            if not isinstance(process, dict):
                errors.append(f"process_registry[{index}] must be an object")
                continue
            kind = process.get("kind")
            if not isinstance(kind, str) or not kind.strip():
                errors.append(f"process_registry[{index}].kind is required")
            identifier = process.get("id", process.get("run_id"))
            if identifier is None or not str(identifier).strip():
                errors.append(f"process_registry[{index}] needs a stable run/task identifier")
            else:
                identity = (str(kind), str(identifier))
                if identity in seen_processes:
                    errors.append(f"process_registry[{index}] duplicates process identifier {identity[1]}")
                seen_processes.add(identity)
            status = process.get("status")
            if status not in allowed_process_statuses:
                errors.append(f"process_registry[{index}].status is not a recognized recoverable state")
            head_sha = process.get("head_sha")
            if head_sha is not None and not SHA40.fullmatch(str(head_sha)):
                errors.append(f"process_registry[{index}].head_sha must be a 40-character SHA or null")
            job_ids = process.get("job_ids")
            job_id = process.get("job_id")
            if job_ids is not None and (
                not isinstance(job_ids, list)
                or any(item is None or not str(item).strip() for item in job_ids)
            ):
                errors.append(f"process_registry[{index}].job_ids must be a list of stable job identifiers")
            if process.get("kind") in {"github_actions", "github_actions_job"}:
                if job_id is None and not job_ids:
                    errors.append(f"process_registry[{index}] GitHub Actions record needs a job identifier")
                if not process.get("branch"):
                    errors.append(f"process_registry[{index}] GitHub Actions record needs its branch")
            for timestamp_field in ("started_at", "last_checked_at"):
                timestamp_value = process.get(timestamp_field)
                if not isinstance(timestamp_value, str) or not timestamp_value.strip():
                    errors.append(f"process_registry[{index}].{timestamp_field} is required")
                    continue
                try:
                    parsed_timestamp = datetime.fromisoformat(timestamp_value.replace("Z", "+00:00"))
                except ValueError:
                    errors.append(f"process_registry[{index}].{timestamp_field} must be an ISO-8601 UTC timestamp")
                    continue
                if parsed_timestamp.tzinfo is None or parsed_timestamp.utcoffset() != timezone.utc.utcoffset(parsed_timestamp):
                    errors.append(f"process_registry[{index}].{timestamp_field} must be an ISO-8601 UTC timestamp")
            if not isinstance(process.get("next_action"), str) or not process["next_action"].strip():
                errors.append(f"process_registry[{index}].next_action is required")

    completed = state.get("last_completed")
    if not isinstance(completed, dict) or not isinstance(completed.get("action"), str) or not completed["action"].strip():
        errors.append("last_completed.action is required")
    elif not isinstance(completed.get("evidence"), list) or not completed["evidence"]:
        errors.append("last_completed.evidence must list an exact commit, run or artifact reference")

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
