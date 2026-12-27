#!/usr/bin/env python3
"""Static and executed safety contract for the NOUS delegated engineering workflow."""
from contextlib import contextmanager
import os
from pathlib import Path
import re
import subprocess
import tempfile
import unittest

WORKFLOW = Path(__file__).resolve().parents[1] / ".github/workflows/nous-autonomous-engineering.yml"
SOURCE = WORKFLOW.read_text(encoding="utf-8")


def _section(start: str, end: str) -> str:
    """Return the exact shell guard block shipped in the workflow."""
    begin = SOURCE.index(start)
    finish = SOURCE.index(end, begin)
    return SOURCE[begin:finish]


def _run_bash(script: str, cwd: Path) -> subprocess.CompletedProcess[str]:
    return subprocess.run(
        ["bash", "-c", f"set -euo pipefail\n{script}"],
        cwd=cwd,
        capture_output=True,
        text=True,
        timeout=30,
        check=False,
    )


def _output(result: subprocess.CompletedProcess[str]) -> str:
    return result.stdout + result.stderr


@contextmanager
def _temp_repo():
    with tempfile.TemporaryDirectory() as tmp:
        root = Path(tmp)
        subprocess.run(["git", "init", "-q"], cwd=root, check=True)
        subprocess.run(
            [
                "git", "-c", "user.name=contract-test", "-c", "user.email=contract-test@example.invalid",
                "commit", "-q", "--allow-empty", "-m", "base",
            ],
            cwd=root,
            check=True,
        )
        yield root


