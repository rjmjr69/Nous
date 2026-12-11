# Build338 — typed Android capability permission broker foundation

**Date:** December 11, 2026  
**Branch:** security/build338-capability-permission-broker  
**Status:** Initial policy model and registry; not yet wired into all device executors or UI.

## Included
- Stable typed capability IDs and a central registry for current/planned Android capabilities.
- Explicit Android access class: normal permission, runtime permission, special Settings access, system-bound service, or owner-selected URI grant.
- Capability sensitivity, per-action approval, API floor, distribution review marker, rationale and exact permission/settings mapping.
- Separate owner grant states: deny, deny until, allow once, allow until, allow persistently.
- Pure evaluator requires Android access plus NOUS owner grant for sensitive capabilities.
- Temporary denials remain denied after their timer expires until the owner explicitly changes policy; expiration does not silently grant access.
- One-time grants are bound to one task and require atomic consumption before any side effect.
- Unit tests cover grant expiry, independent OS/NOUS policy, task binding, default deny and registry integrity.

## Not included yet
- No manifest permission is added.
- No Android permission is automatically requested or granted.
- No grant persistence or UI is included in this first slice.
- Device executors are not yet all routed through this evaluator; this is a policy foundation, not a completed security boundary.

## Next
Implement encrypted grant persistence, Android runtime/special-access status readers, the owner-facing permission center, and then enforce authorization centrally in every capability executor. Add tests proving denial at the final side-effect boundary.
