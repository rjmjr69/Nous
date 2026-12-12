# Build240 Status — Superseded Integration Experiment

Branch: `feature/build240-integrated-openrouter-backup-security`  
Base: Build239 / 1.10.193  
Disposition: retained for audit/history; not a candidate and not merged.

- Run #829 failed at a patcher preflight because MainActivity was checked under the agent package.
- Run #830 reached the backup-v4 patcher but failed because the full validator ran before the security/restore patcher.
- Run #832 applied the backup-v4 patcher, then failed with `ResearchWorkspaceStore restore method boundaries not found`.

The third failure identified the architectural mismatch: Build239 is based on Build235/237 and does not contain Build231's encrypted ResearchWorkspace persistence/portable restore methods. Build236's security/transaction patcher requires those methods.

Corrective decision: use verified Build236 as the base for Build241, then port Build237 and Build239 OpenRouter patchers in sequence. Do not continue implementation on Build240 or merge it. No APK/test/release acceptance is claimed.
