import unittest

from snapshot_agent_processes import (
    api_get_paginated,
    attempt_jobs_path,
    next_page_url,
    summarize_job,
    summarize_run,
    select_runs_for_snapshot,
    select_latest_runs_per_workflow,
)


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

    def test_pagination_collects_every_open_pr_page(self):
        first = "/repos/rjmjr69/Nous/pulls?state=open&per_page=100"
        second = "https://api.github.com/repos/rjmjr69/Nous/pulls?state=open&per_page=100&page=2"
        responses = {
            first: ([{"number": 1}], second),
            second: ([{"number": 101}], None),
        }
        calls = []

        def fake_fetch(path):
            calls.append(path)
            return responses[path]

        pulls = api_get_paginated(first, fetch_page=fake_fetch)
        self.assertEqual([pull["number"] for pull in pulls], [1, 101])
        self.assertEqual(calls, [first, second])

    def test_jobs_endpoint_is_bound_to_the_recorded_run_attempt(self):
        self.assertEqual(
            attempt_jobs_path("rjmjr69/Nous", 456, 2),
            "/repos/rjmjr69/Nous/actions/runs/456/attempts/2/jobs?per_page=100",
        )

    def test_snapshot_selection_keeps_all_active_runs_beyond_history_limit(self):
        runs = [
            {"id": index, "status": "in_progress" if index <= 25 else "completed"}
            for index in range(1, 51)
        ]

        selected = select_runs_for_snapshot(runs, historical_limit=20)

        active_ids = {run["id"] for run in selected if run["status"] == "in_progress"}
        historical_ids = {run["id"] for run in selected if run["status"] == "completed"}
        self.assertEqual(active_ids, set(range(1, 26)))
        self.assertEqual(historical_ids, set(range(26, 46)))
        self.assertEqual(len(selected), 45)

    def test_pending_and_requested_runs_are_retained_as_active(self):
        runs = [
            {"id": 1, "status": "pending"},
            {"id": 2, "status": "requested"},
            {"id": 3, "status": "completed"},
        ]
        selected = select_runs_for_snapshot(runs, historical_limit=0)
        self.assertEqual([run["id"] for run in selected], [1, 2])

    def test_workflow_deduplication_never_drops_pending_or_requested_runs(self):
        runs = [
            {"id": 1, "workflow_id": 7, "name": "Android CI", "status": "pending", "created_at": "2026-12-15T01:00:00Z"},
            {"id": 2, "workflow_id": 7, "name": "Android CI", "status": "completed", "created_at": "2026-12-15T02:00:00Z"},
            {"id": 3, "workflow_id": 7, "name": "Android CI", "status": "requested", "created_at": "2026-12-15T00:30:00Z"},
            {"id": 4, "workflow_id": 7, "name": "Android CI", "status": "completed", "created_at": "2026-12-14T23:00:00Z"},
            {"id": 5, "workflow_id": 8, "name": "Process death", "status": "in_progress", "created_at": "2026-12-15T01:30:00Z"},
            {"id": 6, "workflow_id": 8, "name": "Process death", "status": "completed", "created_at": "2026-12-15T02:30:00Z"},
        ]

        selected = select_latest_runs_per_workflow(runs)

        self.assertEqual({run["id"] for run in selected}, {1, 2, 3, 5, 6})
        self.assertNotIn(4, {run["id"] for run in selected})

    def test_next_page_url_uses_the_rel_next_link(self):
        header = (
            '<https://api.github.com/repos/rjmjr69/Nous/pulls?page=2>; rel="next", '
            '<https://api.github.com/repos/rjmjr69/Nous/pulls?page=9>; rel="last"'
        )
        self.assertEqual(
            next_page_url(header),
            "https://api.github.com/repos/rjmjr69/Nous/pulls?page=2",
        )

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
