#!/usr/bin/env python3
"""Create a read-only, machine-readable snapshot of NOUS PR and Actions state.

The snapshot is uploaded as a workflow artifact. It deliberately does not commit
back to main, so monitoring cannot create recursive CI runs or mutate source.
"""
from __future__ import annotations

import json
import os
import sys
import urllib.error
import urllib.parse
import urllib.request
from datetime import datetime, timezone
from pathlib import Path
from typing import Any


API = os.environ.get("GITHUB_API_URL", "https://api.github.com").rstrip("/")
REPOSITORY = os.environ.get("GITHUB_REPOSITORY", "rjmjr69/Nous")
TOKEN = os.environ.get("GITHUB_TOKEN", "")


def api_get(path: str) -> Any:
    if not TOKEN:
        raise RuntimeError("GITHUB_TOKEN is required")
    request = urllib.request.Request(
        f"{API}{path}",
        headers={
            "Accept": "application/vnd.github+json",
            "Authorization": f"Bearer {TOKEN}",
            "X-GitHub-Api-Version": "2022-11-28",
            "User-Agent": "NOUS-agent-recovery-snapshot",
        },
    )
    try:
        with urllib.request.urlopen(request, timeout=25) as response:
            return json.loads(response.read().decode("utf-8"))
    except urllib.error.HTTPError as error:
        detail = error.read().decode("utf-8", errors="replace")[:1000]
        raise RuntimeError(f"GitHub API {error.code} for {path}: {detail}") from error



def fetch_pull_request_paths(repository: str, number: int) -> tuple[list[str], bool]:
    """Return all changed paths; flag the GitHub 100-file page cap explicitly."""
    paths: list[str] = []
    page = 1
    while True:
        payload = api_get(
            f"/repos/{repository}/pulls/{number}/files?per_page=100&page={page}"
        )
        if not isinstance(payload, list):
            raise RuntimeError(f"Unexpected changed-files response for PR #{number}")
        paths.extend(item.get("filename", "") for item in payload if item.get("filename"))
        if len(payload) < 100:
            return paths, False
        if page >= 30:
            return paths, True
        page += 1


def summarize_job(job: dict[str, Any]) -> dict[str, Any]:
    return {
        "id": job.get("id"),
        "name": job.get("name"),
        "status": job.get("status"),
        "conclusion": job.get("conclusion"),
        "started_at": job.get("started_at"),
        "completed_at": job.get("completed_at"),
        "html_url": job.get("html_url"),
    }


def summarize_run(run: dict[str, Any], jobs: list[dict[str, Any]]) -> dict[str, Any]:
    return {
        "id": run.get("id"),
        "name": run.get("name"),
        "workflow_id": run.get("workflow_id"),
        "path": run.get("path"),
        "event": run.get("event"),
        "status": run.get("status"),
        "conclusion": run.get("conclusion"),
        "head_branch": run.get("head_branch"),
        "head_sha": run.get("head_sha"),
        "run_number": run.get("run_number"),
        "run_attempt": run.get("run_attempt"),
        "created_at": run.get("created_at"),
        "updated_at": run.get("updated_at"),
        "html_url": run.get("html_url"),
        "jobs": [summarize_job(job) for job in jobs],
    }


def exclude_current_run(runs: list[dict[str, Any]], current_run_id: str | None) -> list[dict[str, Any]]:
    """Avoid recording the snapshot workflow as its own active process."""
    if not current_run_id:
        return runs
    return [run for run in runs if str(run.get("id")) != str(current_run_id)]


def summarize_pull_request(pull: dict[str, Any], runs: list[dict[str, Any]], changed_paths: list[str] | None = None, changed_paths_capped: bool = False) -> dict[str, Any]:
    head = pull.get("head") or {}
    base = pull.get("base") or {}
    return {
        "number": pull.get("number"),
        "title": pull.get("title"),
        "state": pull.get("state"),
        "draft": pull.get("draft"),
        "base_branch": base.get("ref"),
        "base_sha": base.get("sha"),
        "head_branch": head.get("ref"),
        "head_sha": head.get("sha"),
        "mergeable": pull.get("mergeable"),
        "mergeable_state": pull.get("mergeable_state"),
        "changed_files": pull.get("changed_files"),
        "changed_paths": changed_paths or [],
        "changed_paths_capped": changed_paths_capped,
        "updated_at": pull.get("updated_at"),
        "url": pull.get("html_url"),
        "workflow_runs": runs,
    }


