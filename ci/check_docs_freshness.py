#!/usr/bin/env python3
"""Fail when active NOUS checkpoints are stale or disagree with live GitHub facts."""
from __future__ import annotations

import argparse
import base64
import json
import os
import re
import subprocess
import sys
import urllib.error
import urllib.request
from datetime import date, datetime, timezone
from pathlib import Path
from typing import Any

DATE = r"(20\d{2}-\d{2}-\d{2})"
CHECKPOINTS = {
    "docs/ACTIVE_HANDOFF.md": re.compile(rf"^# Live checkpoint\s*[—-]\s*{DATE}"),
    "docs/ROADMAP.md": re.compile(rf"^# Live integration update\s*[—-]\s*{DATE}"),
}
EXPECTED_WORKFLOW_PATHS = {
    "Android CI": ".github/workflows/build.yml",
    "Android Full/Lite CI": ".github/workflows/build.yml",
    "Process-death": ".github/workflows/agent-process-death.yml",
    "Process-death/no-replay": ".github/workflows/agent-process-death.yml",
    "Docs Hygiene": ".github/workflows/docs-hygiene.yml",
    "Docs hygiene": ".github/workflows/docs-hygiene.yml",
    "Agent Continuity": ".github/workflows/agent-continuity.yml",
    "Release validation": ".github/workflows/release-validation.yml",
    "Release workflow validation": ".github/workflows/release-validation.yml",
}


def _first_checkpoint_date(path: Path, pattern: re.Pattern[str]) -> tuple[date | None, int | None, str | None]:
    try:
        lines = path.read_text(encoding="utf-8").splitlines()
    except OSError as exc:
        return None, None, str(exc)
    for number, line in enumerate(lines[:30], start=1):
        match = pattern.match(line)
        if match:
            try:
                return date.fromisoformat(match.group(1)), number, None
            except ValueError:
                return None, number, "checkpoint heading contains an invalid ISO date"
    return None, None, "no dated live checkpoint heading found in the first 30 lines"


def _active_checkpoint_block(content: str, pattern: re.Pattern[str]) -> str:
    """Return only the current top checkpoint, excluding historical sections."""
    lines = content.splitlines()
    start = next((index for index, line in enumerate(lines[:30]) if pattern.match(line)), None)
    if start is None:
        return ""
    end = len(lines)
    for index in range(start + 1, len(lines)):
        if lines[index].strip() == "---" or re.match(r"^#\s", lines[index]):
            end = index
            break
    return "\n".join(lines[start:end])


def _line_of(path: Path, token: str) -> int:
    try:
        for number, line in enumerate(path.read_text(encoding="utf-8").splitlines(), start=1):
            if token in line:
                return number
    except OSError:
        pass
    return 1


def _contains_exact_fact(label: str, value: str, content: str) -> bool:
    """Match a complete active-checkpoint token, never a numeric/version prefix."""
    escaped = re.escape(value)
    if label in {"main SHA", "active PR head SHA", "active PR", "integrated build"}:
        pattern = rf"(?<![A-Za-z0-9]){escaped}(?![A-Za-z0-9])"
    elif label == "version name":
        pattern = rf"(?<![A-Za-z0-9_-]){escaped}(?![A-Za-z0-9_-]|\.\d)"
    else:
        pattern = rf"(?<![A-Za-z0-9]){escaped}(?![A-Za-z0-9])"
    return re.search(pattern, content) is not None


def _gradle_version_metadata(gradle: str) -> tuple[int | None, str | None]:
    code_match = re.search(r"\bversionCode\s*=\s*(\d+)", gradle)
    name_match = re.search(r'\bversionName\s*=\s*"([^"]+)"', gradle)
    return (
        int(code_match.group(1)) if code_match else None,
        name_match.group(1) if name_match else None,
    )


