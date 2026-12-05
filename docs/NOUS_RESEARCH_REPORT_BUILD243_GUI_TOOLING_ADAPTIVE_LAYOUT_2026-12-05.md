# Build243 Research Addendum — GUI Tooling Alternatives and Native Adaptive Android Layout

**Date:** 2026-12-05  
**Applies to:** GUI mockups only and future native adaptive implementation planning  
**Research standard:** `docs/NOUS_RESEARCH_STANDARDS.md`

## Question
Can NOUS continue exploring its owner-directed fluid, self-adjusting dark GUI without depending on a rate-limited mockup add-on, and what native Android implementation approach best supports responsive layouts?

## Search coverage
- Official Android Developers guidance for adaptive apps and Compose Material 3 Adaptive.
- Context7 documentation lookup for AndroidX Compose Material 3 Adaptive APIs and Robolectric SDK configuration.
- Official Penpot product, prototyping, self-hosting and open-source repository materials.
- Official tldraw SDK image-export documentation.
- Existing NOUS GUI research report, design direction, repository roadmap and build scripts.

## Findings

### 1. Native Android layout should be the final responsive implementation layer
**Verified fact:** Android's adaptive-app guidance describes width and height window-size classes and emphasizes that a window's size class can change while the app is running, including on split-screen and foldable devices. The documented width breakpoints are 600dp (compact→medium) and 840dp (medium→expanded). A device model alone is not a reliable proxy for the current app window size.

**Verified fact:** Android's Compose Material 3 Adaptive guidance provides `NavigationSuiteScaffold`, `ListDetailPaneScaffold` and `SupportingPaneScaffold`. The navigation suite can adapt between bottom navigation and a navigation rail based on the current window class/posture; pane scaffolds support one-pane compact layouts and multiple panes in expanded layouts.

**Implementation inference for NOUS:** keep the phone chat experience single-pane and uncluttered. On medium/expanded windows, allow supporting content (task details, research sources, document preview or capability panel) to appear beside chat only when useful. Keep the composer and current conversation as the primary task surface. Do not force a permanent dashboard on phones.

**Version caution:** the live documentation contains current APIs (including `currentWindowAdaptiveInfoV2`); do not copy current examples blindly into the project. The app's Compose BOM and dependency declarations must be checked first, then the exact selected library version and API signatures verified before dependency changes. No new dependency was added by this research note.

Sources:
- https://developer.android.com/develop/adaptive-apps/guides/get-started-with-adaptive-apps
- https://developer.android.com/codelabs/add-adaptive-layouts
- https://developer.android.com/reference/kotlin/androidx/compose/material3/adaptive/navigationsuite/NavigationSuiteScaffold.composable
- Context7 library: `/websites/developer_android_reference_kotlin_androidx_compose_material3` (high-reputation Android reference; current docs returned for NavigationSuiteScaffold and size classes).

### 2. Penpot is the strongest independent mockup fallback
**Verified fact:** Penpot describes itself as open source, supports browser/cloud and self-hosted deployments, offers interactive prototypes with flows, overlays and transitions, and exposes developer inspection for SVG/CSS/HTML. Its public repository identifies the project license as MPL-2.0. Penpot advertises a free cloud tier and free self-hosted professional tier; self-hosting requires Linux/Docker administration.

**Assessment:** Penpot is a credible long-term alternative if MagicPath usage limits interrupt work. It avoids making a paid or quota-limited add-on a critical dependency. It is not automatically the simplest phone-only workflow: self-hosting requires infrastructure and the cloud account workflow must be tested. Do not install or deploy anything without owner approval. First evaluate its browser prototype and export workflow using existing design access.

Sources:
- https://github.com/penpot/penpot
- https://penpot.app/code
- https://penpot.app/design/prototyping
- https://penpot.app/pricing/self-host

### 3. tldraw is useful for lightweight concept boards and image export
**Verified fact:** tldraw's SDK documentation describes exporting selections or whole pages to self-contained SVG and raster PNG/JPEG/WebP, with optional pixel-ratio scaling and background control. It can embed fonts and media in SVG exports.

**Assessment:** use tldraw for quick concept boards, screen-flow maps, layout-state maps and high-resolution handoff images. This is particularly useful when MagicPath is unavailable. Existing NOUS tldraw boards can remain the source of concept history; no existing board should be overwritten. The export API documentation is for the SDK and does not prove that every hosted board/account exposes the same export controls.

Source:
- https://tldraw.dev/sdk-features/image-export

### 4. GUI exploration must remain independent of application code
**Owner requirement:** the GUI direction is mockup-only until explicitly approved. No production GUI commits, no changes to app source screens and no merging mockup artifacts into the Android build.

Proposed low-dependency workflow:
1. Maintain a design brief and screen-state matrix in repository documentation.
2. Use existing tldraw boards for fast low-fidelity structure and interaction flow.
3. Use Penpot as the open-source, interactive prototype alternative if available and convenient.
4. Use MagicPath when available, but do not make it a blocker.
5. For implementation readiness, translate the approved concept into a separate Compose design specification, not production code.
6. Only after owner approval, create a separate GUI implementation branch and run screenshot/accessibility/window-size tests before proposing integration.

## Build243 CI finding
Build243 run #843 passed patch and validator steps but failed in the new Robolectric test class during SDK selection. Existing app compileSdk is 37; the default Robolectric SDK selection was unsupported in the runner's configured Robolectric environment. The test was pinned explicitly to API 35 using `@Config(sdk = [35])`, consistent with Robolectric's documented SDK configuration mechanism. The validator was updated to require that pin. Run #845 exposed a syntax error in the validator assertion placement; this was repaired. Run #846 is the verification run for the repaired validator and test configuration. Do not report Build243 as passed until #846 finishes and the unit tests/APK outputs are checked.

## Counterevidence and limitations
- Penpot's self-hosting option is open source but is not zero-effort; Docker/Linux administration is required.
- tldraw's SDK export docs do not prove the hosted workspace can be programmatically exported from this session.
- Compose adaptive docs are current and may reference APIs newer than the project's installed Compose dependency versions.
- A mockup's ability to depict adaptive states does not prove the Android app can meet performance/accessibility targets; device tests remain required.

## Implementation impact
- Keep mockups in design tools and docs only.
- Add a native adaptive-layout work item to the roadmap with exact dependency/version compatibility review before coding.
- Test compact/medium/expanded window classes and dynamic resize/split-screen changes.
- Preserve dark premium NOUS visual direction, owner-selected mood/presentation controls, truthful activity states, reduced motion and accessibility.
- Do not let personalization affect permissions, provider eligibility, Free Only or owner approvals.

## Confidence
- High for documented Android adaptive concepts and Penpot/tldraw advertised capabilities.
- Medium for Penpot's practical fit to NOUS's current phone-first workflow until the actual browser workflow is tested.
- Medium for API compatibility until the installed Compose BOM and exact artifact versions are checked.
- High that MagicPath must not be a single point of failure for design exploration.

## Follow-up
- Compare current app Compose BOM against Compose Material 3 Adaptive release compatibility.
- Evaluate Penpot browser/cloud on the owner's available mobile workflow; no self-hosting required for initial evaluation.
- Export one existing tldraw concept board to SVG/PNG when the board is accessible, preserving the original.
- Add screenshot tests for compact, medium and expanded windows after the owner approves production GUI implementation.
