import importlib.util
import unittest
from datetime import datetime, timezone
from pathlib import Path

spec=importlib.util.spec_from_file_location("manager",Path(__file__).with_name("nous_development_manager.py"))
manager=importlib.util.module_from_spec(spec); spec.loader.exec_module(manager)

class ManagerTests(unittest.TestCase):
    def test_failed_checks_stale_pr_and_unresolved_review_are_prioritized(self):
        now=datetime(2026,12,23,tzinfo=timezone.utc)
        snapshot={"main_sha":"abc","pull_requests":[{
            "number":12,"title":"Example","head_branch":"fix/example","head_sha":"def",
            "updated_at":"2026-12-14T00:00:00Z","url":"https://github.com/rjmjr69/Nous/pull/12",
            "mergeable":True,"mergeable_state":"clean","draft":False,
            "workflow_runs":[{"status":"completed","conclusion":"failure","name":"Android","html_url":"https://example.test/run"}]
        }],"main_workflow_runs":[]}
        report=manager.build_report(snapshot,{12:{"unresolved_threads":2,"resolved_threads":1,
            "approval_count":0,"changes_requested_count":1,"review_count":2,"thread_count_capped":False}},now)
        item=report["findings"][0]
        self.assertEqual(item["priority"],"high")
        self.assertIn("2 unresolved inline review thread(s)",item["reasons"])
        self.assertTrue(any("failed/timed-out" in reason for reason in item["reasons"]))
        self.assertEqual(report["finding_counts"]["high"],1)

    def test_only_each_reviewers_latest_current_head_decision_counts(self):
        reviews=[
            {"author":{"login":"alice"},"submittedAt":"2026-12-24T00:00:00Z","state":"CHANGES_REQUESTED","commit":{"oid":"head"}},
            {"author":{"login":"alice"},"submittedAt":"2026-12-24T00:05:00Z","state":"APPROVED","commit":{"oid":"head"}},
            {"author":{"login":"bob"},"submittedAt":"2026-12-24T00:06:00Z","state":"APPROVED","commit":{"oid":"old-head"}},
            {"author":{"login":"carol"},"submittedAt":"2026-12-24T00:07:00Z","state":"CHANGES_REQUESTED","commit":{"oid":"head"}},
        ]
        decisions=manager.latest_head_review_decisions(reviews,"head")
        self.assertEqual(decisions["reviewer_count"],2)
        self.assertEqual(decisions["approval_count"],1)
        self.assertEqual(decisions["changes_requested_count"],1)

    def test_exact_head_check_requires_expected_workflow_path(self):
        pr = {
            "head_sha": "a" * 40,
            "workflow_runs": [
                {"name": "Docs hygiene", "head_sha": "a" * 40, "path": ".github/workflows/untrusted.yml@refs/pull/1/merge",
                 "status": "completed", "conclusion": "success"},
                {"name": "Docs hygiene", "head_sha": "a" * 40, "path": ".github/workflows/docs-hygiene.yml@refs/pull/1/merge",
                 "status": "completed", "conclusion": "success"},
            ],
        }
        statuses = manager.exact_head_check_statuses(pr, ["Docs hygiene"])
        self.assertEqual(statuses["Docs hygiene"], "passed")

    def test_wrong_workflow_path_cannot_satisfy_required_check(self):
        pr = {
            "head_sha": "a" * 40,
            "workflow_runs": [
                {"name": "Docs hygiene", "head_sha": "a" * 40, "path": ".github/workflows/untrusted.yml@refs/pull/1/merge",
                 "status": "completed", "conclusion": "success"},
            ],
        }
        statuses = manager.exact_head_check_statuses(pr, ["Docs hygiene"])
        self.assertEqual(statuses["Docs hygiene"], "failed")

    def test_review_submission_page_cap_is_reported(self):
        now=datetime(2026,12,23,tzinfo=timezone.utc)
        snapshot={"pull_requests":[{"number":9,"title":"Review cap","updated_at":"2026-12-23T00:00:00Z","workflow_runs":[{"status":"completed","conclusion":"success","name":"Docs"}]}],"main_workflow_runs":[]}
        review={"unresolved_threads":0,"resolved_threads":0,"approval_count":1,"changes_requested_count":0,"review_count":100,"thread_count_capped":False,"review_page_capped":True}
        report=manager.build_report(snapshot,{9:review},now)
        self.assertTrue(any("100-review page limit" in reason for reason in report["findings"][0]["reasons"]))

    def test_missing_review_data_is_not_reported_as_zero(self):
        now=datetime(2026,12,23,tzinfo=timezone.utc)
        snapshot={"pull_requests":[{"number":3,"title":"Review","updated_at":"2026-12-23T00:00:00Z","workflow_runs":[{"status":"completed","conclusion":"success","name":"Docs"}]}],"main_workflow_runs":[]}
        report=manager.build_report(snapshot,{},now)
        self.assertIn("Review-thread state unavailable",report["findings"][0]["reasons"])
        self.assertEqual(report["finding_counts"]["medium"],1)
        self.assertEqual(report["finding_counts"]["info"],0)
        self.assertEqual(report["findings"][0]["priority"],"medium")


    def test_docs_only_pr_with_docs_hygiene_but_missing_continuity_is_flagged(self):
        now=datetime(2026,12,24,tzinfo=timezone.utc)
        snapshot={"pull_requests":[{"number":21,"title":"Docs only","head_sha":"head","changed_paths":["docs/README.md"],
            "updated_at":"2026-12-24T00:00:00Z","workflow_runs":[
                {"name":"Docs hygiene","head_sha":"head","path":".github/workflows/docs-hygiene.yml@refs/pull/1/merge","status":"completed","conclusion":"success"}]}],"main_workflow_runs":[]}
        report=manager.build_report(snapshot,{21:{"unresolved_threads":0,"resolved_threads":0,
            "approval_count":1,"changes_requested_count":0,"thread_count_capped":False}},now)
        item=report["findings"][0]
        self.assertIn("NOUS Agent Continuity Gate",item["required_checks"])
        self.assertEqual(item["required_checks"]["Docs hygiene"],"passed")
        self.assertEqual(item["required_checks"]["NOUS Agent Continuity Gate"],"missing")
        self.assertTrue(any("Missing required exact-head" in reason for reason in item["reasons"]))

    def test_android_pr_missing_android_ci_is_flagged_even_when_docs_checks_pass(self):
        now=datetime(2026,12,24,tzinfo=timezone.utc)
        snapshot={"pull_requests":[{"number":22,"title":"App change","head_sha":"head","changed_paths":["AetherAI/app/src/main/java/com/aetherai/app/MainActivity.kt"],
            "updated_at":"2026-12-24T00:00:00Z","workflow_runs":[
                {"name":"Docs hygiene","head_sha":"head","path":".github/workflows/docs-hygiene.yml@refs/pull/1/merge","status":"completed","conclusion":"success"},
                {"name":"NOUS Agent Continuity Gate","head_sha":"head","path":".github/workflows/agent-continuity.yml@refs/pull/1/merge","status":"completed","conclusion":"success"}]}],"main_workflow_runs":[]}
        report=manager.build_report(snapshot,{22:{"unresolved_threads":0,"resolved_threads":0,
            "approval_count":1,"changes_requested_count":0,"thread_count_capped":False}},now)
        item=report["findings"][0]
        self.assertEqual(item["required_checks"]["NOUS Android CI — committed source"],"missing")
        self.assertEqual(item["required_checks"]["NOUS Android agent process-death recovery test"],"missing")

    def test_android_ci_passed_but_missing_process_death_is_not_a_pass(self):
        now=datetime(2026,12,24,tzinfo=timezone.utc)
        snapshot={"pull_requests":[{"number":23,"title":"App change","head_sha":"head","changed_paths":["AetherAI/app/src/main/java/com/aetherai/app/MainActivity.kt"],
            "updated_at":"2026-12-24T00:00:00Z","workflow_runs":[
                {"name":"Docs hygiene","head_sha":"head","path":".github/workflows/docs-hygiene.yml@refs/pull/1/merge","status":"completed","conclusion":"success"},
                {"name":"NOUS Agent Continuity Gate","head_sha":"head","path":".github/workflows/agent-continuity.yml@refs/pull/1/merge","status":"completed","conclusion":"success"},
                {"name":"NOUS Android CI — committed source","head_sha":"head","path":".github/workflows/build.yml@refs/pull/1/merge","status":"completed","conclusion":"success"}]}],"main_workflow_runs":[]}
        report=manager.build_report(snapshot,{23:{"unresolved_threads":0,"resolved_threads":0,
            "approval_count":1,"changes_requested_count":0,"thread_count_capped":False}},now)
        item=report["findings"][0]
        self.assertEqual(item["required_checks"]["NOUS Android CI — committed source"],"passed")
        self.assertEqual(item["required_checks"]["NOUS Android agent process-death recovery test"],"missing")
        self.assertTrue(any("process-death recovery test" in reason for reason in item["reasons"]))


    def test_sms_dispatcher_android_change_does_not_require_process_death(self):
        checks, scope = manager.required_checks_for_paths(
            ["AetherAI/app/src/main/java/com/aetherai/app/data/SmsActionDispatcher.kt"],
            "main")
        self.assertEqual(scope, "android")
        self.assertIn("NOUS Android CI — committed source", checks)
        self.assertNotIn("NOUS Agent Continuity Gate", checks)
        self.assertNotIn("NOUS Android agent process-death recovery test", checks)

    def test_stacked_child_defers_main_only_process_death_gate(self):
        now=datetime(2026,12,24,tzinfo=timezone.utc)
        snapshot={"pull_requests":[{"number":24,"title":"Stacked Android child","base_branch":"fix/sms-owner-safe-dispatch-20261223",
            "head_sha":"head","changed_paths":["AetherAI/app/src/main/java/com/aetherai/app/MainActivity.kt"],
            "updated_at":"2026-12-24T00:00:00Z","workflow_runs":[
                {"name":"Docs hygiene","head_sha":"head","path":".github/workflows/docs-hygiene.yml@refs/pull/1/merge","status":"completed","conclusion":"success"},
                {"name":"NOUS Agent Continuity Gate","head_sha":"head","path":".github/workflows/agent-continuity.yml@refs/pull/1/merge","status":"completed","conclusion":"success"},
                {"name":"NOUS Android CI — committed source","head_sha":"head","path":".github/workflows/build.yml@refs/pull/1/merge","status":"completed","conclusion":"success"}]}],
            "main_workflow_runs":[]}
        report=manager.build_report(snapshot,{24:{"unresolved_threads":0,"resolved_threads":0,
            "approval_count":1,"changes_requested_count":0,"thread_count_capped":False}},now)
        self.assertEqual(report["findings"], [])
        required, _ = manager.required_checks_for_paths(["AetherAI/app/src/main/java/com/aetherai/app/MainActivity.kt"], "fix/sms-owner-safe-dispatch-20261223")
        self.assertEqual(required, ["Docs hygiene"])

    def test_process_death_policy_matches_pull_request_workflow_paths(self):
        workflow_path = Path(__file__).resolve().parents[1] / ".github/workflows/agent-process-death.yml"
        workflow = workflow_path.read_text(encoding="utf-8")
        pull_request_block = workflow.split("  pull_request:", 1)[1].split("  workflow_dispatch:", 1)[0]
        paths_block = pull_request_block.split("    paths:", 1)[1]
        pull_request_paths = {
            line.strip()[3:-1]
            for line in paths_block.splitlines()
            if line.strip().startswith("- '") and line.strip().endswith("'")
        }
        self.assertEqual(set(manager.PROCESS_DEATH_PATHS), pull_request_paths)

    def test_main_targeting_a2a_journal_paths_require_process_death(self):
        for path in (
            "AetherAI/app/src/main/java/com/aetherai/app/data/A2aRemoteTaskJournal.kt",
            "AetherAI/app/src/main/java/com/aetherai/app/data/A2aDelegationCoordinator.kt",
            "AetherAI/app/src/test/java/com/aetherai/app/data/A2aRemoteTaskJournalTest.kt",
        ):
            checks, scope = manager.required_checks_for_paths([path], "main")
            self.assertEqual(scope, "android")
            self.assertIn("NOUS Android agent process-death recovery test", checks)

    def test_stacked_a2a_child_defers_process_death_to_main_parent(self):
        checks, scope = manager.required_checks_for_paths(
            ["AetherAI/app/src/main/java/com/aetherai/app/data/A2aRemoteTaskJournal.kt"],
            "feature/connected-agent-parent")
        self.assertEqual(scope, "android")
        self.assertEqual(checks, ["Docs hygiene"])

    def test_main_targeting_lifecycle_path_requires_process_death(self):
        checks, scope = manager.required_checks_for_paths(
            ["AetherAI/app/src/main/java/com/aetherai/app/data/NousBackgroundLifecycleCoordinator.kt"],
            "main")
        self.assertEqual(scope, "android")
        self.assertIn("NOUS Android agent process-death recovery test", checks)


    def test_continuity_is_required_only_for_main_targeting_continuity_paths(self):
        main_checks, _ = manager.required_checks_for_paths(["docs/ROADMAP.md"], "main")
        child_checks, _ = manager.required_checks_for_paths(["docs/ROADMAP.md"], "feature/parent-pr")
        self.assertIn("NOUS Agent Continuity Gate", main_checks)
        self.assertNotIn("NOUS Agent Continuity Gate", child_checks)

    def test_android_ci_is_required_only_for_main_targeting_android_paths(self):
        path = "AetherAI/app/src/main/java/com/aetherai/app/data/SmsActionDispatcher.kt"
        main_checks, _ = manager.required_checks_for_paths([path], "main")
        child_checks, _ = manager.required_checks_for_paths([path], "fix/sms-owner-safe-dispatch-20261223")
        self.assertIn("NOUS Android CI — committed source", main_checks)
        self.assertNotIn("NOUS Android CI — committed source", child_checks)

    def test_recovery_snapshot_is_required_for_manager_files_on_stacked_child(self):
        now=datetime(2026,12,24,tzinfo=timezone.utc)
        snapshot={"pull_requests":[{"number":25,"title":"Manager child","base_branch":"automation/nous-development-manager-20261223",
            "head_sha":"head","changed_paths":["ci/nous_development_manager.py"],
            "updated_at":"2026-12-24T00:00:00Z","workflow_runs":[
                {"name":"Docs hygiene","head_sha":"head","path":".github/workflows/docs-hygiene.yml@refs/pull/1/merge","status":"completed","conclusion":"success"}]}],
            "main_workflow_runs":[]}
        report=manager.build_report(snapshot,{25:{"unresolved_threads":0,"resolved_threads":0,
            "approval_count":1,"changes_requested_count":0,"thread_count_capped":False}},now)
        required=report["findings"][0]["required_checks"]
        self.assertEqual(required["Docs hygiene"],"passed")
        self.assertEqual(required["NOUS Agent Recovery Snapshot"],"missing")
        self.assertNotIn("NOUS Agent Continuity Gate",required)
        self.assertNotIn("NOUS Android CI — committed source",required)



if __name__=="__main__": unittest.main()
