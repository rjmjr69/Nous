# NOUS — Engineering Change Log

This is the permanent, append-only record of meaningful project changes. Keep detailed implementation notes here or link to the relevant build/PR/commit.

## Required entry format

Every meaningful change must record:

- **Timestamp:** ISO 8601 with timezone (also record UTC when practical).
- **Changed by:** Human owner, AI assistant/agent, or named contributor. Never attribute an AI-generated change to the owner.
- **Requested/approved by:** Record the owner when the work was owner-directed; distinguish request/approval from implementation.
- **Area:** App, routing, security, backup, UI, docs, build/CI, integration, etc.
- **What changed:** Concise factual description.
- **Why:** User need, defect, security issue, maintenance reason, or roadmap objective.
- **Files/components:** Main affected paths or components.
- **Verification:** Tests, build/run link, APK details, device validation, or explicitly “not yet verified”.
- **Status:** Implemented, tested, device-verified, pending, reverted, or superseded.
- **Related references:** Commit, PR, issue, workflow, build history, roadmap, conversation archive.

## Attribution rules

1. **Changed by** identifies who actually made the change (for example, “ChatGPT AI coding assistant” or a GitHub contributor identity), not who requested it.
2. **Requested/approved by** identifies the person who directed or authorized it.
3. If the actor cannot be verified, say “Unknown — attribution not verified”; do not guess.
4. For automated changes, identify the workflow/bot and the human or agent who initiated it when known.
5. Preserve original entries. Corrections are new entries that link to the corrected entry; do not silently rewrite history.

## Timestamp rules

- Use ISO 8601, including an explicit timezone offset; prefer an IANA timezone label alongside it.
- Record both local time and UTC where available.
- Use the actual time the change was made/committed, not the time it was later documented.
- For historical changes whose exact time is unavailable, use the known date and mark time as “not recorded”.
- Git commit timestamps and workflow timestamps are authoritative for repository/build events; conversation timestamps are evidence for requests and decisions.

## Entry template

```markdown
### YYYY-MM-DD — Short change title
- **Timestamp:** YYYY-MM-DDTHH:MM:SS±HH:MM (IANA zone); UTC: YYYY-MM-DDTHH:MM:SSZ
- **Changed by:** Name/role
- **Requested/approved by:** Name/role or “not applicable”
- **Area:**
- **What changed:**
- **Why:**
- **Files/components:**
- **Verification:**
- **Status:**
- **References:**
```

---

## Initial governance entry

### 2026-12-02 — Establish timestamped change attribution and conversation knowledge archive
- **Timestamp:** 2026-12-02T04:11:38-05:00 (America/New_York); UTC: 2026-12-02T09:11:38Z
- **Changed by:** ChatGPT AI project assistant (documentation contributor)
- **Requested/approved by:** NOUS project owner; explicitly requested timestamped changes, reasons, authorship, and consolidation of prior project conversations.
- **Area:** Project governance, documentation, continuity.
- **What changed:** Establishes this append-only engineering change log and its required metadata/attribution rules. A companion conversation archive is being introduced to consolidate accessible NOUS discussions, ideas, decisions, constraints, experiments, and unresolved work.
- **Why:** Prevent loss of important project decisions across separate ChatGPT chats; make every meaningful change traceable and explain why it happened and who made it.
- **Files/components:** docs/NOUS_CHANGELOG.md; docs/NOUS_CONVERSATION_ARCHIVE.md; documentation index and master handoff.
- **Verification:** Repository file creation/update and commit SHA to be recorded after GitHub confirms the writes. This entry is not considered committed until verified.
- **Status:** Documentation change in progress at time of entry; repository commit confirmation pending.
- **References:** docs/NOUS_START_HERE.md; docs/NOUS_MASTER_HANDOFF.md; docs/NOUS_UNIVERSAL_ASSISTANT_ROADMAP.md.