def _github_json(url: str, token: str) -> dict[str, Any]:
    request = urllib.request.Request(
        url,
        headers={
            "Accept": "application/vnd.github+json",
            "Authorization": f"Bearer {token}",
            "X-GitHub-Api-Version": "2022-11-28",
        },
    )
    with urllib.request.urlopen(request, timeout=15) as response:
        payload = json.loads(response.read().decode("utf-8"))
    if not isinstance(payload, dict):
        raise ValueError("GitHub returned a non-object API response")
    return payload


def fetch_integrated_gradle_text(repository: str, source_sha: str, token: str) -> str:
    """Fetch the integrated build metadata by immutable commit SHA.

    The docs workflow uses a shallow checkout, so git-show cannot be relied on
    to find an older integrated source commit. The Contents API resolves the
    exact file at the supplied immutable SHA without fetching repository history.
    """
    payload = _github_json(
        f"https://api.github.com/repos/{repository}/contents/AetherAI/app/build.gradle.kts?ref={source_sha}",
        token,
    )
    encoded = payload.get("content")
    if payload.get("encoding") != "base64" or not isinstance(encoded, str):
        raise ValueError(f"GitHub did not return base64 Gradle content at {source_sha}")
    try:
        return base64.b64decode(encoded).decode("utf-8")
    except (ValueError, UnicodeDecodeError) as exc:
        raise ValueError(f"GitHub returned invalid Gradle content at {source_sha}") from exc


def fetch_live_pull_request(repository: str, number: int, token: str) -> dict[str, Any]:
    return _github_json(f"https://api.github.com/repos/{repository}/pulls/{number}", token)


def fetch_live_main_sha(repository: str, token: str) -> str:
    payload = _github_json(f"https://api.github.com/repos/{repository}/git/ref/heads/main", token)
    target = payload.get("object") if isinstance(payload.get("object"), dict) else {}
    sha = target.get("sha")
    if not isinstance(sha, str) or len(sha) != 40:
        raise ValueError("GitHub returned an invalid main branch SHA")
    return sha


def fetch_live_main_descends_from(
    repository: str,
    ancestor_sha: str,
    descendant_sha: str,
    token: str,
) -> bool:
    """Return whether ancestor_sha is an ancestor of descendant_sha on GitHub."""
    if not re.fullmatch(r"[0-9a-fA-F]{40}", ancestor_sha):
        raise ValueError("Recorded main checkpoint is not a full commit SHA")
    if not re.fullmatch(r"[0-9a-fA-F]{40}", descendant_sha):
        raise ValueError("Live main ref is not a full commit SHA")
    if ancestor_sha == descendant_sha:
        return True
    comparison = _github_json(
        f"https://api.github.com/repos/{repository}/compare/{ancestor_sha}...{descendant_sha}",
        token,
    )
    merge_base = comparison.get("merge_base_commit")
    merge_base_sha = merge_base.get("sha") if isinstance(merge_base, dict) else None
    return comparison.get("status") == "ahead" and merge_base_sha == ancestor_sha


def fetch_live_workflow_run(repository: str, run_id: str, token: str) -> dict[str, Any]:
    return _github_json(f"https://api.github.com/repos/{repository}/actions/runs/{run_id}", token)


def dispatch_head_matches_live_pr(dispatch_head_sha: str | None, live_pr_head_sha: str | None) -> bool:
    """Require an explicit workflow-dispatch SHA to equal the live candidate PR head."""
    return (
        isinstance(dispatch_head_sha, str)
        and re.fullmatch(r"[0-9a-fA-F]{40}", dispatch_head_sha) is not None
        and isinstance(live_pr_head_sha, str)
        and dispatch_head_sha == live_pr_head_sha
    )


def should_require_live_main_match(event_name: str | None) -> bool:
    """Only PR validation can compare current main to a committed ledger.

    A main-push workflow cannot know its resulting commit SHA from inside that
    same commit, so requiring equality there would make every main push fail.
    """
    return event_name == "pull_request"

