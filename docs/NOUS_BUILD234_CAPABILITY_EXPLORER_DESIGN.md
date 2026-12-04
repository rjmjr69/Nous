# Build234 — Owner-facing Capability Explorer

**Target:** NOUS 1.10.188 / versionCode 234  
**Branch:** `feature/build234-capability-explorer`  
**Baseline:** CI-verified Build229 / 1.10.183 / code 229  
**CI:** run #670 / 47272576757 — in progress at document creation.

## Purpose

Turn the existing Build206 capability catalog and deterministic gap analyzer into a useful owner-facing inventory without inventing another capability engine or adding a seventh bottom-navigation item. The Explorer appears as a card inside the existing Explore screen and opens a focused full-screen view.

## Existing code reused

- `CapabilityDescriptor`, `CapabilityState`, `CapabilityRisk`, `CapabilityCost`, `CapabilityGapAnalyzer` and `CapabilityProposal` from Build206.
- Build206's integrated `AgentToolRegistry.capabilityCatalog()`, `resolveCapability()` and `resolveToolCapability()` additions, including actual handler-availability checks.
- Build229 trusted task-intent and observation-provenance boundary.
- Existing Explore tab and Compose/Material components.

The Build206 integration patcher and its catalog integration tests were brought forward from the CI-verified Build206 feature branch. This avoids using the earlier incomplete Build206 patcher that copied only the analyzer without connecting the catalog to the registry.

## User experience

- A quiet "Capability Explorer" card is placed within Explore; no new bottom-navigation destination.
- The screen is available only while the owner is unlocked and not in guest mode.
- It displays registered capabilities in a deterministic order, with ready items first.
- Each entry shows state, description, risk, cost, required connections and required permissions.
- The screen is a read-only inventory. It cannot update capability availability, grant permissions, activate paid services, install modules or execute tools.
- A "Research this gap" shortcut is offered only for temporarily unavailable, alternative-available, needs-module and needs-implementation states.
- The shortcut creates a chat draft asking NOUS to research legitimate alternatives, existing tools, APIs, open-source options, licensing, permissions, privacy, cost, risk and maintenance. It explicitly prohibits installation, activation, permission grants, paid use and execution. The owner must review and send the draft.

## Security boundaries

- Capability state is derived from app-owned registry metadata and real handler availability. Model output cannot mark a capability ready.
- Paid and unknown-cost routes remain unavailable without separate explicit owner authorization.
- Blocked-by-policy/law and not-feasible states do not get a research shortcut.
- Owner/guest gating is repeated in the pure presentation policy; the UI is not the authorization system.
- No install, enable, connect-account, permission grant, approval grant or paid call is implemented in this build.
- Add-on Studio admission and execution remain separate future work. CapabilityProposal remains a reviewable proposal, not an executable install request.

## Implementation files

- `ci/patch_build206.py` — updated integrated Build206 catalog patcher.
- `ci/build206/CapabilityCatalogIntegrationTest.kt` — retained catalog integration tests.
- `ci/build234/CapabilityExplorerPolicy.kt` — owner-only, read-only display and research prompt policy.
- `ci/build234/CapabilityExplorerPolicyTest.kt` — owner/guest, ordering, blocked-state and research-only tests.
- `ci/patch_build234.py` — version and Compose UI patcher.
- `ci/validate_build234.py` — source/security validator.
- `.github/workflows/build.yml` — Build234 branch trigger, patcher and validator steps.

## Acceptance criteria

1. Registry catalog contains only app-registered tools and accurately distinguishes missing handlers from ready handlers.
2. Owner can inspect state, risk, cost and prerequisites in Explore.
3. Guest and locked sessions cannot view the capability inventory.
4. Catalog order is deterministic.
5. Research shortcut creates a draft only and cannot install, enable, grant, authorize or execute.
6. Paid/unknown cost is not represented as free or ready.
7. Blocked and not-feasible capabilities have no research shortcut.
8. Build206 integration and Build234 UI policy tests pass.
9. Full Kotlin/Android CI, CodeQL, Android Lint and artifact validation pass.
10. Real-device acceptance verifies owner/guest visibility and the Explore-to-draft flow.

## Known limitations

- The screen is an inventory, not a full capability-management console.
- It does not install or update add-ons.
- It does not show arbitrary OS permissions or service account connection status beyond what the registered tool metadata supplies.
- The research shortcut is a prefilled draft; it does not autonomously start a job.
- Build234 does not complete Add-on Studio's isolated generation/admission/runtime pipeline.
