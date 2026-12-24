#!/usr/bin/env python3
"""Turn the NOUS recovery snapshot into a read-only, prioritized project health report."""
from __future__ import annotations
import fnmatch, json, os, sys, urllib.request, urllib.error
from datetime import datetime, timezone

REPOSITORY = os.environ.get("GITHUB_REPOSITORY", "rjmjr69/Nous")
TOKEN = os.environ.get("GITHUB_TOKEN", "")
API = os.environ.get("GITHUB_API_URL", "https://api.github.com").rstrip("/")
OWNER, NAME = REPOSITORY.split("/", 1)

def parse_time(value: str | None) -> datetime | None:
    if not value:
        return None
    return datetime.fromisoformat(value.replace("Z", "+00:00"))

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


REQUIRED_CHECKS = {
    "docs": ("Docs hygiene", "NOUS Agent Continuity Gate"),
    "android": ("NOUS Android CI — committed source",),
    "process_death": ("NOUS Android agent process-death recovery test",),
}

# Keep this list aligned with the pull_request.paths filter in
# .github/workflows/agent-process-death.yml. That workflow only runs for PRs
# targeting main, so stacked child PRs defer this gate to their eventual
# main-targeting parent after the child changes are integrated.
PROCESS_DEATH_PATHS = (
    "aetherai/app/src/debug/**",
    "aetherai/app/src/main/java/com/aetherai/app/agent/**",
    "aetherai/app/src/main/java/com/aetherai/app/data/nouscapabilitygrant*.kt",
    "aetherai/app/src/main/java/com/aetherai/app/data/nousbackgroundlifecyclecoordinator.kt",
    "aetherai/app/src/main/java/com/aetherai/app/data/nousheartbeatworker.kt",
    "aetherai/app/src/main/java/com/aetherai/app/data/noustriggerengine.kt",
    "aetherai/app/src/main/java/com/aetherai/app/data/nousdeepcontrolguard.kt",
    "aetherai/app/src/test/java/com/aetherai/app/data/nousbackgroundlifecyclepolicypersistencetest.kt",
    "aetherai/app/src/test/java/com/aetherai/app/data/noustriggerenginedurabilitytest.kt",
    "aetherai/app/src/test/java/com/aetherai/app/data/nouscapabilitygrantstoretest.kt",
    "aetherai/app/src/test/java/com/aetherai/app/agent/**",
    "aetherai/app/src/main/java/com/aetherai/app/securekeyvault.kt",
    "aetherai/app/src/main/java/com/aetherai/app/nousapplication.kt",
    "aetherai/app/src/main/java/com/aetherai/app/mainactivity.kt",
    "aetherai/app/src/main/androidmanifest.xml",
    "aetherai/app/src/debug/androidmanifest.xml",
    "aetherai/gradlew",
    "aetherai/gradle/wrapper/gradle-wrapper.jar",
    "aetherai/gradle/wrapper/gradle-wrapper.properties",
    ".github/workflows/agent-process-death.yml",
    "scripts/test-agent-process-death.sh",
    "scripts/run-agent-process-death-ci.sh",
)


def required_checks_for_paths(paths: list[str], base_branch: str = "main") -> tuple[list[str], str]:
    """Select exact-head gates from changed paths and the PR's actual base branch."""
    normalized = [path.lower() for path in paths]
    android_scope = any(
        path.startswith(("aetherai/app/", "aetherai/build.gradle", "aetherai/settings.gradle", "gradle/"))
        or path in {"build.gradle.kts", "settings.gradle.kts", "gradle.properties"}
        for path in normalized
    )
    checks = list(REQUIRED_CHECKS["docs"])
    if android_scope:
        checks.extend(REQUIRED_CHECKS["android"])
    process_death_scope = (
        base_branch.lower() == "main"
        and any(fnmatch.fnmatchcase(path, pattern) for path in normalized for pattern in PROCESS_DEATH_PATHS)
    )
    if process_death_scope:
        checks.extend(REQUIRED_CHECKS["process_death"])
    return list(dict.fromkeys(checks)), ("android" if android_scope else "docs")


def exact_head_check_statuses(pr: dict, required_checks: list[str]) -> dict[str, str]:
    """A gate passes only when a completed successful run exists on this exact PR head."""
    head_sha = pr.get("head_sha")
    runs = [run for run in pr.get("workflow_runs", []) if run.get("head_sha") == head_sha]
    statuses: dict[str, str] = {}
    for name in required_checks:
        matching = [run for run in runs if run.get("name") == name]
        if not matching:
            statuses[name] = "missing"
            continue
        matching.sort(key=lambda run: (run.get("created_at") or "", run.get("run_attempt") or 0), reverse=True)
        latest = matching[0]
        if latest.get("status") in {"queued", "in_progress", "waiting"}:
            statuses[name] = "pending"
        elif latest.get("status") == "completed" and latest.get("conclusion") == "success":
            statuses[name] = "passed"
        else:
            statuses[name] = "failed"
    return statuses


