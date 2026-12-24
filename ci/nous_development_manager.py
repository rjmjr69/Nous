#!/usr/bin/env python3
"""Turn the NOUS recovery snapshot into a read-only, prioritized project health report."""
from __future__ import annotations
import json, os, re, sys, urllib.request, urllib.error
from datetime import datetime, timezone

REPOSITORY = os.environ.get("GITHUB_REPOSITORY", "rjmjr69/Nous")
TOKEN = os.environ.get("GITHUB_TOKEN", "")
API = os.environ.get("GITHUB_API_URL", "https://api.github.com").rstrip("/")
OWNER, NAME = REPOSITORY.split("/", 1)
CHANGED_FILES_MAX_PAGES = 5

# Mirrors pull_request triggers in .github/workflows/*.yml.
# A pattern tuple of None means the gate is required on every PR.
REQUIRED_CHECK_POLICY: tuple[tuple[str, tuple[str, ...] | None], ...] = (
    ("Docs hygiene", None),
    (
        "NOUS Android CI — committed source",
        ("AetherAI/**", "ci/**", ".github/workflows/build.yml"),
    ),
    (
        "NOUS Android agent process-death recovery test",
        (
            "AetherAI/app/src/debug/**",
            "AetherAI/app/src/main/java/com/aetherai/app/agent/**",
            "AetherAI/app/src/main/java/com/aetherai/app/data/NousCapabilityGrant*.kt",
            "AetherAI/app/src/main/java/com/aetherai/app/data/NousBackgroundLifecycleCoordinator.kt",
            "AetherAI/app/src/main/java/com/aetherai/app/data/NousHeartbeatWorker.kt",
            "AetherAI/app/src/main/java/com/aetherai/app/data/NousTriggerEngine.kt",
            "AetherAI/app/src/main/java/com/aetherai/app/data/NousDeepControlGuard.kt",
            "AetherAI/app/src/main/java/com/aetherai/app/SecureKeyVault.kt",
            "AetherAI/app/src/main/java/com/aetherai/app/NousApplication.kt",
            "AetherAI/app/src/main/java/com/aetherai/app/MainActivity.kt",
            "AetherAI/app/src/main/AndroidManifest.xml",
            "AetherAI/app/src/debug/AndroidManifest.xml",
            "AetherAI/gradlew",
            "AetherAI/gradle/wrapper/gradle-wrapper.jar",
            "AetherAI/gradle/wrapper/gradle-wrapper.properties",
            ".github/workflows/agent-process-death.yml",
            "scripts/test-agent-process-death.sh",
            "scripts/run-agent-process-death-ci.sh",
        ),
    ),
    (
        "NOUS Agent Continuity Gate",
        (
            "AGENTS.md",
            "README.md",
            "SECURITY.md",
            "CONTRIBUTING.md",
            "docs/**",
            "ci/check_agent_state.py",
            "ci/test_check_agent_state.py",
            ".github/pull_request_template.md",
            ".github/CODEOWNERS",
            ".github/ISSUE_TEMPLATE/**",
            ".github/dependabot.yml",
            ".coderabbit.yaml",
            ".github/workflows/**",
        ),
    ),
    (
        "Validate NOUS release workflow",
        (".github/workflows/release.yml", ".github/workflows/release-validation.yml"),
    ),
    (
        "NOUS Agent Recovery Snapshot",
        (
            ".github/workflows/agent-recovery-snapshot.yml",
            "ci/snapshot_agent_processes.py",
            "ci/test_snapshot_agent_processes.py",
            "ci/nous_development_manager.py",
            "ci/test_nous_development_manager.py",
        ),
    ),
)

def parse_time(value: str | None) -> datetime | None:
    if not value:
        return None
    return datetime.fromisoformat(value.replace("Z", "+00:00"))

