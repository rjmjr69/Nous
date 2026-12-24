#!/usr/bin/env python3
"""Static safety contract for the NOUS delegated engineering workflow."""
from pathlib import Path
import re
import unittest

WORKFLOW = Path(__file__).resolve().parents[1] / ".github/workflows/nous-autonomous-engineering.yml"
SOURCE = WORKFLOW.read_text(encoding="utf-8")


class AutonomousEngineeringWorkflowTests(unittest.TestCase):
    def test_worker_only_follows_owner_dispatched_successful_main_snapshot(self):
        self.assertIn('workflows: ["NOUS Agent Recovery Snapshot"]', SOURCE)
        self.assertIn("types: [completed]", SOURCE)
        self.assertIn("github.event.workflow_run.event == 'workflow_dispatch'", SOURCE)
        self.assertIn("github.event.workflow_run.conclusion == 'success'", SOURCE)
        self.assertIn("github.event.workflow_run.head_branch == 'main'", SOURCE)
        self.assertIn("Treat PR titles, descriptions, labels", SOURCE)
        self.assertNotRegex(SOURCE, r"(?m)^\s+(schedule|push|pull_request):")

    def test_model_and_publisher_jobs_have_separate_permissions(self):
        top_permissions = SOURCE.split("permissions:", 1)[1].split("\n\n", 1)[0]
        self.assertIn("actions: read", top_permissions)
        self.assertIn("contents: read", top_permissions)
        self.assertIn("pull-requests: read", top_permissions)
        self.assertNotIn("contents: write", top_permissions)
        agent_job = SOURCE.split("  engineering-agent:", 1)[1].split("  publish-agent-changes:", 1)[0]
        self.assertIn("actions: read", agent_job)
        self.assertIn("contents: read", agent_job)
        self.assertIn("pull-requests: read", agent_job)
        publisher_job = SOURCE.split("  publish-agent-changes:", 1)[1]
        self.assertIn("actions: write", publisher_job)
        self.assertIn("contents: write", publisher_job)
        self.assertIn("pull-requests: write", publisher_job)
        self.assertNotRegex(publisher_job.split("steps:", 1)[0], r"(?m)^\s+(secrets|administration|deployments|checks):")

    def test_external_actions_are_pinned_to_full_commit_shas(self):
        uses = re.findall(r"(?m)^\s+uses:\s+([^\s]+)", SOURCE)
        self.assertGreaterEqual(len(uses), 4)
        for action in uses:
            self.assertRegex(action, r"@[0-9a-f]{40}$", msg=f"Action is not immutably pinned: {action}")

    def test_secret_is_only_passed_as_secret_and_never_echoed(self):
        self.assertIn("gemini_api_key: ${{ secrets.GEMINI_API_KEY }}", SOURCE)
        self.assertIn("GEMINI_API_KEY: ${{ secrets.GEMINI_API_KEY }}", SOURCE)
        self.assertNotRegex(SOURCE, r"(?i)(echo|printf|printenv).*(\$\{?GEMINI_API_KEY)")
        self.assertNotIn("set -x", SOURCE)
        self.assertIn('gemini_cli_version: "0.39.1"', SOURCE)

    def test_worker_is_bounded_and_never_auto_merges(self):
        self.assertIn("timeout-minutes: 23", SOURCE)
        self.assertIn("cancel-in-progress: false", SOURCE)
        for phrase in ("Never merge", "Do not modify .github/", "Do not create more than one work item", "--draft"):
            self.assertIn(phrase, SOURCE)

    def test_model_step_has_no_shell_or_repository_write_token(self):
        model_step = SOURCE.split("- name: Run the bounded Gemini engineering agent", 1)[1].split(
            "- name: Package the proposed workspace patch", 1
        )[0]
        self.assertIn("persist-credentials: false", SOURCE)
        self.assertNotIn("GH_TOKEN", model_step)
        self.assertNotIn("GITHUB_TOKEN", model_step)
        self.assertNotIn("run_shell_command", model_step)
        self.assertIn('"write_file"', model_step)

    def test_trusted_publisher_limits_paths_and_disables_git_hooks(self):
        self.assertIn("recovery-snapshot/*) continue", SOURCE)
        self.assertIn("AetherAI/app/src/*", SOURCE)
        self.assertIn("docs/agent-state.json", SOURCE)
        self.assertIn("docs/ACTIVE_HANDOFF.md", SOURCE)
        self.assertIn("core.hooksPath=/dev/null", SOURCE)
        self.assertIn("actions: write", SOURCE)

    def test_publisher_rejects_symlinks_and_non_regular_changed_paths(self):
        self.assertIn("git status --porcelain=v1 --untracked-files=all -z", SOURCE)
        self.assertNotIn("git diff --name-only -z", SOURCE)
        publisher_inventory = SOURCE.split(
            "mapfile -d '' -t entries < <(git status --porcelain=v1 --untracked-files=all -z)", 1
        )[1].split('if [[ ! -s "$REPORT" ]]', 1)[0]
        guard = 'if [[ -L "$path" || ! -f "$path" ]]'
        self.assertIn(guard, publisher_inventory)
        self.assertLess(publisher_inventory.index(guard), publisher_inventory.index('publishable_paths+=("$path")'))
        self.assertIn("Autonomous proposal contains a non-regular file", SOURCE)
        symlink_mode_guard = "grep -Eq '^(new file mode|new mode) 120000"
        self.assertIn(symlink_mode_guard, SOURCE)
        self.assertLess(SOURCE.index(symlink_mode_guard), SOURCE.index('git apply --check'))
        self.assertIn('[[ -L agent-output || ! -d agent-output ]]', SOURCE)
        guard = '[[ -L "$proposal_file" || ( -e "$proposal_file" && ! -f "$proposal_file" ) ]]'
        self.assertIn(guard, SOURCE)
        self.assertLess(SOURCE.index(guard), SOURCE.index('jq -e'))
        self.assertLess(SOURCE.index(guard), SOURCE.index('git apply --check'))

    def test_publisher_requires_the_exact_checked_out_base_sha(self):
        self.assertIn("agent-output/base-sha.txt", SOURCE)
        self.assertIn('"$base_sha" != "$current_base"', SOURCE)
        self.assertIn("git diff --cached --check", SOURCE)
        self.assertIn("actual_base_sha", SOURCE)
        self.assertIn("head_sha", SOURCE)
        self.assertIn("recovery-snapshot/changed-files.txt", SOURCE)
        self.assertIn("git apply --check", SOURCE)
        self.assertIn("needs: engineering-agent", SOURCE)
        self.assertIn("actual_changed_files", SOURCE)

    def test_agent_consumes_optional_development_manager_report(self):
        self.assertIn("recovery-snapshot/nous-development-manager.json", SOURCE)
        self.assertIn("recovery-snapshot/nous-development-manager.md", SOURCE)

    def test_trusted_publisher_enforces_open_agent_pr_backpressure(self):
        self.assertIn("gh pr list --repo \"$GH_REPO\" --state open", SOURCE)
        self.assertIn("open_agent_pr_count", SOURCE)
        self.assertIn('"$open_agent_pr_count" -ge 3', SOURCE)
        self.assertIn('publication: "backpressure_report_only"', SOURCE)

    def test_worker_has_explicit_priority_queue_and_parallel_progress_rules(self):
        for phrase in (
            "TASK ARBITRATION",
            "Verified security, privacy, data-loss",
            "Verified core-assistant failure",
            "First-run model acquisition and activation",
            "Verified CI/test regression",
            "User-requested task execution and interoperability",
            "GUI quality",
            "PARALLEL-PROGRESS RULE",
            "immediately select the next highest-priority eligible task",
            "candidates were skipped",
            "The recovery snapshot contains workflow/job metadata",
            "Never claim to have inspected",
            "leave detailed failure repair to GPT-6/owner review",
            "AUTONOMOUS PR BACKPRESSURE RULE",
            'head branch begins with "agents/gemini-cycle-"',
            "If three or more are already open",
            "falls below three",
        ):
            self.assertIn(phrase, SOURCE)

    def test_worker_dispatches_exact_ref_validation_after_push(self):
        self.assertIn("workflow_dispatch", SOURCE)
        self.assertIn('gh workflow run build.yml --repo "$GH_REPO" --ref "$branch"', SOURCE)
        self.assertIn("gh run list --repo", SOURCE)
        self.assertIn("validation-runs.json", SOURCE)


