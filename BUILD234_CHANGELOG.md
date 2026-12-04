# Build234 Changelog

## 1.10.188 / versionCode 234 — Capability-Aware Task Planning
- Integrates Build206's deterministic capability catalog and gap resolver into the Build229 trusted-intent source line.
- Derives capability state from host registry availability and actual handler registration.
- Adds cost, connection and permission metadata to tool specifications.
- Task-plan validation now reports the specific capability gap.
- Paid capability resolution consults the host-owned paid-use authorization callback; default deny remains.
- Preserves Build229 trusted intent and observation lineage.
- No production Capability Explorer UI, module activation or new permissions in this build.
