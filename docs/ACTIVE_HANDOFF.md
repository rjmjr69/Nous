# Active NOUS Agent Handoff

**Updated:** 2026-12-14 00:22 UTC  
**Authority:** Owner direction is to finish verified work into `main`, keep parallel workstreams moving, and never report branch-only work as integrated.  
**Source of truth:** GitHub `main`; Dropbox mirror is **not verified current**.  
**Resume rule:** Read `AGENTS.md`, `docs/AGENT_CONTINUITY_PROTOCOL.md`, `docs/INTEGRATION_ACCEPTANCE_POLICY.md`, this handoff, `docs/agent-state.json`, and `docs/ROADMAP.md`; then verify live refs and exact-head checks before acting.

## Current mainline

- Main SHA: `186d407fd4a24458b1f9cadb58fdb7493cd984c2`
- Build378 / versionName `1.10.324` / versionCode `378` is merged by PR #171.
- Squash merge: [PR #171](https://github.com/rjmjr69/Nous/pull/171), merge SHA `186d407fd4a24458b1f9cadb58fdb7493cd984c2`.
- Exact PR-head Android CI passed on `52d10c6200a426103671f97300090f79397d13f8`: Full/Lite unit tests, lint, R8, APK assembly, size budgets, CycloneDX SBOM and OSV scan.
- Exact PR-head process-death/no-replay test passed. Release workflow validation, CodeRabbit, continuity, docs hygiene and Penpot read-only bridge passed.
- Mainline validation on the actual merge SHA is still running: Android CI run [49183136360](https://github.com/rjmjr69/Nous/actions/runs/49183136360), process-death run [49183136384](https://github.com/rjmjr69/Nous/actions/runs/49183136384). Mainline continuity, docs hygiene and Penpot bridge have passed.
- No GitHub Release exists yet. A successful CI artifact is not a published release and is not physical-device acceptance.

## Build378 APK artifacts (PR-head build; exact source head above)

The exact Build378 CI artifact was downloaded and inspected. Both debug APKs are present:
- Full: `51,749,938` bytes; SHA-256 `53a968c79b9611b8af310cefe9f2773adf493ffc62fedab302eacda9eaa246a3`.
- Lite: `28,919,948` bytes; SHA-256 `a899f65ec6ee9315aff2d1934a8e0836287ce3969b71955a8ae58f0c26da48cd`.
- Lite remains under the 28 MiB limit (`29,360,128` bytes) by `440,180` bytes.
- Workflow run: [49181146197](https://github.com/rjmjr69/Nous/actions/runs/49181146197); artifact ID `16705126345`.
- These are debug-variant APKs from the exact PR head. Rebuild and verify the artifact from the merge SHA before claiming mainline artifact provenance. No Android owner-device acceptance is claimed.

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
| #151 — original Build369 lifecycle branch | Open but superseded by focused port #187. | Close #151 after #187 passes exact-head CI; retain its branch for historical reference. Do not merge it wholesale. |
| #187 — background lifecycle reconciliation | Open; fresh mainline port with durable policy-generation markers, async WorkManager reconciliation, UI confirmation states, durable trigger writes, Robolectric tests and emulator readiness retry. | Finish exact-head Android CI, process-death, continuity, docs hygiene and review; merge only after all gates pass. |
| #159 — Phase 0 plans | Open, stale source snapshots and references. | Refresh the five plans against current main and owner settings; correct stale PR/commit references and add drift checks before integration. |
| #163 — OpenRouter OAuth atomic persistence | Draft, stacked on superseded #156; branch is stale. | Port the atomic OAuth journal, PKCE linked-account validation and read-back/rollback logic onto the Build378 vault baseline. Preserve independent credential-domain recovery; run isolated crash/recovery tests and exact-head CI. |

PR #168 documentation cleanup and PR #175 process-death workflow coverage are already merged. PR #171 subsumes the Build377 GUI, restore/security, AppFunctions and MCP trust candidate. Do not reopen or merge their superseded branches. Preserve branch refs until unique work is accounted for; do not delete branches as cleanup.

## Next actions

1. Poll mainline Android CI on exact merge SHA `186d407fd4a24458b1f9cadb58fdb7493cd984c2`. If either fails, inspect its logs and fix on a focused branch.
2. Download the mainline Full/Lite artifact after CI succeeds. Verify exact source SHA, package identity, version, byte sizes, Lite budget, APK signer and SHA-256. Prefer mainline artifacts over the PR-head APKs above for release handoff.
3. Update `docs/agent-state.json` with final mainline run/artifact IDs and hashes. Keep physical-device acceptance and Dropbox sync explicitly pending until independently verified.
4. Complete PR #187's exact-head validation and close superseded PR #151 once its port is verified. Then refresh #159 plans and continue #163 OAuth atomicity as isolated workstreams; do not wholesale merge stale divergent branches.
5. Keep release publication manual and owner-authorized. No release/tag/Dropbox upload or physical-device acceptance may be claimed without its own evidence.

## Owner gates

- Install and test the exact Build378 mainline APK on the owner's Android device, including ordinary Q&A, backup restore, AppFunctions and GUI behavior.
- Verify GitHub branch protection/ruleset settings in the owner's account; the connector could not read the full protection configuration.
- Verify Google Connected Apps/AppFunctions enrollment and supported-device behavior.
- Re-establish Dropbox authorization if needed, then upload and independently re-hash the verified mainline artifacts. Dropbox is not currently verified in sync.
