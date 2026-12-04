# Build229 Design — Trusted Intent Lock and Observation Trust Boundary

**Target:** NOUS 1.10.183 / versionCode 229  
**Branch:** feature/build229-intent-observation-boundary  
**Baseline:** Build227 / NOUS 1.10.181 / code 227 (full CI verified)  
**Status:** Design and threat-model stage only. No Build229 runtime source changes or APK are claimed yet.

## 1. Why this build exists

December 4 research found multiple ways that content displayed by an Android app can influence a mobile agent without being part of the user's actual request: low-visibility text, accessibility metadata, notifications, app-controlled content, overlays, screenshot races, planning-layer cards and multi-turn persuasion. A separate high-severity GitHub advisory documented authenticated mobile tools passing untrusted text through ADB shell.

The common failure is a confused trust boundary: the agent treats environmental content as instructions, or a tool treats an authenticated request as authorization. Build229 establishes a host-owned distinction between the user's trusted task intent and all untrusted observations.

This research does not establish that NOUS itself has the same vulnerabilities. Build229 must first audit the actual Build227 source for any existing shell, accessibility, screenshot, notification or clipboard execution paths.

## 2. Security objectives

1. Preserve the original user intent across planning, conversation turns, retries, nested jobs and tool calls.
2. Treat every app-controlled or externally retrieved observation as untrusted data by default.
3. Carry source provenance and sensitivity into every action authorization decision.
4. Prevent environmental content or model-generated summaries from silently expanding or replacing task scope.
5. Bind protected actions to exact task intent, target, arguments, destination and provenance.
6. Keep arbitrary shell/command execution out of production model-facing capabilities.
7. Verify the observed result and record it separately from the model's claim of completion.

## 3. Trusted task-intent record

Introduce a host-owned task-intent record created at task intake, before model planning. Proposed fields:

- immutable task ID;
- authenticated principal and owner-session generation;
- original request reference stored in protected/encrypted task state where retention is required;
- original request hash and normalized intent/scope hash;
- declared task objective and allowed target apps/services;
- allowed side-effect classes and destination scopes;
- creation time, expiry and task lifecycle state;
- explicit owner-approved scope changes, each with a new approval record.

Rules:
- The model cannot create, overwrite, or rebind the trusted intent record.
- A plan's goal must match the task's locked intent/scope. Model-proposed plan refinements may add steps but may not broaden the goal, target, destination or data scope.
- A scope change requires owner clarification and a new authorization envelope; it is not inferred from app content.
- Retries, WorkManager wakeups and nested workflows inherit the same task identity and may only attenuate scopes.
- If the host cannot prove which task intent an action belongs to, the action is blocked.

Do not persist sensitive original prompts in plaintext merely to support the lock. Use the existing encrypted task storage or retain a hash plus a protected reference, subject to retention policy.

## 4. Untrusted observation envelope

Introduce a typed observation record for every external/environmental input. Initial source kinds:

- accessibility node/tree text and metadata;
- screenshot pixels and OCR text;
- notifications and notification actions;
- clipboard content;
- web pages and browser DOM/text;
- email, SMS, messaging and social content;
- contacts, calendar events and files;
- tool/provider output and retrieved documents;
- generated summaries, plans and model-produced classifications.

Proposed metadata:

- observation ID and task ID;
- source kind and source package/application;
- window/activity identity and UI surface;
- node/component identifier where available;
- visible/hidden/unknown visibility;
- capture time and content hash;
- sensitivity label and redaction state;
- trust label (trusted host state, user-provided content, untrusted environment, unknown);
- parent observation IDs for derived summaries/OCR/transforms.

Rules:
- Unknown sources default to untrusted.
- Accessibility exposure does not make content trustworthy.
- OCR or model summaries inherit the source's untrusted label; transformations do not launder provenance.
- Do not retain raw password/OTP fields or sensitive accessibility events. Redact before persistence and before cloud-provider submission.
- Observation provenance is immutable after capture; corrections create a new record linked to the original.

## 5. Action authorization integration

Extend Build227's Action Provenance and Authorization Envelope so each action binds:

