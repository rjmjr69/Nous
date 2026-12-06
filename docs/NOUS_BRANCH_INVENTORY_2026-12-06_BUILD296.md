# NOUS Branch Inventory — December 6, 2026 — Build296

**Canonical details:** [Master Handoff Build296](NOUS_MASTER_HANDOFF_2026-12-06_BUILD296.md)

| Branch | Role | Current disposition |
|---|---|---|
| main | Committed source-tree baseline | Build285 PR #22 and Build294 PR #24 merged; current app version 1.10.281 / code 294 |
| migration/build280-source-tree-ci | Source migration PR #7 branch | Closed/merged to main; run #1563 passed 533 Full + 533 Lite tests |
| feature/openrouter-provider-intelligence | Build294 OpenRouter/provider intelligence line | Feature branch; base of Build296, PR #14 integrated with PR #17 |
| feature/build296-welcome-workspace-dashboard | Build296 welcome/workspace GUI candidate | Active; version 1.10.283 / code 296; fresh CI pending |
| feature/build292-openrouter-privacy-routing | Strict-privacy base | Build293 work integrated through PR #18 |
| feature/build293-openrouter-privacy-response-zoom | Build293 integration | PR #18 merged into Build292 branch |
| feature/build285-integrated-navigation-model-manager | Build285 adaptive navigation/model intelligence | Source branch for deliberate ports |
| integration/build285-features-onto-build280-source-tree | Selected Build285 module port to source migration | Experimental; validate and review, not merge-ready |
| archive/build178-snapshot-2026-12-06 | Historical ZIP snapshot | Archive only; never use as current source |

## Restart sequence
1. Inspect live main, Build294 and Build296 branch heads.
2. Check source-migration run #1563 and Build296 CI on exact head.
3. Read the Build296 master handoff and compare PR diffs before integration.
4. Keep the Build285 source port separate until its full diff and CI are validated.
5. Update this inventory after each merge/branch retirement.

## Rules
- “Merged” always names the target branch; feature-to-feature merge is not mainline merge.
- No merge with failing or stale checks.
- Do not replace whole MainActivity files from sibling branches.
- Preserve Free Only, owner approval, strict privacy, guest isolation and no unapproved external writes.
- Physical-device acceptance and release signing are separate owner gates.

- PR #22 merged Build285 into main at `611c26f89749fdfde526d30b4d1428b1b8ee6b1f`.
- PR #24 Build294 source-tree port and PR #25 Build295 Work Center are separate mainline candidates; validate and merge Build294 before Build295.
- PR #28 Build296 GUI remains on the Build294 feature line until PR #24/25 are integrated.
- PR #29 Build297 Pollinations redirect hardening follows Build296.
- PR #30 adds trusted-intent matching positive control; CI pending.

- PR #24 Build294 merged to main at `2f214442ad809cf21ebbe9908b9b905ef9074943`; exact-head run #1592 passed 587 Full/Lite tests, Lint and APK assembly.
- PR #32 is the clean Build295 Work Center port onto Build294 main; fresh CI pending.
- PR #33 is the clean trusted-intent matching positive-control test on current main; fresh CI pending.
- PR #28 Build296 and PR #29 Build297 remain on the feature line; retarget only after the mainline Work Center integration is complete.

- `feature/build298-work-center-navigation`: Build298 adaptive Work Center navigation/live host-state integration; PR #34, run #1628 in progress.
- `integration/build295-work-center-mainline`: clean Build295 Work Center component port to Build294 main; PR #32, run #1618 in progress.
- `test/build294-trusted-intent-positive-control-mainline`: PR #33, run #1619 in progress.
