from pathlib import Path
import sys

root = Path(sys.argv[1])
app = root / "app"
main_path = app / "src/main/java/com/aetherai/app/MainActivity.kt"
gradle_path = app / "build.gradle.kts"
policy_path = app / "src/main/java/com/aetherai/app/data/NousAdaptiveWindowLayoutPolicy.kt"
test_path = app / "src/test/java/com/aetherai/app/data/NousAdaptiveWindowLayoutPolicyTest.kt"

for path in (main_path, gradle_path):
    if not path.is_file():
        raise SystemExit(f"Build276 required source missing: {path}")

main = main_path.read_text()
gradle = gradle_path.read_text()

if "versionCode = 272" in gradle and 'versionName = "1.10.226"' in gradle:
    gradle = gradle.replace("versionCode = 272", "versionCode = 276", 1)
    gradle = gradle.replace('versionName = "1.10.226"', 'versionName = "1.10.230"', 1)
elif "versionCode = 276" not in gradle or 'versionName = "1.10.230"' not in gradle:
    raise SystemExit("Build276 requires verified Build272 source (1.10.226 / 272).")

policy_source = """package com.aetherai.app.data

/** Pure window-size policy. Width and height describe the current app window, not device identity. */
enum class NousNavigationLayout { BOTTOM_BAR, RAIL, DRAWER }

data class NousAdaptiveLayoutSpec(
    val navigation: NousNavigationLayout,
    val showContextInspector: Boolean
)

object NousAdaptiveWindowLayoutPolicy {
    const val COMPACT_WIDTH_DP = 600
    const val EXPANDED_WIDTH_DP = 840
    const val INSPECTOR_WIDTH_DP = 1200
    const val COMPACT_HEIGHT_DP = 480
    const val INSPECTOR_HEIGHT_DP = 600

    fun forWindow(widthDp: Int, heightDp: Int): NousAdaptiveLayoutSpec {
        val width = widthDp.coerceAtLeast(0)
        val height = heightDp.coerceAtLeast(0)
        val navigation = when {
            width < COMPACT_WIDTH_DP || height < COMPACT_HEIGHT_DP -> NousNavigationLayout.BOTTOM_BAR
            width < EXPANDED_WIDTH_DP -> NousNavigationLayout.RAIL
            else -> NousNavigationLayout.DRAWER
        }
        return NousAdaptiveLayoutSpec(
            navigation = navigation,
            showContextInspector = width >= INSPECTOR_WIDTH_DP && height >= INSPECTOR_HEIGHT_DP
        )
    }
}
"""
if policy_path.exists():
    if policy_path.read_text() != policy_source:
        raise SystemExit("Build276 adaptive policy already exists with different content.")
else:
    policy_path.parent.mkdir(parents=True, exist_ok=True)
    policy_path.write_text(policy_source)

test_source = """package com.aetherai.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NousAdaptiveWindowLayoutPolicyTest {
    @Test fun compactWindowUsesBottomNavigation() {
        assertEquals(NousNavigationLayout.BOTTOM_BAR, NousAdaptiveWindowLayoutPolicy.forWindow(599, 900).navigation)
    }

    @Test fun compactHeightKeepsBottomNavigationEvenWhenWide() {
        assertEquals(NousNavigationLayout.BOTTOM_BAR, NousAdaptiveWindowLayoutPolicy.forWindow(900, 479).navigation)
    }

    @Test fun mediumWindowUsesNavigationRailAtBreakpoint() {
        assertEquals(NousNavigationLayout.RAIL, NousAdaptiveWindowLayoutPolicy.forWindow(600, 480).navigation)
        assertEquals(NousNavigationLayout.RAIL, NousAdaptiveWindowLayoutPolicy.forWindow(839, 700).navigation)
    }

    @Test fun expandedWindowUsesPermanentDrawerAtBreakpoint() {
        assertEquals(NousNavigationLayout.DRAWER, NousAdaptiveWindowLayoutPolicy.forWindow(840, 700).navigation)
    }

    @Test fun contextInspectorRequiresLargeWidthAndEnoughHeight() {
        assertFalse(NousAdaptiveWindowLayoutPolicy.forWindow(1199, 900).showContextInspector)
        assertFalse(NousAdaptiveWindowLayoutPolicy.forWindow(1200, 599).showContextInspector)
        assertTrue(NousAdaptiveWindowLayoutPolicy.forWindow(1200, 600).showContextInspector)
    }
}
"""
if test_path.exists():
    if test_path.read_text() != test_source:
        raise SystemExit("Build276 adaptive policy tests already exist with different content.")
