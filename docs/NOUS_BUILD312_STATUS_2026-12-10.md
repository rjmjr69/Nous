# NOUS Build312 status — December 10, 2026

- PR #62: https://github.com/rjmjr69/Nous/pull/62
- Branch: security/build312-observation-lineage-overflow-latch
- Base: Build311 PR #61.
- Version 1.10.299 / code 312.
- Change: AgentObservationLedger accepts at most 256 observations per task. Observation 257 clears the task map and latches overflow. Later capture, summary derivation, lookup and lineage resolution remain blocked until clear(taskId).
- Regression test covers 256/257 boundary, later USER_REQUEST/HOST_STATE observations, summary/lineage rejection and recovery after cleanup.
- Exact-head PR CI #2019 passed: Full 637/637, Lite 637/637, zero failures/errors/skips; Android Lint, Full/Lite APK assembly, source archive, diagnostics and artifacts passed.
- Lite APK SHA-256: 5ebdc3ad94d6c565d6d795df35319b70beeeaf92d62b714fba9fa067b439d69a (26 MB).
- Full APK SHA-256: d93c3bee9b146eedf56e991eb99d2210838fb009cdef3562071a04789ddaa272 (48 MB).
- Artifacts: https://github.com/rjmjr69/Nous/actions/runs/48631766503
- Physical-device acceptance remains outstanding.
