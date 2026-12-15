import unittest

from snapshot_agent_processes import summarize_job, summarize_run


class AgentRecoverySnapshotTests(unittest.TestCase):
    def test_job_snapshot_preserves_recovery_identifiers_and_state(self):
        job = summarize_job({
            "id": 123,
            "name": "Full and Lite validation",
            "status": "in_progress",
            "conclusion": None,
            "started_at": "2026-12-15T03:00:00Z",
            "completed_at": None,
            "html_url": "https://github.com/rjmjr69/Nous/actions/runs/1/job/123",
        })
        self.assertEqual(job["id"], 123)
        self.assertEqual(job["status"], "in_progress")
        self.assertIsNone(job["conclusion"])
        self.assertIn("/job/123", job["html_url"])

    def test_run_snapshot_binds_workflow_to_exact_head(self):
        run = summarize_run({
            "id": 456,
            "name": "NOUS Android CI",
            "workflow_id": 7,
            "event": "pull_request",
            "status": "queued",
            "conclusion": None,
            "head_branch": "feature/gui",
            "head_sha": "a" * 40,
            "run_number": 88,
            "run_attempt": 2,
            "created_at": "2026-12-15T03:00:00Z",
            "updated_at": "2026-12-15T03:01:00Z",
            "html_url": "https://github.com/rjmjr69/Nous/actions/runs/456",
        }, [{"id": 123, "name": "Full and Lite", "status": "queued"}])
        self.assertEqual(run["head_sha"], "a" * 40)
        self.assertEqual(run["run_attempt"], 2)
        self.assertEqual(run["jobs"][0]["id"], 123)
        self.assertEqual(run["jobs"][0]["status"], "queued")


if __name__ == "__main__":
    unittest.main()