def matches_pattern(path: str, pattern: str) -> bool:
    """Match a POSIX repo-relative path against a GitHub Actions path glob."""
    normalized = path.removeprefix("./")
    if pattern.endswith("/**"):
        prefix = pattern[:-3].rstrip("/")
        return normalized.startswith(prefix + "/")
    regex_parts = []
    index = 0
    while index < len(pattern):
        ch = pattern[index]
        if ch == "*":
            if index + 1 < len(pattern) and pattern[index + 1] == "*":
                regex_parts.append(".*")
                index += 2
                continue
            regex_parts.append("[^/]*")
        elif ch == "?":
            regex_parts.append("[^/]")
        else:
            regex_parts.append(re.escape(ch))
        index += 1
    return re.fullmatch("".join(regex_parts), normalized) is not None

def required_checks_for_files(changed_files: list[str]) -> tuple[list[str], list[str]]:
    """Return (required, not_applicable) workflow names for the given changed file paths."""
    required: list[str] = []
    not_applicable: list[str] = []
    for name, patterns in REQUIRED_CHECK_POLICY:
        if patterns is None or any(matches_pattern(path, pattern) for path in changed_files for pattern in patterns):
            required.append(name)
        else:
            not_applicable.append(name)
    return required, not_applicable

def fetch_changed_files(number: int) -> tuple[list[str], bool]:
    """Read-only fetch of changed file paths for a PR; returns (paths, capped)."""
    if not TOKEN:
        raise RuntimeError("GITHUB_TOKEN is required for PR changed-file inspection")
    paths: list[str] = []
    capped = False
    for page in range(1, CHANGED_FILES_MAX_PAGES + 1):
        url = f"{API}/repos/{OWNER}/{NAME}/pulls/{number}/files?per_page=100&page={page}"
        request = urllib.request.Request(url, headers={
            "Accept": "application/vnd.github+json", "Authorization": f"Bearer {TOKEN}",
            "X-GitHub-Api-Version": "2022-11-28", "User-Agent": "NOUS-development-manager"})
        try:
            with urllib.request.urlopen(request, timeout=25) as response:
                payload = json.loads(response.read().decode())
        except urllib.error.HTTPError as error:
            detail = error.read().decode(errors="replace")[:500]
            raise RuntimeError(f"GitHub REST HTTP {error.code}: {detail}") from error
        if not isinstance(payload, list):
            raise RuntimeError(f"Unexpected PR files response for PR #{number}")
        for entry in payload:
            filename = entry.get("filename")
            if filename:
                paths.append(filename)
            previous = entry.get("previous_filename")
            if previous:
                paths.append(previous)
        if len(payload) < 100:
            break
        if page == CHANGED_FILES_MAX_PAGES:
            capped = True
    return sorted(dict.fromkeys(paths)), capped

def _latest_exact_head_runs_by_name(pr: dict) -> dict[str, dict]:
    expected_sha = pr.get("head_sha")
    latest: dict[str, tuple[datetime, int, dict]] = {}
    for index, run in enumerate(pr.get("workflow_runs") or []):
        run_sha = run.get("head_sha")
        # A run without a head SHA cannot prove that it validates this PR revision.
        if not expected_sha or run_sha != expected_sha:
            continue
        name = run.get("name")
        if not name:
            continue
        stamp = parse_time(run.get("updated_at") or run.get("created_at")) or datetime.min.replace(tzinfo=timezone.utc)
        key = (stamp, index)
        previous = latest.get(name)
        if previous is None or key >= (previous[0], previous[1]):
            latest[name] = (stamp, index, run)
    return {name: entry[2] for name, entry in latest.items()}

