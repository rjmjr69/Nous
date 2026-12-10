# NOUS build milestones — December 10, 2026

Main remains Build305 / 1.10.292 / code 305. Merged PRs: #46, #47, #49, #50, #52 and #54. No Build306–314 candidate is merged.

- **Build306 / PR #55:** registry dispatch idempotency enforcement; push #1958 / PR #1959 passed.
- **Build307 / PR #57:** Tasks Work Center shortcut; push #1961 / PR #1962 passed.
- **Build308 / PR #58:** owner-only outcome review queue; push #1978 / PR #1979 passed.
- **Build309 / PR #59:** provenance preservation and summary lineage; push #1993 / PR #1994 passed.
- **Build310 / PR #60:** cancellation and DataStore restart tests; push #2014 / PR #2015 passed. Restart test uses a new DataStore and registry against the same file, not an instrumented Android process kill.
- **Build311 / PR #61:** provenance overflow latch; PR #2011 passed.
- **Build312 / PR #62:** observation-lineage overflow latch; PR #2019 passed. Full/Lite 637 tests each, zero failures/errors/skips; Lint, APK assembly, source archive and diagnostics passed. Lite SHA-256 5ebdc3ad94d6c565d6d795df35319b70beeeaf92d62b714fba9fa067b439d69a; Full SHA-256 d93c3bee9b146eedf56e991eb99d2210838fb009cdef3562071a04789ddaa272.
- **Build313 / PR #63:** Tasks screen compact-display scrolling. Initial #2023 failed two Compose tests because the test class ran under plain JUnit (Build.FINGERPRINT null); fixed with RobolectricTestRunner + SDK 35. Follow-up PR #2030 running.
- **Build314 / PR #64:** strict provider privacy request wiring. Owner setting was passed to ChatOptions but omitted from actual OpenRouter request; now applied while preserving routing constraints. PR #2035 running.

## Integration topology
Build310 and Build311 are siblings on Build309. Build312, Build313 and Build314 are siblings on Build311. Integrate deliberately; do not merge siblings independently. No release signing, distribution or physical-device acceptance is claimed.
