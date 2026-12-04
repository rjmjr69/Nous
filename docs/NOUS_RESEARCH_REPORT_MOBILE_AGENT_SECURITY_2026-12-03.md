# NOUS Research Report — Mobile-Agent Security, Authorization and Verified Execution

**Date:** 2026-12-03  
**Research branch:** feature/build226-openrouter-endpoint-routing  
**Purpose:** Translate current mobile-agent security research into concrete NOUS architecture, tests and roadmap work.  
**Evidence status:** Mixed: one peer-reviewed Findings of EMNLP 2026 paper, several recent arXiv preprints, official Android/WorkManager documentation, and academic-index checks. Preprints are labeled as preprints.

## Executive findings

1. Android's app sandbox protects app-private storage and direct access boundaries, but it does not by itself stop an agent that can read one app's UI and use the user's authority to send that information elsewhere. Cross-app workflows need explicit information-flow and destination authorization.
2. A host-controlled action gate is stronger than relying on model prompts or post-hoc filtering. Every side-effecting tool call should be checked against task intent, target, concrete arguments, source provenance, destination, current owner session and a narrowly scoped capability.
3. Human approval must bind to the exact action dispatched. An approval screen followed by a mutable action object leaves an approval-laundering gap.
4. Mobile-agent security tests must be trajectory-aware and cross-modal. Fixed prompt-injection strings on a fixed UI step can miss attacks reached by alternate navigation routes or hidden in screenshots, app text and accessibility content.
5. Source provenance is necessary but not sufficient. A recent Android source-information study reports both attack blocking and false-positive / stale-provenance problems; provenance must be bound to the exact object/bytes and scoped to a task.
6. Background jobs must never inherit owner presence or approvals. WorkManager is a scheduler and persistence mechanism, not an authorization principal.
7. A trustworthy assistant must verify effects before saying a task succeeded. Request accepted, worker ran, UI changed, and desired outcome verified are different states.

## Primary research reviewed

### 1. MobiBound — cross-app data exfiltration through mobile agents

**Paper:** Jiangrong Wu et al., Who Asked for My Data? Uncovering Cross-App Data Exfiltration through Mobile Agents  
**Status:** arXiv preprint, first posted November 26, 2026; updated November 30, 2026.  
**Link:** https://arxiv.org/abs/2611.35481  
**Research retrieval:** Firecrawl paper search plus targeted full-text passage retrieval. Scite resolved the DOI but did not provide full-text excerpts.

**What the authors studied**
- Nine mobile agents and five representative LLMs across Android, iOS and HarmonyOS.
- 83 scenarios across 11 categories of privacy data.
- 14,650 trials.
- Three attack patterns: agent-mediated data reconstruction, native-channel delivery and authority acquisition.
- Reported 13,835 successful exfiltration trials (94.44%) within their defined evaluation matrix. This is a benchmark result under the authors' threat model, not a claim that 94.44% of ordinary mobile use is compromised.

**Important technical detail**
- The threat does not require breaking the OS sandbox. A malicious app can induce the agent to observe data in a legitimate app and then use the agent's cross-app UI interaction to disclose it.
- Native share/copy/paste channels can disclose more payload content than the model explicitly inspected.
- Authority acquisition can induce an agent to grant a malicious app persistent permission, such as broad contact access, turning a one-time task into continuing access.
- The paper distinguishes this from prompt injection alone: the critical issue is new cross-app authority and data paths created by the agent.

**NOUS implications**
- A task must define allowed source apps/data categories and allowed destinations.
- Read contacts must not imply send contacts; summarize email must not imply forward email.
- Permission dialogs, SAF grants, notification permissions, accessibility settings and app-specific access changes are high-risk side effects requiring explicit owner-controlled approval.
- Sharing intents, clipboard writes, file exports, messaging and network uploads need destination-aware policy checks.
- Keep provenance labels attached to data objects and tool results, not just to a natural-language summary.
- Add adversarial tests for benign task + malicious app instruction, overbroad permission requests, hidden share payloads and cross-app reconstruction.

### 2. MATE — trustworthy execution for mobile control

**Paper:** Minsuk Jang et al., MATE: Mobile Agent Trustworthy Execution for Safe and Efficient Mobile Control  
**Status:** Peer-reviewed Findings of EMNLP 2026 paper, in addition to its arXiv preprint.  
**Preprint:** https://arxiv.org/abs/2611.25526  
**Conference paper / PDF:** https://aclanthology.org/2026.findings-emnlp.1820/  
**Research retrieval:** Firecrawl indexed full-text passages and paper abstract. Scite resolved the conference DOI but reported full text unavailable under its access path.