def evaluate_required_checks(pr: dict, changed_files: list[str] | None, scope_capped: bool = False) -> dict:
    """Compare PR changed-file scope against exact-head workflow runs."""
    runs_by_name = _latest_exact_head_runs_by_name(pr)
    if changed_files is None:
        return {
            "scope_status": "unavailable",
            "scope_capped": False,
            "required": [],
            "not_applicable": [],
            "passed": [],
            "missing": [],
            "active": [],
            "non_success": [],
        }
    if scope_capped:
        # The unseen files may activate any workflow gate; never infer not-applicable
        # from a truncated changed-file listing.
        required = [name for name, _ in REQUIRED_CHECK_POLICY]
        not_applicable: list[str] = []
    else:
        required, not_applicable = required_checks_for_files(changed_files)
    passed: list[str] = []
    missing: list[str] = []
    active: list[dict] = []
    non_success: list[dict] = []
    for name in required:
        run = runs_by_name.get(name)
        if run is None:
            missing.append(name)
        elif run.get("status") in {"queued", "in_progress", "waiting"}:
            active.append({"name": name, "status": run.get("status")})
        elif run.get("status") == "completed" and run.get("conclusion") == "success":
            passed.append(name)
        else:
            non_success.append({
                "name": name,
                "status": run.get("status"),
                "conclusion": run.get("conclusion"),
            })
    return {
        "scope_status": "available",
        "scope_capped": scope_capped,
        "required": required,
        "not_applicable": not_applicable,
        "passed": passed,
        "missing": missing,
        "active": active,
        "non_success": non_success,
    }

def graphql_review_state(number: int, expected_head_sha: str) -> dict:
    if not TOKEN:
        raise RuntimeError("GITHUB_TOKEN is required for review backlog inspection")
    query = """query($owner:String!, $name:String!, $number:Int!) {
      repository(owner:$owner, name:$name) {
        pullRequest(number:$number) {
          reviewThreads(first:100) { nodes { isResolved } }
          reviews(first:100) { nodes { state submittedAt author { login } commit { oid } } }
        }
      }
    }"""
    body = json.dumps({"query": query, "variables": {"owner": OWNER, "name": NAME, "number": number}}).encode()
    request = urllib.request.Request(API + "/graphql", data=body, headers={
        "Accept":"application/vnd.github+json", "Authorization":f"Bearer {TOKEN}",
        "Content-Type":"application/json", "X-GitHub-Api-Version":"2022-11-28",
        "User-Agent":"NOUS-development-manager"})
    try:
        with urllib.request.urlopen(request, timeout=25) as response:
            payload = json.loads(response.read().decode())
    except urllib.error.HTTPError as error:
        detail = error.read().decode(errors="replace")[:500]
        raise RuntimeError(f"GitHub GraphQL HTTP {error.code}: {detail}") from error
    if payload.get("errors"):
        raise RuntimeError("GitHub GraphQL errors: " + json.dumps(payload["errors"])[:500])
    pr = payload["data"]["repository"]["pullRequest"]
    threads = pr["reviewThreads"]["nodes"]
    reviews = pr["reviews"]["nodes"]
    decisions = latest_head_review_decisions(reviews, expected_head_sha)
    return {
        "unresolved_threads": sum(1 for thread in threads if not thread["isResolved"]),
        "resolved_threads": sum(1 for thread in threads if thread["isResolved"]),
        "approval_count": decisions["approval_count"],
        "changes_requested_count": decisions["changes_requested_count"],
        "review_count": len(reviews),
        "thread_count_capped": len(threads) == 100,
        "review_page_capped": len(reviews) == 100,
    }


def latest_head_review_decisions(reviews: list[dict], expected_head_sha: str) -> dict:
    """Count each reviewer's latest non-stale review decision on the current PR head."""
    latest: dict[str, tuple[datetime, str]] = {}
    for index, review in enumerate(reviews):
        if (review.get("commit") or {}).get("oid") != expected_head_sha:
            continue
        author = (review.get("author") or {}).get("login") or f"unknown-reviewer-{index}"
        submitted = parse_time(review.get("submittedAt")) or datetime.min.replace(tzinfo=timezone.utc)
        previous = latest.get(author)
        if previous is None or submitted >= previous[0]:
            latest[author] = (submitted, review.get("state", "PENDING"))
    return {
        "approval_count": sum(1 for _, state in latest.values() if state == "APPROVED"),
        "changes_requested_count": sum(1 for _, state in latest.values() if state == "CHANGES_REQUESTED"),
        "reviewer_count": len(latest),
    }

