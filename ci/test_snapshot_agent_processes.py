import unittest

from snapshot_agent_processes import summarize_job, summarize_run, summarize_pull_request, exclude_current_run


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

    def test_snapshot_does_not_register_its_own_run_as_external_work(self):
        runs = [
            {"id": 100, "name": "snapshot", "status": "in_progress"},
            {"id": 101, "name": "build", "status": "in_progress"},
        ]
        selected = exclude_current_run(runs, "100")
        self.assertEqual([run["id"] for run in selected], [101])
        self.assertEqual(len(exclude_current_run(runs, None)), 2)

    def test_pull_snapshot_preserves_exact_refs_and_merge_block_state(self):
        pull = summarize_pull_request({
            "number": 195,
            "title": "Scheduler hardening",
            "state": "open",
            "draft": False,
            "base": {"ref": "main", "sha": "a" * 40},
            "head": {"ref": "feature/scheduler", "sha": "b" * 40},
            "mergeable": True,
            "mergeable_state": "blocked",
            "changed_files": 12,
            "updated_at": "2026-12-15T02:38:49Z",
            "html_url": "https://github.com/rjmjr69/Nous/pull/195",
        }, [{"id": 123, "head_sha": "b" * 40}])
        self.assertEqual(pull["head_sha"], "b" * 40)
        self.assertEqual(pull["base_sha"], "a" * 40)
        self.assertTrue(pull["mergeable"])
        self.assertEqual(pull["mergeable_state"], "blocked")
        self.assertEqual(pull["workflow_runs"][0]["head_sha"], "b" * 40)

    def test_run_snapshot_binds_workflow_to_exact_head(self):
        run = summarize_run({
            "id": 456,
            "name": "NOUS Android CI",
            "workflow_id": 7,
            "path": ".github/workflows/build.yml@refs/pull/195/merge",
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
        self.assertEqual(run["path"], ".github/workflows/build.yml@refs/pull/195/merge")
        self.assertEqual(run["run_attempt"], 2)
        self.assertEqual(run["jobs"][0]["id"], 123)
        self.assertEqual(run["jobs"][0]["status"], "queued")


if __name__ == "__main__":
    unittest.main()