else:
    test_path.parent.mkdir(parents=True, exist_ok=True)
    test_path.write_text(test_source)

import_anchor = "import com.aetherai.app.data.DeviceCapabilities\n"
if "import com.aetherai.app.data.NousAdaptiveWindowLayoutPolicy" not in main:
    if import_anchor not in main:
        raise SystemExit("Build276 MainActivity import anchor missing.")
    main = main.replace(import_anchor, import_anchor + "import com.aetherai.app.data.NousAdaptiveWindowLayoutPolicy\n", 1)

scaffold_anchor = """    Scaffold(
        modifier = Modifier.fillMaxSize(),"""
scaffold_new = """    val adaptiveWindowConfig = androidx.compose.ui.platform.LocalConfiguration.current
    val adaptiveLayout = NousAdaptiveWindowLayoutPolicy.forWindow(
        adaptiveWindowConfig.screenWidthDp,
        adaptiveWindowConfig.screenHeightDp
    )

    Scaffold(
        modifier = Modifier.fillMaxSize(),"""
if scaffold_anchor in main:
    main = main.replace(scaffold_anchor, scaffold_new, 1)
elif "val adaptiveLayout = NousAdaptiveWindowLayoutPolicy.forWindow(" not in main:
    raise SystemExit("Build276 Scaffold insertion anchor missing.")

old_bottom = 'if (!guestMode && !isKeyboardOpen && !(selectedTab == "Chat" && chatFocusMode)) {'
new_bottom = 'if (!guestMode && !isKeyboardOpen && adaptiveLayout.navigation == com.aetherai.app.data.NousNavigationLayout.BOTTOM_BAR && !(selectedTab == "Chat" && chatFocusMode)) {'
if old_bottom in main:
    main = main.replace(old_bottom, new_bottom, 1)
elif new_bottom not in main:
    raise SystemExit("Build276 compact bottom navigation condition anchor missing.")

old_content = """    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding()
                .background(Ink)
        ) {"""
new_content = """    ) { padding ->
        Row(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Ink)
        ) {
            if (!guestMode && adaptiveLayout.navigation != com.aetherai.app.data.NousNavigationLayout.BOTTOM_BAR) {
                NousAdaptiveNavigation(
                    selectedTab = selectedTab,
                    layout = adaptiveLayout.navigation,
                    onNavigate = { tab ->
                        showSystemShortcuts = false
                        showPhoneShortcuts = false
                        navigateToTab(tab)
                    },
                    onSettings = { showSettings = true }
                )
            }
            Column(
                Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .imePadding()
                    .background(Ink)
            ) {"""
if old_content in main:
    main = main.replace(old_content, new_content, 1)
elif "NousAdaptiveNavigation(" not in main:
    raise SystemExit("Build276 Scaffold content wrapper anchor missing.")

old_end = """                else -> ExploreScreen(onChoose = { navigateToTab("Chat"); draft = it }, onOpenAppFactory = { showAppFactoryDialog = true }, onOpenSkillPacks = { showSkillPackDialog = true })
            }
        }
    }

        canvasPreviewSnippet?.let"""
new_end = """                else -> ExploreScreen(onChoose = { navigateToTab("Chat"); draft = it }, onOpenAppFactory = { showAppFactoryDialog = true }, onOpenSkillPacks = { showSkillPackDialog = true })
            }
            if (
                adaptiveLayout.showContextInspector &&
                selectedTab == "Chat" &&
                !guestMode &&
                !isKeyboardOpen
            ) {
                val latestAssistantMessage = messages.lastOrNull { !it.fromUser }
                val selectedSpec = ProviderCatalog.byId(selectedProvider)
                NousAdaptiveContextInspector(
                    message = latestAssistantMessage,
                    primaryProvider = selectedSpec.displayName,
                    primaryModelId = providerModels[selectedSpec.id].orEmpty().ifBlank { selectedSpec.defaultModel },
                    routingMode = routingMode,
                    freeOnly = freeOnlyMode,
                    fallbackEnabled = automaticFallback,
                    ownerTaskCount = recoveredAgentJobs.size,
                    onCopyDiagnostics = {
                        copyText(
                            buildNousRouteDiagnostics(
                                latestAssistantMessage,
                                selectedSpec.displayName,
                                providerModels[selectedSpec.id].orEmpty().ifBlank { selectedSpec.defaultModel },
                                routingMode,
                                freeOnlyMode,
                                automaticFallback
                            )
                        )
                    },
                    onOpenTasks = { navigateToTab("Tasks") }
                )
            }
        }
        }
    }

        canvasPreviewSnippet?.let"""
