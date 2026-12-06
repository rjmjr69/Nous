# Current handoff override — December 6, 2026
The operating charter below remains valid; its older build labels and branch names are historical. Read the Dropbox Paper **NOUS Project Control Center — Must-Do, Must-Read & Progress Log** in `/NOUS` at the start of every new NOUS chat.
- Integration/source-recovery branch: `chore/github-ci-foundation`; PR #6 to `main`, open and not merged.
- PR #6 head `f74ea865c5d1f7a747ea11c5a7452db068d0d4ae`; two Actions checks passed. CodeRabbit PMD timed out after 180 seconds, so review remains incomplete and merge state is blocked.
- Recovered Android Gradle source is committed at `AetherAI/` on the integration branch, not yet on `main`.
- Active feature candidate: `feature/build277-adaptive-accessibility-router-security`.
- Build276 run #1071 passed Full/Lite tests and APK assembly, Android Lint, and diagnostics upload. Debug artifacts only; not device-tested or release-signed.
- Build277 run #1125 failed because Compose UI assertion symbols were missing from the unit-test classpath. Commit `a8d5f5ea` adds explicit `androidx.compose.ui:ui-test`; run #1129 is queued/pending. Run #1126 was still in progress at last check.
- GitHub reports `main` protected at branch metadata level; the connected integration cannot read detailed protection settings (403).
- `main` remains at `7c2ca600cb7b3951b3385cf1702e72367b5884ba` and still contains the legacy Build178 ZIP. Preserve it until a fresh committed-source build on main passes.
- Latest status: [NOUS_STATUS_2026-12-06_BUILD277.md](NOUS_STATUS_2026-12-06_BUILD277.md); roadmap: [NOUS_UNIVERSAL_ASSISTANT_ROADMAP.md](NOUS_UNIVERSAL_ASSISTANT_ROADMAP.md); source repair: [NOUS_GITHUB_SOURCE_OF_TRUTH_REPAIR_2026-12-06.md](NOUS_GITHUB_SOURCE_OF_TRUTH_REPAIR_2026-12-06.md).

---

# NOUS — Development Handoff and Operating Charter

**Repository:** https://github.com/rjmjr69/Nous  
**Current feature branch:** `feature/build224-durable-agent-jobs`  
**Verified baseline:** Build223 / NOUS 1.10.177 / versionCode 223  
**Active candidate:** Build224 / NOUS 1.10.178 / versionCode 224  
**Owner workflow:** phone-first; avoid asking the owner to perform work that can be completed through repository, CI, or connected services.

## 1. The vision — think big in a small package

NOUS is intended to become a universal personal assistant: everything a conventional chat assistant cannot reliably do by itself, and everything it should be able to achieve when connected to tools, local device capabilities, workflows, memory and trusted services.

The ambition is deliberately large; the package and operating cost must stay small. Build a capable, modular assistant that can research, reason, plan, create and manage add-ons, orchestrate work, use authorized apps and device functions, remember useful project context, recover from interruptions, and improve its capabilities over time—without requiring a large always-on cloud service or unnecessary paid APIs.

The product should feel like a powerful personal assistant, not a collection of disconnected demos. It should discover what it can do, explain what it cannot yet do, find legitimate ways to close capability gaps, and complete as much of the task as its permissions allow.

**Free-first and local-first are enduring product constraints.** Prefer Android-native APIs, open-source components, local processing, free tiers and user-controlled providers. Never silently route to a paid provider. Minimize battery, memory, storage, network use and recurring cost. Paid services require explicit, informed owner authorization.

## 2. Mandatory working style for every new development chat

1. Read the current roadmap, latest handoff, current build status, changelog and branch audit before changing source.
2. Check the latest GitHub Actions runs and artifact evidence. Start from the last verified APK, not an assumed branch tip.
3. There are **multiple feature branches and parallel workstreams**. Never assume all work belongs on the current branch. Inventory branches, PRs, commits, workflow runs and patch dependencies. Preserve all work.
4. Use separate branches for separate feature tracks. One active writer per branch. Do not allow two chats to write the same branch concurrently.
5. Audit and advance the capability manager, research workspace/source intelligence, OpenRouter/tool protocol, backup/restore, security, UI/agent tasks, quality engineering and release engineering independently. Avoid letting one difficult feature freeze all progress.
6. Report real working features and test evidence. Distinguish implemented, compiled, unit-tested, CI-verified, device-tested and released. Never say a feature works merely because a design or patch exists.
7. When a workflow fails, retrieve the actual logs, isolate the first actionable error, repair the source/patcher/validator together, and rerun. Keep the last verified APK available.
8. Do as much work autonomously as possible. Ask the owner only for decisions, credentials, approvals, physical-device actions or information genuinely unavailable to the agent.
9. Update the roadmap, branch audit, status report, handoff, build history and research notes as work progresses. Keep artifact provenance and exact commit SHAs.
10. Do not stop at surface-level web pages. Conduct deep research before architectural changes.

