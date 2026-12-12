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
