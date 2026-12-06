from pathlib import Path
import sys

root = Path(sys.argv[1])
main = (root / "app/src/main/java/com/aetherai/app/MainActivity.kt").read_text()
policy = (root / "app/src/main/java/com/aetherai/app/data/NousAdaptiveWindowLayoutPolicy.kt").read_text()
tests = (root / "app/src/test/java/com/aetherai/app/data/NousAdaptiveWindowLayoutPolicyTest.kt").read_text()
gradle = (root / "app/build.gradle.kts").read_text()

for token in (
    "LocalConfiguration.current",
    "NousAdaptiveWindowLayoutPolicy.forWindow(",
    "NousAdaptiveNavigation(",
    "NavigationRail(",
    "adaptiveLayout.navigation == com.aetherai.app.data.NousNavigationLayout.BOTTOM_BAR",
    "NousAdaptiveContextInspector(",
    "actualProviderName",
    "actualModelId",
    "plannedRouteOrder",
    "eligibleRouteCount",
    "Copy diagnostics",
    "buildNousRouteDiagnostics("
):
    if token not in main:
        raise SystemExit("Build276 MainActivity invariant missing: " + token)

for token in (
    "COMPACT_WIDTH_DP = 600",
    "EXPANDED_WIDTH_DP = 840",
    "INSPECTOR_WIDTH_DP = 1200",
    "COMPACT_HEIGHT_DP = 480",
    "INSPECTOR_HEIGHT_DP = 600",
    "showContextInspector = width >= INSPECTOR_WIDTH_DP && height >= INSPECTOR_HEIGHT_DP"
):
    if token not in policy:
        raise SystemExit("Build276 adaptive window policy invariant missing: " + token)

for test_name in (
    "compactWindowUsesBottomNavigation",
    "compactHeightKeepsBottomNavigationEvenWhenWide",
    "mediumWindowUsesNavigationRailAtBreakpoint",
    "expandedWindowUsesPermanentDrawerAtBreakpoint",
    "contextInspectorRequiresLargeWidthAndEnoughHeight"
):
    if test_name not in tests:
        raise SystemExit("Build276 responsive layout test missing: " + test_name)

if "versionCode = 276" not in gradle or 'versionName = "1.10.230"' not in gradle:
    raise SystemExit("Build276 version stamp is incorrect.")
if 'implementation("androidx.compose.material3:material3-adaptive' in gradle:
    raise SystemExit("Build276 must not add a new adaptive runtime dependency.")
print("Build276 adaptive breakpoints, navigation modes, route transparency, tests and no-new-dependency invariant validated.")
