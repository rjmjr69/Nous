# NOUS build milestones — December 10, 2026

Main remains Build305 / 1.10.292 / code 305. Merged PRs #46, #47, #49, #50, #52 and #54. No Build306–314 candidate is merged.

- **Build306 / PR #55:** registry dispatch idempotency enforcement; push #1958 / PR #1959 passed.
- **Build307 / PR #57:** Tasks Work Center shortcut; push #1961 / PR #1962 passed.
- **Build308 / PR #58:** owner-only outcome review queue; push #1978 / PR #1979 passed.
- **Build309 / PR #59:** provenance preservation and summary lineage; push #1993 / PR #1994 passed.
- **Build310 / PR #60:** cancellation and DataStore restart tests; push #2014 / PR #2015 passed. Restart test uses a new DataStore and registry against the same file, not an instrumented Android process kill.
- **Build311 / PR #61:** provenance overflow latch; PR #2011 passed.
- **Build312 / PR #62:** observation-lineage overflow latch; PR #2019 passed. Full/Lite 637 each, zero failures/errors/skips; Lint, APK assembly, source archive, diagnostics and artifacts passed.
- **Build313 / PR #63:** Tasks screen compact-display scrolling; PR #2030 passed. Full/Lite 638 each, zero failures/errors/skips; Lint, APK assembly, source archive, diagnostics and artifacts passed. First #2023 test harness failure was fixed with RobolectricTestRunner + SDK35.
- **Build314 / PR #64:** strict provider privacy request wiring and restoration of current OpenRouter adaptive routing policy. Initial #2035 failed because the Build311 branch omitted Fastest latency sort; source correction now under exact-head PR CI #2045.

## Integration topology
Build310 and Build311 are siblings on Build309. Build312, Build313 and Build314 are siblings on Build311. Build311 base is 35 commits behind and 89 ahead of main. Integrate deliberately; no sibling merges or blind rebase. No release signing, distribution or physical-device acceptance.
