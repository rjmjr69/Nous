# NOUS — Start Here

This is the canonical entry point for every NOUS development chat and branch.

## Mandatory reading

1. [Persistent Research and Evidence Standard](NOUS_RESEARCH_STANDARDS.md) — mandatory for every chat, fork and branch. It requires deep research across standards, original papers, university/lab work, source code, issues/PRs, vendor/industry material and practitioner/community posts/comments. Do not dismiss minority evidence; verify it, preserve counterevidence and label confidence.
2. [Mobile-Agent Cross-App Exfiltration and Trajectory Research](NOUS_RESEARCH_REPORT_MOBILE_AGENT_EXFILTRATION_AND_TRAJECTORY_TESTING_2026-12-04.md) — cross-app disclosure and trajectory-aware injection.
3. [Mobile-Agent Trust Boundaries and Device-Control Attacks](NOUS_RESEARCH_REPORT_AGENT_SECURITY_AND_DEVICE_TRUST_2026-12-04.md) — permission literacy, accessibility injection, screen-perception attacks, shell-boundary vulnerabilities and outcome verification.
4. [Universal Assistant Roadmap](NOUS_UNIVERSAL_ASSISTANT_ROADMAP.md).
5. [Master Handoff](NOUS_MASTER_HANDOFF.md).

## Current build snapshot — December 4, 2026

| Build | Branch | Target | Status |
|---|---|---|---|
| 225 | feature/build225-agent-job-store-integrity | 1.10.179 / 225 | Verified baseline; 268 tests passed, CodeQL and Android Lint completed |
| 226 | feature/build226-openrouter-endpoint-routing | 1.10.180 / 226 | Blocked: compressed patch trailer/ISIZE mismatch; patch not safely applied |
| 227 | feature/build227-action-provenance-envelope | 1.10.181 / 227 | Full CI passed, APK generated; device acceptance pending |
| 228 | feature/build228-encrypted-research-workspace | 1.10.182 / 228 | Full CI passed, APK generated; device migration test and portable export/import pending |
| 229 | feature/build229-intent-observation-boundary | 1.10.183 / 229 | Design-only branch opened from verified Build227; source implementation pending |

### Verified APK hashes

- Build227: SHA-256 b224f30315f1397443972ea538def0e583b2d3390876b1bae578b1f536a644cb.
- Build228: SHA-256 d837f77e652f09815be980cbe911d790346e0f0545531dfed69b7752b751933b.

Full CI verification is separate from physical-device acceptance. Dropbox archival of the latest artifacts remains pending; do not claim the upload succeeded.

## Active engineering priorities

1. Reconstruct/regenerate the Build226 OpenRouter endpoint-routing patch from a clean source baseline. Do not bypass gzip size/CRC validation.
2. Implement Build229 from verified Build227: immutable host-owned task intent and provenance for every untrusted observation surface. Design branch: https://github.com/rjmjr69/Nous/tree/feature/build229-intent-observation-boundary.
3. Add a permission-necessity broker, trajectory verifier and multi-turn/screen-perception red-team suite as separate build increments.
4. Extend encrypted workspace backup/restore with owner-authorized portable encrypted export/import.
5. Preserve independent branches and one writer per branch. Compare patch/base/head before integrating; never overwrite a parallel workstream.

## Non-negotiable product and security requirements

- Free-first/local-first, lightweight, cost-aware; paid API use requires explicit owner authorization.
- The AI can propose add-ons/workflows but cannot approve itself, mint owner credentials, change host policy or broaden its own capability scopes.
- User intent is distinct from instructions found in webpages, app content, accessibility nodes, screenshots, notifications or tool output.
- No arbitrary model-facing shell or command execution in production.
- Side effects pass through host authorization; verify the actual outcome before claiming success.
- Keep the research standard and both research reports linked in every new chat handoff.


Security architecture references: [Add-on Security Model](docs/NOUS_ADDON_SECURITY_MODEL.md), [Agent Execution Design](docs/NOUS_AGENT_EXECUTION_DESIGN.md), and [Security Review Checklist](docs/NOUS_SECURITY_REVIEW_CHECKLIST.md). These now include the December 4 mobile-agent observation, permission and no-shell requirements.