### 2026-12-02 — Verify publication of archive and governance documents
- **Timestamp:** 2026-12-02T04:11:38-05:00 (America/New_York); UTC: 2026-12-02T09:11:38Z (documentation verification recorded in this session; individual GitHub commit timestamps remain authoritative).
- **Changed by:** ChatGPT AI project assistant (documentation contributor).
- **Requested/approved by:** NOUS project owner.
- **Area:** Documentation, project continuity, governance.
- **What changed:** Published the consolidated conversation archive and change log, linked both from the documentation index, and added mandatory documentation/continuity rules to the master handoff on both development branches.
- **Why:** Make historical project knowledge discoverable across future chats and make changes traceable by time, reason, author, requester, and verification.
- **Files/components:** docs/NOUS_CHANGELOG.md; docs/NOUS_CONVERSATION_ARCHIVE.md; docs/NOUS_START_HERE.md; docs/NOUS_MASTER_HANDOFF.md.
- **Verification:** GitHub create/update operations returned successful commit SHAs on both branches. Final content verification is being checked separately; no APK or app source code was changed by this documentation task.
- **Status:** GitHub writes acknowledged; final read-back verification pending.
- **References:** Primary branch archive commit 0b663b994b7f86368b17b7ad9db690a49ddbc0c6; change log commit d205ae49f9c5c198eaa0d7489f4afff8dc03d95a; index commit 67ec251bcf495b33ee8463c4140a1b8ea27e8a24; handoff commit 68c92790a9053fcfb9e5612272416aff4e225b0b. Feature branch archive commit d10312d9ae23e2affb0333402fb14f1d5c23d140; change log commit 2e76d5fe30ad18437c7114faf6c154aecd593bfb; index commit c483913e501db4fea42c54cc2e743b65e92d6008; handoff commit c8580bf596cf4e06027ab5592b8a70f5f513d798.

### 2026-12-02 — Read-back verification completed
- **Timestamp:** 2026-12-02T04:12:41-05:00 (America/New_York); UTC: 2026-12-02T09:12:41Z.
- **Changed by:** ChatGPT AI project assistant (documentation contributor).
- **Requested/approved by:** NOUS project owner.
- **Area:** Documentation verification.
- **What changed:** Read back all four governance and continuity documents on both development branches.
- **Why:** Confirm actual persisted content rather than relying only on write acknowledgements.
- **Files/components:** docs/NOUS_START_HERE.md; docs/NOUS_MASTER_HANDOFF.md; docs/NOUS_CHANGELOG.md; docs/NOUS_CONVERSATION_ARCHIVE.md.
- **Verification:** All four files fetched successfully from both `chatgpt-write-access-test` and `feature/guest-agent-foundation`; expected sections were present and content hashes matched across branches. No app source or APK was changed.
- **Status:** Read-back verification complete. The archive is a digest of accessible project history, not a verbatim export of every historical ChatGPT message.
- **References:** docs/NOUS_START_HERE.md.

### 2026-12-02 — Enrich conversation archive with earlier Aether AI history
- **Timestamp:** 2026-12-02T04:17:18-05:00 (America/New_York); UTC: 2026-12-02T09:17:18Z.
- **Changed by:** ChatGPT AI project assistant (documentation contributor).
- **Requested/approved by:** NOUS project owner; requested consolidation of prior project conversations and preservation of ideas.
- **Area:** Product history, requirements, roadmap continuity.
- **What changed:** Added recovered Aether AI 1.5.0 persistence/migration requirements, Aether AI 2.0/3.0 feature proposals, original project goals, attachment-size history, and checkpoint ZIP delivery request to the consolidated conversation archive. Clearly distinguished owner requirements from assistant proposals.
- **Why:** Preserve earlier requirements and ideas that were missing from the first archive draft, especially the requirement not to regress 1.4.0 behavior and the earlier Room database migration plan.
- **Files/components:** docs/NOUS_CONVERSATION_ARCHIVE.md; docs/NOUS_CHANGELOG.md.
- **Verification:** GitHub read-back verification pending after writes. Content was based on accessible prior-conversation summaries; it is not a verbatim export.
- **Status:** Documentation update in progress.
- **References:** Prior Aether AI project discussions dated 2026-11-26; docs/NOUS_UNIVERSAL_ASSISTANT_ROADMAP.md.

