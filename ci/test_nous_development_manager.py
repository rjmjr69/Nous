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

    def test_missing_review_data_is_not_reported_as_zero(self):
        now=datetime(2026,12,23,tzinfo=timezone.utc)
        snapshot={"pull_requests":[{"number":3,"title":"Review","updated_at":"2026-12-23T00:00:00Z","workflow_runs":[{"status":"completed","conclusion":"success","name":"Docs"}]}],"main_workflow_runs":[]}
        report=manager.build_report(snapshot,{},now)
        self.assertIn("Review-thread state unavailable",report["findings"][0]["reasons"])
        self.assertEqual(report["finding_counts"]["medium"],1)
        self.assertEqual(report["finding_counts"]["info"],0)
        self.assertEqual(report["findings"][0]["priority"],"medium")

if __name__=="__main__": unittest.main()