def violations(
    docs: Path,
    *,
    today: date | None = None,
    max_age_days: int = 3,
    live_pr: dict[str, Any] | None = None,
    live_main_sha: str | None = None,
    live_main_descends_from_checkpoint: bool | None = None,
    live_candidate_merge_in_main: bool | None = None,
    live_workflow_runs: dict[str, dict[str, Any]] | None = None,
    require_live_main_match: bool = False,
    require_live_workflow_runs: bool = False,
    require_integrated_source_metadata: bool = False,
    integrated_gradle_text: str | None = None,
    skip_candidate_head_match: bool = False,
    event_pr_number: int | None = None,
    event_pr_head_sha: str | None = None,
) -> list[str]:
    """Return stale, future-dated, missing, or inconsistent active checkpoint errors."""
    today = today or datetime.now(timezone.utc).date()
    errors: list[str] = []
    dates: dict[str, tuple[date, int]] = {}
    markdown: dict[str, str] = {}

    for relative, pattern in CHECKPOINTS.items():
        path = docs / Path(relative).name
        checkpoint, line, error = _first_checkpoint_date(path, pattern)
        try:
            raw_markdown = path.read_text(encoding="utf-8")
            markdown[relative] = _active_checkpoint_block(raw_markdown, pattern)
        except OSError:
            markdown[relative] = ""
        if error or checkpoint is None or line is None:
            errors.append(f"{relative}: {error or 'missing live checkpoint date'}")
            continue
        dates[relative] = (checkpoint, line)
        age = (today - checkpoint).days
        if age < 0:
            errors.append(f"{relative}:{line}: live checkpoint date {checkpoint.isoformat()} is in the future")
        elif age > max_age_days:
            errors.append(
                f"{relative}:{line}: live checkpoint is {age} days old "
                f"(maximum {max_age_days}); refresh the active checkpoint"
            )

    state_path = docs / "agent-state.json"
    state_loaded = False
    try:
        state = json.loads(state_path.read_text(encoding="utf-8"))
        state_loaded = True
    except (OSError, json.JSONDecodeError) as exc:
        errors.append(f"docs/agent-state.json: cannot read valid JSON ({exc})")
        state = None

    if not isinstance(state, dict):
        if state_loaded:
            errors.append("docs/agent-state.json: top-level JSON value must be an object")
        return errors

    raw_timestamp = state.get("updated_at_utc")
    try:
        parsed = datetime.fromisoformat(str(raw_timestamp).replace("Z", "+00:00"))
        if parsed.tzinfo is None or parsed.utcoffset() != timezone.utc.utcoffset(parsed):
            raise ValueError("timestamp must include UTC offset")
        state_date = parsed.astimezone(timezone.utc).date()
        age = (today - state_date).days
        if age < 0:
            errors.append("docs/agent-state.json: updated_at_utc is in the future")
        elif age > max_age_days:
            errors.append(
                f"docs/agent-state.json: updated_at_utc is {age} days old "
                f"(maximum {max_age_days}); refresh the active ledger"
            )
        dates["docs/agent-state.json"] = (state_date, 1)
    except (TypeError, ValueError):
        errors.append("docs/agent-state.json: updated_at_utc must be a valid ISO-8601 UTC timestamp")

    if len(dates) == 3 and len({value[0] for value in dates.values()}) != 1:
        detail = ", ".join(f"{name}={value[0].isoformat()}" for name, value in dates.items())
        errors.append(f"active checkpoint dates disagree across handoff, roadmap and agent-state: {detail}")

    main = state.get("main_checkpoint")
    candidate = state.get("active_integration_candidate")
    if not isinstance(main, dict):
        errors.append("docs/agent-state.json: main_checkpoint object is missing")
        main = {}
    if not isinstance(candidate, dict):
        errors.append("docs/agent-state.json: active_integration_candidate object is missing")
        candidate = {}

    facts = (
        ("main SHA", str(main.get("latest_observed_main_sha", ""))),
        ("active PR", f"PR #{candidate.get('pr', '')}"),
        ("active PR head SHA", str(candidate.get("head_sha", ""))),
        ("integrated build", str(main.get("latest_integrated_app_build", ""))),
        ("version name", str(main.get("version_name", ""))),
    )
    for relative, content in markdown.items():
        path = docs / Path(relative).name
        for label, value in facts:
            if not value.strip() or not _contains_exact_fact(label, value, content):
                errors.append(
                    f"{relative}:{_line_of(path, '# Live')}: active checkpoint does not match "
                    f"agent-state {label} ({value or 'missing'})"
                )

    build_match = re.search(r"(\d+)", str(main.get("latest_integrated_app_build", "")))
    if not build_match or int(build_match.group(1)) != main.get("version_code"):
        errors.append("docs/agent-state.json: latest_integrated_app_build disagrees with version_code")

    integrated_source_sha = str(main.get("app_source_sha", ""))
    if not re.fullmatch(r"[0-9a-fA-F]{40}", integrated_source_sha):
        errors.append("docs/agent-state.json: main_checkpoint.app_source_sha must be a full 40-character commit SHA")
    if integrated_gradle_text is None:
        if require_integrated_source_metadata:
            errors.append("docs/agent-state.json: integrated source Gradle metadata could not be loaded from app_source_sha")
    else:
        integrated_code, integrated_name = _gradle_version_metadata(integrated_gradle_text)
        if integrated_code != main.get("version_code"):
            errors.append("integrated source Gradle versionCode disagrees with agent-state main_checkpoint.version_code")
        if integrated_name != main.get("version_name"):
            errors.append("integrated source Gradle versionName disagrees with agent-state main_checkpoint.version_name")

    gradle_path = docs.parent / "AetherAI" / "app" / "build.gradle.kts"
    try:
        candidate_gradle = gradle_path.read_text(encoding="utf-8")
        candidate_code, candidate_name = _gradle_version_metadata(candidate_gradle)
        integrated_code = main.get("version_code")
        integrated_name = main.get("version_name")
        if candidate_code is None or candidate_code <= 0:
            errors.append("AetherAI/app/build.gradle.kts: candidate versionCode is missing or invalid")
        elif isinstance(integrated_code, int) and candidate_code < integrated_code:
            errors.append("AetherAI/app/build.gradle.kts: candidate versionCode is lower than the integrated baseline")
        if not candidate_name:
            errors.append("AetherAI/app/build.gradle.kts: candidate versionName is missing or invalid")
        elif candidate_code == integrated_code and candidate_name != integrated_name:
            errors.append("AetherAI/app/build.gradle.kts: candidate versionName changed without a versionCode increase")
    except OSError as exc:
        errors.append(f"AetherAI/app/build.gradle.kts: cannot read candidate app version metadata ({exc})")

    if live_pr is not None:
        live_head = live_pr.get("head") if isinstance(live_pr.get("head"), dict) else {}
        live_base = live_pr.get("base") if isinstance(live_pr.get("base"), dict) else {}
        active_or_merged = (
            live_pr.get("state") == "open" and live_pr.get("merged") is not True
        ) or (
            live_pr.get("state") == "closed" and live_pr.get("merged") is True
        )
        if not active_or_merged:
            errors.append(f"GitHub PR #{candidate.get('pr')}: candidate is neither open nor confirmed merged")
        if live_head.get("ref") != candidate.get("branch"):
            errors.append(f"GitHub PR #{candidate.get('pr')}: live head branch disagrees with agent-state")
        if event_pr_number == candidate.get("pr"):
            if not isinstance(event_pr_head_sha, str) or not re.fullmatch(r"[0-9a-fA-F]{40}", event_pr_head_sha):
                errors.append("current pull_request event is missing a valid head SHA")
            elif event_pr_head_sha != live_head.get("sha"):
                errors.append("current pull_request event head SHA disagrees with live PR head")
        if not skip_candidate_head_match and live_head.get("sha") != candidate.get("head_sha"):
            errors.append(f"GitHub PR #{candidate.get('pr')}: live head SHA disagrees with agent-state")
        if live_base.get("ref") != candidate.get("base"):
            errors.append(f"GitHub PR #{candidate.get('pr')}: live base branch disagrees with agent-state")
        if require_live_workflow_runs:
            for index, check_item in enumerate(candidate.get("checks", [])):
                if not isinstance(check_item, dict) or check_item.get("status") in {"unverified", "not_required"}:
                    continue
                expected_status = check_item.get("status")
                recorded_head = check_item.get("head_sha")
                candidate_head = candidate.get("head_sha")
                if recorded_head and recorded_head != candidate_head:
                    errors.append(
                        f"agent-state.json: active candidate check {index} recorded head SHA "
                        "disagrees with the candidate head"
                    )
                run_id = check_item.get("run_id")
                if run_id is None:
                    if expected_status == "success":
                        errors.append(
                            f"agent-state.json: active candidate check {index} claims success without a workflow run ID"
                        )
                    continue
                live_run = (live_workflow_runs or {}).get(str(run_id))
                if live_run is None:
                    errors.append(
                        f"agent-state.json: active candidate check {index} run {run_id} could not be verified"
                    )
                    continue
                if live_run.get("head_sha") != candidate_head:
                    errors.append(
                        f"agent-state.json: active candidate check {index} run {run_id} "
                        "belongs to a different head SHA"
                    )
                    continue
                live_pull_requests = live_run.get("pull_requests")
                if not isinstance(live_pull_requests, list):
                    errors.append(
                        f"agent-state.json: active candidate check {index} run {run_id} "
                        "has no GitHub PR association"
                    )
                    continue
                matching_prs = [
                    item for item in live_pull_requests
                    if isinstance(item, dict) and item.get("number") == candidate.get("pr")
                ]
                if not matching_prs:
                    errors.append(
                        f"agent-state.json: active candidate check {index} run {run_id} "
                        f"is not associated with candidate PR #{candidate.get('pr')}"
                    )
                    continue
                run_pr_head = matching_prs[0].get("head") if isinstance(matching_prs[0].get("head"), dict) else {}
                # GitHub's Actions-run pull_requests[].head.sha is a live PR object and
                # advances when the branch advances. The immutable run.head_sha above is
                # the revision actually tested; use head.ref only to bind the branch.
                if run_pr_head.get("ref") != candidate.get("branch"):
                    errors.append(
                        f"agent-state.json: active candidate check {index} run {run_id} "
                        f"candidate PR #{candidate.get('pr')} branch disagrees with agent-state"
                    )
                    continue
                run_pr_base = matching_prs[0].get("base") if isinstance(matching_prs[0].get("base"), dict) else {}
                if run_pr_base.get("ref") != candidate.get("base"):
                    errors.append(
                        f"agent-state.json: active candidate check {index} run {run_id} "
                        f"candidate PR #{candidate.get('pr')} base branch disagrees with agent-state"
                    )
                    continue
                check_name = check_item.get("name")
                mapped_workflow_path = EXPECTED_WORKFLOW_PATHS.get(check_name)
                expected_workflow_path = check_item.get("workflow_path")
                if mapped_workflow_path is None:
                    errors.append(
                        f"agent-state.json: active candidate check {index} has unrecognized "
                        f"check name {check_name!r}; workflow identity cannot be verified"
                    )
                elif expected_workflow_path != mapped_workflow_path:
                    errors.append(
                        f"agent-state.json: active candidate check {index} named {check_name!r} "
                        f"requires workflow path {mapped_workflow_path}, not "
                        f"{expected_workflow_path or 'missing'}"
                    )
                live_workflow_path = live_run.get("path")
                if isinstance(live_workflow_path, str):
                    live_workflow_path = live_workflow_path.split("@", 1)[0]
                if mapped_workflow_path is not None and live_workflow_path != mapped_workflow_path:
                    errors.append(
                        f"agent-state.json: active candidate check {index} run {run_id} "
                        f"workflow path {live_workflow_path or 'missing'} does not match "
                        f"the expected path for check {check_name!r}: {mapped_workflow_path}"
                    )
                live_status = live_run.get("status")
                live_conclusion = live_run.get("conclusion")
                if expected_status == "success" and (
                    live_status != "completed" or live_conclusion != "success"
                ):
                    errors.append(
                        f"agent-state.json: active candidate check {index} run {run_id} "
                        f"is recorded success but live status is {live_status}/{live_conclusion}"
                    )
                elif expected_status in {"failure", "failed"} and (
                    live_status != "completed" or live_conclusion != "failure"
                ):
                    errors.append(
                        f"agent-state.json: active candidate check {index} run {run_id} "
                        f"does not match recorded failure ({live_status}/{live_conclusion})"
                    )
                elif expected_status == "cancelled" and (
                    live_status != "completed" or live_conclusion != "cancelled"
                ):
                    errors.append(
                        f"agent-state.json: active candidate check {index} run {run_id} "
                        f"does not match recorded cancellation ({live_status}/{live_conclusion})"
                    )
                elif expected_status in {"queued", "pending", "in_progress", "running"} and (
                    live_status not in {"queued", "pending", "in_progress", "requested", "waiting"}
                ):
                    errors.append(
                        f"agent-state.json: active candidate check {index} run {run_id} "
                        f"is recorded active but live status is {live_status}/{live_conclusion}"
                    )
    if require_live_main_match and live_main_sha != main.get("latest_observed_main_sha"):
        if live_main_descends_from_checkpoint is not True:
            errors.append(
                "GitHub main is not a descendant of the agent-state recorded main checkpoint "
                f"({live_main_sha or 'unavailable'}; recorded {main.get('latest_observed_main_sha')})"
            )
    if live_pr is not None and live_pr.get("merged") is True and live_candidate_merge_in_main is not True:
        errors.append(
            "GitHub main does not contain the active candidate PR merge commit; merged integration is unverified"
        )

    return errors