### 2026-12-02 — Establish continuous development and build reporting protocol
- **Timestamp:** 2026-12-02T04:18:24-05:00 (America/New_York); UTC: 2026-12-02T09:18:24Z.
- **Changed by:** ChatGPT AI project assistant (documentation contributor).
- **Requested/approved by:** NOUS project owner; explicitly instructed continuous progress, per-build status updates, and no waiting between routine steps unless owner intervention is genuinely required.
- **Area:** Development workflow, owner communications, project continuity.
- **What changed:** Added mandatory continuous-development behavior, build progress reporting stages, failure recovery expectations, and clear stop conditions to the master handoff.
- **Why:** Avoid unnecessary idle time and repeated approval requests while preserving owner control over paid use, credentials, permissions, device-only tasks, consequential actions, and major product decisions.
- **Files/components:** docs/NOUS_MASTER_HANDOFF.md; docs/NOUS_CHANGELOG.md.
- **Verification:** GitHub writes and read-back verification pending.
- **Status:** Documentation update in progress.
- **References:** docs/NOUS_START_HERE.md; docs/NOUS_UNIVERSAL_ASSISTANT_ROADMAP.md.

### 2026-12-02 — Verify corrected Build200 APK and test suite
- **Timestamp:** 2026-12-02T04:19:55-05:00 (America/New_York); UTC: 2026-12-02T09:19:55Z.
- **Changed by:** ChatGPT AI project assistant (build verification and documentation contributor).
- **Requested/approved by:** NOUS project owner; continuous development and per-build reporting explicitly requested.
- **Area:** Build/CI, owner security, APK verification.
- **What changed:** Verified corrected Build200 Run #392, downloaded and inspected its APK, parsed 30 JUnit XML reports, checked packaged source version and owner security code, and extracted the APK v2 signing certificate fingerprint.
- **Why:** Establish reliable Build200 status and ensure the APK contains owner security while preserving known signing continuity.
- **Files/components:** docs/NOUS_BUILD_HISTORY.md; docs/NOUS_CHANGELOG.md; workflow .github/workflows/build.yml; generated NOUS 1.10.154 Build200 APK.
- **Verification:** Workflow SUCCESS; 114 tests passed, 0 failures/errors/skips; APK 45,799,498 bytes; SHA-256 `466763240312de46cd6a2ed6b2b4c7fa33749e9bafcb3706fa98272e0c121057`; certificate fingerprint `2583B6C750F65D4FF7EEDEA07C0393CDB7864EBF17623C26DDE8424E9C113A33`; source version 1.10.154 / 200 and owner security source confirmed.
- **Status:** Build and artifact verification complete; device acceptance pending.
- **References:** https://github.com/rjmjr69/Nous/actions/runs/46849274473; artifact ID 15587229468; docs/NOUS_BUILD_HISTORY.md.

