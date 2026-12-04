# NOUS DEVELOPMENT HANDOFF — 2026-12-04 (UTC)

**Purpose:** Transfer the active NOUS development context to the next ChatGPT conversation without overlapping writers, losing branch state or misreporting CI.

## 1. Project mission and operating rules

NOUS is intended to become a universal personal assistant: familiar conversational UX plus reliable task execution, modular integrations/add-ons, persistent research knowledge, capability discovery, proactive automation and owner-controlled security.

Non-negotiable constraints:
- Free-first and local-first; minimize storage, bandwidth, battery and API costs.
- No paid API usage or paid fallback without explicit owner authorization.
- Model/add-on suggestions never equal permission. Only the host app can authorize protected operations.
- AI-generated add-ons cannot impersonate the owner, approve themselves, access owner credentials/Keystore keys, mutate policy or audit records, or escape the host authorization reference monitor.
- Preserve one active writer per branch. Do not edit another chat's active branch; inspect and coordinate first.
- Do not merge independent branches merely because their CI passed. Verify patch order, source base, tests, security and integration.
- Never claim CI, artifacts, Dropbox uploads, device acceptance or release status without direct verification.
- User primarily works from Android phone. Keep instructions phone-friendly and avoid asking the owner to do tasks that can be safely completed through available tools.
- Read `docs/NOUS_RESEARCH_STANDARDS.md` before any research or code work. Research deeply across original papers, university/research labs, official platform docs, source code, standards, industry material and forums; inspect sources, contradictions, provenance and limitations.

## 2. Latest verified reference builds