## 3. Required research standard

Research must go beyond a quick internet search. For every substantial capability or security decision:

- Read primary papers and technical reports from universities, colleges, research labs and peer-reviewed conferences (USENIX, ACM, IEEE, VLDB/CIDR, SOSP/OSDI, NDSS, CCS, CHI, etc.).
- Read standards and government publications (NIST, CISA, IETF RFCs, W3C, Android/AOSP security documentation).
- Examine original source repositories, implementation code, issue trackers, release notes and API specifications.
- Review manufacturing, healthcare, industrial, automotive and other relevant industry white papers—but label vendor-authored material as industry perspective, not independent evidence.
- Compare claims across sources. Record limitations, assumptions, threat models, operational costs and conflicting findings.
- Prefer primary sources and full papers over summaries. Capture exact publication title, authors, institution, date, DOI/URL, relevant sections/pages and the concrete NOUS design decision derived from the source.
- Research current API and library versions before implementation; verify against the actual project dependency graph. Do not invent APIs from model memory.
- Use experiments and reproducible tests to validate claims wherever practical.

## 4. Active and parallel workstreams

The latest branch inventory is in [NOUS_PARALLEL_BRANCH_AUDIT.md](NOUS_PARALLEL_BRANCH_AUDIT.md). At minimum, independently track:

- Build206 capability manager — integrate capability gap analysis into task intake and route resolution.
- Build207/208 research workspace and source intelligence — research storage, retrieval, provenance and encryption migration.
- Build209/214/215 OpenRouter and tool loop — provider-neutral model catalogue, tool-call parsing, safe orchestration and visible provider/model diagnostics.
- Build210/212 backup and credential restore — round-trip integrity, encrypted secrets and recovery safety.
- Build216/217 free-only and integrated security hardening — maintain strict provider cost and authorization policy.
- Build223 Agent Task Center — verified baseline, owner task history and review.
- Build224 durable jobs — active CI repair and scheduler foundation.
- Quality engineering — independent review, CodeQL, lint, dependency integrity, SBOM and release provenance.
- Future tracks — add-on SDK, workflow builder, capability registry, local automation and device-native integrations.

Do not merge or close historical branches/PRs automatically. First compare their bases and heads, inspect patch order, replay on a fresh verified source archive, validate and run CI.

## 5. Non-negotiable security boundary for AI-created add-ons and workflows

AI-generated add-ons, plugins, scripts, workflows, jobs, prompts and agents are **untrusted proposals**. They can never become the owner, impersonate the owner, mint approvals, change the authorization policy, or grant themselves additional permissions.

The host application—not the model, add-on, worker or workflow—must be the reference monitor for every privileged operation. All paths to protected data and actions must pass through the same host-enforced authorization layer.

Required rules:
- Add-ons cannot call owner-approval APIs, access owner authentication state, read signing/Keystore secrets, alter the capability registry, change policy, or grant permissions.
- Add-ons cannot install another add-on silently, change their own trust level, self-sign as trusted, or modify the host authorization layer.
- Default add-on format should be declarative and capability-scoped. Do not execute arbitrary downloaded Kotlin/Dex/native code or unrestricted scripts inside the app process.
- If executable extensions are ever supported, use a separate sandbox/process with no ambient owner credentials, strict IPC contracts, explicit capability handles and resource limits. Treat Android package signing as publisher identity, not proof of benign behavior.
- The host validates every request at execution time. The model's description of a tool, its JSON arguments, an add-on's manifest, or a previous approval is never authorization.
- Capabilities are least-privilege, target-specific, operation-specific and revocable. No wildcard owner capability. No permission inheritance from a parent workflow.
- Any permission expansion requires the actual owner to approve it through a trusted host-owned UI. An add-on can request access but cannot approve its own request.
- Consequential actions require fresh exact-action approval. Bind approval to a canonical digest of action, target, arguments, destination and relevant cost; expire quickly; consume once; invalidate on any change. Never persist or replay approval grants.
- Background workers and scheduled jobs cannot manufacture owner presence. They stop or wait when the required owner session is absent.
- Guest mode remains isolated from owner memory, credentials, integrations and task history.
- Audit logs are host-authored and append-only to add-ons. An add-on cannot rewrite or suppress its own security events.
- A security-policy change requires a separately reviewed host update and owner-controlled installation; never accept policy changes from the agent that is subject to the policy.
- Red-team tests must include malicious self-approval add-ons, nested workflow delegation, tool-description poisoning, indirect prompt injection, approval replay, argument substitution, guest-to-owner access, and permission-escalation attempts.