### 2026-12-02 — Verify Build201 guest-session foundation APK
- **Timestamp:** 2026-12-02T04:20:42-05:00 (America/New_York); UTC: 2026-12-02T09:20:42Z.
- **Changed by:** ChatGPT AI project assistant (build verification and documentation contributor).
- **Requested/approved by:** NOUS project owner; continuous development and per-build reporting explicitly requested.
- **Area:** Build/CI, owner security, guest-session foundation.
- **What changed:** Verified Build201 Run #393, downloaded and inspected the APK, parsed all JUnit XML reports, checked packaged source/version and owner/guest source files, and extracted the APK v2 signing certificate fingerprint.
- **Why:** Confirm the guest-session foundation builds and tests cleanly while owner-only security is retained in the actual APK.
- **Files/components:** docs/NOUS_BUILD_HISTORY.md; docs/NOUS_CHANGELOG.md; workflow .github/workflows/build.yml; generated NOUS 1.10.155 Build201 APK.
- **Verification:** Workflow SUCCESS; 31 suites / 118 tests passed, 0 failures/errors/skips; APK 45,799,498 bytes; SHA-256 `ce58b1398050ae7acb7a31c32427d789508111c5e68f0282447f8087b1317e68`; certificate fingerprint `2583B6C750F65D4FF7EEDEA07C0393CDB7864EBF17623C26DDE8424E9C113A33`; source version 1.10.155 / 201 and OwnerAccessController + GuestSessionManager confirmed.
- **Status:** Build and artifact verification complete; full guest-session integration and device acceptance remain pending.
- **References:** https://github.com/rjmjr69/Nous/actions/runs/46849279241; artifact ID 15587258835; docs/NOUS_BUILD_HISTORY.md.
### 2026-12-02 — Add NOUS performance and APK-size engineering strategy
- **Timestamp:** 2026-12-02T04:33:32-05:00 (America/New_York); UTC: 2026-12-02T09:33:32Z.
- **Changed by:** ChatGPT AI project assistant (research and documentation contributor).
- **Requested/approved by:** NOUS project owner; requested deep research into compression, modular delivery, and ways to grow functionality without growing the base app unnecessarily.
- **Area:** Architecture, performance, APK size, modular delivery.
- **What changed:** Added measured Build201 APK baseline, LiteRT-LM native library analysis, WebP asset experiment, current R8 configuration findings, modular delivery trade-offs, CI size-report plan, and staged optimization roadmap.
- **Why:** Replace guesswork with measured evidence and prioritize the largest optional components before making architectural changes.
- **Files/components:** docs/NOUS_PERFORMANCE_AND_SIZE_STRATEGY.md; docs/NOUS_CHANGELOG.md; docs/NOUS_CONVERSATION_ARCHIVE.md; ci/apk_size_report.py; ci/patch_build202.py.gz.b64; .github/workflows/build.yml.
- **Verification:** Build201 APK inspected with Python ZIP analysis; LiteRT-LM native library measured at 21.64 MiB; DEX stored size 20.15 MiB; WebP conversion tested at quality 90; local Build202 patch applied to fresh Build201 source and structural assertions passed; 12 standalone Kotlin assertions passed for owner gate and guest-session manager. Full Android Gradle compile/test requires CI because local environment could not download Gradle 9.3.1.
- **Status:** Research and local prototype checks complete; Build202 CI verification pending.
- **References:** Android Developers R8, modularization, App Bundle, Play Feature Delivery, Baseline Profiles, Macrobenchmark and Now in Android documentation listed in NOUS_PERFORMANCE_AND_SIZE_STRATEGY.md.

### 2026-12-02 — Add Google AI Edge Gallery prior-art review
- **Timestamp:** 2026-12-02T04:38:19-05:00 (America/New_York); UTC: 2026-12-02T09:38:19Z.
- **Changed by:** ChatGPT AI project assistant (research contributor).
- **Requested/approved by:** NOUS project owner; requested deep research into existing projects and reusable implementations.
- **Area:** Local AI, model management, download lifecycle, benchmarking.
- **What changed:** Added an implementation-focused review of Google's open-source AI Edge Gallery: downloader abstraction, resumable partial downloads, storage preflight including unzip space, import/delete/cancel handling, and model initialization/TTFT/prefill/decode benchmarks.
- **Why:** Reuse mature patterns instead of inventing NOUS-specific equivalents without learning from existing Android AI applications.
- **Files/components:** docs/NOUS_PERFORMANCE_AND_SIZE_STRATEGY.md; docs/NOUS_CHANGELOG.md; docs/NOUS_CONVERSATION_ARCHIVE.md.
- **Verification:** Inspected official Google AI Edge Gallery Android source paths and official LiteRT-LM Android documentation. No Gallery runtime dependency was added.
- **Status:** Research captured; selected patterns are future NOUS implementation candidates.
- **References:** https://github.com/google-ai-edge/gallery; https://developers.google.com/edge/litert-lm/android.

