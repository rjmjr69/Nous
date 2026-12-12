# Build368 — GitHub Actions branch-trigger cleanup and supply-chain pinning

**Date:** December 12, 2026  
**Branch:** `chore/build368-ci-trigger-cleanup`  
**Status:** Implementation ready for CI review.

## Verified repository context

A fresh open-PR search returned seven open PRs: #124–#129 and #143. All seven target `main`. The main Android CI workflow contained a long push-branch allowlist of historical branches and a similarly stale pull-request base allowlist. The process-death workflow had one obsolete push-branch trigger. Those filters were no longer required for active work.

## Android CI trigger correction

`.github/workflows/build.yml` now runs on:
- push to `main`, scoped to Android source, CI scripts and its workflow file;
- pull requests targeting `main`, with the same path filters;
- manual `workflow_dispatch`.

The old historical branch allowlists were removed. Every active feature PR remains covered because all open feature PRs target main.

## Process-death workflow correction

`.github/workflows/agent-process-death.yml` now uses the same main/main-PR trigger contract and manual dispatch. Its third-party actions are pinned to immutable commit SHAs:
- checkout v5: `fbc6f3992d24b796d5a048ff273f7fcc4a7b6c09`
- setup-java v5: `b6effb05e454b25005698d916606bdc6ffcbf961`
- Gradle setup v4.4.3: `ed408507eac070d1f99cc633dbcf757c94c7933a`
- emulator runner v2: `a421e43855164a8197daf9d8d40fe71c6996bb0d`
- upload-artifact v4: `ea165f8d65b6e75b540449e92b4886f43607fa02`

The emulator runner v2 tag is an annotated unsigned tag; the workflow pins the dereferenced commit SHA so the reference cannot move.

## Penpot publication boundary

`.github/workflows/penpot-readonly-plugin.yml` now runs build/validation for pull requests targeting main in addition to the two retained Penpot feature branches and main. The GitHub Pages publish job is gated to `push` on `refs/heads/main`; feature branch pushes and PRs cannot publish. All third-party actions in that workflow are pinned to exact SHAs.

## Remaining CI hygiene

- Build workflow still emits Node.js 20 deprecation warnings for some pinned actions under the runner's Node 24 forced runtime; evaluate action major upgrades in a separate measured change.
- Do not remove the two Penpot feature branch triggers until their read-only plugin workflow is intentionally retired.
- Keep manual workflow dispatch available for controlled diagnostics.
- CI run results for this PR must be checked before merge. No app version or APK change is included.

## Emulator concurrency finding and correction

The six active feature PRs all matched the process-death workflow's previous broad `AetherAI/**` filter, so six emulator jobs started concurrently. Two failed before `scripts/run-agent-process-death-ci.sh` began: the emulator action reported ADB exit code 224 and `Failure calling service settings: Broken pipe (32)` during setup. The uploaded report path was absent because the test script never ran. This is a hosted emulator startup/resource failure, not evidence of a NOUS replay or crash-recovery defect.

Build368 narrows the workflow paths to debug crash-probe sources, agent idempotency store/approval/job/checkpoint/state-machine sources, manifests and process-death host scripts. Normal dependency, provider networking and GUI changes continue to receive Android CI but no longer start emulator jobs. Keep the emulator check mandatory for changes to the agent recovery boundary.
