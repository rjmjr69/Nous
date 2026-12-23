package com.aetherai.app.data

/**
 * Rebase only edits made in the live UI since the last verified disk snapshot onto
 * a recovered credential map. Unchanged values come from recovery; explicit additions,
 * replacements and removals remain user-owned drafts.
 */
internal object CredentialDraftMergePolicy {
    fun includePendingFactoryTokenDraft(
        currentProviderKeys: Map<String, String>,
        verifiedProviderKeys: Map<String, String>,
        factoryTokenDraft: String
    ): Map<String, String> {
        if (factoryTokenDraft == verifiedProviderKeys["github_factory"].orEmpty()) {
            return currentProviderKeys
        }
        return currentProviderKeys.toMutableMap().apply {
            if (factoryTokenDraft.isBlank()) remove("github_factory")
            else put("github_factory", factoryTokenDraft)
        }
    }

    fun <K, V> merge(
        verifiedBase: Map<K, V>,
        currentDraft: Map<K, V>,
        recovered: Map<K, V>
    ): Map<K, V> {
        val merged = recovered.toMutableMap()
        (verifiedBase.keys + currentDraft.keys).forEach { key ->
            val baseContains = verifiedBase.containsKey(key)
            val draftContains = currentDraft.containsKey(key)
            val changed = baseContains != draftContains ||
                (baseContains && draftContains && verifiedBase[key] != currentDraft[key])
            if (changed) {
                if (draftContains) merged[key] = currentDraft.getValue(key)
                else merged.remove(key)
            }
        }
        return merged
    }
}
