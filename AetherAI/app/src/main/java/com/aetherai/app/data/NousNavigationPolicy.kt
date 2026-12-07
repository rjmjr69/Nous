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

    fun isOverflowSelected(selectedTab: String): Boolean = selectedTab in overflowTabs

    fun isKnownDestination(tab: String): Boolean = tab in allTabs
}
