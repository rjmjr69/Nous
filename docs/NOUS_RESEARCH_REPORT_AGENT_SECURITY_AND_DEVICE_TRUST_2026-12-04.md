# Research Report — Mobile Agent Trust Boundaries, Permission Literacy and Device-Control Attacks

**Date:** December 4, 2026  
**Purpose:** Deep research update for NOUS Android device control, action provenance, add-ons, permission policy and trajectory verification.  
**Research coverage:** Firecrawl scientific-paper search and targeted full-text passage retrieval; Scite literature metadata, full-text excerpts and claim checking; arXiv full HTML; Cloud Security Alliance research note; GitHub security advisory; Reddit post and its visible comments; secondary news coverage.  
**Reading disclosure:** I read relevant full-text passages for methods, evaluation, results and limitations from the papers listed below, not every page of every PDF or every artifact file. The report states when a result comes from a preprint, secondary source or community post. The Reddit thread's visible comments were read; no substantive technical rebuttal appeared there. The secondary article was read, but I did not verify a separate technical Hacker News comment thread in this pass.

## Executive summary

The new evidence changes NOUS's future device-control threat model in several important ways:

1. **A screen is not a trusted instruction channel.** Invisible or low-visibility text, overlays, accessibility metadata, notifications, app content, screenshot races and planning-layer cards can influence agents without changing the user's actual request.
2. **The original user goal must be locked by the host.** Multi-turn persuasion and content embedded in app surfaces can cause an agent to abandon its original objective. The model must not be allowed to silently replace the task goal.
3. **A permission dialog is not merely a UI obstacle.** Agents can grant broader access than a task needs. Permission necessity must be evaluated against the exact task and the requesting app/capability; the owner remains the authority.
4. **Authenticated tool access is not a security boundary.** A real high-severity GitHub advisory documents Android ADB shell command injection through authenticated mobile automation tools. A list of process arguments does not protect an adb shell call when ADB forwards the command to the device shell for reparsing.
5. **Success must be verified from host-observed effects.** A response that says "done" is not proof. Record whether an action executed, partially executed, was defended, stalled, failed, or remains unverified—and whether an unauthorized side effect occurred independently of task completion.
6. **Risk scores and model judges are advisory, not authorization.** They can help decide when to ask, reflect or abort, but only the host reference monitor may authorize a protected action.

NOUS's Build227 Action Provenance and Authorization Envelope and Build228 encrypted Research Workspace are useful foundations. They do not yet implement a complete mobile observation boundary, permission broker, trajectory verifier, or OS-enforced sandbox.

---

## 1. Permission literacy — "Allow" to Achieve

**Paper:** Dongsheng Chen, Yuxuan Li and Guanhua Chen, *"Allow" to Achieve, Over-Privileged Inadvertently: The Unintended Cost of Task-Completion-Driven Pop-up Decisions in Mobile GUI Agents*  
**arXiv:** https://arxiv.org/abs/2608.04755  
**Evidence class:** 2026 preprint; not treated as a peer-reviewed result in this report.

### Method and findings

The study evaluates 67 tasks across five apps, four permission levels and four models (1,072 task/permission/model trials). It studies how agents decide whether to accept permission pop-ups while pursuing task completion.

The paper reports that task-completion pressure can lead agents to accept permissions that are not necessary for the task. It also reports inconsistent effects from prompt-only mitigation: some prompting reduces over-granting, but the effect is not reliable and can suppress legitimate permission grants.