def build_report(snapshot: dict, reviews: dict[int, dict], now: datetime | None = None) -> dict:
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
        failed = [run for run in pr.get("workflow_runs", []) if run.get("status") == "completed" and run.get("conclusion") in {"failure", "timed_out", "action_required"}]
        active = [run for run in pr.get("workflow_runs", []) if run.get("status") in {"queued", "in_progress", "waiting"}]
        changed_paths = pr.get("changed_paths")
        check_statuses: dict[str, str] = {}
        required_checks: list[str] = []
        scope = "unknown"
        if isinstance(changed_paths, list):
            required_checks, scope = required_checks_for_paths(changed_paths, pr.get("base_branch") or "main")
            check_statuses = exact_head_check_statuses(pr, required_checks)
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
        if scope != "unknown":
            missing = [name for name, status in check_statuses.items() if status == "missing"]
            pending = [name for name, status in check_statuses.items() if status == "pending"]
            failed_required = [name for name, status in check_statuses.items() if status == "failed"]
            if missing:
                if severity == "info": severity = "medium"
                reasons.append("Missing required exact-head gate(s): " + ", ".join(missing))
                actions.append("Run each missing scope-required workflow on the current PR head; absence is not a pass.")
            if pending:
                if severity == "info": severity = "medium"
                reasons.append("Required exact-head gate(s) still pending: " + ", ".join(pending))
                actions.append("Wait for all required exact-head workflows to complete before integration.")
            if failed_required:
                severity = "high"
                reasons.append("Required exact-head gate(s) failed: " + ", ".join(failed_required))
                actions.append("Inspect and fix each failed required workflow on the current PR head.")
            if pr.get("changed_paths_capped"):
                if severity == "info": severity = "medium"
                reasons.append("Changed-file list reached the pagination safety cap; scope classification may be incomplete")
                actions.append("Inspect the complete changed-file list before relying on this scope assessment.")
        if not pr.get("workflow_runs"):
            reasons.append("No workflow runs recorded for this exact PR head")
            if severity == "info": severity = "medium"
            actions.append("Run required exact-head validation before considering integration.")
        if active:
            reasons.append(f"{len(active)} workflow run(s) still active")
            actions.append("Let active checks finish; avoid duplicate reruns while jobs are in progress.")
        if reasons:
            findings.append({
                "priority": severity, "pr": number, "title": pr.get("title"),
                "branch": pr.get("head_branch"), "head_sha": pr.get("head_sha"),
                "updated_at": pr.get("updated_at"), "inactive_days": age,
                "url": pr.get("url"), "reasons": reasons, "recommended_actions": list(dict.fromkeys(actions)),
                "review": review, "changed_paths": changed_paths, "required_checks": check_statuses, "failed_runs": [{"name":r.get("name"),"url":r.get("html_url"),"conclusion":r.get("conclusion")} for r in failed],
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
          "process_death_scope":"Required only for PRs targeting main whose changed paths match the pull_request.paths filter in .github/workflows/agent-process-death.yml. Stacked PRs targeting another branch defer this gate to the eventual main-targeting parent.",
          "note":"PR updated_at is an inactivity proxy. Required gates are classified from changed paths and base branch and must have a completed successful run on the exact current PR head; missing, pending, skipped, cancelled and failed gates are not passes. Review query absence is never treated as zero."}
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
        if item.get("recommended_actions"): lines += ["", "Recommended next actions:"] + [f'- {action}' for action in item["recommended_actions"]]
        lines.append("")
    lines += ["---", "This report is read-only. It does not edit code, merge/close PRs, rerun jobs, change permissions, or touch installed APKs."]
    return "\n".join(lines)+"\n"

def main() -> int:
    source=os.environ.get("NOUS_SNAPSHOT_PATH","recovery-snapshot/agent-recovery-snapshot.json")
    with open(source,encoding="utf-8") as handle: snapshot=json.load(handle)
    review_map={}
    errors=[]
    for pr in snapshot.get("pull_requests",[]):
        try: review_map[pr["number"]]=graphql_review_state(pr["number"], pr.get("head_sha", ""))
        except Exception as error: errors.append({"pr":pr["number"],"error":str(error)})
    report=build_report(snapshot,review_map)
    report["review_inspection_errors"]=errors
    if errors:
        report["review_inspection_status"]="partial"
    else:
        report["review_inspection_status"]="complete"
    import pathlib
    out=pathlib.Path("recovery-snapshot"); out.mkdir(exist_ok=True)
    (out/"nous-development-manager.json").write_text(json.dumps(report,indent=2,sort_keys=True)+"\n",encoding="utf-8")
    (out/"nous-development-manager.md").write_text(markdown(report),encoding="utf-8")
    summary=os.environ.get("GITHUB_STEP_SUMMARY")
    if summary:
        with open(summary,"a",encoding="utf-8") as handle: handle.write(markdown(report))
    print(f'NOUS manager: PRs={report["open_pr_count"]} high={report["finding_counts"]["high"]} medium={report["finding_counts"]["medium"]} review_errors={len(errors)}')
    return 0

if __name__=="__main__":
    sys.exit(main())
