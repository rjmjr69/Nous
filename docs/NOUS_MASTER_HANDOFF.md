# NOUS master handoff — December 11, 2026

## Source of truth
- Repository: https://github.com/rjmjr69/Nous
- Current main: Build320, merge commit dc98a7a182404c6881b7bb6b65135041c8b17fd0.
- Pre-integration backup: archive/main-pre-integration-2026-12-11 → 3a0ebf814a9b633072a39132e47e5adbdfaa4eda.
- No release signing or distribution; no physical-device acceptance claimed.

## What is in main
- Build318 / PR #69: durable agent-action dispatch enforcement; Tasks → Work Center shortcut; owner-only unresolved outcome review.
- Build319: immutable authorization-envelope-bound provenance acknowledgement; UNKNOWN origin/sensitivity and SECRET remain hard blocks.
- Build320: owner-controlled OpenRouter request fields zdr=true and data_collection=deny, merged after routing configuration without replacing Free Only allowlists and zero-price caps.
- PR #69 exact-head CI #2116 passed; PR #85 exact-head CI #2403 passed Full/Lite, Lint, APK assembly, source archive and report/artifact upload.

## Current integration queue
1. PR #74 / Build321: real Android force-stop/restart/no-replay proof. Head 035d83d8858377aec54c2f781313063b8a5446ab. Host push #79 and host PR #80 are in progress; Android PR #2407 is in progress. A prior host run failed before app install because the emulator action split a multiline shell script into separate commands. Fixed by moving setup/install/test orchestration into scripts/run-agent-process-death-ci.sh. Do not claim process-death proof until report verifies new PID and exactly one handler invocation.
2. PRs #75–77 / Builds322–324: Tasks scroll, adaptive Work Center layouts and accessibility semantics. Prior exact-head runs passed (#2226/#2227, #2234/#2235, #2254).
3. PR #86 / Builds325–326: stacked on Build320. Soft OpenRouter preferred_max_latency.p90=3.0 instead of sort/order; Pollinations sk_ redaction and sanitized image diagnostics. Current head 16d9105d3ed7315c7692ad3534dc5ee9b3bd39d6; exact-head PR CI #2409 in progress.
4. PR #80 / Build327: Work Center responsive configuration regression coverage; #2328/#2329 passed.
5. PR #81 / Build328: encrypted journal corruption fails closed; #2332/#2333 passed; depends on PR #74 base.
6. PR #82 / Build329: compact-height owner attention priority; code head #2355/#2356 passed, docs refresh #2370 passed.
7. PRs #83–84 / Builds330–331: Penpot pin consistency and authenticated backup-manifest identity; #2358/#2359, #2375/#2376 and base refresh #2378 passed. Integrate after Builds321–329.

## Branch and PR hygiene
- PRs #55, #57, #58, #66, #68 closed because their features are already in merged PR #69.
- PR #56 closed because its 63-file documentation snapshot was based on stale Build305 and contradicted current main.
- Source PRs #70/#72 are included in PR #85; close as superseded after verifying PR #85 merge.
- Source PRs #78/#79 are included in PR #86; close after PR #86 merges.
- Keep PR ancestry via merge commits for stacked integration branches; do not squash away required parent lineage.
- Preserve numerical build/version order. Merge only after exact-head CI and dependency gates.

## Security and acceptance
No new paid route, automatic paid fallback, permission, external-write capability, autonomous retry or background auto-resume is enabled. OpenRouter request-level ZDR is not an account-wide compliance guarantee. Pollinations Quest-only generation still needs device acceptance. Build321 process-death test remains an outstanding gate.
