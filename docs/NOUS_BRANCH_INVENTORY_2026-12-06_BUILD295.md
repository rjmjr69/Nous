# NOUS Branch Inventory — December 6, 2026 — Build295

**Canonical details:** [Master Handoff Build295](NOUS_MASTER_HANDOFF_2026-12-06_BUILD295.md)

| Branch | Role | Current disposition |
|---|---|---|
| main | Committed source-tree baseline after PR #7 | Foundation; app Gradle version observed as 1.10.231 / code 277 at handoff snapshot |
| migration/build280-source-tree-ci | Source migration PR #7 branch | Closed/merged to main; recheck current head and run #1563 |
| feature/openrouter-provider-intelligence | Build294 OpenRouter/provider intelligence line | Base of Build295; PR #14 integrated with PR #17 |
| feature/build295-welcome-workspace-dashboard | Build295 welcome/workspace GUI candidate | Active; version 1.10.282 / code 295; fresh CI pending |
| feature/build292-openrouter-privacy-routing | Strict-privacy base | Build293 work integrated through PR #18 |
| feature/build293-openrouter-privacy-response-zoom | Build293 integration | PR #18 merged into Build292 branch |
| feature/build285-integrated-navigation-model-manager | Build285 adaptive navigation/model intelligence | Source branch for deliberate ports |
| integration/build285-features-onto-build280-source-tree | Selected Build285 module port to source migration | Experimental; validate and review, not merge-ready |
| archive/build178-snapshot-2026-12-06 | Historical ZIP snapshot | Archive only; never use as current source |

## Restart sequence
1. Inspect live main, Build294 and Build295 branch heads.
2. Check source-migration run #1563 and Build295 CI on exact head.
3. Read the Build295 master handoff and compare PR diffs before integration.
4. Keep the Build285 source port separate until its full diff and CI are validated.
5. Update this inventory after each merge/branch retirement.

## Rules
- “Merged” always names the target branch; feature-to-feature merge is not mainline merge.
- No merge with failing or stale checks.
- Do not replace whole MainActivity files from sibling branches.
- Preserve Free Only, owner approval, strict privacy, guest isolation and no unapproved external writes.
- Physical-device acceptance and release signing are separate owner gates.
