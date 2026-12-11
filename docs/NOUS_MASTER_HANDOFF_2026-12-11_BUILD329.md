# NOUS master handoff — December 11, 2026 (Build329)

## Current mainline and feature state

Build305 is merged to main. The current parallel feature stack has advanced through Build328. Do not assume every open PR is merge-ready or that a feature branch is integrated merely because its tests pass.

Recent validated branches:
- Build327 Work Center configuration tests: PR #80 exact-head push #2328 and PR #2329 passed, 648 Full/Lite tests each, Android Lint and Full/Lite debug APK builds.
- Build328 encrypted journal corruption handling: PR #81 exact-head push #2332 and PR #2333 passed, 668 Full/Lite tests each, Android Lint and Full/Lite debug APK builds.
- Build321 process-death harness remains a separate acceptance gate; its latest host attempt failed before probe execution because the API30 x86 emulator could not install the arm64-v8a-only APK. Workflow now tests API35 x86_64 with ARM64 ABI translation, pending new exact-head host and Android CI.

## Build329 GUI feature

Branch: `ui/build329-compact-height-owner-attention-priority`.
Base: Build327 PR #80, exact head `00e68cfa88eff4d8f58744c9d7277df4cfe39f70`.
Version: 1.10.316 / code329.

On app windows shorter than 480dp, if there are unresolved consequential outcomes or pending approvals, the existing Owner Control section moves directly below the Work Center heading. With no pending attention or at heights >=480dp, the original order remains. No duplicate warning, new action or new permission is introduced.

Tests cover the 480dp policy boundary, urgent review ordering and a negative control preserving normal ordering. Build329 CI is pending; do not claim a green build until exact-head push and PR events complete.

## Independent workstreams to continue

1. Agent execution: finish Build321 actual OS process-death host test; review Build328 corruption behavior and registry integration. Keep unknown outcomes owner-review-only.
2. GUI: Build329 compact-height priority; retain Build327 responsive width/font coverage and Build324 accessibility semantics. Device acceptance remains separate.
3. Provider: Build325 cache-aware Fastest, Build326 Pollinations secret redaction, Build320 actual OpenRouter strict-privacy request wiring. Validate current PR heads and merge ancestry deliberately.
4. Integration: Build318 is the clean-mainline agent dispatch / Tasks / owner-outcome review candidate. Build322/323/324/327 are GUI stack branches; sibling branches need deliberate sequencing, not independent merges against their common base.
5. Documentation: keep README, Project Map, Universal Assistant Roadmap, Agent Execution Design and Dropbox Paper handoffs synchronized with verified CI only.

## Safety and release boundary

All feature PRs remain draft unless explicitly changed. No merge, release signing, distribution, paid-provider authorization, new external-write capability or automatic retry is implied. Owner phone acceptance remains required for real device behavior.


## Build329 validation correction — December 11

Initial PR CI #2345 ran 651 Full tests and found three assertion failures: two coordinate-order assertions on clipped scroll content and one accessibility test expecting all metrics simultaneously visible. Corrected by using a centralized priority policy, `getUnclippedBoundsInRoot()` layout-order checks, and scroll-to-each-metric accessibility assertions. Fresh exact-head push #2350 and PR #2351 are in progress. Do not count #2345 as a pass.


## Parallel branch dependency map — December 11, 2026

These PRs are deliberately stacked. Do not merge siblings independently against their common parent, and do not merge a child before its parent integration is resolved.

```text
main (Build305)
├─ PR #69 Build318 agent dispatch / Tasks / owner outcome review
│  ├─ PR #75 Build322 Tasks compact-scroll (sibling of #76)
│  └─ PR #76 Build323 Work Center adaptive breakpoints
│     └─ PR #77 Build324 Work Center accessibility semantics
│        └─ PR #80 Build327 Work Center configuration regression tests
│           └─ PR #82 Build329 compact-height owner-attention priority
└─ PR #83 Build330 Penpot pin consistency (independent mainline branch)

PR #69 → PR #70 Build319 owner provenance acknowledgement
  └─ PR #72 Build320 OpenRouter strict request privacy
     ├─ PR #74 Build321 process-death recovery test
     │  └─ PR #81 Build328 encrypted journal corruption handling
     ├─ PR #78 Build325 OpenRouter cache-aware Fastest
     └─ PR #79 Build326 Pollinations secret redaction
```

Validated code-bearing heads: PR #69 (#2116); #70 (#2171); #72 (#2173); #75 (#2226/#2227 and later #2244); #76 (#2234/#2235 and later #2245); #77 (#2254); #78 (#2278/#2279 and #2291); #79 (#2264); #80 (#2328/#2329); #81 (#2332/#2333); #82 (#2355/#2356). These are CI results, not merge approvals.

Current active validation: PR #74 host push #65 / host PR #67 / Android PR #2361; PR #82 docs-only refresh #2363/#2364; PR #83 Build330 push #2358 / PR #2359. Build321 host run #61 is explicitly excluded because the child script timed out and a pipeline masked its failure.
