package com.aetherai.app.data

/**
 * Keep the primary experience deliberately quiet.
 * High-frequency destinations stay visible; specialist workspaces live behind More.
 */
object NousNavigationPolicy {
    val primaryTabs = listOf("Chat", "Tasks")
    val overflowTabs = listOf("Research", "Explore", "History", "Tools", "Work Center")
    val allTabs = primaryTabs + overflowTabs

    fun isOverflowSelected(selectedTab: String): Boolean = selectedTab in overflowTabs

    fun isKnownDestination(tab: String): Boolean = tab in allTabs
}
