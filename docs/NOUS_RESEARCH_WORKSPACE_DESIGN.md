# NOUS Research & Engineering Workspace — Build207 Design

**Target:** NOUS 1.10.161 / versionCode 207  
**Branch:** `feature/build207-research-workspace`  
**Status:** Implementation staged; CI verification pending.

## Purpose

Provide an owner-controlled place to organize investigations, engineering work, decisions and source evidence. This is the first practical project-workspace layer for the broader capability-engineering loop; it is not yet an autonomous web crawler, code execution environment, or module installer.

## Existing-code research and reuse

- The app already uses SharedPreferences plus org.json for small, bounded local records (for example, trigger, memory, provider-account and conversation metadata). Build207 follows that established pattern and adds no runtime dependency.
- `SecureKeyVault.serializeWorkspaceData` already supports an allowlisted set of preference files in the encrypted System Backup. Build207 extends that existing allowlist with `nous_research_workspace` so project records participate in the current backup/restore path.
- `LocalCodeSandbox` was inspected. It deliberately supports only deterministic math, JSON formatting, hashing/encoding and basic statistics; it is not a general-purpose source-code sandbox. Build207 does not misrepresent it as one.
- The existing agent task executor and tool registry are app-owned execution foundations, but the research-project checklist is not wired to autonomous tool execution in this milestone.

## Data model

- **Project:** stable ID, title, goal/description, status, created/updated timestamps.
- **Research task:** project ID, title, objective, acceptance criteria, status and timestamps.
- **Evidence record:** project ID, source title, public HTTP(S) URL, source kind, notes, review state and capture timestamp.
- **Review states:** unreviewed, reviewed, conflicted and outdated. Saving a URL never marks it verified.

## Runtime behavior

- New Research item in the owner navigation; guest sessions remain restricted to Chat by the existing navigation guard.
- Create/select projects, add tasks and acceptance criteria, track task status, record source URLs and notes, mark evidence reviewed or conflicted, open a source link, and hand the current project context into Chat.
- Collection and field limits bound local storage. URL validation accepts only HTTP/HTTPS URLs with a host and rejects embedded credentials and non-web schemes.
- Malformed stored JSON fails closed to an empty workspace. Orphaned task/evidence records are discarded during normalization.
- The workspace uses app-private SharedPreferences. These records are not encrypted at rest by this feature; users must not put credentials or secrets in notes. Existing encrypted System Backup inclusion is separate from local-at-rest encryption.

## Explicit non-goals for Build207

- No automatic source retrieval or claim of independent source verification.
- No autonomous generated-code execution, network shell, arbitrary script runner, package installation or production module activation.
- No OAuth consent, special Android permission grant, paid service, or external side effect.
- No new third-party runtime dependency.

## Acceptance criteria

1. Research tab is visible to the owner and unavailable in guest mode.
2. Projects, tasks and source evidence survive process/app restart.
3. Evidence URL validation rejects file/javascript/credential-bearing URLs.
4. Collection limits and normalization reject orphaned records and bound stored content.
5. Malformed persisted JSON does not crash the app.
6. Existing encrypted System Backup includes and restores the research preference file through its established assistant-data restore path.
7. Build206 features, Free Only and owner-approval invariants remain covered by the complete regression suite.
8. Gradle compile and tests pass; Build207 debug APK is uploaded with size, SHA-256 and signing-certificate fingerprint.
9. Device test confirms Research navigation, persistence, source opening and backup/restore behavior.

## Follow-on work

- Add evidence retrieval through supported official web/search integrations, preserving URL, retrieval time, excerpt and provenance.
- Add conflict/outdated-source comparison and feasibility, licensing, cost, permission, privacy and device-impact scoring.
- Integrate project task plans with the existing bounded agent state machine and trusted dispatcher only after exact-action approval and verification remain app-enforced.
- Add an isolated engineering workspace and CI/security/supply-chain gate before any generated code can be promoted.
