# NOUS research note — ChatGPT Dots (December 2, 2026)

## Official announcement

OpenAI announced a global expansion of Dots to ChatGPT Plus and expanded availability across Pro, Business Standard, Business Premium and Enterprise. The Plus rollout is gradual. The announcement lists persistent proactive responsibilities, connected Google/Microsoft/iCloud email and calendars, Google Drive, task activity visibility, access through ChatGPT/Slack/text and additional channels, and Wallet-supported purchases with user approval for eligible US Plus/Pro users. It also describes upcoming email-address and meeting support. See the [official announcement](https://openai.com/index/bringing-dots-to-more-people-in-chatgpt/).

The [official Dots system card](https://deploymentsafety.openai.com/expanding-dots-to-chatgpt-plus) describes each Dot's cloud computer/browser, recurring work, cross-channel follow-up and delegation to subagents, alongside evaluations of whether it stays within user authorization. The [Help Center setup article](https://help.openai.com/en/articles/20001530-getting-started-with-your-dot) says Plus rollout is gradual and explains that a Dot can progress on a project between conversations using its own computer and connected apps, while the user chooses what it may do and can pause it.

## What NOUS should learn

1. **Persistent responsibilities:** jobs survive process restarts and chat boundaries; the owner can inspect and redirect them.
2. **Proactive but opt-in monitoring:** monitor user-selected events and deadlines with bounded frequency, battery/network budgets, quiet hours and pause/disable controls.
3. **Activity center:** show active, queued, paused, blocked, awaiting approval and completed jobs; include recent actions, outputs, evidence and verification state.
4. **Connected-app context:** Gmail, Drive, Calendar and other connectors expose explicit scopes, consent lifecycle, last sync and data-handling disclosures.
5. **Cross-channel reachability:** start with Android notifications and app UI; add SMS/other channels only with explicit OS and owner permission.
6. **Delegation:** later allow bounded specialist subagents to research or draft, but require parent-task review, common permission gates and a single owner approval ledger.
7. **Visible controls:** pause, cancel, delete and review tasks; explain what the assistant is watching and why.

## NOUS-specific constraints

- The owner currently uses ChatGPT Free. OpenAI's announcement does not list Free for Dots; Plus rollout is gradual. Treat Dots as a product benchmark, not an available user capability or integration dependency.
- NOUS remains free-first, local-first and lightweight. Do not require a paid cloud computer, paid model or always-on server for the core job manager.
- The model proposes; the Android app enforces permissions and dispatch. A subagent cannot authorize itself.
- Sending messages, sharing files, deleting data, purchases, account changes and other consequential actions require explicit, specific owner confirmation.
- Web pages, email, documents and tool output are untrusted inputs and cannot override app policy.
- Every task must record what it did, what evidence supports the result, what remains uncertain and whether the result was independently verified.

## Implementation sequence

1. Durable local job store and state machine (queued/running/paused/blocked/awaiting approval/completed/failed/cancelled).
2. Activity center and task event log, including pause/cancel and result review.
3. Opt-in monitor scheduler with resource budgets and notification controls.
4. Typed connector catalog and incremental OAuth; read-only operations first.
5. Approval ledger and post-action verification.
6. Bounded specialist subagents after deterministic permission and dispatch gates are proven.

Build208 addresses the research evidence foundation, not the entire Dots-like roadmap. See [NOUS roadmap](NOUS_UNIVERSAL_ASSISTANT_ROADMAP.md) and [capability engineering design](NOUS_CAPABILITY_ENGINEERING_DESIGN.md).
