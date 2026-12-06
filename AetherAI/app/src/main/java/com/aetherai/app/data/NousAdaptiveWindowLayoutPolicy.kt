package com.aetherai.app.data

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

/** Single visibility contract shared by the Scaffold and navigation regression tests. */
fun shouldShowBottomNavigation(
    layout: NousAdaptiveLayoutSpec,
    guestMode: Boolean,
    keyboardOpen: Boolean,
    selectedTab: String,
    chatFocusMode: Boolean
): Boolean = !guestMode && !keyboardOpen &&
    layout.navigation == NousNavigationLayout.BOTTOM_BAR &&
    !(selectedTab == "Chat" && chatFocusMode)
