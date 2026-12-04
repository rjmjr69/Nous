# Build234 Status — Capability Explorer

**Target:** NOUS 1.10.188 / versionCode 234  
**Branch:** `feature/build234-capability-explorer`  
**Baseline:** Build229 / 1.10.183 / code 229  
**CI:** run #670 / ID 47272576757 — in progress at last check.

## Implemented in source patch
- Brought the integrated Build206 catalog patcher and catalog integration test into this branch.
- Added a read-only Capability Explorer entry inside the existing Explore screen; no new bottom-navigation item.
- Added owner-only/guest-hidden visibility policy.
- Added deterministic capability ordering and status/risk/cost/prerequisite display.
- Added a research-only chat draft for selected gap states; no install, permission grant, paid use, activation or tool execution.
- Added Build234 patcher and source validator.
- Added workflow trigger and patch/validation steps.

## Verification
- Local source patch has not yet been applied to a Build229 source archive in this session.
- CI run #670 is in progress; no compile/test/CodeQL/Lint/APK result is claimed yet.
- Physical Android acceptance remains pending.

## Remaining
- Resolve any CI patch/compile/test issues.
- Review the screen on device for legibility and minimalism.
- Extend Add-on Studio proposal admission and isolated test workflow separately; it is not implemented here.
- Add runtime negative tests for model attempts to change capability state or bypass approval as part of the later Add-on Studio/security integration.