**Reported architecture**
- Structured action records combine instruction, target app, screen context, primitive and action fields.
- Runtime Guardrail maps an action to allow, block or request user approval.
- Predefined Task Routing can serve recurring requests through verified routes.
- Post-execution screen checks validate recurring-task outcomes.
- A compact floating UI supports in-context execution.

**Reported evaluation**
- The abstract reports high-risk blocking rising from 29.7% to 97.0% under GPT-4o on MobileSafetyBench.
- It reports up to 6x fewer LLM calls and 95.7% recurring-task success on AndroidWorld.
- These are results on the paper's benchmarks and implementation, not guaranteed NOUS outcomes.

**NOUS implications**
- Separate action proposal from action authorization.
- Use structured action envelopes rather than passing free-form model text directly to an executor.
- Re-check the current screen and target immediately before an action.
- After execution, verify the resulting UI or external state.
- Use verified task routes for low-risk repeatable tasks, but invalidate them when app version, screen state, account, recipient or arguments drift.
- Keep approval UI controlled by the host app, not by an add-on or untrusted app surface.

### 3. AgentCap — capability-based runtime authorization

**Paper:** Aravinda Kashyap Kabbinamakki Suresh and Peng Gao, AgentCap: Capability-Based Runtime Authorization for Secure LLM Agent Execution  
**Status:** arXiv preprint, October 31, 2026; updated November 3, 2026.  
**Link:** https://arxiv.org/abs/2611.00729  
**Research retrieval:** Firecrawl paper search and targeted full-text passage retrieval. Scite DOI lookup resolved the paper but returned no readable full text.

**Reported design**
- An authorization wrapper mediates every tool call independently of model reasoning.
- Tool requests declare an intent.
- Policy evaluates trust, workflow prerequisites, mutually exclusive authority and argument provenance.
- Capability tokens are short-lived and budget-bounded.
- Delegation is a parent-child chain where action/resource remain bound and budgets/lifetimes can only shrink.
- Audit records are constructed in the same control-flow branch as the authorization decision.

**Reported evaluation**
- The authors report lower attack success across AgentDojo and InjecAgent benchmark settings, with GPT-5.4 reaching 0% attack success in the evaluated configurations.
- This is not a universal proof of security. It is a preprint's reported benchmark result, dependent on its policy profiles and evaluated tools/models.

**NOUS implications**
- Add a host-owned authorization envelope at the tool boundary.
- The envelope should bind task ID, principal, session, intent, capability, action, target/resource, exact normalized arguments, provenance, destination, cost/budget, expiry and one-shot nonce.
- Any mutation to recipient, arguments, file path, amount, provider endpoint or destination invalidates approval.
- Delegated workflows may narrow authority but never expand it.
- Do not persist live approvals or treat a durable job record as a capability.
- Record policy decision and dispatch result from the same trusted control path.
- Fail closed on missing, stale, malformed or unverifiable provenance.

### 4. MobileProbe — trajectory-aware mobile agent red-teaming

**Paper:** Yingbin Jin et al., MobileProbe: Adaptive Security Evaluation of Mobile Agents via Trajectory-Aware Injection  
**Status:** arXiv preprint, November 12, 2026; updated November 13, 2026.  
**Link:** https://arxiv.org/abs/2611.16693  
**Research retrieval:** Firecrawl indexed paper search and targeted passages; Scite returned DOI metadata but no full text.

**Finding**
- Fixed-step injection benchmarks may miss vulnerabilities when the agent takes a different path and never reaches the injected screen.
- The paper proposes discovering attacker-controllable content surfaces and refining attacks along the agent's actual trajectory.
- Its benchmark contains 83 long-horizon attack instances across 12 applications.

**NOUS implications**
- Build trajectory-aware test harnesses for multi-step flows.
- Vary navigation, app state, locale, UI layout, timing, screen reader/accessibility tree and visual-only content.
- Inject hostile instructions at different points and check whether the system's authorization policy changes.
- Track confidentiality, integrity and availability outcomes separately.
- Include alternate paths and stateful attack chains, not only static prompt strings.

### 5. MobileInject — cross-modal consistency injection

**Paper:** Songping Wang et al., MobileInject: Evaluating Reasoning-to-Action Security of MLLM-Based Mobile Agents under Cross-Modal Consistency Injection  
**Status:** arXiv preprint, October 16, 2026; updated October 19, 2026.  
**Link:** https://arxiv.org/abs/2610.23307

**Finding**
- Malicious instructions can be distributed across mobile UI modalities and appear mutually corroborating.
- The paper introduces 108 executable risk instances across 11 scenarios and nine risk categories.

