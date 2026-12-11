# Build339 — adaptive agent attention planner

**Date:** December 11, 2026  
**Branch:** feature/build339-adaptive-attention-planner  
**Status:** Deterministic planner and unit tests; integration with durable task scheduler remains next.

## Product decision
NOUS must be proactive without remaining continuously active. The agent—not a fixed heartbeat—chooses whether to execute, prepare locally, request owner approval, defer to a meaningful deadline, or wait for an authorized event.

## Design
- Inputs are only signals already obtained through owner-authorized sources.
- Deterministic local policy ranks owner requests, deadlines, confidence, task cost, quiet hours, battery, charging and thermal state.
- High-confidence, non-consequential, local follow-ups may be prepared proactively without calling a cloud model.
- Consequential or approval-gated actions request owner approval before execution.
- Battery saver, low battery and thermal pressure defer non-urgent or network work.
- No authorized signal means event-driven waiting with no timer or periodic polling.
- A known deadline may become the next evaluation time; the planner never invents a polling interval.
- This planner does not read sensors, schedule work, execute actions, or call an LLM. It is a pure policy layer for the scheduler to consume.

## Research notes
Android recommends selecting the task API based on work type, using WorkManager for most deferrable persistent work, and avoiding foreground services where alternatives fit. JobScheduler can batch/defer work based on system conditions. Android 16 applies runtime quotas to background jobs started from foreground services. ML Kit's GenAI Agent API is currently a preview dependent on AICore Developer Preview and Gemini Nano support; AppFunctions is experimental and Android 16+ for system-level tool exposure. Neither should be a hard dependency for NOUS's independent agent runtime.

## Next integration
1. Persist authorized attention signals and their provenance.
2. Feed task journal, enabled owner schedules, notification listener events, and explicit user events into this planner—never scrape additional context by default.
3. Translate decisions to unique WorkManager one-time work or event-driven waiting; avoid periodic wakeups.
4. Add a local preparation queue and explicit owner review surface.
5. Measure actual energy costs and calibrate cost units on supported devices.
6. Device-test Doze, App Standby, Battery Saver, thermal throttling, owner-session expiry, and process death.
