> **Mandatory continuity rule (effective 2026-12-12):** All agents must read root [AGENTS.md](../AGENTS.md), follow [the Agent Continuity and Delivery Protocol](AGENT_CONTINUITY_PROTOCOL.md), and resume from [the machine-readable state ledger](agent-state.json). Live GitHub refs, exact-head checks and artifact provenance outrank stale checkpoint prose. A feature is not delivered until merged into main and verified there; APK and device acceptance are separate gates. Every session must leave an exact executable next action. Do not repeat completed work or claim unverified progress.

# Live Resume Checkpoint — 2026-12-12 20:35 UTC

**Authority:** [agent-state.json](agent-state.json) is the machine-readable resume pointer. Re-query live GitHub refs and checks before acting. This checkpoint is a reconciled snapshot, not permission to reuse stale results.

- **Integrated app state:** Build376 is still the latest app source merged into main, at `8e55ac3ed4d22be073891e35b7aa8b18297fa292`, Android CI #2742 passed. Its package identity remains 1.10.322 / versionCode 335. It did not deliver the active-chat header redesign; do not repeat this diagnosis.
- **Combined integration candidate — PR #166:** branch `integration/build377-security-p0`, current code head `ea137ce3324385cd4d1da9e5cf05b42ddbb292ed`, base main at `d4e5adbcf14ac20e2be0045ac2134fd35b4acea0`. It combines Build377 minimal GUI, vault/security remediation, review fixes, dependency upgrades and regression tests. Android CI #2815 (run 49022107053) and #2816 (run 49022125040) are in progress on this head; Penpot runs #78/#79 are also in progress. PR is mergeable; no merge is authorized until current-head checks and review pass.
- **Build377 GUI source — PR #155:** head `29843d2ab7e0ce58c3480d018985c3730ba8c614`; exact-head Android CI #2810 (run 49020482055) PASSED. Its source is included in PR #166. Do not merge #155 separately.
- **Security P0 source — PR #156:** its original exact-head run #2808 (run 49019440805) PASSED, including OSV. Additional CodeRabbit findings were corrected in the combined branch: backup-only recovery counts; linked-account preference alias blocking; generic settings import policy; vault warning layout; App Factory token refresh; safe rollback documentation. All four inline review threads on #156 are resolved. The combined changes require fresh CI in #166.
- **GUI behavior in the candidate:** compact active-chat NOUS header; Chat and Tasks as only persistent destinations; More for specialist destinations; compact routing dropdown; chat tips default off; versionCode 377 / versionName 1.10.323.
- **Security/dependency behavior in the candidate:** fail-closed vault read/write policy; authenticated backup-only recovery validation before state mutation; case-insensitive sensitive preference filtering; explicit Credentials category boundary for linked accounts; Guava `33.7.2-android` and JSON-java `20260719`; OSV scanning retained.
- **Documentation hygiene:** PR #160 and alias #164 are closed unmerged. Their prior checks are not merge evidence. PR #162 is closed unmerged; its continuity and GUI research content is already committed on main. PR #159 and #161 remain open but stale; reconcile only after the app/security integration. PR #163 remains draft and depends on the integrated security line.
- **Dropbox:** Build376 remains the latest archived APK set. Build377 #2810 and combined #2815/#2816 artifacts have not yet been archived and verified in Dropbox.
- **Owner gates:** physical ARM64 install/visual acceptance of the exact integrated mainline APK; owner-admin branch protection settings. CI success does not prove device acceptance or make NOUS “hack proof.”

## Required integration order

1. Inspect current PR #166 head and wait for exact-head Android CI #2815/#2816 and Penpot checks. Do not use artifacts from #155/#156 as evidence for the combined source.
2. Inspect all job steps, Full/Lite APK metadata and size budgets, CycloneDX SBOM component versions, OSV result, artifact digests, and fresh review findings.
3. Fix any remaining failures only on the integration candidate; record the diagnosis and exact fix in the roadmap, agent-state ledger and remediation document. Rerun exact-head checks.
4. Merge PR #166 only when every required check passes and review findings are resolved or explicitly dispositioned. Close #155/#156 as superseded only after #166 merges.
5. Run Android CI on the exact resulting main merge SHA. Extract and verify Full/Lite APKs, package IDs, versionName/versionCode, variant, sizes, SHA-256 and signing metadata.
6. Archive the exact merged source and APK artifacts in Dropbox, verify the uploaded metadata/checksums, and update the living handoff.
7. Owner installs the exact mainline APK and accepts active-chat header, More destinations, Tasks, routing dropdown, chat tips, backup/restore, compact/keyboard/landscape/resizing and accessibility.
8. Reconcile stale docs PRs #159/#161 and dependent draft #163 against the merged security baseline. Do not independently merge overlapping vault branches #146/#149/#150.