### 2026-12-02 — Add AI Edge Gallery agent execution and consent prior-art review
- **Timestamp:** 2026-12-02T04:38:19-05:00 (America/New_York); UTC: 2026-12-02T09:38:19Z.
- **Changed by:** ChatGPT AI project assistant (research contributor).
- **Requested/approved by:** NOUS project owner; requested deep research into existing projects and reusable agent implementations.
- **Area:** Agent execution, tool dispatch, sensitive-data consent, approval safety.
- **What changed:** Added a source-level review of Gallery's runtime executor, tool dispatcher, execution context, action channel and conversation-scoped SensitiveDataGuard. Recorded the important limitation that Gallery's default executor has no provider-neutral outer agent loop.
- **Why:** Use proven concurrency and consent patterns while designing NOUS's stronger owner-controlled, provider-neutral agent runtime.
- **Files/components:** docs/NOUS_PERFORMANCE_AND_SIZE_STRATEGY.md; docs/NOUS_CHANGELOG.md; docs/NOUS_CONVERSATION_ARCHIVE.md.
- **Verification:** Inspected official Google AI Edge Gallery source files; no third-party agent runtime was added to NOUS.
- **Status:** Research captured; patterns are future implementation candidates.
- **References:** Google AI Edge Gallery source paths listed in NOUS_PERFORMANCE_AND_SIZE_STRATEGY.md.
### 2026-12-02 — Prepare trusted agent execution engine design
- **Timestamp:** 2026-12-02T04:46:16-05:00 (America/New_York); UTC: 2026-12-02T09:46:16Z.
- **Changed by:** ChatGPT AI project assistant (architecture research contributor).
- **Requested/approved by:** NOUS project owner; requested deep research into features and reusable designs, with continuous progression.
- **Area:** Agent planning, tool execution, approval security, recovery and verification.
- **What changed:** Added a provider-neutral agent execution design covering typed tool schemas, scoped one-time approval grants, execution state machine, bounded planner/loop, task checkpoints, idempotency, cancellation, recovery, verification and deterministic tests.
- **Why:** Build a genuinely useful assistant without allowing model output to authorize actions or falsely report external success. The design also identifies the current AgentToolRegistry Boolean approval parameter as insufficient for real external actions.
- **Files/components:** docs/NOUS_AGENT_EXECUTION_DESIGN.md; docs/NOUS_CHANGELOG.md; docs/NOUS_START_HERE.md; docs/NOUS_CONVERSATION_ARCHIVE.md.
- **Verification:** Cross-checked current AgentToolRegistry and GuestSessionManager source; reviewed Google AI Edge Gallery executor, tool dispatcher, action channel and SensitiveDataGuard. Design is documentation only; no agent execution feature is claimed complete.
- **Status:** Design ready for implementation after Build202 guest integration is verified.
- **References:** Google AI Edge Gallery source; NOUS_PERFORMANCE_AND_SIZE_STRATEGY.md.
### 2026-12-02 — Add recovered original Aether AI 1.2.0 requirements to archive
- **Timestamp:** 2026-12-02T04:47:54-05:00 (America/New_York); UTC: 2026-12-02T09:47:54Z.
- **Changed by:** ChatGPT AI project assistant (conversation-history archivist).
- **Requested/approved by:** NOUS project owner; requested consolidation of earlier project conversations and preservation of all useful ideas.
- **Area:** Product history, media requirements, project provenance.
- **What changed:** Added recovered original project launch details, Aether AI 1.2.0 image-understanding/voice-dictation history, and the explicit 5 MB to 12 MB per-image upload requirement.
- **Why:** Preserve an earlier owner constraint and distinguish historical feature claims from actually compiled and tested implementations.
- **Files/components:** docs/NOUS_CONVERSATION_ARCHIVE.md; docs/NOUS_CHANGELOG.md.
- **Verification:** Retrieved from prior-conversation context search; timestamps and owner instruction preserved. Historical build claims are explicitly marked unverified.
- **Status:** Archived on both development branches.

