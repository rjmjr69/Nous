# NOUS Continuation Handoff — December 11, 2026

# CURRENT CHECKPOINT — December 11, 2026

> This dated checkpoint supersedes older branch/CI/status statements later in this document when they conflict. Recheck exact PR head SHAs and live workflow runs before making decisions.

- **Main:** Build320, version 1.10.307 / versionCode 320. PR #69 (Build318) and PR #85 (Build319–320) are merged. No other feature branch should be assumed merged.
- **PR #89 — Builds322–326 GUI/provider integration:** latest exact-head PR CI #2470 is in progress after correcting provenance-acknowledgement checkbox semantics. Earlier #2419 passed on an earlier head only. The current head is not yet validated.
- **PR #74 — Build321 Android process-death proof:** regular Android CI #2407 passed, but no valid force-stop/restart/no-replay proof exists. Host push #87, host PR #88 and regular Android PR CI #2469 are in progress. A valid pass requires first handler count 1, app force-stop, different restarted PID, same encrypted journal, replay rejection before handler, owner-review state preserved, final count 1. A green job alone is insufficient.
- **PR #90 — Build332 CycloneDX/SBOM evidence:** clean-mainline candidate based on Build320. Adds CycloneDX SBOM, immutable GitHub Action pins, metadata-only source/APK/SBOM hashes and evidence packaging. Validate Full/Lite, lint, APK assembly, SBOM generation and Python evidence tests; inspect artifacts for secrets/path leakage. No signed attestation for debug builds, release signing or distribution.
- **PR #91 — Build333 clean Penpot/backup identity port:** stacked on #90. Ports Build330 Penpot pin/OAuth setup and Build331 authenticated V4 manifest identity. Original #83/#84 passed on their original heads but are stale; #91 is the clean integration path. #90 must be reviewed/validated first; then retarget #91 to main and rerun exact-head CI.
- **PR #92 — Build332 backup payload preflight:** typed V4 payload validation and secret-free metadata counts before restore mutation; CI #2463 in progress. Its branch is based on stale Build330/331 ancestry (134 commits behind main). Do not merge directly; selectively port onto the clean #91 mainline chain after #91 is validated.
- **PR #86 provider-only validation passed #2409 and is included in #89. PR #84 Build331 passed #2375/#2376; PR #83 Build330 passed #2358/#2359, but those passes do not validate the clean port #91.**
- **Immediate order:** independently reconcile #2470, #2463, #87/#88/#2469; finish process-death proof without weakening assertions; validate SBOM/evidence; review #90 then retarget/revalidate #91; port #92 onto the clean mainline chain; continue GUI, backup preview, Penpot and agent-recovery work in parallel.
- **Standing owner directives:** continue deep research, coding and documentation across independent branches; report concrete milestones; do not get stuck on one blocker or repeatedly ask whether to continue. Free-first; paid providers only with explicit owner approval. Owner-only access; no model self-authorization; ambiguous side effects remain OUTCOME_UNKNOWN and must never be replayed automatically. WorkManager is review/wakeup only; no arbitrary shell tools or hidden background model execution. Keep the GUI futuristic, adaptive and accessible; keep setup phone-friendly and Full/Lite resource use small.
- **Approval boundary:** user authorized ongoing research, branch coding, documentation and draft PR preparation. This does not authorize merging PRs, changing mainline source, release signing, publishing/distribution, paid usage or permission expansion. Keep candidates draft until explicitly approved. Never put provider secrets in diagnostics or handoffs.
- **Current handoff:** Dropbox Paper /NOUS/Documentation/Handoffs/NOUS CONTINUATION HANDOFF — December 11, 2026.paper.

---

