# Active NOUS Agent Handoff

**Updated:** 2026-12-14 00:35 UTC  
**Authority:** Owner direction is to finish verified work into `main`, keep parallel workstreams moving, and never report branch-only work as integrated.  
**Source of truth:** GitHub `main`; Dropbox mirror is **not verified current**.  
**Resume rule:** Read `AGENTS.md`, `docs/AGENT_CONTINUITY_PROTOCOL.md`, `docs/INTEGRATION_ACCEPTANCE_POLICY.md`, this handoff, `docs/agent-state.json`, and `docs/ROADMAP.md`; then verify live refs and exact-head checks before acting.

## Current mainline

- Main SHA: `f2b8d168e474b1a47577aa58904f43e5bfda1a1e`
- Build378 / versionName `1.10.324` / versionCode `378` is merged by PR #171.
- Squash merge: [PR #171](https://github.com/rjmjr69/Nous/pull/171), merge SHA `186d407fd4a24458b1f9cadb58fdb7493cd984c2`.
- Exact PR-head Android CI passed on `52d10c6200a426103671f97300090f79397d13f8`: Full/Lite unit tests, lint, R8, APK assembly, size budgets, CycloneDX SBOM and OSV scan.
- Exact PR-head process-death/no-replay test passed. Release workflow validation, CodeRabbit, continuity, docs hygiene and Penpot read-only bridge passed.
- Mainline Android CI passed on the exact merge SHA in run [49183136360](https://github.com/rjmjr69/Nous/actions/runs/49183136360): Full/Lite tests, lint, R8, APK assembly, size budgets, CycloneDX SBOM and OSV scan.
- Mainline process-death run [49183136384](https://github.com/rjmjr69/Nous/actions/runs/49183136384) attempt 1 failed after emulator boot because the input service returned a broken pipe. Attempt 2 is running. The host-side emulator readiness retry is being validated in PR #187.
- Mainline continuity, docs hygiene and Penpot bridge have passed.
- No GitHub Release exists yet. A successful CI artifact is not a published release and is not physical-device acceptance.

## Build378 mainline APK artifacts (exact merge SHA)

The exact mainline CI artifact was downloaded and inspected from run [49183136360](https://github.com/rjmjr69/Nous/actions/runs/49183136360), source SHA `186d407fd4a24458b1f9cadb58fdb7493cd984c2`, artifact ID `16705501427`.
- Full: `51,749,938` bytes; SHA-256 `205d32f91f1e48b29f36a400d0f6e815ed2105583bd7e830c5ea380fe1d852e3`.
- Lite: `28,919,948` bytes; SHA-256 `825fcaa138dddc2225ca6e3d2a4de2bb971f8cf9ac51b940585e439cef693b7e`.
- Lite is `440,180` bytes below the 28 MiB limit (`29,360,128` bytes).
- Package IDs: Full `com.aetherai.app`; Lite `com.aetherai.app.lite`.
- Artifact ZIP SHA-256: `e0db576a86b64c703b98cb2a0d0878e65115b9158981396c009e4a51e571ac57`.
- These are mainline debug APKs built from the exact squash-merge SHA. They are not a signed production release and are not proof of owner-device acceptance.

## PR #191 — Build378 post-merge review hardening

- Branch: `fix/build378-post-merge-review-hardening`.
- Code head before ledger updates: `cc777ce2028e4c0c98a43802ab701d0794a7ff21`.
- The branch is being reconciled with current mainline documentation before a fresh PR is opened; older PR #186 and PR #190 were closed as superseded, with its branch history retained.
- Changes: immutable updater digest binding, HTML comment parsing that respects quoted attributes, preservation of the App Factory token draft during partial Retry, strict integer/exact-head continuity validation, and exact-SHA manual release recovery.
- No merge or device acceptance is claimed.

## Security and product invariants

- Free-first/local-first. Paid APIs/providers require explicit owner approval.
- Owner-only access; default-off connected assistants; per-request consent and revocation; no generic remote MCP execution.
- Credential and restore state fail closed; unreadable data is not an empty store; do not overwrite recoverable credentials.
- Backup portability excludes device-local vault authority. Update installs require exact accepted SHA-256 and Android signer checks.
- Lite APK budget remains 28 MiB. Do not raise it to hide an overage.
- GUI remains conversation-first, adaptive and reduced-motion-aware; owner-device validation remains separate.

## Current verified mainline checkpoint

- Build378 is merged at `186d407fd4a24458b1f9cadb58fdb7493cd984c2`, versionName `1.10.324`, versionCode `378`.
- Exact-main Android CI run `49183136360`: passed Full/Lite unit tests, lint, APK assembly, R8/build, source verification, SBOM and OSV.
- Exact-main process-death recovery run `49183136384`: passed on retry.
- Docs hygiene, Penpot read-only bridge and agent continuity passed for the merge.
- Mainline Full/Lite debug artifacts: archive `16705501427`; diagnostics `16705721937`.
- Full APK: 51,749,938 bytes; SHA-256 `205d32f91f1e48b29f36a400d0f6e815ed2105583bd7e830c5ea380fe1d852e3`.
- Lite APK: 28,919,948 bytes (27.58 MiB), 440,180 bytes below the 28 MiB budget; SHA-256 `825fcaa138dddc2225ca6e3d2a4de2bb971f8cf9ac51b940585e439cef693b7e`.
- These are debug/test APKs, not production-signed release assets. Physical-device installation and acceptance remain pending.

## Remaining workstreams and dispositions

| PR / branch | State | Next action |
|---|---|---|
| #191 — Build378 post-merge hardening | Active integration candidate. Includes updater digest binding, safe web extraction, App Factory draft preservation, continuity validation and release recovery safeguards. | Finish exact-head Android CI, process-death, docs/continuity and fresh review; fix all verified review findings; merge only after every required gate passes. |
| #189 — background scheduler reconciliation | Closed temporarily to avoid overlapping MainActivity edits with #191. Branch `fix/background-scheduler-reconciliation-mainline-v2` is preserved. | After #191 merges, port async WorkManager reconciliation, atomic policy-generation/pending marker, durable trigger writes, scheduler UI status, regression tests and emulator workflow improvement onto the resulting mainline. |
| #163 — OpenRouter OAuth atomic persistence | Closed as stale stacked PR; branch `security/openrouter-oauth-atomic-persistence` retained as design/test reference. Its broad SecureKeyVault/MainActivity replacements must not be merged. | After scheduler follow-up, port only the bounded AtomicFile OAuth/PKCE pair journal, recovery barrier, read-back/rollback validation and focused tests onto current SecureKeyVault. |
| #151, #159, #187, #188, #190 | Closed as superseded or stale. Their unique useful work is accounted for in #171, #189 or #191; branches remain for audit. | Do not reopen or merge wholesale. |
| Dependabot PRs #176–#185 | Open dependency updates, mostly based on an older mainline. | Review after #191 and scheduler integration; prioritize patch updates, run exact-head CI, assess major action/library upgrades separately. |

PR #168 documentation cleanup, PR #175 process-death path coverage and PR #171 Build378 integration are merged. Do not reopen or merge their superseded branches. Preserve refs until unique work is accounted for; do not delete branches as cleanup.

## Exact next actions

1. Finish PR #191 exact-head Full/Lite CI, process-death, docs hygiene, continuity, release workflow validation and fresh CodeRabbit review. Fix each verified finding, including quote-aware HTML parsing, unsaved App Factory draft handling and release artifact/run binding.
2. Merge #191 only after its exact candidate head is green and no actionable review findings remain. Verify the resulting main SHA and mainline workflows.
3. Re-port the saved scheduler reconciliation from closed branch #189 onto the post-#191 mainline; resolve MainActivity overlap, rerun exact-head tests and process-death.
4. Port OAuth atomic persistence from closed branch #163 onto the current vault without overwriting Build378 backup/restore barriers or credential-domain recovery.
5. Re-audit residual Phase 0 plans and dependency upgrades against the new mainline; do not revive stale snapshots.

## Owner gates

- Install and test the exact Build378 mainline APK on the owner's Android device, including ordinary Q&A, backup restore, AppFunctions and GUI behavior.
- Verify GitHub branch protection/ruleset settings in the owner's account; the connector could not read the full protection configuration.
- Verify Google Connected Apps/AppFunctions enrollment and supported-device behavior.
- Re-establish Dropbox authorization if needed, then upload and independently re-hash the verified mainline artifacts. Dropbox is not currently verified in sync.