### 2026-12-02 — Verify Build202 guest integration and APK
- **Timestamp:** 2026-12-02T04:49:44-05:00 (America/New_York); UTC: 2026-12-02T09:49:44Z.
- **Changed by:** ChatGPT AI project assistant (implementation, CI verification and documentation contributor).
- **Requested/approved by:** NOUS project owner; requested continuous development, research and per-build reporting without waiting for routine approvals.
- **Area:** Guest sessions, owner data isolation, agent dispatcher security, backup integrity, CI.
- **What changed:** Verified Build202 Run #403, downloaded and inspected the APK, parsed all JUnit XML reports, checked source/version, verified APK SHA-256 and extracted the v2 signing certificate fingerprint. Confirmed the owner backup auto-mirror guard and required guest policy in the agent registry.
- **Why:** Complete the guest-session integration safely and prove the feature is present in the actual packaged source/APK, not merely in patch scripts.
- **Files/components:** MainActivity.kt; GuestSessionManager.kt; OwnerDataAccessGate.kt; ConversationStore.kt; AgentToolRegistry.kt; associated unit tests; docs/NOUS_BUILD_HISTORY.md; docs/NOUS_CHANGELOG.md; docs/NOUS_UNIVERSAL_ASSISTANT_ROADMAP.md; docs/NOUS_MASTER_HANDOFF.md.
- **Verification:** Workflow SUCCESS; 32 suites / 124 tests passed, 0 failures/errors/skips; APK 45,815,882 bytes; SHA-256 `b1f2246420f9ae6ba4f7a15fe4b1236dc4745b8ce36829564a1f12a6ed5e9c8d`; certificate SHA-256 `2583B6C750F65D4FF7EEDEA07C0393CDB7864EBF17623C26DDE8424E9C113A33`; source version 1.10.156 / 202 confirmed.
- **Status:** Build and artifact verification complete; device acceptance pending.
- **References:** https://github.com/rjmjr69/Nous/actions/runs/46854186886; artifact ID 15589653865; docs/NOUS_AGENT_EXECUTION_DESIGN.md.

### 2026-12-02 — Verify Build200 stability rerun and APK size report
- **Timestamp:** 2026-12-02T04:49:44-05:00 (America/New_York); UTC: 2026-12-02T09:49:44Z.
- **Changed by:** ChatGPT AI project assistant (CI verification and documentation contributor).
- **Requested/approved by:** NOUS project owner; requested per-build reporting and ongoing project progression.
- **Area:** Build/CI, APK size observability.
- **What changed:** Verified Build200 Run #399, parsed 30 JUnit reports (114 tests, zero failures/errors/skips), downloaded diagnostics and confirmed the new APK size report reproduced the Build200 APK size/hash from Run #392.
- **Why:** Ensure size regression monitoring works on the stable branch, not only the feature branch.
- **Files/components:** docs/NOUS_BUILD_HISTORY.md; docs/NOUS_CHANGELOG.md; ci/apk_size_report.py; .github/workflows/build.yml.
- **Verification:** Run #399 SUCCESS; APK 45,799,498 bytes; SHA-256 `466763240312de46cd6a2ed6b2b4c7fa33749e9bafcb3706fa98272e0c121057`; diagnostics report verified.
- **Status:** Complete.
- **References:** https://github.com/rjmjr69/Nous/actions/runs/46853437762; diagnostics artifact ID 15590151773; APK artifact ID 15589727610.

### 2026-12-02 — Verify Build203 scoped approval and task-state foundation
- **Timestamp:** 2026-12-02T04:59:55-05:00 (America/New_York); UTC: 2026-12-02T09:59:55Z.
- **Changed by:** ChatGPT AI project assistant (implementation, CI verification and documentation contributor).
- **Requested/approved by:** NOUS project owner; requested continuous development, research and per-build updates.
- **Area:** Agent authorization, tool dispatch, task lifecycle, CI and APK observability.
- **What changed:** Verified Build203 Run #405, downloaded and inspected APK/source/diagnostics, parsed all JUnit XML reports, verified source version and removed Boolean approval path from AgentToolRegistry, and extracted APK v2 certificate fingerprint.
- **Why:** Replace a weak Boolean approval prototype with exact-action, single-use owner-session grants and create an app-owned task lifecycle foundation before real external tools are implemented.
- **Files/components:** AgentApprovalGrantManager.kt; AgentTaskStateMachine.kt; AgentToolRegistry.kt; AgentApprovalGrantManagerTest.kt; AgentTaskStateMachineTest.kt; AgentToolRegistryTest.kt; app/build.gradle.kts; docs/NOUS_BUILD_HISTORY.md; docs/NOUS_CHANGELOG.md; docs/NOUS_AGENT_EXECUTION_DESIGN.md.
- **Verification:** Workflow SUCCESS; 34 suites / 137 tests passed, 0 failures/errors/skips; APK 45,832,266 bytes; SHA-256 `75a89448d0a8f9bc0cd8604c5b5d33418e4d58652550d7e927dc266ab258ec87`; certificate SHA-256 `2583B6C750F65D4FF7EEDEA07C0393CDB7864EBF17623C26DDE8424E9C113A33`; packaged source version 1.10.157 / 203 confirmed.
- **Status:** Build and artifact verification complete; approval UI, planner/executor, production registry wiring and device acceptance remain pending.
- **References:** https://github.com/rjmjr69/Nous/actions/runs/46856047385; artifact ID 15590799487; docs/NOUS_AGENT_EXECUTION_DESIGN.md.


