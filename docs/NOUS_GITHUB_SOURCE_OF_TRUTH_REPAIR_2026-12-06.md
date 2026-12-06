# NOUS GitHub source-of-truth repair — December 6, 2026

## Decision and sequence
The current main workflow was inspected directly. It requires exactly one root-level NOUS-*.zip, extracts it, then builds AetherAI from that archive. It does not run the newer ci/patch_build*.py patchers. Main contains only NOUS-v1.10.132-Build178.zip (1,779,872 bytes; blob 9066d62e), so routine main workflow runs are tied to the old Build178 snapshot.

The recommended repair is being implemented on the existing dedicated source-recovery branch chore/github-ci-foundation / PR #6, not directly on protected main.

## Step 1 — stop routine broken main builds
- Proposed workflow removes the push trigger entirely.
- It retains pull_request validation for source/workflow changes and workflow_dispatch for deliberate manual runs.
- Therefore routine docs/CI commits on main no longer start the legacy ZIP build.
- Manual runs require the committed AetherAI/ Gradle project; no ZIP selection or fallback remains.

## Step 2 — preserve Build178
- Created archive/build178-snapshot-2026-12-06 at original main commit 7c2ca600cb7b3951b3385cf1702e72367b5884ba.
- This branch preserves the original Build178 ZIP and exact historical tree.
- Removed the root ZIP from the source-recovery branch so it will be removed from main when PR #6 is merged. Do not delete the archive branch.

## Step 3 — commit real source
- PR #6 already carries the recovered Build276 AetherAI Gradle source tree as normal reviewable files.
- The workflow is being changed to build that committed source directly, not extract an archive.
- It requires AetherAI/settings.gradle(.kts) and app/build.gradle(.kts), runs Full/Lite unit tests, lint and APK assembly, and uploads reports and APK artifacts.
- The recovered source's provenance is the Build276 verified source artifact. Build276 run #1071 passed its Full/Lite tests, lint and APK packaging.
- PR #6 must pass fresh CI after these workflow changes and be reviewed before merge. No automatic merge.

## Compose method-size investigation
- The requested ci/patch_compose_refactor.py file is absent from main, PR #6 source-recovery branch, and the inspected Build277 branch trees. The only ci/ files found on main are patch_build244_openrouter_limit_source.py and validate_build244_openrouter_limit_source.py.
- Build178's known Compose method-size failure is not evidence against the recovered Build276 source. Build276 run #1071 successfully assembled the APK from the recovered source. The direct-source PR build must repeat that proof.
- Do not invent or add a Compose refactor patcher unless a current source/build diagnostic demonstrates the JVM 64-KiB method limit is still hit.

## Acceptance gates
1. PR #6 latest-head Actions green: Full/Lite tests, lint, APK packaging and artifact upload.
2. Review the actual source diff and CodeRabbit findings; resolve valid comments.
3. Confirm archive branch exists and original ZIP is preserved.
4. Confirm migration branch has no root NOUS ZIP and workflow contains no archive selector/fallback.
5. Merge only after owner review/approval.
6. Confirm main now has committed AetherAI source and manual build succeeds from main; confirm routine pushes do not trigger this workflow.
7. Only after main build success, update branch inventory and downstream feature-porting plan.

## Current PR
https://github.com/rjmjr69/Nous/pull/6
