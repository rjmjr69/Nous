# Build227 Status — Action Provenance and Authorization Envelope

**Version:** 1.10.181  
**Version code:** 227  
**Branch:** feature/build227-action-provenance-envelope  
**Baseline:** Build225 / 1.10.179 / code 225  
**Feature:** Host-generated action envelope, task-scoped data provenance and exact-action approval binding.

## Source implementation

- Added AgentActionAuthorizationEnvelopeFactory and typed origin/sensitivity labels.
- Added task-scoped AgentProvenanceLedger; only verifier-approved tool outputs are recorded, and task records are cleared in finally.
- Integrated envelope evaluation into AgentToolRegistry and AgentTaskExecutor.
- Approval requests now bind intent, exact arguments, target, destination, provenance, cost and paid-use authorization.
- Financial actions fail closed without explicit paid-use authorization; external writes/destructive/financial actions require owner approval.
- High-risk tool declarations must include the target, and external writes must include a destination.
- Runtime web-search and source-preview outputs are tagged as external content.

## Local verification

- 31 targeted Kotlin regression tests passed.
- The Build227 source patch was generated from Build225, compressed and SHA-256 pinned (patch SHA-256: 788847483acd4bf8c81890976a02ba4db867c6b8710c75f9033f523a7edaff3d).
- Patch application passed with GNU patch --fuzz=0; file comparisons confirmed exact output.
- Reapplying the patch reports already applied; the static Build227 validator passed.
- Local full Gradle execution was not completed. GitHub Actions must provide the authoritative Android compile/test result.

## CI status

<badge>Pending</badge> Full GitHub Actions run has not yet been confirmed for this branch. Required gates: patch integrity, Build227 validator, Kotlin compilation, full unit tests, APK build, CodeQL, Android Lint and artifact metadata/hash verification.

## Important limitations

- No new external-write tool or user-facing approval screen is enabled by this build.
- Provenance currently covers selected verified tool outputs, not all Android data surfaces.
- Exact-value matching does not detect all paraphrases; unknown values remain untrusted and destination-bound actions require approval.
- This does not make arbitrary executable add-ons safe. Declarative extensions and OS-enforced isolation remain required.

## Required follow-up

1. Verify full CI and APK.
2. Review approval UI rendering before enabling external-write integrations.
3. Expand source provenance and trajectory-aware cross-app tests.
4. Update roadmap, README, master handoff and changelog with final run ID, APK SHA-256 and test totals.
