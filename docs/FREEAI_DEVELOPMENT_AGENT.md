# FreeAI development-agent workflow for NOUS

**Purpose:** Use FreeAI as an additional independent coding and test-review agent, alongside the existing NOUS development process.

## Owner connection required

1. Open [FreeAI](https://www.freeai.com/) and sign in.
2. In FreeAI, connect the GitHub account and explicitly authorize only the `rjmjr69/Nous` repository if repository-scoped access is offered.
3. Do not connect unrelated repositories.
4. Confirm the GitHub connection is visible in FreeAI before assigning any work.

FreeAI's browser coding agent works in a cloud copy of a connected repository and can run tests and prepare a draft pull request. This connection is separate from NOUS's in-app FreeAI model-provider authorization. The in-app device flow does not grant GitHub repository access.

## Agent operating boundaries

- Work only on a new, isolated branch named `freeai/<short-task>`.
- Do not push directly to `main`, `integration/build394-validation`, or an existing active feature branch.
- Open draft pull requests only; never merge.
- Do not modify signing configuration, keystores, passwords, GitHub Actions secrets, OAuth client secrets, or release credentials.
- Do not alter Build380, its artifacts, package identity, signing identity, or owner-tested installation.
- Do not delete branches, tags, artifacts, workflow runs, or project files.
- Do not change application permissions, owner authorization, tool execution policy, data-egress rules, or Free Only policy without a separate review.
- Never commit credentials, user data, personal records, or copied secrets.
- Do not upload private user data, credentials, signing material, proprietary project material, or full conversation histories to a model provider. FreeAI's privacy policy says model providers receive prompts and some may train on them; use only the minimum non-sensitive source needed for a task.
- Every proposed change must include tests and a concise report listing changed files, test commands, exact results, risks, and commit SHA.

## Initial safe tasks

1. Review Build395 FreeAI provider/device-flow changes for correctness and security; report findings without editing.
2. Generate missing unit tests for FreeAI device authorization and strict Free Only model allowlisting.
3. Independently review the current NOUS build failures and propose minimal isolated fixes; do not edit Build380 or signing configuration.

## Integration gate

ChatGPT/maintainer review is required for every returned diff. Run the repository's exact-head Full and Lite tests, lint, R8, APK assembly, process-death checks, docs hygiene, and supply-chain validation. Device acceptance is separate. Green CI is not permission to merge.

## Provider behavior

NOUS uses only the documented FreeAI free Auto model IDs in Free Only mode:
- `auto/chat:free`
- `auto/coding:free`
- `auto/reasoning:free`

The model catalog and actual response model may change with availability. Record actual model metadata when present. Function calls remain proposals only; NOUS validates schemas and authorization before any tool execution.
