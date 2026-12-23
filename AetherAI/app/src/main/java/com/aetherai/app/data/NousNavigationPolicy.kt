package com.aetherai.app.data

/**
 * Chat and Tasks are the only persistent destinations in compact navigation.
 * Research, Tools and other specialist destinations are reachable through More.
 * This is presentation policy only; all destinations remain available.
 */
object NousNavigationPolicy {
    val primaryTabs = listOf("Chat", "Tasks")
    val overflowTabs = listOf("Research", "Tools", "Explore", "History", "Work Center", "Agents")
    val allTabs = primaryTabs + overflowTabs

    // Chat and Tasks are the only always-visible destinations in the compact UI.
    // Research and Tools are also reached through More, so More must remain selected for them.
    fun isOverflowSelected(selectedTab: String): Boolean =
        selectedTab != "Chat" && selectedTab != "Tasks" && isKnownDestination(selectedTab)

    fun isKnownDestination(tab: String): Boolean = tab in allTabs

    /** Guest sessions remain chat-only, including specialist overflow destinations. */
    fun canNavigateTo(tab: String, guestMode: Boolean): Boolean = !guestMode || tab == "Chat"
}