def _resolve_changed_files(pr: dict, changed_files_map: dict[int, tuple[list[str], bool] | list[str] | None] | None) -> tuple[list[str] | None, bool]:
    number = pr["number"]
    if changed_files_map is not None and number in changed_files_map:
        entry = changed_files_map[number]
        if entry is None:
            return None, False
        if isinstance(entry, tuple):
            return entry[0], bool(entry[1])
        return entry, False
    for key in ("changed_file_paths", "changed_files"):
        value = pr.get(key)
        if isinstance(value, list):
            return value, False
    return None, False

def build_report(
    snapshot: dict,
    reviews: dict[int, dict],
    now: datetime | None = None,
    changed_files_map: dict[int, tuple[list[str], bool] | list[str] | None] | None = None,
) -> dict:
    now = now or datetime.now(timezone.utc)
    findings = []
    prs = snapshot.get("pull_requests", [])
    for pr in prs:
        number = pr["number"]
        age = None
        updated = parse_time(pr.get("updated_at"))
        if updated:
            age = max(0, int((now - updated).total_seconds() // 86400))
        review = reviews.get(number)
        changed_files, scope_capped = _resolve_changed_files(pr, changed_files_map)
        check_eval = evaluate_required_checks(pr, changed_files, scope_capped=scope_capped)
        failed = [run for run in pr.get("workflow_runs", []) if run.get("status") == "completed" and run.get("conclusion") in {"failure", "timed_out", "action_required"}]
        active = [run for run in pr.get("workflow_runs", []) if run.get("status") in {"queued", "in_progress", "waiting"}]
        severity, reasons, actions = "info", [], []
        if age is not None and age >= 7:
            severity = "high"; reasons.append(f"PR has had no metadata update for {age} days"); actions.append("Review owner/agent progress; split, unblock, or close only after preserving unique work.")
        elif age is not None and age >= 3:
            severity = "medium"; reasons.append(f"PR has had no metadata update for {age} days"); actions.append("Check whether the branch is actively progressing; request a concrete next milestone.")
        if failed:
            severity = "high"; reasons.append(f"{len(failed)} failed/timed-out workflow run(s) on this PR head"); actions.append("Inspect the latest failed run logs and fix the exact-head failure before integration.")
        if pr.get("mergeable") is False or pr.get("mergeable_state") in {"dirty", "conflicting"}:
            severity = "high"; reasons.append("GitHub reports a merge conflict or non-mergeable state"); actions.append("Reconcile against current main on the PR branch; do not force-push or merge blindly.")
        if review is None:
            if severity == "info": severity = "medium"
            reasons.append("Review-thread state unavailable"); actions.append("Retry review inspection; do not treat missing review data as zero unresolved comments.")
        else:
            if review["unresolved_threads"] > 0:
                if severity == "info": severity = "medium"
                reasons.append(f'{review["unresolved_threads"]} unresolved inline review thread(s)')
                actions.append("Triage every unresolved review thread and resolve only after the code or response addresses it.")
            if review["changes_requested_count"] > 0:
                severity = "high"; reasons.append(f'{review["changes_requested_count"]} review submission(s) request changes'); actions.append("Address requested changes and obtain a fresh independent review.")
            if not pr.get("draft") and review["approval_count"] == 0:
                if severity == "info": severity = "medium"
                reasons.append("No recorded approving review")
                actions.append("Request an independent review before treating this PR as integration-ready.")
            if review["thread_count_capped"]:
                reasons.append("Review thread query reached the 100-thread page limit; count may be incomplete")
            if review.get("review_page_capped"):
                reasons.append("Review submission query reached the 100-review page limit; current decision counts may be incomplete")
        if not pr.get("workflow_runs"):
            reasons.append("No workflow runs recorded for this exact PR head")
            if severity == "info": severity = "medium"
            actions.append("Run required exact-head validation before considering integration.")
        if check_eval["scope_status"] == "unavailable":
            if changed_files_map is not None:
                if severity == "info": severity = "medium"
                reasons.append("Changed-file scope unavailable; required exact-head check completeness cannot be verified")
                actions.append("Retry PR changed-file inspection; do not treat missing scope data as not applicable.")
        else:
            if check_eval["scope_capped"]:
                reasons.append(f"Changed-file query reached the {CHANGED_FILES_MAX_PAGES * 100}-file limit; required check scope may be incomplete")
            for gate in check_eval["missing"]:
                if severity == "info": severity = "medium"
                reasons.append(f"Missing required exact-head check: {gate}")
                actions.append(f"Run required exact-head check '{gate}' before considering integration.")
            for entry in check_eval["non_success"]:
                conclusion = entry.get("conclusion") or entry.get("status") or "unknown"
                if conclusion in {"failure", "timed_out", "action_required"}:
                    severity = "high"
                elif severity == "info":
                    severity = "medium"
                reasons.append(f"Required exact-head check did not pass: {entry['name']} ({conclusion})")
                actions.append(f"Resolve non-success status ({conclusion}) for '{entry['name']}'; skipped/cancelled checks are not passes.")
        if active:
            reasons.append(f"{len(active)} workflow run(s) still active")
            actions.append("Let active checks finish; avoid duplicate reruns while jobs are in progress.")
        if reasons:
            findings.append({
                "priority": severity, "pr": number, "title": pr.get("title"),
                "branch": pr.get("head_branch"), "head_sha": pr.get("head_sha"),
                "updated_at": pr.get("updated_at"), "inactive_days": age,
                "url": pr.get("url"), "reasons": reasons, "recommended_actions": list(dict.fromkeys(actions)),
                "review": review, "required_checks": check_eval,
                "failed_runs": [{"name":r.get("name"),"url":r.get("html_url"),"conclusion":r.get("conclusion")} for r in failed],
                "active_runs": [{"name":r.get("name"),"url":r.get("html_url"),"status":r.get("status")} for r in active],
            })
    for run in snapshot.get("main_workflow_runs", []):
        if run.get("status") == "completed" and run.get("conclusion") in {"failure", "timed_out", "action_required"}:
            findings.append({"priority":"high","area":"main","title":run.get("name"),"head_sha":run.get("head_sha"),
                "url":run.get("html_url"),"reasons":[f'Mainline workflow concluded {run.get("conclusion")}'],
                "recommended_actions":["Inspect the failed mainline job logs; keep integration paused until main is green."]})
    rank = {"high":0,"medium":1,"info":2}
    findings.sort(key=lambda item:(rank.get(item["priority"],3), item.get("pr",0)))
    counts = {level:sum(1 for item in findings if item["priority"]==level) for level in ("high","medium","info")}
    return {
        "schema_version":1,"repository":REPOSITORY,"generated_at_utc":now.isoformat(),
        "main_sha":snapshot.get("main_sha"),"open_pr_count":len(prs),
        "finding_counts":counts,"findings":findings,
        "policy":{"read_only":True,"stale_medium_days":3,"stale_high_days":7,
          "required_checks_policy":[name for name, _ in REQUIRED_CHECK_POLICY],
          "note":"PR updated_at is used as an inactivity proxy; this is not proof that no commits exist on a branch. Review threads and changed-file scope are queried live; missing data is reported as unavailable, never as zero or not applicable. Skipped, cancelled, neutral, and absent exact-head checks are never treated as passes."}
    }

def markdown(report: dict) -> str:
    c=report["finding_counts"]
    lines=["# NOUS Development Manager", "", f'Generated: {report["generated_at_utc"]}', f'Main SHA: `{report.get("main_sha")}`', f'Open PRs inspected: {report["open_pr_count"]}', "",
      f'**Priority findings:** {c["high"]} high · {c["medium"]} medium · {c["info"]} informational', ""]
    if not report["findings"]:
        lines += ["No actionable findings were detected in the available snapshot and review data."]
    for item in report["findings"]:
        label=f'PR #{item["pr"]} — {item.get("title","")}' if item.get("pr") else item.get("title","Mainline")
        lines += [f'## [{item["priority"].upper()}] {label}', ""]
        if item.get("url"): lines.append(f'Link: {item["url"]}')
        if item.get("branch"): lines.append(f'Branch: `{item["branch"]}` · head `{item.get("head_sha")}`')
        lines += ["", "Findings:"] + [f'- {reason}' for reason in item["reasons"]]
        checks = item.get("required_checks")
        if checks and checks.get("scope_status") == "available":
            lines += ["", "Required check status:"]
            if checks["passed"]: lines.append(f'- Passed: {", ".join(checks["passed"])}')
            if checks["missing"]: lines.append(f'- Missing: {", ".join(checks["missing"])}')
            if checks["non_success"]:
                non_success_text = ", ".join(
                    f"{entry['name']} ({entry.get('conclusion') or entry.get('status')})"
                    for entry in checks["non_success"]
                )
                lines.append(f"- Non-success: {non_success_text}")
            if checks["active"]:
                active_text = ", ".join(
                    f"{entry['name']} ({entry.get('status')})"
                    for entry in checks["active"]
                )
                lines.append(f"- Active: {active_text}")
            if checks["not_applicable"]: lines.append(f'- Not applicable: {", ".join(checks["not_applicable"])}')
        if item.get("recommended_actions"): lines += ["", "Recommended next actions:"] + [f'- {action}' for action in item["recommended_actions"]]
        lines.append("")
    lines += ["---", "This report is read-only. It does not edit code, merge/close PRs, rerun jobs, change permissions, or touch installed APKs."]
    return "\n".join(lines)+"\n"

def main() -> int:
    source=os.environ.get("NOUS_SNAPSHOT_PATH","recovery-snapshot/agent-recovery-snapshot.json")
    with open(source,encoding="utf-8") as handle: snapshot=json.load(handle)
    review_map={}
    changed_files_map: dict[int, tuple[list[str], bool] | list[str] | None] = {}
    errors=[]
    scope_errors=[]
    for pr in snapshot.get("pull_requests",[]):
        number = pr["number"]
        try: review_map[number]=graphql_review_state(number, pr.get("head_sha", ""))
        except Exception as error: errors.append({"pr":number,"error":str(error)})
        try: changed_files_map[number]=fetch_changed_files(number)
        except Exception as error:
            changed_files_map[number]=None
            scope_errors.append({"pr":number,"error":str(error)})
    report=build_report(snapshot,review_map,changed_files_map=changed_files_map)
    report["review_inspection_errors"]=errors
    report["review_inspection_status"]="partial" if errors else "complete"
    report["scope_inspection_errors"]=scope_errors
    report["scope_inspection_status"]="partial" if scope_errors else "complete"
    import pathlib
    out=pathlib.Path("recovery-snapshot"); out.mkdir(exist_ok=True)
    (out/"nous-development-manager.json").write_text(json.dumps(report,indent=2,sort_keys=True)+"\n",encoding="utf-8")
    (out/"nous-development-manager.md").write_text(markdown(report),encoding="utf-8")
    summary=os.environ.get("GITHUB_STEP_SUMMARY")
    if summary:
        with open(summary,"a",encoding="utf-8") as handle: handle.write(markdown(report))
    print(f'NOUS manager: PRs={report["open_pr_count"]} high={report["finding_counts"]["high"]} medium={report["finding_counts"]["medium"]} review_errors={len(errors)} scope_errors={len(scope_errors)}')
    return 0

if __name__=="__main__":
    sys.exit(main())