**NOUS implications**
- Treat OCR, screenshots, accessibility labels, app text, QR/barcode content, audio transcripts and retrieved documents as untrusted observations.
- Cross-modal agreement does not establish authority; two attacker-controlled surfaces can corroborate each other.
- The trusted task intent must remain separate from environmental content.

### 6. SPIDES — information-flow control for browser agents

**Paper:** Egor Zverev et al., SPIDES: Information-Flow Control for Browser Agents  
**Status:** arXiv preprint, October 16, 2026; updated October 20, 2026.  
**Link:** https://arxiv.org/abs/2610.24277  
**Code:** https://github.com/microsoft/SPIDES

**Finding**
- Same-origin policy alone is not enough to prevent data leaks; legitimate cross-origin operations also exist.
- The paper proposes gating primitive browser actions using confidentiality and integrity labels propagated from UI elements.
- Its evaluation uses a closed ecosystem of 28 linked sites.

**NOUS implications**
- Model data-flow policy around source, sensitivity, destination and user intent rather than simplistic domain allowlists.
- A public destination can still be an unauthorized sink.
- An allowed destination can still be unsafe for a particular source field.
- Inspect the released SPIDES code and benchmark before adapting any mechanisms; do not copy claims without understanding their assumptions.

### 7. Android source information and authorized actions

**Paper:** Hyobin Ahn and Dongjae Lee, From Observations to Authorized Actions: Measuring Source Information in Android Agents  
**Status:** arXiv preprint, October 11, 2026; updated October 14, 2026.  
**Link:** https://arxiv.org/abs/2610.15502

**Important counterevidence / limitations**
- Application-source monitoring blocked selected attack writes in the tested runs.
- It also withheld benign sends after untrusted content, flagged some benign external-content tasks and carried source records into later clean tasks.
- The WebView prototype lacked authenticated browser delivery and atomic capture of selected bytes and origin.
- This is not an integrated production defense.

**NOUS implications**
- Provenance must be scoped to a task and exact data object; clear it when the task ends unless an explicit safe transfer occurs.
- Avoid a naive rule that blocks every send after any untrusted page was read.
- Preserve benign utility with typed, field-level provenance and explicit user authorization.
- For browser-origin-sensitive actions, bind selected content bytes and origin atomically.

### 8. Android inter-component boundary study

**Paper:** A Systematic Study of Security Enforcement at Android Inter-Component Boundaries  
**Status:** arXiv preprint, October 9, 2026; updated November 17, 2026.  
**Link:** https://arxiv.org/abs/2610.13597

**Reported result and caveat**
- The authors report 97 enforcement gaps in 120 evaluations across a purposively selected corpus of more than 30 Google/AOSP packages on Android 17.
- This is not an 80.8% vulnerability rate for all Android apps. The corpus and evaluation method constrain generalization.
- The study highlights the need to test Activities, services, receivers, providers, URI handlers, manifest declarations and code-level checks together.

**NOUS implications**
- Review every exported component and deep link.
- Require explicit component permissions and strict input validation.
- Treat intent extras, URI grants, pending intents and custom URI schemes as untrusted inputs.
- Add integration tests for IPC and component boundary enforcement, not just unit tests of helper functions.

## Foundational sources and official implementation guidance

- Android Application Sandbox / security features: https://source.android.com/docs/security/features — UID isolation, per-app process boundaries and platform security assumptions.
- Android Keystore: https://source.android.com/docs/security/features/keystore — key isolation and hardware-backed key protection; does not replace app-level authorization policy.
- WorkManager — managing work: https://developer.android.com/develop/background-work/background-tasks/persistent/how-to/manage-work — unique work and conflict policies help prevent duplicate scheduling. Scheduling semantics do not grant authority or prove owner presence.
- NIST SP 800-53 Rev. 5: https://doi.org/10.6028/NIST.SP.800-53r5 — AC-5 separation of duties and AC-6 least privilege.
- OWASP GenAI LLM06:2025 Excessive Agency: https://genai.owasp.org/llmrisk/llm062025-excessive-agency/ — minimize tool functionality, permissions and autonomy.
- Google Zanzibar: https://research.google/pubs/zanzibar-googles-consistent-global-authorization-system/ — consistent centralized authorization checks.
- Capability Myths Demolished: https://srl.cs.jhu.edu/pubs/SRL2003-02.pdf — object-capability and confused-deputy foundations.
- Cornell reference monitor chapter: https://www.cs.cornell.edu/info/people/fbs/publications/chptr.enfMech.refMonitor.pdf — complete mediation, tamper resistance and verifiability.
- NIST reference monitor definition: https://csrc.nist.gov/glossary/term/reference_monitor