Detailed threat model: [NOUS_ADDON_SECURITY_MODEL.md](NOUS_ADDON_SECURITY_MODEL.md).

## 6. Current build checkpoint

- Build223 run #594 succeeded on source head `b1618fd375d8eb8cff8b4805959ac00f2bab827a`; 54 suites / 258 tests / zero failures, zero errors, zero skipped. APK SHA-256: `196e47a8fac2170529d7212222f2469ec528d516fc32d9ba7856df80cb5901a9`. APK, source archive and diagnostics are archived in Dropbox.
- Build224 run #595 failed at Kotlin compilation because the job model uses `updatedAt` while implementation references used `updated`. The failure is isolated to the new Build224 source.
- The field references and serialized key were corrected in `ci/build224/AgentJobStore.kt`; the validator now checks the corrected schema.
- GitHub Actions run #596 is the current retry, on branch `feature/build224-durable-agent-jobs`, commit `a31b93872c2a45cccabf2ea9c870809edb3c7427`. Its result must be inspected before calling Build224 successful.
- Run #595 did not produce an APK. Do not publish or archive a Build224 APK until run #596 or a later repair run passes.

## 7. Current next actions

1. Inspect run #596; repair any failure using logs and rerun.
2. Verify APK version, digest, signature, unit-test totals, CodeQL and Lint results. Archive exact APK, patched source and diagnostics to Dropbox.
3. Add the owner-controlled task-history/foreground continuation integration, keeping background wake-up separate from execution.
4. Wire capability gap analysis into task intake on its own branch.
5. Implement safe encryption migration for Research Workspace on its own branch.
6. Continue OpenRouter model catalogue and tool-loop integration on its own branch.
7. Red-team the add-on security model before exposing AI-created extensions to users.
8. Keep the phone acceptance gate distinct from CI: Keystore persistence, owner/guest separation, Activity recreation, process death, add-on isolation and approval replay tests.

## 8. Product principle

**Think big in a small package.** Build the broadest useful assistant possible while keeping it fast, economical, private, modular, transparent and under the owner's control. Capability should grow through safe, inspectable add-ons and workflows—not by weakening the boundary that protects the owner.


## December 4, 2026 — Mobile-agent cross-app security research

New primary-paper research report: [MobiBound and MobileProbe](docs/NOUS_RESEARCH_REPORT_MOBILE_AGENT_EXFILTRATION_AND_TRAJECTORY_TESTING_2026-12-04.md).

Key consequences:
- Read access is not disclosure permission. Sending data to a second app, recipient or service is a distinct action requiring destination-aware authorization.
- Prompt-only constraints and task classifiers are not security boundaries. MobiBound measured residual cross-app exfiltration under every evaluated external defense.
- Security testing must verify whether data reached a receiving app independently of task completion.
- Environmental injection tests must be trajectory-aware: if a malicious surface was not encountered, classify the run as unexposed rather than resistant.
- Extend Build227 with typed provenance references, transformation-aware lineage, host-owned approval UI, destination-aware disclosure gates and cross-app outcome-oracle tests.
- Keep unknown provenance fail-closed for external destinations. Test clipboard, share sheets, URI grants, accessibility, notifications, OCR and semantic reconstruction as separate pathways.
- Context7 is now part of the persistent research protocol for version-sensitive library/API work; WorkManager scheduling delays define earliest eligibility, not exact execution time.

The report distinguishes arXiv evidence, Scite metadata-only coverage, secondary discovery results and NOUS-specific hypotheses. Do not claim complete defense until relevant adversarial tests pass.


## Mandatory GitHub repair handoff — December 6, 2026
1. Read docs/NOUS_GITHUB_SOURCE_OF_TRUTH_REPAIR_2026-12-06.md and docs/NOUS_BRANCH_INVENTORY_2026-12-06.md before touching GitHub integration.
2. Main's legacy ZIP build is disabled by removing push triggers in proposed PR #6 workflow. It retains pull_request validation and manual workflow_dispatch. Do not reintroduce push-on-docs/CI triggers.
3. Build178 is preserved on archive/build178-snapshot-2026-12-06. Do not delete that branch.
4. PR #6 removes root Build178 ZIP from migration branch and commits the recovered Build276 AetherAI source as normal files. Workflow requires AetherAI and runs Full/Lite tests, lint and APK assembly directly.
5. Wait for latest PR #6 CI and review. Do not merge without owner approval. After approval, verify main direct-source build and only then call migration complete.
6. ci/patch_compose_refactor.py was not found in inspected main, PR #6, or Build277 trees. Build276 run #1071 assembled successfully; do not create speculative patches.
7. Continue Build277 UI/router/security and port useful Build278 changes only after canonical-source verification. Keep all CI/build claims tied to exact commit/run/artifact evidence.
