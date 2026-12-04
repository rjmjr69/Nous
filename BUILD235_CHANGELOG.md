# Build235 Changelog

## 1.10.189 / versionCode 235 — Capability-Aware Task Planning
- Integrates Build206's deterministic capability catalog and gap resolver with Build229 trusted task planning.
- Host registry derives capability state from availability and actual handler registration.
- Adds cost, connection and permission metadata.
- Task-plan validation reports the specific capability gap.
- Paid-use resolution consults the host-owned authorization callback; default deny.
- Preserves Build229 trusted intent and observation provenance.
- No production Capability Explorer UI, permission grant or module activation.


## Additional security refinement
- Unpriced capabilities now default to UNKNOWN rather than FREE.
- Built-in NOUS-owned research tools declare FREE explicitly.
- Added a regression proving UNKNOWN-cost capability requires explicit owner authorization.
