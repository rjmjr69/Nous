# NOUS Build 184 — Runtime Routing Diagnostics

- Carries the selected routing mode and exact planned provider/model order through ChatOptions into router execution events.
- Displays app-generated routing diagnostics on each assistant response: selected mode, eligible route count, planned order, actual provider/model, and failover status.
- Persists diagnostics with conversation messages.
- Fastest mode distinguishes measured latency from estimates and ranks unmeasured routes after measured routes.
- Adds a router integration test asserting actual emitted provider/model and route metadata.
- Version 1.10.138 (versionCode 184).