if old_end in main:
    main = main.replace(old_end, new_end, 1)
elif "NousAdaptiveContextInspector(" not in main:
    raise SystemExit("Build276 context inspector insertion anchor missing.")

helpers = r'''

@Composable
private fun NousAdaptiveNavigation(
    selectedTab: String,
    layout: com.aetherai.app.data.NousNavigationLayout,
    onNavigate: (String) -> Unit,
    onSettings: () -> Unit
) {
    val ui = LocalNousUi.current
    val tabs = listOf("Chat", "Research", "Explore", "History", "Tasks", "Tools")
    if (layout == com.aetherai.app.data.NousNavigationLayout.RAIL) {
        NavigationRail(
            modifier = Modifier.fillMaxHeight(),
            containerColor = ui.barColor,
            contentColor = ui.textPrimary
        ) {
            tabs.forEach { tab ->
                NavigationRailItem(
                    selected = selectedTab == tab,
                    onClick = { onNavigate(tab) },
                    icon = { NousAdaptiveTabIcon(tab, if (selectedTab == tab) ui.accentColor else ui.textMuted) },
                    label = { Text(tab, fontSize = 10.sp) },
                    alwaysShowLabel = false,
                    colors = NavigationRailItemDefaults.colors(
                        selectedIconColor = ui.accentColor,
                        selectedTextColor = ui.accentColor,
                        indicatorColor = ui.highlightColor,
                        unselectedIconColor = ui.textMuted,
                        unselectedTextColor = ui.textMuted
                    )
                )
            }
        }
    } else if (layout == com.aetherai.app.data.NousNavigationLayout.DRAWER) {
        Surface(
            modifier = Modifier.width(224.dp).fillMaxHeight(),
            color = ui.barColor
        ) {
            Column(
                modifier = Modifier.fillMaxHeight().padding(horizontal = 12.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Column(Modifier.padding(start = 10.dp, bottom = 18.dp)) {
                    Text("NOUS", color = ui.textPrimary, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp)
                    Text("SIGNAL LOOM", color = ui.textMuted, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.1.sp)
                }
                Text("WORKSPACE", color = ui.textMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 10.dp, top = 4.dp))
                tabs.forEach { tab ->
                    val selected = selectedTab == tab
                    Surface(
                        color = if (selected) ui.highlightColor else Color.Transparent,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().clickable { onNavigate(tab) }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            NousAdaptiveTabIcon(tab, if (selected) ui.accentColor else ui.textMuted)
                            Text(
                                tab,
                                color = if (selected) ui.textPrimary else ui.textMuted,
                                fontSize = 13.sp,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                            )
                        }
                    }
                }
                Spacer(Modifier.weight(1f))
                HorizontalDivider(color = ui.borderColor)
                TextButton(onClick = onSettings, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Default.Tune, contentDescription = null, tint = ui.textMuted)
                    Spacer(Modifier.width(8.dp))
                    Text("Preferences", color = ui.textPrimary)
                }
            }
        }
    }
}

@Composable
private fun NousAdaptiveTabIcon(tab: String, tint: Color) {
    when (tab) {
        "Chat" -> NousCustomIcon(type = NousIconType.CHAT, tint = tint, size = 21.dp)
        "Explore" -> NousCustomIcon(type = NousIconType.EXPLORE, tint = tint, size = 21.dp)
        "History" -> NousCustomIcon(type = NousIconType.HISTORY, tint = tint, size = 21.dp)
        "Research" -> Icon(Icons.Default.Search, contentDescription = "Research", tint = tint, modifier = Modifier.size(21.dp))
        "Tasks" -> Icon(Icons.Default.Assignment, contentDescription = "Tasks", tint = tint, modifier = Modifier.size(21.dp))
        else -> NousCustomIcon(type = NousIconType.TOOLS, tint = tint, size = 21.dp)
    }
}

@Composable
private fun NousAdaptiveContextInspector(
    message: ChatMessage?,
    primaryProvider: String,
    primaryModelId: String,
    routingMode: String,
    freeOnly: Boolean,
    fallbackEnabled: Boolean,
    ownerTaskCount: Int,
    onCopyDiagnostics: () -> Unit,
    onOpenTasks: () -> Unit
) {
    val ui = LocalNousUi.current
    val actualProvider = message?.actualProviderName?.takeIf { it.isNotBlank() } ?: "Not reported yet"
    val actualModel = message?.actualModelId?.takeIf { it.isNotBlank() } ?: "Not reported yet"
    val routeMode = message?.routingModeLabel?.takeIf { it.isNotBlank() } ?: when (routingMode) {
        "quota" -> "Quota-aware"
        "fastest" -> "Fastest eligible"
        "balanced" -> "Balanced"
        else -> routingMode.ifBlank { "Default" }
    }
    val routeOrder = message?.plannedRouteOrder?.takeIf { it.isNotBlank() } ?: "Calculated for the next request"
    Surface(
        modifier = Modifier.width(288.dp).fillMaxHeight().padding(start = 10.dp),
        color = ui.panelColor,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, ui.borderColor)
    ) {
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text("LIVE CONTEXT", color = ui.textMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            Text("Route & activity", color = ui.textPrimary, fontSize = 19.sp, fontWeight = FontWeight.Bold)
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text("LATEST SERVING ROUTE", color = ui.accentColor, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                Text(actualProvider, color = ui.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                Text(actualModel, color = ui.textMuted, fontSize = 11.sp)
            }
            HorizontalDivider(color = ui.borderColor)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("CURRENT PREFERENCE", color = ui.accentColor, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                Text(primaryProvider, color = ui.textPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                Text(primaryModelId, color = ui.textMuted, fontSize = 11.sp)
                Text("Routing: " + routeMode, color = ui.textPrimary, fontSize = 12.sp)
                Text("Free Only: " + if (freeOnly) "ON" else "OFF", color = ui.textPrimary, fontSize = 12.sp)
                Text("Automatic fallback: " + if (fallbackEnabled) "ON" else "OFF", color = ui.textPrimary, fontSize = 12.sp)
            }
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("ELIGIBLE ROUTE ORDER", color = ui.accentColor, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                Text(routeOrder, color = ui.textMuted, fontSize = 11.sp, lineHeight = 15.sp)
                Text("Eligible routes: " + (message?.eligibleRouteCount ?: 0), color = ui.textPrimary, fontSize = 11.sp)
                Text("Fallback used: " + if (message?.didFailOver == true) "Yes" else "No / not reported", color = ui.textPrimary, fontSize = 11.sp)
            }
            Surface(color = ui.highlightColor, shape = RoundedCornerShape(12.dp)) {
                Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("OWNER TASK INBOX", color = ui.accentColor, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Text(ownerTaskCount.toString() + " saved task" + if (ownerTaskCount == 1) "" else "s", color = ui.textPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    Text("Tasks wait for your review. They are not automatically executed.", color = ui.textMuted, fontSize = 11.sp, lineHeight = 15.sp)
                    TextButton(onClick = onOpenTasks, contentPadding = PaddingValues(0.dp)) {
                        Text("Open task inbox", color = ui.accentColor, fontSize = 12.sp)
                        Icon(Icons.Default.ArrowForward, contentDescription = null, tint = ui.accentColor, modifier = Modifier.size(15.dp))
                    }
                }
            }
            OutlinedButton(onClick = onCopyDiagnostics, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(7.dp))
                Text("Copy diagnostics", fontSize = 12.sp)
            }
        }
    }
}

private fun buildNousRouteDiagnostics(
    message: ChatMessage?,
    primaryProvider: String,
    primaryModelId: String,
    routingMode: String,
    freeOnly: Boolean,
    fallbackEnabled: Boolean
): String = buildString {
    appendLine("NOUS route diagnostics")
    appendLine("Requested provider: " + primaryProvider)
    appendLine("Requested model: " + primaryModelId)
    appendLine("Actual provider: " + (message?.actualProviderName?.ifBlank { "Not reported" } ?: "No response yet"))
    appendLine("Actual model: " + (message?.actualModelId?.ifBlank { "Not reported" } ?: "No response yet"))
    appendLine("Routing mode: " + (message?.routingModeLabel?.ifBlank { routingMode } ?: routingMode))
    appendLine("Eligible routes: " + (message?.eligibleRouteCount ?: 0))
    appendLine("Planned route order: " + (message?.plannedRouteOrder?.ifBlank { "Not reported" } ?: "Not reported"))
    appendLine("Fallback used: " + (message?.didFailOver ?: false))
    appendLine("Free Only: " + freeOnly)
    appendLine("Automatic fallback enabled: " + fallbackEnabled)
}
'''
if "private fun NousAdaptiveNavigation(" not in main:
    main = main.rstrip() + "\n" + helpers + "\n"

main_path.write_text(main)
gradle_path.write_text(gradle)
print("Build276 adaptive navigation, context inspector, route transparency and policy tests applied.")