### 2026-12-02 — Make NOUS app locking optional and screen-lock-only
- **Timestamp:** 2026-12-02 (exact commit time is authoritative; local timezone/time not recorded here).
- **Changed by:** ChatGPT AI coding assistant.
- **Requested/approved by:** NOUS project owner; requested correction after Android backup restore file selection caused NOUS to lock and lose the selected file.
- **Area:** Security, lifecycle, settings, backup/restore usability, tests, build/CI.
- **What changed:** Added an optional persisted App Lock setting. Existing PIN-configured installs retain the prior secure default; new installs are not forced to enable the optional lock. Automatic owner locking now listens for Android screen-off plus Keyguard state rather than Activity ON_STOP. Ordinary screen transitions, Android document pickers, permission dialogs, and app switching no longer lock the owner session. Guest sessions continue to expire on background/screen-off. The settings UI explains the behavior and lets the owner enable/disable it.
- **Why:** Activity ON_STOP fires when Android launches the system document picker, so the previous lifecycle rule incorrectly locked NOUS during backup restore and similar normal workflows.
- **Files/components:** ci/patch_build205.py.gz.b64; .github/workflows/build.yml; generated app/src/main/java/com/aetherai/app/MainActivity.kt; generated app/src/main/java/com/aetherai/app/data/OwnerAppLockPolicy.kt; generated app/src/test/java/com/aetherai/app/data/OwnerAppLockPolicyTest.kt.
- **Verification:** Patch script syntax-checked and applied successfully to a Build204 MainActivity source snapshot; idempotence checked. GitHub Actions build/test verification pending. Real-device file-picker/restore and screen-lock tests pending.
- **Status:** Source patch committed to feature branch; CI/device verification pending.
- **References:** Build205 patch commit 3edd82bdb765093c9f653d0c7acfdf505fcd8f1c; workflow integration commit 18a384c03619330e5e49c8b9135aff84e7158fe1; follow-up lock/guest correction commit 79d27b262377e8e6d2b5d5a06448d60dcec44f33.



### 2026-12-02 — Define capability discovery and controlled self-development

- **Timestamp:** 2026-12-02 (exact time not recorded).
- **Changed by:** ChatGPT AI project assistant (design/documentation contributor).
- **Requested/approved by:** NOUS project owner; explicitly requested proactive research and development when NOUS encounters a missing add-on or coding limitation.
- **Area:** Product architecture, agent autonomy, capability management, security, roadmap.
- **What changed:** Added docs/NOUS_CAPABILITY_ENGINEERING_DESIGN.md. Defined capability-gap classification, evidence-backed legitimate route discovery, bounded autonomous research/prototyping, isolated code generation/build/test, supply-chain checks, exact owner-approval boundaries, controlled promotion/rollback, and resumption/verification of the original task. Updated roadmap, master handoff, build history and conversation archive.
- **Why:** The owner wants NOUS to find ways to accomplish tasks and develop missing capabilities instead of frequently stopping at “can't do that,” while retaining owner control, free-first behavior, security and honest verification.
- **Files/components:** docs/NOUS_CAPABILITY_ENGINEERING_DESIGN.md; docs/NOUS_UNIVERSAL_ASSISTANT_ROADMAP.md; docs/NOUS_MASTER_HANDOFF.md; docs/NOUS_BUILD_HISTORY.md; docs/NOUS_CONVERSATION_ARCHIVE.md.
- **Verification:** Documentation review only. No application code, APK, build or automated tests are claimed.
- **Status:** Design and roadmap recorded; implementation pending Build205 verification.
- **References:** Feature branch feature/guest-agent-foundation; design commit 19d81206aefe2b65ac4615fc28a125e40493cb8e.
