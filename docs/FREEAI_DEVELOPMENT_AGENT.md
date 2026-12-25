# FreeAI development assistance — advisory-only policy

**Current boundary:** FreeAI may be used only as an independent advisory reviewer when the owner deliberately supplies a sanitized, limited source excerpt or a written question. Do not connect FreeAI to the NOUS GitHub repository, provide repository credentials, create a write-enabled integration, or authorize an agent to push branches or open PRs.

## Safe workflow

1. Prepare a minimal packet containing only the specific non-sensitive code excerpt, error message, or design question needed.
2. Remove secrets, tokens, private URLs, user records, device identifiers, signing details, and unrelated source.
3. Ask for ranked findings, reasoning, and test suggestions only. The agent must not edit, commit, merge, or access connected accounts.
4. Independently verify every suggestion against the current repository and project policy. Treat external output as untrusted advice, not authority.
5. Apply any accepted change inside the normal NOUS branch/CI/review workflow, with regression tests and documentation.

## Prohibited

- No GitHub OAuth/App connection, personal access token, repository clone, or repository-scoped write permission for FreeAI.
- No repository secrets, signing keys, keystores, credentials, owner data, private conversation history, or production artifacts.
- No direct push, branch creation, PR creation, merge, release publication, or workflow execution by an external agent.
- Do not treat free pricing as a privacy guarantee. A model provider may receive prompts and outputs and may retain or use inputs under its own terms.

## NOUS provider integration is separate

The in-app FreeAI device authorization is a model-provider connection only. It does not grant GitHub access. Provider prompts and outputs must remain subject to NOUS's data-egress and owner-consent rules. Free Only is a billing constraint, not a privacy or data-sharing approval.

## Review deliverable

Return only: the question reviewed, the sanitized excerpt scope, ranked findings, supporting reasoning, and suggested regression tests. No source edits or repository actions.
