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

## Remaining open workstreams

| PR | State | Next action |
|---|---|---|
| #151 — original Build369 lifecycle branch | Closed as superseded by focused port #187; original branch retained. | Do not reopen or merge wholesale. Verify #187's exact-head CI and process-death tests instead. |
| #191 — Build378 post-merge hardening | New PR from latest main; immutable updater digest, HTML attribute-safe comment parsing, App Factory draft preservation, strict continuity evidence and exact-SHA release recovery. | Finish exact-head CI, process-death, review and artifact checks; merge only after all gates pass. |
| #187 — background lifecycle reconciliation | Open; fresh mainline port at head `12cf19d8dcbeafe1a1d3f772e76aead6a7436349` with durable policy-generation markers, async WorkManager reconciliation, UI confirmation states, durable trigger writes, Robolectric tests and emulator readiness retry. Exact-head continuity/docs pass; Android CI and process-death run `49185441091` / `49185441070` are running; fresh CodeRabbit review is pending. | Finish exact-head Android CI, process-death, continuity, docs hygiene and review; merge only after all gates pass. |
| #159 — Phase 0 plans | Open, stale source snapshots and references. | Refresh the five plans against current main and owner settings; correct stale PR/commit references and add drift checks before integration. |
| #163 — OpenRouter OAuth atomic persistence | Draft, stacked on superseded #156; branch is stale. | Port the atomic OAuth journal, PKCE linked-account validation and read-back/rollback logic onto the Build378 vault baseline. Preserve independent credential-domain recovery; run isolated crash/recovery tests and exact-head CI. |

PR #168 documentation cleanup and PR #175 process-death workflow coverage are already merged. PR #171 subsumes the Build377 GUI, restore/security, AppFunctions and MCP trust candidate. Do not reopen or merge their superseded branches. Preserve branch refs until unique work is accounted for; do not delete branches as cleanup.

## Next actions

1. Poll mainline Android CI on exact merge SHA `186d407fd4a24458b1f9cadb58fdb7493cd984c2`. If either fails, inspect its logs and fix on a focused branch.
2. Download the mainline Full/Lite artifact after CI succeeds. Verify exact source SHA, package identity, version, byte sizes, Lite budget, APK signer and SHA-256. Prefer mainline artifacts over the PR-head APKs above for release handoff.
3. Update `docs/agent-state.json` with final mainline run/artifact IDs and hashes. Keep physical-device acceptance and Dropbox sync explicitly pending until independently verified.
4. Complete PR #187 exact-head validation and process-death/emulator readiness; then close superseded PR #151 after its port is merged. Continue PR #191 exact-head validation in parallel. Refresh #159 plans and port #163 OAuth atomicity selectively; do not wholesale merge stale divergent branches.
5. Keep release publication manual and owner-authorized. No release/tag/Dropbox upload or physical-device acceptance may be claimed without its own evidence.

## Owner gates

- Install and test the exact Build378 mainline APK on the owner's Android device, including ordinary Q&A, backup restore, AppFunctions and GUI behavior.
- Verify GitHub branch protection/ruleset settings in the owner's account; the connector could not read the full protection configuration.
- Verify Google Connected Apps/AppFunctions enrollment and supported-device behavior.
- Re-establish Dropbox authorization if needed, then upload and independently re-hash the verified mainline artifacts. Dropbox is not currently verified in sync.