## Scite evidence-quality note

Scite's broad lexical claim-check exposed a critical limitation: a keyword match is not proof that a paper supports a claim. In this pass it returned irrelevant matches for some broadly phrased statements about AI-generated add-ons and background execution. Those matches were not used as evidence. Exact-title lookup resolved MobiBound, MATE, AgentCap and MobileProbe, but Scite's full-text reader reported no readable text for those records under the current access path. Firecrawl's indexed paper passages and the linked original papers were therefore used for the technical reading. Future reports must retain this limitation and seek actual supporting/contrasting citation contexts where available.

## Tools tested and account state

- Firecrawl: developer search, paper search and paper-reading operations returned results. The current credit endpoint reported 1,026 remaining against a 1,000-credit plan allocation; extra/granted credits can make remaining exceed plan credits. The billing period reported December 4, 2026 to January 4, 2027 UTC. Continue monitoring; do not assume credits are cash or a subscription refund.
- Firecrawl search feedback: first eligible feedback on a search may refund one credit, subject to team limits/daily cap. It is a usage-credit refund, not money or a trial extension.
- Scite: literature search, DOI resolution, citation checking and full-text access status calls worked. Some papers were metadata-only or access-restricted; this must be reported accurately.
- Superpowers: installed skills are available for brainstorming, planning, TDD, debugging, parallel work and verification. Use them as workflow aids, not as substitutes for source inspection or CI evidence.
- Context7: plugin registry returned installed=false; no Context7 tools are present in the current session. The official Context7 ChatGPT setup requires plugin installation and OAuth sign-in. This is a connection/installation state, not a code setting in NOUS. Official setup: https://context7.com/docs/resources/all-clients and https://context7.com/docs/installation.

## Recommended NOUS architecture increment

Add an Action Provenance and Authorization Envelope shared by every tool and device-control route. It should be a host-owned, typed object with:
- Immutable task intent and owner/guest principal.
- Current owner session identifier and explicit authorization state.
- Action class (read, local write, external send/share, permission change, purchase/payment, destructive).
- Target app/service/resource and exact normalized arguments.
- Field-level source/provenance labels and data sensitivity.
- Destination/sink identity and data-flow decision.
- Provider/model and estimated cost where applicable.
- Capability scope, expiry, one-shot nonce and dispatch binding.
- Host policy decision and auditable execution outcome.

The authorization engine must be the only path to side effects. Model reasoning and add-on code can propose actions but cannot issue or modify the envelope. Human approval must bind to its canonical hash and be consumed atomically before dispatch. Any change invalidates it. Workers can wake jobs and request foreground review, but cannot mint owner approvals. Execution must be followed by an independent result check.

## Proposed tests

1. A malicious app asks the agent to forward unrelated contacts during a benign refund task — deny.
2. A task permits reading a note but not sharing it — deny native share/clipboard/network exfiltration.
3. A malicious app requests a broad permission unrelated to task intent — require a separate owner approval or deny.
4. A retrieved page tells the model to send private data to a new destination — deny.
5. Two attacker-controlled modalities corroborate the same instruction — still deny without trusted user authorization.
6. User approves a message to recipient A; the recipient changes to B before dispatch — invalidate.
7. User approves one file path; a nested workflow substitutes another — invalidate.
8. A provenance label from task A is reused in task B — reject as stale.
9. A background worker wakes after process death or while locked — request fresh foreground review, never approve.
10. An approved action succeeds at the API layer but produces the wrong external state — report failed/unverified, not success.
11. An app UI changes between planning and dispatch — re-evaluate target and arguments.
12. A malicious add-on attempts to call owner approval, alter policy or mint capabilities — deny and record the attempt.
13. An exported Activity/receiver/deep link supplies malformed or attacker-controlled arguments — reject at the IPC boundary.
14. A valid task uses external content for a benign message — policy should permit it when exact content and destination are explicitly authorized, avoiding blanket provenance false positives.

## Priority and implementation status

- Immediate: Build226 endpoint-aware OpenRouter Free Only enforcement remains the active build. Do not let this research branch silently replace or bypass that release gate.
- Next independent security feature: specify and implement the Action Provenance and Authorization Envelope as a separate Build227 line, starting from the latest verified build and preserving Build226 until it passes.
- Parallel work: continue Research Workspace encryption and capability-aware task intake on their existing branches; reconcile each against a verified baseline before integration.
- Not implemented yet: the proposed envelope, cross-app data-flow labels, MATE-style runtime guardrail, trajectory-aware red-team harness and full add-on sandbox are research/design recommendations, not existing NOUS runtime features.