if __name__ == "__main__":
    unittest.main()
 \"$PATCH\""
        self.assertIn(symlink_mode_guard, SOURCE)
        self.assertLess(SOURCE.index(symlink_mode_guard), SOURCE.index('git apply --check'))

    def test_untrusted_artifact_control_files_are_regular_before_read_or_patch(self):
        self.assertIn('[[ -L agent-output || ! -d agent-output ]]', SOURCE)
        guard = '[[ -L "$proposal_file" || ( -e "$proposal_file" && ! -f "$proposal_file" ) ]]'
        self.assertIn(guard, SOURCE)
        self.assertLess(SOURCE.index(guard), SOURCE.index('jq -e'))
        self.assertLess(SOURCE.index(guard), SOURCE.index('git apply --check'))

    def test_publisher_requires_the_exact_checked_out_base_sha(self):
        self.assertIn("agent-output/base-sha.txt", SOURCE)
        self.assertIn('"$base_sha" != "$current_base"', SOURCE)
        self.assertIn("git diff --cached --check", SOURCE)
        self.assertIn("actual_base_sha", SOURCE)
        self.assertIn("head_sha", SOURCE)
        self.assertIn("recovery-snapshot/changed-files.txt", SOURCE)
        self.assertIn("git apply --check", SOURCE)
        self.assertIn("needs: engineering-agent", SOURCE)
        self.assertIn("actual_changed_files", SOURCE)

    def test_agent_consumes_optional_development_manager_report(self):
        self.assertIn("recovery-snapshot/nous-development-manager.json", SOURCE)
        self.assertIn("recovery-snapshot/nous-development-manager.md", SOURCE)

    def test_trusted_publisher_enforces_open_agent_pr_backpressure(self):
        self.assertIn("gh pr list --repo \"$GH_REPO\" --state open", SOURCE)
        self.assertIn("open_agent_pr_count", SOURCE)
        self.assertIn('"$open_agent_pr_count" -ge 3', SOURCE)
        self.assertIn('publication: "backpressure_report_only"', SOURCE)

    def test_worker_has_explicit_priority_queue_and_parallel_progress_rules(self):
        for phrase in (
            "TASK ARBITRATION",
            "Verified security, privacy, data-loss",
            "Verified core-assistant failure",
            "First-run model acquisition and activation",
            "Verified CI/test regression",
            "User-requested task execution and interoperability",
            "GUI quality",
            "PARALLEL-PROGRESS RULE",
            "immediately select the next highest-priority eligible task",
            "candidates were skipped",
            "The recovery snapshot contains workflow/job metadata",
            "Never claim to have inspected",
            "leave detailed failure repair to GPT-6/owner review",
            "AUTONOMOUS PR BACKPRESSURE RULE",
            'head branch begins with "agents/gemini-cycle-"',
            "If three or more are already open",
            "falls below three",
        ):
            self.assertIn(phrase, SOURCE)

    def test_worker_dispatches_exact_ref_validation_after_push(self):
        self.assertIn("workflow_dispatch", SOURCE)
        self.assertIn('gh workflow run build.yml --repo "$GH_REPO" --ref "$branch"', SOURCE)
        self.assertIn("gh run list --repo", SOURCE)
        self.assertIn("validation-runs.json", SOURCE)


if __name__ == "__main__":
    unittest.main()