class AutonomousEngineeringWorkflowTests(unittest.TestCase):
    def test_worker_only_follows_owner_dispatched_successful_main_snapshot(self):
        self.assertIn('workflows: ["NOUS Agent Recovery Snapshot"]', SOURCE)
        self.assertIn("types: [completed]", SOURCE)
        self.assertIn("github.event.workflow_run.event == 'workflow_dispatch'", SOURCE)
        self.assertIn("github.event.workflow_run.conclusion == 'success'", SOURCE)
        self.assertIn("github.event.workflow_run.head_branch == 'main'", SOURCE)
        self.assertIn("Treat PR titles, descriptions, labels", SOURCE)
        self.assertNotRegex(SOURCE, r"(?m)^\s+(schedule|push):")
        self.assertIn("  pull_request:", SOURCE)
        self.assertIn("if: github.event_name == 'pull_request'", SOURCE)
        validation_job = SOURCE.split("  validate-workflow-contract:", 1)[1].split(
            "  engineering-agent:", 1
        )[0]
        self.assertIn("contents: read", validation_job)
        self.assertNotIn("contents: write", validation_job)
        self.assertNotIn("GEMINI_API_KEY", validation_job)
        self.assertIn("run: python3 ci/test_nous_autonomous_engineering_workflow.py", validation_job)
        agent_job = SOURCE.split("  engineering-agent:", 1)[1].split(
            "  publish-agent-changes:", 1
        )[0]
        self.assertIn("github.event.workflow_run.event == 'workflow_dispatch'", agent_job)
        self.assertIn("github.event.workflow_run.head_branch == 'main'", agent_job)

    def test_pull_requests_run_the_publisher_security_contract_read_only(self):
        self.assertIn("pull_request:", SOURCE)
        self.assertIn("ci/test_nous_autonomous_engineering_workflow.py", SOURCE)
        validation_job = SOURCE.split("  validate-workflow-contract:", 1)[1].split(
            "  engineering-agent:", 1
        )[0]
        self.assertIn("if: github.event_name == 'pull_request'", validation_job)
        self.assertIn("contents: read", validation_job)
        self.assertNotIn("contents: write", validation_job)
        self.assertIn("run: python3 ci/test_nous_autonomous_engineering_workflow.py", validation_job)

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

    def test_publisher_rejects_symlinked_parent_directories(self):
        guard = _section(
            "            IFS='/' read -r -a path_parts <<< \"$path\"",
            '            if [[ -L "$path" || ! -f "$path" ]]; then',
        )
        script = 'path="AetherAI/app/src/link/Sample.kt"\\n' + guard + '\\necho PARENT_GUARD_PASSED\\n'
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            allowed = root / "AetherAI" / "app" / "src"
            allowed.mkdir(parents=True)
            target = root / "outside"
            target.mkdir()
            (target / "Sample.kt").write_text("class Sample\\n", encoding="utf-8")
            (allowed / "link").symlink_to(target, target_is_directory=True)
            result = _run_bash(script, root)
            self.assertNotEqual(result.returncode, 0)
            self.assertIn("symlink or non-directory parent", _output(result))
            self.assertNotIn("PARENT_GUARD_PASSED", result.stdout)

            (allowed / "link").unlink()
            (allowed / "link").mkdir()
            (allowed / "link" / "Sample.kt").write_text("class Sample\\n", encoding="utf-8")
            clean = _run_bash(script, root)
            self.assertEqual(clean.returncode, 0, clean.stderr)
            self.assertIn("PARENT_GUARD_PASSED", clean.stdout)

    def test_publisher_control_guard_rejects_symlink_and_non_regular_files(self):
        guard = _section(
            '          if [[ -L agent-output || ! -d agent-output ]]; then',
            '          if [[ ! -s "$RESULT"',
        )
        preamble = (
            'RESULT="agent-output/gemini-cycle-result.json"\n'
            'REPORT="agent-output/gemini-cycle-report.md"\n'
            'PATCH="agent-output/agent.patch"\n'
        )
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            proposal = root / "agent-output"
            proposal.mkdir()
            for name in ("gemini-cycle-result.json", "base-sha.txt", "agent.patch", "gemini-cycle-report.md"):
                (proposal / name).write_text("regular\n", encoding="utf-8")

            def run_guard() -> subprocess.CompletedProcess[str]:
                return _run_bash(preamble + guard, root)

            clean = run_guard()
            self.assertEqual(clean.returncode, 0, clean.stderr)

            target = root / "outside.txt"
            target.write_text("regular\n", encoding="utf-8")
            control = proposal / "gemini-cycle-result.json"
            control.unlink()
            control.symlink_to(target)
            result = run_guard()
            self.assertNotEqual(result.returncode, 0)
            self.assertIn("non-regular control file", _output(result))

            control.unlink()
            control.symlink_to(root / "missing-target.txt")
            result = run_guard()
            self.assertNotEqual(result.returncode, 0)
            self.assertIn("non-regular control file", _output(result))

            control.unlink()
            control.write_text("regular\n", encoding="utf-8")
            report = proposal / "gemini-cycle-report.md"
            report.unlink()
            report.mkdir()
            result = run_guard()
            self.assertNotEqual(result.returncode, 0)
            self.assertIn("non-regular control file", _output(result))

            report.rmdir()
            report.write_text("regular\n", encoding="utf-8")
            patch = proposal / "agent.patch"
            patch.unlink()
            os.mkfifo(patch)
            result = run_guard()
            self.assertNotEqual(result.returncode, 0)
            self.assertIn("non-regular control file", _output(result))

            patch.unlink()
            patch.write_text("regular\n", encoding="utf-8")
            real_proposal = root / "real-agent-output"
            proposal.rename(real_proposal)
            proposal.symlink_to(real_proposal)
            result = run_guard()
            self.assertNotEqual(result.returncode, 0)
            self.assertIn("not a regular directory", _output(result))

    def test_publisher_rejects_symlinks_in_reserved_output_directories(self):
        capture = _section(
            "          # Capture the trusted recovery snapshot inventory before applying the proposal patch.",
            "          result_sha_before=",
        )
        post_guard = _section(
            "          # The proposal patch is untrusted. Verify that the trusted snapshot",
            "          # Inspect the complete porcelain inventory, including untracked files.",
        )
        preamble = r'''RESULT="agent-output/gemini-cycle-result.json"
REPORT="agent-output/gemini-cycle-report.md"
PATCH="agent-output/agent.patch"
RUNNER_TEMP="$PWD/runner-temp"
GITHUB_RUN_ID=123
mkdir -p "$RUNNER_TEMP"
result_sha_before="$(sha256sum "$RESULT" | awk '{print $1}')"
base_sha_file_before="$(sha256sum agent-output/base-sha.txt | awk '{print $1}')"
patch_sha_before="$(sha256sum "$PATCH" | awk '{print $1}')"
report_present_before=false
report_sha_before=""
if [[ -f "$REPORT" ]]; then report_present_before=true; report_sha_before="$(sha256sum "$REPORT" | awk '{print $1}')"; fi
'''

        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            proposal = root / "agent-output"
            snapshot = root / "recovery-snapshot"
            proposal.mkdir()
            snapshot.mkdir()
            (proposal / "gemini-cycle-result.json").write_text("result\n", encoding="utf-8")
            (proposal / "base-sha.txt").write_text("base\n", encoding="utf-8")
            (proposal / "agent.patch").write_text("patch\n", encoding="utf-8")
            (proposal / "gemini-cycle-report.md").write_text("report\n", encoding="utf-8")
            (snapshot / "agent-recovery-snapshot.json").write_text('{"status":"ok"}\n', encoding="utf-8")
            (snapshot / "base-sha.txt").write_text("trusted-base\n", encoding="utf-8")
            (snapshot / "open-prs.json").write_text("[]\n", encoding="utf-8")
            outside = root / "outside.txt"
            outside.write_text("must remain unchanged\n", encoding="utf-8")

            def run_case(mutation=""):
                return _run_bash(preamble + capture + mutation + post_guard, root)

            clean = run_case()
            self.assertEqual(clean.returncode, 0, clean.stderr)

            symlink_result = run_case("ln -s outside.txt recovery-snapshot/gemini-cycle-result.json\n")
            self.assertNotEqual(symlink_result.returncode, 0)
            self.assertIn("added, removed or renamed a path", _output(symlink_result))
            self.assertEqual(outside.read_text(encoding="utf-8"), "must remain unchanged\n")
            (snapshot / "gemini-cycle-result.json").unlink()

            added_file = run_case("printf 'rogue\\n' > recovery-snapshot/rogue.txt\n")
            self.assertNotEqual(added_file.returncode, 0)
            self.assertIn("added, removed or renamed a path", _output(added_file))
            (snapshot / "rogue.txt").unlink()

            modified_snapshot = run_case("printf 'tampered\\n' > recovery-snapshot/base-sha.txt\n")
            self.assertNotEqual(modified_snapshot.returncode, 0)
            self.assertIn("modified a trusted recovery snapshot file", _output(modified_snapshot))
            (snapshot / "base-sha.txt").write_text("trusted-base\\n", encoding="utf-8")

            unexpected_agent_link = run_case("ln -s outside.txt agent-output/unexpected-link\n")
            self.assertNotEqual(unexpected_agent_link.returncode, 0)
            self.assertIn("unexpected entry in agent-output", _output(unexpected_agent_link))
            self.assertEqual(outside.read_text(encoding="utf-8"), "must remain unchanged\n")
            (proposal / "unexpected-link").unlink()

            root_symlink = run_case(
                "mv recovery-snapshot trusted-recovery-snapshot\n"
                "ln -s trusted-recovery-snapshot recovery-snapshot\n"
            )
            self.assertNotEqual(root_symlink.returncode, 0)
            self.assertIn("output directory is not a regular directory", _output(root_symlink))

    def test_publisher_patch_mode_guard_blocks_symlinks_before_apply(self):
        guard = _section(
            "            if grep -Eq '^(new file mode|new mode) 120000' \"$PATCH\"; then",
            '            git apply --check "$PATCH"',
        )
        script = 'PATCH="agent-output/agent.patch"\n' + guard + '\necho APPLY_REACHED\n'
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            (root / "agent-output").mkdir()
            patch = root / "agent-output" / "agent.patch"
            safe = (
                "diff --git a/README.md b/README.md\n"
                "new file mode 100644\n"
                "--- /dev/null\n"
                "+++ b/README.md\n"
                "@@ -0,0 +1 @@\n"
                "+safe\n"
            )
            patch.write_text(safe, encoding="utf-8")
            clean = _run_bash(script, root)
            self.assertEqual(clean.returncode, 0, clean.stderr)
            self.assertIn("APPLY_REACHED", clean.stdout)

            for header in ("new file mode 120000", "new mode 120000"):
                patch.write_text(f"diff --git a/link b/link\n{header}\n", encoding="utf-8")
                result = _run_bash(script, root)
                self.assertNotEqual(result.returncode, 0, header)
                self.assertIn("may not create or convert a path into a symlink", _output(result))
                self.assertNotIn("APPLY_REACHED", result.stdout)

    def test_publisher_inventory_guard_rejects_untracked_and_deleted_non_regular_paths(self):
        guard = _section(
            "          mapfile -d '' -t entries < <(git status --porcelain=v1 --untracked-files=all -z)",
            '          if [[ ! -s "$REPORT" ]]',
        )
        script = guard + '\nprintf "%s\\n" "${publishable_paths[@]}"\n'

        with _temp_repo() as root:
            allowed = root / "AetherAI" / "app" / "src"
            allowed.mkdir(parents=True)
            (allowed / "Sample.kt").write_text("class Sample\n", encoding="utf-8")
            (root / "agent-output").mkdir()
            (root / "recovery-snapshot").mkdir()
            clean = _run_bash(script, root)
            self.assertEqual(clean.returncode, 0, clean.stderr)
            self.assertEqual(clean.stdout.strip(), "AetherAI/app/src/Sample.kt")

        with _temp_repo() as root:
            allowed = root / "AetherAI" / "app" / "src"
            allowed.mkdir(parents=True)
            (allowed / "link.kt").symlink_to(root / "outside.txt")
            result = _run_bash(script, root)
            self.assertNotEqual(result.returncode, 0)
            self.assertIn("non-regular file", _output(result))
            self.assertIn("AetherAI/app/src/link.kt", _output(result))

        with _temp_repo() as root:
            (root / "evil-link").symlink_to(root / "outside.txt")
            result = _run_bash(script, root)
            self.assertNotEqual(result.returncode, 0)
            self.assertIn("non-regular file", _output(result))
            self.assertNotIn("outside the publication allowlist", _output(result))

        with _temp_repo() as root:
            allowed = root / "AetherAI" / "app" / "src"
            allowed.mkdir(parents=True)
            (allowed / "staged-link.kt").symlink_to(root / "outside.txt")
            subprocess.run(["git", "add", "AetherAI/app/src/staged-link.kt"], cwd=root, check=True)
            result = _run_bash(script, root)
            self.assertNotEqual(result.returncode, 0)
            self.assertIn("non-regular file", _output(result))
            self.assertIn("AetherAI/app/src/staged-link.kt", _output(result))

        with _temp_repo() as root:
            (root / "README.md").write_text("base\n", encoding="utf-8")
            subprocess.run(["git", "add", "README.md"], cwd=root, check=True)
            subprocess.run(
                ["git", "-c", "user.name=contract-test", "-c", "user.email=contract-test@example.invalid",
                 "commit", "-q", "-m", "add readme"],
                cwd=root,
                check=True,
            )
            (root / "README.md").unlink()
            result = _run_bash(script, root)
            self.assertNotEqual(result.returncode, 0)
            self.assertIn("may not delete or rename files", _output(result))

    def test_package_step_rejects_untracked_non_regular_files(self):
        guard = _section(
            "          mapfile -d '' -t untracked < <(git ls-files --others --exclude-standard -z)",
            "          git diff --binary --no-ext-diff HEAD",
        )
        script = guard + '\necho PACKAGED\n'

        with _temp_repo() as root:
            allowed = root / "AetherAI" / "app" / "src"
            allowed.mkdir(parents=True)
            (allowed / "Sample.kt").write_text("class Sample\n", encoding="utf-8")
            (root / ".gemini").mkdir()
            (root / ".gemini" / "skip.txt").write_text("ignored\n", encoding="utf-8")
            clean = _run_bash(script, root)
            self.assertEqual(clean.returncode, 0, clean.stderr)
            self.assertIn("PACKAGED", clean.stdout)

        with _temp_repo() as root:
            allowed = root / "AetherAI" / "app" / "src"
            allowed.mkdir(parents=True)
            (allowed / "link.kt").symlink_to(root / "outside.txt")
            result = _run_bash(script, root)
            self.assertNotEqual(result.returncode, 0)
            self.assertIn("Agent output contains a non-regular file", _output(result))
            self.assertNotIn("PACKAGED", result.stdout)


if __name__ == "__main__":
    unittest.main()
