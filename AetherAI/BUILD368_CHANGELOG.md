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

# Build368 — GitHub Actions trigger and supply-chain cleanup

**Branch:** `chore/build368-ci-trigger-cleanup`  
**Base:** current main after Build366  
**Scope:** workflow triggers and action pinning only. No Android application source or version change.

## Changes

1. Android CI now runs on pushes to `main` and pull requests targeting `main`; the long list of stale feature/integration/security branch names has been removed. Manual `workflow_dispatch` remains available.
2. Process-death validation uses the same main/main-PR trigger contract; the single obsolete push branch trigger has been removed.
3. Process-death workflow actions are pinned to immutable commit SHAs for checkout, setup-java, Gradle, emulator runner and artifact upload.
4. Penpot read-only bridge validation now runs on pull requests targeting main as well as the two intentionally retained Penpot feature branches and main.
5. Penpot GitHub Pages publication is restricted to push events on main; a feature branch or PR can build and validate the plugin but cannot publish Pages.
6. Penpot workflow third-party actions are pinned to exact commit SHAs.

## Rationale

A fresh GitHub search found only seven open PRs, all targeting main (#124–#129 and #143 at the time of the audit). The old Android build workflow still listed numerous historical branch names, and the process-death workflow listed one obsolete branch. Those branch filters added maintenance noise without serving any open PR.

The Penpot workflow previously allowed its publish job to run for its two feature-branch push triggers. Publication is now explicitly main-only, while read-only build/validation remains available on the feature branches and main-targeting PRs.

## Acceptance

- GitHub Actions parses all modified workflows.
- PR #124–#129 and #143 still receive Android CI and process-death checks because they target main.
- Main pushes continue to run the Android CI and process-death workflows.
- Penpot pull requests run build/validation only; only a push to main can publish GitHub Pages.
- No application source, permissions, signing material or APK version changed.

## Process-death emulator load correction

The first six feature PR validations also launched six Android emulators because the process-death workflow matched every `AetherAI/**` change. Two runs failed before the test script started with ADB exit 224 / `Broken pipe` during emulator setup; no app test report was produced. Build368 now narrows this workflow to debug crash-probe sources, agent idempotency/recovery stores and state machines, manifests and the host test scripts. Dependency, provider-network and GUI-only PRs no longer launch the emulator. This is a workflow resource correction, not a test pass or app defect finding.


## Post-merge confirmation — Build368 PR #144

- PR #144 merged to main as `2aba7f8f903845623b62f8568eb50db2818c6416` after final-head Android CI #48952092759, process-death #48952092769 and Penpot validation #48952092741 all passed.
- Follow-up review confirmed the existing agent/** filter already covers durable idempotency, job and checkpoint stores. The actual omissions were SecureKeyVault and related test paths; Build369 adds only those missing paths without restoring broad emulator triggers.