def main() -> int:
    repository = urllib.parse.quote(REPOSITORY, safe="/")
    branch = api_get(f"/repos/{repository}/branches/main")
    pulls = api_get(f"/repos/{repository}/pulls?state=open&per_page=100")
    pull_snapshots: list[dict[str, Any]] = []
    process_registry: list[dict[str, Any]] = []

    for pull in pulls:
        head = pull.get("head") or {}
        head_sha = head.get("sha")
        if not head_sha:
            continue
        number = pull.get("number")
        changed_paths, changed_paths_capped = fetch_pull_request_paths(repository, number)
        runs_payload = api_get(
            f"/repos/{repository}/actions/runs?head_sha={head_sha}&per_page=100"
        )
        runs = runs_payload.get("workflow_runs", [])
        # Keep the newest attempt for each workflow; preserve concurrent runs too.
        selected: list[dict[str, Any]] = []
        seen_workflows: set[tuple[Any, Any]] = set()
        for run in sorted(runs, key=lambda item: (item.get("created_at") or "", item.get("run_attempt") or 0), reverse=True):
            key = (run.get("workflow_id"), run.get("name"))
            if key not in seen_workflows or run.get("status") in {"queued", "in_progress", "waiting"}:
                selected.append(run)
                if run.get("status") == "completed":
                    seen_workflows.add(key)
        run_snapshots = []
        for run in selected[:20]:
            jobs_payload = api_get(
                f"/repos/{repository}/actions/runs/{run['id']}/jobs?per_page=100"
            )
            snapshot = summarize_run(run, jobs_payload.get("jobs", []))
            run_snapshots.append(snapshot)
            for job in snapshot["jobs"]:
                if job["status"] in {"queued", "in_progress", "waiting"}:
                    process_registry.append({
                        "kind": "github_actions_job",
                        "pr": number,
                        "branch": head.get("ref"),
                        "head_sha": head_sha,
                        "run_id": run.get("id"),
                        "run_name": run.get("name"),
                        "job_id": job.get("id"),
                        "job_name": job.get("name"),
                        "status": job.get("status"),
                        "started_at": job.get("started_at"),
                        "last_observed_at": datetime.now(timezone.utc).isoformat(),
                        "url": job.get("html_url") or run.get("html_url"),
                        "next_action": "Poll this exact job; inspect logs on failure; do not restart while active.",
                    })
        pull_snapshots.append(summarize_pull_request(pull, run_snapshots, changed_paths, changed_paths_capped))

    # Mainline workflows matter too: a new conversation must recover an APK
    # build or release validation even when it is not attached to an open PR.
    main_runs_payload = api_get(
        f"/repos/{repository}/actions/runs?branch=main&per_page=100"
    )
    main_run_snapshots = []
    main_runs = exclude_current_run(
        main_runs_payload.get("workflow_runs", []), os.environ.get("GITHUB_RUN_ID")
    )
    for run in main_runs[:20]:
        jobs_payload = api_get(
            f"/repos/{repository}/actions/runs/{run['id']}/jobs?per_page=100"
        )
        snapshot = summarize_run(run, jobs_payload.get("jobs", []))
        main_run_snapshots.append(snapshot)
        for job in snapshot["jobs"]:
            if job["status"] in {"queued", "in_progress", "waiting"}:
                process_registry.append({
                    "kind": "github_actions_job",
                    "pr": None,
                    "branch": "main",
                    "head_sha": run.get("head_sha"),
                    "run_id": run.get("id"),
                    "run_name": run.get("name"),
                    "job_id": job.get("id"),
                    "job_name": job.get("name"),
                    "status": job.get("status"),
                    "started_at": job.get("started_at"),
                    "last_observed_at": datetime.now(timezone.utc).isoformat(),
                    "url": job.get("html_url") or run.get("html_url"),
                    "next_action": "Poll this exact mainline job; inspect logs on failure; do not restart while active.",
                })

    result = {
        "schema_version": 1,
        "repository": REPOSITORY,
        "snapshot_at_utc": datetime.now(timezone.utc).isoformat(),
        "default_branch": "main",
        "main_sha": ((branch.get("commit") or {}).get("sha")),
        "open_pull_request_count": len(pull_snapshots),
        "pull_requests": pull_snapshots,
        "main_workflow_runs": main_run_snapshots,
        "process_registry": process_registry,
        "recovery_note": (
            "This is a read-only point-in-time observation. GitHub Actions jobs continue independently "
            "of ChatGPT conversations. Re-query run/job IDs before restarting anything. This artifact "
            "does not capture uncommitted local workspace changes or recover a lost interactive session."
        ),
    }
    output = Path("recovery-snapshot")
    output.mkdir(parents=True, exist_ok=True)
    destination = output / "agent-recovery-snapshot.json"
    destination.write_text(json.dumps(result, indent=2, sort_keys=True) + "\n", encoding="utf-8")
    print(f"Wrote {destination}: main={result['main_sha']} PRs={len(pull_snapshots)} active_jobs={len(process_registry)}")
    return 0


if __name__ == "__main__":
    sys.exit(main())
