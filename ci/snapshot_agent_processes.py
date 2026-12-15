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
from typing import Any, Callable


API = os.environ.get("GITHUB_API_URL", "https://api.github.com").rstrip("/")
REPOSITORY = os.environ.get("GITHUB_REPOSITORY", "rjmjr69/Nous")
TOKEN = os.environ.get("GITHUB_TOKEN", "")


def next_page_url(link_header: str) -> str | None:
    """Return GitHub's rel=next URL from a response Link header."""
    for link in link_header.split(","):
        if 'rel="next"' not in link and "rel=next" not in link:
            continue
        left = link.find("<")
        right = link.find(">", left + 1)
        if left >= 0 and right > left:
            return link[left + 1:right]
    return None


def api_get_page(path_or_url: str) -> tuple[Any, str | None]:
    if not TOKEN:
        raise RuntimeError("GITHUB_TOKEN is required")
    url = path_or_url if path_or_url.startswith("https://") else f"{API}{path_or_url}"
    parsed = urllib.parse.urlparse(url)
    api_host = urllib.parse.urlparse(API).netloc
    if parsed.scheme != "https" or parsed.netloc != api_host:
        raise RuntimeError("Pagination URL escaped the configured GitHub API host")
    request = urllib.request.Request(
        url,
        headers={
            "Accept": "application/vnd.github+json",
            "Authorization": f"Bearer {TOKEN}",
            "X-GitHub-Api-Version": "2022-11-28",
            "User-Agent": "NOUS-agent-recovery-snapshot",
        },
    )
    try:
        with urllib.request.urlopen(request, timeout=25) as response:
            payload = json.loads(response.read().decode("utf-8"))
            return payload, next_page_url(response.headers.get("Link", ""))
    except urllib.error.HTTPError as error:
        detail = error.read().decode("utf-8", errors="replace")[:1000]
        raise RuntimeError(f"GitHub API {error.code} for {path_or_url}: {detail}") from error


def api_get(path: str) -> Any:
    payload, _ = api_get_page(path)
    return payload


def api_get_paginated(
    path: str,
    collection_key: str | None = None,
    fetch_page: Callable[[str], tuple[Any, str | None]] | None = None,
) -> list[dict[str, Any]]:
    """Fetch every page of a list endpoint or list-valued response field."""
    fetch = fetch_page or api_get_page
    items: list[dict[str, Any]] = []
    next_path: str | None = path
    visited: set[str] = set()
    while next_path:
        if next_path in visited:
            raise RuntimeError("GitHub API pagination returned a repeated next link")
        visited.add(next_path)
        payload, next_path = fetch(next_path)
        page_items = payload if collection_key is None else payload.get(collection_key, [])
        if not isinstance(page_items, list):
            raise RuntimeError(f"GitHub API response did not contain a list at {collection_key or 'root'}")
        items.extend(page_items)
    return items


def attempt_jobs_path(repository: str, run_id: int, run_attempt: int) -> str:
    return f"/repos/{repository}/actions/runs/{run_id}/attempts/{run_attempt}/jobs?per_page=100"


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


def summarize_pull_request(pull: dict[str, Any], runs: list[dict[str, Any]]) -> dict[str, Any]:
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
        "updated_at": pull.get("updated_at"),
        "url": pull.get("html_url"),
        "workflow_runs": runs,
    }


def main() -> int:
    repository = urllib.parse.quote(REPOSITORY, safe="/")
    branch = api_get(f"/repos/{repository}/branches/main")
    pulls = api_get_paginated(f"/repos/{repository}/pulls?state=open&per_page=100")
    pull_snapshots: list[dict[str, Any]] = []
    process_registry: list[dict[str, Any]] = []

    for pull in pulls:
        head = pull.get("head") or {}
        head_sha = head.get("sha")
        if not head_sha:
            continue
        number = pull.get("number")
        runs = api_get_paginated(
            f"/repos/{repository}/actions/runs?head_sha={head_sha}&per_page=100",
            collection_key="workflow_runs",
        )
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
            jobs = api_get_paginated(
                attempt_jobs_path(repository, int(run["id"]), int(run.get("run_attempt") or 1)),
                collection_key="jobs",
            )
            snapshot = summarize_run(run, jobs)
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
        pull_snapshots.append(summarize_pull_request(pull, run_snapshots))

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
