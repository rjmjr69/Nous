package com.aetherai.app.data

/**
 * Compact navigation keeps four high-frequency destinations visible.
 * Secondary destinations remain one tap away in the overflow menu.
 * This is presentation policy only; all destinations remain available.
 */
object NousNavigationPolicy {
    val primaryTabs = listOf("Chat", "Tasks", "Research", "Tools")
    val overflowTabs = listOf("Explore", "History", "Work Center")
    val allTabs = primaryTabs + overflowTabs

    // Chat and Tasks are the only always-visible destinations in the compact UI.
    // Research and Tools are also reached through More, so More must remain selected for them.
    fun isOverflowSelected(selectedTab: String): Boolean =
        selectedTab != "Chat" && selectedTab != "Tasks" && isKnownDestination(selectedTab)

    fun isKnownDestination(tab: String): Boolean = tab in allTabs
}
