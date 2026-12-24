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

    def test_github_workflow_paths_match_their_required_checks(self):
        release_required, release_not_applicable = manager.required_checks_for_files(
            [".github/workflows/release.yml"]
        )
        self.assertIn("NOUS Agent Continuity Gate", release_required)
        self.assertIn("Validate NOUS release workflow", release_required)
        self.assertNotIn("NOUS Android CI — committed source", release_required)
        self.assertNotIn("Validate NOUS release workflow", release_not_applicable)

        build_required, _ = manager.required_checks_for_files(
            [".github/workflows/build.yml"]
        )
        self.assertIn("NOUS Android CI — committed source", build_required)
        self.assertIn("NOUS Agent Continuity Gate", build_required)

    def test_docs_only_pr_with_docs_hygiene_and_continuity_success_has_no_missing_checks(self):
        now=datetime(2026,12,23,tzinfo=timezone.utc)
        snapshot={"pull_requests":[{
            "number":20,"title":"Docs","head_sha":"sha-docs","updated_at":"2026-12-23T00:00:00Z",
            "draft":False,
            "workflow_runs":[
                {"name":"Docs hygiene","head_sha":"sha-docs","status":"completed","conclusion":"success"},
                {"name":"NOUS Agent Continuity Gate","head_sha":"sha-docs","status":"completed","conclusion":"success"},
            ],
        }],"main_workflow_runs":[]}
        review={"unresolved_threads":0,"resolved_threads":0,"approval_count":1,"changes_requested_count":0,"review_count":1,"thread_count_capped":False}
        report=manager.build_report(snapshot,{20:review},now,changed_files_map={20:["docs/ROADMAP.md"]})
        self.assertEqual(report["findings"],[])
        check_eval=manager.evaluate_required_checks(snapshot["pull_requests"][0],["docs/ROADMAP.md"])
        self.assertEqual(check_eval["missing"],[])
        self.assertEqual(check_eval["non_success"],[])
        self.assertIn("NOUS Android CI — committed source",check_eval["not_applicable"])
        self.assertIn("NOUS Android agent process-death recovery test",check_eval["not_applicable"])

    def test_app_pr_missing_android_ci_is_flagged_distinctly(self):
        now=datetime(2026,12,23,tzinfo=timezone.utc)
        snapshot={"pull_requests":[{
            "number":21,"title":"App parser","head_sha":"sha-app","updated_at":"2026-12-23T00:00:00Z",
            "draft":False,
            "workflow_runs":[
                {"name":"Docs hygiene","head_sha":"sha-app","status":"completed","conclusion":"success"},
            ],
        }],"main_workflow_runs":[]}
        review={"unresolved_threads":0,"resolved_threads":0,"approval_count":1,"changes_requested_count":0,"review_count":1,"thread_count_capped":False}
        files=["AetherAI/app/src/main/java/com/aetherai/app/data/WebSearchHelper.kt"]
        report=manager.build_report(snapshot,{21:review},now,changed_files_map={21:files})
        item=report["findings"][0]
        self.assertIn("Missing required exact-head check: NOUS Android CI — committed source",item["reasons"])
        self.assertIn("NOUS Android agent process-death recovery test",item["required_checks"]["not_applicable"])
        self.assertEqual(item["priority"],"medium")

    def test_app_pr_with_android_ci_passed_but_process_death_absent_is_flagged(self):
        now=datetime(2026,12,23,tzinfo=timezone.utc)
        snapshot={"pull_requests":[{
            "number":22,"title":"MainActivity change","head_sha":"sha-pd","updated_at":"2026-12-23T00:00:00Z",
            "draft":False,
            "workflow_runs":[
                {"name":"Docs hygiene","head_sha":"sha-pd","status":"completed","conclusion":"success"},
                {"name":"NOUS Android CI — committed source","head_sha":"sha-pd","status":"completed","conclusion":"success"},
            ],
        }],"main_workflow_runs":[]}
        review={"unresolved_threads":0,"resolved_threads":0,"approval_count":1,"changes_requested_count":0,"review_count":1,"thread_count_capped":False}
        files=["AetherAI/app/src/main/java/com/aetherai/app/MainActivity.kt"]
        report=manager.build_report(snapshot,{22:review},now,changed_files_map={22:files})
        item=report["findings"][0]
        self.assertIn("Missing required exact-head check: NOUS Android agent process-death recovery test",item["reasons"])
        self.assertIn("NOUS Android CI — committed source",item["required_checks"]["passed"])
        self.assertNotIn("NOUS Android CI — committed source",item["required_checks"]["missing"])
        self.assertIn("Validate NOUS release workflow",item["required_checks"]["not_applicable"])

    def test_skipped_cancelled_and_stale_head_checks_are_not_passes(self):
        pr={
            "number":23,"head_sha":"sha-new",
            "workflow_runs":[
                {"name":"Docs hygiene","head_sha":"sha-new","status":"completed","conclusion":"skipped"},
                {"name":"NOUS Android CI — committed source","head_sha":"sha-old","status":"completed","conclusion":"success"},
                {"name":"NOUS Android agent process-death recovery test","head_sha":"sha-new","status":"completed","conclusion":"cancelled"},
            ],
        }
        files=["AetherAI/app/src/main/java/com/aetherai/app/MainActivity.kt"]
        result=manager.evaluate_required_checks(pr,files)
        self.assertEqual(result["passed"],[])
        self.assertIn("NOUS Android CI — committed source",result["missing"])
        non_success={entry["name"]:entry["conclusion"] for entry in result["non_success"]}
        self.assertEqual(non_success["Docs hygiene"],"skipped")
        self.assertEqual(non_success["NOUS Android agent process-death recovery test"],"cancelled")

    def test_workflow_runs_without_a_head_sha_are_not_exact_head_evidence(self):
        pr={
            "number":25,
            "head_sha":"sha-current",
            "workflow_runs":[
                {"name":"Docs hygiene","status":"completed","conclusion":"success"},
            ],
        }
        result=manager.evaluate_required_checks(pr,["docs/ROADMAP.md"])
        self.assertEqual(result["passed"],[])
        self.assertIn("Docs hygiene",result["missing"])

    def test_capped_changed_file_scope_conservatively_requires_every_gate(self):
        pr={"number":26,"head_sha":"sha-current","workflow_runs":[]}
        result=manager.evaluate_required_checks(pr,["docs/ROADMAP.md"],scope_capped=True)
        self.assertEqual(result["required"],[name for name,_ in manager.REQUIRED_CHECK_POLICY])
        self.assertEqual(result["not_applicable"],[])
        self.assertEqual(result["scope_capped"],True)

    def test_unavailable_changed_files_scope_is_reported_not_assumed_clean(self):
        now=datetime(2026,12,23,tzinfo=timezone.utc)
        snapshot={"pull_requests":[{
            "number":24,"title":"Unknown scope","head_sha":"sha-u","updated_at":"2026-12-23T00:00:00Z",
            "draft":False,
            "workflow_runs":[{"name":"Docs hygiene","head_sha":"sha-u","status":"completed","conclusion":"success"}],
        }],"main_workflow_runs":[]}
        review={"unresolved_threads":0,"resolved_threads":0,"approval_count":1,"changes_requested_count":0,"review_count":1,"thread_count_capped":False}
        report=manager.build_report(snapshot,{24:review},now,changed_files_map={24:None})
        item=report["findings"][0]
        self.assertEqual(item["required_checks"]["scope_status"],"unavailable")
        self.assertTrue(any("Changed-file scope unavailable" in reason for reason in item["reasons"]))
        self.assertNotIn("Required check status:",manager.markdown(report))

if __name__=="__main__": unittest.main()
