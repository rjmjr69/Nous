# Android Agent Bridge — implementation log

**Branch:** `feature/android-agent-bridge-20261212`  
**Base main:** `d4e5adbcf14ac20e2be0045ac2134fd35b4acea0`  
**Build number:** not assigned; no app source/version change yet.

## Current evidence
- Existing AppFunctions exposure policy and tests were merged previously (Build350 / PR #122).
- Existing AppFunctions 1.0.0 + KSP + testing dependency proof was merged previously (Build359 / PR #131).
- Existing MCP client dependency is already present.
- Existing NOUS tool registry includes free read-only `nous.web_search` and `nous.fetch_source_preview`.
- No generated AppFunction service or manifest registration is present in current main manifest.
- No Connected Apps preview enrollment or Gemini tester verification is claimed.

## This branch
- Adds the architecture, security contract, existing-foundation inventory, research sources, phased implementation sequence, tests and owner gates.
- No app runtime change in this initial commit.

## Next exact implementation action
Implement the API-36+ AppFunctions service adapter for the two existing read-only research tools, using the existing exposure policy and AgentToolRegistry/NousAgentToolRuntime. Add a default-off owner setting and enforce it both at metadata exposure and immediately before dispatch. Add AppFunctions test coverage and manifest registration only after the service compiles. Do not add a second MCP/agent framework or any new Android permissions without a separately reviewed justification.
