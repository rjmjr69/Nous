# CURRENT CHECKPOINT — December 12, 2026 (Build368 workflow cleanup; Build367 merged)

**Current main:** `0a02749827022ac1c217cc0121b3a3da07168f72`  
**Latest app build:** Build365; Android 1.10.322 / versionCode 335.  
**Build365 validation:** Full/Lite tests, Android Lint, R8, APK assembly, SBOM, supply-chain evidence and process-death recovery passed. Lite APK 28,054,882 bytes (SHA-256 `330ffc5fd6d6fc0d7342cc2a0a82041fa3570460a9877a0e7187ed4d208d70b2`), 1,305,246 bytes below the 29,360,128-byte budget. Full APK 50,884,868 bytes (SHA-256 `31ed04877975a32510c1e8ee3a1362186758b5278b6c064e7b121602d83ff134`), below 57,671,680 bytes. GitHub APK artifact ID 16598446868; source 16597543776; diagnostics 16597309174; supply-chain 16596949653 (run #48929901822).

## Current GitHub state
- Fresh branch inventory: **253 branches**. Prefix counts: feature 125, security 39, integration 22, docs 19, ui 8, deps 7, test 7, unprefixed 5, fix 4, privacy 3, release 3, research 3, chore 3, archive 2, agent 1, design 1, migration 1.
- Documentation PRs #137–#142 are merged; Build365 test-only PR #140 merged; Build367 security PR #143 merged as `0a02749827022ac1c217cc0121b3a3da07168f72`. No feature PR merged.
- Build367 adds connection-time DNS answer validation to OpenAI-compatible provider requests. Hostnames resolving to private/reserved/mixed address sets are rejected; explicit custom private IP literals and narrow localhost/loopback use remain available; proxy-side DNS bypass is disabled; redirects remain disabled. Regression tests and process-death tests passed.
- Build367 exact-head Android CI #48950057769 and process-death #48950057751 passed. Lite APK 28,054,882 bytes (SHA-256 `1d42c9e52deca10e056cfe3b8086499d197c111c0d202e066d1eb272cde08f13`); Full APK 50,884,868 bytes (SHA-256 `20fb286ed78768629c8c3048189b9be9e0ef56553995f61b1a33f388333d66fa`). No app version bump or new permissions.
- Six feature PRs #124–#129 remain open drafts. Their branches were zero-behind after Build366; Build367 merged afterward, so they are now one commit behind until final resynchronization after Build368.
- #124 Lifecycle: Android CI #48949505797 passed; process-death #48949505782 failed before test script due ADB exit 224 / settings Broken pipe. #126 Activity/Core: Android CI #48949528720 passed; process-death #48949528757 had the same emulator setup failure. These are infrastructure failures, not app test failures; Build368 narrows emulator triggers and failed checks should be rerun after the queue clears.
- #125 Compose BOM 2026.12.00 failed Lite size at 31,344,013 bytes (+1,983,885); DEX grew 3,198,920 bytes. Current candidate is BOM 2025.06.01; CI #48950871845 and process-death #48950871830 are running. Do not merge unless Lite <= 29,360,128 bytes.
- #127 Ktor CI/process-death passed (#48949540806/#48949540762). #128 Tink CI/process-death passed (#48949552567/#48949552585). #129 minimal GUI CI/process-death passed (#48949567669/#48949567636). Physical ARM64 acceptance remains for all relevant feature areas.
- Build368 PR #144 simplifies Android CI triggers, pins process-death/Penpot actions, narrows emulator checks to agent/grant recovery paths and restricts Penpot Pages publishing to main pushes. Latest final-head checks: Android CI #48951127377, process-death #48951127432, Penpot #48951127353 running.

## Dropbox artifact state
- Dropbox Paper roadmap, master handoff, build history and project map have Build366/367/368 updates.
- Latest verified Dropbox APK archive remains Build280 Full/Lite run1178. Build365/367 artifacts are verified on GitHub Actions but not yet verified in Dropbox; do not claim otherwise.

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
