# Active NOUS Agent Handoff

**Updated:** 2026-12-14 00:23 UTC  
**Authority:** Owner direction is to finish verified work into `main`, keep parallel workstreams moving, and never report branch-only work as integrated.  
**Source of truth:** GitHub `main`; Dropbox mirror is **not verified current**.  
**Resume rule:** Read `AGENTS.md`, `docs/AGENT_CONTINUITY_PROTOCOL.md`, `docs/INTEGRATION_ACCEPTANCE_POLICY.md`, this handoff, `docs/agent-state.json`, and `docs/ROADMAP.md`; then verify live refs and exact-head checks before acting.

## Current mainline

- Main SHA: `d6cdb76ea841139c5bd3018f0869bd7183db4de2`
- Build378 / versionName `1.10.324` / versionCode `378` is merged by PR #171.
- Squash merge: [PR #171](https://github.com/rjmjr69/Nous/pull/171), merge SHA `186d407fd4a24458b1f9cadb58fdb7493cd984c2`.
- Exact PR-head Android CI passed on `52d10c6200a426103671f97300090f79397d13f8`: Full/Lite unit tests, lint, R8, APK assembly, size budgets, CycloneDX SBOM and OSV scan.
- Exact PR-head process-death/no-replay test passed. Release workflow validation, CodeRabbit, continuity, docs hygiene and Penpot read-only bridge passed.
- Mainline Android CI on the actual merge SHA passed: run [49183136360](https://github.com/rjmjr69/Nous/actions/runs/49183136360). Mainline process-death retry [49183136384](https://github.com/rjmjr69/Nous/actions/runs/49183136384) is still running after attempt 1 hit an emulator ADB broken-pipe failure. Mainline continuity, docs hygiene and Penpot bridge passed.
- No GitHub Release exists yet. A successful CI artifact is not a published release and is not physical-device acceptance.

## Build378 APK artifacts (PR-head build; exact source head above)

The exact Build378 CI artifact was downloaded and inspected. Both debug APKs are present:
- Full: `51,749,938` bytes; SHA-256 `53a968c79b9611b8af310cefe9f2773adf493ffc62fedab302eacda9eaa246a3`.
- Lite: `28,919,948` bytes; SHA-256 `a899f65ec6ee9315aff2d1934a8e0836287ce3969b71955a8ae58f0c26da48cd`.
- Lite remains under the 28 MiB limit (`29,360,128` bytes) by `440,180` bytes.
- Workflow run: [49181146197](https://github.com/rjmjr69/Nous/actions/runs/49181146197); artifact ID `16705126345`.
- Mainline equivalents have now been built from exact merge SHA `186d407fd4a24458b1f9cadb58fdb7493cd984c2` and independently verified from artifact [16705501427](https://github.com/rjmjr69/Nous/actions/runs/49183136360). Mainline Full SHA-256: `205d32f91f1e48b29f36a400d0f6e815ed2105583bd7e830c5ea380fe1d852e3`; Lite SHA-256: `825fcaa138dddc2225ca6e3d2a4de2bb971f8cf9ac51b940585e439cef693b7e`. Both exact mainline APK files are staged for handoff; no Android owner-device acceptance is claimed.

## Post-merge hardening follow-up

- PR [#186](https://github.com/rjmjr69/Nous/pull/186) / `fix/build378-post-merge-review-hardening` is open from mainline base `d6cdb76ea841139c5bd3018f0869bd7183db4de2`.
- Implementation commit before ledger refresh: `14d3259b4c12a3ece78c17a9efa06d6ebc1e3424`.
- Scope: immutable accepted updater digest, HTML comment parsing that respects quoted attributes, preservation of separate App Factory draft on partial Retry, strict integer/exact-head continuity validation, and exact-SHA recovery-run eligibility in the manual release workflow.
- All exact-head checks for #186 are pending; no merge is claimed.
- These fixes were prepared after #171 merged and are deliberately tracked in #186, not retroactively attributed to #171.

## Post-merge hardening follow-up

- PR [#186](https://github.com/rjmjr69/Nous/pull/186) / `fix/build378-post-merge-review-hardening` is open from mainline base `d6cdb76ea841139c5bd3018f0869bd7183db4de2`.
- Current exact code head before this ledger refresh: `cc777ce2028e4c0c98a43802ab701d0794a7ff21`.
- Changes: immutable accepted updater digest, HTML comment parsing that respects quoted attributes, App Factory draft preservation during partial Retry, strict integer/exact-head continuity validation, and exact-SHA release recovery eligibility.
- Exact-head continuity, docs hygiene and release validation pass. Full/Lite Android CI and process-death are running; CodeRabbit review is incomplete because PMD could not process MainActivity.
- PR #171 remains merged; these are post-merge fixes and are not retroactively attributed to that merge.

## Security and product invariants

- Free-first/local-first. Paid APIs/providers require explicit owner approval.
- Owner-only access; default-off connected assistants; per-request consent and revocation; no generic remote MCP execution.
- Credential and restore state fail closed; unreadable data is not an empty store; do not overwrite recoverable credentials.
- Backup portability excludes device-local vault authority. Update installs require exact accepted SHA-256 and Android signer checks.
- Lite APK budget remains 28 MiB. Do not raise it to hide an overage.
- GUI remains conversation-first, adaptive and reduced-motion-aware; owner-device validation remains separate.

## Remaining open workstreams

| PR | State | Next action |
|---|---|---|
| #151 — process-death/mainline lifecycle | Open, stale base; unique background lifecycle/heartbeat/trigger work may remain. | Compare against current main and merged #175 workflow coverage. Port only unique behavior onto a fresh main-based branch with focused tests; do not merge stale branch wholesale. |
| #159 — Phase 0 plans | Open, stale source snapshots and references. | Refresh the five plans against current main and owner settings; correct stale PR/commit references and add drift checks before integration. |
| #163 — OpenRouter OAuth atomic persistence | Draft, stacked on superseded #156; branch is stale. | Port the atomic OAuth journal, PKCE linked-account validation and read-back/rollback logic onto the Build378 vault baseline. Preserve independent credential-domain recovery; run isolated crash/recovery tests and exact-head CI. |

PR #168 documentation cleanup and PR #175 process-death workflow coverage are already merged. PR #171 subsumes the Build377 GUI, restore/security, AppFunctions and MCP trust candidate. Do not reopen or merge their superseded branches. Preserve branch refs until unique work is accounted for; do not delete branches as cleanup.

## Next actions

1. Mainline Android CI run 49183136360 passed on merge SHA `186d407fd4a24458b1f9cadb58fdb7493cd984c2`; process-death retry 49183136384 remains in progress.
2. PR #186 exact-head Android CI and process-death checks are pending; continuity, docs hygiene and release workflow validation passed on code head `cc777ce2028e4c0c98a43802ab701d0794a7ff21`.
3. Mainline Full/Lite APKs and diagnostics are downloaded and independently verified. Mainline artifact ID `16705501427`; diagnostics `16705721937`; see hashes above.
4. Complete fresh review and merge PR #186 only after exact-head checks pass. Do not rewrite merged PR #171. Keep physical-device acceptance and Dropbox sync explicitly pending until independently verified.
5. Continue #151, #159 and #163 in parallel by comparing/porting unique work; do not wholesale merge stale divergent branches.
6. Keep release publication manual and owner-authorized. No release/tag/Dropbox upload or physical-device acceptance may be claimed without its own evidence.

## Owner gates

- Install and test the exact Build378 mainline APK on the owner's Android device, including ordinary Q&A, backup restore, AppFunctions and GUI behavior.
- Verify GitHub branch protection/ruleset settings in the owner's account; the connector could not read the full protection configuration.
- Verify Google Connected Apps/AppFunctions enrollment and supported-device behavior.
- Re-establish Dropbox authorization if needed, then upload and independently re-hash the verified mainline artifacts. Dropbox is not currently verified in sync.
