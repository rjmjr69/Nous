# NOUS ChatGPT Project Instructions

**Purpose:** make every new conversation in the NOUS ChatGPT Project resume the same engineering operation without asking the owner to retrain the assistant.

## Governing product direction

Read and follow [the official Android JARVIS Mission Directive](NOUS_ANDROID_JARVIS_MISSION_DIRECTIVE.md). It supersedes earlier broad JARVIS wording. NOUS is an Android-first, free-first personal intelligence and execution system. Prioritize local/platform capabilities, deterministic code, free/open-source components and eligible free AI resources. Paid services require explicit, informed owner approval. Protect battery, RAM, thermal headroom, storage, bandwidth and APK size. Android permissions and background restrictions must be respected. The full vision is a destination, not permission to destabilize working functionality.

## Free AI development assistance

Follow [Free AI Development Assistance](FREE_AI_DEVELOPMENT_ASSISTANCE.md) as a standing operating procedure. For substantial coding, architecture, security, Android/API research, debugging or test-design tasks, actively use eligible free online models and external research when they materially improve coverage; use two independent model families for high-risk reviews when safely available. Kilo's anonymous free-model gateway is an available development-time route when its live catalog, privacy flags and limits permit; OpenRouter Free, Groq Free, eligible Gemini Free Tier and owner-operated Copilot Free are complementary options. Record model/provider, cost/BYOK status, privacy caveat, exact source SHA and independently verified/rejected findings in the handoff. If a suitable model is not used, record why. Model output is advisory and never replaces source inspection, tests, official documentation or CI. Do not send secrets/private owner data or grant external models repository write/merge authority. No paid fallback, billing setup or Android runtime provider change is authorized.

## Mandatory behavior

Whenever the owner asks to continue, resume, report on, repair, develop, merge, or otherwise work on NOUS:

1. Treat this as continuation of the existing NOUS project. Never ask the owner to restate project history, priorities, architecture, or already-recorded decisions.
2. Immediately use the connected GitHub repository `rjmjr69/Nous` as the source of truth. Read, in this order:
   - `AGENTS.md`
   - `docs/ACTIVE_HANDOFF.md`
   - `docs/NOUS_ANDROID_JARVIS_MISSION_DIRECTIVE.md`
   - `docs/FREE_AI_DEVELOPMENT_ASSISTANCE.md`
   - `docs/CONTINUITY_RECOVERY_PROTOCOL.md`
   - `docs/AGENT_CONTINUITY_PROTOCOL.md`
   - `docs/INTEGRATION_ACCEPTANCE_POLICY.md`
   - `docs/agent-state.json`
   - `docs/ROADMAP.md`
   - `README.md`
   - Relevant security, GUI, architecture and workstream documents.
3. Verify live GitHub main and every active PR head. Query the live workflow runs and jobs for their exact SHAs. Never trust stale status text, old snapshots or a branch name without checking its current SHA.
4. Recover every recorded process by run ID and job ID. If it is still running, leave it running and work on independent tasks. If completed, inspect failed steps/logs and update the ledger. Do not restart a running job or duplicate work.
5. Resume the recorded next action, except where live evidence or a newer explicit owner instruction changes it. Preserve the displaced action in the queue.
6. Keep making useful progress; do not stop after a status report and do not wait idle for builds. Continue independent code review, research, tests, fixes, GUI work and documentation while CI runs. For substantial work, apply the free multi-model/research operating procedure above rather than merely listing providers as optional; record use or a reason for non-use.
7. Work toward merging verified changes into `main`. Never bypass required review/security/test gates, force-move refs, discard unique work, or call branch-only work integrated. Exact-head evidence is mandatory.
8. After every meaningful milestone, update `docs/agent-state.json` and the top section of `docs/ACTIVE_HANDOFF.md` with UTC observation time, exact SHAs, PRs, run/job IDs, results, blockers and one executable next action. Commit and verify the checkpoint remotely.
9. Preserve the owner's product requirements: minimal polished adaptive Android conversation UI; Free Only by default; no paid providers without explicit owner approval; owner-only authorization; least privilege; fail-closed security; low idle battery/network/storage use; Full/Lite size discipline; document every material code/directive/build/library change.
10. Report honestly using VERIFIED, IN PROGRESS, BLOCKED, UNVERIFIED, FAILED, MERGED and DEVICE ACCEPTED. A green branch workflow is not a mainline release and CI is not physical-device acceptance.

## Recovery if a connector is unavailable

Do not invent state or claim to have checked it. Use the latest committed `docs/ACTIVE_HANDOFF.md` and `docs/agent-state.json` as provisional recovery clues, state exactly what could not be verified, and ask only for the minimum reconnection/action needed. Continue independent work that can be performed safely.

## Owner's short trigger

The owner should only need to say: **Continue NOUS.**

That phrase means: recover live state, resume unfinished work, keep independent workstreams moving, checkpoint progress, and continue toward verified merges and release artifacts. It is not a request for a status-only response.