def main(argv: list[str] | None = None) -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--docs", type=Path, default=Path("docs"))
    parser.add_argument("--today", type=date.fromisoformat, help="UTC date override for deterministic tests")
    parser.add_argument("--max-age-days", type=int, default=3)
    args = parser.parse_args(argv)
    if args.max_age_days < 0:
        parser.error("--max-age-days must be non-negative")

    live_pr = None
    live_workflow_runs: dict[str, dict[str, Any]] = {}
    integrated_gradle_text: str | None = None
    live_main_descends_from_checkpoint: bool | None = None
    live_candidate_merge_in_main: bool | None = None
    skip_candidate_head_match = False
    if os.environ.get("GITHUB_ACTIONS") == "true":
        repository = os.environ.get("GITHUB_REPOSITORY", "")
        token = os.environ.get("GITHUB_TOKEN", "")
        try:
            state = json.loads((args.docs / "agent-state.json").read_text(encoding="utf-8"))
            candidate = state.get("active_integration_candidate", {})
            main_checkpoint = state.get("main_checkpoint", {})
            number = candidate.get("pr") if isinstance(candidate, dict) else None
            if not repository or not token or type(number) is not int:
                raise ValueError("GITHUB_REPOSITORY, GITHUB_TOKEN and active candidate PR number are required")
            source_sha = main_checkpoint.get("app_source_sha") if isinstance(main_checkpoint, dict) else None
            if not isinstance(source_sha, str) or not re.fullmatch(r"[0-9a-fA-F]{40}", source_sha):
                raise ValueError("main_checkpoint.app_source_sha must be a full commit SHA")
            integrated_gradle_text = fetch_integrated_gradle_text(repository, source_sha, token)
            live_pr = fetch_live_pull_request(repository, number, token)
            live_main_sha = fetch_live_main_sha(repository, token)
            if os.environ.get("GITHUB_EVENT_NAME") == "pull_request":
                recorded_main_sha = main_checkpoint.get("latest_observed_main_sha")
                if not isinstance(recorded_main_sha, str):
                    raise ValueError("main_checkpoint.latest_observed_main_sha must be a full commit SHA")
                live_main_descends_from_checkpoint = fetch_live_main_descends_from(
                    repository, recorded_main_sha, live_main_sha, token
                )
            if live_pr.get("merged") is True:
                merge_sha = live_pr.get("merge_commit_sha")
                if isinstance(merge_sha, str) and re.fullmatch(r"[0-9a-fA-F]{40}", merge_sha):
                    live_candidate_merge_in_main = fetch_live_main_descends_from(
                        repository, merge_sha, live_main_sha, token
                    )
            for check_item in candidate.get("checks", []):
                if isinstance(check_item, dict) and check_item.get("run_id") is not None:
                    run_id = str(check_item["run_id"])
                    live_workflow_runs[run_id] = fetch_live_workflow_run(repository, run_id, token)
            event_number = None
            event_head_sha = None
            event_path = os.environ.get("GITHUB_EVENT_PATH")
            if os.environ.get("GITHUB_EVENT_NAME") == "pull_request" and event_path:
                event_payload = json.loads(Path(event_path).read_text(encoding="utf-8"))
                event_pull = event_payload.get("pull_request", {})
                if isinstance(event_pull, dict):
                    event_number = event_pull.get("number")
                    event_head = event_pull.get("head", {})
                    event_head_sha = event_head.get("sha") if isinstance(event_head, dict) else None
            skip_candidate_head_match = os.environ.get("GITHUB_EVENT_NAME") == "pull_request" or live_pr.get("merged") is True
            if os.environ.get("GITHUB_EVENT_NAME") == "workflow_dispatch" and event_path:
                dispatch_payload = json.loads(Path(event_path).read_text(encoding="utf-8"))
                dispatch_inputs = dispatch_payload.get("inputs", {})
                dispatch_head_sha = dispatch_inputs.get("candidate_head_sha") if isinstance(dispatch_inputs, dict) else None
                if dispatch_head_sha:
                    live_head = live_pr.get("head") if isinstance(live_pr.get("head"), dict) else {}
                    if not dispatch_head_matches_live_pr(dispatch_head_sha, live_head.get("sha")):
                        raise ValueError("workflow_dispatch candidate_head_sha must exactly match the live PR head")
                    skip_candidate_head_match = True
        except (OSError, json.JSONDecodeError, ValueError, urllib.error.URLError, TimeoutError) as exc:
            print(f"docs freshness: unable to verify live GitHub PR/main state ({exc})", file=sys.stderr)
            return 1

    errors = violations(
        args.docs,
        today=args.today,
        max_age_days=args.max_age_days,
        live_pr=live_pr,
        live_main_sha=locals().get("live_main_sha"),
        live_main_descends_from_checkpoint=live_main_descends_from_checkpoint,
        live_candidate_merge_in_main=live_candidate_merge_in_main,
        live_workflow_runs=live_workflow_runs,
        # A main push cannot embed its resulting SHA in the commit that triggered it.
        # PR validation accepts a newer main only when the recorded checkpoint is its ancestor.
        # After a candidate merge, require its GitHub merge commit to exist on live main.
        require_live_main_match=should_require_live_main_match(os.environ.get("GITHUB_EVENT_NAME")),
        require_live_workflow_runs=os.environ.get("GITHUB_ACTIONS") == "true",
        require_integrated_source_metadata=os.environ.get("GITHUB_ACTIONS") == "true",
        integrated_gradle_text=integrated_gradle_text,
        skip_candidate_head_match=skip_candidate_head_match,
        event_pr_number=locals().get("event_number"),
        event_pr_head_sha=locals().get("event_head_sha"),
    )
    if errors:
        for error in errors:
            print(error, file=sys.stderr)
        print(f"docs freshness: {len(errors)} violation(s)", file=sys.stderr)
        return 1
    print("docs freshness: OK")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
