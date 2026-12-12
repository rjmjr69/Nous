# NOUS Handoff — December 4, 2026 — Build241

Active branch: `feature/build241-secure-openrouter-unified`.  
Current CI: run #838 pending — https://github.com/rjmjr69/Nous/actions/runs/47449222005.

Build241 is based on verified Build236 because Build236 already contains encrypted Research Workspace persistence, portable backup, authenticated backup v4, exact-scope capability grants and durable transactional restore. Build237 and Build239 add OpenRouter endpoint routing and account quota intelligence.

Build240 was an unsuccessful attempt to apply Build236's restore patcher to Build239. Build239 did not contain Build231's encrypted ResearchWorkspace restore methods. Build240 is retained for history only; Build241 uses the correct base.

Verified candidates:
- Build236 #804: 61 suites / 313 tests.
- Build237 #808: 64 suites / 306 tests.
- Build238 #816: Full 307/307, Lite 307/307; Lite saves 24,076,432 bytes.
- Build239 #827: 66 suites / 316 tests.

All successful candidates are debug builds, not release-signed or device-accepted. Do not merge feature branches automatically. Next, complete Build241 CI, inspect artifacts and tests, then prepare Build242 to port Build238's optional local-runtime Full/Lite packaging onto the secure OpenRouter line.
