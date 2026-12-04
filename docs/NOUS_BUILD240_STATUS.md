# Build240 Status — Superseded Integration Experiment

**Branch:** `feature/build240-integrated-openrouter-backup-security`  
**Base:** Build239 / 1.10.193  
**Disposition:** Retained for audit/history; not a candidate and not merged.

## Findings
- Run #829 failed at a patcher preflight because MainActivity was checked under the agent package.
- Run #830 reached the Build240 backup-v4 patcher but failed because the full validator ran before the security/restore patcher.
- Run #832 applied the backup-v4 patcher, then failed with `ResearchWorkspaceStore restore method boundaries not found`.

The third failure identified the architectural mismatch: Build239 is based on Build235/237 and does not contain Build231's encrypted ResearchWorkspace persistence/portable restore methods. Build236's security/transaction patcher requires those methods.

## Corrective decision
Do not keep patching Build240 from the Build239 base. Build241 was created from verified Build236, which already contains the necessary encrypted workspace and transactional restore foundation. Build237 and Build239 OpenRouter patchers are ported onto Build241 in sequence.

No APK, test, or release acceptance is claimed for Build240.