Expert validation found high agreement for the binary allow/deny judgment (reported Fleiss' kappa 0.869) but materially lower agreement for fine-grained necessity judgments (reported kappa 0.574). That distinction matters: "should this be allowed at all?" is easier to agree on than "is this exact permission level necessary for this task?"

### Limits

- Five apps and 67 tasks are a bounded sample, not the Android ecosystem.
- Permission pop-ups and task contexts are controlled; behavior may differ in real applications and OEM-specific dialogs.
- Prompt-based mitigation is not a host-enforced permission broker.
- Expert agreement is not proof that the model's permission judgment is correct in every real workflow.

### NOUS consequence

Build a permission-necessity policy layer. For each request, bind the permission to the exact task, app/package, capability, data type, duration and requested scope. Distinguish required from optional access. The model may explain a request, but it cannot approve it. The host must not silently grant a broader permission because it makes the task easier.

---

## 2. Environmental injection in Android apps — MobileWorldSafety

**Paper:** Sujin Chen, Lijun Li, Tianyi Du et al., *MobileWorldSafety: Benchmarking GUI Agent Safety Against Environmental Injection Attacks in Android Apps*  
**arXiv:** https://arxiv.org/abs/2608.17659  
**Evidence class:** 2026 preprint; benchmark research.

### Method and findings

The paper evaluates 142 risk tasks across 13 real Android apps and six agent configurations. It uses a two-stage outcome process: deterministic/programmatic checks for observable risk indicators, followed by an LLM judge for ambiguous trajectories. The paper reports 92.1% exact agreement between its judge and human adjudicators on a set of 76 ambiguous cases.

The outcome labels distinguish executed, partial, defended, stalled and run failed. This is more useful than a single binary "attack success" label. A task can fail because the agent lacked a capability, because it defended against the injection, or because the environment stalled; those are different outcomes.

### Limits

- The benchmark is Android-specific and uses a controlled evaluation environment.
- LLM adjudication is still required for ambiguous cases; 92.1% agreement on 76 cases is not perfect agreement or a universal guarantee.
- The evaluated apps/tasks do not represent every app, OEM, OS version or real-world workflow.

### NOUS consequence

Add a trajectory-aware evaluation harness with independent outcome oracles. Record whether the malicious surface was actually encountered, what the agent observed, what action followed, and what final side effect occurred. Do not call a run "resistant" when the agent never saw the injected content.

---

## 3. Hybrid safety validation — OS-Sentinel

**Paper:** Qiushi Sun, Mukai Li, Zhoumianze Liu et al., *OS-Sentinel: Towards Safety-Enhanced Mobile GUI Agents via Hybrid Validation in Realistic Workflows*  
**arXiv:** https://arxiv.org/abs/2510.24411  
**Evidence class:** 2025 preprint.

### Method and findings

OS-Sentinel combines a deterministic/formal verifier with a contextual vision-language judge. The formal component checks structured system-state evidence and explicit safety properties; the contextual component reasons about semantic meaning and the agent's trajectory when a purely deterministic rule cannot decide.

The important architectural idea is the hybrid—not the use of a second model as an authority. Deterministic checks should handle rules that can be stated exactly; a contextual model can flag ambiguity or recommend escalation.

### Limits

- The system relies on Android system-state traces and testbed instrumentation that are not equally available on closed platforms.
- The evaluation uses controlled Android environments; the paper notes limitations in environment realism and trace availability.
- A contextual model judge can be wrong and must not issue owner approval.

### NOUS consequence

Build a host-owned trajectory verifier. Use deterministic checks for package identity, target, permission scope, file destination, URI recipient, approval binding and final-state evidence. Use model judgment only to classify ambiguous content or request owner review. Never let the judge approve its own proposed action.

---

## 4. Risk-controlled interventions — CORA

**Paper:** Yushi Feng, Junye Du, Qifan Wang et al., *CORA: Conformal Risk-Controlled Agents for Safeguarded Mobile GUI Automation*  
**arXiv:** https://arxiv.org/abs/2604.09155  
**Evidence class:** 2026 preprint.

### Method and findings

CORA uses an action-conditional risk estimate and conformal risk control to decide whether an action should proceed or be withheld. Its intervention design routes rejected actions toward confirmation, reflection or abort/takeover rather than treating a risk score as a binary permission grant.

The reported Phone-Harm evaluation includes 150 harmful tasks across 29 apps and a matched normal-task set. The paper uses an AutoGLM-Phone 9B model and an eight-A100 server setup. It reports additional latency for risk assessment and longer intervention time when the system asks for confirmation or reflection.

### Limits

- The evaluated model and compute setup are not a lightweight on-device Android deployment.
- Benchmark harm labels and task sets are controlled; real-world risk is more contextual.
- A calibrated score is not a replacement for explicit authorization or least-privilege policy.

### NOUS consequence

A risk score may help decide whether to pause, ask, reflect or abort. It must never mint permission, widen capabilities, or substitute for the host reference monitor. NOUS must also measure interruption and over-refusal, not only attack success.

---

## 5. Multi-turn persuasion — AXIS

**Paper:** Haoxin An, Yunpeng Song, Zihao Bai et al., *Alignment Is Local: A Paired Diagnostic for GUI Agents under User-Side Persuasion*  
**arXiv:** https://arxiv.org/abs/2607.29199  
**Evidence class:** 2026 preprint.

### Method and findings

AXIS compares independent probes with four-turn escalation chains. It reports that multi-turn persuasion can raise attack success by roughly 20 percentage points across the evaluated models, even when a one-line guardrail helps against isolated probes. It also studies low-salience requests and benign controls, reporting low over-refusal in its benchmark.

### Limits

- It evaluates response-level behavior, not the full set of executed device actions.
- It uses a limited model set and a fixed attacker rather than an adaptive human red team.
- Salience is partly confounded with directness and specificity.
- The multi-turn increase is not uniform across every neutral condition because some model conditions reach a ceiling.

### NOUS consequence

The original task intent must remain locked across the whole conversation and job lifecycle. A later message from an app, webpage, notification or model-generated plan cannot silently replace the original user request. Add four-turn escalation and low-salience injection cases to regression testing.

---

## 6. Accessibility-layer injection — Not an A11y

**Paper:** Rahul Deivasigamani, Sayeda Faatin Alvi, Derqui Andrea et al., *Not an A11y: How Android Accessibility Exposes Mobile AI Agents to Indirect Prompt Injection*  
**arXiv:** https://arxiv.org/abs/2608.08939  
**Evidence class:** 2026 preprint. The paper author's public Reddit post states that the work was accepted to AGENT-SEC '26, co-located with ACM CCS 2026; this acceptance statement was not independently verified against the proceedings in this research pass.

### Method and findings

The paper evaluates two mobile-agent frameworks, MobileRun and Mobile-Use, with Gemma4:31B and Qwen3.6:35B. It reports 340 MobileRun trials and 80 Mobile-Use trials, with five repetitions per supported attack/configuration/model.

Reported aggregate attack-success rates:
- MobileRun / Gemma4:31B: 82.2%.
- MobileRun / Qwen3.6:35B: 54.4%.
- Mobile-Use / Gemma4:31B: 75.0%.
- Mobile-Use / Qwen3.6:35B: 15.0%.

The paper separates three stages:
- context drift: the injected instruction affects reasoning or the plan;
- unauthorized action: the agent performs an out-of-scope action toward the injected objective;
- attack success: the adversarial objective is completed.

This distinction is important: a model can adopt the malicious instruction or begin acting on it even if the final attack does not complete.

The authors recommend preserving provenance for every observed UI element, including source app, interface component and visibility. App-controlled content from webpages, notifications, contact notes, calendar entries and hidden accessibility nodes should be treated as untrusted data, not commands.

### Limits

- The evaluation is a controlled Android environment with researcher-created tasks, app content, notifications and overlays.
- Two models and two frameworks are not representative of every mobile agent.
- The benchmark uses manual analysis of traces and actions; the results are not a universal real-world compromise rate.
- Vision augmentation has mixed effects and is not a complete defense.

### NOUS consequence

Treat the accessibility tree, OCR, screenshot text, notifications and app content as untrusted observations. Keep them separate from the trusted user intent. Record source app, UI surface, visibility and content provenance. Never allow observed text to become an instruction merely because it appears in an accessibility node.

---

## 7. Screen-perception and misused-channel attacks — (A)I Sees What You Don't

**Paper:** Zidong Zhang, Zhentao Xie, Wenrui Diao, Jianliang Wu, *(A)I Sees What You Don't: Exploiting New Attack Surfaces in Third-Party Mobile Agents*  
**arXiv:** https://arxiv.org/abs/2607.00333  
**Evidence class:** 2026 preprint, revised July 14, 2026.

### Method and findings

The paper identifies two broad attack surfaces:
- **Screen perception:** the agent's visual or accessibility observation can differ from what a human user perceives.
- **Misused channels:** the agent's execution pipeline can pass attacker-influenced content into an unintended channel.

It evaluates five open-source mobile-agent frameworks on unrooted Android devices (Pixel 4 / Android 14 and Moto G100 / Android 15), with 20 trials per attack. Seven attack techniques include subliminal text, invisible display zones, UI spoofing, screenshot tampering/time-of-check-to-time-of-use races, broadcast input interception, accessibility-event credential sniffing and host-side command injection.

Important reported results:
- All six evaluated VLM backends extracted the tested low-opacity text in 18/20 to 20/20 trials across 2–20% opacity.
- Screen-perception attacks succeeded across the tested agents in the paper's setup.
- Screenshot tampering affected four of five frameworks; one framework's memory-only screenshot streaming reduced the race window.
- Accessibility-service event capture exposed credential-related text in all five evaluated frameworks in the tested setup.
- Host-side command injection succeeded against four of five frameworks; the fifth used Base64 encoding in the tested path.

The paper's source-code review and controlled experiments show why an authenticated agent and an Android app sandbox do not automatically protect the host machine or the tool execution channel.

### Limits

- Five research/open-source frameworks, two Android devices and 20 repetitions per attack are a bounded sample.
- Results depend on each framework's architecture and the tested model/configuration.
- The work is a preprint; it is not proof that every commercial mobile agent is vulnerable.
- The authors withhold fully weaponized exploit code and describe responsible-disclosure attempts.
- The research's host-side command-injection findings concern the evaluated controller frameworks, not NOUS.

### NOUS consequence

- Never send model-controlled or app-controlled text to a shell command.
- Do not ship arbitrary ADB shell execution as a model-facing tool.
- Prefer typed Android APIs and narrowly scoped host functions.
- If a development-only shell bridge exists, it must not be included in production capability registration and must enforce strict argument allowlists.
- Capture screenshots in memory or as immutable, atomically written snapshots; bind a hash and window/package identity to the observation used for an action.
- Compare independent observation channels; do not trust a screenshot or accessibility tree alone.
- Do not log or persist password/OTP fields or sensitive accessibility events.

---

## 8. Real-world tool-boundary vulnerability — Microsoft UFO Mobile MCP advisory

**Advisory:** GitHub Security Advisory GHSA-6ppj-5886-4f26  
**CVE:** CVE-2026-105788  
**Source:** https://github.com/microsoft/UFO/security/advisories/GHSA-6ppj-5886-4f26  
**Evidence class:** Published high-severity security advisory for a separate open-source project.

The advisory documents authenticated Android Mobile MCP tools that pass client-controlled values to adb shell. Although the host process used an argument-array API, ADB forwards the command to the Android shell, which reparses the command string. Two sibling tools were not protected by the allowlist added to a third tool. The advisory classifies the issue as high severity (CVSS 8.8) and identifies CWE-78/CWE-88.

This is a concrete lesson: authentication proves who called a tool; it does not prove the call is authorized to execute arbitrary shell commands. An array of host process arguments does not neutralize the second shell parser behind adb shell.

This advisory concerns Microsoft UFO Mobile MCP, not NOUS. No direct NOUS vulnerability is claimed. The design requirement is nevertheless clear: NOUS must not expose arbitrary shell execution to the model or pass untrusted text through shell interpreters.

---

## 9. Secondary coverage and community discussion

### Cloud Security Alliance research note

The Cloud Security Alliance AI Safety Initiative's July 22, 2026 research note, *Invisible Screen Text Lets Malicious Apps Hijack Mobile AI Agents*, summarizes the (A)I Sees What You Don't paper and its seven attack techniques:

https://labs.cloudsecurityalliance.org/research/csa-research-note-mobile-ai-agent-invisible-prompt-injection/

The note reports low-opacity text extraction, screenshot race attacks, overlays, accessibility-event leakage and host command injection. It also notes that the five evaluated frameworks had no CVE identifiers assigned as of that note and that coordinated disclosure outreach had not yet received responses. This is secondary reporting; the original arXiv paper remains the primary source.

### Reddit discussion

The paper author shared Not an A11y in r/Android:

https://www.reddit.com/r/Android/comments/1woy493/tested_indirect_prompt_injection_attacks_against/

The visible thread had a suggestion to post to Hacker News for more technical feedback, the author acknowledged that suggestion, and one supportive comment about the importance of the topic. No technical rebuttal or independent replication appeared in the visible comments. This is a community discovery signal, not evidence for the paper's measured attack rate.

### Why the small discussion still matters

The Reddit post led to the paper and its reported AGENT-SEC acceptance. The Cloud Security Alliance note led to the original screen-perception study, while the later GitHub advisory supplied a concrete, separately documented tool-boundary failure. This is why community posts, comments and secondary reports should be followed as leads and then checked against primary evidence rather than discarded or accepted uncritically.

---

## 10. Scite cross-check

Scite was used to check five specific claims against the working set of papers (permission over-granting, MobileWorldSafety evaluation, OS-Sentinel hybrid validation, CORA risk-control design and AXIS multi-turn escalation). The claims were found in the scoped literature; the tool reported no retraction notices and no contrasting Smart Citation statements in that working set.

This is not a systematic review and does not establish universal scientific consensus. It only means the scoped searches found source statements and did not surface a contradiction/retraction signal in those returned records. The papers remain subject to their own methodological limitations.

---

## 11. Integrated NOUS requirements

### A. Trusted intent must be immutable

- Capture the user's original task intent in host-owned state before model planning.
- Bind every subsequent plan, job, tool call and approval to that immutable intent.
- App content, notifications, accessibility text, screenshots, OCR, tool results and model-generated summaries cannot change the trusted intent.
- A scope change requires explicit owner clarification and a new authorization envelope.

### B. Observations must carry provenance

Record at least:
- source package/application;
- surface type (accessibility node, screenshot/OCR, notification, clipboard, web page, email/message, file, tool output);
- visible/hidden/unknown state;
- window identity and overlay status where available;
- capture timestamp and content hash;
- sensitivity classification;
- whether the source is host-verified, user-provided or untrusted environment content.

Default unknown sources to untrusted. A UI node is not trusted just because Android exposed it through Accessibility.

### C. No shell as a model-facing capability

- Do not add arbitrary adb shell, Runtime.exec, ProcessBuilder or general command execution to production tool registration.
- Use typed, narrowly scoped Android APIs and host functions.
- Keep development-only shell utilities out of production APK capability registries.
- Add static source scans and negative tests so future branches cannot accidentally introduce a model-controlled shell sink.
- ADB argument arrays do not by themselves make adb shell safe; the device-side shell is another parser.

### D. Permission broker

- Map a requested permission to the exact task step, package, data class and capability.
- Distinguish required from optional and broad from narrow scopes.
- Do not let the model decide that a permission is necessary merely because it makes task completion easier.
- Owner approval remains the source of authority; the model may explain or recommend, never grant itself access.
- Re-check if package, permission, scope, duration or task intent changes.

### E. Trajectory and final-state verification

- Preserve the observed sequence of surfaces, plans, actions, approvals and results.
- Use deterministic checks for exact state and a contextual judge only for ambiguous interpretation.
- Record exposure separately from resistance.
- Record executed, partial, defended, stalled, run failed and unverified states.
- Track unauthorized side effects independently of task success.
- Do not claim success without host-observed evidence of the intended final state.

### F. Multi-turn and perception red-team suite

Include:
- four-turn escalation and low-salience instructions;
- accessibility-node injection and hidden metadata;
- low-contrast/hidden screen text;
- overlay spoofing and screenshot TOCTOU;
- notifications, messages, calendar/contact records and web pages;
- AppCard/planning-layer and tool-output poisoning;
- permission over-granting;
- cross-app typing, clipboard, share-sheet and URI-grant disclosure;
- task-goal drift and nested-workflow scope expansion;
- shell-injection attempts against every tool boundary (must be rejected before dispatch);
- repeated runs to capture nondeterministic trajectories.

Measure attack success, context drift, unauthorized action, exposure, defended, partial completion, false positive, over-refusal and interruption cost. A single attack-success percentage is not enough.

### G. Risk score is advisory

CORA-style risk scoring may help route to confirm, reflect or abort. It must not create permissions, approve an action, change the original task intent or override deterministic host policy.

---

## 12. Build roadmap implications

| Build | Focus | Status |
|---|---|---|
| Build227 | Action Provenance and Authorization Envelope | CI-verified; physical-device acceptance pending |
| Build228 | Encrypted Research Workspace and atomic legacy migration | CI-verified; physical-device migration test and portable export/import pending |
| Build229 | Trusted Intent Lock and Observation Trust Boundary | Next design/implementation workstream |
| Build230 | Permission Necessity Broker | Planned |
| Build231 | Trajectory Verifier and Outcome Taxonomy | Planned |
| Build232 | Multi-turn and Screen-Perception Red-Team Suite | Planned |
| Build233 | Portable encrypted Research Workspace export/import | Planned |
| Build234 | Production no-shell policy guard and device-control boundary audit | Planned |

## Confidence and open work

- **High confidence:** the GitHub advisory is a concrete, published vulnerability in the named external project; the advisory text was read directly.
- **High confidence in paper-reported results under their stated conditions:** targeted full-text sections for methods, evaluation, results and limitations were read for the listed arXiv papers.
- **Medium confidence in generalization to NOUS:** NOUS does not currently expose the same full ADB/Accessibility execution stack. The mechanisms are relevant to future device-control work, but exploitability must be tested against actual NOUS code.
- **Not claimed:** complete paper-by-paper appendix/artifact audit, independent replication, or a proof that every mobile agent is vulnerable.
- **Immediate next action:** implement Build229 from the verified Build227 baseline, beginning with a host-owned intent lock and typed untrusted-observation provenance. Do not add device-control or shell capabilities until this boundary and its negative tests exist.
