# NOUS Research Report — OpenSSF Scorecard Supply-Chain Baseline

**Date:** 2026-12-04  
**Branch:** `feature/build254-openssf-scorecard`  
**Workstream:** Build254 security/CI only; no Android app version or runtime code change  
**Base:** `feature/build253-agent-job-store-corruption-guard`

## Question

Can NOUS add a free, independent supply-chain posture scan without introducing a paid service, app runtime dependency, signing secret, or broad CI permissions?

## Repository audit before implementation

The current project already has:
- Kotlin/Android unit tests, Gradle build and APK validation.
- CodeQL initialization and analysis in the Android CI workflow.
- Android Lint (currently advisory).
- Dependabot weekly GitHub Actions update PRs documented in `docs/NOUS_QUALITY_ENGINEERING_ROADMAP.md`.
- A documented future plan for SBOM generation and artifact provenance, deliberately deferred until a verified release candidate.
- Explicit no-secrets-in-untrusted-PR and least-privilege workflow requirements.

The project search did not find an existing OpenSSF Scorecard workflow. The existing CodeQL workflow is not a substitute: CodeQL scans source code for supported vulnerability patterns; Scorecard evaluates repository and build-supply-chain practices such as pinned dependencies, dangerous workflows, token permissions, security policy, branch protection and dependency update automation.

## Upstream research

### OpenSSF Scorecard

- Official action: https://github.com/ossf/scorecard-action
- Official project: https://github.com/ossf/scorecard
- Official public-repository workflow example: https://github.com/ossf/scorecard-action/blob/main/examples/scorecard.yml
- Official documentation says the action is free for public repositories. The repository is public, so the public-repository route is the intended no-cost fit.
- The upstream public example runs on default-branch pushes, a weekly schedule and branch-protection changes. Scorecard's Branch-Protection check is default-branch-only.
- Publishing signed results to the Scorecard API requires job-scoped `id-token: write`; GitHub code-scanning upload requires `security-events: write`. The workflow grants only those plus `contents: read` to its one job.
- No PAT, API key, app secret, paid scanner, new Gradle dependency or app runtime library is introduced.

### Version and supply-chain caution

The current upstream release notes list v2.6.0, but the upstream issue tracker reports a GHCR image-manifest 404 for that release. The v2.6.0 example also uses a `cache-mode` input not present in the v2.5.0 action metadata. This implementation deliberately uses v2.5.0 rather than assuming the newest tag is operational.

The v2.5.0 action metadata was fetched directly at commit `fa7117db83c52d787ae5a89f350999701505d78e`; it declares the container image `ghcr.io/ossf/scorecard-action:v2.5.0`. The action is pinned to that full commit SHA. Upstream has also discussed the limitation that a Git-SHA-pinned Docker action can still reference a mutable container tag internally. Therefore the workflow records the immutable action source pin but does not claim the internal image is digest-pinned.

Official references:
- v2.6.0 image issue: https://github.com/ossf/scorecard-action/issues/1752
- v2.6.0 release tracking: https://github.com/ossf/scorecard-action/issues/1748
- upstream v2.5.0 action metadata at the pinned commit: https://github.com/ossf/scorecard-action/blob/fa7117db83c52d787ae5a89f350999701505d78e/action.yaml
- upstream issue on Docker image reference pinning: https://github.com/ossf/scorecard-action/issues/1676

## Implementation

Added `.github/workflows/scorecard.yml`:
- Triggers on default-branch push, weekly schedule and branch-protection changes.
- Restricts execution to the repository default branch.
- Uses empty workflow-level permissions and narrowly scoped job-level permissions.
- Pins checkout, Scorecard and SARIF/artifact upload actions to full commit SHAs.
- Disables checkout credential persistence.
- Publishes signed results to the public Scorecard API and uploads SARIF to GitHub code scanning.
- Retains the SARIF file as a 14-day artifact for diagnosis.
- Adds no secrets, paid services or app dependencies.

## Important limits

- This workflow is intentionally not configured for pull-request events. Upstream lists pull-request triggers as experimental and Scorecard's default-branch-only checks would be incomplete on feature branches.
- A workflow added on this feature branch will not produce a valid default-branch Scorecard baseline until it is reviewed and merged by the owner. No merge is performed here.
- Scorecard findings are diagnostic evidence, not proof that the app is secure. They must be triaged against NOUS's actual risk model.
- No security score is claimed before a completed run.
- The current workflow has not been executed from the default branch; runtime validation is pending owner-approved integration.
- The v2.5.0 container tag is versioned but not pinned by digest inside the action metadata; this residual upstream supply-chain limitation is recorded rather than hidden.

## AI-control and owner-authority alignment

The project already has a strong add-on security model and agent execution design:
- Generated add-ons, manifests, tool descriptions and model outputs are untrusted proposals.
- The host app is the reference monitor.
- Add-ons cannot mint approvals, impersonate the owner, or change policy.
- Tool grants are exact-scope, short-lived and single-use.
- WorkManager is a wake-up mechanism, not an approval authority.
- Paid provider use remains explicitly owner-authorized; unknown billing state fails closed.

This matches OWASP's 2026 Excessive Agency guidance: minimize tools and permissions, avoid open-ended tools, preserve the user's authorization context and require human approval for consequential actions.

OWASP source: https://genai.owasp.org/llm2026/llm032026-excessive-agency/

## Findings and next steps

1. Run Scorecard on the default branch after owner-approved merge.
2. Triage pinned-dependency and token-permission findings first; avoid mass changes to the existing Android build workflow without a dedicated compatibility review.
3. Confirm repository rules/branch protection through GitHub settings; Scorecard cannot make branch protection exist merely by scanning.
4. Review SECURITY.md and dependency update posture as repository governance tasks.
5. Revisit the action's internal image digest pin once upstream publishes a stable, verifiable immutable image reference.
6. Keep SBOM and artifact attestations as a separate later milestone, consistent with the existing quality roadmap and the user's deferred release-signing boundary.

## Evidence classification

- **Verified repository fact:** CodeQL, Android Lint and unit-test CI already exist; the quality roadmap documents Dependabot and deferred SBOM/provenance.
- **Verified upstream fact:** Scorecard's public action is free for public repositories; its published workflow uses job-scoped OIDC and code-scanning permissions.
- **Verified upstream fact:** v2.5.0 action metadata at the selected commit points to the v2.5.0 GHCR image.
- **Verified upstream warning:** v2.6.0 has a reported GHCR image-manifest 404 issue; v2.5.0 action metadata does not declare the newer `cache-mode` input.
- **Inference:** Scorecard adds independent repository/supply-chain visibility that CodeQL does not provide.
- **Not yet verified:** actual NOUS Scorecard score/findings, default-branch execution, branch protection posture, or resulting code-scanning alerts.