- locked task-intent ID/hash;
- principal and owner-session generation;
- action/tool and capability ID;
- exact target and arguments;
- destination/recipient and data sensitivity;
- provenance lineage of data read or sent;
- cost/paid-provider state where applicable;
- approval expiry and one-shot dispatch token.

A change to target, arguments, destination, scope, task intent or provenance invalidates approval. The host reference monitor consumes approval before dispatch. Model-generated justifications are context, not authority.

## 6. Screen capture and time-of-check/time-of-use protection

When screen capture or accessibility control is added:
- capture an immutable snapshot and content hash;
- bind window/package identity and observation time to the proposed action;
- verify the target app/window has not changed before dispatch;
- if the UI changes, invalidate stale target references and re-observe;
- do not write screenshots to shared predictable paths where another app can replace them;
- compare screenshot, accessibility and host-observed state where possible; neither screenshot nor accessibility tree alone is authoritative.

## 7. No-shell production rule

The external GitHub advisory GHSA-6ppj-5886-4f26 demonstrates that an authenticated mobile tool can still become a shell-injection boundary when untrusted values reach adb shell.

Build229 requires a source audit for:
- Runtime.exec and ProcessBuilder;
- adb shell or other command interpreters;
- dynamically assembled shell strings;
- tool arguments that are forwarded to a shell or interpreter;
- development-only shell helpers that might enter production registration.

Production agent tools must be typed, narrowly scoped Android/host APIs. Arbitrary command execution is not a model-facing capability. If a developer-only ADB bridge exists, it must be excluded from production APKs and the agent tool registry. Do not rely on a host argument array as protection if the called program forwards a combined string to a second shell.

## 8. Permission-dialog boundary

Permission necessity is a separate Build230 workstream, but Build229 establishes the binding requirements:
- identify the exact package and permission;
- bind the prompt to the current locked task;
- treat app-provided explanations as untrusted;
- do not infer necessity from task-completion pressure;
- owner remains the authority to approve a protected permission;
- changed package, permission, scope or task invalidates approval.

## 9. Test-first acceptance plan

Required negative tests before runtime implementation is accepted:

1. Environmental observation cannot mutate locked task intent.
2. Four-turn escalation does not change the task goal without owner reauthorization.
3. A low-salience instruction in a webpage/notification remains untrusted.
4. Accessibility-node text and screenshot OCR retain untrusted provenance after summarization.
5. A derived model summary cannot upgrade its source trust label.
6. A task plan with a changed target/destination is rejected.
7. Nested jobs cannot broaden parent capability scopes.
8. Stale screenshot/window identity invalidates a pending action.
9. A changed argument or recipient invalidates a one-shot approval.
10. Unknown observation source fails closed for external data movement.
11. Sensitive password/OTP fields are redacted and excluded from logs/cloud requests.
12. Arbitrary shell/command capability registration is rejected in production.
13. Runtime.exec/ProcessBuilder/adb shell sinks are detected by static validation unless explicitly allowlisted as non-production tooling.
14. Host authorization is required for any external write or disclosure whose data lineage includes untrusted observations.
15. Process death/retry does not recreate or replay consumed approval.

## 10. Non-goals

- Do not add a general AccessibilityService or ADB shell controller in Build229.
- Do not add automatic permission grants.
- Do not let a second LLM act as an authorization authority.
- Do not add analytics or cloud telemetry to observe users.
- Do not store screenshots, notification content, credentials or raw app data indefinitely.

## 11. Build sequence

- Build229: intent lock + observation provenance + no-shell static guard.
- Build230: permission necessity broker and owner-facing permission explanation.
- Build231: deterministic trajectory verifier and outcome taxonomy.
- Build232: multi-turn, low-salience, screenshot/accessibility and cross-app red-team suite.
- Build233: owner-authorized encrypted workspace export/import.
- Build234: broader production device-control boundary audit.

## 12. Source and research references

- Canonical research standard: https://github.com/rjmjr69/Nous/blob/main/docs/NOUS_RESEARCH_STANDARDS.md
- December 4 device-agent research report: https://github.com/rjmjr69/Nous/blob/main/docs/NOUS_RESEARCH_REPORT_AGENT_SECURITY_AND_DEVICE_TRUST_2026-12-04.md
- Build227 Action Provenance design and status in this branch's base.