### Build229 — Trusted Intent and Observation Boundary
- Branch: `feature/build229-intent-observation-boundary`.
- Version: 1.10.183 / code 229.
- Tested source: `4be88ec80b7252f6d22fdc74451a468852c90ae3`.
- [Run #653](https://github.com/rjmjr69/Nous/actions/runs/47269269886) — SUCCESS.
- APK: 46,110,710 bytes; SHA-256 `867b1cc1b077b4e32902371411d8db8d75e2e1303871a3142d79a8ba53792171`.
- Artifacts: APK 15810718164; diagnostics/JUnit 15810552033; patched source 15810437118; source archive 15810351404.
- Compile, unit-test task, CodeQL, Android Lint and uploads passed. Physical phone acceptance remains pending. Debug APK only.
- Scope: host-bound original user intent, host-generated task ID, goal-drift prevention before tool execution, metadata-only observation lineage, untrusted-source propagation and static no-shell/process guard.
- Limitation: not a universal app-to-app permission broker; Build229 is a Build227-based fork and does not include Build228's encrypted workspace.

### Build230 — Permission Necessity
- Branch: `feature/build230-permission-necessity`.
- [Run #660](https://github.com/rjmjr69/Nous/actions/runs/47271208697) — SUCCESS.
- 285 tests passed; zero failures, errors or skips.
- Separate from Build230 adaptive GUI design and other Build230 experimental branches. Do not conflate them.

### Build228 — Encrypted Research Workspace
- [Run #623](https://github.com/rjmjr69/Nous/actions/runs/47265440759) passed full CI.
- Device-bound Tink AEAD encryption through Android Keystore; plaintext migration and fail-closed corrupt data handling.
- Real-device migration/restart/Keystore invalidation tests remain pending.
- Build228 APK, diagnostics and source archive were verified in Dropbox.
- Portable export/import is a separate recovery feature; see active Build231 and research Build233.

### Build227 — Action Provenance
- [Run #613](https://github.com/rjmjr69/Nous/actions/runs/47264298421) passed full CI.
- APK SHA-256: `b224f30315f1397443972ea538def0e583b2d3390876b1bae578b1f536a644cb`.
- Phone acceptance pending.

## 3. Active parallel branches — current inventory

### Build226 — OpenRouter endpoint routing
- Branch: `feature/build226-openrouter-endpoint-routing`.
- Latest [run #677](https://github.com/rjmjr69/Nous/actions/runs/47272899688) is IN PROGRESS.
- Earlier run #666 compiled but two `RouterAndExportTest` cases failed because the test fixtures omitted `openRouterAllowedProviders`. The Build226 policy correctly rejects OpenRouter in Free Only when no verified endpoint allowlist exists. The fixtures should include a synthetic verified provider list while the separate policy test continues asserting that an empty allowlist is rejected. Do not weaken Free Only.
- Earlier duplicate `allModels` overload was addressed by follow-up commits. Wait for #677 and inspect current branch tip before further edits.
- Do not modify this branch while its owner is active.

### Build230 — Adaptive/Expressive Interface Design
- Branch: `feature/build230-adaptive-expressive-interface-design`.
- Research/design branch; no production UI changes authorized by this chat.
- Our editable Figma study complements this work; coordinate rather than overwrite.

### Build231 — Encrypted Workspace Backup Portability
- Branch: `feature/build231-encrypted-workspace-backup-portability`.
- Latest [run #694](https://github.com/rjmjr69/Nous/actions/runs/47273332062) is IN PROGRESS.
- Previous run #667 compiled but 13/290 tests failed because Robolectric's `MavenArtifactFetcher` received HTTP 429 downloading `android-all-instrumented` from Maven Central. This is an external test-runtime download issue, not evidence that the workspace code failed.
- Another chat has follow-up commits/runs to address this; do not modify.
- This is the authoritative portable-workspace implementation. It has stronger fail-closed export status checks, destination-key verification and owner-visible restore reporting than our experimental branch.

### Build233 — Portable Research Workspace Backup research
- Branch: `feature/build233-portable-research-workspace-backup`.
- Research/design track. Read `docs/NOUS_BUILD233_PORTABLE_BACKUP_DESIGN.md` and `docs/NOUS_BUILD233_PORTABLE_BACKUP_RESEARCH.md` before any further backup changes.
- It examines passphrase-encrypted backup envelope, PBKDF2/AES-GCM, AAD, versioning, integrity and restore validation.

### Build234 — Capability Explorer
- Branch: `feature/build234-capability-explorer`.
- Another chat is actively working on the user-facing Capability Explorer. Latest [run #691](https://github.com/rjmjr69/Nous/actions/runs/47273201159) failed; do not edit their branch. This is complementary to Build235 task-planning logic.

### Build235 — Capability-Aware Task Planning (this chat's active engineering)
- Branch: `feature/build235-capability-aware-task-intake`.
- Target: NOUS 1.10.189 / versionCode 235.
- Baseline: verified Build229 source commit `4be88ec80b7252f6d22fdc74451a468852c90ae3`.
- Latest [run #686](https://github.com/rjmjr69/Nous/actions/runs/47273096163) is IN PROGRESS.
- Build227 provenance patch/validator passed; Build229 trusted-intent patch/validator passed; Build235 capability patcher/validator passed. Robolectric cache step passed. Android build and unit tests are running; CodeQL, Android Lint and artifacts pending.
- Integrates Build206 capability-gap model with Build229 trusted task planning. Host registry derives capability state from actual availability and handler registration; task-plan validator reports specific missing connection/permission/implementation, blocked route or paid-use explanation.
- Paid-use resolution consults the host-owned authorization callback; default deny. Capability tags are not permissions. No permission grant, module installation or Capability Explorer UI is added.
- Build235 also changes Robolectric's supported `robolectric.dependency.repo.url` from Maven Apache to the public Google Cloud Storage Maven Central mirror and caches `~/.m2/repository/org/robolectric/android-all-instrumented`, responding to HTTP 429s seen in Build231. The mirror is not an officially supported Google product. References: https://robolectric.org/configuring/ and https://storage-download.googleapis.com/maven-central/index.html.

## 4. Experimental/abandoned branches created in this chat

- `feature/build230-workspace-export-import`: experimental portable workspace codec. [Run #664](https://github.com/rjmjr69/Nous/actions/runs/47271609688) passed CI, but this branch is explicitly superseded by the more complete Build231 implementation. Do not merge or treat its APK as authoritative.
- `feature/build231-capability-aware-task-intake`: early duplicate capability branch, never added to CI; version collision with the active Build231 portability branch.
- `feature/build234-capability-aware-task-intake`: early capability attempt; version collision with the separate Build234 Capability Explorer branch. Run #668/#669 failed before Kotlin compilation (patcher quoting/missing test asset); superseded by Build235.
- These branches remain isolated for traceability; don't continue them.

## 5. Adaptive minimalist GUI — owner direction and mockups

Owner's idea:
- Sleek, minimalist interface, familiar ChatGPT-like chat as stable center.
- Contextual shortcuts/icons appear naturally when relevant, as if they emerge from the interface.
- NOUS learns useful habits and can suggest or later apply reversible layout/shortcut/theme preferences.
- Curated colors and icon shape choices can match owner-selected mood or intent.
- A small expressive NOUS marker/heartbeat can show listening, thinking, working, uncertain, blocked or completed; a smile/question mark can be a friendly metaphor, not a claim that AI literally feels emotions.
- No passive camera/microphone/heart-rate or wearable mood inference by default.
- Presentation adaptation never grants action authorization.
- Pin/hide/undo/reset and explanation of why a shortcut appeared; Suggest mode first.
- Keep safety, privacy, provider, cost and approval controls permanently discoverable.
- Respect TalkBack, system text scaling, high contrast and reduced motion.

Editable Figma file has five screens: Chat Home, Task Center, Research Workspace and Adaptive Chat with contextual shortcut reveal, reason for suggestions, undoable theme suggestion and operational-state strip:
https://www.figma.com/design/hTohsme2uru1kP5M3vDXxP/NOUS-%E2%80%94-GUI-Concept-Studies-%28Non-Production%29

Research/design spec:
`docs/NOUS_ADAPTIVE_INTERFACE_RESEARCH_2026-12-04.md`

No Android production GUI source code was committed by this chat. The other chat's Build230 adaptive design branch remains authoritative for the GUI research stream.

## 6. Research plugin activity and Firecrawl balance

Research tools actively used:
- **Scite:** literature discovery and citation-context review for adaptive interfaces, context-aware mobile UI, affective computing, emotional data/privacy and secure mobile key handling.
- **Firecrawl:** search plus full-page extraction of ACM IUI 2026 ReLay adaptive UI paper, MindMirror arXiv, emotional-data privacy preprint, official Android Compose accessibility, official Android Keystore docs, AOSP Keystore source, OWASP MASTG key-import guidance, Robolectric configuration and Google Cloud Maven Central mirror.
- One genuinely partial Firecrawl search was honestly rated partial because official Android Keystore portability docs were missing. No false/contrived negative feedback was submitted.
- Last credit check: 796 credits remaining of 1,000 plan credits for billing period 2026-12-04 to 2027-01-04. Daily endpoint history: 250 scrape credits and 79 search credits used. Firecrawl usage endpoint cannot attribute an individual refund to one feedback submission; don't claim a specific refund without direct evidence.

Research references used in GUI spec:
- ACM IUI 2026 ReLay: https://doi.org/10.1145/3742413.3789092
- IEEE Access adaptive mobile context ontology: https://doi.org/10.1109/ACCESS.2021.3095300
- Sensors context-adaptable UI framework: https://doi.org/10.3390/s16071049
- MindMirror: https://arxiv.org/abs/2605.11700
- Emotional data/privacy: https://arxiv.org/abs/2509.20153
- Android Compose accessibility: https://developer.android.com/develop/ui/compose/accessibility
- Android Keystore: https://developer.android.com/privacy-and-security/keystore
- AOSP Keystore: https://source.android.com/docs/security/features/keystore
- OWASP MASTG secure key import: https://mas.owasp.org/MASTG-KNOW-0045/
- Robolectric config: https://robolectric.org/configuring/

## 7. Dropbox and reminders

- Build228 APK, diagnostics and source archive are verified in Dropbox.
- Build229 APK, diagnostics and source archive are verified in Dropbox:
  - `/NOUS/Builds/APK/Build229-debug-APK-run653.zip`
  - `/NOUS/Builds/Diagnostics/Build229-diagnostics-run653.zip`
  - `/NOUS/Builds/Diagnostics/Build229-source-archive-run653.zip`
- Firecrawl cancellation reminder: active reminder scheduled for Dec 7 around 11:10 p.m. Eastern; two duplicate reminders paused. It does not cancel automatically; user must cancel before trial deadline.

## 8. Next actions for the next chat

1. Read `docs/NOUS_RESEARCH_STANDARDS.md` and this handoff first.
2. Check Build235 run #686. If Robolectric mirror/cache works, inspect JUnit XML, CodeQL, Android Lint, APK SHA-256 and artifacts. If it fails, diagnose exact step before patching.
3. Check Build226 run #677 and Build231 run #694. Do not modify those branches while another chat is active.
4. Check Build234 Capability Explorer run #691; coordinate with its owner rather than editing.
5. Update Build235 status, test report, changelog, README, Start Here, Master Handoff and roadmap after actual CI results.
6. Keep GUI in Figma/research only until owner reviews. No production GUI commits.
7. Consider a dedicated integration branch only after Build228/231 workspace, Build229 intent, Build230 permission necessity, Build234 Capability Explorer and Build235 capability-aware planning have individually verified. Reconcile source baselines and patch order explicitly.
8. Physical Android acceptance remains outstanding for all debug APKs; do not claim released or device-tested.
9. Keep all parallel work moving without one branch blocking another; only request owner input for a genuine product decision, device test, credential or explicit authorization.


## Live status refresh — 2026-12-04 05:27 UTC

- **Build226:** run #677 / ID 47272899688 reached Android Lint after compile/tests; it is still in progress. Previous test-fixture diagnosis remains applicable; inspect final JUnit and latest branch head.
- **Build231 portability:** run #694 / ID 47273332062 is in progress through Android compile/unit tests after its earlier Robolectric 429 failures. Wait for test reports; do not edit this branch.
- **Build235 capability-aware planning:** run #711 / ID 47273738716 is the authoritative run after the final unknown-cost refinement. Build221–229 patch/validator chain and Build235 patcher/validator passed; CI environment checks are running before Android compile/tests. Null estimated cost defaults to UNKNOWN, built-in NOUS public research tools explicitly declare FREE, and both analyzer and registry tests require explicit authorization for unknown cost. Older run #686 predates these changes.
- **Firecrawl balance:** 793 remaining credits out of 1,000 plan credits at last check. Current period 2026-12-04 to 2027-01-04.
- Figma file remains four-screen editable study; no production UI source changed.


## Build235 final authorization refinement
The capability resolver now receives the current host-owned owner-session ID from `NousAgentToolRuntime`; it never receives a model-selected identity. The plan validator evaluates capability readiness for every tool step, including those with registered handlers, so an UNKNOWN/PAID cost cannot bypass resolution simply because a handler exists. The registry checks the owner-session ID with its host-owned `isPaidUseAuthorized` callback. Tests cover unknown-cost denial and explicitly host-authorized paid capability. Null estimated cost defaults UNKNOWN; built-in NOUS-owned public research tools explicitly declare FREE.

Latest authoritative run: [#724](https://github.com/rjmjr69/Nous/actions/runs/47274183717) includes this refinement; it was pending at handoff refresh. Run #723 predates the final static validator update and should not be treated as authoritative.


The fifth screen, Adaptive Preferences / Owner Control, adds Suggest/Adaptive/Manual modes, visible habit observations, Pin/Hide/Keep/Undo, curated Calm/Focus/Warm/Night palettes, selectable NOUS glyphs, and pause/reset controls for local learning. It remains design-only.
