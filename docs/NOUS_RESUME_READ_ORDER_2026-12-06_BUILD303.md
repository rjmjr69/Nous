# NOUS Resume Read Order — December 6, 2026 — Build303

1. README.md
2. NOUS_STATUS_2026-12-06_BUILD303.md
3. NOUS_MASTER_HANDOFF_2026-12-06_BUILD303.md
4. NOUS_START_HERE.md
5. NOUS_PROJECT_MAP.md
6. NOUS_UNIVERSAL_ASSISTANT_ROADMAP.md
7. NOUS_ROADMAP_TO_COMPLETION_2026-12-06.md
8. NOUS_PROVIDER_PRIVACY_AND_POLLINATIONS_AUTH_RESEARCH_2026-12-06.md
9. NOUS_BRANCH_INVENTORY_2026-12-06_BUILD303.md
10. NOUS_PR7_SOURCE_MIGRATION_REVIEW_DISPOSITION_2026-12-06.md
11. NOUS_BUILD_HISTORY.md
12. NOUS_SESSION_LOG_2026-12-06.md
13. PRs #43, #42, #41, #40, #39, #37, #34, #31, #29, #16, #13, #11 and #7.

## Resume rules

- Build303 head c7c9f1d28e2f352bf66a0fefd69092410e9936f1; push #47715399345 and PR #47715405341 in progress.
- Build302 head 4b3f30a7156a48d32413677baee5394ad4064262; push #47714720766 and PR #47714725780 in progress.
- Build301 both exact-head CI events passed (#47713572635/#47713578141).
- Keep endpoint health informational; do not change provider route order or fallback.
- PR #7 is divergent; no wholesale merge or force-push.
- Physical-device acceptance, image generation, actual provider attribution, ZDR-only account settings, paid API use, permissions, external writes, signing and publication remain owner gates.


## Mainline integration candidate — PR #44 (December 6, 2026)

A clean branch based on current main was created: `integration/build303-mainline-port-v2`, PR #44. Base `38fcb8d01fdf27aa9b75ff1f44deccf7bbba0678`; head `81fad346e25406e98d1397c1bc9ef406b5ec5ee1`; 24 commits ahead / 0 behind at creation; 24 changed files, 889 additions, 43 deletions; app version 1.10.290 / code 303. GitHub reports mergeable=true. PR run #47716339061 / #1698 is in progress; no push-event run returned at latest query.

This branch selectively ports Build296 Welcome Workspace, Build298 dedicated Work Center navigation, Build299 Work Center activity polish, Build300 privacy disclosure, Build301 authenticated endpoint redirect rejection, Build302 endpoint health/cache support and Build303 Model Manager health UI. It does not merge the divergent historical feature stack wholesale. The current main already had the Work Center component from PR #32 but not MainActivity navigation integration.

See [mainline integration status](NOUS_MAINLINE_INTEGRATION_STATUS_2026-12-06.md) and [integration handoff](NOUS_MAINLINE_INTEGRATION_HANDOFF_2026-12-06.md). Exact-head validation of PR #44 is mandatory; green feature-stack runs do not validate this clean integration result. Keep PR draft/open pending owner review and physical-device acceptance.
